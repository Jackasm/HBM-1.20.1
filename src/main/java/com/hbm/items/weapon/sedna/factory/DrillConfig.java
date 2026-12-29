package com.hbm.items.weapon.sedna.factory;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import net.minecraft.world.item.ItemStack;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.impl.ItemGunDrill;
import com.hbm.items.weapon.sedna.mags.MagazineDrill;

public final class DrillConfig {
    private DrillConfig() {}

    public static ItemGunDrill create() {
        // Initial tuning; motor modules supply their own fuel and capacities.
        java.util.function.Supplier<ItemGunDrill.Motor> motor = () -> new ItemGunDrill.Motor(Fluids.GASOLINE.get(), false, 10, 4000, 0);
        var config = new GunConfig()
                .dura(3000).draw(10).inspect(55).hideCrosshair(false).crosshair(Crosshair.L_CIRCUMFLEX)
                .rec(new Receiver(0).dmg(10F).delay(20).dry(30).auto(true)
                        .reloadOnEmpty(false).mag(new MagazineDrill())
                        .canFire(ItemGunDrill::canOperate).fire(ItemGunDrill::operate))
                .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
                .pr(Lego.LAMBDA_STANDARD_RELOAD)
                .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
                .anim(DrillConfig::animation).orchestra(Orchestras.ORCHESTRA_DRILL);
        return new ItemGunDrill(motor, config);
    }

    private static BusAnimation animation(ItemStack stack, GunAnimation type) {
        switch (type) {
            case EQUIP:
                return new BusAnimation().addBus("EQUIP", new BusAnimationSequence().setPos(-1, 0, 0).addPos(0, 0, 0, 750, IType.SIN_DOWN));
            case CYCLE:
                double deploy = HbmAnimations.getRelevantTransformation("DEPLOY")[0];
                double speed = HbmAnimations.getRelevantTransformation("SPEED")[0];
                double spin = HbmAnimations.getRelevantTransformation("SPIN")[0] % 360;
                return new BusAnimation()
                        .addBus("DEPLOY", new BusAnimationSequence().setPos(deploy, 0, 0).addPos(1, 0, 0, (int) (500 * (1 - deploy)), IType.SIN_FULL).hold(1000).addPos(0, 0, 0, 500, IType.SIN_FULL))
                        .addBus("SPIN", new BusAnimationSequence().setPos(spin, 0, 0).addPos(spin + 540, 0, 0, 1500).addPos(1080, 0, 0, 750 + (int) (1000 * (1D - spin / 360D)), IType.SIN_DOWN))
                        .addBus("SPEED", new BusAnimationSequence().setPos(speed, 0, 0).addPos(1, 0, 0, 500).hold(1000).addPos(0, 0, 0, 750 + (int) (1000 * (1D - spin / 360D)), IType.SIN_DOWN));
            case CYCLE_DRY:
                return new BusAnimation()
                        .addBus("DEPLOY", new BusAnimationSequence().setPos(0, 0, 0))
                        .addBus("SPIN", new BusAnimationSequence().setPos(0, 0, 0))
                        .addBus("SPEED", new BusAnimationSequence().setPos(0, 0, 0));
            case INSPECT:
                return new BusAnimation().addBus("LIFT", new BusAnimationSequence().addPos(-45, 0, 0, 500, IType.SIN_FULL).hold(1000).addPos(0, 0, 0, 500, IType.SIN_DOWN));
            default: return null;
        }
    }
}
