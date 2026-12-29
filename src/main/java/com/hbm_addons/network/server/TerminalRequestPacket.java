package com.hbm_addons.network.server;
import com.hbm.network.PacketBase;
import com.hbm_addons.terminal.TerminalService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;
/** Без ID рецептов/машин/игрока: запрашивать можно только собственный снимок. */
public final class TerminalRequestPacket extends PacketBase implements PacketBase.DecodablePacket {
    private boolean acknowledge;public TerminalRequestPacket(){}public TerminalRequestPacket(boolean acknowledge){this.acknowledge=acknowledge;}
    @Override public PacketBase decode(FriendlyByteBuf b){return new TerminalRequestPacket(b.readBoolean());}
    @Override public void encode(FriendlyByteBuf b){b.writeBoolean(acknowledge);}
    @Override public void process(Supplier<NetworkEvent.Context> c){var player=c.get().getSender();if(player!=null)c.get().enqueueWork(()->TerminalService.request(player,acknowledge));c.get().setPacketHandled(true);}
}
