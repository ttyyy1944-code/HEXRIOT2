package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AntiTranslationKey.class */
@Environment(EnvType.CLIENT)
public class AntiTranslationKey extends Module {
    public AntiTranslationKey() {
        super("AntiTranslationKey", Category.Misc, "Prevents servers from crashing you with malformed translation strings.");
    }
}
