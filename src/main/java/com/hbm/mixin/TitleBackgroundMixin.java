package com.hbm.mixin;

import com.hbm.config.ClientConfig;
import com.hbm.client.TitleAtmosphere;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(TitleScreen.class)
public abstract class TitleBackgroundMixin {
    @Unique private static final int HBM_SCENE = ThreadLocalRandom.current().nextInt(3);
    @Unique private static final ResourceLocation HBM_BACKGROUND =
            new ResourceLocation("hbm", "textures/gui/title/scene_" + HBM_SCENE + ".png");

    @Unique private Boolean hbm$available;

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/PanoramaRenderer;render(FF)V"))
    private void hbm$background(PanoramaRenderer panorama, float delta, float alpha,
                                GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        if (hbm$available == null) {
            hbm$available = Minecraft.getInstance().getResourceManager().getResource(HBM_BACKGROUND).isPresent();
        }
        if (!ClientConfig.menuBackground.get() || !hbm$available) {
            panorama.render(delta, alpha);
            return;
        }

        int width = gui.guiWidth(), height = gui.guiHeight();
        // Cover without stretching. Keep the tower in the left quarter on narrow screens.
        double aspect = HBM_SCENE == 2 ? 1672.0 / 941 : 1920.0 / 1017;
        int w = Math.max(width, (int) Math.ceil(height * aspect));
        int h = Math.max(height, (int) Math.ceil(width / aspect));
        int x = (width - w) / (HBM_SCENE == 2 ? 4 : 2);
        int y = HBM_SCENE == 2 ? 0 : (height - h) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        gui.setColor(1, 1, 1, alpha);
        gui.blit(HBM_BACKGROUND, x, y, 0, 0, w, h, w, h);
        gui.setColor(1, 1, 1, 1);
        gui.fillGradient(0, 0, width, height, 0x30000000, 0x60000000);
        TitleAtmosphere.draw(gui, HBM_SCENE, x, y, w, h, alpha);
    }
}
