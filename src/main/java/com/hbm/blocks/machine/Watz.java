package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityWatz;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Сформированный ярус WATZ; создаётся только из проверенной структуры. */
public final class Watz extends BlockDummyable {
    public Watz(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{2, 0, 3, 3, 3, 3}; }
    @Override public int getZOffset() { return 0; }

    @Override
    public Set<BlockPos> getFilledPositions(BlockPos core, Direction facing) {
        Set<BlockPos> positions = new LinkedHashSet<>(WatzStructure.layout(core).keySet());
        positions.remove(core);
        return positions;
    }

    @Override
    public int[][] getAllPorts(Direction facing) {
        int down = Direction.DOWN.get3DDataValue(), up = Direction.UP.get3DDataValue();
        return new int[][] {
                {2, 0, 0, down}, {-2, 0, 0, down}, {0, 0, 2, down}, {0, 0, -2, down},
                {2, 2, 0, up}, {-2, 2, 0, up}, {0, 2, 2, up}, {0, 2, -2, up},
                {0, 2, 0, up}, {0, 0, 0, down}
        };
    }

    @Override public RenderShape getRenderShape(BlockState state) {
        return isCore(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityWatz(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setFluid();
        return null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModTileEntity.WATZ.get()) return null;
        return (world, pos, placed, tile) -> ((TileEntityWatz) tile).tick();
    }

    @Override
    protected void fillSpace(LevelAccessor level, BlockPos original, BlockPos core, Direction facing) {
        boolean previous = safeRem;
        setSafeRem(true);
        try {
            var ports = getPortPositions(core, facing);
            for (BlockPos pos : getFilledPositions(core, facing)) {
                // Каждая заглушка ведёт к ядру по пути внутри яруса.
                Direction away = pos.getY() > core.getY() ? Direction.UP
                        : pos.getX() < core.getX() ? Direction.WEST
                        : pos.getX() > core.getX() ? Direction.EAST
                        : pos.getZ() < core.getZ() ? Direction.NORTH : Direction.SOUTH;
                BlockState state = ports.contains(pos) ? getExtraState(away) : getDummyState(away);
                level.setBlock(pos, state, 3);
            }
            for (BlockPos port : ports) {
                if (!port.equals(core) && level.getBlockEntity(port) instanceof TileEntityProxyCombo proxy) proxy.setExtra(true);
            }
        } finally {
            setSafeRem(previous);
        }
    }

    public boolean form(Level level, BlockPos core) {
        if (level.isClientSide) return false;
        for (var entry : WatzStructure.layout(core).entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.hasChunkAt(pos) || level.isOutsideBuildHeight(pos)) return false;
            var expected = switch (entry.getValue()) {
                case CORE -> ModBlocks.STRUCT_WATZ_CORE.get();
                case CHAMBER -> ModBlocks.WATZ_ELEMENT.get();
                case COOLER -> ModBlocks.WATZ_COOLER.get();
                case RIVETED_CASING -> ModBlocks.WATZ_END_BOLTED.get();
            };
            if (!level.getBlockState(pos).is(expected)) return false;
        }
        if (!level.setBlockAndUpdate(core, getCoreState(Direction.NORTH))) return false;
        fillSpace(level, core, core, Direction.NORTH);
        return true;
    }

    @Override
    protected void removeAllDummies(Level level, BlockPos core, Direction facing) {
        boolean previous = safeRem;
        setSafeRem(true);
        try {
            for (BlockPos pos : getFilledPositions(core, facing)) {
                if (level.getBlockState(pos).is(this)) {
                    level.removeBlock(pos, false);
                    level.removeBlockEntity(pos);
                }
            }
        } finally {
            setSafeRem(previous);
        }
    }

    @Override
    public List<ItemStack> getMachineDrops(Level level, BlockPos core, BlockState state, BlockEntity be) {
        List<ItemStack> result = new ArrayList<>();
        result.add(new ItemStack(ModBlocks.STRUCT_WATZ_CORE.get()));
        result.add(new ItemStack(ModBlocks.WATZ_ELEMENT.get(), 36));
        result.add(new ItemStack(ModBlocks.WATZ_COOLER.get(), 26));
        result.add(new ItemStack(ModBlocks.WATZ_END.get(), 48));
        for (int i = 0; i < 3; i++) result.add(new ItemStack(ModItems.BOLT_DURA_STEEL.get(), 64));
        return result;
    }
}
