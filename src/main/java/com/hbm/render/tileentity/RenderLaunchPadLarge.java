package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.recipes.common.ComparableStack;
import com.hbm.items.weapon.ItemMissile.MissileFormFactor;
import com.hbm.main.HBMResourceManager;
import com.hbm.render.item.ItemRenderMissileGeneric;
import com.hbm.tileentity.bomb.TileEntityLaunchPadLarge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Большая пусковая площадка: платформа и подъёмник из оригинальной OBJ-модели 1.7.10.
 *
 * <p>Части модели названы по форм-фактору ракеты (ABM/Micro/V2/Strong/Huge/Atlas). Угол
 * подъёмника и высота подхвата интерполируются между тиками: сервер присылает их с задержкой,
 * и без интерполяции площадка дёргалась бы рывками.
 */
public class RenderLaunchPadLarge implements BlockEntityRenderer<TileEntityLaunchPadLarge> {

    public RenderLaunchPadLarge(BlockEntityRendererProvider.Context ignoredContext) {
    }

    @Override
    public void render(TileEntityLaunchPadLarge pad, float partialTicks, PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        Direction facing = pad.getBlockState().getValue(BlockDummyable.FACING);
        float rotation = switch (facing) {
            case EAST -> 90F;
            case SOUTH -> 180F;
            case WEST -> 270F;
            default -> 0F;
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));

        VertexConsumer padConsumer = buffer.getBuffer(RenderType.entityCutout(HBMResourceManager.launch_pad_large_tex));
        HBMResourceManager.launch_pad_large.renderPart(poseStack, padConsumer, "Pad", packedLight, packedOverlay);

        if (pad.formFactor >= 0 && pad.formFactor < MissileFormFactor.values().length) {
            MissileFormFactor formFactor = MissileFormFactor.values()[pad.formFactor];
            String[] parts;
            ResourceLocation texture;
            double[] offset;

            switch (formFactor) {
                case ABM, OTHER -> {
                    parts = new String[]{"ABM_Pad", "ABM_Erector", "ABM_Pivot", "ABM_Rope"};
                    texture = HBMResourceManager.launch_pad_large_erector_abm_tex;
                    offset = new double[]{1.5D, 1.25D};
                }
                case MICRO -> {
                    parts = new String[]{"Micro_Pad", "Micro_Erector", "Micro_Pivot", "Micro_Rope"};
                    texture = HBMResourceManager.launch_pad_large_erector_micro_tex;
                    offset = new double[]{1.5D, 1.25D};
                }
                case V2 -> {
                    parts = new String[]{"V2_Pad", "V2_Erector", "V2_Pivot", "V2_Rope"};
                    texture = HBMResourceManager.launch_pad_large_erector_v2_tex;
                    offset = new double[]{1.75D, 1.25D};
                }
                case STRONG -> {
                    parts = new String[]{"Strong_Pad", "Strong_Erector", "Strong_Pivot", "Strong_Rope"};
                    texture = HBMResourceManager.launch_pad_large_erector_strong_tex;
                    offset = new double[]{3D, 1.5D};
                }
                case HUGE -> {
                    parts = new String[]{"Huge_Pad", "Huge_Erector", "Huge_Pivot", "Huge_Rope"};
                    texture = HBMResourceManager.launch_pad_large_erector_huge_tex;
                    offset = new double[]{3D, 1.5D};
                }
                case ATLAS -> {
                    parts = new String[]{"Atlas_Pad", "Atlas_Erector", "Atlas_Pivot", "Atlas_Rope"};
                    texture = HBMResourceManager.launch_pad_large_erector_atlas_tex;
                    offset = new double[]{4D, 1.5D};
                }
                default -> {
                    return;
                }
            }

            float erectorAngle = pad.prevErector + (pad.erector - pad.prevErector) * partialTicks;
            float erectorLift = pad.prevLift + (pad.lift - pad.prevLift) * partialTicks;
            VertexConsumer erector = buffer.getBuffer(RenderType.entityCutout(texture));

            poseStack.pushPose();
            HBMResourceManager.launch_pad_large.renderPart(poseStack, erector, parts[0], packedLight, packedOverlay);
            // Трос виден только когда ракета уже стоит на подъёмнике.
            if (pad.toRender != null && pad.erected) {
                HBMResourceManager.launch_pad_large.renderPart(poseStack, erector, parts[3], packedLight, packedOverlay);
            }
            poseStack.translate(0, offset[1], -offset[0]);
            poseStack.mulPose(Axis.XP.rotationDegrees(-erectorAngle));
            poseStack.translate(0, -offset[1], offset[0]);
            HBMResourceManager.launch_pad_large.renderPart(poseStack, erector, parts[2], packedLight, packedOverlay);
            poseStack.translate(0, erectorLift, 0);
            HBMResourceManager.launch_pad_large.renderPart(poseStack, erector, parts[1], packedLight, packedOverlay);

            if (pad.erected) {
                poseStack.popPose();
                poseStack.pushPose();
            }

            if (pad.toRender != null && (pad.erected || pad.readyToLoad)) {
                poseStack.translate(0, 2, 0);
                renderMissile(pad.toRender, poseStack, buffer, packedLight, packedOverlay);
            }
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private void renderMissile(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer,
                               int packedLight, int packedOverlay) {

        ComparableStack key = new ComparableStack(stack).makeSingular();
        Consumer<ItemRenderMissileGeneric.RenderContext> renderer = ItemRenderMissileGeneric.renderers.get(key);
        if (renderer == null) {
            return;
        }

        ItemRenderMissileGeneric.RenderContext context =
                new ItemRenderMissileGeneric.RenderContext(poseStack, buffer, packedLight, packedOverlay);
        renderer.accept(context);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
