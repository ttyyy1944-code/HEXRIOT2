package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1671;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_9284;
import net.minecraft.class_9334;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/ElytraBoost.class */
@Environment(EnvType.CLIENT)
public class ElytraBoost extends Module {
    public ElytraBoost() {
        super("ElytraBoost", Category.Movement, "Fly like you have fireworks without 'em. Press keybind to boost.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onKeybind() {
        if (mc != null && mc.field_1724 != null && mc.field_1687 != null && mc.field_1724.method_6128()) {
            Setting levelSet = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Firework Level");
            int level = levelSet != null ? (int) levelSet.getValDouble() : 1;
            Setting soundSet = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Play Sound");
            boolean playSound = soundSet == null || soundSet.getValBoolean();
            class_1799 stack = new class_1799(class_1802.field_8639);
            stack.method_57379(class_9334.field_49616, new class_9284((byte) level, List.of()));
            class_1671 rocket = new class_1671(mc.field_1687, stack, mc.field_1724);
            mc.field_1687.method_8649(rocket);
            if (playSound) {
                mc.field_1687.method_8486(mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321(), class_3417.field_14702, class_3419.field_15256, 3.0f, 1.0f, false);
            }
        }
    }
}
