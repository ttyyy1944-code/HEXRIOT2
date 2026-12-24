package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_239;
import net.minecraft.class_7923;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Weapons.class */
@Environment(EnvType.CLIENT)
public class Weapons extends Module {
    public Weapons() {
        super("Weapons", Category.Combat, "Automatically manages weapons, such as axes for shields.");
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Auto Axe", this, true));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        Setting autoAxe;
        int axeSlot;
        if (mc.field_1724 != null && mc.field_1687 != null && (autoAxe = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Auto Axe")) != null && autoAxe.getValBoolean() && mc.field_1690.field_1886.method_1434() && mc.field_1765 != null && mc.field_1765.method_17783() == class_239.class_240.field_1331) {
            class_1657 class_1657VarMethod_17782 = mc.field_1765.method_17782();
            if (class_1657VarMethod_17782 instanceof class_1657) {
                class_1657 player = class_1657VarMethod_17782;
                if (player.method_6039() && (axeSlot = findAxe()) != -1 && axeSlot != mc.field_1724.method_31548().method_67532()) {
                    mc.field_1724.method_31548().method_61496(axeSlot);
                }
            }
        }
    }

    private int findAxe() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960() && class_7923.field_41178.method_10221(stack.method_7909()).method_12832().contains("axe")) {
                return i;
            }
        }
        return -1;
    }
}
