package com.hbm.entity.item;

import com.hbm.items.WorkbenchItems;
import com.hbm.tileentity.network.TileEntityDroneStation;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.*;

public class EntityRequestDrone extends EntityDeliveryDrone {
    private BlockPos dock, provider, requester;
    private int slot, step, pickup, delivery;
    private ItemStack offer = ItemStack.EMPTY;
    private final List<BlockPos> route = new ArrayList<>();

    public EntityRequestDrone(EntityType<? extends EntityRequestDrone> type, Level level) {
        super(type, level);
    }

    public void plan(
            BlockPos home,
            BlockPos from,
            BlockPos to,
            int index,
            ItemStack sample,
            List<BlockPos> outbound,
            List<BlockPos> freight,
            List<BlockPos> back) {
        dock = home;
        provider = from;
        requester = to;
        slot = index;
        offer = sample.copyWithCount(1);
        route.addAll(outbound);
        pickup = route.size();
        route.addAll(freight);
        delivery = route.size();
        route.addAll(back);
        dispatch(route.get(0));
    }

    public boolean serves(BlockPos receiver, int index) {
        return receiver.equals(requester) && slot == index && step < delivery;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !idle() || isRemoved() || route.isEmpty()) return;
        step++;
        if (step == pickup
                && level().getBlockEntity(provider) instanceof TileEntityDroneStation source
                && source.provider()) {
            for (int i = 0; i < 9; i++)
                if (ItemStack.isSameItemSameTags(offer, source.inventory.getItem(i))) {
                    cargo.setStackInSlot(0, source.inventory.removeItemNoUpdate(i));
                    source.setChanged();
                    break;
                }
        }
        var stack = cargo.getStackInSlot(0);
        if (step == delivery
                && level().getBlockEntity(requester) instanceof TileEntityDroneStation receiver
                && receiver.wants(slot, stack)) {
            receiver.inventory.setItem(slot + 9, stack);
            cargo.setStackInSlot(0, ItemStack.EMPTY);
        }
        if (step < route.size()) {
            dispatch(route.get(step));
            return;
        }
        var drone = new ItemStack(WorkbenchItems.DRONE_REQUEST.get());
        if (level().getBlockEntity(dock) instanceof TileEntityDroneStation home && home.dock()) {
            drone = home.inventory.addItem(drone);
            stack = home.inventory.addItem(stack);
        }
        if (!drone.isEmpty()) spawnAtLocation(drone);
        if (!stack.isEmpty()) spawnAtLocation(stack);
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (route.isEmpty()) return;
        tag.putLong("Dock", dock.asLong());
        tag.putLong("Provider", provider.asLong());
        tag.putLong("Requester", requester.asLong());
        tag.putInt("Slot", slot);
        tag.putInt("Step", step);
        tag.putInt("Pickup", pickup);
        tag.putInt("Delivery", delivery);
        tag.put("Offer", offer.save(new CompoundTag()));
        tag.putLongArray("Route", route.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        dock = BlockPos.of(tag.getLong("Dock"));
        provider = BlockPos.of(tag.getLong("Provider"));
        requester = BlockPos.of(tag.getLong("Requester"));
        slot = tag.getInt("Slot");
        step = tag.getInt("Step");
        pickup = tag.getInt("Pickup");
        delivery = tag.getInt("Delivery");
        offer = ItemStack.of(tag.getCompound("Offer"));
        route.clear();
        for (long pos : tag.getLongArray("Route")) route.add(BlockPos.of(pos));
    }
}
