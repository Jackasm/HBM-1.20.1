package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineFluidTank;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.RefineryRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.tileentity.storage.TileEntityMachineFluidTank;
import com.hbm.util.Library;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Нефтепереработка в мире (#246, P4): форма, восемь портов, разрушение и NBT.
 *
 * <p>Стенд идёт через настоящий жизненный цикл: {@code setPlacedBy} на всех
 * четырёх FACING, восемь extra-портов с прокси к ядру, отказ при занятой
 * клетке, снос, реальные HE и жидкость через порт, save/reload, дропы с
 * содержимым и повторная установка из предмета с NBT.</p>
 */
public class RefineryWorldTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 80;
    private static final float[] YAWS = {0F, 90F, 180F, 270F};

    private FakePlayer player;
    private TileEntityMachineRefinery refinery;
    private BlockPos heavyTankPos;
    private int stage;
    private int runTicks;

    public RefineryWorldTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;

        switch (stage) {
            case 0 -> {
                shapeStages();
                stage = 1;
                return false;
            }
            case 1 -> {
                placeForWork();
                if (refinery == null) {
                    finish(false);
                    return true;
                }
                stage = 2;
                return false;
            }
            case 2 -> {
                if (runTicks++ < RUN_TICKS) return false;
                workChecks();
                lifecycleStages();
                clear();
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    // ---------- Форма, установка, порты ----------

    private void shapeStages() {
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "refinery_test"));
        clear();

        check("manifest_80", block().getFilledPositions(CORE, Direction.SOUTH).size() == 80);

        int placed = 0;
        int wrongCount = 0;
        int lostChain = 0;
        int extras = 0;
        int ports = 0;
        int portProxies = 0;
        int beTypeWrong = 0;

        for (float yaw : YAWS) {
            clear();
            if (!place(yaw, new ItemStack(block()))) continue;
            placed++;

            BlockState coreState = level.getBlockState(CORE);
            Direction dir = coreState.getValue(BlockDummyable.FACING);
            if (!(level.getBlockEntity(CORE) instanceof TileEntityMachineRefinery core)) continue;
            if (core.getType() != ModTileEntity.MACHINE_REFINERY.get()) beTypeWrong++;

            if (countBlocks(CORE) != 81) wrongCount++;

            for (BlockPos pos : block().getFilledPositions(CORE, dir)) {
                if (!CORE.equals(block().findCore(level, pos))) lostChain++;
            }

            for (Library.PosDir port : block().getPortConnections(CORE, dir)) {
                ports++;
                BlockEntity proxy = level.getBlockEntity(port.pos().relative(port.dir().getOpposite()));
                if (proxy instanceof TileEntityProxyCombo combo
                        && combo.getTE() == core
                        && ModTileEntity.PROXY_COMBO.get().isValid(combo.getBlockState())) {
                    portProxies++;
                }
            }

            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = 0; dy <= 9; dy++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockState st = level.getBlockState(CORE.offset(dx, dy, dz));
                        if (st.is(block()) && st.getValue(BlockDummyable.DUMMY_STATE) == 1) extras++;
                    }
                }
            }
        }

        check("every_facing_places", placed == YAWS.length);
        check("shape_81_cells", wrongCount == 0);
        check("every_dummy_knows_core", lostChain == 0);
        check("core_be_type_is_refinery", beTypeWrong == 0);
        // Восемь граней эталона стоят на четырёх угловых клетках: угол —
        // одна extra-заглушка на две грани.
        check("four_extras_all_facings", extras == 4 * YAWS.length);
        check("port_proxies_relay_to_core", portProxies == ports && ports == 8 * YAWS.length);

        // Занятая клетка: отказ, чужой блок цел, машины нет.
        clear();
        BlockPos occupied = block().getFilledPositions(CORE, Direction.SOUTH).iterator().next();
        level.setBlock(occupied, Blocks.STONE.defaultBlockState(), 3);
        boolean placedOnStone = place(0F, new ItemStack(block()));
        check("occupied_rejected", !placedOnStone && level.getBlockState(CORE).isAir());
        check("occupied_keeps_foreign_block", level.getBlockState(occupied).is(Blocks.STONE));
        check("occupied_leaves_no_dummies", countBlocks(CORE) == 0);

        // Снос на всех FACING.
        int teardowns = 0;
        for (float yaw : YAWS) {
            clear();
            if (place(yaw, new ItemStack(block()))) {
                level.destroyBlock(CORE, false);
                if (countBlocks(CORE) == 0) teardowns++;
            }
        }
        check("teardown_removes_all", teardowns == YAWS.length);

        clear();
        metric("dummies", 80);
        var tankBlock = (MachineFluidTank) ModBlocks.MACHINE_FLUIDTANK.get();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var hull = tankBlock.getFilledPositions(CORE, facing);
            var tankPorts = tankBlock.getPortConnections(CORE, facing);
            check("tank_ports_outside_hull_" + facing.getName(), tankPorts.size() == 8
                    && tankPorts.stream().allMatch(port -> !hull.contains(port.pos())
                    && hull.contains(port.pos().relative(port.dir().getOpposite()))));
        }
    }

    // ---------- Работа через порты ----------

    private void placeForWork() {
        clear();
        if (!place(0F, new ItemStack(block()))) {
            check("multiblock_placed", false);
            return;
        }
        if (!(level.getBlockEntity(CORE) instanceof TileEntityMachineRefinery core)) {
            check("core_is_refinery", false);
            return;
        }
        refinery = core;

        check("multiblock_placed", true);
        check("core_is_refinery", true);

        Direction dir = level.getBlockState(CORE).getValue(BlockDummyable.FACING);
        List<Library.PosDir> ports = block().getPortConnections(CORE, dir);

        // Вход: HOTOIL прямо в бак — сеть входа проверяется на выходных портах.
        refinery.tanks[0].setType(Fluids.HOTOIL.get());
        refinery.tanks[0].setFill(800);

        // Энергия: кабель и батарея у одного порта.
        Library.PosDir energyPort = ports.get(0);
        level.setBlock(energyPort.pos(), ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        BlockPos cable2 = energyPort.pos().relative(energyPort.dir());
        level.setBlock(cable2, ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        BlockPos batteryPos = cable2.relative(energyPort.dir());
        TestBatterySocket.source(level, batteryPos, energyPort.dir().getOpposite(), 200_000);

        // Каждая фракция выходит через свою типизированную линию из двух труб.
        var outputs = RefineryRecipes.getRefinery(Fluids.HOTOIL.get()).outputs();
        for (int i = 0; i < outputs.length; i++) {
            var port = ports.get(i + 1);
            for (int step = 0; step < 2; step++) {
                BlockPos pipePos = port.pos().relative(port.dir(), step);
                level.setBlockAndUpdate(pipePos, ModBlocks.FLUID_DUCT.get().defaultBlockState());
                if (level.getBlockEntity(pipePos) instanceof TileEntityPipeBaseNT pipe) {
                    pipe.setFluidType(outputs[i].type);
                }
            }
            BlockPos barrelPos = port.pos().relative(port.dir(), 2);
            if (i == 0) {
                placeHeavyOilTank(barrelPos, port.dir());
            } else {
                level.setBlockAndUpdate(barrelPos, ModBlocks.BARREL_STEEL.get().defaultBlockState());
                if (level.getBlockEntity(barrelPos) instanceof TileEntityBarrel barrel) {
                    barrel.tank.setType(outputs[i].type);
                }
            }
        }
    }

    private void placeHeavyOilTank(BlockPos port, Direction direction) {
        var tankBlock = (MachineFluidTank) ModBlocks.MACHINE_FLUIDTANK.get();
        Direction facing = direction.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
        heavyTankPos = port.relative(direction, 2).relative(direction.getClockWise());
        BlockPos clickedPos = heavyTankPos.relative(facing, tankBlock.getZOffset());
        player.setYRot(facing.toYRot());
        BlockState state = tankBlock.defaultBlockState().setValue(BlockDummyable.FACING, facing);
        level.setBlock(clickedPos, state, 3);
        tankBlock.setPlacedBy(level, clickedPos, state, player, new ItemStack(tankBlock));
        if (level.getBlockEntity(heavyTankPos) instanceof TileEntityMachineFluidTank tank) {
            tank.tank.setType(Fluids.HEAVYOIL.get());
            check("heavy_oil_tank_placed", true);
            check("new_tank_end_port_has_proxy", level.getBlockEntity(port) instanceof TileEntityProxyCombo);
            // У поставленной до исправления ёмкости в этой клетке обычная заглушка.
            level.setBlock(port, level.getBlockState(port).setValue(BlockDummyable.DUMMY_STATE, 0), 3);
        } else {
            check("heavy_oil_tank_placed", false);
        }
    }

    private void workChecks() {
        Direction dir = level.getBlockState(CORE).getValue(BlockDummyable.FACING);
        var ports = block().getPortConnections(CORE, dir);
        var outputs = RefineryRecipes.getRefinery(Fluids.HOTOIL.get()).outputs();

        check("power_from_network", refinery.getPower() > 0);
        check("all_hot_oil_processed", refinery.tanks[0].getFill() == 0);
        for (int i = 0; i < outputs.length; i++) {
            var port = ports.get(i + 1);
            BlockPos barrelPos = port.pos().relative(port.dir(), 2);
            int received = level.getBlockEntity(barrelPos) instanceof TileEntityBarrel barrel
                    ? barrel.tank.getFill() : -1;
            if (i == 0 && level.getBlockEntity(heavyTankPos) instanceof TileEntityMachineFluidTank tank) {
                received = tank.tank.getFill();
            }
            metric("pipe_output_" + i, received);
            check("pipe_output_" + i, received == 8 * outputs[i].fill
                    && refinery.tanks[i + 1].getFill() == 0);
        }
    }

    // ---------- Save/reload, дропы, перенос NBT ----------

    private void lifecycleStages() {
        refinery.setPower(500);
        refinery.tanks[0].setFill(700);
        refinery.tanks[1].setFill(100);
        refinery.tanks[2].setFill(80);
        refinery.tanks[3].setFill(60);
        refinery.tanks[4].setFill(40);
        refinery.getItemHandler().insertItem(0, new ItemStack(ModItems.BATTERY_CREATIVE.get()), false);
        // Выходной слот заполняется машиной, ручная вставка в него запрещена.
        refinery.getItemHandler().setStackInSlot(11, new ItemStack(ModItems.SULFUR.get(), 3));
        discardItems();

        CompoundTag saved = refinery.saveWithoutMetadata();
        TileEntityMachineRefinery copy = new TileEntityMachineRefinery(CORE, level.getBlockState(CORE));
        copy.load(saved);
        check("save_reload_power", copy.getPower() == 500);
        check("save_reload_tanks", copy.tanks[0].getFill() == 700 && copy.tanks[4].getFill() == 40);
        check("save_reload_inventory", !copy.getItemHandler().getStackInSlot(11).isEmpty());

        // Item NBT can be modified independently of a chunk save. Do not let
        // a forged type convert a refinery output into an unrelated fluid,
        // and never accept user-provided tank capacities or excessive power.
        CompoundTag forged = new CompoundTag();
        CompoundTag forgedData = new CompoundTag();
        forgedData.putLong("power", Long.MAX_VALUE);
        forgedData.putString("t0_type", Fluids.HOTOIL.get().getName());
        forgedData.putInt("t0_capacity", Integer.MAX_VALUE);
        forgedData.putInt("t0_fill", Integer.MAX_VALUE);
        forgedData.putString("t1_type", Fluids.OIL.get().getName());
        forgedData.putInt("t1_capacity", Integer.MAX_VALUE);
        forgedData.putInt("t1_fill", 10_000);
        forgedData.putString("t2_type", Fluids.NAPHTHA.get().getName());
        forgedData.putInt("t2_capacity", Integer.MAX_VALUE);
        forgedData.putInt("t2_fill", Integer.MAX_VALUE);
        forged.put("persistent", forgedData);

        TileEntityMachineRefinery guarded = new TileEntityMachineRefinery(CORE, level.getBlockState(CORE));
        guarded.readNBT(forged);
        check("persistent_power_bounded", guarded.getPower() == TileEntityMachineRefinery.MAX_POWER);
        check("persistent_capacity_bounded", guarded.tanks[0].getMaxFill() == 64_000
                && guarded.tanks[0].getFill() == 64_000
                && guarded.tanks[1].getMaxFill() == 24_000
                && guarded.tanks[2].getMaxFill() == 24_000
                && guarded.tanks[2].getFill() == 24_000);
        check("persistent_wrong_product_rejected",
                guarded.tanks[1].getTankType() == Fluids.HEAVYOIL.get()
                        && guarded.tanks[1].getFill() == 0);

        // The check must not reject legitimate alternative refinery recipes.
        TileEntityMachineRefinery alternate = new TileEntityMachineRefinery(CORE, level.getBlockState(CORE));
        alternate.tanks[0].setType(Fluids.HOTCRACKOIL.get());
        alternate.tanks[0].setFill(500);
        alternate.tanks[1].setType(Fluids.NAPHTHA_CRACK.get());
        alternate.tanks[1].setFill(100);
        CompoundTag alternateItem = new CompoundTag();
        alternate.writeNBT(alternateItem);
        TileEntityMachineRefinery alternateRestored = new TileEntityMachineRefinery(CORE, level.getBlockState(CORE));
        alternateRestored.readNBT(alternateItem);
        check("persistent_alternative_recipe_preserved",
                alternateRestored.tanks[0].getTankType() == Fluids.HOTCRACKOIL.get()
                        && alternateRestored.tanks[0].getFill() == 500
                        && alternateRestored.tanks[1].getTankType() == Fluids.NAPHTHA_CRACK.get()
                        && alternateRestored.tanks[1].getFill() == 100);

        BlockPos dummy = CORE.above(2).east();
        BlockState dummyState = level.getBlockState(dummy);
        block().playerWillDestroy(level, dummy, dummyState, player);
        level.removeBlock(dummy, false);

        List<ItemStack> drops = collectItems();
        check("dummy_break_removes_multiblock", countBlocks(CORE) == 0);
        check("drops_machine_and_inventory", drops.size() == 3);
        check("drops_no_duplicate_machine_item", drops.stream().filter(s -> s.is(block().asItem())).count() == 1);

        ItemStack machineDrop = drops.stream()
                .filter(s -> s.is(block().asItem())).findFirst().orElse(ItemStack.EMPTY);
        CompoundTag tag = machineDrop.getTag();
        CompoundTag persistent = tag == null ? null : tag.getCompound("persistent");
        check("item_carries_power", persistent != null && persistent.getLong("power") == 500);
        check("item_carries_five_tanks", persistent != null
                && persistent.getInt("t0_fill") == 700 && persistent.getInt("t4_fill") == 40);

        clear();
        boolean replanted = !machineDrop.isEmpty() && place(0F, machineDrop);
        check("replant_from_nbt_item", replanted);
        if (replanted && level.getBlockEntity(CORE) instanceof TileEntityMachineRefinery restored) {
            check("replant_restores_power", restored.getPower() == 500);
            check("replant_restores_tanks",
                    restored.tanks[0].getFill() == 700 && restored.tanks[4].getFill() == 40);
        }

        metric("ticks", tickCount);
    }

    // ---------- Инструменты ----------

    private BlockDummyable block() {
        return (BlockDummyable) ModBlocks.MACHINE_REFINERY.get();
    }

    private boolean place(float yaw, ItemStack stack) {
        player.setYRot(yaw);
        player.setXRot(0F);

        BlockState state = block().defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.SOUTH);
        BlockPos clickedPos = CORE.relative(Direction.fromYRot(yaw), block().getZOffset());
        level.setBlock(clickedPos, state, 3);
        block().setPlacedBy(level, clickedPos, state, player, stack);

        return level.getBlockEntity(CORE) instanceof TileEntityMachineRefinery;
    }

    private int countBlocks(BlockPos core) {
        int count = 0;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 10; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (level.getBlockState(core.offset(dx, dy, dz)).is(block())) count++;
                }
            }
        }
        return count;
    }

    private List<ItemStack> collectItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area().inflate(2))) {
            stacks.add(entity.getItem().copy());
            entity.discard();
        }
        return stacks;
    }

    private AABB area() {
        return new AABB(CORE.getX() - 8, CORE.getY() - 3, CORE.getZ() - 8,
                CORE.getX() + 8, CORE.getY() + 12, CORE.getZ() + 8);
    }

    private void discardItems() {
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area().inflate(4))) {
            entity.discard();
        }
    }

    private void clear() {
        discardItems();
        if (heavyTankPos != null && level.getBlockState(heavyTankPos).is(ModBlocks.MACHINE_FLUIDTANK.get())) {
            level.removeBlock(heavyTankPos, false);
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 10; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos pos = CORE.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(block())) {
                        level.removeBlockEntity(pos);
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -4; dy <= 13; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockPos pos = CORE.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        discardItems();
    }
}
