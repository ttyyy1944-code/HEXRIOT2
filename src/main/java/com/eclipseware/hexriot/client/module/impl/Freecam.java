package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_745;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Freecam.class */
@Environment(EnvType.CLIENT)
public class Freecam extends Module {
    private class_243 savedPos;
    private float savedYaw;
    private float savedPitch;
    private class_745 dummy;

    public Freecam() {
        super("Freecam", Category.Render, "Leaves your body behind while your camera flies freely.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        this.savedPos = mc.field_1724.method_73189();
        this.savedYaw = mc.field_1724.method_36454();
        this.savedPitch = mc.field_1724.method_36455();
        this.dummy = new class_745(mc.field_1687, mc.field_1724.method_7334());
        this.dummy.method_33574(this.savedPos);
        this.dummy.method_36456(this.savedYaw);
        this.dummy.method_36457(this.savedPitch);
        this.dummy.method_5847(mc.field_1724.method_5791());
        this.dummy.method_31548().method_7377(mc.field_1724.method_31548());
        mc.field_1687.method_53875(this.dummy);
        mc.field_1724.method_31549().field_7479 = true;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        mc.field_1724.method_33574(this.savedPos);
        mc.field_1724.method_36456(this.savedYaw);
        mc.field_1724.method_36457(this.savedPitch);
        mc.field_1724.method_31549().field_7479 = false;
        mc.field_1724.method_18800(0.0d, 0.0d, 0.0d);
        if (this.dummy != null) {
            mc.field_1687.method_2945(this.dummy.method_5628(), class_1297.class_5529.field_26999);
            this.dummy = null;
        }
    }
}
