package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.common.AStack;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PlasmaForgeRecipes extends GenericRecipes<PlasmaForgeRecipe> {
    public static final PlasmaForgeRecipes INSTANCE = new PlasmaForgeRecipes();
    private PlasmaForgeRecipes() {}
    @Override public int inputItemLimit() { return 12; }
    @Override public int inputFluidLimit() { return 1; }
    @Override public int outputItemLimit() { return 1; }
    @Override public int outputFluidLimit() { return 1; }
    @Override public String getFileName() { return "hbmPlasmaForge.json"; }
    @Override public PlasmaForgeRecipe instantiateRecipe(String name) { return new PlasmaForgeRecipe(name); }
    private static AStack in(Item item, int count) { return new ComparableStack(item,count); }
    private PlasmaForgeRecipe recipe(String id,long ignition,int duration,long power,ItemStack out,AStack... inputs) {
        var r = new PlasmaForgeRecipe("plsm."+id).setInputEnergy(ignition);
        r.setup(duration,power).inputItems(inputs).outputItems(out);
        return r;
    }
    private void weld(String id,int duration,long power,Item cast,Item welded,FluidStackHBM... fluid) {
        var r=recipe("weld"+id,500000,duration,power,new ItemStack(welded),in(cast,2));
        if(fluid.length>0) r.inputFluids(fluid);
        r.setGroup("autoswitch.weldPlates",this);
        register(r);
    }
    @Override public void registerDefaults() {
        if(!recipeOrderedList.isEmpty()) return;
        register(recipe("plateeuphemium",1000000,600,10000000,new ItemStack(ModItems.PLATE_EUPHEMIUM.get(),4),
                in(ModItems.INGOT_EUPHEMIUM.get(),4),in(ModItems.POWDER_ASTATINE.get(),3),in(ModItems.POWDER_BISMUTH.get(),1),
                in(ModItems.GEM_VOLCANIC.get(),1),in(ModItems.INGOT_OSMIRIDIUM.get(),1)));
        register(recipe("platednt",1000000,600,10000000,new ItemStack(ModItems.PLATE_DINEUTRONIUM.get(),4),
                in(ModItems.INGOT_DINEUTRONIUM.get(),4),in(ModItems.POWDER_SPARK_MIX.get(),2),in(ModItems.INGOT_DESH.get(),1)));
        var emitter = recipe("dfcemitter", 50_000_000, 1_200, 10_000_000, new ItemStack(ModItems.DFC_EMITTER.get()),
                in(ModItems.PLATE_WELDED_OSMIRIDIUM.get(), 16), in(ModItems.WIRE_DENSE_STARMETAL.get(), 16),
                in(ModItems.CIRCUIT_CONTROLLER_QUANTUM.get(), 8), in(ModItems.CIRCUIT_CRYSTAL.get(), 4));
        emitter.inputFluids(new FluidStackHBM(Fluids.STELLAR_FLUX.get(), 4_000));
        register(emitter);
        weld("iron",50,100,ModItems.PLATE_CAST_IRON.get(),ModItems.PLATE_WELDED_IRON.get());
        weld("steel",50,500,ModItems.PLATE_CAST_STEEL.get(),ModItems.PLATE_WELDED_STEEL.get());
        weld("copper",50,1000,ModItems.PLATE_CAST_COPPER.get(),ModItems.PLATE_WELDED_COPPER.get());
        weld("titanium",300,50000,ModItems.PLATE_CAST_TITANIUM.get(),ModItems.PLATE_WELDED_TITANIUM.get());
        weld("zirconium",300,10000,ModItems.PLATE_CAST_ZIRCONIUM.get(),ModItems.PLATE_WELDED_ZIRCONIUM.get());
        weld("aluminium",150,10000,ModItems.PLATE_CAST_ALUMINIUM.get(),ModItems.PLATE_WELDED_ALUMINIUM.get());
        weld("tcalloy",600,1000000,ModItems.PLATE_CAST_TECHNETIUM.get(),ModItems.PLATE_WELDED_TECHNETIUM.get(),new FluidStackHBM(Fluids.OXYGEN.get(),1000));
        weld("cdalloy",600,1000000,ModItems.PLATE_CAST_CADMIUM_STEEL.get(),ModItems.PLATE_WELDED_CADMIUM_STEEL.get(),new FluidStackHBM(Fluids.OXYGEN.get(),1000));
        weld("tungsten",600,250000,ModItems.PLATE_CAST_TUNGSTEN.get(),ModItems.PLATE_WELDED_TUNGSTEN.get(),new FluidStackHBM(Fluids.OXYGEN.get(),1000));
        weld("cmb",600,10000000,ModItems.PLATE_CAST_CMB_STEEL.get(),ModItems.PLATE_WELDED_CMB_STEEL.get(),new FluidStackHBM(Fluids.REFORMGAS.get(),1000));
        weld("osmiridium",3000,50000000,ModItems.PLATE_CAST_OSMIRIDIUM.get(),ModItems.PLATE_WELDED_OSMIRIDIUM.get(),new FluidStackHBM(Fluids.REFORMGAS.get(),16000));
    }
    @Override public void register(PlasmaForgeRecipe r) {
        if(r==null || r.ignitionTemp<=0 || r.duration<=0 || r.power<=0 || r.power>Long.MAX_VALUE/100
                || recipeNameMap.containsKey(r.getInternalName())
                || r.inputItem!=null && r.inputItem.length>12 || r.inputFluid!=null && r.inputFluid.length>1
                || r.outputItem==null || r.outputItem.length!=1 || r.outputFluid!=null && r.outputFluid.length>1)
            throw new IllegalArgumentException("Invalid plasma forge recipe");
        if(r.inputFluid!=null) for(var f:r.inputFluid) if(!valid(f)) throw new IllegalArgumentException("Invalid input fluid");
        if(r.outputFluid!=null) for(var f:r.outputFluid) if(!valid(f)) throw new IllegalArgumentException("Invalid output fluid");
        super.register(r);
    }
    private boolean valid(FluidStackHBM f) { return f!=null && f.type!=null && f.type!=Fluids.NONE.get() && f.fill>0 && f.fill<=16000 && f.pressure==0; }
    @Override public void readExtraData(JsonElement element,PlasmaForgeRecipe recipe) { recipe.ignitionTemp=element.getAsJsonObject().get("ignitionTemp").getAsLong(); }
    @Override public void writeExtraData(PlasmaForgeRecipe recipe,JsonWriter writer) {
        try { writer.name("ignitionTemp").value(recipe.ignitionTemp); } catch(java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
}
