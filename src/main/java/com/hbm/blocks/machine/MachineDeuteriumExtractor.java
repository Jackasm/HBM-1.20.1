package com.hbm.blocks.machine;

import com.hbm.blocks.ILookOverlay;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.machine.TileEntityDeuteriumExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class MachineDeuteriumExtractor extends BaseEntityBlock implements ILookOverlay {

    public MachineDeuteriumExtractor(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityDeuteriumExtractor(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModTileEntity.DEUTERIUM_EXTRACTOR.get(),
                (world, pos, blockState, extractor) -> extractor.tick());
    }

    @Override
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityDeuteriumExtractor extractor)) {
            return List.of();
        }
        return extractorSections(this, extractor);
    }

    static List<OverlaySection> extractorSections(net.minecraft.world.level.block.Block block,
                                                    TileEntityDeuteriumExtractor extractor) {
        OverlaySection section = new OverlaySection(OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new ItemStack(block));
        section.addLine(Component.translatable(block.getDescriptionId()));
        section.addLine(Component.literal(extractor.getPower() + " / " + extractor.getMaxPower() + " HE"));
        for (var tank : extractor.getAllTanks()) {
            section.addLine(tank.getTankType().getDescription().copy()
                    .append(": " + tank.getFill() + " / " + tank.getMaxFill() + " mB"));
        }
        return List.of(section);
    }
}
