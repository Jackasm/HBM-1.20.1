package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.items.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.math.Axis;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

import static com.hbm.blocks.BlockDummyable.FACING;

/** Renders the original Ore Slopper OBJ groups. Animation is advanced separately. */
@OnlyIn(Dist.CLIENT)
public class RenderOreSlopper implements BlockEntityRenderer<TileEntityMachineOreSlopper> {
    public RenderOreSlopper(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineOreSlopper te, float partialTicks, PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        BlockState state = te.getBlockState();
        Direction direction = state.getValue(FACING);
        float rotation = switch (direction) {
            case NORTH -> 0F;
            case EAST -> 90F;
            case SOUTH -> 180F;
            case WEST -> 270F;
            default -> 0F;
        };
        pose.mulPose(new Quaternionf().rotationY((float) Math.toRadians(rotation)));
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "Base",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        float slide = te.prevSlider + (te.slider - te.prevSlider) * partialTicks;
        float bucket = te.prevBucket + (te.bucket - te.prevBucket) * partialTicks;
        float blades = te.prevBlades + (te.blades - te.prevBlades) * partialTicks;
        float fan = te.prevFan + (te.fan - te.prevFan) * partialTicks;

        pose.pushPose();
        pose.translate(0, 0, slide * -3D);
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "Slider",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        pose.pushPose();
        double extend = bucket * 1.5D;
        pose.translate(0, -Math.max(0, Math.min(extend - 0.25D, 1.25D)), 0);
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "Hydraulics",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        pose.translate(0, -Math.max(0, Math.min(extend, 1.25D)), 0);
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "Bucket",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        if (te.animation == TileEntityMachineOreSlopper.SlopperAnimation.LIFTING) {
            pose.pushPose();
            pose.translate(0.0625D, 4.3125D, 2D);
            pose.mulPose(Axis.YP.rotationDegrees(90F));
            pose.mulPose(Axis.XP.rotationDegrees(-90F));
            pose.scale(1.75F, 1.75F, 1.75F);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    com.hbm.items.special.ItemBedrockOreNew.make(
                            com.hbm.items.special.ItemBedrockOreNew.BedrockOreGrade.BASE,
                            com.hbm.items.special.ItemBedrockOreNew.BedrockOreType.LIGHT_METAL), ItemDisplayContext.FIXED,
                    light, overlay, pose, buffer, te.getLevel(), 0);
            pose.popPose();
        }
        pose.popPose();
        pose.popPose();

        pose.pushPose();
        pose.translate(0.375D, 2.75D, 0);
        pose.mulPose(new Quaternionf().rotationZ((float) Math.toRadians(blades)));
        pose.translate(-0.375D, -2.75D, 0);
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "BladesLeft",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(-0.375D, 2.75D, 0);
        pose.mulPose(new Quaternionf().rotationZ((float) Math.toRadians(-blades)));
        pose.translate(0.375D, -2.75D, 0);
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "BladesRight",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(0, 1.875D, -1D);
        pose.mulPose(new Quaternionf().rotationX((float) Math.toRadians(-fan)));
        pose.translate(0, -1.875D, 1D);
        HBMResourceManager.ore_slopper.renderPart(pose, buffer, "Fan",
                HBMResourceManager.ore_slopper_tex, light, overlay);
        pose.popPose();
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineOreSlopper te) {
        return true;
    }

    @Override public int getViewDistance() {
        return 256;
    }
}
