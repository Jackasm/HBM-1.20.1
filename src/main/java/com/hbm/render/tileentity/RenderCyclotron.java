package com.hbm.render.tileentity;

import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

/** Оригинальные части OBJ: Body и B1..B4. Каждая заглушка имеет две текстуры. */
public class RenderCyclotron implements BlockEntityRenderer<TileEntityMachineCyclotron> {
    public RenderCyclotron(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(@NotNull TileEntityMachineCyclotron machine, float partialTick,
                       @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light, int overlay) {
        if (HBMResourceManager.cyclotron == null) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        HBMResourceManager.cyclotron.renderPart(pose,
                buffers.getBuffer(RenderType.entityCutout(HBMResourceManager.cyclotron_tex)),
                "Body", light, overlay);
        for (int i = 0; i < 4; i++) {
            HBMResourceManager.cyclotron.renderPart(pose,
                    buffers.getBuffer(RenderType.entityCutout(HBMResourceManager.cyclotron_plug_tex[i][machine.getPlug(i) ? 1 : 0])),
                    "B" + (i + 1), light, overlay);
        }
        boolean allInstalled = true;
        for (int i = 0; i < 4; i++) allInstalled &= machine.getPlug(i);
        if (allInstalled) renderInscription(pose, buffers, partialTick);
        pose.popPose();
    }

    private static void renderInscription(PoseStack pose, MultiBufferSource buffers, float partialTick) {
        final String inscription = "plures necat crapula quam gladius";
        Font font = Minecraft.getInstance().font;
        // Встроенный minecraft:alt — стандартный галактический алфавит.
        Style galactic = Style.EMPTY.withFont(ResLocation.ResLocation("minecraft", "alt"));
        // Оригинал смещает символы по их фактической ширине, а не равномерно по окружности.
        float angle = 0.0F;
        float rotation = ((Minecraft.getInstance().level == null ? 0L
                : Minecraft.getInstance().level.getGameTime()) + partialTick) * 0.5F;
        pose.pushPose();
        // Оригинал: вращение вокруг Y, затем подъём на 2 блока,
        // затем разворот надписи вокруг X.
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        pose.translate(0, 2, 0);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        for (int i = 0; i < inscription.length(); i++) {
            char letter = inscription.charAt(i);
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            Component glyph = Component.literal(String.valueOf(letter)).withStyle(galactic);
            angle -= font.width(glyph) * 2.0F;
            pose.translate(2.75, 0, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-90));
            pose.scale(0.1F, 0.1F, 0.1F);
            font.drawInBatch(glyph.getVisualOrderText(), 0, 0, 0x600060, false,
                    pose.last().pose(), buffers, Font.DisplayMode.SEE_THROUGH, 0,
                    LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityMachineCyclotron machine) { return true; }
}
