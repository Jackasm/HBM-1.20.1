package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import com.hbm.tileentity.storage.TileEntityBarrel;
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
 * Качалка в мире (#246, P3): форма, порты, разрушение и перенос NBT.
 *
 * <p>Стенд идёт через настоящий жизненный цикл: {@code setPlacedBy} от игрока,
 * все четыре FACING, отказ при занятой клетке, снос, BE типа
 * {@code MACHINE_PUMPJACK}, порты-заглушки с прокси к ядру, реальные
 * HE-вход и OIL-выход через порты, save/reload и повторная установка из
 * предмета с NBT.</p>
 *
 * <p>Форма эталона: тело 3×4×7 (84 клетки с ядром) и балка на пять блоков —
 * всего 88 заглушек + ядро. Список клеток один и тот же для проверки места,
 * заливки и разборки.</p>
 */
public class PumpjackBlockTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 120;
    private static final float[] YAWS = {0F, 90F, 180F, 270F};

    private FakePlayer player;
    private TileEntityMachinePumpjack pumpjack;
    private int stage;
    private int runTicks;

    public PumpjackBlockTestRunner(ServerLevel level, String scenario) {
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
                if (pumpjack == null) {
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
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "pumpjack_test"));
        clear();

        check("manifest_88", block().getFilledPositions(CORE, Direction.SOUTH).size() == 88);

        int placed = 0;
        int wrongCount = 0;
        int lostChain = 0;
        int extras = 0;
        int portProxies = 0;
        int ports = 0;
        int beTypeWrong = 0;
        int highlightBoundsWrong = 0;

        for (float yaw : YAWS) {
            clear();
            if (!place(yaw, new ItemStack(block()))) continue;
            placed++;

            BlockState coreState = level.getBlockState(CORE);
            Direction dir = coreState.getValue(BlockDummyable.FACING);
            if (!(level.getBlockEntity(CORE) instanceof TileEntityMachinePumpjack core)) continue;
            if (core.getType() != ModTileEntity.MACHINE_PUMPJACK.get()) beTypeWrong++;

            int blocks = countBlocks(CORE);
            if (blocks != 89) wrongCount++;

            // Highlight bounds must enclose the *actual* shape in world coordinates,
            // not its mirror image. A mirrored getDimensions() used to pass shape tests.
            java.util.Set<BlockPos> shape = block().getFilledPositions(CORE, dir);
            int minX = CORE.getX(), minY = CORE.getY(), minZ = CORE.getZ();
            int maxX = CORE.getX(), maxY = CORE.getY(), maxZ = CORE.getZ();
            for (BlockPos position : shape) {
                minX = Math.min(minX, position.getX());
                minY = Math.min(minY, position.getY());
                minZ = Math.min(minZ, position.getZ());
                maxX = Math.max(maxX, position.getX());
                maxY = Math.max(maxY, position.getY());
                maxZ = Math.max(maxZ, position.getZ());
            }
            List<AABB> bounds = block().getHighlightBoxes(level, CORE, dir);
            if (bounds.size() != 1 || bounds.get(0).minX != minX
                    || bounds.get(0).minY != minY || bounds.get(0).minZ != minZ
                    || bounds.get(0).maxX != maxX + 1 || bounds.get(0).maxY != maxY + 1
                    || bounds.get(0).maxZ != maxZ + 1) {
                highlightBoundsWrong++;
            }

            for (BlockPos pos : shape) {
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

            for (int dx = -8; dx <= 8; dx++) {
                for (int dy = -1; dy <= 5; dy++) {
                    for (int dz = -9; dz <= 9; dz++) {
                        BlockState st = level.getBlockState(CORE.offset(dx, dy, dz));
                        if (st.is(block()) && st.getValue(BlockDummyable.DUMMY_STATE) == 1) extras++;
                    }
                }
            }
        }

        check("every_facing_places", placed == YAWS.length);
        check("shape_89_cells", wrongCount == 0);
        check("every_dummy_knows_core", lostChain == 0);
        check("core_be_type_is_pumpjack", beTypeWrong == 0);
        check("highlight_bounds_match_shape_all_facings", highlightBoundsWrong == 0);
        check("four_extras_all_facings", extras == 4 * YAWS.length);
        check("port_proxies_relay_to_core", portProxies == ports && ports == 4 * YAWS.length);

        // An occupied far-tail cell used to be outside the old safety manifest.
        // Exercise real placement for every FACING, not just a cell beside the core.
        int tailsInManifest = 0;
        int rejected = 0;
        int foreignBlocksPreserved = 0;
        int failedPlacementsLeaveNoDummies = 0;
        for (float yaw : YAWS) {
            clear();
            Direction facing = Direction.fromYRot(yaw);
            BlockPos tail = CORE.relative(facing, 6);
            if (block().getFilledPositions(CORE, facing).contains(tail)) tailsInManifest++;
            level.setBlock(tail, Blocks.STONE.defaultBlockState(), 3);
            boolean placedOnStone = place(yaw, new ItemStack(block()));
            if (!placedOnStone && level.getBlockState(CORE).isAir()) rejected++;
            if (level.getBlockState(tail).is(Blocks.STONE)) foreignBlocksPreserved++;
            if (countBlocks(CORE) == 0) failedPlacementsLeaveNoDummies++;
        }
        check("occupied_far_tail_in_manifest_all_facings", tailsInManifest == YAWS.length);
        check("occupied_rejected", rejected == YAWS.length);
        check("occupied_keeps_foreign_block", foreignBlocksPreserved == YAWS.length);
        check("occupied_leaves_no_dummies", failedPlacementsLeaveNoDummies == YAWS.length);

        // Removing the real core must clean all parts for all four orientations.
        int completeTeardowns = 0;
        for (float yaw : YAWS) {
            clear();
            if (place(yaw, new ItemStack(block()))) {
                level.destroyBlock(CORE, false);
                if (countBlocks(CORE) == 0) completeTeardowns++;
            }
        }
        check("teardown_removes_all", completeTeardowns == YAWS.length);

        clear();
        metric("dummies", 88);
    }

    // ---------- Работа через порты ----------

    private void placeForWork() {
        clear();
        if (!place(0F, new ItemStack(block()))) {
            check("multiblock_placed", false);
            return;
        }
        if (!(level.getBlockEntity(CORE) instanceof TileEntityMachinePumpjack core)) {
            check("core_is_pumpjack", false);
            return;
        }
        pumpjack = core;

        check("multiblock_placed", true);
        check("core_is_pumpjack", true);
        check("tanks_are_oil_and_gas",
                pumpjack.tanks[0].getTankType() == Fluids.OIL.get()
                        && pumpjack.tanks[1].getTankType() == Fluids.GAS.get());

        Direction dir = level.getBlockState(CORE).getValue(BlockDummyable.FACING);
        List<Library.PosDir> ports = block().getPortConnections(CORE, dir);

        // Нефть под ядром — качалка бурит вниз и качает.
        level.setBlock(CORE.below(1), ModBlocks.ORE_OIL.get().defaultBlockState(), 3);

        // Жидкость: приёмник у первого порта.
        Library.PosDir fluidPort = ports.get(0);
        level.setBlock(fluidPort.pos(), ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(fluidPort.pos()) instanceof TileEntityBarrel barrel) {
            barrel.tank.setType(Fluids.OIL.get());
            barrel.tank.setFill(0);
        }

        // Энергия: кабели от второго порта до батареи с редстоуном.
        Library.PosDir energyPort = ports.get(1);
        level.setBlock(energyPort.pos(), ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        BlockPos cable2 = energyPort.pos().relative(energyPort.dir());
        level.setBlock(cable2, ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        BlockPos batteryPos = cable2.relative(energyPort.dir());
        TestBatterySocket.source(level, batteryPos, energyPort.dir().getOpposite(), 400_000);
    }

    private void workChecks() {
        Direction dir = level.getBlockState(CORE).getValue(BlockDummyable.FACING);
        Library.PosDir fluidPort = block().getPortConnections(CORE, dir).get(0);
        TileEntityBarrel barrel = level.getBlockEntity(fluidPort.pos()) instanceof TileEntityBarrel b ? b : null;

        check("oil_collected", pumpjack.tanks[0].getFill() > 0
                || (barrel != null && barrel.tank.getFill() > 0));
        check("gas_collected", pumpjack.tanks[1].getFill() > 0);
        check("fluid_port_delivers", barrel != null && barrel.tank.getFill() > 0);
        check("energy_port_accepts", pumpjack.getPower() > 0);

        info("oil", pumpjack.tanks[0].getFill());
        info("gas", pumpjack.tanks[1].getFill());
        info("power", pumpjack.getPower());
        info("barrel", barrel == null ? -1 : barrel.tank.getFill());
        info("indicator", pumpjack.indicator);

        metric("oil", pumpjack.tanks[0].getFill());
        metric("gas", pumpjack.tanks[1].getFill());
        metric("barrel", barrel == null ? -1 : barrel.tank.getFill());
    }

    // ---------- Save/reload, дропы, перенос NBT ----------

    private void lifecycleStages() {
        pumpjack.setPower(4_200);
        pumpjack.tanks[0].setFill(1_500);
        pumpjack.tanks[1].setFill(250);
        pumpjack.getItemHandler().insertItem(0, new ItemStack(ModItems.BATTERY_CREATIVE.get()), false);
        pumpjack.getItemHandler().insertItem(5, new ItemStack(ModItems.UPGRADE_SPEED_1.get()), false);
        discardItems();

        CompoundTag saved = pumpjack.saveWithoutMetadata();
        TileEntityMachinePumpjack copy = new TileEntityMachinePumpjack(CORE, level.getBlockState(CORE));
        copy.load(saved);
        check("save_reload_power", copy.getPower() == 4_200);
        check("save_reload_tanks", copy.tanks[0].getFill() == 1_500 && copy.tanks[1].getFill() == 250);
        check("save_reload_inventory", !copy.getItemHandler().getStackInSlot(5).isEmpty());

        // Бьём заглушку: предмет с NBT и содержимое слотов.
        BlockPos dummy = CORE.offset(1, 2, 3);
        BlockState dummyState = level.getBlockState(dummy);
        block().playerWillDestroy(level, dummy, dummyState, player);
        level.removeBlock(dummy, false);

        List<ItemStack> drops = collectItems();
        check("dummy_break_removes_multiblock", countBlocks(CORE) == 0);
        check("drops_three_stacks", drops.size() == 3);
        check("drops_no_duplicate_machine_item", countItem(drops, block()) == 1);
        check("drops_include_upgrade",
                drops.stream().anyMatch(s -> s.is(ModItems.UPGRADE_SPEED_1.get())));

        ItemStack machineDrop = drops.stream()
                .filter(s -> s.is(block().asItem())).findFirst().orElse(ItemStack.EMPTY);
        CompoundTag tag = machineDrop.getTag();
        CompoundTag persistent = tag == null ? null : tag.getCompound("persistent");
        check("item_carries_power", persistent != null && persistent.getLong("power") == 4_200);
        check("item_carries_tanks", persistent != null
                && persistent.getInt("t0_fill") == 1_500 && persistent.getInt("t1_fill") == 250);

        clear();
        boolean replanted = !machineDrop.isEmpty() && place(0F, machineDrop);
        check("replant_from_nbt_item", replanted);
        if (replanted && level.getBlockEntity(CORE) instanceof TileEntityMachinePumpjack restored) {
            check("replant_restores_power", restored.getPower() == 4_200);
            check("replant_restores_tanks",
                    restored.tanks[0].getFill() == 1_500 && restored.tanks[1].getFill() == 250);
        }

        metric("ticks", tickCount);
    }

    // ---------- Инструменты ----------

    private BlockDummyable block() {
        return (BlockDummyable) ModBlocks.MACHINE_PUMPJACK.get();
    }

    private boolean place(float yaw, ItemStack stack) {
        player.setYRot(yaw);
        player.setXRot(0F);

        BlockState state = block().defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.SOUTH);
        level.setBlock(CORE, state, 3);
        block().setPlacedBy(level, CORE, state, player, stack);

        return level.getBlockEntity(CORE) instanceof TileEntityMachinePumpjack;
    }

    private int countBlocks(BlockPos core) {
        int count = 0;
        for (int dx = -9; dx <= 9; dx++) {
            for (int dy = -1; dy <= 5; dy++) {
                for (int dz = -9; dz <= 9; dz++) {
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

    private long countItem(List<ItemStack> stacks, Block block) {
        return stacks.stream().filter(s -> s.is(block.asItem())).count();
    }

    private AABB area() {
        return new AABB(CORE.getX() - 12, CORE.getY() - 3, CORE.getZ() - 13,
                CORE.getX() + 12, CORE.getY() + 7, CORE.getZ() + 13);
    }

    private void discardItems() {
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area().inflate(4))) {
            entity.discard();
        }
    }

    private void clear() {
        discardItems();
        for (int dx = -9; dx <= 9; dx++) {
            for (int dy = -1; dy <= 5; dy++) {
                for (int dz = -9; dz <= 9; dz++) {
                    BlockPos pos = CORE.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(block())) {
                        level.removeBlockEntity(pos);
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        for (int dx = -12; dx <= 12; dx++) {
            for (int dy = -3; dy <= 6; dy++) {
                for (int dz = -12; dz <= 12; dz++) {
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
