package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/FastPlace.class */
@Environment(EnvType.CLIENT)
public class FastPlace extends Module {
    public static FastPlace INSTANCE;

    public FastPlace() {
        super("FastPlace", Category.World, "Removes the right-click delay for placing blocks.");
        INSTANCE = this;
    }
}
