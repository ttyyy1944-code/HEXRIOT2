package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_3532;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/GCDFix.class */
@Environment(EnvType.CLIENT)
public class GCDFix {
    private static double cachedSens = -1.0d;
    private static double cachedGCD = -1.0d;

    public static void update(double sensitivityOption) {
        if (sensitivityOption == cachedSens) {
            return;
        }
        cachedSens = sensitivityOption;
        double f = (sensitivityOption * 0.6d) + 0.2d;
        cachedGCD = f * f * f * 8.0d;
    }

    public static float snapDelta(float delta) {
        return cachedGCD <= 0.0d ? delta : (float) (Math.round(((double) delta) / cachedGCD) * cachedGCD);
    }

    public static float stepToward(float current, float target, float maxStep) {
        float raw = class_3532.method_15393(target - current);
        float clamped = class_3532.method_15363(raw, -maxStep, maxStep);
        float snapped = snapDelta(clamped);
        return current + snapped;
    }
}
