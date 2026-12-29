package com.hbm_addons.handler;

import com.hbm.blocks.*;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.recipes.RecipeType;
import com.hbm.util.RefStrings;
import com.hbm_addons.terminal.TerminalService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Единственная подписка вместо обработчика ядра; старый capability остаётся совместимым. */
@Mod.EventBusSubscriber(modid=RefStrings.MODID)
public final class CrafterUnlockHandler {
    private record Pending(ServerPlayer player,BlockPos pos,Block block,net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,AbstractContainerMenu before){}
    private static final ArrayDeque<Pending> pending=new ArrayDeque<>();
    private static void enqueue(Pending job){if(pending.size()>=256)pending.removeFirst();pending.add(job);}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event){
        if(event.isCanceled())return;
        if(event.getEntity() instanceof ServerPlayer player)
            enqueue(new Pending(player,event.getPos().immutable(),event.getPlacedBlock().getBlock(),player.level().dimension(),null));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onUse(PlayerInteractEvent.RightClickBlock event){
        if(!event.isCanceled()&&TerminalService.enabled()&&event.getEntity() instanceof ServerPlayer player && event.getUseBlock()!=Event.Result.DENY)
            enqueue(new Pending(player,event.getPos().immutable(),player.level().getBlockState(event.getPos()).getBlock(),player.level().dimension(),player.containerMenu));
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        while(!pending.isEmpty()){
            var job=pending.removeFirst();var player=job.player();
            if(player.isRemoved()||!player.level().dimension().equals(job.dimension())||!player.serverLevel().hasChunkAt(job.pos())||!player.level().getBlockState(job.pos()).is(job.block()))continue;
            if(job.before()!=null&&player.containerMenu==job.before())continue;
            unlock(player,job.pos());
        }
    }
    public static RecipeType typeAt(ServerPlayer player,BlockPos pos){
        var level=player.serverLevel();if(!level.hasChunkAt(pos))return null;
        var state=level.getBlockState(pos);
        if(state.getBlock() instanceof BlockDummyable dummy){var core=dummy.findCore(level,pos);if(core==null)return null;pos=core;state=level.getBlockState(pos);}
        if(level.getBlockEntity(pos) instanceof ICraftingMachine machine)return machine.getRecipeType();
        return state.getBlock() instanceof ICraftingMachine machine?machine.getRecipeType():null;
    }
    public static boolean unlock(ServerPlayer player,BlockPos pos){
        RecipeType type=typeAt(player,pos);if(type==null)return false;
        // При отключённом дополнении работает прежняя разблокировка ядра, без нового каталога/чата.
        var props=HbmPlayerProps.getData(player);
        if(type.hasRecipes()&&props!=null&&!props.hasCrafter(type)){
            props.addCrafter(type);
            player.displayClientMessage(Component.translatable("hbm.crafter.unlocked",terminalCatalogName(type)),false);
        }
        boolean changed=TerminalService.master(player,type);
        if(changed)TerminalService.send(player,true);return changed;
    }
    private static Component terminalCatalogName(RecipeType type){return com.hbm_addons.terminal.TerminalCatalog.machineName(type.name());}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event){if(event.getEntity() instanceof ServerPlayer p){TerminalService.forget(p.getUUID());TerminalService.migrate(p);TerminalService.send(p,true);}}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event){if(event.getEntity() instanceof ServerPlayer p){TerminalService.forget(p.getUUID());TerminalService.migrate(p);TerminalService.send(p,true);}}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){TerminalService.forget(event.getEntity().getUUID());pending.removeIf(job->job.player().getUUID().equals(event.getEntity().getUUID()));}
    @SubscribeEvent public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent event){pending.clear();TerminalService.clearSessions();}
    @SubscribeEvent public static void reload(OnDatapackSyncEvent event){
        if(event.getPlayer()!=null)TerminalService.send(event.getPlayer(),true);
        else for(var player:event.getPlayerList().getPlayers())TerminalService.send(player,true);
    }
}
