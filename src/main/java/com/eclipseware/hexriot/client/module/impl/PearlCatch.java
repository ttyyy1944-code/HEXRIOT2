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
import net.minecraft.class_1799;
import net.minecraft.class_7923;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/PearlCatch.class */
@Environment(EnvType.CLIENT)
public class PearlCatch extends Module {
    private boolean active;
    private int ticksElapsed;
    private int originalSlot;
    private int windChargeSlot;
    private float targetYaw;
    private float targetPitch;

    public PearlCatch() {
        super("PearlCatch", Category.Movement);
        this.active = false;
        this.ticksElapsed = 0;
        this.originalSlot = -1;
        this.windChargeSlot = -1;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onKeybind() {
        if (mc.field_1724 == null || mc.method_1562() == null || mc.field_1761 == null || this.active) {
            return;
        }
        int pearlSlot = findItem("ender_pearl");
        this.windChargeSlot = findItem("wind_charge");
        if (pearlSlot == -1 || this.windChargeSlot == -1) {
            super.onKeybind();
            return;
        }
        this.originalSlot = ModuleUtils.getSelectedSlot();
        this.targetYaw = mc.field_1724.method_36454();
        this.targetPitch = mc.field_1724.method_36455();
        ModuleUtils.switchToSlot(pearlSlot);
        this.active = true;
        this.ticksElapsed = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!this.active || mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        mc.field_1724.method_36456(this.targetYaw);
        mc.field_1724.method_36457(this.targetPitch);
        mc.field_1724.field_5982 = this.targetYaw;
        mc.field_1724.field_6004 = this.targetPitch;
        RotationManager.keepRotated(this.targetYaw, this.targetPitch, 40.0f, false);
        this.ticksElapsed++;
        if (this.ticksElapsed == 1) {
            mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
            mc.field_1724.method_6104(class_1268.field_5808);
        }
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay (Ticks)");
        int delay = delaySetting != null ? (int) delaySetting.getValDouble() : 5;
        if (this.ticksElapsed == delay + 1) {
            ModuleUtils.switchToSlot(this.windChargeSlot);
        }
        if (this.ticksElapsed >= delay + 2) {
            mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
            mc.field_1724.method_6104(class_1268.field_5808);
            ModuleUtils.switchToSlot(this.originalSlot);
            RotationManager.requestReturn();
            this.active = false;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.active = false;
    }

    private int findItem(String targetName) {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            String itemName = class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
            if (itemName.equals(targetName)) {
                return i;
            }
        }
        return -1;
    }
}
