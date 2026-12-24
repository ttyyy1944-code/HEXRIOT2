package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1819;
import net.minecraft.class_310;
import net.minecraft.class_7923;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/InventoryUtil.class */
@Environment(EnvType.CLIENT)
public class InventoryUtil {
    private static final class_310 mc = class_310.method_1551();
    private static final int HOTBAR_SIZE = 9;

    public static int findItemInHotbar(class_1792 item) {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960() && stack.method_7909() == item) {
                return i;
            }
        }
        return -1;
    }

    public static int findAxeInHotbar() {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() instanceof class_1743) {
                return i;
            }
        }
        return -1;
    }

    public static int findSwordInHotbar() {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960() && getItemName(stack).contains("sword")) {
                return i;
            }
        }
        return -1;
    }

    public static int findWeaponInHotbar() {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960() && (getItemName(stack).contains("sword") || (stack.method_7909() instanceof class_1743))) {
                return i;
            }
        }
        return -1;
    }

    public static boolean hasWeapon() {
        return findWeaponInHotbar() != -1;
    }

    public static boolean isHoldingWeapon() {
        if (mc.field_1724 == null) {
            return false;
        }
        class_1799 stack = mc.field_1724.method_6047();
        return !stack.method_7960() && (getItemName(stack).contains("sword") || (stack.method_7909() instanceof class_1743));
    }

    public static String getItemName(class_1799 stack) {
        return stack.method_7960() ? "" : class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
    }

    public static boolean isShieldInHotbar() {
        if (mc.field_1724 == null) {
            return false;
        }
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960() && (stack.method_7909() instanceof class_1819)) {
                return true;
            }
        }
        return false;
    }

    public static int findItemContaining(String name) {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960() && getItemName(stack).contains(name)) {
                return i;
            }
        }
        return -1;
    }
}
