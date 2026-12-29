package com.hbm.tileentity.network;

import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerCraneGrabber;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.nbt.CompoundTag;
import com.hbm.blocks.network.BlockConveyor;
import net.minecraft.world.phys.Vec3;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Grabber picks moving conveyor entities from its input and inserts their
 * contents into the adjacent output inventory.
 * Filters are persisted; the original GUI and upgrades are pending.
 */
public class TileEntityCraneGrabber extends TileEntityCraneBase implements MenuProvider, IControlReceiver {
    private long lastGrabbedTick;
    /** Two real upgrade slots: ejector speed and stack size. */
    private final ItemStackHandler upgrades = new ItemStackHandler(2) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return upgradeTier(stack, slot == 0 ? "upgrade_ejector_" : "upgrade_stack_") > 0;
        }
        @Override protected void onContentsChanged(int slot) {
            notifyDirectionChanged();
        }
    };

    public ItemStackHandler upgrades() { return upgrades; }

    private static int upgradeTier(ItemStack stack, String prefix) {
        if (stack.isEmpty()) return 0;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !id.getNamespace().equals("hbm")) return 0;
        String path = id.getPath();
        if (!path.startsWith("upgrade/" + prefix)) return 0;
        String suffix = path.substring(("upgrade/" + prefix).length());
        if (suffix.length() != 1 || suffix.charAt(0) < '1' || suffix.charAt(0) > '3') return 0;
        return suffix.charAt(0) - '0';
    }

    public int ejectorTier() { return upgradeTier(upgrades.getStackInSlot(0), "upgrade_ejector_"); }
    public int stackTier() { return upgradeTier(upgrades.getStackInSlot(1), "upgrade_stack_"); }

    private int transferDelay() {
        return switch (ejectorTier()) { case 1 -> 10; case 2 -> 5; case 3 -> 2; default -> 20; };
    }

    private int transferLimit() {
        return switch (stackTier()) { case 1 -> 4; case 2 -> 16; case 3 -> 64; default -> 1; };
    }
    private final CraneFilterState filters = new CraneFilterState();

    public CraneFilterState filters() { return filters; }

    public void setWhitelist(boolean whitelist) {
        filters.setWhitelist(whitelist);
        notifyDirectionChanged();
    }

    public void setFilter(int slot, ItemStack stack) {
        filters.setFilter(slot, stack);
        notifyDirectionChanged();
    }

    @Override
    public Component getDisplayName() { return Component.translatable("container.craneGrabber"); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ContainerCraneGrabber(id, inventory, this);
    }

    @Override
    public boolean hasPermission(Player player) {
        return level != null && !isRemoved() && player.level() == level
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }

    @Override
    public void receiveControl(CompoundTag data) {
        if (level == null || level.isClientSide) return;
        if (data.contains("whitelist")) setWhitelist(!filters.whitelist());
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

    public TileEntityCraneGrabber(BlockPos pos, BlockState state) {
        super(ModTileEntity.CRANE_GRABBER.get(), pos, state);
    }

    @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("LastGrabbedTick", lastGrabbedTick);
        tag.put("CraneUpgrades", upgrades.serializeNBT());
        filters.save(tag);
    }

    @Override public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        lastGrabbedTick = tag.getLong("LastGrabbedTick");
        if (tag.contains("CraneUpgrades", 10)) upgrades.deserializeNBT(tag.getCompound("CraneUpgrades"));
        filters.load(tag);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityCraneGrabber crane) {
        if (level.isClientSide || level.hasNeighborSignal(pos)
                || level.getGameTime() < crane.lastGrabbedTick + crane.transferDelay()) return;
        BlockPos inputPos = pos.relative(crane.directions().input());
        BlockPos outputPos = pos.relative(crane.directions().output());
        if (!level.hasChunkAt(inputPos) || !level.hasChunkAt(outputPos)) return;
        boolean outputIsBelt = level.getBlockState(outputPos).getBlock() instanceof BlockConveyor;
        var target = outputIsBelt ? null : level.getBlockEntity(outputPos);
        var handler = target == null ? java.util.Optional.<net.minecraftforge.items.IItemHandler>empty()
                : target.getCapability(ForgeCapabilities.ITEM_HANDLER,
                        crane.directions().output().getOpposite()).resolve();
        if (!outputIsBelt && handler.isEmpty()) return;

        // Never spawn a new moving stack into an already occupied destination lane.
        if (outputIsBelt && !level.getEntitiesOfClass(EntityConveyorItem.class,
                new AABB(outputPos).inflate(-0.1875)).isEmpty()) return;

        AABB intake = new AABB(inputPos).inflate(-0.1875);
        for (EntityConveyorItem item : level.getEntitiesOfClass(EntityConveyorItem.class, intake)) {
            if (!item.isAlive() || item.getItem().isEmpty() || !crane.filters.allows(item.getItem())) continue;
            if (outputIsBelt) {
                ItemStack forwarded = item.getItem().copyWithCount(
                        Math.min(crane.transferLimit(), item.getItem().getCount()));
                var moving = new EntityConveyorItem(level, Vec3.atCenterOf(outputPos), forwarded);
                if (!level.addFreshEntity(moving)) continue;
                ItemStack leftover = item.getItem().copy();
                leftover.shrink(forwarded.getCount());
                if (leftover.isEmpty()) item.discard();
                else item.setItem(leftover);
                crane.lastGrabbedTick = level.getGameTime();
                crane.setChanged();
                break;
            }
            ItemStack offered = item.getItem().copyWithCount(Math.min(crane.transferLimit(), item.getItem().getCount()));
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler.get(), offered, false);
            int inserted = offered.getCount() - remainder.getCount();
            if (inserted <= 0) continue;
            ItemStack remaining = item.getItem().copy();
            remaining.shrink(inserted);
            if (remaining.isEmpty()) item.discard();
            else item.setItem(remaining);
            crane.lastGrabbedTick = level.getGameTime();
            crane.setChanged();
            break;
        }
    }
}
