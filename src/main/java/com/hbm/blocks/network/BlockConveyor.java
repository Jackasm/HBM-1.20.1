package com.hbm.blocks.network;

import com.hbm.api.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.items.ModItems;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Лента с направлением входа и двумя поворотами, как метаданные эталона 2..13. */
public class BlockConveyor extends Block implements IToolable {
    public enum Kind { REGULAR, EXPRESS, DOUBLE, TRIPLE, LIFT, CHUTE }
    public static final IntegerProperty PATH = IntegerProperty.create("path", 2, 13);
    public static final double SURFACE_HEIGHT = 0.25;
    private static final VoxelShape FLAT = box(0, 0, 0, 16, SURFACE_HEIGHT * 16, 16);
    private static final VoxelShape VERTICAL = box(0, 0, 0, 16, 16, 16);
    public final Kind kind;

    public BlockConveyor(Kind kind) {
        super(Properties.of().strength(2.0F, 2.0F).sound(SoundType.METAL).noOcclusion());
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(PATH, 2));
    }

    public static BlockConveyor of(Kind kind) {
        return (BlockConveyor) switch (kind) {
            case REGULAR -> ModBlocks.CONVEYOR.get();
            case EXPRESS -> ModBlocks.CONVEYOR_EXPRESS.get();
            case DOUBLE -> ModBlocks.CONVEYOR_DOUBLE.get();
            case TRIPLE -> ModBlocks.CONVEYOR_TRIPLE.get();
            case LIFT -> ModBlocks.CONVEYOR_LIFT.get();
            case CHUTE -> ModBlocks.CONVEYOR_CHUTE.get();
        };
    }

    public Item material() {
        return switch (kind) {
            case EXPRESS -> ModItems.CONVEYOR_EXPRESS.get();
            case DOUBLE -> ModItems.CONVEYOR_DOUBLE.get();
            case TRIPLE -> ModItems.CONVEYOR_TRIPLE.get();
            default -> ModItems.CONVEYOR_REGULAR.get();
        };
    }

    public boolean vertical() { return kind == Kind.LIFT || kind == Kind.CHUTE; }
    public static int turn(BlockState state) { return (state.getValue(PATH) - 2) / 4; }
    public static Direction facing(BlockState state) { return Direction.from3DDataValue(state.getValue(PATH) - turn(state) * 4).getOpposite(); }
    public Direction input(BlockState state) { return kind == Kind.LIFT ? Direction.DOWN : kind == Kind.CHUTE ? Direction.UP : facing(state); }
    public Direction output(BlockState state) {
        if (kind == Kind.LIFT) return Direction.UP;
        if (kind == Kind.CHUTE) return Direction.DOWN;
        Direction dir = facing(state).getOpposite();
        return switch (turn(state)) { case 1 -> dir.getCounterClockWise(); case 2 -> dir.getClockWise(); default -> dir; };
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(PATH); }
    @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) { return vertical() ? VERTICAL : FLAT; }
    @Override public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) { return new ItemStack(material()); }

    @Override public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        if (!world.isClientSide && entity instanceof ItemEntity item && !(item instanceof EntityConveyorItem)
                && item.isAlive() && pos.equals(item.blockPosition()) && !item.getItem().isEmpty()) {
            EntityConveyorItem moving = new EntityConveyorItem(world, item.position(), item.getItem().copy());
            // Сохраняем возраст, задержку подбора, владельца, имя и Forge-данные.
            var data = item.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            data.remove("UUID");
            moving.load(data);
            if (world.addFreshEntity(moving)) item.discard();
        }
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (!AddonConfig.enableConveyorExtensions || !player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        var item = level.getEntitiesOfClass(EntityConveyorItem.class, new AABB(pos),
                        candidate -> candidate.isAlive() && pos.equals(candidate.blockPosition()))
                .stream().min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(hit.getLocation())));
        if (item.isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return item.get().pickUpFromConveyor(player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    public static void moveRider(LivingEntity rider) {
        if (!AddonConfig.enableConveyorExtensions) return;
        Level level = rider.level();
        if (!rider.isAlive() || !rider.onGround() || rider.isPassenger() || rider.isSpectator()
                || (level.isClientSide && !rider.isControlledByLocalInstance())) return;
        BlockPos pos = rider.getOnPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockConveyor belt) || belt.vertical()) return;

        Direction direction = belt.travel(level, pos, state, rider.position()).getOpposite();
        double speed = belt.speed();
        rider.move(MoverType.SELF, new Vec3(direction.getStepX() * speed, 0, direction.getStepZ() * speed));
    }

    private double speed() {
        return kind == Kind.EXPRESS ? 0.1875 : 0.0625;
    }

    /** Входное направление движения: фактический ход противоположен ему. */
    private Direction travel(Level world, BlockPos pos, BlockState state, Vec3 item) {
        if (kind == Kind.LIFT) {
            boolean bottom = !(world.getBlockState(pos.below()).getBlock() instanceof BlockConveyor);
            boolean top = !(world.getBlockState(pos.above()).getBlock() instanceof BlockConveyor) && !bottom
                    && world.getBlockEntity(pos.above()) == null;
            return top ? facing(state) : Direction.DOWN;
        }
        if (kind == Kind.CHUTE) {
            return world.getBlockState(pos.below()).getBlock() instanceof BlockConveyor
                    || world.getBlockEntity(pos.below()) != null || item.y > pos.getY() + 0.25
                    ? Direction.UP : facing(state);
        }
        Direction primary = facing(state);
        int turn = turn(state);
        if (turn > 0) {
            Direction secondary = primary.getClockWise();
            double ix = pos.getX() + 0.5 + primary.getStepX() * 0.5 - secondary.getStepX() * (1.5 - turn);
            double iz = pos.getZ() + 0.5 + primary.getStepZ() * 0.5 - secondary.getStepZ() * (1.5 - turn);
            if (Math.abs(item.x - ix) + Math.abs(item.z - iz) >= 1)
                return turn == 1 ? secondary.getOpposite() : secondary;
        }
        return primary;
    }

    public Vec3 nextPosition(Level world, BlockPos pos, BlockState state, Vec3 item) {
        Direction dir = travel(world, pos, state, item);
        double speed = speed();
        if (kind == Kind.CHUTE) speed *= world.getBlockState(pos.below()).getBlock() instanceof BlockConveyor
                || world.getBlockEntity(pos.below()) != null ? 5 : item.y > pos.getY() + 0.25 ? 3 : 1;
        double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
        double y = pos.getY() + SURFACE_HEIGHT;
        if (dir.getAxis().isVertical()) y = item.y;
        if (dir.getStepX() != 0) { x = item.x; z += lane(item.z - z); }
        if (dir.getStepZ() != 0) { z = item.z; x += lane(item.x - x); }
        Vec3 target = new Vec3(x - dir.getStepX() * speed, y - dir.getStepY() * speed, z - dir.getStepZ() * speed);
        Vec3 delta = target.subtract(item);
        return item.add(delta.normalize().scale(Math.min(speed, delta.length())));
    }

    private double lane(double offset) {
        if (kind == Kind.DOUBLE) return offset > 0 ? 0.25 : -0.25;
        if (kind == Kind.TRIPLE) return offset > 0.15 ? 0.3125 : offset < -0.15 ? -0.3125 : 0;
        return 0;
    }

    @Override public boolean onScrew(Level world, Player player, BlockPos pos, Direction side, float x, float y, float z, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER || !player.mayBuild() || !world.mayInteract(player, pos)) return false;
        if (world.isClientSide) return true;
        BlockState state = world.getBlockState(pos);
        int path = state.getValue(PATH);
        if (!player.isShiftKeyDown()) path = facing(state).getClockWise().get3DDataValue() + turn(state) * 4;
        else if (kind == Kind.REGULAR && turn(state) == 2) state = of(Kind.LIFT).defaultBlockState();
        else if (kind == Kind.LIFT) state = of(Kind.CHUTE).defaultBlockState();
        else if (kind == Kind.CHUTE) state = of(Kind.REGULAR).defaultBlockState();
        else path = facing(state).get3DDataValue() + (turn(state) + 1) % 3 * 4;
        if (state.getBlock() != this) path = facing(world.getBlockState(pos)).get3DDataValue();
        world.setBlock(pos, state.setValue(PATH, path), 3);
        return true;
    }
}
