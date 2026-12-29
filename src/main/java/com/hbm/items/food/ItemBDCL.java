package com.hbm.items.food;

import com.hbm.sound.ModSounds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class ItemBDCL extends Item {
    public ItemBDCL(Properties properties) { super(properties); }
    // 40 старых отсчётов с пропуском каждого четвёртого после 24 занимали 34 тика.
    private static final int[] COUNTS = {40,39,38,37,36,35,34,33,32,31,30,29,28,27,26,25,24,22,21,20,18,17,16,14,13,12,10,9,8,6,5,4,2,1};
    @Override public int getUseDuration(ItemStack stack) { return COUNTS.length; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) { return ItemUtils.startUsingInstantly(level, player, hand); }
    @Override public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        int index = COUNTS.length - remaining;
        if (index >= 0 && index < COUNTS.length && COUNTS[index] >= 10 && COUNTS[index] % 5 == 0 && !level.isClientSide)
            level.playSound(null, entity.blockPosition(), ModSounds.PLAYER_GULP.get(), entity.getSoundSource(), 1F, 1F);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) level.playSound(null, entity.blockPosition(), ModSounds.PLAYER_GROAN.get(), entity.getSoundSource(), 1F, 1F);
        if (!(entity instanceof Player player) || !player.getAbilities().instabuild) stack.shrink(1);
        return stack;
    }
}
