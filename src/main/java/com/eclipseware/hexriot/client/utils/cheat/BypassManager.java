package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/BypassManager.class */
@Environment(EnvType.CLIENT)
public class BypassManager {
    private static boolean bypassActive = false;

    public static void update() {
        boolean bypass = shouldBypass();
        bypassActive = bypass;
        if (bypass) {
            applyBypass();
        }
    }

    public static boolean shouldBypass() {
        return false;
    }

    public static void applyBypass() {
    }

    public static boolean isBypassActive() {
        return bypassActive;
    }

    public static boolean shouldDisableCombat() {
        return false;
    }

    public static boolean shouldDisableMovement() {
        return false;
    }

    public static boolean shouldDisableAimbot() {
        return false;
    }
}
