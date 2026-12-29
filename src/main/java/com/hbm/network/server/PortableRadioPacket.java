package com.hbm.network.server;

import com.hbm.items.tool.PortableRadioItem;
import com.hbm.network.PacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class PortableRadioPacket extends PacketBase {
    private final InteractionHand hand;
    private final String channel;

    public PortableRadioPacket(InteractionHand hand, String channel) {
        this.hand = hand;
        this.channel = channel;
    }

    public PortableRadioPacket(FriendlyByteBuf buf) {
        this(buf.readEnum(InteractionHand.class), buf.readUtf(PortableRadioItem.MAX_LENGTH));
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(hand);
        buf.writeUtf(channel, PortableRadioItem.MAX_LENGTH);
    }

    @Override
    public void process(Supplier<NetworkEvent.Context> context) {
        var player = context.get().getSender();
        if (player == null) return;
        var stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof PortableRadioItem) {
            stack.getOrCreateTag().putString(PortableRadioItem.CHANNEL, channel);
        }
    }
}
