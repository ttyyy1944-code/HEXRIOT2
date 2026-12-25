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
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3965;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AnchorMacro.class */
@Environment(EnvType.CLIENT)
public class AnchorMacro extends Module {
    private Setting delaySetting;
    private Setting safeAnchor;
    private Setting autoDisable;
    private Setting silentAim;
    private Setting autoDetonate;
    private int step;
    private int ticksAssigned;
    private class_2338 targetAnchorPos;
    private int previousSlot;
    private boolean chargeAttempted;

    public AnchorMacro() {
        super("AnchorMacro", Category.Crystal, "Automatically places, charges, and detonates respawn anchors.");
        this.step = 0;
        this.ticksAssigned = 0;
        this.targetAnchorPos = null;
        this.previousSlot = 0;
        this.chargeAttempted = false;
        setSubCategory("Semi-Blatant");
        this.delaySetting = new Setting("Delay Ticks", this, 1.0d, 0.0d, 5.0d, true);
        this.safeAnchor = new Setting("Safe Anchor", this, true);
        this.autoDisable = new Setting("Auto Disable", this, true);
        this.silentAim = new Setting("Silent Aim", this, true);
        this.autoDetonate = new Setting("Auto Detonate", this, true);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.delaySetting);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.safeAnchor);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.autoDisable);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.silentAim);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.autoDetonate);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        this.step = 0;
        this.ticksAssigned = 0;
        this.targetAnchorPos = null;
        this.previousSlot = ModuleUtils.getSelectedSlot();
        this.chargeAttempted = false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        int iIntValue;
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        if (this.targetAnchorPos == null) {
            class_3965 class_3965Var = mc.field_1765 instanceof class_3965 hit ? hit : null;
            if (class_3965Var != null && class_3965Var.method_17783() == class_239.class_240.field_1332) {
                this.targetAnchorPos = class_3965Var.method_17777().method_10093(class_3965Var.method_17780());
            } else {
                if (this.autoDisable.getValBoolean()) {
                    setToggled(false);
                    return;
                }
                return;
            }
        }
        if (this.ticksAssigned > 0) {
            this.ticksAssigned--;
            return;
        }
        class_2680 currentPosState = mc.field_1687.method_8320(this.targetAnchorPos);
        if (this.step == 0) {
            if (currentPosState.method_27852(class_2246.field_23152)) {
                this.step = 1;
                this.chargeAttempted = false;
                this.ticksAssigned = (int) this.delaySetting.getValDouble();
                return;
            }
            int anchorSlot = ModuleUtils.findItemInHotbar(class_1802.field_23141);
            if (anchorSlot == -1) {
                if (this.autoDisable.getValBoolean()) {
                    setToggled(false);
                    return;
                }
                return;
            }
            if (this.silentAim.getValBoolean()) {
                aimAt(this.targetAnchorPos);
            }
            this.previousSlot = ModuleUtils.getSelectedSlot();
            ModuleUtils.switchToSlot(anchorSlot);
            class_2350 approachFace = class_2350.field_11036;
            class_2338 supportPos = this.targetAnchorPos.method_10074();
            class_3965 class_3965Var2 = mc.field_1765 instanceof class_3965 hit ? hit : null;
            if (class_3965Var2 instanceof class_3965) {
                class_3965 bhr = class_3965Var2;
                approachFace = bhr.method_17780();
                supportPos = this.targetAnchorPos.method_10093(approachFace.method_10153());
            }
            ModuleUtils.placeBlockPacket(supportPos, approachFace);
            this.step = 1;
            this.chargeAttempted = false;
            this.ticksAssigned = (int) this.delaySetting.getValDouble();
            return;
        }
        if (this.step == 1) {
            if (!currentPosState.method_27852(class_2246.field_23152)) {
                this.step = 0;
                this.chargeAttempted = false;
                this.targetAnchorPos = null;
                return;
            }
            if (currentPosState.method_28498(class_2741.field_23187)) {
                iIntValue = ((Integer) currentPosState.method_11654(class_2741.field_23187)).intValue();
            } else {
                iIntValue = 0;
            }
            int charges = iIntValue;
            if (charges <= 0 && !this.chargeAttempted) {
                int glowstoneSlot = ModuleUtils.findItemInHotbar(class_1802.field_8801);
                if (glowstoneSlot == -1) {
                    if (this.autoDisable.getValBoolean()) {
                        setToggled(false);
                        return;
                    }
                    return;
                }
                if (this.silentAim.getValBoolean()) {
                    aimAt(this.targetAnchorPos);
                }
                ModuleUtils.switchToSlot(glowstoneSlot);
                class_3965 hit = new class_3965(class_243.method_24953(this.targetAnchorPos), class_2350.field_11036, this.targetAnchorPos, false);
                mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
                mc.field_1724.method_6104(class_1268.field_5808);
                this.chargeAttempted = true;
                this.ticksAssigned = (int) this.delaySetting.getValDouble();
                return;
            }
            if (this.safeAnchor.getValBoolean() && charges > 0) {
                this.step = 2;
                this.ticksAssigned = (int) this.delaySetting.getValDouble();
                return;
            } else {
                this.step = 2;
                this.ticksAssigned = (int) this.delaySetting.getValDouble();
                return;
            }
        }
        if (this.step == 2) {
            int fallbackSlot = this.previousSlot;
            if (fallbackSlot < 0 || fallbackSlot > 8) {
                fallbackSlot = ModuleUtils.getSelectedSlot();
            }
            if (mc.field_1724.method_31548().method_5438(fallbackSlot).method_31574(class_1802.field_8801) || mc.field_1724.method_31548().method_5438(fallbackSlot).method_31574(class_1802.field_23141)) {
                for (int i = 0; i < 9; i++) {
                    if (!mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8801) && !mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_23141)) {
                        fallbackSlot = i;
                        break;
                    }
                }
            }
            if (fallbackSlot >= 0 && fallbackSlot < 9) {
                ModuleUtils.switchToSlot(fallbackSlot);
            }
            if (this.autoDetonate.getValBoolean()) {
                if (this.silentAim.getValBoolean()) {
                    aimAt(this.targetAnchorPos);
                }
                class_3965 hit2 = new class_3965(class_243.method_24953(this.targetAnchorPos), class_2350.field_11036, this.targetAnchorPos, false);
                mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit2);
                mc.field_1724.method_6104(class_1268.field_5808);
            }
            if (this.previousSlot >= 0 && this.previousSlot < 9) {
                ModuleUtils.switchToSlot(this.previousSlot);
            }
            this.step = 0;
            this.chargeAttempted = false;
            this.targetAnchorPos = null;
            if (this.autoDisable.getValBoolean()) {
                setToggled(false);
            }
        }
    }

    private void aimAt(class_2338 pos) {
        float[] rots = ModuleUtils.getRotations(mc.field_1724.method_33571(), class_243.method_24953(pos));
        RotationManager.keepRotated(rots[0], rots[1], 180.0f, false);
    }
}
