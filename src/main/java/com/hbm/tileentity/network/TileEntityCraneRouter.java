package com.hbm.tileentity.network;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerCraneRouter;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.blocks.network.BlockConveyor;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Six independently configurable directions, five ghost patterns per side.
 * Mode 0=off, 1=whitelist, 2=blacklist, 3=fallback/wildcard.
 */
public class TileEntityCraneRouter extends net.minecraft.world.level.block.entity.BlockEntity implements MenuProvider, IControlReceiver {
    public static final int SIDES = 6;
    public static final int FILTERS_PER_SIDE = 5;
    public static final int MODE_NONE = 0, MODE_WHITELIST = 1, MODE_BLACKLIST = 2, MODE_WILDCARD = 3;
    private final int[] modes = new int[SIDES];
    private final ItemStack[] filters = new ItemStack[SIDES * FILTERS_PER_SIDE];
    private final String[] filterModes = new String[SIDES * FILTERS_PER_SIDE];

    public TileEntityCraneRouter(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_ROUTER.get(), pos, state);
        java.util.Arrays.fill(filters, ItemStack.EMPTY);
    }

    @Override public Component getDisplayName() { return Component.translatable("container.craneRouter"); }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerCraneRouter(id, inv, this);
    }

    @Override public boolean hasPermission(Player player) {
        return level != null && !isRemoved() && player.level() == level
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (level == null || level.isClientSide) return;
        if (data.contains("toggle")) {
            int side = data.getInt("toggle");
            if (side >= 0 && side < SIDES) nextMode(side);
        }
        if (data.contains("filterSlot")) {
            int slot = data.getInt("filterSlot");
            if (slot >= 0 && slot < filters.length && data.contains("filterItem", Tag.TAG_COMPOUND)
                    && data.getCompound("filterItem").size() <= 64)
                setFilter(slot, ItemStack.of(data.getCompound("filterItem")));
        }
        if (data.contains("nextFilterMode")) {
            int slot = data.getInt("nextFilterMode");
            if (slot >= 0 && slot < filters.length) nextFilterMode(slot);
        }
        if (data.contains("clearFilter")) {
            int slot = data.getInt("clearFilter");
            if (slot >= 0 && slot < filters.length) setFilter(slot, ItemStack.EMPTY);
        }
    }

    public int mode(int side) { checkSide(side); return modes[side]; }

    public void nextMode(int side) {
        checkSide(side);
        modes[side] = (modes[side] + 1) % 4;
        sync();
    }

    public ItemStack filter(int slot) { checkSlot(slot); return filters[slot].copy(); }

    public void setFilter(int slot, ItemStack stack) {
        checkSlot(slot);
        filters[slot] = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        filterModes[slot] = filters[slot].isEmpty() ? null : "exact";
        sync();
    }

    public String filterMode(int slot) {
        checkSlot(slot);
        return filterModes[slot] == null ? "exact" : filterModes[slot];
    }

    public void nextFilterMode(int slot) {
        checkSlot(slot);
        if (filters[slot].isEmpty()) return;
        String mode = filterMode(slot);
        if ("exact".equals(mode)) filterModes[slot] = "wildcard";
        else {
            java.util.List<String> tags = filters[slot].getTags()
                    .map(TagKey::location).map(ResourceLocation::toString).sorted().toList();
            if ("wildcard".equals(mode)) filterModes[slot] = tags.isEmpty() ? "exact" : tags.get(0);
            else {
                int index = tags.indexOf(mode);
                filterModes[slot] = index < 0 || index + 1 == tags.size() ? "exact" : tags.get(index + 1);
            }
        }
        sync();
    }

    private boolean filterMatches(int slot, ItemStack stack) {
        ItemStack filter = filters[slot];
        if (filter.isEmpty()) return false;
        String mode = filterMode(slot);
        if ("exact".equals(mode)) return ItemStack.isSameItemSameTags(filter, stack);
        if ("wildcard".equals(mode)) return ItemStack.isSameItem(filter, stack);
        ResourceLocation tag = ResourceLocation.tryParse(mode);
        return tag != null && stack.is(TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), tag));
    }

    public boolean matches(int side, ItemStack stack) {
        checkSide(side);
        if (stack.isEmpty() || modes[side] == MODE_NONE) return false;
        if (modes[side] == MODE_WILDCARD) return true;
        boolean matched = false;
        for (int i = side * FILTERS_PER_SIDE; i < (side + 1) * FILTERS_PER_SIDE; i++) {
            if (filterMatches(i, stack)) {
                matched = true;
                break;
            }
        }
        return modes[side] == MODE_WHITELIST ? matched : !matched;
    }

    /** Wildcard is only selected when no configured whitelist/blacklist side matches. */
    public int route(ItemStack stack) {
        for (int side = 0; side < SIDES; side++)
            if (modes[side] != MODE_WILDCARD && matches(side, stack)) return side;
        for (int side = 0; side < SIDES; side++)
            if (modes[side] == MODE_WILDCARD) return side;
        return -1;
    }

    /**
     * Route through the selected output, even when no conveyor is attached.
     * An open output releases a normal ItemEntity, not a conveyor entity that
     * would be returned to the router on the following tick.
     */
    public ItemStack receiveFromConveyor(Direction incomingFace, ItemStack offered) {
        if (level == null || level.isClientSide || offered.isEmpty()) return offered;
        if (level.hasNeighborSignal(worldPosition)) return offered;

        int side = routeExcludingInput(offered, incomingFace.get3DDataValue());
        if (side < 0) return offered;

        Direction direction = Direction.from3DDataValue(side);
        BlockPos destination = worldPosition.relative(direction);
        if (!level.hasChunkAt(destination)) return offered;

        if (level.getBlockState(destination).getBlock() instanceof BlockConveyor) {
            if (!level.getEntitiesOfClass(EntityConveyorItem.class,
                    new AABB(destination).inflate(-0.1875)).isEmpty()) return offered;
            EntityConveyorItem moving = new EntityConveyorItem(level,
                    Vec3.atCenterOf(destination), offered.copy());
            return level.addFreshEntity(moving) ? ItemStack.EMPTY : offered;
        }

        var target = level.getBlockEntity(destination);
        if (target != null) {
            var handler = target.getCapability(ForgeCapabilities.ITEM_HANDLER,
                    direction.getOpposite()).resolve();
            if (handler.isPresent()) {
                return ItemHandlerHelper.insertItemStacked(handler.get(), offered.copy(), false);
            }
        }

        // The selected side is open: eject into the world in that direction.
        // Do not try another configured output, and never leave the original
        // conveyor entity waiting to recreate the same dropped stack.
        if (!level.getBlockState(destination).getCollisionShape(level, destination).isEmpty())
            return offered;

        net.minecraft.world.entity.item.ItemEntity dropped = new net.minecraft.world.entity.item.ItemEntity(
                level,
                worldPosition.getX() + 0.5 + direction.getStepX() * 0.75,
                worldPosition.getY() + 0.5 + direction.getStepY() * 0.75,
                worldPosition.getZ() + 0.5 + direction.getStepZ() * 0.75,
                offered.copy());
        dropped.setDeltaMovement(direction.getStepX() * 0.12,
                direction.getStepY() * 0.12 + 0.04,
                direction.getStepZ() * 0.12);
        dropped.setPickUpDelay(10);
        return level.addFreshEntity(dropped) ? ItemStack.EMPTY : offered;
    }

    /** Same whitelist/blacklist priority as route(), excluding the entry face. */
    private int routeExcludingInput(ItemStack stack, int incomingSide) {
        for (int side = 0; side < SIDES; side++)
            if (side != incomingSide && modes[side] != MODE_WILDCARD && matches(side, stack))
                return side;
        for (int side = 0; side < SIDES; side++)
            if (side != incomingSide && modes[side] == MODE_WILDCARD)
                return side;
        return -1;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    private static void checkSide(int side) {
        if (side < 0 || side >= SIDES) throw new IndexOutOfBoundsException("Router side " + side);
    }
    private static void checkSlot(int slot) {
        if (slot < 0 || slot >= SIDES * FILTERS_PER_SIDE) throw new IndexOutOfBoundsException("Router filter " + slot);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putIntArray("modes", modes);
        ListTag list = new ListTag();
        for (int i = 0; i < filters.length; i++) {
            if (filters[i].isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte) i);
            filters[i].save(entry);
            entry.putString("Mode", filterMode(i));
            list.add(entry);
        }
        tag.put("RouterFilters", list);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        java.util.Arrays.fill(modes, MODE_NONE);
        int[] loadedModes = tag.getIntArray("modes");
        for (int i = 0; i < Math.min(modes.length, loadedModes.length); i++)
            modes[i] = Math.max(0, Math.min(3, loadedModes[i]));
        java.util.Arrays.fill(filters, ItemStack.EMPTY);
        java.util.Arrays.fill(filterModes, null);
        ListTag list = tag.getList("RouterFilters", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < filters.length) {
                filters[slot] = ItemStack.of(entry);
                filterModes[slot] = entry.contains("Mode", Tag.TAG_STRING) ? entry.getString("Mode") : "exact";
            }
        }
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }

    @Override public void onDataPacket(net.minecraft.network.Connection connection,
            net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) load(tag);
    }

    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
}
