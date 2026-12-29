package com.hbm.mixin;

import com.hbm.client.lighting.ColoredLightField;
import com.hbm.client.lighting.ColoredLightManager;
import com.hbm.client.lighting.ColoredQuadLight;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla terrain renderer: modulate the existing quad tint by the local RGB light. */
@Mixin(ModelBlockRenderer.class)
public abstract class ColoredBlockLightMixin {
    @Shadow @Final private BlockColors blockColors;

    @Inject(method = "putQuadData", at = @At("HEAD"), cancellable = true, require = 0)
    private void hbm$coloredQuad(BlockAndTintGetter world, BlockState state, BlockPos pos,
                                VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad,
                                float brightness0, float brightness1, float brightness2, float brightness3,
                                int light0, int light1, int light2, int light3, int overlay, CallbackInfo ci) {
        ColoredLightField field = ColoredLightManager.snapshot();
        if (field.size() == 0) return;
        int[] tints = ColoredQuadLight.tints(field, pos, quad);
        if (tints == null) return;

        int[] vertices = quad.getVertices().clone();
        for (int i = 0; i < tints.length; i++) {
            int colorIndex = i * ColoredQuadLight.STRIDE + 3;
            vertices[colorIndex] = ColoredQuadLight.applyTint(vertices[colorIndex], tints[i]);
        }
        BakedQuad tintedQuad = new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(),
                quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());

        float red = 1F, green = 1F, blue = 1F;
        if (quad.isTinted()) {
            int tint = blockColors.getColor(state, world, pos, quad.getTintIndex());
            red = ((tint >> 16) & 255) / 255F;
            green = ((tint >> 8) & 255) / 255F;
            blue = (tint & 255) / 255F;
        }
        consumer.putBulkData(pose, tintedQuad, new float[]{brightness0, brightness1, brightness2, brightness3},
                red, green, blue, new int[]{light0, light1, light2, light3}, overlay, true);
        ci.cancel();
    }
}
