package com.hbm.client;

import com.hbm.blocks.BlockDummyable;
import com.hbm.util.MultiblockOutlineGeometry;
import com.hbm.util.MultiblockOutlineGeometry.Segment;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class ClientBlockHighlightHandler {

    // Подсвечивается только одна машина. Сравниваем координаты всех боксов,
    // а не только ядро и направление: улучшения могут менять форму без смены
    // состояния блока. Кэш содержит один результат и не растёт бесконечно.
    // Только для сравнения внешнего вида. В старом PR #297 использовался FULL.
    // Чтобы вернуть исходную обводку, выберите OutlineMode.FULL.
    private static final MultiblockOutlineGeometry.OutlineMode OUTLINE_MODE =
            MultiblockOutlineGeometry.OutlineMode.WITHOUT_CONCAVE;

    private static OutlineCache lastOutline;

    private record OutlineCache(BlockDummyable block, BlockPos core,
                                Direction facing, List<AABB> boxes,
                                List<Segment> segments) {}

    public static boolean shouldDraw(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof BlockDummyable;
    }

    public static void draw(PoseStack poseStack, MultiBufferSource buffer,
                            Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockDummyable dummyable)) return;

        BlockPos core = dummyable.findCore(level, pos);
        if (core == null) return;

        BlockState coreState = level.getBlockState(core);
        Direction rot = coreState.getValue(BlockDummyable.FACING);
        List<AABB> boxes = dummyable.getHighlightBoxes(level, core, rot);
        if (boxes == null || boxes.isEmpty()) return;

        List<Segment> outline = null;
        if (boxes.size() > 1) {
            OutlineCache previous = lastOutline;
            if (previous == null || previous.block() != dummyable
                    || !previous.core().equals(core) || previous.facing() != rot
                    || !sameBoxes(previous.boxes(), boxes)) {
                try {
                    outline = MultiblockOutlineGeometry.outline(boxes, OUTLINE_MODE);
                } catch (IllegalArgumentException badGeometry) {
                    // При некорректной или слишком большой нестандартной форме
                    // оставляем прежнюю обводку, не обрывая клиентский рендер.
                }
                lastOutline = new OutlineCache(dummyable, core, rot,
                        List.copyOf(boxes), outline);
            } else {
                outline = previous.segments();
            }
        }

        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());

        if (boxes.size() > 1 && outline != null) {
            renderSegments(poseStack, consumer, outline);
        } else {
            // Быстрый путь для одной коробки и резервный рендер для особых форм.
            for (AABB box : boxes) {
                LevelRenderer.renderLineBox(poseStack, consumer, box,
                        0.0F, 1.0F, 0.0F, 0.4F);
            }
        }
        poseStack.popPose();
    }

    private static boolean sameBoxes(List<AABB> oldBoxes, List<AABB> newBoxes) {
        if (oldBoxes.size() != newBoxes.size()) return false;
        for (int i = 0; i < oldBoxes.size(); i++) {
            AABB a = oldBoxes.get(i);
            AABB b = newBoxes.get(i);
            if (Double.compare(a.minX, b.minX) != 0
                    || Double.compare(a.minY, b.minY) != 0
                    || Double.compare(a.minZ, b.minZ) != 0
                    || Double.compare(a.maxX, b.maxX) != 0
                    || Double.compare(a.maxY, b.maxY) != 0
                    || Double.compare(a.maxZ, b.maxZ) != 0) return false;
        }
        return true;
    }

    private static void renderSegments(PoseStack poseStack, VertexConsumer consumer,
                                       List<Segment> outline) {
        var pose = poseStack.last();
        for (Segment s : outline) {
            float nx = s.x1() == s.x2() ? 0.0F : 1.0F;
            float ny = s.y1() == s.y2() ? 0.0F : 1.0F;
            float nz = s.z1() == s.z2() ? 0.0F : 1.0F;
            consumer.vertex(pose.pose(), (float) s.x1(), (float) s.y1(), (float) s.z1())
                    .color(0.0F, 1.0F, 0.0F, 0.4F)
                    .normal(pose.normal(), nx, ny, nz)
                    .endVertex();
            consumer.vertex(pose.pose(), (float) s.x2(), (float) s.y2(), (float) s.z2())
                    .color(0.0F, 1.0F, 0.0F, 0.4F)
                    .normal(pose.normal(), nx, ny, nz)
                    .endVertex();
        }
    }
}
