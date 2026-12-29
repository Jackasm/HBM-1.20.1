package com.hbm_addons.test;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * #300: второй такой же мультиблок рядом не должен ломать уже стоящий.
 *
 * <p>Для каждой ориентации A, каждой её клетки, горизонтальных и вертикальных
 * соседей и свободной установки: ставим A, снимаем полный снимок его формы
 * ({@code BlockPos -> BlockState}, NBT ядра, число блоков машины в области),
 * ставим B и сверяем снимок с исходным. Для свободной B дополнительно требуем,
 * чтобы она собралась целиком и независимо; для конфликтной — чтобы не создалась
 * даже частично и не оставила осиротевших заглушек.</p>
 *
 * <p>Отдельно проверяется путь {@code BlockItem.useOn}: расход предмета в
 * survival и отсутствие дропа в creative при отказе.</p>
 */
public class MultiblockNeighborTestRunner extends TestRunner {

    private record Case(BlockDummyable machine, String machineName, Direction aFacing,
                        BlockPos bPos, Direction bFacing, boolean freeSpot, String name) {}

    private record Snapshot(Map<BlockPos, BlockState> states, CompoundTag coreNbt, int machineBlocks) {}

    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private final FakePlayer player;
    private final BlockPos base = new BlockPos(8, 200, 8);

    private final List<Case> cases = new java.util.ArrayList<>();
    private int caseIndex = 0;
    private int cooldown = 0;
    private int passed = 0;
    private int failed = 0;
    private final List<String> failures = new java.util.ArrayList<>();

    public MultiblockNeighborTestRunner(net.minecraft.server.level.ServerLevel level, String scenario) {
        super(level, scenario);
        // Forge FakePlayer всегда отвечает isCreative() == false; для проверки creative
        // нужен честный ответ из abilities.
        this.player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "mb_neighbor")) {
            @Override
            public boolean isCreative() {
                return getAbilities().instabuild;
            }
        };
    }

    private static float yawFor(Direction dir) {
        return switch (dir) {
            case SOUTH -> 0.0F;
            case WEST -> 90.0F;
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        };
    }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        if (tickCount < 5) return false;

        if (cases.isEmpty()) {
            buildCases();
            metric("cases", cases.size());
        }
        if (caseIndex >= cases.size()) {
            testItemPath();
            metric("passed", passed);
            metric("failed", failed);
            if (!failures.isEmpty()) {
                metric("failures", String.join("; ", failures.subList(0, Math.min(6, failures.size()))));
            }
            check("neighbor_placement_keeps_existing", failed == 0);
            boolean ok = true;
            for (CheckResult result : checks) {
                if (!result.pass) { ok = false; break; }
            }
            finish(ok);
            return true;
        }

        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        runCase(cases.get(caseIndex));
        caseIndex++;
        cooldown = 2;
        return false;
    }

    private void buildCases() {
        addCases((BlockDummyable) ModBlocks.MACHINE_PRESS.get(), "press");
        addCases((BlockDummyable) ModBlocks.MACHINE_CENTRIFUGE.get(), "centrifuge");
    }

    private void addCases(BlockDummyable machine, String name) {
        for (Direction aFacing : HORIZONTAL) {
            BlockPos core = coreFor(machine, base, aFacing);
            List<BlockPos> cells = new java.util.ArrayList<>();
            cells.add(core);
            cells.addAll(machine.getFilledPositions(core, aFacing));
            java.util.Set<BlockPos> cellSet = new java.util.HashSet<>(cells);

            for (BlockPos cell : cells) {
                for (Direction side : HORIZONTAL) {
                    BlockPos pos = cell.relative(side);
                    if (cellSet.contains(pos)) continue;
                    cases.add(new Case(machine, name, aFacing, pos, side.getOpposite(), false,
                            name + " A=" + aFacing + " cell=" + cell.toShortString() + " side=" + side));
                }
                for (Direction vertical : new Direction[]{Direction.UP, Direction.DOWN}) {
                    BlockPos pos = cell.relative(vertical);
                    if (cellSet.contains(pos)) continue;
                    cases.add(new Case(machine, name, aFacing, pos, aFacing, false,
                            name + " A=" + aFacing + " cell=" + cell.toShortString() + " side=" + vertical));
                }
            }

            // Свободная установка: B заведомо не пересекается с A.
            BlockPos far = core.relative(aFacing.getOpposite(), 12);
            cases.add(new Case(machine, name, aFacing, far, aFacing, true,
                    name + " A=" + aFacing + " free"));
        }
    }

    private BlockPos coreFor(BlockDummyable machine, BlockPos click, Direction dir) {
        int offset = -machine.getZOffset();
        return click.relative(dir, offset).above(machine.getHeightOffset());
    }

    private void placeA(BlockDummyable machine, Direction dir) {
        clearArea(base, 20, 8, 20);
        player.setYRot(yawFor(dir));
        player.setXRot(0.0F);
        BlockState state = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, dir);
        level.setBlock(base, state, 3);
        machine.setPlacedBy(level, base, state, player, new ItemStack(machine));
    }

    private void runCase(Case testCase) {
        BlockDummyable machine = testCase.machine();
        placeA(machine, testCase.aFacing());
        BlockPos core = coreFor(machine, base, testCase.aFacing());

        if (!isFormComplete(machine, core, testCase.aFacing())) {
            failed++;
            failures.add(testCase.name() + " (A not formed before B)");
            return;
        }

        Snapshot before = snapshot(machine, core, testCase.aFacing(), testCase.aFacing());
        if (before == null) {
            failed++;
            failures.add(testCase.name() + " (no A core BE)");
            return;
        }

        BlockState bState = machine.defaultBlockState()
                .setValue(BlockDummyable.DUMMY_STATE, 0)
                .setValue(BlockDummyable.FACING, testCase.bFacing());
        player.setYRot(yawFor(testCase.bFacing()));
        player.setXRot(0.0F);
        boolean placedBlock = level.setBlock(testCase.bPos(), bState, 3);
        machine.setPlacedBy(level, testCase.bPos(), bState, player, new ItemStack(machine));

        Snapshot after = snapshot(machine, core, testCase.aFacing(), testCase.aFacing());
        boolean aIntact = after != null
                && before.states().equals(after.states())
                && before.coreNbt().equals(after.coreNbt());

        BlockPos bCore = coreFor(machine, testCase.bPos(), testCase.bFacing());
        boolean bCoreExists = isCoreAt(machine, bCore);
        boolean bSeparateCore = bCoreExists && !bCore.equals(core);
        java.util.Set<BlockPos> bCells = formCells(machine, bCore, testCase.bFacing());
        boolean overlapsA = bCells.stream().anyMatch(before.states()::containsKey);

        boolean outcomeOk;
        if (overlapsA) {
            // Конфликтная B не должна создаться даже частично и не оставить заглушек.
            outcomeOk = !bSeparateCore && after.machineBlocks() == before.machineBlocks();
        } else {
            // Свободная B обязана собраться целиком и независимо.
            outcomeOk = placedBlock
                    && bSeparateCore
                    && isFormComplete(machine, bCore, testCase.bFacing())
                    && level.getBlockEntity(bCore) != null
                    && after.machineBlocks() == before.machineBlocks() + bCells.size();
        }

        if (aIntact && outcomeOk) {
            passed++;
        } else {
            failed++;
            String reason = aIntact ? " (B outcome)" : " (A damaged:" + diff(before, after) + ")";
            failures.add(testCase.name() + reason);
        }
    }

    private String diff(Snapshot before, Snapshot after) {
        if (after == null) return "no-core-be";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<BlockPos, BlockState> entry : before.states().entrySet()) {
            BlockState now = after.states().get(entry.getKey());
            if (!entry.getValue().equals(now)) {
                sb.append(entry.getKey().toShortString()).append(" was=")
                        .append(entry.getValue()).append(" now=").append(now).append("; ");
                if (sb.length() > 120) break;
            }
        }
        if (sb.length() == 0) sb.append("blocks ").append(before.machineBlocks())
                .append("->").append(after.machineBlocks());
        return sb.toString();
    }

    /** Снимок формы A: состояния всех клеток, NBT ядра и число блоков машины в области. */
    private Snapshot snapshot(BlockDummyable machine, BlockPos core, Direction dir, Direction aFacing) {
        BlockEntity be = level.getBlockEntity(core);
        if (be == null) return null;

        Map<BlockPos, BlockState> states = new LinkedHashMap<>();
        states.put(core, level.getBlockState(core));
        for (BlockPos pos : machine.getFilledPositions(core, dir)) {
            states.put(pos, level.getBlockState(pos));
        }
        for (BlockPos port : machine.getPortPositions(core, dir)) {
            states.put(port, level.getBlockState(port));
        }
        return new Snapshot(states, be.saveWithFullMetadata().copy(), countMachineBlocks(machine));
    }

    private int countMachineBlocks(BlockDummyable machine) {
        int count = 0;
        for (int x = -24; x <= 24; x++) {
            for (int y = -10; y <= 10; y++) {
                for (int z = -24; z <= 24; z++) {
                    if (level.getBlockState(base.offset(x, y, z)).is(machine)) count++;
                }
            }
        }
        return count;
    }

    private java.util.Set<BlockPos> formCells(BlockDummyable machine, BlockPos core, Direction dir) {
        java.util.Set<BlockPos> cells = new java.util.LinkedHashSet<>();
        cells.add(core);
        cells.addAll(machine.getFilledPositions(core, dir));
        cells.addAll(machine.getPortPositions(core, dir));
        return cells;
    }

    private boolean isCoreAt(BlockDummyable machine, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(machine)
                && state.hasProperty(BlockDummyable.DUMMY_STATE)
                && state.getValue(BlockDummyable.DUMMY_STATE) == 2;
    }

    private boolean isFormComplete(BlockDummyable machine, BlockPos core, Direction dir) {
        if (!isCoreAt(machine, core)) return false;
        if (level.getBlockEntity(core) == null) return false;

        for (BlockPos pos : machine.getFilledPositions(core, dir)) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(machine)) return false;
            if (!state.hasProperty(BlockDummyable.DUMMY_STATE)) return false;
        }
        for (BlockPos port : machine.getPortPositions(core, dir)) {
            BlockState state = level.getBlockState(port);
            if (!state.is(machine) || state.getValue(BlockDummyable.DUMMY_STATE) != 1) return false;
        }
        return true;
    }

    /**
     * Путь настоящего предмета: {@code BlockItem.useOn} сам ставит блок и зовёт
     * {@code setPlacedBy}. Проверяем расход в survival и отсутствие дрона в creative
     * при отказе из-за пересечения с A.
     */
    private void testItemPath() {
        BlockDummyable machine = (BlockDummyable) ModBlocks.MACHINE_PRESS.get();
        ItemStack item = machine.getMachineItem();
        check("item:is_block_item", !item.isEmpty() && item.getItem() instanceof BlockItem);

        // Survival: первая машина ставится, предмет расходуется.
        clearArea(base.west(40), 20, 8, 20);
        BlockPos spot = base.west(40);
        player.getAbilities().instabuild = false;
        player.setItemInHand(InteractionHand.MAIN_HAND, placeOn(machine, spot, Direction.NORTH));
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        int countBefore = stack.getCount();
        boolean placed = useItemOn(spot, Direction.NORTH);
        check("item:survival_places", placed && isCoreAt(machine,
                coreFor(machine, spot, Direction.NORTH)));
        check("item:survival_consumes", stack.getCount() == countBefore - 1);

        // Survival: конфликтная постановка возвращает предмет дропом.
        long dropsBefore = countItemDrops(machine);
        BlockPos coreA = coreFor(machine, spot, Direction.NORTH);
        BlockPos conflict = findConflictSpot(machine, coreA, Direction.NORTH);
        metric("item:conflict_spot_found", conflict != null);
        if (conflict != null) {
            player.setItemInHand(InteractionHand.MAIN_HAND, machine.getMachineItem());
            useItemOn(conflict, Direction.NORTH);
            check("item:survival_rejection_drops", countItemDrops(machine) > dropsBefore);
        }

        // Creative: отказ не даёт дропа и не тратит предмет.
        clearArea(base.west(40), 20, 8, 20);
        player.getAbilities().instabuild = true;
        player.setItemInHand(InteractionHand.MAIN_HAND, machine.getMachineItem());
        useItemOn(spot, Direction.NORTH);
        long creativeDrops = countItemDrops(machine);
        metric("item:creative_before", creativeDrops);
        BlockPos coreCreative = coreFor(machine, spot, Direction.NORTH);
        if (conflict != null) {
            player.setItemInHand(InteractionHand.MAIN_HAND, machine.getMachineItem());
            useItemOn(conflict, Direction.NORTH);
            check("item:creative_no_drop", countItemDrops(machine) == creativeDrops);
            metric("item:creative_after", countItemDrops(machine));
            metric("item:creative_flag", player.isCreative());
        }
        check("item:creative_keeps_stack",
                player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1);
        player.getAbilities().instabuild = false;
    }

    /** Свободная клетка рядом с A, у которой форма B пересекает форму A. */
    private BlockPos findConflictSpot(BlockDummyable machine, BlockPos coreA, Direction facing) {
        java.util.Set<BlockPos> aCells = formCells(machine, coreA, facing);
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : aCells) {
            minX = Math.min(minX, pos.getX()); minY = Math.min(minY, pos.getY()); minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX()); maxY = Math.max(maxY, pos.getY()); maxZ = Math.max(maxZ, pos.getZ());
        }
        for (int x = minX - 3; x <= maxX + 3; x++) {
            for (int y = minY - 2; y <= maxY + 2; y++) {
                for (int z = minZ - 3; z <= maxZ + 3; z++) {
                    BlockPos candidate = new BlockPos(x, y, z);
                    if (!level.getBlockState(candidate).isAir()) continue;
                    BlockPos bCore = coreFor(machine, candidate, facing);
                    if (!formCells(machine, bCore, facing).stream().anyMatch(aCells::contains)) continue;
                    return candidate;
                }
            }
        }
        return null;
    }

    private ItemStack placeOn(BlockDummyable machine, BlockPos spot, Direction dir) {
        ItemStack stack = machine.getMachineItem();
        stack.setCount(2);
        return stack;
    }

    private boolean useItemOn(BlockPos spot, Direction facing) {
        BlockPos support = spot.below();
        level.setBlock(support, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(support).add(0, 0.5, 0), Direction.UP, support, false);
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        player.setYRot(yawFor(facing));
        player.setXRot(0.0F);
        UseOnContext context = new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
        return stack.useOn(context).consumesAction();
    }

    private long countItemDrops(BlockDummyable machine) {
        BlockPos itemSpot = base.west(40);
        return level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        new net.minecraft.world.phys.AABB(itemSpot.offset(-10, -10, -10),
                                itemSpot.offset(10, 10, 10)))
                .stream()
                .filter(entity -> entity.getItem().getItem() == machine.getMachineItem().getItem())
                .count();
    }
}
