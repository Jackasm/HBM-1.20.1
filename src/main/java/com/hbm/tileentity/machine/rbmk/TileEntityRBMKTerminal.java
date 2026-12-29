package com.hbm.tileentity.machine.rbmk;

import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerRadioTorch;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.network.RTTYSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

public final class TileEntityRBMKTerminal extends BlockEntity implements MenuProvider, IControlReceiver, IRORInteractive {
    public static final int HISTORY_SIZE = 17;
    public static final int MAX_LINE = 128;
    private static final int MAX_CHANNEL = 64;
    private static final String TEXT = "gui.hbm.rbmk.terminal.";
    private final Component[] history = new Component[HISTORY_SIZE];
    private String channel = "";
    private String repeatCommand = "";

    public TileEntityRBMKTerminal(BlockPos pos, BlockState state) {
        super(ModTileEntity.RBMK_TERMINAL.get(), pos, state);
        Arrays.fill(history, Component.empty());
    }

    public Component line(int index) { return history[index]; }
    public String channel() { return channel; }
    public boolean repeating() { return !repeatCommand.isEmpty(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityRBMKTerminal terminal) {
        if (!terminal.channel.isEmpty() && terminal.repeating()) {
            RTTYSystem.broadcast(level, terminal.channel, terminal.repeatCommand);
        }
    }

    private void evaluate(String input) {
        if (input.isBlank()) return;
        push(Component.literal(input));
        int separator = input.indexOf(' ');
        String command = separator < 0 ? input : input.substring(0, separator);
        String argument = separator < 0 ? "" : input.substring(separator + 1);
        switch (command) {
            case "chan" -> {
                channel = limit(argument.strip(), MAX_CHANNEL);
                push(message("set_channel", channel.isEmpty() ? "—" : channel));
            }
            case "start" -> {
                if (argument.isEmpty()) {
                    push(message("missing_argument"));
                } else {
                    repeatCommand = argument;
                    push(message(channel.isEmpty() ? "repeat_pending" : "repeat_on", channel));
                }
            }
            case "stop" -> {
                repeatCommand = "";
                push(message("repeat_off"));
            }
            case "send" -> {
                if (channel.isEmpty()) {
                    push(message("no_channel"));
                } else if (argument.isEmpty()) {
                    push(message("missing_argument"));
                } else {
                    RTTYSystem.broadcast(level, channel, argument);
                    push(message("sent", channel));
                }
            }
            case "clear" -> Arrays.fill(history, Component.empty());
            case "horse" -> push(message("horse"));
            case "selfdestruct" -> {
                level.destroyBlock(worldPosition, false);
                var blast = new ExplosionVNT(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, 5F);
                blast.setEntityProcessor(new EntityProcessorCrossSmooth(1, 50).setupPiercing(5F, 0.5F))
                        .setPlayerProcessor(new PlayerProcessorStandard())
                        .setSFX(new ExplosionEffectWeapon(10, 2.5F, 1F)).explode();
                return;
            }
            default -> push(message("unknown_command"));
        }
        sync();
    }

    private void push(Component line) {
        System.arraycopy(history, 0, history, 1, HISTORY_SIZE - 1);
        history[0] = line;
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
    public boolean hasPermission(Player player) {
        return level != null && level == player.level()
                && player.containerMenu instanceof ContainerRadioTorch menu && menu.getBE() == this && menu.stillValid(player);
    }

    @Override
    public void receiveControl(CompoundTag data) {
        if (level != null && !level.isClientSide && data.contains("cmd", Tag.TAG_STRING)) {
            evaluate(limit(data.getString("cmd"), MAX_LINE));
        }
    }

    @Override
    public String[] getFunctionInfo() {
        return new String[]{PREFIX_FUNCTION + "clear", PREFIX_FUNCTION + "write!text",
                PREFIX_FUNCTION + "set<line#>!text", PREFIX_FUNCTION + "submit!command"};
    }

    @Override
    public String runRORFunction(String name, String[] params) {
        if (level == null || level.isClientSide) return null;
        String argument = limit(String.join(" ", params), MAX_LINE);
        switch (name) {
            case PREFIX_FUNCTION + "clear" -> {
                Arrays.fill(history, Component.empty());
                sync();
            }
            case PREFIX_FUNCTION + "write" -> {
                push(Component.literal(argument));
                sync();
            }
            case PREFIX_FUNCTION + "submit" -> evaluate(argument);
            default -> {
                String prefix = PREFIX_FUNCTION + "set";
                if (name.startsWith(prefix)) {
                    int line = IRORInteractive.parseInt(name.substring(prefix.length()), 1, HISTORY_SIZE) - 1;
                    history[line] = Component.literal(argument);
                    sync();
                }
            }
        }
        return null;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        channel = limit(tag.getString("channel"), MAX_CHANNEL);
        repeatCommand = limit(tag.getString("repeat"), MAX_LINE);
        ListTag lines = tag.getList("history", Tag.TAG_STRING);
        Arrays.fill(history, Component.empty());
        for (int i = 0; i < Math.min(lines.size(), HISTORY_SIZE); i++) {
            try {
                Component line = Component.Serializer.fromJson(lines.getString(i));
                if (line != null) history[i] = line;
            } catch (com.google.gson.JsonParseException ignored) {}
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("channel", channel);
        tag.putString("repeat", repeatCommand);
        var lines = new ListTag();
        for (Component line : history) lines.add(StringTag.valueOf(Component.Serializer.toJson(line)));
        tag.put("history", lines);
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    private static String limit(String value, int characters) {
        int count = Math.min(value.codePointCount(0, value.length()), characters);
        return value.substring(0, value.offsetByCodePoints(0, count));
    }

    private static Component message(String key, Object... args) {
        return Component.translatable(TEXT + key, args);
    }
}