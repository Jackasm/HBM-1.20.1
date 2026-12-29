package com.hbm_addons.test;

import com.hbm.items.ModItems;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ItemEnumMulti;
import com.hbm.datagen.recipes.ingredient.VariantIngredient;
import com.hbm.main.MainRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Опциональный клиентский стенд ресурсов; запускается только по hbm.test.client=workbench_wave1. */
@Mod.EventBusSubscriber(modid="hbm", bus=Mod.EventBusSubscriber.Bus.FORGE, value=Dist.CLIENT)
public final class WorkbenchWaveOneClientStand {
    private static boolean started;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || started || !"workbench_wave1".equals(System.getProperty("hbm.test.client"))) return;
        Minecraft mc=Minecraft.getInstance();
        if (mc.screen instanceof TitleScreen && mc.getOverlay()==null) { started=true; mc.setScreen(new Stand()); }
    }
    private static final class Stand extends Screen {
        private final List<ItemStack> items=new ArrayList<>();
        private int frames;
        private int checkedModels;
        private final List<String> failures=new ArrayList<>();
        Stand() { super(Component.literal("Первая волна #319")); }
        @Override protected void init() {
            if (!items.isEmpty()) return;
            items.add(new ItemStack(ModItems.AMS_CORE_EYEOFHARMONY.get()));
            items.add(new ItemStack(ModItems.AMS_CORE_SING.get()));
            items.add(new ItemStack(ModItems.AMS_CORE_THINGY.get()));
            items.add(new ItemStack(ModItems.AMS_CORE_WORMHOLE.get()));
            items.add(new ItemStack(ModItems.ANCHOR_REMOTE.get()));
            items.add(new ItemStack(ModItems.BASALT_BRICK.get()));
            items.add(new ItemStack(ModItems.BASALT_POLISHED.get()));
            items.add(new ItemStack(ModItems.BASALT_TILES.get()));
            items.add(new ItemStack(ModItems.BDCL.get()));
            items.add(new ItemStack(ModItems.CHLORINE_PINWHEEL.get()));
            items.add(new ItemStack(ModItems.CIRCUIT_NUMITRON.get()));
            items.add(new ItemStack(ModItems.CIRCUIT_STAR.get()));
            items.add(new ItemStack(ModItems.CM_BLOCK_BISMOID.get()));
            items.add(new ItemStack(ModItems.CM_BLOCK_DESH.get()));
            items.add(new ItemStack(ModItems.CM_BLOCK_RESISTANT.get()));
            items.add(new ItemStack(ModItems.CM_BLOCK_STEEL.get()));
            items.add(new ItemStack(ModItems.CM_CIRCUIT_ADVANCED.get()));
            items.add(new ItemStack(ModItems.CM_CIRCUIT_ANALOG.get()));
            items.add(new ItemStack(ModItems.CM_CIRCUIT_BASIC.get()));
            items.add(new ItemStack(ModItems.CM_CIRCUIT_BISMOID.get()));
            items.add(new ItemStack(ModItems.CM_CIRCUIT_VACUUM.get()));
            items.add(new ItemStack(ModItems.CM_ENGINE_BASIC.get()));
            items.add(new ItemStack(ModItems.CM_ENGINE_BISMUTH.get()));
            items.add(new ItemStack(ModItems.CM_ENGINE_DESH.get()));
            items.add(new ItemStack(ModItems.CM_FLUX.get()));
            items.add(new ItemStack(ModItems.CM_HEAT.get()));
            items.add(new ItemStack(ModItems.CM_SHEET_BISMOID.get()));
            items.add(new ItemStack(ModItems.CM_SHEET_DESH.get()));
            items.add(new ItemStack(ModItems.CM_SHEET_RESISTANT.get()));
            items.add(new ItemStack(ModItems.CM_SHEET_STEEL.get()));
            items.add(new ItemStack(ModItems.CM_TANK_BISMOID.get()));
            items.add(new ItemStack(ModItems.CM_TANK_DESH.get()));
            items.add(new ItemStack(ModItems.CM_TANK_RESISTANT.get()));
            items.add(new ItemStack(ModItems.CM_TANK_STEEL.get()));
            items.add(new ItemStack(ModItems.DECO_RBMK.get()));
            items.add(new ItemStack(ModItems.DECO_RBMK_SMOOTH.get()));
            items.add(new ItemStack(ModItems.DEPTH_BRICK.get()));
            items.add(new ItemStack(ModItems.DEPTH_NETHER_BRICK.get()));
            items.add(new ItemStack(ModItems.DEPTH_NETHER_TILES.get()));
            items.add(new ItemStack(ModItems.DEPTH_TILES.get()));
            items.add(new ItemStack(ModItems.FIELD_DISTURBER.get()));
            items.add(new ItemStack(ModItems.GNEISS_BRICK.get()));
            items.add(new ItemStack(ModItems.GNEISS_CHISELED.get()));
            items.add(new ItemStack(ModItems.GNEISS_TILE.get()));
            items.add(new ItemStack(ModItems.HOLOTAPE_DAMAGED.get()));
            items.add(new ItemStack(ModItems.IGNITER.get()));
            items.add(new ItemStack(ModItems.INF_WATER.get()));
            items.add(new ItemStack(ModItems.LAMP_TRITIUM_BLUE_OFF.get()));
            items.add(new ItemStack(ModItems.LAMP_TRITIUM_GREEN_OFF.get()));
            items.add(new ItemStack(ModItems.MECH_KEY.get()));
            items.add(new ItemStack(ModItems.METEOR_PILLAR.get()));
            items.add(new ItemStack(ModItems.PADLOCK.get()));
            items.add(new ItemStack(ModItems.PADLOCK_REINFORCED.get()));
            items.add(new ItemStack(ModItems.PADLOCK_RUSTY.get()));
            items.add(new ItemStack(ModItems.PADLOCK_UNBREAKABLE.get()));
            items.add(new ItemStack(ModItems.PEDESTAL_STEEL.get()));
            items.add(new ItemStack(ModItems.PINK_PLANKS.get()));
            items.add(new ItemStack(ModItems.PINK_SLAB.get()));
            items.add(new ItemStack(ModItems.PINK_STAIRS.get()));
            items.add(new ItemStack(ModItems.PLATE_DALEKANIUM.get()));
            items.add(new ItemStack(ModItems.POLAROID.get()));
            items.add(new ItemStack(ModItems.POWDER_ICE.get()));
            items.add(new ItemStack(ModItems.PRESS_PREHEATER.get()));
            items.add(new ItemStack(ModItems.RAD_ABSORBER_BASE.get()));
            items.add(new ItemStack(ModItems.RAD_ABSORBER_GREEN.get()));
            items.add(new ItemStack(ModItems.RAD_ABSORBER_PINK.get()));
            items.add(new ItemStack(ModItems.RAD_ABSORBER_RED.get()));
            items.add(new ItemStack(ModItems.RAIL_BOOSTER.get()));
            items.add(new ItemStack(ModItems.REACTOR_CORE.get()));
            items.add(new ItemStack(ModItems.RED_CABLE.get()));
            items.add(new ItemStack(ModItems.REINFORCED_DUCRETE.get()));
            items.add(new ItemStack(ModItems.REINFORCED_LAMINATE.get()));
            items.add(new ItemStack(ModItems.ROD_QUAD_EMPTY.get()));
            items.add(new ItemStack(ModItems.SAND_MIX_BORON.get()));
            items.add(new ItemStack(ModItems.SAND_MIX_LEAD.get()));
            items.add(new ItemStack(ModItems.SAND_MIX_POLONIUM.get()));
            items.add(new ItemStack(ModItems.SAND_MIX_QUARTZ.get()));
            items.add(new ItemStack(ModItems.SAND_MIX_URANIUM.get()));
            items.add(new ItemStack(ModItems.SEG_10.get()));
            items.add(new ItemStack(ModItems.SEG_15.get()));
            items.add(new ItemStack(ModItems.SEG_20.get()));
            items.add(new ItemStack(ModItems.TELEANCHOR.get()));
            items.add(new ItemStack(ModItems.TEMPLATE_FOLDER.get()));
            items.add(new ItemStack(ModItems.WATZ_COOLER.get()));
            items.add(new ItemStack(ModItems.WATZ_PUMP.get()));
            for (var family : List.of(ModItems.CIRCUIT_STAR_PIECE.get(), ModItems.CIRCUIT_STAR_COMPONENT.get())) {
                ItemEnumMulti multi=(ItemEnumMulti)family;
                for (Object type:multi.theEnum.getEnumConstants()) items.add(multi.stackFromEnum((Enum)type));
            }
            items.add(new ItemStack(ModItems.GEAR_LARGE_IRON.get()));
            items.add(new ItemStack(ModItems.GEAR_LARGE_STEEL.get()));
            items.add(VariantIngredient.stack(ModItems.PLUSHIE.get(),1));
            items.add(VariantIngredient.stack(ModItems.PLUSHIE.get(),2));
            Minecraft mc=Minecraft.getInstance();
            for (ItemStack stack:items) {
                BakedModel model=mc.getItemRenderer().getModel(stack,null,null,0);
                checkModel(stack.getDescriptionId(),model);
                if (stack.getHoverName().getString().startsWith("item.hbm.") || stack.getHoverName().getString().startsWith("block.hbm.")) failures.add("translation:"+stack.getDescriptionId());
            }
            List<Block> blocks=List.of(
                ModBlocks.BASALT_BRICK.get(),
                ModBlocks.BASALT_POLISHED.get(),
                ModBlocks.BASALT_TILES.get(),
                ModBlocks.CM_BLOCK_BISMOID.get(),
                ModBlocks.CM_BLOCK_DESH.get(),
                ModBlocks.CM_BLOCK_RESISTANT.get(),
                ModBlocks.CM_BLOCK_STEEL.get(),
                ModBlocks.CM_CIRCUIT_ADVANCED.get(),
                ModBlocks.CM_CIRCUIT_ANALOG.get(),
                ModBlocks.CM_CIRCUIT_BASIC.get(),
                ModBlocks.CM_CIRCUIT_BISMOID.get(),
                ModBlocks.CM_CIRCUIT_VACUUM.get(),
                ModBlocks.CM_ENGINE_BASIC.get(),
                ModBlocks.CM_ENGINE_BISMUTH.get(),
                ModBlocks.CM_ENGINE_DESH.get(),
                ModBlocks.CM_FLUX.get(),
                ModBlocks.CM_HEAT.get(),
                ModBlocks.CM_SHEET_BISMOID.get(),
                ModBlocks.CM_SHEET_DESH.get(),
                ModBlocks.CM_SHEET_RESISTANT.get(),
                ModBlocks.CM_SHEET_STEEL.get(),
                ModBlocks.CM_TANK_BISMOID.get(),
                ModBlocks.CM_TANK_DESH.get(),
                ModBlocks.CM_TANK_RESISTANT.get(),
                ModBlocks.CM_TANK_STEEL.get(),
                ModBlocks.DECO_RBMK.get(),
                ModBlocks.DECO_RBMK_SMOOTH.get(),
                ModBlocks.DEPTH_BRICK.get(),
                ModBlocks.DEPTH_NETHER_BRICK.get(),
                ModBlocks.DEPTH_NETHER_TILES.get(),
                ModBlocks.DEPTH_TILES.get(),
                ModBlocks.FIELD_DISTURBER.get(),
                ModBlocks.GNEISS_BRICK.get(),
                ModBlocks.GNEISS_CHISELED.get(),
                ModBlocks.GNEISS_TILE.get(),
                ModBlocks.LAMP_TRITIUM_BLUE_OFF.get(),
                ModBlocks.LAMP_TRITIUM_GREEN_OFF.get(),
                ModBlocks.METEOR_PILLAR.get(),
                ModBlocks.PINK_PLANKS.get(),
                ModBlocks.PINK_SLAB.get(),
                ModBlocks.PINK_STAIRS.get(),
                ModBlocks.PRESS_PREHEATER.get(),
                ModBlocks.RAD_ABSORBER_BASE.get(),
                ModBlocks.RAD_ABSORBER_GREEN.get(),
                ModBlocks.RAD_ABSORBER_PINK.get(),
                ModBlocks.RAD_ABSORBER_RED.get(),
                ModBlocks.RAIL_BOOSTER.get(),
                ModBlocks.RED_CABLE.get(),
                ModBlocks.REINFORCED_DUCRETE.get(),
                ModBlocks.REINFORCED_LAMINATE.get(),
                ModBlocks.SAND_MIX_BORON.get(),
                ModBlocks.SAND_MIX_LEAD.get(),
                ModBlocks.SAND_MIX_POLONIUM.get(),
                ModBlocks.SAND_MIX_QUARTZ.get(),
                ModBlocks.SAND_MIX_URANIUM.get(),
                ModBlocks.TELEANCHOR.get(),
                ModBlocks.TRITIUM_LAMP_BEAM.get(),
                ModBlocks.WATZ_COOLER.get(),
                ModBlocks.WATZ_PUMP.get());
            for (Block block:blocks) for (var state:block.getStateDefinition().getPossibleStates()) checkModel(state.toString(),mc.getBlockRenderer().getBlockModel(state));
            Set<BakedModel> polaroids=Collections.newSetFromMap(new IdentityHashMap<>());
            int previous=MainRegistry.polaroidID;
            try { for(int i=1;i<=18;i++) { MainRegistry.polaroidID=i; polaroids.add(mc.getItemRenderer().getModel(new ItemStack(ModItems.POLAROID.get()),null,null,0)); } }
            finally { MainRegistry.polaroidID=previous; }
            if(polaroids.size()!=18) failures.add("polaroid_variants:"+polaroids.size());
        }
        private void checkModel(String name,BakedModel model) {
            Minecraft mc=Minecraft.getInstance(); checkedModels++;
            if(model==mc.getModelManager().getMissingModel()) failures.add("model:"+name);
            if(!model.isCustomRenderer() && model.getParticleIcon().contents().name().toString().equals("minecraft:missingno")) failures.add("texture:"+name);
        }
        @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTicks) {
            graphics.fill(0,0,width,height,0xFF141C21);
            graphics.drawString(font,"Первая волна #319 — предметы и варианты",12,10,0xFFB8F1CA);
            int columns=Math.max(1,(width-24)/22);
            for(int i=0;i<items.size();i++) {
                int x=12+(i%columns)*22,y=30+(i/columns)*22;
                graphics.fill(x-2,y-2,x+19,y+19,0xFF253139);
                graphics.renderItem(items.get(i),x,y);
            }
            graphics.drawString(font,"Моделей: "+checkedModels+" · Ошибок: "+failures.size(),12,height-18,failures.isEmpty()?0xFF90EE90:0xFFFF7070);
            if(++frames==20) {
                System.out.println("HBM_CLIENT_RESULT: "+(failures.isEmpty()?"PASS":"FAIL")+" workbench_wave1 models="+checkedModels+" items="+items.size()+" failures="+failures);
                String output=System.getProperty("hbm.test.output");
                if(output!=null) Screenshot.grab(new java.io.File(output),"workbench-wave1-items.png",minecraft.getMainRenderTarget(),message -> { System.out.println(message.getString()); minecraft.execute(minecraft::stop); });
                else minecraft.stop();
            }
        }
    }
}
