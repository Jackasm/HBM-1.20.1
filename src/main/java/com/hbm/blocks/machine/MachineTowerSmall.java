package com.hbm.blocks.machine;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.ArrayList;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityTowerSmall;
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

public class MachineTowerSmall extends BlockDummyable implements ILookOverlay {
    public MachineTowerSmall(Properties properties) { super(properties); }
    @Override public int[] getDimensions() { return new int[]{18,0,2,2,2,2}; }
    @Override public int getZOffset() { return -2; }
    @Override public int[][] getAllPorts(Direction facing) {
        return new int[][]{
            {2,0,0,Direction.EAST.get3DDataValue()},
            {-2,0,0,Direction.WEST.get3DDataValue()},
            {0,0,-2,Direction.NORTH.get3DDataValue()},
            {0,0,2,Direction.SOUTH.get3DDataValue()}
        };
    }
    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) { return RenderShape.INVISIBLE; }
    @Override @Nullable public BlockEntity newBlockEntity(@NotNull BlockPos pos,@NotNull BlockState state) {
        if (isCore(state)) return new TileEntityTowerSmall(pos,state);
        if (isExtra(state)) return new com.hbm.tileentity.TileEntityProxyCombo(pos,state).setFluid();
        return null;
    }
    @Override @Nullable public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            @NotNull Level level,@NotNull BlockState state,@NotNull BlockEntityType<T> type) {
        if (type == ModTileEntity.TOWER_SMALL.get())
            return (lvl,pos,st,tile) -> { if(tile instanceof TileEntityTowerSmall tower) tower.tick(); };
        return null;
    }

    @Override public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        List<OverlaySection> sections = new ArrayList<>();
        BlockPos core = findCore(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityTowerSmall tower)) return sections;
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
