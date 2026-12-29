package com.hbm.render.tileentity.door;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.hbm.util.ResLocation.ResLocation;

public class RenderTransitionSeal implements IRenderDoors {
    public static final RenderTransitionSeal INSTANCE = new RenderTransitionSeal();

    private record Frame(boolean hidden, Matrix4f transform) { }
    private record Track(String group, Frame[] frames) { }

    private HFRWavefrontObject model;
    private List<Track> tracks;

    @Override public void render(TileEntityDoorGeneric door, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (tracks == null) {
            model = new HFRWavefrontObject(ResLocation("models/block/doors/transition_seal.obj"));
            tracks = readTracks();
        }

        float progress = door.state == TileEntityDoorGeneric.STATE_OPEN ? 1 : 0;
        if (door.currentAnimation != null) {
            progress = (float) Mth.clamp(IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1], 0, 1);
        }

        var consumer = buffer.getBuffer(RenderType.entityCutout(ResLocation("textures/block/doors/transition_seal.png")));
        pose.pushPose();
        pose.translate(0, 0, 0.5);
        var transform = new Matrix4f();
        var normal = new Matrix3f();
        for (Track track : tracks) {
            Frame[] frames = track.frames();
            float frame = (1 - progress) * (frames.length - 1);
            int index = (int) frame;
            Frame first = frames[index];
            if (first.hidden()) continue;
            Frame next = frames[Math.min(index + 1, frames.length - 1)];
            transform.set(first.transform()).lerp(next.transform(), frame - index);
            normal.set(transform).invert().transpose();
            pose.pushPose();
            pose.last().pose().mul(transform);
            pose.last().normal().mul(normal);
            model.renderPart(pose, consumer, track.group(), light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    /** Порядок треков совпадает с группами OBJ. Кадры хранят видимость и матрицу 3×4 по строкам. */
    private static List<Track> readTracks() {
        var path = ResLocation("models/block/doors/transition_seal.frames");
        try (var input = new DataInputStream(Minecraft.getInstance().getResourceManager().getResourceOrThrow(path).open())) {
            if (input.readUnsignedShort() != 0x5453) throw new IOException("Invalid transition seal animation header");
            int count = input.readUnsignedByte();
            if (count < 1 || count > 64) throw new IOException("Invalid transition seal track count");
            var tracks = new ArrayList<Track>(count);
            for (int group = 0; group < count; group++) {
                int frameCount = input.readUnsignedShort();
                if (frameCount < 1 || frameCount > 1_000) throw new IOException("Invalid transition seal frame count");
                var frames = new Frame[frameCount];
                for (int i = 0; i < frameCount; i++) {
                    boolean hidden = input.readBoolean();
                    var matrix = new Matrix4f();
                    matrix.m00(input.readFloat()).m10(input.readFloat()).m20(input.readFloat()).m30(input.readFloat());
                    matrix.m01(input.readFloat()).m11(input.readFloat()).m21(input.readFloat()).m31(input.readFloat());
                    matrix.m02(input.readFloat()).m12(input.readFloat()).m22(input.readFloat()).m32(input.readFloat());
                    frames[i] = new Frame(hidden, matrix);
                }
                tracks.add(new Track(String.format(Locale.ROOT, "part_%02d", group), frames));
            }
            return List.copyOf(tracks);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить анимацию транзитного люка", e);
        }
    }
}
