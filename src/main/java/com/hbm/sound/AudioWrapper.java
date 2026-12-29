package com.hbm.sound;

public interface AudioWrapper {
    /** Таймаут в тиках. Отрицательное значение отключает таймаут. */
    void setKeepAlive(int keepAlive);
    /** Продлевает запущенную петлю. */
    void keepAlive();
    void updatePosition(float x, float y, float z);
    void updateVolume(float volume);
    void updateRange(float range);
    void updatePitch(float pitch);
    float getVolume();
    float getRange();
    float getPitch();
    void setDoesRepeat(boolean repeats);
    void startSound();
    void stopSound();
    boolean isPlaying();
}