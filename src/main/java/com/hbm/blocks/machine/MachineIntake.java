package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineIntake;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class MachineIntake extends BlockDummyable implements ILookOverlay {
    private static final int[][] PORTS = {
            {0, 0, 0, Direction.SOUTH.ordinal()},
            {1, 0, 0, Direction.SOUTH.ordinal()},
            {0, 0, -1, Direction.NORTH.ordinal()},
            {1, 0, -1, Direction.NORTH.ordinal()},
            {1, 0, 0, Direction.EAST.ordinal()},
            {1, 0, -1, Direction.EAST.ordinal()},
            {0, 0, 0, Direction.WEST.ordinal()},
            {0, 0, -1, Direction.WEST.ordinal()}
    };

    public MachineIntake(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{0, 0, 1, 0, 0, 1}; }
    @Override public int getZOffset() { return -1; }
    @Override protected int getPlacementLateralOffset() {
        return 1;
    }

    @Override public int[][] getAllPorts(Direction facing) { return PORTS; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityMachineIntake(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower().setFluid();
        return null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.MACHINE_INTAKE.get()) return null;
        return (world, pos, placed, tile) -> ((TileEntityMachineIntake) tile).tick();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineIntake intake)) return List.of();

        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new ItemStack(this));
        section.addLine(Component.translatable(getDescriptionId()).withStyle(ChatFormatting.GOLD));
        section.addLine(Component.translatable("hbm.intake.power", intake.getPower(), intake.getMaxPower())
                .withStyle(intake.getPower() >= TileEntityMachineIntake.POWER_PER_TICK
                        ? ChatFormatting.GREEN : ChatFormatting.RED));
        var air = intake.getAirTank();
        section.addLine(Component.literal(air.getTankType().getLocalizedName() + ": "
                + air.getFill() + "/" + air.getMaxFill() + " mB"));
        return List.of(section);
    }
}
