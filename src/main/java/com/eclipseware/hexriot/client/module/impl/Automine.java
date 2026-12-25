package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_239;
import net.minecraft.class_3965;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Automine.class */
@Environment(EnvType.CLIENT)
public class Automine extends Module {
    public Automine() {
        super("Automine", Category.Misc, "Automatically holds down your attack/break key.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null) {
            return;
        }
        if (mc.field_1765 != null && mc.field_1765.method_17783() == class_239.class_240.field_1332) {
            class_3965 blockHit = mc.field_1765 instanceof class_3965 hit ? hit : null;
            if (!mc.field_1687.method_8320(blockHit.method_17777()).method_26215()) {
                mc.field_1690.field_1886.method_23481(true);
                if (mc.field_1761 != null) {
                    mc.field_1761.method_2902(blockHit.method_17777(), blockHit.method_17780());
                    mc.field_1724.method_6104(class_1268.field_5808);
                    return;
                }
                return;
            }
            return;
        }
        mc.field_1690.field_1886.method_23481(false);
        if (mc.field_1761 != null) {
            mc.field_1761.method_2925();
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1690 != null) {
            mc.field_1690.field_1886.method_23481(false);
        }
        if (mc.field_1761 != null) {
            mc.field_1761.method_2925();
        }
    }
}
