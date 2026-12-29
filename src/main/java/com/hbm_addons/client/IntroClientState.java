package com.hbm_addons.client;

import com.hbm_addons.intro.TerminalState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Снимок сервера: представления листка/терминала читают одни и те же задания. */
public final class IntroClientState {
    private static int phase;
    private static BlockPos landing;
    private static TerminalState terminal = TerminalState.NOT_INSTALLED;
    private static boolean introSeen, found, furnace, anvil;
    private IntroClientState() {}
    public static void sync(int p, BlockPos pos, TerminalState state, boolean seen, boolean f, boolean furnaceDone, boolean a) {
        phase = p; landing = pos; terminal = state; introSeen = seen; found = f; furnace = furnaceDone; anvil = a;
    }
    public static void reset() { sync(0, null, TerminalState.NOT_INSTALLED, false, false, false, false); }
    public static int phase() { return phase; }
    public static boolean isActive() { return phase >= 1 && phase < 4; }
    public static boolean terminalInstalled() { return terminal != TerminalState.NOT_INSTALLED; }
    public static boolean hasTerminal() { return terminal == TerminalState.ACTIVE; }
    public static boolean introSeen() { return introSeen; }
    public static boolean found() { return found; }
    public static boolean furnaceDone() { return furnace; }
    public static boolean anvilDone() { return anvil; }
    public static boolean isLost() { return phase == 5; }
    public static Component objective() {
        return Component.translatable(found ? "hbm.intro.industry.objective"
                : isLost() ? "hbm.intro.note.lost" : isActive() ? "hbm.intro.note.objective" : "hbm.intro.quest.none");
    }
    @Nullable public static BlockPos landing() { return landing; }
}
