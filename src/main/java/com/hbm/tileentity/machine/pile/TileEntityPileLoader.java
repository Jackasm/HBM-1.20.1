package com.hbm.tileentity.machine.pile;

import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.machine.pile.PileChannelType;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.sound.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import java.util.List;
import java.util.ArrayList;

/** Однослотовый загрузчик с циклом выдвижения и втягивания поршня. */
public class TileEntityPileLoader extends TileEntityPileDeviceBase implements IRORValueProvider {
    public static final int TRAVEL_TICKS = 7;
    public int stroke, lastStroke;
    private float renderStroke, lastRenderStroke;
    private int interpolationTicks;
    private ItemStack visibleRod = ItemStack.EMPTY;
    private int delay;
    private boolean loading, wasRedstone;
    private ItemStack lastRod = ItemStack.EMPTY;
    private List<ItemStack> channelRods = List.of();
    private double channelTemp, depletion;
    private int loadedRods, channelCapacity;
    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof ItemPileRodMK2;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> inventory);

    public TileEntityPileLoader(BlockPos pos, BlockState state) {
        super(ModTileEntity.PILE_MK2_LOADER.get(), pos, state);
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); itemCap = LazyOptional.of(() -> inventory); }

    public void interact(Player player, InteractionHand hand) {
        if (loading || stroke != 0 || delay > 0) return;
        ItemStack held = player.getItemInHand(hand);
        if (inventory.getStackInSlot(0).isEmpty() && held.getItem() instanceof ItemPileRodMK2) {
            ItemStack one = held.copy();
            one.setCount(1);
            if (inventory.insertItem(0, one, false).isEmpty()) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, worldPosition, ModSounds.UPGRADE_PLUG.get(), SoundSource.BLOCKS, 1F, 1F);
            }
        } else {
            if (connect(PileChannelType.FUEL) == null) {
                player.displayClientMessage(Component.translatable("hbm.pile.error.channel"), true);
                return;
            }
            loading = true;
            setChanged();
        }
    }

    public void dropStoredRod() {
        if (level == null || level.isClientSide) return;
        ItemStack stack = inventory.getStackInSlot(0);
        inventory.setStackInSlot(0, ItemStack.EMPTY);
        if (!stack.isEmpty()) Block.popResource(level, worldPosition, stack);
    }

    @Override public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            lastStroke = (int) renderStroke;
            lastRenderStroke = renderStroke;
            if (interpolationTicks > 0) renderStroke += (stroke - renderStroke) / interpolationTicks--;
            else renderStroke = stroke;
            return;
        }
        Connection connection = connect(PileChannelType.FUEL);
        lastRod = connection == null ? ItemStack.EMPTY : connection.channel().lastRod();
        channelTemp = connection == null ? 0 : connection.channel().heat();
        loadedRods = connection == null ? 0 : connection.channel().loadedRodCount();
        channelCapacity = connection == null ? 0 : connection.channel().path().length();
        channelRods = connection == null ? List.of() : connection.channel().rodSnapshot();
        depletion = ItemPileRodMK2.getDepletionPercent(lastRod);
        boolean powered = redstone();
        if (powered && !wasRedstone && delay == 0 && stroke == 0) loading = true;
        if (powered != wasRedstone) { wasRedstone = powered; setChanged(); }

        if (delay > 0) {
            delay--;
            setChanged();
        } else if (loading) {
            if (stroke == 0)
                level.playSound(null, worldPosition, ModSounds.RELOAD_BOLT_OPEN.get(),
                        SoundSource.BLOCKS, getVolume(1F), 1F);
            if (++stroke >= TRAVEL_TICKS) {
                stroke = TRAVEL_TICKS;
                loading = false;
                delay = 5;
            }
            setChanged();
        } else if (stroke > 0) {
            if (stroke == TRAVEL_TICKS) {
                level.playSound(null, worldPosition, ModSounds.RELOAD_BOLT_OPEN.get(),
                        SoundSource.BLOCKS, getVolume(1F), 0.75F);
                if (connection != null
                        && connection.core().insertRod(connection.channel(), inventory.getStackInSlot(0)))
                    inventory.setStackInSlot(0, ItemStack.EMPTY);
            }
            stroke--;
            setChanged();
        }
        networkPackNT(35);
    }

    public float getPistonProgress(float partialTick) {
        return Mth.lerp(partialTick, lastRenderStroke, renderStroke) / TRAVEL_TICKS;
    }

    public ItemStack getVisibleRod() { return level != null && level.isClientSide
            ? visibleRod.copy() : inventory.getStackInSlot(0).copy(); }
    public List<ItemStack> getChannelRods() { return channelRods.stream().map(ItemStack::copy).toList(); }
    public ItemStack getLastRod() { return lastRod.copy(); }
    public int getLoadedRods() { return loadedRods; }
    public int getChannelCapacity() { return channelCapacity; }
    public double getChannelTemp() { return channelTemp; }
    public double getDepletion() { return depletion; }

    private static void writeRod(ByteBuf buf, ItemStack stack) {
        buf.writeInt(stack.isEmpty() ? -1 : Item.getId(stack.getItem()));
        if (!stack.isEmpty()) buf.writeDouble(ItemPileRodMK2.getDepletion(stack));
    }

    private static ItemStack readRod(ByteBuf buf) {
        int id = buf.readInt();
        if (id < 0) return ItemStack.EMPTY;
        Item item = Item.byId(id);
        double value = buf.readDouble();
        if (!(item instanceof ItemPileRodMK2)) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(item);
        if (Double.isFinite(value) && value > 0) stack.getOrCreateTag().putDouble(ItemPileRodMK2.KEY_NBT_DEPLETION, value);
        return stack;
    }

    @Override public String[] getFunctionInfo() {
        return new String[]{"VAL:meta", "VAL:depletion", "VAL:deppercent", "VAL:lifetime", "VAL:temp"};
    }

    @Override public String provideRORValue(String name) {
        ItemPileRodMK2.Kind kind = lastRod.getItem() instanceof ItemPileRodMK2 rod ? rod.getKind() : null;
        return switch (name) {
            case "VAL:meta" -> kind == null ? "-1" : Integer.toString(kind.ordinal());
            case "VAL:depletion", "VAL:deppercent" -> Long.toString(Math.round(depletion));
            case "VAL:lifetime" -> kind == null ? "0" : Long.toString(Math.round(kind.lifetime));
            case "VAL:temp" -> Long.toString(Math.round(channelTemp));
            default -> null;
        };
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeInt(stroke);
        buf.writeInt(loadedRods);
        buf.writeInt(channelCapacity);
        buf.writeDouble(channelTemp);
        buf.writeDouble(depletion);
        writeRod(buf, inventory.getStackInSlot(0));
        writeRod(buf, lastRod);
        buf.writeInt(channelRods.size());
        for (ItemStack rod : channelRods) writeRod(buf, rod);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        int next = Mth.clamp(buf.readInt(), 0, TRAVEL_TICKS);
        loadedRods = buf.readInt();
        channelCapacity = buf.readInt();
        if (next != stroke) interpolationTicks = 2;
        stroke = next;
        channelTemp = buf.readDouble();
        depletion = buf.readDouble();
        visibleRod = readRod(buf);
        lastRod = readRod(buf);
        int count = Mth.clamp(buf.readInt(), 0, 16);
        List<ItemStack> rods = new ArrayList<>(count);
        for (int i = 0; i < count; i++) rods.add(readRod(buf));
        channelRods = List.copyOf(rods);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Stroke", stroke);
        tag.putInt("Delay", delay);
        tag.putBoolean("Loading", loading);
        tag.putBoolean("WasRedstone", wasRedstone);
        tag.put("Inventory", inventory.serializeNBT());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        stroke = Mth.clamp(tag.getInt("Stroke"), 0, TRAVEL_TICKS);
        delay = Mth.clamp(tag.getInt("Delay"), 0, 5);
        loading = tag.getBoolean("Loading") && stroke < TRAVEL_TICKS;
        wasRedstone = tag.getBoolean("WasRedstone");
        // Handler всегда однослотовый. Не доверяем полю Size из сохранённых данных.
        ItemStack restored = ItemStack.EMPTY;
        ListTag items = tag.getCompound("Inventory").getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            if (item.getInt("Slot") != 0) continue;
            ItemStack candidate = ItemStack.of(item);
            if (!candidate.isEmpty() && candidate.getItem() instanceof ItemPileRodMK2) {
                candidate.setCount(1);
                restored = candidate;
                break;
            }
        }
        inventory.setStackInSlot(0, restored);
    }
}
