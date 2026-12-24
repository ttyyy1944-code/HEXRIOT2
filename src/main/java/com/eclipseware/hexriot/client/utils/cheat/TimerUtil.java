package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/TimerUtil.class */
@Environment(EnvType.CLIENT)
public class TimerUtil {
    private long lastMs;
    private long initialTime;

    public TimerUtil() {
        this.lastMs = 0L;
        this.initialTime = 0L;
        this.lastMs = System.currentTimeMillis();
        this.initialTime = System.currentTimeMillis();
    }

    public boolean hasElapsedTime(long time) {
        return System.currentTimeMillis() - this.lastMs >= time;
    }

    public boolean hasElapsedTime(long time, boolean reset) {
        boolean elapsed = hasElapsedTime(time);
        if (elapsed && reset) {
            reset();
        }
        return elapsed;
    }

    public void reset() {
        this.lastMs = System.currentTimeMillis();
    }

    public long getTime() {
        return System.currentTimeMillis() - this.lastMs;
    }

    public long getTimeSinceStart() {
        return System.currentTimeMillis() - this.initialTime;
    }

    public boolean hasTimeSinceStartElapsed(long time) {
        return System.currentTimeMillis() - this.initialTime >= time;
    }

    public void resetInitial() {
        this.initialTime = System.currentTimeMillis();
    }
}
