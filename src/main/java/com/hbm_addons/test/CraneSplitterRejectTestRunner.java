package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.network.CraneSplitter;
import com.hbm.entity.item.EntityConveyorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Проверка возврата предметов через запрещённые стороны двухблочного сплиттера. */
public class CraneSplitterRejectTestRunner extends TestRunner {
    private static final BlockPos ORIGIN = new BlockPos(80, 180, 80);
    private boolean ok = true;
    private int caseIndex;
    private int caseTicks;
    private EntityConveyorItem offered;
    private BlockPos target;
    private BlockPos source;
    private BlockPos opposite;
    private Direction side;

    public CraneSplitterRejectTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    private void expect(String name, boolean passed) {
        check(name, passed);
        ok &= passed;
    }

    /** Стартуем новый опыт на отдельном месте, чтобы сущности не мешали друг другу. */
    private void prepareCase() {
        Direction facing = Direction.from2DDataValue(caseIndex / 6);
        int variant = caseIndex % 6;
        boolean rightHalf = variant >= 3;
        side = switch (variant % 3) {
            case 0 -> facing;
            case 1 -> rightHalf ? facing.getClockWise() : facing.getCounterClockWise();
            default -> facing.getOpposite();
        };

        caseTicks = 0;
        BlockPos core = ORIGIN;
        BlockPos right = core.relative(facing.getClockWise());
        target = rightHalf ? right : core;
        source = target.relative(side);
        opposite = target.relative(side.getOpposite());
        clearArea(core, 5, 2, 5);

        var leftState = ModBlocks.CRANE_SPLITTER.get().defaultBlockState()
                .setValue(CraneSplitter.FACING, facing)
                .setValue(CraneSplitter.RIGHT_HALF, false);
        var rightState = leftState.setValue(CraneSplitter.RIGHT_HALF, true);
        level.setBlock(core, leftState, 3);
        level.setBlock(right, rightState, 3);
        // Заднюю сторону проверяем на отклонение только у правой половины,
        // поскольку левая является разрешённым входом.
        if (!rightHalf && side == facing.getOpposite()) {
            caseIndex++;
            return;
        }
        // Конвейер переносит предмет к проверяемой грани.
        level.setBlock(source, BlockConveyor.of(BlockConveyor.Kind.REGULAR)
                .defaultBlockState().setValue(BlockConveyor.PATH, side.get3DDataValue()), 3);
        offered = new EntityConveyorItem(level,
                Vec3.atCenterOf(source).add(0, -0.25, 0),
                new ItemStack(Items.DIAMOND, 7));
        offered.setNeverPickUp();
        level.addFreshEntity(offered);
    }

    @Override public boolean tick(MinecraftServer server) {
        try {
            tickCount++;
            caseTicks++;
            if (caseIndex >= 24) {
                metric("cases_considered", 24);
                finish(ok);
                return true;
            }
            if (offered == null) {
                prepareCase();
                return false;
            }
            // На обычной ленте предмет идёт к краю примерно восемь тиков.
            if (offered.isAlive() && caseTicks < 40) return false;
            String prefix = "f" + (caseIndex / 6) + "_v" + (caseIndex % 6);
            var rejected = level.getEntitiesOfClass(ItemEntity.class, new AABB(source).inflate(0.6),
                    e -> e.isAlive() && !(e instanceof EntityConveyorItem)
                            && e.getItem().is(Items.DIAMOND));
            var through = level.getEntitiesOfClass(ItemEntity.class, new AABB(opposite).inflate(0.25),
                    e -> e.isAlive() && e.getItem().is(Items.DIAMOND));
            expect(prefix + "_returns_from_same_side",
                    !offered.isAlive() && rejected.stream().anyMatch(e -> e.getItem().getCount() == 7));
            expect(prefix + "_not_through", through.isEmpty());
            expect(prefix + "_single_stack", rejected.stream().mapToInt(e -> e.getItem().getCount()).sum() == 7);
            // Удаляем проверяемые сущности, чтобы они не загрязняли следующий опыт.
            rejected.forEach(ItemEntity::discard);
            if (offered.isAlive()) offered.discard();
            offered = null;
            caseIndex++;
            return false;
        } catch (Throwable error) {
            error.printStackTrace();
            check("exception", false);
            finish(false);
            return true;
        }
    }
}
