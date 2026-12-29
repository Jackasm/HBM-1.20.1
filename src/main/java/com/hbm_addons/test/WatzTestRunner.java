package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.Watz;
import com.hbm.blocks.machine.WatzStructure;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.items.machine.SpentFuelVariants;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityWatz;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class WatzTestRunner extends TestRunner {
    public WatzTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        BlockPos bottom = new BlockPos(8, 290, 8);
        BlockPos top = bottom.above(3);
        clearArea(bottom, 4, 8, 4);
        Watz block = (Watz) ModBlocks.WATZ.get();
        var layout = WatzStructure.layout(bottom);
        check("layout_111", layout.size() == 111);
        level.setBlockAndUpdate(bottom, ModBlocks.STRUCT_WATZ_CORE.get().defaultBlockState());
        check("reject_incomplete", !block.form(level, bottom)
                && level.getBlockState(bottom).is(ModBlocks.STRUCT_WATZ_CORE.get()));
        for (BlockPos core : new BlockPos[]{bottom, top}) {
            for (var entry : WatzStructure.layout(core).entrySet()) {
                var part = switch (entry.getValue()) {
                    case CORE -> ModBlocks.STRUCT_WATZ_CORE.get();
                    case CHAMBER -> ModBlocks.WATZ_ELEMENT.get();
                    case COOLER -> ModBlocks.WATZ_COOLER.get();
                    case RIVETED_CASING -> ModBlocks.WATZ_END_BOLTED.get();
                };
                level.setBlock(entry.getKey(), part.defaultBlockState(), 3);
            }
            check("form_" + core.getY(), block.form(level, core));
        }
        if (!(level.getBlockEntity(bottom) instanceof TileEntityWatz low)
                || !(level.getBlockEntity(top) instanceof TileEntityWatz high)) {
            finish(false);
            return true;
        }
        check("all_dummies_resolve", block.getFilledPositions(bottom, Direction.NORTH).stream()
                .allMatch(pos -> bottom.equals(block.findCore(level, pos))));
        check("nine_proxies", block.getPortPositions(bottom, Direction.NORTH).stream()
                .filter(pos -> level.getBlockEntity(pos) instanceof TileEntityProxyCombo).count() == 9);
        var fuel = new ItemStack(ModItems.WATZ_PELLET_MEU.get(), 2);
        check("one_per_slot", high.getInventory().insertItem(0, fuel, false).getCount() == 1);
        ItemStack pellet = high.getInventory().getStackInSlot(0);
        ItemWatzPellet.setYield(pellet, ItemWatzPellet.MAX_YIELD / 2);
        high.getAllTanks()[0].setFill(12345);
        low.getAllTanks()[0].setFill(23456);
        high.tick();
        check("combined_capacity", high.getSharedCapacity() == 128000 && low.getSharedCapacity() == 128000);
        check("fluid_conserved", low.getAllTanks()[0].getFill() + high.getAllTanks()[0].getFill() == 35801);
        check("pellet_gravity", high.getInventory().getStackInSlot(0).isEmpty()
                && ItemWatzPellet.getYield(low.getInventory().getStackInSlot(0)) == ItemWatzPellet.MAX_YIELD / 2);
        check("pump_absent", !high.isOn() && !low.isOn());
        var port = level.getBlockEntity(bottom.offset(2, 0, 0));
        if (port instanceof TileEntityProxyCombo proxy) {
            check("fluid_face", proxy.canConnect(Fluids.COOLANT.get(), Direction.DOWN)
                    && !proxy.canConnect(Fluids.COOLANT.get(), Direction.UP));
            var handler = proxy.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            check("fresh_not_extracted", handler.extractItem(0, 1, true).isEmpty());
            low.getInventory().setStackInSlot(1, SpentFuelVariants.stack(SpentFuelVariants.Watz.MEU));
            check("spent_extractable", !handler.extractItem(1, 1, true).isEmpty());
        } else check("proxy_present", false);
        low.toggleLock();
        var saved = low.saveWithoutMetadata();
        low.load(saved);
        check("nbt_lock_and_yield", low.isLocked() && low.getLockedItem(0).is(ModItems.WATZ_PELLET_MEU.get())
                && ItemWatzPellet.getYield(low.getInventory().getStackInSlot(0)) == ItemWatzPellet.MAX_YIELD / 2);
        check("nbt_fluid", low.getAllTanks()[0].getFill() == 35801);
        check("locked_slot_rejects_other_pellet",
                !low.getInventory().isItemValid(0, new ItemStack(ModItems.WATZ_PELLET_HES.get())));
        check("locked_empty_slot_rejects_pellet",
                !low.getInventory().isItemValid(2, new ItemStack(ModItems.WATZ_PELLET_MEU.get())));
        low.toggleLock();
        check("unlocked_slot_accepts_pellet",
                low.getInventory().isItemValid(2, new ItemStack(ModItems.WATZ_PELLET_MEU.get())));

        ItemStack fresh = new ItemStack(ModItems.WATZ_PELLET_MEU.get());
        ItemStack partial = fresh.copy();
        ItemWatzPellet.setYield(partial, ItemWatzPellet.MAX_YIELD / 2);
        check("fresh_default_yield", ItemWatzPellet.getYield(fresh) == ItemWatzPellet.MAX_YIELD);
        check("different_yield_not_stackable", !ItemStack.isSameItemSameTags(fresh, partial));
        check("pellet_nbt_roundtrip", ItemWatzPellet.getYield(ItemStack.of(partial.save(new net.minecraft.nbt.CompoundTag())))
                == ItemWatzPellet.MAX_YIELD / 2);
        ItemWatzPellet.setYield(partial, -1);
        check("yield_clamped_low", ItemWatzPellet.getYield(partial) == 0);
        ItemWatzPellet.setYield(partial, Double.NaN);
        check("yield_rejects_nan", ItemWatzPellet.getYield(partial) == 0);
        ItemWatzPellet.setYield(partial, ItemWatzPellet.MAX_YIELD + 1);
        check("yield_clamped_high", ItemWatzPellet.getYield(partial) == ItemWatzPellet.MAX_YIELD);

        ItemStack spent = ((ItemWatzPellet) fresh.getItem()).getSpentStack();
        check("spent_variant_preserved", ItemStack.isSameItemSameTags(spent,
                SpentFuelVariants.stack(SpentFuelVariants.Watz.MEU)));
        check("spent_variants_distinct", !ItemStack.isSameItemSameTags(spent,
                SpentFuelVariants.stack(SpentFuelVariants.Watz.HES)));
        var overflowState = low.saveWithoutMetadata();
        overflowState.putLong("mudOverflow", 321);
        low.load(overflowState);
        check("overflow_nbt_roundtrip", low.saveWithoutMetadata().getLong("mudOverflow") == 321);
        overflowState.putLong("mudOverflow", -1);
        low.load(overflowState);
        check("overflow_nbt_clamped", low.saveWithoutMetadata().getLong("mudOverflow") == 0);
        overflowState.putInt("overflowTicks", 73);
        low.load(overflowState);
        check("overflow_timer_nbt_roundtrip", low.saveWithoutMetadata().getInt("overflowTicks") == 73);
        overflowState.putInt("overflowTicks", -1);
        low.load(overflowState);
        check("overflow_timer_clamped_low", low.saveWithoutMetadata().getInt("overflowTicks") == 0);
        overflowState.putInt("overflowTicks", Integer.MAX_VALUE);
        low.load(overflowState);
        check("overflow_timer_clamped_high", low.saveWithoutMetadata().getInt("overflowTicks") == 200);
        overflowState.remove("overflowTicks");
        low.load(overflowState);
        check("overflow_timer_legacy_nbt", low.saveWithoutMetadata().getInt("overflowTicks") == 0);


        level.setBlockAndUpdate(bottom, Blocks.AIR.defaultBlockState());
        check("remove_section_only", block.getFilledPositions(bottom, Direction.NORTH).stream()
                .noneMatch(pos -> level.getBlockState(pos).is(block))
                && level.getBlockEntity(top) instanceof TileEntityWatz);
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
