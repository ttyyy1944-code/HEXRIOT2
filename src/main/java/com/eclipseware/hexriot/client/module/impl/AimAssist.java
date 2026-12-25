package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FriendManager;
import com.eclipseware.hexriot.client.utils.RotationManager;
import com.eclipseware.hexriot.client.utils.cheat.GCDFix;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AimAssist.class */
@Environment(EnvType.CLIENT)
public class AimAssist extends Module {
    private class_1297 target;
    private int clickGraceTicks;
    private float yawVelocity;
    private float pitchVelocity;
    private long targetAcquiredTime;
    private class_1297 lastTarget;
    private float overflickOffset;
    private long lastOverflickTime;
    private float breathPhase;

    public AimAssist() {
        super("AimAssist", Category.Combat);
        this.clickGraceTicks = 0;
        this.yawVelocity = 0.0f;
        this.pitchVelocity = 0.0f;
        this.targetAcquiredTime = 0L;
        this.lastTarget = null;
        this.overflickOffset = 0.0f;
        this.lastOverflickTime = 0L;
        this.breathPhase = 0.0f;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        float stepYaw;
        float stepPitch;
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null) {
            resetPhysics();
            return;
        }
        GCDFix.update(((Double) mc.field_1690.method_42495().method_41753()).doubleValue());
        if (mc.field_1690.field_1886.method_1434()) {
            this.clickGraceTicks = 5;
        } else if (this.clickGraceTicks > 0) {
            this.clickGraceTicks--;
        }
        Setting attackOnlySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Attack Only");
        if (attackOnlySetting != null && attackOnlySetting.getValBoolean() && this.clickGraceTicks == 0) {
            resetPhysics();
            return;
        }
        chooseTarget();
        if (this.target == null) {
            this.yawVelocity *= 0.75f;
            this.pitchVelocity *= 0.75f;
            if (Math.abs(this.yawVelocity) < 0.01f) {
                this.yawVelocity = 0.0f;
            }
            if (Math.abs(this.pitchVelocity) < 0.01f) {
                this.pitchVelocity = 0.0f;
                return;
            }
            return;
        }
        class_238 box = this.target.method_5829();
        class_243 aimPoint = new class_243(box.method_1005().field_1352, box.method_1005().field_1351, box.method_1005().field_1350);
        class_243 eyes = mc.field_1724.method_33571();
        if (this.target != this.lastTarget) {
            this.targetAcquiredTime = System.currentTimeMillis();
            this.lastTarget = this.target;
        }
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Reaction Delay (ms)");
        long reactionDelay = delaySetting != null ? (long) delaySetting.getValDouble() : 50L;
        if (System.currentTimeMillis() - this.targetAcquiredTime < reactionDelay) {
            return;
        }
        double diffX = aimPoint.field_1352 - eyes.field_1352;
        double diffY = aimPoint.field_1351 - eyes.field_1351;
        double diffZ = aimPoint.field_1350 - eyes.field_1350;
        double dist = Math.sqrt((diffX * diffX) + (diffZ * diffZ));
        float neededYaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0d);
        float neededPitch = (float) (-Math.toDegrees(Math.atan2(diffY, dist)));
        float currentYaw = mc.field_1724.method_36454();
        float currentPitch = mc.field_1724.method_36455();
        float yawDiff = class_3532.method_15393(neededYaw - currentYaw);
        float pitchDiff = class_3532.method_15393(neededPitch - currentPitch);
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        Setting speedSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Speed");
        Setting smoothnessSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Smoothness");
        String mode = modeSetting != null ? modeSetting.getValString() : "Spring";
        float speed = speedSetting != null ? (float) speedSetting.getValDouble() : 3.0f;
        float smoothness = smoothnessSetting != null ? (float) smoothnessSetting.getValDouble() : 7.0f;
        this.breathPhase += 0.06f + ((float) (Math.random() * 0.01d));
        float breathYaw = ((float) Math.sin(this.breathPhase)) * 0.06f;
        float breathPitch = ((float) Math.cos((this.breathPhase * 0.73f) + 1.2f)) * 0.04f;
        if (mode.equals("Spring")) {
            float springK = speed * 14.0f;
            float dampRatio = 0.4f + ((smoothness / 10.0f) * 1.2f);
            float dampK = dampRatio * 2.0f * ((float) Math.sqrt(springK));
            float yawAccel = (springK * (yawDiff / 180.0f)) - (dampK * this.yawVelocity);
            float pitchAccel = (springK * (pitchDiff / 180.0f)) - (dampK * this.pitchVelocity);
            this.yawVelocity += yawAccel * 0.016f;
            this.pitchVelocity += pitchAccel * 0.016f;
            float maxVel = speed * 6.0f;
            this.yawVelocity = class_3532.method_15363(this.yawVelocity, -maxVel, maxVel);
            this.pitchVelocity = class_3532.method_15363(this.pitchVelocity, -maxVel, maxVel);
            stepYaw = this.yawVelocity + breathYaw;
            stepPitch = this.pitchVelocity + breathPitch;
        } else if (mode.equals("Smooth")) {
            float ease = Math.max(1.0f, smoothness * 1.8f);
            float maxTurn = speed * 2.8f;
            float targetYawVel = yawDiff / ease;
            float targetPitchVel = pitchDiff / ease;
            float momentumBlend = 1.0f - (1.0f / ((smoothness * 0.6f) + 1.0f));
            this.yawVelocity = (this.yawVelocity * momentumBlend) + (targetYawVel * (1.0f - momentumBlend));
            this.pitchVelocity = (this.pitchVelocity * momentumBlend) + (targetPitchVel * (1.0f - momentumBlend));
            stepYaw = class_3532.method_15363(this.yawVelocity + breathYaw, -maxTurn, maxTurn);
            stepPitch = class_3532.method_15363(this.pitchVelocity + breathPitch, -maxTurn, maxTurn);
        } else {
            float maxTurn2 = speed * 2.5f;
            float lerpFactor = Math.min(1.0f, speed * 0.12f);
            this.yawVelocity = class_3532.method_15363(yawDiff * lerpFactor, -maxTurn2, maxTurn2);
            this.pitchVelocity = class_3532.method_15363(pitchDiff * lerpFactor, -maxTurn2, maxTurn2);
            stepYaw = this.yawVelocity + breathYaw;
            stepPitch = this.pitchVelocity + breathPitch;
        }
        Setting doOverflick = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Overflick");
        if (doOverflick != null && doOverflick.getValBoolean()) {
            Setting ofPower = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Overflick Power");
            float power = ofPower != null ? (float) ofPower.getValDouble() : 3.0f;
            if (Math.abs(yawDiff) > 8.0f && System.currentTimeMillis() - this.lastOverflickTime > 700 && Math.random() < 0.07d) {
                float intensity = power * (0.4f + (((float) Math.random()) * 0.6f));
                this.overflickOffset = Math.signum(yawDiff) * intensity;
                this.lastOverflickTime = System.currentTimeMillis();
            }
            if (Math.abs(this.overflickOffset) > 0.05f) {
                stepYaw += this.overflickOffset;
                this.overflickOffset *= 0.45f;
            } else {
                this.overflickOffset = 0.0f;
            }
        }
        Setting stopSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Stop On Target");
        if (stopSetting != null && stopSetting.getValBoolean()) {
            double angleToTarget = getAngleToLookVec(aimPoint);
            if (angleToTarget < 4.0d) {
                float reduction = (float) (angleToTarget / 4.0d);
                float reduction2 = reduction * reduction;
                stepYaw *= reduction2;
                stepPitch *= reduction2;
            }
        }
        if (Math.abs(stepYaw) > 0.001f || Math.abs(stepPitch) > 0.001f) {
            Setting randSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Randomness");
            float randVal = randSetting != null ? (float) randSetting.getValDouble() : 3.0f;
            float maxJitter = (randVal / 10.0f) * 0.3f;
            float stepYaw2 = stepYaw * ((1.0f - (maxJitter / 2.0f)) + (((float) Math.random()) * maxJitter));
            float stepPitch2 = stepPitch * ((1.0f - (maxJitter / 2.0f)) + (((float) Math.random()) * maxJitter));
            float gcd = RotationManager.getGCD();
            if (gcd < 0.001f) {
                gcd = 0.15f;
            }
            int yawSteps = Math.round(stepYaw2 / gcd);
            int pitchSteps = Math.round(stepPitch2 / gcd);
            float stepJitterChance = (randVal / 10.0f) * 0.2f;
            if (yawSteps != 0 && Math.random() < stepJitterChance) {
                yawSteps += Math.random() < 0.5d ? 1 : -1;
            }
            if (pitchSteps != 0 && Math.random() < stepJitterChance) {
                pitchSteps += Math.random() < 0.5d ? 1 : -1;
            }
            float stepYaw3 = yawSteps * gcd;
            float stepPitch3 = pitchSteps * gcd;
            if (yawSteps == 0 && pitchSteps == 0) {
                return;
            }
            Setting silentAimSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Silent Aim");
            boolean useSilent = silentAimSetting != null && silentAimSetting.getValBoolean();
            float newYaw = currentYaw + stepYaw3;
            float newPitch = class_3532.method_15363(currentPitch + stepPitch3, -90.0f, 90.0f);
            if (useSilent && mc.field_1690.field_1886.method_1434()) {
                com.eclipseware.hexriot.client.utils.SilentAim.setRotation(newYaw, newPitch, 2);
            } else {
                mc.field_1724.method_36456(newYaw);
                mc.field_1724.method_36457(newPitch);
            }
        }
    }

    private void resetPhysics() {
        this.target = null;
        this.yawVelocity *= 0.5f;
        this.pitchVelocity *= 0.5f;
    }

    private void chooseTarget() {
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        Setting fovSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "FOV");
        double range = rangeSetting != null ? rangeSetting.getValDouble() : 4.5d;
        double maxFov = fovSetting != null ? fovSetting.getValDouble() : 120.0d;
        class_1657 class_1657Var = null;
        double bestAngle = maxFov / 2.0d;
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1657 class_1657Var2)) continue;
            if (class_1657Var2 != mc.field_1724 && class_1657Var2.method_5805() && (class_1657Var2 instanceof class_1309) && mc.field_1724.method_5739(class_1657Var2) <= range) {
                if (class_1657Var2 instanceof class_1657) {
                    class_1657 p = class_1657Var2;
                    if (FriendManager.isFriend(p)) {
                    }
                }
                if (isValidTarget(class_1657Var2)) {
                    class_238 box = class_1657Var2.method_5829();
                    class_243 aimPoint = new class_243(box.method_1005().field_1352, box.method_1005().field_1351, box.method_1005().field_1350);
                    double angle = getAngleToLookVec(aimPoint);
                    if (angle <= bestAngle) {
                        bestAngle = angle;
                        class_1657Var = class_1657Var2;
                    }
                }
            }
        }
        this.target = class_1657Var;
    }

    private double getAngleToLookVec(class_243 targetVec) {
        class_243 lookVec = mc.field_1724.method_5828(1.0f);
        class_243 diffVec = targetVec.method_1020(mc.field_1724.method_33571()).method_1029();
        double dot = class_3532.method_15350(lookVec.method_1026(diffVec), -1.0d, 1.0d);
        return Math.toDegrees(Math.acos(dot));
    }

    private boolean isValidTarget(class_1297 entity) {
        Setting playersSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Players");
        Setting hostileSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Hostile Mobs");
        Setting passiveSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Passive Mobs");
        if (entity instanceof class_1657) {
            return playersSetting != null && playersSetting.getValBoolean();
        }
        Module npcMod = HexRiotClient.INSTANCE.moduleManager.getModule("NPC");
        if (npcMod == null || !npcMod.isToggled()) {
            return false;
        }
        if (entity instanceof class_1569) {
            return hostileSetting != null && hostileSetting.getValBoolean();
        }
        return ((entity instanceof class_1429) || (entity instanceof class_1309)) && passiveSetting != null && passiveSetting.getValBoolean();
    }
}
