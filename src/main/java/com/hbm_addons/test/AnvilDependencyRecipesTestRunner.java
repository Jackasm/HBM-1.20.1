package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.container.ContainerAnvil;
import com.hbm.inventory.recipes.AnvilRecipes;
import com.hbm.items.ModArmorItems;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityAnnihilator;
import com.hbm.tileentity.machine.TileEntityDeuteriumExtractor;
import com.hbm.tileentity.storage.TileEntityBat9000;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.util.FakePlayerFactory;

public final class AnvilDependencyRecipesTestRunner extends TestRunner {

    public AnvilDependencyRecipesTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var player = FakePlayerFactory.getMinecraft(level);
        var inventory = player.getInventory();
        try {
            var recipes = AnvilRecipes.getConstruction();
            for (var output : new ItemStack[]{
                    new ItemStack(ModArmorItems.WINGS_LIMP.get()),
                    new ItemStack(ModItems.DEMON_CORE_OPEN.get()),
                    new ItemStack(ModBlocks.MACHINE_DEUTERIUM_EXTRACTOR.get()),
                    new ItemStack(ModBlocks.MACHINE_DEUTERIUM_TOWER.get()),
                    new ItemStack(ModBlocks.MACHINE_BAT9000.get()),
                    new ItemStack(ModBlocks.MACHINE_ANNIHILATOR.get())
            }) {
                inventory.clearContent();
                for (int i = 0; i < recipes.size(); i++) {
                    var recipe = recipes.get(i);
                    if (!ItemStack.matches(recipe.getDisplay(), output)) continue;
                    for (int slot = 0; slot < recipe.input.size(); slot++) {
                        var input = recipe.input.get(slot);
                        var choices = input.extractForNEI();
                        if (!choices.isEmpty()) inventory.setItem(slot, choices.get(0).copyWithCount(input.getStackSize()));
                    }
                    new ContainerAnvil(1, inventory, recipe.tierLower).tryCraft(i, false);
                    break;
                }
                boolean result = output.is(ModBlocks.MACHINE_BAT9000.get().asItem())
                        ? inventory.contains(new ItemStack(ModItems.PLATE_WELDED_TECHNETIUM.get()))
                        && inventory.contains(new ItemStack(ModItems.PLATE_STEEL.get()))
                        : inventory.contains(output);
                check(output.getDescriptionId() + "_crafted", result);
            }

            var smithing = new ContainerAnvil(2, inventory, 4);
            smithing.getSlot(0).set(new ItemStack(ModItems.GEM_ALEXANDRITE.get()));
            smithing.getSlot(1).set(new ItemStack(ModItems.BOTTLE_NUKA.get()));
            var infusion = smithing.quickMoveStack(player, 2);
            check("infusion_smithing", infusion.is(ModItems.FLASK_INFUSION_SHIELD.get()));
            var props = HbmPlayerProps.getData(player);
            float max = props.getMaxShield();
            float shield = props.getShield();
            props.setMaxShield(98);
            props.setShield(20);
            var drink = new ItemStack(ModItems.FLASK_INFUSION_SHIELD.get());
            drink.getItem().finishUsingItem(drink, level, player);
            check("infusion_caps_and_refills_shield", props.getMaxShield() == 100 && props.getShield() == 25 && drink.isEmpty());
            props.setMaxShield(max);
            props.setShield(shield);

            var wingAnvil = new ContainerAnvil(3, inventory, 1916169);
            wingAnvil.getSlot(0).set(new ItemStack(ModArmorItems.WINGS_LIMP.get()));
            wingAnvil.getSlot(1).set(new ItemStack(ModItems.PARTICLE_TACHYON.get()));
            check("murky_wings_smithing", wingAnvil.quickMoveStack(player, 2).is(ModArmorItems.WINGS_MURK.get()));

            BlockPos origin = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 15);
            var core = new ItemStack(ModItems.DEMON_CORE_OPEN.get(), 2);
            var entity = new ItemEntity(level, origin.getX(), origin.getY(), origin.getZ(), core);
            entity.setOnGround(true);
            check("demon_core_closes_on_ground", core.getItem().onEntityItemUpdate(core, entity)
                    && entity.getItem().is(ModItems.DEMON_CORE_CLOSED.get()) && entity.getItem().getCount() == 2);

            var extractor = ModBlocks.MACHINE_DEUTERIUM_EXTRACTOR.get();
            level.setBlockAndUpdate(origin, extractor.defaultBlockState());
            checkExtractor(origin, 100, 1_000, 10_000, 2, 500);
            level.removeBlock(origin, false);

            var tower = (BlockDummyable) ModBlocks.MACHINE_DEUTERIUM_TOWER.get();
            check("tower_formed", place(tower, origin));
            checkExtractor(origin, 5_000, 50_000, 100_000, 100, 5_000);
            check("tower_eight_connections", tower.getPortConnections(origin, Direction.SOUTH).size() == 8);
            level.removeBlock(origin, false);

            var bat = (BlockDummyable) ModBlocks.MACHINE_BAT9000.get();
            check("bat9000_formed", place(bat, origin));
            check("bat9000_capacity_and_connections", level.getBlockEntity(origin) instanceof TileEntityBat9000 tank
                    && tank.tank.getMaxFill() == 2_048_000 && bat.getPortConnections(origin, Direction.SOUTH).size() == 8);
            level.removeBlock(origin, false);
            var annihilator = (BlockDummyable) ModBlocks.MACHINE_ANNIHILATOR.get();
            check("annihilator_formed", place(annihilator, origin));
            if (level.getBlockEntity(origin) instanceof TileEntityAnnihilator machine) {
                checkAnnihilator(machine);
            } else {
                check("annihilator_tile_created", false);
            }
            level.removeBlock(origin, false);
        } finally {
            inventory.clearContent();
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }

    private void checkAnnihilator(TileEntityAnnihilator machine) {
        boolean enabled = GeneralConfig.ENABLE_528;
        try {
            GeneralConfig.ENABLE_528 = true;
            var settings = new net.minecraft.nbt.CompoundTag();
            settings.putString("pool", java.util.UUID.randomUUID().toString().substring(0, 20));
            machine.receiveControl(settings);
            var inventory = machine.getInventory();
            var steel = ModItems.INGOT_STEEL.get();
            inventory.setStackInSlot(8, new ItemStack(steel));
            for (int i = 0; i < 4; i++) {
                inventory.setStackInSlot(0, new ItemStack(steel, 64));
                machine.tick();
            }
            check("annihilator_counts_destruction", inventory.getStackInSlot(0).isEmpty()
                    && machine.getMonitor().equals("256"));
            check("annihilator_awards_blueprint", "528.steel".equals(
                    inventory.getStackInSlot(2).getOrCreateTag().getString("pool")));
            inventory.setStackInSlot(9, new ItemStack(steel));
            machine.tick();
            check("annihilator_repeat_payout", "528.steel".equals(
                    inventory.getStackInSlot(10).getOrCreateTag().getString("pool")) && machine.getMonitor().equals("257"));
        } finally {
            GeneralConfig.ENABLE_528 = enabled;
        }
    }

    private boolean place(BlockDummyable block, BlockPos pos) {
        if (!block.placeMultiblock(level, pos, Direction.SOUTH)) return false;
        return level.setBlockAndUpdate(pos, block.getCoreState(Direction.SOUTH));
    }

    private void checkExtractor(BlockPos pos, int outputCapacity, int inputCapacity, long power, int output, long cost) {
        Block block = level.getBlockState(pos).getBlock();
        String id = block.getDescriptionId();
        if (!(level.getBlockEntity(pos) instanceof TileEntityDeuteriumExtractor extractor)) {
            check(id + "_tile_created", false);
            return;
        }
        var tanks = extractor.getAllTanks();
        check(id + "_capacity", tanks[0].getMaxFill() == inputCapacity
                && tanks[1].getMaxFill() == outputCapacity && extractor.getMaxPower() == power);
        tanks[0].setFill(inputCapacity);
        extractor.setPower(cost);
        extractor.tick();
        check(id + "_converts_for_original_cost", tanks[1].getFill() == output
                && tanks[0].getFill() == inputCapacity - output * 50 && extractor.getPower() == 0);
        tanks[1].setFill(outputCapacity);
        extractor.setPower(cost);
        int water = tanks[0].getFill();
        extractor.tick();
        check(id + "_full_output_keeps_input", tanks[0].getFill() == water && extractor.getPower() == cost);
    }
}
