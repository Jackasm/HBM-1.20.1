package com.hbm.mixin;

import com.hbm.client.lighting.ColoredLightField;
import com.hbm.client.lighting.ColoredLightManager;
import com.hbm.client.lighting.ColoredQuadLight;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;
import java.util.Optional;

/** Optional Embeddium 0.3.x (1.20.1) terrain color path. No link-time dependency. */
@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class ColoredEmbeddiumLightMixin {
    private static final ClassValue<Optional<Method>> HBM_POSITION = new ClassValue<>() {
        @Override protected Optional<Method> computeValue(Class<?> type) {
            try { return Optional.of(type.getMethod("pos")); }
            catch (NoSuchMethodException e) { return Optional.empty(); }
        }
    };

    @Inject(method = "getVertexColors", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private void hbm$coloredVertices(@Coerce Object context, @Coerce Object provider,
                                     @Coerce Object quad, CallbackInfoReturnable<int[]> cir) {
        ColoredLightField field = ColoredLightManager.snapshot();
        if (field.size() == 0 || !(quad instanceof BakedQuad baked)) return;
        try {
            var method = HBM_POSITION.get(context.getClass());
            if (method.isEmpty() || !(method.get().invoke(context) instanceof BlockPos pos)) return;
            int[] tints = ColoredQuadLight.tints(field, pos, baked);
            int[] original = cir.getReturnValue();
            if (tints == null || original == null || original.length != tints.length) return;

            // Исходный массив может переиспользоваться рендерером между гранями.
            int[] colors = original.clone();
            for (int i = 0; i < colors.length; i++) {
                colors[i] = ColoredQuadLight.applyTint(colors[i], tints[i]);
            }
            cir.setReturnValue(colors);
        } catch (ReflectiveOperationException ignored) {
            // Different renderer version: keep the original vertex colors.
        }
    }
}
