package com.hbm.items.ammo;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Отдельный зарегистрированный предмет патрона с сохранённым историческим ключом имени. */
public class ItemAmmo extends Item {
    private final String descriptionId;

    public ItemAmmo(String legacyName, Properties properties) {
        super(properties);
        this.descriptionId = "item.ammo_standard." + legacyName + ".name";
    }

    @Override
    public @NotNull String getDescriptionId(@NotNull ItemStack stack) {
        return descriptionId;
    }
}
