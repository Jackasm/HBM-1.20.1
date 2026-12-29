package com.hbm.blocks.machine;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.ArrayList;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityTowerLarge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineTowerLarge extends BlockDummyable implements ILookOverlay {
    public MachineTowerLarge(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{12,0,4,4,4,4}; }
    @Override public int getZOffset() { return -4; }
    /** Twelve fluid ports matching the original TilePortShapes.bigTower layout. */
    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][]{
            {-3,0,-4,Direction.NORTH.get3DDataValue()},
            {0,0,-4,Direction.NORTH.get3DDataValue()},
            {3,0,-4,Direction.NORTH.get3DDataValue()},
            {4,0,-3,Direction.EAST.get3DDataValue()},
            {4,0,0,Direction.EAST.get3DDataValue()},
            {4,0,3,Direction.EAST.get3DDataValue()},
            {-3,0,4,Direction.SOUTH.get3DDataValue()},
            {0,0,4,Direction.SOUTH.get3DDataValue()},
            {3,0,4,Direction.SOUTH.get3DDataValue()},
            {-4,0,-3,Direction.WEST.get3DDataValue()},
            {-4,0,0,Direction.WEST.get3DDataValue()},
            {-4,0,3,Direction.WEST.get3DDataValue()}
        };
    }
    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) { return RenderShape.INVISIBLE; }
    @Override @Nullable public BlockEntity newBlockEntity(@NotNull BlockPos pos,@NotNull BlockState state) {
        if (isCore(state)) return new TileEntityTowerLarge(pos,state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos,state).setFluid();
        return null;
    }
    @Override @Nullable public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            @NotNull Level level,@NotNull BlockState state,@NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.TOWER_LARGE.get())
            return (lvl,pos,st,tile) -> { if(tile instanceof TileEntityTowerLarge tower) tower.tick(); };
        return null;
    }

    @Override public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityTowerLarge tower)) return sections;
        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new net.minecraft.world.item.ItemStack(this));
        section.addLine(Component.translatable(getDescriptionId()).withStyle(s -> s.withColor(0xFFFF00)));
        for (int i = 0; i < tower.tanks.length; i++) {
            String arrow = i == 0 ? "§c<- " : "§a-> ";
            section.addLine(Component.literal(arrow + "§r" +
                    tower.tanks[i].getTankType().getLocalizedName() + ": " +
                    tower.tanks[i].getFill() + "/" + tower.tanks[i].getMaxFill() + "mB"));
        }
        sections.add(section);
        return sections;
    }
}
