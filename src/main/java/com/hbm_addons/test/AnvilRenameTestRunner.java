package com.hbm_addons.test;

import com.hbm.inventory.container.ContainerAnvil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayerFactory;

public final class AnvilRenameTestRunner extends TestRunner {
    public AnvilRenameTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override public boolean tick(MinecraftServer server) {
        var player = FakePlayerFactory.getMinecraft(level);
        var menu = new ContainerAnvil(1, player.getInventory(), 1);
        ItemStack input = new ItemStack(Items.IRON_SWORD);
        input.setDamageValue(12);
        input.getOrCreateTag().putInt("hbm_test", 42);
        menu.getSlot(0).set(input);
        menu.getSlot(1).set(new ItemStack(Items.NAME_TAG));
        check("unnamed_tag_rejected", menu.getSlot(2).getItem().isEmpty());

        ItemStack tag = new ItemStack(Items.NAME_TAG).setHoverName(Component.literal("Named Sword"));
        menu.getSlot(1).set(tag);
        ItemStack preview = menu.getSlot(2).getItem();
        check("copies_name", preview.getHoverName().getString().equals("Named Sword"));
        check("keeps_damage_and_nbt", preview.getDamageValue() == 12 && preview.getOrCreateTag().getInt("hbm_test") == 42);
        check("preview_leaves_input_unchanged", !input.hasCustomHoverName());

        ItemStack crafted = menu.quickMoveStack(player, 2);
        check("shift_click_renames_one", crafted.is(Items.IRON_SWORD) && crafted.getCount() == 1
                && crafted.getHoverName().getString().equals("Named Sword"));
        check("name_tag_is_reusable", ItemStack.matches(menu.getSlot(1).getItem(), tag));
        check("left_input_consumed", menu.getSlot(0).getItem().isEmpty() && menu.getSlot(2).getItem().isEmpty());
        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
