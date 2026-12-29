package com.hbm.items.block;

import com.hbm.render.item.EnergyNetworkItemRenderer;
import com.hbm.tileentity.IPersistentNBT;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.math.BigInteger;
import java.util.List;
import java.util.function.Consumer;

public final class EnergyNetworkItem extends BlockItem {
    public enum Shape {
        SUBSTATION("network/substation", 0.15F),
        PYLON("network/pylon", 0.145F),
        MEDIUM_PYLON("network/pylon_medium", 0.11F),
        AUTOCAL("network/autocal", 0.39F),
        ELEVATOR("machines/elevator", 0.26F),
        CONVEYOR_PRESS("machines/conveyor_press", 0.26F),
        DRAIN("machines/drain", 0.4F),
        REFUELER("machines/refueler", 0.76F),
        STORAGE_DRUM("machines/storage_drum", 0.76F),
        MISSILE_ASSEMBLY("machines/missile_assembly", 0.42F),
        FLOW_PUMP("network/flow_control_pump", 0.30F),
        SEPARATOR("network/network_separator", 0.26F),
        REDD("machines/fensu2", 0.078F),
        SOCKET("machines/battery_socket", 0.32F);

        public final String asset;
        public final float scale;

        Shape(String asset, float scale) {
            this.asset = asset;
            this.scale = scale;
        }
    }

    private final Shape shape;

    public EnergyNetworkItem(Block block, Properties properties, Shape shape) {
        super(block, properties);
        this.shape = shape;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new EnergyNetworkItemRenderer(shape);
                return renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (shape == Shape.SUBSTATION) tooltip.add(Component.translatable("hbm.substation.wiring"));
        if (shape == Shape.REDD && stack.hasTag()) {
            byte[] energy = stack.getTag().getCompound(IPersistentNBT.NBT_PERSISTENT_KEY).getByteArray("power");
            if (energy.length > 0) tooltip.add(Component.literal(new BigInteger(energy) + " HE"));
        }
    }
}
