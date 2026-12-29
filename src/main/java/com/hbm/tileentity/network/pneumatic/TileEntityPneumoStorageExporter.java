package com.hbm.tileentity.network.pneumatic;

import com.hbm.api.pneumatic.StackCache;
import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.tileentity.network.RTTYSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import java.util.List;

public class TileEntityPneumoStorageExporter extends TileEntityPneumaticMachineBase
        implements WorldlyContainer, IRORInteractive {
    public enum RequestMode { AS_MUCH_AS_POSSIBLE, FULL_STACK, FULL_REQUEST }
    private final NonNullList<ItemStack> filters = NonNullList.withSize(9, ItemStack.EMPTY);
    private final NonNullList<ItemStack> radioFilters = NonNullList.withSize(9, ItemStack.EMPTY);
    private final NonNullList<ItemStack> output = NonNullList.withSize(9, ItemStack.EMPTY);
    private final int[] delay = new int[9];
    private static final int[] SLOTS = {0,1,2,3,4,5,6,7,8};
    private boolean continuous, radioMode, lastRedstone;
    private RequestMode mode = RequestMode.AS_MUCH_AS_POSSIBLE;

    public TileEntityPneumoStorageExporter(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isContinuous() { return continuous; }
    public boolean isRadioMode() { return radioMode; }
    public RequestMode getRequestMode() { return mode; }
    public ItemStack getRadioFilter(int slot) { return radioFilters.get(slot).copy(); }
    public ItemStack getFilter(int slot) { return filters.get(slot).copy(); }
    private ItemStack activeFilter(int slot) { return (radioMode ? radioFilters : filters).get(slot); }

    public void setFilter(int slot, ItemStack stack) {
        if (!(level instanceof ServerLevel) || slot < 0 || slot >= 9) return;
        ItemStack copy = stack.copy();
        if (!copy.isEmpty()) copy.setCount(Math.min(copy.getCount(), copy.getMaxStackSize()));
        filters.set(slot, copy);
        delay[slot] = 0;
        setChanged();
    }

    public void configure(boolean continuous, boolean radioMode, RequestMode mode) {
        if (!(level instanceof ServerLevel)) return;
        this.continuous = continuous;
        this.radioMode = radioMode;
        this.mode = mode;
        Arrays.fill(delay, 0);
        setChanged();
    }

    @Override public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server)) return;
        for (int i = 0; i < 9; i++) if (delay[i] > 0) delay[i]--;
        boolean signal = server.hasNeighborSignal(worldPosition);
        if (continuous) doRequest(false);
        else if (signal && !lastRedstone) doRequest(true);
        if (lastRedstone != signal) { lastRedstone = signal; setChanged(); }
        networkPackNT(15);
    }

    private int free(int slot, ItemStack filter) {
        ItemStack existing = output.get(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, filter)) return 0;
        return Math.max(0, Math.min(filter.getMaxStackSize(), getMaxStackSize()) - existing.getCount());
    }

    private static long availability(List<StackCache.CacheSlot> snapshot, ItemStack type) {
        for (var entry : snapshot) if (ItemStack.isSameItemSameTags(type, entry.displayStack())) return entry.amount();
        return 0;
    }

    private int pull(StackCache cache, int slot, ItemStack filter, int amount) {
        if (amount <= 0) return 0;
        int taken = (int)cache.consumeItemsAndReturnQuantity(filter, amount);
        if (taken <= 0) return 0;
        ItemStack result = filter.copy();
        result.setCount(output.get(slot).getCount() + taken);
        output.set(slot, result);
        setChanged();
        return taken;
    }

    public void doRequest(boolean force) {
        StackCache cache = getCache();
        if (cache == null) return;
        if (mode != RequestMode.FULL_REQUEST) {
            for (int i = 0; i < 9; i++) requestSlot(i, force);
            return;
        }
        // Предварительно проверяем все выходы и суммарный спрос одинаковых типов.
        List<StackCache.CacheSlot> snapshot = cache.snapshot();
        int[] requests = new int[9];
        for (int i = 0; i < 9; i++) {
            ItemStack filter = activeFilter(i);
            if (filter.isEmpty()) continue;
            if (!force && delay[i] > 0) return;
            int amount = filter.getCount();
            long demand = amount;
            for (int j = 0; j < i; j++)
                if (requests[j] > 0 && ItemStack.isSameItemSameTags(filter, activeFilter(j))) demand += requests[j];
            if (free(i, filter) < amount || availability(snapshot, filter) < demand) {
                delay[i] = 10;
                return;
            }
            requests[i] = amount;
        }
        // Поставщики работают на одном серверном потоке. Если внешний поставщик
        // всё же отдаст меньше, сохраняем только фактически снятые предметы.
        for (int i = 0; i < 9; i++) if (requests[i] > 0)
            if (pull(cache, i, activeFilter(i), requests[i]) != requests[i]) { delay[i] = 10; break; }
    }

    public boolean requestSlot(int slot, boolean force) {
        StackCache cache = getCache();
        if (cache == null || slot < 0 || slot >= 9) return false;
        if (!force && delay[slot] > 0) return false;
        ItemStack filter = activeFilter(slot);
        if (filter.isEmpty()) return false;
        int room = free(slot, filter), desired = filter.getCount();
        long available = availability(cache.snapshot(), filter);
        if (mode != RequestMode.AS_MUCH_AS_POSSIBLE && (room < desired || available < desired)) {
            delay[slot] = 10;
            return false;
        }
        int amount = (int)Math.min(desired, Math.min(room, available));
        boolean success = pull(cache, slot, filter, amount) > 0;
        if (!success) delay[slot] = 10;
        return success;
    }

    @Override public int getContainerSize() { return 9; }
    @Override public boolean isEmpty() { return output.stream().allMatch(ItemStack::isEmpty); }
    @Override public @NotNull ItemStack getItem(int slot) { return output.get(slot); }
    @Override public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack taken = ContainerHelper.removeItem(output, slot, amount);
        if (!taken.isEmpty()) setChanged();
        return taken;
    }
    @Override public @NotNull ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(output, slot); }
    @Override public void setItem(int slot, @NotNull ItemStack stack) {
        ItemStack copy = stack.copy();
        if (!copy.isEmpty()) copy.setCount(Math.min(copy.getCount(), copy.getMaxStackSize()));
        output.set(slot, copy);
        setChanged();
    }
    @Override public boolean stillValid(@NotNull Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { output.clear(); setChanged(); }
    @Override public boolean canPlaceItem(int slot, @NotNull ItemStack stack) { return false; }
    @Override public int[] getSlotsForFace(@NotNull Direction side) { return SLOTS.clone(); }
    @Override public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, Direction side) { return false; }
    @Override public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction side) { return true; }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, output);
        CompoundTag f = new CompoundTag(), r = new CompoundTag();
        ContainerHelper.saveAllItems(f, filters);
        ContainerHelper.saveAllItems(r, radioFilters);
        tag.put("filters", f);
        tag.put("radioFilters", r);
        tag.putBoolean("continuous", continuous);
        tag.putBoolean("radioMode", radioMode);
        tag.putBoolean("lastRedstone", lastRedstone);
        tag.putInt("requestMode", mode.ordinal());
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        output.clear(); filters.clear(); radioFilters.clear();
        ContainerHelper.loadAllItems(tag, output);
        ContainerHelper.loadAllItems(tag.getCompound("filters"), filters);
        ContainerHelper.loadAllItems(tag.getCompound("radioFilters"), radioFilters);
        continuous = tag.getBoolean("continuous");
        radioMode = tag.getBoolean("radioMode");
        lastRedstone = tag.getBoolean("lastRedstone");
        mode = RequestMode.values()[Math.floorMod(tag.getInt("requestMode"), RequestMode.values().length)];
        Arrays.fill(delay, 0);
    }

    @Override public void serialize(io.netty.buffer.ByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(continuous);
        buf.writeBoolean(radioMode);
        buf.writeByte(mode.ordinal());
        for (int i = 0; i < 9; i++) {
            com.hbm.util.BufferUtil.writeItemStack(buf, filters.get(i));
            com.hbm.util.BufferUtil.writeItemStack(buf, radioFilters.get(i));
        }
    }

    @Override public void deserialize(io.netty.buffer.ByteBuf buf) {
        super.deserialize(buf);
        continuous = buf.readBoolean();
        radioMode = buf.readBoolean();
        mode = RequestMode.values()[Math.floorMod(buf.readByte(), RequestMode.values().length)];
        for (int i = 0; i < 9; i++) {
            filters.set(i, com.hbm.util.BufferUtil.readItemStack(buf));
            radioFilters.set(i, com.hbm.util.BufferUtil.readItemStack(buf));
        }
    }

    @Override public String[] getFunctionInfo() {
        return new String[] {
                PREFIX_FUNCTION + "setfilter!slot:itemid:itemmeta:amount",
                PREFIX_FUNCTION + "setcontinuous!on/off",
                PREFIX_FUNCTION + "request",
                PREFIX_FUNCTION + "requestslot!slot",
                PREFIX_FUNCTION + "checkavailability!itemid:itemmeta:returnchannel"
        };
    }

    private static ItemStack radioStack(String id, String damage, int count) {
        Item item = Item.byId(IRORInteractive.parseInt(id, 0, Integer.MAX_VALUE));
        ItemStack stack = new ItemStack(item);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        int damageValue = IRORInteractive.parseInt(damage, 0, Integer.MAX_VALUE);
        if (stack.isDamageableItem() && damageValue > 0) stack.setDamageValue(damageValue);
        stack.setCount(Math.min(count, stack.getMaxStackSize()));
        return stack;
    }

    @Override public String runRORFunction(String name, String[] params) {
        if (!(level instanceof ServerLevel)) return null;
        String command = name.startsWith(PREFIX_FUNCTION) ? name.substring(PREFIX_FUNCTION.length()) : name;
        switch (command) {
            case "setfilter" -> {
                if (params.length == 4) {
                    int slot = IRORInteractive.parseInt(params[0], 1, 9) - 1;
                    radioFilters.set(slot, radioStack(params[1], params[2], IRORInteractive.parseInt(params[3], 1, 64)));
                    delay[slot] = 0;
                    setChanged();
                }
            }
            case "setcontinuous" -> {
                if (params.length == 1) {
                    if ("on".equalsIgnoreCase(params[0]) || "true".equalsIgnoreCase(params[0]) || "1".equals(params[0])) configure(true, radioMode, mode);
                    else if ("off".equalsIgnoreCase(params[0]) || "false".equalsIgnoreCase(params[0]) || "0".equals(params[0])) configure(false, radioMode, mode);
                }
            }
            case "request" -> { if (params.length == 0) doRequest(true); }
            case "requestslot" -> { if (params.length == 1) requestSlot(IRORInteractive.parseInt(params[0], 1, 9) - 1, true); }
            case "checkavailability" -> {
                if (params.length == 3) {
                    StackCache cache = getCache();
                    ItemStack type = radioStack(params[0], params[1], 1);
                    long amount = cache == null || type.isEmpty() ? 0 : availability(cache.snapshot(), type);
                    RTTYSystem.broadcast(level, params[2], Long.toString(amount));
                }
            }
        }
        return null;
    }
}
