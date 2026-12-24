package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2625;
import net.minecraft.class_2877;
import net.minecraft.class_310;
import net.minecraft.class_7743;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoSign.class */
@Environment(EnvType.CLIENT)
public class AutoSign extends Module {
    public static String[] savedLines = null;
    public static boolean isFront = true;

    public AutoSign() {
        super("AutoSign", Category.Misc, "Automatically fills in signs with your last used text.");
    }

    public static void handleScreen(class_7743 screen) {
        if (savedLines != null && class_310.method_1551().field_1724 != null) {
            try {
                Field signField = class_7743.class.getDeclaredField("sign");
                signField.setAccessible(true);
                class_2625 signEntity = (class_2625) signField.get(screen);
                class_310.method_1551().method_1562().method_52787(new class_2877(signEntity.method_11016(), isFront, savedLines[0], savedLines[1], savedLines[2], savedLines[3]));
                screen.method_25419();
            } catch (Exception e) {
            }
        }
    }
}
