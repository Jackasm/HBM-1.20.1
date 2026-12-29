package com.hbm.items.weapon.sedna.factory;

import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.mods.WeaponModManager;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

public class XFactory22lr {

    public static BiConsumer<ItemStack, GunItem.LambdaContext> LAMBDA_RECOIL_STAR_F = (stack, ctx) ->
            GunItem.setupRecoil(2.5F, (float) (Objects.requireNonNull(ctx.getPlayer()).getRandom().nextGaussian() * 0.5D));

    public static BiConsumer<ItemStack, GunItem.LambdaContext> LAMBDA_SMOKE_STAR_F = (stack, ctx) ->
            Lego.handleStandardSmoke(ctx.entity, stack, 3000, 0.05D, 1.1D, ctx.configIndex);

    public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_STAR_F_ANIMS = (stack, type) -> switch (type) {
        case EQUIP -> new BusAnimation()
                .addBus("EQUIP", new BusAnimationSequence().setPos(40, 0, 0).addPos(0, 0, 0, 500, IType.SIN_DOWN));
        case CYCLE -> new BusAnimation()
                .addBus("RECOIL", new BusAnimationSequence().addPos(0, 0, -.3, 60).addPos(0, 0, 0, 120, IType.SIN_UP))
                .addBus("SLIDE", new BusAnimationSequence().addPos(0, 0, -.85, 75).addPos(0, 0, 0, 90))
                .addBus("HAMMER", new BusAnimationSequence().addPos(1, 0, 0, 50).addPos(0, 0, 0, 80));
        case CYCLE_DRY -> new BusAnimation()
                .addBus("HAMMER", new BusAnimationSequence().addPos(1, 0, 0, 60).addPos(0, 0, 0, 100))
                .addBus("SLIDE", new BusAnimationSequence().hold(250).addPos(0, 0, -1, 100).hold(200).addPos(0, 0, 0, 120));
        case RELOAD -> new BusAnimation()
                .addBus("TILT", new BusAnimationSequence().addPos(-28, 0, 0, 250, IType.SIN_FULL).hold(1500).addPos(0, 0, 0, 250, IType.SIN_FULL))
                .addBus("MAG", new BusAnimationSequence().hold(250).addPos(0, -7, -1.5, 350).hold(500).addPos(0, 0, 0, 350))
                .addBus("SLIDE", new BusAnimationSequence().hold(1250).addPos(0, 0, -1, 150).hold(100).addPos(0, 0, 0, 120));
        case JAMMED -> new BusAnimation()
                .addBus("TILT", new BusAnimationSequence().addPos(-25, 0, 0, 400).hold(900).addPos(0, 0, 0, 250))
                .addBus("SLIDE", new BusAnimationSequence().hold(750).addPos(0, 0, -.7, 100).addPos(0, 0, 0, 100).addPos(0, 0, -.7, 100).addPos(0, 0, 0, 100));
        case INSPECT -> new BusAnimation()
                .addBus("TILT", new BusAnimationSequence().addPos(-25, 0, 0, 300).hold(1300).addPos(0, 0, 0, 300))
                .addBus("SLIDE", new BusAnimationSequence().hold(350).addPos(0, 0, -.6, 100).hold(1050).addPos(0, 0, 0, 100));
        default -> null;
    };

    public static Function<ItemStack, String> LAMBDA_NAME_AM180 = (stack) -> {
        if(WeaponModManager.hasUpgrade(stack, 0, WeaponModManager.SILENCER)) return stack.getDescriptionId() + "_silenced";
        return null;
    };

    public static BiConsumer<ItemStack, GunItem.LambdaContext> LAMBDA_SMOKE = (stack, ctx)
            -> Lego.handleStandardSmoke(ctx.entity, stack, 3000, 0.05D, 1.1D, 0);

    public static BiConsumer<ItemStack, GunItem.LambdaContext> LAMBDA_RECOIL_AM180 = (stack, ctx)
            -> GunItem.setupRecoil((float) (Objects.requireNonNull(ctx.getPlayer()).getRandom().nextGaussian() * 0.25), (float) (Objects.requireNonNull(ctx.getPlayer()).getRandom().nextGaussian() * 0.25));

    @SuppressWarnings("incomplete-switch")
    public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_AM180_ANIMS = (stack, type) -> switch (type) {
        case EQUIP -> new BusAnimation()
                .addBus("EQUIP", new BusAnimationSequence()
                        .addPos(45, 0, 0, 0)
                        .addPos(0, 0, 0, 500, IType.SIN_FULL));
        case CYCLE -> HBMResourceManager.getWeaponAnimation("am180", "Fire");
        case CYCLE_DRY -> HBMResourceManager.getWeaponAnimation("am180", "FireDry");
        case RELOAD -> HBMResourceManager.getWeaponAnimation("am180", "Reload");
        case JAMMED -> HBMResourceManager.getWeaponAnimation("am180", "Jammed");
        case INSPECT -> HBMResourceManager.getWeaponAnimation("am180", "Inspect");
        default -> null;
    };
}
