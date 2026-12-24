package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.cheat.AntiCheatProfile;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1324;
import net.minecraft.class_5134;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Reach.class */
@Environment(EnvType.CLIENT)
public class Reach extends Module {
    private static final double BASE_ENTITY = 3.0d;
    private static final double BASE_BLOCK = 4.5d;

    public Reach() {
        super("Reach", Category.Combat, "Slightly increases your interaction range.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc == null || mc.field_1724 == null) {
            return;
        }
        Setting reachSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Distance");
        double rawExtra = reachSetting != null ? reachSetting.getValDouble() : 0.3d;
        double extra = Math.min(rawExtra, AntiCheatProfile.safeReachExtra());
        if (isToggled()) {
            double noise = (Math.random() - 0.5d) * 0.02d;
            ((class_1324) Objects.requireNonNull(mc.field_1724.method_5996(class_5134.field_47758))).method_6192(BASE_BLOCK + extra + noise);
            ((class_1324) Objects.requireNonNull(mc.field_1724.method_5996(class_5134.field_47759))).method_6192(BASE_ENTITY + extra + noise);
        } else {
            ((class_1324) Objects.requireNonNull(mc.field_1724.method_5996(class_5134.field_47758))).method_6192(BASE_BLOCK);
            ((class_1324) Objects.requireNonNull(mc.field_1724.method_5996(class_5134.field_47759))).method_6192(BASE_ENTITY);
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1724 != null) {
            ((class_1324) Objects.requireNonNull(mc.field_1724.method_5996(class_5134.field_47758))).method_6192(BASE_BLOCK);
            ((class_1324) Objects.requireNonNull(mc.field_1724.method_5996(class_5134.field_47759))).method_6192(BASE_ENTITY);
        }
    }
}
