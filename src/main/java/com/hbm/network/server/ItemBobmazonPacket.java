package com.hbm.network.server;

import com.hbm.entity.missile.EntityBobmazon;

import com.hbm.items.BobmazonOffer.Offer;
import com.hbm.items.BobmazonOfferFactory;
import com.hbm.items.ModItems;
import com.hbm.network.PacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ItemBobmazonPacket extends PacketBase implements PacketBase.DecodablePacket {

    private int offerIndex;

    public ItemBobmazonPacket() {}

    public ItemBobmazonPacket(Player player, Offer offer) {
        var offers = BobmazonOfferFactory.getOffers(BobmazonOfferFactory.heldCatalog(player));
        this.offerIndex = offers == null ? -1 : offers.indexOf(offer);
    }

    @Override
    public PacketBase decode(FriendlyByteBuf buf) {
        return new ItemBobmazonPacket(buf.readInt());
    }

    private ItemBobmazonPacket(int offerIndex) {
        this.offerIndex = offerIndex;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(offerIndex);
    }

    @Override
    public void process(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) return;

        Level level = player.level();

        if (!(player.containerMenu instanceof com.hbm.inventory.container.ContainerCatalog menu) || !menu.stillValid(player)) return;
        var offers = BobmazonOfferFactory.getOffers(menu.getCatalog());
        if (offers == null || offerIndex < 0 || offerIndex >= offers.size()) return;
        Offer offer = offers.get(offerIndex);

        ItemStack stack = offer.offer;
        if (offer.requirement.fulfills(player) || player.isCreative()) {
            if (countCaps(player) >= offer.cost || player.isCreative()) {
                RandomSource rand = level.random;
                EntityBobmazon bob = new EntityBobmazon(level);
                double x = player.getX() + rand.nextGaussian() * 10;
                double z = player.getZ() + rand.nextGaussian() * 10;
                // Не отправляем оплаченный заказ в незагруженный чанк.
                if (!level.hasChunkAt(net.minecraft.core.BlockPos.containing(x, player.getY(), z))) {
                    x = player.getX();
                    z = player.getZ();
                }
                bob.setPos(x, Math.max(player.getY() + 16, level.getMaxBuildHeight() - 1), z);
                bob.payload = stack.copy();

                if (level.addFreshEntity(bob)) {
                    if (!player.isCreative()) payCaps(player, offer.cost);
                    player.containerMenu.broadcastChanges();
                }
            } else {
                player.displayClientMessage(Component.translatable("hbm.text.bobmazon_not_enough_caps"), false);
            }
        } else {
            player.displayClientMessage(Component.translatable("hbm.text.bobmazon_achievement_requirement_not_met"), false);
        }
    }

    private int countCaps(Player player) {
        int count = 0;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);

            if (!stack.isEmpty()) {
                Item item = stack.getItem();

                if (item == ModItems.BOTTLE_CAP.get() || item == ModItems.CAP_FRITZ.get() ||
                        item == ModItems.CAP_KORL.get() ||
                        item == ModItems.CAP_NUKA.get() ||
                        item == ModItems.CAP_QUANTUM.get() ||
                        item == ModItems.CAP_RAD.get() ||
                        item == ModItems.CAP_SPARKLE.get()) {
                    count += stack.getCount();
                }
            }
        }

        return count;
    }

    private void payCaps(Player player, int price) {
        if (price == 0) return;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);

            if (!stack.isEmpty()) {
                Item item = stack.getItem();

                if (item == ModItems.BOTTLE_CAP.get() || item == ModItems.CAP_FRITZ.get() ||
                        item == ModItems.CAP_KORL.get() ||
                        item == ModItems.CAP_NUKA.get() ||
                        item == ModItems.CAP_QUANTUM.get() ||
                        item == ModItems.CAP_RAD.get() ||
                        item == ModItems.CAP_SPARKLE.get()) {

                    int size = stack.getCount();
                    for (int j = 0; j < size; j++) {
                        stack.shrink(1);
                        price--;

                        if (price == 0) return;
                    }
                }
            }
        }
    }
}