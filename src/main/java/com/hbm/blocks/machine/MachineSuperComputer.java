package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityMachineSuperComputer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** SAL-9000: original five-region multiblock. */
public class MachineSuperComputer extends BlockDummyable implements ILookOverlay {
    public MachineSuperComputer(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{5, 0, 3, 3, 3, 3}; }
    @Override public int getZOffset() { return -8; }
    @Override public int[][] getAllDimensions() {
        return new int[][]{
            getDimensions(),
            {6, -6, 3, 3, 1, 1},
            {6, -6, 1, 1, 3, 3},
            {7, -7, 1, 1, 1, 1},
            {2, 0, 8, -3, 1, 1}
        };
    }

    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][]{
            {0, 0, -8, Direction.NORTH.get3DDataValue()},
            {1, 0, -7, Direction.EAST.get3DDataValue()},
            {-1, 0, -7, Direction.WEST.get3DDataValue()},
            {1, 0, -5, Direction.EAST.get3DDataValue()},
            {-1, 0, -5, Direction.WEST.get3DDataValue()}
        };
    }

    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setPower().setFluid();
        if (isCore(state)) return new TileEntityMachineSuperComputer(pos, state);
        return null;
    }
    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.MACHINE_SUPERCOMPUTER.get()) {
            return (lvl, pos, st, be) -> {
                if (be instanceof TileEntityMachineSuperComputer computer) computer.tick();
            };
        }
        return null;
    }
    @Override public List<OverlaySection> getSections(net.minecraft.world.level.Level level,
            BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineSuperComputer computer)) return sections;
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(computer.power + " / " + computer.maxPower + " HE"));
        for (int i = 0; i < computer.inputTanks.length; i++) {
            var tank = computer.inputTanks[i];
            lines.add(Component.literal("-> " + tank.getTankType().getLocalizedName()
                    + ": " + tank.getFill() + "/" + tank.getMaxFill() + " mB"));
        }
        var output = computer.outputTanks[0];
        lines.add(Component.literal("<- " + output.getTankType().getLocalizedName()
                + ": " + output.getFill() + "/" + output.getMaxFill() + " mB"));
        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        ILookOverlay.printGeneric(section, Component.translatable(getDescriptionId()).getString(), 0xffff00, lines);
        sections.add(section);
        return sections;
    }
    @Override public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand,
            @NotNull BlockHitResult hit) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineSuperComputer computer))
            return InteractionResult.PASS;
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            openMachineScreen(serverPlayer, computer, core);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                .noOcclusion().requiresCorrectToolForDrops();
    }
}
