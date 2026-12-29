package com.hbm.blocks.bomb;

import com.hbm.entity.effect.EntityMist;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.interfaces.IBomb;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.bomb.TileEntityBombMulti;
import com.hbm.tileentity.bomb.TileEntityBombMulti.Modifier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;

public final class BombMulti extends BaseEntityBlock implements IBomb {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);

    public BombMulti() {
        super(Properties.of().strength(5, 200).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getCounterClockWise());
    }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityBombMulti(pos, state);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof TileEntityBombMulti bomb)
            NetworkHooks.openScreen(server, bomb, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityBombMulti bomb) {
            for (int i = 0; i < bomb.inventory.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), bomb.inventory.getStackInSlot(i));
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) explode(level, pos);
    }

    @Override public BombReturnCode explode(Level level, BlockPos pos) {
        if (level.isClientSide) return BombReturnCode.UNDEFINED;
        if (!(level.getBlockEntity(pos) instanceof TileEntityBombMulti bomb)) return BombReturnCode.ERROR_NO_BOMB;
        if (!bomb.ready()) return BombReturnCode.ERROR_MISSING_COMPONENT;

        float strength = 8 + bomb.count(Modifier.POWDER) + 4 * bomb.count(Modifier.TNT);
        int clusters = bomb.count(Modifier.CLUSTER);
        int fire = bomb.count(Modifier.FIRE);
        int poison = bomb.count(Modifier.POISON);
        int gas = bomb.count(Modifier.GAS);
        var contents = bomb.inventory.serializeNBT();
        bomb.inventory.setSize(6);
        if (!level.removeBlock(pos, false)) {
            bomb.inventory.deserializeNBT(contents);
            return BombReturnCode.ERROR_NO_BOMB;
        }
        var center = pos.getCenter();
        ExplosionLarge.explode(level, center.x, center.y, center.z, strength, true, true, true);
        if (clusters > 0) ExplosionChaos.cluster(level, pos, 50 * clusters, 0);
        if (fire > 0) ExplosionChaos.burn(level, pos, 10 * fire);
        if (poison > 0) ExplosionNukeGeneric.wasteNoSchrab(level, pos, 15 * poison);
        if (gas > 0) {
            EntityMist mist = new EntityMist(level);
            mist.setFluidType(Fluids.CHLORINE.get());
            mist.setPos(center.x, center.y, center.z);
            mist.setArea(15F * gas, 7.5F * gas);
            level.addFreshEntity(mist);
        }
        return BombReturnCode.DETONATED;
    }
}
