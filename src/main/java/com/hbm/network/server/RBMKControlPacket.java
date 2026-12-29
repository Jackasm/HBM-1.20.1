package com.hbm.network.server;

import com.hbm.inventory.container.ContainerRBMKControl;
import com.hbm.network.PacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class RBMKControlPacket extends PacketBase implements PacketBase.DecodablePacket {
    private int containerId;
    private int action;

    public RBMKControlPacket() {}

    public RBMKControlPacket(int containerId, int action) {
        this.containerId = containerId;
        this.action = action;
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(containerId);
        buffer.writeVarInt(action);
    }

    @Override
    public PacketBase decode(FriendlyByteBuf buffer) {
        containerId = buffer.readVarInt();
        action = buffer.readVarInt();
        return this;
    }

    @Override
    public void process(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player != null && player.containerMenu instanceof ContainerRBMKControl menu
                    && menu.containerId == containerId && menu.clickMenuButton(player, action)) {
                menu.broadcastChanges();
            }
        });
        ctx.setPacketHandled(true);
    }
}
