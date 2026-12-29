package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPWRPrinter;
import com.hbm.inventory.container.PWRPrintData;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Экспорт последовательных горизонтальных срезов игровой постройки в PNG на клиенте. */
public class GUIPWRPrinter extends AbstractContainerScreen<ContainerPWRPrinter> {
    private final PWRPrintData data;
    private final int minX, minY, minZ, maxX, maxY, maxZ;
    private int slice;
    private Path output;

    public GUIPWRPrinter(ContainerPWRPrinter menu, Inventory inv, Component title) {
        super(menu, inv, title);
        data = menu.getData();
        minX = data.cells().keySet().stream().mapToInt(BlockPos::getX).min().orElse(0);
        minY = data.cells().keySet().stream().mapToInt(BlockPos::getY).min().orElse(0);
        minZ = data.cells().keySet().stream().mapToInt(BlockPos::getZ).min().orElse(0);
        maxX = data.cells().keySet().stream().mapToInt(BlockPos::getX).max().orElse(0);
        maxY = data.cells().keySet().stream().mapToInt(BlockPos::getY).max().orElse(0);
        maxZ = data.cells().keySet().stream().mapToInt(BlockPos::getZ).max().orElse(0);
        slice = minY;
    }

    @Override protected void init() {
        super.init();
        if (output == null && minecraft != null) {
            String name = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss.SSS"));
            output = minecraft.gameDirectory.toPath().resolve("printer").resolve(name);
        }
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        if (minecraft == null || minecraft.player == null || output == null) return;
        if (slice > maxY) {
            minecraft.player.displayClientMessage(Component.translatable("hbm.pwr.printer.saved", output.toString()), false);
            onClose();
            return;
        }

        graphics.fill(0, 0, width, height, 0xffff00ff);
        graphics.flush();
        PoseStack pose = graphics.pose();
        pose.pushPose();
        try {
            int sx = maxX - minX + 1, sz = maxZ - minZ + 1;
            boolean swizzle = data.direction() == Direction.EAST || data.direction() == Direction.WEST;
            int rx = swizzle ? sz : sx, rz = swizzle ? sx : sz;
            float scale = Math.min(24F, Math.min(width, height) / (float) Math.max(1, (rx + rz) * 2));
            pose.translate(width / 2D, height / 2D - 12, 400);
            pose.scale(scale, -scale, scale * 0.5F);
            pose.mulPose(Axis.XP.rotationDegrees(30F));
            pose.mulPose(Axis.YP.rotationDegrees(225F));
            pose.translate(-rx / 2D, 0, -rz / 2D);
            var buffer = minecraft.renderBuffers().bufferSource();
            for (Map.Entry<BlockPos, BlockState> entry : data.cells().entrySet()) {
                BlockPos pos = entry.getKey();
                if (pos.getY() != slice) continue;
                int x = pos.getX() - minX, z = pos.getZ() - minZ;
                int dx = x, dz = z;
                switch (data.direction()) {
                    case WEST -> { dx = sz - 1 - z; dz = x; }
                    case SOUTH -> { dx = sx - 1 - x; dz = sz - 1 - z; }
                    case EAST -> { dx = z; dz = sx - 1 - x; }
                    default -> { }
                }
                pose.pushPose();
                pose.translate(dx, 0, dz);
                minecraft.getBlockRenderer().renderSingleBlock(entry.getValue(), pose, buffer,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            buffer.endBatch();
        } finally {
            pose.popPose();
        }
        try {
            Files.createDirectories(output);
            try (NativeImage image = Screenshot.takeScreenshot(minecraft.getMainRenderTarget())) {
                removeBackground(image);
                image.writeToFile(output.resolve("slice_" + (slice - minY) + ".png"));
            }
            slice++;
        } catch (IOException ex) {
            minecraft.player.displayClientMessage(Component.translatable("hbm.pwr.printer.error", ex.getMessage()), false);
            onClose();
        }
    }

    private static void removeBackground(NativeImage image) {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getPixelRGBA(x, y) & 0xffffff) == 0xff00ff) image.setPixelRGBA(x, y, 0);
            }
        }
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) { }
}
