package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Scaffold.class */
@Environment(EnvType.CLIENT)
public class Scaffold extends Module {
    public Scaffold() {
        super("Scaffold", Category.World, "Macro: Holds S, enables BridgeAssist & FastPlace.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        Module bridgeAssist = HexRiotClient.INSTANCE.moduleManager.getModule("BridgeAssist");
        Module fastPlace = HexRiotClient.INSTANCE.moduleManager.getModule("FastPlace");
        if (bridgeAssist != null && !bridgeAssist.isToggled()) {
            bridgeAssist.toggle();
        }
        if (fastPlace == null || fastPlace.isToggled()) {
            return;
        }
        fastPlace.toggle();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc != null && mc.field_1724 != null && mc.field_1755 == null) {
            mc.field_1690.field_1881.method_23481(true);
            mc.field_1690.field_1904.method_23481(true);
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        Module bridgeAssist = HexRiotClient.INSTANCE.moduleManager.getModule("BridgeAssist");
        Module fastPlace = HexRiotClient.INSTANCE.moduleManager.getModule("FastPlace");
        if (bridgeAssist != null && bridgeAssist.isToggled()) {
            bridgeAssist.toggle();
        }
        if (fastPlace != null && fastPlace.isToggled()) {
            fastPlace.toggle();
        }
        if (mc.field_1690 != null) {
            mc.field_1690.field_1881.method_23481(false);
            mc.field_1690.field_1904.method_23481(false);
        }
    }
}
