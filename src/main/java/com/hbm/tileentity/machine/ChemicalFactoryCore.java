package com.hbm.tileentity.machine;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.api.energy.IBatteryItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

/** Серверное состояние четырёх линий; сетевые порты принадлежат TileEntity. */
public final class ChemicalFactoryCore {
    public static final long MIN_POWER = 1_000_000;
    public static final int COOLANT_PER_TICK = 100;
    public long power;
    public long maxPower = MIN_POWER;
    public final FluidTankHBM water = new FluidTankHBM(Fluids.WATER.get(), 4000);
    public final FluidTankHBM lps = new FluidTankHBM(Fluids.SPENTSTEAM.get(), 4000);
    public final UpgradeManagerNT upgrades = new UpgradeManagerNT();
    public final ChemicalFactoryLine[] lines = new ChemicalFactoryLine[4];
    public final ItemStackHandler inventory;
    private final Runnable changed;

    public ChemicalFactoryCore(Runnable changed) {
        this.changed = changed;
        inventory = new ItemStackHandler(32) {
            @Override protected void onContentsChanged(int slot) { changed.run(); }
            @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                if (slot == 0) return stack.getItem() instanceof IBatteryItem;
                if (slot < 4) return stack.getItem() instanceof ItemMachineUpgrade upgrade
                        && (upgrade.type == ItemMachineUpgrade.UpgradeType.SPEED
                        || upgrade.type == ItemMachineUpgrade.UpgradeType.POWER
                        || upgrade.type == ItemMachineUpgrade.UpgradeType.OVERDRIVE);
                int local = (slot - 4) % 7;
                if (local == 0) return stack.getItem() instanceof ItemBlueprints;
                return local < 4;
            }
        };
        for (int i = 0; i < lines.length; i++) lines[i] = new ChemicalFactoryLine(i, inventory, changed);
    }

    public boolean canCool() {
        return water.getFill() >= COOLANT_PER_TICK
                && lps.getFill() <= lps.getMaxFill() - COOLANT_PER_TICK;
    }

    public void prepare() {
        long desired = 0;
        for (var line : lines) {
            line.prepareTanks();
            var recipe = line.getRecipe();
            if (recipe != null) desired += recipe.power * 100L;
        }
        long capacity = Math.max(power, Math.max(MIN_POWER, desired));
        if (capacity != maxPower) { maxPower = capacity; changed.run(); }
        long charged = com.hbm.util.Library.chargeTEFromItems(inventory, 0, power, maxPower);
        if (charged != power) { power = charged; changed.run(); }
    }

    /** Вызывается после обновления апгрейдов и сетевых подключений. */
    public void process() {
        int speed = Math.min(3, upgrades.getLevel(ItemMachineUpgrade.UpgradeType.SPEED));
        int efficiency = Math.min(3, upgrades.getLevel(ItemMachineUpgrade.UpgradeType.POWER));
        int overdrive = Math.min(3, upgrades.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE));
        double speedFactor = 2D * (1D + speed / 3D + overdrive);
        double powerFactor = 2D * (1D - efficiency * 0.25D + speed + overdrive * 10D / 3D);
        for (var line : lines) {
            boolean wasActive = line.didProcess;
            int oldStatus = line.status;
            power = line.process(power, speedFactor, powerFactor, canCool());
            if (line.didProcess) {
                water.setFill(water.getFill() - COOLANT_PER_TICK);
                lps.setFill(lps.getFill() + COOLANT_PER_TICK);
                changed.run();
            } else if (wasActive || oldStatus != line.status) changed.run();
        }
        shareFluids();
    }

    /** Внутренний обмен: до 50 mB на пару совместимых резервуаров за тик. */
    private void shareFluids() {
        for (var receiver : lines) for (var in : receiver.inputTanks) {
            if (in.getTankType() == Fluids.NONE.get()) continue;
            for (var sender : lines) for (var out : sender.outputTanks) {
                if (out.getTankType() != in.getTankType() || out.getPressure() != in.getPressure()) continue;
                int moved = Math.min(50, Math.min(in.getMaxFill() - in.getFill(), out.getFill()));
                if (moved > 0) {
                    in.setFill(in.getFill() + moved);
                    out.setFill(out.getFill() - moved);
                    changed.run();
                }
            }
        }
    }

    public boolean isActive() {
        for (var line : lines) if (line.didProcess) return true;
        return false;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put("inventory", inventory.serializeNBT());
        tag.putLong("power", power);
        tag.putLong("maxPower", maxPower);
        water.writeToNBT(tag, "water");
        lps.writeToNBT(tag, "lps");
        for (int i = 0; i < lines.length; i++) tag.put("line" + i, lines[i].save());
        return tag;
    }

    public void load(CompoundTag tag) {
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
        power = Math.max(0, tag.getLong("power"));
        maxPower = Math.max(power, Math.max(MIN_POWER, tag.getLong("maxPower")));
        if (tag.contains("water_fill")) water.readFromNBT(tag, "water");
        if (tag.contains("lps_fill")) lps.readFromNBT(tag, "lps");
        for (int i = 0; i < lines.length; i++) if (tag.contains("line" + i)) lines[i].load(tag.getCompound("line" + i));
    }
}
