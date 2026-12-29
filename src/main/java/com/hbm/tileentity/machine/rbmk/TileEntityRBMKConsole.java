package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerRBMKControl;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.BitSet;
import java.util.Locale;

public final class TileEntityRBMKConsole extends TileEntityLoadedBase implements MenuProvider {
    public static final int GRID_SIZE = 15;
    public static final int CELL_COUNT = GRID_SIZE * GRID_SIZE;
    public static final int GROUP_COUNT = 5;
    @Nullable private BlockPos target;
    private int rotation;
    public static final int SCREEN_COUNT = 6;
    private static final int NO_READING = Integer.MIN_VALUE;
    private int layoutRevision;
    private int[] mapColors = new int[CELL_COUNT * 2];
    private final ScreenType[] screenTypes = new ScreenType[SCREEN_COUNT];
    private final BitSet[] screenCells = new BitSet[SCREEN_COUNT];
    private int[] screenReadings = new int[SCREEN_COUNT];

    public enum ScreenType {
        NONE, COLUMN_TEMP, FUEL_DEPLETION, FUEL_POISON, FUEL_TEMP, ROD_EXTRACTION;

        double sample(TileEntityRBMKColumn column) {
            return switch (this) {
                case NONE -> Double.NaN;
                case COLUMN_TEMP -> column.temperature();
                case FUEL_DEPLETION -> column.hasInstalledFuel() ? 100 * (1 - column.fuelEnrichment()) : Double.NaN;
                case FUEL_POISON -> column.hasInstalledFuel() ? column.fuelPoison() : Double.NaN;
                case FUEL_TEMP -> column.hasInstalledFuel() ? column.fuelCoreHeat() : Double.NaN;
                case ROD_EXTRACTION -> column.kind().isControlChannel() ? column.controlOpening() * 100 : Double.NaN;
            };
        }

        public Component label() {
            return Component.translatable("gui.hbm.rbmk.screen_" + name().toLowerCase(Locale.ROOT));
        }
    }

    public TileEntityRBMKConsole(BlockPos pos, BlockState state) {
        super(ModTileEntity.RBMK_CONSOLE.get(), pos, state);
        Arrays.fill(screenTypes, ScreenType.NONE);
        Arrays.fill(screenReadings, NO_READING);
        Arrays.setAll(screenCells, ignored -> new BitSet(CELL_COUNT));
    }

    public boolean link(BlockPos position) {
        if (level == null || !level.hasChunkAt(position)
                || !(level.getBlockEntity(position) instanceof TileEntityRBMKColumn column)
                || column.kind().isStandalone()) {
            return false;
        }
        target = position.immutable();
        layoutRevision++;
        setChanged();
        refreshMonitors();
        return true;
    }

    public int layoutRevision() { return layoutRevision; }

    public boolean isLinked() {
        return target != null;
    }

    public void rotateGrid() {
        rotation = (rotation + 1) % 4;
        layoutRevision++;
        setChanged();
        refreshMonitors();
    }

    @Nullable
    public TileEntityRBMKColumn columnAt(int index) {
        return columnAt(level, target, rotation, GRID_SIZE, index);
    }

    @Nullable
    static TileEntityRBMKColumn columnAt(@Nullable Level level, @Nullable BlockPos target, int rotation, int size, int index) {
        if (target == null || level == null || index < 0 || index >= size * size) {
            return null;
        }
        int x = index % size - size / 2;
        int z = index / size - size / 2;
        BlockPos pos = switch (rotation) {
            case 1 -> target.offset(-z, 0, x);
            case 2 -> target.offset(-x, 0, -z);
            case 3 -> target.offset(z, 0, -x);
            default -> target.offset(x, 0, z);
        };
        if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof TileEntityRBMKColumn column
                && !column.kind().isStandalone()) {
            return column;
        }
        return null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityRBMKConsole console) {
        if (console.isLinked() && level.getGameTime() % 10 == 0) console.refreshMonitors();
    }

    public int mapBackground(int index) { return mapColors[index * 2]; }
    public int mapIndicator(int index) { return mapColors[index * 2 + 1]; }
    public ScreenType screenType(int index) { return screenTypes[index]; }
    public BitSet screenSelection(int index) { return (BitSet) screenCells[index].clone(); }

    public Component screenText(int index) {
        ScreenType type = screenType(index);
        if (type == ScreenType.NONE) return Component.empty();
        int reading = screenReadings[index];
        String value = reading == NO_READING ? "—" : String.format(Locale.ROOT, "%.1f%s", reading / 10.0,
                type == ScreenType.COLUMN_TEMP || type == ScreenType.FUEL_TEMP ? " °C" : "%");
        return Component.translatable("gui.hbm.rbmk.screen_reading", type.label(), value);
    }

    public void cycleScreen(int index) {
        var types = ScreenType.values();
        screenTypes[index] = types[(screenTypes[index].ordinal() + 1) % types.length];
        setChanged();
        refreshMonitors();
        syncMonitors();
    }

    public void bindScreen(int index, BitSet selected) {
        screenCells[index] = selected.get(0, CELL_COUNT);
        setChanged();
        refreshMonitors();
        syncMonitors();
    }

    private void refreshMonitors() {
        if (level == null || level.isClientSide) return;
        var columns = new TileEntityRBMKColumn[CELL_COUNT];
        int[] nextMap = new int[mapColors.length];
        for (int i = 0; i < CELL_COUNT; i++) {
            columns[i] = columnAt(i);
            TileEntityRBMKDisplay.writeMapCell(nextMap, i, columns[i]);
        }
        int[] nextReadings = new int[SCREEN_COUNT];
        Arrays.fill(nextReadings, NO_READING);
        for (int i = 0; i < SCREEN_COUNT; i++) {
            ScreenType type = screenTypes[i];
            if (type == ScreenType.NONE) continue;
            double sum = 0;
            int samples = 0;
            for (int col = screenCells[i].nextSetBit(0); col >= 0; col = screenCells[i].nextSetBit(col + 1)) {
                if (columns[col] == null) continue;
                double value = type.sample(columns[col]);
                if (!Double.isFinite(value)) continue;
                sum += value;
                samples++;
            }
            if (samples > 0) nextReadings[i] = (int) (sum / samples * 10);
        }
        if (!Arrays.equals(nextMap, mapColors) || !Arrays.equals(nextReadings, screenReadings)) {
            mapColors = nextMap;
            screenReadings = nextReadings;
            syncMonitors();
        }
    }

    private void syncMonitors() {
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = saveWithoutMetadata();
        tag.putIntArray("mapColors", mapColors);
        tag.putIntArray("screenReadings", screenReadings);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    public int readCell(int index) {
        TileEntityRBMKColumn column = columnAt(index);
        if (column == null) {
            return 0;
        }
        int type = switch (column.kind()) {
            case CONTROL, MODERATED_CONTROL, REASIM_CONTROL -> 1;
            case CONTROL_AUTO, REASIM_CONTROL_AUTO -> 2;
            case FUEL, MODERATED_FUEL, REASIM_FUEL, MODERATED_REASIM_FUEL -> 3;
            case BOILER, COOLER, HEATER, OUTGASSER -> 4;
            case STORAGE -> 5;
            default -> column.getBlockState().is(ModBlocks.RBMK_MODERATOR.get()) ? 6 : 7;
        };
        if (type <= 2) {
            return type | (int) Math.round(column.controlOpening() * 100) << 3 | (column.controlGroup() + 1) << 10;
        }
        int heat = Mth.clamp((int) Math.round(column.temperature()), 0, 2047);
        return type | heat << 3;
    }

    public void drive(BitSet selected, int percentage) {
        if (percentage < 0 || percentage > 100) {
            return;
        }
        for (int i = selected.nextSetBit(0); i >= 0 && i < CELL_COUNT; i = selected.nextSetBit(i + 1)) {
            TileEntityRBMKColumn column = columnAt(i);
            if (column != null) {
                column.commandManualControl(percentage);
            }
        }
    }

    public void assignGroup(BitSet selected, int group) {
        if (group < -1 || group >= GROUP_COUNT) {
            return;
        }
        for (int i = selected.nextSetBit(0); i >= 0 && i < CELL_COUNT; i = selected.nextSetBit(i + 1)) {
            TileEntityRBMKColumn column = columnAt(i);
            if (column != null) {
                column.assignControlGroup(group);
            }
        }
    }

    public BitSet group(int group) {
        BitSet selection = new BitSet(CELL_COUNT);
        for (int i = 0; i < CELL_COUNT; i++) {
            TileEntityRBMKColumn column = columnAt(i);
            if (column != null && column.kind().isManualControl()
                    && (group == -2 || column.controlGroup() == group)) {
                selection.set(i);
            }
        }
        return selection;
    }

    public void scram() {
        drive(group(-2), 0);
        if (level != null && !level.isClientSide && isLinked()) {
            level.playSound(null, worldPosition, ModSounds.RBMK_SHUTDOWN.get(), SoundSource.BLOCKS, 1, 1);
        }
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public AbstractContainerMenu createMenu(int window, Inventory inventory, Player player) {
        return new ContainerRBMKControl(window, inventory, this);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        target = tag.contains("target", Tag.TAG_LONG) ? BlockPos.of(tag.getLong("target")) : null;
        rotation = Math.floorMod(tag.getInt("rotation"), 4);
        var screens = tag.getList("monitors", Tag.TAG_COMPOUND);
        var types = ScreenType.values();
        for (int i = 0; i < SCREEN_COUNT; i++) {
            CompoundTag screen = screens.getCompound(i);
            screenTypes[i] = types[Mth.clamp(screen.getInt("type"), 0, types.length - 1)];
            screenCells[i] = BitSet.valueOf(screen.getLongArray("cells")).get(0, CELL_COUNT);
        }
        int[] colors = tag.getIntArray("mapColors");
        if (colors.length == mapColors.length) mapColors = colors;
        int[] readings = tag.getIntArray("screenReadings");
        if (readings.length == screenReadings.length) screenReadings = readings;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        if (target != null) {
            tag.putLong("target", target.asLong());
        }
        tag.putInt("rotation", rotation);
        var screens = new ListTag();
        for (int i = 0; i < SCREEN_COUNT; i++) {
            var screen = new CompoundTag();
            screen.putInt("type", screenTypes[i].ordinal());
            screen.putLongArray("cells", screenCells[i].toLongArray());
            screens.add(screen);
        }
        tag.put("monitors", screens);
    }
}
