package com.hbm.items.weapon.sedna.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Server-side excavation geometry and permission-aware block breaking for the drill. */
public final class DrillMining {
    private DrillMining() {}

    public static BlockHitResult target(ServerPlayer player, double reach) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(Math.max(0, Math.min(reach, 10))));
        return player.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, player));
    }

    /** Center first, then concentric cubic shells. */
    public static List<BlockPos> targets(BlockHitResult hit, int radius) {
        if (hit.getType() != HitResult.Type.BLOCK) return List.of();
        int size = Math.max(0, Math.min(radius, 3));
        BlockPos center = hit.getBlockPos();
        List<BlockPos> result = new ArrayList<>();
        result.add(center);
        for (int ring = 1; ring <= size; ring++) {
            for (int x = -ring; x <= ring; x++)
                for (int y = -ring; y <= ring; y++)
                    for (int z = -ring; z <= ring; z++) {
                        if (Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) != ring) continue;
                        result.add(center.offset(x, y, z));
                    }
        }
        return result;
    }

    /** Let the vanilla server game mode enforce break events, restrictions and drops. */
    public static boolean tryBreak(ServerPlayer player, BlockPos pos) {
        return tryBreak(player, pos, true);
    }

    public static boolean tryBreak(ServerPlayer player, BlockPos pos, boolean center) {
        var level = player.serverLevel();
        if (player.isSpectator() || !level.hasChunkAt(pos)
                || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(player, pos)) return false;
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0) return false;
        if (!player.gameMode.destroyBlock(pos)) return false;
        // destroyBlock excludes the initiating player from vanilla break effects.
        if (center) {
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(
                    2001, pos, net.minecraft.world.level.block.Block.getId(state), false));
        } else {
            level.sendParticles(player, new net.minecraft.core.particles.BlockParticleOption(
                    net.minecraft.core.particles.ParticleTypes.BLOCK, state), false,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.25D, 0.25D, 0.08D);
        }
        return true;
    }
}
