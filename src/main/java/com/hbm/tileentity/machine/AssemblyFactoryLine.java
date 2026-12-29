package com.hbm.tileentity.machine;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.ItemBlueprints;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

/** Независимая линия сборочной фабрики: собственный рецепт, прогресс и баки. */
public final class AssemblyFactoryLine {
    private static final int TANK_CAPACITY = 4000;
    private final ItemStackHandler inventory;
    private final Runnable changed;
    public final int blueprintSlot, inputSlot, outputSlot;
    public final FluidTankHBM inputTank = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
    public final FluidTankHBM outputTank = new FluidTankHBM(Fluids.NONE.get(), TANK_CAPACITY);
    public String selectedRecipe = "";
    public double progress;
    public boolean didProcess;
    public int status;
    public long powerRequirement;

    public AssemblyFactoryLine(int index, ItemStackHandler inventory, Runnable changed) {
        if (index < 0 || index >= 4) throw new IllegalArgumentException("index");
        this.inventory = inventory;
        this.changed = changed;
        blueprintSlot = 4 + index * 14;
        inputSlot = blueprintSlot + 1;
        outputSlot = inputSlot + 12;
    }
    private void setChanged() { changed.run(); }
    public void prepare() { prepareSelectedTanks(); }
    public com.hbm.inventory.recipes.loader.GenericRecipe getRecipe() {
        return com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);
    }
    public boolean hasBlueprint() {
        var recipe = getRecipe();
        return recipe != null && (!recipe.isPooled()
                || recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(blueprintSlot))));
    }
    /** Выбор авторитетен на сервере; неподходящий чертёж не обходит проверку через пакет. */
    public boolean selectRecipe(String id) {
        if (id == null || id.length() > 512) return false;
        if (id.isEmpty()) {
            selectedRecipe = ""; resetProgress();
            setChanged();
            return true;
        }
        var recipe = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.recipeNameMap.get(id);
        if (recipe == null || recipe.isPooled()
                && !recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(blueprintSlot)))) return false;
        if (!selectedRecipe.equals(id)) {
            selectedRecipe = id; resetProgress();
            var fluid = recipe.inputFluid == null || recipe.inputFluid.length == 0 ? null : recipe.inputFluid[0];
            if (fluid == null) {
                inputTank.setFill(0); inputTank.setType(Fluids.NONE.get()); inputTank.withPressure(0);
            } else {
                if (inputTank.getTankType() != fluid.type || inputTank.getPressure() != fluid.pressure) inputTank.setFill(0);
                inputTank.changeTankSize(Math.max(inputTank.getFill(), Math.max(TANK_CAPACITY, fluid.fill * 2)));
                inputTank.setType(fluid.type); inputTank.withPressure(fluid.pressure);
            }
            prepareSelectedTanks();
            setChanged();
        }
        return true;
    }
    private void prepareSelectedTanks() {
        var recipe = getRecipe();
        if (recipe == null || !hasBlueprint()) return;
        var oldInput = inputTank.getTankType(); var oldOutput = outputTank.getTankType();
        int inputCapacity = inputTank.getCapacity(), outputCapacity = outputTank.getCapacity();
        int inputPressure = inputTank.getPressure(), outputPressure = outputTank.getPressure();
        var needed = recipe.inputFluid == null || recipe.inputFluid.length == 0 ? null : recipe.inputFluid[0];
        if (inputTank.getFill() == 0) {
            inputTank.changeTankSize(Math.max(TANK_CAPACITY, needed == null ? 0 : needed.fill * 2));
            inputTank.setType(needed == null ? Fluids.NONE.get() : needed.type);
            inputTank.withPressure(needed == null ? 0 : needed.pressure);
        }
        var fluid = recipe.outputFluid == null || recipe.outputFluid.length == 0 ? null : recipe.outputFluid[0];
        outputTank.changeTankSize(Math.max(outputTank.getFill(), Math.max(TANK_CAPACITY, fluid == null ? 0 : fluid.fill * 2)));
        if (outputTank.getFill() == 0) {
            outputTank.setType(fluid == null ? Fluids.NONE.get() : fluid.type);
            outputTank.withPressure(fluid == null ? 0 : fluid.pressure);
        }
        if (oldInput != inputTank.getTankType() || oldOutput != outputTank.getTankType()
                || inputCapacity != inputTank.getCapacity() || outputCapacity != outputTank.getCapacity()
                || inputPressure != inputTank.getPressure() || outputPressure != outputTank.getPressure()) setChanged();
    }
    private void resetProgress() {
        if (progress != 0) setChanged();
        progress = 0; didProcess = false; status = 0; powerRequirement = 0;
    }

    /** Все входы и выходы проверяются до оплаты тика; ресурсы списываются при завершении. */
    public long processRecipe(long power, double speed, double powerFactor, boolean canCool) {
        didProcess = false;
        var recipe = getRecipe();
        if (recipe == null || !hasBlueprint()) {
            resetProgress();
            if (recipe != null) { selectedRecipe = ""; setChanged(); }
            status = recipe == null ? 0 : 5; return power;
        }
        // Группа пластин переключается по первому входу, как в ModuleMachineBase эталона.
        if (recipe.autoSwitchGroup != null && !inventory.getStackInSlot(inputSlot).isEmpty()
                && (recipe.inputItem == null || recipe.inputItem.length == 0
                || !recipe.inputItem[0].matchesRecipe(inventory.getStackInSlot(inputSlot), true))) {
            var group = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
            if (group != null) for (var next : group) {
                if (next != recipe && next.inputItem != null && next.inputItem.length > 0
                        && next.inputItem[0].matchesRecipe(inventory.getStackInSlot(inputSlot), true)
                        && selectRecipe(next.getInternalName())) return power;
            }
        }
        powerRequirement = (long) (recipe.power * powerFactor);
        status = getBlockage(recipe);
        if (status != 0) { if (progress != 0) { progress = 0; setChanged(); } return power; }
        // Эталон сбрасывает прогресс при любой остановке линии.
        if (!canCool) { if (progress != 0) { progress = 0; setChanged(); } status = 6; return power; }
        if (power < recipe.power * powerFactor) { if (progress != 0) { progress = 0; setChanged(); } status = 2; return power; }
        power -= powerRequirement;
        progress += Math.min(speed, recipe.duration);
        didProcess = true; status = 1; setChanged();
        if (progress + 1E-9 < recipe.duration) return power;
        progress = Math.max(0, progress - recipe.duration);
        if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++)
            inventory.extractItem(inputSlot + i, recipe.inputItem[i].getStackSize(), false);
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0)
            inputTank.setFill(inputTank.getFill() - recipe.inputFluid[0].fill);
        if (recipe.outputItem != null && recipe.outputItem.length > 0) {
            ItemStack result = recipe.outputItem[0].collapse();
            ItemStack existing = inventory.getStackInSlot(outputSlot);
            if (!existing.isEmpty()) result.setCount(existing.getCount() + result.getCount());
            inventory.setStackInSlot(outputSlot, result);
        }
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (outputTank.getFill() == 0) { outputTank.setType(fluid.type); outputTank.withPressure(fluid.pressure); }
            outputTank.setFill(outputTank.getFill() + fluid.fill);
        }
        if (getBlockage(recipe) != 0 || power < recipe.power * powerFactor) progress = 0;
        return power;
    }
    /** Проверка ингредиента с учётом автоматического переключения рецепта. */
    public boolean acceptsIngredient(int slot, ItemStack stack) {
        int index = slot - inputSlot;
        var recipe = getRecipe();
        if (index < 0 || index >= 12 || recipe == null || recipe.inputItem == null) return false;
        if (index < recipe.inputItem.length && recipe.inputItem[index].matchesRecipe(stack, true)) return true;
        if (index == 0 && recipe.autoSwitchGroup != null) {
            var group = com.hbm.inventory.recipes.AssemblyMachineRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
            if (group != null) for (var next : group)
                if (next.inputItem != null && next.inputItem.length > 0 && next.inputItem[0].matchesRecipe(stack, true)) return true;
        }
        return false;
    }

    private int getBlockage(com.hbm.inventory.recipes.loader.GenericRecipe recipe) {
        if (!com.hbm.inventory.recipes.AssemblyMachineRecipes.isValidRecipe(recipe)) return 3;
        if (recipe.inputItem != null) for (int i = 0; i < recipe.inputItem.length; i++)
            if (!recipe.inputItem[i].matchesRecipe(inventory.getStackInSlot(inputSlot + i), false)) return 3;
        if (recipe.inputFluid != null && recipe.inputFluid.length > 0) {
            var fluid = recipe.inputFluid[0];
            if (inputTank.getTankType() != fluid.type || inputTank.getPressure() != fluid.pressure
                    || inputTank.getFill() < fluid.fill) return 3;
        }
        if (!com.hbm.inventory.recipes.AssemblyMachineRecipes.canAcceptItemOutput(
                recipe, inventory.getStackInSlot(outputSlot), inventory.getSlotLimit(outputSlot))) return 4;
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var fluid = recipe.outputFluid[0];
            if (outputTank.getFill() > 0 && (outputTank.getTankType() != fluid.type || outputTank.getPressure() != fluid.pressure)) return 4;
            if ((long) outputTank.getFill() + fluid.fill > outputTank.getCapacity()) return 4;
        }
        return 0;
    }
    /** Состояние линии хранится отдельно от общего инвентаря фабрики. */
    public net.minecraft.nbt.CompoundTag save() {
        var tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("recipe", selectedRecipe);
        tag.putDouble("progress", progress);
        tag.putBoolean("active", didProcess);
        tag.putInt("status", status);
        tag.putLong("powerRequirement", powerRequirement);
        inputTank.writeToNBT(tag, "input");
        outputTank.writeToNBT(tag, "output");
        return tag;
    }

    public void load(net.minecraft.nbt.CompoundTag tag) {
        String id = tag.getString("recipe");
        selectedRecipe = id.length() <= 512 ? id : "";
        progress = tag.getDouble("progress");
        var recipe = getRecipe();
        if (!Double.isFinite(progress) || progress < 0 || recipe == null || progress >= recipe.duration) progress = 0;
        didProcess = tag.getBoolean("active");
        status = tag.getInt("status");
        powerRequirement = Math.max(0, tag.getLong("powerRequirement"));
        inputTank.readFromNBT(tag, "input");
        outputTank.readFromNBT(tag, "output");
    }
}
