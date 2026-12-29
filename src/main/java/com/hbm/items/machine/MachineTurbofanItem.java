package com.hbm.items.machine;

import com.hbm.render.item.TurbofanItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** Собственный блок-предмет турбины с OBJ-рендером в инвентаре и в руках. */
public class MachineTurbofanItem extends BlockItem {
    public MachineTurbofanItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level,
            java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.hbm.turbofan.efficiency").withStyle(net.minecraft.ChatFormatting.YELLOW));
        tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.hbm.turbofan.aviation")
                .withStyle(net.minecraft.ChatFormatting.YELLOW).append(net.minecraft.network.chat.Component.literal("100%").withStyle(net.minecraft.ChatFormatting.RED)));
    }

    @Override
    public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private TurbofanItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new TurbofanItemRenderer();
                return renderer;
            }
        });
    }
}
