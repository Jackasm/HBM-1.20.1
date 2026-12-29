package com.hbm.tileentity.network;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.ModEntities;
import com.hbm.entity.item.EntityRequestDrone;
import com.hbm.items.WorkbenchItems;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.ModTileEntity;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.*;
import net.minecraftforge.items.wrapper.*;

import java.util.*;

public class TileEntityDroneStation extends TileEntityDroneWaypoint implements MenuProvider {
    public final SimpleContainer inventory;
    private final ModulePatternMatcher matcher = new ModulePatternMatcher(9);
    private LazyOptional<IItemHandler> automation = LazyOptional.of(this::wrapper);

    public TileEntityDroneStation(BlockPos pos, BlockState state) {
        super(ModTileEntity.DRONE_STATION.get(), pos, state);
        inventory =
                new SimpleContainer(requester() ? 18 : 9) {
                    @Override
                    public boolean stillValid(Player player) {
                        return !isRemoved()
                                && player.distanceToSqr(worldPosition.getCenter()) <= 64;
                    }

                    @Override
                    public void setItem(int slot, ItemStack stack) {
                        if (requester()
                                && slot < 9
                                && !ItemStack.isSameItemSameTags(stack, getItem(slot)))
                            matcher.initPatternStandard(level, stack, slot);
                        super.setItem(slot, stack);
                    }
                };
        inventory.addListener(c -> setChanged());
    }

    public boolean requester() {
        return getBlockState().is(ModBlocks.DRONE_CRATE_REQUESTER.get());
    }

    public boolean provider() {
        return getBlockState().is(ModBlocks.DRONE_CRATE_PROVIDER.get());
    }

    public boolean dock() {
        return getBlockState().is(ModBlocks.DRONE_DOCK.get());
    }

    private boolean relay() {
        return getBlockState().is(ModBlocks.DRONE_WAYPOINT_REQUEST.get());
    }

    @Override
    public BlockPos point() {
        return relay() ? super.point() : worldPosition.above();
    }

    private IItemHandler wrapper() {
        int first = requester() ? 9 : 0;
        return new RangedWrapper(new InvWrapper(inventory), first, first + 9) {
            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return requester() ? stack : super.insertItem(slot, stack, simulate);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return !requester() && super.isItemValid(slot, stack);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return provider() ? ItemStack.EMPTY : super.extractItem(slot, amount, simulate);
            }
        };
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> type, Direction side) {
        return type == ForgeCapabilities.ITEM_HANDLER && !relay()
                ? automation.cast()
                : super.getCapability(type, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        automation.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        automation = LazyOptional.of(this::wrapper);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public ChestMenu createMenu(int id, Inventory inv, Player player) {
        return new ChestMenu(
                requester() ? MenuType.GENERIC_9x2 : MenuType.GENERIC_9x1,
                id,
                inv,
                inventory,
                requester() ? 2 : 1);
    }

    public void cycle(Player player) {
        int slot = player.getInventory().selected;
        if (inventory.getItem(slot).isEmpty()) return;
        matcher.nextMode(level, inventory.getItem(slot), slot);
        setChanged();
        player.displayClientMessage(
                Component.literal((slot + 1) + " → " + matcher.modes[slot]), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        var stacks = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < stacks.size(); i++) stacks.set(i, inventory.getItem(i));
        ContainerHelper.saveAllItems(tag, stacks);
        matcher.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (!tag.contains("Items")) return;
        var stacks = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, stacks);
        for (int i = 0; i < stacks.size(); i++) inventory.setItem(i, stacks.get(i));
        matcher.readFromNBT(tag);
    }

    @Override
    public void tick() {
        if (level.isClientSide) {
            if (relay()) super.tick();
            return;
        }
        if (dock()
                && level.getGameTime() % 20 == 0
                && inventory.hasAnyOf(Set.of(WorkbenchItems.DRONE_REQUEST.get()))) launch();
    }

    public boolean wants(int slot, ItemStack stack) {
        return requester()
                && slot >= 0
                && slot < 9
                && inventory.getItem(slot + 9).isEmpty()
                && matcher.isValidForFilter(inventory.getItem(slot), slot, stack);
    }

    private List<TileEntityDroneStation> nearby() {
        var nodes = new ArrayList<TileEntityDroneStation>();
        var center = new net.minecraft.world.level.ChunkPos(worldPosition);
        var chunks = ((ServerLevel) level).getChunkSource();
        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++) {
                var chunk = chunks.getChunkNow(center.x + x, center.z + z);
                if (chunk != null)
                    for (var tile : chunk.getBlockEntities().values())
                        if (tile instanceof TileEntityDroneStation node && !node.isRemoved())
                            nodes.add(node);
            }
        return nodes;
    }

    private boolean visible(TileEntityDroneStation other) {
        if (!relay() && !other.relay()) return false;
        var a = point().getCenter();
        var b = other.point().getCenter();
        return a.distanceToSqr(b) <= 24 * 24
                && level.clip(
                                        new ClipContext(
                                                a,
                                                b,
                                                ClipContext.Block.COLLIDER,
                                                ClipContext.Fluid.NONE,
                                                null))
                                .getType()
                        == HitResult.Type.MISS;
    }

    // Only waypoints may be intermediate stops. Each leg has its own hop limit.
    private List<BlockPos> path(TileEntityDroneStation end, List<TileEntityDroneStation> nodes) {
        var queue = new ArrayDeque<TileEntityDroneStation>();
        var paths = new HashMap<TileEntityDroneStation, List<BlockPos>>();
        queue.add(this);
        paths.put(this, List.of());
        while (!queue.isEmpty()) {
            var current = queue.remove();
            if (paths.get(current).size() >= 10) continue;
            for (var node : nodes) {
                if (paths.containsKey(node)
                        || (!node.relay() && node != end)
                        || !current.visible(node)) continue;
                var route = new ArrayList<>(paths.get(current));
                route.add(node.point());
                if (node == end) return route;
                paths.put(node, route);
                queue.add(node);
            }
        }
        return null;
    }

    public void launch() {
        if (!dock() || !(level instanceof ServerLevel server)) return;
        int slot = 0;
        while (slot < 9 && !inventory.getItem(slot).is(WorkbenchItems.DRONE_REQUEST.get())) slot++;
        if (slot == 9) return;
        var nodes = nearby();
        for (var receiver : nodes)
            if (receiver.requester()) {
                for (int i = 0; i < 9; i++) {
                    if (receiver.inventory.getItem(i).isEmpty()
                            || !receiver.inventory.getItem(i + 9).isEmpty()) continue;
                    var area = new AABB(worldPosition).inflate(90, server.getHeight(), 90);
                    int index = i;
                    if (!level.getEntitiesOfClass(
                                    EntityRequestDrone.class,
                                    area,
                                    d -> d.serves(receiver.worldPosition, index))
                            .isEmpty()) continue;
                    for (var supplier : nodes)
                        if (supplier.provider()) {
                            for (int k = 0; k < 9; k++) {
                                var offer = supplier.inventory.getItem(k);
                                if (!receiver.wants(i, offer)) continue;
                                var outbound = path(supplier, nodes);
                                var delivery = supplier.path(receiver, nodes);
                                var back = receiver.path(this, nodes);
                                if (outbound == null || delivery == null || back == null) break;
                                var drone = ModEntities.REQUEST_DRONE.get().create(server);
                                if (drone == null) return;
                                drone.setPos(Vec3.atBottomCenterOf(point()));
                                drone.plan(
                                        worldPosition,
                                        supplier.worldPosition,
                                        receiver.worldPosition,
                                        i,
                                        offer,
                                        outbound,
                                        delivery,
                                        back);
                                if (server.addFreshEntity(drone)) inventory.removeItem(slot, 1);
                                return;
                            }
                        }
                }
            }
    }
}
