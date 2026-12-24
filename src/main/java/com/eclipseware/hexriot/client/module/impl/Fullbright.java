package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1293;
import net.minecraft.class_1294;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Fullbright.class */
@Environment(EnvType.CLIENT)
public class Fullbright extends Module {
    public Fullbright() {
        super("Fullbright", Category.Render, "Lights up your world like it's daytime!");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null) {
            return;
        }
        mc.field_1724.method_6092(new class_1293(class_1294.field_5925, 999999, 0, false, false, false));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1724 != null) {
            mc.field_1724.method_6016(class_1294.field_5925);
        }
    }
}
