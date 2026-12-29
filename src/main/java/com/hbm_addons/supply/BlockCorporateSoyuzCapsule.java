package com.hbm_addons.supply;

import com.hbm_addons.intro.IntroSoyuzController;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

/** Постоянный пункт снабжения. Удаление администратором не выбрасывает груз. */
public final class BlockCorporateSoyuzCapsule extends BaseEntityBlock {
    public BlockCorporateSoyuzCapsule() {
        super(Properties.of().strength(-1F, 3_600_000F).noLootTable().noOcclusion().dynamicShape()
                .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityCorporateSoyuzCapsule(pos, state);
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, BlockGetter level,
            BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        double offset = IntroSoyuzController.capsuleOffset(level, pos);
        return net.minecraft.world.phys.shapes.Shapes.box(0, offset, 0, 1, offset + 1, 1);
    }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof TileEntityCorporateSoyuzCapsule capsule
                && capsule.owns(sp)) {
            IntroSoyuzController.onCorporateCapsuleOpened(sp, capsule);
            NetworkHooks.openScreen(sp, capsule, pos);
        }
        return InteractionResult.CONSUME;
    }
    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                                  boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
        return player.isCreative() && super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }
    @Override public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) { return false; }
    @Override public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) { }
}
