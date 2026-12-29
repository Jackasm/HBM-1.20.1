package com.hbm.network.client;

import com.hbm.api.pneumatic.StackCache;
import com.hbm.inventory.container.ContainerPneumoStorageAccess;
import com.hbm.network.PacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Порция снимка каталога открытого терминала; предметы не перемещаются этим пакетом. */
public class PneumaticCatalogPacket extends PacketBase {
    private final int menu;
    private final boolean first, last;
    private final List<StackCache.CacheSlot> entries;

    public PneumaticCatalogPacket(int menu, boolean first, boolean last, List<StackCache.CacheSlot> entries) {
        this.menu = menu;
        this.first = first;
        this.last = last;
        this.entries = List.copyOf(entries);
    }

    public PneumaticCatalogPacket(FriendlyByteBuf buf) {
        menu = buf.readVarInt();
        first = buf.readBoolean();
        last = buf.readBoolean();
        int count = buf.readVarInt();
        if (count < 0 || count > 16) throw new IllegalArgumentException("Invalid pneumatic catalog batch");
        var list = new ArrayList<StackCache.CacheSlot>(count);
        for (int i = 0; i < count; i++) {
            var tag = buf.readNbt();
            ItemStack stack = tag == null ? ItemStack.EMPTY : ItemStack.of(tag);
            list.add(new StackCache.CacheSlot(stack, buf.readLong()));
        }
        entries = List.copyOf(list);
    }

    @Override public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(menu);
        buf.writeBoolean(first);
        buf.writeBoolean(last);
        buf.writeVarInt(entries.size());
        for (var entry : entries) {
            buf.writeNbt(entry.displayStack().save(new net.minecraft.nbt.CompoundTag()));
            buf.writeLong(entry.amount());
        }
    }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> this::applyClient);
    }

    @OnlyIn(Dist.CLIENT) private void applyClient() {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof ContainerPneumoStorageAccess terminal
                && terminal.containerId == menu)
            terminal.acceptCatalog(first, last, entries);
    }
}
