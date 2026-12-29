package com.hbm.tileentity.machine.pwr;

import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_PWRModerator;
import com.hbm.items.machine.PWRFuel;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

/** Игровые показатели и серверный шаг PWR, без обращения к миру. */
public final class PWRProcess {
    public static final long BASE_CAPACITY = 10_000_000L;
    public long coreHeat, hullHeat;
    public double flux, progress;
    public double rodLevel = 100, rodTarget = 100;
    public PWRFuel fuel;
    public int amount;
    public boolean tripped;
    public int displayedRods;
    public long displayedCapacity = BASE_CAPACITY;

    public long capacity(PWRTopology t) { return BASE_CAPACITY + t.sinks() * (BASE_CAPACITY / 20); }
    public boolean overheated(PWRTopology t) { return coreHeat > capacity(t); }

    public void tick(PWRTopology t, ItemStackHandler inventory, FluidTankHBM cold, FluidTankHBM hot) {
        if (tripped || t.rodCount() == 0) return;
        PWRFuel input = PWRFuel.fromStack(inventory.getStackInSlot(0));
        if (input != null && amount < t.rodCount() && (amount == 0 || input == fuel)) {
            fuel = input;
            inventory.extractItem(0, 1, false);
            amount++;
        }

        rodLevel += Mth.clamp(rodTarget - rodLevel, -1D, 1D);
        double multiplier = 1;
        FT_PWRModerator trait = cold.getTankType().getTrait(FT_PWRModerator.class);
        if (cold.getFill() > 0 && trait != null) multiplier = trait.getMultiplier();
        int nextFlux = t.sources() * 20;
        if (fuel != null && amount > 0) {
            double connections = t.connections() + t.controlledConnections() * (1 - rodLevel / 100);
            double ramp = approach(connections, 300);
            double efficiency = connections / 10 * (1 - ramp) + connections / 150 * ramp;
            double output = fuel.output(flux / t.rodCount()) * Math.min(amount, t.rodCount()) * efficiency;

            coreHeat += output * fuel.heatEmission * multiplier;
            nextFlux += output;
            progress += output;
            if (progress >= fuel.yield()) {
                ItemStack spent = fuel.hot();
                ItemStack current = inventory.getStackInSlot(1);
                if (current.isEmpty() || (ItemStack.isSameItemSameTags(current, spent)
                        && current.getCount() < current.getMaxStackSize())) {
                    if (current.isEmpty()) inventory.setStackInSlot(1, spent);
                    else {
                        ItemStack larger = current.copy();
                        larger.grow(1);
                        inventory.setStackInSlot(1, larger);
                    }
                    progress -= fuel.yield();
                    amount--;
                }
                // При заполненном выходе не теряем отработанный игровой предмет.
            }
        }
        if (amount <= 0) {
            amount = 0;
            fuel = null;
        }
        int coolingRods = t.rodCount() + (int) Math.ceil(t.sinks() / 4D);
        double approach = approach((double) t.exchangers() * 5 / coolingRods, 2) / 2;
        long average = (coreHeat + hullHeat) / 2;
        coreHeat -= (coreHeat - average) * approach;
        hullHeat -= (hullHeat - average) * approach;
        cool(t, cold, hot, coolingRods);
        coreHeat *= 0.999;
        hullHeat *= 0.999;
        flux = nextFlux * multiplier;
    }

    private void cool(PWRTopology t, FluidTankHBM cold, FluidTankHBM hot, int rods) {
        FT_Heatable trait = cold.getTankType().getTrait(FT_Heatable.class);
        if (trait == null || trait.getEfficiency(FT_Heatable.HeatingType.PWR) <= 0) return;
        FT_Heatable.HeatingStep step = trait.getFirstStep();
        if (hot.getTankType() != step.typeProduced || step.heatReq <= 0
                || step.amountReq <= 0 || step.amountProduced <= 0) return;
        double efficiency = Math.min(1, (double) t.channels() / rods * 0.1);
        int heat = (int) Math.min(2_000_000_000L, Math.min(hullHeat,
                hullHeat * efficiency * trait.getEfficiency(FT_Heatable.HeatingType.PWR)));
        int cycles = Math.min(heat / step.heatReq, Math.min(cold.getFill() / step.amountReq,
                (hot.getMaxFill() - hot.getFill()) / step.amountProduced));
        if (cycles <= 0) return;
        hullHeat -= (long) step.heatReq * cycles;
        cold.setFill(cold.getFill() - step.amountReq * cycles);
        hot.setFill(hot.getFill() + step.amountProduced * cycles);
    }

    private static double approach(double x, double d) { return 1 - Math.exp(-x / d); }

    public void jettison() {
        fuel = null;
        amount = 0;
        progress = 0;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("CoreHeat", coreHeat);
        tag.putLong("HullHeat", hullHeat);
        tag.putDouble("Flux", flux);
        tag.putDouble("RodLevel", rodLevel);
        tag.putDouble("RodTarget", rodTarget);
        tag.putString("Fuel", fuel == null ? "" : fuel.name());
        tag.putInt("Amount", amount);
        tag.putDouble("Progress", progress);
        tag.putBoolean("Tripped", tripped);
        return tag;
    }
    public void load(CompoundTag tag) {
        coreHeat = Math.max(0, tag.getLong("CoreHeat"));
        hullHeat = Math.max(0, tag.getLong("HullHeat"));
        flux = nonnegative(tag.getDouble("Flux"));
        rodLevel = tag.contains("RodLevel") ? Mth.clamp(nonnegative(tag.getDouble("RodLevel")), 0, 100) : 100;
        rodTarget = tag.contains("RodTarget") ? Mth.clamp(nonnegative(tag.getDouble("RodTarget")), 0, 100) : 100;
        try { fuel = PWRFuel.valueOf(tag.getString("Fuel")); }
        catch (IllegalArgumentException ex) { fuel = null; }
        amount = fuel == null ? 0 : Mth.clamp(tag.getInt("Amount"), 0, PWRStructure.MAX_PARTS);
        progress = nonnegative(tag.getDouble("Progress"));
        tripped = tag.getBoolean("Tripped");
    }
    private static double nonnegative(double value) { return Double.isFinite(value) ? Math.max(0, value) : 0; }

    public void serialize(ByteBuf buf, PWRTopology topology) {
        buf.writeInt(topology == null ? 0 : topology.rodCount());
        buf.writeLong(topology == null ? BASE_CAPACITY : capacity(topology));
        buf.writeLong(coreHeat);
        buf.writeLong(hullHeat);
        buf.writeDouble(flux);
        buf.writeDouble(rodLevel);
        buf.writeDouble(rodTarget);
        buf.writeInt(fuel == null ? -1 : fuel.ordinal());
        buf.writeInt(amount);
        buf.writeDouble(progress);
        buf.writeBoolean(tripped);
    }
    public void deserialize(ByteBuf buf) {
        displayedRods = buf.readInt();
        displayedCapacity = buf.readLong();
        coreHeat = buf.readLong();
        hullHeat = buf.readLong();
        flux = buf.readDouble();
        rodLevel = buf.readDouble();
        rodTarget = buf.readDouble();
        int index = buf.readInt();
        fuel = index >= 0 && index < PWRFuel.values().length ? PWRFuel.values()[index] : null;
        amount = buf.readInt();
        progress = buf.readDouble();
        tripped = buf.readBoolean();
    }
}
