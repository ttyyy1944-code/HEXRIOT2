package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.clickgui.ConfigGui;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Configurator.class */
@Environment(EnvType.CLIENT)
public class Configurator extends Module {
    public Configurator() {
        super("Config Menu", Category.Configs);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        if (mc.field_1687 != null && mc.field_1724 != null) {
            if (mc.field_1755 != null) {
                mc.field_1755.method_25419();
            }
            mc.method_1507(new ConfigGui());
        }
        setToggled(false);
    }
}
