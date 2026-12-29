package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModGunItems;
import com.hbm.module.ModuleBurnTime;
import com.hbm.tileentity.storage.TileEntitySoyuzCapsule;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.intro.*;
import com.hbm_addons.items.ItemEmploymentForms;
import com.hbm_addons.main.AddonRegistry;
import com.hbm_addons.quests.*;
import com.hbm_addons.saveddata.QuestWorldData;
import com.hbm_addons.supply.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import java.util.*;

/** Серверный сценарий доставки/груза/трёх заданий; визуальная приёмка отдельно. */
public final class ZeroShiftTestRunner extends TestRunner {
    private final BlockPos pos = new BlockPos(8, 110, 8);
    private static final class Operator extends FakePlayer {
        int notices; boolean creative;
        Operator(ServerLevel level, UUID id) { super(level, new GameProfile(id, "zero_shift_test")); }
        @Override public void sendSystemMessage(Component message) { notices++; }
        @Override public boolean isCreative() { return creative; }
    }
    public ZeroShiftTestRunner(ServerLevel level, String scenario) { super(level, scenario); }
    private TileEntityCorporateSoyuzCapsule land(Operator player) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        var data = IntroSoyuzData.get(level);
        data.owner = player.getUUID(); data.delivery = UUID.randomUUID(); data.landing = pos;
        data.phase = IntroSoyuzData.DESCENDING; data.terminal = TerminalState.NOT_INSTALLED;
        data.introSeen = false; data.completionNoticeSent = false; data.furnaceNoticeSent = false; data.birdsCompleted = false; data.cargo = null;
        data.setDirty(); player.setPos(8.5, 110, 9.5);
        var falling = new IntroSoyuzEntity(AddonRegistry.INTRO_SOYUZ.get(), level);
        falling.configure(pos, data.delivery); falling.setPos(8.5, 110.1, 8.5);
        boolean enabled = AddonConfig.enableQuests;
        try {
            AddonConfig.enableQuests = false;
            falling.tick();
            check("disabled_capsule_does_not_land", !falling.isRemoved() && data.phase == IntroSoyuzData.DESCENDING
                    && data.cargo == null && level.getBlockState(pos).isAir());
            check("disabled_capsule_keeps_position", Math.abs(falling.getY() - 110.1) < 1E-6);
        } finally { AddonConfig.enableQuests = enabled; }
        falling.tick();
        return (TileEntityCorporateSoyuzCapsule) level.getBlockEntity(pos);
    }
    private void checkSleepingBagDrop(Operator player, BlockPos foot, BlockPos target, String half) {
        var area = new net.minecraft.world.phys.AABB(foot).expandTowards(0, 0, 1).inflate(1);
        var item = AddonRegistry.SLEEPING_BAG.get();
        int before = level.getEntitiesOfClass(ItemEntity.class, area, entity -> entity.getItem().is(item))
                .stream().mapToInt(entity -> entity.getItem().getCount()).sum();
        boolean harvested = player.gameMode.destroyBlock(target);
        int after = level.getEntitiesOfClass(ItemEntity.class, area, entity -> entity.getItem().is(item))
                .stream().mapToInt(entity -> entity.getItem().getCount()).sum();
        check("sleeping_bag_single_drop_from_" + half, harvested && after - before == 1);
        check("sleeping_bag_both_halves_removed_from_" + half,
                level.getBlockState(foot).isAir() && level.getBlockState(foot.south()).isAir());
    }

    private void checkSleepingBagShapes(BlockPos pos, Block block) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var foot = block.defaultBlockState().setValue(BedBlock.FACING, facing);
            var head = foot.setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD);
            var footBounds = foot.getCollisionShape(level, pos).bounds();
            var headBounds = head.getCollisionShape(level, pos.relative(facing)).bounds();
            var axis = facing.getAxis();
            boolean positive = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            check("sleeping_bag_joint_" + facing.getName(), positive
                    ? footBounds.max(axis) == 1 && headBounds.min(axis) == 0
                    : footBounds.min(axis) == 0 && headBounds.max(axis) == 1);
            check("sleeping_bag_profile_" + facing.getName(), footBounds.maxY == 4 / 16D && headBounds.maxY == 5 / 16D
                    && (positive ? footBounds.min(axis) == 1 / 16D && headBounds.max(axis) == 15 / 16D
                                 : footBounds.max(axis) == 15 / 16D && headBounds.min(axis) == 1 / 16D));
        }
    }

    private void event(Operator player, Item item) {
        IntroSoyuzController.onCraft(new PlayerEvent.ItemCraftedEvent(player, new ItemStack(item), player.getInventory()));
    }
    private CorporateSoyuzMenu open(Operator player, TileEntityCorporateSoyuzCapsule tile) {
        var menu = new CorporateSoyuzMenu(2, player.getInventory(), tile);
        player.containerMenu = menu;
        return menu;
    }
    private void craft(Operator player, boolean furnace, boolean shift) {
        BlockPos bench = pos.offset(3, 0, 0);
        level.setBlock(bench, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        var menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, bench));
        player.containerMenu = menu;
        if (furnace) {
            for (int i : new int[]{1, 2, 3, 4, 6}) menu.getSlot(i).set(new ItemStack(Items.IRON_INGOT));
            menu.getSlot(5).set(new ItemStack(Items.FURNACE));
            for (int i : new int[]{7, 8, 9}) menu.getSlot(i).set(new ItemStack(Items.STONE_BRICKS));
        } else {
            for (int i : new int[]{1, 2, 3, 7, 8, 9}) menu.getSlot(i).set(new ItemStack(Items.IRON_INGOT));
            menu.getSlot(5).set(new ItemStack(Items.IRON_BLOCK));
        }
        String id = (furnace ? "furnace" : "anvil") + (shift ? "_shift" : "_normal");
        var target = furnace ? ModBlocks.FURNACE_IRON.get().asItem() : ModBlocks.ANVIL_IRON.get().asItem();
        check(id + "_registered_recipe", menu.getSlot(0).getItem().is(target));
        if (shift) menu.quickMoveStack(player, 0); else menu.clicked(0, 0, ClickType.PICKUP, player);
        check(id + "_event_completed", QuestManager.hasCompletedQuest(player, furnace ? HBMQuests.FURNACE : HBMQuests.ANVIL));
        check(id + "_output_retained", shift ? player.getInventory().contains(new ItemStack(target)) : menu.getCarried().is(target));
    }
    private void waterLandingChecks() {
        // Все поисковые колонки находятся над синтетическим океаном.
        BlockPos testCenter = new BlockPos(8, 240, 39);
        clearArea(testCenter, 12, 25, 12);
        for (int x = -3; x <= 19; x++) for (int z = 28; z <= 50; z++)
            level.setBlock(new BlockPos(x, 240, z), Blocks.WATER.defaultBlockState(), 2);
        var search = new IntroSoyuzData();
        search.origin = new BlockPos(8, 241, 8);
        search.initialYaw = 0;
        BlockPos target = IntroSoyuzController.findLanding(level, search);
        check("island_water_candidate_found", target != null && target.getY() == 242);
        if (target == null) { clearArea(testCenter, 12, 25, 12); return; }
        check("water_search_has_no_side_effects", countRaft(target) == 0);
        BlockPos dry = new BlockPos(13, 241, 48);
        level.setBlock(dry.below(), Blocks.STONE.defaultBlockState(), 2);
        check("dry_land_preferred_to_near_water", dry.equals(IntroSoyuzController.findLanding(level, search)));
        level.setBlock(dry.below(), Blocks.WATER.defaultBlockState(), 2);
        var distant = new IntroSoyuzData(); distant.origin = new BlockPos(20_000_000, 240, 20_000_000);
        check("landing_does_not_load_distant_chunks", IntroSoyuzController.findLanding(level, distant) == null);
        BlockPos corner = target.offset(2, -1, 2);
        level.setBlock(corner, Blocks.CHEST.defaultBlockState(), 2);
        var chest = level.getBlockEntity(corner);
        check("raft_obstruction_rejected", !IntroSoyuzController.prepareLanding(level, target)
                && level.getBlockEntity(corner) == chest && countRaft(target) == 0);
        level.setBlock(corner, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(target.below(2), Blocks.LAVA.defaultBlockState(), 2);
        check("lava_landing_rejected", !IntroSoyuzController.prepareLanding(level, target) && countRaft(target) == 0);
        level.setBlock(target.below(2), Blocks.WATER.defaultBlockState(), 2);
        level.setBlock(target, Blocks.STONE.defaultBlockState(), 2);
        check("capsule_obstruction_rejected", !IntroSoyuzController.prepareLanding(level, target) && countRaft(target) == 0);
        level.setBlock(target, Blocks.AIR.defaultBlockState(), 2);
        var state = IntroSoyuzData.get(level);
        state.owner = UUID.randomUUID(); state.delivery = UUID.randomUUID(); state.landing = target;
        state.phase = IntroSoyuzData.DESCENDING; state.cargo = null;
        var stale = new IntroSoyuzEntity(AddonRegistry.INTRO_SOYUZ.get(), level);
        stale.configure(target, UUID.randomUUID());
        stale.setPos(target.getX() + .5, IntroSoyuzController.landingHeight(level, target) + .1, target.getZ() + .5);
        stale.tick();
        check("stale_delivery_does_not_build_raft", countRaft(target) == 0 && state.cargo == null);
        var falling = new IntroSoyuzEntity(AddonRegistry.INTRO_SOYUZ.get(), level);
        falling.configure(target, state.delivery);
        falling.setPos(target.getX() + .5, target.getY() + 19, target.getZ() + .5);
        for (int i = 0; i < 160 && !falling.isRemoved(); i++) falling.tick();
        check("water_delivery_lands", state.phase == IntroSoyuzData.LANDED
                && level.getBlockEntity(target) instanceof TileEntityCorporateSoyuzCapsule capsule
                && state.delivery.equals(capsule.delivery()) && state.cargo != null);
        check("raft_25_roof_blocks", countRaft(target) == 25);
        boolean waterIntact = true;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
            waterIntact &= level.getBlockState(target.offset(x, -2, z)).is(Blocks.WATER);
        check("raft_above_water_not_replacing_it", waterIntact);
        check("raft_thin_deck_height", IntroSoyuzController.landingHeight(level, target) == target.getY() - 13D / 16D);
        var shape = level.getBlockState(target).getCollisionShape(level, target);
        check("capsule_collision_on_deck", !shape.isEmpty() && shape.bounds().minY == -13D / 16D);
        var cargo = state.cargo;
        var contents = cargo.save();
        falling.tick();
        check("water_delivery_no_duplicate", state.cargo == cargo && contents.equals(cargo.save()) && countRaft(target) == 25);
        metric("water_raft_blocks", countRaft(target));
        clearArea(testCenter, 12, 25, 12);
    }
    private int countRaft(BlockPos target) {
        int count = 0;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
            if (level.getBlockState(target.offset(x, -1, z)).is(ModBlocks.WOOD_STRUCTURE_ROOF.get())) count++;
        return count;
    }
    private void fuel() {
        ItemStack forms = new ItemStack(AddonRegistry.EMPLOYMENT_FORMS.get());
        check("forms_stackable_64", forms.getMaxStackSize() == 64);
        check("forms_forge_fuel_25600", ForgeHooks.getBurnTime(forms, net.minecraft.world.item.crafting.RecipeType.SMELTING) == 25600);
        check("forms_hbm_fuel_25600", ModuleBurnTime.getBurnTimeFromCache(forms) == 25600);
        BlockPos furnacePos = pos.offset(5, 0, 0);
        level.setBlock(furnacePos, Blocks.FURNACE.defaultBlockState(), 3);
        var furnace = (FurnaceBlockEntity) level.getBlockEntity(furnacePos);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON, 2)); furnace.setItem(1, new ItemStack(AddonRegistry.EMPLOYMENT_FORMS.get(), 4));
        AbstractFurnaceBlockEntity.serverTick(level, furnacePos, level.getBlockState(furnacePos), furnace);
        var nbt = furnace.saveWithFullMetadata();
        check("vanilla_consumes_one_of_four", furnace.getItem(1).getCount() == 3);
        check("four_forms_equal_64_coal", 4 * ItemEmploymentForms.BURN_TICKS == 64 * ForgeHooks.getBurnTime(new ItemStack(Items.COAL), net.minecraft.world.item.crafting.RecipeType.SMELTING));
        check("vanilla_burn_vanilla_short", nbt.getShort("BurnTime") == 25600);
        var observer = new Operator(level, UUID.randomUUID());
        var furnaceMenu = (FurnaceMenu) furnace.createMenu(3, observer.getInventory(), observer);
        int[] sync = {-1, -1, -1, -1};
        furnaceMenu.addSlotListener(new ContainerListener() {
            public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack) {}
            public void dataChanged(AbstractContainerMenu menu, int index, int value) { sync[index] = value; }
        });
        furnaceMenu.broadcastChanges();
        check("vanilla_fuel_display_fits_short", sync[0] == 25600 && sync[1] == 25600 && furnaceMenu.getLitProgress() == 13);
        var copy = new FurnaceBlockEntity(furnacePos, level.getBlockState(furnacePos)); copy.setLevel(level); copy.load(nbt);
        check("vanilla_fuel_nbt", copy.saveWithFullMetadata().getShort("BurnTime") == 25600);
        for (int i = 0; i < 205; i++) AbstractFurnaceBlockEntity.serverTick(level, furnacePos, level.getBlockState(furnacePos), furnace);
        check("vanilla_forms_smelts", furnace.getItem(2).is(Items.IRON_INGOT));
        var hbm = new com.hbm.tileentity.machine.TileEntityFurnaceIron(furnacePos.offset(2, 0, 0), ModBlocks.FURNACE_IRON.get().defaultBlockState());
        hbm.setLevel(level);
        hbm.getItemHandler().insertItem(0, new ItemStack(Items.RAW_IRON), false);
        hbm.getItemHandler().insertItem(1, forms.copy(), false); hbm.tick();
        check("hbm_forms_consumed_whole", hbm.getItemHandler().getStackInSlot(1).isEmpty());
        check("hbm_forms_burn_full", hbm.maxBurnTime == 25600 && hbm.burnTime > 25000);
    }
    private void checkCastingMolds() {
        var operator = new Operator(level, UUID.randomUUID());
        var menu = new com.hbm.inventory.container.ContainerAnvil(1, operator.getInventory(), 1);
        var blank = com.hbm.items.ModItems.MOLD_BASE.get();
        var pipes = com.hbm.items.ModItems.PIPE_STEEL.get();
        menu.getSlot(0).set(new ItemStack(pipes, 9));
        menu.getSlot(1).set(new ItemStack(blank));
        menu.clicked(2, 0, ClickType.PICKUP, operator);
        check("nine_pipes_craft_mold", menu.getCarried().is(com.hbm.items.ModItems.MOLD_PIPES.get())
                && menu.getSlot(1).getItem().isEmpty() && menu.getSlot(0).getItem().getCount() == 9);
        menu.setCarried(ItemStack.EMPTY);
        var small = com.hbm.items.ModItems.MOLD_INGOT.get();
        var large = com.hbm.items.ModItems.MOLD_INGOTS.get();
        menu.getSlot(1).set(new ItemStack(blank));
        menu.getSlot(0).set(new ItemStack(Items.IRON_INGOT, 1));
        check("one_ingot_previews_single_mold", menu.getSlot(2).getItem().is(small));
        menu.getSlot(0).set(new ItemStack(Items.IRON_INGOT, 8));
        check("eight_ingots_previews_single_mold", menu.getSlot(2).getItem().is(small));
        menu.getSlot(0).set(new ItemStack(Items.IRON_INGOT, 9));
        check("nine_ingots_preview_large_mold", menu.getSlot(2).getItem().is(large));
        menu.clicked(2, 0, ClickType.PICKUP, operator);
        check("normal_click_crafts_large_mold", menu.getCarried().is(large)
                && menu.getSlot(1).getItem().isEmpty() && menu.getSlot(0).getItem().getCount() == 9);
        menu.getSlot(0).set(new ItemStack(Items.IRON_INGOT, 64));
        menu.getSlot(1).set(new ItemStack(blank));
        var crafted = menu.quickMoveStack(operator, 2);
        check("shift_click_crafts_large_mold", crafted.is(large)
                && operator.getInventory().contains(new ItemStack(large))
                && menu.getSlot(1).getItem().isEmpty() && menu.getSlot(0).getItem().getCount() == 64);
    }

    private static int incomingSlot(SupplyCargo cargo, Item item) {
        for (int i = 0; i < SupplyCargo.CHAMBER_SIZE; i++) {
            if (cargo.receiving().getItem(i).is(item)) return i;
        }
        return -1;
    }

    private static int incomingCount(SupplyCargo cargo, Item item) {
        return cargo.receiving().countItem(item);
    }

    private static ItemStack take(SupplyCargo cargo, Item item, int amount) {
        int slot = incomingSlot(cargo, item);
        return slot < 0 ? ItemStack.EMPTY : cargo.receiving().removeItem(slot, amount);
    }

    private void checkMigrationAndQueue() {
        var old = new CompoundTag();
        var stacks = NonNullList.withSize(10, ItemStack.EMPTY);
        stacks.set(1, new ItemStack(AddonRegistry.CORPORATE_ROBES_KIT.get()));
        stacks.set(4, new ItemStack(ModAmmoItems.AMMO_M357_BP.get(), 16));
        stacks.set(6, new ItemStack(com.hbm.items.ModItems.DEFINITELYFOOD.get(), 6));
        ContainerHelper.saveAllItems(old, stacks);
        old.putInt("unlocked", 3 | (1 << 4));
        var cargo = SupplyCargo.load(old);
        check("legacy_claimed_tools_not_reissued", !cargo.issue(SupplyCargo.Shipment.TOOLS));
        check("legacy_partial_ammo_preserved", incomingCount(cargo, ModAmmoItems.AMMO_M357_BP.get()) == 16
                && !cargo.issue(SupplyCargo.Shipment.AMMO));
        check("legacy_locked_rations_wait_for_story", incomingCount(cargo, com.hbm.items.ModItems.DEFINITELYFOOD.get()) == 0);
        cargo = SupplyCargo.load(cargo.save());
        cargo.issue(SupplyCargo.Shipment.RATION);
        cargo.refillReceiving();
        check("legacy_locked_rations_keep_original_amount", incomingCount(cargo, com.hbm.items.ModItems.DEFINITELYFOOD.get()) == 6);

        var overflow = SupplyCargo.create();
        overflow.enqueue(java.util.Collections.nCopies(14, new ItemStack(Items.DIAMOND, 12)));
        overflow.refillReceiving();
        check("full_receive_keeps_waiting_stacks", incomingCount(overflow, Items.DIAMOND) == 7 * 12);
        overflow.sending().setItem(0, new ItemStack(Items.COPPER_INGOT, 3));
        overflow = SupplyCargo.load(overflow.save());
        check("outgoing_stage_survives_reload", overflow.sending().getItem(0).getCount() == 3);
        int gathered = 0;
        for (int i = 0; i < 14; i++) {
            gathered += take(overflow, Items.DIAMOND, 64).getCount();
            overflow.refillReceiving();
        }
        check("overflow_full_queue_delivered_once", gathered == 14 * 12 && incomingCount(overflow, Items.DIAMOND) == 0);
    }

    private static final String DELIVERY_FIXTURE = "hbm.test.delivery";
    private static final String MIXED_FIXTURE = "hbm.test.combined";

    private void registerDeliveryFixtures() {
        String delivery = DELIVERY_FIXTURE;
        String mixed = MIXED_FIXTURE;
        HBMQuests.register(new QuestDefinition.Builder(delivery).titleKey(delivery).descriptionKey(delivery)
                .objective(new QuestObjective("metal", QuestObjective.Kind.DELIVERY, 5,
                        List.of(() -> new ItemStack(Items.IRON_INGOT), () -> new ItemStack(Items.COPPER_INGOT))))
                .reward(new ItemStack(Items.DIAMOND, 2)).reward(new ItemStack(Items.EMERALD)).build());
        HBMQuests.register(new QuestDefinition.Builder(mixed).titleKey(mixed).descriptionKey(mixed)
                .objective(new QuestObjective("craft_a", QuestObjective.Kind.CRAFT, 1, List.of(() -> new ItemStack(Items.STICK))))
                .objective(new QuestObjective("craft_b", QuestObjective.Kind.CRAFT, 1, List.of(() -> new ItemStack(Items.BOWL))))
                .objective(new QuestObjective("supply", QuestObjective.Kind.DELIVERY, 2, List.of(() -> new ItemStack(Items.PAPER)))).build());
    }

    private void checkDelivery(Operator player, CorporateSoyuzMenu menu, SupplyCargo cargo) {
        String delivery = DELIVERY_FIXTURE;
        String mixed = MIXED_FIXTURE;
        QuestManager.assignQuest(player, delivery);
        QuestManager.assignQuest(player, mixed);
        var outgoing = cargo.sending();
        outgoing.setItem(0, new ItemStack(Items.COPPER_INGOT, 2));
        outgoing.setItem(1, new ItemStack(Items.DIRT, 7));
        check("staging_is_not_delivery", QuestManager.getPlayerQuests(player).get(delivery).progress("metal") == 0);
        int nonce = menu.sendToken();
        boolean enabled = AddonConfig.enableQuests;
        int stagedSlot = SupplyCargo.CHAMBER_SIZE;
        try {
            AddonConfig.enableQuests = false;
            check("disabled_delivery_rejects_submission", !menu.submit(player, nonce)
                    && menu.sendToken() == nonce && outgoing.getItem(0).getCount() == 2
                    && QuestManager.getPlayerQuests(player).get(delivery).progress("metal") == 0);
            check("disabled_delivery_cannot_stage", !menu.getSlot(stagedSlot).mayPlace(new ItemStack(Items.DIRT)));
            check("disabled_depot_stays_accessible", menu.stillValid(player) && menu.getSlot(0).mayPickup(player));
            var playerSlot = menu.getSlot(CorporateSoyuzMenu.FIRST_PLAYER_SLOT);
            var previous = playerSlot.getItem().copy();
            playerSlot.set(new ItemStack(Items.DIRT, 3));
            check("disabled_delivery_shift_insert_blocked", menu.quickMoveStack(player, CorporateSoyuzMenu.FIRST_PLAYER_SLOT).isEmpty()
                    && playerSlot.getItem().getCount() == 3 && outgoing.getItem(1).getCount() == 7);
            playerSlot.set(previous);
            menu.clicked(stagedSlot, 0, ClickType.PICKUP, player);
            check("disabled_delivery_can_retrieve_staged", outgoing.getItem(0).isEmpty()
                    && menu.getCarried().is(Items.COPPER_INGOT) && menu.getCarried().getCount() == 2);
            // Возвращаем тестовую заготовку для проверки возобновления после ON.
            outgoing.setItem(0, menu.getCarried().copy());
            menu.setCarried(ItemStack.EMPTY);
        } finally { AddonConfig.enableQuests = enabled; }
        check("partial_delivery_server_consumes_exactly", menu.submit(player, nonce) && outgoing.getItem(0).isEmpty()
                && outgoing.getItem(1).getCount() == 7 && QuestManager.getPlayerQuests(player).get(delivery).progress("metal") == 2);
        outgoing.setItem(0, new ItemStack(Items.IRON_INGOT, 5));
        check("replayed_confirmation_cannot_take_new_stack", !menu.submit(player, nonce) && outgoing.getItem(0).getCount() == 5);
        QuestManager.assignQuest(player, delivery);
        check("repeat_accept_keeps_partial_delivery", QuestManager.getPlayerQuests(player).get(delivery).progress("metal") == 2);
        var saved = IntroSoyuzData.load(IntroSoyuzData.get(level).save(new CompoundTag()));
        check("partial_delivery_and_staging_share_save", saved.quests(level).getPlayerQuests(player.getUUID()).get(delivery).progress("metal") == 2
                && saved.cargo.sending().getItem(0).getCount() == 5);
        outgoing.setItem(2, new ItemStack(Items.PAPER, 2));
        check("alternative_delivery_leaves_excess", menu.submit(player, menu.sendToken())
                && outgoing.getItem(0).getCount() == 2 && outgoing.getItem(1).getCount() == 7
                && QuestManager.hasCompletedQuest(player, delivery));
        check("delivery_keeps_all_rewards", incomingCount(cargo, Items.DIAMOND) == 2 && incomingCount(cargo, Items.EMERALD) == 1);
        check("mixed_delivery_first_waits_for_crafting", !QuestManager.hasCompletedQuest(player, mixed) && outgoing.getItem(2).isEmpty());
        event(player, Items.BOWL);
        check("mixed_waits_for_both_machines", !QuestManager.hasCompletedQuest(player, mixed));
        event(player, Items.STICK);
        check("mixed_completes_after_all_objectives", QuestManager.hasCompletedQuest(player, mixed));
        var fixture = HBMQuests.getQuest(mixed);
        var reverse = new QuestInstance(mixed);
        fixture.advance(reverse, QuestObjective.Kind.CRAFT, new ItemStack(Items.STICK), amount -> amount);
        fixture.advance(reverse, QuestObjective.Kind.CRAFT, new ItemStack(Items.BOWL), amount -> amount);
        int none = fixture.advance(reverse, QuestObjective.Kind.DELIVERY, new ItemStack(Items.PAPER, 2), amount -> 0);
        check("failed_removal_cannot_complete_mixed_quest", none == 0 && !fixture.objectivesMet(reverse));
        fixture.advance(reverse, QuestObjective.Kind.DELIVERY, new ItemStack(Items.PAPER, 2), amount -> amount);
        check("mixed_craft_first_then_delivery", fixture.objectivesMet(reverse));
        outgoing.clearContent();
        take(cargo, Items.DIAMOND, 64);
        take(cargo, Items.EMERALD, 64);
    }

    @Override public boolean tick(MinecraftServer server) {
        if (++tickCount != 1) return true;
        boolean enabled = AddonConfig.enableQuests;
        try {
            AddonConfig.enableQuests = true;
            registerDeliveryFixtures();
            if (Boolean.getBoolean("hbm.zeroShiftRestore")) {
                var saved = IntroSoyuzData.get(level);
                var operator = new Operator(level, saved.owner);
                check("restart_terminal_and_intro", saved.terminal == TerminalState.ACTIVE && saved.introSeen);
                var partial = QuestManager.getPlayerQuests(operator).get(DELIVERY_FIXTURE);
                check("restart_partial_delivery_and_unrelated_stack", partial != null && partial.progress("metal") == 2
                        && saved.cargo.sending().getItem(1).is(Items.DIRT) && saved.cargo.sending().getItem(1).getCount() == 7);
                check("restart_claimed_starter", incomingCount(saved.cargo, AddonRegistry.CORPORATE_TOOLS_KIT.get()) == 0);
                check("restart_partial_ammo_16", incomingCount(saved.cargo, ModAmmoItems.AMMO_M357_BP.get()) == 16);
                check("restart_unclaimed_weapon", incomingCount(saved.cargo, ModGunItems.GUN_LIGHT_REVOLVER.get()) == 1);
                check("restart_three_completed_quests", QuestManager.hasCompletedQuest(operator, HBMQuests.FIND)
                        && QuestManager.hasCompletedQuest(operator, HBMQuests.FURNACE) && QuestManager.hasCompletedQuest(operator, HBMQuests.ANVIL));
                int count = operator.notices; IntroSoyuzController.sync(operator);
                check("restart_sync_no_reissued_notice", operator.notices == count && QuestManager.hasActiveQuest(operator, HBMQuests.AMMO_PRESS));
                var source = server.createCommandSourceStack();
                server.getCommands().performPrefixedCommand(source, "hbm_supply restore");
                check("admin_command_restore", level.getBlockEntity(saved.landing) instanceof TileEntityCorporateSoyuzCapsule restored
                        && restored.cargo() == saved.cargo);
                var remaining = saved.cargo.save();
                server.getCommands().performPrefixedCommand(source, "hbm_supply remove");
                check("admin_command_remove", level.getBlockState(saved.landing).isAir());
                server.getCommands().performPrefixedCommand(source, "hbm_supply restore");
                server.getCommands().performPrefixedCommand(source, "hbm_supply restore");
                check("admin_repeat_restore_no_refill", remaining.equals(saved.cargo.save()));
                metric("checks", checks.size()); finish(checks.stream().allMatch(c -> c.pass)); return true;
            }
            checkCastingMolds();
            waterLandingChecks();
            var player = new Operator(level, UUID.randomUUID());
            var tile = land(player); var data = IntroSoyuzData.get(level);
            check("lands_corporate_block", tile != null && level.getBlockState(pos).is(AddonRegistry.CORPORATE_SOYUZ.get()) && data.phase == IntroSoyuzData.LANDED);
            var cargo = data.cargo;
            checkMigrationAndQueue();
            check("starters_available_and_later_deliveries_absent",
                    incomingCount(cargo, AddonRegistry.CORPORATE_TOOLS_KIT.get()) == 1
                            && incomingCount(cargo, AddonRegistry.CORPORATE_ROBES_KIT.get()) == 1
                            && incomingCount(cargo, ModGunItems.GUN_LIGHT_REVOLVER.get()) == 0
                            && incomingCount(cargo, AddonRegistry.EMPLOYMENT_FORMS.get()) == 0);
            check("ammo_configuration_compatible", com.hbm.items.weapon.sedna.factory.BulletConfigRegistry.m357_bp.ammo.is(ModAmmoItems.AMMO_M357_BP.get()));
            var menu = open(player, tile); player.containerMenu = menu;
            check("no_hopper_container", !((Object) tile instanceof net.minecraft.world.Container));
            check("no_inventory_capability", !tile.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent());
            var stranger = new Operator(level, UUID.randomUUID()); stranger.setPos(8.5, 110, 9.5);
            check("other_owner_menu_invalid", !menu.stillValid(stranger));
            IntroSoyuzController.onCorporateCapsuleOpened(stranger, tile);
            check("other_owner_no_terminal", data.terminal == TerminalState.NOT_INSTALLED);
            event(player, ModBlocks.FURNACE_IRON.get().asItem());
            event(player, ModBlocks.ANVIL_IRON.get().asItem());
            check("early_crafts_not_recorded", !QuestManager.hasCompletedQuest(player, HBMQuests.FURNACE) && !QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL));
            AddonConfig.enableQuests = false; IntroSoyuzController.onCorporateCapsuleOpened(player, tile);
            check("disabled_install_ignored", data.terminal == TerminalState.NOT_INSTALLED); AddonConfig.enableQuests = true;
            IntroSoyuzController.onCorporateCapsuleOpened(player, tile);
            check("terminal_and_find", data.terminal == TerminalState.ACTIVE && QuestManager.hasCompletedQuest(player, HBMQuests.FIND));
            check("industrial_quests_active_together", HBMQuests.INDUSTRIAL_START.stream().allMatch(id -> QuestManager.hasActiveQuest(player, id)));
            check("forms_reward_at_find", incomingCount(cargo, AddonRegistry.EMPLOYMENT_FORMS.get()) == 4);
            var installedCargo = cargo.save();
            int notices = player.notices;
            IntroSoyuzController.onCorporateCapsuleOpened(player, tile);
            check("repeat_open_no_install_or_fill", player.notices == notices && installedCargo.equals(cargo.save()));
            check("two_nine_slot_chambers", menu.slots.size() == 54);
            check("receiving_read_only_sending_editable", !menu.getSlot(0).mayPlace(new ItemStack(Items.DIRT))
                    && menu.getSlot(9).mayPlace(new ItemStack(Items.DIRT)));
            var stale = tile.saveWithFullMetadata();
            menu.clicked(0, 0, ClickType.PICKUP, player);
            check("starter_claimed", menu.getCarried().is(AddonRegistry.CORPORATE_TOOLS_KIT.get()) && !menu.getSlot(0).hasItem());
            menu.setCarried(ItemStack.EMPTY); menu.quickMoveStack(player, 1);
            check("starter_shift_claimed", !menu.getSlot(1).hasItem() && player.getInventory().contains(new ItemStack(AddonRegistry.CORPORATE_ROBES_KIT.get())));
            tile.load(stale);
            check("stale_block_nbt_no_duplicate", !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem());
            player.getInventory().clearContent();
            QuestManager.completeQuest(player, HBMQuests.FURNACE); QuestManager.abandonQuest(player, HBMQuests.FURNACE);
            check("old_api_cannot_change_story", QuestManager.hasActiveQuest(player, HBMQuests.FURNACE));
            event(player, Items.FURNACE); event(player, Items.ANVIL);
            check("vanilla_crafts_ignored", !QuestManager.hasCompletedQuest(player, HBMQuests.FURNACE) && !QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL));
            player.creative = true; event(player, ModBlocks.FURNACE_IRON.get().asItem()); player.creative = false;
            check("creative_craft_ignored", !QuestManager.hasCompletedQuest(player, HBMQuests.FURNACE));
            AddonConfig.enableQuests = false; event(player, ModBlocks.FURNACE_IRON.get().asItem()); AddonConfig.enableQuests = true;
            check("disabled_craft_ignored", !QuestManager.hasCompletedQuest(player, HBMQuests.FURNACE));
            checkDelivery(player, menu, cargo);
            notices = player.notices;
            for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-8, -1, -8), pos.offset(8, -1, 8)))
                level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
            var pigeonArea = new net.minecraft.world.phys.AABB(pos).inflate(12);
            var pigeons = com.hbm.entity.ModEntities.PIGEON.get();
            int pigeonsBefore = level.getEntities(pigeons, pigeonArea, bird -> true).size();
            event(player, ModBlocks.ANVIL_STEEL.get().asItem());
            check("wrong_tier_ignored", !QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL)
                    && !QuestManager.hasActiveQuest(player, HBMQuests.ANVIL_TIER_2));
            event(player, ModBlocks.ANVIL_LEAD.get().asItem());
            check("lead_anvil_completes_tier_1", QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL));
            int flock = level.getEntities(pigeons, pigeonArea, bird -> true).size() - pigeonsBefore;
            check("anvil_first_spawns_flock", data.birdsCompleted && flock >= 15 && flock <= 20);
            check("ammo_press_opens_only_after_birds", QuestManager.hasActiveQuest(player, HBMQuests.AMMO_PRESS));
            var sleepingBag = take(cargo, AddonRegistry.SLEEPING_BAG.get(), 1);
            check("anvil_grants_single_sleeping_bag", sleepingBag.is(AddonRegistry.SLEEPING_BAG.get())
                    && take(cargo, AddonRegistry.SLEEPING_BAG.get(), 1).isEmpty());
            var camp = pos.offset(0, 0, -4);
            player.setYRot(0);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sleepingBag);
            var hit = new net.minecraft.world.phys.BlockHitResult(
                    net.minecraft.world.phys.Vec3.atCenterOf(camp.below()), Direction.UP, camp.below(), false);
            sleepingBag.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(
                    player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            var bagBlock = AddonRegistry.SLEEPING_BAG_BLOCK.get();
            check("sleeping_bag_places_both_halves", level.getBlockState(camp).is(bagBlock)
                    && level.getBlockState(camp.south()).is(bagBlock));
            checkSleepingBagShapes(camp, bagBlock);
            player.setRespawnPosition(level.dimension(), pos, 0, true, false);
            player.setRespawnPosition(level.dimension(), camp.south(), 0, false, false);
            check("sleeping_bag_preserves_spawn", pos.equals(player.getRespawnPosition()));
            checkSleepingBagDrop(player, camp, camp, "foot");
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(AddonRegistry.SLEEPING_BAG.get()));
            player.getMainHandItem().getItem().useOn(new net.minecraft.world.item.context.UseOnContext(
                    player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            checkSleepingBagDrop(player, camp, camp.south(), "head");
            check("blast_furnace_still_locked", !QuestManager.hasActiveQuest(player, HBMQuests.BLAST_FURNACE));
            craft(player, true, false);
            var bag = take(cargo, AddonRegistry.CORPORATE_PRODUCE_BAG.get(), 1);
            check("furnace_grants_single_bag", bag.is(AddonRegistry.CORPORATE_PRODUCE_BAG.get()) && take(cargo, AddonRegistry.CORPORATE_PRODUCE_BAG.get(), 1).isEmpty());
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, bag);
            bag.getItem().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
            check("bag_contains_four_vanilla_stacks", bag.isEmpty()
                    && java.util.List.of(Items.POTATO, Items.BEETROOT, Items.CARROT, Items.BREAD).stream()
                    .allMatch(item -> player.getInventory().countItem(item) == 16));
            player.getInventory().clearContent();
            check("no_direct_forms_reward", !player.getInventory().contains(new ItemStack(AddonRegistry.EMPLOYMENT_FORMS.get())));
            menu = open(player, tile); player.containerMenu = menu; menu.quickMoveStack(player, incomingSlot(cargo, AddonRegistry.EMPLOYMENT_FORMS.get()));
            check("forms_claimed_once", incomingCount(cargo, AddonRegistry.EMPLOYMENT_FORMS.get()) == 0);
            check("four_forms_received", player.getInventory().countItem(AddonRegistry.EMPLOYMENT_FORMS.get()) == 4);
            player.getInventory().clearContent();
            event(player, ModBlocks.MACHINE_PRESS.get().asItem());
            check("press_grants_ten_rations", incomingCount(cargo, com.hbm.items.ModItems.DEFINITELYFOOD.get()) == 10);
            check("weapon_cells_unlocked", incomingCount(cargo, ModGunItems.GUN_LIGHT_REVOLVER.get()) == 1 && incomingCount(cargo, ModAmmoItems.AMMO_M357_BP.get()) == 32);
            check("no_direct_weapon_reward", player.getInventory().isEmpty());
            check("blast_furnace_independent_of_ammo_press", QuestManager.hasActiveQuest(player, HBMQuests.BLAST_FURNACE)
                    && !QuestManager.hasCompletedQuest(player, HBMQuests.AMMO_PRESS));
            var constructions = com.hbm.inventory.recipes.AnvilRecipes.getConstruction();
            int blastRecipe = java.util.stream.IntStream.range(0, constructions.size())
                    .filter(i -> constructions.get(i).output.stream()
                            .anyMatch(output -> output.stack.is(ModBlocks.MACHINE_BLAST_FURNACE.get().asItem())))
                    .findFirst().orElseThrow();
            player.getInventory().add(new ItemStack(Blocks.STONE_BRICKS, 4));
            player.getInventory().add(new ItemStack(com.hbm.items.ModItems.INGOT_FIREBRICK.get(), 32));
            player.getInventory().add(new ItemStack(com.hbm.items.ModItems.PLATE_COPPER.get(), 8));
            var anvil = new com.hbm.inventory.container.ContainerAnvil(3, player.getInventory(), 1);
            anvil.tryCraft(blastRecipe, false);
            check("anvil_output_completes_blast_furnace", QuestManager.hasCompletedQuest(player, HBMQuests.BLAST_FURNACE)
                    && player.getInventory().contains(new ItemStack(ModBlocks.MACHINE_BLAST_FURNACE.get())));
            check("tier_2_activated_after_blast", QuestManager.hasActiveQuest(player, HBMQuests.ANVIL_TIER_2));
            check("no_second_flock", level.getEntities(pigeons, pigeonArea, bird -> true).size() == pigeonsBefore + flock);
            check("no_xp_reward", player.totalExperience == 0);
            int doneNotices = player.notices;
            event(player, ModBlocks.FURNACE_IRON.get().asItem()); event(player, ModBlocks.ANVIL_IRON.get().asItem());
            check("completion_notifications_once", player.notices == doneNotices && doneNotices == notices + 4);
            event(player, ModBlocks.MACHINE_AUTOSAW.get().asItem());
            check("new_quests_wait_for_tier_2", HBMQuests.TIER_TWO.stream()
                    .noneMatch(id -> QuestManager.hasActiveQuest(player, id)));
            anvil.getSlot(0).set(new ItemStack(ModBlocks.ANVIL_LEAD.get()));
            anvil.getSlot(1).set(new ItemStack(com.hbm.items.ModItems.INGOT_STEEL.get(), 10));
            player.containerMenu = anvil;
            anvil.quickMoveStack(player, 2);
            check("smithing_completes_tier_2", QuestManager.hasCompletedQuest(player, HBMQuests.ANVIL_TIER_2)
                    && player.getInventory().contains(new ItemStack(ModBlocks.ANVIL_STEEL.get())));
            check("tier_2_opens_four_quests", HBMQuests.TIER_TWO.stream()
                    .allMatch(id -> QuestManager.hasActiveQuest(player, id)));
            event(player, ModBlocks.MACHINE_THRESHER.get().asItem());
            event(player, ModBlocks.MACHINE_THRESHER.get().asItem());
            check("thresher_alone_does_not_complete_pair", !QuestManager.hasCompletedQuest(player, HBMQuests.FIELD_MACHINES));
            var partial = IntroSoyuzData.load(data.save(new CompoundTag())).quests(level).getPlayerQuests(player.getUUID()).get(HBMQuests.FIELD_MACHINES);
            check("partial_craft_survives_reload", partial.progress("machine_0") == 0 && partial.progress("machine_1") == 1);
            event(player, ModBlocks.MACHINE_WOOD_BURNER.get().asItem());
            check("wood_burner_alone_does_not_complete_pair", !QuestManager.hasCompletedQuest(player, HBMQuests.ASSEMBLY_LINE));
            event(player, ModBlocks.HEATER_OVEN.get().asItem());
            event(player, ModBlocks.MACHINE_CRUCIBLE.get().asItem());
            check("crucible_craft_waits_for_steel", !QuestManager.hasCompletedQuest(player, HBMQuests.CRUCIBLE));
            var crucibleMenu = open(player, tile);
            player.containerMenu = crucibleMenu;
            cargo.sending().setItem(0, new ItemStack(com.hbm.items.ModItems.PLATE_STEEL.get(), 19));
            check("crucible_accepts_only_sixteen_plates", crucibleMenu.submit(player, crucibleMenu.sendToken())
                    && cargo.sending().getItem(0).getCount() == 3 && QuestManager.hasCompletedQuest(player, HBMQuests.CRUCIBLE));
            var crowbar = com.hbm.items.ModToolItems.CROWBAR.get();
            check("crucible_queues_one_crowbar", incomingCount(cargo, crowbar) == 1);
            take(cargo, crowbar, 1);
            IntroSoyuzController.sync(player);
            check("crucible_crowbar_is_not_reissued", incomingCount(cargo, crowbar) == 0);
            event(player, ModBlocks.MACHINE_AUTOSAW.get().asItem());
            event(player, ModBlocks.MACHINE_ASSEMBLY_MACHINE.get().asItem());
            check("tier_2_completes_all_four_quests", HBMQuests.TIER_TWO.stream()
                    .allMatch(id -> QuestManager.hasCompletedQuest(player, id)));
            menu = open(player, tile); player.containerMenu = menu;
            var casing = com.hbm.items.ModItems.CASING_BAG.get();
            check("casing_bag_waits_for_ammo_press", incomingSlot(cargo, casing) < 0);
            event(player, ModBlocks.MACHINE_AMMO_PRESS.get().asItem());
            var casingBag = menu.quickMoveStack(player, incomingSlot(cargo, casing));
            check("ammo_press_grants_one_casing_bag", QuestManager.hasCompletedQuest(player, HBMQuests.AMMO_PRESS)
                    && casingBag.is(casing) && casingBag.getCount() == 1);
            event(player, ModBlocks.MACHINE_AMMO_PRESS.get().asItem());
            IntroSoyuzController.sync(player);
            var reloadedCargo = SupplyCargo.load(cargo.save());
            check("casing_bag_reward_cannot_be_claimed_twice", incomingSlot(cargo, casing) < 0
                    && !reloadedCargo.issue(SupplyCargo.Shipment.CASING_BAG));
            var ammo = ModAmmoItems.AMMO_M357_BP.get();
            var weapon = ModGunItems.GUN_LIGHT_REVOLVER.get();
            int ammoSlot = incomingSlot(cargo, ammo);
            stale = tile.saveWithFullMetadata(); menu.clicked(ammoSlot, 1, ClickType.PICKUP, player);
            check("partial_ammo_claim", menu.getCarried().getCount() == 16 && incomingCount(cargo, ammo) == 16);
            tile.load(stale); check("partial_stale_nbt_no_duplicate", incomingCount(cargo, ammo) == 16);
            menu.quickMoveStack(player, ammoSlot); menu.quickMoveStack(player, incomingSlot(cargo, weapon));
            check("ammo_and_weapon_claimed", incomingCount(cargo, ammo) == 0 && incomingCount(cargo, weapon) == 0);
            check("claimed_deliveries_never_refill", !cargo.issue(SupplyCargo.Shipment.AMMO));
            var loaded = IntroSoyuzData.load(data.save(new CompoundTag()));
            check("cargo_nbt_remaining_states", loaded.cargo.save().equals(cargo.save()));
            check("terminal_nbt", loaded.terminal == TerminalState.ACTIVE && loaded.birdsCompleted && incomingCount(loaded.cargo, AddonRegistry.CORPORATE_PRODUCE_BAG.get()) == 0);
            IntroSoyuzController.markIntroSeen(player);
            check("intro_seen_persists", IntroSoyuzData.load(data.save(new CompoundTag())).introSeen);
            var q = data.quests(level);
            check("three_quests_history_nbt", QuestWorldData.load(q.save(new CompoundTag())).getCompletedOneTimeQuests(player.getUUID())
                    .containsAll(Set.of(HBMQuests.FIND, HBMQuests.FURNACE, HBMQuests.ANVIL)));
            var respawn = new Operator(level, player.getUUID()); IntroSoyuzController.sync(respawn);
            check("new_player_instance_keeps_progress", QuestManager.hasCompletedQuest(respawn, HBMQuests.ANVIL));
            var nether = server.getLevel(net.minecraft.world.level.Level.NETHER);
            var traveler = new Operator(nether, player.getUUID()); IntroSoyuzController.sync(traveler);
            check("dimension_shared_ledger", IntroSoyuzData.get(nether).cargo == cargo && QuestManager.hasCompletedQuest(traveler, HBMQuests.ANVIL));
            check("unbreakable_hardness", level.getBlockState(pos).getDestroySpeed(level, pos) < 0);
            check("piston_blocked", level.getBlockState(pos).getPistonPushReaction() == PushReaction.BLOCK);
            check("survival_cannot_destroy", !AddonRegistry.CORPORATE_SOYUZ.get().onDestroyedByPlayer(level.getBlockState(pos), level, pos, player, true, level.getFluidState(pos)));
            check("bedrock_explosion_resistance", AddonRegistry.CORPORATE_SOYUZ.get().getExplosionResistance() == Blocks.BEDROCK.getExplosionResistance());
            level.explode(null, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 4, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
            check("explosion_preserves_capsule", level.getBlockEntity(pos) == tile);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            check("admin_removal_keeps_ledger", data.cargo == cargo && incomingCount(cargo, ammo) == 0);
            level.setBlock(pos, AddonRegistry.CORPORATE_SOYUZ.get().defaultBlockState(), 3);
            tile = (TileEntityCorporateSoyuzCapsule) level.getBlockEntity(pos); tile.bind(data.delivery); tile.load(stale);
            check("admin_restore_no_refill", tile.cargo() == cargo && incomingCount(cargo, weapon) == 0 && incomingCount(cargo, ammo) == 0);
            var normal = new TileEntitySoyuzCapsule(pos.offset(1,0,0), ModBlocks.SOYUZ_CAPSULE.get().defaultBlockState());
            check("ordinary_capsule_still_19_slots", normal.getContainerSize() == 19 && normal.isEmpty());
            check("ordinary_capsule_still_breakable", ModBlocks.SOYUZ_CAPSULE.get().defaultBlockState().getDestroySpeed(level, pos) >= 0);
            var shift = new Operator(level, UUID.randomUUID()); tile = land(shift);
            IntroSoyuzController.onCorporateCapsuleOpened(shift, tile);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            craft(shift, true, true); craft(shift, false, true);
            check("unlock_without_loaded_capsule", incomingCount(data.cargo, AddonRegistry.EMPLOYMENT_FORMS.get()) == 4
                    && incomingCount(data.cargo, AddonRegistry.CORPORATE_PRODUCE_BAG.get()) == 1 && !data.birdsCompleted
                    && !QuestManager.hasActiveQuest(shift, HBMQuests.AMMO_PRESS));
            var unclaimed = data.cargo.save();
            event(shift, ModBlocks.ANVIL_IRON.get().asItem());
            level.setBlock(pos, AddonRegistry.CORPORATE_SOYUZ.get().defaultBlockState(), 3);
            tile = (TileEntityCorporateSoyuzCapsule) level.getBlockEntity(pos); tile.bind(data.delivery);
            check("reload_keeps_unlocked_unclaimed", tile.cargo().save().equals(unclaimed));
            event(shift, ModBlocks.MACHINE_PRESS.get().asItem());
            check("third_quest_retries_birds", data.birdsCompleted && QuestManager.hasActiveQuest(shift, HBMQuests.AMMO_PRESS));
            fuel();
            IntroSoyuzController.markIntroSeen(shift);
            take(data.cargo, AddonRegistry.CORPORATE_TOOLS_KIT.get(), 1); take(data.cargo, ModAmmoItems.AMMO_M357_BP.get(), 16); data.setDirty();
            QuestManager.assignQuest(shift, DELIVERY_FIXTURE);
            var depot = open(shift, tile);
            shift.containerMenu = depot;
            data.cargo.sending().setItem(0, new ItemStack(Items.IRON_INGOT, 2));
            data.cargo.sending().setItem(1, new ItemStack(Items.DIRT, 7));
            check("save_checkpoint_has_partial_delivery", depot.submit(shift, depot.sendToken())
                    && QuestManager.getPlayerQuests(shift).get(DELIVERY_FIXTURE).progress("metal") == 2);
            level.getDataStorage().save();
            level.save(null, true, false);
            metric("checks", checks.size()); finish(checks.stream().allMatch(c -> c.pass));
        } catch (Throwable e) { e.printStackTrace(); check("exception_" + e.getClass().getSimpleName(), false); finish(false); }
        finally { AddonConfig.enableQuests = enabled; }
        return true;
    }
}
