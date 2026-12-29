package com.hbm.items.weapon.sedna.factory;

import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.GunB92;
import com.hbm.particle.SpentCasing;
import com.hbm.util.HBMEnums;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import static com.hbm.items.weapon.sedna.BulletConfig.*;
import static com.hbm.items.weapon.sedna.BulletConfig.BOLT_LASER;
import static com.hbm.items.weapon.sedna.BulletConfig.BOLT_NIGHTMARE;
import static com.hbm.items.weapon.sedna.BulletConfig.BOLT_WORM;
import static com.hbm.items.weapon.sedna.BulletConfig.STYLE_BLADE;
import static com.hbm.items.weapon.sedna.BulletConfig.STYLE_BOLT;
import static com.hbm.items.weapon.sedna.BulletConfig.STYLE_FLECHETTE;
import static com.hbm.items.weapon.sedna.BulletConfig.STYLE_METEOR;
import static com.hbm.items.weapon.sedna.BulletConfig.STYLE_ROCKET;
import static com.hbm.items.weapon.sedna.factory.XFactory10ga.LAMBDA_TINY_EXPLODE;
import static com.hbm.items.weapon.sedna.factory.XFactory12ga.*;
import static com.hbm.items.weapon.sedna.factory.XFactory556mm.LAMBDA_INCENDIARY;
import static com.hbm.items.weapon.sedna.factory.XFactoryCatapult.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryEnergy.LAMBDA_IR_HIT;
import static com.hbm.items.weapon.sedna.factory.XFactoryRocket.*;
import static com.hbm.util.HBMEnums.EnumCasingType.*;

public class BulletConfigRegistry {

    static float buckshotSpread = 0.035F;
    static float magnumSpread = 0.015F;
    static float pistolSpread = 0.01F;
    static float rifleSpread = 0.005F;

    public static Item ammo_standard;

    public static final BulletConfig STONE = new BulletConfig()
            .setBlackPowder(true)
            .setHeadshot(1F)
            .setSpread(0.025F)
            .setRicochetAngle(15)
            .setRenderRotations(true);

    public static final BulletConfig FLINT = new BulletConfig()
            .setBlackPowder(true)
            .setHeadshot(1F)
            .setSpread(0.01F)
            .setRicochetAngle(5)
            .setDoesPenetrate(true)
            .setDamage(1.5F)
            .setRenderRotations(true);

    public static BulletConfig IRON = new BulletConfig()
            .setBlackPowder(true).setHeadshot(1F)
            .setSpread(0F)
            .setRicochetAngle(90)
            .setRicochetCount(5)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.5F)
            .setRenderRotations(true);

    public static BulletConfig SHOT = new BulletConfig()
            .setBlackPowder(true).setHeadshot(1F)
            .setSpread(0.1F).setRicochetAngle(45)
            .setProjectiles(6, 6)
            .setDamage(1F/6F)
            .setRenderRotations(true);

    public static BulletConfig g12_bp = new BulletConfig()
        .setCasing(SHOTSHELL, 12)
        .setBlackPowder(true)
        .setProjectiles(8)
        .setDamage(0.75F/8F)
        .setSpread(buckshotSpread)
        .setRicochetAngle(15)
        .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
                .setColor(SpentCasing.COLOR_CASE_BRASS, SpentCasing.COLOR_CASE_BRASS)
                .setScale(0.75F)
                .register("12GA_BP"));

    public static BulletConfig g12_bp_magnum = new BulletConfig()
        .setCasing(SHOTSHELL, 12)
        .setBlackPowder(true)
        .setProjectiles(4)
        .setDamage(0.75F/4F)
        .setSpread(buckshotSpread)
        .setRicochetAngle(25)
        .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
                .setColor(SpentCasing.COLOR_CASE_BRASS, SpentCasing.COLOR_CASE_BRASS)
                .setScale(0.75F)
                .register("12GA_BP_MAGNUM"));

    public static BulletConfig g12_bp_slug = new BulletConfig()
        .setCasing(SHOTSHELL, 12)
        .setBlackPowder(true)
        .setDamage(0.75F)
        .setSpread(0.01F)
        .setRicochetAngle(5)
        .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
                .setColor(SpentCasing.COLOR_CASE_BRASS, SpentCasing.COLOR_CASE_BRASS)
                .setScale(0.75F)
                .register("12GA_BP_SLUG"));

    public static BulletConfig g12 = new BulletConfig()
        .setCasing(BUCKSHOT, 6)
        .setProjectiles(8)
        .setDamage(1F/8F)
        .setSpread(buckshotSpread)
        .setRicochetAngle(15)
        .setThresholdNegation(2F)
        .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
                .setColor(0xB52B2B, SpentCasing.COLOR_CASE_BRASS)
                .setScale(0.75F)
                .register("12GA"));

    public static BulletConfig g12_slug = new BulletConfig()
            .setCasing(BUCKSHOT, 6)
            .setHeadshot(1.5F)
            .setSpread(0.0F)
            .setRicochetAngle(25)
            .setThresholdNegation(4F)
            .setArmorPiercing(0.15F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0x393939, SpentCasing.COLOR_CASE_BRASS)
            .setScale(0.75F)
            .register("12GA_SLUG"));

    public static BulletConfig g12_flechette = new BulletConfig()
            .setCasing(BUCKSHOT, 6)
            .setProjectiles(8)
            .setDamage(1F/8F)
            .setThresholdNegation(5F)
            .setArmorPiercing(0.2F)
            .setSpread(0.025F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0x3C80F0, SpentCasing.COLOR_CASE_BRASS)
            .setScale(0.75F)
            .register("12GA_FLECHETTE"));

    public static BulletConfig g12_magnum = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 6)
            .setProjectiles(4)
            .setDamage(2F/4F)
            .setSpread(magnumSpread)
            .setRicochetAngle(15)
            .setThresholdNegation(4F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0x278400, SpentCasing.COLOR_CASE_12GA)
            .setScale(0.75F)
            .register("12GA_MAGNUM"));

    public static BulletConfig g12_explosive = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 6)
            .setDamage(2.5F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE)
            .setSpread(0F)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0xDA4127, SpentCasing.COLOR_CASE_12GA)
            .setScale(0.75F)
            .register("12GA_EXPLOSIVE"));

    public static BulletConfig g12_phosphorus = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 6)
            .setProjectiles(8)
            .setDamage(1F/8F)
            .setSpread(magnumSpread)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0x910001, SpentCasing.COLOR_CASE_12GA)
            .setScale(0.75F)
            .register("12GA_PHOSPHORUS"))
            .setOnImpact(XFactory12ga.LAMBDA_INC);

    public static BulletConfig g12_equestrian_bj = new BulletConfig()
            .setDamage(0F)
            .setOnImpact(LAMBDA_BOAT)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0xB52B2B, SpentCasing.COLOR_CASE_EQUESTRIAN)
            .setScale(0.75F)
            .register("12gaEquestrianBJ"));

    public static BulletConfig g12_equestrian_tkr = new BulletConfig()
            .setDamage(0F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0xB52B2B, SpentCasing.COLOR_CASE_EQUESTRIAN)
            .setScale(0.75F)
            .register("12gaEquestrianTKR"));

    public static BulletConfig g12_shredder =  g12.clone()
            .setRicochetAngle(90)
            .setRicochetCount(3)
            .setVel(0.5F)
            .setLife(50)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setRenderRotations(false)
            .setLife(5)
            .setDamage(g12.damageMult * g12.projectilesMax)
            .setOnBeamImpact(LAMBDA_SHREDDER_IMPACT)
            .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);

    public static BulletConfig g12_shredder_slug = g12_slug.clone()
            .setRicochetAngle(90)
            .setRicochetCount(3)
            .setVel(0.5F)
            .setLife(50)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setRenderRotations(false)
            .setLife(5)
            .setDamage(g12_slug.damageMult * g12_slug.projectilesMax)
            .setOnBeamImpact(LAMBDA_SHREDDER_IMPACT)
            .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);

    public static BulletConfig g12_shredder_flechette = g12_flechette.clone()
            .setRicochetAngle(90)
            .setRicochetCount(3)
            .setVel(0.5F)
            .setLife(50)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setRenderRotations(false)
            .setLife(5)
            .setDamage(g12_flechette.damageMult * g12_flechette.projectilesMax)
            .setOnBeamImpact(LAMBDA_SHREDDER_IMPACT)
            .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);

    public static BulletConfig g12_shredder_magnum = g12_magnum.clone()
            .setRicochetAngle(90)
            .setRicochetCount(3)
            .setVel(0.5F)
            .setLife(50)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setRenderRotations(false)
            .setLife(5)
            .setDamage(g12_magnum.damageMult * g12_magnum.projectilesMax)
            .setOnBeamImpact(LAMBDA_SHREDDER_IMPACT)
            .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);

    public static BulletConfig g12_shredder_explosive = g12_explosive.clone()
            .setRicochetAngle(90)
            .setRicochetCount(3)
            .setVel(0.5F)
            .setLife(50)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setRenderRotations(false)
            .setLife(5)
            .setDamage(g12_explosive.damageMult * g12_explosive.projectilesMax)
            .setOnBeamImpact(LAMBDA_SHREDDER_IMPACT)
            .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);

    public static BulletConfig g12_shredder_phosphorus = g12_phosphorus.clone()
            .setRicochetAngle(90)
            .setRicochetCount(3)
            .setVel(0.5F)
            .setLife(50)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setRenderRotations(false)
            .setLife(5)
            .setDamage(g12_phosphorus.damageMult * g12_phosphorus.projectilesMax)
            .setOnBeamImpact(LAMBDA_SHREDDER_IMPACT)
            .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);

    public static BulletConfig g10 = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 4)
            .setProjectiles(10)
            .setDamage(1F/10F)
            .setSpread(buckshotSpread)
            .setRicochetAngle(15)
            .setThresholdNegation(5F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0xB52B2B, SpentCasing.COLOR_CASE_12GA)
            .setScale(1F)
            .register("10GA"));

    public static BulletConfig g10_shrapnel = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 4)
            .setProjectiles(10)
            .setDamage(1F/10F)
            .setSpread(buckshotSpread)
            .setRicochetAngle(90)
            .setRicochetCount(15)
            .setThresholdNegation(5F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0xE5DD00, SpentCasing.COLOR_CASE_12GA)
            .setScale(1F)
            .register("10GAShrapnel"));

    public static BulletConfig g10_du = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 4)
            .setProjectiles(10)
            .setDamage(1F/4F)
            .setSpread(buckshotSpread)
            .setRicochetAngle(15)
            .setThresholdNegation(10F)
            .setArmorPiercing(0.2F)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0x538D53, SpentCasing.COLOR_CASE_12GA)
            .setScale(1F)
            .register("10GADU"));

    public static BulletConfig g10_slug = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 4)
            .setRicochetAngle(15)
            .setThresholdNegation(10F)
            .setArmorPiercing(0.1F)
            .setDoesPenetrate(true)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0x808080, SpentCasing.COLOR_CASE_12GA)
            .setScale(1F)
            .register("10GASlug"));

    public static BulletConfig g10_explosive = new BulletConfig()
            .setCasing(BUCKSHOT_ADVANCED, 4)
            .setWear(3F)
            .setProjectiles(10)
            .setDamage(1F/4F)
            .setSpread(buckshotSpread)
            .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN)
            .setColor(0xFAC943, SpentCasing.COLOR_CASE_12GA)
            .setScale(1F)
            .register("10GAEXP"))
            .setOnImpact(LAMBDA_TINY_EXPLODE);

    public static BulletConfig p9_sp = new BulletConfig()
            .setCasing(SMALL, 12)
            .setDamage(1.0F)
            .setSpread(pistolSpread)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
            .setColor(SpentCasing.COLOR_CASE_BRASS)
            .setScale(1F, 1F, 0.75F)
            .register("P9_SP"));

    public static BulletConfig p9_fmj = new BulletConfig()
            .setCasing(SMALL, 12)
            .setDamage(0.8F)
            .setThresholdNegation(2F)
            .setArmorPiercing(0.1F)
            .setSpread(pistolSpread)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(1F, 1F, 0.75F)
                    .register("P9_FMJ"));

    public static BulletConfig p9_jhp = new BulletConfig()
            .setCasing(SMALL, 12)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(pistolSpread)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(1F, 1F, 0.75F)
                    .register("P9_JHP"));

    public static BulletConfig p9_ap = new BulletConfig()
            .setCasing(SMALL_STEEL, 12)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setThresholdNegation(5F)
            .setArmorPiercing(0.15F)
            .setSpread(pistolSpread * 0.8F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(1F, 1F, 0.75F)
                    .register("P9_AP"));

    public static BulletConfig p22_sp = new BulletConfig()
            .setCasing(SMALL, 24)
            .setKnockback(0F)
            .setDamage(1.0F)
            .setSpread(pistolSpread * 0.5F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.5F)
                    .register("p22"));

    public static BulletConfig p22_fmj = new BulletConfig()
            .setCasing(SMALL, 24)
            .setKnockback(0F)
            .setDamage(0.8F)
            .setThresholdNegation(1F)
            .setArmorPiercing(0.1F)
            .setSpread(pistolSpread * 0.5F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.5F)
                    .register("p22fmj"));

    public static BulletConfig p22_jhp = new BulletConfig()
            .setCasing(SMALL, 24)
            .setKnockback(0F)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(pistolSpread * 0.5F)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.5F)
                    .register("p22jhp"));

    public static BulletConfig p22_ap = new BulletConfig()
            .setCasing(SMALL_STEEL, 24)
            .setKnockback(0F)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setThresholdNegation(2.5F)
            .setArmorPiercing(0.15F)
            .setSpread(pistolSpread * 0.5F * 0.8F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(0.5F)
                    .register("p22ap"));

    public static BulletConfig m357_bp = new BulletConfig()
            .setCasing(SMALL, 16)
            .setBlackPowder(true)
            .setDamage(0.75F)
            .setSpread(pistolSpread * 0.6F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.7F)
                    .register("M357_BP"));

    public static BulletConfig m357_sp = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDamage(1.0F)
            .setSpread(pistolSpread * 0.6F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.7F)
                    .register("M357_SP"));

    public static BulletConfig m357_fmj = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDamage(0.8F)
            .setThresholdNegation(2F)
            .setArmorPiercing(0.1F)
            .setSpread(pistolSpread * 0.6F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.7F)
                    .register("M357_FMJ"));

    public static BulletConfig m357_jhp = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(pistolSpread * 0.6F)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.7F)
                    .register("M357_JHP"));

    public static BulletConfig m357_ap = new BulletConfig()
            .setCasing(SMALL_STEEL, 8)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setThresholdNegation(5F)
            .setArmorPiercing(0.15F)
            .setSpread(pistolSpread * 0.6F * 0.8F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(0.7F)
                    .register("M357_AP"));

    public static BulletConfig m357_express = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDoesPenetrate(true)
            .setDamage(1.5F)
            .setThresholdNegation(2F)
            .setArmorPiercing(0.1F)
            .setWear(1.5F)
            .setSpread(pistolSpread * 0.6F * 0.9F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.7F)
                    .register("M357_EXPRESS"));

    public static BulletConfig m44_bp = new BulletConfig()
            .setCasing(SMALL, 12)
            .setBlackPowder(true)
            .setDamage(0.75F)
            .setSpread(pistolSpread * 0.7F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("m44bp"));

    public static BulletConfig m44_sp = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDamage(1.0F)
            .setSpread(pistolSpread * 0.7F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("m44"));

    public static BulletConfig m44_fmj = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDamage(0.8F)
            .setThresholdNegation(3F)
            .setArmorPiercing(0.1F)
            .setSpread(pistolSpread * 0.7F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("m44fmj"));

    public static BulletConfig m44_jhp = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(pistolSpread * 0.7F)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("m44jhp"));

    public static BulletConfig m44_ap = new BulletConfig()
            .setCasing(SMALL_STEEL, 6)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setThresholdNegation(7.5F)
            .setArmorPiercing(0.15F)
            .setSpread(pistolSpread * 0.7F * 0.8F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(0.8F)
                    .register("m44ap"));

    public static BulletConfig m44_express = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDoesPenetrate(true)
            .setDamage(1.5F)
            .setThresholdNegation(3F)
            .setArmorPiercing(0.1F)
            .setWear(1.5F)
            .setSpread(pistolSpread * 0.7F * 0.9F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
            .setColor(SpentCasing.COLOR_CASE_BRASS)
            .setScale(0.8F)
            .register("m44express")
    );

    public static BulletConfig bmg50_sp = new BulletConfig()
            .setCasing(LARGE, 12)
            .setDamage(1.0F)
            .setSpread(pistolSpread * 0.3F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(1.5F)
                    .register("bmg50"));

    public static BulletConfig bmg50_fmj = new BulletConfig()
            .setCasing(LARGE, 12)
            .setDamage(0.8F)
            .setThresholdNegation(7F)
            .setArmorPiercing(0.1F)
            .setSpread(pistolSpread * 0.3F)
            .setRicochetAngle(5)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(1.5F)
                    .register("bmg50fmj"));

    public static BulletConfig bmg50_jhp = new BulletConfig()
            .setCasing(LARGE, 12)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(pistolSpread * 0.3F)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(1.5F)
                    .register("bmg50jhp"));

    public static BulletConfig bmg50_ap = new BulletConfig()
            .setCasing(LARGE_STEEL, 12)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setThresholdNegation(17.5F)
            .setArmorPiercing(0.15F)
            .setSpread(pistolSpread * 0.3F * 0.8F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(1.5F)
                    .register("bmg50ap"));

    public static BulletConfig bmg50_du = new BulletConfig()
            .setCasing(LARGE_STEEL, 12)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.5F)
            .setThresholdNegation(21F)
            .setArmorPiercing(0.25F)
            .setSpread(pistolSpread * 0.3F * 0.8F)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(1.5F)
                    .register("bmg50du"));

    public static BulletConfig bmg50_he = new BulletConfig()
            .setCasing(LARGE_STEEL, 12)
            .setWear(3F)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE)
            .setSpread(pistolSpread * 0.3F)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(1.5F)
                    .register("bmg50he"));

    public static BulletConfig bmg50_sm = new BulletConfig()
            .setCasing(LARGE_STEEL, 6)
            .setWear(10F)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(2.5F)
            .setThresholdNegation(30F)
            .setArmorPiercing(0.35F)
            .setSpread(pistolSpread * 0.3F * 0.7F)
            .setRicochetAngle(2)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(1.5F)
                    .register("bmg50sm"));

    public static BulletConfig r556_sp = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDamage(1.0F)
            .setSpread(rifleSpread)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("r556"));

    public static BulletConfig r556_fmj = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDamage(0.8F)
            .setThresholdNegation(4F)
            .setArmorPiercing(0.1F)
            .setSpread(rifleSpread)
            .setRicochetAngle(3)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("r556fmj"));

    public static BulletConfig r556_jhp = new BulletConfig()
            .setCasing(SMALL, 8)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(rifleSpread)
            .setRicochetAngle(15)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(0.8F)
                    .register("r556jhp"));

    public static BulletConfig r556_ap = new BulletConfig()
            .setCasing(SMALL_STEEL, 8)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setThresholdNegation(10F)
            .setArmorPiercing(0.15F)
            .setSpread(rifleSpread * 0.8F)
            .setRicochetAngle(2)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(SpentCasing.COLOR_CASE_44)
                    .setScale(0.8F)
                    .register("r556ap"));

    public static BulletConfig r556_inc_sp = r556_sp.clone()
            .setOnImpact(LAMBDA_INCENDIARY)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(0xFF4500)
                    .setScale(0.8F)
                    .register("r556inc"));

    public static BulletConfig r556_inc_fmj = r556_fmj.clone()
            .setOnImpact(LAMBDA_INCENDIARY)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(0xFF4500)
                    .setScale(0.8F)
                    .register("r556incfmj"));

    public static BulletConfig r556_inc_jhp = r556_jhp.clone()
            .setOnImpact(LAMBDA_INCENDIARY)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(0xFF4500)
                    .setScale(0.8F)
                    .register("r556incjhp"));

    public static BulletConfig r556_inc_ap = r556_ap.clone()
            .setOnImpact(LAMBDA_INCENDIARY)
            .setCasing(new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
                    .setColor(0xDA4127)
                    .setScale(0.8F)
                    .register("r556incap"));

    public static BulletConfig b75 = new BulletConfig()
            .setCasing(LARGE, 2)
            .setDamage(1.0F)
            .setSpread(0.05F)
            .setRicochetAngle(45)
            .setVel(0.5F)
            .setWear(2F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(2F, 2F, 1.5F)
                    .register("b75"))
            .setOnImpact(XFactory75Bolt.LAMBDA_TINY_EXPLODE);

    public static BulletConfig b75_inc = new BulletConfig()
            .setCasing(LARGE, 2)
            .setDamage(0.8F)
            .setArmorPiercing(0.1F)
            .setSpread(0.05F)
            .setRicochetAngle(45)
            .setGrav(0.05F)
            .setWear(2F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(2F, 2F, 1.5F)
                    .register("b75inc"))
            .setOnImpact(XFactory75Bolt.LAMBDA_INC);

    public static BulletConfig b75_exp = new BulletConfig()
            .setCasing(LARGE, 2)
            .setDamage(1.5F)
            .setArmorPiercing(-0.25F)
            .setSpread(0.05F)
            .setRicochetAngle(45)
            .setVel(0.5F)
            .setWear(3F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS)
                    .setScale(2F, 2F, 1.5F)
                    .register("b75exp"))
            .setOnImpact(XFactory75Bolt.LAMBDA_STANDARD_EXPLODE);

    public static final SpentCasing CASING_762 = new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
            .setColor(SpentCasing.COLOR_CASE_BRASS, SpentCasing.COLOR_CASE_BRASS)
            .setScale(0.6F);

    public static BulletConfig r762_sp = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDamage(0.75F)
            .setSpread(0.01F)
            .setRicochetAngle(25)
            .setThresholdNegation(3F)
            .setCasing(CASING_762.clone().register("r762"));

    public static BulletConfig r762_fmj = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDamage(0.8F)
            .setSpread(0.01F)
            .setRicochetAngle(25)
            .setThresholdNegation(5F)
            .setArmorPiercing(0.1F)
            .setCasing(CASING_762.clone().register("r762fmj"));

    public static BulletConfig r762_jhp = new BulletConfig()
            .setCasing(SMALL, 6)
            .setDamage(1.5F)
            .setHeadshot(1.5F)
            .setSpread(0.01F)
            .setRicochetAngle(25)
            .setArmorPiercing(-0.25F)
            .setCasing(CASING_762.clone().register("r762jhp"));

    public static BulletConfig r762_ap = new BulletConfig()
            .setCasing(SMALL_STEEL, 6)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.25F)
            .setSpread(0.01F)
            .setRicochetAngle(25)
            .setThresholdNegation(12.5F)
            .setArmorPiercing(0.15F)
            .setCasing(CASING_762.clone()
                    .setColor(SpentCasing.COLOR_CASE_44, SpentCasing.COLOR_CASE_BRASS)
                    .register("r762ap"));

    public static BulletConfig r762_du = new BulletConfig()
            .setCasing(SMALL_STEEL, 6)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setDamage(1.5F)
            .setSpread(0.01F)
            .setRicochetAngle(25)
            .setThresholdNegation(15F)
            .setArmorPiercing(0.25F)
            .setCasing(CASING_762.clone()
                    .setColor(SpentCasing.COLOR_CASE_44, SpentCasing.COLOR_CASE_BRASS)
                    .register("r762du"));

    public static BulletConfig r762_he = new BulletConfig()
            .setCasing(SMALL_STEEL, 6)
            .setWear(3F)
            .setDamage(1.75F)
            .setSpread(0.01F)
            .setRicochetAngle(25)
            .setOnImpact(XFactory762mm.LAMBDA_TINY_EXPLODE)
            .setCasing(CASING_762.clone()
                    .setColor(SpentCasing.COLOR_CASE_44, SpentCasing.COLOR_CASE_BRASS)
                    .register("r762he"));

    public static BulletConfig energy_lacunae = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4 * 40)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setReloadCount(40)
            .setSpread(0.0F)
            .setLife(5)
            .setRenderRotations(false)
            .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    public static BulletConfig energy_lacunae_overcharge = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4 * 40)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setReloadCount(40)
            .setSpread(0.0F)
            .setLife(5)
            .setRenderRotations(false)
            .setDoesPenetrate(true)
            .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    public static BulletConfig energy_lacunae_ir = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4 * 40)
            .setupDamageClass(BulletConfig.DamageClass.FIRE)
            .setBeam()
            .setReloadCount(40)
            .setSpread(0.0F)
            .setLife(5)
            .setRenderRotations(false)
            .setOnBeamImpact(LAMBDA_IR_HIT);

    public static BulletConfig p35800 = new BulletConfig()
            .setArmorPiercing(0.5F).setThresholdNegation(50F).setBeam().setSpread(0.0F).setLife(3).setRenderRotations(false)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
            .setColor(0xCEB78E).register("35-800"))
            .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    public static BulletConfig p35800_bl = new BulletConfig()
            .setArmorPiercing(0.5F).setThresholdNegation(50F).setBeam().setSpread(0.0F).setLife(3).setRenderRotations(false)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
            .setColor(0xCEB78E).register("35-800"))
            .setOnBeamImpact(XFactory35800.LAMBDA_BLACK_IMPACT);

    public static BulletConfig energy_las = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4)
            .setupDamageClass(BulletConfig.DamageClass.LASER)
            .setBeam()
            .setSpread(0.0F)
            .setLife(5)
            .setRenderRotations(false)
            .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    public static BulletConfig energy_las_overcharge = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4)
            .setupDamageClass(BulletConfig.DamageClass.LASER).setBeam()
            .setSpread(0.0F).setLife(5).setRenderRotations(false)
            .setDoesPenetrate(true)
            .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    public static BulletConfig energy_las_ir = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4)
            .setupDamageClass(BulletConfig.DamageClass.FIRE).setBeam()
            .setSpread(0.0F).setLife(5).setRenderRotations(false)
            .setDoesPenetrate(true)
            .setOnBeamImpact(LAMBDA_IR_HIT);

    public static BulletConfig energy_emerald = energy_las.clone()
            .setArmorPiercing(0.5F)
            .setThresholdNegation(10F);
    public static BulletConfig energy_emerald_overcharge = energy_las_overcharge.clone()
            .setArmorPiercing(0.5F)
            .setThresholdNegation(15F);
    public static BulletConfig energy_emerald_ir = energy_las_ir.clone()
            .setArmorPiercing(0.5F)
            .setThresholdNegation(10F);

    public static BulletConfig energy_tesla = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4)
            .setupDamageClass(BulletConfig.DamageClass.ELECTRIC).setBeam()
            .setSpread(0.0F).setLife(5).setRenderRotations(false).setDoesPenetrate(true)
            .setOnBeamImpact(XFactoryEnergy.LAMBDA_LIGHTNING_HIT);

    public static BulletConfig energy_tesla_overcharge = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4)
            .setupDamageClass(BulletConfig.DamageClass.ELECTRIC).setBeam()
            .setSpread(0.0F).setLife(5).setRenderRotations(false).setDoesPenetrate(true)
            .setDamage(1.5F).setOnBeamImpact(XFactoryEnergy.LAMBDA_LIGHTNING_HIT);

    public static BulletConfig energy_tesla_ir = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 4)
            .setupDamageClass(BulletConfig.DamageClass.ELECTRIC).setBeam().setSpread(0.0F).setLife(5).setRenderRotations(false)
            .setDamage(0.8F).setOnBeamImpact(XFactoryEnergy.LAMBDA_LIGHTNING_SPLIT);

    public static BulletConfig energy_tesla_ir_sub = new BulletConfig()
            .setupDamageClass(BulletConfig.DamageClass.ELECTRIC).setBeam()
            .setSpread(0.0F).setLife(3).setWear(3F).setRenderRotations(false).setDoesPenetrate(true)
            .setDamage(0.5F).setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    public static BulletConfig g26_flare = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4).setLife(100).setVel(2F).setGrav(0.015D)
            .setRenderRotations(false).setOnImpact(XFactory40mm.LAMBDA_STANDARD_IGNITE)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0x9E1616).setScale(2F)
            .register("g26Flare"));

    public static BulletConfig g26_flare_supply = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4).setLife(100).setVel(2F).setGrav(0.015D)
            .setRenderRotations(false).setOnImpact(XFactory40mm.LAMBDA_STANDARD_IGNITE)
            .setOnUpdate(XFactory40mm.LAMBDA_SPAWN_C130_SUPPLIESS).setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0x3C80F0).setScale(2F)
            .register("g26FlareSupply"));

    public static BulletConfig g26_flare_weapon = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4).setLife(100).setVel(2F).setGrav(0.015D)
            .setRenderRotations(false).setOnImpact(XFactory40mm.LAMBDA_STANDARD_IGNITE).setOnUpdate(XFactory40mm.LAMBDA_SPAWN_C130_WEAPONS)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0x278400).setScale(2F)
            .register("g26FlareWeapon"));

    public static BulletConfig g40_base = new BulletConfig()
            .setLife(200).setVel(2F)
            .setGrav(0.035D);

    public static BulletConfig g40_he = g40_base.clone()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4)
            .setOnImpact(XFactory40mm.LAMBDA_STANDARD_EXPLODE).setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
            .setColor(0x777777).setScale(2, 2F, 1.5F)
            .register("g40"));

    public static BulletConfig g40_heat = g40_base.clone()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4)
            .setOnImpact(XFactory40mm.LAMBDA_STANDARD_EXPLODE_HEAT).setDamage(0.5F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0x5E6854).setScale(2, 2F, 1.5F)
            .register("g40heat"));

    public static BulletConfig g40_demo = g40_base.clone()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4)
            .setOnImpact(XFactory40mm.LAMBDA_STANDARD_EXPLODE_DEMO).setDamage(0.75F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0xE30000).setScale(2, 2F, 1.5F)
            .register("g40demo"));

    public static BulletConfig g40_inc = g40_base.clone()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4)
            .setOnImpact(XFactory40mm.LAMBDA_STANDARD_EXPLODE_INC).setDamage(0.75F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0xE86F20).setScale(2, 2F, 1.5F)
            .register("g40inc"));

    public static BulletConfig g40_phosphorus = g40_base.clone()
            .setCasing(HBMEnums.EnumCasingType.LARGE, 4)
            .setOnImpact(XFactory40mm.LAMBDA_STANDARD_EXPLODE_PHOSPHORUS).setDamage(0.75F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(0xC8C8C8).setScale(2, 2F, 1.5F)
            .register("g40phos"));


    static SpentCasing casing9 = new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(SpentCasing.COLOR_CASE_BRASS).setScale(1F, 1F, 0.75F);

    public static BulletConfig p45_sp = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.SMALL, 8)
            .setCasing(casing9.clone().register("p45"));

    public static BulletConfig p45_fmj = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.SMALL, 8)
            .setDamage(0.8F).setThresholdNegation(2F).setArmorPiercing(0.1F)
            .setCasing(casing9.clone().register("p45fmj"));

    public static BulletConfig p45_jhp = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.SMALL, 8)
            .setDamage(1.5F).setHeadshot(1.5F).setArmorPiercing(-0.25F)
            .setCasing(casing9.clone().register("p45jhp"));

    public static BulletConfig p45_ap = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.SMALL_STEEL, 8).setDoesPenetrate(true)
            .setDamageFalloffByPen(false).setDamage(1.25F).setThresholdNegation(5F).setArmorPiercing(0.15F)
            .setCasing(casing9.clone().setColor(SpentCasing.COLOR_CASE_44).register("p45ap"));

    public static BulletConfig p45_du = new BulletConfig()
            .setCasing(HBMEnums.EnumCasingType.SMALL_STEEL, 8).setDoesPenetrate(true)
            .setDamageFalloffByPen(false).setDamage(2.5F).setThresholdNegation(15F).setArmorPiercing(0.25F)
            .setCasing(casing9.clone().setColor(SpentCasing.COLOR_CASE_44).register("p45du"));

    public static BulletConfig tau_uranium = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 16)
            .setupDamageClass(BulletConfig.DamageClass.SUBATOMIC).setBeam().setLife(5)
            .setRenderRotations(false).setDoesPenetrate(true).setDamageFalloffByPen(false)
            .setOnBeamImpact(XFactoryAccelerator.LAMBDA_BEAM_HIT);

    public static BulletConfig tau_uranium_charge = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 16)
            .setupDamageClass(BulletConfig.DamageClass.SUBATOMIC).setBeam().setLife(5)
            .setRenderRotations(false).setDoesPenetrate(true).setDamageFalloffByPen(false).setSpectral(true)
            .setOnBeamImpact(XFactoryAccelerator.LAMBDA_BEAM_HIT);

    public static BulletConfig coil_tungsten = new BulletConfig()
            .setVel(7.5F).setLife(50)
            .setDoesPenetrate(true).setDamageFalloffByPen(false).setSpectral(true)
            .setOnUpdate(XFactoryAccelerator.LAMBDA_UPDATE_TUNGSTEN);

    public static BulletConfig coil_ferrouranium = new BulletConfig()
            .setVel(7.5F).setLife(50)
            .setDoesPenetrate(true).setDamageFalloffByPen(false).setSpectral(true)
            .setOnUpdate(XFactoryAccelerator.LAMBDA_UPDATE_FERRO);

    public static BulletConfig ni4ni_arc = new BulletConfig()
            .setupDamageClass(BulletConfig.DamageClass.PHYSICAL)
            .setBeam().setLife(5).setThresholdNegation(10F).setArmorPiercing(0.2F)
            .setRenderRotations(false).setDoesPenetrate(false)
            .setOnBeamImpact(XFactoryAccelerator.LAMBDA_BEAM_HIT);

    public static BulletConfig flame_diesel = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 500)
            .setupDamageClass(BulletConfig.DamageClass.FIRE).setLife(100).setVel(1F).setGrav(0.02D)
            .setReloadCount(500).setSelfDamageDelay(20).setKnockback(0F)
            .setOnUpdate(XFactoryFlamer.LAMBDA_FIRE).setOnRicochet(XFactoryFlamer.LAMBDA_LINGER_DIESEL);

    public static BulletConfig flame_gas = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 500)
            .setupDamageClass(BulletConfig.DamageClass.FIRE).setLife(10).setSpread(0.05F).setVel(1F).setGrav(0.0D)
            .setReloadCount(500).setSelfDamageDelay(20).setKnockback(0F)
            .setOnUpdate(XFactoryFlamer.LAMBDA_FIRE).setOnRicochet(XFactoryFlamer.LAMBDA_LINGER_GAS);

    public static BulletConfig flame_napalm = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 500)
            .setupDamageClass(BulletConfig.DamageClass.FIRE).setLife(200).setVel(1F).setGrav(0.02D)
            .setReloadCount(500).setSelfDamageDelay(20).setKnockback(0F)
            .setOnUpdate(XFactoryFlamer.LAMBDA_FIRE).setOnRicochet(XFactoryFlamer.LAMBDA_LINGER_NAPALM);

    public static BulletConfig flame_balefire = new BulletConfig()
            .setCasing(ItemStack.EMPTY, 500)
            .setupDamageClass(BulletConfig.DamageClass.FIRE).setLife(200).setVel(1F).setGrav(0.02D)
            .setReloadCount(500).setSelfDamageDelay(20).setKnockback(0F)
            .setOnUpdate(XFactoryFlamer.LAMBDA_BALEFIRE).setOnRicochet(XFactoryFlamer.LAMBDA_LINGER_BALEFIRE);

    public static BulletConfig flame_topaz_diesel = flame_diesel.clone().setProjectiles(2).setSpread(0.05F).setLife(60).setGrav(0.0D);
    public static BulletConfig flame_topaz_gas = flame_gas.clone().setProjectiles(2).setSpread(0.05F);
    public static BulletConfig flame_topaz_napalm = flame_napalm.clone().setProjectiles(2).setSpread(0.05F).setLife(60).setGrav(0.0D);
    public static BulletConfig flame_topaz_balefire = flame_balefire.clone().setProjectiles(2).setSpread(0.05F).setLife(60).setGrav(0.0D);

    public static BulletConfig flame_daybreaker_diesel = flame_diesel.clone().setLife(200).setVel(2F).setGrav(0.035D)
				.setOnImpact((bullet, mop) -> { Lego.standardExplode(bullet, mop, 5F); XFactoryFlamer.spawnFire(bullet, mop, 6F, 2F, 200, EntityFireLingering.TYPE_DIESEL); bullet.discard(); });
    public static BulletConfig flame_daybreaker_gas = flame_gas.clone().setLife(200).setVel(2F).setGrav(0.035D)
				.setOnImpact((bullet, mop) -> { Lego.standardExplode(bullet, mop, 5F); bullet.discard(); });
    public static BulletConfig flame_daybreaker_napalm = flame_napalm.clone().setLife(200).setVel(2F).setGrav(0.035D)
				.setOnImpact((bullet, mop) -> { Lego.standardExplode(bullet, mop, 7.5F); XFactoryFlamer.spawnFire(bullet, mop, 6F, 2F, 300, EntityFireLingering.TYPE_DIESEL); bullet.discard(); });
    public static BulletConfig flame_daybreaker_balefire = flame_balefire.clone().setLife(200).setVel(2F).setGrav(0.035D)
				.setOnImpact((bullet, mop) -> { Lego.standardExplode(bullet, mop, 5F); XFactoryFlamer.spawnFire(bullet, mop, 7.5F, 2.5F, 400, EntityFireLingering.TYPE_BALEFIRE); bullet.discard(); });

    public static BulletConfig rocket_rpzb_he = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE);

    public static BulletConfig rocket_rpzb_heat = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.5F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_HEAT);

    public static BulletConfig rocket_rpzb_demo = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_DEMO);

    public static BulletConfig rocket_rpzb_inc = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_INC);

    public static BulletConfig rocket_rpzb_phosphorus = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_PHOSPHORUS);

    public static BulletConfig rocket_qd_he = new BulletConfig()
            .setLife(400)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STEERING_ACCELERATE)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE);

    public static BulletConfig rocket_qd_heat = new BulletConfig()
            .setLife(400)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STEERING_ACCELERATE)
            .setDamage(0.5F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_HEAT);

    public static BulletConfig rocket_qd_demo = new BulletConfig()
            .setLife(400)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STEERING_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_DEMO);

    public static BulletConfig rocket_qd_inc = new BulletConfig()
            .setLife(400)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STEERING_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_INC);

    public static BulletConfig rocket_qd_phosphorus = new BulletConfig()
            .setLife(400)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STEERING_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_PHOSPHORUS);

    public static BulletConfig rocket_ml_he = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE);

    public static BulletConfig rocket_ml_heat = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.5F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_HEAT);

    public static BulletConfig rocket_ml_demo = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_DEMO);

    public static BulletConfig rocket_ml_inc = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_INC);

    public static BulletConfig rocket_ml_phosphorus = new BulletConfig()
            .setLife(300)
            .setSelfDamageDelay(10)
            .setVel(0.01F)
            .setGrav(0D)
            .setOnEntityHit(null)
            .setOnRicochet(null)
            .setOnUpdate(XFactoryRocket.LAMBDA_STANDARD_ACCELERATE)
            .setDamage(0.75F)
            .setOnImpact(LAMBDA_STANDARD_EXPLODE_PHOSPHORUS);

    public static final BulletConfig rocket_ncrpa_steer_he = rocket_rpzb_he.clone()
            .setLife(400).setOnUpdate(XFactoryRocket.LAMBDA_NCR_ACCELERATE);

    public static final BulletConfig rocket_ncrpa_steer_heat = rocket_rpzb_heat.clone()
            .setLife(400).setOnUpdate(XFactoryRocket.LAMBDA_NCR_ACCELERATE);

    public static final BulletConfig rocket_ncrpa_steer_demo = rocket_rpzb_demo.clone()
            .setLife(400).setOnUpdate(XFactoryRocket.LAMBDA_NCR_ACCELERATE);

    public static final BulletConfig rocket_ncrpa_steer_inc = rocket_rpzb_inc.clone()
            .setLife(400).setOnUpdate(XFactoryRocket.LAMBDA_NCR_ACCELERATE);

    public static final BulletConfig rocket_ncrpa_steer_phosphorus = rocket_rpzb_phosphorus.clone()
            .setLife(400).setOnUpdate(XFactoryRocket.LAMBDA_NCR_ACCELERATE);

    public static BulletConfig nuke_standard = new BulletConfig()
            .setLife(300).setVel(3F)
            .setGrav(0.025F)
            .setOnImpact(LAMBDA_NUKE_STANDARD);

    public static BulletConfig nuke_demo = new BulletConfig()
            .setLife(300).setVel(3F)
            .setGrav(0.025F)
            .setOnImpact(LAMBDA_NUKE_DEMO);

    public static BulletConfig nuke_high = new BulletConfig()
            .setLife(300)
            .setVel(3F)
            .setGrav(0.025F)
            .setOnImpact(LAMBDA_NUKE_HIGH);

    public static BulletConfig nuke_tots = new BulletConfig()
            .setProjectiles(8)
            .setLife(300)
            .setVel(3F)
            .setGrav(0.025F)
            .setSpread(0.1F)
            .setDamage(0.35F)
            .setOnImpact(LAMBDA_NUKE_TINYTOT);

    public static BulletConfig nuke_hive = new BulletConfig()
            .setProjectiles(12)
            .setLife(300)
            .setVel(1F)
            .setGrav(0.025F)
            .setSpread(0.15F)
            .setDamage(0.25F)
            .setOnImpact(LAMBDA_NUKE_HIVE);

    public static BulletConfig nuke_balefire = new BulletConfig()
            .setDamage(2.5F)
            .setLife(300)
            .setVel(3F)
            .setGrav(0.025F)
            .setOnImpact(LAMBDA_NUKE_BALEFIRE);

    public static BulletConfig folly_sm = new BulletConfig()
            .setupDamageClass(BulletConfig.DamageClass.SUBATOMIC)
            .setBeam().setLife(100).setVel(2F).setGrav(0.015D)
            .setRenderRotations(false).setSpectral(true)
            .setDoesPenetrate(true)
            .setOnUpdate(XFactoryFolly.LAMBDA_SM_UPDATE);

    public static BulletConfig folly_nuke = new BulletConfig()
            .setChunkloading().setLife(600).setVel(4F).setGrav(0.015D)
            .setOnImpact(XFactoryFolly.LAMBDA_NUKE_IMPACT)
            .setOnUpdate(XFactoryFolly.LAMBDA_SM_UPDATE);

    public static BulletConfig fext_co2 = new BulletConfig()
            .setReloadCount(300).setLife(100).setVel(0.75F).setGrav(0.04D).setSpread(0.05F)
            .setOnUpdate(XFactoryTool.LAMBDA_CO2_UPDATE)
            .setOnEntityHit(XFactoryTool.EXTINGUISH_ENTITY)
            .setOnRicochet(XFactoryTool.LAMBDA_CO2_HIT);

    public static BulletConfig fext_foam = new BulletConfig()
            .setReloadCount(300).setLife(100).setVel(0.75F).setGrav(0.04D).setSpread(0.05F)
            .setOnUpdate(XFactoryTool.LAMBDA_FOAM_UPDATE)
            .setOnEntityHit(XFactoryTool.EXTINGUISH_ENTITY)
            .setOnRicochet(XFactoryTool.LAMBDA_FOAM_HIT);

    public static BulletConfig fext_sand = new BulletConfig()
            .setReloadCount(300).setLife(100).setVel(0.75F).setGrav(0.04D).setSpread(0.05F)
            .setOnUpdate(XFactoryTool.LAMBDA_SAND_UPDATE)
            .setOnEntityHit(XFactoryTool.EXTINGUISH_ENTITY)
            .setOnRicochet(XFactoryTool.LAMBDA_SAND_HIT);

    public static BulletConfig ct_hook = new BulletConfig()
            .setRenderRotations(false)
            .setLife(6_000).setVel(3F)
            .setGrav(0.035D)
            .setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setOnUpdate(XFactoryTool.LAMBDA_SET_HOOK)
            .setOnImpact(XFactoryTool.LAMBDA_HOOK);

    public static BulletConfig ct_mortar = new BulletConfig()
            .setDamage(2.5F)
            .setLife(200)
            .setVel(3F)
            .setGrav(0.035D)
            .setOnImpact(XFactoryTool.LAMBDA_MORTAR);

    public static BulletConfig ct_mortar_charge = new BulletConfig()
            .setDamage(5F)
            .setLife(200)
            .setVel(3F)
            .setGrav(0.035D)
            .setOnImpact(XFactoryTool.LAMBDA_MORTAR_CHARGE);

    //=====================================MOBS==========================================================

    // ==================== MASKMAN ORB ====================
    public static final BulletConfig MASKMAN_ORB = new BulletConfig()
            .setVel(0.25F)
            .setSpread(0.0F)
            .setWear(10F)
            .setProjectiles(1)
            .setDamage(100F)
            .setGrav(0.0D)
            .setLife(60)
            .setRicochetAngle(0.0F)
            .setDoesPenetrate(false)
            .setStyle(STYLE_ORB)
            .setTrail(1)
            .setExplosive(1.5F)
            .setBlockDamage(true)
            .setOnUpdate(XFactoryMobs::updateMaskmanOrb);

    // ==================== MASKMAN BOLT ====================
    public static final BulletConfig MASKMAN_BOLT = new BulletConfig()
            .setSpread(0.0F)
            .setDamageRange(15, 20)
            .setWear(10F)
            .setLeadChance(0)
            .setExplosive(0.5F)
            .setStyle(STYLE_BOLT)
            .setTrail(BOLT_LACUNAE)
            .setVFX("reddust")
            .setupDamageClass(DamageClass.LASER)
            .setLife(40)
            .setRicochetCount(0);

    // ==================== MASKMAN BULLET ====================
    public static final BulletConfig MASKMAN_BULLET = new BulletConfig()

            .setSpread(0.0F)
            .setDamageRange(5, 10)
            .setWear(10F)
            .setLeadChance(15)
            .setStyle(STYLE_FLECHETTE)
            .setVFX("bluedust");

    // ==================== MASKMAN TRACER ====================
    public static final BulletConfig MASKMAN_TRACER = new BulletConfig()

            .setSpread(0.0F)
            .setDamageRange(15, 20)
            .setWear(10F)
            .setLeadChance(0)
            .setStyle(STYLE_BOLT)
            .setTrail(BOLT_NIGHTMARE)
            .setVFX("reddust")
            .setupDamageClass(DamageClass.LASER)
            .setLife(40)
            .setRicochetCount(0)
            .setOnImpact(XFactoryMobs::onMaskmanTracerImpact);

    // ==================== MASKMAN ROCKET ====================
    public static final BulletConfig MASKMAN_ROCKET = new BulletConfig()

            .setGrav(0.1D)
            .setVel(1.0F)
            .setDamageRange(15, 20)
            .setBlockDamage(false)
            .setExplosive(5.0F)
            .setStyle(STYLE_ROCKET)
            .setLife(100)
            .setRicochetCount(0);

    // ==================== MASKMAN METEOR ====================
    public static final BulletConfig MASKMAN_METEOR = new BulletConfig()

            .setGrav(0.1D)
            .setVel(1.0F)
            .setDamageRange(20, 30)
            .setBlockDamage(false)
            .setIncendiary(3)
            .setExplosive(2.5F)
            .setStyle(STYLE_METEOR)
            .setLife(100)
            .setRicochetCount(0)
            .setOnUpdate(XFactoryMobs::updateMaskmanMeteor);

    // ==================== WORM BOLT ====================
    public static final BulletConfig WORM_BOLT = new BulletConfig()

            .setSpread(0.0F)
            .setLife(60)
            .setDamageRange(15, 25)
            .setLeadChance(0)
            .setRicochetAngle(0.0F)
            .setRicochetCount(0)
            .setStyle(STYLE_BOLT)
            .setTrail(BOLT_WORM)
            .setupDamageClass(DamageClass.LASER)
            .setVFX("reddust");

    // ==================== WORM HEAD BOLT ====================
    public static final BulletConfig WORM_HEAD_BOLT = new BulletConfig()

            .setSpread(0.0F)
            .setLife(100)
            .setDamageRange(35, 60)
            .setLeadChance(0)
            .setRicochetAngle(0.0F)
            .setRicochetCount(0)
            .setStyle(STYLE_BOLT)
            .setTrail(BOLT_LASER)
            .setupDamageClass(DamageClass.LASER);

    // ==================== UFO ROCKET (с самонаведением) ====================
    public static final BulletConfig UFO_ROCKET = new BulletConfig()

            .setVFX("reddust")
            .setBlockDamage(false)
            .setExplosive(0F)
            .setStyle(STYLE_ROCKET)
            .setLife(200)
            .setVel(1.5F)
            .setGrav(0.0D)
            .setDamageRange(50, 80)
            .setRicochetCount(0)
            .setDoesPenetrate(false)
            .setOnUpdate(XFactoryMobs::updateUfoRocket)
            .setOnImpact(XFactoryMobs::onUfoRocketImpact);

    // ==================== WORM LASER (для UFO) ====================
    public static final BulletConfig WORM_LASER = new BulletConfig()
            .setupDamageClass(DamageClass.LASER)
            .setBeam()
            .setLife(5)
            .setSpread(0.0F)
            .setRenderRotations(false)
            .setVel(2F)
            .setDamageRange(15, 25)
            .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    // ==================== TURBINE (из GunEnergyFactory) ====================
    public static final BulletConfig TURBINE = new BulletConfig()
            .setDamageRange(100, 150)
            .setVel(1.0F)
            .setGrav(0.0D)
            .setLife(200)
            .setStyle(STYLE_BLADE)
            .setBlockDamage(true)
            .setRicochetAngle(0.0F)
            .setRicochetCount(0);

    // ==================== TURRET ====================
    public static SpentCasing CASINNG240MM = new SpentCasing(SpentCasing.CasingType.BOTTLENECK).setScale(7.5F).setBounceMotion(0.02F, 0.05F).setColor(SpentCasing.COLOR_CASE_BRASS);
    public static SpentCasing CASINGDGK = new SpentCasing(SpentCasing.CasingType.STRAIGHT).setScale(1.5F).setBounceMotion(1F, 0.5F).setColor(SpentCasing.COLOR_CASE_BRASS).register("DGK").setMaxAge(60);

    public static final BulletConfig DGK_NORMAL = new BulletConfig()
            .setCasing(CASINGDGK.clone().register("dgk_normal"));

    public static final BulletConfig SHELL_240_NORMAL = new BulletConfig()
            .setDamage(1F)
            .setCasing(CASINNG240MM.clone().register("240standard"))
            .setOnImpact(XFactoryTurret.LAMBDA_STANDARD_EXPLODE);

    public static final BulletConfig SHELL_240_EXPLOSIVE = new BulletConfig()
            .setDamage(1.5F).setCasing(CASINNG240MM.clone().register("240ext"))
            .setOnImpact(XFactoryTurret.LAMBDA_EXPLOSIVE);

    public static final BulletConfig SHELL_240_AP = new BulletConfig()
            .setDamage(2F)
            .setDoesPenetrate(true)
            .setCasing(CASINNG240MM.clone().register("240w"));

    public static final BulletConfig SHELL_240_DU = new BulletConfig()
            .setDamage(2.5F).setDoesPenetrate(true)
            .setDamageFalloffByPen(false)
            .setCasing(CASINNG240MM.clone().register("240u"));

    public static final BulletConfig SHELL_240_W9 = new BulletConfig()
            .setDamage(2.5F)
            .setCasing(CASINNG240MM.clone().register("240n"))
            .setOnImpact(XFactoryCatapult.LAMBDA_NUKE_STANDARD);


    // Обломки Chicago Pile регистрируются с остальными снарядами на обеих сторонах.
    public static final BulletConfig PILE_DEBRIS = new BulletConfig()
            .setLife(200).setVel(1F).setGrav(0.1D)
            .setOnUpdate(entity -> {
                if (entity.level().isClientSide)
                    com.hbm.particle.helper.FlameCreator.composeEffectClient(entity.level(),
                            entity.getX(), entity.getY() - 0.125, entity.getZ(),
                            com.hbm.particle.helper.FlameCreator.META_FIRE);
            })
            .setOnImpact((bullet, hit) -> {
                if (!bullet.level().isClientSide) {
                    bullet.level().explode(bullet, bullet.getX(), bullet.getY(), bullet.getZ(),
                            5F, true, net.minecraft.world.level.Level.ExplosionInteraction.NONE);
                    bullet.discard();
                }
            });

    public static void initLate() {
        linkItem(rebar, ModItems.BOLT_STEEL);
        linkItem(rocket_ff, ModAmmoItems.AMMO_ROCKET_MICRO);
        linkItem(hell_pellet, ModItems.NUGGET_LEAD);
        missile_launcher_laser.setItem(new ItemStack(net.minecraft.world.item.Items.REDSTONE));
        energy_lacunae.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4 * 40);
        energy_lacunae_overcharge.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4 * 40);
        energy_lacunae_ir.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4 * 40);
        energy_las.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4);
        energy_las_overcharge.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4);
        energy_las_ir.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4);
        energy_tesla.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4);
        energy_tesla_overcharge.setCasing(new ItemStack(ModItems.INGOT_POLYMER.get(),2), 4);

        flame_diesel.setCasing(new ItemStack(ModItems.PLATE_STEEL.get(),2), 500);
        flame_napalm.setCasing(new ItemStack(ModItems.PLATE_STEEL.get(),2), 500);
        flame_gas.setCasing(new ItemStack(ModItems.PLATE_STEEL.get(),2), 500);
        flame_balefire.setCasing(new ItemStack(ModItems.PLATE_STEEL.get(),2), 500);

        tau_uranium.setCasing(new ItemStack(ModItems.PLATE_LEAD.get(),2), 16);
        tau_uranium_charge.setCasing(new ItemStack(ModItems.PLATE_LEAD.get(),2), 16);
    }

    public static void linkAllItems() {
        linkItem(g12, ModAmmoItems.AMMO_G12);
        linkItem(g12_slug, ModAmmoItems.AMMO_G12_SLUG);
        linkItem(g12_flechette, ModAmmoItems.AMMO_G12_FLECHETTE);
        linkItem(g12_magnum, ModAmmoItems.AMMO_G12_MAGNUM);
        linkItem(g12_explosive, ModAmmoItems.AMMO_G12_EXPLOSIVE);
        linkItem(g12_phosphorus, ModAmmoItems.AMMO_G12_PHOSPHORUS);

        linkItem(g12_shredder, ModAmmoItems.AMMO_G12);
        linkItem(g12_shredder_slug, ModAmmoItems.AMMO_G12_SLUG);
        linkItem(g12_shredder_flechette, ModAmmoItems.AMMO_G12_FLECHETTE);
        linkItem(g12_shredder_magnum, ModAmmoItems.AMMO_G12_MAGNUM);
        linkItem(g12_shredder_explosive, ModAmmoItems.AMMO_G12_EXPLOSIVE);
        linkItem(g12_shredder_phosphorus, ModAmmoItems.AMMO_G12_PHOSPHORUS);

        linkItem(g12_bp, ModAmmoItems.AMMO_G12_BP);
        linkItem(g12_bp_magnum, ModAmmoItems.AMMO_G12_BP_MAGNUM);
        linkItem(g12_bp_slug, ModAmmoItems.AMMO_G12_BP_SLUG);

        linkItem(g10, ModAmmoItems.AMMO_G10);
        linkItem(g10_shrapnel, ModAmmoItems.AMMO_G10_SHRAPNEL);
        linkItem(g10_du, ModAmmoItems.AMMO_G10_DU);
        linkItem(g10_slug, ModAmmoItems.AMMO_G10_SLUG);
        linkItem(g10_explosive, ModAmmoItems.AMMO_G10_EXPLOSIVE);

        linkItem(STONE, ModAmmoItems.AMMO_STONE);
        linkItem(FLINT, ModAmmoItems.AMMO_STONE_AP);
        linkItem(IRON, ModAmmoItems.AMMO_STONE_IRON);
        linkItem(SHOT, ModAmmoItems.AMMO_STONE_SHOT);

        linkItem(p9_sp, ModAmmoItems.AMMO_P9_SP);
        linkItem(p9_fmj, ModAmmoItems.AMMO_P9_FMJ);
        linkItem(p9_jhp, ModAmmoItems.AMMO_P9_JHP);
        linkItem(p9_ap, ModAmmoItems.AMMO_P9_AP);

        linkItem(p22_sp, ModAmmoItems.AMMO_P22_SP);
        linkItem(p22_fmj, ModAmmoItems.AMMO_P22_FMJ);
        linkItem(p22_jhp, ModAmmoItems.AMMO_P22_JHP);
        linkItem(p22_ap, ModAmmoItems.AMMO_P22_AP);

        linkItem(m357_bp, ModAmmoItems.AMMO_M357_BP);
        linkItem(m357_sp, ModAmmoItems.AMMO_M357_SP);
        linkItem(m357_fmj, ModAmmoItems.AMMO_M357_FMJ);
        linkItem(m357_jhp, ModAmmoItems.AMMO_M357_JHP);
        linkItem(m357_ap, ModAmmoItems.AMMO_M357_AP);
        linkItem(m357_express, ModAmmoItems.AMMO_M357_EXPRESS);

        linkItem(m44_bp, ModAmmoItems.AMMO_M44_BP);
        linkItem(m44_sp, ModAmmoItems.AMMO_M44_SP);
        linkItem(m44_fmj, ModAmmoItems.AMMO_M44_FMJ);
        linkItem(m44_jhp, ModAmmoItems.AMMO_M44_JHP);
        linkItem(m44_ap, ModAmmoItems.AMMO_M44_AP);
        linkItem(m44_express, ModAmmoItems.AMMO_M44_EXPRESS);

        linkItem(bmg50_sp, ModAmmoItems.AMMO_BMG50_SP);
        linkItem(bmg50_fmj, ModAmmoItems.AMMO_BMG50_FMJ);
        linkItem(bmg50_jhp, ModAmmoItems.AMMO_BMG50_JHP);
        linkItem(bmg50_ap, ModAmmoItems.AMMO_BMG50_AP);
        linkItem(bmg50_du, ModAmmoItems.AMMO_BMG50_DU);
        linkItem(bmg50_he, ModAmmoItems.AMMO_BMG50_HE);
        linkItem(bmg50_sm, ModAmmoItems.AMMO_BMG50_SM);

        linkItem(r556_sp, ModAmmoItems.AMMO_R556_SP);
        linkItem(r556_fmj, ModAmmoItems.AMMO_R556_FMJ);
        linkItem(r556_jhp, ModAmmoItems.AMMO_R556_JHP);
        linkItem(r556_ap, ModAmmoItems.AMMO_R556_AP);

        linkItem(r556_inc_sp, ModAmmoItems.AMMO_R556_SP);
        linkItem(r556_inc_fmj, ModAmmoItems.AMMO_R556_FMJ);
        linkItem(r556_inc_jhp, ModAmmoItems.AMMO_R556_JHP);
        linkItem(r556_inc_ap, ModAmmoItems.AMMO_R556_AP);

        linkItem(b75, ModAmmoItems.AMMO_B75);
        linkItem(b75_inc, ModAmmoItems.AMMO_B75_INC);
        linkItem(b75_exp, ModAmmoItems.AMMO_B75_EXP);

        linkItem(r762_sp, ModAmmoItems.AMMO_R762_SP);
        linkItem(r762_fmj, ModAmmoItems.AMMO_R762_FMJ);
        linkItem(r762_jhp, ModAmmoItems.AMMO_R762_JHP);
        linkItem(r762_ap, ModAmmoItems.AMMO_R762_AP);
        linkItem(r762_du, ModAmmoItems.AMMO_R762_DU);
        linkItem(r762_he, ModAmmoItems.AMMO_R762_HE);

        linkItem(energy_lacunae, ModAmmoItems.AMMO_CAPACITOR);
        linkItem(energy_lacunae_overcharge, ModAmmoItems.AMMO_CAPACITOR_OVERCHARGE);
        linkItem(energy_lacunae_ir, ModAmmoItems.AMMO_CAPACITOR_IR);

        linkItem(p35800, ModAmmoItems.AMMO_P35_800);
        linkItem(p35800_bl, ModAmmoItems.AMMO_P35_800_BL);

        linkItem(energy_las, ModAmmoItems.AMMO_CAPACITOR);
        linkItem(energy_las_overcharge, ModAmmoItems.AMMO_CAPACITOR_OVERCHARGE);
        linkItem(energy_las_ir, ModAmmoItems.AMMO_CAPACITOR_IR);

        linkItem(energy_emerald, ModAmmoItems.AMMO_CAPACITOR);
        linkItem(energy_emerald_overcharge, ModAmmoItems.AMMO_CAPACITOR_OVERCHARGE);
        linkItem(energy_emerald_ir, ModAmmoItems.AMMO_CAPACITOR_IR);

        linkItem(energy_tesla, ModAmmoItems.AMMO_CAPACITOR);
        linkItem(energy_tesla_overcharge, ModAmmoItems.AMMO_CAPACITOR_OVERCHARGE);
        linkItem(energy_tesla_ir, ModAmmoItems.AMMO_CAPACITOR_IR);
        linkItem(energy_tesla_ir_sub, ModAmmoItems.AMMO_CAPACITOR_IR);

        linkItem(g26_flare, ModAmmoItems.AMMO_G26_FLARE);
        linkItem(g26_flare_supply, ModAmmoItems.AMMO_G26_FLARE_SUPPLY);
        linkItem(g26_flare_weapon, ModAmmoItems.AMMO_G26_FLARE_WEAPON);
        linkItem(g40_he, ModAmmoItems.AMMO_G40_HE);
        linkItem(g40_demo, ModAmmoItems.AMMO_G40_DEMO);
        linkItem(g40_heat, ModAmmoItems.AMMO_G40_HEAT);
        linkItem(g40_inc, ModAmmoItems.AMMO_G40_INC);
        linkItem(g40_phosphorus, ModAmmoItems.AMMO_G40_PHOSPHORUS);

        linkItem(p45_sp, ModAmmoItems.AMMO_P45_SP);
        linkItem(p45_ap, ModAmmoItems.AMMO_P45_AP);
        linkItem(p45_jhp, ModAmmoItems.AMMO_P45_JHP);
        linkItem(p45_du, ModAmmoItems.AMMO_P45_DU);
        linkItem(p45_fmj, ModAmmoItems.AMMO_P45_FMJ);

        linkItem(tau_uranium, ModAmmoItems.AMMO_TAU_URANIUM);
        linkItem(tau_uranium_charge, ModAmmoItems.AMMO_TAU_URANIUM);
        linkItem(coil_tungsten, ModAmmoItems.AMMO_COIL_TUNGSTEN);
        linkItem(coil_ferrouranium, ModAmmoItems.AMMO_COIL_FERROURANIUM);

        linkItem(flame_diesel, ModAmmoItems.AMMO_FLAME_DIESEL);
        linkItem(flame_napalm, ModAmmoItems.AMMO_FLAME_NAPALM);
        linkItem(flame_gas, ModAmmoItems.AMMO_FLAME_GAS);
        linkItem(flame_balefire, ModAmmoItems.AMMO_FLAME_BALEFIRE);
        linkItem(flame_topaz_diesel, ModAmmoItems.AMMO_FLAME_DIESEL);
        linkItem(flame_topaz_napalm, ModAmmoItems.AMMO_FLAME_NAPALM);
        linkItem(flame_topaz_gas, ModAmmoItems.AMMO_FLAME_GAS);
        linkItem(flame_topaz_balefire, ModAmmoItems.AMMO_FLAME_BALEFIRE);
        linkItem(flame_daybreaker_diesel, ModAmmoItems.AMMO_FLAME_DIESEL);
        linkItem(flame_daybreaker_napalm, ModAmmoItems.AMMO_FLAME_NAPALM);
        linkItem(flame_daybreaker_gas, ModAmmoItems.AMMO_FLAME_GAS);
        linkItem(flame_daybreaker_balefire, ModAmmoItems.AMMO_FLAME_BALEFIRE);

        linkItem(rocket_rpzb_he, ModAmmoItems.AMMO_ROCKET_HE);
        linkItem(rocket_ncrpa_steer_he, ModAmmoItems.AMMO_ROCKET_HE);
        linkItem(rocket_rpzb_heat, ModAmmoItems.AMMO_ROCKET_HEAT);
        linkItem(rocket_ncrpa_steer_heat, ModAmmoItems.AMMO_ROCKET_HEAT);
        linkItem(rocket_rpzb_demo, ModAmmoItems.AMMO_ROCKET_DEMO);
        linkItem(rocket_ncrpa_steer_demo, ModAmmoItems.AMMO_ROCKET_DEMO);
        linkItem(rocket_rpzb_inc, ModAmmoItems.AMMO_ROCKET_INC);
        linkItem(rocket_ncrpa_steer_inc, ModAmmoItems.AMMO_ROCKET_INC);
        linkItem(rocket_rpzb_phosphorus, ModAmmoItems.AMMO_ROCKET_PHOSPHORUS);
        linkItem(rocket_ncrpa_steer_phosphorus, ModAmmoItems.AMMO_ROCKET_PHOSPHORUS);

        linkItem(rocket_qd_he, ModAmmoItems.AMMO_ROCKET_HE);
        linkItem(rocket_qd_heat, ModAmmoItems.AMMO_ROCKET_HEAT);
        linkItem(rocket_qd_demo, ModAmmoItems.AMMO_ROCKET_DEMO);
        linkItem(rocket_qd_inc, ModAmmoItems.AMMO_ROCKET_INC);
        linkItem(rocket_qd_phosphorus, ModAmmoItems.AMMO_ROCKET_PHOSPHORUS);

        linkItem(rocket_ml_he, ModAmmoItems.AMMO_ROCKET_HE);
        linkItem(rocket_ml_heat, ModAmmoItems.AMMO_ROCKET_HEAT);
        linkItem(rocket_ml_demo, ModAmmoItems.AMMO_ROCKET_DEMO);
        linkItem(rocket_ml_inc, ModAmmoItems.AMMO_ROCKET_INC);
        linkItem(rocket_ml_phosphorus, ModAmmoItems.AMMO_ROCKET_PHOSPHORUS);

        linkItem(nuke_standard, ModAmmoItems.AMMO_NUKE_STANDARD);
        linkItem(nuke_demo, ModAmmoItems.AMMO_NUKE_DEMO);
        linkItem(nuke_high, ModAmmoItems.AMMO_NUKE_HIGH);
        linkItem(nuke_tots, ModAmmoItems.AMMO_NUKE_TOTS);
        linkItem(nuke_hive, ModAmmoItems.AMMO_NUKE_HIVE);
        linkItem(nuke_balefire, ModAmmoItems.AMMO_NUKE_BALEFIRE);

        linkItem(folly_sm, ModAmmoItems.AMMO_FOLLY_SM);
        linkItem(folly_nuke, ModAmmoItems.AMMO_FOLLY_NUKE);

        linkItem(fext_co2, ModAmmoItems.AMMO_FEXT_CO2);
        linkItem(fext_foam, ModAmmoItems.AMMO_FEXT_FOAM);
        linkItem(fext_sand, ModAmmoItems.AMMO_FEXT_SAND);

        linkItem(ct_hook, ModAmmoItems.AMMO_CT_HOOK);
        linkItem(ct_mortar, ModAmmoItems.AMMO_CT_MORTAR);
        linkItem(ct_mortar_charge, ModAmmoItems.AMMO_CT_MORTAR_CHARGE);

        linkItem(DGK_NORMAL, ModAmmoItems.AMMO_DGK);
        linkItem(SHELL_240_NORMAL, ModAmmoItems.AMMO_240_SHELL);
        linkItem(SHELL_240_EXPLOSIVE, ModAmmoItems.AMMO_240_SHELL_EXPLOSIVE);
        linkItem(SHELL_240_AP, ModAmmoItems.AMMO_240_SHELL_APFSDS_T);
        linkItem(SHELL_240_DU, ModAmmoItems.AMMO_240_SHELL_APFSDS_DU);
        linkItem(SHELL_240_W9, ModAmmoItems.AMMO_240_SHELL_W9);

    }

    /** Привязка после регистрации Items: конфиги одного предмета остаются независимыми. */
    private static void linkItem(BulletConfig config, RegistryObject<Item> item) {
        config.setItem(new ItemStack(item.get()));
    }


    public static final BulletConfig battery_socket_discharge = new BulletConfig()
            .setupDamageClass(BulletConfig.DamageClass.ELECTRIC).setBeam().setSpread(0F).setLife(3)
            .setThresholdNegation(20F).setArmorPiercing(0.5F).setRenderRotations(false).setDoesPenetrate(true)
            .setOnBeamImpact((beam, hit) -> {
                if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit) {
                    beam.level().destroyBlock(blockHit.getBlockPos(), false);
                }
                if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                    com.hbm.tileentity.storage.TileEntityBatterySocket.explodeDischarge(beam.level(), hit.getLocation());
                }
            });
    // Append after the last existing config to preserve existing network IDs.
    public static final BulletConfig rebar = new BulletConfig()
            .setupDamageClass(DamageClass.EXPLOSIVE)
            .setThresholdNegation(35F)
            .setArmorPiercing(0.5F)
            .setHeadshot(2.5F)
            .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT)
                    .setColor(SpentCasing.COLOR_CASE_BRASS).setScale(0.8F).register("rebar"));
    public static final BulletConfig rocket_ff = new BulletConfig()
            .setLife(300).setSelfDamageDelay(10).setVel(7F).setGrav(0D)
            .setOnEntityHit(null).setOnRicochet(null)
            .setOnImpact((bullet, hit) -> {
                if (hit instanceof net.minecraft.world.phys.EntityHitResult entityHit
                        && bullet.tickCount < 3 && entityHit.getEntity() == bullet.getOwner()) return;
                Lego.tinyExplode(bullet, hit, 1.5F);
                bullet.discard();
            });
    public static final BulletConfig hell_pellet = new BulletConfig()
            .setupDamageClass(DamageClass.ELECTRIC)
            .setCasing(SMALL_STEEL, 6).setVel(.5F).setSpread(.02F)
            .setThresholdNegation(25F).setArmorPiercing(.5F).setLife(200)
            .setCasing(CASING_762.clone().setColor(SpentCasing.COLOR_CASE_44).register("r762hell"));
    public static final BulletConfig missile_launcher_laser = new BulletConfig()
            .setupDamageClass(DamageClass.SUBATOMIC).setBeam().setSpread(0F).setLife(5)
            .setRenderRotations(false).setDoesPenetrate(true)
            .setOnBeamImpact(XFactoryRocket::laserLauncherImpact);
    public static final BulletConfig b92_beam = new BulletConfig()
            .setVel(4.5F).setGrav(0).setLife(100)
            .setOnEntityHit(null).setOnRicochet(null)
            .setOnImpact((bullet, hit) -> GunB92.detonateBeam(bullet, hit.getLocation()))
            .setOnUpdate(entity -> {
                if (entity instanceof EntityBulletBaseMK4 bullet && bullet.isInWater()) {
                    GunB92.detonateBeam(bullet, bullet.position());
                }
            });

    public static final BulletConfig GRENADE_FRAGMENT = new BulletConfig().setLife(3)
            .setThresholdNegation(5F).setRicochetAngle(90).setRicochetCount(2);
    public static final BulletConfig GRENADE_PELLET = new BulletConfig().setLife(100).setGrav(0.04).setVel(1.5F)
            .setOnImpact((bullet, hit) -> {
                if (bullet.tickCount < 2) return;
                Lego.tinyExplode(bullet, hit, 1.5F);
                bullet.discard();
            });
    public static final BulletConfig GRENADE_HEAVY_PELLET = new BulletConfig().setLife(100).setGrav(0.04).setVel(1.5F)
            .setOnImpact((bullet, hit) -> {
                if (bullet.tickCount < 2) return;
                Lego.standardExplode(bullet, hit, 5F);
                bullet.discard();
            });
    public static final BulletConfig GRENADE_LASER = new BulletConfig().setBeam()
            .setupDamageClass(DamageClass.LASER).setLife(3).setRenderRotations(false)
            .setThresholdNegation(10F).setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
}
