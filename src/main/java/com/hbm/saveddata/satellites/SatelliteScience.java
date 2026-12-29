package com.hbm.saveddata.satellites;

import com.hbm.items.ModItems;
import com.hbm.saveddata.SatelliteSavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

public class SatelliteScience extends Satellite {

    public static final int FLIGHT_DATA_INTERVAL = 15 * 60 * 20;

    private static final long ORBIT_DATA_DURATION = 100L * 60 * 60 * 20;

    private long nextFlightDataTick;
    private int sensorCount;
    private long sensorProgress;
    private long sensorUpdatedAt;

    private static final long CRYSTAL_ASSEMBLY_DURATION = 3L * 60 * 20;

    private int assemblerCount;
    private int pendingOrders;
    private long assemblyProgress;
    private long assemblyUpdatedAt;

    @Override
    public String getType() {
        return "SCIENCE_PROBE";
    }

    /** Заменяет один пустой диск данными, когда орбитальный зонд завершил измерения. */
    public ItemStack recordFlightData(ServerLevel level, ItemStack blankDisk) {
        if (blankDisk.getCount() != 1 || !blankDisk.is(ModItems.DRIVE_DISK_EMPTY.get())) return ItemStack.EMPTY;
        long tick = level.getGameTime();
        updateSensors(tick);
        if (sensorProgress >= ORBIT_DATA_DURATION) {
            sensorProgress = 0;
            SatelliteSavedData.getData(level).setDirty();
            return new ItemStack(ModItems.DRIVE_DISK_ORBITDATA.get());
        }
        if (tick < nextFlightDataTick) return ItemStack.EMPTY;
        nextFlightDataTick = tick + FLIGHT_DATA_INTERVAL;
        SatelliteSavedData.getData(level).setDirty();
        return new ItemStack(ModItems.DRIVE_DISK_FLIGHTDATA.get());
    }

    @Override
    protected boolean acceptPayload(ServerLevel level, ItemStack payload) {
        long tick = level.getGameTime();
        if (payload.is(ModItems.SAT_SCIENCE_SENSOR.get()) && sensorCount < Integer.MAX_VALUE) {
            updateSensors(tick);
            sensorCount++;
            return true;
        }
        if (payload.is(ModItems.SAT_SCIENCE_ASSEMBLER.get()) && assemblerCount < Integer.MAX_VALUE) {
            updateAssembly(tick);
            assemblerCount++;
            return true;
        }
        if (payload.is(ModItems.ORBITAL_CRYSTAL_CIRCUIT.get()) && pendingOrders < Integer.MAX_VALUE) {
            updateAssembly(tick);
            pendingOrders++;
            return true;
        }
        return false;
    }

    public ItemStack takeAssemblyResult(ServerLevel level) {
        updateAssembly(level.getGameTime());
        if (pendingOrders == 0 || assemblyProgress < CRYSTAL_ASSEMBLY_DURATION) return ItemStack.EMPTY;
        pendingOrders--;
        assemblyProgress = 0;
        SatelliteSavedData.getData(level).setDirty();
        return new ItemStack(ModItems.CIRCUIT_CRYSTAL.get());
    }

    private void updateAssembly(long tick) {
        if (pendingOrders > 0 && assemblerCount > 0) {
            long elapsed = Math.min(CRYSTAL_ASSEMBLY_DURATION, Math.max(0, tick - assemblyUpdatedAt));
            assemblyProgress = Math.min(CRYSTAL_ASSEMBLY_DURATION, assemblyProgress + elapsed * assemblerCount);
        }
        assemblyUpdatedAt = tick;
    }

    private void updateSensors(long tick) {
        if (sensorCount > 0) {
            long elapsed = Math.min(ORBIT_DATA_DURATION, Math.max(0, tick - sensorUpdatedAt));
            sensorProgress = Math.min(ORBIT_DATA_DURATION, sensorProgress + elapsed * sensorCount);
        }
        sensorUpdatedAt = tick;
    }

    @Override
    public void onOrbit(net.minecraft.world.level.Level level, double x, double y, double z) {
        super.onOrbit(level, x, y, z);
        nextFlightDataTick = level.getGameTime() + FLIGHT_DATA_INTERVAL;
    }

    @Override
    public void writeToNBT(CompoundTag tag) {
        super.writeToNBT(tag);
        tag.putLong("nextFlightDataTick", nextFlightDataTick);
        tag.putInt("sensorCount", sensorCount);
        tag.putLong("sensorProgress", sensorProgress);
        tag.putLong("sensorUpdatedAt", sensorUpdatedAt);
        tag.putInt("assemblerCount", assemblerCount);
        tag.putInt("pendingOrders", pendingOrders);
        tag.putLong("assemblyProgress", assemblyProgress);
        tag.putLong("assemblyUpdatedAt", assemblyUpdatedAt);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        super.readFromNBT(tag);
        nextFlightDataTick = tag.getLong("nextFlightDataTick");
        sensorCount = Math.max(0, tag.getInt("sensorCount"));
        sensorProgress = Math.min(ORBIT_DATA_DURATION, Math.max(0, tag.getLong("sensorProgress")));
        sensorUpdatedAt = tag.getLong("sensorUpdatedAt");
        assemblerCount = Math.max(0, tag.getInt("assemblerCount"));
        pendingOrders = Math.max(0, tag.getInt("pendingOrders"));
        assemblyProgress = Math.min(CRYSTAL_ASSEMBLY_DURATION, Math.max(0, tag.getLong("assemblyProgress")));
        assemblyUpdatedAt = tag.getLong("assemblyUpdatedAt");
    }
}
