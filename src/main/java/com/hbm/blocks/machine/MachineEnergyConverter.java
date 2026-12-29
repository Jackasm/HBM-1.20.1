package com.hbm.blocks.machine;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityEnergyConverter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineEnergyConverter extends BaseEntityBlock {
    private final boolean exportsForgeEnergy;

    public MachineEnergyConverter(Properties properties, boolean exportsForgeEnergy) {
        super(properties);
        this.exportsForgeEnergy = exportsForgeEnergy;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return exportsForgeEnergy ? new TileEntityEnergyConverter.HeToFe(pos, state)
                : new TileEntityEnergyConverter.FeToHe(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return exportsForgeEnergy
                ? createTickerHelper(type, ModTileEntity.CONVERTER_HE_RF.get(), (world, pos, block, converter) -> converter.tick())
                : createTickerHelper(type, ModTileEntity.CONVERTER_RF_HE.get(), (world, pos, block, converter) -> converter.tick());
    }
}
