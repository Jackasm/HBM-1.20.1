package com.hbm_addons.test;

import com.hbm.items.ModItems;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.trade.CustomTradesHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public final class WorldCurrencyTestRunner extends TestRunner {
    public WorldCurrencyTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override
    public boolean tick(MinecraftServer server) {
        tickCount++;
        boolean wasEnabled = AddonConfig.enableCapTrading;
        try {
            AddonConfig.enableCapTrading = true;
            var clay = new MerchantOffer(new ItemStack(Items.CLAY_BALL, 40), new ItemStack(Items.EMERALD), 16, 2, 0.05F);
            var sale = new MerchantOffer(new ItemStack(Items.EMERALD, 5), new ItemStack(Items.BREAD, 3), 12, 4, 0.05F);
            var book = new ItemStack(Items.ENCHANTED_BOOK);
            book.getOrCreateTag().putString("test_marker", "keep");
            var twoInputs = new MerchantOffer(new ItemStack(Items.EMERALD, 3), new ItemStack(Items.BOOK), book, 8, 6, 0.2F);
            clay.increaseUses();
            clay.setSpecialPriceDiff(-2);
            MerchantOffers offers = new MerchantOffers();
            offers.add(clay);
            offers.add(sale);
            offers.add(twoInputs);
            CustomTradesHandler.addCapOffers(offers);
            check("originals_retained", offers.size() == 6 && offers.get(0) == clay && offers.get(1) == sale && offers.get(2) == twoInputs);
            var clayCap = CustomTradesHandler.createCapOffer(clay);
            var saleCap = CustomTradesHandler.createCapOffer(sale);
            var bookCap = CustomTradesHandler.createCapOffer(twoInputs);
            check("clay_conversion", clayCap != null && ItemStack.matches(clayCap.getBaseCostA(), clay.getBaseCostA()) && isCaps(clayCap.getResult(), 20));
            check("sale_conversion", saleCap != null && isCaps(saleCap.getBaseCostA(), 64) && isCaps(saleCap.getCostB(), 36) && ItemStack.matches(saleCap.getResult(), sale.getResult()));
            check("second_input_and_nbt", bookCap != null && isCaps(bookCap.getBaseCostA(), 60)
                    && ItemStack.matches(bookCap.getCostB(), twoInputs.getCostB()) && ItemStack.matches(bookCap.getResult(), book));
            check("limits_and_discounts", clayCap != null && clayCap.getMaxUses() == clay.getMaxUses()
                    && clayCap.getUses() == clay.getUses() && clayCap.getXp() == clay.getXp()
                    && clayCap.getSpecialPriceDiff() == clay.getSpecialPriceDiff()
                    && clayCap.shouldRewardExp() == clay.shouldRewardExp());
            check("no_recursive_conversion", clayCap != null && CustomTradesHandler.createCapOffer(clayCap) == null);
            check("no_currency_free_barter", CustomTradesHandler.createCapOffer(new MerchantOffer(
                    new ItemStack(Items.DIRT), new ItemStack(Items.STONE), 1, 1, 0F)) == null);
            CustomTradesHandler.addCapOffers(offers);
            check("repeat_idempotent", offers.size() == 6);
            MerchantOffers restored = new MerchantOffers(offers.createTag());
            CustomTradesHandler.addCapOffers(restored);
            check("reload_idempotent", restored.size() == 6);
            check("reload_result_nbt", restored.stream().anyMatch(o -> isCaps(o.getBaseCostA(), 60)
                    && ItemStack.matches(o.getResult(), book)));

            MerchantOffers oldOffers = new MerchantOffers();
            oldOffers.add(new MerchantOffer(new ItemStack(Items.CLAY_BALL, 10), new ItemStack(Items.EMERALD), 16, 2, 0.05F));
            oldOffers.add(new MerchantOffer(new ItemStack(Items.STONE, 20), new ItemStack(Items.EMERALD), 12, 4, 0.05F));
            oldOffers.add(new MerchantOffer(new ItemStack(ModItems.BOTTLE_CAP.get(), 10), new ItemStack(Items.EMERALD), 16, 2, 0.05F));
            oldOffers.add(new MerchantOffer(new ItemStack(ModItems.BOTTLE_CAP.get(), 20), new ItemStack(Items.EMERALD), 12, 4, 0.05F));
            oldOffers.add(new MerchantOffer(new ItemStack(ModItems.BOTTLE_CAP.get(), 20), new ItemStack(Items.EMERALD), 16, 2, 0.05F));
            CustomTradesHandler.addCapOffers(oldOffers);
            check("legacy_prices_replaced", oldOffers.size() == 4 && oldOffers.stream()
                    .noneMatch(o -> o.getBaseCostA().is(ModItems.BOTTLE_CAP.get()) && o.getResult().is(Items.EMERALD)));
            check("clay_for_caps", oldOffers.stream().anyMatch(o -> o.getBaseCostA().is(Items.CLAY_BALL)
                    && o.getBaseCostA().getCount() == 10 && isCaps(o.getResult(), 20)));
            check("stone_for_caps", oldOffers.stream().anyMatch(o -> o.getBaseCostA().is(Items.STONE)
                    && o.getBaseCostA().getCount() == 20 && isCaps(o.getResult(), 20)));
            check("unrepresentable_price_not_discounted", CustomTradesHandler.createCapOffer(new MerchantOffer(
                    new ItemStack(Items.EMERALD, 7), new ItemStack(Items.DIAMOND), 1, 1, 0F)) == null);
            check("unrepresentable_two_inputs_retained", CustomTradesHandler.createCapOffer(new MerchantOffer(
                    new ItemStack(Items.EMERALD, 4), new ItemStack(Items.BOOK), book, 1, 1, 0F)) == null);

            int professions = 0;
            for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
                if (profession == VillagerProfession.NONE || profession == VillagerProfession.NITWIT) continue;
                professions++;
                String key = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).toString();
                for (int tier = 1; tier <= 5; tier++) {
                    var villager = EntityType.VILLAGER.create(level);
                    if (villager == null) { check("villager_created_" + key + "_" + tier, false); continue; }
                    villager.setVillagerData(villager.getVillagerData().setProfession(profession).setLevel(tier));
                    var live = villager.getOffers();
                    int size = live.size();
                    check("villager_" + key + "_" + tier, hasAlternatives(live) && villager.getOffers().size() == size);
                    villager.discard();
                }
            }
            var wanderer = EntityType.WANDERING_TRADER.create(level);
            check("wandering_trader", wanderer != null && hasAlternatives(wanderer.getOffers()));
            var savedOffers = new MerchantOffers(oldOffers.createTag());
            var unrelated = new MerchantOffer(new ItemStack(ModItems.BOTTLE_CAP.get(), 7),
                    new ItemStack(Items.STICK, 2), 5, 1, 0F);
            savedOffers.add(unrelated);
            CustomTradesHandler.removeCapOffers(savedOffers);
            check("disable_saved_keeps_originals_and_unrelated", savedOffers.size() == 3 && savedOffers.contains(unrelated)
                    && savedOffers.stream().filter(o -> o.getResult().is(Items.EMERALD)).count() == 2);

            AddonConfig.enableCapTrading = false;
            if (wanderer != null) {
                check("disable_existing_wandering_trader", wanderer.getOffers().stream().noneMatch(WorldCurrencyTestRunner::usesCaps));
                wanderer.discard();
            }
            var farmer = EntityType.VILLAGER.create(level);
            check("disable_fresh_villager", farmer != null);
            if (farmer != null) {
                farmer.setVillagerData(farmer.getVillagerData().setProfession(VillagerProfession.FARMER).setLevel(1));
                var vanilla = farmer.getOffers();
                int vanillaCount = vanilla.size();
                check("disable_keeps_vanilla", vanillaCount > 0 && vanilla.stream().noneMatch(WorldCurrencyTestRunner::usesCaps));
                AddonConfig.enableCapTrading = true;
                var enabled = farmer.getOffers();
                check("reenable_adds_cap_offers", enabled.size() > vanillaCount && hasAlternatives(enabled));
                farmer.discard();
            }
            metric("professions", professions);
        } catch (Exception ex) {
            info("exception", ex.toString());
            check("exception", false);
        } finally {
            AddonConfig.enableCapTrading = wasEnabled;
        }
        finish(checks.stream().allMatch(c -> c.pass));
        return true;
    }

    private static boolean usesCaps(MerchantOffer offer) {
        var cap = ModItems.BOTTLE_CAP.get();
        return offer.getBaseCostA().is(cap) || offer.getCostB().is(cap) || offer.getResult().is(cap);
    }

    private static boolean isCaps(ItemStack stack, int count) {
        return stack.is(ModItems.BOTTLE_CAP.get()) && stack.getCount() == count;
    }

    private static boolean hasAlternatives(MerchantOffers offers) {
        for (MerchantOffer source : offers) {
            MerchantOffer expected = CustomTradesHandler.createCapOffer(source);
            if (expected == null) continue;
            if (offers.stream().noneMatch(o -> ItemStack.matches(o.getBaseCostA(), expected.getBaseCostA())
                    && ItemStack.matches(o.getCostB(), expected.getCostB())
                    && ItemStack.matches(o.getResult(), expected.getResult()))) return false;
        }
        return true;
    }
}
