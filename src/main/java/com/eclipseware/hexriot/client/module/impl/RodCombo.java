package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1536;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_3532;

/**
 * Fishing-rod-to-mace combo. The sequence does not advance until the hook
 * is attached to the selected target. AutoMace yields while this module owns
 * the combo sequence.
 */
@Environment(EnvType.CLIENT)
public final class RodCombo extends Module {
    private enum Stage {
        IDLE,
        CAST_ROD,
        WAIT_HOOK,
        RETRY_CAST,
        SELECT_MACE,
        REEL_AND_MACE
    }

    private static boolean comboRunning;
    private Stage stage = Stage.IDLE;
    private int previousSlot = -1;
    private class_1268 rodHand = class_1268.field_5808;
    private int stageTicks;
    private boolean maceAttacked;
    private class_1309 target;

    public RodCombo() {
        super("RodCombo", Category.Combat, "Hooks a target with a fishing rod, reels it in, then attacks with a mace.");
    }

    public static boolean isComboRunning() {
        return comboRunning;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null) {
            return;
        }

        if (stage == Stage.IDLE) {
            class_1309 candidate = findClosestTarget(getRange());
            if (candidate == null || mc.field_1724.field_6017 < getFallThreshold()) {
                return;
            }

            // Prefer the offhand so the player does not need to reserve or select a hotbar slot.
            boolean rodInOffhand = mc.field_1724.method_5998(class_1268.field_5810).method_7909() == class_1802.field_8378;
            int rodSlot = rodInOffhand ? -1 : findHotbarItem(class_1802.field_8378);
            if (!rodInOffhand && rodSlot == -1) {
                return;
            }

            previousSlot = mc.field_1724.method_31548().method_67532();
            rodHand = rodInOffhand ? class_1268.field_5810 : class_1268.field_5808;
            target = candidate;
            maceAttacked = false;
            float[] rotations = ModuleUtils.getRotations(mc.field_1724.method_33571(), candidate.method_33571());
            RotationManager.keepRotated(rotations[0], rotations[1], 180.0f, false);
            if (!rodInOffhand) ModuleUtils.switchToSlot(rodSlot);
            stage = Stage.CAST_ROD;
            stageTicks = 0;
            comboRunning = true;
            return;
        }

        if (target != null && target.method_5805() && stage != Stage.IDLE) {
            float[] rotations = ModuleUtils.getRotations(mc.field_1724.method_33571(), target.method_33571());
            RotationManager.keepRotated(rotations[0], rotations[1], 180.0f, false);
        }

        stageTicks++;

        switch (stage) {
            case CAST_ROD -> {
                if (target == null || !target.method_5805()) { resetState(); return; }
                if (!isAimedAtTarget()) return;
                useRodHand();
                stage = Stage.WAIT_HOOK;
                stageTicks = 0;
            }
            case WAIT_HOOK -> {
                class_1536 hook = mc.field_1724.field_7513;
                boolean attachedToTarget = hook != null && hook.method_26957() == target;
                // Never continue to the mace unless the hook actually catches this target.
                if (attachedToTarget) {
                    useMainHand(); // reel in while the hook is attached
                    stage = Stage.SELECT_MACE;
                    stageTicks = 0;
                } else if (stageTicks >= 40) {
                    // Retrieve a missed cast, then automatically cast again.
                    useMainHand();
                    stage = Stage.RETRY_CAST;
                    stageTicks = 0;
                }
            }
            case RETRY_CAST -> {
                if (stageTicks >= 3) {
                    useMainHand();
                    stage = Stage.WAIT_HOOK;
                    stageTicks = 0;
                }
            }
            case SELECT_MACE -> {
                if (target == null || !target.method_5805()) { resetState(); return; }
                if (AutoMace.selectComboMace()) {
                    stage = Stage.REEL_AND_MACE;
                    stageTicks = 0;
                } else if (stageTicks >= 40) {
                    resetState();
                }
            }
            case REEL_AND_MACE -> {
                if (!maceAttacked && target != null && target.method_5805() && stageTicks >= 1) {
                    maceAttacked = AutoMace.executeComboHit(target);
                }
                if (maceAttacked) resetState();
                else if (stageTicks >= 40) resetState();
            }
            default -> resetState();
        }
    }

    private class_1309 findClosestTarget(double maxRange) {
        class_1309 best = null;
        double bestDistance = maxRange;
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1309 living) || living == mc.field_1724 || !living.method_5805()) {
                continue;
            }
            double distance = mc.field_1724.method_5739(living);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = living;
            }
        }
        return best;
    }

    private int findHotbarItem(class_1792 item) {
        for (int slot = 0; slot < 9; slot++) {
            if (mc.field_1724.method_31548().method_5438(slot).method_7909() == item) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isAimedAtTarget() {
        if (target == null) return false;
        float[] desired = ModuleUtils.getRotations(mc.field_1724.method_33571(), target.method_33571());
        float yawError = Math.abs(class_3532.method_15393(desired[0] - RotationManager.getServerYaw()));
        float pitchError = Math.abs(desired[1] - RotationManager.getServerPitch());
        return yawError <= 3.5f && pitchError <= 3.5f;
    }

    private void useRodHand() {
        mc.field_1761.method_2919(mc.field_1724, rodHand);
        mc.field_1724.method_6104(rodHand);
    }

    private double getRange() {
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        return setting != null ? setting.getValDouble() : 20.0d;
    }

    private double getFallThreshold() {
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Fall Threshold");
        return setting != null ? setting.getValDouble() : 1.2d;
    }

    private void resetState() {
        if (mc != null && mc.field_1724 != null && previousSlot >= 0 && previousSlot < 9) {
            ModuleUtils.switchToSlot(previousSlot);
        }
        stage = Stage.IDLE;
        previousSlot = -1;
        rodHand = class_1268.field_5808;
        stageTicks = 0;
        maceAttacked = false;
        target = null;
        comboRunning = false;
        RotationManager.requestReturn();
    }

    @Override
    public void onEnable() {
        resetState();
    }

    @Override
    public void onDisable() {
        resetState();
    }
}
