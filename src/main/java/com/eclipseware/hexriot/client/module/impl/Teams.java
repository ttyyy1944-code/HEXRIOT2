package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Teams.class */
@Environment(EnvType.CLIENT)
public class Teams extends Module {
    public static Teams INSTANCE;

    public Teams() {
        super("Teams", Category.Combat, "Prevents combat modules from hitting team members.");
        INSTANCE = this;
    }

    public static boolean isTeam(class_1657 target) {
        if (INSTANCE == null || !INSTANCE.isToggled() || mc.field_1724 == null) {
            return false;
        }
        if (mc.field_1724.method_5781() != null && target.method_5781() != null && mc.field_1724.method_5781().method_1206(target.method_5781())) {
            return true;
        }
        String myName = mc.field_1724.method_5476().getString();
        String targetName = target.method_5476().getString();
        if (myName.length() >= 2 && targetName.length() >= 2 && myName.charAt(0) == 167 && targetName.charAt(0) == 167 && myName.charAt(1) == targetName.charAt(1)) {
            return true;
        }
        return false;
    }
}
