package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineHephaestus;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import static com.hbm.util.ResLocation.ResLocation;

/**
 * «Гефест»: как RenderHephaestus 1.7.10.
 *
 * <p>Main и Rotor — текстура машины; три ротора крутятся от {@code rot}.
 * Core — не текстура машины, а лава (при нагреве) или булыжник (без тепла),
 * с прокруткой UV от того же движения. Блок-модель машины пустая: иначе
 * куб с текстурой закрывает стеклянную часть OBJ.</p>
 */
@OnlyIn(Dist.CLIENT)
public class HephaestusRenderer implements BlockEntityRenderer<BlockEntity> {

    private static final ResourceLocation LAVA = ResLocation("textures/block/network/lava.png");
    private static final ResourceLocation COBBLE = ResLocation.ResLocation("minecraft", "textures/block/cobblestone.png");

    public HephaestusRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull BlockEntity tileEntity, float partialTicks, PoseStack stack,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (!(tileEntity instanceof TileEntityMachineHephaestus hephaestus)) return;

        stack.pushPose();
        stack.translate(0.5D, 0, 0.5D);

        BlockState state = tileEntity.getBlockState();
        if (state.hasProperty(BlockDummyable.FACING)) {
            Direction facing = state.getValue(BlockDummyable.FACING);
            switch (facing) {
                case EAST -> stack.mulPose(Axis.YP.rotationDegrees(90));
                case SOUTH -> stack.mulPose(Axis.YP.rotationDegrees(180));
                case WEST -> stack.mulPose(Axis.YP.rotationDegrees(270));
                default -> {}
            }
        }

        float movement = hephaestus.prevRot + (hephaestus.rot - hephaestus.prevRot) * partialTicks;
        boolean heated = hephaestus.bufferedHeat > 0;

        // Main + Rotor: штатная текстура, без отсечения (как glDisable(GL_CULL_FACE)).
        VertexConsumer machine = buffer.getBuffer(RenderType.entityCutoutNoCull(HBMResourceManager.hephaestus_tex));
        HBMResourceManager.hephaestus.renderPart(stack, machine, "Main", light, overlay);

        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(movement));
        for (int i = 0; i < 3; i++) {
            HBMResourceManager.hephaestus.renderPart(stack, machine, "Rotor", light, overlay);
            stack.mulPose(Axis.YP.rotationDegrees(120));
        }
        stack.popPose();

        // Core: лава/булыжник, а не hephaestus.png.
        ResourceLocation coreTexture = heated ? LAVA : COBBLE;
        VertexConsumer core = buffer.getBuffer(RenderType.entityCutoutNoCull(coreTexture));
        int coreLight = heated ? LightTexture.FULL_BRIGHT : light;

        Matrix4f textureMatrix = new Matrix4f();
        textureMatrix.scale(0.5F, 0.5F, 1F);
        textureMatrix.translate(0F, movement / 10F, 0F);
        RenderSystem.setTextureMatrix(textureMatrix);
        try {
            if (heated) {
                HBMResourceManager.hephaestus.renderPart(stack, core, "Core", coreLight, overlay);
            } else {
                HBMResourceManager.hephaestus.renderPartColored(stack, core, "Core", coreLight, overlay,
                        0.5F, 0.5F, 0.5F, 1F);
            }
        } finally {
            RenderSystem.resetTextureMatrix();
        }

        stack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull BlockEntity tileEntity) {
        return false;
    }
}
