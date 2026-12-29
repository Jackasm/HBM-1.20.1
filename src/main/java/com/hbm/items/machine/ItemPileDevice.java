package com.hbm.items.machine;

import com.hbm.blocks.machine.pile.PileDeviceKind;
import com.hbm.render.item.PileDeviceItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Отдельный BlockItem каждого устройства вместо метаданных 1.7.10. */
public class ItemPileDevice extends BlockItem {
    private final PileDeviceKind kind;

    public ItemPileDevice(Block block, PileDeviceKind kind, Properties properties) {
        super(block, properties);
        this.kind = kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        lines.add(Component.translatable("hbm.pile.device." + kind.getSerializedName() + ".desc")
                .withStyle(ChatFormatting.YELLOW));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private PileDeviceItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new PileDeviceItemRenderer(kind);
                return renderer;
            }
        });
    }
}
