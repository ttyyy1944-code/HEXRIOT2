package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/LowFire.class */
@Environment(EnvType.CLIENT)
public class LowFire extends Module {
    public LowFire() {
        super("LowFire", Category.Render, "Removes the on-screen fire overlay while burning.");
    }
}
