package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Flight.class */
@Environment(EnvType.CLIENT)
public class Flight extends Module {
    public Flight() {
        super("Flight", Category.Blatant, "Allows you to fly.");
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Speed", this, 1.0d, 0.1d, 5.0d, false));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null) {
            return;
        }
        Setting speedSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Speed");
        float speed = speedSetting != null ? (float) speedSetting.getValDouble() : 1.0f;
        mc.field_1724.method_31549().field_7479 = true;
        mc.field_1724.method_31549().method_7248(speed * 0.05f);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1724 != null) {
            mc.field_1724.method_31549().field_7479 = false;
        }
    }
}
