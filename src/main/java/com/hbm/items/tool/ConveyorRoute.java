package com.hbm.items.tool;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.network.BlockConveyor.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** Чистое планирование: проверка и клиентское превью не меняют мир и инвентарь. */
public final class ConveyorRoute {
    public static final int LIMIT = 256;
    public record Placement(BlockPos pos, BlockState state) {}
    public record Plan(List<Placement> blocks, String error) {
        public boolean valid() { return error.isEmpty(); }
    }
    private ConveyorRoute() {}
    private static Plan fail(String reason) { return new Plan(List.of(), reason); }
    public static boolean replaceable(Level world, BlockPos pos) {
        return world.isInWorldBounds(pos) && world.getWorldBorder().isWithinBounds(pos) && world.hasChunkAt(pos)
                && world.getBlockEntity(pos) == null && world.getBlockState(pos).canBeReplaced();
    }

    /** Маршрутизация эталона: манхэттенские повороты, вертикали только у обычной ленты. */
    public static Plan plan(Level world, Kind type, BlockPos start, Direction startSide, BlockPos end, Direction endSide,
                            Direction playerFacing, int max) {
        if (max <= 0) return fail("shortage");
        if (start.distManhattan(end) > LIMIT || !world.hasChunkAt(start) || !world.hasChunkAt(end)) return fail("range");
        boolean vertical = type == Kind.REGULAR;
        BlockPos target = end.relative(endSide);
        BlockPos current = start.relative(startSide);
        Direction dir = startSide;
        if (start.equals(end) && startSide == endSide && startSide.getAxis().isVertical()) {
            if (!replaceable(world, current)) return fail("obstructed");
            return new Plan(List.of(new Placement(current, BlockConveyor.of(type).defaultBlockState()
                    .setValue(BlockConveyor.PATH, playerFacing.get3DDataValue()))), "");
        }
        if (!vertical && current.getY() != target.getY()) return fail("vertical");
        if (dir.getAxis().isVertical()) dir = targetDirection(current, end, end, null, false, vertical);
        boolean turnToTarget = endSide.getAxis().isHorizontal()
                || world.getBlockState(end).getBlock() instanceof BlockConveyor b && b.vertical()
                || world.getBlockEntity(end) != null;
        Direction horizontal = dir.getAxis().isVertical() ? playerFacing : dir;
        if (vertical && current.getY() > target.getY() && replaceable(world, current.below())) dir = Direction.DOWN;
        List<Placement> blocks = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        for (int count = 0; count < Math.min(max, LIMIT); count++) {
            if (!visited.add(current) || !replaceable(world, current)) return fail("obstructed");
            Kind kind = dir == Direction.UP ? Kind.LIFT : dir == Direction.DOWN ? Kind.CHUTE : type;
            int path = dir.getAxis().isVertical()
                    ? (endSide.getAxis().isVertical() ? horizontal : endSide.getOpposite()).get3DDataValue()
                    : dir.get3DDataValue();
            BlockPos next = current.relative(dir);
            boolean notAtTarget = (turnToTarget ? next.distManhattan(end) : current.distManhattan(target)) > 0;
            boolean obstructed = notAtTarget && !replaceable(world, next);
            if (next.distManhattan(target) >= current.distManhattan(target) && notAtTarget || obstructed) {
                Direction newDir = targetDirection(current, turnToTarget ? end : target, target, dir, obstructed, vertical);
                if (newDir == Direction.UP) kind = Kind.LIFT;
                else if (newDir == Direction.DOWN) kind = Kind.CHUTE;
                else if (dir.getAxis().isHorizontal()) {
                    if (dir.getClockWise() == newDir) path += 8;
                    else if (dir.getCounterClockWise() == newDir) path += 4;
                }
                dir = newDir;
                if (dir.getAxis().isHorizontal()) horizontal = dir;
            }
            blocks.add(new Placement(current, BlockConveyor.of(kind).defaultBlockState().setValue(BlockConveyor.PATH, path)));
            if (current.equals(target)) return new Plan(List.copyOf(blocks), "");
            current = current.relative(dir);
        }
        return fail("shortage");
    }

    private static Direction targetDirection(BlockPos from, BlockPos to, BlockPos target, Direction heading, boolean blocked, boolean vertical) {
        if (vertical && (from.getY() != to.getY() || from.getY() != target.getY()) && (blocked
                || from.getX() == to.getX() && from.getZ() == to.getZ()
                || from.getX() == target.getX() && from.getZ() == target.getZ())) return from.getY() > to.getY() ? Direction.DOWN : Direction.UP;
        if (Math.abs(from.getX() - to.getX()) > Math.abs(from.getZ() - to.getZ())) {
            if (heading == Direction.EAST || heading == Direction.WEST) return from.getZ() > to.getZ() ? Direction.NORTH : Direction.SOUTH;
            return from.getX() > to.getX() ? Direction.WEST : Direction.EAST;
        }
        if (heading == Direction.NORTH || heading == Direction.SOUTH) return from.getX() > to.getX() ? Direction.WEST : Direction.EAST;
        return from.getZ() > to.getZ() ? Direction.NORTH : Direction.SOUTH;
    }
}
