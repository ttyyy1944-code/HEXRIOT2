package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FriendManager;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1297;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import net.minecraft.class_746;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoWeb.class */
@Environment(EnvType.CLIENT)
public class AutoWeb extends Module {
    private long lastActionTime;
    private boolean isSwappingBack;
    private int originalSlot;
    private long swapBackTime;
    private class_2338 currentTarget;

    public AutoWeb() {
        super("AutoWeb", Category.Combat, "Places cobwebs in enemy paths to trip them.");
        this.lastActionTime = 0L;
        this.isSwappingBack = false;
        this.originalSlot = -1;
        this.swapBackTime = 0L;
        this.currentTarget = null;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        if (this.isSwappingBack) {
            Setting swapBackSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Swap Back");
            if (swapBackSetting == null || !swapBackSetting.getValBoolean()) {
                this.isSwappingBack = false;
                return;
            } else {
                if (System.currentTimeMillis() >= this.swapBackTime) {
                    ModuleUtils.switchToSlot(this.originalSlot);
                    this.isSwappingBack = false;
                    this.originalSlot = -1;
                    return;
                }
                return;
            }
        }
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay (ms)");
        long delay = delaySetting != null ? (long) delaySetting.getValDouble() : 250L;
        if (System.currentTimeMillis() - this.lastActionTime < delay) {
            return;
        }
        Setting moveCorrectSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Movement Correction");
        boolean moveCorrect = moveCorrectSetting != null && moveCorrectSetting.getValBoolean();
        Setting smoothSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Smooth Rotation");
        float turnSpeed = smoothSetting != null ? (float) (90.0d / Math.max(1.0d, smoothSetting.getValDouble())) : 45.0f;
        if (this.currentTarget == null) {
            this.currentTarget = findWebTarget();
            if (this.currentTarget == null) {
                return;
            } else {
                this.originalSlot = mc.field_1724.method_31548().method_67532();
            }
        }
        class_243 eyes = mc.field_1724.method_33571();
        class_243 targetCenter = this.currentTarget.method_46558();
        if (!RotationManager.hasLineOfSight(eyes, targetCenter)) {
            this.currentTarget = null;
            return;
        }
        int webSlot = ModuleUtils.findItemInHotbar(class_1802.field_8786);
        if (webSlot == -1) {
            this.currentTarget = null;
            return;
        }
        float[] rots = ModuleUtils.getRotations(eyes, targetCenter);
        RotationManager.keepRotated(rots[0], rots[1], turnSpeed, moveCorrect);
        float yawDiff = Math.abs(class_3532.method_15393(rots[0] - RotationManager.getServerYaw()));
        float pitchDiff = Math.abs(rots[1] - RotationManager.getServerPitch());
        if (yawDiff > 5.0f || pitchDiff > 5.0f) {
            return;
        }
        ModuleUtils.switchToSlot(webSlot);
        class_2338 support = this.currentTarget.method_10074();
        class_243 hitPos = class_243.method_24953(support).method_1031(0.0d, 0.5d, 0.0d);
        class_3965 hit = new class_3965(hitPos, class_2350.field_11036, support, false);
        mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
        mc.field_1724.method_6104(class_1268.field_5808);
        this.lastActionTime = System.currentTimeMillis();
        this.currentTarget = null;
        Setting swapSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Swap Back");
        if (swapSetting != null && swapSetting.getValBoolean()) {
            this.isSwappingBack = true;
            this.swapBackTime = System.currentTimeMillis() + 100;
        }
    }

    private class_2338 findWebTarget() {
        class_1657 class_746Var;
        double range = mc.field_1724.method_5996(class_5134.field_47758).method_6194();
        class_1657 class_746Var2 = null;
        double closestDist = Double.MAX_VALUE;
        for (class_1297 class_746Var3 : mc.field_1687.method_18112()) {
            if ((class_746Var3 instanceof class_1657) && (class_746Var = (class_1657) class_746Var3) != mc.field_1724 && class_746Var.method_5805() && mc.field_1724.method_5739(class_746Var) <= range && !FriendManager.isFriend((class_1657) class_746Var)) {
                double d = mc.field_1724.method_5739(class_746Var);
                if (d < closestDist) {
                    closestDist = d;
                    class_746Var2 = class_746Var;
                }
            }
        }
        if (class_746Var2 == null) {
            return null;
        }
        class_2338 feetBlock = class_746Var2.method_24515();
        class_2680 state = mc.field_1687.method_8320(feetBlock);
        if (!state.method_26215()) {
            return null;
        }
        class_2338 support = feetBlock.method_10074();
        if (mc.field_1687.method_8320(support).method_26215()) {
            return null;
        }
        class_243 eyes = mc.field_1724.method_33571();
        if (RotationManager.hasLineOfSight(eyes, feetBlock.method_46558())) {
            return feetBlock;
        }
        return null;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.isSwappingBack && this.originalSlot != -1 && mc.field_1724 != null) {
            ModuleUtils.switchToSlot(this.originalSlot);
        }
        this.isSwappingBack = false;
        this.currentTarget = null;
        RotationManager.requestReturn();
    }
}
