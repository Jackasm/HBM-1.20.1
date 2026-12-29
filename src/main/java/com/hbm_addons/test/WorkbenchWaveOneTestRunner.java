package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ISatChip;
import com.hbm.items.tool.ItemSatInterface;
import com.hbm.saveddata.satellites.Satellite;
import com.hbm.tileentity.bomb.TileEntityBombMulti;
import com.hbm.tileentity.machine.TileEntityAutocrafter;
import net.minecraft.network.chat.Component;
import com.hbm.tileentity.storage.TileEntityMassStorage;
import com.hbm.tileentity.network.TileEntityPowerPylon;
import com.hbm.blocks.network.PowerPylon;
import com.hbm.tileentity.machine.TileEntityPowerDetector;
import com.hbm.tileentity.network.TileEntityPylonBase;
import com.hbm.tileentity.network.TileEntityConnector;
import com.hbm.blocks.network.ConnectorRedWire;
import com.hbm.uninos.EnergyNodespace;
import com.hbm.api.energy.EnergyNet;
import com.hbm.tileentity.network.TileEntityRadioAutocal;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.tileentity.deco.TileEntityDecoEmitter;
import com.hbm.tileentity.network.TileEntityFluidPipeAnchor;
import com.hbm.blocks.network.FlowControlPump;
import com.hbm.tileentity.network.TileEntityFlowControlPump;
import com.hbm.tileentity.network.TileEntityFluidValve;
import com.hbm.uninos.UniNodespace;
import net.minecraft.nbt.CompoundTag;
import com.hbm.blocks.generic.BlockResourceStone;
import com.hbm.blocks.generic.BlockResourceStone.EnumStoneType;
import com.hbm.blocks.generic.TritiumLamp;
import com.hbm.datagen.recipes.WorkbenchWaveOneRecipes;
import com.hbm.datagen.recipes.ingredient.*;
import com.hbm.datagen.worldgen.ModConfiguredFeatures;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.inventory.container.ContainerContainmentBox;
import com.hbm.util.BobMathUtil;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.fluid.tank.*;
import com.hbm.items.ModItems;
import com.hbm.items.armor.JetpackFueledBase;
import com.hbm.handler.ArmorModHandler;
import com.hbm.items.machine.ItemSilexMaterial;
import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.items.block.ItemBlockResourceStone;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.items.machine.*;
import com.hbm.items.special.ItemAMSCore;
import com.hbm.items.tool.*;
import com.hbm.tileentity.TileEntityLockableBase;
import com.hbm.tileentity.machine.TileEntityMachineKeyForge;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/** Настоящие загруженные рецепты, меню крафта и взаимодействия предметов первой волны. */
public final class WorkbenchWaveOneTestRunner extends TestRunner {
    private final BlockPos origin = new BlockPos(500, 240, 500);
    private FakePlayer player;
    private int recipes;
    private int chunkWaitTicks;
    public WorkbenchWaveOneTestRunner(ServerLevel level, String name) { super(level, name); }
    @Override public boolean tick(MinecraftServer server) {
        tickCount++;
        try {
            if (tickCount == 1) {
                for (int cx = (origin.getX() >> 4)-1; cx <= (origin.getX() >> 4)+1; cx++)
                    for (int cz = (origin.getZ() >> 4)-1; cz <= (origin.getZ() >> 4)+1; cz++) level.setChunkForced(cx, cz, true);
                return false;
            }
            if (tickCount == 41) {
                // On a fresh world the drop query can run before entity sections are visible.
                if (!testAreaReady() && chunkWaitTicks++ < 400) {
                    tickCount--;
                    return false;
                }
                check("workbench_chunks_ready", testAreaReady());
                for (var entity:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(origin).inflate(24))) entity.discard();
                clearArea(origin, 12, 14, 12);
                player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "wave1_test")) {
                    // У FakePlayer сетевой teleport — пустой метод; фиксируем серверную цель без клиента.
                    @Override public void teleportTo(double x, double y, double z) { setPos(x, y, z); }
                    @Override public boolean isCreative() { return getAbilities().instabuild; }
                };
                player.setPos(Vec3.atCenterOf(origin));
                player.getAbilities().mayBuild = true;
                recipes();
                portedRecipes();
                containmentBox();
                decontaminator();
                cargoElevator();
                missileAssembly();
                fireworks();
                storageDrum();
                refueler();
                drainAndSensor();
                droneDelivery();
                droneRequests();
                conveyorPress();
                chlorineVents();
                tapeDrive();
                satelliteControls();
                miningCharges();
                bombMulti();
                brickFurnace();
                siren();
                autocrafter();
                massStorage();
                powerPylons();
                powerDetector();
                autocal();
                decoEmitter();
                darkCrystals();
                pipeAnchors();
                flowControls();
                variants();
                shredderRecipes();
                limestone();
                separateGears();
                craftingMenu(false);
                craftingMenu(true);
                fluids();
                containerMenu("ams_core_eyeofharmony", ModItems.FLUID_BARREL.get(), 8);
                containerMenu("bdcl", ModItems.FLUID_TANK.get(), 2);
                containerMenu("drone_patrol_express", ModItems.FLUID_TANK.get(), 4);
                containerMenu("drone_express_chunkloading_from_chunkloading", ModItems.FLUID_TANK.get(), 4);
                containerMenu("part_generic_piston_hydraulic", ModItems.FLUID_TANK.get(), 2);
                locks();
                items();
                blocks();
                standaloneBehavior();
            }
            if (tickCount == 48) {
                check("lamp_powered_light", level.getBlockState(origin.offset(0, 3, 0)).getValue(TritiumLamp.POWERED));
                check("lamp_six_direction_beams", level.getBlockState(origin.offset(0, 4, 0)).is(ModBlocks.TRITIUM_LAMP_BEAM.get()) && level.getBlockState(origin.offset(0, 3, 3)).is(ModBlocks.TRITIUM_LAMP_BEAM.get()));
                level.removeBlock(origin.offset(-1, 3, 0), false);
            }
            if (tickCount == 58) {
                info("lamp_state_18", level.getBlockState(origin.offset(0,3,0)));
                info("lamp_signal_18", level.hasNeighborSignal(origin.offset(0,3,0)));
                info("beam_state_18", level.getBlockState(origin.offset(0,4,0)));
            }
            if (tickCount == 120) {
                check("lamp_off_beams_removed", !level.getBlockState(origin.offset(0,4,0)).is(ModBlocks.TRITIUM_LAMP_BEAM.get()));
                info("sand_column", java.util.stream.IntStream.rangeClosed(0,8).mapToObj(y -> y + ":" + level.getBlockState(origin.offset(6,y,0))).toList());
                info("falling_entities", level.getEntitiesOfClass(net.minecraft.world.entity.item.FallingBlockEntity.class, new AABB(origin).inflate(20)).stream().map(e -> e.position().toString()).toList());
                check("falling_sand_keeps_variant", level.getBlockState(origin.offset(6, 1, 0)).is(ModBlocks.SAND_MIX_QUARTZ.get()));
                var a=com.hbm.uninos.EnergyNodespace.getNode(level,origin.offset(8,0,8));
                var b=com.hbm.uninos.EnergyNodespace.getNode(level,origin.offset(9,0,8));
                check("red_cable_network_join",a!=null && b!=null && a.hasValidNet() && a.getNet()==b.getNet());
                var key = new com.hbm.entity.logic.EntityNukeExplosionMK3.ATEntry(level.dimension(), origin.getX()+9, origin.getY(), origin.getZ());
                check("field_disturber_refresh", com.hbm.entity.logic.EntityNukeExplosionMK3.at.getOrDefault(key, 0L) > level.getGameTime());
                level.setBlock(origin.offset(-1,3,0),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);
            }
            if (tickCount == 135) level.setBlock(origin.offset(2,3,0),Blocks.STONE.defaultBlockState(),3);
            if (tickCount == 145) {
                check("lamp_obstacle_blocks_beam",!level.getBlockState(origin.offset(3,3,0)).is(ModBlocks.TRITIUM_LAMP_BEAM.get()));
                level.removeBlock(origin.offset(2,3,0),false);
            }
            if (tickCount == 160) check("lamp_obstacle_removed_restores_beam",level.getBlockState(origin.offset(3,3,0)).is(ModBlocks.TRITIUM_LAMP_BEAM.get()));
            if (tickCount == 165) {
                metric("recipes", recipes); metric("checks", checks.size());
                finish(checks.stream().allMatch(c -> c.pass)); return true;
            }
        } catch (Throwable e) { e.printStackTrace(); check("exception", false); finish(false); return true; }
        return false;
    }
    private void limestone() {
        var fireclay = recipe("ball_fireclay_from_clay_limestone_sand");
        var grid = grid();
        grid.setItem(0, new ItemStack(Items.CLAY_BALL));
        grid.setItem(1, new ItemStack(Items.CLAY_BALL));
        grid.setItem(2, ItemBlockResourceStone.withType(EnumStoneType.LIMESTONE));
        grid.setItem(3, new ItemStack(Items.SAND));
        var result = fireclay.assemble(grid, level.registryAccess());
        check("fireclay_accepts_limestone_variant", fireclay.matches(grid, level)
                && result.is(ModItems.BALL_FIRECLAY.get()) && result.getCount() == 4);
        grid.setItem(2, ItemBlockResourceStone.withType(EnumStoneType.HEMATITE));
        check("fireclay_rejects_other_stone_variants", !fireclay.matches(grid, level));

        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
                .get(ModConfiguredFeatures.STONE_RESOURCE_LIMESTONE);
        var limestone = ModBlocks.STONE_RESOURCE.get().defaultBlockState()
                .setValue(BlockResourceStone.TYPE, EnumStoneType.LIMESTONE);
        check("limestone_vein_uses_stone_resource_variant", feature != null
                && feature.config() instanceof OreConfiguration ore && !ore.targetStates.isEmpty()
                && ore.targetStates.stream().allMatch(target -> target.state == limestone));
    }
    private void shredderRecipes() {
        check("shredder_iron_raw_parity", shred(Items.RAW_IRON, ModItems.POWDER_IRON.get(), 2)
                && shred(Blocks.IRON_ORE, ModItems.POWDER_IRON.get(), 2)
                && shred(Blocks.DEEPSLATE_IRON_ORE, ModItems.POWDER_IRON.get(), 2));
        check("shredder_copper_raw_parity", shred(Items.RAW_COPPER, ModItems.POWDER_COPPER.get(), 2)
                && shred(Blocks.COPPER_ORE, ModItems.POWDER_COPPER.get(), 2)
                && shred(Blocks.DEEPSLATE_COPPER_ORE, ModItems.POWDER_COPPER.get(), 2));
        check("shredder_gold_raw_parity", shred(Items.RAW_GOLD, ModItems.POWDER_GOLD.get(), 2)
                && shred(Blocks.GOLD_ORE, ModItems.POWDER_GOLD.get(), 2)
                && shred(Blocks.DEEPSLATE_GOLD_ORE, ModItems.POWDER_GOLD.get(), 2)
                && shred(Blocks.NETHER_GOLD_ORE, ModItems.POWDER_GOLD.get(), 2));
        for (var entry : ModBlocks.BLOCK_LOOT.entrySet()) {
            var drop = entry.getValue().getDropItem();
            if (drop == null) continue;
            var raw = drop.get();
            if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(raw).getPath().startsWith("raw_")) continue;
            var ore = entry.getKey().get();
            var oreResult = ShredderRecipes.getShredderResult(new ItemStack(ore));
            var rawResult = ShredderRecipes.getShredderResult(new ItemStack(raw));
            check("shredder_raw_" + Objects.requireNonNull(entry.getKey().getId()).getPath(), ItemStack.matches(oreResult, rawResult)
                    && (!oreResult.is(ModItems.SCRAP.get()) || raw == ModItems.RAW_TIKITE.get()));
        }
        check("shredder_cryolite_output", shred(ModItems.RAW_ALUMINIUM.get(), ModItems.CHUNK_ORE_CRYOLITE.get(), 2));
        check("shredder_tektite_output", shred(ModItems.RAW_OSMIRIDIUM.get(), ModItems.POWDER_TEKTITE.get(), 1));
        check("shredder_deepslate_diamond_output", shred(Blocks.DEEPSLATE_DIAMOND_ORE, ModBlocks.GRAVEL_DIAMOND.get(), 2));
        check("shredder_special_ore_aliases", shred(ModBlocks.GRAVEL_DIAMOND.get(), ModItems.POWDER_DIAMOND.get(), 2)
                && shred(ModBlocks.ORE_DEPTH_BORAX.get(), ModItems.POWDER_BORAX.get(), 2)
                && shred(ModBlocks.ORE_COLTAN.get(), ModItems.POWDER_COLTAN.get(), 2));
        check("shredder_redstone_output", shred(Blocks.DEEPSLATE_REDSTONE_ORE, Items.REDSTONE, 2));
        check("shredder_iron_ingot_and_block", shred(Items.IRON_INGOT, ModItems.POWDER_IRON.get(), 1)
                && shred(Blocks.IRON_BLOCK, ModItems.POWDER_IRON.get(), 9));
        check("shredder_tiny_dust", shred(ModItems.POWDER_IRON_TINY.get(), ModItems.DUST_TINY.get(), 1));
        check("shredder_quartz_shapes", shred(Blocks.QUARTZ_STAIRS, ModItems.POWDER_QUARTZ.get(), 3)
                && shred(Blocks.QUARTZ_SLAB, ModItems.POWDER_QUARTZ.get(), 2));
        check("shredder_limestone_subtype", ItemStack.matches(
                ShredderRecipes.getShredderResult(ItemBlockResourceStone.withType(EnumStoneType.LIMESTONE)),
                new ItemStack(ModItems.POWDER_LIMESTONE.get(), 4))
                && ItemStack.matches(ShredderRecipes.getShredderResult(ItemBlockResourceStone.withType(EnumStoneType.SULFUR)),
                        new ItemStack(ModItems.SULFUR.get(), 2)));
        check("shredder_unknown_input", shred(Items.STICK, ModItems.SCRAP.get(), 1));
    }

    private boolean shred(net.minecraft.world.level.ItemLike input, net.minecraft.world.level.ItemLike output, int count) {
        return ItemStack.matches(ShredderRecipes.getShredderResult(new ItemStack(input)), new ItemStack(output, count));
    }

    private ResourceLocation id(String name) { return ResLocation.ResLocation(RefStrings.MODID, name); }
    private CraftingContainer grid() {
        return new TransientCraftingContainer(new AbstractContainerMenu(null, 0) {
            @Override public @NotNull ItemStack quickMoveStack(net.minecraft.world.entity.player.@NotNull Player p, int slot) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(net.minecraft.world.entity.player.@NotNull Player p) { return true; }
        }, 3, 3);
    }
    private CraftingRecipe recipe(String name) { return (CraftingRecipe) level.getRecipeManager().byKey(id(name)).orElseThrow(); }
    private void fill(CraftingContainer grid, CraftingRecipe recipe, int count) {
        grid.clearContent();
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            Ingredient ingredient = recipe.getIngredients().get(i);
            if (!ingredient.isEmpty()) {
                ItemStack stack = ingredient.getItems()[0].copy(); stack.setCount(count);
                grid.setItem(i % width + i / width * 3, stack);
            }
        }
    }
    private boolean testAreaReady() {
        ChunkPos center = new ChunkPos(origin);
        for (int x = center.x - 1; x <= center.x + 1; x++) {
            for (int z = center.z - 1; z <= center.z + 1; z++) {
                if (!level.areEntitiesLoaded(ChunkPos.asLong(x, z))) return false;
            }
        }
        return true;
    }

    private void portedRecipes() {
        for (String name : List.of(
                "ams_catalyst_aluminium", "ams_catalyst_beryllium", "ams_catalyst_blank",
                "ams_catalyst_caesium", "ams_catalyst_cerium", "ams_catalyst_cobalt",
                "ams_catalyst_copper", "ams_catalyst_dineutronium", "ams_catalyst_euphemium",
                "ams_catalyst_iron", "ams_catalyst_lithium", "ams_catalyst_niobium",
                "ams_catalyst_schrabidium", "ams_catalyst_strontium", "ams_catalyst_thorium",
                "ams_catalyst_tungsten", "ams_lens", "containment_box",
                "red_pylon",
                "red_pylon_steel",
                "red_pylon_medium_wood",
                "red_pylon_medium_wood_transformer",
                "red_pylon_medium_steel",
                "red_pylon_medium_steel_transformer",
                "machine_drain", "reactor_sensor",
                "drone_request", "drone_waypoint_request", "drone_crate_requester", "drone_crate_provider", "drone_dock",
                "drone_patrol", "drone_patrol_chunkloading", "drone_patrol_express", "drone_patrol_express_chunkloading",
                "drone_express_chunkloading_from_chunkloading", "drone_patrol_without_chunkloading",
                "drone_patrol_express_without_chunkloading", "drone_linker", "drone_waypoint", "drone_crate",
                "machine_conveyor_press", "refueler", "machine_storage_drum", "fireworks", "machine_missile_assembly", "cargo_elevator", "decon", "vent_chlorine", "vent_chlorine_seal",
                "machine_tape_drive", "machine_satlinker", "sat_coord",
                "flame_war", "det_miner", "det_miner_steel",
                "bomb_multi", "machine_furnace_brick", "machine_siren", "machine_autocrafter",
                "machine_detector", "red_connector_super",
                "mass_storage_0",
                "mass_storage_1",
                "mass_storage_2",
                "mass_storage_3",
                "radio_autocal",
                "deco_emitter",
                "crystal_virus", "crystal_pulsar",
                "detonator_laser", "detonator_multi", "flow_control_pump", "pipe_anchor", "pipe_anchor_exhaust",
                "fluid_counter_valve", "fluid_switch", "fluid_valve",
                "fuse", "holotape_damaged", "holotape_image_restored",
                "red_cable_paintable", "rtty_designator", "rtty_pager",
                "rune_blank", "rune_dagaz", "rune_hagalaz",
                "rune_isa", "rune_jera", "rune_thurisaz")) {
            CraftingRecipe expected = recipe(name);
            CraftingContainer grid = grid();
            fill(grid, expected, 1);
            // Resolve through the manager to catch another recipe shadowing this pattern.
            var actual = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
            check("workbench_" + name, actual.isPresent() && actual.get().getId().equals(expected.getId())
                    && ItemStack.matches(expected.getResultItem(level.registryAccess()),
                            actual.get().assemble(grid, level.registryAccess())));
            recipes++;
        }
    }

    private void droneRequests() {
        var home = origin.offset(2, 3, 2);
        var supplier = home.east(4);
        var destination = home.south(4);
        var relay = home.offset(2, 0, 2);
        var area = new net.minecraft.world.phys.AABB(home).inflate(8);
        var type = com.hbm.entity.item.EntityRequestDrone.class;
        var droneItem = com.hbm.items.WorkbenchItems.DRONE_REQUEST.get();
        var iron = net.minecraft.world.item.Items.IRON_INGOT;
        level.setBlock(home, ModBlocks.DRONE_DOCK.get().defaultBlockState(), 3);
        level.setBlock(supplier, ModBlocks.DRONE_CRATE_PROVIDER.get().defaultBlockState(), 3);
        level.setBlock(destination, ModBlocks.DRONE_CRATE_REQUESTER.get().defaultBlockState(), 3);
        var dock = (com.hbm.tileentity.network.TileEntityDroneStation) level.getBlockEntity(home);
        var provider = (com.hbm.tileentity.network.TileEntityDroneStation) level.getBlockEntity(supplier);
        var receiver = (com.hbm.tileentity.network.TileEntityDroneStation) level.getBlockEntity(destination);
        var support = level.getBlockState(relay.below());
        try {
            dock.inventory.setItem(0, new ItemStack(droneItem, 2));
            provider.inventory.setItem(0, new ItemStack(iron, 7));
            receiver.inventory.setItem(3, new ItemStack(iron));
            receiver.load(receiver.saveWithoutMetadata());
            dock.launch();
            check("drone_request_needs_relay", dock.inventory.getItem(0).getCount() == 2);
            level.setBlock(relay.below(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(relay, ModBlocks.DRONE_WAYPOINT_REQUEST.get().defaultBlockState()
                    .setValue(com.hbm.blocks.network.RadioTorchBase.FACING, Direction.DOWN), 3);
            ((com.hbm.tileentity.network.TileEntityDroneStation) level.getBlockEntity(relay)).adjust(-4);
            dock.launch();
            dock.launch();
            var active = level.getEntitiesOfClass(type, area);
            check("drone_request_one_dispatch", active.size() == 1 && dock.inventory.getItem(0).getCount() == 1);
            for (var drone : active) {
                for (int i = 0; i < 80 && !drone.isRemoved(); i++) {
                    drone.tick();
                    if (i == 18) drone.load(drone.saveWithoutId(new CompoundTag()));
                }
            }
            check("drone_request_stock", receiver.inventory.getItem(12).getCount() == 7
                    && provider.inventory.isEmpty() && receiver.inventory.getItem(3).getCount() == 1);
            check("drone_request_return", dock.inventory.getItem(0).getCount() == 2);
            receiver.inventory.removeItemNoUpdate(12);
            provider.inventory.setItem(0, new ItemStack(iron, 4));
            dock.launch();
            receiver.inventory.setItem(12, new ItemStack(Blocks.DIRT));
            for (var drone : level.getEntitiesOfClass(type, area)) {
                for (int i = 0; i < 80 && !drone.isRemoved(); i++) drone.tick();
            }
            check("drone_request_blocked_return", dock.inventory.countItem(iron) == 4
                    && dock.inventory.countItem(droneItem) == 2 && receiver.inventory.getItem(12).is(Blocks.DIRT.asItem()));
        } finally {
            for (var drone : level.getEntitiesOfClass(type, area)) drone.discard();
            for (var station : List.of(dock, provider, receiver)) {
                station.inventory.clearContent();
                level.removeBlock(station.getBlockPos(), false);
            }
            level.removeBlock(relay, false);
            level.setBlock(relay.below(), support, 3);
        }
    }

    private void drainAndSensor() {
        var pos = origin.offset(4, 3, 3);
        var end = pos.south(2);
        var drain = (com.hbm.blocks.machine.MachineDrain) ModBlocks.MACHINE_DRAIN.get();
        var state = drain.getCoreState(Direction.NORTH);
        var hand = InteractionHand.MAIN_HAND;
        var previous = player.getItemInHand(hand);
        var water = Fluids.WATER.get();
        var hit = new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        try {
            check("drain_place", drain.placeMultiblock(level, pos, Direction.NORTH));
            level.setBlockAndUpdate(pos, state);
            check("drain_outlet", pos.equals(drain.findCore(level, end)));
            var tile = (com.hbm.tileentity.machine.TileEntityMachineDrain) level.getBlockEntity(pos);
            player.setItemInHand(hand, com.hbm.items.fluid.ItemFluidID.createForFluid(water));
            drain.use(level.getBlockState(end), level, end, player, hand, hit);
            check("drain_configure", tile.tank.getTankType() == water && tile.canConnect(water, Direction.EAST)
                    && !tile.canConnect(water, Direction.SOUTH) && !tile.canConnect(water, Direction.UP));
            check("drain_capacity", tile.transferFluid(water, tile.tank.getPressure(), 2300) == 300);
            var saved = tile.saveWithoutMetadata();
            tile.tank.setFill(0);
            tile.load(saved);
            var ticker = state.getTicker(level, com.hbm.tileentity.ModTileEntity.MACHINE_DRAIN.get());
            ticker.tick(level, pos, state, tile);
            check("drain_half", tile.tank.getFill() == 1000);
            for (int i = 0; i < 12; i++) ticker.tick(level, pos, state, tile);
            check("drain_empty", tile.tank.getFill() == 0);
            var sensor = new ItemStack(com.hbm.items.WorkbenchItems.REACTOR_SENSOR.get());
            player.setItemInHand(hand, sensor);
            var context = new UseOnContext(player, hand, hit);
            check("sensor_reject_drain", !sensor.getItem().onItemUseFirst(sensor, context).consumesAction()
                    && !sensor.hasTag());
            level.removeBlock(end, false);
            check("drain_removed", level.isEmptyBlock(pos) && level.isEmptyBlock(pos.south()));
            var reactor = (com.hbm.blocks.BlockDummyable) ModBlocks.REACTOR_ZIRNOX.get();
            level.setBlockAndUpdate(pos, reactor.getDummyState(Direction.NORTH));
            sensor.getItem().onItemUseFirst(sensor, context);
            var tag = ItemStack.of(sensor.save(new CompoundTag())).getTag();
            check("sensor_bound", tag != null && tag.getInt("x") == pos.getX() && tag.getInt("y") == pos.getY()
                    && tag.getInt("z") == pos.getZ() && tag.getString("dimension").equals(level.dimension().location().toString()));
        } finally {
            player.setItemInHand(hand, previous);
            level.removeBlock(pos, false);
        }
    }

    private void droneDelivery() {
        var grid = grid();
        var upgrade = recipe("drone_patrol_express");
        fill(grid, upgrade, 1);
        grid.setItem(3, com.hbm.items.fluid.ItemFluidTank.createForFluid(Fluids.WATER.get()));
        check("drone_reject_water", !upgrade.matches(grid, level));

        var start = origin.offset(2, 3, 2);
        var end = start.east(4);
        var state = ModBlocks.DRONE_CRATE.get().defaultBlockState();
        level.setBlock(start, state, 3);
        level.setBlock(end, state, 3);
        var source = (com.hbm.tileentity.network.TileEntityDroneCrate) level.getBlockEntity(start);
        var receiver = (com.hbm.tileentity.network.TileEntityDroneCrate) level.getBlockEntity(end);
        var drone = com.hbm.entity.ModEntities.DELIVERY_DRONE.get().create(level);
        try {
            source.sending = true;
            source.setNext(receiver.point());
            receiver.setNext(source.point());
            source.inventory.setStackInSlot(0, new ItemStack(net.minecraft.world.item.Items.STONE, 5));
            source.inventory.setStackInSlot(1, new ItemStack(net.minecraft.world.item.Items.STONE, 2));
            receiver.inventory.setStackInSlot(1, new ItemStack(net.minecraft.world.item.Items.DIRT));
            drone.configure(true, false);
            drone.setPos(Vec3.atBottomCenterOf(source.point()));
            level.addFreshEntity(drone);
            source.tick();
            check("drone_load", source.inventory.getStackInSlot(0).isEmpty() && drone.appearance() == 1);
            var saved = drone.saveWithoutId(new CompoundTag());
            drone.load(saved);
            for (int i = 0; i < 4; i++) drone.tick();
            receiver.tick();
            check("drone_delivery", receiver.inventory.getStackInSlot(0).getCount() == 5
                    && drone.cargo.getStackInSlot(0).isEmpty() && drone.express());
            check("drone_occupied_slot", drone.cargo.getStackInSlot(1).getCount() == 2
                    && receiver.inventory.getStackInSlot(1).is(net.minecraft.world.item.Items.DIRT));
            drone.cargo.setStackInSlot(1, ItemStack.EMPTY);
            for (int i = 0; i < 4; i++) drone.tick();
            source.items = receiver.items = false;
            source.tank.setType(Fluids.WATER.get());
            receiver.tank.setType(Fluids.WATER.get());
            source.tank.setFill(64000);
            receiver.tank.setFill(1000);
            source.tick();
            check("drone_fluid_load", drone.tank.getFill() == 64000 && source.tank.getFill() == 0);
            for (int i = 0; i < 4; i++) drone.tick();
            receiver.tick();
            check("drone_fluid_overflow", drone.tank.getFill() == 1000 && receiver.tank.getFill() == 64000);
        } finally {
            drone.discard();
            source.inventory.setStackInSlot(0, ItemStack.EMPTY);
            receiver.inventory.setStackInSlot(0, ItemStack.EMPTY);
            receiver.inventory.setStackInSlot(1, ItemStack.EMPTY);
            source.inventory.setStackInSlot(1, ItemStack.EMPTY);
            level.removeBlock(start, false);
            level.removeBlock(end, false);
        }
    }

    private void conveyorPress() {
        var grid = grid();
        fill(grid, recipe("machine_conveyor_press"), 1);
        check("conveyor_press_recipe", grid.getItem(1).is(ModItems.MACHINE_EPRESS_ITEM.get())
                && grid.getItem(4).is(ModItems.CONVEYOR_REGULAR.get()));
        var pos = origin.offset(5, 3, 5);
        var mid = pos.above();
        var press = (com.hbm.blocks.machine.MachineConveyorPress) ModBlocks.MACHINE_CONVEYOR_PRESS.get();
        var state = press.getCoreState(Direction.NORTH);
        check("conveyor_press_place", press.placeMultiblock(level, pos, Direction.NORTH));
        level.setBlockAndUpdate(pos, state);
        var tile = (com.hbm.tileentity.machine.TileEntityConveyorPress) level.getBlockEntity(pos);
        var ticker = state.getTicker(level, com.hbm.tileentity.ModTileEntity.MACHINE_CONVEYOR_PRESS.get());
        var belt = ModBlocks.CONVEYOR.get().defaultBlockState().setValue(com.hbm.blocks.network.BlockConveyor.PATH,
                Direction.EAST.get3DDataValue());
        level.setBlockAndUpdate(mid.west(), belt);
        level.setBlockAndUpdate(mid.east(), belt);
        var item = new com.hbm.entity.item.EntityConveyorItem(level, Vec3.atBottomCenterOf(mid).add(-0.5625, 0.25, 0),
                new ItemStack(Items.IRON_INGOT, 2));
        level.addFreshEntity(item);
        var old = player.getMainHandItem();
        try {
            var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(mid), Direction.SOUTH, mid, false);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.STAMP_STEEL_PLATE.get()));
            level.getBlockState(mid).use(level, player, InteractionHand.MAIN_HAND, hit);
            check("conveyor_press_install", player.getMainHandItem().isEmpty() && tile.stamp().is(ModItems.STAMP_STEEL_PLATE.get()));
            item.tick();
            check("conveyor_press_entry", item.blockPosition().equals(mid) && com.hbm.entity.item.EntityConveyorItem.isOnConveyor(item));
            tile.setPower(1600);
            ticker.tick(level, pos, state, tile);
            check("conveyor_press_stack", tile.getPower() == 1600 && item.getItem().getCount() == 2);
            item.setItem(new ItemStack(Items.IRON_INGOT));
            tile.setPower(99);
            ticker.tick(level, pos, state, tile);
            check("conveyor_press_low_power", tile.getPower() == 99);
            tile.setPower(1600);
            for (int i = 0; i < 8; i++) {
                if (i == 4) {
                    var tag = tile.saveWithoutMetadata();
                    tile.setPower(0);
                    tile.removeStamp();
                    tile.load(tag);
                }
                ticker.tick(level, pos, state, tile);
                item.tick();
            }
            check("conveyor_press_output", item.getItem().is(ModItems.PLATE_IRON.get()) && item.getItem().getCount() == 1
                    && tile.stamp().getDamageValue() == 1 && tile.getPower() == 800);
            for (int i = 0; i < 5; i++) {
                ticker.tick(level, pos, state, tile);
                item.tick();
            }
            check("conveyor_press_pause", tile.getPower() == 800);
            for (int i = 0; i < 8; i++) {
                ticker.tick(level, pos, state, tile);
                item.tick();
            }
            check("conveyor_press_exit", tile.getPower() == 0 && tile.stamp().getDamageValue() == 1
                    && item.isAlive() && item.blockPosition().equals(mid.east()));
            check("conveyor_press_screw", press.onScrew(level, player, mid.above(), Direction.NORTH, 0, 0, 0,
                    com.hbm.api.block.IToolable.ToolType.SCREWDRIVER) && tile.stamp().isEmpty());
            for (var slot : player.getInventory().items) if (slot.is(ModItems.STAMP_STEEL_PLATE.get())) slot.shrink(1);
        } finally {
            item.discard();
            player.setItemInHand(InteractionHand.MAIN_HAND, old);
            level.removeBlock(mid.east(), false);
            level.removeBlock(mid.west(), false);
            level.removeBlock(mid.above(), false);
        }
        check("conveyor_press_remove", level.isEmptyBlock(mid) && level.isEmptyBlock(pos));
    }

    private void refueler() {
        var pos = origin.offset(3, 3, 3);
        var facing = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;
        var state = ModBlocks.REFUELER.get().defaultBlockState().setValue(facing, Direction.NORTH);
        level.setBlockAndUpdate(pos, state);
        var station = (com.hbm.tileentity.machine.TileEntityRefueler) level.getBlockEntity(pos);
        var fuel = Fluids.KEROSENE.get();
        var water = Fluids.WATER.get();
        var hand = InteractionHand.MAIN_HAND;
        var chest = net.minecraft.world.entity.EquipmentSlot.CHEST;
        var oldChest = player.getItemBySlot(chest);
        var oldHand = player.getItemInHand(hand);
        var oldPos = player.position();
        try {
            check("refueler_port", station.canConnect(fuel, Direction.SOUTH) && !station.canConnect(fuel, Direction.NORTH)
                    && !station.canConnect(water, Direction.SOUTH) && !station.canConnect(fuel, Direction.UP)
                    && state.getCollisionShape(level, pos).bounds().minZ == 0.75);
            check("refueler_capacity", station.transferFluid(water, 0, 60) == 60
                    && station.transferFluid(fuel, 0, 135) == 35 && station.getDemand(fuel, 0) == 0);
            var held = new ItemStack(com.hbm.items.ModArmorItems.JETPACK_FLY.get());
            JetpackFueledBase.setFuel(held, 11975);
            player.setItemInHand(hand, held);
            var armor = new ItemStack(Items.IRON_CHESTPLATE);
            ArmorModHandler.applyMod(armor, new ItemStack(com.hbm.items.ModArmorItems.JETPACK_FLY.get()));
            player.setItemSlot(chest, armor);
            player.setPos(Vec3.atBottomCenterOf(pos.above()));
            check("refueler_bounds", !station.refuel(player) && station.getDemand(fuel, 0) == 0);
            player.setPos(Vec3.atBottomCenterOf(pos));
            check("refueler_held", station.refuel(player) && JetpackFueledBase.getFuel(held) == 12000);
            var module = ArmorModHandler.pryMods(armor)[ArmorModHandler.PLATE_ONLY];
            check("refueler_module", JetpackFueledBase.getFuel(module) == 75
                    && station.getDemand(fuel, 0) == 100 && !station.refuel(player));
            station.transferFluid(fuel, 0, 50);
            var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
            player.setItemInHand(hand, com.hbm.items.fluid.ItemFluidID.createForFluid(water));
            state.use(level, player, hand, hit);
            check("refueler_switch", station.getFluidType() == water && station.getDemand(water, 0) == 100
                    && station.transferFluid(fuel, 0, 10) == 10);
            station.transferFluid(water, 0, 45);
            var saved = station.saveWithoutMetadata();
            station.setFluidType(fuel);
            station.load(saved);
            check("refueler_restore", station.getFluidType() == water && station.getDemand(water, 0) == 55
                    && !station.refuel(player) && station.getDemand(water, 0) == 55);
            station.setFluidType(fuel);
            station.transferFluid(fuel, 0, 30);
            player.setItemSlot(chest, module);
            check("refueler_worn", station.refuel(player) && JetpackFueledBase.getFuel(module) == 105);
        } finally {
            player.setItemSlot(chest, oldChest);
            player.setItemInHand(hand, oldHand);
            player.setPos(oldPos);
            level.removeBlock(pos, false);
        }
    }

    private void storageDrum() {
        var pos = origin.offset(3, 3, 3);
        var state = ModBlocks.MACHINE_STORAGE_DRUM.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        var drum = (com.hbm.tileentity.machine.TileEntityStorageDrum) level.getBlockEntity(pos);
        var inventory = drum.getInventory();
        var menu = (com.hbm.inventory.container.ContainerStorageDrum) drum.createMenu(1, player.getInventory(), player);
        var io = drum.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                .orElseThrow(IllegalStateException::new);
        check("drum_slots", menu.slots.size() == 60 && menu.stillValid(player) && io.getSlots() == 24
                && menu.getSlot(23).getMaxStackSize() == 1 && !io.isItemValid(0, new ItemStack(Items.STONE)));
        var waste = ItemSilexMaterial.stack(ModItems.NUCLEAR_WASTE_SHORT.get(), 2, 6);
        check("drum_input", io.insertItem(0, waste, false).getCount() == 1 && io.extractItem(0, 1, false).isEmpty());
        io.insertItem(23, ItemSilexMaterial.stack(ModItems.NUCLEAR_WASTE_LONG_TINY.get(), 1, 4), false);
        io.insertItem(2, new ItemStack(ModItems.INGOT_AU198.get()), false);
        var lead = new ItemStack(ModItems.NUGGET_PB209.get());
        check("drum_manual", menu.getSlot(3).mayPlace(lead) && !io.insertItem(3, lead, true).isEmpty());
        inventory.setStackInSlot(3, lead);
        inventory.setStackInSlot(4, new ItemStack(ModItems.POWDER_SR90.get()));
        var guaranteed = new net.minecraft.world.level.levelgen.LegacyRandomSource(1L) {
            @Override public int nextInt(int bound) { return 0; }
        };
        drum.serverTick(guaranteed);
        check("drum_isotopes", io.extractItem(2, 1, false).is(ModItems.INGOT_MERCURY.get())
                && inventory.getStackInSlot(3).is(ModItems.NUGGET_BISMUTH.get())
                && inventory.getStackInSlot(4).is(ModItems.POWDER_ZIRCONIUM.get()));
        var saved = drum.saveWithoutMetadata();
        inventory.setStackInSlot(0, ItemStack.EMPTY);
        drum.useUpFluid(Fluids.WASTEGAS.get(), 0, 1025);
        drum.load(saved);
        var output = io.extractItem(0, 1, false);
        check("drum_restore", output.is(ModItems.NUCLEAR_WASTE_SHORT_DEPLETED.get()) && ItemSilexMaterial.variant(output) == 6
                && io.extractItem(23, 1, false).is(ModItems.NUCLEAR_WASTE_LONG_DEPLETED_TINY.get()));
        menu.broadcastChanges();
        check("drum_tanks", menu.fill(0) == 750 && menu.fill(1) == 1025
                && drum.getFluidAvailable(Fluids.WASTEFLUID.get(), 0) == 750
                && drum.getFluidAvailable(Fluids.WASTEGAS.get(), 0) == 1025);
        drum.useUpFluid(Fluids.WASTEFLUID.get(), 0, 120);
        menu.broadcastChanges();
        check("drum_drain", menu.fill(0) == 630 && menu.fill(1) == 1025);
        inventory.setStackInSlot(3, ItemStack.EMPTY);
        inventory.setStackInSlot(4, ItemStack.EMPTY);
        level.removeBlock(pos, false);
        check("drum_removed", !menu.stillValid(player) && !drum.isLoaded());
    }

    private void fireworks() {
        var grid = grid();
        var recipe = recipe("fireworks");
        fill(grid, recipe, 1);
        grid.setItem(6, new ItemStack(Items.BIRCH_PLANKS));
        grid.setItem(8, new ItemStack(Items.OAK_PLANKS));
        check("fireworks_planks", recipe.matches(grid, level) && grid.getItem(7).is(Items.IRON_INGOT));

        var pos = origin.offset(3, 3, 3);
        var state = ModBlocks.FIREWORKS.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        var battery = (com.hbm.tileentity.bomb.TileEntityFireworks) level.getBlockEntity(pos);
        var ticker = state.getTicker(level, com.hbm.tileentity.ModTileEntity.FIREWORKS.get());
        Runnable tick = () -> ticker.tick(level, pos, state, battery);
        var powder = new ItemStack(Items.GUNPOWDER, 2);
        var sulfur = new ItemStack(ModItems.SULFUR.get(), 2);
        var dye = new ItemStack(Items.BLUE_DYE, 2);
        var tag = new ItemStack(Items.NAME_TAG, 2).setHoverName(net.minecraft.network.chat.Component.literal("Я🚀"));
        battery.interact(player, powder);
        battery.interact(player, sulfur);
        battery.interact(player, dye);
        battery.interact(player, tag);
        check("fireworks_cost", powder.isEmpty() && sulfur.isEmpty() && dye.getCount() == 1 && tag.getCount() == 1);
        var saved = battery.saveWithoutMetadata();
        battery.interact(player, new ItemStack(Items.RED_DYE));
        battery.load(saved);
        tick.run();
        check("fireworks_unpowered", battery.saveWithoutMetadata().getInt("charges") == 8);
        var area = new AABB(pos).inflate(3);
        var type = com.hbm.entity.item.EntityFireworks.class;
        level.setBlockAndUpdate(pos.below(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
        tick.run();
        var first = level.getEntitiesOfClass(type, area).get(0);
        var rocket = first.saveWithoutId(new CompoundTag());
        check("fireworks_first", rocket.getInt("char") == 'Я'
                && rocket.getInt("color") == net.minecraft.world.item.DyeColor.BLUE.getFireworkColor()
                && first.getX() == pos.getX() + 0.1875);
        for (int i = 0; i < 30; i++) first.tick();
        check("fireworks_flight", !first.isRemoved() && first.getY() == pos.getY() + 91.5);
        first.tick();
        check("fireworks_burst", first.isRemoved());
        for (int i = 0; i < 29; i++) tick.run();
        check("fireworks_delay", battery.saveWithoutMetadata().getInt("charges") == 7);
        tick.run();
        var second = level.getEntitiesOfClass(type, area).get(0);
        check("fireworks_unicode", second.saveWithoutId(new CompoundTag()).getInt("char") == 0x1f680
                && second.getZ() == pos.getZ() + 0.5);
        second.discard();
        for (int i = 0; i < 99; i++) tick.run();
        check("fireworks_repeat_delay", battery.saveWithoutMetadata().getInt("charges") == 6);
        tick.run();
        check("fireworks_repeat", battery.saveWithoutMetadata().getInt("charges") == 5);
        level.removeBlock(pos.below(), false);
        tick.run();
        level.setBlockAndUpdate(pos.below(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
        tick.run();
        var launches = level.getEntitiesOfClass(type, area);
        check("fireworks_restart", launches.size() == 2 && launches.stream()
                .allMatch(e -> e.saveWithoutId(new CompoundTag()).getInt("char") == 'Я'));
        launches.forEach(e -> e.discard());
        saved.putInt("charges", 0);
        battery.load(saved);
        tick.run();
        check("fireworks_empty", level.getEntitiesOfClass(type, area).isEmpty());
        level.removeBlock(pos.below(), false);
        level.removeBlock(pos, false);
    }

    private void missileAssembly() {
        var pos = origin.offset(2, 3, 2);
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_MISSILE_ASSEMBLY.get().defaultBlockState());
        var tile = (com.hbm.tileentity.machine.TileEntityMissileAssembly) level.getBlockEntity(pos);
        var menu = tile.createMenu(1, player.getInventory(), player);
        var table = tile.inventory;
        check("assembly_slots", menu.stillValid(player) && !menu.getSlot(5).mayPlace(new ItemStack(Items.STONE))
                && !menu.getSlot(0).mayPlace(new ItemStack(ModItems.MP_WARHEAD_10_HE.get())));
        table.setItem(0, new ItemStack(ModItems.MP_CHIP_1.get(), 2));
        table.setItem(1, new ItemStack(ModItems.MP_WARHEAD_10_HE.get(), 2));
        table.setItem(2, new ItemStack(ModItems.MP_FUSELAGE_10_KEROSENE.get(), 2));
        table.setItem(4, new ItemStack(ModItems.MP_THRUSTER_10_SOLID.get()));
        check("assembly_fuel", !menu.clickMenuButton(player, 0) && table.getItem(0).getCount() == 2);
        table.setItem(4, new ItemStack(ModItems.MP_THRUSTER_10_KEROSENE.get(), 2));
        table.setItem(3, new ItemStack(ModItems.MP_STABILITY_15_FLAT.get()));
        check("assembly_size", !menu.canBuild());
        table.setItem(3, ItemStack.EMPTY);
        check("assembly_button", !menu.clickMenuButton(player, 1) && menu.clickMenuButton(player, 0));
        check("assembly_occupied", !menu.clickMenuButton(player, 0) && table.getItem(0).getCount() == 1);
        var saved = tile.saveWithoutMetadata();
        table.clearContent();
        tile.load(saved);
        var result = table.removeItem(5, 1);
        var parts = ItemCustomMissile.getStruct(result);
        check("assembly_restore", parts != null && parts.fins == null && parts.warhead == ModItems.MP_WARHEAD_10_HE.get()
                && parts.fuselage == ModItems.MP_FUSELAGE_10_KEROSENE.get() && parts.thruster == ModItems.MP_THRUSTER_10_KEROSENE.get()
                && ItemCustomMissile.readFromNBT(result, "chip") == ModItems.MP_CHIP_1.get());
        result.getOrCreateTag().putString("chip", ModItems.MP_CHIP_1.get().getDescriptionId());
        check("assembly_legacy", ItemCustomMissile.readFromNBT(result, "chip") == ModItems.MP_CHIP_1.get());
        table.setItem(3, new ItemStack(ModItems.MP_STABILITY_10_FLAT.get()));
        check("assembly_fins", menu.clickMenuButton(player, 0)
                && ItemCustomMissile.getStruct(table.removeItem(5, 1)).fins == ModItems.MP_STABILITY_10_FLAT.get()
                && table.isEmpty());
        level.removeBlock(pos, false);
        check("assembly_removed", !menu.stillValid(player));
    }

    private void cargoElevator() {
        var recipe = recipe("cargo_elevator");
        var grid = grid();
        fill(grid, recipe, 1);
        check("lift_recipe", recipe.assemble(grid, level.registryAccess()).getCount() == 3
                && grid.getItem(4).is(ModItems.PART_GENERIC_PISTON_HYDRAULIC.get()));
        var pos = origin.offset(5, 6, 5);
        var block = (com.hbm.blocks.machine.BlockCargoElevator) ModBlocks.CARGO_ELEVATOR.get();
        var state = block.getCoreState(Direction.SOUTH);
        check("lift_place", block.placeMultiblock(level, pos, Direction.SOUTH));
        level.setBlockAndUpdate(pos, state);
        var lift = (com.hbm.tileentity.machine.TileEntityCargoElevator) level.getBlockEntity(pos);
        var ticker = state.getTicker(level, com.hbm.tileentity.ModTileEntity.CARGO_ELEVATOR.get());
        var corner = pos.offset(1, 1, 1);
        level.setBlockAndUpdate(corner, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        check("lift_blocked", !lift.extend(block) && lift.height() == 0 && level.isEmptyBlock(pos.above()));
        level.removeBlock(corner, false);
        check("lift_extend", lift.extend(block) && pos.equals(block.findCore(level, corner)));
        var cargo = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5,
                pos.getY() + 1, pos.getZ() + 0.5, new ItemStack(ModItems.INGOT_STEEL.get()));
        level.addFreshEntity(cargo);
        try {
            lift.toggle();
            for (int i = 0; i < 5; i++) ticker.tick(level, pos, state, lift);
            var saved = lift.saveWithoutMetadata();
            lift.toggle();
            lift.load(saved);
            check("lift_half", lift.extension() == 0.5 && Math.abs(cargo.getY() - pos.getY() - 1.5) < 0.001);
            for (int i = 0; i < 5; i++) ticker.tick(level, pos, state, lift);
            check("lift_up", lift.extension() == 1 && Math.abs(cargo.getY() - pos.getY() - 2) < 0.001
                    && state.getCollisionShape(level, pos).isEmpty()
                    && !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty());
            lift.toggle();
            for (int i = 0; i < 10; i++) ticker.tick(level, pos, state, lift);
            check("lift_down", lift.extension() == 0 && Math.abs(cargo.getY() - pos.getY() - 1) < 0.001);
            check("lift_drops", block.getMachineDrops(level, pos, state, lift).get(0).getCount() == 2);
        } finally {
            cargo.discard();
            level.removeBlock(corner, false);
        }
        check("lift_remove", BlockPos.betweenClosedStream(pos.offset(-1, 0, -1), corner).allMatch(level::isEmptyBlock));
    }

    private void decontaminator() {
        var recipe = recipe("decon");
        var grid = grid();
        fill(grid, recipe, 1);
        check("decon_base", grid.getItem(4).is(ModBlocks.RAD_ABSORBER_BASE.get().asItem()));
        grid.setItem(4, new ItemStack(ModBlocks.RAD_ABSORBER_RED.get()));
        check("decon_reject_upgrade", !recipe.matches(grid, level));

        var pos = origin.offset(4, 3, 4);
        var state = ModBlocks.DECON.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        var tile = (com.hbm.tileentity.machine.TileEntityDecon) level.getBlockEntity(pos);
        var ticker = state.getTicker(level, com.hbm.tileentity.ModTileEntity.DECON.get());
        var inside = net.minecraft.world.entity.EntityType.PIG.create(level);
        var edge = net.minecraft.world.entity.EntityType.PIG.create(level);
        var outside = net.minecraft.world.entity.EntityType.PIG.create(level);
        var above = net.minecraft.world.entity.EntityType.PIG.create(level);
        var subjects = List.of(inside, edge, outside, above);
        var radiation = com.hbm.potion.HbmPotion.RADIATION.get();
        try {
            var center = Vec3.atBottomCenterOf(pos.above());
            inside.setPos(center);
            edge.setPos(center.add(1.2, 0, 0));
            outside.setPos(center.add(1.6, 0, 0));
            above.setPos(center.add(0, 1, 0));
            for (var subject : subjects) {
                level.addFreshEntity(subject);
                HbmLivingProps.setRadiation(subject, 0.75F);
                HbmLivingProps.addCont(subject, new HbmLivingProps.ContaminationEffect(1F, 60, false));
                subject.addEffect(new net.minecraft.world.effect.MobEffectInstance(radiation, 100));
                subject.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100));
            }
            check("decon_setup", inside.hasEffect(radiation) && !HbmLivingProps.getCont(inside).isEmpty());
            ticker.tick(level, pos, state, tile);
            check("decon_dose", HbmLivingProps.getRadiation(inside) == 0.25F && HbmLivingProps.getRadiation(edge) == 0.25F);
            check("decon_effects", HbmLivingProps.getCont(inside).isEmpty() && !inside.hasEffect(radiation)
                    && inside.hasEffect(MobEffects.MOVEMENT_SPEED));
            check("decon_bounds", HbmLivingProps.getRadiation(outside) == 0.75F && HbmLivingProps.getRadiation(above) == 0.75F
                    && outside.hasEffect(radiation) && !HbmLivingProps.getCont(above).isEmpty());
            ticker.tick(level, pos, state, tile);
            check("decon_zero", HbmLivingProps.getRadiation(inside) == 0F);
        } finally {
            subjects.forEach(entity -> entity.discard());
            level.removeBlock(pos, false);
        }
    }

    private void chlorineVents() {
        var pool = com.hbm.itempool.ItemPool.getPool(com.hbm.itempool.ItemPoolsLegacy.POOL_EXPENSIVE);
        var lootRandom = net.minecraft.util.RandomSource.create(319);
        boolean pinwheel = false;
        for (int i = 0; i < 4096 && !pinwheel; i++)
            pinwheel = pool.generateOne(lootRandom).is(ModItems.CHLORINE_PINWHEEL.get());
        check("vent_pinwheel_loot", pinwheel);

        var pos = origin.offset(3, 5, 3);
        var vent = ModBlocks.VENT_CHLORINE.get().defaultBlockState();
        var seal = ModBlocks.VENT_CHLORINE_SEAL.get().defaultBlockState();
        var gas = ModBlocks.CHLORINE_GAS.get();
        var cloud = com.hbm.entity.particle.EntityChlorineFX.class;
        var area = new AABB(pos).inflate(4);
        var east = new net.minecraft.world.level.levelgen.LegacyRandomSource(319) {
            private int axis;
            @Override public double nextGaussian() { return axis++ % 3 == 0 ? 1 : 0; }
            @Override public int nextInt(int bound) { return Direction.EAST.get3DDataValue(); }
        };
        level.setBlockAndUpdate(pos, vent);
        vent.tick(level, pos, east);
        check("vent_off", level.getEntitiesOfClass(cloud, area).isEmpty());
        level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        check("vent_scheduled", level.getBlockTicks().hasScheduledTick(pos, vent.getBlock()));
        level.setBlockAndUpdate(pos.east(), Blocks.STONE.defaultBlockState());
        vent.tick(level, pos, east);
        check("vent_solid", level.getEntitiesOfClass(cloud, area).isEmpty());
        level.removeBlock(pos.east(), false);
        vent.tick(level, pos, east);
        var clouds = level.getEntitiesOfClass(cloud, area);
        check("vent_cloud", clouds.size() == 1 && clouds.get(0).blockPosition().equals(pos.east()));
        for (var entity : clouds) {
            entity.tick();
            check("vent_lifetime", entity.maxAge >= 700 && entity.maxAge <= 800);
            entity.discard();
        }
        level.setBlockAndUpdate(pos, seal);
        check("seal_powered_placement", level.getBlockTicks().hasScheduledTick(pos, seal.getBlock()));
        level.setBlockAndUpdate(pos.east(3), Blocks.STONE.defaultBlockState());
        seal.tick(level, pos, east);
        check("seal_path", level.getBlockState(pos.east()).is(gas) && level.getBlockState(pos.east(2)).is(gas)
                && level.getBlockState(pos.east(3)).is(Blocks.STONE) && level.isEmptyBlock(pos.east(4)));
        level.removeBlock(pos.below(), false);
        level.removeBlock(pos.east(2), false);
        seal.tick(level, pos, east);
        check("seal_off", level.isEmptyBlock(pos.east(2)));
        for (int i = 0; i <= 3; i++) level.removeBlock(pos.east(i), false);
    }

    private void tapeDrive() {
        var pos = origin.offset(3, 2, 3);
        var state = ModBlocks.MACHINE_TAPE_DRIVE.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlockAndUpdate(pos, state);
        var rack = (com.hbm.tileentity.machine.TileEntityTapeDrive) level.getBlockEntity(pos);
        var menu = rack.createMenu(79, player.getInventory(), player);
        var io = rack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                .orElseThrow(IllegalStateException::new);
        check("rack_slots", menu.slots.size() == 48 && io.getSlots() == 12 && io.getSlotLimit(11) == 1
                && !io.insertItem(0, new ItemStack(Items.DIRT), false).isEmpty());
        io.insertItem(0, new ItemStack(ModItems.DRIVE_FLASH_EMPTY.get()), false);
        io.insertItem(1, new ItemStack(ModItems.DRIVE_FLASH_BROKEN.get()), false);
        check("rack_single", io.insertItem(2, new ItemStack(ModItems.DRIVE_DISK_EMPTY.get(), 2), false).getCount() == 1);
        io.insertItem(11, new ItemStack(ModItems.DRIVE_DISK_EMPTY.get()), false);
        check("rack_blank_locked", io.extractItem(0, 1, false).isEmpty() && io.extractItem(2, 1, false).isEmpty());
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 0;
        while (data.isFreqTaken(frequency)) frequency++;
        var science = new com.hbm.saveddata.satellites.SatelliteScience();
        var station = (com.hbm.blocks.machine.MachineSatLink) ModBlocks.MACHINE_SATLINK.get();
        level.setBlockAndUpdate(pos.south(), station.getCoreState(Direction.NORTH));
        var link = (com.hbm.tileentity.machine.TileEntityMachineSatLink) level.getBlockEntity(pos.south());
        link.freq = frequency;
        try {
            data.sats.put(frequency, science);
            link.connected = false;
            rack.record();
            check("rack_offline", io.getStackInSlot(2).is(ModItems.DRIVE_DISK_EMPTY.get()));
            link.tick();
            rack.record();
            check("rack_flight", io.getStackInSlot(2).is(ModItems.DRIVE_DISK_FLIGHTDATA.get())
                    && io.getStackInSlot(11).is(ModItems.DRIVE_DISK_EMPTY.get()));
            rack.record();
            check("rack_wait", io.getStackInSlot(11).is(ModItems.DRIVE_DISK_EMPTY.get()));
            var tag = new net.minecraft.nbt.CompoundTag();
            science.writeToNBT(tag);
            tag.putLong("sensorProgress", 100L * 60 * 60 * 20);
            science.readFromNBT(tag);
            rack.record();
            rack.load(rack.saveWithoutMetadata());
            var display = new com.hbm.tileentity.machine.TileEntityTapeDrive(pos, state);
            display.load(rack.getUpdateTag());
            check("rack_indicators", display.indicator(0) == 2 && display.indicator(1) == 1 && display.indicator(2) == 3
                    && display.indicator(3) == 0 && display.indicator(11) == 3);
            check("rack_extract", io.extractItem(11, 1, false).is(ModItems.DRIVE_DISK_ORBITDATA.get())
                    && io.extractItem(1, 1, false).is(ModItems.DRIVE_FLASH_BROKEN.get())
                    && io.extractItem(2, 1, false).is(ModItems.DRIVE_DISK_FLIGHTDATA.get()));
        } finally {
            data.sats.remove(frequency, science);
            level.removeBlock(pos, false);
            level.removeBlock(pos.south(), false);
            for (var drop : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(pos).inflate(2)))
                drop.discard();
        }
    }

    private void satelliteControls() {
        var pos = origin.offset(3, 2, 3);
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_SATLINKER.get().defaultBlockState());
        var linker = (com.hbm.tileentity.machine.TileEntitySatLinker) level.getBlockEntity(pos);
        var menu = linker.createMenu(80, player.getInventory(), player);
        var io = linker.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                .orElseThrow(IllegalStateException::new);
        check("sat_slots", menu.slots.size() == 39 && io.getSlots() == 1
                && !menu.getSlot(0).mayPlace(new ItemStack(Items.DIRT)) && !io.insertItem(0, new ItemStack(Items.DIRT), false).isEmpty());
        var remote = new ItemStack(ModItems.SAT_COORD.get());
        remote.getOrCreateTag().putInt("marker", 42);
        check("sat_insert", io.insertItem(0, remote, false).isEmpty() && io.extractItem(0, 1, true).isEmpty());
        var data = com.hbm.saveddata.SatelliteSavedData.getData(level);
        int frequency = 704132;
        while (data.isFreqTaken(frequency)) frequency++;
        linker.inventory.setStackInSlot(0, new ItemStack(ModItems.SAT_CHIP.get()));
        linker.runRORFunction("FUN:setfreq", new String[]{Integer.toString(frequency)});
        check("sat_radio", Integer.toString(frequency).equals(linker.provideRORValue("VAL:freq"))
                && io.extractItem(0, 1, true).isEmpty());
        var randomChip = new ItemStack(ModItems.SAT_RADAR.get());
        ISatChip.setFreq(randomChip, -1);
        linker.inventory.setStackInSlot(2, randomChip);
        linker.tick();
        int randomId = ISatChip.getFreq(randomChip);
        check("sat_free", randomId >= 0 && randomId < 10_000_000 && !data.isFreqTaken(randomId));
        linker.load(linker.saveWithoutMetadata());
        var linked = io.extractItem(0, 1, false);
        check("sat_copy", linked.is(ModItems.SAT_COORD.get()) && ISatChip.getFreq(linked) == frequency
                && linked.getOrCreateTag().getInt("marker") == 42 && ISatChip.getFreq(linker.inventory.getStackInSlot(2)) == randomId);
        linker.inventory.setStackInSlot(0, ItemStack.EMPTY);
        linker.inventory.setStackInSlot(2, ItemStack.EMPTY);
        level.removeBlock(pos, false);

        var hand = InteractionHand.MAIN_HAND;
        var previous = player.getItemInHand(hand);
        var target = new BlockPos(-120, -1, 362);
        var receiver = new Satellite() {
            BlockPos received;
            @Override public void onCoordAction(net.minecraft.world.level.Level world, net.minecraft.world.entity.player.Player sender,
                                                 int x, int y, int z) { received = new BlockPos(x, y, z); }
        };
        try {
            player.setItemInHand(hand, linked);
            check("sat_unlinked", !ItemSatInterface.sendCoordinates(player, hand, frequency, target));
            data.sats.put(frequency, receiver);
            check("sat_wrong_interface", !ItemSatInterface.sendCoordinates(player, hand, frequency, target));
            receiver.satIface = Satellite.Interfaces.SAT_COORD;
            linked.getItem().inventoryTick(linked, level, player, 0, true);
            check("sat_connected", linked.getOrCreateTag().getBoolean("connected"));
            check("sat_stale", !ItemSatInterface.sendCoordinates(player, hand, frequency + 1, target));
            check("sat_height", !ItemSatInterface.sendCoordinates(player, hand, frequency, target.atY(level.getMaxBuildHeight())));
            check("sat_action", receiver.received == null && ItemSatInterface.sendCoordinates(player, hand, frequency, target)
                    && target.equals(receiver.received));
            player.setItemInHand(hand, ItemStack.EMPTY);
            check("sat_switched", !ItemSatInterface.sendCoordinates(player, hand, frequency, target));
        } finally {
            player.setItemInHand(hand, previous);
            data.sats.remove(frequency, receiver);
        }
    }

    private void miningCharges() {
        var grid = grid();
        var iron = recipe("det_miner");
        var steel = recipe("det_miner_steel");
        fill(grid, iron, 1);
        check("miner_iron", iron.assemble(grid, level.registryAccess()).getCount() == 4 && !steel.matches(grid, level));
        for (var plastic : List.of(ModItems.INGOT_C4.get(), ModItems.INGOT_SEMTEX.get())) {
            fill(grid, steel, 1);
            grid.setItem(4, new ItemStack(plastic));
            grid.setItem(7, new ItemStack(plastic));
            check("miner_steel_" + plastic.getDescriptionId(), steel.matches(grid, level) && !iron.matches(grid, level)
                    && steel.assemble(grid, level.registryAccess()).getCount() == 12);
        }
        var pos = origin.above(11);
        var miner = ModBlocks.DET_MINER.get();
        var flame = ModBlocks.FLAME_WAR.get();
        level.setBlockAndUpdate(pos, flame.defaultBlockState());
        check("flame_unpowered", level.getBlockState(pos).is(flame));
        level.removeBlock(pos, false);
        check("flame_stale", ((com.hbm.interfaces.IBomb) flame).explode(level, pos)
                == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_NO_BOMB);
        level.setBlockAndUpdate(pos, miner.defaultBlockState());
        level.setBlockAndUpdate(pos.east(), Blocks.DIRT.defaultBlockState());
        var pig = net.minecraft.world.entity.EntityType.PIG.create(level);
        pig.setPos(pos.above().getCenter());
        level.addFreshEntity(pig);
        float health = pig.getHealth();
        level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        check("miner_redstone", level.isEmptyBlock(pos) && level.isEmptyBlock(pos.east()));
        check("miner_no_damage", pig.isAlive() && pig.getHealth() == health);
        pig.discard();
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(pos).inflate(3));
        check("miner_loot", drops.stream().anyMatch(e -> e.getItem().is(Items.DIRT))
                && drops.stream().noneMatch(e -> e.getItem().is(miner.asItem())));
        drops.forEach(e -> e.discard());
        level.removeBlock(pos.below(), false);
        check("miner_stale", ((com.hbm.interfaces.IBomb) miner).explode(level, pos)
                == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_NO_BOMB);
    }

    private void bombMulti() {
        var pos = origin.offset(3, 2, 3);
        var block = ModBlocks.BOMB_MULTI.get();
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        var bomb = (TileEntityBombMulti) level.getBlockEntity(pos);
        var menu = bomb.createMenu(81, player.getInventory(), player);
        check("multi_menu", menu.slots.size() == 42 && menu.getSlot(0).getMaxStackSize() == 1);
        check("multi_shape", block.defaultBlockState().getCollisionShape(level, pos).max(Direction.Axis.Y) == 0.5);
        var trigger = (com.hbm.interfaces.IBomb) block;
        for (int slot : new int[]{0, 1, 3, 4}) {
            check("multi_incomplete_" + slot, trigger.explode(level, pos)
                    == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_MISSING_COMPONENT && level.getBlockEntity(pos) == bomb);
            check("multi_limit_" + slot, bomb.inventory.insertItem(slot, new ItemStack(Items.TNT, 2), false).getCount() == 1);
        }
        check("multi_ready", bomb.ready() && bomb.count(TileEntityBombMulti.Modifier.NONE) == 2);
        var options = new net.minecraft.world.item.Item[]{Items.GUNPOWDER, Items.TNT, ModItems.PELLET_CLUSTER.get(),
                ModItems.POWDER_RED_PHOSPHORUS.get(), ModItems.POWDER_POISON.get(), ModItems.PELLET_GAS.get()};
        for (int i = 0; i < options.length; i++) {
            var modifier = TileEntityBombMulti.Modifier.values()[i + 1];
            bomb.inventory.setStackInSlot(2, new ItemStack(options[i]));
            bomb.inventory.setStackInSlot(5, new ItemStack(options[i]));
            check("multi_pair_" + i, bomb.count(modifier) == 2);
        }
        bomb.inventory.setStackInSlot(2, new ItemStack(Items.GUNPOWDER));
        var saved = bomb.saveWithoutMetadata();
        bomb.inventory.setSize(6);
        bomb.load(saved);
        check("multi_resume", bomb.ready() && bomb.count(TileEntityBombMulti.Modifier.POWDER) == 1
                && bomb.count(TileEntityBombMulti.Modifier.GAS) == 1);
        bomb.inventory.setSize(6);
        level.removeBlock(pos, false);
        check("multi_removed", trigger.explode(level, pos) == com.hbm.interfaces.IBomb.BombReturnCode.ERROR_NO_BOMB);
    }

    private void brickFurnace() {
        var pos = origin.offset(3, 2, 3);
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_FURNACE_BRICK.get().defaultBlockState());
        var furnace = (com.hbm.tileentity.machine.TileEntityFurnaceBrick) level.getBlockEntity(pos);
        var menu = furnace.createMenu(82, player.getInventory(), player);
        check("brick_slots", menu != null && menu.slots.size() == 40 && menu.getSlot(1).mayPlace(new ItemStack(Items.COAL))
                && !menu.getSlot(2).mayPlace(new ItemStack(Items.DIRT)) && !menu.getSlot(3).mayPlace(new ItemStack(Items.DIRT)));
        check("brick_faces", java.util.Arrays.equals(furnace.getSlotsForFace(Direction.UP), new int[]{0})
                && java.util.Arrays.equals(furnace.getSlotsForFace(Direction.WEST), new int[]{1})
                && java.util.Arrays.equals(furnace.getSlotsForFace(Direction.DOWN), new int[]{2, 1, 3}));
        furnace.setItem(0, new ItemStack(Items.CLAY_BALL));
        furnace.setItem(1, new ItemStack(Items.COAL, 2));
        furnace.setItem(2, new ItemStack(Items.DIRT));
        furnace.tick();
        check("brick_blocked", furnace.getItem(1).getCount() == 2 && furnace.getItem(0).is(Items.CLAY_BALL));
        furnace.setItem(2, ItemStack.EMPTY);
        for (int i = 0; i < 49; i++) furnace.tick();
        check("brick_progress", furnace.getItem(2).isEmpty() && furnace.getItem(1).getCount() == 1
                && level.getBlockState(pos).getValue(net.minecraft.world.level.block.FurnaceBlock.LIT));
        furnace.load(furnace.saveWithoutMetadata());
        furnace.tick();
        check("brick_resume", furnace.getItem(2).is(Items.BRICK) && furnace.getItem(0).isEmpty());
        ItemStack[] inputs = {new ItemStack(ModItems.BALL_FIRECLAY.get()), new ItemStack(Items.NETHERRACK),
                new ItemStack(Items.COBBLESTONE), new ItemStack(Items.SAND), new ItemStack(Items.OAK_LOG), new ItemStack(Items.RAW_IRON)};
        var results = new net.minecraft.world.item.Item[]{ModItems.INGOT_FIREBRICK.get(), Items.NETHER_BRICK,
                Items.STONE, Items.GLASS, Items.CHARCOAL, Items.IRON_INGOT};
        int[] duration = {50, 50, 100, 100, 100, 200};
        for (int i = 0; i < inputs.length; i++) {
            furnace.setItem(2, ItemStack.EMPTY);
            furnace.setItem(0, inputs[i]);
            for (int t = 1; t < duration[i]; t++) furnace.tick();
            check("brick_timing_" + i, furnace.getItem(2).isEmpty());
            furnace.tick();
            check("brick_result_" + i, furnace.getItem(2).is(results[i]));
        }
        furnace.setItem(2, ItemStack.EMPTY);
        furnace.setItem(0, new ItemStack(Items.CLAY_BALL, 32));
        var wood = com.hbm.items.ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), com.hbm.util.HBMEnums.EnumAshType.WOOD);
        furnace.setItem(3, wood.copy());
        for (int t = 0; t < 1000; t++) furnace.tick();
        check("brick_ash_blocked", furnace.getItem(1).isEmpty() && ItemStack.matches(wood, furnace.getItem(3)));
        furnace.load(furnace.saveWithoutMetadata());
        furnace.setItem(3, ItemStack.EMPTY);
        furnace.tick();
        var coal = com.hbm.items.ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), com.hbm.util.HBMEnums.EnumAshType.COAL);
        check("brick_ash_resume", ItemStack.matches(coal, furnace.getItem(3)));
        furnace.clearContent();
        level.removeBlock(pos, false);
    }

    private void siren() {
        var pos = origin.offset(3, 2, 3);
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_SIREN.get().defaultBlockState());
        var siren = (com.hbm.tileentity.machine.TileEntitySiren) level.getBlockEntity(pos);
        var menu = siren.createMenu(83, player.getInventory(), player);
        check("siren_filter", !menu.getSlot(0).mayPlace(new ItemStack(Items.DIRT)));
        for (var item : ModItems.SIREN_TRACKS) {
            var stack = new ItemStack(item.get());
            var track = ((com.hbm.items.machine.ItemCassette) item.get()).track();
            check("siren_tape_" + track.id(), menu.getSlot(0).mayPlace(stack)
                    && com.hbm.sound.ModSounds.SIRENS.get(track).isPresent());
            siren.inventory.setStackInSlot(0, stack);
            level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            siren.tick();
            check("siren_on_" + track.id(), siren.activeTrack() == track
                    && siren.getUpdateTag().getString("loop").equals(track.loops() ? track.id() : ""));
            var saved = siren.saveWithoutMetadata();
            siren.inventory.setStackInSlot(0, ItemStack.EMPTY);
            siren.tick();
            check("siren_eject_" + track.id(), siren.activeTrack() == null);
            siren.load(saved);
            check("siren_load_" + track.id(), siren.activeTrack() == track && siren.inventory.getStackInSlot(0).is(item.get()));
            level.removeBlock(pos.below(), false);
            siren.tick();
            check("siren_off_" + track.id(), siren.activeTrack() == null);
        }
        siren.inventory.setStackInSlot(0, ItemStack.EMPTY);
        level.removeBlock(pos, false);
    }

    private void autocrafter() {
        var pos = origin.offset(3, 2, 3);
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_AUTOCRAFTER.get().defaultBlockState());
        var machine = (TileEntityAutocrafter) level.getBlockEntity(pos);
        var hydraulic = recipe("part_generic_piston_hydraulic");
        var grid = grid();
        fill(grid, hydraulic, 1);
        var previous = player.containerMenu;
        var menu = machine.createMenu(84, player.getInventory(), player);
        player.containerMenu = menu;
        for (int i = 0; i < 9; i++) {
            menu.setCarried(grid.getItem(i).copy());
            check("auto_sample_" + i, menu.clickMenuButton(player, i)
                    && ItemStack.matches(menu.getCarried(), grid.getItem(i)) && machine.inventory.getStackInSlot(i).isEmpty());
        }
        menu.setCarried(ItemStack.EMPTY);
        player.containerMenu = previous;
        menu.removed(player);
        var expected = hydraulic.getResultItem(level.registryAccess());
        check("auto_preview", ItemStack.matches(machine.sample(9), expected));
        var io = machine.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER)
                .orElseThrow(IllegalStateException::new);
        check("auto_filter", io.getSlots() == 10 && !io.insertItem(1, new ItemStack(Items.DIRT), false).isEmpty()
                && !io.insertItem(9, expected.copy(), false).isEmpty());
        check("auto_limits", io.insertItem(1, grid.getItem(1).copyWithCount(8), true).getCount() == 4
                && io.insertItem(4, grid.getItem(4).copyWithCount(2), true).getCount() == 1 && io.getStackInSlot(1).isEmpty());
        for (int i = 0; i < 9; i++) if (!grid.getItem(i).isEmpty()) io.insertItem(i, grid.getItem(i).copy(), false);
        machine.tick();
        check("auto_no_energy", io.extractItem(1, 1, false).isEmpty() && !io.getStackInSlot(1).isEmpty() && io.getStackInSlot(9).isEmpty());
        machine.inventory.setStackInSlot(9, new ItemStack(Items.DIRT));
        machine.setPower(100);
        machine.tick();
        check("auto_blocked", machine.getPower() == 100 && io.getStackInSlot(9).is(Items.DIRT) && !io.getStackInSlot(1).isEmpty());
        machine.inventory.setStackInSlot(9, ItemStack.EMPTY);
        machine.inventory.setStackInSlot(4, grid.getItem(4).copyWithCount(2));
        machine.tick();
        check("auto_remainder_blocked", machine.getPower() == 100 && io.getStackInSlot(4).getCount() == 2 && io.getStackInSlot(9).isEmpty());
        machine.inventory.setStackInSlot(4, grid.getItem(4).copy());
        machine.load(machine.saveWithoutMetadata());
        machine.tick();
        var rest = io.extractItem(4, 1, false);
        check("auto_empty_tank", rest.is(ModItems.FLUID_TANK.get()) && ItemFluidContainer.isEmpty(rest));
        check("auto_result", machine.getPower() == 0 && ItemStack.matches(io.extractItem(9, 64, false), expected));
        level.removeBlock(pos, false);
    }

    private void massStorage() {
        var grid = grid();
        var base = recipe("mass_storage_0");
        fill(grid, base, 1);
        grid.getItem(4).getOrCreateTagElement("crate_items").put("slot0", new ItemStack(Items.DIAMOND).serializeNBT());
        check("mass_reject_full_crate", !base.matches(grid, level));

        BlockPos pos = origin.offset(3, 2, 3);
        level.setBlockAndUpdate(pos, ModBlocks.MASS_STORAGE_3.get().defaultBlockState());
        var wood = (TileEntityMassStorage) level.getBlockEntity(pos);
        wood.setFilter(new ItemStack(Items.IRON_INGOT));
        for (int i = 0; i < 2; i++) {
            wood.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
            wood.tick();
        }
        check("mass_capacity", wood.count() == 100 && wood.getItem(0).getCount() == 28
                && wood.getBlockState().getAnalogOutputSignal(level, pos) == 15);
        wood.provide(false);
        check("mass_single", wood.count() == 99 && wood.getItem(1).getCount() == 1);
        wood.provide(true);
        check("mass_stack", wood.count() == 36 && wood.getItem(1).getCount() == 64);
        wood.setItem(0, new ItemStack(ModItems.FLUID_BARREL_INFINITE.get()));
        wood.tick();
        check("mass_infinite", wood.count() == 100);
        level.removeBlock(pos, false);

        var block = ModBlocks.MASS_STORAGE_0.get();
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        var unit = (TileEntityMassStorage) level.getBlockEntity(pos);
        var previous = player.containerMenu;
        var menu = unit.createMenu(83, player.getInventory(), player);
        player.containerMenu = menu;
        ItemStack sample = new ItemStack(Items.DIAMOND, 12);
        sample.setHoverName(Component.literal("Warehouse"));
        menu.setCarried(sample);
        check("mass_filter", menu.clickMenuButton(player, 0) && sample.getCount() == 12 && unit.filter().getCount() == 1);
        var handler = unit.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
        check("mass_mismatch", !handler.insertItem(0, new ItemStack(Items.DIAMOND), false).isEmpty());
        check("mass_input", handler.insertItem(0, sample.copy(), false).isEmpty() && handler.extractItem(0, 1, false).isEmpty());
        unit.tick();
        menu.setCarried(ItemStack.EMPTY);
        menu.clickMenuButton(player, 0);
        check("mass_filter_locked", unit.count() == 12 && ItemStack.isSameItemSameTags(unit.filter(), sample));
        menu.clickMenuButton(player, 3);
        unit.tick();
        check("mass_auto", unit.count() == 0 && handler.extractItem(1, 2, false).getCount() == 2);
        unit.runRORFunction("FUN:toggleoutput", new String[0]);
        unit.setItem(0, sample.copy());
        unit.tick();
        unit.setItem(0, sample.copyWithCount(3));
        check("mass_radio", !unit.automatic() && "12".equals(unit.provideRORValue("VAL:fill")));
        player.containerMenu = previous;
        menu.removed(player);
        unit.setPins(73);
        unit.lock();
        check("mass_lock", handler.extractItem(1, 1, false).isEmpty() && !handler.insertItem(0, sample.copy(), false).isEmpty());
        block.playerWillDestroy(level, pos, unit.getBlockState(), player);
        level.destroyBlock(pos, true);
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(pos).inflate(2))
                .stream().filter(e -> e.getItem().is(block.asItem())).toList();
        check("mass_single_drop", drops.size() == 1 && drops.get(0).getItem().getCount() == 1);
        ItemStack packed = drops.get(0).getItem().copy();
        drops.get(0).discard();
        for (int tier = 1; tier <= 2; tier++) {
            var upgrade = recipe("mass_storage_" + tier);
            fill(grid, upgrade, 1);
            grid.setItem(4, packed);
            ItemStack result = upgrade.assemble(grid, level.registryAccess());
            check("mass_upgrade_" + tier, upgrade.matches(grid, level) && result.hasTag()
                    && result.getTag() != packed.getTag() && result.getTag().equals(packed.getTag()));
            packed = result;
        }
        var upgraded = ModBlocks.MASS_STORAGE_2.get();
        level.setBlockAndUpdate(pos, upgraded.defaultBlockState());
        upgraded.setPlacedBy(level, pos, level.getBlockState(pos), player, packed);
        var restored = (TileEntityMassStorage) level.getBlockEntity(pos);
        check("mass_restore", restored.capacity() == 1_000_000 && restored.count() == 12
                && restored.isLocked() && restored.getPins() == 73 && restored.getItem(0).getCount() == 3
                && restored.getItem(1).getCount() == 10 && ItemStack.isSameItemSameTags(restored.filter(), sample));
        var copy = new TileEntityMassStorage(pos, restored.getBlockState());
        copy.load(restored.saveWithoutMetadata());
        check("mass_reload", copy.count() == restored.count() && copy.isLocked() && copy.getItem(1).getCount() == 10);
        var view = new TileEntityMassStorage(pos, restored.getBlockState());
        view.handleUpdateTag(restored.getUpdateTag());
        check("mass_view", view.count() == 12 && view.getPins() == 0 && view.getItem(0).isEmpty()
                && ItemStack.isSameItemSameTags(view.filter(), sample));
        restored.unlock();
        var quick = sample.copy();
        check("mass_quick", restored.quickInsert(quick) && quick.isEmpty() && restored.count() == 24);
        level.removeBlock(pos, false);
    }

    private void powerPylons() {
        var variants = List.of(ModBlocks.RED_PYLON.get(), ModBlocks.RED_PYLON_STEEL.get(),
                ModBlocks.RED_PYLON_MEDIUM_WOOD.get(), ModBlocks.RED_PYLON_MEDIUM_WOOD_TRANSFORMER.get(),
                ModBlocks.RED_PYLON_MEDIUM_STEEL.get(), ModBlocks.RED_PYLON_MEDIUM_STEEL_TRANSFORMER.get());
        var hand = InteractionHand.MAIN_HAND;
        ItemStack old = player.getItemInHand(hand);
        var sites = new ArrayList<BlockPos>();
        var tiles = new ArrayList<TileEntityPowerPylon>();
        for (int i = 0; i < variants.size(); i++) {
            var block = (PowerPylon) variants.get(i);
            BlockPos pos = origin.offset(-10 + 4 * i, 2, -7);
            sites.add(pos);
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            player.setItemInHand(hand, new ItemStack(block));
            var hit = new BlockHitResult(Vec3.atCenterOf(pos.below()), Direction.UP, pos.below(), false);
            player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
            var tile = (TileEntityPowerPylon) level.getBlockEntity(pos);
            tiles.add(tile);
            int top = i < 2 ? 4 : 6;
            check("pylon_place_" + i, tile != null && pos.equals(block.findCore(level, pos.above(top)))
                    && level.isEmptyBlock(pos.above(top + 1)));
            int range = i < 2 ? 25 : 45;
            check("pylon_span_" + i, TileEntityPylonBase.canConnect(tile,
                    new TileEntityPowerPylon(pos.east(range), tile.getBlockState())) == 0
                    && TileEntityPylonBase.canConnect(tile,
                    new TileEntityPowerPylon(pos.east(range + 1), tile.getBlockState())) == 3);
            var mounts = tile.getMountPos();
            check("pylon_mounts_" + i, i < 2 ? mounts.length == 1 && mounts[0].y == 5.5
                    : mounts.length == 3 && mounts[0].y == 7.5 && mounts[2].equals(mounts[0].relative(tile.crossarm(), 2)));
            tile.tick();
            var ports = EnergyNodespace.getNode(level, pos).getConnections();
            boolean transformer = i == 3 || i == 5;
            check("pylon_ports_" + i, ports.length == (i < 2 ? 4 : transformer ? 1 : 0)
                    && !tile.canConnect(Direction.DOWN) && !tile.canConnect(Direction.UP)
                    && (!transformer || ports[0].dir() == tile.crossarm().getOpposite()));
        }
        check("pylon_incompatible", TileEntityPylonBase.canConnect(tiles.get(0), tiles.get(2)) == 1);
        for (int i : List.of(0, 2, 4)) {
            player.setItemInHand(hand, new ItemStack(ModItems.WIRING_RED_COPPER.get()));
            for (int k = i; k <= i + 1; k++) {
                BlockPos top = sites.get(k).above(i == 0 ? 4 : 6);
                var hit = new BlockHitResult(Vec3.atCenterOf(top), Direction.UP, top, false);
                ModItems.WIRING_RED_COPPER.get().useOn(new UseOnContext(player, hand, hit));
            }
            check("pylon_wiring_" + i, tiles.get(i).getConnected().size() == 1
                    && tiles.get(i + 1).getConnected().size() == 1);
            var copy = new TileEntityPowerPylon(sites.get(i), tiles.get(i).getBlockState());
            copy.load(tiles.get(i).getUpdateTag());
            check("pylon_sync_" + i, copy.getConnected().size() == 1
                    && copy.getConnected().get(0)[0] == sites.get(i + 1).getX());
            level.removeBlock(sites.get(i).above(i == 0 ? 4 : 6), false);
            check("pylon_break_" + i, level.isEmptyBlock(sites.get(i)) && tiles.get(i + 1).getConnected().isEmpty());
            level.removeBlock(sites.get(i + 1), false);
            check("pylon_cleanup_" + i, level.isEmptyBlock(sites.get(i + 1).above(i == 0 ? 4 : 6)));
        }
        for (BlockPos site : sites) level.removeBlock(site.below(), false);
        player.setItemInHand(hand, old);
    }

    private void powerDetector() {
        var recipe = recipe("red_connector_super");
        var grid = grid();
        fill(grid, recipe, 1);
        for (var alloy : List.of(ModItems.INGOT_TCALLOY.get(), ModItems.INGOT_CDALLOY.get())) {
            grid.setItem(7, new ItemStack(alloy));
            check("connector_alloy_" + alloy.getDescriptionId(), recipe.matches(grid, level)
                    && recipe.assemble(grid, level.registryAccess()).getCount() == 2);
        }

        BlockPos pos = origin.offset(-6, 10, 5);
        var state = ModBlocks.RED_CONNECTOR_SUPER.get().defaultBlockState().setValue(ConnectorRedWire.FACING, Direction.UP);
        var start = pos.above();
        var end = start.east(15);
        level.setBlockAndUpdate(pos, ModBlocks.MACHINE_DETECTOR.get().defaultBlockState());
        level.setBlockAndUpdate(start, state);
        level.setBlockAndUpdate(end, state);
        var detector = (TileEntityPowerDetector) level.getBlockEntity(pos);
        var a = (TileEntityConnector) level.getBlockEntity(start);
        var b = (TileEntityConnector) level.getBlockEntity(end);
        check("connector_mount", a.getConnectionPoint().equals(Vec3.atCenterOf(start).add(0, .375, 0))
                && a.canConnect(Direction.DOWN) && !a.canConnect(Direction.UP));
        check("connector_limit", TileEntityPylonBase.canConnect(a, new TileEntityConnector(start.east(100), state)) == 0
                && TileEntityPylonBase.canConnect(a, new TileEntityConnector(start.east(101), state)) == 3);
        var standard = ModBlocks.RED_CONNECTOR.get().defaultBlockState();
        check("connector_mixed", TileEntityPylonBase.canConnect(a, new TileEntityConnector(end, standard)) == 3
                && TileEntityPylonBase.canConnect(a, new TileEntityConnector(start.east(9), standard)) == 0);
        a.tick();
        b.tick();
        var first = EnergyNodespace.getNode(level, start);
        var second = EnergyNodespace.getNode(level, end);
        new EnergyNet().joinLink(first);
        new EnergyNet().joinLink(second);
        a.addConnection(end.getX(), end.getY(), end.getZ());
        b.addConnection(start.getX(), start.getY(), start.getZ());
        detector.tick();
        var net = second.getNet();
        check("connector_link", first.getNet() == net && net.getReceivers().containsKey(detector));
        check("detector_charge", net.sendPowerDiode(8) == 3 && detector.getPower() == 5);
        var copy = new TileEntityPowerDetector(pos, detector.getBlockState());
        copy.load(detector.saveWithoutMetadata());
        check("detector_save", copy.getPower() == 5);
        for (int i = 1; i <= 5; i++) {
            detector.tick();
            boolean powered = true;
            for (Direction side : Direction.values()) powered &= level.getSignal(pos, side) == 15;
            check("detector_signal_" + i, powered && detector.getPower() == 5 - i);
        }
        detector.tick();
        check("detector_empty", level.getSignal(pos, Direction.NORTH) == 0);
        level.removeBlock(pos, false);
        check("detector_unsubscribe", !net.getReceivers().containsKey(detector));
        level.removeBlock(start, false);
        check("connector_disconnect", b.getConnected().isEmpty());
        level.removeBlock(end, false);
    }

    private void autocal() {
        BlockPos pos = origin.offset(5, 6, 5);
        var block = (com.hbm.blocks.network.RadioAutocal) ModBlocks.RADIO_AUTOCAL.get();
        check("autocal_place", block.placeMultiblock(level, pos, Direction.SOUTH));
        level.setBlockAndUpdate(pos, block.getCoreState(Direction.SOUTH));
        var tile = (TileEntityRadioAutocal) level.getBlockEntity(pos);
        check("autocal_top", pos.equals(block.findCore(level, pos.above())));
        check("autocal_permission", tile.hasPermission(player));
        CompoundTag upload = new CompoundTag();
        upload.putString("payload", "clockspeed 12\neval 6*7\nsave answer\npush\nendtick\njmp transmit\nshutdown\ndest transmit\npop\nsend wave1_autocal\nendtick\nshutdown");
        tile.receiveControl(upload);
        CompoundTag power = new CompoundTag();
        power.putBoolean("on", true);
        tile.receiveControl(power);
        tile.tick();
        var saved = tile.saveWithoutMetadata();
        check("autocal_arithmetic", "42.0".equals(saved.getCompound("variables").getString("answer"))
                && saved.getInt("stackSize") == 1 && saved.getInt("current") == 5);
        tile.runRORFunction("FUN:suspend", new String[0]);
        tile.tick();
        check("autocal_paused", tile.paused() && tile.saveWithoutMetadata().getInt("current") == 5);
        tile.load(saved);
        tile.tick();
        var channel = new com.hbm.util.Tuple.Pair<net.minecraft.world.level.Level, String>(level, "wave1_autocal");
        check("autocal_restore_send", "42.0".equals(RTTYSystem.newMessages.remove(channel)));
        tile.tick();
        check("autocal_shutdown", !tile.running());
        String original = tile.source();
        upload.putString("payload", "x".repeat(TileEntityRadioAutocal.MAX_SOURCE + 1));
        tile.receiveControl(upload);
        check("autocal_oversize", original.equals(tile.source()));
        upload.putString("payload", "jmp missing");
        tile.receiveControl(upload);
        tile.receiveControl(power);
        tile.tick();
        check("autocal_error", !tile.running() && "NO_DESTINATION".equals(tile.message(5)));
        CompoundTag ignore = new CompoundTag();
        ignore.putBoolean("ignore", true);
        tile.receiveControl(ignore);
        tile.runRORFunction("FUN:enable", new String[0]);
        tile.tick();
        check("autocal_ignore", tile.running() && "no_destination".equals(
                tile.saveWithoutMetadata().getCompound("variables").getString("last_error")));
        tile.runRORFunction("FUN:disable", new String[0]);
        check("autocal_disable", !tile.running());
        level.removeBlock(pos, false);
        check("autocal_remove", level.isEmptyBlock(pos.above()));
    }

    private void decoEmitter() {
        BlockPos pos = origin.offset(-6, 10, 5);
        var state = ModBlocks.DECO_EMITTER.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.EAST);
        level.setBlockAndUpdate(pos, state);
        level.setBlockAndUpdate(pos.east(6), Blocks.STONE.defaultBlockState());
        var emitter = (TileEntityDecoEmitter) level.getBlockEntity(pos);
        emitter.tick();
        check("emitter_range", emitter.length() == 5 && emitter.direction() == Direction.EAST);
        level.setBlockAndUpdate(pos.east(), Blocks.STONE.defaultBlockState());
        emitter.scan();
        check("emitter_blocked", emitter.length() == 0);
        level.removeBlock(pos.east(), false);
        emitter.scan();
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var hand = InteractionHand.MAIN_HAND;
        ItemStack old = player.getItemInHand(hand);
        player.setItemInHand(hand, new ItemStack(Items.RED_DYE, 2));
        state.use(level, player, hand, hit);
        check("emitter_dye", emitter.color() == DyeColor.RED.getFireworkColor()
                && player.getItemInHand(hand).getCount() == 1);
        player.setItemInHand(hand, new ItemStack(ModItems.SCREWDRIVER.get()));
        player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
        check("emitter_thicker", emitter.girth() == 0.625F);
        player.setItemInHand(hand, new ItemStack(ModItems.DEFUSER.get()));
        for (int i = 0; i < 6; i++) player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
        check("emitter_min_width", emitter.girth() == 0.125F);
        player.setItemInHand(hand, new ItemStack(com.hbm.items.ModToolItems.HAND_DRILL.get()));
        for (int i = 1; i <= 5; i++) {
            player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
            check("emitter_mode_" + i, emitter.effect() == i % 5);
            if (i == 4) {
                var copy = new TileEntityDecoEmitter(pos, state);
                copy.load(emitter.getUpdateTag());
                check("emitter_sync", copy.length() == 5 && copy.color() == emitter.color()
                        && copy.effect() == 4 && copy.girth() == 0.125F);
                copy.load(emitter.saveWithoutMetadata());
                check("emitter_reload", copy.length() == 0 && copy.color() == emitter.color()
                        && copy.effect() == 4 && copy.girth() == 0.125F);
            }
        }
        player.setItemInHand(hand, old);
        level.removeBlock(pos, false);
        level.removeBlock(pos.east(6), false);
    }

    private void darkCrystals() {
        BlockPos center = origin.offset(-5, 10, -6);
        var dark = ModBlocks.CRYSTAL_VIRUS.get().defaultBlockState();
        var hardened = ModBlocks.CRYSTAL_HARDENED.get();
        var pulsar = ModBlocks.CRYSTAL_PULSAR.get().defaultBlockState();
        boolean enabled = com.hbm.config.GeneralConfig.enableVirusValue;
        try {
            level.setBlock(center, dark, 2);
            level.setBlock(center.east(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(center.east(2), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(center.west(), hardened.defaultBlockState(), 2);
            com.hbm.config.GeneralConfig.enableVirusValue = false;
            dark.randomTick(level, center, level.random);
            check("crystal_disabled", level.getBlockState(center).is(dark.getBlock())
                    && level.getBlockState(center.east()).is(Blocks.STONE));
            com.hbm.config.GeneralConfig.enableVirusValue = true;
            dark.randomTick(level, center, level.random);
            check("crystal_spread", level.getBlockState(center).is(hardened)
                    && level.getBlockState(center.east()).is(dark.getBlock())
                    && level.getBlockState(center.west()).is(hardened) && level.isEmptyBlock(center.above()));
            level.removeBlock(center.east(2), false);
            check("crystal_isolated", level.getBlockState(center.east()).is(hardened));
            level.setBlock(center, pulsar, 2);
            level.setBlock(center.east(7), dark, 2);
            level.setBlock(center.east(7).above(), dark, 2);
            level.setBlock(center.east(8).above(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlockAndUpdate(center.above(), Blocks.STONE.defaultBlockState());
            check("crystal_pulse_range", level.getBlockState(center.east(7)).is(hardened)
                    && level.getBlockState(center.east(7).above()).is(dark.getBlock()));
        } finally {
            com.hbm.config.GeneralConfig.enableVirusValue = enabled;
            for (BlockPos pos : BlockPos.betweenClosed(center.west(), center.east(8).above()))
                level.setBlock(pos.immutable(), Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private void pipeAnchors() {
        BlockPos start = origin.offset(-6, 10, 5);
        BlockPos end = start.east(10);
        var water = Fluids.WATER.get();
        var block = (com.hbm.blocks.network.FluidPipeAnchor) ModBlocks.PIPE_ANCHOR.get();
        level.setBlockAndUpdate(start, block.defaultBlockState());
        level.setBlockAndUpdate(end, block.defaultBlockState());
        var left = (TileEntityFluidPipeAnchor) level.getBlockEntity(start);
        var right = (TileEntityFluidPipeAnchor) level.getBlockEntity(end);
        left.setFluidType(water);
        right.setFluidType(Fluids.LAVA.get());
        check("anchor_mismatch", !left.connect(right) && !left.connect(left));
        right.setFluidType(Fluids.NONE.get());
        check("anchor_link", left.connect(right) && right.getFluidType() == water && right.getConnected().contains(start));
        check("anchor_port", left.canConnect(water, Direction.DOWN) && !left.canConnect(water, Direction.UP));
        var copy = new TileEntityFluidPipeAnchor(start, block.defaultBlockState());
        copy.load(left.getUpdateTag());
        check("anchor_sync", copy.getConnected().contains(end) && copy.getFluidType() == water);
        left.tick();
        right.tick();
        var provider = water.getNetworkProvider();
        var a = (com.hbm.api.fluid.FluidNode) UniNodespace.getNode(level, start, provider);
        var b = (com.hbm.api.fluid.FluidNode) UniNodespace.getNode(level, end, provider);
        provider.provideNetwork().joinLink(a);
        provider.provideNetwork().joinLink(b);
        left.tick();
        check("anchor_merge", a.hasValidNet() && a.getNet() == b.getNet());
        block.changeTypeRecursively(level, start, water, Fluids.NONE.get(), 1);
        check("anchor_recursive", right.getFluidType() == Fluids.NONE.get() && a.isExpired() && b.isExpired());
        level.setBlockAndUpdate(end, ModBlocks.PIPE_ANCHOR_EXHAUST.get().defaultBlockState());
        var exhaust = (TileEntityFluidPipeAnchor) level.getBlockEntity(end);
        check("anchor_disconnect", left.getConnected().isEmpty() && !left.connect(exhaust));
        check("anchor_exhaust_fixed", !exhaust.setFluidType(water) && !exhaust.canConnect(water, Direction.DOWN));
        exhaust.tick();
        for (var smoke : List.of(Fluids.SMOKE.get(), Fluids.SMOKE_LEADED.get(), Fluids.SMOKE_POISON.get())) {
            check("anchor_exhaust_" + smoke.getName(), exhaust.canConnect(smoke, Direction.DOWN)
                    && UniNodespace.getNode(level, end, smoke.getNetworkProvider()) != null);
        }
        level.removeBlock(start, false);
        level.removeBlock(end, false);
    }

    private void flowControls() {
        BlockPos pos = origin.offset(7, 5, -9);
        var water = Fluids.WATER.get();
        level.setBlockAndUpdate(pos, ModBlocks.FLUID_SWITCH.get().defaultBlockState());
        var valve = (TileEntityFluidValve) level.getBlockEntity(pos);
        valve.setFluidType(water);
        valve.tick();
        check("switch_closed", UniNodespace.getNode(level, pos, water.getNetworkProvider()) == null);
        level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        valve.tick();
        check("switch_open", UniNodespace.getNode(level, pos, water.getNetworkProvider()) != null);
        level.removeBlock(pos.below(), false);
        check("switch_disconnect", UniNodespace.getNode(level, pos, water.getNetworkProvider()) == null);

        level.setBlockAndUpdate(pos, ModBlocks.FLUID_COUNTER_VALVE.get().defaultBlockState());
        var counter = (TileEntityFluidValve) level.getBlockEntity(pos);
        counter.runRORFunction("FUN:setstate", new String[]{"1"});
        check("counter_radio_open", "1".equals(counter.provideRORValue("VAL:state")));
        CompoundTag tag = counter.saveWithoutMetadata();
        tag.putLong("counter", 12345678901L);
        counter.load(tag);
        check("counter_persistence", "12345678901".equals(counter.provideRORValue("VAL:value")));
        counter.runRORFunction("FUN:reset", new String[0]);
        check("counter_reset", counter.getCounter() == 0);
        level.removeBlock(pos, false);

        var block = (FlowControlPump) ModBlocks.FLOW_CONTROL_PUMP.get();
        check("flow_pump_place", block.placeMultiblock(level, pos, Direction.SOUTH));
        level.setBlockAndUpdate(pos, block.getCoreState(Direction.SOUTH));
        var pump = (TileEntityFlowControlPump) level.getBlockEntity(pos);
        pump.configureFluid(water);
        var out = (TileEntityFlowControlPump.Port) level.getBlockEntity(pos.relative(pump.output()));
        var in = (TileEntityFlowControlPump.Port) level.getBlockEntity(pos.relative(pump.output().getOpposite()));
        check("flow_pump_one_way", out.transferFluid(water, 0, 100) == 100 && in.transferFluid(water, 0, 150) == 50);
        check("flow_pump_output", in.getFluidAvailable(water, 0) == 0 && out.getFluidAvailable(water, 0) == 100);
        CompoundTag settings = new CompoundTag();
        settings.putInt("capacity", 25);
        settings.putInt("pressure", 3);
        pump.receiveControl(settings);
        check("flow_pump_keep_contents", out.getFluidAvailable(water, 0) == 100 && in.getDemand(water, 0) == 0);
        level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        pump.tick();
        check("flow_pump_paused", out.getFluidAvailable(water, 0) == 0);
        level.removeBlock(pos.below(), false);
        pump.tick();
        out.useUpFluid(water, 0, 100);
        pump.tick();
        check("flow_pump_resize", in.getDemand(water, 0) == 25);
        pump.receiveControl(settings);
        check("flow_pump_pressure", in.getDemand(water, 3) == 25 && in.getDemand(water, 0) == 0);
    }

    private void containmentBox() {
        CraftingRecipe recipe = recipe("containment_box");
        CraftingContainer grid = grid();
        fill(grid, recipe, 1);
        check("box_empty_crate", recipe.matches(grid, level));
        ItemStack box = recipe.assemble(grid, level.registryAccess());
        check("box_result", box.is(ModItems.CONTAINMENT_BOX.get()));
        grid.getItem(4).getOrCreateTagElement("crate_items").put("slot0", new ItemStack(Items.DIAMOND).serializeNBT());
        check("box_reject_filled_crate", !recipe.matches(grid, level));

        var inventory = player.getInventory();
        ItemStack previous = inventory.getItem(0);
        ItemStack previousInput = inventory.getItem(9);
        try {
            inventory.setItem(0, box);
            var menu = new ContainerContainmentBox(1, inventory, box, 0);
            check("box_reject_nested", !menu.getSlot(0).mayPlace(box.copy()));
            check("box_reject_crate", !menu.getSlot(0).mayPlace(grid.getItem(4)));
            int size = ItemContainmentBox.SLOTS;
            inventory.setItem(9, new ItemStack(ModItems.INGOT_URANIUM.get(), size + 1));
            menu.quickMoveStack(player, size);
            check("box_overflow", inventory.getItem(9).getCount() == 1);
            var reopened = new ContainerContainmentBox(2, inventory, box, 0);
            for (int i = 0; i < size; i++) {
                ItemStack held = reopened.getSlot(i).getItem();
                check("box_slot_" + i, held.is(ModItems.INGOT_URANIUM.get()) && held.getCount() == 1);
            }
            float raw = HazardSystem.getHazardLevelFromStack(inventory.getItem(9), HazardRegistry.RADIATION) * size;
            float shielded = HazardSystem.getHazardLevelFromStack(box, HazardRegistry.RADIATION);
            check("box_radiation", raw > 0 && Math.abs(shielded - BobMathUtil.squirt(raw)) < 0.0001);
        } finally {
            inventory.setItem(0, previous);
            inventory.setItem(9, previousInput);
        }
    }

    private void recipes() {
        WorkbenchWaveOneRecipes.generate(finished -> {
            CraftingRecipe recipe = (CraftingRecipe) level.getRecipeManager().byKey(finished.getId()).orElseThrow(() -> new IllegalStateException("Recipe missing: " + finished.getId()));
            CraftingContainer grid = grid(); fill(grid, recipe, 1);
            check("recipe_" + finished.getId().getPath(), recipe.matches(grid, level));
            ItemStack expected = recipe.getResultItem(level.registryAccess());
            check("result_" + finished.getId().getPath(), ItemStack.matches(expected, recipe.assemble(grid, level.registryAccess())));
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                RecipeSerializer serializer = recipe.getSerializer();
                serializer.toNetwork(buffer, recipe);
                CraftingRecipe copy = (CraftingRecipe) serializer.fromNetwork(recipe.getId(), buffer);
                check("network_" + finished.getId().getPath(), Objects.requireNonNull(copy).matches(grid, level) && ItemStack.matches(expected, copy.assemble(grid, level.registryAccess())));
            } finally { buffer.release(); }
            recipes++;
        }, InventoryChangeTrigger.TriggerInstance::hasItems);
        check("two_resistant_ingots", new ItemStack(ModItems.INGOT_TCALLOY.get()).is(com.hbm.items.ModItemTags.ANY_RESISTANTALLOY_INGOT) && new ItemStack(ModItems.INGOT_CDALLOY.get()).is(com.hbm.items.ModItemTags.ANY_RESISTANTALLOY_INGOT));
        check("two_bronze_ingots", new ItemStack(ModItems.INGOT_BISMUTH_BRONZE.get()).is(com.hbm.items.ModItemTags.ANY_BISMOID_BRONZE_INGOT) && new ItemStack(ModItems.INGOT_ARSENIC_BRONZE.get()).is(com.hbm.items.ModItemTags.ANY_BISMOID_BRONZE_INGOT));
        check("bismuth_not_bronze", !new ItemStack(ModItems.INGOT_BISMUTH.get()).is(com.hbm.items.ModItemTags.ANY_BISMOID_BRONZE_INGOT));
    }
    private void variants() {
        CraftingRecipe book = recipe("book_of_"); CraftingContainer grid = grid(); fill(grid, book, 1);
        check("book_eight_pages", book.matches(grid, level));
        grid.setItem(1, grid.getItem(0).copy());
        check("book_repeated_page_rejected", !book.matches(grid, level));
        VariantIngredient first = new VariantIngredient(ModItems.PAGE_OF.get(), 0);
        check("default_page_zero", first.test(new ItemStack(ModItems.PAGE_OF.get())));
        ItemStack named = VariantIngredient.stack(ModItems.PAGE_OF.get(), 0); named.setHoverName(net.minecraft.network.chat.Component.literal("page"));
        check("named_page_accepted", first.test(named));
        check("wrong_page_rejected", !first.test(VariantIngredient.stack(ModItems.PAGE_OF.get(), 1)));
        Ingredient jsonCopy = Ingredient.fromJson(first.toJson());
        check("variant_json_roundtrip", jsonCopy.test(named) && !jsonCopy.test(VariantIngredient.stack(ModItems.PAGE_OF.get(), 1)));
        for (String name : List.of("circuit_star_component_chipset", "circuit_star_component_cpu", "circuit_star_component_ram", "circuit_star_component_card", "circuit_star")) {
            CraftingRecipe recipe = recipe(name); grid = grid(); fill(grid, recipe, 1);
            grid.setItem(1, grid.getItem(0).copy());
            check("distinct_" + name, !recipe.matches(grid, level));
        }
        check("steel_gear_item", recipe("gear_large_steel").getResultItem(level.registryAccess()).is(ModItems.GEAR_LARGE_STEEL.get()));
        check("iron_gear_item", recipe("gear_large_iron").getResultItem(level.registryAccess()).is(ModItems.GEAR_LARGE_IRON.get()));
        check("gear_items_distinct", ModItems.GEAR_LARGE_IRON.get()!=ModItems.GEAR_LARGE_STEEL.get());
        check("gear_outputs_no_subtype_nbt", !recipe("gear_large_iron").getResultItem(level.registryAccess()).hasTag() && !recipe("gear_large_steel").getResultItem(level.registryAccess()).hasTag());
        ItemStack oldSteel=new ItemStack(ModItems.LEGACY_GEAR_LARGE.get(),7);
        oldSteel.getOrCreateTag().putInt("CustomModelData",1);
        oldSteel.setHoverName(net.minecraft.network.chat.Component.literal("test gear"));
        player.getInventory().setItem(0,oldSteel);
        oldSteel.getItem().inventoryTick(oldSteel,level,player,0,false);
        ItemStack migrated=player.getInventory().getItem(0);
        check("legacy_gear_inventory_migration",migrated.is(ModItems.GEAR_LARGE_STEEL.get()) && migrated.getCount()==7 && migrated.hasCustomHoverName() && !Objects.requireNonNull(migrated.getTag()).contains("CustomModelData"));
        ItemStack oldDamage=new ItemStack(ModItems.LEGACY_GEAR_LARGE.get()); oldDamage.setDamageValue(1);
        check("legacy_damage_gear_migration",ItemGear.convertLegacy(oldDamage).is(ModItems.GEAR_LARGE_STEEL.get()));
        check("legacy_iron_gear_migration",ItemGear.convertLegacy(new ItemStack(ModItems.LEGACY_GEAR_LARGE.get())).is(ModItems.GEAR_LARGE_IRON.get()));
        check("plushie_variant", VariantIngredient.variant(recipe("plushie_numbernine").getResultItem(level.registryAccess())) == 2);
    }
    private void separateGears() {
        var blocks=List.of(ModBlocks.MACHINE_STIRLING.get(),ModBlocks.MACHINE_STIRLING_STEEL.get());
        var gears=List.of(ModItems.GEAR_LARGE_IRON.get(),ModItems.GEAR_LARGE_STEEL.get());
        for(int tier=0;tier<2;tier++) {
            var block=(com.hbm.blocks.machine.MachineStirling)blocks.get(tier);
            BlockPos pos=origin.offset(-10+tier*5,0,-5);
            var state=block.getCoreState(Direction.SOUTH);
            level.setBlock(pos,state,3);
            var machine=(com.hbm.tileentity.machine.TileEntityStirling)level.getBlockEntity(pos);
            Objects.requireNonNull(machine).hasCog=false;
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(gears.get(1-tier)));
            block.use(state,level,pos,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
            check("stirling_wrong_gear_"+tier,!machine.hasCog && player.getMainHandItem().getCount()==1);
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(gears.get(tier)));
            block.use(state,level,pos,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
            check("stirling_correct_gear_"+tier,machine.hasCog && player.getMainHandItem().isEmpty());
            player.getInventory().clearContent();
            var cog=new com.hbm.entity.projectile.EntityCog(level,pos.getX(),pos.getY()+3,pos.getZ()).setMeta(tier);
            cog.interact(player,InteractionHand.MAIN_HAND);
            boolean found=false;
            for(int slot=0;slot<player.getInventory().getContainerSize();slot++) if(player.getInventory().getItem(slot).is(gears.get(tier))) found=true;
            check("cog_pickup_separate_item_"+tier,found && cog.isRemoved());
        }
    }

    private void craftingMenu(boolean shift) {
        player.getInventory().clearContent();
        level.setBlock(origin, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        CraftingMenu menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, origin));
        player.containerMenu = menu;
        CraftingRecipe recipe = recipe("gear_large_steel");
        CraftingContainer grid = grid(); fill(grid, recipe, shift ? 2 : 1);
        for (int i = 0; i < 9; i++) menu.getSlot(i+1).set(grid.getItem(i));
        check("menu_result_" + shift, menu.getSlot(0).getItem().is(ModItems.GEAR_LARGE_STEEL.get()));
        if (shift) {
            menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
            int count = 0; for (int i=0;i<player.getInventory().getContainerSize();i++) { ItemStack stack = player.getInventory().getItem(i); if (stack.is(ModItems.GEAR_LARGE_STEEL.get())) count += stack.getCount(); }
            check("shift_craft_variant_count", count == 2);
        } else {
            menu.clicked(0, 0, ClickType.PICKUP, player);
            check("normal_craft_variant_count", menu.getCarried().getCount() == 1 && menu.getCarried().is(ModItems.GEAR_LARGE_STEEL.get()));
        }
        for (int i=1;i<=9;i++) check("consumed_" + shift + "_" + i, menu.getSlot(i).getItem().isEmpty());
        player.containerMenu = player.inventoryMenu;
    }
    private void fluids() {
        CraftingRecipe eye = recipe("ams_core_eyeofharmony"); CraftingContainer grid = grid(); fill(grid, eye, 1);
        int barrels=0;
        for (int i=0;i<9;i++) if (grid.getItem(i).is(ModItems.FLUID_BARREL.get())) {
            barrels++;
            check("barrel_return_"+i, eye.getRemainingItems(grid).get(i).is(ModItems.FLUID_BARREL.get()) && ItemFluidContainer.isEmpty(eye.getRemainingItems(grid).get(i)));
            ItemStack saved=grid.getItem(i); grid.setItem(i, ItemFluidContainer.createForFluid(ModItems.FLUID_BARREL.get(), Fluids.WATER.get()));
            check("foreign_fluid_rejected_"+i, !eye.matches(grid,level)); grid.setItem(i,saved);
        }
        check("four_lava_barrels", barrels==4);
        CraftingRecipe bdcl=recipe("bdcl"); grid=grid(); fill(grid,bdcl,1);
        int tanks=0;
        for(int i=0;i<9;i++) if(grid.getItem(i).is(ModItems.FLUID_TANK.get())) { tanks++; check("water_tank_return", ItemFluidContainer.isEmpty(bdcl.getRemainingItems(grid).get(i)) && bdcl.getRemainingItems(grid).get(i).is(ModItems.FLUID_TANK.get())); }
        check("bdcl_one_water_tank", tanks==1);
        ItemStackHandler handler=new ItemStackHandler(2); handler.setStackInSlot(0,new ItemStack(ModItems.INF_WATER.get()));
        FluidTankHBM tank=new FluidTankHBM(Fluids.WATER.get(),1000); FluidLoaderInfinite loader=new FluidLoaderInfinite();
        check("water_production",loader.emptyItem(handler,0,1,tank) && tank.getFill()==50 && handler.getStackInSlot(0).getCount()==1);
        tank.setType(Fluids.LAVA.get()); check("water_wrong_tank",!loader.emptyItem(handler,0,1,tank) && tank.getFill()==0);
        handler.setStackInSlot(0,new ItemStack(ModItems.CHLORINE_PINWHEEL.get())); tank.setType(Fluids.CHLORINE.get());
        for(int i=0;i<100;i++) loader.emptyItem(handler,0,1,tank);
        check("chlorine_production",tank.getFill()>0 && tank.getFill()<=100 && handler.getStackInSlot(0).getCount()==1);
    }
    private void containerMenu(String name, Item container, int expectedEmpty) {
        player.getInventory().clearContent();
        CraftingMenu menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, origin));
        player.containerMenu = menu;
        CraftingRecipe recipe = recipe(name); CraftingContainer grid = grid(); fill(grid, recipe, 2);
        for (int i=0;i<9;i++) menu.getSlot(i+1).set(grid.getItem(i));
        menu.clicked(0,0,ClickType.QUICK_MOVE,player);
        int results=0, empties=0, filled=0;
        for (int i=0;i<player.getInventory().getContainerSize();i++) {
            ItemStack stack=player.getInventory().getItem(i);
            if (stack.is(recipe.getResultItem(level.registryAccess()).getItem())) results+=stack.getCount();
            if (stack.is(container)) { if (ItemFluidContainer.isEmpty(stack)) empties+=stack.getCount(); else filled+=stack.getCount(); }
        }
        for (int i=1;i<=9;i++) { ItemStack stack=menu.getSlot(i).getItem(); if(stack.is(container)) { if(ItemFluidContainer.isEmpty(stack)) empties+=stack.getCount();else filled+=stack.getCount(); } }
        check("shift_container_results_"+name, results == 2 * recipe.getResultItem(level.registryAccess()).getCount());
        check("shift_container_remainders_"+name, empties==expectedEmpty && filled==0);
        player.containerMenu=player.inventoryMenu;
    }

    private void locks() {
        BlockPos forgePos=origin.offset(2,0,0); level.setBlock(forgePos,ModBlocks.MACHINE_KEYFORGE.get().defaultBlockState(),3);
        TileEntityMachineKeyForge forge=(TileEntityMachineKeyForge)level.getBlockEntity(forgePos);
        ItemStack lock=new ItemStack(ModItems.PADLOCK.get()); Objects.requireNonNull(forge).setItem(2,lock); forge.tick();
        check("forge_assigns_pins",ItemKeyPin.getPins(lock)>=100 && ItemKeyPin.getPins(lock)<=999);
        forge.setItem(2,ItemStack.EMPTY); forge.setItem(0,lock); ItemStack key=new ItemStack(ModItems.KEY.get()); forge.setItem(1,key); forge.tick();
        check("forge_copies_key",ItemKeyPin.getPins(key)==ItemKeyPin.getPins(lock));
        BlockPos cratePos=origin.offset(3,0,0); level.setBlock(cratePos,ModBlocks.CRATE_IRON.get().defaultBlockState(),3);
        TileEntityLockableBase crate=(TileEntityLockableBase)level.getBlockEntity(cratePos);
        player.setItemInHand(InteractionHand.MAIN_HAND,lock);
        ModItems.PADLOCK.get().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(cratePos),Direction.UP,cratePos,false)));
        check("padlock_installed", Objects.requireNonNull(crate).isLocked() && lock.isEmpty());
        player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY); check("locked_crate_denied",!crate.canAccess(player));
        player.setItemInHand(InteractionHand.MAIN_HAND,key); check("matching_key_access",crate.canAccess(player));
        var saved=crate.saveWithFullMetadata(); check("pins_saved",saved.getInt("lock")==ItemKeyPin.getPins(key));
    }
    private void items() {
        for (var item:List.of(ModItems.PADLOCK_RUSTY.get(),ModItems.PADLOCK.get(),ModItems.PADLOCK_REINFORCED.get(),ModItems.PADLOCK_UNBREAKABLE.get(),ModItems.POLAROID.get(),ModItems.AMS_CORE_SING.get(),ModItems.AMS_CORE_WORMHOLE.get(),ModItems.AMS_CORE_EYEOFHARMONY.get(),ModItems.AMS_CORE_THINGY.get()))
            check("single_stack_"+net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item),new ItemStack(item).getMaxStackSize()==1);
        player.setHealth(9); ModItems.POLAROID.get().inventoryTick(new ItemStack(ModItems.POLAROID.get()),level,player,0,false);
        check("polaroid_resistance",player.hasEffect(MobEffects.DAMAGE_RESISTANCE) && Objects.requireNonNull(player.getEffect(MobEffects.DAMAGE_RESISTANCE)).getAmplifier()==2);
        check("ams_power_long",ItemAMSCore.getPowerBase(new ItemStack(ModItems.AMS_CORE_THINGY.get()))==5_000_000_000L);
        check("ams_eye_parameters",ItemAMSCore.getHeatBase(new ItemStack(ModItems.AMS_CORE_EYEOFHARMONY.get()))==300 && ItemAMSCore.getFuelBase(new ItemStack(ModItems.AMS_CORE_EYEOFHARMONY.get()))==10);
        ItemStack drink=new ItemStack(ModItems.BDCL.get(),2); ModItems.BDCL.get().finishUsingItem(drink,level,player); check("bdcl_consumes_once",drink.getCount()==1);
        player.getAbilities().instabuild=true; ModItems.BDCL.get().finishUsingItem(drink,level,player); check("bdcl_creative_keeps_item",drink.getCount()==1); player.getAbilities().instabuild=false;
        BlockPos anchor=origin.offset(-5,0,0); level.setBlock(anchor,ModBlocks.TELEANCHOR.get().defaultBlockState(),3);
        ItemStack remote=new ItemStack(ModItems.ANCHOR_REMOTE.get()); player.setItemInHand(InteractionHand.MAIN_HAND,remote);
        ModItems.ANCHOR_REMOTE.get().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(anchor),Direction.UP,anchor,false)));
        ItemAnchorRemote item=(ItemAnchorRemote)remote.getItem(); item.setCharge(remote,20_000); item.use(level,player,InteractionHand.MAIN_HAND);
        check("anchor_teleport_charge",player.getX()==anchor.getX()+0.5 && player.getY()==anchor.getY()+1 && item.getCharge(remote)==10_000);
        level.removeBlock(anchor,false); item.use(level,player,InteractionHand.MAIN_HAND); check("missing_anchor_no_charge",item.getCharge(remote)==10_000);
    }
    private void standaloneBehavior() {
        BlockPos pos=origin.offset(-8,0,-8);
        var state=ModBlocks.MACHINE_PRESS.get().defaultBlockState().setValue(com.hbm.blocks.BlockDummyable.DUMMY_STATE,2);
        level.setBlock(pos,state,3);
        var press=(com.hbm.tileentity.machine.TileEntityMachinePress)level.getBlockEntity(pos);
        var inventory=(net.minecraftforge.items.IItemHandlerModifiable) Objects.requireNonNull(press).getInventory();
        inventory.setStackInSlot(1,new ItemStack(ModItems.STAMP_IRON_PLATE.get()));
        inventory.setStackInSlot(2,new ItemStack(Items.IRON_INGOT,16));
        press.burnTime=10_000;press.speed=0;
        com.hbm.tileentity.machine.TileEntityMachinePress.serverTick(level,pos,state,press);
        int normal=press.speed;
        press.speed=0;level.setBlock(pos.west(),ModBlocks.PRESS_PREHEATER.get().defaultBlockState(),3);
        com.hbm.tileentity.machine.TileEntityMachinePress.serverTick(level,pos,state,press);
        check("press_preheater_fourfold_acceleration",normal==2 && press.speed==8);
        // Проверяем в центре ячейки PRISM, без интерполяции между соседями.
        BlockPos radiation=origin.offset(-6,8,10);
        com.hbm.handler.radiation.RadiationEvents.setRadiation(level,radiation,100F);
        ModBlocks.RAD_ABSORBER_RED.get().tick(ModBlocks.RAD_ABSORBER_RED.get().defaultBlockState(),level,radiation,level.random);
        check("absorber_red_amount",Math.abs(com.hbm.handler.radiation.RadiationEvents.getRadiation(level,radiation)-90F)<0.01F);
        com.hbm.handler.radiation.RadiationEvents.setRadiation(level,radiation,100F);
        ModBlocks.RAD_ABSORBER_BASE.get().tick(ModBlocks.RAD_ABSORBER_BASE.get().defaultBlockState(),level,radiation,level.random);
        check("absorber_base_amount",Math.abs(com.hbm.handler.radiation.RadiationEvents.getRadiation(level,radiation)-97.5F)<0.01F);
        com.hbm.handler.radiation.RadiationEvents.setRadiation(level,radiation,100F);
        ModBlocks.RAD_ABSORBER_PINK.get().tick(ModBlocks.RAD_ABSORBER_PINK.get().defaultBlockState(),level,radiation,level.random);
        check("absorber_clamps_zero",com.hbm.handler.radiation.RadiationEvents.getRadiation(level,radiation)==0F);
        var cart=new net.minecraft.world.entity.vehicle.Minecart(level,pos.getX(),pos.getY()+2,pos.getZ());
        cart.setDeltaMovement(1,0.5,-1);
        var rail=(com.hbm.blocks.machine.RailBooster)ModBlocks.RAIL_BOOSTER.get();
        rail.onMinecartPass(rail.defaultBlockState(),level,pos,cart);
        check("rail_boost_115_percent",Math.abs(cart.getDeltaMovement().x-1.15)<0.00001 && Math.abs(cart.getDeltaMovement().y-0.575)<0.00001 && rail.getRailMaxSpeed(rail.defaultBlockState(),level,pos,cart)==1F);
        BlockPos cable=origin.offset(8,0,8);
        level.setBlock(cable,ModBlocks.RED_CABLE.get().defaultBlockState(),3);
        level.setBlock(cable.east(),ModBlocks.RED_CABLE.get().defaultBlockState(),3);
        check("red_cable_connects",com.hbm.util.Library.canConnect(level, cable.east(), net.minecraft.core.Direction.EAST));
        check("red_cable_real_conductor",level.getBlockEntity(cable) instanceof com.hbm.api.energy.IEnergyConductor);
        BlockPos pump=origin.offset(-9,1,0);
        level.setBlock(pump.below(),Blocks.STONE.defaultBlockState(),3);
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.WATZ_PUMP.get()));
        ModItems.WATZ_PUMP.get().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pump.below()),Direction.UP,pump.below(),false)));
        check("watz_pump_real_placement",level.getBlockState(pump).is(ModBlocks.WATZ_PUMP.get()) && level.getBlockState(pump.above()).is(ModBlocks.WATZ_PUMP.get()) && level.getBlockEntity(pump) instanceof com.hbm.tileentity.deco.TileEntitySimpleOBJ);
        info("watz_creative",player.isCreative());
        info("watz_loot",ModBlocks.WATZ_PUMP.get().getLootTable());
        ModBlocks.WATZ_PUMP.get().playerWillDestroy(level,pump,level.getBlockState(pump),player);
        level.destroyBlock(pump,false);
        int pumpDrops=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pump).inflate(3)).stream().filter(e -> e.getItem().is(ModItems.WATZ_PUMP.get())).mapToInt(e -> e.getItem().getCount()).sum();
        check("watz_pump_single_drop", pumpDrops == 1 && !level.getBlockState(pump.above()).is(ModBlocks.WATZ_PUMP.get()));


    }

    private void blocks() {
        level.setBlock(origin.offset(0,3,0),ModBlocks.LAMP_TRITIUM_GREEN_OFF.get().defaultBlockState(),3);
        level.setBlock(origin.offset(-1,3,0),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);
        level.setBlock(origin.offset(6,0,0),Blocks.STONE.defaultBlockState(),3);
        level.setBlock(origin.offset(6,6,0),ModBlocks.SAND_MIX_QUARTZ.get().defaultBlockState(),3);
        level.setBlock(origin.offset(9,0,0),ModBlocks.FIELD_DISTURBER.get().defaultBlockState(),3);
        check("depth_preserves_class",ModBlocks.DEPTH_BRICK.get() instanceof com.hbm.blocks.generic.BlockDepth);
        check("cm_tank_no_controller",!(ModBlocks.CM_TANK_STEEL.get() instanceof net.minecraft.world.level.block.EntityBlock));
        check("watz_dimensions",Arrays.equals(((com.hbm.blocks.machine.WatzPump)ModBlocks.WATZ_PUMP.get()).getDimensions(),new int[]{1,0,0,0,0,0}));
    }
}
