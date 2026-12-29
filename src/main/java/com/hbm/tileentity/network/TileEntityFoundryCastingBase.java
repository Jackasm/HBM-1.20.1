package com.hbm.tileentity.network;

import com.hbm.items.machine.ItemMold;
import com.hbm.inventory.material.Mats.MaterialStack;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class TileEntityFoundryCastingBase extends TileEntityFoundryBase {

    public final ItemStackHandler inventory;
    private LazyOptional<IItemHandler> outputCapability;

    private LazyOptional<IItemHandler> createOutputCapability() {
        return LazyOptional.of(() -> new RangedWrapper(inventory, 1, 2) {
            @Override
            public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                return stack;
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return false;
            }
        });
    }
    private static final int COOLING_TICKS = 200;
    private static final int TICKS_PER_SECOND = 20;
    private int cooloff = COOLING_TICKS;

    public int getCoolingSeconds() {
        return (cooloff + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
    }

    public TileEntityFoundryCastingBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, 2);
    }

    protected TileEntityFoundryCastingBase(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        inventory = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        outputCapability = createOutputCapability();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityFoundryCastingBase te) {
        TileEntityFoundryBase.serverTick(level, pos, state, te);

        if (te.amount > te.getCapacity()) te.amount = te.getCapacity();
        if (te.amount == 0) te.type = null;

        ItemMold.MoldType mold = te.getInstalledMold();
        ItemStack outSlot = te.inventory.getStackInSlot(1);
        if (mold != null && te.amount == te.getCapacity() && outSlot.isEmpty()) {
            te.cooloff--;
            if (te.cooloff <= 0) {
                te.amount = 0;
                ItemStack out = mold.getOutput(te.type);
                if (out != null) te.inventory.setStackInSlot(1, out.copy());
                te.cooloff = COOLING_TICKS;
                te.setChanged();
                te.networkPackNT(20);
                level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.0F);
            } else if (te.cooloff % TICKS_PER_SECOND == 0) {
                te.setChanged();
                te.networkPackNT(20);
            }
        } else if (te.cooloff != COOLING_TICKS) {
            te.cooloff = COOLING_TICKS;
            te.setChanged();
        }
    }

    public ItemMold.MoldType getInstalledMold() {
        ItemStack stack = inventory.getStackInSlot(0);
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemMold itemMold)) return null;
        return itemMold.getMoldType();
    }

    @Override
    public int getCapacity() {
        ItemMold.MoldType mold = this.getInstalledMold();
        return mold == null ? 0 : mold.getCost();
    }

    @Override
    public boolean standardCheck(Level level, BlockPos pos, MaterialStack stack, Direction side) {
        boolean superCheck = super.standardCheck(level, pos, stack, side);
        ItemMold.MoldType mold = this.getInstalledMold();

        if (!superCheck) return false;
        if (!inventory.getStackInSlot(1).isEmpty()) return false;
        if (mold == null) return false;
        return mold.getOutput(stack.material) != null;
    }

    public abstract int getMoldSize();

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        inventory.deserializeNBT(nbt.getCompound("inventory"));
        int savedCooloff = nbt.getInt("cooloff");
        cooloff = savedCooloff > 0 ? Math.min(savedCooloff, COOLING_TICKS) : COOLING_TICKS;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("inventory", inventory.serializeNBT());
        nbt.putInt("cooloff", cooloff);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return outputCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        outputCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        outputCapability = createOutputCapability();
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            buf.writeBoolean(!stack.isEmpty());
            if (!stack.isEmpty()) {
                CompoundTag tag = stack.save(new CompoundTag());
                byte[] bytes = tag.toString().getBytes();
                buf.writeInt(bytes.length);
                buf.writeBytes(bytes);
            }
        }
        buf.writeInt(cooloff);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (buf.readBoolean()) {
                int length = buf.readInt();
                byte[] bytes = new byte[length];
                buf.readBytes(bytes);
                try {
                    CompoundTag tag = net.minecraft.nbt.TagParser.parseTag(new String(bytes));
                    inventory.setStackInSlot(i, ItemStack.of(tag));
                } catch (Exception e) {
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }
            } else {
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        cooloff = buf.readInt();
    }
}