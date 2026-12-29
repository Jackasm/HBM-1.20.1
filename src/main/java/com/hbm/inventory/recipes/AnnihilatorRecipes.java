package com.hbm.inventory.recipes;

import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModItemTags;
import com.hbm.items.ModItems;
import com.hbm.saveddata.AnnihilatorSavedData;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import static com.hbm.util.ResLocation.ResLocation;

public class AnnihilatorRecipes {

    public record Milestone(Item item, TagKey<Item> tag, int threshold, String blueprint) {
        public boolean matches(ItemStack stack) {
            return tag != null ? stack.is(tag) : stack.is(item);
        }

        public String key(ItemStack stack) {
            return tag != null ? AnnihilatorSavedData.tagKey(tag) : AnnihilatorSavedData.itemKey(stack);
        }
    }

    public static final List<Milestone> MILESTONES = List.of(
            tag(ModItemTags.INGOTS_STEEL, 256, "steel"),
            item(ModItems.BILLET_SILICON.get(), 256, "chip"),
            item(ModItems.NUGGET_BISMUTH.get(), 128, "chip_bismoid"),
            item(ModItems.PELLET_CHARGED.get(), 1_024, "chip_quantum"),
            item(ModItems.BILLET_URANIUM.get(), 256, "gascent"),
            tag(ModItemTags.ANY_PLASTIC_INGOT, 512, "plastic"),
            tag(ItemTags.create(ResLocation("forge", "ingots/rubber")), 512, "rubber"),
            item(ModItems.INGOT_FERROURANIUM.get(), 1_024, "ferrouranium"),
            item(ModItems.POWDER_STRONTIUM.get(), 512, "strontium"),
            tag(ModItemTags.ANY_HARDPLASTIC_INGOT, 1_024, "hardplastic"),
            tag(ModItemTags.ANY_RESISTANTALLOY_INGOT, 1_024, "tcalloy"),
            item(ModItems.POWDER_CHLOROPHYTE.get(), 1_024, "chlorophyte"),
            item(ModAmmoItems.AMMO_BMG50_FMJ.get(), 256, "bmg"),
            item(ModAmmoItems.AMMO_ARTY_STANDARD.get(), 128, "arty"),
            item(ModItems.CIRCUIT_CONTROLLER.get(), 1_024, "controller")
    );

    private static Milestone tag(TagKey<Item> tag, int amount, String pool) {
        return new Milestone(null, tag, amount, "528." + pool);
    }

    private static Milestone item(Item item, int amount, String pool) {
        return new Milestone(item, null, amount, "528." + pool);
    }
}
