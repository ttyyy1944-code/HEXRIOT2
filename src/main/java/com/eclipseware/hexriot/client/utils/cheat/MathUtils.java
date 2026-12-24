package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/MathUtils.class */
@Environment(EnvType.CLIENT)
public class MathUtils {
    public static double randomDoubleBetween(double min, double max) {
        return min + (Math.random() * (max - min));
    }

    public static float randomFloatBetween(float min, float max) {
        return min + (((float) Math.random()) * (max - min));
    }

    public static int randomIntBetween(int min, int max) {
        return (int) (((double) min) + (Math.random() * ((double) ((max - min) + 1))));
    }

    public static float lerp(float start, float end, float delta) {
        return start + ((end - start) * delta);
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
