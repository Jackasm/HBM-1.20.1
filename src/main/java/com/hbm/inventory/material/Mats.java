package com.hbm.inventory.material;


import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;


import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockResourceStone.EnumStoneType;
import com.hbm.inventory.material.NTMMaterial.SmeltingBehavior;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.util.Compat;
import com.hbm.items.ISmeltableMaterial;
import com.hbm.items.ModItems;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.HBMEnums.EnumAshType;
import com.hbm.items.block.ItemBlockResourceStone;
import com.hbm.items.machine.ItemScraps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;


import static com.hbm.inventory.material.MaterialShapes.*;
import static com.hbm.util.ResLocation.ResLocation;

public class Mats {

    public static List<NTMMaterial> orderedList = new ArrayList<>();
    public static HashMap<String, MaterialShapes> prefixByName = new HashMap<>();
    public static HashMap<Integer, NTMMaterial> matById = new HashMap<>();
    public static HashMap<String, NTMMaterial> matByName = new HashMap<>();
    public static HashMap<ComparableStack, List<MaterialStack>> materialEntries = new HashMap<>();
    public static HashMap<String, List<MaterialStack>> materialOreEntries = new HashMap<>();

    public static final int _VS = 0;
    public static final int _AS = 30;
    public static final int _ES = 20_000;

    // Vanilla and vanilla-like
    public static final NTMMaterial MAT_WOOD         = makeNonSmeltable(_VS + 03, names("wood"),           0x896727, 0x281E0B, 0x896727).setAutogen(STOCK, GRIP).n();
    public static final NTMMaterial MAT_IVORY        = makeNonSmeltable(_VS + 04, names("bone"),           0xFFFEEE, 0x797870, 0xEDEBCA).setAutogen(GRIP).n();
    public static final NTMMaterial MAT_STONE        = makeSmeltable(_VS + 00,   names("stone"),     0x7F7F7F, 0x353535, 0x4D2F23).n();
    public static final NTMMaterial MAT_CARBON       = makeAdditive(  699,       names("carbon"),          0x363636, 0x030303, 0x404040).setAutogen(WIRE, BLOCK).n();
    public static final NTMMaterial MAT_COAL         = makeNonSmeltable(600,    names("coal"),            0x363636, 0x030303, 0x404040).setConversion(MAT_CARBON, 2, 1).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_LIGNITE      = makeNonSmeltable(601,    names("lignite"),         0x542D0F, 0x261508, 0x472913).setConversion(MAT_CARBON, 3, 1).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_COALCOKE     = make(           610,       names("coal_coke")).setConversion(MAT_CARBON, 4, 3).n();
    public static final NTMMaterial MAT_PETCOKE      = make(           611,       names("pet_coke")).setConversion(MAT_CARBON, 4, 3).n();
    public static final NTMMaterial MAT_LIGCOKE      = make(           612,       names("lignite_coke")).setConversion(MAT_CARBON, 4, 3).n();
    public static final NTMMaterial MAT_GRAPHITE     = make(           620,       names("graphite")).setConversion(MAT_CARBON, 1, 1).n();
    public static final NTMMaterial MAT_DIAMOND      = makeNonSmeltable(1430,   names("diamond"),         0xFFFFFF, 0x1B7B6B, 0x8CF4E2).setConversion(MAT_CARBON, 1, 1).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_IRON         = makeSmeltable(2600,      names("iron"),            0xFFFFFF, 0x353535, 0xFFA259).setAutogen(FRAGMENT, DUST, PIPE, CASTPLATE, WELDEDPLATE, BLOCK).m();
    public static final NTMMaterial MAT_GOLD         = makeSmeltable(7900,      names("gold"),            0xFFFF8B, 0xC26E00, 0xE8D754).setAutogen(FRAGMENT, WIRE, NUGGET, DUST, DENSEWIRE, CASTPLATE, BLOCK, PLATE, CRYSTAL).m();
    public static final NTMMaterial MAT_REDSTONE     = makeSmeltable(_VS + 01,  names("redstone"),        0xE3260C, 0x700E06, 0xFF1000).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_OBSIDIAN     = makeSmeltable(_VS + 02,  names("obsidian"),  0x3D234D).n();
    public static final NTMMaterial MAT_HEMATITE     = makeAdditive(  2601,      names("hematite"),        0xDFB7AE, 0x5F372E, 0x6E463D).m();
    public static final NTMMaterial MAT_WROUGHTIRON  = makeSmeltable(2602,      names("wrought_iron"), 0xFAAB89).m();
    public static final NTMMaterial MAT_PIGIRON      = makeSmeltable(2603,      names("pig_iron"),   0xFF8B59).m();
    public static final NTMMaterial MAT_METEORICIRON = makeSmeltable(2604,      names("meteoric_iron"), 0x715347).m();
    public static final NTMMaterial MAT_MALACHITE    = makeAdditive(  2901,      names("malachite"),       0xA2F0C8, 0x227048, 0x61AF87).m();
    public static final NTMMaterial MAT_BAUXITE      = makeNonSmeltable(2902,   names("bauxite"),         0xF4BA30, 0xAA320A, 0xE2560F).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_CRYOLITE     = makeNonSmeltable(2903,   names("cryolite"),        0xCBC2A4, 0x8B711F, 0x8B701A).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_ILMENITE     = makeNonSmeltable(2201,   names("ilmenite"),        0x868686, 0x1F1F1F, 0x666666).setAutogen(INGOT, FRAGMENT).n();

    // Radioactive
    public static final NTMMaterial MAT_URANIUM      = makeSmeltable(9200,      names(Compat.isModLoaded(Compat.MOD_GT6) ? "uraninite" : "uranium"),               0xC1C7BD, 0x2B3227, 0x9AA196).setAutogen(FRAGMENT, NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_U233         = makeSmeltable(9233,      names("uranium233", "u233"),            0xC1C7BD, 0x2B3227, 0x9AA196).setAutogen(NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_U235         = makeSmeltable(9235,      names("uranium235", "u235"),            0xC1C7BD, 0x2B3227, 0x9AA196).setAutogen(NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_U238         = makeSmeltable(9238,      names("uranium238", "u238"),            0xC1C7BD, 0x2B3227, 0x9AA196).setAutogen(FRAGMENT, NUGGET, BILLET, DUST, BLOCK, INGOT).m();
    public static final NTMMaterial MAT_THORIUM      = makeSmeltable(9032,      names("thorium232", "th232", "thorium"),           0xBF825F, 0x1C0000, 0xBF825F).setAutogen(FRAGMENT, NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_PLUTONIUM    = makeSmeltable(9400,      names("plutonium"),              0x9AA3A0, 0x111A17, 0x78817E).setAutogen(NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_RGP          = makeSmeltable(9401,      names("plutoniumrg"),            0x9AA3A0, 0x111A17, 0x78817E).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_PU238        = makeSmeltable(9438,      names("plutonium238", "pu238"),           0xFFBC59, 0xFF8E2B, 0x78817E).setAutogen(NUGGET, BILLET, BLOCK, INGOT).m();
    public static final NTMMaterial MAT_PU239        = makeSmeltable(9439,      names("plutonium239", "pu239"),           0x9AA3A0, 0x111A17, 0x78817E).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_PU240        = makeSmeltable(9440,      names("plutonium240", "pu240"),           0x9AA3A0, 0x111A17, 0x78817E).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_PU241        = makeSmeltable(9441,      names("plutonium241", "pu241"),           0x9AA3A0, 0x111A17, 0x78817E).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_RGA          = makeSmeltable(9501,      names("americiumrg"),            0xCEB3B9, 0x3A1C21, 0x93767B).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_AM241        = makeSmeltable(9541,      names("americium241", "am241"),           0xCEB3B9, 0x3A1C21, 0x93767B).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_AM242        = makeSmeltable(9542,      names("americium242", "am242"),           0xCEB3B9, 0x3A1C21, 0x93767B).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_NEPTUNIUM    = makeSmeltable(9337,      names("neptunium237", "np237", "neptunium"),           0xA6B2A6, 0x030F03, 0x647064).setAutogen(NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_POLONIUM     = makeSmeltable(8410,      names("polonium210", "po210", "polonium"),           0x968779, 0x3D1509, 0x715E4A).setAutogen(FRAGMENT, NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_TECHNETIUM   = makeSmeltable(4399,      names("technetium99", "tc99"),            0xFAFFFF, 0x576C6C, 0xCADFDF).setAutogen(FRAGMENT, NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_RADIUM       = makeSmeltable(8826,      names("radium226", "ra226"),           0xFCFCFC, 0xADBFBA, 0xE9FAF6).setAutogen(FRAGMENT, NUGGET, BILLET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_ACTINIUM     = makeSmeltable(8927,      names("actinium227", "ac227"),           0xECE0E0, 0x221616, 0x958989).setAutogen(NUGGET, BILLET).m();
    public static final NTMMaterial MAT_CO60         = makeSmeltable(2760,      names("cobalt60", "co60"),            0xC2D1EE, 0x353554, 0x8F72AE).setAutogen(NUGGET, BILLET, DUST).m();
    public static final NTMMaterial MAT_AU198        = makeSmeltable(7998,      names("gold198", "au198"),           0xFFFF8B, 0xC26E00, 0xE8D754).setAutogen(NUGGET, BILLET, DUST).m();
    public static final NTMMaterial MAT_PB209        = makeSmeltable(8209,      names("lead209", "pb209"),           0xB38A94, 0x12020E, 0x7B535D).setAutogen(NUGGET, BILLET, DUST).m();
    public static final NTMMaterial MAT_SCHRABIDIUM  = makeSmeltable(12626,     names("schrabidium"),           0x32FFFF, 0x005C5C, 0x32FFFF).setAutogen(NUGGET, WIRE, BILLET, DUST, DENSEWIRE, PLATE, CASTPLATE, BLOCK).m();
    public static final NTMMaterial MAT_SOLINIUM     = makeSmeltable(12627,     names("solinium"),           0xA2E6E0, 0x00433D, 0x72B6B0).setAutogen(NUGGET, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_SCHRABIDATE  = makeSmeltable(12600,     names("schrabidate"),             0x77C0D7, 0x39005E, 0x6589B4).setAutogen(DUST, DENSEWIRE, CASTPLATE, BLOCK).m();
    public static final NTMMaterial MAT_SCHRARANIUM  = makeSmeltable(12601,     names("schraranium"),             0x2B3227, 0x2B3227, 0x24AFAC).setAutogen(BLOCK).m();
    public static final NTMMaterial MAT_GHIORSIUM    = makeSmeltable(12836,     names("ghiorsium336", "gh336"),           0xF4EFE1, 0x2A3306, 0xC6C6A1).setAutogen(NUGGET, BILLET, BLOCK).m();

    // Base metals
    public static final NTMMaterial MAT_TITANIUM     = makeSmeltable(2200,      names("titanium"),              0xF7F3F2, 0x4F4C4B, 0xA99E79).setAutogen(FRAGMENT, DUST, PLATE, DENSEWIRE, CASTPLATE, WELDEDPLATE, SHELL, BLOCK).m();
    public static final NTMMaterial MAT_COPPER       = makeSmeltable(2900,      names("copper"),              0xFDCA88, 0x601E0D, 0xC18336).setAutogen(FRAGMENT, WIRE, DUST, PLATE, DENSEWIRE, CASTPLATE, WELDEDPLATE, SHELL, PIPE, BLOCK).m();
    public static final NTMMaterial MAT_TUNGSTEN     = makeSmeltable(7400,      names("tungsten"),               0x868686, 0x000000, 0x977474).setAutogen(FRAGMENT, WIRE, BOLT, DUST, DENSEWIRE, CASTPLATE, WELDEDPLATE, BLOCK, INGOT).m();
    public static final NTMMaterial MAT_ALUMINIUM    = makeSmeltable(1300,      names("aluminium", "aluminum"),              0xFFFFFF, 0x344550, 0xD0B8EB).setAutogen(FRAGMENT, WIRE, DUST, PLATE, CASTPLATE, WELDEDPLATE, SHELL, PIPE, BLOCK).m();
    public static final NTMMaterial MAT_LEAD         = makeSmeltable(8200,      names("lead"),              0xA6A6B2, 0x03030F, 0x646470).setAutogen(FRAGMENT, NUGGET, WIRE, BOLT, DUST, DUSTTINY, PLATE, CASTPLATE, PIPE, BLOCK, CRYSTAL).m();
    public static final NTMMaterial MAT_BISMUTH      = makeSmeltable(8300,      names("bismuth"),              0xB200FF, 0xB200FF, 0xB200FF).setAutogen(FRAGMENT, NUGGET, BILLET, DUST, BLOCK, INGOT).m();
    public static final NTMMaterial MAT_ARSENIC      = makeSmeltable(3300,      names("arsenic"),              0x6CBABA, 0x242525, 0x558080).setAutogen(NUGGET).m();
    public static final NTMMaterial MAT_TANTALIUM    = makeSmeltable(7300,      names("tantalum"),              0xFFFFFF, 0x1D1D36, 0xA89B74).setAutogen(NUGGET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_NEODYMIUM    = makeSmeltable(6000,      names("neodymium"),              0xE6E6B6, 0x1C1C00, 0x8F8F5F).setAutogen(FRAGMENT, NUGGET, DUSTTINY, INGOT, DUST, DENSEWIRE, BLOCK).m();
    public static final NTMMaterial MAT_NIOBIUM      = makeSmeltable(4100,      names("niobium"),              0xB76EC9, 0x2F2D42, 0xD576B1).setAutogen(FRAGMENT, NUGGET, DUSTTINY, DUST, DENSEWIRE, BLOCK).m();
    public static final NTMMaterial MAT_BERYLLIUM    = makeSmeltable(400,       names("beryllium"),              0xB2B2A6, 0x0F0F03, 0xAE9572).setAutogen(FRAGMENT, NUGGET, DUST, BLOCK).m();
    public static final NTMMaterial MAT_EMERALD      = makeNonSmeltable(401,    names("emerald"),         0xBAFFD4, 0x003900, 0x17DD62).setConversion(MAT_BERYLLIUM, 4, 3).setAutogen(FRAGMENT, DUST, GEM, BLOCK).n();
    public static final NTMMaterial MAT_COBALT       = makeSmeltable(2700,      names("cobalt"),              0xC2D1EE, 0x353554, 0x8F72AE).setAutogen(FRAGMENT, NUGGET, DUSTTINY, BILLET, DUST, BLOCK, INGOT).m();
    public static final NTMMaterial MAT_BORON        = makeSmeltable(500,       names("boron"),               0xBDC8D2, 0x29343E, 0xAD72AE).setAutogen(FRAGMENT, DUSTTINY, DUST, BLOCK).m();
    public static final NTMMaterial MAT_BORAX        = makeSmeltable(501,       names("borax"),           0xFFFFFF, 0x946E23, 0xFFECC6).setAutogen(FRAGMENT, INGOT, DUST).n();
    public static final NTMMaterial MAT_LANTHANIUM   = makeSmeltable(5700,      names("lanthanum"),              0xC8E0E0, 0x3B5353, 0xA1B9B9).setAutogen(FRAGMENT, BLOCK).m();
    public static final NTMMaterial MAT_ZIRCONIUM    = makeSmeltable(4000,      names("zirconium"),              0xE3DCBE, 0x3E3719, 0xADA688).setAutogen(FRAGMENT, NUGGET, WIRE, DUSTTINY, BILLET, DUST, CASTPLATE, WELDEDPLATE, BLOCK).m();
    public static final NTMMaterial MAT_SODIUM       = makeSmeltable(1100,      names("sodium"),              0xD3BF9E, 0x3A5A6B, 0x7E9493).setAutogen(FRAGMENT, INGOT, DUST).m();
    public static final NTMMaterial MAT_SODALITE     = makeNonSmeltable(1101,   names("sodalite"),        0xDCE5F6, 0x4927B4, 0x96A7E6).setAutogen(FRAGMENT, GEM).n();
    public static final NTMMaterial MAT_STRONTIUM    = makeSmeltable(3800,      names("strontium"),              0xF1E8BA, 0x271E00, 0xCAC193).setAutogen(FRAGMENT, INGOT, DUST).m();
    public static final NTMMaterial MAT_CALCIUM      = makeSmeltable(2000,      names("calcium"),              0xCFCFA6, 0x747F6E, 0xB7B784).setAutogen(DUST).m();
    public static final NTMMaterial MAT_LITHIUM      = makeSmeltable(300,       names("lithium"),              0xFFFFFF, 0x818181, 0xD6D6D6).setAutogen(FRAGMENT, DUST, BLOCK).m();
    public static final NTMMaterial MAT_SULFUR       = makeNonSmeltable(1600,   names("sulfur"),               0xFCEE80, 0xBDA022, 0xF1DF68).setAutogen(FRAGMENT, DUST, BLOCK).n();
    public static final NTMMaterial MAT_KNO          = makeNonSmeltable(700,    names("saltpeter"),             0xD4D4D4, 0x969696, 0xC9C9C9).setAutogen(FRAGMENT, DUST, BLOCK).n();
    public static final NTMMaterial MAT_FLUORITE     = makeNonSmeltable(900,    names("fluorite"),               0xFFFFFF, 0xB0A192, 0xE1DBD4).setAutogen(FRAGMENT, DUST, BLOCK).n();
    public static final NTMMaterial MAT_PHOSPHORUS   = makeNonSmeltable(1500,   names("red_phosphorus"),           0xCB0213, 0x600006, 0xBA0615).setAutogen(FRAGMENT, DUST, BLOCK).n();
    public static final NTMMaterial MAT_CHLOROCALCITE = makeNonSmeltable(1701,  names("chlorocalcite"),   0xF7E761, 0x475B46, 0xB8B963).setAutogen(FRAGMENT, DUST).n();
    public static final NTMMaterial MAT_MOLYSITE     = makeNonSmeltable(1702,   names("molysite"),        0xF9E97B, 0x216E00, 0xD0D264).setAutogen(FRAGMENT, DUST).n();
    public static final NTMMaterial MAT_CINNABAR     = makeNonSmeltable(8001,   names("cinnabar"),        0xD87070, 0x993030, 0xBF4E4E).setAutogen(FRAGMENT, GEM).n();
    public static final NTMMaterial MAT_CADMIUM      = makeSmeltable(4800,      names("cadmium"),              0xFFFADE, 0x350000, 0xA85600).setAutogen(DUST).m();
    public static final NTMMaterial MAT_SILICON      = makeSmeltable(1400,      names("silicon"),              0xD1D7DF, 0x1A1A3D, 0x878B9E).setAutogen(FRAGMENT, NUGGET, BILLET).m();
    public static final NTMMaterial MAT_ASBESTOS     = makeSmeltable(1401,      names("asbestos"),        0xD8D9CF, 0x616258, 0xB0B3A8).setAutogen(FRAGMENT, BLOCK).n();
    public static final NTMMaterial MAT_OSMIRIDIUM   = makeSmeltable(7699,      names("osmiridium"),      0xDBE3EF, 0x7891BE, 0xACBDD9).setAutogen(NUGGET, CASTPLATE, WELDEDPLATE).m();

    // Alloys
    public static final NTMMaterial MAT_STEEL        = makeSmeltable(_AS + 0,   names("steel"),           0xAFAFAF, 0x0F0F0F, 0x4A4A4A).setAutogen(DUSTTINY, BOLT, WIRE, DUST, PLATE, CASTPLATE, WELDEDPLATE, SHELL, PIPE, BLOCK, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, GRIP).m();
    public static final NTMMaterial MAT_RED_COPPER     = makeSmeltable(_AS + 1, names("red_copper"),        0xFFBA7D, 0xAF1700, 0xE44C0F).setAutogen(WIRE, DUST, DENSEWIRE, BLOCK, INGOT, DUST, DUSTTINY).m();
    public static final NTMMaterial MAT_ALLOY        = makeSmeltable(_AS + 2,   names("advanced_alloy"),           0xFF8330, 0x700000, 0xFF7318).setAutogen(WIRE, DUST, DENSEWIRE, PLATE, CASTPLATE, BLOCK).m();
    public static final NTMMaterial MAT_DURA         = makeSmeltable(_AS + 3,   names("dura_steel"),            0x82A59C, 0x06281E, 0x42665C).setAutogen(BOLT, DUST, PLATE, CASTPLATE, PIPE, BLOCK, INGOT, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, HEAVYRECEIVER, GRIP).m();
    public static final NTMMaterial MAT_DESH         = makeSmeltable(_AS + 12,  names("desh"),            0xFF6D6D, 0x720000, 0xF22929).setAutogen(DUST, CASTPLATE, BLOCK, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, STOCK, GRIP).m();
    public static final NTMMaterial MAT_STAR         = makeSmeltable(_AS + 5,   names("starmetal"),            0xCCCCEA, 0x11111A, 0xA5A5D3).setAutogen(DUST, DENSEWIRE, BLOCK).m();
    public static final NTMMaterial MAT_FERRO        = makeSmeltable(_AS + 7,   names("ferrouranium"),           0xB7B7C9, 0x101022, 0x6B6B8B).setAutogen(CASTPLATE, HEAVYBARREL, HEAVYRECEIVER).m();
    public static final NTMMaterial MAT_TCALLOY      = makeSmeltable(_AS + 6,   names("technetium"),         0xD4D6D6, 0x323D3D, 0x9CA6A6).setAutogen(DUST, CASTPLATE, WELDEDPLATE, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, HEAVYRECEIVER).m();
    public static final NTMMaterial MAT_CDALLOY      = makeSmeltable(_AS + 13,  names("cadmium_steel"),         0xF7DF8F, 0x604308, 0xFBD368).setAutogen(CASTPLATE, WELDEDPLATE, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, HEAVYRECEIVER).m();
    public static final NTMMaterial MAT_BBRONZE      = makeSmeltable(_AS + 16,  names("bismuth_bronze"),         0xE19A69, 0x485353, 0x987D65).setAutogen(CASTPLATE, LIGHTBARREL, LIGHTRECEIVER, HEAVYRECEIVER, INGOT).m();
    public static final NTMMaterial MAT_ABRONZE      = makeSmeltable(_AS + 17,  names("arsenic_bronze"),         0xDB9462, 0x203331, 0x77644D).setAutogen(CASTPLATE, LIGHTBARREL, LIGHTRECEIVER, HEAVYRECEIVER, INGOT).m();
    public static final NTMMaterial MAT_BSCCO        = makeSmeltable(_AS + 18,  names("bscco"),           0x767BF1, 0x000000, 0x5E62C0).setAutogen(DENSEWIRE).m();
    public static final NTMMaterial MAT_MAGTUNG      = makeSmeltable(_AS + 8,   names("magnetized_tungsten"),         0x22A2A2, 0x0F0F0F, 0x22A2A2).setAutogen(WIRE, DUST, DENSEWIRE, BLOCK, INGOT).m();
    public static final NTMMaterial MAT_CMB          = makeSmeltable(_AS + 9,   names("cmb_steel"),             0x6F6FB4, 0x000011, 0x6F6FB4).setAutogen(DUST, PLATE, CASTPLATE, WELDEDPLATE, BLOCK).m();
    public static final NTMMaterial MAT_DNT          = makeSmeltable(_AS + 15,  names("dnt"),             0x7582B9, 0x16000E, 0x455289).setAutogen(DUST, DENSEWIRE, BLOCK).m();
    public static final NTMMaterial MAT_FLUX         = makeAdditive(_AS + 10,   names("flux"),      0xF1E0BB, 0x6F6256, 0xDECCAD).setAutogen(DUST).n();
    public static final NTMMaterial MAT_SLAG         = makeSmeltable(_AS + 11,  names("slag"),            0x554940, 0x34281F, 0x6C6562).setAutogen(BLOCK).n();
    public static final NTMMaterial MAT_MUD          = makeSmeltable(_AS + 14,  names("watz_mud"),             0xBCB5A9, 0x481213, 0x96783B).n();
    public static final NTMMaterial MAT_GUNMETAL     = makeSmeltable(_AS + 19,  names("gunmetal"),        0xFFEF3F, 0xAD3600, 0xF9C62C).setAutogen(LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, HEAVYRECEIVER, MECHANISM, STOCK, GRIP, INGOT, PLATE).n();
    public static final NTMMaterial MAT_WEAPONSTEEL  = makeSmeltable(_AS + 20,  names("weapon_steel"),     0xA0A0A0, 0x000000, 0x808080).setAutogen(CASTPLATE, SHELL, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, HEAVYRECEIVER, MECHANISM, STOCK, GRIP).n();
    public static final NTMMaterial MAT_SATURN       = makeSmeltable(_AS + 4,   names("saturnite"),           0x3AC4DA, 0x09282C, 0x30A4B7).setAutogen(PLATE, CASTPLATE, SHELL, BLOCK, LIGHTBARREL, HEAVYBARREL, LIGHTRECEIVER, HEAVYRECEIVER, MECHANISM, STOCK, GRIP).m();

    // Extension
    public static final NTMMaterial MAT_AUSTRALIUM = makeSmeltable(_ES + 6, names("australium"), 0xFFCC29).setAutogen(NUGGET, INGOT, DUST, BILLET, BLOCK).m();
    public static final NTMMaterial MAT_RAREEARTH    = makeNonSmeltable(_ES + 00, names("rare_earth"),    0xC1BDBD, 0x384646, 0x7B7F7F).setAutogen(FRAGMENT).n();
    public static final NTMMaterial MAT_POLYMER      = makeNonSmeltable(_ES + 01, names("polymer"),      0x363636, 0x040404, 0x272727).setAutogen(STOCK, GRIP).n();
    public static final NTMMaterial MAT_BAKELITE     = makeNonSmeltable(_ES + 02, names("bakelite"),     0xF28086, 0x2B0608, 0xC93940).setAutogen(STOCK, GRIP).n();
    public static final NTMMaterial MAT_RUBBER       = makeNonSmeltable(_ES + 03, names("rubber"),       0x817F75, 0x0F0D03, 0x4B4A3F).setAutogen(PIPE, GRIP).n();
    public static final NTMMaterial MAT_POLYCARBONATE = makeNonSmeltable(_ES + 04, names("polycarbonate"),           0xEDE7C4, 0x908A67, 0xE1DBB8).setAutogen(STOCK, GRIP).n();
    public static final NTMMaterial MAT_PVC          = makeNonSmeltable(_ES + 05, names("pvc"),          0xFCFCFC, 0x9F9F9F, 0xF0F0F0).setAutogen(STOCK, GRIP).n();

    static {
        // Теперь все MaterialShapes уже созданы, можно безопасно заполнить prefixByName
        MaterialShapes.registerPrefixes();
    }

    public static void registerMaterialEntries() {
        registerMaterial(new MaterialStack(MAT_COAL, INGOT.q(1)), Items.COAL, ModItems.POWDER_COAL.get());
        registerMaterial(new MaterialStack(MAT_CARBON, NUGGET.q(3)), Items.CHARCOAL);
        registerMaterial(new MaterialStack(MAT_CARBON, INGOT.q(1)), ModItems.INGOT_GRAPHITE.get());
        registerMaterial(new MaterialStack(MAT_CARBON, BLOCK.q(1)), ModItems.BLOCK_GRAPHITE.get());
        registerMaterial(new MaterialStack(MAT_STONE, BLOCK.q(1)), Items.STONE, Items.COBBLESTONE);
        registerMaterial(new MaterialStack(MAT_OBSIDIAN, BLOCK.q(1)), Items.OBSIDIAN);
        registerMaterial(new MaterialStack(MAT_IRON, INGOT.q(6, 16)), Items.RAIL);
        registerMaterial(new MaterialStack(MAT_IRON, INGOT.q(5)), Items.MINECART);
        registerMaterial(new MaterialStack(MAT_GOLD, INGOT.q(6, 6)), new MaterialStack(MAT_REDSTONE, DUST.q(1, 6)),
                Items.POWERED_RAIL);
        registerMaterial(new MaterialStack(MAT_IRON, INGOT.q(6, 6)), new MaterialStack(MAT_REDSTONE, DUST.q(1, 6)),
                Items.DETECTOR_RAIL);
        registerMaterial(new MaterialStack(MAT_REDSTONE, DUST.q(1)), Items.REDSTONE);

        registerMaterial(new MaterialStack(MAT_TITANIUM, INGOT.q(3)), ModItems.BLADE_TITANIUM.get(), ModItems.STAMP_TITANIUM_FLAT.get());
        registerMaterial(new MaterialStack(MAT_TUNGSTEN, INGOT.q(3)), ModItems.BLADE_TUNGSTEN.get());
        registerMaterial(new MaterialStack(MAT_STEEL, INGOT.q(4)), ModItems.BLADES_STEEL.get());
        registerMaterial(new MaterialStack(MAT_TITANIUM, INGOT.q(4)), ModItems.BLADES_TITANIUM.get());
        registerMaterial(new MaterialStack(MAT_STONE, INGOT.q(3)), ModItems.STAMP_STONE_FLAT.get());
        registerMaterial(new MaterialStack(MAT_IRON, INGOT.q(3)), ModItems.STAMP_IRON_FLAT.get());
        registerMaterial(new MaterialStack(MAT_STEEL, INGOT.q(3)), ModItems.STAMP_STEEL_FLAT.get());
        registerMaterial(new MaterialStack(MAT_OBSIDIAN, INGOT.q(3)), ModItems.STAMP_OBSIDIAN_FLAT.get());
        registerMaterial(new MaterialStack(MAT_GUNMETAL, PLATE.q(1, 4)), ModItems.CASING_SMALL.get());
        registerMaterial(new MaterialStack(MAT_WEAPONSTEEL, PLATE.q(1, 4)), ModItems.CASING_SMALL_STEEL.get());
        registerMaterial(new MaterialStack(MAT_GUNMETAL, PLATE.q(1, 2)), ModItems.CASING_LARGE.get());
        registerMaterial(new MaterialStack(MAT_WEAPONSTEEL, PLATE.q(1, 2)), ModItems.CASING_LARGE_STEEL.get());
        registerMaterial(new MaterialStack(MAT_ALUMINIUM, INGOT.q(1)), new MaterialStack(MAT_SODIUM, INGOT.q(1)),
                ModItems.CHUNK_ORE_CRYOLITE.get());

        registerOre(MAT_IRON, INGOT.q(2), new MaterialStack(MAT_TITANIUM, NUGGET.q(3)),
                Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE, ModBlocks.ORE_GNEISS_IRON.get(), ModBlocks.ORE_METEOR_IRON.get());
        registerOre(MAT_TITANIUM, INGOT.q(2), new MaterialStack(MAT_IRON, NUGGET.q(3)),
                ModBlocks.ORE_TITANIUM.get(), ModBlocks.ORE_TITANIUM_DEEPSLATE.get());
        registerOre(MAT_TUNGSTEN, INGOT.q(2), null,
                ModBlocks.ORE_TUNGSTEN.get(), ModBlocks.ORE_TUNGSTEN_DEEPSLATE.get(), ModBlocks.ORE_NETHER_TUNGSTEN.get());
        registerOre(MAT_ALUMINIUM, INGOT.q(2), new MaterialStack(MAT_SODIUM, NUGGET.q(3)),
                ModBlocks.ORE_ALUMINIUM.get(), ModBlocks.ORE_ALUMINIUM_DEEPSLATE.get(), ModBlocks.ORE_METEOR_ALUMINIUM.get());
        registerOre(MAT_CARBON, GEM.q(3), null, Items.COAL_ORE, Items.DEEPSLATE_COAL_ORE, ModBlocks.ORE_NETHER_COAL.get());
        registerOre(MAT_GOLD, INGOT.q(2), new MaterialStack(MAT_LEAD, NUGGET.q(3)),
                Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE, ModBlocks.ORE_GNEISS_GOLD.get());
        registerOre(MAT_URANIUM, INGOT.q(2), new MaterialStack(MAT_LEAD, NUGGET.q(3)),
                ModBlocks.ORE_URANIUM.get(), ModBlocks.ORE_URANIUM_DEEPSLATE.get(),
                ModBlocks.ORE_NETHER_URANIUM.get(), ModBlocks.ORE_GNEISS_URANIUM.get());
        registerOre(MAT_THORIUM, INGOT.q(2), new MaterialStack(MAT_URANIUM, NUGGET.q(3)),
                ModBlocks.ORE_THORIUM.get(), ModBlocks.ORE_THORIUM_DEEPSLATE.get());
        registerOre(MAT_COPPER, INGOT.q(2), null,
                Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE, ModBlocks.ORE_GNEISS_COPPER.get(), ModBlocks.ORE_METEOR_COPPER.get());
        registerOre(MAT_LEAD, INGOT.q(2), new MaterialStack(MAT_GOLD, NUGGET.q(1)),
                ModBlocks.ORE_LEAD.get(), ModBlocks.ORE_LEAD_DEEPSLATE.get());
        registerOre(MAT_BERYLLIUM, INGOT.q(2), null, ModBlocks.ORE_BERYLLIUM.get(), ModBlocks.ORE_BERYLLIUM_DEEPSLATE.get());
        registerOre(MAT_COBALT, INGOT.q(1), null,
                ModBlocks.ORE_COBALT.get(), ModBlocks.ORE_COBALT_DEEPSLATE.get(),
                ModBlocks.ORE_NETHER_COBALT.get(), ModBlocks.ORE_METEOR_COBALT.get());
        registerOre(MAT_REDSTONE, INGOT.q(4), null, Items.REDSTONE_ORE, Items.DEEPSLATE_REDSTONE_ORE);

        registerMaterial(new MaterialStack(MAT_IRON, INGOT.q(1)), Items.RAW_IRON);
        registerMaterial(new MaterialStack(MAT_COPPER, INGOT.q(1)), Items.RAW_COPPER);
        registerMaterial(new MaterialStack(MAT_GOLD, INGOT.q(1)), Items.RAW_GOLD);
        registerMaterial(new MaterialStack(MAT_IRON, BLOCK.q(1)), Items.RAW_IRON_BLOCK);
        registerMaterial(new MaterialStack(MAT_COPPER, BLOCK.q(1)), Items.RAW_COPPER_BLOCK);
        registerMaterial(new MaterialStack(MAT_GOLD, BLOCK.q(1)), Items.RAW_GOLD_BLOCK);
        registerMaterial(new MaterialStack(MAT_ALUMINIUM, INGOT.q(1)), ModItems.RAW_ALUMINIUM.get());
        registerMaterial(new MaterialStack(MAT_BERYLLIUM, INGOT.q(1)), ModItems.RAW_BERYLLIUM.get());
        registerMaterial(new MaterialStack(MAT_COBALT, INGOT.q(1)), ModItems.RAW_COBALT.get());
        registerMaterial(new MaterialStack(MAT_LEAD, INGOT.q(1)), ModItems.RAW_LEAD.get());
        registerMaterial(new MaterialStack(MAT_PLUTONIUM, INGOT.q(1)), ModItems.RAW_PLUTONIUM.get());
        registerMaterial(new MaterialStack(MAT_THORIUM, INGOT.q(1)), ModItems.RAW_THORIUM.get());
        registerMaterial(new MaterialStack(MAT_TITANIUM, INGOT.q(1)), ModItems.RAW_TITANIUM.get());
        registerMaterial(new MaterialStack(MAT_TUNGSTEN, INGOT.q(1)), ModItems.RAW_TUNGSTEN.get());
        registerMaterial(new MaterialStack(MAT_URANIUM, INGOT.q(1)), ModItems.RAW_URANIUM.get());
        registerMaterial(new MaterialStack(MAT_SCHRABIDIUM, INGOT.q(1)), ModItems.RAW_SCHRABIDIUM.get());
        registerMaterial(new MaterialStack(MAT_AUSTRALIUM, NUGGET.q(1)), ModItems.RAW_AUSTRALIUM.get(), ModBlocks.ORE_AUSTRALIUM.get());

        registerMaterial(new MaterialStack(MAT_MUD, INGOT.q(1)), ModItems.INGOT_MUD.get());
        registerMaterial(new MaterialStack(MAT_BSCCO, INGOT.q(1)), ModItems.INGOT_BSCCO.get());
        registerMaterialVariant(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), EnumAshType.WOOD), MAT_CARBON, NUGGET.q(1));
        registerMaterialVariant(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), EnumAshType.COAL), MAT_CARBON, NUGGET.q(2));
        registerMaterialVariant(ItemEnumMulti.stackFromEnum(ModItems.POWDER_ASH.get(), EnumAshType.MISC), MAT_CARBON, NUGGET.q(1));

        registerMaterial(new MaterialStack(MAT_FLUX, DUST.q(1)), ModItems.POWDER_FLUX.get());
        registerMaterialVariant(ItemBlockResourceStone.withType(EnumStoneType.LIMESTONE), MAT_FLUX, DUST.q(10));
        // One limestone block yields four powders in the shredder.
        registerMaterial(new MaterialStack(MAT_FLUX, DUST.q(10, 4)), ModItems.POWDER_LIMESTONE.get());
        registerMaterialVariant(ItemBlockResourceStone.withType(EnumStoneType.HEMATITE), MAT_HEMATITE, INGOT.q(1));
        registerMaterialVariant(ItemBlockResourceStone.withType(EnumStoneType.MALACHITE), MAT_MALACHITE, INGOT.q(6));
    }

    private static void registerOre(NTMMaterial material, int amount, MaterialStack byproduct, ItemLike... items) {
        MaterialStack metal = new MaterialStack(material, amount);
        MaterialStack stone = new MaterialStack(MAT_STONE, QUART.q(1));
        List<MaterialStack> outputs = byproduct == null ? List.of(metal, stone) : List.of(metal, byproduct, stone);
        for (ItemLike item : items) {
            materialEntries.put(new ComparableStack(item.asItem()), outputs);
        }
    }

    private static void registerMaterial(MaterialStack output, ItemLike... items) {
        for (ItemLike item : items) {
            materialEntries.put(new ComparableStack(item.asItem()), List.of(output));
        }
    }

    private static void registerMaterial(MaterialStack output, MaterialStack byproduct, ItemLike item) {
        materialEntries.put(new ComparableStack(item.asItem()), List.of(output, byproduct));
    }

    private static void registerMaterialVariant(ItemStack item, NTMMaterial material, int amount) {
        materialEntries.put(new ComparableStack(item), List.of(new MaterialStack(material, amount)));
    }

    // Helper methods
    public static NTMMaterial makeSmeltable(int id, String[] names, int color) {
        return makeSmeltable(id, names, color, color, color);
    }

    public static NTMMaterial make(int id, String[] names) {
        return new NTMMaterial(id, names);
    }

    public static NTMMaterial makeSmeltable(int id, String[] names, int solidColorLight, int solidColorDark, int moltenColor) {
        return new NTMMaterial(id, names).smeltable(SmeltingBehavior.SMELTABLE)
                .setSolidColor(solidColorLight, solidColorDark).setMoltenColor(moltenColor);
    }

    public static NTMMaterial makeAdditive(int id, String[] names, int solidColorLight, int solidColorDark, int moltenColor) {
        return new NTMMaterial(id, names).smeltable(SmeltingBehavior.ADDITIVE)
                .setSolidColor(solidColorLight, solidColorDark).setMoltenColor(moltenColor);
    }

    public static NTMMaterial makeNonSmeltable(int id, String[] names, int solidColorLight, int solidColorDark, int moltenColor) {
        return new NTMMaterial(id, names).smeltable(SmeltingBehavior.NOT_SMELTABLE)
                .setSolidColor(solidColorLight, solidColorDark).setMoltenColor(moltenColor);
    }

    private static String[] names(String... names) {
        return names;
    }

    // MaterialStack
    public static class MaterialStack {
        public final NTMMaterial material;
        public int amount;

        public MaterialStack(NTMMaterial material, int amount) {
            this.material = material;
            this.amount = amount;
        }

        public MaterialStack copy() {
            return new MaterialStack(material, amount);
        }
    }

    public static String formatAmount(int amount, boolean showInMb) {
        if (showInMb) return (amount * 2) + "mB";

        StringBuilder format = new StringBuilder();
        int blocks = amount / BLOCK.q(1);
        amount -= BLOCK.q(blocks);
        int ingots = amount / INGOT.q(1);
        amount -= INGOT.q(ingots);
        int nuggets = amount / NUGGET.q(1);
        amount -= NUGGET.q(nuggets);
        int quanta = amount;

        if (blocks > 0) format.append(blocks).append(" ").append(Component.translatable(blocks == 1 ? "matshape.block" : "matshape.blocks").getString()).append(" ");
        if (ingots > 0) format.append(ingots).append(" ").append(Component.translatable(ingots == 1 ? "matshape.ingot" : "matshape.ingots").getString()).append(" ");
        if (nuggets > 0) format.append(nuggets).append(" ").append(Component.translatable(nuggets == 1 ? "matshape.nugget" : "matshape.nuggets").getString()).append(" ");
        if (quanta > 0) format.append(quanta).append(" ").append(Component.translatable(quanta == 1 ? "matshape.quantum" : "matshape.quanta").getString()).append(" ");

        return format.toString().trim();
    }

    public static List<MaterialStack> getSmeltingMaterialsFromItem(ItemStack stack) {
        if (stack.isEmpty()) return Collections.emptyList();

        List<MaterialStack> result = new ArrayList<>();

        // 0. Приоритетная проверка для мультипредметов
        if (checkSmeltableMaterial(stack, result)) return result;

        // 1. Прямые записи (materialEntries)
        if (checkDirectEntries(stack, result)) return result;

        // 2. Поиск по тегам (OreDict)
        if (checkTags(stack, result)) return result;

        // 3. Универсальный поиск по имени предмета (autogen)
        if (checkAutogenName(stack, result)) return result;

        // 4. Запасной вариант: forge-теги
        if (checkForgeTags(stack, result)) return result;

        // 5. Обработка мусора (ItemScraps)
        checkScraps(stack, result);

        return result;
    }

    // Вспомогательная функция: добавляет MaterialStack с учётом конверсии при переплавке
    private static void addWithConversion(List<MaterialStack> list, MaterialStack ms) {
        if (ms.material.smeltsInto != ms.material) {
            int amount = ms.amount * ms.material.convOut / ms.material.convIn;
            list.add(new MaterialStack(ms.material.smeltsInto, amount));
        } else {
            list.add(ms.copy());
        }
    }

    // 0. Проверка мультипредметов через ISmeltableMaterial
    private static boolean checkSmeltableMaterial(ItemStack stack, List<MaterialStack> result) {
        if (stack.getItem() instanceof ISmeltableMaterial smeltable) {
            MaterialStack ms = smeltable.getMaterialStack(stack);
            if (ms != null && ms.amount > 0) {
                addWithConversion(result, ms);
                return true;
            }
        }
        return false;
    }

    // 1. Проверка прямых записей (materialEntries)
    private static boolean checkDirectEntries(ItemStack stack, List<MaterialStack> result) {
        List<MaterialStack> direct = materialEntries.get(new ComparableStack(stack).makeSingular());
        if (direct != null) {
            for (MaterialStack ms : direct) {
                if (ms != null) addWithConversion(result, ms);
            }
            return !result.isEmpty();
        }
        return false;
    }

    // 2. Поиск по тегам (OreDict)
    private static boolean checkTags(ItemStack stack, List<MaterialStack> result) {
        for (var tag : stack.getTags().toList()) {
            String tagName = tag.location().toString();

            // 2a. Записи по тегу (materialOreEntries)
            if (checkOreEntries(tagName, result)) return true;

            // 2b. Разбор префикса из тега (например, forge:ingots/iron)
            if (checkTagPrefix(tag, result)) return true;
        }
        return false;
    }

    // 2a. Записи по тегу (materialOreEntries)
    private static boolean checkOreEntries(String tagName, List<MaterialStack> result) {
        List<MaterialStack> fromOreEntries = materialOreEntries.get(tagName);
        if (fromOreEntries != null) {
            for (MaterialStack ms : fromOreEntries) {
                if (ms != null) addWithConversion(result, ms);
            }
            return !result.isEmpty();
        }
        return false;
    }

    // 2b. Разбор префикса из тега
    private static boolean checkTagPrefix(TagKey<?> tag, List<MaterialStack> result) {
        String tagPath = tag.location().getPath();

        for (var prefixEntry : Mats.prefixByName.entrySet()) {
            String prefix = prefixEntry.getKey();
            String materialName = null;

            if (tagPath.startsWith(prefix + "s/")) {
                materialName = tagPath.substring(prefix.length() + 2);
            } else if (tagPath.startsWith(prefix + "/")) {
                materialName = tagPath.substring(prefix.length() + 1);
            }

            if (materialName != null) {
                NTMMaterial material = Mats.matByName.get(materialName);
                if (material != null && prefixEntry.getValue().q(1) > 0 && material.smeltable != SmeltingBehavior.NOT_SMELTABLE) {
                    int amount = prefixEntry.getValue().q(1);
                    addWithConversion(result, new MaterialStack(material, amount));
                    return true;
                }
            }
        }
        return false;
    }

    // 3. Универсальный поиск по имени предмета (autogen)
    private static boolean checkAutogenName(ItemStack stack, List<MaterialStack> result) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) return false;

        String path = itemId.getPath();

        // 3a. Форматы: shape_material или shapes_material
        if (checkShapeName(path, result)) return true;

        // 3b. raw_material или material_ore
        if (checkOreAndRawName(path, result)) return true;

        return false;
    }

    // 3a. Поиск по формату shape_material или shapes_material
    private static boolean checkShapeName(String path, List<MaterialStack> result) {
        for (NTMMaterial material : Mats.orderedList) {
            for (MaterialShapes shape : material.autogen) {
                if (shape == null || shape.noAutogen) continue;
                for (String matName : material.names) {
                    String singular = shape.name() + "_" + matName;
                    String plural = shape.name() + "s_" + matName;
                    if (path.equals(singular) || path.equals(plural)) {
                        addWithConversion(result, new MaterialStack(material, shape.q(1)));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // 3b. Поиск raw_material, ore_material, ore_material_deepslate
    private static boolean checkOreAndRawName(String path, List<MaterialStack> result) {
        for (var entry : Mats.matByName.entrySet()) {
            String matName = entry.getKey();

            if (path.equals("raw_" + matName)) {
                addWithConversion(result, new MaterialStack(entry.getValue(), INGOT.q(1)));
                return true;
            }

            if (path.equals("ore_" + matName)) {
                addWithConversion(result, new MaterialStack(entry.getValue(), INGOT.q(1)));
                return true;
            }

            if (path.equals("ore_" + matName + "_deepslate")) {
                addWithConversion(result, new MaterialStack(entry.getValue(), INGOT.q(1)));
                return true;
            }
        }
        return false;
    }

    // 4. Запасной вариант: forge-теги (ingots, plates, dusts, blocks)
    private static boolean checkForgeTags(ItemStack stack, List<MaterialStack> result) {
        for (var entry : Mats.matByName.entrySet()) {
            String matName = entry.getKey();
            NTMMaterial material = entry.getValue();

            if (stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "raw_materials/" + matName)))) {
                addWithConversion(result, new MaterialStack(material, INGOT.q(1)));
                return true;
            }

            if (stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "storage_blocks/raw_" + matName)))) {
                addWithConversion(result, new MaterialStack(material, BLOCK.q(1)));
                return true;
            }

            // Блоки
            if (stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "blocks/" + matName))) ||
                    stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "storage_blocks/" + matName)))) {
                addWithConversion(result, new MaterialStack(material, BLOCK.q(1)));
                return true;
            }

            // Маленькая пыль
            if (stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "dusts_tiny/" + matName)))) {
                addWithConversion(result, new MaterialStack(material, DUSTTINY.q(1)));
                return true;
            }

            // Пластины
            if (stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "plates/" + matName)))) {
                addWithConversion(result, new MaterialStack(material, PLATE.q(1)));
                return true;
            }

            // Слитки
            if (stack.is(TagKey.create(Registries.ITEM, ResLocation("forge", "ingots/" + matName)))) {
                addWithConversion(result, new MaterialStack(material, INGOT.q(1)));
                return true;
            }
        }
        return false;
    }

    // 5. Обработка мусора (ItemScraps)
    private static void checkScraps(ItemStack stack, List<MaterialStack> result) {
        if (stack.getItem() == ModItems.SCRAPS.get()) {
            MaterialStack contents = ItemScraps.getMats(stack);
            if (contents != null) {
                addWithConversion(result, contents);
            }
        }
    }
}