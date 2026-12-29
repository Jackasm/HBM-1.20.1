package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityChungus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** Original Leviathan OBJ groups: Body, Lever, Blades. */
public class RenderChungus implements BlockEntityRenderer<TileEntityChungus> {
    private static final HFRWavefrontObject MODEL =
            new HFRWavefrontObject(ResLocation.ResLocation("models/block/machines/machine_chungus.obj"));
    private static final ResourceLocation TEXTURE =
            ResLocation.ResLocation("textures/block/machines/machine_chungus.png");

    public RenderChungus(BlockEntityRendererProvider.Context context) {}

    @Override public void render(TileEntityChungus tile, float partialTick,
                                 PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5D, 0D, 0.5D);
        Direction facing = tile.getBlockState().getValue(BlockDummyable.FACING);
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case NORTH -> 180F;
            case EAST -> 90F;
            case WEST -> 270F;
            default -> 0F;
        }));
        pose.translate(0D, 0D, -3D);

        MODEL.renderPart(pose, buffer, "Body", TEXTURE, light, overlay);

        pose.pushPose();
        pose.translate(0D, 0D, 4.5D);
        var steam = tile.tanks[0].getTankType();
        float leverAngle = steam == com.hbm.inventory.fluid.Fluids.STEAM.get() ? 15F
                : steam == com.hbm.inventory.fluid.Fluids.HOTSTEAM.get() ? 5F
                : steam == com.hbm.inventory.fluid.Fluids.SUPERHOTSTEAM.get() ? -5F : -15F;
        pose.mulPose(Axis.XP.rotationDegrees(leverAngle));
        pose.translate(0D, 0D, -4.5D);
        MODEL.renderPart(pose, buffer, "Lever", TEXTURE, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(0D, 2.5D, 0D);
        float angle = tile.lastRotor + (tile.rotor - tile.lastRotor) * partialTick;
        pose.mulPose(Axis.ZN.rotationDegrees(angle));
        pose.translate(0D, -2.5D, 0D);
        MODEL.renderPart(pose, buffer, "Blades", TEXTURE, light, overlay);
        pose.popPose();
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(@NotNull TileEntityChungus tile) { return false; }
}
