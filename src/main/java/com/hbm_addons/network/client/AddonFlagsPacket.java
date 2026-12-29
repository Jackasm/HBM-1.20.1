package com.hbm_addons.network.client;

import com.hbm.network.PacketBase;
import com.hbm_addons.config.AddonClientFlags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер сообщает эффективные флаги при входе, не отправляя сам файл конфигурации. */
public final class AddonFlagsPacket extends PacketBase {
    private final int mask;

    public AddonFlagsPacket(int mask) { this.mask = mask; }
    public AddonFlagsPacket(FriendlyByteBuf buf) { this(buf.readVarInt()); }

    @Override public void encode(FriendlyByteBuf buf) { buf.writeVarInt(mask); }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AddonClientFlags.receive(mask));
        context.get().setPacketHandled(true);
    }
}
