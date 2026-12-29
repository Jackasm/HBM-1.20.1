package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;
import com.hbm.tileentity.storage.TileEntityBarrel;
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
 * Нефтяная вышка в мире (#246, P2): форма эталона, порты, разрушение, перенос NBT.
 *
 * <p>Стенд идёт через настоящий жизненный цикл: {@code setPlacedBy} от игрока,
 * проверку занятого места, все четыре FACING, трубу у порта до установки.
 * Дальше — добыча, отдача жидкости в реальный приёмник у порта, подписка на
 * энергосеть, save/reload, разрушение с содержимым слотов и повторная установка
 * из предмета с NBT.</p>
 *
 * <p>Форма эталона: 86 клеток — ядро, 9 полных слоёв 3×3 (81) и четыре угловые
 * опоры в слое ядра. Четыре боковые клетки слоя ядра свободны: это порты.</p>
 */
public class OilWellTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(8, 240, 8);
    private static final int RUN_TICKS = 120;

    /** Углы обзора → направления: 0 SOUTH, 90 WEST, 180 NORTH, 270 EAST. */
    private static final float[] YAWS = {0F, 90F, 180F, 270F};

    private FakePlayer player;
    private TileEntityMachineOilWell well;
    private int stage;
    private int runTicks;

    public OilWellTestRunner(ServerLevel level, String scenario) {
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
                if (well == null) {
                    finish(false);
                    return true;
                }
                stage = 2;
                return false;
            }
            case 2 -> {
                if (runTicks++ < RUN_TICKS) {
                    // The server already ticks this registered BlockEntity once per
                    // tick. Calling well.tick() here would double production and HE use.
                    return false;
                }
                workChecks();
                stage = 3;
                return false;
            }
            default -> {
                lifecycleStages();
                clear();
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
        }
    }

    // ---------- Форма, установка, порты ----------

    private void shapeStages() {
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "oil_well_test"));
        clear();

        check("filled_positions_85", filledPositions().size() == 85);
        check("check_requirement_free_space", block().checkRequirement(level, CORE, CORE, Direction.SOUTH));
        info("dimensions", block().getAllDimensions().length);

        int placed = 0;
        int portsFree = 0;
        int lostChain = 0;
        int wrongShape = 0;
        int total = 0;
        long dummiesBefore = com.hbm.blocks.MultiblockUtil.dummiesPlaced();

        for (float yaw : YAWS) {
            clear();
            if (!place(yaw, new ItemStack(block()))) continue;

            placed++;
            int blocks = countBlocks(CORE);
            total += blocks;
            info("yaw_" + (int) yaw + "_blocks", blocks);
            info("yaw_" + (int) yaw + "_filled", filledPositions().size());

            // Нижний слой — крест: углы заняты, боковые клетки свободны.
            int crossOk = 0;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (level.getBlockState(CORE.relative(dir)).isAir()) portsFree++;
                BlockPos corner = CORE.offset(dir.getStepX(), 0, dir.getStepZ())
                        .offset(dir.getClockWise().getStepX(), 0, dir.getClockWise().getStepZ());
                if (level.getBlockState(corner).is(wellBlock())) crossOk++;
            }
            if (crossOk != 4) wrongShape++;

            // Второй слой полон, башня 3×3 до y+9.
            if (!layerIsFull(CORE.above())) wrongShape++;

            for (BlockPos pos : filledPositions()) {
                if (!level.getBlockState(pos).is(wellBlock())) continue;
                if (!CORE.equals(block().findCore(level, pos))) lostChain++;
            }
        }

        check("every_facing_places", placed == YAWS.length);
        check("shape_86_cells", total == 86 * YAWS.length);
        check("bottom_layer_cross", wrongShape == 0);
        check("ports_free_all_facings", portsFree == 4 * YAWS.length);
        check("every_dummy_knows_core", lostChain == 0);
        // Счётчик заглушек — фундамент стенда #204: он обязан расти на каждой установке.
        check("dummies_counter_increments",
                com.hbm.blocks.MultiblockUtil.dummiesPlaced() - dummiesBefore == 85L * placed);

        // Труба, уже стоящая у порта, установке не мешает и остаётся.
        clear();
        BlockPos port = CORE.east();
        level.setBlock(port, ModBlocks.FLUID_DUCT.get().defaultBlockState(), 3);
        boolean placedWithPipe = place(0F, new ItemStack(block()));
        check("pipe_before_place_allowed",
                placedWithPipe && level.getBlockState(port).is(ModBlocks.FLUID_DUCT.get()));

        // Трубы на всех четырёх сторонах и всех четырёх FACING — порты не перекрыты.
        int pipesKept = 0;
        for (float yaw : YAWS) {
            clear();
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                level.setBlock(CORE.relative(dir), ModBlocks.FLUID_DUCT.get().defaultBlockState(), 3);
            }
            if (place(yaw, new ItemStack(block()))) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (level.getBlockState(CORE.relative(dir)).is(ModBlocks.FLUID_DUCT.get())) pipesKept++;
                }
            }
        }
        check("pipes_on_all_sides_all_facings", pipesKept == 4 * YAWS.length);

        // Занятое место — отказ: ядра нет, предмет вернулся в мир.
        clear();
        level.setBlock(CORE.above(2), Blocks.STONE.defaultBlockState(), 3);
        int itemsBefore = countItems();
        boolean placedOnStone = place(0F, new ItemStack(block()));
        check("occupied_footprint_rejected", !placedOnStone && level.getBlockState(CORE).isAir());
        check("rejected_place_returns_item", countItems() == itemsBefore + 1);

        // An ordinary tagged item must not erase the machine's tank types.
        // IPersistentNBT.restoreData is invoked for *any* item with a tag.
        clear();
        ItemStack tagged = new ItemStack(block());
        tagged.getOrCreateTag().putString("review_marker", "not_persistent");
        boolean taggedPlaced = place(0F, tagged);
        check("tag_without_persistent_keeps_fluids",
                taggedPlaced && level.getBlockEntity(CORE) instanceof TileEntityMachineOilWell taggedWell
                        && taggedWell.tanks[0].getTankType() == Fluids.OIL.get()
                        && taggedWell.tanks[1].getTankType() == Fluids.GAS.get());

        // Item NBT must not inflate tank capacities or the energy buffer.
        clear();
        CompoundTag forged = new CompoundTag();
        forged.putLong("power", Long.MAX_VALUE);
        forged.putString("t0_type", Fluids.OIL.get().getName());
        forged.putInt("t0_capacity", Integer.MAX_VALUE);
        forged.putInt("t0_fill", Integer.MAX_VALUE);
        ItemStack forgedStack = new ItemStack(block());
        forgedStack.getOrCreateTag().put("persistent", forged);
        boolean forgedPlaced = place(0F, forgedStack);
        check("persistent_item_power_bounded",
                forgedPlaced && level.getBlockEntity(CORE) instanceof TileEntityMachineOilWell forgedWell
                        && forgedWell.getPower() == forgedWell.getMaxPower());
        check("persistent_item_tank_capacity_bounded",
                forgedPlaced && level.getBlockEntity(CORE) instanceof TileEntityMachineOilWell forgedTankWell
                        && forgedTankWell.tanks[0].getMaxFill() == 64_000
                        && forgedTankWell.tanks[0].getFill() == 64_000
                        && forgedTankWell.tanks[1].getTankType() == Fluids.GAS.get());

        clear();
        if (placed > 0) metric("shape_total", total / placed);
    }

    // ---------- Работа в мире: добыча, жидкость, энергия ----------

    private void placeForWork() {
        clear();
        if (!place(0F, new ItemStack(block()))) {
            check("multiblock_placed", false);
            return;
        }
        BlockEntity be = level.getBlockEntity(CORE);
        if (!(be instanceof TileEntityMachineOilWell oilWell)) {
            check("core_is_oil_well", false);
            return;
        }
        well = oilWell;

        check("multiblock_placed", true);
        check("core_is_oil_well", true);
        check("tanks_are_oil_and_gas",
                well.tanks[0].getTankType() == Fluids.OIL.get()
                        && well.tanks[1].getTankType() == Fluids.GAS.get());

        level.setBlock(CORE.below(1), ModBlocks.ORE_OIL.get().defaultBlockState(), 3);

        // Приёмник жидкости прямо у порта: эталон отдаёт жидкость с грани ядра.
        BlockPos barrelPos = CORE.east();
        level.setBlock(barrelPos, ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(barrelPos) instanceof TileEntityBarrel barrel) {
            barrel.tank.setType(Fluids.OIL.get());
            barrel.tank.setFill(0);
        }

        // Энергосеть: кабели в порту и рядом, батарея с редстоуном — поставщик.
        level.setBlock(CORE.west(), ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        level.setBlock(CORE.west(2), ModBlocks.RED_CABLE.get().defaultBlockState(), 3);
        TestBatterySocket.source(level, CORE.west(3), net.minecraft.core.Direction.EAST, 200_000);
    }

    private void workChecks() {
        TileEntityBarrel barrel = level.getBlockEntity(CORE.east()) instanceof TileEntityBarrel b ? b : null;

        check("oil_collected", well.tanks[0].getFill() > 0 || (barrel != null && barrel.tank.getFill() > 0));
        check("gas_collected", well.tanks[1].getFill() > 0);
        check("power_within_cap", well.getPower() <= well.getMaxPower());
        check("fluid_port_delivers", barrel != null && barrel.tank.getFill() > 0);
        check("energy_port_accepts", well.getPower() > 0);

        info("oil", well.tanks[0].getFill());
        info("gas", well.tanks[1].getFill());
        info("power", well.getPower());
        info("barrel", barrel == null ? -1 : barrel.tank.getFill());
        info("indicator", well.indicator);

        metric("oil", well.tanks[0].getFill());
        metric("gas", well.tanks[1].getFill());
        metric("power", well.getPower());
        metric("barrel", barrel == null ? -1 : barrel.tank.getFill());
    }

    // ---------- Save/reload, разрушение, перенос NBT ----------

    private void lifecycleStages() {
        well.setPower(4_200);
        well.tanks[0].setFill(1_234);
        well.tanks[1].setFill(321);
        well.getItemHandler().insertItem(0, new ItemStack(ModItems.BATTERY_CREATIVE.get()), false);
        well.getItemHandler().insertItem(5, new ItemStack(ModItems.UPGRADE_SPEED_1.get()), false);
        discardItems();

        CompoundTag saved = well.saveWithoutMetadata();
        TileEntityMachineOilWell copy = new TileEntityMachineOilWell(CORE, level.getBlockState(CORE));
        copy.load(saved);
        check("save_reload_power", copy.getPower() == 4_200);
        check("save_reload_tanks", copy.tanks[0].getFill() == 1_234 && copy.tanks[1].getFill() == 321);
        check("save_reload_inventory", !copy.getItemHandler().getStackInSlot(5).isEmpty());

        // Разрушение: бьём заглушку, как игрок — предмет с NBT и содержимое слотов.
        BlockPos dummy = CORE.above(3).east();
        BlockState dummyState = level.getBlockState(dummy);
        info("break_block", dummyState.getBlock().getDescriptionId());
        info("break_core", block().findCore(level, dummy));
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE));
        check("dummy_break_harvest", player.gameMode.destroyBlock(dummy));

        List<ItemStack> drops = collectItems();
        check("dummy_break_removes_multiblock", countBlocks(CORE) == 0);
        check("drops_three_stacks", drops.size() == 3);
        check("drops_no_duplicate_machine_item", countItem(drops, block()) == 1);
        check("drops_include_upgrade", drops.stream().anyMatch(s -> s.is(ModItems.UPGRADE_SPEED_1.get())));

        ItemStack machineDrop = drops.stream().filter(s -> s.is(wellBlock().asItem())).findFirst().orElse(ItemStack.EMPTY);
        CompoundTag tag = machineDrop.getTag();
        CompoundTag persistent = tag == null ? null : tag.getCompound("persistent");
        check("item_carries_power", persistent != null && persistent.getLong("power") == 4_200);
        check("item_carries_tanks", persistent != null
                && persistent.getInt("t0_fill") == 1_234 && persistent.getInt("t1_fill") == 321);

        // Повторная установка из этого предмета возвращает питание и жидкости.
        clear();
        boolean replanted = !machineDrop.isEmpty() && place(0F, machineDrop);
        check("replant_from_nbt_item", replanted);
        if (replanted && level.getBlockEntity(CORE) instanceof TileEntityMachineOilWell restored) {
            check("replant_restores_power", restored.getPower() == 4_200);
            check("replant_restores_tanks",
                    restored.tanks[0].getFill() == 1_234 && restored.tanks[1].getFill() == 321);

            // Взрыв заполненных танков: танки обнуляются до blast — как в эталоне.
            restored.tanks[0].setFill(800);
            restored.tanks[1].setFill(200);
            block().wasExploded(level, CORE, probeExplosion());
            check("explosion_zeroes_tanks", restored.tanks[0].getFill() == 0 && restored.tanks[1].getFill() == 0);
        }

        // Проверяем также разрушение непосредственно ядра настоящим серверным путём.
        clear();
        boolean corePlaced = place(0F, new ItemStack(block()));
        check("core_break_setup", corePlaced);
        if (corePlaced) {
            discardItems();
            check("core_break_harvest", player.gameMode.destroyBlock(CORE));
            check("core_break_single_drop", countItem(collectItems(), block()) == 1);
            check("core_break_removes_multiblock", countBlocks(CORE) == 0);
        }

        metric("ticks", tickCount);
    }

    // ---------- Инструменты ----------

    private BlockDummyable block() {
        return (BlockDummyable) ModBlocks.MACHINE_OIL_WELL.get();
    }

    private Block wellBlock() {
        return ModBlocks.MACHINE_OIL_WELL.get();
    }

    private net.minecraft.world.level.Explosion probeExplosion() {
        return new net.minecraft.world.level.Explosion(level, null, level.damageSources().generic(),
                new net.minecraft.world.level.ExplosionDamageCalculator(),
                CORE.getX() + 0.5, CORE.getY() + 0.5, CORE.getZ() + 0.5, 1F, false,
                net.minecraft.world.level.Explosion.BlockInteraction.KEEP);
    }

    private boolean place(float yaw, ItemStack stack) {
        player.setYRot(yaw);
        player.setXRot(0F);

        BlockState state = block().defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.SOUTH);
        level.setBlock(CORE, state, 3);
        block().setPlacedBy(level, CORE, state, player, stack);

        return level.getBlockEntity(CORE) instanceof TileEntityMachineOilWell;
    }

    private java.util.Set<BlockPos> filledPositions() {
        return block().getFilledPositions(CORE, Direction.SOUTH);
    }

    private int countBlocks(BlockPos core) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 9; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (level.getBlockState(core.offset(dx, dy, dz)).is(wellBlock())) count++;
                }
            }
        }
        return count;
    }

    private boolean layerIsFull(BlockPos layer) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!level.getBlockState(layer.offset(dx, 0, dz)).is(wellBlock())) return false;
            }
        }
        return true;
    }

    private List<ItemStack> collectItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area().inflate(2))) {
            stacks.add(entity.getItem().copy());
            entity.discard();
        }
        return stacks;
    }

    private int countItems() {
        int count = 0;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area().inflate(2))) {
            count += entity.getItem().getCount();
        }
        return count;
    }

    private long countItem(List<ItemStack> stacks, Block block) {
        return stacks.stream().filter(s -> s.is(block.asItem())).count();
    }

    private AABB area() {
        return new AABB(CORE.getX() - 6, CORE.getY() - 2, CORE.getZ() - 6,
                CORE.getX() + 6, CORE.getY() + 12, CORE.getZ() + 6);
    }

    private void clear() {
        discardItems();
        // Сначала сносим блоки мультиблока без цепочки разборки: BE снимаем сами.
        for (int dy = 0; dy <= 10; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos pos = CORE.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(wellBlock())) {
                        level.removeBlockEntity(pos);
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        // Остальное вокруг: камень занятого места, труба, баррель, кабели, батарея, руда.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 10; dy++) {
                    BlockPos pos = CORE.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        discardItems();
    }

    private void discardItems() {
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area().inflate(4))) {
            entity.discard();
        }
    }
}
