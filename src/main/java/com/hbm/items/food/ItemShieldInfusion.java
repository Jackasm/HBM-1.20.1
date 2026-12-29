package com.hbm.items.food;

import com.hbm.extprop.HbmPlayerProps;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class ItemShieldInfusion extends Item {

    private static final float SHIELD_CAP = 100.0F;
    private static final float INFUSION = 5.0F;

    public ItemShieldInfusion(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        var props = HbmPlayerProps.getData(player);
        if (props == null || props.getMaxShield() >= SHIELD_CAP) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            var props = HbmPlayerProps.getData(player);
            if (props != null && props.getMaxShield() < SHIELD_CAP) {
                props.setMaxShield(Math.min(SHIELD_CAP, props.getMaxShield() + INFUSION));
                props.setShield(Math.min(props.getEffectiveMaxShield(), props.getShield() + INFUSION));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
}
