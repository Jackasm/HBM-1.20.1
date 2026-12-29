package com.hbm_addons.network.client;

import com.hbm.network.PacketBase;
import com.hbm_addons.client.IntroClientState;
import com.hbm_addons.intro.TerminalState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Только сервер сообщает состояние доставки, устройства и заданий. */
public final class IntroSyncPacket extends PacketBase implements PacketBase.DecodablePacket {
    private int phase;
    private BlockPos landing;
    private TerminalState terminal = TerminalState.NOT_INSTALLED;
    private boolean introSeen, found, furnace, anvil;
    public IntroSyncPacket() {}
    public IntroSyncPacket(int phase, BlockPos landing, TerminalState terminal, boolean introSeen, boolean found, boolean furnace, boolean anvil) {
        this.phase = phase; this.landing = landing; this.terminal = terminal;
        this.introSeen = introSeen; this.found = found; this.furnace = furnace; this.anvil = anvil;
    }
    @Override public PacketBase decode(FriendlyByteBuf b) {
        return new IntroSyncPacket(b.readVarInt(), b.readBoolean() ? b.readBlockPos() : null,
                b.readEnum(TerminalState.class), b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readBoolean());
    }
    @Override public void encode(FriendlyByteBuf b) {
        b.writeVarInt(phase); b.writeBoolean(landing != null); if (landing != null) b.writeBlockPos(landing);
        b.writeEnum(terminal); b.writeBoolean(introSeen); b.writeBoolean(found); b.writeBoolean(furnace); b.writeBoolean(anvil);
    }
    @Override public void process(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> IntroClientState.sync(phase, landing, terminal, introSeen, found, furnace, anvil));
        context.get().setPacketHandled(true);
    }
}
