package com.hbm_addons.terminal;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.recipes.RecipeType;
import com.hbm.network.PacketHandler;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.intro.*;
import com.hbm_addons.quests.*;
import com.hbm_addons.network.client.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

/** Авторитет сервера: клиент запрашивает снимок, но не сообщает знания или прогресс. */
public final class TerminalService {
    private static final Map<UUID,String> headers=new HashMap<>(),catalogs=new HashMap<>();
    private static final Map<UUID,Long> requests=new HashMap<>();
    private TerminalService(){}
    public static void clearSessions(){headers.clear();catalogs.clear();requests.clear();}
    public static boolean enabled(){return AddonConfig.enableAddons && AddonConfig.enableQuests;}
    public static void forget(UUID id){headers.remove(id);catalogs.remove(id);requests.remove(id);}
    public static boolean installed(ServerPlayer player){var intro=IntroSoyuzData.get(player.serverLevel());return player.getUUID().equals(intro.owner)&&intro.terminal!=TerminalState.NOT_INSTALLED;}
    public static boolean master(ServerPlayer player,RecipeType type){
        if(!enabled()||type==null)return false;
        var data=TerminalWorldData.get(player.serverLevel());var p=data.profile(player.getUUID());
        if(!p.mastered.add(type.name()))return false;
        p.append("machine."+type.name(),Component.translatable("hbm.terminal.mastered",TerminalCatalog.machineName(type.name())),false);
        data.setDirty();return true;
    }
    /** Используем реальный NBT capability: creative-метод getUnlockedCrafters возвращает также неосвоенные типы. */
    public static void migrate(ServerPlayer player){
        if(!enabled())return;
        var props=HbmPlayerProps.getData(player);if(props==null)return;
        var list=props.serializeNBT().getList("unlockedCrafters",10);
        for(int i=0;i<list.size();i++){int type=list.getCompound(i).getInt("type");if(type>=0&&type<RecipeType.values().length)master(player,RecipeType.values()[type]);}
        var p=TerminalWorldData.get(player.serverLevel()).profile(player.getUUID());
        for(RecipeType type:RecipeType.values())if(p.mastered.contains(type.name())&&!props.hasCrafter(type))props.addCrafter(type);
    }
    public static TerminalWorldData.Profile capture(ServerPlayer player){
        var data=TerminalWorldData.get(player.serverLevel());var p=data.profile(player.getUUID());
        if(!enabled()||!installed(player))return p;
        migrate(player);boolean changed=false;
        changed|=p.append("installed",Component.translatable("hbm.intro.terminal.installed"),false);
        changed|=p.append("intro",Component.translatable("hbm.intro.ai.introduction"),false);
        var intro=IntroSoyuzData.get(player.serverLevel());
        if(intro.introSeen)changed|=p.append("intro.read",Component.translatable("hbm.terminal.read"),true);
        // Завершение предыдущего задания предшествует сообщению о следующем.
        var order = List.of(HBMQuests.FIND, HBMQuests.FURNACE, HBMQuests.PRESS, HBMQuests.ANVIL,
                HBMQuests.BLAST_FURNACE, HBMQuests.ANVIL_TIER_2, HBMQuests.AMMO_PRESS,
                HBMQuests.HEATER, HBMQuests.CRUCIBLE, HBMQuests.FIELD_MACHINES, HBMQuests.ASSEMBLY_LINE);
        var definitions=HBMQuests.getAllQuests().stream().sorted(Comparator.comparingInt((QuestDefinition q)->order.indexOf(q.getId())).thenComparing(QuestDefinition::getId)).toList();
        for(var def:definitions)if(QuestManager.hasCompletedQuest(player,def.getId()))
            changed|=p.append("done."+def.getId(),Component.translatable("hbm.terminal.quest_done",Component.translatable(def.getTitleKey())),false);
        if(QuestManager.hasCompletedQuest(player,HBMQuests.FURNACE))
            changed|=p.append("industry.produce",Component.translatable("hbm.intro.furnace.completed"),false);
        if(QuestManager.hasCompletedQuest(player,HBMQuests.PRESS))
            changed|=p.append("industry.ration",Component.translatable("hbm.intro.press.completed"),false);
        if(QuestManager.hasCompletedQuest(player,HBMQuests.ANVIL))
            changed|=p.append("industry.sleeping_bag",Component.translatable("hbm.intro.anvil.sleeping_bag"),false);
        if(QuestManager.hasCompletedQuest(player,HBMQuests.AMMO_PRESS))
            changed|=p.append("industry.casing_bag",Component.translatable("hbm.intro.ammo_press.casing_bag"),false);
        if(intro.birdsCompleted)
            changed|=p.append("industry.birds",Component.translatable("hbm.intro.birds.announcement"),false);
        for(var def:definitions)if(!QuestManager.hasCompletedQuest(player,def.getId())&&QuestManager.hasActiveQuest(player,def.getId()))
            changed|=p.append("active."+def.getId(),Component.translatable("hbm.terminal.quest_active",Component.translatable(def.getTitleKey())),false);
        if(changed)data.setDirty();return p;
    }
    public static CompoundTag snapshot(ServerPlayer player){
        var tag=new CompoundTag();boolean allowed=enabled()&&installed(player);tag.putBoolean("enabled",allowed);
        if(!allowed)return tag;
        var p=capture(player);var intro=IntroSoyuzData.get(player.serverLevel());
        tag.putString("terminal",intro.terminal.name());var chat=new ListTag();p.chat().forEach(m->chat.add(m.save()));tag.put("chat",chat);
        var types=new ListTag();p.mastered.forEach(type->types.add(StringTag.valueOf(type)));tag.put("mastered",types);return tag;
    }
    public static void request(ServerPlayer player,boolean acknowledge){
        if(acknowledge&&enabled()&&installed(player))IntroSoyuzController.markIntroSeen(player);
        long now=player.serverLevel().getGameTime();Long last=requests.get(player.getUUID());
        if(last!=null&&now>=last&&now-last<10)return;
        requests.put(player.getUUID(),now);
        send(player,true);
    }
    public static void send(ServerPlayer player,boolean catalog){
        // При выключенном аддоне на старте его пакеты намеренно не зарегистрированы.
        if(!com.hbm_addons.network.AddonNetwork.isRegistered())return;
        var tag=snapshot(player);String hash=tag.toString();
        if(!hash.equals(headers.put(player.getUUID(),hash)))PacketHandler.sendToPlayer(new TerminalStatePacket(tag),player);
        if(!tag.getBoolean("enabled")){catalogs.remove(player.getUUID());return;}
        if(!catalog)return;
        var data=TerminalWorldData.get(player.serverLevel());var p=data.profile(player.getUUID());int known=p.knownRecipes.size();
        List<TerminalRecipe> rows=TerminalCatalog.storyMachines(player,p);if(known!=p.knownRecipes.size())data.setDirty();
        String fingerprint=rows.stream().map(row->row.save().toString()).collect(java.util.stream.Collectors.joining("\n"));
        if(fingerprint.equals(catalogs.put(player.getUUID(),fingerprint)))return;
        UUID generation=UUID.randomUUID();
        if(rows.isEmpty())PacketHandler.sendToPlayer(new TerminalRecipesPacket(generation,0,true,List.of()),player);
        List<TerminalRecipe> batch=new ArrayList<>();int bytes=0,index=0;
        for(int i=0;i<rows.size();i++){
            var row=rows.get(i);int size=row.save().toString().getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            if(!batch.isEmpty()&&(batch.size()==8||bytes+size>196_608)){
                PacketHandler.sendToPlayer(new TerminalRecipesPacket(generation,index++,false,batch),player);batch.clear();bytes=0;
            }
            batch.add(row);bytes+=size;
        }
        if(!batch.isEmpty())PacketHandler.sendToPlayer(new TerminalRecipesPacket(generation,index,true,batch),player);
    }
}
