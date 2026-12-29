package com.hbm.tileentity.machine;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.machine.ItemBlueprints;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraft.nbt.CompoundTag;

/** Независимая химическая линия фабрики. */
public final class ChemicalFactoryLine {
    public final int blueprintSlot, inputSlot, outputSlot;
    private final ItemStackHandler inventory;
    private final Runnable changed;
    public final FluidTankHBM[] inputTanks = new FluidTankHBM[3], outputTanks = new FluidTankHBM[3];
    public String selectedRecipe = "";
    public double progress;
    public boolean didProcess;
    public int status;
    public long powerRequirement;
    public ChemicalFactoryLine(int index, ItemStackHandler inventory, Runnable changed) {
        if (index < 0 || index >= 4) throw new IllegalArgumentException("index");
        this.inventory = inventory;
        this.changed = changed;
        blueprintSlot = 4 + index * 7;
        inputSlot = blueprintSlot + 1;
        outputSlot = inputSlot + 3;
        for (int i = 0; i < 3; i++) {
            inputTanks[i] = new FluidTankHBM(Fluids.NONE.get(), 24000);
            outputTanks[i] = new FluidTankHBM(Fluids.NONE.get(), 24000);
        }
    }
    private void setChanged() { changed.run(); }
    public boolean selectRecipe(String id) {
        if (id == null || id.length() > 512) return false;
        if ("".equals(id)) {
            selectedRecipe = "";
            progress = 0;
            didProcess = false;
            powerRequirement = 0;
            setChanged();
            return true;
        }
        GenericRecipe recipe = ChemicalPlantRecipes.INSTANCE.recipeNameMap.get(id);
        if (recipe == null || !hasBlueprint(recipe)) return false;
        if (!selectedRecipe.equals(id)) {
            selectedRecipe = id;
            progress = 0;
            didProcess = false;
            conformInputTanks(recipe);
            prepareTanks();
            powerRequirement = 0;
            setChanged();
        }
        return true;
    }

    public GenericRecipe getRecipe() {
        return ChemicalPlantRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);
    }

    private boolean hasBlueprint(GenericRecipe recipe) {
        return !recipe.isPooled() || recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(blueprintSlot)));
    }

    /** Входы при смене рецепта подчиняются conform/resetTank из эталона 1.7.10. */
    private void conformInputTanks(GenericRecipe recipe) {
        for (int i = 0; i < inputTanks.length; i++) {
            FluidStackHBM needed = recipe.inputFluid != null && i < recipe.inputFluid.length ? recipe.inputFluid[i] : null;
            FluidTankHBM tank = inputTanks[i];
            if (needed == null) {
                tank.setFill(0);
                tank.setType(Fluids.NONE.get());
                tank.withPressure(0);
            } else {
                if (tank.getTankType() != needed.type || tank.getPressure() != needed.pressure) tank.setFill(0);
                tank.setType(needed.type);
                tank.withPressure(needed.pressure);
            }
        }
    }

    /** При работе переназначаются только пустые баки; накопленные выходные продукты сохраняются. */
    public void prepareTanks() {
        GenericRecipe recipe = getRecipe();
        if (recipe == null || !hasBlueprint(recipe)) return;
        for (int i = 0; i < 3; i++) {
            if (inputTanks[i].getFill() == 0 && recipe.inputFluid != null && i < recipe.inputFluid.length) {
                inputTanks[i].setType(recipe.inputFluid[i].type);
                inputTanks[i].withPressure(recipe.inputFluid[i].pressure);
            }
            if (outputTanks[i].getFill() == 0 && recipe.outputFluid != null && i < recipe.outputFluid.length) {
                outputTanks[i].setType(recipe.outputFluid[i].type);
                outputTanks[i].withPressure(recipe.outputFluid[i].pressure);
            }
        }
    }


    /** Входы и все выходы проверяются до списания ресурсов; за тик — не больше одной операции. */
    public long process(long power, double speed, double powerFactor, boolean canCool) {
        GenericRecipe recipe = getRecipe();
        didProcess = false;
        if (recipe == null || !hasBlueprint(recipe)) {
            powerRequirement = 0;
            status = recipe == null ? 0 : 5;
            if (!selectedRecipe.isEmpty() || progress != 0) {
                selectedRecipe = "";
                progress = 0;
                setChanged();
            }
            return power;
        }
        // Автопереключение по первому предметному входу, как в ModuleMachineBase.
        if (canCool && switchRecipe(recipe)) return power;
        // Потребление должно быть актуально и при нехватке реагентов/занятом выходе: его показывает LED питания.
        long requirement = (long) (recipe.power * powerFactor);
        powerRequirement = requirement;
        status = getBlockage(recipe);
        if (status != 0) {
            if (progress != 0) { progress = 0; setChanged(); }
            return power;
        }
        if (!canCool || power < recipe.power * powerFactor) { status = !canCool ? 6 : 2; if (progress != 0) { progress = 0; setChanged(); } return power; }
        status = 1;
        didProcess = true;
        power -= requirement;
        progress += Math.min(speed, recipe.duration);
        setChanged();
        if (progress + 1E-9 < recipe.duration) return power;
        progress = Math.max(0, progress - recipe.duration);

        if (recipe.inputItem != null) {
            for (int i = 0; i < recipe.inputItem.length; i++)
                inventory.extractItem(inputSlot + i, recipe.inputItem[i].getStackSize(), false);
        }
        if (recipe.inputFluid != null) {
            for (int i = 0; i < recipe.inputFluid.length; i++)
                inputTanks[i].setFill(inputTanks[i].getFill() - recipe.inputFluid[i].fill);
        }
        if (recipe.outputItem != null) {
            for (int i = 0; i < recipe.outputItem.length; i++) {
                ItemStack result = recipe.outputItem[i].getSingle();
                if (result == null || result.isEmpty()) continue;
                ItemStack existing = inventory.getStackInSlot(outputSlot + i);
                if (existing.isEmpty()) inventory.setStackInSlot(outputSlot + i, result.copy());
                else { ItemStack combined = existing.copy(); combined.grow(result.getCount()); inventory.setStackInSlot(outputSlot + i, combined); }
            }
        }
        if (recipe.outputFluid != null) {
            for (int i = 0; i < recipe.outputFluid.length; i++) {
                FluidStackHBM fluid = recipe.outputFluid[i];
                FluidTankHBM tank = outputTanks[i];
                if (tank.getFill() == 0) { tank.setType(fluid.type); tank.withPressure(fluid.pressure); }
                tank.setFill(tank.getFill() + fluid.fill);
            }
        }
        if (switchRecipe(recipe) || getBlockage(recipe) != 0 || power < recipe.power * powerFactor) progress = 0;
        // Завершённый рабочий тик расходует охлаждение даже при смене следующего рецепта.
        didProcess = true;
        setChanged();
        return power;
    }

    private boolean switchRecipe(GenericRecipe recipe) {
        ItemStack first = inventory.getStackInSlot(inputSlot);
        if (recipe.autoSwitchGroup == null || first.isEmpty()) return false;
        var group = ChemicalPlantRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
        if (group != null) for (var next : group) {
            if (next != recipe && next.inputItem != null && next.inputItem.length > 0
                    && next.inputItem[0].matchesRecipe(first, true)
                    && selectRecipe(next.getInternalName())) return true;
        }
        return false;
    }

    public boolean acceptsIngredient(int slot, ItemStack stack) {
        int index = slot - inputSlot;
        var recipe = getRecipe();
        if (index < 0 || index >= 3 || recipe == null) return false;
        if (recipe.inputItem != null && index < recipe.inputItem.length
                && recipe.inputItem[index].matchesRecipe(stack, true)) return true;
        if (index == 0 && recipe.autoSwitchGroup != null) {
            var group = ChemicalPlantRecipes.INSTANCE.autoSwitchGroups.get(recipe.autoSwitchGroup);
            if (group != null) for (var next : group)
                if (next.inputItem != null && next.inputItem.length > 0
                        && next.inputItem[0].matchesRecipe(stack, true)) return true;
        }
        return false;
    }

    private int getBlockage(GenericRecipe recipe) {
        if (!ChemicalPlantRecipes.isValidRecipe(recipe)) return 3;
        if (recipe.isPooled()) {
            String pool = ItemBlueprints.grabPool(inventory.getStackInSlot(blueprintSlot));
            if (pool == null || !recipe.isPartOfPool(pool)) return 5;
        }
        if (recipe.inputItem != null) {
            if (recipe.inputItem.length > 3) return 3;
            for (int i = 0; i < recipe.inputItem.length; i++) {
                AStack needed = recipe.inputItem[i];
                if (!needed.matchesRecipe(inventory.getStackInSlot(inputSlot + i), false)) return 3;
            }
        }
        if (recipe.inputFluid != null) {
            if (recipe.inputFluid.length > 3) return 3;
            for (int i = 0; i < recipe.inputFluid.length; i++) {
                FluidStackHBM needed = recipe.inputFluid[i];
                FluidTankHBM tank = inputTanks[i];
                if (tank.getTankType() != needed.type || tank.getFill() < needed.fill
                        || tank.getPressure() != needed.pressure) return 3;
            }
        }
        if (recipe.outputItem != null) {
            if (recipe.outputItem.length > 3) return 4;
            for (int i = 0; i < recipe.outputItem.length; i++) {
                // Случайные выходы пока исключены валидатором реестра.
                if (recipe.outputItem[i].possibleMultiOutput() ||
                        !(recipe.outputItem[i] instanceof GenericRecipes.ChanceOutput chance) || chance.chance < 1F) return 4;
                ItemStack result = recipe.outputItem[i].getSingle();
                if (result == null || result.isEmpty()) return 4;
                ItemStack slot = inventory.getStackInSlot(outputSlot + i);
                if (!slot.isEmpty() && !ItemStack.isSameItemSameTags(slot, result)) return 4;
                if (slot.getCount() + result.getCount() > Math.min(inventory.getSlotLimit(outputSlot + i),
                        result.getMaxStackSize())) return 4;
            }
        }
        if (recipe.outputFluid != null) {
            if (recipe.outputFluid.length > 3) return 4;
            for (int i = 0; i < recipe.outputFluid.length; i++) {
                FluidStackHBM fluid = recipe.outputFluid[i];
                FluidTankHBM tank = outputTanks[i];
                if (tank.getFill() > 0 && (tank.getTankType() != fluid.type || tank.getPressure() != fluid.pressure)) return 4;
                if (tank.getFill() + fluid.fill > tank.getMaxFill()) return 4;
            }
        }
        return 0;
    }


    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("recipe", selectedRecipe);
        tag.putDouble("progress", progress);
        tag.putBoolean("active", didProcess);
        tag.putInt("status", status);
        tag.putLong("powerRequirement", powerRequirement);
        for (int i = 0; i < 3; i++) {
            inputTanks[i].writeToNBT(tag, "i" + i);
            outputTanks[i].writeToNBT(tag, "o" + i);
        }
        return tag;
    }
    public void load(CompoundTag tag) {
        String id = tag.getString("recipe");
        selectedRecipe = id.length() <= 512 ? id : "";
        progress = tag.getDouble("progress");
        var recipe = getRecipe();
        if (!Double.isFinite(progress) || progress < 0 || recipe == null || progress >= recipe.duration) progress = 0;
        didProcess = tag.getBoolean("active");
        status = tag.getInt("status");
        powerRequirement = Math.max(0, tag.getLong("powerRequirement"));
        for (int i = 0; i < 3; i++) {
            if (tag.contains("i" + i + "_fill")) inputTanks[i].readFromNBT(tag, "i" + i);
            if (tag.contains("o" + i + "_fill")) outputTanks[i].readFromNBT(tag, "o" + i);
        }
    }
}
