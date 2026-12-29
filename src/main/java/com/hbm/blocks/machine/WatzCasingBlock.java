package com.hbm.blocks.machine;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.ILookOverlay;
import com.hbm.items.ModToolItems;
import com.hbm.render.overlay.OverlayContext;
import com.hbm.render.overlay.OverlaySection;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import com.hbm.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Заклёпывание элемента корпуса WATZ четырьмя болтами. */
public final class WatzCasingBlock extends Block implements IToolable, ILookOverlay {
    private static final int REQUIRED_BOLTS = 4;
    public WatzCasingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float fX, float fY, float fZ, ToolType tool) {
        if (tool != ToolType.BOLT || player == null || !level.getBlockState(pos).is(this)) return false;
        var inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(ModItems.BOLT_DURA_STEEL.get())) count += stack.getCount();
        }
        if (count < REQUIRED_BOLTS) return false;
        if (level.isClientSide) return true;
        if (!level.setBlockAndUpdate(pos, ModBlocks.WATZ_END_BOLTED.get().defaultBlockState())) return false;
        {
            int remaining = REQUIRED_BOLTS;
            for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!stack.is(ModItems.BOLT_DURA_STEEL.get())) continue;
                int consumed = Math.min(remaining, stack.getCount());
                stack.shrink(consumed);
                remaining -= consumed;
            }
            inventory.setChanged();
        }
        return true;
    }
    @Override
    @OnlyIn(Dist.CLIENT)
    public List<OverlaySection> getSections(Level level, BlockPos pos, OverlayContext context) {
        Player player = context.mc().player;
        if (player == null || !level.getBlockState(pos).is(this)
                || !player.getMainHandItem().is(ModToolItems.BOLTGUN.get())) return List.of();
        OverlaySection section = new OverlaySection(OverlaySection.Type.CUSTOM);
        section.addLine(Component.translatable(getDescriptionId()).withStyle(ChatFormatting.YELLOW));
        section.addLine(Component.translatableWithFallback("gui.hbm.tooling.requires", "Requires:").withStyle(ChatFormatting.GOLD));
        section.addLine(Component.literal("- ").append(new ItemStack(ModToolItems.BOLTGUN.get()).getHoverName()).withStyle(ChatFormatting.BLUE));
        section.addLine(Component.literal("- ").append(new ItemStack(ModItems.BOLT_DURA_STEEL.get()).getHoverName())
                .append(" x" + REQUIRED_BOLTS).withStyle(ChatFormatting.WHITE));
        return List.of(section);
    }
}
