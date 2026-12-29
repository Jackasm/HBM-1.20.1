package com.hbm.items.machine;

import com.hbm.render.item.GasFlareItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class MachineGasFlareItem extends BlockItem {
    public MachineGasFlareItem(Block block, Properties properties) { super(block, properties); }

    @Override
    public void appendHoverText(net.minecraft.world.item.@NotNull ItemStack stack, net.minecraft.world.level.Level level,
                                java.util.@NotNull List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.@NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(net.minecraft.network.chat.Component.translatable("flare.tooltip.description").withStyle(net.minecraft.ChatFormatting.GOLD));
        tooltip.add(net.minecraft.network.chat.Component.translatable("flare.tooltip.burn", net.minecraft.network.chat.Component.literal("10mB/t").withStyle(net.minecraft.ChatFormatting.RED)).withStyle(net.minecraft.ChatFormatting.GOLD));
        tooltip.add(net.minecraft.network.chat.Component.translatable("flare.tooltip.vent", net.minecraft.network.chat.Component.literal("50mB/t").withStyle(net.minecraft.ChatFormatting.RED)).withStyle(net.minecraft.ChatFormatting.GOLD));
        tooltip.add(net.minecraft.network.chat.Component.empty());
        tooltip.add(net.minecraft.network.chat.Component.translatable("flare.tooltip.efficiency").withStyle(net.minecraft.ChatFormatting.YELLOW));
        tooltip.add(net.minecraft.network.chat.Component.translatable("flare.tooltip.gas", net.minecraft.network.chat.Component.literal("20%").withStyle(net.minecraft.ChatFormatting.RED)).withStyle(net.minecraft.ChatFormatting.YELLOW));
        tooltip.add(net.minecraft.network.chat.Component.translatable("flare.tooltip.liquid", net.minecraft.network.chat.Component.literal("10%").withStyle(net.minecraft.ChatFormatting.RED)).withStyle(net.minecraft.ChatFormatting.YELLOW));
    }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private final GasFlareItemRenderer renderer = new GasFlareItemRenderer();
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return renderer; }
        });
    }
}
