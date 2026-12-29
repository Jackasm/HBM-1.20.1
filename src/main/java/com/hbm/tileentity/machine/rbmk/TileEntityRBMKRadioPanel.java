package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKMiniPanel;
import com.hbm.blocks.machine.rbmk.RBMKMiniPanel.Kind;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerRadioTorch;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.RTTYSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.Locale;

public final class TileEntityRBMKRadioPanel extends BlockEntity implements IControlReceiver, MenuProvider {
    public static final int GRAPH_SAMPLES = 30;
    public static final int DISPLAY_DIGITS = 7;
    public static final int MAX_LABEL = 24;
    public static final int MAX_CHANNEL = 15;
    public static final int MAX_COMMAND = 64;
    private static final int[] KEY_COLORS = {0xFF0000, 0xFFFF00, 0x0080FF, 0x00FF00};
    private final Unit[] units;

    public TileEntityRBMKRadioPanel(BlockPos pos, BlockState state) {
        super(ModTileEntity.RBMK_RADIO_PANEL.get(), pos, state);
        units = new Unit[kind().count];
        for (int i = 0; i < units.length; i++) {
            int color = switch (kind()) {
                case KEYPAD -> KEY_COLORS[i];
                case NUMITRON -> 0xFF9B43;
                case GRAPH -> 0x00FF00;
                case INDICATOR -> i % 2 == 0 ? 0xFF0000 : 0xFFFF00;
                default -> 0xAAAAAA;
            };
            units[i] = new Unit(new Settings(false, false, color, "", "", "", "", 0, 100),
                    kind() == Kind.GRAPH ? new long[GRAPH_SAMPLES] : new long[0]);
        }
    }

    public Kind kind() { return ((RBMKMiniPanel) getBlockState().getBlock()).kind(); }
    public Settings settings(int index) { return units[index].settings; }
    public int progress(int index) { return units[index].progress; }
    public boolean lit(int index) { return units[index].state; }
    public long reading(int index) { return units[index].reading; }
    public long sample(int index, int sample) { return units[index].history[sample]; }

    public long graphMinimum(int index) {
        Unit unit = units[index];
        return unit.settings.options.autoMin ? Arrays.stream(unit.history).min().orElse(0) : unit.settings.min;
    }

    public long graphMaximum(int index) {
        Unit unit = units[index];
        return unit.settings.options.autoMax ? Arrays.stream(unit.history).max().orElse(0) : unit.settings.max;
    }

    public double needleFraction(int index) {
        Settings settings = units[index].settings;
        return fraction(reading(index), settings.min, settings.max);
    }

    public static double fraction(long value, long min, long max) {
        if (min == max) return 0;
        if (min < max) {
            if (value <= min) return 0;
            if (value >= max) return 1;
        } else {
            if (value >= min) return 0;
            if (value <= max) return 1;
        }
        try {
            return (double) Math.subtractExact(value, min) / Math.subtractExact(max, min);
        } catch (ArithmeticException ignored) {
            return ((double) value - min) / ((double) max - min);
        }
    }

    public String displayText(int index) {
        Unit unit = units[index];
        var options = unit.settings.options;
        long value = unit.reading;
        String raw = options.compact ? compactNumber(value) : Long.toString(Math.max(-999_999L, Math.min(value, 9_999_999L)));
        if (raw.startsWith("-") && options.leadingZeroes) {
            raw = "-" + "0".repeat(DISPLAY_DIGITS - raw.length()) + raw.substring(1);
        } else {
            raw = (options.leadingZeroes ? "0" : " ").repeat(DISPLAY_DIGITS - raw.length()) + raw;
        }
        var masked = new StringBuilder(raw);
        for (int digit = 0; digit < DISPLAY_DIGITS; digit++) {
            if ((options.digitMask & (0x40 >> digit)) == 0) masked.setCharAt(digit, ' ');
        }
        return masked.toString();
    }

    private static String compactNumber(long value) {
        if (value >= -999_999 && value <= 9_999_999) return Long.toString(value);
        String[] units = {"k", "M", "G", "T", "P", "E"};
        double magnitude = value;
        int order = -1;
        while (Math.abs(magnitude) >= 1000 && order < units.length - 1) {
            magnitude /= 1000;
            order++;
        }
        String formatted = String.format(Locale.ROOT, "%.1f%s", magnitude, units[order]);
        return formatted.length() <= DISPLAY_DIGITS ? formatted
                : String.format(Locale.ROOT, "%.0f%s", magnitude, units[order]);
    }

    public void activate(int index) {
        if (level == null || level.isClientSide || index < 0 || index >= units.length) return;
        Unit unit = units[index];
        if (!unit.settings.active) return;

        if (kind() == Kind.KEYPAD) {
            if (unit.settings.polling) {
                unit.state = !unit.state;
            } else {
                send(unit, unit.settings.on);
                unit.state = true;
                unit.progress = 7;
            }
        } else if (kind() == Kind.LEVER) {
            unit.state = !unit.state;
        } else {
            return;
        }
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1, unit.state ? 1F : 0.75F);
        sync();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityRBMKRadioPanel panel) {
        if (panel.kind() == Kind.GRAPH && level.getGameTime() % 10 != 0) return;
        boolean changed = false;
        for (Unit unit : panel.units) {
            if (!unit.settings.active) continue;
            changed |= switch (panel.kind()) {
                case KEYPAD -> panel.tickKey(unit);
                case LEVER -> panel.tickLever(unit);
                case INDICATOR, GAUGE, NUMITRON, GRAPH -> panel.tickReceiver(unit);
                default -> false;
            };
        }
        if (changed) panel.sync();
    }

    private boolean tickKey(Unit unit) {
        if (!unit.state) return false;
        if (unit.settings.polling) {
            send(unit, unit.settings.on);
        } else if (unit.progress > 0 && --unit.progress == 0) {
            unit.state = false;
            return true;
        }
        return false;
    }

    private boolean tickLever(Unit unit) {
        int target = unit.state ? 10 : 0;
        String command = unit.state ? unit.settings.on : unit.settings.off;
        if (unit.progress == target) {
            if (unit.settings.polling) send(unit, command);
            return false;
        }
        unit.progress += Integer.signum(target - unit.progress);
        if (unit.progress == target && !unit.settings.polling) send(unit, command);
        return true;
    }

    private boolean tickReceiver(Unit unit) {
        if (unit.settings.channel.isEmpty()) return false;
        var message = RTTYSystem.listen(level, unit.settings.channel);
        boolean fresh = message != null && message.timeStamp >= level.getGameTime() - 1;
        if (!fresh && !unit.settings.polling) return false;
        long value = 0;
        if (fresh && message.signal != null) {
            try { value = Long.parseLong(message.signal.toString()); }
            catch (NumberFormatException ignored) {}
        }
        if (kind() == Kind.GRAPH) {
            System.arraycopy(unit.history, 1, unit.history, 0, GRAPH_SAMPLES - 1);
            unit.history[GRAPH_SAMPLES - 1] = value;
            return true;
        }
        if (kind() != Kind.INDICATOR) {
            boolean changed = unit.reading != value;
            unit.reading = value;
            return changed;
        }
        long min = unit.settings.min;
        long max = unit.settings.max;
        boolean next = min <= max ? value >= min && value <= max : value < max || value > min;
        boolean changed = next != unit.state;
        unit.state = next;
        return changed;
    }

    private void send(Unit unit, String command) {
        if (!unit.settings.channel.isEmpty() && !command.isEmpty()) {
            RTTYSystem.broadcast(level, unit.settings.channel, command);
        }
    }

    @Override
    public boolean hasPermission(Player player) {
        return level != null && level == player.level()
                && player.containerMenu instanceof ContainerRadioTorch menu && menu.getBE() == this && menu.stillValid(player);
    }

    @Override
    public void receiveControl(CompoundTag data) {
        if (level == null || level.isClientSide || !data.contains("index", Tag.TAG_INT)) return;
        int index = data.getInt("index");
        if (index < 0 || index >= units.length || !data.contains("settings", Tag.TAG_COMPOUND)) return;
        Unit unit = units[index];
        Settings settings = Settings.read(data.getCompound("settings"));
        if (!settings.active || settings.polling != unit.settings.polling && kind() == Kind.KEYPAD) {
            unit.state = false;
            unit.progress = 0;
        }
        unit.settings = settings;
        sync();
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public ContainerRadioTorch createMenu(int id, Inventory inventory, Player player) {
        return new ContainerRadioTorch(id, inventory, this);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ListTag list = tag.getList("units", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(list.size(), units.length); i++) {
            CompoundTag entry = list.getCompound(i);
            units[i].settings = Settings.read(entry);
            units[i].state = entry.getBoolean("state");
            units[i].reading = entry.getLong("reading");
            long[] history = entry.getLongArray("history");
            if (history.length == units[i].history.length) units[i].history = history;
            units[i].progress = Mth.clamp(entry.getInt("progress"), 0, kind() == Kind.KEYPAD ? 7 : 10);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (Unit unit : units) {
            CompoundTag entry = unit.settings.save();
            entry.putBoolean("state", unit.state);
            if (unit.reading != 0) entry.putLong("reading", unit.reading);
            if (unit.history.length != 0) entry.putLongArray("history", unit.history.clone());
            entry.putInt("progress", unit.progress);
            list.add(entry);
        }
        tag.put("units", list);
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    private static final class Unit {
        private Settings settings;
        private boolean state;
        private int progress;
        private long reading;
        private long[] history;

        private Unit(Settings settings, long[] history) {
            this.settings = settings;
            this.history = history;
        }
    }

    public record Settings(boolean active, boolean polling, int color, String label, String channel,
                           String on, String off, long min, long max, DisplayOptions options) {
        public Settings(boolean active, boolean polling, int color, String label, String channel,
                        String on, String off, long min, long max) {
            this(active, polling, color, label, channel, on, off, min, max, DisplayOptions.DEFAULT);
        }

        private static Settings read(CompoundTag data) {
            return new Settings(data.getBoolean("active"), data.getBoolean("polling"),
                    Mth.clamp(data.getInt("color"), 0, 0xFFFFFF),
                    trim(data.getString("label"), MAX_LABEL), trim(data.getString("channel"), MAX_CHANNEL),
                    trim(data.getString("on"), MAX_COMMAND), trim(data.getString("off"), MAX_COMMAND),
                    data.getLong("min"), data.getLong("max"), DisplayOptions.read(data));
        }

        private static String trim(String value, int limit) {
            return value.substring(0, Math.min(value.length(), limit));
        }

        public CompoundTag save() {
            CompoundTag data = new CompoundTag();
            data.putBoolean("active", active);
            data.putBoolean("polling", polling);
            data.putInt("color", color);
            data.putString("label", label);
            data.putString("channel", channel);
            data.putString("on", on);
            data.putString("off", off);
            data.putLong("min", min);
            data.putLong("max", max);
            options.write(data);
            return data;
        }
    }

    public record DisplayOptions(boolean autoMin, boolean autoMax, boolean leadingZeroes, boolean compact, int digitMask) {
        public static final DisplayOptions DEFAULT = new DisplayOptions(true, true, false, true, 0x7F);

        private static DisplayOptions read(CompoundTag data) {
            if (!data.contains("digitMask", Tag.TAG_INT)) return DEFAULT;
            return new DisplayOptions(data.getBoolean("autoMin"), data.getBoolean("autoMax"),
                    data.getBoolean("leadingZeroes"), data.getBoolean("compact"), data.getInt("digitMask") & 0x7F);
        }

        private void write(CompoundTag data) {
            data.putBoolean("autoMin", autoMin);
            data.putBoolean("autoMax", autoMax);
            data.putBoolean("leadingZeroes", leadingZeroes);
            data.putBoolean("compact", compact);
            data.putInt("digitMask", digitMask);
        }
    }
}