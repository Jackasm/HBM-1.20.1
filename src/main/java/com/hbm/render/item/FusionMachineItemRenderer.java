package com.hbm.render.item;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
public final class FusionMachineItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final ResourceLocation modelPath,texture;
    private final float scale;
    private ResourceManager loadedManager;
    private HFRWavefrontObject model;
    public FusionMachineItemRenderer(String modelName,String textureName,float scale){
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());
        modelPath=ResLocation.ResLocation("models/fusion/"+modelName+".obj");
        texture=ResLocation.ResLocation("textures/models/fusion/"+textureName+".png");
        this.scale=scale;
    }
    private HFRWavefrontObject getModel(){
        var resources=Minecraft.getInstance().getResourceManager();
        if(resources!=loadedManager){
            loadedManager=resources;model=null;
            if(resources.getResource(modelPath).isPresent()&&resources.getResource(texture).isPresent()){
                try{model=new HFRWavefrontObject(modelPath);}
                catch(RuntimeException ex){com.mojang.logging.LogUtils.getLogger().warn("Cannot load fusion item model {}",modelPath,ex);}
            }
        }
        return model;
    }
    @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var obj=getModel();
        if(obj==null){
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState(),pose,buffers,light,overlay);
            return;
        }
        pose.pushPose();
        try{
            pose.translate(.5,.2,.5);
            float factor=switch(context){case GUI->1F;case GROUND,FIXED->1.4F;default->1.15F;};
            pose.scale(scale*factor,scale*factor,scale*factor);
            if(context==ItemDisplayContext.GUI)pose.mulPose(Axis.XP.rotationDegrees(20));
            pose.mulPose(Axis.YP.rotationDegrees(45));
            var buffer=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
            if(modelPath.getPath().equals("models/fusion/breeder.obj"))obj.renderPart(pose,buffer,"Breeder",light,overlay);
            else obj.renderAll(pose,buffer,light,overlay);
        }finally{pose.popPose();}
    }
}
