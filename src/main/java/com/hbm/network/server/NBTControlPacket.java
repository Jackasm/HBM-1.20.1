package com.hbm.network.server;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerCraneGrabber;
import com.hbm.inventory.container.ContainerCraneBoxer;
import com.hbm.tileentity.network.TileEntityCraneBoxer;
import com.hbm.inventory.container.ContainerCraneRouter;
import com.hbm.tileentity.network.TileEntityCraneGrabber;
import com.hbm.tileentity.network.TileEntityCraneRouter;
import net.minecraft.world.item.ItemStack;
import com.hbm.network.PacketBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class NBTControlPacket extends PacketBase implements PacketBase.DecodablePacket {

    private CompoundTag nbt;
    private BlockPos pos;

    public NBTControlPacket() {
        // Для десериализации
    }

    public NBTControlPacket(CompoundTag nbt, BlockPos pos) {
        this.nbt = nbt;
        this.pos = pos;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeNbt(nbt);
    }

    @Override
    public void process(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || player.level() == null) return;

            if (!player.level().hasChunkAt(pos)) return;
            BlockEntity te = player.level().getBlockEntity(pos);
            if (te instanceof com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess access) {
                if (player.containerMenu instanceof com.hbm.inventory.container.ContainerPneumoStorageAccess menu
                        && menu.getAccess() == access && menu.stillValid(player)) menu.receiveControl(nbt);
                return;
            }

            if (te instanceof IControlReceiver receiver && receiver.hasPermission(player)) {
                // Crane ghost slots are edited only while their actual menu is open.
                // Never trust a client-supplied ItemStack: use the server cursor stack.
                if (te instanceof TileEntityCraneGrabber grabber) {
                    if (!(player.containerMenu instanceof ContainerCraneGrabber menu)
                            || menu.getGrabber() != grabber) return;
                    if (!validateCraneFilterEdit(player, nbt)) return;
                } else if (te instanceof TileEntityCraneBoxer boxer) {
                    // The boxer mode button is valid only for the currently open boxer.
                    if (!(player.containerMenu instanceof ContainerCraneBoxer menu)
                            || menu.getBoxer() != boxer) return;
                    if (nbt.size() != 1 || !nbt.contains("toggle", net.minecraft.nbt.Tag.TAG_BYTE)
                            || !nbt.getBoolean("toggle")) return;
                } else if (te instanceof TileEntityCraneRouter router) {
                    if (!(player.containerMenu instanceof ContainerCraneRouter menu)
                            || menu.getRouter() != router) return;
                    if (!validateCraneFilterEdit(player, nbt)) return;
                }
                if (te instanceof com.hbm.tileentity.machine.TileEntityMachineRadarNT radar) {
                    radar.receiveControl(player, nbt);
                } else receiver.receiveControl(nbt);
            }
        });
        ctx.setPacketHandled(true);
    }

    private static boolean validateCraneFilterEdit(ServerPlayer player, CompoundTag data) {
        if (!data.contains("filterSlot")) return true;
        if (!data.contains("filterItem", net.minecraft.nbt.Tag.TAG_COMPOUND)) return false;
        ItemStack carried = player.containerMenu.getCarried();
        if (carried.isEmpty()) return false;
        ItemStack requested = ItemStack.of(data.getCompound("filterItem"));
        return !requested.isEmpty() && ItemStack.isSameItemSameTags(carried, requested);
    }

    @Override
    public PacketBase decode(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.nbt = buf.readNbt();
        if (this.nbt == null) {
            this.nbt = new CompoundTag();
        }
        return this;
    }
}