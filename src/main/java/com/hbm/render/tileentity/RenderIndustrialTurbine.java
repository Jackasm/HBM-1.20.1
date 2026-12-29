package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityMachineIndustrialTurbine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** Корпус турбины плюс вращающийся ротор (Turbine) из OBJ 1.7.10. */
public class RenderIndustrialTurbine implements BlockEntityRenderer<TileEntityMachineIndustrialTurbine> {

    private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
            ResLocation.ResLocation("models/block/industrial_turbine.obj"));
    private static final ResourceLocation TEXTURE = ResLocation.ResLocation("textures/block/industrial_turbine.png");

    public RenderIndustrialTurbine(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TileEntityMachineIndustrialTurbine tile, float partialTicks,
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

        // OBJ ориентирован поперёк локальной оси мультиблока.
        pose.mulPose(Axis.YP.rotationDegrees(90F));

        // Неподвижная часть турбины.
        MODEL.renderPart(pose, buffer, "Turbine", TEXTURE, light, overlay);

        // Положение стрелки манометра зависит от выбранного типа пара.
        // Не используем ID жидкостей: порядок регистрации не гарантирован.
        FluidTypeHBM steam = tile.tanks[0].getTankType();

        float gaugeAngle;
        if (steam == Fluids.STEAM.get()) {
            gaugeAngle = 135F;
        } else if (steam == Fluids.HOTSTEAM.get()) {
            gaugeAngle = 45F;
        } else if (steam == Fluids.SUPERHOTSTEAM.get()) {
            gaugeAngle = -45F;
        } else if (steam == Fluids.ULTRAHOTSTEAM.get()) {
            gaugeAngle = -135F;
        } else {
            gaugeAngle = 135F;
        }

        // Gauge: поворот вокруг локальной оси Z с центром на Y = 1.5.
        pose.pushPose();
        pose.translate(0D, 1.5D, 0D);
        pose.mulPose(Axis.ZP.rotationDegrees(gaugeAngle));
        pose.translate(0D, -1.5D, 0D);

        MODEL.renderPart(pose, buffer, "Gauge", TEXTURE, light, overlay);
        pose.popPose();

        // Flywheel: вращение вокруг локальной оси -Z.
        // Интерполяция обеспечивает плавную анимацию между тиками.
        float angle = tile.lastRotor
                + (tile.rotor - tile.lastRotor) * partialTicks;

        pose.pushPose();
        pose.translate(0D, 1.5D, 0D);
        pose.mulPose(Axis.ZN.rotationDegrees(angle));
        pose.translate(0D, -1.5D, 0D);

        MODEL.renderPart(pose, buffer, "Flywheel", TEXTURE, light, overlay);
        pose.popPose();

        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityMachineIndustrialTurbine tile) { return false; }
}
