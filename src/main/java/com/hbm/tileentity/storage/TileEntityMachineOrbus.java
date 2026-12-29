package com.hbm.tileentity.storage;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.util.Library.PosDir;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.util.List;

public class TileEntityMachineOrbus extends TileEntityBarrel implements com.hbm.tileentity.IPersistentNBT {
    public TileEntityMachineOrbus(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_ORBUS.get(), pos, state, 512000);
    }

    @Override public Component getDisplayName() {
        return Component.translatable("container.orbus");
    }

    @Override public long getReceiverSpeed(FluidTypeHBM type, int pressure) {
        return mode == 0 || mode == 1 ? Math.max(1000, (tank.getMaxFill() - tank.getFill()) / 100) : 0;
    }

    @Override public long getProviderSpeed(FluidTypeHBM type, int pressure) {
        return mode == 1 || mode == 2 ? Math.max(1000, tank.getFill() / 100) : 0;
    }

    @Override public void checkFluidInteraction() {}

    @Override protected List<PosDir> getConPos() {
        BlockState state = getBlockState();
        if (state.getBlock() instanceof BlockDummyable block) {
            return block.getPortConnections(worldPosition, state.getValue(BlockDummyable.FACING));
        }
        return List.of();
    }

    @Override public void writeNBT(net.minecraft.nbt.CompoundTag nbt) {
        tank.writeToNBT(nbt, "tank");
    }

    @Override public void readNBT(net.minecraft.nbt.CompoundTag nbt) {
        if (nbt.contains("tank")) tank.readFromNBT(nbt, "tank");
        setChanged();
    }

    @Override public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-2, 0, -2), worldPosition.offset(3, 5, 3));
    }
}
