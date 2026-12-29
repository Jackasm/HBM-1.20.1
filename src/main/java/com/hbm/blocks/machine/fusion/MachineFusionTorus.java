package com.hbm.blocks.machine.fusion;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;

public final class MachineFusionTorus extends FusionTorusStructure {
    public MachineFusionTorus(Properties properties) { super(properties); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityFusionTorus(ModTileEntity.FUSION_TORUS.get(), pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower().setFluid().setInventory();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (world, pos, s, entity) -> {
            if (entity instanceof TileEntityFusionTorus torus) torus.tick();
        };
    }

    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) return;
        if (!(level.getBlockEntity(pos) instanceof TileEntityFusionTorus torus)) return;
        var inv = torus.getInventory();
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i).copy();
            inv.setStackInSlot(i, ItemStack.EMPTY);
            if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }
}
