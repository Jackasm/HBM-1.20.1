package com.hbm_addons.client;

import com.hbm_addons.intro.TerminalState;
import com.hbm_addons.terminal.*;
import net.minecraft.nbt.CompoundTag;
import java.util.*;

/** Замена снимка не дописывает чат: повторный пакет не создаёт дублей. */
public final class TerminalClientState {
    private static List<TerminalWorldData.Message> chat=List.of();
    private static List<TerminalRecipe> recipes=List.of();
    private static final List<TerminalRecipe> pending=new ArrayList<>();
    private static UUID generation;private static int next;
    private static boolean enabled;private static TerminalState terminal=TerminalState.NOT_INSTALLED;
    public static List<TerminalWorldData.Message> chat(){return chat;}
    public static List<TerminalRecipe> recipes(){return recipes;}
    public static boolean enabled(){return enabled;}
    public static TerminalState terminal(){return terminal;}
    public static void reset(){chat=List.of();recipes=List.of();pending.clear();generation=null;next=0;enabled=false;terminal=TerminalState.NOT_INSTALLED;}
    public static void sync(CompoundTag tag){
        if(!tag.getBoolean("enabled")){reset();return;}
        enabled=true;terminal=TerminalState.fromName(tag.getString("terminal"));
        var list=tag.getList("chat",10);var messages=new ArrayList<TerminalWorldData.Message>();
        for(int i=0;i<list.size();i++)messages.add(TerminalWorldData.Message.load(list.getCompound(i)));chat=List.copyOf(messages);
    }
    public static void page(UUID id,int index,boolean last,List<TerminalRecipe> rows){
        if(!enabled)return;
        if(index==0){generation=id;next=0;pending.clear();}
        if(!id.equals(generation)||index!=next)return;
        pending.addAll(rows);next++;
        if(last){recipes=List.copyOf(pending);pending.clear();generation=null;}
    }
}
