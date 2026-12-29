package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.main.HBMResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Большая дуговая печь: корпус, крышка на подъёме, три электрода с кольцами и
 * кабели. Логика повторяет 1.7.10 {@code RenderArcFurnace}: содержимое ванны
 * светится, крышка поднимается на {@code 2 * lift}, кабели качаются во время плавки.
 */
public class RenderArcFurnace implements BlockEntityRenderer<TileEntityMachineArcFurnaceLarge> {

    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

    public RenderArcFurnace(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull TileEntityMachineArcFurnaceLarge tile, float partialTicks, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffer, int light, int overlay) {
        if (HBMResourceManager.arc_furnace == null) return;

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        BlockState state = tile.getBlockState();
        Direction facing = state.hasProperty(BlockDummyable.FACING)
                ? state.getValue(BlockDummyable.FACING) : Direction.NORTH;
        pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case SOUTH -> 270F;
            case WEST -> 180F;
            case EAST -> 0F;
            default -> 90F;
        }));

        var model = HBMResourceManager.arc_furnace;
        var texture = HBMResourceManager.arc_furnace_tex;

        model.renderPart(pose, buffer, "Furnace", texture, light, overlay);

        int amount = 0;
        for (var material : tile.liquids) amount += material.amount;
        double fill = (double) amount * 1.75D / TileEntityMachineArcFurnaceLarge.MAX_LIQUID;
        if (!tile.liquids.isEmpty()) {
            pose.pushPose();
            pose.translate(0, -1.75 + fill, 0);
            model.renderPart(pose, buffer, "ContentsHot", texture, FULL_BRIGHT, overlay);
            pose.popPose();
        } else if (tile.hasMaterial) {
            model.renderPart(pose, buffer, "ContentsCold", texture, light, overlay);
        }

        float lift = tile.prevLid + (tile.lid - tile.prevLid) * partialTicks;
        pose.pushPose();
        pose.translate(0, 2 * lift, 0);
        if (tile.isProgressing) {
            float sway = (float) Math.sin(tile.getLevel().getGameTime() + partialTicks) * 0.005F;
            pose.translate(0, 0, -sway);
        }
        model.renderPart(pose, buffer, "Lid", texture, light, overlay);

        for (int i = 0; i < 3; i++) {
            String ring = "Ring" + (i + 1);
            String electrode = "Electrode" + (i + 1);
            if (tile.electrodes[i] != TileEntityMachineArcFurnaceLarge.ELECTRODE_NONE) {
                model.renderPart(pose, buffer, ring, texture, light, overlay);
            }
            switch (tile.electrodes[i]) {
                case TileEntityMachineArcFurnaceLarge.ELECTRODE_FRESH ->
                        model.renderPart(pose, buffer, electrode, texture, light, overlay);
                case TileEntityMachineArcFurnaceLarge.ELECTRODE_USED ->
                        model.renderPart(pose, buffer, electrode + "Hot", texture, FULL_BRIGHT, overlay);
                case TileEntityMachineArcFurnaceLarge.ELECTRODE_DEPLETED ->
                        model.renderPart(pose, buffer, electrode + "Short", texture, FULL_BRIGHT, overlay);
                default -> {
                }
            }
        }

        float[] cableZ = {0.5F, 0F, -0.5F};
        for (int i = 0; i < 3; i++) {
            if (tile.electrodes[i] == TileEntityMachineArcFurnaceLarge.ELECTRODE_NONE) continue;
            pose.pushPose();
            pose.translate(0, 5.5, cableZ[i]);
            if (tile.isProgressing) {
                float angle = (float) Math.sin((tile.getLevel().getGameTime() + partialTicks) / 2D) * 30F;
                pose.mulPose(Axis.XP.rotationDegrees(angle));
            }
            pose.translate(0, -5.5, -cableZ[i]);
            model.renderPart(pose, buffer, "Cable" + (i + 1), texture, light, overlay);
            pose.popPose();
        }
        pose.popPose();

        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityMachineArcFurnaceLarge tile) {
        return true;
    }
}
