package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityCondenserPowered;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Original 7x7 powered condenser multiblock; ADR-0035 placement uses a forward offset. */
public class MachineCondenserPowered extends BlockDummyable implements ILookOverlay {
    public MachineCondenserPowered(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{2, 0, 1, 1, 3, 3}; }

    /**
     * Footprint is 7 blocks wide and 3 blocks deep. The placement cell must
     * remain inside that footprint; offset 3 would leave a disconnected click.
     */
    @Override public int getZOffset() { return -1; }

    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][]{
            {3, 1, 0, Direction.EAST.get3DDataValue()},
            {-3, 1, 0, Direction.WEST.get3DDataValue()},
            {1, 1, 1, Direction.SOUTH.get3DDataValue()},
            {-1, 1, 1, Direction.SOUTH.get3DDataValue()},
            {1, 1, -1, Direction.NORTH.get3DDataValue()},
            {-1, 1, -1, Direction.NORTH.get3DDataValue()}
        };
    }

    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityCondenserPowered(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setFluid().setPower();
        return null;
    }

    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.CONDENSER_POWERED.get()) {
            return (lvl, pos, st, be) -> {
                if (be instanceof TileEntityCondenserPowered condenser) condenser.tick();
            };
        }
        return null;
    }

    @Override public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();
        BlockPos core = findCore(level, pos);
        if (core == null) return sections;
        if (!(level.getBlockEntity(core) instanceof TileEntityCondenserPowered condenser)) return sections;
        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new net.minecraft.world.item.ItemStack(this));
        section.addLine(Component.translatable(getDescriptionId()).withStyle(s -> s.withColor(0xFFFF00)));
        section.addLine(Component.literal(condenser.power + " HE / " + condenser.getMaxPower() + " HE"));
        for (int i = 0; i < condenser.tanks.length; i++) {
            String arrow = i == 0 ? "§c<- " : "§a-> ";
            section.addLine(Component.literal(arrow + "§r" +
                    condenser.tanks[i].getTankType().getLocalizedName() + ": " +
                    condenser.tanks[i].getFill() + "/" + condenser.tanks[i].getMaxFill() + "mB"));
        }
        sections.add(section);
        return sections;
    }
}
