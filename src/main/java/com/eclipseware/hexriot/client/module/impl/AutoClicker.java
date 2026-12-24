package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_304;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoClicker.class */
@Environment(EnvType.CLIENT)
public class AutoClicker extends Module {
    private long lastClickTime;
    private long nextDelay;

    public AutoClicker() {
        super("AutoClicker", Category.Combat, "Automatically clicks for you with randomized CPS.");
        this.lastClickTime = 0L;
        this.nextDelay = 0L;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1755 != null) {
            return;
        }
        Setting requireClick = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Require Click");
        Setting buttonSet = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Button");
        boolean leftClick = buttonSet == null || buttonSet.getValString().equals("Left");
        class_304 targetKey = leftClick ? mc.field_1690.field_1886 : mc.field_1690.field_1904;
        if ((requireClick == null || !requireClick.getValBoolean() || targetKey.method_1434()) && System.currentTimeMillis() - this.lastClickTime >= this.nextDelay) {
            class_304.method_1420(targetKey.method_1429());
            this.lastClickTime = System.currentTimeMillis();
            Setting minCpsSet = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Min CPS");
            Setting maxCpsSet = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Max CPS");
            double minCps = minCpsSet != null ? minCpsSet.getValDouble() : 9.0d;
            double maxCps = maxCpsSet != null ? maxCpsSet.getValDouble() : 14.0d;
            if (minCps > maxCps) {
                minCps = maxCps;
                maxCps = minCps;
            }
            double randomCps = minCps + (Math.random() * (maxCps - minCps));
            this.nextDelay = (long) (1000.0d / Math.max(1.0d, randomCps + (Math.random() - 0.5d)));
        }
    }
}
