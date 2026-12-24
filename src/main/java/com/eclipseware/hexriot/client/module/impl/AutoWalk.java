package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoWalk.class */
@Environment(EnvType.CLIENT)
public class AutoWalk extends Module {
    public AutoWalk() {
        super("AutoWalk", Category.Movement, "Automatically holds down your walk forward key.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1690 != null) {
            mc.field_1690.field_1894.method_23481(true);
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1690 != null) {
            mc.field_1690.field_1894.method_23481(false);
        }
    }
}
