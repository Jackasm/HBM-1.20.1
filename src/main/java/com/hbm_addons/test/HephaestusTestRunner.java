package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineHephaestus;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.util.Library;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

/**
 * «Гефест» в мире (#246, P4): форма, восемь портов, нагрев и NBT.
 *
 * <p>Проверяет установку через {@code setPlacedBy} на четырёх FACING, восемь
 * extra-портов с прокси к ядру, отказ при занятой клетке, снос, нагрев нефти
 * в HOTOIL на настоящих тиках (лава под башней) и save/reload танков.</p>
 */
public class HephaestusTestRunner extends TestRunner {

    private static final BlockPos CORE = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 60;
    private static final float[] YAWS = {0F, 90F, 180F, 270F};

    private FakePlayer player;
    private TileEntityMachineHephaestus hephaestus;
    private int stage;
    private int runTicks;

    public HephaestusTestRunner(ServerLevel level, String scenario) {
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
                if (hephaestus == null) {
                    finish(false);
                    return true;
                }
                stage = 2;
                return false;
            }
            case 2 -> {
                if (runTicks++ < RUN_TICKS) return false;
                workChecks();
                clear();
                finish(checks.stream().allMatch(c -> c.pass));
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private void shapeStages() {
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "hephaestus_test"));
        clear();

        check("manifest_107", block().getFilledPositions(CORE, Direction.SOUTH).size() == 107);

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
            if (!(level.getBlockEntity(CORE) instanceof TileEntityMachineHephaestus core)) continue;
            if (core.getType() != ModTileEntity.MACHINE_HEPHAESTUS.get()) beTypeWrong++;

            if (countBlocks(CORE) != 108) wrongCount++;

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
                for (int dy = 0; dy <= 12; dy++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockState st = level.getBlockState(CORE.offset(dx, dy, dz));
                        if (st.is(block()) && st.getValue(BlockDummyable.DUMMY_STATE) == 1) extras++;
                    }
                }
            }
        }

        check("every_facing_places", placed == YAWS.length);
        check("shape_108_cells", wrongCount == 0);
        check("every_dummy_knows_core", lostChain == 0);
        check("core_be_type_is_hephaestus", beTypeWrong == 0);
        check("eight_extras_all_facings", extras == 8 * YAWS.length);
        check("port_proxies_relay_to_core", portProxies == ports && ports == 8 * YAWS.length);

        // Занятая клетка и снос.
        clear();
        BlockPos occupied = block().getFilledPositions(CORE, Direction.SOUTH).iterator().next();
        level.setBlock(occupied, Blocks.STONE.defaultBlockState(), 3);
        boolean placedOnStone = place(0F, new ItemStack(block()));
        check("occupied_rejected", !placedOnStone && level.getBlockState(CORE).isAir());
        check("occupied_keeps_foreign_block", level.getBlockState(occupied).is(Blocks.STONE));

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
        metric("dummies", 107);
    }

    private void placeForWork() {
        clear();
        if (!place(0F, new ItemStack(block()))) {
            check("multiblock_placed", false);
            return;
        }
        if (!(level.getBlockEntity(CORE) instanceof TileEntityMachineHephaestus core)) {
            check("core_is_hephaestus", false);
            return;
        }
        hephaestus = core;

        check("multiblock_placed", true);
        check("core_is_hephaestus", true);

        // Тепло: лава под башней в радиусе сканирования.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                level.setBlock(CORE.offset(dx, -2, dz), Blocks.LAVA.defaultBlockState(), 3);
            }
        }

        hephaestus.input.setType(Fluids.OIL.get());
        hephaestus.input.setFill(2_000);

        Direction dir = level.getBlockState(CORE).getValue(BlockDummyable.FACING);
        List<Library.PosDir> ports = block().getPortConnections(CORE, dir);
        Library.PosDir outPort = ports.get(0);
        level.setBlock(outPort.pos(), ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(outPort.pos()) instanceof TileEntityBarrel barrel) {
            barrel.tank.setType(Fluids.HOTOIL.get());
            barrel.tank.setFill(0);
        }
    }

    private void workChecks() {
        Direction dir = level.getBlockState(CORE).getValue(BlockDummyable.FACING);
        Library.PosDir outPort = block().getPortConnections(CORE, dir).get(0);
        TileEntityBarrel barrel = level.getBlockEntity(outPort.pos()) instanceof TileEntityBarrel b ? b : null;

        // Горячая нефть может быть и в баке, и уже в приёмнике у порта.
        check("hot_oil_produced", hephaestus.output.getFill() > 0
                || (barrel != null && barrel.tank.getFill() > 0));
        check("input_consumed", hephaestus.input.getFill() < 2_000);
        check("output_port_delivers", barrel != null && barrel.tank.getFill() > 0);

        // NBT: танки переживают save/load.
        CompoundTag saved = hephaestus.saveWithoutMetadata();
        TileEntityMachineHephaestus copy = new TileEntityMachineHephaestus(CORE, level.getBlockState(CORE));
        copy.load(saved);
        check("save_reload_tanks",
                copy.input.getFill() == hephaestus.input.getFill()
                        && copy.output.getFill() == hephaestus.output.getFill());

        info("input", hephaestus.input.getFill());
        info("output", hephaestus.output.getFill());
        info("barrel", barrel == null ? -1 : barrel.tank.getFill());
        info("heat", hephaestus.bufferedHeat);

        metric("input", hephaestus.input.getFill());
        metric("output", hephaestus.output.getFill());
    }

    private BlockDummyable block() {
        return (BlockDummyable) ModBlocks.MACHINE_HEPHAESTUS.get();
    }

    private boolean place(float yaw, ItemStack stack) {
        player.setYRot(yaw);
        player.setXRot(0F);

        BlockState state = block().defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.SOUTH);
        level.setBlock(CORE, state, 3);
        block().setPlacedBy(level, CORE, state, player, stack);

        return level.getBlockEntity(CORE) instanceof TileEntityMachineHephaestus;
    }

    private int countBlocks(BlockPos core) {
        int count = 0;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 13; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (level.getBlockState(core.offset(dx, dy, dz)).is(block())) count++;
                }
            }
        }
        return count;
    }

    private void clear() {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 13; dy++) {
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
            for (int dy = -14; dy <= 15; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockPos pos = CORE.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }
}
