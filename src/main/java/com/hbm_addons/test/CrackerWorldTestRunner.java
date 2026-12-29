package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticCracker;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.util.Library;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Крекер в мире (#246, P5): форма, восемь портов, работа и NBT.
 *
 * <p>{@code setPlacedBy} на четырёх FACING (у крекера ненулевой {@code getZOffset()},
 * поэтому ядро считается от места установки), восемь extra-портов с прокси к
 * ядру, отказ при занятой клетке, снос, крекинг на настоящих тиках и отдача
 * CRACKOIL в приёмник у порта; save/reload танков.</p>
 */
public class CrackerWorldTestRunner extends TestRunner {

    /** Место установки (клик игрока); ядро считается от него по FACING. */
    private static final BlockPos CLICKED = new BlockPos(8, 250, 8);
    private static final int RUN_TICKS = 40;
    private static final float[] YAWS = {0F, 90F, 180F, 270F};

    // Независимый эталон обводки SOUTH: min включительно, max исключительно.
    private static final int[][] SOUTH_OUTLINE = {
            {-3, 0, -2, 4, 1, 4},
            {1, 1, -2, 4, 9, 1},
            {-3, 1, -2, 1, 14, 2},
            {-2, 1, -1, 0, 15, 1},
            {-3, 1, 1, 3, 5, 4},
    };

    private FakePlayer player;
    private BlockPos core;
    private TileEntityMachineCatalyticCracker cracker;
    private int stage;
    private int runTicks;

    public CrackerWorldTestRunner(ServerLevel level, String scenario) {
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
                if (cracker == null) {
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
        player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "cracker_test"));
        clear();

        int placed = 0;
        int lostChain = 0;
        int extras = 0;
        int ports = 0;
        int portProxies = 0;
        int beTypeWrong = 0;

        for (float yaw : YAWS) {
            clear();
            if (!place(yaw, new ItemStack(block()))) continue;
            placed++;

            Direction dir = level.getBlockState(core).getValue(BlockDummyable.FACING);
            if (!(level.getBlockEntity(core) instanceof TileEntityMachineCatalyticCracker be)) continue;
            if (be.getType() != ModTileEntity.MACHINE_CATALYTIC_CRACKER.get()) beTypeWrong++;

            Set<BlockPos> filled = block().getFilledPositions(core, dir);
            Set<BlockPos> expected = expectedOutline(core, dir);
            check("outline_filled_" + dir.getName(), filled.equals(expected) && filled.size() == 381);
            check("highlight_matches_filled_" + dir.getName(), highlightedCells(core, dir).equals(filled));
            check("ports_on_outer_faces_" + dir.getName(),
                    block().getPortConnections(core, dir).stream().allMatch(port -> {
                        BlockPos proxy = port.pos().relative(port.dir().getOpposite());
                        return filled.contains(proxy) && !filled.contains(port.pos())
                                && !port.pos().equals(core);
                    }));

            for (BlockPos pos : filled) {
                if (!core.equals(block().findCore(level, pos))) lostChain++;
            }

            for (Library.PosDir port : block().getPortConnections(core, dir)) {
                ports++;
                BlockEntity proxy = level.getBlockEntity(port.pos().relative(port.dir().getOpposite()));
                if (proxy instanceof TileEntityProxyCombo combo
                        && combo.getTE() == be
                        && ModTileEntity.PROXY_COMBO.get().isValid(combo.getBlockState())) {
                    portProxies++;
                }
            }

            for (int dx = -10; dx <= 10; dx++) {
                for (int dy = -4; dy <= 16; dy++) {
                    for (int dz = -10; dz <= 10; dz++) {
                        BlockState st = level.getBlockState(core.offset(dx, dy, dz));
                        if (st.is(block()) && st.getValue(BlockDummyable.DUMMY_STATE) == 1) extras++;
                    }
                }
            }
        }

        check("every_facing_places", placed == YAWS.length);
        check("every_dummy_knows_core", lostChain == 0);
        check("core_be_type_is_cracker", beTypeWrong == 0);
        check("eight_extras_all_facings", extras == 8 * YAWS.length);
        check("port_proxies_relay_to_core", portProxies == ports && ports == 8 * YAWS.length);

        // Занятая клетка и снос.
        clear();
        Direction dir = Direction.SOUTH;
        BlockPos testCore = CLICKED.relative(dir, -block().getZOffset());
        BlockPos occupied = block().getFilledPositions(testCore, dir).iterator().next();
        level.setBlock(occupied, Blocks.STONE.defaultBlockState(), 3);
        boolean placedOnStone = place(0F, new ItemStack(block()));
        check("occupied_rejected", !placedOnStone && level.getBlockState(testCore).isAir());
        check("occupied_keeps_foreign_block", level.getBlockState(occupied).is(Blocks.STONE));

        int teardowns = 0;
        for (float yaw : YAWS) {
            clear();
            if (place(yaw, new ItemStack(block()))) {
                level.destroyBlock(core, false);
                if (countBlocks(core) == 0) teardowns++;
            }
        }
        check("teardown_removes_all", teardowns == YAWS.length);

        clear();
        metric("dummies", block().getFilledPositions(
                CLICKED.relative(Direction.SOUTH, -block().getZOffset()), Direction.SOUTH).size());
    }

    private void placeForWork() {
        clear();
        if (!place(0F, new ItemStack(block()))) {
            check("multiblock_placed", false);
            return;
        }
        if (!(level.getBlockEntity(core) instanceof TileEntityMachineCatalyticCracker be)) {
            check("core_is_cracker", false);
            return;
        }
        cracker = be;

        check("multiblock_placed", true);
        check("core_is_cracker", true);

        Direction facing = level.getBlockState(core).getValue(BlockDummyable.FACING);
        Library.PosDir port = block().getPortConnections(core, facing).get(0);
        BlockPos dummy = port.pos().relative(port.dir().getOpposite());

        // ПКМ по части мультиблока, а не прямое изменение типа танка из теста.
        check("identifier_gas_from_dummy", useIdentifier(dummy, ItemFluidID.createForFluid(Fluids.GAS.get()))
                == InteractionResult.CONSUME && cracker.tanks[0].getTankType() == Fluids.GAS.get());
        cracker.tick();
        check("gas_recipe_outputs", cracker.tanks[2].getTankType() == Fluids.PETROLEUM.get()
                && cracker.tanks[3].getTankType() == Fluids.UNSATURATEDS.get());

        cracker.tanks[0].setFill(100);
        check("same_identifier_keeps_fill", useIdentifier(core, ItemFluidID.createForFluid(Fluids.GAS.get()))
                == InteractionResult.CONSUME && cracker.tanks[0].getFill() == 100);
        TileEntityMachineCatalyticCracker gasCopy = new TileEntityMachineCatalyticCracker(core, level.getBlockState(core));
        gasCopy.load(cracker.saveWithoutMetadata());
        check("gas_selection_persists", gasCopy.tanks[0].getTankType() == Fluids.GAS.get()
                && gasCopy.tanks[0].getFill() == 100);

        check("identifier_oil_from_core", useIdentifier(core, ItemFluidID.createForFluid(Fluids.OIL.get()))
                == InteractionResult.CONSUME && cracker.tanks[0].getTankType() == Fluids.OIL.get()
                && cracker.tanks[0].getFill() == 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        cracker.tanks[0].setFill(1_000);
        cracker.tanks[1].setType(Fluids.STEAM.get());
        cracker.tanks[1].setFill(2_000);

        Direction dir = level.getBlockState(core).getValue(BlockDummyable.FACING);
        List<Library.PosDir> ports = block().getPortConnections(core, dir);
        Library.PosDir outPort = ports.get(0);
        level.setBlock(outPort.pos(), ModBlocks.BARREL_STEEL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(outPort.pos()) instanceof TileEntityBarrel barrel) {
            barrel.tank.setType(Fluids.CRACKOIL.get());
            barrel.tank.setFill(0);
        }
    }

    private InteractionResult useIdentifier(BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private void workChecks() {
        Direction dir = level.getBlockState(core).getValue(BlockDummyable.FACING);
        Library.PosDir outPort = block().getPortConnections(core, dir).get(0);
        TileEntityBarrel barrel = level.getBlockEntity(outPort.pos()) instanceof TileEntityBarrel b ? b : null;

        // CRACKOIL уходит в приёмник у порта каждый тик.
        check("crackoil_out", cracker.tanks[2].getFill() > 0
                || (barrel != null && barrel.tank.getFill() > 0));
        check("petroleum_out", cracker.tanks[3].getFill() > 0);
        check("output_port_delivers", barrel != null && barrel.tank.getFill() > 0);

        CompoundTag saved = cracker.saveWithoutMetadata();
        TileEntityMachineCatalyticCracker copy = new TileEntityMachineCatalyticCracker(core, level.getBlockState(core));
        copy.load(saved);
        check("save_reload_tanks",
                copy.tanks[0].getFill() == cracker.tanks[0].getFill()
                        && copy.tanks[2].getFill() == cracker.tanks[2].getFill());

        info("crackoil", cracker.tanks[2].getFill());
        info("petroleum", cracker.tanks[3].getFill());
        info("barrel", barrel == null ? -1 : barrel.tank.getFill());

        metric("crackoil", cracker.tanks[2].getFill());
    }

    /** Поворачивает исходную обводку без обращения к REGIONS — защита от общего неверного источника. */
    private static Set<BlockPos> expectedOutline(BlockPos origin, Direction facing) {
        Set<BlockPos> cells = new HashSet<>();
        for (int[] box : SOUTH_OUTLINE) {
            for (int y = box[1]; y < box[4]; y++) {
                for (int x = box[0]; x < box[3]; x++) {
                    for (int z = box[2]; z < box[5]; z++) {
                        int dx = switch (facing) {
                            case NORTH -> -x;
                            case EAST -> z;
                            case WEST -> -z;
                            default -> x;
                        };
                        int dz = switch (facing) {
                            case NORTH -> -z;
                            case EAST -> -x;
                            case WEST -> x;
                            default -> z;
                        };
                        cells.add(origin.offset(dx, y, dz));
                    }
                }
            }
        }
        cells.remove(origin);
        return cells;
    }

    /** Проверяет, что контур подсветки охватывает точно те же блоки, что и заполнение. */
    private Set<BlockPos> highlightedCells(BlockPos origin, Direction facing) {
        Set<BlockPos> cells = new HashSet<>();
        for (AABB box : block().getHighlightBoxes(level, origin, facing)) {
            for (int x = (int) box.minX; x < (int) box.maxX; x++) {
                for (int y = (int) box.minY; y < (int) box.maxY; y++) {
                    for (int z = (int) box.minZ; z < (int) box.maxZ; z++) {
                        cells.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        cells.remove(origin);
        return cells;
    }

    private BlockDummyable block() {
        return (BlockDummyable) ModBlocks.MACHINE_CATALYTIC_CRACKER.get();
    }

    /**
     * Установка как игроком: блок ставится в место клика, {@code setPlacedBy}
     * сам сдвигает ядро на {@code -getZOffset()}.
     */
    private boolean place(float yaw, ItemStack stack) {
        player.setYRot(yaw);
        player.setXRot(0F);

        Direction dir = Direction.fromYRot(yaw);
        core = CLICKED.relative(dir, -block().getZOffset());

        BlockState state = block().defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, Direction.SOUTH);
        level.setBlock(CLICKED, state, 3);
        block().setPlacedBy(level, CLICKED, state, player, stack);

        return level.getBlockEntity(core) instanceof TileEntityMachineCatalyticCracker;
    }

    private int countBlocks(BlockPos center) {
        int count = 0;
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -4; dy <= 16; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    if (level.getBlockState(center.offset(dx, dy, dz)).is(block())) count++;
                }
            }
        }
        return count;
    }

    private void clear() {
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -4; dy <= 16; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    BlockPos pos = CLICKED.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(block())) {
                        level.removeBlockEntity(pos);
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        for (int dx = -12; dx <= 12; dx++) {
            for (int dy = -4; dy <= 16; dy++) {
                for (int dz = -12; dz <= 12; dz++) {
                    BlockPos pos = CLICKED.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }
}
