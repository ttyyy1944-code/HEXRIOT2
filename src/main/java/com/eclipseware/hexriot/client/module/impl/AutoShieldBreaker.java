package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2824;
import net.minecraft.class_2868;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoShieldBreaker.class */
@Environment(EnvType.CLIENT)
public class AutoShieldBreaker extends Module {
    private long lastBreakTime;
    private boolean needsSwapBack;
    private long swapBackTime;
    private int originalSlot;
    private int axeSlot;
    private int ticksWaited;

    public AutoShieldBreaker() {
        super("AutoShieldBreaker", Category.Combat);
        this.lastBreakTime = 0L;
        this.needsSwapBack = false;
        this.swapBackTime = 0L;
        this.originalSlot = -1;
        this.axeSlot = -1;
        this.ticksWaited = 0;
    }

    public boolean shouldCancelAttack(class_1297 target) {
        if (!isToggled() || !(target instanceof class_1309)) {
            return false;
        }
        class_1309 livingTarget = (class_1309) target;
        if (!livingTarget.method_6039() || !isShieldBlockingUs(livingTarget, mc.field_1724)) {
            return false;
        }
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay (ms)");
        long delay = delaySetting != null ? (long) delaySetting.getValDouble() : 0L;
        if (System.currentTimeMillis() - this.lastBreakTime < delay) {
            return true;
        }
        this.axeSlot = findAxeInHotbar(mc.field_1724);
        if (this.axeSlot == -1) {
            return false;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Swap";
        int oldSlot = mc.field_1724.method_31548().method_67532();
        if (oldSlot == this.axeSlot) {
            this.lastBreakTime = System.currentTimeMillis();
            return false;
        }
        if (mode.equals("Silent")) {
            if (mc.method_1562() != null) {
                mc.method_1562().method_52787(new class_2868(this.axeSlot));
                mc.method_1562().method_52787(class_2824.method_34206(target, mc.field_1724.method_5715()));
            }
            mc.field_1724.method_31548().method_61496(this.axeSlot);
            mc.field_1724.method_6104(class_1268.field_5808);
            this.needsSwapBack = true;
            this.originalSlot = oldSlot;
            this.ticksWaited = 0;
            this.swapBackTime = 0L;
            this.lastBreakTime = System.currentTimeMillis();
            return true;
        }
        mc.field_1724.method_31548().method_61496(this.axeSlot);
        if (mc.method_1562() != null) {
            mc.method_1562().method_52787(new class_2868(this.axeSlot));
        }
        Setting swapBackSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Swap Back");
        if (swapBackSetting != null && swapBackSetting.getValBoolean()) {
            Setting swapDelaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Swap Back Delay (ms)");
            long swapDelay = swapDelaySetting != null ? (long) swapDelaySetting.getValDouble() : 150L;
            this.needsSwapBack = true;
            this.swapBackTime = System.currentTimeMillis() + swapDelay;
            this.originalSlot = oldSlot;
        }
        this.lastBreakTime = System.currentTimeMillis();
        return false;
    }

    public boolean handleAttack(class_1297 target, class_1657 player) {
        if (!isToggled() || !(target instanceof class_1309)) {
            return false;
        }
        class_1309 livingTarget = (class_1309) target;
        if (!livingTarget.method_6039() || !isShieldBlockingUs(livingTarget, player)) {
            return false;
        }
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay (ms)");
        long delay = delaySetting != null ? (long) delaySetting.getValDouble() : 0L;
        if (System.currentTimeMillis() - this.lastBreakTime < delay) {
            return false;
        }
        this.axeSlot = findAxeInHotbar(player);
        if (this.axeSlot == -1) {
            return false;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Swap";
        int oldSlot = player.method_31548().method_67532();
        if (oldSlot == this.axeSlot) {
            this.lastBreakTime = System.currentTimeMillis();
            return false;
        }
        if (mode.equals("Silent")) {
            if (mc.method_1562() != null) {
                mc.method_1562().method_52787(new class_2868(this.axeSlot));
                mc.method_1562().method_52787(class_2824.method_34206(target, player.method_5715()));
            }
            player.method_31548().method_61496(this.axeSlot);
            player.method_6104(class_1268.field_5808);
            this.needsSwapBack = true;
            this.originalSlot = oldSlot;
            this.ticksWaited = 0;
            this.swapBackTime = 0L;
            this.lastBreakTime = System.currentTimeMillis();
            return true;
        }
        player.method_31548().method_61496(this.axeSlot);
        if (mc.method_1562() != null) {
            mc.method_1562().method_52787(new class_2868(this.axeSlot));
        }
        Setting swapBackSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Swap Back");
        if (swapBackSetting != null && swapBackSetting.getValBoolean()) {
            Setting swapDelaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Swap Back Delay (ms)");
            long swapDelay = swapDelaySetting != null ? (long) swapDelaySetting.getValDouble() : 150L;
            this.needsSwapBack = true;
            this.swapBackTime = System.currentTimeMillis() + swapDelay;
            this.originalSlot = oldSlot;
        }
        this.lastBreakTime = System.currentTimeMillis();
        return false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!this.needsSwapBack || mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        if (this.swapBackTime != 0) {
            if (System.currentTimeMillis() >= this.swapBackTime) {
                mc.field_1724.method_31548().method_61496(this.originalSlot);
                mc.method_1562().method_52787(new class_2868(this.originalSlot));
                this.needsSwapBack = false;
                this.swapBackTime = 0L;
                return;
            }
            return;
        }
        this.ticksWaited++;
        if (this.ticksWaited >= 1) {
            mc.field_1724.method_31548().method_61496(this.originalSlot);
            mc.method_1562().method_52787(new class_2868(this.originalSlot));
            this.needsSwapBack = false;
            this.axeSlot = -1;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.needsSwapBack && mc.field_1724 != null && mc.method_1562() != null) {
            mc.field_1724.method_31548().method_61496(this.originalSlot);
            mc.method_1562().method_52787(new class_2868(this.originalSlot));
        }
        this.needsSwapBack = false;
        this.swapBackTime = 0L;
        this.axeSlot = -1;
    }

    private int findAxeInHotbar(class_1657 player) {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = player.method_31548().method_5438(i);
            if (stack.method_7909() instanceof class_1743) {
                return i;
            }
        }
        return -1;
    }

    private boolean isShieldBlockingUs(class_1309 target, class_1657 player) {
        class_243 attackerPos = player.method_73189();
        class_243 defenderPos = target.method_73189();
        class_243 attackerToDefender = defenderPos.method_1020(attackerPos).method_1029();
        class_243 attackerToDefender2 = new class_243(attackerToDefender.field_1352, 0.0d, attackerToDefender.field_1350);
        class_243 defenderLook = target.method_5828(1.0f);
        return attackerToDefender2.method_1026(new class_243(defenderLook.field_1352, 0.0d, defenderLook.field_1350)) < 0.0d;
    }
}
