package com.hbm.tileentity.machine.fusion;

import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

final class ModuleMachinePlasma {
    double progress;
    boolean didProcess;

    long update(PlasmaForgeRecipe recipe, ItemStackHandler inv, FluidTankHBM[] tanks,
                long power, long plasma, boolean boosted) {
        didProcess = false;
        if (recipe == null || recipe.duration <= 0) { progress = 0; return power; }
        if (recipe.isPooled() && !recipe.isPartOfPool(com.hbm.items.machine.ItemBlueprints.grabPool(inv.getStackInSlot(1)))) {
            progress = 0; return power;
        }
        if (plasma < recipe.ignitionTemp || power < recipe.power) return power;
        int n = recipe.inputItem == null ? 0 : recipe.inputItem.length;
        if (n > 12 || recipe.outputItem == null || recipe.outputItem.length != 1) return power;
        for (int i = 0; i < n; i++)
            if (!recipe.inputItem[i].matchesRecipe(inv.getStackInSlot(3+i), false)) return power;
        var input = recipe.inputFluid == null || recipe.inputFluid.length == 0 ? null : recipe.inputFluid[0];
        var output = recipe.outputFluid == null || recipe.outputFluid.length == 0 ? null : recipe.outputFluid[0];
        if (input != null && (tanks[0].getTankType() != input.type || tanks[0].getFill() < input.fill)) return power;
        if (output != null && ((tanks[1].getFill() > 0 && tanks[1].getTankType() != output.type)
                || output.fill > tanks[1].getMaxFill()-tanks[1].getFill())) return power;
        var existing = inv.getStackInSlot(15);
        for (var candidate : recipe.outputItem[0].getAllPossibilities()) {
            if (candidate == null || candidate.isEmpty()) continue;
            if ((!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing,candidate))
                    || existing.getCount()+candidate.getCount() > Math.min(inv.getSlotLimit(15),candidate.getMaxStackSize())) return power;
        }
        power -= recipe.power;
        didProcess = true;
        progress += boosted ? 4 : 1;
        if (progress < recipe.duration) return power;
        progress = 0;
        for (int i = 0; i < n; i++) inv.extractItem(3+i,recipe.inputItem[i].getStackSize(),false);
        if (input != null) tanks[0].setFill(tanks[0].getFill()-input.fill);
        var result = recipe.outputItem[0].collapse();
        if (result != null && !result.isEmpty()) {
            result = result.copy(); result.grow(existing.getCount()); inv.setStackInSlot(15,result);
        }
        if (output != null) {
            if (tanks[1].getFill()==0) tanks[1].setType(output.type);
            tanks[1].setFill(tanks[1].getFill()+output.fill);
        }
        return power;
    }
}
