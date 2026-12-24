package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Bypass.class */
@Environment(EnvType.CLIENT)
public class Bypass extends Module {
    public Bypass() {
        super("Bypass", Category.Client, "Hides visuals and makes GUI require looking down + 5s hold.");
    }
}
