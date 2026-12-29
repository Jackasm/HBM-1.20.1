package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityMachineIndustrialTurbine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Индустриальная турбина: мультиблок из 1.7.10 ({@code MachineIndustrialTurbine}).
 * Размеры, offset и порты перенесены из эталонного {@code fillSpace}.
 */
public class MachineIndustrialTurbine extends BlockDummyable implements com.hbm.blocks.ILookOverlay {

    public MachineIndustrialTurbine(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineIndustrialTurbine(pos, state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_INDUSTRIAL_TURBINE.get()) {
            return (lvl, pos, st, tile) -> ((TileEntityMachineIndustrialTurbine) tile).tick();
        }
        return null;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                          @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos core = findCore(level, pos);
        if (core == null) return InteractionResult.PASS;
        BlockEntity be = level.getBlockEntity(core);
        if (be instanceof TileEntityMachineIndustrialTurbine turbine) {
            // Original lever position: three blocks forward and one up from core.
            Direction facing = level.getBlockState(core).getValue(FACING);
            BlockPos leverPos = core.relative(facing.getCounterClockWise(), 3).above();
            if (pos.equals(leverPos) && !player.isShiftKeyDown()) {
                if (turbine.onLeverPull()) {
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                            net.minecraft.sounds.SoundSource.BLOCKS, 1.5F, 1.0F);
                } else {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "Cannot change compressor setting while operational!"), true);
                }
                return InteractionResult.CONSUME;
            }
            // Original industrial turbine has no inventory GUI; data is in the look overlay.
            return InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }


    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public java.util.List<com.hbm.render.overlay.OverlaySection> getSections(
            Level level, BlockPos pos, com.hbm.render.overlay.OverlayContext context) {
        java.util.List<com.hbm.render.overlay.OverlaySection> sections = new java.util.ArrayList<>();
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineIndustrialTurbine turbine))
            return sections;
        var section = new com.hbm.render.overlay.OverlaySection(
                com.hbm.render.overlay.OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new net.minecraft.world.item.ItemStack(this));
        section.addLine(net.minecraft.network.chat.Component.translatable(getDescriptionId()));
        var input = turbine.tanks[0];
        var output = turbine.tanks[1];
        section.addLine(net.minecraft.network.chat.Component.literal("§a-> §r"
                + input.getTankType().getLocalizedName() + ": "
                + input.getFill() + "/" + input.getMaxFill() + "mB"));
        section.addLine(net.minecraft.network.chat.Component.literal("§c<- §r"
                + output.getTankType().getLocalizedName() + ": "
                + output.getFill() + "/" + output.getMaxFill() + "mB"));
        section.addLine(net.minecraft.network.chat.Component.literal("§c<- §f"
                + turbine.powerBuffer + " HE (" + Math.round(turbine.spin * 100D) + "%)"));
        sections.add(section);
        return sections;
    }

    @Override
    public int[] getDimensions() {
        return new int[]{2, 0, 1, 1, 3, 3};
    }

    @Override
    public int getZOffset() {
        return -1;
    }

    /**
     * Seven original ports (SOUTH reference): six fluid connections at the
     * two steam manifolds and one electrical connection on the rear housing.
     * BlockDummyable rotates these positions and outward faces.
     */
    @Override
    public int[][] getAllPorts(Direction dir) {
        return new int[][] {
                {3, 0, 1, Direction.SOUTH.get3DDataValue()},
                {-1, 0, 1, Direction.SOUTH.get3DDataValue()},
                {3, 0, -1, Direction.NORTH.get3DDataValue()},
                {-1, 0, -1, Direction.NORTH.get3DDataValue()},
                {3, 2, 0, Direction.UP.get3DDataValue()},
                {-1, 2, 0, Direction.UP.get3DDataValue()},
                {-3, 1, 0, Direction.WEST.get3DDataValue()}
        };
    }

    /** Fluid ports only; the seventh port is reserved for HE cables. */
    public java.util.List<com.hbm.util.Library.PosDir> getFluidPortConnections(BlockPos core, Direction facing) {
        java.util.List<com.hbm.util.Library.PosDir> all = getPortConnections(core, facing);
        return all.subList(0, 6);
    }

    /** Original rear electrical port, not a steam connection. */
    public com.hbm.util.Library.PosDir getPowerPortConnection(BlockPos core, Direction facing) {
        return getPortConnections(core, facing).get(6);
    }

    public static Properties createProperties() {
        return Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 10.0F)
                .noOcclusion();
    }
}
