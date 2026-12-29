package com.hbm.blocks.network.pneumatic;

import com.hbm.api.block.IToolable;
import com.hbm.api.fluid.IFluidConnector;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.NotNull;

public class PneumoTube extends BaseEntityBlock implements IToolable {
    private static final VoxelShape[] SHAPES = new VoxelShape[64];
    static {
        for (int mask = 0; mask < SHAPES.length; mask++) {
            VoxelShape shape = box(5, 5, 5, 11, 11, 11);
            for (Direction side : Direction.values()) {
                if ((mask & (1 << side.ordinal())) == 0) continue;
                shape = Shapes.or(shape, switch (side) {
                    case DOWN -> box(5, 0, 5, 11, 5, 11);
                    case UP -> box(5, 11, 5, 11, 16, 11);
                    case NORTH -> box(5, 5, 0, 11, 11, 5);
                    case SOUTH -> box(5, 5, 11, 11, 11, 16);
                    case WEST -> box(0, 5, 5, 5, 11, 11);
                    case EAST -> box(11, 5, 5, 16, 11, 11);
                });
            }
            SHAPES[mask] = shape.optimize();
        }
    }

    public PneumoTube(Properties properties) { super(properties); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityPneumoTube(ModTileEntity.PNEUMATIC_TUBE.get(), pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModTileEntity.PNEUMATIC_TUBE.get(),
                (world, pos, blockState, tube) -> tube.tick());
    }

    @Override public @NotNull RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }

    public static boolean connects(BlockGetter world, BlockPos pos, Direction side) {
        if (world instanceof Level level && !level.hasChunkAt(pos.relative(side))) return false;
        BlockEntity neighbor = world.getBlockEntity(pos.relative(side));
        if (neighbor instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumaticPipeAnchor anchor)
            return anchor.getTubeSide() == side.getOpposite();
        if (neighbor instanceof TileEntityPneumoTube || neighbor instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumaticStorageBase
                || neighbor instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumaticMachineBase) return true;
        if (!(world.getBlockEntity(pos) instanceof TileEntityPneumoTube tube)) return false;
        if (side == tube.getInsertionDir() || side == tube.getEjectionDir()) return true;
        return tube.isCompressor() && neighbor instanceof IFluidConnector connector
                && connector.canConnect(Fluids.AIR.get(), side.getOpposite());
    }

    @Override public @NotNull VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        if (isPaintable()) return Shapes.block();
        int mask = 0;
        for (Direction side : Direction.values()) if (connects(world, pos, side)) mask |= 1 << side.ordinal();
        return SHAPES[mask];
    }

    @Override public @NotNull VoxelShape getOcclusionShape(BlockState state, BlockGetter world, BlockPos pos) {
        return Shapes.empty();
    }

    private boolean isPaintable() {
        return this == com.hbm.blocks.ModBlocks.PNEUMATIC_TUBE_PAINTABLE.get();
    }

    @Override public void appendHoverText(net.minecraft.world.item.ItemStack stack, BlockGetter world,
            java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        for (int i = 0; i < 4; i++) tooltip.add(net.minecraft.network.chat.Component
                .translatable("hbm.pneumatic.tube.help." + i).withStyle(net.minecraft.ChatFormatting.GRAY));
        if (isPaintable()) for (int i = 0; i < 4; i++) tooltip.add(net.minecraft.network.chat.Component
                .translatable("hbm.pneumatic.paint.help." + i).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    @Override public net.minecraft.world.InteractionResult use(BlockState state, Level world, BlockPos pos,
            Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (isPaintable() && player.getItemInHand(hand).getItem() instanceof net.minecraft.world.item.BlockItem item
                && world.getBlockEntity(pos) instanceof TileEntityPneumoTube tube && tube.getPaint() == null) {
            BlockState paint = item.getBlock().defaultBlockState();
            // Облицовка не должна создавать другую блок-сущность или маскировать трубу воздухом.
            if (!(item.getBlock() instanceof PneumoTube) && !paint.isAir() && !paint.hasBlockEntity()
                    && paint.isCollisionShapeFullBlock(world, pos) && paint.getRenderShape() == RenderShape.MODEL) {
                if (!world.isClientSide) tube.setPaint(paint);
                return net.minecraft.world.InteractionResult.sidedSuccess(world.isClientSide);
            }
        }
        if (!player.isShiftKeyDown() && world.getBlockEntity(pos) instanceof TileEntityPneumoTube tube
                && (tube.isCompressor() || tube.isEndpoint()) && player.getItemInHand(hand).isEmpty()) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, tube, pos);
            return net.minecraft.world.InteractionResult.sidedSuccess(world.isClientSide);
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override public boolean onScrew(Level world, Player player, BlockPos pos, Direction side,
                                    float x, float y, float z, ToolType tool) {
        if (isPaintable() && (tool == ToolType.HAND_DRILL || tool == ToolType.DEFUSER)) {
            if (!world.isClientSide && world.getBlockEntity(pos) instanceof TileEntityPneumoTube tube) {
                if (tool == ToolType.HAND_DRILL) tube.setPaint(null);
                else tube.toggleOverlay();
            }
            return true;
        }
        if (tool != ToolType.SCREWDRIVER) return false;
        if (world.isClientSide) return true;
        if (!(world.getBlockEntity(pos) instanceof TileEntityPneumoTube tube)) return false;
        boolean output = player.isShiftKeyDown();
        Direction current = output ? tube.getEjectionDir() : tube.getInsertionDir();
        Direction other = output ? tube.getInsertionDir() : tube.getEjectionDir();
        Direction next = null;
        int start = current == null ? 0 : current.ordinal() + 1;
        for (int i = start; i < Direction.values().length; i++) {
            Direction candidate = Direction.values()[i];
            if (candidate == other || !world.hasChunkAt(pos.relative(candidate))) continue;
            BlockEntity neighbor = world.getBlockEntity(pos.relative(candidate));
            if (neighbor == null || neighbor instanceof TileEntityPneumoTube) continue;
            if (neighbor instanceof Container || neighbor.getCapability(ForgeCapabilities.ITEM_HANDLER, candidate.getOpposite()).isPresent()) {
                next = candidate;
                break;
            }
        }
        tube.setDirections(output ? other : next, output ? next : other);
        return true;
    }
}
