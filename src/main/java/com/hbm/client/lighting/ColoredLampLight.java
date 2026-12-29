package com.hbm.client.lighting;

import com.hbm.blocks.machine.BlockSpotlight;
import com.hbm_addons.config.AddonConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Adapts the RGB field to client-world sources without forcing chunk loads. */
public final class ColoredLampLight {
    private ColoredLampLight() {}

    public static boolean isSource(BlockState state) {
        return AddonConfig.enableColoredLighting && state.getBlock() instanceof BlockSpotlight lamp
                && lamp.getDyeColor() != null && lamp.isOn(state);
    }

    public static int color(BlockState state) {
        if (!isSource(state)) return 0;
        var lamp = (BlockSpotlight) state.getBlock();
        float[] rgb = lamp.getDyeColor().getTextureDiffuseColors();
        return ColoredLightField.pack(Math.round(rgb[0] * 15),
                Math.round(rgb[1] * 15), Math.round(rgb[2] * 15));
    }

    /** Called on the client thread; the returned immutable field can be read by render workers. */
    public static ColoredLightField snapshot(ClientLevel level, Iterable<BlockPos> sourcePositions) {
        var builder = new ColoredLightField.Builder();
        // Multiple nearby lamps visit many of the same cells. Query geometry once per snapshot.
        var transmissive = new java.util.HashMap<ColoredLightField.Cell, Boolean>();
        for (BlockPos source : sourcePositions) {
            if (!level.hasChunkAt(source)) continue;
            BlockState state = level.getBlockState(source);
            int rgb = color(state);
            if (rgb == 0) continue;
            builder.addSource(new ColoredLightField.Cell(source.getX(), source.getY(), source.getZ()),
                    rgb, 15, cell -> transmissive.computeIfAbsent(cell, candidate -> {
                        BlockPos pos = new BlockPos(candidate.x(), candidate.y(), candidate.z());
                        return !level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos)
                                && level.getBlockState(pos).getLightBlock(level, pos) < 15;
                    }));
        }
        return builder.build();
    }
}
