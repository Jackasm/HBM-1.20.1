package com.hbm.items;

import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;

/** Данные каталога, доступные серверу и клиенту независимо от GUI. */
public final class BobmazonOffer {
    private BobmazonOffer() {}

    public static class Offer {

        public ItemStack offer;
        public Requirement requirement;
        public int cost;
        public int rating;
        public String comment;
        public String author;

        public Offer(ItemStack offer, Requirement requirement, int cost, int rating, String comment, String author) {
            this.offer = offer;
            this.requirement = requirement;
            this.cost = cost;
            this.rating = rating * 4 - 1;
            this.comment = comment;
            this.author = author;
        }

        public Offer(ItemStack offer, Requirement requirement, int cost) {
            this(offer, requirement, cost, 0);
        }

        public Offer(ItemStack offer, Requirement requirement, int cost, int rating) {
            this(offer, requirement, cost, rating, "No Ratings", "");
        }

    }

    public enum Requirement {
        NONE(null, Items.CHEST),
        STEEL("hbm:blast_furnace", ModItems.MACHINE_BLAST_FURNACE.get()),
        ASSEMBLY("hbm:assembly", ModItems.MACHINE_ASSEMBLY_MACHINE.get()),
        CHEMICS("hbm:chemplant", ModItems.MACHINE_CHEMICAL_PLANT.get()),
        OIL("hbm:desh", ModItems.INGOT_DESH.get()),
        NUCLEAR("hbm:technetium", ModItems.INGOT_TCALLOY.get()),
        HIDDEN("hbm:bob_hidden", ModItems.BOXCAR_ITEM.get());

        public final String advancementId;
        public final ItemStack icon;

        Requirement(String advancementId, Item icon) {
            this.advancementId = advancementId;
            this.icon = new ItemStack(icon);
        }

        public boolean fulfills(ServerPlayer player) {
            if (this == NONE) return true;
            if (advancementId == null) return true;

            Advancement advancement = player.server.getAdvancements().getAdvancement(
                    ResourceLocation.tryParse(advancementId));

            if (advancement == null) return false;

            return player.getAdvancements().getOrStartProgress(advancement).isDone();
        }
    }
}
