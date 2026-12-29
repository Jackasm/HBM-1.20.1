package com.hbm.blocks.bomb;

import com.hbm.api.block.IToolable;
import com.hbm.entity.item.EntityTNTPrimedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class BlockActualTnt extends BlockDetonatable implements IToolable {
    private static final BooleanProperty UNSTABLE = BlockStateProperties.UNSTABLE;

    public BlockActualTnt(Properties properties) {
        super(properties, 20, false, false);
        registerDefaultState(stateDefinition.any().setValue(UNSTABLE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UNSTABLE);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!oldState.is(this)) trigger(level, pos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                BlockPos neighborPos, boolean moving) {
        trigger(level, pos);
    }

    private void trigger(Level level, BlockPos pos) {
        if (!level.isClientSide && (level.hasNeighborSignal(pos) || shouldIgnite(level, pos))) {
            prime(level, pos, null);
            level.removeBlock(pos, false);
        }
    }

    @Override
    public @NotNull InteractionResult use(BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        var tool = player.getItemInHand(hand);
        if (!tool.is(Items.FLINT_AND_STEEL)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            prime(level, pos, player);
            level.removeBlock(pos, false);
            tool.hurtAndBreak(1, player, holder -> holder.broadcastBreakEvent(hand));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide && projectile instanceof AbstractArrow && projectile.isOnFire()) {
            prime(level, hit.getBlockPos(), projectile.getOwner() instanceof LivingEntity living ? living : null);
            level.removeBlock(hit.getBlockPos(), false);
        }
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && state.getValue(UNSTABLE)) prime(level, pos, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder loot) {
        return state.getValue(UNSTABLE) ? List.of() : super.getDrops(state, loot);
    }

    private void prime(Level level, BlockPos pos, @Nullable LivingEntity owner) {
        EntityTNTPrimedBase primed = new EntityTNTPrimedBase(level,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, owner, this);
        level.addFreshEntity(primed);
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side,
                           float hitX, float hitY, float hitZ, ToolType tool) {
        if (tool == ToolType.DEFUSER) {
            if (!level.isClientSide) {
                level.removeBlock(pos, false);
                popResource(level, pos, new ItemStack(this));
            }
            return true;
        }
        if (tool != ToolType.SCREWDRIVER) return false;
        if (!level.isClientSide) {
            BlockState updated = level.getBlockState(pos).cycle(UNSTABLE);
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            player.displayClientMessage(Component.translatable(updated.getValue(UNSTABLE)
                    ? "hbm.tnt.break_ignition.enabled" : "hbm.tnt.break_ignition.disabled"), true);
        }
        return true;
    }

    @Override
    public void explodeEntity(Level level, BlockPos pos, LivingEntity owner) {
        level.explode(owner, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                10.0F, true, Level.ExplosionInteraction.TNT);
    }
}
