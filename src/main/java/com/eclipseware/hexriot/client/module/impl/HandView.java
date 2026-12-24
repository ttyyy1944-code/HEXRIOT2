package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/HandView.class */
@Environment(EnvType.CLIENT)
public class HandView extends Module {
    public static HandView INSTANCE;

    public HandView() {
        super("HandView", Category.Render, "Alters the scale and position of items in your hand.");
        INSTANCE = this;
    }
}
