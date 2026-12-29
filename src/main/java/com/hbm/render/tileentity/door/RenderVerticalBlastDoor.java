package com.hbm.render.tileentity.door;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderVerticalBlastDoor implements IRenderDoors {
    public static final RenderVerticalBlastDoor INSTANCE = new RenderVerticalBlastDoor();

    private record Part(HFRWavefrontObject model, RenderType layer) {
        Part(String part) {
            this(new HFRWavefrontObject(ResLocation("models/block/doors/vertical_blast_" + part + ".obj")),
                    RenderType.entityCutout(ResLocation("textures/block/doors/vertical_blast_" + part + ".png")));
        }

        void render(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            model.renderAll(pose, buffer.getBuffer(layer), light, overlay);
        }
    }

    private final Part base = new Part("base");
    private final Part block = new Part("block");
    private final Part tooth = new Part("tooth");
    private final Part slider = new Part("slider");

    @Override
    public void render(TileEntityDoorGeneric door, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        double travel = door.state == TileEntityDoorGeneric.STATE_OPEN ? 0 : 5;
        if (door.currentAnimation != null) {
            travel = 5 * (1 - Mth.clamp(IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1], 0, 1));
        }

        pose.pushPose();
        base.render(pose, buffer, light, overlay);
        pose.translate(0, 3, 0);
        block.render(pose, buffer, light, overlay);
        pose.translate(0, 2 - travel, 0);
        tooth.render(pose, buffer, light, overlay);
        for (int section = 1; section < 5 && section < travel; section++) {
            slider.render(pose, buffer, light, overlay);
            pose.translate(0, 1, 0);
        }
        pose.popPose();
    }
}
