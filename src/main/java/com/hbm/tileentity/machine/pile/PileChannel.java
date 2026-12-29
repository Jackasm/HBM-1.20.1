package com.hbm.tileentity.machine.pile;

import com.hbm.blocks.machine.pile.PileBounds;
import com.hbm.blocks.machine.pile.PileChannelPath;
import com.hbm.blocks.machine.pile.PileChannelType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import com.hbm.items.machine.ItemPileRodMK2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;

import java.util.Optional;

/** Состояние канала, принадлежащее контроллеру, а не отдельным блокам. */
public final class PileChannel {
    public static final int MAX_AIR = 1000;
    private final PileChannelPath path;
    private final ItemStack[] rods;
    private double heat;
    private double incomingNeutrons;
    private double outgoingNeutrons;
    private int air;
    private double control = 1.0;

    public PileChannel(PileChannelPath path) {
        this.path = path;
        rods = new ItemStack[path.type() == PileChannelType.FUEL ? path.length() : 0];
        Arrays.fill(rods, ItemStack.EMPTY);
    }

    public int loadedRodCount() {
        int count = 0;
        for (ItemStack rod : rods) if (!rod.isEmpty()) count++;
        return count;
    }

    public List<ItemStack> rodSnapshot() {
        return Arrays.stream(rods).map(ItemStack::copy).toList();
    }

    public ItemStack lastRod() {
        return rods.length == 0 ? ItemStack.EMPTY : rods[rods.length - 1].copy();
    }

    // Стержни продвигаются до первого свободного места; полный канал выталкивает последний.
    ItemStack pushRod(ItemStack incoming) {
        ItemStack moving = incoming.copy();
        moving.setCount(1);
        for (int i = 0; i < rods.length && !moving.isEmpty(); i++) {
            ItemStack previous = rods[i];
            rods[i] = moving;
            moving = previous;
        }
        return moving;
    }

    List<ItemStack> drainRods() {
        List<ItemStack> result = new ArrayList<>();
        for (int i = 0; i < rods.length; i++) {
            if (!rods[i].isEmpty()) result.add(rods[i]);
            rods[i] = ItemStack.EMPTY;
        }
        return result;
    }

    /** Один игровой тик реакции. Входной поток целиком относится к предыдущему тику. */
    void react() {
        outgoingNeutrons = 0;
        if (rods.length == 0) return;
        double fluxPerRod = incomingNeutrons / rods.length;
        incomingNeutrons = 0;
        for (int i = 0; i < rods.length; i++) {
            ItemStack stack = rods[i];
            if (!(stack.getItem() instanceof ItemPileRodMK2)) continue;
            double produced = ItemPileRodMK2.getReactivity(stack, fluxPerRod);
            outgoingNeutrons += produced;
            setHeat(heat + produced * ItemPileRodMK2.getHeatPerNeutron(stack));
            rods[i] = ItemPileRodMK2.react(stack, produced);
        }
    }

    public double outgoingNeutrons() { return outgoingNeutrons; }

    void addIncomingNeutrons(double value) {
        setIncomingNeutrons(incomingNeutrons + value);
    }

    public PileChannelPath path() { return path; }
    public double heat() { return heat; }
    public double incomingNeutrons() { return incomingNeutrons; }
    public int air() { return air; }
    public double control() { return control; }

    public void setHeat(double value) { heat = nonNegative(value); }
    public void setIncomingNeutrons(double value) { incomingNeutrons = nonNegative(value); }

    public int acceptAir(int amount) {
        if (path.type() != PileChannelType.VENTILATION) return 0;
        int accepted = Math.min(Math.max(amount, 0), MAX_AIR - air);
        air += accepted;
        return accepted;
    }

    public void consumeAir(int amount) {
        air -= Math.min(Math.max(amount, 0), air);
    }

    public void setControl(double value) {
        if (path.type() == PileChannelType.CONTROL && Double.isFinite(value))
            control = Mth.clamp(value, 0.0, 1.0);
    }

    private static double nonNegative(double value) {
        return Double.isFinite(value) ? Math.max(0, value) : 0;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Entry", path.entry().asLong());
        tag.putString("Direction", path.direction().getName());
        tag.putDouble("Heat", heat);
        tag.putDouble("IncomingNeutrons", incomingNeutrons);
        tag.putInt("Air", air);
        tag.putDouble("Control", control);
        ListTag items = new ListTag();
        for (int i = 0; i < rods.length; i++) {
            if (rods[i].isEmpty()) continue;
            CompoundTag item = rods[i].save(new CompoundTag());
            item.putInt("Slot", i);
            items.add(item);
        }
        tag.put("Rods", items);
        return tag;
    }

    public static Optional<PileChannel> load(PileBounds bounds, CompoundTag tag) {
        if (!tag.contains("Entry", Tag.TAG_LONG) || !tag.contains("Direction", Tag.TAG_STRING))
            return Optional.empty();
        Direction direction = Direction.byName(tag.getString("Direction"));
        if (direction == null) return Optional.empty();
        return PileChannelPath.of(bounds, BlockPos.of(tag.getLong("Entry")), direction).map(path -> {
            PileChannel channel = new PileChannel(path);
            channel.setHeat(tag.getDouble("Heat"));
            channel.setIncomingNeutrons(tag.getDouble("IncomingNeutrons"));
            channel.acceptAir(tag.getInt("Air"));
            if (tag.contains("Control", Tag.TAG_DOUBLE)) channel.setControl(tag.getDouble("Control"));
            ListTag items = tag.getList("Rods", Tag.TAG_COMPOUND);
            for (int i = 0; i < items.size() && i < channel.rods.length; i++) {
                CompoundTag item = items.getCompound(i);
                int slot = item.getInt("Slot");
                ItemStack stack = ItemStack.of(item);
                if (slot >= 0 && slot < channel.rods.length && stack.getItem() instanceof ItemPileRodMK2) {
                    stack.setCount(1);
                    channel.rods[slot] = stack;
                }
            }
            return channel;
        });
    }
}
