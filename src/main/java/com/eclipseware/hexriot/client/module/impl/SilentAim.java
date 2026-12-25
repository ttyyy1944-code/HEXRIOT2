package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.SilentAimUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2828;
import net.minecraft.class_3532;
import net.minecraft.class_746;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/SilentAim.class */
@Environment(EnvType.CLIENT)
public class SilentAim extends Module {
    private class_1297 target;
    private long lastTargetTime;
    private static final long TARGET_COOLDOWN = 100;

    public SilentAim() {
        super("SilentAim", Category.Combat, "Silently aims at targets when attacking without moving your camera.");
        this.lastTargetTime = 0L;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null) {
            this.target = null;
            return;
        }
        if (!mc.field_1690.field_1886.method_1434()) {
            this.target = null;
            return;
        }
        chooseTarget();
        if (this.target == null) {
            return;
        }
        class_238 box = this.target.method_5829();
        class_243 aimPoint = new class_243(box.method_1005().field_1352, box.method_1005().field_1351, box.method_1005().field_1350);
        class_243 eyes = mc.field_1724.method_33571();
        double diffX = aimPoint.field_1352 - eyes.field_1352;
        double diffY = aimPoint.field_1351 - eyes.field_1351;
        double diffZ = aimPoint.field_1350 - eyes.field_1350;
        double distXZ = Math.sqrt((diffX * diffX) + (diffZ * diffZ));
        float neededYaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0d);
        float neededPitch = (float) (-Math.toDegrees(Math.atan2(diffY, distXZ)));
        SilentAimUtil.setRotation(neededYaw, neededPitch, 4);
        if (SilentAimUtil.isActive() && mc.method_1562() != null) {
            mc.method_1562().method_52787(new class_2828.class_2831(SilentAimUtil.getYaw(), SilentAimUtil.getPitch(), mc.field_1724.method_24828(), false));
            SilentAimUtil.consume();
        }
    }

    private void chooseTarget() {
        if (System.currentTimeMillis() - this.lastTargetTime < TARGET_COOLDOWN) {
            return;
        }
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        Setting fovSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "FOV");
        double range = rangeSetting != null ? rangeSetting.getValDouble() : 4.5d;
        double maxFov = fovSetting != null ? fovSetting.getValDouble() : 120.0d;
        class_1657 class_746Var = null;
        double bestAngle = maxFov / 2.0d;
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1657 class_746Var2)) continue;
            if (class_746Var2 != mc.field_1724 && class_746Var2.method_5805() && (class_746Var2 instanceof class_1309) && mc.field_1724.method_5739(class_746Var2) <= range && isValidTarget(class_746Var2)) {
                class_238 box = class_746Var2.method_5829();
                class_243 aimPoint = new class_243(box.method_1005().field_1352, box.method_1005().field_1351, box.method_1005().field_1350);
                double angle = getAngleToLookVec(aimPoint);
                if (angle <= bestAngle) {
                    bestAngle = angle;
                    class_746Var = class_746Var2;
                }
            }
        }
        if (class_746Var != this.target) {
            this.target = class_746Var;
            this.lastTargetTime = System.currentTimeMillis();
        }
    }

    private double getAngleToLookVec(class_243 targetVec) {
        class_243 lookVec = mc.field_1724.method_5828(1.0f);
        class_243 diffVec = targetVec.method_1020(mc.field_1724.method_33571()).method_1029();
        double dot = lookVec.method_1026(diffVec);
        return Math.toDegrees(Math.acos(class_3532.method_15350(dot, -1.0d, 1.0d)));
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

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.target = null;
    }
}
