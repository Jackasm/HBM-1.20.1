package com.hbm_addons.supply;

import com.hbm.util.RefStrings;
import com.hbm_addons.main.AddonRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.player.PlayerSetSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.EnumMap;
import java.util.Map;

/**
 * Походное спальное место с обычными условиями сна.
 * Добыча любой половины удаляет изголовье, которое единственное даёт предмет по таблице добычи.
 */
@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public final class BlockSleepingBag extends BedBlock {
    private static final Map<Direction, VoxelShape> FOOT_SHAPES = createShapes(false);
    private static final Map<Direction, VoxelShape> HEAD_SHAPES = createShapes(true);

    public BlockSleepingBag(Properties properties) {
        super(DyeColor.GREEN, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(PART) == BedPart.HEAD ? HEAD_SHAPES : FOOT_SHAPES).get(state.getValue(FACING));
    }

    private static Map<Direction, VoxelShape> createShapes(boolean head) {
        var shapes = new EnumMap<Direction, VoxelShape>(Direction.class);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            VoxelShape base = head ? box(direction, 1, 0, 1, 15, 2, 16) : box(direction, 1, 0, 0, 15, 2, 15);
            VoxelShape quilt = head ? box(direction, 2, 2, 8, 14, 4, 16) : box(direction, 2, 2, 0, 14, 4, 14);
            VoxelShape shape = Shapes.or(base, quilt);
            if (head) {
                shape = Shapes.or(shape, box(direction, 2, 2, 2, 14, 3, 8),
                        box(direction, 3, 3, 2, 13, 5, 7));
            }
            shapes.put(direction, shape);
        }
        return shapes;
    }

    /** Те же повороты вокруг Y, что и в blockstate. */
    private static VoxelShape box(Direction direction, int x0, int y0, int z0, int x1, int y1, int z1) {
        return switch (direction) {
            case EAST -> Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case SOUTH -> Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case WEST -> Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default -> Block.box(x0, y0, z0, x1, y1, z1);
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!canSetSpawn(level)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("block.hbm.sleeping_bag.no_sleep"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    @SubscribeEvent
    public static void preventRespawnChange(PlayerSetSpawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewSpawn() != null
                && event.getSpawnLevel().equals(player.level().dimension())
                && player.level().getBlockState(event.getNewSpawn()).is(AddonRegistry.SLEEPING_BAG_BLOCK.get())) {
            event.setCanceled(true);
        }
    }
}
