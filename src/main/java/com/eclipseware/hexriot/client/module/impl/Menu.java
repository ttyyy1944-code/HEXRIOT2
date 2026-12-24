package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.clickgui.WelcomeScreen;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.ConfigManager;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Menu.class */
@Environment(EnvType.CLIENT)
public class Menu extends Module {
    private long keyHoldStartTime;

    public Menu() {
        super("Menu", Category.Client, "Opens the ClickGUI.");
        this.keyHoldStartTime = 0L;
        setKeyBind(344);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void tickKeybind() {
        boolean isPressed;
        Module bypassMod = HexRiotClient.INSTANCE.moduleManager.getModule("Bypass");
        boolean bypassActive = bypassMod != null && bypassMod.isToggled();
        if (!bypassActive) {
            super.tickKeybind();
            return;
        }
        if (getKeyBind() == -1 || mc == null || mc.method_22683() == null || mc.field_1724 == null || mc.field_1755 != null) {
            return;
        }
        long windowHandle = 0;
        try {
            for (Field f : mc.method_22683().getClass().getDeclaredFields()) {
                if (f.getType() == Long.TYPE) {
                    f.setAccessible(true);
                    windowHandle = f.getLong(mc.method_22683());
                    break;
                }
            }
        } catch (Exception e) {
        }
        if (windowHandle == 0) {
            return;
        }
        if (getKeyBind() >= 0 && getKeyBind() <= 7) {
            isPressed = GLFW.glfwGetMouseButton(windowHandle, getKeyBind()) == 1;
        } else {
            isPressed = GLFW.glfwGetKey(windowHandle, getKeyBind()) == 1;
        }
        boolean lookingDown = mc.field_1724.method_36455() > 75.0f;
        if (!isPressed || !lookingDown) {
            this.keyHoldStartTime = 0L;
            return;
        }
        if (this.keyHoldStartTime == 0) {
            this.keyHoldStartTime = System.currentTimeMillis();
        } else if (System.currentTimeMillis() - this.keyHoldStartTime >= 5000) {
            onKeybind();
            this.keyHoldStartTime = 0L;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        if (mc.field_1724 == null) {
            setToggled(false);
            return;
        }
        if (HexRiotClient.INSTANCE.clickGui == null) {
            HexRiotClient.INSTANCE.clickGui = new Clickgui();
        }
        if (!(mc.field_1755 instanceof Clickgui)) {
            if (ConfigManager.hasCompletedWelcome()) {
                mc.method_1507(HexRiotClient.INSTANCE.clickGui);
            } else {
                mc.method_1507(new WelcomeScreen());
            }
        }
        setToggled(false);
    }
}
