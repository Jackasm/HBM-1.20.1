package com.hbm.items;

import com.hbm.datagen.models.ItemModelType;
import com.hbm.items.ammo.ItemAmmo;
import com.hbm.util.HBMEnums;
import com.hbm.util.RefStrings;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import static com.hbm.util.HBMEnums.CreativeTabRegistry.CONSUMABLE_TAB;

public class ModAmmoItems {

    public static final DeferredRegister<Item> AMMO =
            DeferredRegister.create(ForgeRegistries.ITEMS, RefStrings.MODID);

    public static final Map<RegistryObject<Item>, ItemModelType> AMMO_MODELS = new LinkedHashMap<>();
    public static final Map<RegistryObject<Item>, Object[]> AMMO_MODEL_DATA = new LinkedHashMap<>();

    public static RegistryObject<Item> register(HBMEnums.CreativeTabRegistry tab, String name, Supplier<Item> supplier) {
        return ItemRegistryHelper.registerAmmo(tab, name, supplier);
    }

    public static RegistryObject<Item> register(HBMEnums.CreativeTabRegistry tab, String name, Supplier<Item> supplier, 
                                                ItemModelType modelType, Object... modelData) {
        RegistryObject<Item> item = ItemRegistryHelper.registerAmmo(tab, name, supplier);
        AMMO_MODELS.put(item, modelType);
        if (modelData.length > 0) {
            AMMO_MODEL_DATA.put(item, modelData);
        }
        return item;
    }


    public static final RegistryObject<Item> AMMO_STONE = register(CONSUMABLE_TAB, "ammo/ammo_stone",
            () -> new ItemAmmo("stone", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_STONE_AP = register(CONSUMABLE_TAB, "ammo/ammo_stone_ap",
            () -> new ItemAmmo("stone_ap", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_STONE_IRON = register(CONSUMABLE_TAB, "ammo/ammo_stone_iron",
            () -> new ItemAmmo("stone_iron", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_STONE_SHOT = register(CONSUMABLE_TAB, "ammo/ammo_stone_shot",
            () -> new ItemAmmo("stone_shot", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_BP = register(CONSUMABLE_TAB, "ammo/ammo_g12_bp",
            () -> new ItemAmmo("g12_bp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M357_BP = register(CONSUMABLE_TAB, "ammo/ammo_m357_bp",
            () -> new ItemAmmo("m357_bp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M357_SP = register(CONSUMABLE_TAB, "ammo/ammo_m357_sp",
            () -> new ItemAmmo("m357_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M357_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_m357_fmj",
            () -> new ItemAmmo("m357_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M357_JHP = register(CONSUMABLE_TAB, "ammo/ammo_m357_jhp",
            () -> new ItemAmmo("m357_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M357_AP = register(CONSUMABLE_TAB, "ammo/ammo_m357_ap",
            () -> new ItemAmmo("m357_ap", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M357_EXPRESS = register(CONSUMABLE_TAB, "ammo/ammo_m357_express",
            () -> new ItemAmmo("m357_express", new Item.Properties()), ItemModelType.GENERATED);

    // .44 Magnum
    public static final RegistryObject<Item> AMMO_M44_BP = register(CONSUMABLE_TAB, "ammo/ammo_m44_bp",
            () -> new ItemAmmo("m44_bp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M44_SP = register(CONSUMABLE_TAB, "ammo/ammo_m44_sp",
            () -> new ItemAmmo("m44_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M44_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_m44_fmj",
            () -> new ItemAmmo("m44_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M44_JHP = register(CONSUMABLE_TAB, "ammo/ammo_m44_jhp",
            () -> new ItemAmmo("m44_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M44_AP = register(CONSUMABLE_TAB, "ammo/ammo_m44_ap",
            () -> new ItemAmmo("m44_ap", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M44_EXPRESS = register(CONSUMABLE_TAB, "ammo/ammo_m44_express",
            () -> new ItemAmmo("m44_express", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_M44_EQUESTRIAN = register(CONSUMABLE_TAB, "ammo/ammo_m44_equestrian_secret",
            () -> new ItemAmmo("m44_equestrian", new Item.Properties()), ItemModelType.GENERATED);

    // .22 LR
    public static final RegistryObject<Item> AMMO_P22_SP = register(CONSUMABLE_TAB, "ammo/ammo_p22_sp",
            () -> new ItemAmmo("p22_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P22_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_p22_fmj",
            () -> new ItemAmmo("p22_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P22_JHP = register(CONSUMABLE_TAB, "ammo/ammo_p22_jhp",
            () -> new ItemAmmo("p22_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P22_AP = register(CONSUMABLE_TAB, "ammo/ammo_p22_ap",
            () -> new ItemAmmo("p22_ap", new Item.Properties()), ItemModelType.GENERATED);

    // 9mm
    public static final RegistryObject<Item> AMMO_P9_SP = register(CONSUMABLE_TAB, "ammo/ammo_p9_sp",
            () -> new ItemAmmo("p9_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P9_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_p9_fmj",
            () -> new ItemAmmo("p9_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P9_JHP = register(CONSUMABLE_TAB, "ammo/ammo_p9_jhp",
            () -> new ItemAmmo("p9_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P9_AP = register(CONSUMABLE_TAB, "ammo/ammo_p9_ap",
            () -> new ItemAmmo("p9_ap", new Item.Properties()), ItemModelType.GENERATED);

    // .45 ACP
    public static final RegistryObject<Item> AMMO_P45_SP = register(CONSUMABLE_TAB, "ammo/ammo_p45_sp",
            () -> new ItemAmmo("p45_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P45_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_p45_fmj",
            () -> new ItemAmmo("p45_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P45_JHP = register(CONSUMABLE_TAB, "ammo/ammo_p45_jhp",
            () -> new ItemAmmo("p45_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P45_AP = register(CONSUMABLE_TAB, "ammo/ammo_p45_ap",
            () -> new ItemAmmo("p45_ap", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P45_DU = register(CONSUMABLE_TAB, "ammo/ammo_p45_du",
            () -> new ItemAmmo("p45_du", new Item.Properties()), ItemModelType.GENERATED);

    // 5.56mm
    public static final RegistryObject<Item> AMMO_R556_SP = register(CONSUMABLE_TAB, "ammo/ammo_r556_sp",
            () -> new ItemAmmo("r556_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R556_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_r556_fmj",
            () -> new ItemAmmo("r556_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R556_JHP = register(CONSUMABLE_TAB, "ammo/ammo_r556_jhp",
            () -> new ItemAmmo("r556_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R556_AP = register(CONSUMABLE_TAB, "ammo/ammo_r556_ap",
            () -> new ItemAmmo("r556_ap", new Item.Properties()), ItemModelType.GENERATED);

    // 7.62mm
    public static final RegistryObject<Item> AMMO_R762_SP = register(CONSUMABLE_TAB, "ammo/ammo_r762_sp",
            () -> new ItemAmmo("r762_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R762_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_r762_fmj",
            () -> new ItemAmmo("r762_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R762_JHP = register(CONSUMABLE_TAB, "ammo/ammo_r762_jhp",
            () -> new ItemAmmo("r762_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R762_AP = register(CONSUMABLE_TAB, "ammo/ammo_r762_ap",
            () -> new ItemAmmo("r762_ap", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R762_DU = register(CONSUMABLE_TAB, "ammo/ammo_r762_du",
            () -> new ItemAmmo("r762_du", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_R762_HE = register(CONSUMABLE_TAB, "ammo/ammo_r762_he",
            () -> new ItemAmmo("r762_he", new Item.Properties()), ItemModelType.GENERATED);

    // .50 BMG
    public static final RegistryObject<Item> AMMO_BMG50_SP = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_sp",
            () -> new ItemAmmo("bmg50_sp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_FMJ = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_fmj",
            () -> new ItemAmmo("bmg50_fmj", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_JHP = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_jhp",
            () -> new ItemAmmo("bmg50_jhp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_AP = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_ap",
            () -> new ItemAmmo("bmg50_ap", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_DU = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_du",
            () -> new ItemAmmo("bmg50_du", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_SM = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_sm",
            () -> new ItemAmmo("bmg50_sm", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_HE = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_he",
            () -> new ItemAmmo("bmg50_he", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_EQUESTRIAN = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_equestrian_secret",
            () -> new ItemAmmo("bmg50_equestrian", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_BMG50_BLACK = register(CONSUMABLE_TAB, "ammo/ammo_bmg50_black_secret",
            () -> new ItemAmmo("bmg50_black", new Item.Properties()), ItemModelType.GENERATED);

    // 75mm
    public static final RegistryObject<Item> AMMO_B75 = register(CONSUMABLE_TAB, "ammo/ammo_b75",
            () -> new ItemAmmo("b75", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_B75_INC = register(CONSUMABLE_TAB, "ammo/ammo_b75_inc",
            () -> new ItemAmmo("b75_inc", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_B75_EXP = register(CONSUMABLE_TAB, "ammo/ammo_b75_exp",
            () -> new ItemAmmo("b75_exp", new Item.Properties()), ItemModelType.GENERATED);

    // 12 Gauge

    public static final RegistryObject<Item> AMMO_G12_BP_MAGNUM = register(CONSUMABLE_TAB, "ammo/ammo_g12_bp_magnum",
            () -> new ItemAmmo("g12_bp_magnum", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_BP_SLUG = register(CONSUMABLE_TAB, "ammo/ammo_g12_bp_slug",
            () -> new ItemAmmo("g12_bp_slug", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12 = register(CONSUMABLE_TAB, "ammo/ammo_g12",
            () -> new ItemAmmo("g12", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_SLUG = register(CONSUMABLE_TAB, "ammo/ammo_g12_slug",
            () -> new ItemAmmo("g12_slug", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_FLECHETTE = register(CONSUMABLE_TAB, "ammo/ammo_g12_flechette",
            () -> new ItemAmmo("g12_flechette", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_MAGNUM = register(CONSUMABLE_TAB, "ammo/ammo_g12_magnum",
            () -> new ItemAmmo("g12_magnum", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_EXPLOSIVE = register(CONSUMABLE_TAB, "ammo/ammo_g12_explosive",
            () -> new ItemAmmo("g12_explosive", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_PHOSPHORUS = register(CONSUMABLE_TAB, "ammo/ammo_g12_phosphorus",
            () -> new ItemAmmo("g12_phosphorus", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G12_EQUESTRIAN = register(CONSUMABLE_TAB, "ammo/ammo_g12_equestrian_secret",
            () -> new ItemAmmo("g12_equestrian", new Item.Properties()), ItemModelType.GENERATED);

    // 10 Gauge
    public static final RegistryObject<Item> AMMO_G10 = register(CONSUMABLE_TAB, "ammo/ammo_g10",
            () -> new ItemAmmo("g10", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G10_SHRAPNEL = register(CONSUMABLE_TAB, "ammo/ammo_g10_shrapnel",
            () -> new ItemAmmo("g10_shrapnel", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G10_DU = register(CONSUMABLE_TAB, "ammo/ammo_g10_du",
            () -> new ItemAmmo("g10_du", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G10_SLUG = register(CONSUMABLE_TAB, "ammo/ammo_g10_slug",
            () -> new ItemAmmo("g10_slug", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G10_EXPLOSIVE = register(CONSUMABLE_TAB, "ammo/ammo_g10_explosive",
            () -> new ItemAmmo("g10_explosive", new Item.Properties()), ItemModelType.GENERATED);

    // 26mm Flare
    public static final RegistryObject<Item> AMMO_G26_FLARE = register(CONSUMABLE_TAB, "ammo/ammo_g26_flare",
            () -> new ItemAmmo("g26_flare", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G26_FLARE_SUPPLY = register(CONSUMABLE_TAB, "ammo/ammo_g26_flare_supply",
            () -> new ItemAmmo("g26_flare_supply", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G26_FLARE_WEAPON = register(CONSUMABLE_TAB, "ammo/ammo_g26_flare_weapon",
            () -> new ItemAmmo("g26_flare_weapon", new Item.Properties()), ItemModelType.GENERATED);

    // 40mm Grenade
    public static final RegistryObject<Item> AMMO_G40_HE = register(CONSUMABLE_TAB, "ammo/ammo_g40_he",
            () -> new ItemAmmo("g40_he", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G40_HEAT = register(CONSUMABLE_TAB, "ammo/ammo_g40_heat",
            () -> new ItemAmmo("g40_heat", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G40_DEMO = register(CONSUMABLE_TAB, "ammo/ammo_g40_demo",
            () -> new ItemAmmo("g40_demo", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G40_INC = register(CONSUMABLE_TAB, "ammo/ammo_g40_inc",
            () -> new ItemAmmo("g40_inc", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_G40_PHOSPHORUS = register(CONSUMABLE_TAB, "ammo/ammo_g40_phosphorus",
            () -> new ItemAmmo("g40_phosphorus", new Item.Properties()), ItemModelType.GENERATED);

    // Rockets
    public static final RegistryObject<Item> AMMO_ROCKET_MICRO = register(CONSUMABLE_TAB, "ammo/ammo_rocket_micro",
            () -> new ItemAmmo("rocket_micro", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ROCKET_HE = register(CONSUMABLE_TAB, "ammo/ammo_rocket_he",
            () -> new ItemAmmo("rocket_he", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ROCKET_HEAT = register(CONSUMABLE_TAB, "ammo/ammo_rocket_heat",
            () -> new ItemAmmo("rocket_heat", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ROCKET_DEMO = register(CONSUMABLE_TAB, "ammo/ammo_rocket_demo",
            () -> new ItemAmmo("rocket_demo", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ROCKET_INC = register(CONSUMABLE_TAB, "ammo/ammo_rocket_inc",
            () -> new ItemAmmo("rocket_inc", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ROCKET_PHOSPHORUS = register(CONSUMABLE_TAB, "ammo/ammo_rocket_phosphorus",
            () -> new ItemAmmo("rocket_phosphorus", new Item.Properties()), ItemModelType.GENERATED);

    // Flamethrower
    public static final RegistryObject<Item> AMMO_FLAME_DIESEL = register(CONSUMABLE_TAB, "ammo/ammo_flame_diesel",
            () -> new ItemAmmo("flame_diesel", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_FLAME_GAS = register(CONSUMABLE_TAB, "ammo/ammo_flame_gas",
            () -> new ItemAmmo("flame_gas", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_FLAME_NAPALM = register(CONSUMABLE_TAB, "ammo/ammo_flame_napalm",
            () -> new ItemAmmo("flame_napalm", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_FLAME_BALEFIRE = register(CONSUMABLE_TAB, "ammo/ammo_flame_balefire",
            () -> new ItemAmmo("flame_balefire", new Item.Properties()), ItemModelType.GENERATED);

    // Energy
    public static final RegistryObject<Item> AMMO_CAPACITOR = register(CONSUMABLE_TAB, "ammo/ammo_capacitor",
            () -> new ItemAmmo("capacitor", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_CAPACITOR_OVERCHARGE = register(CONSUMABLE_TAB, "ammo/ammo_capacitor_overcharge",
            () -> new ItemAmmo("capacitor_overcharge", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_CAPACITOR_IR = register(CONSUMABLE_TAB, "ammo/ammo_capacitor_ir",
            () -> new ItemAmmo("capacitor_ir", new Item.Properties()), ItemModelType.GENERATED);

    // Tau
    public static final RegistryObject<Item> AMMO_TAU_URANIUM = register(CONSUMABLE_TAB, "ammo/ammo_tau_uranium",
            () -> new ItemAmmo("tau_uranium", new Item.Properties()), ItemModelType.GENERATED);

    // Coilgun
    public static final RegistryObject<Item> AMMO_COIL_TUNGSTEN = register(CONSUMABLE_TAB, "ammo/ammo_coil_tungsten",
            () -> new ItemAmmo("coil_tungsten", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_COIL_FERROURANIUM = register(CONSUMABLE_TAB, "ammo/ammo_coil_ferrouranium",
            () -> new ItemAmmo("coil_ferrouranium", new Item.Properties()), ItemModelType.GENERATED);

    // Nuclear
    public static final RegistryObject<Item> AMMO_NUKE_STANDARD = register(CONSUMABLE_TAB, "ammo/ammo_nuke_standard",
            () -> new ItemAmmo("nuke_standard", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_NUKE_DEMO = register(CONSUMABLE_TAB, "ammo/ammo_nuke_demo",
            () -> new ItemAmmo("nuke_demo", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_NUKE_HIGH = register(CONSUMABLE_TAB, "ammo/ammo_nuke_high",
            () -> new ItemAmmo("nuke_high", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_NUKE_TOTS = register(CONSUMABLE_TAB, "ammo/ammo_nuke_tots",
            () -> new ItemAmmo("nuke_tots", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_NUKE_HIVE = register(CONSUMABLE_TAB, "ammo/ammo_nuke_hive",
            () -> new ItemAmmo("nuke_hive", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_NUKE_BALEFIRE = register(CONSUMABLE_TAB, "ammo/ammo_nuke_balefire",
            () -> new ItemAmmo("nuke_balefire", new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> AMMO_P35_800 = register(CONSUMABLE_TAB, "ammo/ammo_p35_800_secret",
            () -> new ItemAmmo("p35_800", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_P35_800_BL = register(CONSUMABLE_TAB, "ammo/ammo_p35_800_bl_secret",
            () -> new ItemAmmo("p35_800_bl", new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> AMMO_FOLLY_SM = register(CONSUMABLE_TAB, "ammo/ammo_folly_sm_secret",
            () -> new ItemAmmo("folly_sm", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_FOLLY_NUKE = register(CONSUMABLE_TAB, "ammo/ammo_folly_nuke_secret",
            () -> new ItemAmmo("folly_nuke", new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> AMMO_FEXT_SAND = register(CONSUMABLE_TAB, "ammo/ammo_fext_sand",
            () -> new ItemAmmo("fext_sand", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_FEXT_FOAM = register(CONSUMABLE_TAB, "ammo/ammo_fext_foam",
            () -> new ItemAmmo("fext_foam", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_FEXT_CO2 = register(CONSUMABLE_TAB, "ammo/ammo_fext_co2",
            () -> new ItemAmmo("fext_co2", new Item.Properties()), ItemModelType.GENERATED);

    // Cable Tool
    public static final RegistryObject<Item> AMMO_CT_HOOK = register(CONSUMABLE_TAB, "ammo/ammo_ct_hook",
            () -> new ItemAmmo("ct_hook", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_CT_MORTAR = register(CONSUMABLE_TAB, "ammo/ammo_ct_mortar",
            () -> new ItemAmmo("ct_mortar", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_CT_MORTAR_CHARGE = register(CONSUMABLE_TAB, "ammo/ammo_ct_mortar_charge",
            () -> new ItemAmmo("ct_mortar_charge", new Item.Properties()), ItemModelType.GENERATED);


    // Shells
    public static final RegistryObject<Item> AMMO_240_SHELL = register(CONSUMABLE_TAB, "ammo/ammo_shell",
            () -> new ItemAmmo("shell_240_normal", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_240_SHELL_EXPLOSIVE = register(CONSUMABLE_TAB, "ammo/ammo_shell_explosive",
            () -> new ItemAmmo("shell_240_explosive", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_240_SHELL_APFSDS_T = register(CONSUMABLE_TAB, "ammo/ammo_shell_apfsds_t",
            () -> new ItemAmmo("shell_240_apfsds_t", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_240_SHELL_APFSDS_DU = register(CONSUMABLE_TAB, "ammo/ammo_shell_apfsds_du",
            () -> new ItemAmmo("shell_240_apfsds_du", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_240_SHELL_W9 = register(CONSUMABLE_TAB, "ammo/ammo_shell_w9",
            () -> new ItemAmmo("shell_240_w9", new Item.Properties()), ItemModelType.GENERATED);

    // Artillery
    public static final RegistryObject<Item> AMMO_ARTY_STANDARD = register(CONSUMABLE_TAB, "ammo/ammo_arty_standard",
            () -> new ItemAmmo("arty_standard", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_HE = register(CONSUMABLE_TAB, "ammo/ammo_arty_he",
            () -> new ItemAmmo("arty_he", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_HE2 = register(CONSUMABLE_TAB, "ammo/ammo_arty_he2",
            () -> new ItemAmmo("arty_he2", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_WP = register(CONSUMABLE_TAB, "ammo/ammo_arty_wp",
            () -> new ItemAmmo("arty_wp", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_WP_ENHANCED = register(CONSUMABLE_TAB, "ammo/ammo_arty_wp_enhanced",
            () -> new ItemAmmo("arty_wp_enhanced", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_NUKE = register(CONSUMABLE_TAB, "ammo/ammo_arty_nuke",
            () -> new ItemAmmo("arty_nuke", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_NUKE_ENHANCED = register(CONSUMABLE_TAB, "ammo/ammo_arty_nuke_enhanced",
            () -> new ItemAmmo("arty_nuke_enhanced", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_SINKER = register(CONSUMABLE_TAB, "ammo/ammo_arty_sinker",
            () -> new ItemAmmo("arty_sinker", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_MIRV = register(CONSUMABLE_TAB, "ammo/ammo_arty_mirv",
            () -> new ItemAmmo("arty_mirv", new Item.Properties()), ItemModelType.GENERATED);

    public static final RegistryObject<Item> AMMO_ARTY_CHLORINE = register(CONSUMABLE_TAB, "ammo/ammo_arty_chlorine",
            () -> new ItemAmmo("arty_chlorine", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_PHOSGENE = register(CONSUMABLE_TAB, "ammo/ammo_arty_phosgene",
            () -> new ItemAmmo("arty_phosgene", new Item.Properties()), ItemModelType.GENERATED);
    public static final RegistryObject<Item> AMMO_ARTY_MUSTARD = register(CONSUMABLE_TAB, "ammo/ammo_arty_mustard_gas",
            () -> new ItemAmmo("arty_mustard_gas", new Item.Properties()), ItemModelType.GENERATED);

    // DGK
    public static final RegistryObject<Item> AMMO_DGK = register(CONSUMABLE_TAB, "ammo/ammo_dgk",
            () -> new ItemAmmo("dgk", new Item.Properties()), ItemModelType.GENERATED);



    public static void register(IEventBus eventBus) {
        AMMO.register(eventBus);
    }
}
