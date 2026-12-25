package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1536;
import net.minecraft.class_1792;
import net.minecraft.class_1802;

/**
 * Chains a fishing-rod pull into a mace hit, with an optional water clutch.
 * Uses the project's intermediary mappings for Minecraft 1.21.11.
 */
@Environment(EnvType.CLIENT)
public final class RodCombo extends Module {
    private enum Stage {
        IDLE,
        CAST_ROD,
        WAIT_HOOK,
        REEL_AND_MACE,
        WATER_CLUTCH
    }

    private Stage stage = Stage.IDLE;
    private int previousSlot = -1;
    private int stageTicks;
    private boolean maceAttacked;
    private class_1309 target;

    public RodCombo() {
        super("RodCombo", Category.Combat, "Chains a fishing rod pull into a mace hit and optional water clutch.");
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

            int rodSlot = findHotbarItem(class_1802.field_8378);
            if (rodSlot == -1) {
                return;
            }

            previousSlot = mc.field_1724.method_31548().method_67532();
            target = candidate;
            maceAttacked = false;
            ModuleUtils.switchToSlot(rodSlot);
            stage = Stage.CAST_ROD;
            stageTicks = 0;
            return;
        }

        stageTicks++;

        switch (stage) {
            case CAST_ROD -> {
                useMainHand();
                stage = Stage.WAIT_HOOK;
                stageTicks = 0;
            }
            case WAIT_HOOK -> {
                class_1536 hook = mc.field_1724.field_7513;
                boolean hooked = hook != null && hook.method_26957() != null;
                if (hooked || stageTicks >= getHookWaitTicks()) {
                    stage = Stage.REEL_AND_MACE;
                    stageTicks = 0;
                }
            }
            case REEL_AND_MACE -> {
                if (stageTicks == 1 && mc.field_1724.field_7513 != null) {
                    useMainHand();
                }

                int maceSlot = findHotbarItem(class_1802.field_49814);
                if (maceSlot != -1) {
                    ModuleUtils.switchToSlot(maceSlot);
                    if (!maceAttacked && target != null && target.method_5805()
                            && mc.field_1724.method_7261(0.0f) >= 0.95f) {
                        mc.field_1761.method_2918(mc.field_1724, target);
                        mc.field_1724.method_6104(class_1268.field_5808);
                        maceAttacked = true;
                    }
                }

                if (stageTicks >= 6) {
                    stage = Stage.WATER_CLUTCH;
                    stageTicks = 0;
                }
            }
            case WATER_CLUTCH -> {
                if (isWaterClutchEnabled() && mc.field_1724.field_6017 > 4.0d) {
                    int waterSlot = findHotbarItem(class_1802.field_8705);
                    if (waterSlot != -1) {
                        ModuleUtils.switchToSlot(waterSlot);
                        useMainHand();
                    }
                }
                resetState();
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

    private void useMainHand() {
        mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
        mc.field_1724.method_6104(class_1268.field_5808);
    }

    private double getRange() {
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        return setting != null ? setting.getValDouble() : 6.5d;
    }

    private double getFallThreshold() {
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Fall Threshold");
        return setting != null ? setting.getValDouble() : 1.2d;
    }

    private int getHookWaitTicks() {
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Hook Wait (Ticks)");
        return setting != null ? Math.max(1, (int) setting.getValDouble()) : 4;
    }

    private boolean isWaterClutchEnabled() {
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Water Clutch");
        return setting == null || setting.getValBoolean();
    }

    private void resetState() {
        if (mc != null && mc.field_1724 != null && previousSlot >= 0 && previousSlot < 9) {
            ModuleUtils.switchToSlot(previousSlot);
        }
        stage = Stage.IDLE;
        previousSlot = -1;
        stageTicks = 0;
        maceAttacked = false;
        target = null;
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
