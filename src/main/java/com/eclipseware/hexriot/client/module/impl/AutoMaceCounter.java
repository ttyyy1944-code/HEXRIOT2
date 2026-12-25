package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2868;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import net.minecraft.class_9239;
import net.minecraft.class_9362;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoMaceCounter.class */
@Environment(EnvType.CLIENT)
public class AutoMaceCounter extends Module {
    private int cooldownTicks;
    private boolean swappingBack;
    private int originalSlot;
    private int swapDelay;

    public AutoMaceCounter() {
        super("AutoMaceCounter", Category.Combat, "Throws a wind charge at falling mace users to stop them.");
        this.cooldownTicks = 0;
        this.swappingBack = false;
        this.originalSlot = -1;
        this.swapDelay = 0;
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Distance", this, 6.0d, 2.0d, 10.0d, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Cooldown (Ticks)", this, 20.0d, 0.0d, 100.0d, true));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        int slot;
        class_1657 class_746Var;
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
        }
        if (this.swappingBack) {
            this.swapDelay--;
            if (this.swapDelay <= 0) {
                mc.field_1724.method_31548().method_61496(this.originalSlot);
                mc.method_1562().method_52787(new class_2868(this.originalSlot));
                this.swappingBack = false;
            }
        }
        if (this.cooldownTicks > 0) {
            return;
        }
        Setting distSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Distance");
        double maxDist = distSetting != null ? distSetting.getValDouble() : 6.0d;
        class_1657 class_746Var2 = null;
        double minDistance = maxDist;
        for (class_1297 class_746Var3 : mc.field_1687.method_18112()) {
            if ((class_746Var3 instanceof class_1657) && (class_746Var = (class_1657) class_746Var3) != mc.field_1724 && class_746Var.method_5805()) {
                double dist = mc.field_1724.method_5739(class_746Var);
                if (dist <= maxDist && class_746Var.method_23318() - mc.field_1724.method_23318() >= 1.0d && ((class_746Var.method_6047().method_7909() instanceof class_9362) || (class_746Var.method_6079().method_7909() instanceof class_9362))) {
                    if (dist < minDistance) {
                        minDistance = dist;
                        class_746Var2 = class_746Var;
                    }
                }
            }
        }
        if (class_746Var2 != null) {
            class_243 aimPoint = class_746Var2.method_33571();
            class_243 eyes = mc.field_1724.method_33571();
            double diffX = aimPoint.field_1352 - eyes.field_1352;
            double diffY = aimPoint.field_1351 - eyes.field_1351;
            double diffZ = aimPoint.field_1350 - eyes.field_1350;
            double distXZ = Math.sqrt((diffX * diffX) + (diffZ * diffZ));
            float neededYaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0d);
            float neededPitch = (float) (-Math.toDegrees(Math.atan2(diffY, distXZ)));
            RotationManager.keepRotated(neededYaw, neededPitch, 50.0f, false);
            if (Math.abs(class_3532.method_15393(RotationManager.getServerYaw() - neededYaw)) < 20.0f && Math.abs(RotationManager.getServerPitch() - neededPitch) < 20.0f && (slot = findWindCharge()) != -1) {
                int oldSlot = mc.field_1724.method_31548().method_67532();
                if (slot != oldSlot) {
                    mc.method_1562().method_52787(new class_2868(slot));
                    mc.field_1724.method_31548().method_61496(slot);
                    this.swappingBack = true;
                    this.originalSlot = oldSlot;
                    this.swapDelay = 1;
                }
                mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                mc.field_1724.method_6104(class_1268.field_5808);
                Setting cdSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Cooldown (Ticks)");
                this.cooldownTicks = cdSetting != null ? (int) cdSetting.getValDouble() : 20;
                RotationManager.requestReturn();
            }
        }
    }

    private int findWindCharge() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() instanceof class_9239) {
                return i;
            }
        }
        return -1;
    }
}
