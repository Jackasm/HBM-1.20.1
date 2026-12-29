package com.hbm.creativetabs;

import com.hbm.items.ModItems;
import com.hbm.util.HBMEnums;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

public class TemplateTab {
    public static CreativeModeTab create() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.template_tab"))
                .icon(() -> ModItems.TEMPLATE_FOLDER.get().getDefaultInstance())
                .displayItems((parameters, output) ->
                        TabContentProvider.addItemsToTab(HBMEnums.CreativeTabRegistry.TEMPLATE_TAB, output))
                .build();
    }
}
