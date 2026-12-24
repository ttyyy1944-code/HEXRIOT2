package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/AntiCheatProfile.class */
@Environment(EnvType.CLIENT)
public class AntiCheatProfile {
    private static Level current = Level.MEDIUM;

    /* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/AntiCheatProfile$Level.class */
    @Environment(EnvType.CLIENT)
    public enum Level {
        VANILLA,
        LIGHT,
        MEDIUM,
        STRICT
    }

    public static void set(Level l) {
        current = l;
    }

    public static Level get() {
        return current;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: java.lang.MatchException */
    public static double safeReachExtra() throws MatchException {
        switch (current) {
            case VANILLA:
                return 1.5d;
            case LIGHT:
                return 0.8d;
            case MEDIUM:
                return 0.4d;
            case STRICT:
                return 0.1d;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: java.lang.MatchException */
    public static float safeAimMaxTurn() throws MatchException {
        switch (current) {
            case VANILLA:
                return 15.0f;
            case LIGHT:
                return 8.0f;
            case MEDIUM:
                return 4.5f;
            case STRICT:
                return 2.5f;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: java.lang.MatchException */
    public static int safeTriggerMinDelayMs() throws MatchException {
        switch (current) {
            case VANILLA:
                return 40;
            case LIGHT:
                return 65;
            case MEDIUM:
                return 85;
            case STRICT:
                return 110;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static boolean wtapSilentMode() {
        return current == Level.STRICT || current == Level.MEDIUM;
    }

    public static boolean silentRotations() {
        return current == Level.STRICT;
    }
}
