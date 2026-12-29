package com.hbm_addons.network.server;

import com.hbm.network.PacketBase;
import com.hbm_addons.intro.IntroSoyuzController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Подтверждение прочтения влияет только на автопоказ текста, не на выполнение задания. */
public final class IntroReadPacket extends PacketBase implements PacketBase.DecodablePacket {
    public IntroReadPacket() {}
    @Override public PacketBase decode(FriendlyByteBuf b) { return new IntroReadPacket(); }
    @Override public void encode(FriendlyByteBuf b) {}
    @Override public void process(Supplier<NetworkEvent.Context> context) {
        var sender = context.get().getSender();
        if (sender != null) context.get().enqueueWork(() -> IntroSoyuzController.markIntroSeen(sender));
        context.get().setPacketHandled(true);
    }
}
