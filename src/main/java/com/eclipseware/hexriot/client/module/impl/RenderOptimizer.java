package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/RenderOptimizer.class */
@Environment(EnvType.CLIENT)
public class RenderOptimizer extends Module {
    public static RenderOptimizer INSTANCE;

    public RenderOptimizer() {
        super("RenderOptimizer", Category.Render, "Optimizes standard UI rendering and overlays.");
        INSTANCE = this;
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("No Scoreboard", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("No Hurt Cam", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("No Bobbing", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Low Fire", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Low Shield", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Low Totem", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Fast Totem Anim", this, true));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        Setting noBob;
        if (isToggled() && mc.field_1724 != null && (noBob = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "No Bobbing")) != null && noBob.getValBoolean() && ((Boolean) mc.field_1690.method_42448().method_41753()).booleanValue()) {
            mc.field_1690.method_42448().method_41748(false);
        }
    }
}
