package com.hbm.tileentity.machine;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.inventory.container.ContainerAutocrafter;
import com.hbm.items.ModItems;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public final class TileEntityAutocrafter extends TileEntityMachineBase implements IEnergyReceiver, MenuProvider {
    public static final int OUTPUT = 9, BATTERY = 10, COST = 100;
    private long power;
    private final ModulePatternMatcher matcher = new ModulePatternMatcher(9);
    private final NonNullList<ItemStack> pattern = NonNullList.withSize(9, ItemStack.EMPTY);
    private ItemStack preview = ItemStack.EMPTY;
    private List<CraftingRecipe> matches = List.of();
    private ResourceLocation selected;
    private int index, count;
    private boolean refresh;
    private final CraftingContainer grid = new TransientCraftingContainer(new AbstractContainerMenu(null, 0) {
        @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
        @Override public boolean stillValid(Player player) { return false; }
    }, 3, 3);

    public final ItemStackHandler inventory = new ItemStackHandler(11) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == BATTERY) return stack.getItem() instanceof IBatteryItem || stack.is(ModItems.BATTERY_CREATIVE.get());
            return slot < OUTPUT && accepts(slot, stack);
        }
    };

    public TileEntityAutocrafter(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_AUTOCRAFTER.get(), pos, state);
    }

    @Override public long getMaxPower() { return COST * 100L; }
    @Override public long getPower() { return power; }
    @Override public void setPower(long value) {
        power = Math.max(0, Math.min(value, getMaxPower()));
        setChanged();
    }

    public ItemStack sample(int slot) { return (slot == OUTPUT ? preview : pattern.get(slot)).copy(); }
    public String mode(int slot) { return matcher.modes[slot]; }
    public int recipeCount() { return count; }
    public int recipeNumber() { return index + 1; }

    public void edit(int slot, ItemStack carried, boolean cycle) {
        if (level == null || level.isClientSide || slot < 0 || slot > OUTPUT) return;
        if (slot == OUTPUT) {
            if (!cycle || count < 2) return;
            index = (index + 1) % count;
        } else if (cycle && !pattern.get(slot).isEmpty()) {
            matcher.nextMode(level, pattern.get(slot), slot);
            sync();
            return;
        } else {
            pattern.set(slot, carried.copyWithCount(1));
            matcher.initPatternSmart(level, pattern.get(slot), slot);
            selected = null;
            refreshRecipes();
            return;
        }
        showRecipe();
    }

    private void refreshRecipes() {
        refresh = false;
        for (int i = 0; i < OUTPUT; i++) grid.setItem(i, pattern.get(i).copy());
        matches = grid.isEmpty() ? List.of() : level.getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, level);
        count = matches.size();
        index = 0;
        for (int i = 0; i < count; i++) if (matches.get(i).getId().equals(selected)) index = i;
        showRecipe();
    }

    private void showRecipe() {
        selected = count == 0 ? null : matches.get(index).getId();
        for (int i = 0; i < OUTPUT; i++) grid.setItem(i, pattern.get(i).copy());
        preview = count == 0 ? ItemStack.EMPTY : matches.get(index).assemble(grid, level.registryAccess());
        sync();
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public void tick() {
        for (Direction side : Direction.values()) {
            BlockPos neighbor = worldPosition.relative(side);
            if (level.hasChunkAt(neighbor)) trySubscribe(level, neighbor, side);
        }
        long charged = Library.chargeTEFromItems(inventory, BATTERY, power, getMaxPower());
        if (charged != power) setPower(charged);
        if (refresh || (selected != null && level.getRecipeManager().byKey(selected).orElse(null) != matches.get(index)))
            refreshRecipes();
        if (power < COST || selected == null) return;
        CraftingRecipe recipe = matches.get(index);
        for (int i = 0; i < OUTPUT; i++) {
            ItemStack input = inventory.getStackInSlot(i);
            if (pattern.get(i).isEmpty() ? !input.isEmpty() : !accepts(i, input)) return;
            grid.setItem(i, input.copy());
        }
        if (!recipe.matches(grid, level)) return;
        ItemStack result = recipe.assemble(grid, level.registryAccess());
        ItemStack out = inventory.getStackInSlot(OUTPUT);
        if (result.isEmpty() || !result.getItem().isEnabled(level.enabledFeatures())
                || (!out.isEmpty() && !ItemStack.isSameItemSameTags(out, result))
                || out.getCount() + result.getCount() > Math.min(result.getMaxStackSize(), inventory.getSlotLimit(OUTPUT))) return;

        // Validate every remainder before committing any change to the live slots.
        var remaining = recipe.getRemainingItems(grid);
        for (int i = 0; i < OUTPUT; i++) {
            ItemStack input = grid.getItem(i);
            if (!input.isEmpty()) input.shrink(1);
            ItemStack rest = remaining.get(i);
            if (rest.isEmpty()) continue;
            if (!input.isEmpty() && !ItemStack.isSameItemSameTags(input, rest)) return;
            int size = input.getCount() + rest.getCount();
            if (size > Math.min(rest.getMaxStackSize(), inventory.getSlotLimit(i))) return;
            grid.setItem(i, rest.copyWithCount(size));
        }
        for (int i = 0; i < OUTPUT; i++) inventory.setStackInSlot(i, grid.getItem(i).copy());
        inventory.setStackInSlot(OUTPUT, result.copyWithCount(result.getCount() + out.getCount()));
        setPower(power - COST);
    }

    private boolean accepts(int slot, ItemStack stack) {
        // Filled and empty HBM tanks share the same item ID.
        if (pattern.get(slot).getItem() instanceof ItemFluidContainer
                && !ItemStack.isSameItemSameTags(pattern.get(slot), stack)) return false;
        return matcher.isValidForFilter(pattern.get(slot), slot, stack);
    }

    private final LazyOptional<IItemHandler> automation = LazyOptional.of(() -> new IItemHandler() {
        @Override public int getSlots() { return OUTPUT + 1; }
        @Override public int getSlotLimit(int slot) { return slot == OUTPUT ? 64 : 4; }
        @Override public ItemStack getStackInSlot(int slot) {
            return slot >= getSlots() ? ItemStack.EMPTY : inventory.getStackInSlot(slot);
        }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot >= 0 && slot < OUTPUT && accepts(slot, stack);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack)) return stack;
            int size = getStackInSlot(slot).getCount();
            boolean returnsContainer = stack.hasCraftingRemainingItem()
                    || stack.getItem() instanceof ItemFluidContainer && !ItemFluidContainer.isEmpty(stack);
            int room = (returnsContainer ? 1 : 4) - size;
            if (room <= 0) return stack;
            for (int i = 0; i < OUTPUT; i++) {
                if (accepts(i, stack) && getStackInSlot(i).getCount() < size) return stack;
            }
            int offered = Math.min(room, stack.getCount());
            ItemStack left = inventory.insertItem(slot, stack.copyWithCount(offered), simulate);
            return stack.copyWithCount(stack.getCount() - offered + left.getCount());
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0 || slot > OUTPUT || slot < OUTPUT && accepts(slot, getStackInSlot(slot))) return ItemStack.EMPTY;
            return inventory.extractItem(slot, amount, simulate);
        }
    });

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? automation.cast() : super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); automation.invalidate(); }
    @Override public void setRemoved() {
        if (level != null && !level.isClientSide) {
            for (Direction side : Direction.values()) {
                BlockPos pos = worldPosition.relative(side);
                if (level.hasChunkAt(pos)) tryUnsubscribe(level, pos);
            }
        }
        super.setRemoved();
    }

    private void writePattern(CompoundTag tag) {
        for (int i = 0; i < OUTPUT; i++)
            if (!pattern.get(i).isEmpty()) tag.put("sample" + i, pattern.get(i).serializeNBT());
        matcher.writeToNBT(tag);
    }

    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        writePattern(tag);
        tag.putInt("recipeCount", count);
        tag.putInt("index", index);
        tag.put("preview", preview.serializeNBT());
        return tag;
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        writePattern(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putLong("power", power);
        if (selected != null) tag.putString("selected", selected.toString());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        for (int i = 0; i < OUTPUT; i++) pattern.set(i, ItemStack.of(tag.getCompound("sample" + i)));
        matcher.readFromNBT(tag);
        if (tag.contains("recipeCount")) {
            preview = ItemStack.of(tag.getCompound("preview"));
            count = tag.getInt("recipeCount");
            index = tag.getInt("index");
        } else {
            inventory.deserializeNBT(tag.getCompound("inventory"));
            power = tag.getLong("power");
            selected = ResourceLocation.tryParse(tag.getString("selected"));
            refresh = true;
        }
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerAutocrafter(id, inv, this);
    }
}
