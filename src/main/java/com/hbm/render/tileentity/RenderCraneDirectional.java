package com.hbm.render.tileentity;

import com.hbm.tileentity.network.TileEntityCraneBase;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.hbm.util.ResLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * Общая матрица граней кубического крана из 1.7.10 ({@code BlockCraneBase.getIcon}).
 * <p>
 * Направление входа и выхода живёт в BlockEntity ({@link TileEntityCraneBase#directions()}),
 * поэтому выбор текстуры идёт при рендере, а не через blockstate. Наследник задаёт только
 * имена текстур своего семейства.
 */
public abstract class RenderCraneDirectional<T extends net.minecraft.world.level.block.entity.BlockEntity> implements BlockEntityRenderer<T> {

    protected RenderCraneDirectional(BlockEntityRendererProvider.Context context) {}

    /** Базовые грани: верх/низ, боковая, вход/выход и их боковые варианты. */
    protected abstract String top();

    protected abstract String side();

    protected abstract String in();

    protected abstract String sideIn();

    protected abstract String out();

    protected abstract String sideOut();

    /** Направленные варианты: зависят от ориентации входа/выхода. */
    protected abstract String directional();

    protected abstract String directionalUp();

    protected abstract String directionalDown();

    protected abstract String directionalTurnLeft();

    protected abstract String directionalTurnRight();

    /** Восемь боковых вариантов «поворот вокруг вертикальной или горизонтальной оси». */
    protected abstract String sideLeftTurnUp();

    protected abstract String sideRightTurnUp();

    protected abstract String sideLeftTurnDown();

    protected abstract String sideRightTurnDown();

    protected abstract String sideUpTurnLeft();

    protected abstract String sideUpTurnRight();

    protected abstract String sideDownTurnLeft();

    protected abstract String sideDownTurnRight();

    private static ResourceLocation texture(String name) {
        return ResLocation.ResLocation("textures/block/" + name + ".png");
    }

    /** Ось «среднего пальца»: векторное произведение output × input, как в эталонном output.getRotation(input). */
    private static Direction rotation(Direction input, Direction output) {
        int x = output.getStepY() * input.getStepZ() - output.getStepZ() * input.getStepY();
        int y = output.getStepZ() * input.getStepX() - output.getStepX() * input.getStepZ();
        int z = output.getStepX() * input.getStepY() - output.getStepY() * input.getStepX();
        for (Direction direction : Direction.values()) {
            if (direction.getStepX() == x && direction.getStepY() == y && direction.getStepZ() == z) return direction;
        }
        return null;
    }

    private String textureFor(int side, Direction input, Direction output, boolean overridden, Direction rotation) {
        if (side == 0 || side == 1) {
            if (side == output.get3DDataValue()) return out();
            if (side == input.get3DDataValue()) return in();

            if (side == 1) {
                if (overridden) {
                    if (rotation == Direction.UP) return directionalTurnLeft();
                    if (rotation == Direction.DOWN) return directionalTurnRight();
                } else {
                    return directional();
                }
            }
            return top();
        }

        if (side == output.get3DDataValue()) return sideOut();
        if (side == input.get3DDataValue()) return sideIn();

        if (overridden && rotation != null) {
            if (rotation.get3DDataValue() == side) {
                if (output == Direction.UP) return sideLeftTurnUp();
                if (output == Direction.DOWN) return sideRightTurnDown();
                if (input == Direction.UP) return sideUpTurnRight();
                if (input == Direction.DOWN) return sideDownTurnLeft();
            }
            if (rotation.getOpposite().get3DDataValue() == side) {
                if (output == Direction.UP) return sideRightTurnUp();
                if (output == Direction.DOWN) return sideLeftTurnDown();
                if (input == Direction.UP) return sideUpTurnLeft();
                if (input == Direction.DOWN) return sideDownTurnRight();
            }
        }

        if (!overridden) {
            if (output == Direction.UP) return directionalUp();
            if (output == Direction.DOWN) return directionalDown();
        }
        return side();
    }

    @Override
    public void render(@NotNull T tile, float partialTicks, @NotNull PoseStack pose, @NotNull MultiBufferSource buffer,
                       int light, int overlay) {
        Direction input = Direction.NORTH;
        Direction output = Direction.SOUTH;
        boolean overridden = false;
        Direction rotation = null;

        if (tile instanceof TileEntityCraneBase crane) {
            input = crane.directions().input();
            output = crane.directions().output();
            Direction override = crane.directions().outputOverride();
            overridden = override != null && override != input.getOpposite();
            rotation = rotation(input, output);
        }

        for (Direction face : Direction.values()) {
            String name = textureFor(
                    face.get3DDataValue(),
                    input,
                    output,
                    overridden,
                    rotation
            );

            VertexConsumer consumer = buffer.getBuffer(
                    RenderType.entityCutout(texture(name))
            );

            int uvRotation = 0;

            if (face == Direction.UP && input.getAxis().isHorizontal() && output.getAxis().isHorizontal()) {
                // При нулевом UV-повороте верх текстуры смотрит на запад.
                // На повороте ориентируем хвост стрелки на входную грань.
                uvRotation = switch (input.getOpposite()) {
                    case WEST -> 0;
                    case NORTH -> 1;
                    case EAST -> 2;
                    case SOUTH -> 3;
                    default -> 0;
                };
            }

            quad(pose, consumer, face, light, overlay, uvRotation);
        }
    }

    /** Квад единичного куба: четыре вершины против часовой стрелки, UV как у ванильного куба. */
    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay
    ) {
        quad(pose, consumer, face, light, overlay, 0);
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay,
            int uvRotation
    ) {
        quad(pose, consumer, face, light, overlay,
                255, 255, 255, uvRotation);
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay,
            int red,
            int green,
            int blue
    ) {
        quad(pose, consumer, face, light, overlay,
                red, green, blue, 0);
    }

    protected static void quad(
            PoseStack pose,
            VertexConsumer consumer,
            Direction face,
            int light,
            int overlay,
            int red,
            int green,
            int blue,
            int uvRotation
    ) {
        float[][] corners = switch (face) {
            case DOWN -> new float[][]{
                    {0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}
            };
            case UP -> new float[][]{
                    {0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}
            };
            case NORTH -> new float[][]{
                    {1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}
            };
            case SOUTH -> new float[][]{
                    {0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}
            };
            case WEST -> new float[][]{
                    {0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}
            };
            case EAST -> new float[][]{
                    {1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}
            };
        };

        float[][] uvs = {
                {0, 0},
                {0, 1},
                {1, 1},
                {1, 0}
        };

        PoseStack.Pose last = pose.last();

        for (int i = 0; i < 4; i++) {
            int uvIndex = (i + uvRotation) % 4;

            consumer.vertex(
                            last.pose(),
                            corners[i][0],
                            corners[i][1],
                            corners[i][2]
                    )
                    .color(red, green, blue, 255)
                    .uv(uvs[uvIndex][0], uvs[uvIndex][1])
                    .overlayCoords(overlay)
                    .uv2(light)
                    .normal(
                            last.normal(),
                            face.getStepX(),
                            face.getStepY(),
                            face.getStepZ()
                    )
                    .endVertex();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull T tile) {
        return true;
    }
}
