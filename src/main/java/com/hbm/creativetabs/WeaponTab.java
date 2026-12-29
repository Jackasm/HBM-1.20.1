package com.hbm.creativetabs;

import com.hbm.items.ModGunItems;
import com.hbm.items.weapon.ItemGrenadeUniversal;
import com.hbm.util.HBMEnums;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

public class WeaponTab {
    public static CreativeModeTab create() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.weapon_tab"))
                .icon(() -> ModGunItems.GUN_MARESLEG.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    TabContentProvider.addItemsToTab(HBMEnums.CreativeTabRegistry.WEAPON_TAB, output);
                    ItemGrenadeUniversal.combinations().forEach(parts -> output.accept(parts.stack()));
                })
                .build();
    }
}
