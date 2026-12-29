package com.hbm.items.weapon.sedna.factory;

import com.hbm.items.armor.IPAWeaponsProvider;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import net.minecraft.world.item.ItemStack;

public final class XFactoryPA {
    private XFactoryPA() {}
    private static IPAWeaponsProvider.Melee melee(GunItem.LambdaContext ctx) {
        var provider = IPAWeaponsProvider.equipped(ctx.getPlayer());
        return provider == null ? null : provider.melee(ctx.getPlayer());
    }
    private static IPAWeaponsProvider.Ranged ranged(GunItem.LambdaContext ctx) {
        var provider = IPAWeaponsProvider.equipped(ctx.getPlayer());
        return provider == null ? null : provider.ranged(ctx.getPlayer());
    }

    public static GunConfig rangedConfig() {
        return new GunConfig().draw(0).crosshair(Crosshair.CROSS).rec(new Receiver(0)).hud()
                .pp((stack, ctx) -> {
                    var component = ranged(ctx);
                    if (component != null) component.primary(stack, ctx);
                })
                .ps((stack, ctx) -> {
                    var component = ranged(ctx);
                    if (component != null) component.secondary(stack, ctx);
                })
                .decider((stack, ctx) -> {
                    int index = ctx.configIndex;
                    var state = GunItem.getState(stack, index);
                    if (state == GunItem.GunState.DRAWING || state == GunItem.GunState.COOLDOWN) {
                        GunItem.setState(stack, index, GunItem.GunState.IDLE);
                        GunItem.setTimer(stack, index, 0);
                    }
                });
    }

    public static GunConfig meleeConfig() {
        return new GunConfig().draw(10).crosshair(Crosshair.NONE).rec(new Receiver(0)).hud()
                .pp((stack, ctx) -> { var component = melee(ctx); if (component != null) component.primary(stack, ctx); })
                .ps((stack, ctx) -> { var component = melee(ctx); if (component != null) component.secondary(stack, ctx); })
                .orchestra((stack, ctx) -> { var component = melee(ctx); if (component != null) component.tick(stack, ctx); })
                .decider((stack, ctx) -> {
                    int index = ctx.configIndex;
                    var state = GunItem.getState(stack, index);
                    if (state == GunItem.GunState.DRAWING || state == GunItem.GunState.COOLDOWN) {
                        GunItem.setState(stack, index, GunItem.GunState.IDLE);
                        GunItem.setTimer(stack, index, 0);
                        var component = melee(ctx);
                        if (state == GunItem.GunState.COOLDOWN && component != null
                                && !(component instanceof com.hbm.items.armor.ArmorNCRPAMelee)
                                && ctx.getPlayer().getMainHandItem() == stack
                                && GunItem.getLastAnim(stack, index) == GunAnimation.CYCLE && GunItem.getPrimary(stack, index))
                            component.primary(stack, ctx);
                    }
                }).anim(XFactoryPA::meleeAnimation);
    }
    private static BusAnimation meleeAnimation(ItemStack stack, GunAnimation animation) {
        if (IPAWeaponsProvider.equipped(com.hbm.main.MainRegistry.proxy.me()) instanceof com.hbm.items.armor.ArmorNCRPA) {
            return switch (animation) {
                case EQUIP -> new BusAnimation().addBus("EQUIP", new BusAnimationSequence().setPos(-1, 0, 0).addPos(0, 0, 0, 750, IType.SIN_DOWN));
                case CYCLE -> new BusAnimation()
                        .addBus("SWINGRIGHT", new BusAnimationSequence().addPos(1, 0, 0, 250, IType.SIN_DOWN).addPos(0, 0, 0, 500, IType.SIN_FULL))
                        .addBus("SWINGLEFT", new BusAnimationSequence().addPos(0, 0, 0, 500).addPos(1, 0, 0, 250, IType.SIN_DOWN).addPos(0, 0, 0, 500, IType.SIN_FULL));
                case ALT_CYCLE -> new BusAnimation()
                        .addBus("SWEEPTURN", new BusAnimationSequence().addPos(1, 0, 0, 100, IType.LINEAR).hold(350).addPos(0, 0, 0, 500, IType.LINEAR))
                        .addBus("SWEEPCUT", new BusAnimationSequence().hold(100).addPos(1, 0, 0, 250, IType.SIN_DOWN).hold(100).addPos(0, 0, 0, 500, IType.SIN_FULL));
                default -> null;
            };
        }
        return switch (animation) {
            case EQUIP -> new BusAnimation().addBus("EQUIP", new BusAnimationSequence().setPos(-1, 0, 0).addPos(0, 0, 0, 250, IType.SIN_DOWN));
            case CYCLE -> new BusAnimation()
                    .addBus("SWINGRIGHT", new BusAnimationSequence().addPos(1, 0, 0, 150, IType.SIN_DOWN).addPos(0, 0, 0, 250, IType.SIN_FULL))
                    .addBus("SWINGLEFT", new BusAnimationSequence().addPos(0, 0, 0, 300).addPos(1, 0, 0, 150, IType.SIN_DOWN).addPos(0, 0, 0, 250, IType.SIN_FULL));
            case ALT_CYCLE -> new BusAnimation()
                    .addBus("SLAPTURN", new BusAnimationSequence().addPos(1, 0, 0, 250).hold(150).addPos(0, 0, 0, 350))
                    .addBus("SLAP", new BusAnimationSequence().hold(250).addPos(1, 0, 0, 150).addPos(0, 0, 0, 350, IType.SIN_FULL));
            default -> null;
        };
    }
}
