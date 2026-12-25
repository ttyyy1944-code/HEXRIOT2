package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_1297;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3612;
import net.minecraft.class_746;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoDrain.class */
@Environment(EnvType.CLIENT)
public class AutoDrain extends Module {
    private long lastActionTime;
    private boolean isSwappingBack;
    private int originalSlot;
    private long swapBackTime;
    private class_2338 currentTarget;
    private int useSlotCached;
    private boolean useWebCached;

    public AutoDrain() {
        super("AutoDrain", Category.Combat, "Instantly removes enemy water using webs or buckets.");
        this.lastActionTime = 0L;
        this.isSwappingBack = false;
        this.originalSlot = -1;
        this.swapBackTime = 0L;
        this.currentTarget = null;
        this.useSlotCached = -1;
        this.useWebCached = false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay (ms)");
        long delay = delaySetting != null ? (long) delaySetting.getValDouble() : 150L;
        if (System.currentTimeMillis() - this.lastActionTime < delay) {
            return;
        }
        Setting moveCorrectSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Movement Correction");
        boolean moveCorrect = moveCorrectSetting != null && moveCorrectSetting.getValBoolean();
        Setting smoothSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Smooth Rotation");
        float turnSpeed = smoothSetting != null ? (float) (90.0d / Math.max(1.0d, smoothSetting.getValDouble())) : 45.0f;
        if (this.currentTarget == null) {
            this.currentTarget = findWaterTarget();
            if (this.currentTarget == null) {
                return;
            }
            int webSlot = ModuleUtils.findItemInHotbar(class_1802.field_8786);
            int bucketSlot = ModuleUtils.findItemInHotbar(class_1802.field_8550);
            if (webSlot == -1 && bucketSlot == -1) {
                this.currentTarget = null;
                return;
            } else {
                this.useWebCached = webSlot != -1;
                this.useSlotCached = this.useWebCached ? webSlot : bucketSlot;
                this.originalSlot = mc.field_1724.method_31548().method_67532();
            }
        }
        class_243 eyes = mc.field_1724.method_33571();
        class_243 waterCenter = this.currentTarget.method_46558();
        if (!RotationManager.hasLineOfSight(eyes, waterCenter)) {
            this.currentTarget = null;
            return;
        }
        float[] rots = ModuleUtils.getRotations(eyes, waterCenter);
        RotationManager.keepRotated(rots[0], rots[1], turnSpeed, moveCorrect);
        float yawDiff = Math.abs(class_3532.method_15393(rots[0] - RotationManager.getServerYaw()));
        float pitchDiff = Math.abs(rots[1] - RotationManager.getServerPitch());
        if (yawDiff > 5.0f || pitchDiff > 5.0f) {
            return;
        }
        ModuleUtils.spoofSlot(this.useSlotCached);
        if (this.useWebCached) {
            class_2350 dir = class_2350.method_62672((int) (eyes.field_1352 - ((double) this.currentTarget.method_10263())), (int) (eyes.field_1351 - ((double) this.currentTarget.method_10264())), (int) (eyes.field_1350 - ((double) this.currentTarget.method_10260())), class_2350.field_11036);
            ModuleUtils.spoofPlaceBlockPacket(this.currentTarget, dir.method_10153());
        } else {
            ModuleUtils.useItemPacket();
        }
        ModuleUtils.spoofRestore();
        this.lastActionTime = System.currentTimeMillis();
        this.currentTarget = null;
        this.isSwappingBack = false;
    }

    /* JADX WARN: Code duplicated, block: B:41:0x0130  */
    private class_2338 findWaterTarget() {
        class_1657 class_746Var;
        class_2338 playerPos = mc.field_1724.method_24515();
        class_1657 class_746Var2 = null;
        double closestDist = Double.MAX_VALUE;
        for (class_1297 class_746Var3 : mc.field_1687.method_18112()) {
            if ((class_746Var3 instanceof class_1657) && (class_746Var = (class_1657) class_746Var3) != mc.field_1724 && class_746Var.method_5805() && mc.field_1724.method_5739(class_746Var) <= 8.0d) {
                double d = mc.field_1724.method_5739(class_746Var);
                if (d < closestDist) {
                    closestDist = d;
                    class_746Var2 = class_746Var;
                }
            }
        }
        class_2338 searchCenter = class_746Var2 != null ? class_746Var2.method_24515() : playerPos;
        int searchRadius = class_746Var2 != null ? 3 : 6;
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    class_2338 pos = searchCenter.method_10069(x, y, z);
                    if (pos.method_10264() >= playerPos.method_10264() && pos.method_10264() <= playerPos.method_10264() + 1) {
                        double distToPlayerFeet = Math.sqrt(((pos.method_10263() - playerPos.method_10263()) * (pos.method_10263() - playerPos.method_10263())) + ((pos.method_10260() - playerPos.method_10260()) * (pos.method_10260() - playerPos.method_10260())));
                        if (distToPlayerFeet < 1.5d) {
                            continue;
                        } else if (mc.field_1687.method_8316(pos).method_15772() == class_3612.field_15910) {
                            continue;
                        }
                    } else if (mc.field_1687.method_8316(pos).method_15772() == class_3612.field_15910 && mc.field_1687.method_8316(pos).method_15771()) {
                        class_243 eyes = mc.field_1724.method_33571();
                        if (RotationManager.hasLineOfSight(eyes, pos.method_46558())) {
                            return pos;
                        }
                    }
                }
            }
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
