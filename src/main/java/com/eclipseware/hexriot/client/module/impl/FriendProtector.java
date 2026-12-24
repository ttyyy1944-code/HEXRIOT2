package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.FriendManager;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/FriendProtector.class */
@Environment(EnvType.CLIENT)
public class FriendProtector extends Module {
    private boolean wasMidDown;

    public FriendProtector() {
        super("Filter", Category.Misc, "Middle-click players to add/remove friends. Friends bypass all modules.");
        this.wasMidDown = false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        class_746 class_746Var;
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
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
        boolean midDown = GLFW.glfwGetMouseButton(window, 2) == 1;
        if (midDown && !this.wasMidDown && mc.field_1765 != null && mc.field_1765.method_17783() == class_239.class_240.field_1331) {
            class_746 class_746VarMethod_17782 = mc.field_1765.method_17782();
            if ((class_746VarMethod_17782 instanceof class_1657) && (class_746Var = (class_1657) class_746VarMethod_17782) != mc.field_1724) {
                String name = class_746Var.method_7334().name();
                FriendManager.toggleFriend(name);
                if (mc.field_1724 != null) {
                    String action = FriendManager.isFriend(name) ? "§aAdded" : "§cRemoved";
                    mc.field_1724.method_7353(class_2561.method_43470("§d[Friends] " + action + " §f" + name), false);
                }
            }
        }
        this.wasMidDown = midDown;
    }
}
