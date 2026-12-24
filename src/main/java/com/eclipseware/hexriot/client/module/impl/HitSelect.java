package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_304;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/HitSelect.class */
@Environment(EnvType.CLIENT)
public class HitSelect extends Module {
    private boolean wasHit;
    private int punishDelayTicks;
    private int lastHurtTime;

    public HitSelect() {
        super("HitSelect", Category.Combat);
        this.wasHit = false;
        this.punishDelayTicks = 0;
        this.lastHurtTime = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!isToggled() || mc.field_1724 == null) {
            return;
        }
        if (mc.field_1724.field_6235 > 0 && this.lastHurtTime == 0) {
            this.wasHit = true;
            this.punishDelayTicks = 0;
        }
        this.lastHurtTime = mc.field_1724.field_6235;
        if (this.wasHit) {
            this.punishDelayTicks++;
        }
    }

    public boolean canAttack(class_1297 target) {
        if (!isToggled() || mc.field_1724 == null) {
            return true;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "HurtTime";
        Setting autoPunishSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Auto Punish");
        if (autoPunishSetting != null && autoPunishSetting.getValBoolean() && this.wasHit) {
            Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Punish Delay (Ticks)");
            int punishDelay = delaySetting != null ? (int) delaySetting.getValDouble() : 3;
            if (this.punishDelayTicks < punishDelay) {
                return false;
            }
            this.wasHit = false;
            return true;
        }
        if (target instanceof class_1309) {
            class_1309 livingTarget = (class_1309) target;
            if (mode.equals("Criticals")) {
                return (mc.field_1724.method_24828() || mc.field_1724.method_18798().field_1351 >= 0.0d || mc.field_1724.method_6101() || mc.field_1724.method_5799()) ? false : true;
            }
            if (mode.equals("HurtTime")) {
                Setting hurtTimeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Max HurtTime");
                int maxHurtTime = hurtTimeSetting != null ? (int) hurtTimeSetting.getValDouble() : 5;
                return livingTarget.field_6235 <= maxHurtTime;
            }
            return true;
        }
        return true;
    }

    public void performPunishAttack() {
        class_304 attackKey = mc.field_1690.field_1886;
        class_304.method_1420(attackKey.method_1429());
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.wasHit = false;
        this.punishDelayTicks = 0;
        this.lastHurtTime = 0;
    }
}
