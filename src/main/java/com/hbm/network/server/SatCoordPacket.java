package com.hbm.network.server;

import com.hbm.items.tool.ItemSatInterface;
import com.hbm.network.PacketBase;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SatCoordPacket extends PacketBase {
    private final InteractionHand hand;
    private final int frequency;
    private final BlockPos target;

    public SatCoordPacket(InteractionHand hand, int frequency, BlockPos target) {
        this.hand = hand;
        this.frequency = frequency;
        this.target = target;
    }

    public SatCoordPacket(FriendlyByteBuf buf) {
        this(buf.readEnum(InteractionHand.class), buf.readInt(), buf.readBlockPos());
    }

    @Override public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(hand);
        buf.writeInt(frequency);
        buf.writeBlockPos(target);
    }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        var player = context.get().getSender();
        if (player != null) ItemSatInterface.sendCoordinates(player, hand, frequency, target);
    }
}
