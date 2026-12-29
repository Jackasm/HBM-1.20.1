package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMissileAssembly;
import com.hbm.render.tileentity.RenderMissileAssembly;
import com.hbm.render.util.MissilePronter;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import static com.hbm.util.ResLocation.ResLocation;

public final class GUIMissileAssembly extends AbstractContainerScreen<ContainerMissileAssembly> {
    private static final ResourceLocation TEXTURE = ResLocation("textures/gui/gui_missile_assembly.png");

    public GUIMissileAssembly(ContainerMissileAssembly menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 222;
        inventoryLabelY = 128;
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && isHovering(115, 35, 18, 18, x, y) && menu.canBuild()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int x, int y) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (int i = 0; i < 5; i++) {
            if (!menu.table.getItem(i).isEmpty() && (i == 3 || menu.compatible(i))) graphics.blit(TEXTURE, leftPos + 13 + 18 * i, topPos + 23,
                    menu.compatible(i) ? 194 : 200, 0, 6, 8);
        }
        if (menu.canBuild()) graphics.blit(TEXTURE, leftPos + 115, topPos + 35, 176, 0, 18, 18);
        var missile = RenderMissileAssembly.preview(menu.table);
        var pose = graphics.pose();
        float scale = (float) (144 / Math.max(6, missile.getHeight()));
        pose.pushPose();
        pose.translate(leftPos + 88 + missile.getHeight() * scale / 2, topPos + 98, 100);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotationDegrees(90));
        pose.mulPose(Axis.YP.rotationDegrees((System.currentTimeMillis() / 10) % 360));
        MissilePronter.prontMissile(missile, graphics.bufferSource(), pose, LightTexture.FULL_BRIGHT);
        graphics.flush();
        pose.popPose();
    }

    @Override public void render(GuiGraphics graphics, int x, int y, float partial) {
        renderBackground(graphics);
        super.render(graphics, x, y, partial);
        renderTooltip(graphics, x, y);
    }
}
