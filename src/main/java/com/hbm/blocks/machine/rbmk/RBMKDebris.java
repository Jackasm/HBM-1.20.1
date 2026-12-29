package com.hbm.blocks.machine.rbmk;

import com.hbm.blocks.IRadiationSource;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.RadiationEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class RBMKDebris extends Block implements IRadiationSource {

    private static final VoxelShape SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);

    public enum Kind { COLD, BURNING, RADIATING, DIGAMMA }

    private final Kind kind;

    public RBMKDebris() {
        this(Kind.COLD);
    }

    public RBMKDebris(Kind kind) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(50.0F, 600.0F)
                .noOcclusion()
                .requiresCorrectToolForDrops());
        this.kind = kind;
    }

    @Override
    public boolean emitsRadiation() {
        return kind == Kind.RADIATING;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        if (!level.isClientSide && kind != Kind.COLD && !previous.is(this)) {
            level.scheduleTick(pos, this, kind == Kind.DIGAMMA ? 2 : 20);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (kind == Kind.DIGAMMA) {
            for (Direction side : Direction.values()) {
                BlockPos neighbor = pos.relative(side);
                if (!level.hasChunkAt(neighbor)) continue;
                BlockState target = level.getBlockState(neighbor);
                if ((!target.is(this) && target.getBlock() instanceof RBMKDebris)
                        || target.is(ModBlocks.CORIUM_BLOCK.get()) || target.is(ModBlocks.BLOCK_CORIUM.get())) {
                    level.setBlockAndUpdate(neighbor, state);
                }
            }
            return;
        }
        if (kind == Kind.COLD) return;
        if (emitsRadiation()) RadiationEvents.incrementRadiation(level, pos, 20);
        if (kind == Kind.BURNING && random.nextInt(100) == 0) {
            level.setBlockAndUpdate(pos, ModBlocks.PRIBRIS.get().defaultBlockState());
        } else {
            level.scheduleTick(pos, this, 20 + random.nextInt(20));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind != Kind.COLD && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.LARGE_SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 1,
                    pos.getZ() + random.nextDouble(), 0, 0.03, 0);
        }
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }


    @Override
    public boolean propagatesSkylightDown(@NotNull BlockState state, @NotNull BlockGetter reader, @NotNull BlockPos pos) {
        return true;
    }

    @Override
    public @NotNull VoxelShape getBlockSupportShape(@NotNull BlockState state, @NotNull BlockGetter reader, @NotNull BlockPos pos) {
        return SHAPE;
    }
}