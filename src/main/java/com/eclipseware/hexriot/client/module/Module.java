package com.eclipseware.hexriot.client.module;

import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/Module.class */
@Environment(EnvType.CLIENT)
public class Module {
    private String name;
    private Category category;
    private String subCategory;
    private String description;
    private int keyBind;
    private boolean toggled;
    private boolean wasKeyPressed;
    private boolean hidden;
    public static class_310 mc;

    public Module(String name, Category category, String description) {
        this.name = name;
        this.category = category;
        this.subCategory = "";
        this.description = description;
        this.keyBind = -1;
        this.toggled = false;
        this.hidden = false;
    }

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
        this.subCategory = "";
        this.description = "";
        this.keyBind = -1;
        this.toggled = false;
        this.hidden = false;
    }

    public Module(String name, Category category, String description, boolean hidden) {
        this.name = name;
        this.category = category;
        this.subCategory = "";
        this.description = description;
        this.keyBind = -1;
        this.toggled = false;
        this.hidden = hidden;
    }

    public void toggle() {
        this.toggled = !this.toggled;
        if (this.toggled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onTick() {
    }

    public void onKeybind() {
        toggle();
    }

    public void tickKeybind() {
        boolean isPressed;
        if (this.keyBind == -1 || mc == null || mc.method_22683() == null) {
            return;
        }
        if (mc.field_1755 != null) {
            this.wasKeyPressed = false;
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
        if (this.keyBind >= 0 && this.keyBind <= 7) {
            isPressed = GLFW.glfwGetMouseButton(windowHandle, this.keyBind) == 1;
        } else {
            isPressed = GLFW.glfwGetKey(windowHandle, this.keyBind) == 1;
        }
        if (isPressed && !this.wasKeyPressed) {
            onKeybind();
        }
        this.wasKeyPressed = isPressed;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return this.category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getSubCategory() {
        return this.subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getKeyBind() {
        return this.keyBind;
    }

    public void setKeyBind(int keyBind) {
        this.keyBind = keyBind;
    }

    public boolean isToggled() {
        return this.toggled;
    }

    public void setToggled(boolean toggled) {
        this.toggled = toggled;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }
}
