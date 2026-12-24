package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AntiBot.class */
@Environment(EnvType.CLIENT)
public class AntiBot extends Module {
    public static AntiBot INSTANCE;

    public AntiBot() {
        super("AntiBot", Category.Combat, "Prevents combat modules from targeting server bots/NPCs.");
        INSTANCE = this;
    }

    public static boolean isBot(class_1657 player) {
        if (INSTANCE == null || !INSTANCE.isToggled()) {
            return false;
        }
        String name = player.method_5477().getString();
        if (!name.matches("^[a-zA-Z0-9_]{3,16}$")) {
            return true;
        }
        if (mc.method_1562() != null && mc.method_1562().method_2871(player.method_5667()) == null) {
            return true;
        }
        return false;
    }
}
