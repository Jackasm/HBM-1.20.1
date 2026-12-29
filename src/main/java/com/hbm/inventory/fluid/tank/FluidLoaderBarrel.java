package com.hbm.inventory.fluid.tank;

import com.hbm.blocks.machine.BlockBarrelBase;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.storage.BarrelItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

public class FluidLoaderBarrel extends FluidLoadingHandler {

    @Override
    public boolean fillItem(ItemStackHandler handler, int in, int out, FluidTankHBM tank) {
        return false;
    }

    @Override
    public boolean emptyItem(ItemStackHandler handler, int in, int out, FluidTankHBM tank) {
        ItemStack input = handler.getStackInSlot(in);
        if (!(input.getItem() instanceof BarrelItem item)
                || !(item.getBlock() instanceof BlockBarrelBase block)
                || tank.getPressure() != 0 || tank.getTankType() == Fluids.NONE.get()) return false;
        CompoundTag data = input.getTagElement("FluidData");
        if (data == null || Fluids.fromName(data.getString("type")) != tank.getTankType()) return false;

        int stored = Math.min(block.getCapacity(), Math.max(0, data.getInt("fill")));
        int amount = Math.min(stored, tank.getMaxFill() - tank.getFill());
        if (amount <= 0) return false;

        // Обрабатываем ровно одну бочку, сохраняя остаток жидкости и остальные NBT.
        ItemStack result = input.copy();
        result.setCount(1);
        if (amount == stored) {
            result.removeTagKey("FluidData");
        } else {
            result.getOrCreateTagElement("FluidData").putInt("fill", stored - amount);
        }

        // Не меняем вход и резервуар, пока не убедимся, что результат помещается.
        if (!handler.insertItem(out, result, true).isEmpty()) return false;
        handler.extractItem(in, 1, false);
        handler.insertItem(out, result, false);
        tank.setFill(tank.getFill() + amount);
        return true;
    }
}
