package com.eclipseware.hexriot.client.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_3532;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/SilentAimUtil.class */
@Environment(EnvType.CLIENT)
public class SilentAimUtil {
    private static boolean active = false;
    private static float targetYaw = 0.0f;
    private static float targetPitch = 0.0f;
    private static int packetsRemaining = 0;

    public static void setRotation(float yaw, float pitch, int packets) {
        targetYaw = class_3532.method_15393(yaw);
        targetPitch = class_3532.method_15363(pitch, -90.0f, 90.0f);
        packetsRemaining = packets;
        active = true;
    }

    public static boolean isActive() {
        return active && packetsRemaining > 0;
    }

    public static float getYaw() {
        return targetYaw;
    }

    public static float getPitch() {
        return targetPitch;
    }

    public static void consume() {
        if (packetsRemaining > 0) {
            packetsRemaining--;
        }
        if (packetsRemaining <= 0) {
            active = false;
        }
    }

    public static void reset() {
        active = false;
        packetsRemaining = 0;
    }
}
