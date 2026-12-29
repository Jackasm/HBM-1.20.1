package com.hbm.integration.jei.anvil;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.NTMAnvil;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public final class AnvilJeiTiers {
    static final int HEIGHT = 110;

    private AnvilJeiTiers() {}

    public static List<RegistryObject<Block>> anvils() {
        return List.of(ModBlocks.ANVIL_IRON, ModBlocks.ANVIL_LEAD, ModBlocks.ANVIL_STEEL,
                ModBlocks.ANVIL_DESH, ModBlocks.ANVIL_SATURNITE, ModBlocks.ANVIL_FERROURANIUM,
                ModBlocks.ANVIL_BISMUTH_BRONZE, ModBlocks.ANVIL_ARSENIC_BRONZE,
                ModBlocks.ANVIL_SCHRABIDATE, ModBlocks.ANVIL_DNT, ModBlocks.ANVIL_OSMIRIDIUM,
                ModBlocks.ANVIL_MURKY);
    }

    static void addSlot(IRecipeLayoutBuilder builder, int minimum, int maximum) {
        int lowest = Integer.MAX_VALUE;
        List<ItemStack> stacks = new ArrayList<>();
        for (var entry : anvils()) {
            if (!(entry.get() instanceof NTMAnvil anvil)) continue;
            int tier = anvil.tier;
            if (tier < minimum || (maximum >= 0 && tier > maximum) || tier > lowest) continue;
            if (tier < lowest) {
                stacks.clear();
                lowest = tier;
            }
            stacks.add(new ItemStack(anvil));
        }
        if (!stacks.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 2, 91)
                    .setStandardSlotBackground()
                    .addItemStacks(stacks);
        }
    }

    static void draw(GuiGraphics graphics, int minimum, int maximum) {
        int from = Math.max(NTMAnvil.TIER_IRON, minimum);
        String tiers = maximum < 0 ? from + "+"
                : maximum == from ? Integer.toString(from) : from + "–" + maximum;
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("container.anvil.jei.required_tier", tiers),
                24, 95, 0x404040, false);
    }
}
