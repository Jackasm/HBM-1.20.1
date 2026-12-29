package com.hbm.inventory.container;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAutomaticControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.BitSet;

public final class ContainerRBMKControl extends AbstractContainerMenu {
    public static final int OPENING = 256;
    public static final int SELECT_GROUP = 400;
    public static final int ASSIGN_GROUP = 410;
    public static final int SELECT_ALL = 420;
    public static final int CLEAR = 421;
    public static final int ROTATE = 422;
    public static final int SCRAM = 423;
    public static final int MONITOR_SELECT = 430;
    public static final int MONITOR_CLOSE = 436;
    public static final int MONITOR_CYCLE = 437;
    public static final int MONITOR_ASSIGN = 438;
    public static final int AUTO_SETTING_STRIDE = 16_384;
    private static final int SELECTED = 1 << 14;

    private final BlockEntity machine;
    private final BitSet selected = new BitSet(TileEntityRBMKConsole.CELL_COUNT);
    private final DataSlot[] values;
    private final DataSlot linked = DataSlot.standalone();
    private final DataSlot monitor = DataSlot.standalone();
    private int layoutRevision;

    public ContainerRBMKControl(int window, Inventory inventory, BlockEntity machine) {
        super(ModContainers.RBMK_CONTROL.get(), window);
        this.machine = machine;
        values = new DataSlot[isAutomatic() ? 5 : TileEntityRBMKConsole.CELL_COUNT];
        for (int i = 0; i < values.length; i++) {
            values[i] = addDataSlot(DataSlot.standalone());
        }
        addDataSlot(linked);
        if (!isAutomatic()) addDataSlot(monitor);
        if (!inventory.player.level().isClientSide) {
            refresh();
        }
    }

    public boolean isAutomatic() { return machine instanceof TileEntityRBMKAutomaticControl; }
    public boolean isLinked() { return linked.get() != 0; }
    public int activeMonitor() { return monitor.get() - 1; }

    public Component monitorText(int index) {
        return machine instanceof TileEntityRBMKConsole console ? console.screenText(index) : Component.empty();
    }
    public int value(int index) { return values[index].get() & (SELECTED - 1); }
    public boolean selected(int index) { return (values[index].get() & SELECTED) != 0; }

    @Override
    public void broadcastChanges() {
        if (machine.getLevel() != null && machine.getLevel().getGameTime() % 10 == 0) {
            refresh();
        }
        super.broadcastChanges();
    }

    private void refresh() {
        if (machine instanceof TileEntityRBMKConsole console) {
            updateRevision(console);
            linked.set(console.isLinked() ? 1 : 0);
            for (int i = 0; i < values.length; i++) {
                values[i].set(console.readCell(i) | (selected.get(i) ? SELECTED : 0));
            }
        } else if (machine instanceof TileEntityRBMKAutomaticControl automatic) {
            for (int i = 0; i < values.length; i++) {
                values[i].set(automatic.setting(i));
            }
        }
    }

    private void updateRevision(TileEntityRBMKConsole console) {
        if (layoutRevision != console.layoutRevision()) {
            selected.clear();
            if (activeMonitor() >= 0) selected.or(console.screenSelection(activeMonitor()));
            layoutRevision = console.layoutRevision();
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int action) {
        if (action < 0 || !stillValid(player) || player.level().isClientSide) {
            return false;
        }
        if (machine instanceof TileEntityRBMKAutomaticControl automatic) {
            boolean changed = automatic.configure(action / AUTO_SETTING_STRIDE, action % AUTO_SETTING_STRIDE);
            if (changed) refresh();
            return changed;
        }
        if (!(machine instanceof TileEntityRBMKConsole console) || !console.isLinked()) {
            return false;
        }
        updateRevision(console);
        if (action >= MONITOR_SELECT && action < MONITOR_CLOSE) {
            int index = action - MONITOR_SELECT;
            monitor.set(index + 1);
            selected.clear();
            selected.or(console.screenSelection(index));
        } else if (action == MONITOR_CLOSE) {
            monitor.set(0);
            selected.clear();
        } else if (action == MONITOR_CYCLE && activeMonitor() >= 0) {
            console.cycleScreen(activeMonitor());
        } else if (action == MONITOR_ASSIGN && activeMonitor() >= 0) {
            console.bindScreen(activeMonitor(), selected);
        } else if (action < TileEntityRBMKConsole.CELL_COUNT) {
            int type = console.readCell(action) & 7;
            if (type == 0 || (activeMonitor() < 0 && type != 1)) return false;
            selected.flip(action);
        } else if (activeMonitor() >= 0 && action == SELECT_ALL) {
            for (int i = 0; i < TileEntityRBMKConsole.CELL_COUNT; i++) {
                if ((console.readCell(i) & 7) != 0) selected.set(i);
            }
        } else if (activeMonitor() >= 0 && action != CLEAR && action != ROTATE && action != SCRAM) {
            return false;
        } else if (action >= OPENING && action <= OPENING + 100) {
            console.drive(selected, action - OPENING);
        } else if (action >= SELECT_GROUP && action < SELECT_GROUP + TileEntityRBMKConsole.GROUP_COUNT) {
            selected.clear();
            selected.or(console.group(action - SELECT_GROUP));
        } else if (action >= ASSIGN_GROUP && action <= ASSIGN_GROUP + TileEntityRBMKConsole.GROUP_COUNT) {
            console.assignGroup(selected, action - ASSIGN_GROUP - 1);
        } else if (action == SELECT_ALL) {
            selected.clear();
            selected.or(console.group(-2));
        } else if (action == CLEAR) {
            selected.clear();
        } else if (action == ROTATE) {
            console.rotateGrid();
        } else if (action == SCRAM) {
            console.scram();
        } else {
            return false;
        }
        refresh();
        return true;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        var pos = machine.getBlockPos();
        return machine.getLevel() == player.level() && !machine.isRemoved()
                && player.level().getBlockEntity(pos) == machine
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 400;
    }

    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) { return ItemStack.EMPTY; }
}
