package com.hbm_addons.network.client;
import com.hbm.network.PacketBase;
import com.hbm_addons.client.TerminalClientState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;
/** Серверный снимок истории и реального состояния устройства. */
public final class TerminalStatePacket extends PacketBase implements PacketBase.DecodablePacket {
    private CompoundTag tag=new CompoundTag();public TerminalStatePacket(){}public TerminalStatePacket(CompoundTag tag){this.tag=tag;}
    @Override public PacketBase decode(FriendlyByteBuf b){return new TerminalStatePacket(b.readNbt());}
    @Override public void encode(FriendlyByteBuf b){b.writeNbt(tag);}
    @Override public void process(Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->TerminalClientState.sync(tag));c.get().setPacketHandled(true);}
}
