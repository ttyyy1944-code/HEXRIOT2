package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_408;
import net.minecraft.class_471;
import net.minecraft.class_498;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/GUIMove.class */
@Environment(EnvType.CLIENT)
public class GUIMove extends Module {
    public GUIMove() {
        super("GUIMove", Category.Movement, "Allows you to walk and jump while in menus.");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1755 != null && !(mc.field_1755 instanceof class_408) && !(mc.field_1755 instanceof class_498) && !(mc.field_1755 instanceof class_471)) {
            long window = 0;
            try {
                for (Field f : mc.method_22683().getClass().getDeclaredFields()) {
                    if (f.getType() == Long.TYPE) {
                        f.setAccessible(true);
                        window = f.getLong(mc.method_22683());
                        break;
                    }
                }
            } catch (Exception e) {
            }
            if (window == 0) {
                return;
            }
            mc.field_1690.field_1894.method_23481(GLFW.glfwGetKey(window, mc.field_1690.field_1894.method_1429().method_1444()) == 1);
            mc.field_1690.field_1881.method_23481(GLFW.glfwGetKey(window, mc.field_1690.field_1881.method_1429().method_1444()) == 1);
            mc.field_1690.field_1913.method_23481(GLFW.glfwGetKey(window, mc.field_1690.field_1913.method_1429().method_1444()) == 1);
            mc.field_1690.field_1849.method_23481(GLFW.glfwGetKey(window, mc.field_1690.field_1849.method_1429().method_1444()) == 1);
            mc.field_1690.field_1903.method_23481(GLFW.glfwGetKey(window, mc.field_1690.field_1903.method_1429().method_1444()) == 1);
            mc.field_1690.field_1867.method_23481(GLFW.glfwGetKey(window, mc.field_1690.field_1867.method_1429().method_1444()) == 1);
        }
    }
}
