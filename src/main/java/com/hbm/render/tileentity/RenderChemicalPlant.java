package com.hbm.render.tileentity;

import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import static com.hbm.blocks.BlockDummyable.FACING;

/** Original chemical plant OBJ parts: Base, Frame, Slider, Spinner, Fluid. */
public class RenderChemicalPlant implements BlockEntityRenderer<TileEntityMachineChemicalPlant> {
    public RenderChemicalPlant(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineChemicalPlant te, float partial, PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        Direction dir = te.getBlockState().getValue(FACING);
        float rotation = switch (dir) {
            case NORTH -> 180; case EAST -> 270; case SOUTH -> 0; case WEST -> 90;
            default -> 0;
        };
        pose.mulPose(new Quaternionf().rotationY((float)Math.toRadians(rotation + 90)));
        HBMResourceManager.chemical_plant.renderPart(pose, buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.chemical_plant_tex)), "Base", light, overlay);
        if (te.frame) HBMResourceManager.chemical_plant.renderPart(pose, buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.chemical_plant_tex)), "Frame", light, overlay);

        float anim = te.prevAnim + (te.anim - te.prevAnim) * partial;
        pose.pushPose();
        pose.translate(Math.sin(anim * 0.125) * 0.375, 0, 0);
        HBMResourceManager.chemical_plant.renderPart(pose, buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.chemical_plant_tex)), "Slider", light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(new Quaternionf().rotationY((float)Math.toRadians(anim * 15)));
        pose.translate(-0.5, 0, -0.5);
        HBMResourceManager.chemical_plant.renderPart(pose, buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.chemical_plant_tex)), "Spinner", light, overlay);
        pose.popPose();

        GenericRecipe recipe = te.getRecipe();

        if (te.didProcess && recipe != null) {

            int r = 0;
            int g = 0;
            int b = 0;
            int colors = 0;

            FluidStackHBM[] fluids = recipe.outputFluid;

            // Как в оригинале: сначала выходные жидкости.
            if (fluids != null) {
                for (FluidStackHBM stack : fluids) {
                    if (stack == null || stack.type == null) continue;

                    int color = stack.type.getColor();

                    r += (color >> 16) & 255;
                    g += (color >> 8) & 255;
                    b += color & 255;

                    colors++;
                }
            }

            // Если выходных жидкостей нет,
            // используем цвета входных.
            if (colors == 0 && recipe.inputFluid != null) {
                for (FluidStackHBM stack : recipe.inputFluid) {
                    if (stack == null || stack.type == null) continue;

                    int color = stack.type.getColor();

                    r += (color >> 16) & 255;
                    g += (color >> 8) & 255;
                    b += color & 255;

                    colors++;
                }
            }

            if (colors > 0) {

                float red = r / (255.0F * colors);
                float green = g / (255.0F * colors);
                float blue = b / (255.0F * colors);

                float alpha = 0.5F;

                // UV-анимация из оригинального рендера.
                float uOffset = -anim / 100.0F;

                float vOffset =
                        (float) Math.sin(anim * 0.1F) * 0.1F
                                - 0.25F;

                VertexConsumer fluidConsumer = buffer.getBuffer(
                        RenderType.entityTranslucent(
                                HBMResourceManager.chemical_plant_fluid_tex
                        )
                );

                HBMResourceManager.chemical_plant.renderPartFluid(
                        pose,
                        fluidConsumer,
                        "Fluid",
                        light,
                        overlay,
                        red,
                        green,
                        blue,
                        alpha,
                        uOffset,
                        vOffset
                );
            }
        }

        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineChemicalPlant te) { return true; }
    @Override public int getViewDistance() { return 256; }
}
