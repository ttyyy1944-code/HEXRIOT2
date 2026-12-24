package com.eclipseware.hexriot.client.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2868;
import net.minecraft.class_2885;
import net.minecraft.class_2886;
import net.minecraft.class_310;
import net.minecraft.class_3965;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/ModuleUtils.class */
@Environment(EnvType.CLIENT)
public class ModuleUtils {
    public static final class_310 mc = class_310.method_1551();
    private static int lastSentSlot = -1;

    public static int findItemInHotbar(class_1792 item) {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_31574(item)) {
                return i;
            }
        }
        return -1;
    }

    public static int getSelectedSlot() {
        if (mc.field_1724 == null) {
            return 0;
        }
        return mc.field_1724.method_31548().method_67532();
    }

    public static void switchToSlot(int slot) {
        if (mc.field_1724 == null) {
            return;
        }
        mc.field_1724.method_31548().method_61496(slot);
    }

    public static void setServerSlot(int slot) {
        if (mc.field_1724 == null || mc.method_1562() == null || lastSentSlot == slot) {
            return;
        }
        mc.method_1562().method_52787(new class_2868(slot));
        lastSentSlot = slot;
    }

    public static void resetServerSlot() {
        lastSentSlot = -1;
    }

    public static float[] getRotations(class_243 from, class_243 to) {
        double diffX = to.field_1352 - from.field_1352;
        double diffY = to.field_1351 - from.field_1351;
        double diffZ = to.field_1350 - from.field_1350;
        double distXZ = Math.sqrt((diffX * diffX) + (diffZ * diffZ));
        float yaw = ((float) Math.toDegrees(Math.atan2(diffZ, diffX))) - 90.0f;
        float pitch = (float) (-Math.toDegrees(Math.atan2(diffY, distXZ)));
        return new float[]{yaw, pitch};
    }

    public static void placeBlockPacket(class_2338 pos, class_2350 face) {
        if (mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        class_3965 hitResult = new class_3965(class_243.method_24953(pos), face, pos, false);
        mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hitResult);
        mc.field_1724.method_6104(class_1268.field_5808);
    }

    public static void useItemPacket() {
        useItemPacket(mc.field_1724.method_36454(), mc.field_1724.method_36455());
    }

    public static void useItemPacket(float yaw, float pitch) {
        if (mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        class_2886 packet = new class_2886(class_1268.field_5808, 0, yaw, pitch);
        mc.method_1562().method_52787(packet);
        mc.field_1724.method_6104(class_1268.field_5808);
    }

    public static void spoofSlot(int fakeSlot) {
        if (mc.method_1562() == null || mc.field_1724 == null) {
            return;
        }
        mc.method_1562().method_52787(new class_2868(fakeSlot));
    }

    public static void spoofRestore() {
        if (mc.method_1562() == null || mc.field_1724 == null) {
            return;
        }
        int cur = getSelectedSlot();
        mc.method_1562().method_52787(new class_2868(cur));
    }

    public static void spoofPlaceBlockPacket(class_2338 pos, class_2350 face) {
        if (mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        class_3965 hitResult = new class_3965(class_243.method_24953(pos), face, pos, false);
        mc.method_1562().method_52787(new class_2885(class_1268.field_5808, hitResult, 0));
        mc.field_1724.method_6104(class_1268.field_5808);
    }
}
