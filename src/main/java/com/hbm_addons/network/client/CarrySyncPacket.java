package com.hbm_addons.network.client;

import com.hbm.network.PacketBase;
import com.hbm_addons.carry.CarryClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import java.util.function.Supplier;

public final class CarrySyncPacket extends PacketBase {
    private final UUID player;
    private final ItemStack visual;

    public CarrySyncPacket(UUID player, ItemStack visual) {
        this.player = player;
        this.visual = visual;
    }

    public CarrySyncPacket(FriendlyByteBuf buf) {
        this(buf.readUUID(), buf.readItem());
    }

    @Override public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(player);
        buf.writeItem(visual);
    }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CarryClient.sync(player, visual));
        context.get().setPacketHandled(true);
    }
}
