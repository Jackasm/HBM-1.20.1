package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerAnvil;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ModDamageSource;
import com.mojang.authlib.GameProfile;
import com.hbm.tileentity.network.TileEntityFoundryBasin;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public final class AnvilSpecialOperationsTestRunner extends TestRunner {

    public AnvilSpecialOperationsTestRunner(ServerLevel level, String scenario) {
        super(level, scenario);
    }

    @Override
    public boolean tick(MinecraftServer server) {
        var player = FakePlayerFactory.getMinecraft(level);
        var inventory = player.getInventory();
        try {
            var menu = new ContainerAnvil(1, inventory, 1);
            menu.getSlot(0).set(new ItemStack(ModItems.PLATE_CAST_STEEL.get()));
            menu.getSlot(1).set(new ItemStack(ModItems.MOLD_BASE.get()));
            check("single_mold_still_available", menu.getSlot(2).getItem().is(ModItems.MOLD_PLATE_CAST.get()));
            menu.getSlot(0).set(new ItemStack(ModItems.PLATE_CAST_STEEL.get(), 4));
            check("triple_mold_requires_exact_count", !menu.getSlot(2).getItem().is(ModItems.MOLD_PLATES_CAST.get()));
            menu.getSlot(0).set(new ItemStack(ModItems.PLATE_CAST_STEEL.get(), 3));
            ItemStack mold = menu.quickMoveStack(player, 2);
            check("triple_mold_crafted", mold.is(ModItems.MOLD_PLATES_CAST.get()));
            check("patterns_retained_and_blank_consumed",
                    menu.getSlot(0).getItem().getCount() == 3 && menu.getSlot(1).getItem().isEmpty());

            var basinBlock = ModBlocks.FOUNDRY_BASIN.get();
            var pos = level.getSharedSpawnPos().atY(level.getMaxBuildHeight() - 12);
            var state = basinBlock.defaultBlockState();
            level.setBlockAndUpdate(pos, state);
            if (level.getBlockEntity(pos) instanceof TileEntityFoundryBasin basin) {
                basin.inventory.setStackInSlot(0, mold);
                int capacity = basin.getCapacity();
                check("basin_uses_three_cast_plates_of_metal", capacity == MaterialShapes.CASTPLATE.q(3));
                var steel = new Mats.MaterialStack(Mats.MAT_STEEL, capacity);
                check("basin_accepts_pour_from_above",
                        basin.canAcceptPartialPour(level, pos, 0.5, 1, 0.5, Direction.UP, steel)
                                && basin.pour(level, pos, 0.5, 1, 0.5, Direction.UP, steel) == null);
                for (int tick = 0; tick < 200; tick++) {
                    TileEntityFoundryBasin.serverTick(level, pos, state, basin);
                }
                check("basin_casts_three_steel_plates", ItemStack.matches(basin.inventory.getStackInSlot(1),
                        new ItemStack(ModItems.PLATE_CAST_STEEL.get(), 3)) && basin.amount == 0);
            } else {
                check("basin_placed", false);
            }
            level.removeBlock(pos, false);

            menu.getSlot(0).set(new ItemStack(Items.STICK));
            menu.getSlot(1).set(new ItemStack(ModItems.PLAN_C.get()));
            check("inedible_input_rejected", menu.getSlot(2).getItem().isEmpty());
            menu.getSlot(0).set(new ItemStack(ModItems.PLAN_C.get()));
            menu.getSlot(1).set(new ItemStack(Items.CARROT));
            check("reversed_inputs_rejected", menu.getSlot(2).getItem().isEmpty());

            ItemStack food = new ItemStack(Items.CARROT, 2).setHoverName(Component.literal("Test carrot"));
            food.getOrCreateTag().putInt("hbm_test", 7);
            menu.getSlot(0).set(food);
            menu.getSlot(1).set(new ItemStack(ModItems.PLAN_C.get()));
            ItemStack result = menu.quickMoveStack(player, 2);
            check("food_and_metadata_preserved", result.is(Items.CARROT) && result.getCount() == 1
                    && result.getHoverName().getString().equals("Test carrot")
                    && result.getOrCreateTag().getInt("hbm_test") == 7);
            check("cyanide_marked_and_inputs_consumed", result.getOrCreateTag().getBoolean("ntmCyanide")
                    && menu.getSlot(0).getItem().getCount() == 1 && menu.getSlot(1).getItem().isEmpty()
                    && !food.getOrCreateTag().getBoolean("ntmCyanide"));

            var damageCalls = new AtomicInteger();
            var foodTester = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "AnvilFoodTest")) {
                @Override
                public boolean hurt(DamageSource source, float amount) {
                    if (amount == 1000 && (source.is(ModDamageSource.EUTHANIZED_SELF)
                            || source.is(ModDamageSource.EUTHANIZED_SELF2))) {
                        damageCalls.incrementAndGet();
                    }
                    return true;
                }
            };
            MinecraftForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Finish(foodTester, result, 0, ItemStack.EMPTY));
            check("cyanide_food_requests_original_damage", damageCalls.get() == 10);

            menu.getSlot(1).set(new ItemStack(ModItems.PILL_RED.get()));
            ItemStack redFood = menu.quickMoveStack(player, 2);
            check("red_pill_marks_food", redFood.is(Items.CARROT) && redFood.getOrCreateTag().getBoolean("ntmRedPill")
                    && !redFood.getOrCreateTag().getBoolean("ntmCyanide"));
            try {
                MinecraftForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Finish(player, redFood, 0, ItemStack.EMPTY));
                var effect = player.getEffect(HbmPotion.DEATH.get());
                check("red_pill_food_applies_original_effect", effect != null && effect.getDuration() == 72_000);
            } finally {
                player.removeEffect(HbmPotion.DEATH.get());
            }
        } finally {
            inventory.clearContent();
        }
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
