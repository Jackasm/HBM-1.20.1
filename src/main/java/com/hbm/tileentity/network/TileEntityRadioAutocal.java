package com.hbm.tileentity.network;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.module.IParse.EnumStatementReturn;
import com.hbm.module.IParse.ParseContext;
import com.hbm.module.ParseMSES1Ext1;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Locale;

public final class TileEntityRadioAutocal extends TileEntityLoadedBase implements IControlReceiver, IRORInteractive {
    public static final int MAX_SOURCE = 8192;
    private static final ParseMSES1Ext1 PARSER = new ParseMSES1Ext1();
    private final String[] history = {"", "", "", "", "", ""};
    private String[] script = {};
    private ParseContext ctx;
    private boolean running, paused, ignore, auto, sourceChanged;

    public TileEntityRadioAutocal(BlockPos pos, BlockState state) {
        super(ModTileEntity.RADIO_AUTOCAL.get(), pos, state);
    }

    public String source() { return String.join("\n", script); }
    public String message(int line) { return history[line]; }
    public boolean running() { return running; }
    public boolean paused() { return paused; }
    public boolean ignoreErrors() { return ignore; }
    public boolean autoReboot() { return auto; }

    public static boolean valid(String text) {
        return text.length() <= MAX_SOURCE && text.chars().filter(c -> c == '\n').count() < 512
                && !text.contains("\r") && text.lines().allMatch(line -> line.length() <= 512);
    }

    private ParseContext context() {
        if (ctx == null) ctx = new ParseContext(level);
        ctx.world = level;
        return ctx;
    }

    private void log(String message) {
        System.arraycopy(history, 2, history, 1, history.length - 2);
        history[history.length - 1] = message;
    }

    private void stop(String reason) {
        running = paused = false;
        context().turnOff();
        log(reason);
    }

    public void tick() {
        if (!running && auto) running = true;
        if (!running || paused) return;
        ParseContext state = context();
        // Labels and comments cost no clock cycles, but still count toward the per-tick limit.
        for (int steps = 0, cycles = 0; running && steps < 100 && cycles < state.clockSpeed; steps++) {
            if (state.current < 0 || state.current >= script.length) {
                stop("Program has terminated");
                break;
            }
            int index = state.current++;
            String line = script[index];
            try {
                var result = PARSER.eval(state, line);
                if (result == EnumStatementReturn.SKIP) continue;
                cycles++;
                log(index + ": " + line);
                history[0] = "Buffer: " + state.readBuffer();
                if (result == EnumStatementReturn.END_TICK) break;
                if (result == EnumStatementReturn.SHUTDOWN) stop("Program requested shutdown");
                if (result.error) {
                    if (ignore) state.variables.putString("last_error", result.name().toLowerCase(Locale.ROOT));
                    else stop(result.name());
                }
            } catch (RuntimeException ex) {
                stop("Evaluation unsuccessful");
            }
        }
        if (!running || level.getGameTime() % 5 == 0) sync();
        else setChanged();
    }

    @Override public boolean hasPermission(Player player) {
        return player.level() == level && player.distanceToSqr(worldPosition.getX() + .5,
                worldPosition.getY() + 1, worldPosition.getZ() + .5) <= 225;
    }

    @Override public void receiveControl(CompoundTag data) {
        if (data.size() != 1) return;
        if (data.contains("payload", 8)) {
            String text = data.getString("payload").replace("\r\n", "\n");
            if (!valid(text)) return;
            if (running) stop("Script has changed");
            script = text.lines().map(String::trim).toArray(String[]::new);
            ctx = new ParseContext(level);
            for (int i = 0; i < script.length; i++) PARSER.generateJumpPoints(ctx, script[i], i);
            sourceChanged = true;
        } else if (data.getBoolean("on")) {
            if (paused) paused = false;
            else if (running) stop("User requested shutdown");
            else running = true;
        } else if (data.getBoolean("ignore")) ignore = !ignore;
        else if (data.getBoolean("auto")) auto = !auto;
        else return;
        sync();
    }

    @Override public String[] getFunctionInfo() {
        return new String[]{"FUN:enable", "FUN:disable", "FUN:suspend", "FUN:resume"};
    }

    @Override public String runRORFunction(String name, String[] params) {
        switch (name) {
            case "FUN:enable" -> running = true;
            case "FUN:disable" -> stop("RoR requested shutdown");
            case "FUN:suspend" -> paused = running;
            case "FUN:resume" -> paused = false;
            default -> { return null; }
        }
        sync();
        return null;
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    private CompoundTag status(boolean includeSource) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("isOn", running);
        tag.putBoolean("suspended", paused);
        tag.putBoolean("autoReboot", auto);
        tag.putBoolean("ignoreError", ignore);
        if (includeSource) tag.putString("source", source());
        for (int i = 0; i < history.length; i++) tag.putString("log" + i, history[i]);
        return tag;
    }

    @Override public CompoundTag getUpdateTag() { return status(true); }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        var packet = ClientboundBlockEntityDataPacket.create(this, tile -> status(sourceChanged));
        sourceChanged = false;
        return packet;
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.merge(status(true));
        if (ctx != null) ctx.writeToNBT(tag);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        running = tag.getBoolean("isOn");
        paused = tag.getBoolean("suspended");
        auto = tag.getBoolean("autoReboot");
        ignore = tag.getBoolean("ignoreError");
        if (tag.contains("source")) script = tag.getString("source").lines().toArray(String[]::new);
        for (int i = 0; i < history.length; i++) history[i] = tag.getString("log" + i);
        if (tag.contains("current")) {
            ctx = new ParseContext(level);
            ctx.readFromNBT(tag, script, PARSER);
        }
    }

    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).expandTowards(0, 1, 0); }
}
