package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/JumpReset.class */
@Environment(EnvType.CLIENT)
public class JumpReset extends Module {
    private int hitsInTrade;
    private long lastHitTime;
    private boolean shouldJump;
    private int jumpDelayTicks;

    public JumpReset() {
        super("JumpReset", Category.Combat, "Converts horizontal KB into vertical KB by jumping on specific hits.");
        this.hitsInTrade = 0;
        this.lastHitTime = 0L;
        this.shouldJump = false;
        this.jumpDelayTicks = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!isToggled() || mc.field_1724 == null || mc.field_1690 == null) {
            return;
        }
        Setting timeoutSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Trade Timeout (ms)");
        long timeout = timeoutSetting != null ? (long) timeoutSetting.getValDouble() : 500L;
        if (System.currentTimeMillis() - this.lastHitTime > timeout) {
            this.hitsInTrade = 0;
        }
        if (this.shouldJump && mc.field_1724.method_24828()) {
            Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay (Ticks)");
            int delay = delaySetting != null ? (int) delaySetting.getValDouble() : 0;
            if (this.jumpDelayTicks >= delay) {
                mc.field_1724.method_6043();
                this.shouldJump = false;
                this.jumpDelayTicks = 0;
                return;
            }
            this.jumpDelayTicks++;
        }
    }

    public void onKnockback() {
        if (!isToggled() || mc.field_1724 == null || System.currentTimeMillis() - this.lastHitTime < 50) {
            return;
        }
        this.hitsInTrade++;
        this.lastHitTime = System.currentTimeMillis();
        Setting chanceSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Chance (%)");
        double chance = chanceSetting != null ? chanceSetting.getValDouble() : 100.0d;
        if (Math.random() * 100.0d > chance) {
            return;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Smart";
        if (mode.equals("Classic")) {
            if (mc.field_1724.method_24828()) {
                mc.field_1724.method_6043();
                return;
            }
            return;
        }
        if (mode.equals("Smart")) {
            Setting resetHitSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Reset Hit");
            int resetHit = resetHitSetting != null ? (int) resetHitSetting.getValDouble() : 2;
            Setting maxTradeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Max Trade Length");
            int maxTrade = maxTradeSetting != null ? (int) maxTradeSetting.getValDouble() : 4;
            if (this.hitsInTrade > maxTrade) {
                this.shouldJump = false;
                return;
            }
            Setting shortTradeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Short Trade Reset");
            boolean shortTrade = shortTradeSetting != null && shortTradeSetting.getValBoolean();
            if (this.hitsInTrade == resetHit || (shortTrade && this.hitsInTrade <= 2)) {
                this.shouldJump = true;
                this.jumpDelayTicks = 0;
                return;
            }
            return;
        }
        if (mc.field_1724.method_24828()) {
            mc.field_1724.method_6043();
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.shouldJump = false;
        this.jumpDelayTicks = 0;
        this.hitsInTrade = 0;
        if (mc.field_1690 != null && mc.field_1690.field_1903 != null) {
            mc.field_1690.field_1903.method_23481(false);
        }
    }
}
