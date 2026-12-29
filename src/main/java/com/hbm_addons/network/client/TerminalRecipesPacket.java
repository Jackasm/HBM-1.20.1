package com.hbm_addons.network.client;
import com.hbm.network.PacketBase;
import com.hbm_addons.client.TerminalClientState;
import com.hbm_addons.terminal.TerminalRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.*;
import java.util.function.Supplier;
/** Каталог разбит на страницы; поколения защищают от смешивания двух синхронизаций. */
public final class TerminalRecipesPacket extends PacketBase implements PacketBase.DecodablePacket {
    private UUID generation;private int index;private boolean last;private List<TerminalRecipe> rows;
    public TerminalRecipesPacket(){}public TerminalRecipesPacket(UUID id,int index,boolean last,List<TerminalRecipe> rows){this.generation=id;this.index=index;this.last=last;this.rows=List.copyOf(rows);}
    @Override public PacketBase decode(FriendlyByteBuf b){UUID id=b.readUUID();int index=b.readVarInt();boolean last=b.readBoolean();int count=b.readVarInt();if(count<0||count>8)throw new IllegalArgumentException("Неверная страница каталога");List<TerminalRecipe> rows=new ArrayList<>();for(int i=0;i<count;i++)rows.add(TerminalRecipe.load(Objects.requireNonNull(b.readNbt())));return new TerminalRecipesPacket(id,index,last,rows);}
    @Override public void encode(FriendlyByteBuf b){b.writeUUID(generation);b.writeVarInt(index);b.writeBoolean(last);b.writeVarInt(rows.size());rows.forEach(row->b.writeNbt(row.save()));}
    @Override public void process(Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->TerminalClientState.page(generation,index,last,rows));c.get().setPacketHandled(true);}
}
