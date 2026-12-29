package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.ReactorZirnox;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.tileentity.machine.TileEntityZirnox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class ZirnoxTestRunner extends TestRunner {
    private final BlockPos core = new BlockPos(8, 290, 8);
    private long started = -1;

    public ZirnoxTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override public boolean tick(MinecraftServer server) {
        if (started < 0) {
            clearArea(core.below(6), 8, 15, 8);
            ReactorZirnox block = (ReactorZirnox) ModBlocks.REACTOR_ZIRNOX.get();
            level.setBlock(core, block.getCoreState(Direction.NORTH), 3);
            check("form", block.placeMultiblock(level, core, Direction.NORTH));
            if (!(level.getBlockEntity(core) instanceof TileEntityZirnox reactor)) {
                check("core_entity", false);
                finish(false);
                return true;
            }
            check("core_entity", true);
            check("slot_count", reactor.getRods().getSlots() == TileEntityZirnox.INVENTORY_SIZE);
            check("steam_type", reactor.getTank(0).getTankType() == Fluids.SUPERHOTSTEAM.get());
            check("all_parts", block.getFilledPositions(core, Direction.NORTH).stream()
                    .allMatch(pos -> core.equals(block.findCore(level, pos))));
            check("side_port_count", block.getAllPorts(Direction.NORTH).length == 4);
            ItemStack fresh = new ItemStack(ModItems.ROD_ZIRNOX_NATURAL_URANIUM.get());
            reactor.getRods().setStackInSlot(0, fresh);
            for (int slot = 1; slot < 8; slot++) reactor.getRods().setStackInSlot(slot, new ItemStack(ModItems.ROD_ZIRNOX_NATURAL_URANIUM.get()));
            reactor.getTank(1).setFill(16000);
            reactor.getTank(2).setFill(8000);
            reactor.setEnabled(true);
            var handler = reactor.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            check("automation_slots", handler.getSlots() == 24);
            check("fresh_not_extractable", handler.extractItem(0, 1, true).isEmpty());
            started = level.getGameTime();
            return false;
        }
        if (level.getGameTime() - started < 600) return false;
        if (!(level.getBlockEntity(core) instanceof TileEntityZirnox reactor)) {
            check("core_survived", false);
            finish(false);
            return true;
        }
        check("core_survived", true);
        check("enabled", reactor.isEnabled());
        check("world_tick_progress", ItemZirnoxRod.getLifeTime(reactor.getRods().getStackInSlot(0)) > 0);
        check("steam_output", reactor.getTank(0).getFill() > 0);
        check("water_consumed", reactor.getTank(1).getFill() < 16000);
        var saved = reactor.saveWithoutMetadata();
        int life = ItemZirnoxRod.getLifeTime(reactor.getRods().getStackInSlot(0));
        int steam = reactor.getTank(0).getFill();
        reactor.load(saved);
        check("rod_nbt", ItemZirnoxRod.getLifeTime(reactor.getRods().getStackInSlot(0)) == life);
        check("tank_nbt", reactor.getTank(0).getFill() == steam);
        int gas = reactor.getTank(2).getFill();
        reactor.ventGas();
        check("vent", reactor.getTank(2).getFill() == Math.max(0, gas - 1000));

        var rodItems = new net.minecraft.world.item.Item[]{
                ModItems.ROD_ZIRNOX_NATURAL_URANIUM.get(), ModItems.ROD_ZIRNOX_URANIUM.get(),
                ModItems.ROD_ZIRNOX_TH232.get(), ModItems.ROD_ZIRNOX_THORIUM.get(),
                ModItems.ROD_ZIRNOX_MOX.get(), ModItems.ROD_ZIRNOX_PLUTONIUM.get(),
                ModItems.ROD_ZIRNOX_U233.get(), ModItems.ROD_ZIRNOX_U235.get(),
                ModItems.ROD_ZIRNOX_LES.get(), ModItems.ROD_ZIRNOX_LITHIUM.get(),
                ModItems.ROD_ZIRNOX_ZFB_MOX.get()
        };
        boolean variants = true;
        for (var item : rodItems) {
            ItemStack stack = new ItemStack(item);
            ItemZirnoxRod.setLifeTime(stack, 1_000_000);
            variants &= !ItemZirnoxRod.getCompletedStack(stack).isEmpty();
        }
        check("all_game_variants", variants);

        var hot = reactor.saveWithoutMetadata();
        hot.putInt("heat", TileEntityZirnox.MAX_HEAT + 1);
        reactor.load(hot);
        reactor.tick();
        check("meltdown_replaces", level.getBlockState(core).is(ModBlocks.ZIRNOX_DESTROYED.get()));
        check("meltdown_no_core", !(level.getBlockEntity(core) instanceof TileEntityZirnox));
        boolean noOrphans = !level.getBlockState(core).is(ModBlocks.REACTOR_ZIRNOX.get());
        for (BlockPos pos : ((ReactorZirnox) ModBlocks.REACTOR_ZIRNOX.get()).getFilledPositions(core, Direction.NORTH)) {
            noOrphans &= !level.getBlockState(pos).is(ModBlocks.REACTOR_ZIRNOX.get());
        }
        check("meltdown_no_orphans", noOrphans);
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}