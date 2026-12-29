package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.BlockDummyable;
import com.hbm.sound.ModSounds;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKColumn;
import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.EntityDigammaSpear;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.entity.projectile.EntityRBMKDebris.Fragment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.hbm.network.PacketHandler;
import com.hbm.network.client.AuxParticlePacketNT;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class RBMKMeltdown {
    private static final ResourceLocation ADVANCEMENT = new ResourceLocation("hbm", "rbmk_meltdown");

    private RBMKMeltdown() {}

    static void run(ServerLevel level, TileEntityRBMKColumn origin) {
        run(level, origin, origin.getBlockState().getBlock(), null);
    }

    static void run(ServerLevel level, TileEntityRBMKColumn origin, Block originBlock, @Nullable BlockPos removedPart) {
        List<TileEntityRBMKColumn> columns = connectedColumns(level, origin);
        if (columns.isEmpty()) return;
        RBMKOverpressure overpressure = RBMKOverpressure.capture(level, columns);
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        Set<BlockPos> fuel = new HashSet<>();
        for (TileEntityRBMKColumn column : columns) {
            BlockPos pos = column.getBlockPos();
            minX = Math.min(minX, pos.getX());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxZ = Math.max(maxZ, pos.getZ());
            if (column.hasInstalledFuel()) fuel.add(pos);
        }

        boolean digamma = columns.stream().anyMatch(TileEntityRBMKColumn::hasDigammaFuel);
        Set<BlockPos> contaminatedNeighbors = new HashSet<>();
        for (BlockPos pos : fuel) {
            for (Direction side : Direction.Plane.HORIZONTAL) contaminatedNeighbors.add(pos.relative(side));
        }

        boolean previous = BlockDummyable.safeRem;
        BlockDummyable.setSafeRem(true);
        try {
            for (TileEntityRBMKColumn column : columns) {
                BlockPos pos = column.getBlockPos();
                int edge = Math.min(Math.min(pos.getX() - minX, maxX - pos.getX()),
                        Math.min(pos.getZ() - minZ, maxZ - pos.getZ()));
                int columnHeight = column.columnHeight();
                int reduction = Mth.clamp(edge + 1, 1, columnHeight);
                if (level.random.nextInt(3) == 0) reduction++;
                int remnantHeight = columnHeight + 1 - reduction;
                Block block = column == origin ? originBlock : column.getBlockState().getBlock();
                boolean fueled = fuel.contains(pos);
                boolean contaminated = contaminatedNeighbors.contains(pos);
                BlockPos top = pos.above(columnHeight);
                BlockState topState = level.getBlockState(top);
                RBMKColumn.Lid lid = !top.equals(removedPart) && topState.is(block)
                        ? topState.getValue(RBMKColumn.LID) : RBMKColumn.Lid.NONE;
                ejectDebris(level, column, block, fueled, lid);
                for (int height = columnHeight; height >= 0; height--) {
                    BlockPos part = pos.above(height);
                    BlockState current = level.getBlockState(part);
                    if (part.equals(removedPart) || !current.is(block)
                            || (height > 0 && block instanceof RBMKColumn rbmk && rbmk.isCore(current))) continue;
                    Block replacement;
                    if (fueled) replacement = ModBlocks.CORIUM_BLOCK.get();
                    else if (height > remnantHeight) replacement = Blocks.AIR;
                    else if (contaminated && height == 0) {
                        replacement = digamma ? ModBlocks.PRIBRIS_DIGAMMA.get() : ModBlocks.PRIBRIS_RADIATING.get();
                    }
                    else if (reduction > 1 && height == remnantHeight) replacement = ModBlocks.PRIBRIS_BURNING.get();
                    else replacement = ModBlocks.PRIBRIS.get();
                    if (level.setBlock(part, replacement.defaultBlockState(), Block.UPDATE_ALL)) {
                        level.removeBlockEntity(part);
                    }
                }
            }
        } finally {
            BlockDummyable.setSafeRem(previous);
        }
        overpressure.rupture(level);
        BlockPos pos = origin.getBlockPos();
        if (digamma) {
            var spear = new EntityDigammaSpear(ModEntities.DIGAMMA_SPEAR.get(), level);
            spear.setPos((minX + maxX) / 2.0 + 0.5, pos.getY() + 100, (minZ + maxZ) / 2.0 + 0.5);
            level.addFreshEntity(spear);
        }
        var advancement = level.getServer().getAdvancements().getAdvancement(ADVANCEMENT);
        if (advancement != null) {
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(50))) {
                player.getAdvancements().award(advancement, "witnessed");
            }
        }
        double centerX = ((double) minX + maxX + 1) / 2;
        double centerZ = ((double) minZ + maxZ + 1) / 2;
        double baseY = pos.getY() + 1;
        CompoundTag effect = new CompoundTag();
        effect.putString("type", "rbmkmush");
        effect.putFloat("scale", Math.max(1, Math.min(maxX - minX, maxZ - minZ)));
        PacketHandler.CHANNEL.send(PacketDistributor.NEAR.with(
                PacketDistributor.TargetPoint.p(centerX, baseY, centerZ, 250, level.dimension())),
                new AuxParticlePacketNT(effect, centerX, baseY, centerZ));
        level.playSound(null, centerX, baseY, centerZ, ModSounds.RBMK_EXPLOSION.get(), SoundSource.BLOCKS, 50, 1);
    }

    private static void ejectDebris(ServerLevel level, TileEntityRBMKColumn column, Block block,
                                    boolean fueled, RBMKColumn.Lid lid) {
        BlockPos pos = column.getBlockPos();
        int launchHeight = column.columnHeight() + 1;
        RBMKColumn.Kind kind = column.kind();
        if (kind.isFuelChannel()) {
            eject(level, pos, launchHeight, Fragment.CASING, 1);
            if (fueled) eject(level, pos, launchHeight, Fragment.FUEL, 1 + level.random.nextInt(column.columnHeight()));
        } else if (kind.isControlChannel()) {
            eject(level, pos, launchHeight, Fragment.ROD, 2 + level.random.nextInt(2));
        } else if (block != ModBlocks.RBMK_MODERATOR.get()) {
            int minimum = kind == RBMKColumn.Kind.OUTGASSER ? 4 : 1;
            eject(level, pos, launchHeight, Fragment.BEAM, minimum + level.random.nextInt(2));
        }
        if (kind.isModerated() || block == ModBlocks.RBMK_MODERATOR.get()) {
            eject(level, pos, launchHeight, Fragment.GRAPHITE, 2 + level.random.nextInt(2));
        }
        switch (lid) {
            case OPAQUE -> eject(level, pos, launchHeight, Fragment.LID, 1);
            case GLASS -> eject(level, pos, launchHeight, Fragment.GLASS_LID, 1);
            case NONE -> { }
        }
    }

    private static void eject(ServerLevel level, BlockPos pos, int launchHeight, Fragment fragment, int count) {
        boolean lid = fragment == Fragment.LID || fragment == Fragment.GLASS_LID;
        double spread = lid ? 0.125 : 0.25;
        for (int i = 0; i < count; i++) {
            EntityRBMKDebris debris = new EntityRBMKDebris(ModEntities.RBMK_DEBRIS.get(), level);
            debris.setFragment(fragment);
            debris.setPos(pos.getX() + 0.5, pos.getY() + launchHeight, pos.getZ() + 0.5);
            debris.setDeltaMovement(level.random.nextGaussian() * spread,
                    (lid ? 0.75 : 0.25) + level.random.nextDouble() * 1.25, level.random.nextGaussian() * spread);
            level.addFreshEntity(debris);
        }
    }

    private static List<TileEntityRBMKColumn> connectedColumns(ServerLevel level, TileEntityRBMKColumn origin) {
        BlockPos center = origin.getBlockPos();
        List<TileEntityRBMKColumn> columns = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        pending.add(center);
        visited.add(center);
        while (!pending.isEmpty()) {
            BlockPos pos = pending.remove();
            TileEntityRBMKColumn column;
            if (pos.equals(center)) {
                column = origin;
            } else if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof TileEntityRBMKColumn neighbor
                    && !neighbor.kind().isStandalone()) {
                column = neighbor;
            } else {
                continue;
            }
            columns.add(column);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(side);
                if (visited.add(next)) pending.add(next);
            }
        }
        return columns;
    }
}
