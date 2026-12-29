package com.hbm.saveddata.satellites;

import com.hbm.entity.ModEntities;
import com.hbm.entity.logic.EntityDeathBlast;
import com.hbm.items.ModItems;
import com.hbm.saveddata.SatelliteSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class SatelliteDeathRay extends Satellite {
    public static final int CHARGE_TICKS = 5 * 60 * 20;

    private long readyAt;

    public SatelliteDeathRay() {
        satIface = Interfaces.SAT_COORD;
    }

    @Override
    public String getType() {
        return "ORBITAL_FUN_PLATFORM_:)";
    }

    @Override
    public Component[] getInfo(Level level) {
        long remaining = readyAt - level.getGameTime();
        return new Component[] {
                Component.translatable(ModItems.SAT_DEATH_RAY.get().getDescriptionId()),
                remaining <= 0 ? Component.translatable("satellite.death_ray.ready")
                        : Component.translatable("satellite.death_ray.cooldown", (remaining + 19) / 20)
        };
    }

    @Override
    public void onCommandImpl(Level level, String... args) {
        if (!(level instanceof ServerLevel server) || args.length == 0) return;
        switch (args[0]) {
            case "canfire" -> tx = server.getGameTime() >= readyAt ? "TRUE" : "FALSE";
            case "fire" -> fire(server);
            default -> { }
        }
    }

    @Override
    public void onCoordAction(Level level, Player player, int x, int y, int z) {
        if (!(level instanceof ServerLevel server)) return;
        targetX = x;
        targetZ = z;
        fire(server);
        SatelliteSavedData.getData(server).setDirty();
    }

    private void fire(ServerLevel level) {
        if (level.getGameTime() < readyAt) return;
        BlockPos column = new BlockPos(targetX, level.getMinBuildHeight(), targetZ);
        if (!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column)) return;

        int height = level.getHeight(Heightmap.Types.WORLD_SURFACE, targetX, targetZ);
        var blast = new EntityDeathBlast(ModEntities.DEATH_BLAST.get(), level);
        blast.setPos(targetX + 0.5, height, targetZ + 0.5);
        if (level.addFreshEntity(blast)) {
            readyAt = level.getGameTime() + CHARGE_TICKS;
            SatelliteSavedData.getData(level).setDirty();
        }
    }

    @Override
    public void writeToNBT(CompoundTag tag) {
        super.writeToNBT(tag);
        tag.putLong("readyAt", readyAt);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        super.readFromNBT(tag);
        readyAt = tag.getLong("readyAt");
    }
}
