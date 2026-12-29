package com.hbm_addons.test;

import com.hbm.api.fluid.IFluidReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.inventory.container.ContainerRBMKFuelInventory;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKColumn;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKFuelInventory;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.IItemHandler;

import java.util.UUID;

public final class RBMKLoadingTestRunner extends TestRunner {
    private static final BlockPos CHANNEL = new BlockPos(4, 200, 4);
    private static final BlockPos AUTOLOADER = CHANNEL.above(RBMKColumn.COLUMN_HEIGHT + 1);
    private static final BlockPos STORAGE = CHANNEL.east(4);
    private static final BlockPos BOILER = CHANNEL.south(4);
    private static final BlockPos CONNECTOR = BOILER.below(2);
    private static final String ROD_MARKER = "rbmk_loading_marker";

    private final FakePlayer player;
    private TileEntityRBMKColumn channel;
    private TileEntityRBMKFuelInventory storage;
    private TileEntityRBMKFuelInventory loader;
    private IItemHandler loaderAutomation;

    public RBMKLoadingTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "rbmk_loading"));
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount == 1) {
            clearArea(CHANNEL, 9, 14, 9);
            level.removeBlock(CONNECTOR, false);
            BlockEntity rod = place(ModBlocks.RBMK_ROD.get(), CHANNEL);
            BlockEntity loaderBlock = place(ModBlocks.RBMK_AUTOLOADER.get(), AUTOLOADER);
            BlockEntity storageBlock = place(ModBlocks.RBMK_STORAGE.get(), STORAGE);
            BlockEntity boiler = place(ModBlocks.RBMK_BOILER.get(), BOILER);
            BlockEntity connector = place(ModBlocks.RBMK_LOADER.get(), CONNECTOR);
            boolean formed = rod instanceof TileEntityRBMKColumn && loaderBlock instanceof TileEntityRBMKFuelInventory
                    && storageBlock instanceof TileEntityRBMKFuelInventory && boiler instanceof TileEntityRBMKColumn
                    && connector instanceof IFluidReceiver;
            check("loading_blocks_formed", formed);
            check("autoloader_forms_nine_block_structure", level.getBlockState(AUTOLOADER.above(8)).is(ModBlocks.RBMK_AUTOLOADER.get()));
            check("autoloader_shaft_collision_is_narrow", level.getBlockState(AUTOLOADER)
                    .getCollisionShape(level, AUTOLOADER).bounds().getXsize() == 0.25);
            if (!formed) {
                finish(false);
                return true;
            }
            channel = (TileEntityRBMKColumn) rod;
            loader = (TileEntityRBMKFuelInventory) loaderBlock;
            storage = (TileEntityRBMKFuelInventory) storageBlock;
            IFluidReceiver connectorReceiver = (IFluidReceiver) connector;
            check("lower_connector_accepts_feed_from_side", connectorReceiver.canConnect(Fluids.WATER.get(), Direction.EAST)
                    && connectorReceiver.transferFluid(Fluids.WATER.get(), 0, 100) == 0
                    && boiler.saveWithoutMetadata().getInt("feed_fill") == 100);
            check("lower_connector_rejects_up_face", !connectorReceiver.canConnect(Fluids.WATER.get(), Direction.UP));

            IItemHandler storageItems = storage.inventory();
            check("storage_has_twelve_slots", storageItems.getSlots() == 12);
            check("storage_rejects_unrelated_items",
                    !storageItems.insertItem(0, new ItemStack(Items.COBBLESTONE), false).isEmpty());
            ItemStack stored = new ItemStack(ModItems.RBMK_FUEL_HEU233.get());
            stored.getOrCreateTag().putString(ROD_MARKER, "storage");
            storageItems.insertItem(11, stored, false);

            ItemStack worn = new ItemStack(ModItems.RBMK_FUEL_UEU.get());
            worn.getOrCreateTag().putDouble("yield", 40_000_000);
            worn.getOrCreateTag().putString(ROD_MARKER, "removed");
            player.setItemInHand(InteractionHand.MAIN_HAND, worn.copy());
            channel.interact(player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

            player.setPos(AUTOLOADER.getX() + 0.5, AUTOLOADER.getY(), AUTOLOADER.getZ() + 1.5);
            ContainerRBMKFuelInventory menu = new ContainerRBMKFuelInventory(1, player.getInventory(), loader);
            check("menu_changes_threshold", menu.clickMenuButton(player, 1) && loader.threshold() == 55);
            BlockEntity upper = level.getBlockEntity(AUTOLOADER.above(8));
            var upperCap = upper == null ? null : upper.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).resolve();
            check("upper_autoloader_connects_to_item_automation", upperCap != null && upperCap.isPresent());
            loaderAutomation = upperCap == null || upperCap.isEmpty()
                    ? loader.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new)
                    : upperCap.get();
            check("autoloader_checks_enrichment",
                    !loaderAutomation.insertItem(0, worn.copyWithCount(1), true).isEmpty());
            check("autoloader_rejects_output_insertion",
                    !loaderAutomation.insertItem(9, new ItemStack(ModItems.RBMK_FUEL_MEU.get()), true).isEmpty());
            check("autoloader_accepts_fresh_fuel",
                    loaderAutomation.insertItem(0, new ItemStack(ModItems.RBMK_FUEL_MEU.get()), false).isEmpty());
        }
        if (tickCount == 40) {
            CompoundTag cycle = loader.saveWithoutMetadata();
            check("loader_is_extending_before_exchange", cycle.getBoolean("extending") && cycle.getInt("travelTicks") > 0);
            check("cycle_state_round_trip", roundTrips(loader));
            check("automation_locks_during_cycle",
                    !loaderAutomation.insertItem(1, new ItemStack(ModItems.RBMK_FUEL_MEU.get()), true).isEmpty());
        }
        if (tickCount == 260) {
            ItemStack removed = loader.inventory().getStackInSlot(9);
            ItemStack loaded = ItemStack.of(channel.saveWithoutMetadata().getCompound("fuel"));
            ItemStack stored = storage.inventory().getStackInSlot(0);
            check("autoloader_replaces_fuel", loaded.is(ModItems.RBMK_FUEL_MEU.get()));
            check("spent_rod_keeps_nbt", removed.is(ModItems.RBMK_FUEL_UEU.get())
                    && removed.getOrCreateTag().getDouble("yield") == 40_000_000
                    && removed.getOrCreateTag().getString(ROD_MARKER).equals("removed"));
            check("fresh_input_consumed_once", loader.inventory().getStackInSlot(0).isEmpty());
            check("storage_compacts_without_losing_nbt", stored.is(ModItems.RBMK_FUEL_HEU233.get())
                    && stored.getOrCreateTag().getString(ROD_MARKER).equals("storage"));
            check("autoloader_and_storage_round_trip", roundTrips(loader) && roundTrips(storage));
            finish(checks.stream().allMatch(check -> check.pass));
            return true;
        }
        return false;
    }

    private BlockEntity place(Block block, BlockPos pos) {
        RBMKColumn column = (RBMKColumn) block;
        column.setPlacedBy(level, pos, column.defaultBlockState(), player, new ItemStack(column));
        return level.getBlockEntity(pos);
    }

    private static boolean roundTrips(TileEntityRBMKFuelInventory inventory) {
        CompoundTag tag = inventory.saveWithoutMetadata();
        TileEntityRBMKColumn restored = TileEntityRBMKColumn.create(inventory.getBlockPos(), inventory.getBlockState());
        restored.load(tag);
        return tag.equals(restored.saveWithoutMetadata());
    }
}
