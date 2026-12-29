package com.hbm_addons.test;

import com.hbm.api.fluid.FluidNet;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.EntityDigammaSpear;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.entity.projectile.EntityRBMKDebris.Fragment;
import com.hbm.handler.radiation.RadiationEvents;
import net.minecraft.nbt.CompoundTag;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.ModItems;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.tileentity.storage.TileEntityMachineFluidTank;
import com.hbm.tileentity.machine.TileEntitySteamEngine;
import com.hbm.uninos.UniNodespace;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.api.fluid.IFluidReceiver;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

public final class RBMKMeltdownTestRunner extends TestRunner {
    private static final BlockPos FUEL = new BlockPos(2, 200, 2);
    private static final BlockPos CONNECTED = FUEL.east();
    private static final BlockPos ISOLATED = FUEL.east(4);
    private static final BlockPos DIGAMMA = FUEL.north(10);
    private final FakePlayer player;
    private TileEntityRBMKColumn fuel;
    private boolean previousRule;

    public RBMKMeltdownTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_meltdown"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        var rule = level.getGameRules().getRule(MainRegistry.RBMK_DISABLE_MELTDOWNS);
        if (tickCount == 1) {
            clearArea(FUEL, 8, 8, 8);
            level.getEntitiesOfClass(EntityRBMKDebris.class, new AABB(FUEL).inflate(24)).forEach(Entity::discard);
            fuel = place(ModBlocks.RBMK_ROD.get(), FUEL);
            TileEntityRBMKColumn connected = place(ModBlocks.RBMK_BLANK.get(), CONNECTED);
            TileEntityRBMKColumn isolated = place(ModBlocks.RBMK_BLANK.get(), ISOLATED);
            boolean formed = fuel != null && connected != null && isolated != null;
            check("columns_formed", formed);
            if (!formed) {
                finish(false);
                return true;
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RBMK_FUEL_PO210BE.get()));
            fuel.interact(player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            RBMKColumn block = (RBMKColumn) connected.getBlockState().getBlock();
            check("connected_column_capped", block.installLid(level, CONNECTED, RBMKColumn.Lid.OPAQUE));
            previousRule = rule.get();
            rule.set(true, server);
            fuel.setHeat(5000);
        }
        if (tickCount == 3) {
            check("disabled_meltdown_preserves_column", level.getBlockEntity(FUEL) == fuel);
            check("disabled_meltdown_ejects_no_fragments", level.getEntitiesOfClass(
                    EntityRBMKDebris.class, new AABB(FUEL).inflate(8)).isEmpty());
            rule.set(false, server);
            fuel.setHeat(5000);
        }
        if (tickCount == 5) {
            check("fuel_column_melts_into_corium", level.getBlockState(FUEL).is(ModBlocks.CORIUM_BLOCK.get()));
            check("connected_column_turns_into_radiating_debris", level.getBlockState(CONNECTED).is(ModBlocks.PRIBRIS_RADIATING.get()));
            check("removed_columns_have_no_orphan_block_entities",
                    level.getBlockEntity(FUEL) == null && level.getBlockEntity(CONNECTED) == null);
            check("disconnected_column_survives", level.getBlockEntity(ISOLATED) instanceof TileEntityRBMKColumn);
            check("meltdown_does_not_drop_intact_fuel_or_lid",
                    level.getEntitiesOfClass(ItemEntity.class, new AABB(FUEL).inflate(4),
                            entity -> entity.getItem().is(ModItems.RBMK_FUEL_PO210BE.get())
                                    || entity.getItem().is(ModItems.RBMK_LID.get())).isEmpty());
            check("safe_removal_flag_restored", !BlockDummyable.safeRem);
            verifyDebris();
            check("ordinary_meltdown_has_no_spear", level.getEntitiesOfClass(EntityDigammaSpear.class,
                    new AABB(FUEL).expandTowards(0, 110, 0).inflate(8)).isEmpty());
            BlockPos debris = ISOLATED.south(6);
            level.setBlockAndUpdate(debris, ModBlocks.PRIBRIS_RADIATING.get().defaultBlockState());
            RadiationEvents.setRadiation(level, debris, 0);
        }
        if (tickCount == 40) {
            verifyDigammaMeltdown();
        }
        if (tickCount == 50) {
            check("digamma_debris_converts_corium", level.getBlockState(DIGAMMA).is(ModBlocks.PRIBRIS_DIGAMMA.get()));
            check("digamma_debris_spreads_up_column", level.getBlockState(DIGAMMA.east().above())
                    .is(ModBlocks.PRIBRIS_DIGAMMA.get()));
            check("digamma_debris_preserves_unrelated_blocks", level.getBlockState(DIGAMMA.east(2)).is(Blocks.STONE));
            check("radiating_debris_emits", RadiationEvents.getRadiation(level, ISOLATED.south(6)) > 0);
            verifyDismantling(server);
            verifyColumnHeight(server);
            verifyOverpressure(server, FUEL.west(10), true);
            verifyOverpressure(server, FUEL.west(10).south(8), false);
            verifyLidCollisionAndLifetime(server);
            level.getEntitiesOfClass(EntityRBMKDebris.class, new AABB(FUEL).inflate(24)).forEach(Entity::discard);
            rule.set(previousRule, server);
            finish(checks.stream().allMatch(check -> check.pass));
            return true;
        }
        return false;
    }

    private void verifyDigammaMeltdown() {
        clearArea(DIGAMMA, 3, 5, 3);
        var column = place(ModBlocks.RBMK_ROD.get(), DIGAMMA);
        place(ModBlocks.RBMK_BLANK.get(), DIGAMMA.east());
        level.setBlockAndUpdate(DIGAMMA.east(2), Blocks.STONE.defaultBlockState());
        ItemStack rod = new ItemStack(ModItems.RBMK_FUEL_DRX.get());
        rod.getOrCreateTag().putDouble("hull", 1600);
        player.setItemInHand(InteractionHand.MAIN_HAND, rod);
        column.interact(player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.destroyBlock(DIGAMMA.above(RBMKColumn.COLUMN_HEIGHT), false);
        check("drx_meltdown_seeds_digamma_debris", level.getBlockState(DIGAMMA.east()).is(ModBlocks.PRIBRIS_DIGAMMA.get()));
        var spears = level.getEntitiesOfClass(EntityDigammaSpear.class, new AABB(DIGAMMA.above(100)).inflate(2));
        check("drx_meltdown_spawns_one_centered_spear", spears.size() == 1
                && spears.get(0).getX() == DIGAMMA.getX() + 1
                && spears.get(0).getY() == DIGAMMA.getY() + 100);
        for (var spear : spears) {
            BlockPos floor = DIGAMMA.north(3).above(3);
            level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
            spear.setPos(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 0.5);
            for (int i = 0; i < 50; i++) spear.tick();
            var restored = new EntityDigammaSpear(ModEntities.DIGAMMA_SPEAR.get(), level);
            restored.load(spear.saveWithoutId(new CompoundTag()));
            for (int i = 0; i < 50; i++) restored.tick();
            check("digamma_spear_charge_survives_reload", !restored.isRemoved()
                    && restored.getY() == floor.getY() + 1);
            restored.tick();
            check("digamma_spear_discharges_after_landing", restored.isRemoved());
            spear.discard();
            level.removeBlock(floor, false);
        }
    }

    private void verifyDebris() {
        var fragments = level.getEntitiesOfClass(EntityRBMKDebris.class, new AABB(FUEL).inflate(8));
        long fuelCount = fragments.stream().filter(entity -> entity.fragment() == Fragment.FUEL).count();
        long beamCount = fragments.stream().filter(entity -> entity.fragment() == Fragment.BEAM).count();
        check("fuel_and_blank_eject_matching_debris", fuelCount >= 1 && fuelCount <= 3
                && beamCount >= 1 && beamCount <= 2
                && fragments.stream().anyMatch(entity -> entity.fragment() == Fragment.CASING));
        var lid = fragments.stream().filter(entity -> entity.fragment() == Fragment.LID).findFirst().orElse(null);
        check("lid_is_ejected_upward", lid != null && lid.getY() >= CONNECTED.getY() + 4
                && lid.getDeltaMovement().y > 0);
        if (lid != null) {
            CompoundTag tag = lid.saveWithoutId(new CompoundTag());
            var loaded = new EntityRBMKDebris(ModEntities.RBMK_DEBRIS.get(), level);
            loaded.load(tag);
            check("fragment_type_and_motion_survive_reload", loaded.fragment() == Fragment.LID
                    && loaded.getDeltaMovement().equals(lid.getDeltaMovement()));
            lid.interact(player, InteractionHand.MAIN_HAND);
            check("fragment_can_be_collected", lid.isRemoved()
                    && player.getInventory().contains(new ItemStack(ModItems.RBMK_LID.get())));
        }
    }

    private void verifyOverpressure(MinecraftServer server, BlockPos fuelPos, boolean enabled) {
        BlockPos boiler = fuelPos.west();
        BlockPos first = boiler.below();
        BlockPos tail = first.north(4);
        BlockPos tankPos = tail.west();
        BlockPos enginePos = tail.north();
        BlockPos isolated = first.south(2);
        BlockPos water = first.west();
        String suffix = enabled ? "enabled" : "disabled";
        clearArea(boiler, 3, 5, 6);
        prepareDismantling(fuelPos, 1600);
        place(ModBlocks.RBMK_BOILER.get(), boiler);
        for (int i = 0; i < 5; i++) placePipe(first.north(i), Fluids.STEAM.get());
        placePipe(isolated, Fluids.STEAM.get());
        placePipe(water, Fluids.WATER.get());

        BlockDummyable tankBlock = (BlockDummyable) ModBlocks.MACHINE_FLUIDTANK.get();
        level.setBlockAndUpdate(tankPos, tankBlock.getCoreState(Direction.NORTH));
        var tank = (TileEntityMachineFluidTank) level.getBlockEntity(tankPos);
        tank.setFluidType(Fluids.STEAM.get());

        BlockDummyable engineBlock = (BlockDummyable) ModBlocks.MACHINE_STEAM_ENGINE.get();
        level.setBlockAndUpdate(enginePos, engineBlock.getCoreState(Direction.NORTH));
        var engine = (TileEntitySteamEngine) level.getBlockEntity(enginePos);

        UniNodespace.tick();
        var node = UniNodespace.getNode(level, first, Fluids.STEAM.get().getNetworkProvider());
        if (node == null || !(node.getNet() instanceof FluidNet net)) {
            check("steam_network_formed_" + suffix, false);
            return;
        }
        tank.trySubscribe(Fluids.STEAM.get(), level, tail, Direction.EAST);
        engine.trySubscribe(Fluids.STEAM.get(), level, tail, Direction.SOUTH);
        check("steam_network_formed_" + suffix, net.getLinks().size() == 5
                && net.isReceiver(tank) && net.isReceiver(engine));

        var rule = level.getGameRules().getRule(MainRegistry.RBMK_MELTDOWN_OVERPRESSURE);
        boolean previous = rule.get();
        try {
            rule.set(enabled, server);
            level.destroyBlock(fuelPos.above(RBMKColumn.COLUMN_HEIGHT), false);
            int intact = 0;
            for (int i = 0; i < 5; i++) {
                if (level.getBlockState(first.north(i)).is(ModBlocks.FLUID_DUCT.get())) intact++;
            }
            check("steam_duct_rupture_count_" + suffix, intact == (enabled ? 4 : 5));
            check("steam_receiver_outcome_" + suffix, level.getBlockEntity(tankPos) == tank
                    && tank.hasExploded == enabled && (level.getBlockEntity(enginePos) == engine) != enabled);
            check("unrelated_ducts_preserved_" + suffix, level.getBlockState(isolated).is(ModBlocks.FLUID_DUCT.get())
                    && level.getBlockState(water).is(ModBlocks.FLUID_DUCT.get()));
        } finally {
            rule.set(previous, server);
        }
    }

    private void placePipe(BlockPos pos, FluidTypeHBM type) {
        level.setBlockAndUpdate(pos, ModBlocks.FLUID_DUCT.get().defaultBlockState());
        var pipe = (TileEntityPipeBaseNT) level.getBlockEntity(pos);
        pipe.setFluidType(type);
        pipe.tick();
    }

    private void verifyLidCollisionAndLifetime(MinecraftServer server) {
        BlockPos roof = FUEL.north(6).above(5);
        level.setBlockAndUpdate(roof, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(roof.east(), Blocks.BEDROCK.defaultBlockState());
        var lid = new EntityRBMKDebris(ModEntities.RBMK_DEBRIS.get(), level);
        lid.setFragment(Fragment.GLASS_LID);
        lid.setPos(roof.getX() + 0.5, roof.getY() - 0.5, roof.getZ() + 0.5);
        lid.setDeltaMovement(0, 1, 0);
        lid.tick();
        check("rising_lid_punches_through_roof", lid.isRemoved() && level.getBlockState(roof).isAir()
                && level.getBlockState(roof.east()).is(Blocks.BEDROCK));
        level.removeBlock(roof.east(), false);

        var scrap = new EntityRBMKDebris(ModEntities.RBMK_DEBRIS.get(), level);
        scrap.setPos(roof.getX() + 0.5, roof.getY(), roof.getZ() + 0.5);
        scrap.tickCount = 4000;
        var rule = level.getGameRules().getRule(MainRegistry.RBMK_PERMANENT_SCRAP);
        boolean previous = rule.get();
        try {
            rule.set(true, server);
            scrap.tick();
            check("permanent_scrap_rule_preserves_old_fragments", !scrap.isRemoved());
            rule.set(false, server);
            scrap.tick();
            check("temporary_scrap_expires", scrap.isRemoved());
        } finally {
            rule.set(previous, server);
        }
    }

    private void verifyColumnHeight(MinecraftServer server) {
        BlockPos tall = FUEL.east(8).north(8);
        BlockPos boiler = tall.east(2);
        BlockPos shortPos = tall.west(2);
        BlockPos upper = shortPos.above(2);
        clearArea(tall, 4, 12, 3);
        var dial = level.getGameRules().getRule(RBMKDials.COLUMN_HEIGHT);
        int previous = dial.get();
        try {
            dial.set(6, server);
            var fuelBlock = (RBMKColumn) ModBlocks.RBMK_ROD.get();
            prepareDismantling(tall, 1600);
            var column = (TileEntityRBMKColumn) level.getBlockEntity(tall);
            var fluid = place(ModBlocks.RBMK_BOILER.get(), boiler);
            check("new_columns_use_configured_height", column != null && column.columnHeight() == 6
                    && level.getBlockState(tall.above(6)).is(fuelBlock) && level.getBlockState(tall.above(7)).isAir());
            if (column == null || fluid == null) return;
            check("tall_column_lid_installs_on_actual_top", fuelBlock.installLid(level, tall, RBMKColumn.Lid.GLASS)
                    && level.getBlockState(tall.above(6)).getValue(RBMKColumn.LID) == RBMKColumn.Lid.GLASS
                    && level.getBlockState(tall.above(3)).getValue(RBMKColumn.LID) == RBMKColumn.Lid.NONE);
            check("tall_boiler_port_moved_to_actual_top", level.getBlockEntity(boiler.above(3)) == null
                    && level.getBlockEntity(boiler.above(6)) instanceof IFluidReceiver receiver
                    && receiver.transferFluid(Fluids.WATER.get(), 0, 100) == 0);
            var restored = TileEntityRBMKColumn.create(tall, column.getBlockState());
            restored.load(column.saveWithoutMetadata());
            var legacy = column.saveWithoutMetadata();
            legacy.remove("builtHeight");
            var oldColumn = TileEntityRBMKColumn.create(tall, column.getBlockState());
            oldColumn.load(legacy);
            check("column_height_persisted_with_legacy_default", restored.columnHeight() == 6
                    && oldColumn.columnHeight() == RBMKColumn.COLUMN_HEIGHT);

            dial.set(1, server);
            var shorter = place(ModBlocks.RBMK_BLANK.get(), shortPos);
            var above = place(ModBlocks.RBMK_BLANK.get(), upper);
            check("dial_change_preserves_built_column_height", column.columnHeight() == 6
                    && shorter != null && shorter.columnHeight() == 1 && above != null);
            level.destroyBlock(shortPos.above(), false);
            check("short_column_removal_preserves_stacked_core", level.getBlockState(shortPos).isAir()
                    && level.getBlockEntity(upper) == above);
            level.destroyBlock(boiler.above(6), false);
            check("tall_column_removal_clears_all_sections", level.getBlockState(boiler).isAir()
                    && level.getBlockState(boiler.above(5)).isAir());

            level.destroyBlock(tall.above(6), false);
            check("hot_tall_column_melts_at_its_built_height", level.getBlockState(tall).is(ModBlocks.CORIUM_BLOCK.get())
                    && level.getBlockState(tall.above(5)).is(ModBlocks.CORIUM_BLOCK.get())
                    && level.getBlockState(tall.above(6)).isAir());
        } finally {
            dial.set(previous, server);
        }
    }

    private void verifyDismantling(MinecraftServer server) {
        BlockPos hotTop = FUEL.east(8);
        BlockPos hotCore = hotTop.south(6);
        BlockPos cold = hotTop.south(12);
        BlockPos disabled = hotCore.east(6);
        for (BlockPos pos : new BlockPos[] {hotTop, hotCore, cold, disabled}) {
            clearArea(pos, 2, 5, 2);
        }

        RBMKColumn block = (RBMKColumn) ModBlocks.RBMK_ROD.get();
        prepareDismantling(hotTop, 1500);
        place(ModBlocks.RBMK_BLANK.get(), hotTop.east());
        BlockPos top = hotTop.above(RBMKColumn.COLUMN_HEIGHT);
        check("hot_top_suppresses_machine_drop",
                block.getMachineDrops(level, hotTop, level.getBlockState(hotTop), level.getBlockEntity(hotTop)).isEmpty());
        level.destroyBlock(top, false);
        check("breaking_hot_top_triggers_meltdown",
                level.getBlockState(hotTop).is(ModBlocks.CORIUM_BLOCK.get())
                        && level.getBlockState(hotTop.east()).is(ModBlocks.PRIBRIS_RADIATING.get())
                        && level.getBlockState(top).isAir());

        prepareDismantling(hotCore, 1600);
        place(ModBlocks.RBMK_BLANK.get(), hotCore.east());
        level.setBlockAndUpdate(hotCore, Blocks.STONE.defaultBlockState());
        check("hot_core_replacement_preserved",
                level.getBlockState(hotCore).is(Blocks.STONE)
                        && level.getBlockState(hotCore.above()).is(ModBlocks.CORIUM_BLOCK.get())
                        && level.getBlockState(hotCore.east()).is(ModBlocks.PRIBRIS_RADIATING.get()));

        prepareDismantling(cold, 1499);
        place(ModBlocks.RBMK_BLANK.get(), cold.east());
        check("cold_column_keeps_machine_drop",
                !block.getMachineDrops(level, cold, level.getBlockState(cold), level.getBlockEntity(cold)).isEmpty());
        level.destroyBlock(cold, false);
        check("cold_dismantling_preserves_neighbor",
                level.getBlockState(cold.above()).isAir() && level.getBlockEntity(cold.east()) instanceof TileEntityRBMKColumn);

        prepareDismantling(disabled, 1600);
        place(ModBlocks.RBMK_BLANK.get(), disabled.east());
        var rule = level.getGameRules().getRule(MainRegistry.RBMK_DISABLE_MELTDOWNS);
        rule.set(true, server);
        level.destroyBlock(disabled, false);
        check("rule_disables_hot_dismantling_meltdown",
                level.getBlockState(disabled.above()).isAir()
                        && level.getBlockEntity(disabled.east()) instanceof TileEntityRBMKColumn);
        rule.set(false, server);
    }

    private void prepareDismantling(BlockPos pos, double hullHeat) {
        TileEntityRBMKColumn column = place(ModBlocks.RBMK_ROD.get(), pos);
        ItemStack rod = new ItemStack(ModItems.RBMK_FUEL_PO210BE.get());
        rod.getOrCreateTag().putDouble("hull", hullHeat);
        player.setItemInHand(InteractionHand.MAIN_HAND, rod);
        column.interact(player, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private TileEntityRBMKColumn place(Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(column));
        return level.getBlockEntity(pos) instanceof TileEntityRBMKColumn placed ? placed : null;
    }
}
