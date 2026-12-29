package com.hbm_addons.test;

import com.hbm.blocks.*;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.recipes.*;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm_addons.client.*;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.handler.CrafterUnlockHandler;
import com.hbm_addons.intro.*;
import com.hbm_addons.quests.*;
import com.hbm_addons.terminal.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.*;
import net.minecraftforge.event.level.BlockEvent;
import io.netty.buffer.Unpooled;
import java.util.*;

/** #315: серверная изоляция знаний, чат, миграция, lifecycle и сохранение. */
public final class TerminalTestRunner extends TestRunner {
    private static final class Operator extends FakePlayer {
        boolean creative;
        Operator(ServerLevel level,UUID id){super(level,new GameProfile(id,"terminal_test"));}
        @Override public boolean isCreative(){return creative;}
    }
    private Operator player;private int chatCount;
    private java.util.concurrent.CompletableFuture<Void> reload;
    private final BlockPos pos=new BlockPos(20,150,20);
    private final boolean oldAddons=AddonConfig.enableAddons,oldQuests=AddonConfig.enableQuests;
    public TerminalTestRunner(ServerLevel level,String scenario){super(level,scenario);}
    @Override public boolean tick(MinecraftServer server){
        try{
            if(++tickCount==1&&scenarioName.equals("terminal_ui_disabled")){
                check("disabled_at_startup",!AddonConfig.enableAddons&&!AddonConfig.enableQuests);
                check("addon_packets_not_registered",!com.hbm_addons.network.AddonNetwork.isRegistered());
                var disabledPlayer=new Operator(level,UUID.randomUUID());
                TerminalService.send(disabledPlayer,true);
                check("disabled_send_no_exception",true);
                check("disabled_no_snapshot",!TerminalService.snapshot(disabledPlayer).getBoolean("enabled"));
                check("disabled_no_master",!TerminalService.master(disabledPlayer,RecipeType.PRESS));
                placeCore(pos,ModBlocks.MACHINE_PRESS.get().defaultBlockState().setValue(BlockDummyable.DUMMY_STATE,2));
                CrafterUnlockHandler.unlock(disabledPlayer,pos);
                check("disabled_legacy_hook",HbmPlayerProps.getData(disabledPlayer).hasCrafter(RecipeType.PRESS));
                check("disabled_no_new_knowledge",TerminalWorldData.get(level).profile(disabledPlayer.getUUID()).mastered.isEmpty());
                metric("checks",checks.size());finish(checks.stream().allMatch(c->c.pass));restore();return true;
            }
            if(tickCount==1&&scenarioName.equals("terminal_ui_restart")){
                var checkpoint=net.minecraft.nbt.TagParser.parseTag(java.nio.file.Files.readString(java.nio.file.Path.of("test-results/terminal315-checkpoint.snbt")));
                var id=checkpoint.getUUID("player");var data=TerminalWorldData.get(level);var p=data.profile(id);
                check("restart_mastered",p.mastered.contains("PRESS"));
                check("restart_known_recipes",p.knownRecipes.size()==checkpoint.getInt("known"));
                check("restart_chat",p.chat().size()==checkpoint.getInt("chat"));
                var returning=new Operator(level,id);TerminalService.migrate(returning);
                check("relog_capability_restored",HbmPlayerProps.getData(returning).hasCrafter(RecipeType.PRESS));
                check("restart_existing_quests",QuestManager.hasCompletedQuest(returning,HBMQuests.FURNACE)&&QuestManager.hasActiveQuest(returning,HBMQuests.ANVIL));
                var snapshot=TerminalService.snapshot(returning);
                check("restart_terminal_snapshot",snapshot.getBoolean("enabled")&&snapshot.getString("terminal").equals("ACTIVE"));
                check("restart_no_duplicate_messages",p.chat().size()==checkpoint.getInt("chat"));
                check("restart_catalog_no_foreign_types",TerminalCatalog.known(returning,p).stream().allMatch(row->row.machine().equals("PRESS")||row.machine().equals("CRAFTING")));
                metric("checks",checks.size());finish(checks.stream().allMatch(c->c.pass));restore();return true;
            }
            if(tickCount==1){
                AddonConfig.enableAddons=true;AddonConfig.enableQuests=true;
                clearArea(pos,4,3,4);player=new Operator(level,UUID.randomUUID());
                var other=new Operator(level,UUID.randomUUID());
                var intro=IntroSoyuzData.get(level);intro.owner=player.getUUID();intro.terminal=TerminalState.ACTIVE;intro.phase=IntroSoyuzData.CLAIMED;intro.introSeen=false;
                QuestManager.activateStory(player,HBMQuests.FIND);QuestManager.finishStory(player,HBMQuests.FIND);QuestManager.activateStory(player,HBMQuests.FURNACE);
                var furnaceRecipes=QuestRecipeUnlocks.recipes(player,HBMQuests.getQuest(HBMQuests.FURNACE));
                var anvilRecipes=QuestRecipeUnlocks.recipes(player,HBMQuests.getQuest(HBMQuests.ANVIL));
                check("craft_goal_recipes_exist",!furnaceRecipes.isEmpty()&&!anvilRecipes.isEmpty());
                check("active_craft_recipe_awarded",furnaceRecipes.stream().allMatch(player.getRecipeBook()::contains));
                check("future_craft_recipe_not_awarded",anvilRecipes.stream().noneMatch(player.getRecipeBook()::contains));
                check("recipe_award_idempotent",QuestRecipeUnlocks.grant(player,HBMQuests.getQuest(HBMQuests.FURNACE))==0);
                check("recipe_award_not_completion",QuestManager.hasActiveQuest(player,HBMQuests.FURNACE)&&!QuestManager.hasCompletedQuest(player,HBMQuests.FURNACE)&&player.getInventory().isEmpty());
                var genericCraft=new QuestDefinition.Builder("test.craft").type(QuestType.CRAFT).requiredItem(new ItemStack(ModBlocks.FURNACE_IRON.get())).build();
                check("generic_craft_targets",QuestRecipeUnlocks.recipes(player,genericCraft).size()==furnaceRecipes.size());
                var itemCheck=new QuestDefinition.Builder("test.delivery").type(QuestType.ITEM_CHECK).requiredItem(new ItemStack(ModBlocks.ANVIL_IRON.get())).build();
                check("item_delivery_does_not_award_recipe",QuestRecipeUnlocks.recipes(player,itemCheck).isEmpty());
                AddonConfig.enableQuests=false;
                check("disabled_recipe_not_awarded",QuestRecipeUnlocks.grant(player,HBMQuests.getQuest(HBMQuests.ANVIL))==0&&anvilRecipes.stream().noneMatch(player.getRecipeBook()::contains));
                AddonConfig.enableQuests=true;
                var data=TerminalWorldData.get(level);var profile=TerminalService.capture(player);
                chatCount=profile.chat().size();check("chat_seed",chatCount>=3);
                var storyIds=TerminalCatalog.storyMachines(player,profile).stream().map(TerminalRecipe::id).collect(java.util.stream.Collectors.toSet());
                check("story_only_assigned_furnace",storyIds.equals(furnaceRecipes.stream().map(r->r.getId().toString()).collect(java.util.stream.Collectors.toSet())));
                player.awardRecipes(new ArrayList<net.minecraft.world.item.crafting.Recipe<?>>(anvilRecipes));
                check("story_future_machine_hidden_even_if_known",TerminalCatalog.storyMachines(player,profile).stream().noneMatch(r->anvilRecipes.stream().anyMatch(a->a.getId().toString().equals(r.id()))));
                anvilRecipes.forEach(player.getRecipeBook()::remove);
                check("story_foreign_player_empty",TerminalCatalog.storyMachines(other,data.profile(other.getUUID())).isEmpty());
                TerminalService.capture(player);TerminalService.capture(player);check("chat_idempotent",profile.chat().size()==chatCount);
                check("foreign_snapshot_empty",!TerminalService.snapshot(other).getBoolean("enabled"));
                check("foreign_history_empty",data.profile(other.getUUID()).chat().isEmpty());
                check("unknown_catalog_closed",TerminalCatalog.known(player,profile).stream().map(TerminalRecipe::id).collect(java.util.stream.Collectors.toSet())
                        .equals(furnaceRecipes.stream().map(r->r.getId().toString()).collect(java.util.stream.Collectors.toSet())));
                check("master_press",TerminalService.master(player,RecipeType.PRESS));
                check("story_production_recipes_hidden",TerminalCatalog.storyMachines(player,profile).stream().map(TerminalRecipe::id).collect(java.util.stream.Collectors.toSet()).equals(storyIds));
                var shaped=level.getRecipeManager().getRecipes().stream().filter(r->r.getId().getNamespace().equals("hbm")&&r instanceof net.minecraft.world.item.crafting.ShapedRecipe)
                        .map(r->(net.minecraft.world.item.crafting.ShapedRecipe)r).filter(r->r.getIngredients().stream().anyMatch(net.minecraft.world.item.crafting.Ingredient::isEmpty)).findFirst().orElseThrow();
                player.awardRecipes(List.of(shaped));
                var shapedRow=TerminalCatalog.known(player,profile).stream().filter(r->r.id().equals(shaped.getId().toString())).findFirst().orElseThrow();
                var expectedCells=new ArrayList<Integer>();for(int i=0;i<shaped.getIngredients().size();i++)if(!shaped.getIngredients().get(i).isEmpty())expectedCells.add(i/shaped.getWidth()*3+i%shaped.getWidth());
                check("craft_grid_preserves_empty_cells",shapedRow.gridWidth()==3&&shapedRow.gridHeight()==3&&shapedRow.inputCells().equals(expectedCells)&&shapedRow.inputs().size()==expectedCells.size());
                check("craft_grid_wire_roundtrip",TerminalRecipe.load(shapedRow.save()).save().equals(shapedRow.save()));
                player.getRecipeBook().remove(shaped);
                check("master_idempotent",!TerminalService.master(player,RecipeType.PRESS));
                var press=TerminalCatalog.known(player,profile);
                check("press_has_recipes",!press.isEmpty());
                check("only_press",press.stream().allMatch(r->r.machine().equals("PRESS")||r.machine().equals("CRAFTING")));
                check("separate_recipe_knowledge",!profile.knownRecipes.isEmpty()&&profile.mastered.size()==1);
                check("stable_catalog_ids",press.stream().map(TerminalRecipe::id).toList().equals(TerminalCatalog.known(player,profile).stream().map(TerminalRecipe::id).toList()));
                var arbitrary=press.stream().filter(r->r.machine().equals("PRESS")).findFirst().orElseThrow();var encoded=arbitrary.save();var decoded=TerminalRecipe.load(encoded);
                check("recipe_roundtrip",decoded.save().equals(encoded));
                check("search_id",TerminalRecipeSearch.filter(press,arbitrary.id(),"").size()==1);
                check("search_case",!TerminalRecipeSearch.filter(press,arbitrary.id().toUpperCase(Locale.ROOT),"PRESS").isEmpty());
                check("search_foreign_type",TerminalRecipeSearch.filter(press,"","ANVIL").isEmpty());
                check("search_miss",TerminalRecipeSearch.filter(press,"__absent_terminal_recipe__","").isEmpty());
                var crafting=level.getRecipeManager().getRecipes().stream().filter(r->r.getId().getNamespace().equals("hbm")&&r.getType()==net.minecraft.world.item.crafting.RecipeType.CRAFTING&&!player.getRecipeBook().contains(r)&&!r.getResultItem(level.registryAccess()).isEmpty()).findFirst().orElseThrow();
                player.getRecipeBook().add(crafting);
                check("native_book_known",TerminalCatalog.known(player,profile).stream().anyMatch(r->r.id().equals(crafting.getId().toString())));
                player.getRecipeBook().remove(crafting);
                check("native_book_unknown_hidden",TerminalCatalog.known(player,profile).stream().noneMatch(r->r.id().equals(crafting.getId().toString())));
                var furnace=new TerminalWorldData.Profile();furnace.mastered.add("SMELTING");
                check("native_smelting_from_server",TerminalCatalog.known(player,furnace).stream().anyMatch(r->r.machine().equals("SMELTING")));
                String outputId=Objects.requireNonNull(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(arbitrary.outputs().get(0).variants().get(0).getItem())).toString();
                check("search_output_registry_id",TerminalRecipeSearch.filter(press,outputId,"PRESS").stream().anyMatch(r->r.id().equals(arbitrary.id())));
                // Все зарегистрированные серверные форматы, без списка рецептов в тесте.
                var all=new TerminalWorldData.Profile();for(var type:RecipeType.values())all.mastered.add(type.name());
                var rows=TerminalCatalog.known(player,all);
                for(var type:RecipeType.values())if(type.hasRecipes())check("adapter_"+type.name(),rows.stream().anyMatch(r->r.machine().equals(type.name())));
                check("display_inputs_outputs",rows.stream().allMatch(r->!r.inputs().isEmpty()&&!r.outputs().isEmpty()));
                // Скрытый рецепт плавильной печи не раскрывается одним освоением типа.
                check("hidden_blast_not_disclosed",rows.stream().filter(r->r.machine().equals("BLAST_FURNACE")).flatMap(r->r.outputs().stream()).flatMap(s->s.variants().stream()).noneMatch(BlastFurnaceRecipes::isRecipeHidden));
                var chem=new TerminalWorldData.Profile();chem.mastered.add(RecipeType.CHEMICAL_PLANT.name());
                var pooled=ChemicalPlantRecipes.INSTANCE.recipeOrderedList.stream().filter(GenericRecipe::isPooled).findFirst().orElse(null);
                if(pooled!=null){
                    String id="hbm:chemical_plant/"+pooled.getInternalName();
                    check("blueprint_closed",TerminalCatalog.known(player,chem).stream().noneMatch(r->r.id().equals(id)));
                    player.getInventory().setItem(8,ItemBlueprints.make(pooled.getPools()[0]));
                    check("blueprint_discovered",TerminalCatalog.known(player,chem).stream().anyMatch(r->r.id().equals(id)));
                    player.getInventory().setItem(8,ItemStack.EMPTY);
                    check("blueprint_knowledge_persists",TerminalCatalog.known(player,chem).stream().anyMatch(r->r.id().equals(id)));
                }
                var fluid=rows.stream().flatMap(r->r.inputs().stream()).filter(s->s.exactLabel()&&TerminalCatalog.isFluidIcon(s.variants().get(0))).findFirst();
                check("fluid_amount_pressure",fluid.isPresent()&&fluid.get().save().getBoolean("exact"));
                check("input_variants_present",rows.stream().flatMap(r->r.inputs().stream()).anyMatch(s->s.variants().size()>1));
                // Изменение рецептов в уже известном типе не открывает другой тип.
                profile.knownRecipes.addAll(all.knownRecipes);
                check("reload_does_not_master_types",TerminalCatalog.known(player,profile).stream().allMatch(r->r.machine().equals("PRESS")||r.machine().equals("CRAFTING"))&&profile.mastered.size()==1);
                var legacy=HbmPlayerProps.getData(other);check("legacy_capability",legacy!=null);
                legacy.addCrafter(RecipeType.CENTRIFUGE);TerminalService.migrate(other);
                check("legacy_migrated",data.profile(other.getUUID()).mastered.contains("CENTRIFUGE"));
                var creative=new Operator(level,UUID.randomUUID());creative.creative=true;TerminalService.migrate(creative);
                check("creative_does_not_leak_all_types",data.profile(creative.getUUID()).mastered.isEmpty());
                var saved=data.save(new CompoundTag());var restored=TerminalWorldData.load(saved);
                check("save_mastered",restored.profile(player.getUUID()).mastered.equals(profile.mastered));
                check("save_known_recipes",restored.profile(player.getUUID()).knownRecipes.equals(profile.knownRecipes));
                check("save_chat",restored.profile(player.getUUID()).chat().size()==profile.chat().size());
                check("save_dedup_ids",!restored.profile(player.getUUID()).append("intro",Component.literal("duplicate"),false));
                var sameUUID=new Operator(level,player.getUUID());TerminalService.migrate(sameUUID);
                check("death_new_entity_keeps_knowledge",TerminalWorldData.get(sameUUID.serverLevel()).profile(sameUUID.getUUID()).mastered.equals(profile.mastered));
                var nether=server.getLevel(net.minecraft.world.level.Level.NETHER);
                if(nether!=null)check("dimension_same_ledger",TerminalWorldData.get(nether)==data);
                QuestManager.finishStory(player,HBMQuests.FURNACE);QuestManager.activateStory(player,HBMQuests.ANVIL);
                check("next_craft_recipe_awarded",anvilRecipes.stream().allMatch(player.getRecipeBook()::contains));
                var machineRows=TerminalCatalog.storyMachines(player,profile);
                var machineIds=machineRows.stream().map(TerminalRecipe::id).collect(java.util.stream.Collectors.toSet());
                check("story_completed_machine_remains",furnaceRecipes.stream().allMatch(r->machineIds.contains(r.getId().toString())));
                check("story_next_machine_appears",anvilRecipes.stream().allMatch(r->machineIds.contains(r.getId().toString())));
                var machineFixture=new CompoundTag();var machineList=new net.minecraft.nbt.ListTag();machineRows.forEach(r->machineList.add(r.save()));machineFixture.put("rows",machineList);
                java.nio.file.Files.writeString(java.nio.file.Path.of("test-results/terminal-machines-preview.snbt"),machineFixture.toString());
                int before=profile.chat().size();TerminalService.capture(player);int after=profile.chat().size();TerminalService.capture(player);
                check("quest_chat_updates_once",after>before&&profile.chat().size()==after);
                check("completion_before_next_task",Component.Serializer.toJson(profile.chat().get(before).text()).contains("hbm.terminal.quest_done"));
                check("quest_existing_progress",QuestManager.hasCompletedQuest(player,HBMQuests.FURNACE)&&QuestManager.hasActiveQuest(player,HBMQuests.ANVIL));
                intro.introSeen=true;before=profile.chat().size();TerminalService.capture(player);TerminalService.capture(player);
                check("player_reply_once",profile.chat().size()==before+1&&profile.chat().get(profile.chat().size()-1).player());
                intro.terminal=TerminalState.OFFLINE;
                check("offline_real_state",TerminalService.snapshot(player).getString("terminal").equals("OFFLINE"));intro.terminal=TerminalState.ACTIVE;
                AddonConfig.enableQuests=false;before=profile.chat().size();
                check("quests_disabled_no_master",!TerminalService.master(player,RecipeType.COMPRESSOR));
                check("quests_disabled_snapshot_empty",!TerminalService.snapshot(player).getBoolean("enabled"));
                TerminalService.capture(player);check("quests_disabled_no_chat",profile.chat().size()==before);
                AddonConfig.enableQuests=true;AddonConfig.enableAddons=false;
                check("addons_disabled_no_master",!TerminalService.master(player,RecipeType.COMPRESSOR));
                check("addons_disabled_snapshot_empty",!TerminalService.snapshot(player).getBoolean("enabled"));
                AddonConfig.enableAddons=true;
                // Чат: открытие у конца, ручное чтение не перехватывает новый текст, возврат вниз возобновляет слежение.
                var scroll=new TerminalScroll();scroll.layout(1000,100);check("chat_open_at_end",scroll.offset()==900);
                scroll.move(-240);scroll.layout(1200,100);check("chat_manual_read_preserved",scroll.offset()==660&&!scroll.follows());
                scroll.move(10000);scroll.layout(1400,100);check("chat_resume_follow",scroll.offset()==1300&&scroll.follows());
                scroll.layout(30,100);check("chat_empty_clamp",scroll.offset()==0);
                var history=new TerminalWorldData.Profile();for(int i=0;i<300;i++)history.append("event."+i,Component.literal("message "+i),false);
                check("complete_history_saved",history.chat().size()==300&&TerminalWorldData.Profile.load(history.save()).chat().size()==300);
                check("history_does_not_duplicate_old",!TerminalWorldData.Profile.load(history.save()).append("event.0",Component.literal("old"),false));
                TerminalClientState.reset();TerminalClientState.sync(TerminalService.snapshot(player));
                UUID old=UUID.randomUUID(),fresh=UUID.randomUUID();
                TerminalClientState.page(old,0,false,List.of(arbitrary));TerminalClientState.page(fresh,0,false,List.of(arbitrary));TerminalClientState.page(old,1,true,List.of(arbitrary));
                check("catalog_no_partial_mix",TerminalClientState.recipes().isEmpty());
                TerminalClientState.page(fresh,1,true,List.of());check("catalog_atomic_replace",TerminalClientState.recipes().size()==1);
                TerminalClientState.page(fresh,1,true,List.of(arbitrary));check("catalog_duplicate_page_ignored",TerminalClientState.recipes().size()==1);
                TerminalClientState.sync(new CompoundTag());TerminalClientState.page(UUID.randomUUID(),0,true,List.of(arbitrary));
                check("disabled_client_clears_catalog",TerminalClientState.recipes().isEmpty()&&TerminalClientState.chat().isEmpty());
                // Сетевая сериализация настоящих вариантов не зависит от JEI и не теряет количество.
                FriendlyByteBuf buf=new FriendlyByteBuf(Unpooled.buffer());
                try{var packet=new com.hbm_addons.network.client.TerminalRecipesPacket(UUID.randomUUID(),0,true,List.of(arbitrary));packet.encode(buf);var copy=new com.hbm_addons.network.client.TerminalRecipesPacket().decode(buf);check("catalog_wire_roundtrip",copy!=null&&buf.readableBytes()==0);}finally{buf.release();}
                // Фикстура для реального клиента: варианты тегов берём с сервера, не из пустого клиентского title-world.
                var fixture=new CompoundTag();fixture.put("header",TerminalService.snapshot(player));var previewRows=new net.minecraft.nbt.ListTag();
                rows.stream().filter(r->r.machine().equals("PRESS")||r.machine().equals("CHEMICAL_PLANT")).forEach(r->previewRows.add(r.save()));fixture.put("rows",previewRows);
                java.nio.file.Files.createDirectories(java.nio.file.Path.of("test-results"));
                java.nio.file.Files.writeString(java.nio.file.Path.of("test-results/terminal315-preview.snbt"),fixture.toString());
                // Событие установки может прийти до готовности BlockEntity.
                var snapshot=BlockSnapshot.create(level.dimension(),level,pos);
                level.setBlock(pos,ModBlocks.MACHINE_PRESS.get().defaultBlockState().setValue(BlockDummyable.DUMMY_STATE,2),3);
                CrafterUnlockHandler.onBlockPlaced(new BlockEvent.EntityPlaceEvent(snapshot,Blocks.STONE.defaultBlockState(),other));
                level.removeBlockEntity(pos);
                level.setBlockEntity(((EntityBlock)ModBlocks.MACHINE_PRESS.get()).newBlockEntity(pos,level.getBlockState(pos)));
                var cancelPos=pos.east(3);var cancelSnapshot=BlockSnapshot.create(level.dimension(),level,cancelPos);
                level.setBlock(cancelPos,ModBlocks.MACHINE_COMPRESSOR.get().defaultBlockState().setValue(BlockDummyable.DUMMY_STATE,2),3);
                var cancelEvent=new BlockEvent.EntityPlaceEvent(cancelSnapshot,Blocks.STONE.defaultBlockState(),other);cancelEvent.setCanceled(true);CrafterUnlockHandler.onBlockPlaced(cancelEvent);MinecraftForge.EVENT_BUS.post(cancelEvent);
                // Проверим второй профиль после серверного lifecycle.
                deferred=other;
                return false;
            }
            if(tickCount<3)return false;
            if(reload==null){
                var profile=TerminalWorldData.get(level).profile(deferred.getUUID());
                check("deferred_block_entity_unlocked",profile.mastered.contains("PRESS"));
                check("canceled_placement_not_unlocked",!profile.mastered.contains("COMPRESSOR"));
                check("legacy_placement_hook_preserved",HbmPlayerProps.getData(deferred).hasCrafter(RecipeType.PRESS));
                reload=server.reloadResources(server.getPackRepository().getSelectedIds());return false;
            }
            if(!reload.isDone()){if(tickCount>400)throw new IllegalStateException("Таймаут reload");return false;}
            reload.join();
            var original=TerminalWorldData.get(level).profile(player.getUUID());
            check("actual_reload_keeps_types",original.mastered.equals(Set.of("PRESS")));
            check("actual_reload_filters_catalog",TerminalCatalog.known(player,original).stream().allMatch(row->row.machine().equals("PRESS")||row.machine().equals("CRAFTING")));
            IntroSoyuzData.get(level).setDirty();TerminalWorldData.get(level).setDirty();server.overworld().getDataStorage().save();
            var persisted=net.minecraft.nbt.NbtIo.readCompressed(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data/hbm_corporate_terminal.dat").toFile()).getCompound("data");
            var saved=TerminalWorldData.load(persisted).profile(player.getUUID());
            check("actual_disk_save",saved.mastered.equals(original.mastered)&&saved.chat().size()==original.chat().size()&&saved.knownRecipes.equals(original.knownRecipes));
            var checkpoint=new CompoundTag();checkpoint.putUUID("player",player.getUUID());checkpoint.putInt("known",original.knownRecipes.size());checkpoint.putInt("chat",original.chat().size());
            java.nio.file.Files.writeString(java.nio.file.Path.of("test-results/terminal315-checkpoint.snbt"),checkpoint.toString());
            metric("checks",checks.size());finish(checks.stream().allMatch(c->c.pass));restore();return true;
        }catch(Throwable e){e.printStackTrace();check("exception_"+e.getClass().getSimpleName(),false);finish(false);restore();return true;}
    }
    private Operator deferred;
    private void restore(){AddonConfig.enableAddons=oldAddons;AddonConfig.enableQuests=oldQuests;TerminalClientState.reset();}
}
