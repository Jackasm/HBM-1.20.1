package com.hbm.tileentity.network;

import com.hbm.tileentity.ModTileEntity;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.entity.item.EntityConveyorItem;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraft.core.Direction;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Extracts items from the input inventory and inserts into the output inventory. */
public class TileEntityCraneExtractor extends TileEntityCraneBase implements net.minecraft.world.MenuProvider, com.hbm.interfaces.IControlReceiver {
    private int cooldown;
    private boolean maxEject;
    public boolean maxEject() { return maxEject; }
    public void setClientMaxEject(boolean value) { if (level != null && level.isClientSide) maxEject = value; }
    private boolean canEject(ItemStack stack) {
        return filters.allows(stack) && (!maxEject || stack.getCount() >= Math.min(transferLimit(), stack.getMaxStackSize()));
    }
    private final CraneFilterState filters = new CraneFilterState();
    /** Original slots 9-17: nine-slot buffer exposed to adjacent item handlers. */
    private final ItemStackHandler buffer = new ItemStackHandler(9) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return filters.allows(stack); }
        @Override protected void onContentsChanged(int slot) { notifyDirectionChanged(); }
    };
    private LazyOptional<IItemHandler> bufferCapability = LazyOptional.of(() -> buffer);

    public ItemStackHandler buffer() { return buffer; }

    @Override public <T> LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> capability,
            @org.jetbrains.annotations.Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return bufferCapability.cast();
        return super.getCapability(capability, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        bufferCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        bufferCapability = LazyOptional.of(() -> buffer);
    }

    /** Original ejector/stack upgrades; ghost filter patterns are separate. */
    private final ItemStackHandler upgrades = new ItemStackHandler(2) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return upgradeTier(stack, slot == 0 ? "upgrade_ejector_" : "upgrade_stack_") > 0;
        }
        @Override protected void onContentsChanged(int slot) { notifyDirectionChanged(); }
    };

    public ItemStackHandler upgrades() { return upgrades; }

    private static int upgradeTier(ItemStack stack, String prefix) {
        if (stack.isEmpty()) return 0;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !"hbm".equals(id.getNamespace())) return 0;
        String path = id.getPath();
        if (!path.startsWith("upgrade/" + prefix)) return 0;
        String suffix = path.substring(("upgrade/" + prefix).length());
        if (suffix.length() != 1 || suffix.charAt(0) < '1' || suffix.charAt(0) > '3') return 0;
        return suffix.charAt(0) - '0';
    }

    private int transferDelay() {
        return switch (upgradeTier(upgrades.getStackInSlot(0), "upgrade_ejector_")) {
            case 1 -> 10; case 2 -> 5; case 3 -> 2; default -> 20;
        };
    }

    private int transferLimit() {
        return switch (upgradeTier(upgrades.getStackInSlot(1), "upgrade_stack_")) {
            case 1 -> 4; case 2 -> 16; case 3 -> 64; default -> 1;
        };
    }


    public CraneFilterState filters() { return filters; }
    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.craneExtractor");
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
            int id, net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerCraneExtractor(id, inventory, this);
    }

    @Override public boolean hasPermission(net.minecraft.world.entity.player.Player player) {
        return level != null && !isRemoved() && player.level() == level
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }

    @Override public void receiveControl(net.minecraft.nbt.CompoundTag data) {
        if (level == null || level.isClientSide) return;
        if (data.contains("whitelist")) setWhitelist(!filters.whitelist());
        if (data.contains("maxEject")) { maxEject = !maxEject; notifyDirectionChanged(); }
        if (data.contains("nextFilterMode")) {
            int slot = data.getInt("nextFilterMode");
            if (slot >= 0 && slot < CraneFilterState.SLOTS) {
                filters.nextMode(slot);
                notifyDirectionChanged();
            }
        }
        if (data.contains("filterSlot") && data.contains("filterItem", 10)) {
            int slot = data.getInt("filterSlot");
            if (slot >= 0 && slot < CraneFilterState.SLOTS && data.getCompound("filterItem").size() <= 64)
                setFilter(slot, ItemStack.of(data.getCompound("filterItem")));
        }
        if (data.contains("clearFilter")) {
            int slot = data.getInt("clearFilter");
            if (slot >= 0 && slot < CraneFilterState.SLOTS) setFilter(slot, ItemStack.EMPTY);
        }
    }


    public void setWhitelist(boolean value) {
        filters.setWhitelist(value);
        notifyDirectionChanged();
    }

    public void setFilter(int slot, ItemStack stack) {
        filters.setFilter(slot, stack);
        notifyDirectionChanged();
    }


    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("TransferCooldown", cooldown);
        tag.putBoolean("maxEject", maxEject);
        tag.put("CraneUpgrades", upgrades.serializeNBT());
        tag.put("CraneBuffer", buffer.serializeNBT());
        filters.save(tag);
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        cooldown = Math.max(0, tag.getInt("TransferCooldown"));
        maxEject = tag.getBoolean("maxEject");
        if (tag.contains("CraneUpgrades", 10)) upgrades.deserializeNBT(tag.getCompound("CraneUpgrades"));
        if (tag.contains("CraneBuffer", 10)) buffer.deserializeNBT(tag.getCompound("CraneBuffer"));
        filters.load(tag);
    }

    public TileEntityCraneExtractor(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_EXTRACTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityCraneExtractor crane) {
        if (level.isClientSide || level.hasNeighborSignal(pos)) return;
        if (crane.cooldown-- > 0) return;
        crane.cooldown = crane.transferDelay();
        crane.setChanged();
        var input = crane.directions().input();
        var output = crane.directions().output();
        BlockPos sourcePos = pos.relative(input);
        BlockPos targetPos = pos.relative(output);
        if (!level.hasChunkAt(sourcePos) || !level.hasChunkAt(targetPos)) return;

        var sourceHandler = CraneItemTransfer.findInventory(level, sourcePos, input.getOpposite());
        boolean belt = level.getBlockState(targetPos).getBlock() instanceof BlockConveyor;

        // Original: prefer the source inventory. For non-belt outputs, buffer
        // the extracted stack rather than pushing directly into the destination.
        boolean extractedFromSource = false;
        if (sourceHandler.isPresent()) {
            IItemHandler source = sourceHandler.get();
            for (int slot = 0; slot < source.getSlots(); slot++) {
                ItemStack simulated = source.extractItem(slot, crane.transferLimit(), true);
                if (simulated.isEmpty() || !crane.canEject(simulated)) continue;
                if (belt) {
                    ItemStack extracted = source.extractItem(slot, simulated.getCount(), false);
                    if (extracted.isEmpty()) continue;
                    var item = new EntityConveyorItem(level,
                            net.minecraft.world.phys.Vec3.atCenterOf(targetPos), extracted);
                    if (!level.addFreshEntity(item)) {
                        ItemStack remainder = ItemHandlerHelper.insertItemStacked(source, extracted, false);
                        if (!remainder.isEmpty())
                            net.minecraft.world.level.block.Block.popResource(level, sourcePos, remainder);
                    }
                    extractedFromSource = true;
                } else {
                    // Simulate buffer insertion first; never consume source items
                    // that cannot be stored in the extractor.
                    ItemStack remainder = ItemHandlerHelper.insertItemStacked(crane.buffer, simulated.copy(), true);
                    int accepted = simulated.getCount() - remainder.getCount();
                    if (accepted <= 0) continue;
                    ItemStack extracted = source.extractItem(slot, accepted, false);
                    if (extracted.isEmpty()) continue;
                    ItemStack leftover = ItemHandlerHelper.insertItemStacked(crane.buffer, extracted, false);
                    if (!leftover.isEmpty()) {
                        leftover = ItemHandlerHelper.insertItemStacked(source, leftover, false);
                        if (!leftover.isEmpty())
                            net.minecraft.world.level.block.Block.popResource(level, sourcePos, leftover);
                    }
                    extractedFromSource = true;
                }
                break;
            }
        }

        // Original fallback: buffered stacks go onto a belt only when no item
        // was extracted from the adjacent inventory this cycle. Filters do not
        // apply a second time to items already in the buffer.
        if (!extractedFromSource && belt) {
            for (int slot = 0; slot < crane.buffer.getSlots(); slot++) {
                ItemStack simulated = crane.buffer.extractItem(slot, crane.transferLimit(), true);
                if (simulated.isEmpty() || (crane.maxEject &&
                        simulated.getCount() < Math.min(crane.transferLimit(), simulated.getMaxStackSize())))
                    continue;
                ItemStack extracted = crane.buffer.extractItem(slot, simulated.getCount(), false);
                if (extracted.isEmpty()) continue;
                var item = new EntityConveyorItem(level,
                        net.minecraft.world.phys.Vec3.atCenterOf(targetPos), extracted);
                if (!level.addFreshEntity(item)) {
                    ItemStack remainder = ItemHandlerHelper.insertItemStacked(crane.buffer, extracted, false);
                    if (!remainder.isEmpty())
                        net.minecraft.world.level.block.Block.popResource(level, pos, remainder);
                }
                break;
            }
        }
    }
}
