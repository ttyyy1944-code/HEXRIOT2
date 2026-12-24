package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/NPC.class */
@Environment(EnvType.CLIENT)
public class NPC extends Module {
    public NPC() {
        super("NPC", Category.Combat, "Allows combat modules to target non-player entities.");
    }
}
