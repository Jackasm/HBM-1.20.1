package com.hbm.items.weapon.sedna.mods;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.hbm.items.weapon.sedna.GunItem;
import com.hbm.items.ModItems;
import com.hbm.items.ModGunItems;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * The mod manager operates by scraping upgrades from a gun, then iterating over them
 * and evaluating the given value, passing the modified value to successive mods.
 * The way that mods stack (additive vs multiplicative) depends on the order the mod is installed in.
 */
@Mod.EventBusSubscriber(modid = RefStrings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class WeaponModManager {

    public static final String KEY_MOD_LIST = "mods_";

    // Mapping of mods to ResourceLocations (replacing integer IDs)
    private static final BiMap<ResourceLocation, IWeaponMod> MODS = HashBiMap.create();

    // Mapping of mod items to mod definitions
    private static final Map<ComparableStack, WeaponModDefinition> STACK_TO_MOD = new HashMap<>();

    // Map for turning individual mods back into their item form
    private static final Map<IWeaponMod, ItemStack> MOD_TO_STACK = new HashMap<>();

    // Mod IDs (now using ResourceLocation)
    public static final ResourceLocation SILENCER = ResLocation.ResLocation(RefStrings.MODID, "silencer");
    public static final ResourceLocation SCOPE = ResLocation.ResLocation(RefStrings.MODID, "scope");
    public static final ResourceLocation SAWED_OFF = ResLocation.ResLocation(RefStrings.MODID, "sawed_off");
    public static final ResourceLocation NO_SHIELD = ResLocation.ResLocation(RefStrings.MODID, "no_shield");
    public static final ResourceLocation NO_STOCK = ResLocation.ResLocation(RefStrings.MODID, "no_stock");
    public static final ResourceLocation GREASEGUN_CLEAN = ResLocation.ResLocation(RefStrings.MODID, "greasegun_clean");
    public static final ResourceLocation MINIGUN_SPEED = ResLocation.ResLocation(RefStrings.MODID, "minigun_speed");
    public static final ResourceLocation FURNITURE_GREEN = ResLocation.ResLocation(RefStrings.MODID, "furniture_green");
    public static final ResourceLocation FURNITURE_BLACK = ResLocation.ResLocation(RefStrings.MODID, "furniture_black");
    public static final ResourceLocation MAS_BAYONET = ResLocation.ResLocation(RefStrings.MODID, "mas_bayonet");
    public static final ResourceLocation UZI_SATURN = ResLocation.ResLocation(RefStrings.MODID, "uzi_saturn");
    public static final ResourceLocation LAS_SHOTGUN = ResLocation.ResLocation(RefStrings.MODID, "las_shotgun");
    public static final ResourceLocation LAS_CAPACITOR = ResLocation.ResLocation(RefStrings.MODID, "las_capacitor");
    public static final ResourceLocation LAS_AUTO = ResLocation.ResLocation(RefStrings.MODID, "las_auto");
    public static final ResourceLocation CARBINE_BAYONET = ResLocation.ResLocation(RefStrings.MODID, "carbine_bayonet");
    public static final ResourceLocation NI4NI_NICKEL = ResLocation.ResLocation(RefStrings.MODID, "ni4ni_nickel");
    public static final ResourceLocation NI4NI_DOUBLOONS = ResLocation.ResLocation(RefStrings.MODID, "ni4ni_doubloons");

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            registerSpecial(ModItems.WEAPON_MOD_MAGNET.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_MAGNET.get()),
                    DrillModules.fortune("drill_magnet", 2), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SIFTER.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SIFTER.get()),
                    DrillModules.fortune("drill_sifter", 1), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_CANISTERS.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_CANISTERS.get()),
                    DrillModules.accessory("drill_canisters", com.hbm.items.weapon.sedna.impl.ItemGunDrill.TANK, true), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_DRILL_HSS.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_DRILL_HSS.get()),
                    DrillModules.bit(3, 1, 5D, 1.25F, 3F, 0.15F), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_DRILL_WEAPONSTEEL.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_DRILL_WEAPONSTEEL.get()),
                    DrillModules.bit(3, 2, 5D, 1.5F, 5F, 0.2F), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_DRILL_TCALLOY.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_DRILL_TCALLOY.get()),
                    DrillModules.bit(4, 3, 10D, 2F, 7.5F, 0.2F), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_DRILL_SATURNITE.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_DRILL_SATURNITE.get()),
                    DrillModules.bit(5, 3, 10D, 3F, 10F, 0.25F), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_ENGINE_DIESEL.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_ENGINE_DIESEL.get()),
                    DrillModules.motor(new com.hbm.items.weapon.sedna.impl.ItemGunDrill.Motor(com.hbm.inventory.fluid.Fluids.DIESEL.get(), false, 10, 4000, 0), 15), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_ENGINE_AVIATION.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_ENGINE_AVIATION.get()),
                    DrillModules.motor(new com.hbm.items.weapon.sedna.impl.ItemGunDrill.Motor(com.hbm.inventory.fluid.Fluids.KEROSENE.get(), false, 10, 4000, 0), 10), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_ENGINE_ELECTRIC.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_ENGINE_ELECTRIC.get()),
                    DrillModules.motor(new com.hbm.items.weapon.sedna.impl.ItemGunDrill.Motor(null, true, 1000, 0, 1000000), 15), ModGunItems.GUN_DRILL.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_ENGINE_TURBO.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_ENGINE_TURBO.get()),
                    DrillModules.motor(new com.hbm.items.weapon.sedna.impl.ItemGunDrill.Motor(com.hbm.inventory.fluid.Fluids.KEROSENE_REFORM.get(), false, 10, 4000, 0), 5), ModGunItems.GUN_DRILL.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_IRON_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_IRON_DURA.get(),
                    ModGunItems.GUN_PEPPERBOX.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_STEEL_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_STEEL_DURA.get(),
                    ModGunItems.GUN_LIGHT_REVOLVER.get(), ModGunItems.GUN_LIGHT_REVOLVER_ATLAS.get(), ModGunItems.GUN_HENRY.get(), ModGunItems.GUN_HENRY_LINCOLN.get(), ModGunItems.GUN_GREASEGUN.get(), ModGunItems.GUN_MARESLEG.get(), ModGunItems.GUN_FLAREGUN.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_DURA_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_DURA_DURA.get(),
                    ModGunItems.GUN_AM180.get(), ModGunItems.GUN_LIBERATOR.get(), ModGunItems.GUN_CONGOLAKE.get(), ModGunItems.GUN_FLAMER.get(), ModGunItems.GUN_FLAMER_TOPAZ.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_DESH_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_DESH_DURA.get(),
                    ModGunItems.GUN_HEAVY_REVOLVER.get(), ModGunItems.GUN_CARBINE.get(), ModGunItems.GUN_UZI.get(), ModGunItems.GUN_SPAS12.get(), ModGunItems.GUN_PANZERSCHRECK.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_WSTEEL_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_WSTEEL_DURA.get(),
                    ModGunItems.GUN_G3.get(), ModGunItems.GUN_G3_ZEBRA.get(), ModGunItems.GUN_CHEMTHROWER.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_FERRO_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_FERRO_DURA.get(),
                    ModGunItems.GUN_AMAT.get(), ModGunItems.GUN_M2.get(), ModGunItems.GUN_AUTOSHOTGUN.get(), ModGunItems.GUN_AUTOSHOTGUN_SHREDDER.get(), ModGunItems.GUN_QUADRO.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_TCALLOY_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_TCALLOY_DURA.get(),
                    ModGunItems.GUN_LAG.get(), ModGunItems.GUN_MINIGUN.get(), ModGunItems.GUN_MISSILE_LAUNCHER.get(), ModGunItems.GUN_TESLA_CANNON.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_BIGMT_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_BIGMT_DURA.get(),
                    ModGunItems.GUN_LASER_PISTOL.get(), ModGunItems.GUN_LASER_PISTOL_PEW_PEW.get(), ModGunItems.GUN_STG77.get(), ModGunItems.GUN_FATMAN.get(), ModGunItems.GUN_TAU.get());
            registerGeneric(ModItems.WEAPON_MOD_GENERIC_BRONZE_DAMAGE.get(), ModItems.WEAPON_MOD_GENERIC_BRONZE_DURA.get(),
                    ModGunItems.GUN_LASRIFLE.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_SILENCER.get(), SILENCER, new WeaponModSilencer(SILENCER),
                    ModGunItems.GUN_AM180.get(), ModGunItems.GUN_UZI.get(), ModGunItems.GUN_G3.get(), ModGunItems.GUN_AMAT.get(), ModGunItems.GUN_STAR_F.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_SCOPE.get(), SCOPE, new WeaponModScope(SCOPE),
                    ModGunItems.GUN_HEAVY_REVOLVER.get(), ModGunItems.GUN_CARBINE.get(), ModGunItems.GUN_G3.get(),
                    ModGunItems.GUN_MAS36.get(), ModGunItems.GUN_CHARGE_THROWER.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_CHOKE.get(), BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_CHOKE.get()),
                    new IWeaponMod() {
                        @Override public int getModPriority() { return 100; }
                        @Override public String[] getSlots() { return new String[]{"barrel"}; }
                        @Override @SuppressWarnings("unchecked")
                        public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                            return Receiver.F_SPREADAMMO.equals(key) && base instanceof Float value
                                    ? (T) Float.valueOf(value * 0.5F) : base;
                        }
                    }, ModGunItems.GUN_PEPPERBOX.get(), ModGunItems.GUN_MARESLEG.get(), ModGunItems.GUN_DOUBLE_BARREL.get(),
                    ModGunItems.GUN_LIBERATOR.get(), ModGunItems.GUN_SPAS12.get(), ModGunItems.GUN_AUTOSHOTGUN_SEXY.get(),
                    ModGunItems.GUN_AUTOSHOTGUN_HERETIC.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_FURNITURE_GREEN.get(), FURNITURE_GREEN,
                    furniture(), ModGunItems.GUN_G3.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_FURNITURE_BLACK.get(), FURNITURE_BLACK,
                    furniture(), ModGunItems.GUN_G3.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_SKIN_SATURNITE.get(), UZI_SATURN,
                    new IWeaponMod() {
                        @Override public int getModPriority() { return 50; }
                        @Override public String[] getSlots() { return new String[]{"furniture"}; }
                        @Override @SuppressWarnings("unchecked")
                        public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                            if (base instanceof Float value) {
                                if (GunConfig.F_DURABILITY.equals(key)) return (T) Float.valueOf(value * 5F);
                                if (Receiver.F_BASEDAMAGE.equals(key)) return (T) Float.valueOf(value + 3F);
                            }
                            return base;
                        }
                    }, ModGunItems.GUN_UZI.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_NICKEL.get(), NI4NI_NICKEL,
                    marker("coin1"), ModGunItems.GUN_N_I_4_N_I.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_DOUBLOONS.get(), NI4NI_DOUBLOONS,
                    marker("coin2"), ModGunItems.GUN_N_I_4_N_I.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_SLOWDOWN.get(),
                    BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_SLOWDOWN.get()),
                    speedModifier(0), ModGunItems.GUN_MINIGUN.get());
            Item speedup = ModItems.WEAPON_MOD_SPECIAL_SPEEDUP.get();
            IWeaponMod minigunSpeed = speedModifier(1);
            IWeaponMod shredderSpeed = speedModifier(2);
            registerMod(MINIGUN_SPEED, minigunSpeed);
            registerMod(ResLocation.ResLocation(RefStrings.MODID, "shredder_speed"), shredderSpeed);
            new WeaponModDefinition(new ItemStack(speedup))
                    .addMod(ModGunItems.GUN_MINIGUN.get(), minigunSpeed)
                    .addMod(new Item[]{ModGunItems.GUN_AUTOSHOTGUN.get(), ModGunItems.GUN_AUTOSHOTGUN_SHREDDER.get()}, shredderSpeed);
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_GREASEGUN.get(), GREASEGUN_CLEAN,
                    greasegun(), ModGunItems.GUN_GREASEGUN.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_LAS_SHOTGUN.get(), LAS_SHOTGUN,
                    laserMode(false), ModGunItems.GUN_LASRIFLE.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_LAS_AUTO.get(), LAS_AUTO,
                    laserMode(true), ModGunItems.GUN_LASRIFLE.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_LAS_CAPACITOR.get(), LAS_CAPACITOR,
                    magazineUpgrade(true, false), ModGunItems.GUN_LASRIFLE.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_STACK_MAG.get(),
                    BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_STACK_MAG.get()),
                    magazineUpgrade(false, false), ModGunItems.GUN_GREASEGUN.get(), ModGunItems.GUN_UZI.get(),
                    ModGunItems.GUN_ABERRATOR.get());
            registerSpecial(ModItems.WEAPON_MOD_SPECIAL_SPEEDLOADER.get(),
                    BuiltInRegistries.ITEM.getKey(ModItems.WEAPON_MOD_SPECIAL_SPEEDLOADER.get()),
                    magazineUpgrade(false, true), ModGunItems.GUN_LIBERATOR.get());
            IWeaponMod shortBarrel = sawVariant(false);
            IWeaponMod shortStock = sawVariant(true);
            registerMod(SAWED_OFF, shortBarrel);
            registerMod(NO_STOCK, shortStock);
            IWeaponMod noShield = noShield();
            registerMod(NO_SHIELD, noShield);
            new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_SPECIAL_SAW.get()))
                    .addMod(new Item[]{ModGunItems.GUN_MARESLEG.get(), ModGunItems.GUN_DOUBLE_BARREL.get()}, shortBarrel)
                    .addMod(new Item[]{ModGunItems.GUN_G3.get(), ModGunItems.GUN_G3_ZEBRA.get()}, shortStock)
                    .addMod(ModGunItems.GUN_PANZERSCHRECK.get(), noShield);
            IWeaponMod masBayonet = bayonet(true);
            IWeaponMod carbineBayonet = bayonet(false);
            registerMod(MAS_BAYONET, masBayonet);
            registerMod(CARBINE_BAYONET, carbineBayonet);
            new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_SPECIAL_BAYONET.get()))
                    .addMod(ModGunItems.GUN_MAS36.get(), masBayonet)
                    .addMod(ModGunItems.GUN_CARBINE.get(), carbineBayonet);
            var p9 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_P9.get()));
            BulletConfig[] p9Ammo = {BulletConfigRegistry.p9_sp, BulletConfigRegistry.p9_fmj, BulletConfigRegistry.p9_jhp, BulletConfigRegistry.p9_ap};
            registerCaliber(p9, "p9_henry", ModGunItems.GUN_HENRY.get(), 28, 10F, p9Ammo);
            var p45 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_P45.get()));
            BulletConfig[] p45Ammo = {BulletConfigRegistry.p45_sp, BulletConfigRegistry.p45_fmj, BulletConfigRegistry.p45_jhp, BulletConfigRegistry.p45_ap, BulletConfigRegistry.p45_du};
            registerCaliber(p45, "p45_henry", ModGunItems.GUN_HENRY.get(), 28, 10F, p45Ammo);
            registerCaliber(p45, "p45_greasegun", ModGunItems.GUN_GREASEGUN.get(), 24, 3F, p45Ammo);
            registerCaliber(p45, "p45_uzi", ModGunItems.GUN_UZI.get(), 24, 3F, p45Ammo);
            registerCaliber(p45, "p45_lag", ModGunItems.GUN_LAG.get(), 15, 25F, p45Ammo);
            var p22 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_P22.get()));
            BulletConfig[] p22Ammo = {BulletConfigRegistry.p22_sp, BulletConfigRegistry.p22_fmj, BulletConfigRegistry.p22_jhp, BulletConfigRegistry.p22_ap};
            registerCaliber(p22, "p22_henry", ModGunItems.GUN_HENRY.get(), 28, 10F, p22Ammo);
            registerCaliber(p22, "p22_uzi", ModGunItems.GUN_UZI.get(), 40, 3F, p22Ammo);
            var m357 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_M357.get()));
            BulletConfig[] m357Ammo = {BulletConfigRegistry.m357_sp, BulletConfigRegistry.m357_fmj, BulletConfigRegistry.m357_jhp, BulletConfigRegistry.m357_ap, BulletConfigRegistry.m357_express};
            registerCaliber(m357, "m357_henry", ModGunItems.GUN_HENRY.get(), 20, 10F, m357Ammo);
            registerCaliber(m357, "m357_lag", ModGunItems.GUN_LAG.get(), 15, 25F, m357Ammo);
            var m44 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_M44.get()));
            BulletConfig[] m44Ammo = {BulletConfigRegistry.m44_sp, BulletConfigRegistry.m44_fmj, BulletConfigRegistry.m44_jhp, BulletConfigRegistry.m44_ap, BulletConfigRegistry.m44_express};
            registerCaliber(m44, "m44_lag", ModGunItems.GUN_LAG.get(), 13, 25F, m44Ammo);
            var r556 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_R556.get()));
            BulletConfig[] r556Ammo = {BulletConfigRegistry.r556_sp, BulletConfigRegistry.r556_fmj, BulletConfigRegistry.r556_jhp, BulletConfigRegistry.r556_ap};
            registerCaliber(r556, "r556_henry", ModGunItems.GUN_HENRY.get(), 10, 10F, r556Ammo);
            registerCaliber(r556, "r556_carbine", ModGunItems.GUN_CARBINE.get(), 20, 15F, r556Ammo);
            registerCaliber(r556, "r556_minigun", ModGunItems.GUN_MINIGUN.get(), 0, 6F, r556Ammo);
            var r762 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_R762.get()));
            BulletConfig[] r762Ammo = {BulletConfigRegistry.r762_sp, BulletConfigRegistry.r762_fmj, BulletConfigRegistry.r762_jhp, BulletConfigRegistry.r762_ap, BulletConfigRegistry.r762_du, BulletConfigRegistry.r762_he};
            registerCaliber(r762, "r762_henry", ModGunItems.GUN_HENRY.get(), 8, 10F, r762Ammo);
            registerCaliber(r762, "r762_g3", ModGunItems.GUN_G3.get(), 24, 5F, r762Ammo);
            var bmg50 = new WeaponModDefinition(new ItemStack(ModItems.WEAPON_MOD_CALIBER_BMG50.get()));
            BulletConfig[] bmg50Ammo = {BulletConfigRegistry.bmg50_sp, BulletConfigRegistry.bmg50_fmj, BulletConfigRegistry.bmg50_jhp, BulletConfigRegistry.bmg50_ap, BulletConfigRegistry.bmg50_du, BulletConfigRegistry.bmg50_he};
            registerCaliber(bmg50, "bmg50_henry", ModGunItems.GUN_HENRY.get(), 5, 10F, bmg50Ammo);
            registerCaliber(bmg50, "bmg50_minigun", ModGunItems.GUN_MINIGUN.get(), 0, 6F, bmg50Ammo);
        });
    }

    private static void registerCaliber(WeaponModDefinition definition, String id, Item weapon,
                                        int capacity, float damage, BulletConfig[] ammunition) {
        IWeaponMod mod = new IWeaponMod() {
            @Override public int getModPriority() { return 0; }
            @Override public String[] getSlots() { return new String[]{"caliber"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (Receiver.F_BASEDAMAGE.equals(key)) return (T) Float.valueOf(damage);
                if (!Receiver.O_MAGAZINE.equals(key)) return base;
                if (base instanceof com.hbm.items.weapon.sedna.mags.MagazineBelt) {
                    var belt = new com.hbm.items.weapon.sedna.mags.MagazineBelt();
                    belt.acceptedBullets.addAll(Arrays.asList(ammunition));
                    return (T) belt;
                }
                if (!(base instanceof com.hbm.items.weapon.sedna.mags.MagazineSingleTypeBase old)) return base;
                com.hbm.items.weapon.sedna.mags.MagazineSingleTypeBase replacement;
                if (old instanceof com.hbm.items.weapon.sedna.mags.MagazineFullReload)
                    replacement = new com.hbm.items.weapon.sedna.mags.MagazineFullReload(old.index, capacity);
                else if (old instanceof com.hbm.items.weapon.sedna.mags.MagazineSingleReload)
                    replacement = new com.hbm.items.weapon.sedna.mags.MagazineSingleReload(old.index, capacity);
                else return base;
                replacement.acceptedBullets.addAll(Arrays.asList(ammunition));
                return (T) replacement;
            }
        };
        registerMod(ResLocation.ResLocation(RefStrings.MODID, "caliber_" + id), mod);
        definition.addMod(weapon, mod);
    }

    private static IWeaponMod bayonet(boolean mas) {
        java.util.function.BiFunction<ItemStack, com.hbm.render.anim.AnimationEnums.GunAnimation,
                com.hbm.render.anim.BusAnimation> animation = (stack, type) -> {
            if (type == com.hbm.render.anim.AnimationEnums.GunAnimation.INSPECT) {
                var motion = new com.hbm.render.anim.BusAnimationSequence()
                        .addPos(0, 0, -2, 250).hold(250)
                        .addPos(0, 1, 5, 250).hold(250).addPos(0, 0, 0, 500);
                return new com.hbm.render.anim.BusAnimation().addBus("STAB", motion);
            }
            return (mas ? com.hbm.items.weapon.sedna.factory.XFactory762mm.LAMBDA_MAS36_ANIMS
                    : com.hbm.items.weapon.sedna.factory.XFactory762mm.LAMBDA_CARBINE_ANIMS).apply(stack, type);
        };
        java.util.function.BiConsumer<ItemStack, GunItem.LambdaContext> orchestra = (stack, ctx) -> {
            if (ctx.entity == null || ctx.entity.level().isClientSide()) return;
            if (GunItem.getLastAnim(stack, ctx.configIndex) != com.hbm.render.anim.AnimationEnums.GunAnimation.INSPECT) {
                (mas ? com.hbm.items.weapon.sedna.factory.Orchestras.ORCHESTRA_MAS36
                        : com.hbm.items.weapon.sedna.factory.Orchestras.ORCHESTRA_CARBINE).accept(stack, ctx);
                return;
            }
            if (GunItem.getAnimTimer(stack, ctx.configIndex) != 15 || ctx.getPlayer() == null) return;
            var player = ctx.getPlayer();
            var hit = com.hbm.util.EntityDamageUtil.getMouseOver(player, 3D);
            if (hit instanceof net.minecraft.world.phys.EntityHitResult target) {
                var entity = target.getEntity();
                if (entity.hurt(player.damageSources().playerAttack(player), 15F)) {
                    var velocity = entity.getDeltaMovement();
                    entity.setDeltaMovement(velocity.x * 2, velocity.y, velocity.z * 2);
                    player.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                            com.hbm.sound.ModSounds.SMACK.get(), player.getSoundSource(), 1F, 1F);
                }
            } else if (hit instanceof net.minecraft.world.phys.BlockHitResult block && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                var sound = player.level().getBlockState(block.getBlockPos()).getSoundType().getStepSound();
                player.level().playSound(null, block.getBlockPos(), sound, player.getSoundSource(), 2F, 1F);
            }
        };
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{"bayonet"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (GunConfig.FUN_ANIMNATIONS.equals(key)) return (T) animation;
                if (GunConfig.I_INSPECTDURATION.equals(key)) return (T) Integer.valueOf(30);
                if (GunConfig.I_INSPECTCANCEL.equals(key)) return (T) Boolean.FALSE;
                if (GunConfig.CON_ONPRESSSECONDARY.equals(key)) return (T) com.hbm.items.weapon.sedna.factory.XFactory44.SMACK_A_FUCKER;
                if (GunConfig.CON_ORCHESTRA.equals(key)) return (T) orchestra;
                return base;
            }
        };
    }

    private static IWeaponMod noShield() {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{"shield"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (GunConfig.I_DRAWDURATION.equals(key)) return (T) Integer.valueOf(5);
                if (Receiver.CON_ONFIRE.equals(key)) return (T) UNSHIELDED_FIRE;
                return base;
            }
        };
    }

    private static final java.util.function.BiConsumer<ItemStack, GunItem.LambdaContext> UNSHIELDED_FIRE = (stack, ctx) -> {
        com.hbm.items.weapon.sedna.factory.Lego.LAMBDA_STANDARD_FIRE.accept(stack, ctx);
        if (ctx.entity == null || ctx.entity.level().isClientSide()) return;
        var entity = ctx.entity;
        com.hbm.extprop.HbmLivingProps.setFire(entity, com.hbm.extprop.HbmLivingProps.getFire(entity) + 100);
        com.hbm.util.EntityDamageUtil.attackEntityFromNT(entity,
                com.hbm.items.weapon.sedna.BulletConfig.getDamage(entity, entity,
                        com.hbm.items.weapon.sedna.BulletConfig.DamageClass.FIRE),
                4F, true, 0D, 0F, 0F);
    };

    private static IWeaponMod sawVariant(boolean stock) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{stock ? "shield" : "barrel"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (stock) {
                    if (GunConfig.I_DRAWDURATION.equals(key)) return (T) Integer.valueOf(5);
                    return base;
                }
                if (base instanceof Float value) {
                    if (Receiver.F_SPREADINNATE.equals(key)) return (T) Float.valueOf(Math.max(0.025F, value));
                    if (Receiver.F_SPREADAMMO.equals(key)) return (T) Float.valueOf(value * 1.5F);
                    if (Receiver.F_BASEDAMAGE.equals(key)) return (T) Float.valueOf(value * 1.35F);
                }
                if (gun.is(ModGunItems.GUN_MARESLEG.get())) {
                    if (GunConfig.I_DRAWDURATION.equals(key)) return (T) Integer.valueOf(5);
                    if (GunConfig.FUN_ANIMNATIONS.equals(key))
                        return (T) com.hbm.items.weapon.sedna.factory.XFactory12ga.LAMBDA_MARESLEG_SHORT_ANIMS;
                }
                return base;
            }
        };
    }

    private static IWeaponMod magazineUpgrade(boolean capacitor, boolean speedloader) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() {
                return new String[]{capacitor ? "underbarrel" : speedloader ? "speedloader" : "mag"};
            }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (capacitor && Receiver.F_BASEDAMAGE.equals(key) && base instanceof Float value)
                    return (T) Float.valueOf(value * 1.05F);
                if (!Receiver.O_MAGAZINE.equals(key)
                        || !(base instanceof com.hbm.items.weapon.sedna.mags.MagazineSingleTypeBase old)) return base;
                int capacity = speedloader ? old.capacity : old.capacity * 3 / 2;
                com.hbm.items.weapon.sedna.mags.MagazineSingleTypeBase replacement;
                if (speedloader || old instanceof com.hbm.items.weapon.sedna.mags.MagazineFullReload)
                    replacement = new com.hbm.items.weapon.sedna.mags.MagazineFullReload(old.index, capacity);
                else if (old instanceof com.hbm.items.weapon.sedna.mags.MagazineSingleReload)
                    replacement = new com.hbm.items.weapon.sedna.mags.MagazineSingleReload(old.index, capacity);
                else return base;
                replacement.acceptedBullets.addAll(old.acceptedBullets);
                return (T) replacement;
            }
        };
    }

    private static IWeaponMod laserMode(boolean automatic) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return automatic ? 0 : 100; }
            @Override public String[] getSlots() { return new String[]{automatic ? "receiver" : "barrel"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (automatic) {
                    if (Receiver.F_BASEDAMAGE.equals(key) && base instanceof Float value)
                        return (T) Float.valueOf(value * 0.66F);
                    if (Receiver.B_REFIREONHOLD.equals(key)) return (T) Boolean.TRUE;
                    if (Receiver.I_DELAYAFTERFIRE.equals(key)) return (T) Integer.valueOf(5);
                    if (GunConfig.O_SCOPETEXTURE.equals(key)) return null;
                } else {
                    if (Receiver.F_BASEDAMAGE.equals(key) && base instanceof Float value)
                        return (T) Float.valueOf(value * 0.35F);
                    if (Receiver.F_SPLITPROJECTILES.equals(key) && base instanceof Float value)
                        return (T) Float.valueOf(value * 3F);
                    if (Receiver.F_SPREADINNATE.equals(key) && base instanceof Float value)
                        return (T) Float.valueOf(value + 3F);
                    if (Receiver.F_SPREADHIPFIRE.equals(key)) return (T) Float.valueOf(0F);
                    if (GunConfig.O_CROSSHAIR.equals(key))
                        return (T) com.hbm.items.weapon.sedna.Crosshair.L_CIRCLE;
                }
                return base;
            }
        };
    }

    private static IWeaponMod greasegun() {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 50; }
            @Override public String[] getSlots() { return new String[]{"furniture"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (base instanceof Float value) {
                    if (GunConfig.F_DURABILITY.equals(key)) return (T) Float.valueOf(value * 3F);
                    if (Receiver.F_BASEDAMAGE.equals(key)) return (T) Float.valueOf(value + 2F);
                    if (Receiver.F_SPREADINNATE.equals(key)) return (T) Float.valueOf(0F);
                }
                if (Receiver.I_DELAYAFTERFIRE.equals(key) && base instanceof Integer value)
                    return (T) Integer.valueOf(value / 2);
                if (GunConfig.CON_ORCHESTRA.equals(key)) return (T) CLEAN_GREASEGUN_ORCHESTRA;
                return base;
            }
        };
    }

    private static final java.util.function.BiConsumer<ItemStack, GunItem.LambdaContext> CLEAN_GREASEGUN_ORCHESTRA = (stack, ctx) -> {
        if (ctx.entity == null || ctx.entity.level().isClientSide()) return;
        if (GunItem.getLastAnim(stack, ctx.configIndex) != com.hbm.render.anim.AnimationEnums.GunAnimation.CYCLE) {
            com.hbm.items.weapon.sedna.factory.Orchestras.ORCHESTRA_GREASEGUN.accept(stack, ctx);
            return;
        }
        if (GunItem.getAnimTimer(stack, ctx.configIndex) != 1) return;
        var receivers = ctx.config.getReceivers(stack);
        if (receivers.length == 0) return;
        var mag = receivers[0].getMagazine(stack);
        if (mag == null) return;
        var casing = mag.getCasing(stack, ctx.inventory);
        if (casing == null) return;
        boolean aiming = GunItem.getIsAiming(stack);
        com.hbm.particle.helper.CasingCreator.composeEffect(ctx.entity.level(), ctx.entity,
                0.55, aiming ? 0 : -0.125, aiming ? 0 : -0.25D, 0, 0.18, -0.12, 0.01,
                -7.5F + (float) ctx.entity.getRandom().nextGaussian() * 5F,
                12F + (float) ctx.entity.getRandom().nextGaussian() * 5F, casing.getName());
    };

    private static IWeaponMod speedModifier(int mode) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{"speed"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (mode == 0) {
                    if (Receiver.I_DELAYAFTERFIRE.equals(key) && base instanceof Integer value)
                        return (T) Integer.valueOf(value * 2);
                    if (Receiver.F_SPREADINNATE.equals(key)) return (T) Float.valueOf(0F);
                } else if (mode == 1) {
                    if (Receiver.I_ROUNDSPERCYCLE.equals(key) && base instanceof Integer value)
                        return (T) Integer.valueOf(value * 3);
                    if (Receiver.F_SPREADINNATE.equals(key) && base instanceof Float value)
                        return (T) Float.valueOf(value * 1.5F);
                } else if ((Receiver.I_DELAYAFTERFIRE.equals(key) || Receiver.I_DELAYAFTERDRYFIRE.equals(key))
                        && base instanceof Integer value) {
                    return (T) Integer.valueOf(value / 2);
                }
                return base;
            }
        };
    }

    private static IWeaponMod marker(String slot) {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 0; }
            @Override public String[] getSlots() { return new String[]{slot}; }
            @Override public <T> T eval(T base, ItemStack gun, String key, Object parent) { return base; }
        };
    }

    private static IWeaponMod furniture() {
        return new IWeaponMod() {
            @Override public int getModPriority() { return 50; }
            @Override public String[] getSlots() { return new String[]{"furniture"}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (Receiver.CON_ONRECOIL.equals(key))
                    return (T) com.hbm.items.weapon.sedna.factory.XFactory556mm.LAMBDA_RECOIL_ZEBRA;
                return base;
            }
        };
    }

    private static void registerSpecial(Item item, ResourceLocation id, IWeaponMod mod, Item... compatible) {
        registerMod(id, mod);
        new WeaponModDefinition(new ItemStack(item)).addMod(compatible, mod);
    }

    private static void registerGeneric(Item damage, Item durability, Item... compatible) {
        registerGenericModifier(damage, Receiver.F_BASEDAMAGE, 1.15F, "generic_damage", compatible);
        registerGenericModifier(durability, GunConfig.F_DURABILITY, 2F, "generic_durability", compatible);
    }

    private static void registerGenericModifier(Item item, String property, float multiplier, String slot, Item[] compatible) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        IWeaponMod mod = new IWeaponMod() {
            @Override public int getModPriority() { return 100; }
            @Override public String[] getSlots() { return new String[]{slot}; }
            @Override @SuppressWarnings("unchecked")
            public <T> T eval(T base, ItemStack gun, String key, Object parent) {
                if (property.equals(key) && base instanceof Float value)
                    return (T) Float.valueOf(value * multiplier);
                return base;
            }
        };
        registerMod(id, mod);
        new WeaponModDefinition(new ItemStack(item)).addMod(compatible, mod);
    }

    public static void registerMod(@NotNull ResourceLocation id, @NotNull IWeaponMod mod) {
        MODS.put(id, mod);
    }

    @Nullable
    public static IWeaponMod getMod(@NotNull ResourceLocation id) {
        return MODS.get(id);
    }

    @Nullable
    public static ResourceLocation getModId(@NotNull IWeaponMod mod) {
        return MODS.inverse().get(mod);
    }

    /* MOD MANAGEMENT METHODS */

    /**
     * Get all mods installed on a gun.
     */
    @NotNull
    public static List<IWeaponMod> getInstalledMods(@NotNull ItemStack gun, int configIndex) {
        List<IWeaponMod> mods = new ArrayList<>();

        CompoundTag tag = gun.getTag();
        if (tag == null) return mods;

        String key = KEY_MOD_LIST + configIndex;
        if (!tag.contains(key, Tag.TAG_LIST)) return mods;

        ListTag modList = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < modList.size(); i++) {
            ResourceLocation modId = ResourceLocation.tryParse(modList.getString(i));
            if (modId != null) {
                IWeaponMod mod = MODS.get(modId);
                if (mod != null) {
                    mods.add(mod);
                }
            }
        }

        return mods;
    }

    /**
     * Get mod items installed on a gun.
     */
    @NotNull
    public static ItemStack[] getUpgradeItems(@NotNull ItemStack gun, int configIndex) {
        List<IWeaponMod> mods = getInstalledMods(gun, configIndex);
        ItemStack[] items = new ItemStack[mods.size()];

        for (int i = 0; i < mods.size(); i++) {
            items[i] = MOD_TO_STACK.getOrDefault(mods.get(i), ItemStack.EMPTY).copy();
        }

        return items;
    }

    /**
     * Check if a gun has a specific mod installed.
     */
    public static boolean hasUpgrade(@NotNull ItemStack gun, int configIndex, @NotNull ResourceLocation modId) {
        CompoundTag tag = gun.getTag();
        if (tag == null) return false;

        String key = KEY_MOD_LIST + configIndex;
        if (!tag.contains(key, Tag.TAG_LIST)) return false;

        ListTag modList = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < modList.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(modList.getString(i));
            if (modId.equals(id)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Install mods on a gun.
     */
    public static void install(@NotNull ItemStack gun, int configIndex, @NotNull ItemStack... mods) {
        if (!(gun.getItem() instanceof GunItem item) || configIndex < 0 || configIndex >= item.getConfigCount()) return;
        List<IWeaponMod> accepted = new ArrayList<>();
        Set<String> occupied = new HashSet<>();
        for (ItemStack stack : mods) {
            IWeaponMod mod = getModFromStack(gun, stack, configIndex);
            if (mod == null || !mod.canApplyTo(gun) || MODS.inverse().get(mod) == null
                    || accepted.contains(mod) || Arrays.stream(mod.getSlots()).anyMatch(occupied::contains)) continue;
            accepted.add(mod);
            Collections.addAll(occupied, mod.getSlots());
        }
        accepted.sort(Comparator.comparingInt(IWeaponMod::getModPriority));
        List<IWeaponMod> previous = getInstalledMods(gun, configIndex);
        if (previous.equals(accepted)) return;
        boolean caliberChanged = !previous.stream().filter(mod -> Arrays.asList(mod.getSlots()).contains("caliber")).toList()
                .equals(accepted.stream().filter(mod -> Arrays.asList(mod.getSlots()).contains("caliber")).toList());
        for (IWeaponMod mod : previous) if (!accepted.contains(mod))
            mod.onUninstall(gun, MOD_TO_STACK.getOrDefault(mod, ItemStack.EMPTY).copy(), configIndex);
        if (accepted.isEmpty()) {
            clearModTag(gun, configIndex);
        } else {
            ListTag list = new ListTag();
            for (IWeaponMod mod : accepted) list.add(StringTag.valueOf(MODS.inverse().get(mod).toString()));
            gun.getOrCreateTag().put(KEY_MOD_LIST + configIndex, list);
        }
        for (IWeaponMod mod : accepted) if (!previous.contains(mod))
            mod.onInstall(gun, MOD_TO_STACK.getOrDefault(mod, ItemStack.EMPTY).copy(), configIndex);
        for (Receiver receiver : item.getConfig(gun, configIndex).getReceivers(gun)) {
            if (receiver.getMagazine(gun) instanceof com.hbm.items.weapon.sedna.mags.MagazineSingleTypeBase mag) {
                if (caliberChanged) {
                    mag.setAmount(gun, 0);
                    mag.setAmountBeforeReload(gun, 0);
                    mag.setAmountAfterReload(gun, 0);
                    continue;
                }
                int capacity = mag.getCapacity(gun);
                int amount = mag.getAmount(gun, null);
                if (amount > capacity) mag.setAmount(gun, capacity);
                if (mag.getAmountBeforeReload(gun) > capacity) mag.setAmountBeforeReload(gun, capacity);
                if (mag.getAmountAfterReload(gun) > capacity) mag.setAmountAfterReload(gun, capacity);
            }
        }
    }

    /**
     * Remove all mods from a gun.
     */
    public static void uninstall(@NotNull ItemStack gun, int configIndex) {
        install(gun, configIndex);
    }

    private static void clearModTag(@NotNull ItemStack gun, int configIndex) {
        CompoundTag tag = gun.getTag();
        if (tag == null) return;

        String key = KEY_MOD_LIST + configIndex;
        tag.remove(key);

        // Clean up empty tag
        if (tag.isEmpty()) {
            gun.setTag(null);
        }
    }

    /**
     * Remove a specific mod from a gun.
     */
    public static void removeMod(@NotNull ItemStack gun, int configIndex, @NotNull ResourceLocation modId) {
        List<IWeaponMod> previous = getInstalledMods(gun, configIndex);
        if (previous.stream().noneMatch(mod -> modId.equals(getModId(mod)))) return;
        ItemStack[] remaining = previous.stream()
                .filter(mod -> !modId.equals(getModId(mod)))
                .map(mod -> MOD_TO_STACK.getOrDefault(mod, ItemStack.EMPTY).copy())
                .toArray(ItemStack[]::new);
        install(gun, configIndex, remaining);
    }

    /* MOD APPLICATION LOGIC */

    public static void onInstallStack(@NotNull ItemStack gun, @NotNull ItemStack mod, int configIndex) {
        IWeaponMod weaponMod = getModFromStack(gun, mod, configIndex);
        if (weaponMod != null) {
            weaponMod.onInstall(gun, mod, configIndex);
        }
    }

    public static void onUninstallStack(@NotNull ItemStack gun, @NotNull ItemStack mod, int configIndex) {
        IWeaponMod weaponMod = getModFromStack(gun, mod, configIndex);
        if (weaponMod != null) {
            weaponMod.onUninstall(gun, mod, configIndex);
        }
    }

    @Nullable
    public static IWeaponMod getModFromStack(@NotNull ItemStack gun, @NotNull ItemStack mod, int configIndex) {
        if (!(gun.getItem() instanceof GunItem item) || mod.isEmpty()
                || configIndex < 0 || configIndex >= item.getConfigCount()) return null;

        ComparableStack comp = new ComparableStack(mod, 1);
        WeaponModDefinition def = STACK_TO_MOD.get(comp);
        if (def == null) def = STACK_TO_MOD.get(new ComparableStack(mod.getItem()));
        if (def == null) return null;

        ComparableStack gunComp = new ComparableStack(gun.getItem());
        IWeaponMod weaponMod = def.getModForGun(gunComp);
        if (weaponMod == null) {
            weaponMod = def.getDefaultMod();
        }

        return weaponMod;
    }

    public static boolean isRegisteredMod(ItemStack stack) {
        return !stack.isEmpty() && (STACK_TO_MOD.containsKey(new ComparableStack(stack, 1))
                || STACK_TO_MOD.containsKey(new ComparableStack(stack.getItem())));
    }

    public static boolean isApplicable(@NotNull ItemStack gun, @NotNull ItemStack mod,
                                       int configIndex, boolean checkMutex) {
        IWeaponMod weaponMod = getModFromStack(gun, mod, configIndex);
        if (weaponMod == null) return false;

        if (!weaponMod.canApplyTo(gun) || getModId(weaponMod) == null) return false;

        if (checkMutex) {
            List<IWeaponMod> installedMods = getInstalledMods(gun, configIndex);
            for (IWeaponMod installed : installedMods) {
                if (weaponMod == installed) return false;
                for (String slot1 : weaponMod.getSlots()) {
                    for (String slot2 : installed.getSlots()) {
                        if (slot1.equals(slot2)) {
                            return false; // Slot conflict
                        }
                    }
                }
            }
        }

        return true;
    }

    /* VALUE EVALUATION */

    /**
     * Evaluate a value through all installed mods.
     */
    public static <T> T eval(T base, @NotNull ItemStack gun, @NotNull String key,
                             @NotNull Object parent, int configIndex) {
        if (gun.isEmpty()) return base;

        List<IWeaponMod> mods = getInstalledMods(gun, configIndex);
        T result = base;

        for (IWeaponMod mod : mods) {
            result = mod.eval(result, gun, key, parent);
        }

        return result;
    }

    public static SoundEvent evalSound(SoundEvent base, @NotNull ItemStack gun,
                                       @NotNull Object parent, int configIndex) {
        if (gun.isEmpty()) return base;

        List<IWeaponMod> mods = getInstalledMods(gun, configIndex);
        SoundEvent result = base;

        for (IWeaponMod mod : mods) {
            result = mod.evalSound(result, gun, parent);
        }

        return result;
    }

    /* HELPER CLASSES */

    public static class WeaponModDefinition {
        private final Map<ComparableStack, IWeaponMod> modByGun = new HashMap<>();
        private final ItemStack stack;
        private IWeaponMod defaultMod;

        public WeaponModDefinition(@NotNull ItemStack stack) {
            this.stack = stack.copy();
            STACK_TO_MOD.put(new ComparableStack(stack), this);
        }

        public WeaponModDefinition addMod(@NotNull ItemStack gun, @NotNull IWeaponMod mod) {
            return addMod(new ComparableStack(gun), mod);
        }

        public WeaponModDefinition addMod(@NotNull Item gun, @NotNull IWeaponMod mod) {
            return addMod(new ComparableStack(gun), mod);
        }

        public WeaponModDefinition addMod(@NotNull Item[] guns, @NotNull IWeaponMod mod) {
            for (Item gun : guns) {
                addMod(new ComparableStack(gun), mod);
            }
            return this;
        }

        public WeaponModDefinition addMod(@Nullable ComparableStack gun, @NotNull IWeaponMod mod) {
            modByGun.put(gun, mod);
            MOD_TO_STACK.put(mod, stack.copy());

            if (gun != null) {
                // Register mod with gun item
                Item item = gun.getItem();
                if (item instanceof GunItem gunItem) {
                    ComparableStack comp = new ComparableStack(stack);
                    if (!gunItem.recognizedMods.contains(comp)) {
                        gunItem.recognizedMods.add(comp);
                    }
                }
            }

            return this;
        }

        public WeaponModDefinition addDefault(@NotNull IWeaponMod mod) {
            this.defaultMod = mod;
            return addMod((ComparableStack) null, mod);
        }

        @Nullable
        public IWeaponMod getModForGun(@NotNull ComparableStack gun) {
            return modByGun.get(gun);
        }

        @Nullable
        public IWeaponMod getDefaultMod() {
            return defaultMod;
        }

        @NotNull
        public ItemStack getModItem() {
            return stack.copy();
        }
    }

    /* EXAMPLE MOD IMPLEMENTATIONS */

    public static class WeaponModDamage implements IWeaponMod {
        private final float damageMultiplier;
        private final ResourceLocation id;

        public WeaponModDamage(@NotNull ResourceLocation id, float damageMultiplier) {
            this.id = id;
            this.damageMultiplier = damageMultiplier;
        }

        @Override
        public int getModPriority() {
            return 100;
        }

        @Override
        public String[] getSlots() {
            return new String[]{"barrel"};
        }

        @Override
        public <T> T eval(T base, @NotNull ItemStack gun, @NotNull String key, @NotNull Object parent) {
            if ("damage".equals(key) && base instanceof Float) {
                return (T) Float.valueOf((Float) base * damageMultiplier);
            }
            if ("damage".equals(key) && base instanceof Double) {
                return (T) Double.valueOf((Double) base * damageMultiplier);
            }
            return base;
        }

        @Override
        public String getDisplayName() {
            return "Damage Upgrade";
        }

        @Override
        public String getDescription() {
            return String.format("Increases damage by %.0f%%", (damageMultiplier - 1) * 100);
        }
    }

    public static class WeaponModSilencer implements IWeaponMod {
        private final ResourceLocation id;

        public WeaponModSilencer(@NotNull ResourceLocation id) {
            this.id = id;
        }

        @Override
        public int getModPriority() {
            return 50;
        }

        @Override
        public String[] getSlots() {
            return new String[]{"muzzle"};
        }

        @Override
        public <T> T eval(T base, ItemStack gun, String key, Object parent) { return base; }

        @Override
        public SoundEvent evalSound(SoundEvent base, ItemStack gun, Object parent) {
            if (!(parent instanceof Receiver)) return base;
            return gun.is(ModGunItems.GUN_AMAT.get())
                    ? com.hbm.sound.ModSounds.WEAPON_FIRE_SILENSERSHOT.get()
                    : com.hbm.sound.ModSounds.WEAPON_FIRE_SILENCED.get();
        }

        @Override
        public String getDisplayName() {
            return "Silencer";
        }

        @Override
        public String getDescription() {
            return "Reduces weapon noise and muzzle flash";
        }

        @Override
        public void onInstall(@NotNull ItemStack gun, @NotNull ItemStack mod, int index) {
            // Play installation sound
            // Add visual effects
        }
    }

    public static class WeaponModScope implements IWeaponMod {
        private final ResourceLocation id;

        public WeaponModScope(@NotNull ResourceLocation id) {
            this.id = id;
        }

        @Override
        public int getModPriority() {
            return 75;
        }

        @Override
        public String[] getSlots() {
            return new String[]{"optic"};
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T eval(T base, ItemStack gun, String key, Object parent) {
            if (GunConfig.B_HIDECROSSHAIR.equals(key)) return (T) Boolean.TRUE;
            if (GunConfig.O_SCOPETEXTURE.equals(key)) {
                if (gun.is(ModGunItems.GUN_HEAVY_REVOLVER.get()))
                    return (T) com.hbm.items.weapon.sedna.factory.XFactory44.scope_lilmac;
                if (gun.getItem() instanceof GunItem item && item.quality == GunItem.WeaponQuality.UTILITY)
                    return (T) com.hbm.items.weapon.sedna.factory.XFactoryTool.scope;
                return (T) com.hbm.items.weapon.sedna.factory.XFactory556mm.scope;
            }
            return base;
        }

        @Override
        public String getDisplayName() {
            return "Scope";
        }

        @Override
        public String getDescription() {
            return "Improves accuracy and provides zoom capability";
        }
    }
}