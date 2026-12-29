package com.hbm.network.server;

import com.hbm.items.tool.ItemToolAbility;
import com.hbm.network.PacketBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.function.Supplier;

public final class ToolPresetPacket extends PacketBase implements PacketBase.DecodablePacket {
    private int slot;
    private ResourceLocation item;
    private CompoundTag data;
    public ToolPresetPacket() {}
    public ToolPresetPacket(int slot, ResourceLocation item, CompoundTag data) {
        this.slot = slot; this.item = item; this.data = data;
    }
    @Override public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot); buf.writeResourceLocation(item); buf.writeNbt(data);
    }
    @Override public PacketBase decode(FriendlyByteBuf buf) {
        slot = buf.readVarInt(); item = buf.readResourceLocation(); data = buf.readNbt(); return this;
    }
    @Override public void process(Supplier<NetworkEvent.Context> context) {
        var ctx = context.get();
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player == null || data == null || slot < 0 || slot > 8 || player.getInventory().selected != slot) return;
            var stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof ItemToolAbility tool) || !item.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) return;
            if (tool.applyPresetConfiguration(stack, data)) {
                player.getInventory().setChanged();
                player.containerMenu.broadcastChanges();
            }
        });
        ctx.setPacketHandled(true);
    }
}
