package com.hbm_addons.test;

import com.hbm.inventory.container.ModContainers;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemAmmoBag.InventoryAmmoBag;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.tool.ItemCasingBag.InventoryCasingBag;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

public final class AmmoBagsTestRunner extends TestRunner {
    public AmmoBagsTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    @Override
    public boolean tick(MinecraftServer server) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ammo_bags_test"));
        player.connection = new ServerGamePacketListenerImpl(server, new Connection(PacketFlow.SERVERBOUND) {
            @Override public void send(Packet<?> packet, PacketSendListener listener) {}
        }, player);

        var ammo = ModAmmoItems.AMMO_M357_BP.get();
        var bag = new ItemStack(ModItems.AMMO_BAG.get());
        var infinite = new ItemStack(ModItems.AMMO_BAG_INFINITE.get());
        var casings = new ItemStack(ModItems.CASING_BAG.get());
        player.getInventory().selected = 2;
        player.setItemInHand(InteractionHand.MAIN_HAND, bag);
        player.setItemInHand(InteractionHand.OFF_HAND, casings);
        bag.getItem().use(level, player, InteractionHand.MAIN_HAND);
        var menu = player.containerMenu;
        check("ammo_menu_registered", menu.getType() == ModContainers.AMMO_BAG.get() && menu.slots.size() == 44);
        check("ammo_filter", menu.getSlot(0).mayPlace(new ItemStack(ammo))
                && !menu.getSlot(0).mayPlace(new ItemStack(Items.STONE))
                && !menu.getSlot(0).mayPlace(infinite));
        player.getInventory().setItem(9, new ItemStack(ammo, 3));
        menu.quickMoveStack(player, 8);
        check("ammo_shift_click_saves", new InventoryAmmoBag(bag).getItem(0).getCount() == 3);
        check("open_bag_locked", menu.quickMoveStack(player, 37).isEmpty()
                && !menu.getSlot(37).mayPickup(player));
        player.closeContainer();

        var config = BulletConfigRegistry.m357_bp;
        var casing = config.getCasing();
        check("casing_type_resolved", casing.is(ModItems.CASING_SMALL.get()));
        IMagazine.handleAmmoBag(player.getInventory(), config, 30);
        IMagazine.handleAmmoBag(player.getInventory(), config, 1);
        check("fraction_does_not_create_casing", new InventoryCasingBag(casings).isEmpty());
        IMagazine.handleAmmoBag(player.getInventory(), config, 1);
        check("first_casing_after_32_shots", new InventoryCasingBag(casings).getItem(0).getCount() == 1);
        IMagazine.handleAmmoBag(player.getInventory(), config, 32);
        check("second_casing_after_64_shots", new InventoryCasingBag(casings).getItem(0).getCount() == 2);
        casings.getItem().use(level, player, InteractionHand.OFF_HAND);
        menu = player.containerMenu;
        check("casing_offhand_menu_registered", menu.getType() == ModContainers.CASING_BAG.get() && menu.slots.size() == 51);
        check("casing_offhand_contents_loaded", menu.getSlot(0).getItem().is(casing.getItem()));
        menu.clicked(0, 40, ClickType.SWAP, player);
        check("open_offhand_bag_locked", player.getOffhandItem() == casings);
        player.getInventory().setItem(9, casing.copy());
        check("casing_bag_blocks_manual_merge", !menu.getSlot(0).mayPlace(casing)
                && menu.quickMoveStack(player, 15).isEmpty());
        menu.quickMoveStack(player, 0);
        check("casing_shift_click_removes_saved_stack", new InventoryCasingBag(casings).isEmpty());
        player.closeContainer();

        player.setItemInHand(InteractionHand.OFF_HAND, infinite);
        infinite.getItem().use(level, player, InteractionHand.OFF_HAND);
        check("infinite_opens_ammo_menu", player.containerMenu.getType() == ModContainers.AMMO_BAG.get()
                && !infinite.getItem().isBarVisible(infinite));
        player.closeContainer();

        var magazine = new MagazineFullReload(0, 8).addConfigs(config);
        var belt = new MagazineBelt().addConfigs(config);
        var weapon = new ItemStack(Items.STICK);
        var source = new SimpleContainer(bag);
        magazine.standardReload(weapon, source, 1);
        check("reload_persists_partial_stack", magazine.getAmount(weapon, source) == 1
                && new InventoryAmmoBag(bag).getItem(0).getCount() == 2);
        belt.useUpAmmo(weapon, source, 1);
        check("belt_persists_partial_stack", new InventoryAmmoBag(bag).getItem(0).getCount() == 1);
        new InventoryAmmoBag(infinite).setItem(0, new ItemStack(ammo));
        source.setItem(0, infinite);
        belt.useUpAmmo(weapon, source, 2);
        magazine.standardReload(weapon, source, 8);
        check("infinite_bag_does_not_consume_ammo", new InventoryAmmoBag(infinite).getItem(0).getCount() == 1
                && magazine.getAmount(weapon, source) == 8);

        var looseAmmo = new ItemStack(ammo, 2);
        var mixed = new SimpleContainer(bag, looseAmmo, infinite);
        magazine.setAmount(weapon, 0);
        magazine.standardReload(weapon, mixed, 8);
        check("infinite_bag_precedes_earlier_slots", magazine.getAmount(weapon, mixed) == 8
                && looseAmmo.getCount() == 2 && new InventoryAmmoBag(bag).getItem(0).getCount() == 1);

        var fmj = BulletConfigRegistry.m357_fmj;
        magazine.addConfigs(fmj);
        new InventoryAmmoBag(infinite).setItem(0, fmj.ammo.copy());
        magazine.setType(weapon, config);
        magazine.setAmount(weapon, 1);
        magazine.standardReload(weapon, mixed, 2);
        check("loaded_type_ignores_incompatible_infinite_ammo", magazine.getType(weapon, mixed) == config
                && magazine.getAmount(weapon, mixed) == 3 && mixed.getItem(1).isEmpty()
                && new InventoryAmmoBag(bag).getItem(0).getCount() == 1);
        magazine.standardReload(weapon, mixed, 1);
        check("ordinary_bag_used_after_loose_ammo", magazine.getAmount(weapon, mixed) == 4
                && new InventoryAmmoBag(bag).isEmpty());

        magazine.setAmount(weapon, 0);
        mixed.setItem(1, new ItemStack(ammo, 2));
        magazine.standardReload(weapon, mixed, 1);
        check("empty_magazine_selects_compatible_infinite_ammo", magazine.getType(weapon, mixed) == fmj
                && mixed.getItem(1).getCount() == 2);

        new InventoryAmmoBag(bag).setItem(0, new ItemStack(ammo, 2));
        new InventoryAmmoBag(infinite).setItem(0, new ItemStack(ammo));
        belt.useUpAmmo(weapon, mixed, 1);
        check("belt_prefers_infinite_ammo", mixed.getItem(1).getCount() == 2
                && new InventoryAmmoBag(bag).getItem(0).getCount() == 2);
        mixed.setItem(2, ItemStack.EMPTY);
        belt.useUpAmmo(weapon, mixed, 3);
        check("belt_consumes_loose_before_ordinary_bag", mixed.getItem(1).isEmpty()
                && new InventoryAmmoBag(bag).getItem(0).getCount() == 1);

        finish(checks.stream().allMatch(check -> check.pass));
        return true;
    }
}
