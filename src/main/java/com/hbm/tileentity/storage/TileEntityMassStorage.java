package com.hbm.tileentity.storage;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.generic.MassStorage;
import com.hbm.inventory.container.ContainerMassStorage;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public final class TileEntityMassStorage extends TileEntityCrateBase implements WorldlyContainer, IRORInteractive, IRORValueProvider {
    public static final int INPUT = 0, OUTPUT = 1;
    private ItemStack filter = ItemStack.EMPTY;
    private int stock;
    private boolean automatic;

    public TileEntityMassStorage(BlockPos pos, BlockState state) {
        super(ModTileEntity.MASS_STORAGE.get(), pos, state, 2);
    }

    public int capacity() { return ((MassStorage) getBlockState().getBlock()).capacity; }
    public int count() { return stock; }
    public boolean automatic() { return automatic; }
    public ItemStack filter() { return filter.copy(); }

    public void setFilter(ItemStack sample) {
        if (stock != 0) return;
        filter = sample.copyWithCount(1);
        setChanged();
    }

    public void toggle() {
        automatic = !automatic;
        setChanged();
    }

    public boolean quickInsert(ItemStack stack) {
        if (filter.isEmpty() || !ItemStack.isSameItemSameTags(filter, stack)
                || stack.getCount() > capacity() - stock) return false;
        stock += stack.getCount();
        stack.setCount(0);
        setChanged();
        return true;
    }

    public void tick() {
        if (!filter.isEmpty() && slots[INPUT].is(ModItems.FLUID_BARREL_INFINITE.get()) && stock < capacity()) {
            stock = capacity();
            setChanged();
        }
        if (!filter.isEmpty() && ItemStack.isSameItemSameTags(filter, slots[INPUT]) && stock < capacity()) {
            int amount = Math.min(capacity() - stock, slots[INPUT].getCount());
            slots[INPUT].shrink(amount);
            stock += amount;
            setChanged();
        }
        if (automatic) provide(true);
    }

    public void provide(boolean stack) {
        if (stock == 0) return;
        ItemStack out = slots[OUTPUT];
        if (!out.isEmpty() && !ItemStack.isSameItemSameTags(filter, out)) return;
        int space = Math.min(getMaxStackSize(), filter.getMaxStackSize()) - out.getCount();
        int amount = Math.min(stock, Math.min(space, stack ? Integer.MAX_VALUE : 1));
        if (amount <= 0) return;
        slots[OUTPUT] = filter.copyWithCount(out.getCount() + amount);
        stock -= amount;
        setChanged();
    }

    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == INPUT && (stack.is(ModItems.FLUID_BARREL_INFINITE.get()) || filter.isEmpty() || ItemStack.isSameItemSameTags(filter, stack));
    }
    @Override public int[] getSlotsForFace(Direction side) { return new int[]{INPUT, OUTPUT}; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !isLocked() && canPlaceItem(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !isLocked() && slot == OUTPUT;
    }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return !isLocked() && slot == OUTPUT;
    }
    @Override public IItemHandler getInventory() { return new SidedInvWrapper(this, Direction.UP); }

    public void writeStock(CompoundTag tag) {
        if (!filter.isEmpty()) tag.put("filter", filter.serializeNBT());
        if (stock > 0) tag.putInt("stock", stock);
        if (automatic) tag.putBoolean("automatic", true);
    }

    public void readStock(CompoundTag tag) {
        filter = ItemStack.of(tag.getCompound("filter")).copyWithCount(1);
        stock = filter.isEmpty() ? 0 : Mth.clamp(tag.getInt("stock"), 0, capacity());
        automatic = tag.getBoolean("automatic");
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        writeStock(tag);
    }
    // The menu synchronizes real slots. Nearby clients only need the display and output mode.
    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("stockView", true);
        writeStock(tag);
        return tag;
    }

    @Override public void load(CompoundTag tag) {
        if (tag.getBoolean("stockView")) {
            readStock(tag);
            return;
        }
        super.load(tag);
        readStock(tag);
    }

    @Override public Component getDisplayName() {
        return customName == null ? getBlockState().getBlock().getName() : Component.literal(customName);
    }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerMassStorage(id, inv, this);
    }

    @Override public String[] getFunctionInfo() {
        return new String[]{"VAL:type", "VAL:fill", "VAL:fillpercent", "FUN:toggleoutput"};
    }
    @Override public String provideRORValue(String name) {
        return switch (name) {
            case "VAL:type" -> filter.isEmpty() ? "None" : filter.getHoverName().getString();
            case "VAL:fill" -> Integer.toString(stock);
            case "VAL:fillpercent" -> Integer.toString(stock * 100 / capacity());
            default -> null;
        };
    }
    @Override public String runRORFunction(String name, String[] params) {
        if ("FUN:toggleoutput".equals(name)) toggle();
        return null;
    }
}
