package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/NoParticles.class */
@Environment(EnvType.CLIENT)
public class NoParticles extends Module {
    public NoParticles() {
        super("NoParticles", Category.Render, "Disables all client particle rendering.");
    }
}
