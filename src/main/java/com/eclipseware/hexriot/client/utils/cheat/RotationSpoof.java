package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/RotationSpoof.class */
@Environment(EnvType.CLIENT)
public class RotationSpoof {
    private static float serverYaw = 0.0f;
    private static float serverPitch = 0.0f;
    private static boolean active = false;
    private static int ttl = 0;

    public static void set(float yaw, float pitch) {
        set(yaw, pitch, 1);
    }

    public static void set(float yaw, float pitch, int ticks) {
        serverYaw = yaw;
        serverPitch = pitch;
        ttl = ticks;
        active = true;
    }

    public static void tick() {
        if (active) {
            int i = ttl - 1;
            ttl = i;
            if (i <= 0) {
                reset();
            }
        }
    }

    public static void reset() {
        active = false;
        ttl = 0;
    }

    public static boolean isActive() {
        return active;
    }

    public static float getServerYaw() {
        return serverYaw;
    }

    public static float getServerPitch() {
        return serverPitch;
    }
}
