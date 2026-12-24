package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_243;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/BoatFly.class */
@Environment(EnvType.CLIENT)
public class BoatFly extends Module {
    public BoatFly() {
        super("BoatFly", Category.Blatant, "Allows boats to fly.");
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Speed", this, 1.0d, 0.1d, 5.0d, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Up Speed", this, 0.5d, 0.1d, 2.0d, false));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        double motionX;
        double motionZ;
        if (mc.field_1724 != null && mc.field_1724.method_5854() != null && mc.field_1724.method_5854().method_5864().toString().contains("boat")) {
            class_1297 boat = mc.field_1724.method_5854();
            Setting speedSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Speed");
            Setting upSpeedSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Up Speed");
            double speed = speedSetting != null ? speedSetting.getValDouble() : 1.0d;
            double upSpeed = upSpeedSetting != null ? upSpeedSetting.getValDouble() : 0.5d;
            boat.method_5875(true);
            class_243 velocity = boat.method_18798();
            double d = velocity.field_1352;
            double motionY = 0.0d;
            double d2 = velocity.field_1350;
            if (mc.field_1690.field_1903.method_1434()) {
                motionY = upSpeed;
            } else if (mc.field_1690.field_1867.method_1434()) {
                motionY = -upSpeed;
            }
            if (mc.field_1690.field_1894.method_1434() || mc.field_1690.field_1881.method_1434() || mc.field_1690.field_1913.method_1434() || mc.field_1690.field_1849.method_1434()) {
                float yaw = mc.field_1724.method_36454();
                double radians = Math.toRadians(yaw);
                motionX = (-Math.sin(radians)) * speed;
                motionZ = Math.cos(radians) * speed;
            } else {
                motionX = 0.0d;
                motionZ = 0.0d;
            }
            boat.method_18799(new class_243(motionX, motionY, motionZ));
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1724 != null && mc.field_1724.method_5854() != null && mc.field_1724.method_5854().method_5864().toString().contains("boat")) {
            class_1297 boat = mc.field_1724.method_5854();
            boat.method_5875(false);
        }
    }
}
