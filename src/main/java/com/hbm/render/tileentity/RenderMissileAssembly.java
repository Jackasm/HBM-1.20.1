package com.hbm.render.tileentity;

import com.hbm.entity.missile.MissileStruct;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.MissileMultipart;
import com.hbm.render.util.MissilePronter;
import com.hbm.tileentity.machine.TileEntityMissileAssembly;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

import static com.hbm.util.ResLocation.ResLocation;

public final class RenderMissileAssembly implements BlockEntityRenderer<TileEntityMissileAssembly> {
    private static final HFRWavefrontObject TABLE = new HFRWavefrontObject(ResLocation("models/block/machines/missile_assembly.obj"));
    private static final HFRWavefrontObject SUPPORT = new HFRWavefrontObject(ResLocation("models/block/machines/strut.obj"));

    public RenderMissileAssembly(BlockEntityRendererProvider.Context context) {}

    public static MissileMultipart preview(Container slots) {
        return MissileMultipart.loadFromStruct(new MissileStruct(slots.getItem(1), slots.getItem(2), slots.getItem(3), slots.getItem(4)));
    }

    @Override public void render(TileEntityMissileAssembly tile, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-tile.getBlockState().getValue(HorizontalDirectionalBlock.FACING).toYRot()));
        TABLE.renderAll(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(ResLocation("textures/block/machines/missile_assembly.png"))), light, overlay);
        var missile = preview(tile.inventory);
        int range = (int) (missile.getHeight() / 2 - 1);
        for (int i = -range; i <= range; i += range >= 2 ? 2 : 1) {
            if (i == 0) continue;
            pose.pushPose();
            pose.translate(i, 0, 0);
            SUPPORT.renderAll(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(ResLocation("textures/block/machines/strut.png"))), light, overlay);
            pose.popPose();
        }
        pose.translate(missile.getHeight() / 2, 1.5, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(90));
        MissilePronter.prontMissile(missile, buffers, pose, light);
        pose.popPose();
    }
}
