package com.hbm_addons.intro;

/** Доступность интерфейса не определяет прогресс заданий. */
public enum TerminalState {
    NOT_INSTALLED, ACTIVE, OFFLINE;
    public static TerminalState fromName(String name) {
        try { return valueOf(name); } catch (IllegalArgumentException ex) { return NOT_INSTALLED; }
    }
}
