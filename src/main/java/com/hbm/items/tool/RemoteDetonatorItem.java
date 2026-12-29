package com.hbm.items.tool;

import com.hbm.interfaces.IBomb;
import com.hbm.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Arrays;
import java.util.List;

public final class RemoteDetonatorItem extends Item {
    public enum Mode { MULTI, LASER }

    private static final String TARGETS = "Targets";
    private final Mode mode;

    public RemoteDetonatorItem(Mode mode) {
        super(new Properties().stacksTo(1));
        this.mode = mode;
    }

    private static long[] targets(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getLongArray(TARGETS) : new long[0];
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".hint"));
        if (mode == Mode.MULTI) {
            for (long target : targets(stack)) {
                BlockPos pos = BlockPos.of(target);
                tooltip.add(Component.translatable("tooltip.detonator.linked", pos.getX(), pos.getY(), pos.getZ()));
            }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (mode != Mode.MULTI || player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (!level.isClientSide) {
            ItemStack stack = context.getItemInHand();
            BlockPos pos = context.getClickedPos();
            long[] previous = targets(stack);
            if (Arrays.stream(previous).noneMatch(value -> value == pos.asLong())) {
                long[] updated = Arrays.copyOf(previous, previous.length + 1);
                updated[previous.length] = pos.asLong();
                stack.getOrCreateTag().putLongArray(TARGETS, updated);
            }
            player.displayClientMessage(Component.translatable("tooltip.detonator.linked", pos.getX(), pos.getY(), pos.getZ()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static IBomb.BombReturnCode trigger(Level level, BlockPos pos) {
        if (level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof IBomb bomb) {
            return bomb.explode(level, pos);
        }
        return IBomb.BombReturnCode.ERROR_NO_BOMB;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);

        boolean success = false;
        Component message;
        if (mode == Mode.LASER) {
            HitResult hit = player.pick(500, 1, false);
            IBomb.BombReturnCode result = hit.getType() == HitResult.Type.BLOCK
                    ? trigger(level, ((BlockHitResult) hit).getBlockPos()) : IBomb.BombReturnCode.ERROR_NO_BOMB;
            success = result.wasSuccessful();
            message = Component.translatable(result.getTranslationKey());
        } else if (player.isShiftKeyDown()) {
            stack.removeTagKey(TARGETS);
            message = Component.translatable("chat.hbm.detonator.cleared");
        } else {
            long[] positions = targets(stack);
            int count = 0;
            for (long target : positions) {
                if (trigger(level, BlockPos.of(target)).wasSuccessful()) count++;
            }
            success = count > 0;
            message = positions.length == 0 ? Component.translatable("chat.detonator.no_position")
                    : Component.translatable("chat.hbm.detonator.count", count, positions.length);
        }
        player.displayClientMessage(message, true);
        level.playSound(null, player.blockPosition(), success ? ModSounds.TECH_BLEEP.get() : ModSounds.TECH_BOOP.get(),
                SoundSource.PLAYERS, 1, 1);
        return InteractionResultHolder.consume(stack);
    }
}
