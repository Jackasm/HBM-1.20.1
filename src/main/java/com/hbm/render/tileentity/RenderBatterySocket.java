package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.machine.ItemBatteryCreative;
import com.hbm.render.util.HorsePronter;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.storage.TileEntityBatterySocket;
import com.hbm.util.RefStrings;
import com.hbm.util.ResLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.NotNull;

public final class RenderBatterySocket implements BlockEntityRenderer<TileEntityBatterySocket> {
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation(RefStrings.MODID, "textures/block/machines/battery_socket.png");
    public RenderBatterySocket(BlockEntityRendererProvider.Context ignoredContext) {}

    @Override public void render(TileEntityBatterySocket tile, float tick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-tile.getBlockState().getValue(BlockDummyable.FACING).toYRot()));
        pose.translate(0.5, 0, -0.5);
        var model = HBMResourceManager.battery_socket;
        var vertices = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        model.renderPart(pose, vertices, "Socket", light, overlay);
        if (tile.getLevel() != null && !tile.getLevel().isEmptyBlock(tile.getBlockPos().above(2))) {
            model.renderPart(pose, vertices, "Supports", light, overlay);
        }
        var stack = tile.getSyncStack();
        if (stack.getItem() instanceof ItemBatteryPack pack) {
            model.renderPart(pose, buffers.getBuffer(RenderType.entityCutout(pack.type.getTexture())),
                    pack.type.isCapacitor() ? "Capacitor" : "Battery", light, overlay);
        } else if (stack.getItem() instanceof com.hbm.items.machine.ItemSelfcharger) {
            var sc = ResLocation.ResLocation(RefStrings.MODID, "textures/block/machines/battery_sc.png");
            model.renderPart(pose, buffers.getBuffer(RenderType.entityCutout(sc)), "Battery", light, overlay);
        } else if (stack.getItem() instanceof ItemBatteryCreative) {
            pose.pushPose();
            pose.scale(0.75F, 0.75F, 0.75F);
            if (tile.getLevel() != null) pose.mulPose(Axis.YN.rotationDegrees((tile.getLevel().getGameTime() % 360 + tick) * 25F));
            HorsePronter.reset();
            HorsePronter.enableHorn();
            HorsePronter.renderHorseWithTexture(pose, buffers, ResLocation.ResLocation(RefStrings.MODID, "textures/models/horse/sunburst.png"), light, overlay);
            HorsePronter.reset();
            pose.popPose();
            renderIdleArcs(tile, pose, buffers);
        } else if (!stack.isEmpty()) {
            pose.pushPose();
            pose.translate(0, 0.5, 0);
            if (tile.getLevel() != null) pose.mulPose(Axis.YN.rotationDegrees((tile.getLevel().getGameTime() % 360 + tick) * 2.5F));
            pose.scale(1.5F, 1.5F, 1.5F);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, tile.getLevel(), 0);
            pose.popPose();
            renderIdleArcs(tile, pose, buffers);
        }
        pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(TileEntityBatterySocket tile) { return true; }
    private void renderIdleArcs(TileEntityBatterySocket tile, PoseStack pose, MultiBufferSource buffers) {
        if (tile.getLevel() == null) return;
        long time = tile.getLevel().getGameTime();
        java.util.Random random = new java.util.Random(time / 5);
        random.nextBoolean();
        pose.pushPose();
        pose.translate(0, 0.75, 0);
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) {
            if (random.nextInt(4) != 0) continue;
            var target = new net.minecraft.world.phys.Vec3(0.4375 * x, 1.1875, 0.4375 * z);
            com.hbm.render.util.BeamPronter.prontBeam(pose, buffers, target,
                    com.hbm.render.util.BeamPronter.EnumWaveType.RANDOM, com.hbm.render.util.BeamPronter.EnumBeamType.SOLID,
                    0x404040, 0x002040, (int) (time % 20), 15, 0.0625F, 3, 0.025F);
        }
        pose.popPose();
    }
}
