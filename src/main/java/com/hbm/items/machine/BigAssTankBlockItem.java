package com.hbm.items.machine;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import java.util.List;

public class BigAssTankBlockItem extends BlockItem {
    public BigAssTankBlockItem(Block block, Properties properties) { super(block, properties); }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private final com.hbm.render.item.BigAssTankItemRenderer renderer = new com.hbm.render.item.BigAssTankItemRenderer();
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() { return renderer; }
        });
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        var tag = stack.getTag();
        tooltip.add(Component.literal("Capacity: 16,000,000mB").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Can store hot fluids").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("Can store highly corrosive fluids").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("Cannot store antimatter").withStyle(ChatFormatting.YELLOW));
        if (tag == null || !tag.contains("tank_fill")) return;
        var tank = new FluidTankHBM(Fluids.NONE.get(), 16_000_000);
        tank.readFromNBT(tag, "tank");
        tooltip.add(Component.literal(tank.getFill() + "/" + tank.getMaxFill() + "mB ")
                .append(tank.getTankType().getDescription()).withStyle(ChatFormatting.YELLOW));
    }
}
