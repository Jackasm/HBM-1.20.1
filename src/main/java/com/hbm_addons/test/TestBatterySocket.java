package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.MachineBatterySocket;
import com.hbm.items.ModItems;
import com.hbm.tileentity.storage.BatterySocketStorage;
import com.hbm.tileentity.storage.TileEntityBatterySocket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

final class TestBatterySocket {
    private TestBatterySocket() {}

    static TileEntityBatterySocket place(ServerLevel level, BlockPos pos, Direction facing, long charge, int mode) {
        var block = (MachineBatterySocket) ModBlocks.MACHINE_BATTERY_SOCKET.get();
        // Мир стенда переживает прогоны: чистим форму от прошлых ячеек/прокси,
        // иначе checkRequirement видит занятую клетку и сокет не ставится.
        for (BlockPos filled : block.getFilledPositions(pos, facing)) level.removeBlock(filled, false);
        level.removeBlock(pos, false);
        if (!block.placeMultiblock(level, pos, facing)) {
            throw new IllegalStateException("Battery socket placement blocked at " + pos);
        }
        level.setBlockAndUpdate(pos, block.getCoreState(facing));
        if (!(level.getBlockEntity(pos) instanceof TileEntityBatterySocket socket)) {
            throw new IllegalStateException("Battery socket missing at " + pos);
        }
        socket.getStorage().setStackInSlot(0, new ItemStack(ModItems.BATTERY_PACK_BATTERY_LITHIUM.get()));
        socket.setPower(charge);
        var tag = socket.saveWithoutMetadata();
        tag.putInt("redLow", mode);
        tag.putInt("redHigh", mode);
        socket.load(tag);
        socket.tick();
        return socket;
    }

    static TileEntityBatterySocket source(ServerLevel level, BlockPos pos, Direction facing, long charge) {
        return place(level, pos, facing, charge, BatterySocketStorage.OUTPUT);
    }

    static TileEntityBatterySocket receiver(ServerLevel level, BlockPos pos, Direction facing) {
        return place(level, pos, facing, 0, BatterySocketStorage.INPUT);
    }
}
