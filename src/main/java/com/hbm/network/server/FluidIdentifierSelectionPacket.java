package com.hbm.network.server;

import com.hbm.inventory.container.ContainerFluidIdentifier;
import com.hbm.network.PacketBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class FluidIdentifierSelectionPacket extends PacketBase {
    private final int menuId;
    private final int fluidId;

    public FluidIdentifierSelectionPacket(int menuId, int fluidId) {
        this.menuId = menuId;
        this.fluidId = fluidId;
    }

    public FluidIdentifierSelectionPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readVarInt());
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(menuId);
        buffer.writeVarInt(fluidId);
    }

    @Override
    public void process(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null && player.containerMenu instanceof ContainerFluidIdentifier menu && menu.containerId == menuId
                && menu.selectFluid(player, fluidId)) {
            player.closeContainer();
            player.inventoryMenu.broadcastChanges();
        }
    }
}
