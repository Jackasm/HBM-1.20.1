package com.hbm.blocks.machine;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityElectricHeater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class ElectricHeater extends BlockDummyable implements IToolable, ILookOverlay {
    public ElectricHeater(Properties properties) {
        super(properties);
    }

    @Override public int[] getDimensions() {
        return new int[]{0, 0, 1, 2, 1, 1};
    }

    @Override public int getZOffset() {
        return -2;
    }

    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][] {{0, 0, 2, Direction.SOUTH.get3DDataValue()}};
    }

    @Override public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isCore(state)) return new TileEntityElectricHeater(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setPower();
        return null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModTileEntity.ELECTRIC_HEATER.get()) return null;
        return (world, pos, current, entity) -> ((TileEntityElectricHeater) entity).tick();
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    @Override public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                                     float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER) return false;
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityElectricHeater heater)) return false;
        if (!level.isClientSide) heater.setSetting((heater.getSetting() + 1) % 11);
        return true;
    }

    @Override public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityElectricHeater heater)) return List.of();

        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new ItemStack(this));
        section.addLine(Component.translatable(getDescriptionId()));
        section.addLine(Component.translatable("hbm.electric_heater.setting", heater.getSetting()));
        if (heater.getSetting() == 0) {
            section.addLine(Component.translatable("hbm.electric_heater.off_hint"));
        }
        section.addLine(Component.literal(heater.getHeatStored() + " TU"));
        section.addLine(Component.literal(heater.getConsumption() + " HE/t → " + heater.getHeatGeneration() + " TU/t"));
        return List.of(section);
    }
}
