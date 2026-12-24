package com.eclipseware.hexriot.client.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/TimerUtil.class */
@Environment(EnvType.CLIENT)
public class TimerUtil {
    private long prevTime = System.currentTimeMillis();

    public boolean hasElapsedTime(long time, boolean reset) {
        if (System.currentTimeMillis() - this.prevTime >= time) {
            if (reset) {
                reset();
                return true;
            }
            return true;
        }
        return false;
    }

    public void reset() {
        this.prevTime = System.currentTimeMillis();
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - this.prevTime;
    }
}
