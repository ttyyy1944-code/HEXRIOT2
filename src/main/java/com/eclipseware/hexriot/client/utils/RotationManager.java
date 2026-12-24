package com.eclipseware.hexriot.client.utils;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/RotationManager.class */
@Environment(EnvType.CLIENT)
public class RotationManager {
    private static float currentServerYaw;
    private static float currentServerPitch;
    private static float returnFromYaw;
    private static float returnFromPitch;
    private static int returnTick;
    private static int returnDuration;
    private static boolean movementCorrection;
    private static boolean active = false;
    private static boolean keepMode = false;
    private static boolean returning = false;
    private static int ticksSinceLastKeep = 999;
    private static int pauseTicksLeft = 0;
    private static final Random rand = new Random();

    public static float getGCD() {
        class_310 mc = class_310.method_1551();
        double sens = ((Double) mc.field_1690.method_42495().method_41753()).doubleValue();
        double f = (sens * 0.6d) + 0.2d;
        return (float) (f * f * f * 8.0d * 0.15d);
    }

    private static float snapToGCD(float delta, float gcd) {
        return gcd < 0.01f ? delta : Math.round(delta / gcd) * gcd;
    }

    public static void keepRotated(float yaw, float pitch, float stepDegrees, boolean moveCorrect) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return;
        }
        float targetYaw = class_3532.method_15393(yaw);
        float targetPitch = class_3532.method_15363(pitch, -90.0f, 90.0f);
        movementCorrection = moveCorrect;
        ticksSinceLastKeep = 0;
        keepMode = true;
        if (!active || returning) {
            currentServerYaw = mc.field_1724.method_36454();
            currentServerPitch = mc.field_1724.method_36455();
            active = true;
            returning = false;
            pauseTicksLeft = 0;
        }
        if (pauseTicksLeft > 0) {
            pauseTicksLeft--;
            return;
        }
        if (rand.nextFloat() < 0.08f) {
            pauseTicksLeft = 1 + rand.nextInt(2);
            return;
        }
        float gcd = getGCD();
        if (gcd < 0.001f) {
            gcd = 0.15f;
        }
        float yawDiff = class_3532.method_15393(targetYaw - currentServerYaw);
        float pitchDiff = targetPitch - currentServerPitch;
        float yawDesired = yawDiff * (0.15f + (rand.nextFloat() * 0.3f));
        float pitchDesired = pitchDiff * (0.15f + (rand.nextFloat() * 0.3f));
        float yawMax = stepDegrees * (0.7f + (rand.nextFloat() * 0.6f));
        float pitchMax = stepDegrees * 0.8f * (0.7f + (rand.nextFloat() * 0.6f));
        if (Math.abs(yawDesired) > yawMax) {
            yawDesired = Math.signum(yawDesired) * yawMax;
        }
        if (Math.abs(pitchDesired) > pitchMax) {
            pitchDesired = Math.signum(pitchDesired) * pitchMax;
        }
        float curveAmount = Math.min(Math.abs(yawDiff), 30.0f) * 0.08f;
        int yawSteps = Math.round((yawDesired + ((rand.nextFloat() - 0.5f) * curveAmount)) / gcd);
        int pitchSteps = Math.round(pitchDesired / gcd);
        int yawSteps2 = yawSteps + (rand.nextInt(3) - 1);
        int pitchSteps2 = pitchSteps + (rand.nextInt(3) - 1);
        int maxYawSteps = Math.round(yawDiff / gcd);
        int maxPitchSteps = Math.round(pitchDiff / gcd);
        if (Math.abs(yawSteps2) > Math.abs(maxYawSteps)) {
            yawSteps2 = maxYawSteps;
        }
        if (Math.abs(pitchSteps2) > Math.abs(maxPitchSteps)) {
            pitchSteps2 = maxPitchSteps;
        }
        if (yawDiff > 0.0f && yawSteps2 < 0) {
            yawSteps2 = 0;
        }
        if (yawDiff < 0.0f && yawSteps2 > 0) {
            yawSteps2 = 0;
        }
        if (pitchDiff > 0.0f && pitchSteps2 < 0) {
            pitchSteps2 = 0;
        }
        if (pitchDiff < 0.0f && pitchSteps2 > 0) {
            pitchSteps2 = 0;
        }
        currentServerYaw += yawSteps2 * gcd;
        currentServerPitch += pitchSteps2 * gcd;
        currentServerPitch = class_3532.method_15363(currentServerPitch, -90.0f, 90.0f);
    }

    public static void queueRotation(float yaw, float pitch, int smooth, int hold, int ret, boolean moveCorrect, Runnable onReach) {
        cancel();
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return;
        }
        active = true;
        keepMode = false;
        returning = false;
        movementCorrection = moveCorrect;
        currentServerYaw = class_3532.method_15393(yaw);
        currentServerPitch = class_3532.method_15363(pitch, -90.0f, 90.0f);
        if (onReach != null) {
            onReach.run();
        }
    }

    public static void tick() {
        if (active) {
            class_310 mc = class_310.method_1551();
            if (mc.field_1724 == null) {
                hardCancel();
                return;
            }
            ticksSinceLastKeep++;
            if (!returning && ticksSinceLastKeep > 2) {
                if (keepMode) {
                    startReturn();
                } else {
                    hardCancel();
                    return;
                }
            }
            if (returning) {
                returnTick++;
                float progress = Math.min(1.0f, returnTick / returnDuration);
                float progress2 = progress * progress * (3.0f - (2.0f * progress));
                float actualYaw = mc.field_1724.method_36454();
                float actualPitch = mc.field_1724.method_36455();
                currentServerYaw = returnFromYaw + (class_3532.method_15393(actualYaw - returnFromYaw) * progress2);
                currentServerPitch = returnFromPitch + ((actualPitch - returnFromPitch) * progress2);
                if (returnTick >= returnDuration) {
                    currentServerYaw = mc.field_1724.method_36454();
                    currentServerPitch = mc.field_1724.method_36455();
                    hardCancel();
                }
            }
        }
    }

    public static void visualTick() {
        if (active) {
            class_310 mc = class_310.method_1551();
            if (mc.field_1724 != null && !mc.field_1690.method_31044().method_31034()) {
                float wrappedYaw = class_3532.method_15393(currentServerYaw);
                mc.field_1724.field_6283 = wrappedYaw;
                mc.field_1724.field_6220 = wrappedYaw;
                mc.field_1724.field_6241 = wrappedYaw;
                mc.field_1724.field_6259 = wrappedYaw;
            }
        }
    }

    private static void startReturn() {
        if (returning) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            hardCancel();
            return;
        }
        returning = true;
        returnFromYaw = currentServerYaw;
        returnFromPitch = currentServerPitch;
        returnTick = 0;
        float yawDiff = Math.abs(class_3532.method_15393(mc.field_1724.method_36454() - currentServerYaw));
        float pitchDiff = Math.abs(mc.field_1724.method_36455() - currentServerPitch);
        float totalDiff = Math.max(yawDiff, pitchDiff);
        returnDuration = Math.max(4, Math.min(10, ((int) (totalDiff / 15.0f)) + 4));
    }

    public static void requestReturn() {
        if (active && !returning) {
            startReturn();
        }
    }

    private static void hardCancel() {
        active = false;
        keepMode = false;
        returning = false;
        movementCorrection = false;
        ticksSinceLastKeep = 999;
    }

    @Deprecated
    public static void cancel() {
        hardCancel();
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isKeepMode() {
        return active && keepMode && !returning;
    }

    public static boolean isAtTarget() {
        return active && !returning && ticksSinceLastKeep <= 2;
    }

    public static boolean isMovementCorrection() {
        return active && movementCorrection;
    }

    public static float getServerYaw() {
        return currentServerYaw;
    }

    public static float getServerPitch() {
        return currentServerPitch;
    }

    public static float getYawDelta() {
        if (active) {
            return class_3532.method_15393(currentServerYaw - class_310.method_1551().field_1724.method_36454());
        }
        return 0.0f;
    }

    public static boolean hasLineOfSight(class_243 from, class_243 to) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            return false;
        }
        class_3959 context = new class_3959(from, to, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, mc.field_1724);
        class_3965 result = mc.field_1687.method_17742(context);
        return result.method_17783() == class_239.class_240.field_1333;
    }
}
