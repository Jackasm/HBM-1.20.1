package com.hbm_addons.network.server;

import com.hbm.network.PacketBase;
import com.hbm_addons.supply.CorporateSoyuzMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Запрос подтверждения отправки из открытого меню владельца. */
public final class SupplySubmitPacket extends PacketBase implements PacketBase.DecodablePacket {
    private int menuId;
    private int token;

    public SupplySubmitPacket() {}

    public SupplySubmitPacket(int menuId, int token) {
        this.menuId = menuId;
        this.token = token;
    }

    @Override public PacketBase decode(FriendlyByteBuf buf) {
        return new SupplySubmitPacket(buf.readVarInt(), buf.readInt());
    }

    @Override public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(menuId);
        buf.writeInt(token);
    }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        var ctx = context.get();
        var player = ctx.getSender();
        if (player != null) ctx.enqueueWork(() -> {
            if (player.containerMenu instanceof CorporateSoyuzMenu menu && menu.containerId == menuId)
                menu.submit(player, token);
        });
        ctx.setPacketHandled(true);
    }
}
