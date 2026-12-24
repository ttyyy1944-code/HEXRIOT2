package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/SilentAimbot.class */
@Environment(EnvType.CLIENT)
public class SilentAimbot extends Module {
    public SilentAimbot() {
        super("SilentAimbot", Category.Combat, "Automatically toggles SilentAim and Triggerbot.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        Module silentAim = HexRiotClient.INSTANCE.moduleManager.getModule("SilentAim");
        Module triggerbot = HexRiotClient.INSTANCE.moduleManager.getModule("Triggerbot");
        if (silentAim != null) {
            silentAim.setToggled(true);
        }
        if (triggerbot != null) {
            triggerbot.setToggled(true);
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        Module silentAim = HexRiotClient.INSTANCE.moduleManager.getModule("SilentAim");
        Module triggerbot = HexRiotClient.INSTANCE.moduleManager.getModule("Triggerbot");
        if (silentAim != null) {
            silentAim.setToggled(false);
        }
        if (triggerbot != null) {
            triggerbot.setToggled(false);
        }
    }
}
