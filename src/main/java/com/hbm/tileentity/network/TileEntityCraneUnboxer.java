package com.hbm.tileentity.network;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.entity.item.EntityMovingPackage;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.inventory.container.ContainerCraneUnboxer;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Unpacks conveyor packages into 21 slots and emits items on the output belt. */
public class TileEntityCraneUnboxer extends TileEntityCraneBase implements MenuProvider {
    private final ItemStackHandler inventory = new ItemStackHandler(21) {
        @Override protected void onContentsChanged(int slot) { notifyDirectionChanged(); }
    };
    private final ItemStackHandler upgrades = new ItemStackHandler(2) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return upgradeTier(stack, slot == 0 ? "upgrade_stack_" : "upgrade_ejector_") > 0;
        }
        @Override protected void onContentsChanged(int slot) { notifyDirectionChanged(); }
    };
    private LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> inventory);
    private long lastEjectTick;

    public TileEntityCraneUnboxer(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_UNBOXER.get(), pos, state);
    }

    public ItemStackHandler inventory() { return inventory; }
    public ItemStackHandler upgrades() { return upgrades; }

    @Override public Component getDisplayName() { return Component.translatable("container.craneUnboxer"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerCraneUnboxer(id, inv, this);
    }

    private static int upgradeTier(ItemStack stack, String prefix) {
        if (stack.isEmpty()) return 0;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !"hbm".equals(id.getNamespace())) return 0;
        String path = id.getPath(), start = "upgrade/" + prefix;
        if (!path.startsWith(start)) return 0;
        String suffix = path.substring(start.length());
        return suffix.length() == 1 && suffix.charAt(0) >= '1' && suffix.charAt(0) <= '3'
                ? suffix.charAt(0) - '0' : 0;
    }

    private int delay() {
        return switch (upgradeTier(upgrades.getStackInSlot(1), "upgrade_ejector_")) {
            case 1 -> 10; case 2 -> 5; case 3 -> 2; default -> 20;
        };
    }

    private int amount() {
        return switch (upgradeTier(upgrades.getStackInSlot(0), "upgrade_stack_")) {
            case 1 -> 4; case 2 -> 16; case 3 -> 64; default -> 1;
        };
    }

    /** Transactional: reject the whole package if any of its contents cannot fit. */
    public boolean acceptPackage(List<ItemStack> contents) {
        if (contents.isEmpty()) return false;
        ItemStackHandler simulated = new ItemStackHandler(21);
        for (int i = 0; i < 21; i++) simulated.setStackInSlot(i, inventory.getStackInSlot(i).copy());
        for (ItemStack stack : contents) {
            if (!ItemHandlerHelper.insertItemStacked(simulated, stack.copy(), false).isEmpty()) return false;
        }
        for (int i = 0; i < 21; i++) inventory.setStackInSlot(i, simulated.getStackInSlot(i).copy());
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityCraneUnboxer unboxer) {
        if (level.isClientSide) return;
        BlockPos input = pos.relative(unboxer.directions().input());
        BlockPos output = pos.relative(unboxer.directions().output());
        if (!level.hasChunkAt(input) || !level.hasChunkAt(output)) return;
        for (EntityMovingPackage pack : level.getEntitiesOfClass(EntityMovingPackage.class, new AABB(input))) {
            if (pack.isAlive()
                    && level.getBlockState(input).getBlock() instanceof BlockConveyor
                    && unboxer.acceptPackage(pack.getContents())) {
                pack.discard();
                break;
            }
        }
        // Redstone disables ejection, not the ability to receive packages.
        if (level.hasNeighborSignal(pos)) return;
        if (level.getGameTime() < unboxer.lastEjectTick + unboxer.delay()
                || !(level.getBlockState(output).getBlock() instanceof BlockConveyor)
                || !level.getEntitiesOfClass(EntityConveyorItem.class, new AABB(output)).isEmpty()) return;
        for (int slot = 0; slot < 21; slot++) {
            ItemStack stack = unboxer.inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            EntityConveyorItem moving = new EntityConveyorItem(level, Vec3.atCenterOf(output), stack.copyWithCount(Math.min(unboxer.amount(), stack.getCount())));
            if (!level.addFreshEntity(moving)) return;
            unboxer.inventory.extractItem(slot, moving.getItem().getCount(), false);
            unboxer.lastEjectTick = level.getGameTime();
            unboxer.setChanged();
            return;
        }
    }

    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap,
            @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return inventoryCapability.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        inventoryCapability = LazyOptional.of(() -> inventory);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("UnboxerInventory", inventory.serializeNBT());
        tag.put("UnboxerUpgrades", upgrades.serializeNBT());
        tag.putLong("LastEjectTick", lastEjectTick);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("UnboxerInventory", 10)) inventory.deserializeNBT(tag.getCompound("UnboxerInventory"));
        if (tag.contains("UnboxerUpgrades", 10)) upgrades.deserializeNBT(tag.getCompound("UnboxerUpgrades"));
        lastEjectTick = tag.getLong("LastEjectTick");
    }
}
