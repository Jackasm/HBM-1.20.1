package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityDeuteriumExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class DeuteriumTower extends BlockDummyable implements ILookOverlay {

    public DeuteriumTower(Properties properties) {
        super(properties);
    }

    @Override public int getZOffset() { return 0; }
    @Override public int[] getDimensions() { return new int[]{9, 0, 1, 0, 0, 1}; }

    @Override
    public int[][] getAllPorts(Direction facing) {
        return new int[][]{
                {0, 0, 0, Direction.SOUTH.ordinal()}, {-1, 0, 0, Direction.SOUTH.ordinal()},
                {0, 0, -1, Direction.NORTH.ordinal()}, {-1, 0, -1, Direction.NORTH.ordinal()},
                {0, 0, 0, Direction.EAST.ordinal()}, {0, 0, -1, Direction.EAST.ordinal()},
                {-1, 0, 0, Direction.WEST.ordinal()}, {-1, 0, -1, Direction.WEST.ordinal()}
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) {
            return TileEntityDeuteriumExtractor.createTower(pos, state);
        }
        if (isExtra(state)) {
            return new TileEntityProxyCombo(pos, state).setPower().setFluid();
        }
        return null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.DEUTERIUM_TOWER.get()) {
            return null;
        }
        return (world, pos, blockState, entity) -> ((TileEntityDeuteriumExtractor) entity).tick();
    }

    @Override
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityDeuteriumExtractor extractor)) {
            return List.of();
        }
        return MachineDeuteriumExtractor.extractorSections(this, extractor);
    }
}
