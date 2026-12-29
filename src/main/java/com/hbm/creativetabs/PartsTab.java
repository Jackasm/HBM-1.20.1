package com.hbm.creativetabs;

import com.hbm.blocks.generic.BlockBobble;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.items.deco.ItemBobble;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.util.HBMEnums;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

public class PartsTab {
    public static CreativeModeTab create() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.parts_tab"))
                .icon(() -> ModItems.INGOT_URANIUM.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    TabContentProvider.addItemsToTab(HBMEnums.CreativeTabRegistry.PARTS_TAB, output);

                    for (var family : java.util.List.of(ModItems.GRENADE_SHELL, ModItems.GRENADE_FILLING,
                            ModItems.GRENADE_FUZE, ModItems.GRENADE_EXTRA)) {
                        var item = (ItemEnumMulti<?>) family.get();
                        for (Enum<?> variant : item.theEnum.getEnumConstants()) {
                            if (variant.ordinal() != 0) output.accept(ItemEnumMulti.stackFromEnum(item, variant));
                        }
                    }

                    for (BlockBobble.BobbleType type : BlockBobble.BobbleType.values()) {
                        if (type == BlockBobble.BobbleType.NONE) continue;
                        output.accept(ItemBobble.withType(type));
                    }

                    for (net.minecraft.world.item.Item family : new net.minecraft.world.item.Item[]{ModItems.CIRCUIT_STAR_PIECE.get(), ModItems.CIRCUIT_STAR_COMPONENT.get(), ModItems.CHEMICAL_DYE.get()}) {
                        ItemEnumMulti multi = (ItemEnumMulti) family;
                        for (Object type : multi.theEnum.getEnumConstants())
                            output.accept(multi.stackFromEnum((Enum) type));
                    }
                    ItemEnumMulti powderAsh = (ItemEnumMulti) ModItems.POWDER_ASH.get();
                    for (Object enumConstant : powderAsh.theEnum.getEnumConstants()) {
                        output.accept(powderAsh.stackFromEnum((Enum) enumConstant));
                    }

                    ItemEnumMulti page = (ItemEnumMulti) ModItems.PAGE_OF.get();
                    for (Object enumConstant : page.theEnum.getEnumConstants()) {
                        output.accept(page.stackFromEnum((Enum) enumConstant));
                    }

                    ItemEnumMulti pelletRtgDepleted = (ItemEnumMulti) ModItems.PELLET_RTG_DEPLETED.get();
                    for (Object enumConstant : pelletRtgDepleted.theEnum.getEnumConstants()) {
                        output.accept(pelletRtgDepleted.stackFromEnum((Enum) enumConstant));
                    }

                    // Все степени выгорания и классы отходов доступны для проверки переработки.
                    for (var registry : com.hbm.items.ItemRegistryHelper.getItemsForTab(HBMEnums.CreativeTabRegistry.PARTS_TAB).values()) {
                        if (registry.get() instanceof com.hbm.items.machine.ItemSilexMaterial material)
                            for (int variant = 1; variant < material.variants(); variant++)
                                output.accept(com.hbm.items.machine.ItemSilexMaterial.stack(material, 1, variant));
                    }

                    // Bedrock Ore (ItemBedrockOreNew)
                    ItemBedrockOreNew bedrockOre = (ItemBedrockOreNew) ModItems.BEDROCK_ORE.get();
                    for (ItemBedrockOreNew.BedrockOreGrade grade : ItemBedrockOreNew.BedrockOreGrade.values()) {
                        for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
                            output.accept(ItemBedrockOreNew.make(grade, type));
                        }
                    }


                })
                .build();
    }
}
