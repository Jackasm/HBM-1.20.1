package com.hbm_addons.carry;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm_addons.test.TestRunner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Проверка серверных операций, без имитации сетевых пакетов и клиентского рендера. */
public final class CarryContainersTestRunner extends TestRunner {
    public CarryContainersTestRunner(ServerLevel level, String scenarioName) {
        super(level, scenarioName);
    }

    @Override public boolean tick(MinecraftServer server) {
        var player = FakePlayerFactory.getMinecraft(level);
        BlockPos source = new BlockPos(12000, 100, 12000);
        BlockPos destination = source.offset(2, 0, 0);
        player.setPos(source.getX() + .5, source.getY(), source.getZ() - 3);
        level.setBlock(source, Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(destination, Blocks.STONE.defaultBlockState(), 3);
        if (!(level.getBlockEntity(source) instanceof ChestBlockEntity chest)) {
            check("chest_created", false);
            finish(false);
            return true;
        }

        boolean weight = CarryContainers.fillFraction(chest, chest.saveWithFullMetadata()) == 0;
        for (int i = 0; i < chest.getContainerSize(); i++) chest.setItem(i, new ItemStack(Items.DIAMOND, 32));
        weight &= Math.abs(CarryContainers.fillFraction(chest, chest.saveWithFullMetadata()) - .5) < 1E-9;
        for (int i = 0; i < chest.getContainerSize(); i++) chest.setItem(i, new ItemStack(Items.DIAMOND, 64));
        weight &= Math.abs(CarryContainers.fillFraction(chest, chest.saveWithFullMetadata()) - 1) < 1E-9;
        chest.clearContent();
        chest.setItem(0, new ItemStack(Items.DIAMOND, 17));
        CarryContainers.pickUp(player, source);
        boolean picked = CarryContainers.carrying(player) && level.isEmptyBlock(source);
        check("chest_pickup", picked);
        boolean blocked = !CarryContainers.place(player, destination, Direction.UP)
                && CarryContainers.carrying(player) && level.getBlockState(destination).is(Blocks.STONE);
        check("occupied_destination", blocked);
        level.setBlock(destination, Blocks.AIR.defaultBlockState(), 3);
        boolean placed = CarryContainers.place(player, destination, Direction.UP);
        boolean items = placed && !CarryContainers.carrying(player)
                && level.getBlockEntity(destination) instanceof ChestBlockEntity moved
                && moved.getItem(0).is(Items.DIAMOND) && moved.getItem(0).getCount() == 17;
        check("chest_items_preserved", items);

        level.removeBlockEntity(destination);
        level.setBlock(destination, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(source, ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
        boolean liquid = false;
        boolean fluidWeight = false;
        if (level.getBlockEntity(source) instanceof TileEntityBarrel barrel && !CarryContainers.carrying(player)) {
            barrel.tank.setType(Fluids.WATER.get());
            barrel.tank.setFill(8000);
            fluidWeight = Math.abs(CarryContainers.fillFraction(barrel, barrel.saveWithFullMetadata())
                    - Math.min(1D, 8000D / barrel.tank.getMaxFill())) < 1E-9;
            CarryContainers.pickUp(player, source);
            liquid = CarryContainers.carrying(player) && level.isEmptyBlock(source)
                    && CarryContainers.place(player, destination, Direction.UP)
                    && level.getBlockEntity(destination) instanceof TileEntityBarrel moved
                    && moved.tank.getTankType() == Fluids.WATER.get() && moved.tank.getFill() == 8000;
        }
        check("barrel_fluid_preserved", liquid);
        check("inventory_fill_weight", weight);
        check("fluid_fill_weight", fluidWeight);

        level.removeBlockEntity(destination);
        level.setBlock(destination, Blocks.AIR.defaultBlockState(), 3);
        BlockPos second = source.east();
        var left = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH).setValue(ChestBlock.TYPE, ChestType.LEFT);
        var right = left.setValue(ChestBlock.TYPE, ChestType.RIGHT);
        level.setBlock(source, left, 3);
        level.setBlock(second, right, 3);
        boolean split = false;
        if (!CarryContainers.carrying(player)
                && level.getBlockEntity(source) instanceof ChestBlockEntity firstHalf
                && level.getBlockEntity(second) instanceof ChestBlockEntity secondHalf) {
            firstHalf.setItem(0, new ItemStack(Items.DIAMOND, 7));
            secondHalf.setItem(0, new ItemStack(Items.GOLD_INGOT, 11));
            CarryContainers.pickUp(player, source);
            split = CarryContainers.carrying(player) && level.isEmptyBlock(source)
                    && level.getBlockState(second).getValue(ChestBlock.TYPE) == ChestType.SINGLE
                    && secondHalf.getItem(0).is(Items.GOLD_INGOT) && secondHalf.getItem(0).getCount() == 11
                    && CarryContainers.place(player, destination, Direction.UP)
                    && level.getBlockEntity(destination) instanceof ChestBlockEntity movedHalf
                    && movedHalf.getItem(0).is(Items.DIAMOND) && movedHalf.getItem(0).getCount() == 7;
        }
        ItemStack armor = new ItemStack(Items.IRON_CHESTPLATE);
        boolean servos = CarryContainers.servoRelief(armor) == 0;
        com.hbm.handler.ArmorModHandler.applyMod(armor, new ItemStack(com.hbm.items.ModItems.SERVO_SET.get()));
        servos &= CarryContainers.servoRelief(armor) == .25;
        com.hbm.handler.ArmorModHandler.applyMod(armor, new ItemStack(com.hbm.items.ModItems.SERVO_SET_DESH.get()));
        servos &= CarryContainers.servoRelief(armor) == .5;
        check("servo_carry_relief", servos);
        boolean machineDenied = !CarryContainers.allowed(ModBlocks.MACHINE_FLUIDTANK.get().defaultBlockState());
        boolean ordinaryDenied = !CarryContainers.allowed(Blocks.STONE.defaultBlockState());
        check("double_chest_split", split);
        check("machine_denied", machineDenied);
        check("ordinary_block_denied", ordinaryDenied);
        finish(picked && blocked && items && liquid && weight && fluidWeight && split && servos && machineDenied && ordinaryDenied);
        return true;
    }
}
