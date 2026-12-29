package com.hbm.tileentity.network;

import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/** Pushes items from the configured input inventory to the output inventory. */
public class TileEntityCraneInserter extends TileEntityCraneBase implements MenuProvider, com.hbm.interfaces.IControlReceiver {
    private int cooldown;
    private boolean destroyer = true;
    private final ItemStackHandler inventory = new ItemStackHandler(21) {
        @Override protected void onContentsChanged(int slot) {
            notifyDirectionChanged();
            if (level != null && !level.isClientSide)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    };
    private LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> inventory);

    public ItemStackHandler inventory() { return inventory; }
    public boolean destroyer() { return destroyer; }
    /** Client menu data sync only; server toggles via authenticated control packet. */
    public void setClientDestroyer(boolean value) {
        if (level != null && level.isClientSide) destroyer = value;
    }

    @Override public Component getDisplayName() {
        return Component.translatable("container.craneInserter");
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new com.hbm.inventory.container.ContainerCraneInserter(id, playerInventory, this);
    }

    @Override public boolean hasPermission(Player player) {
        return level != null && !isRemoved() && player.level() == level
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (level == null || level.isClientSide) return;
        if (data.contains("destroyer")) {
            destroyer = !destroyer;
            notifyDirectionChanged();
        }
    }

    @Override public <T> LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> capability,
            @org.jetbrains.annotations.Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER)
            return inventoryCapability.cast();
        return super.getCapability(capability, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        inventoryCapability = LazyOptional.of(() -> inventory);
    }


    public TileEntityCraneInserter(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_INSERTER.get(), pos, state);
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("TransferCooldown", cooldown);
        tag.putBoolean("destroyer", destroyer);
        tag.put("CraneInventory", inventory.serializeNBT());
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        cooldown = Math.max(0, tag.getInt("TransferCooldown"));
        destroyer = !tag.contains("destroyer") || tag.getBoolean("destroyer");
        if (tag.contains("CraneInventory", 10)) inventory.deserializeNBT(tag.getCompound("CraneInventory"));
    }

    /**
     * Accept a moving conveyor stack only from the configured input face.
     * Overflow is discarded in destroyer mode, or dropped as world items otherwise.
     */
    public ItemStack receiveFromConveyor(Direction arrivalSide, ItemStack offered) {
        if (level == null || level.isClientSide || offered.isEmpty()
                || !directions().acceptsFrom(arrivalSide)) return offered;
        ItemStack remainder = offered.copy();
        if (!level.hasNeighborSignal(worldPosition)) {
            var handler = findOutputInventory();
            if (handler.isPresent())
                remainder = ItemHandlerHelper.insertItemStacked(handler.get(), remainder, false);
        }
        if (!remainder.isEmpty())
            remainder = ItemHandlerHelper.insertItemStacked(inventory, remainder, false);
        if (!remainder.isEmpty()) {
            // HBM: destroyer discards excess; otherwise eject it as a world item.
            if (!destroyer) {
                net.minecraft.world.Containers.dropItemStack(level,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, remainder.copy());
            }
            remainder = ItemStack.EMPTY;
        }
        setChanged();
        return remainder;
    }

    private Optional<IItemHandler> findOutputInventory() {
        Direction output = directions().output();
        return CraneItemTransfer.findInventory(level, worldPosition.relative(output), output.getOpposite());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityCraneInserter crane) {
        if (level.isClientSide || level.hasNeighborSignal(pos)) return;
        if (crane.cooldown-- > 0) return;
        crane.cooldown = 4;
        crane.setChanged();
        var targetHandler = crane.findOutputInventory();
        if (targetHandler.isEmpty()) return;
        CraneItemTransfer.move(crane.inventory, targetHandler.get(), 64,
                leftover -> net.minecraft.world.level.block.Block.popResource(level, pos, leftover));
    }
}
