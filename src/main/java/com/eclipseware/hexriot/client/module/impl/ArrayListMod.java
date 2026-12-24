package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/ArrayListMod.class */
@Environment(EnvType.CLIENT)
public class ArrayListMod extends Module {
    public ArrayListMod() {
        super("ArrayList", Category.Render);
        toggle();
    }
}
