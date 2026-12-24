package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_238;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/BridgeAssist.class */
@Environment(EnvType.CLIENT)
public class BridgeAssist extends Module {
    private boolean isShifting;

    public BridgeAssist() {
        super("BridgeAssist", Category.World, "Uses Meteor's SafeWalk logic to perfectly sneak at edges.");
        this.isShifting = false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        Setting pitchCheck = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Pitch Check");
        if (pitchCheck != null && pitchCheck.getValBoolean() && mc.field_1724.method_36455() < 45.0f) {
            unShift();
            return;
        }
        Setting edgeSet = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Edge Distance");
        double edgeDistance = edgeSet != null ? edgeSet.getValDouble() : 0.25d;
        class_238 playerBox = mc.field_1724.method_5829();
        class_238 adjustedBox = playerBox.method_1012(0.0d, -mc.field_1724.method_49476(), 0.0d).method_1009(-edgeDistance, 0.0d, -edgeDistance);
        boolean closeToEdge = mc.field_1687.method_8587(mc.field_1724, adjustedBox) && mc.field_1724.method_24828();
        if (closeToEdge) {
            mc.field_1690.field_1832.method_23481(true);
            this.isShifting = true;
        } else {
            unShift();
        }
    }

    private void unShift() {
        if (this.isShifting) {
            mc.field_1690.field_1832.method_23481(false);
            this.isShifting = false;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        unShift();
    }
}
