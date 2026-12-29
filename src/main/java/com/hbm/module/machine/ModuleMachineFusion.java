package com.hbm.module.machine;

import com.hbm.inventory.recipes.FusionRecipe;
import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.fusion.FusionPowerMath;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import io.netty.buffer.ByteBuf;

/** Исполнение игрового рецепта: ресурсы расходуются на каждом рабочем тике. */
public final class ModuleMachineFusion {
    private String selected = "";
    private double progress;
    private double bonus;

    public String selected() { return selected; }
    public double progress() { return progress; }
    public double bonus() { return bonus; }
    public FusionRecipe recipe() { return FusionRecipes.INSTANCE.recipeNameMap.get(selected); }

    /** Не уничтожаем жидкость при смене рецепта. */
    public boolean select(TileEntityFusionTorus torus, String id) {
        if (id == null) return false;
        if (id.isEmpty()) {
            selected = "";
            progress = bonus = 0;
            for (var tank : torus.tanks) if (tank.getFill() == 0) tank.setType(Fluids.NONE.get());
            torus.setChanged();
            return true;
        }
        FusionRecipe next = FusionRecipes.INSTANCE.recipeNameMap.get(id);
        if (!FusionRecipes.valid(next) || !allowed(torus, next)) return false;
        for (int i = 0; i < 4; i++) {
            var wanted = i == 3
                    ? (next.outputFluid != null && next.outputFluid.length > 0 ? next.outputFluid[0].type : Fluids.NONE.get())
                    : (i < next.inputFluid.length ? next.inputFluid[i].type : Fluids.NONE.get());
            if (torus.tanks[i].getFill() > 0 && torus.tanks[i].getTankType() != wanted) return false;
        }
        if (!selected.equals(id)) { progress = 0; bonus = 0; }
        selected = id;
        for (int i = 0; i < 3; i++)
            torus.tanks[i].setType(i < next.inputFluid.length ? next.inputFluid[i].type : Fluids.NONE.get());
        torus.tanks[3].setType(next.outputFluid != null && next.outputFluid.length > 0
                ? next.outputFluid[0].type : Fluids.NONE.get());
        torus.setChanged();
        return true;
    }

    private boolean allowed(TileEntityFusionTorus torus, FusionRecipe recipe) {
        if (!recipe.isPooled()) return true;
        String pool = ItemBlueprints.grabPool(torus.getInventory().getStackInSlot(1));
        return pool != null && recipe.isPartOfPool(pool);
    }

    public double tick(TileEntityFusionTorus torus, double bonusSpeed) {
        FusionRecipe recipe = recipe();
        if (!FusionRecipes.valid(recipe) || !allowed(torus, recipe)
                || torus.klystronEnergy < recipe.ignitionTemp || !canFit(torus, recipe)) return 0;
        double factor = FusionPowerMath.speedFactor(torus.getMaxPower(), torus.getPower());
        for (int i = 0; i < recipe.inputFluid.length; i++) {
            FluidTankHBM tank = torus.tanks[i];
            if (tank.getTankType() != recipe.inputFluid[i].type || tank.getPressure() != recipe.inputFluid[i].pressure) return 0;
            factor = Math.min(factor, FusionPowerMath.speedFactor(tank.getMaxFill(), tank.getFill()));
        }
        if (factor <= 0) return 0;
        long cost = (long) Math.ceil(recipe.power * factor);
        if (cost > torus.getPower()) return 0;
        int[] amounts = new int[recipe.inputFluid.length];
        for (int i = 0; i < amounts.length; i++) {
            amounts[i] = (int) Math.ceil(recipe.inputFluid[i].fill * factor);
            if (torus.tanks[i].getFill() < amounts[i]) return 0;
        }
        torus.setPower(torus.getPower() - cost);
        for (int i = 0; i < amounts.length; i++)
            torus.tanks[i].setFill(torus.tanks[i].getFill() - amounts[i]);
        double step = Math.min(1D, factor / recipe.duration);
        progress += step;
        bonus = Math.min(1.5D, bonus + step * Math.max(0D, bonusSpeed));
        if (progress >= 1D - 1E-10) {
            produce(torus, recipe);
            progress = Math.max(0D, progress - 1D);
        }
        if (bonus >= 1D && canFit(torus, recipe)) {
            produce(torus, recipe);
            bonus -= 1D;
        }
        torus.setChanged();
        return factor;
    }

    private boolean canFit(TileEntityFusionTorus torus, FusionRecipe recipe) {
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0) {
            var out = recipe.outputFluid[0];
            var tank = torus.tanks[3];
            if (tank.getTankType() != out.type || tank.getPressure() != out.pressure
                    || tank.getMaxFill() - tank.getFill() < out.fill) return false;
        }
        if (recipe.outputItem != null && recipe.outputItem.length > 0) {
            var out = recipe.outputItem[0].getSingle();
            var slot = torus.getInventory().getStackInSlot(2);
            if (!slot.isEmpty() && (!ItemStack.isSameItemSameTags(slot, out)
                    || slot.getCount() + out.getCount() > slot.getMaxStackSize())) return false;
        }
        return true;
    }

    private void produce(TileEntityFusionTorus torus, FusionRecipe recipe) {
        if (recipe.outputFluid != null && recipe.outputFluid.length > 0)
            torus.tanks[3].setFill(torus.tanks[3].getFill() + recipe.outputFluid[0].fill);
        if (recipe.outputItem != null && recipe.outputItem.length > 0) {
            ItemStack out = recipe.outputItem[0].getSingle().copy();
            ItemStack slot = torus.getInventory().getStackInSlot(2);
            out.grow(slot.getCount());
            torus.getInventory().setStackInSlot(2, out);
        }
    }

    public void save(CompoundTag tag) {
        tag.putString("fusionRecipe", selected);
        tag.putDouble("fusionProgress", progress);
        tag.putDouble("fusionBonus", bonus);
    }
    public void load(CompoundTag tag) {
        selected = tag.getString("fusionRecipe");
        progress = bounded(tag.getDouble("fusionProgress"), 1D);
        bonus = bounded(tag.getDouble("fusionBonus"), 1.5D);
    }
    private static double bounded(double value, double max) {
        return Double.isFinite(value) ? Math.max(0D, Math.min(max, value)) : 0D;
    }
    public void serialize(ByteBuf buf) {
        byte[] bytes = selected.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        buf.writeInt(bytes.length);
        buf.writeBytes(bytes);
        buf.writeDouble(progress);
        buf.writeDouble(bonus);
    }
    public void deserialize(ByteBuf buf) {
        int length = buf.readInt();
        if (length < 0 || length > 512 || length > buf.readableBytes() - 16) throw new IllegalArgumentException("Invalid fusion recipe ID");
        selected = buf.readCharSequence(length, java.nio.charset.StandardCharsets.UTF_8).toString();
        progress = bounded(buf.readDouble(), 1D);
        bonus = bounded(buf.readDouble(), 1.5D);
    }
}
