package com.hbm.api.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

/** Контракт объёмного хранилища. Количество отделено от ItemStack и может быть long. */
public interface ISlotMonitorProvider {
    PneumaticNode getPneumaticNode();
    BlockPos getStoragePos();
    SlotMonitor[] getMonitors();
    ItemStack getSlotAt(int index);
    long getAmountAt(int index);

    /** Все три операции возвращают остаток запроса, а не число перемещённых предметов. */
    long useUpItem(int index, long amount);
    long addItem(int index, long amount);
    long setupType(int index, ItemStack type, long amount);
    boolean allowTypeSetting();

    /** Здесь хранилище проверяет давление, воздух, доступность и дальность. */
    boolean isAvailableToCache(StackCache cache);
}
