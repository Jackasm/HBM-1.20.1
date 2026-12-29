package com.hbm_addons.terminal;

import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

/** История и знания по UUID; прогресс заданий остаётся в QuestWorldData. */
public final class TerminalWorldData extends SavedData {
    public record Message(long sequence, Component text, boolean player) {
        public CompoundTag save(){var tag=new CompoundTag();tag.putLong("sequence",sequence);tag.putString("text",Component.Serializer.toJson(text));tag.putBoolean("player",player);return tag;}
        public static Message load(CompoundTag tag){return new Message(tag.getLong("sequence"),Component.Serializer.fromJson(tag.getString("text")),tag.getBoolean("player"));}
    }
    public static final class Profile {
        public final Set<String> mastered=new TreeSet<>(),knownRecipes=new TreeSet<>(),seen=new HashSet<>();
        private final List<Message> chat=new ArrayList<>(); private long sequence;
        public List<Message> chat(){return List.copyOf(chat);}
        public boolean append(String event,Component text,boolean player){
            if(!seen.add(event))return false;
            chat.add(new Message(++sequence,text,player));return true;
        }
        public CompoundTag save(){
            var tag=new CompoundTag();tag.put("mastered",strings(mastered));tag.put("known",strings(knownRecipes));tag.put("seen",strings(seen));
            ListTag messages=new ListTag();chat.forEach(m->messages.add(m.save()));tag.put("chat",messages);tag.putLong("sequence",sequence);return tag;
        }
        public static Profile load(CompoundTag tag){
            Profile p=new Profile();readStrings(tag,"mastered",p.mastered);readStrings(tag,"known",p.knownRecipes);readStrings(tag,"seen",p.seen);
            var list=tag.getList("chat",10);for(int i=0;i<list.size();i++)p.chat.add(Message.load(list.getCompound(i)));
            p.sequence=tag.getLong("sequence");return p;
        }
    }
    private final Map<UUID,Profile> profiles=new HashMap<>();
    public Profile profile(UUID id){return profiles.computeIfAbsent(id,key->new Profile());}
    public static TerminalWorldData get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(TerminalWorldData::load,TerminalWorldData::new,"hbm_corporate_terminal");}
    public static TerminalWorldData load(CompoundTag tag){var data=new TerminalWorldData();var players=tag.getCompound("players");for(String id:players.getAllKeys())data.profiles.put(UUID.fromString(id),Profile.load(players.getCompound(id)));return data;}
    @Override public CompoundTag save(CompoundTag tag){var players=new CompoundTag();profiles.forEach((id,p)->players.put(id.toString(),p.save()));tag.put("players",players);return tag;}
    private static ListTag strings(Collection<String> values){var list=new ListTag();values.stream().sorted().forEach(s->list.add(StringTag.valueOf(s)));return list;}
    private static void readStrings(CompoundTag tag,String key,Collection<String> target){var list=tag.getList(key,8);for(int i=0;i<list.size();i++)target.add(list.getString(i));}
}
