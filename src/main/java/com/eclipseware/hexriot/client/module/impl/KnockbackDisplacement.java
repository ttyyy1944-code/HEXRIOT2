package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_3532;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/KnockbackDisplacement.class */
@Environment(EnvType.CLIENT)
public class KnockbackDisplacement extends Module {
    private int cooldown;

    public KnockbackDisplacement() {
        super("KBDisplacement", Category.Combat, "Silently displaces knockback direction on hit.");
        this.cooldown = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (this.cooldown > 0) {
            this.cooldown--;
        }
    }

    public float[] getFlipRotation(class_1297 target) {
        float yaw;
        float pitch;
        if (this.cooldown > 0) {
            return null;
        }
        double dx = target.method_23317() - mc.field_1724.method_23317();
        double dz = target.method_23321() - mc.field_1724.method_23321();
        float yawToTarget = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0d);
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Pull";
        switch (mode) {
            case "Pull":
                yaw = yawToTarget + 180.0f;
                pitch = mc.field_1724.method_36455();
                break;
            case "Upward":
                yaw = yawToTarget;
                pitch = -70.0f;
                break;
            case "Horizontal":
                yaw = yawToTarget + 90.0f;
                pitch = mc.field_1724.method_36455();
                break;
            default:
                Setting cy = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Custom Yaw");
                Setting cp = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Custom Pitch");
                yaw = mc.field_1724.method_36454() + (cy != null ? (float) cy.getValDouble() : 0.0f);
                pitch = mc.field_1724.method_36455() + (cp != null ? (float) cp.getValDouble() : 0.0f);
                break;
        }
        Setting cdSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Cooldown (Ticks)");
        this.cooldown = cdSetting != null ? (int) cdSetting.getValDouble() : 15;
        float gcd = RotationManager.getGCD();
        if (gcd < 0.001f) {
            gcd = 0.15f;
        }
        return new float[]{class_3532.method_15393(Math.round(yaw / gcd) * gcd), class_3532.method_15363(Math.round(pitch / gcd) * gcd, -90.0f, 90.0f)};
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.cooldown = 0;
    }
}
