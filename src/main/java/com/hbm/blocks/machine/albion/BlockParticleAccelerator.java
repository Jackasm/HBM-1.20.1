package com.hbm.blocks.machine.albion;

import com.hbm.blocks.BlockDummyable;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.albion.*;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

/**
 * Shared multiblock geometry for the six accelerator modules.
 * Ports are local coordinates; BlockDummyable rotates them into world space.
 */
public class BlockParticleAccelerator extends BlockDummyable implements com.hbm.api.block.IToolable {

    public enum Module {
        BEAMLINE(0, 0, 0, 1),
        SOURCE(1, 1, 1, 4),
        RFC(1, 1, 1, 4),
        QUADRUPOLE(1, 1, 1, 1),
        DIPOLE(1, 1, 1, 1),
        DETECTOR(2, 2, 2, 4);

        private final int height, vertical, lateral, longitudinal;

        Module(int height, int vertical, int lateral, int longitudinal) {
            this.height = height;
            this.vertical = vertical;
            this.lateral = lateral;
            this.longitudinal = longitudinal;
        }
    }

    private final Module module;

    public BlockParticleAccelerator(Properties properties, Module module) {
        super(properties);
        this.module = module;
    }

    public final Module getModule() {
        return module;
    }

    @Override
    public final int[] getDimensions() {
        return new int[] {module.vertical, module.vertical, module.lateral,
                module.lateral, module.longitudinal, module.longitudinal};
    }

    @Override
    public final int getZOffset() {
        // Facing-aligned depth is dimensions[2..3]; the beam runs across
        // the local X axis (dimensions[4..5]). Place from the near edge.
        return -module.lateral;
    }

    @Override
    public final int getHeightOffset() {
        return module.height;
    }

    private static int[] port(int x, int y, int z, Direction side) {
        return new int[] {x, y, z, side.get3DDataValue()};
    }

    @Override
    public final int[][] getAllPorts(Direction facing) {
        return switch (module) {
            case BEAMLINE -> new int[0][];
            case SOURCE -> new int[][] {
                port(4, 0, 0, Direction.EAST),
                port(0, 0, 1, Direction.SOUTH),
                port(2, 0, 1, Direction.SOUTH),
                port(-2, 0, 1, Direction.SOUTH),
                port(0, 0, -1, Direction.NORTH),
                port(2, 0, -1, Direction.NORTH),
                port(-2, 0, -1, Direction.NORTH),
                port(0, -1, 0, Direction.DOWN),
                port(2, -1, 0, Direction.DOWN),
                port(-2, -1, 0, Direction.DOWN)
            };
            case RFC -> new int[][] {
                port(3, 1, 0, Direction.UP), port(-3, 1, 0, Direction.UP),
                port(0, 1, 0, Direction.UP), port(3, -1, 0, Direction.DOWN),
                port(-3, -1, 0, Direction.DOWN), port(0, -1, 0, Direction.DOWN)
            };
            case QUADRUPOLE -> new int[][] {
                port(0, 0, 1, Direction.SOUTH), port(0, 0, -1, Direction.NORTH),
                port(0, 1, 0, Direction.UP), port(0, -1, 0, Direction.DOWN)
            };
            case DIPOLE -> new int[][] {
                port(1, -1, 0, Direction.DOWN), port(-1, -1, 0, Direction.DOWN),
                port(0, -1, 1, Direction.DOWN), port(0, -1, -1, Direction.DOWN),
                port(1, 1, 0, Direction.UP), port(-1, 1, 0, Direction.UP),
                port(0, 1, 1, Direction.UP), port(0, 1, -1, Direction.UP)
            };
            case DETECTOR -> new int[][] {
                port(-4, 0, 0, Direction.WEST), port(-4, 1, 0, Direction.WEST),
                port(-4, -1, 0, Direction.WEST), port(-4, 0, 1, Direction.WEST),
                port(-4, 0, -1, Direction.WEST)
            };
        };
    }

    @Override @Nullable
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) {
            return switch (module) {
                case BEAMLINE -> new TileEntityPABeamline(ModTileEntity.PA_BEAMLINE.get(), pos, state);
                case SOURCE -> new TileEntityPASource(ModTileEntity.PA_SOURCE.get(), pos, state);
                case RFC -> new TileEntityPARFC(ModTileEntity.PA_RFC.get(), pos, state);
                case QUADRUPOLE -> new TileEntityPAQuadrupole(ModTileEntity.PA_QUADRUPOLE.get(), pos, state);
                case DIPOLE -> new TileEntityPADipole(ModTileEntity.PA_DIPOLE.get(), pos, state);
                case DETECTOR -> new TileEntityPADetector(ModTileEntity.PA_DETECTOR.get(), pos, state);
            };
        }
        if (isExtra(state) && module != Module.BEAMLINE) {
            TileEntityProxyCombo proxy = new TileEntityProxyCombo(pos, state).setPower().setFluid();
            if (module == Module.SOURCE || module == Module.DETECTOR) proxy.setInventory();
            return proxy;
        }
        return null;
    }

    @Override @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
            @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (!isCore(state)) return null;
        return (world, pos, s, entity) -> {
            if (entity instanceof TileEntityPABeamline tile) tile.tick();
            else if (entity instanceof TileEntityPASource tile) tile.tick();
            else if (entity instanceof TileEntityPARFC tile) tile.tick();
            else if (entity instanceof TileEntityPAQuadrupole tile) tile.tick();
            else if (entity instanceof TileEntityPADipole tile) tile.tick();
            else if (entity instanceof TileEntityPADetector tile) tile.tick();
        };
    }

    @Override
    public boolean onScrew(Level world, Player player, BlockPos pos, Direction side,
                           float fX, float fY, float fZ, ToolType tool) {
        if (module != Module.BEAMLINE || tool != ToolType.SCREWDRIVER) return false;
        if (!world.isClientSide) {
            BlockPos core = findCore(world, pos);
            if (core == null || !(world.getBlockEntity(core) instanceof TileEntityPABeamline tile)) return false;
            tile.toggleWindow();
        }
        return true;
    }

    @Override
    protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        BlockEntity entity = level.getBlockEntity(pos);
        net.minecraftforge.items.ItemStackHandler inv = null;
        if (entity instanceof TileEntityPASource tile) inv = tile.getInventory();
        else if (entity instanceof TileEntityPARFC tile) inv = tile.getInventory();
        else if (entity instanceof TileEntityPAQuadrupole tile) inv = tile.getInventory();
        else if (entity instanceof TileEntityPADipole tile) inv = tile.getInventory();
        else if (entity instanceof TileEntityPADetector tile) inv = tile.getInventory();
        if (inv == null) return;
        for (int i = 0; i < inv.getSlots(); i++) {
            var stack = inv.getStackInSlot(i).copy();
            inv.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
            if (!stack.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }
}
