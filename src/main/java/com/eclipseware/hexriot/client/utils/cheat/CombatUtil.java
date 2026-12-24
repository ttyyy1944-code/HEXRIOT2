package com.eclipseware.hexriot.client.utils.cheat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/CombatUtil.class */
@Environment(EnvType.CLIENT)
public class CombatUtil {
    private static final class_310 mc = class_310.method_1551();

    public static boolean isShieldFacingAway(class_1657 target) {
        if (mc.field_1724 == null || target == null) {
            return false;
        }
        class_243 playerPos = mc.field_1724.method_33571();
        class_243 targetPos = target.method_73189();
        class_243 toPlayer = playerPos.method_1020(targetPos);
        class_243 toPlayerHorizontal = new class_243(toPlayer.field_1352, 0.0d, toPlayer.field_1350);
        if (toPlayerHorizontal.method_1027() == 0.0d) {
            return false;
        }
        class_243 toPlayerHorizontal2 = toPlayerHorizontal.method_1029();
        double yaw = Math.toRadians(target.method_36454());
        double pitch = Math.toRadians(target.method_36455());
        class_243 facing = new class_243((-Math.sin(yaw)) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)).method_1029();
        return facing.method_1026(toPlayerHorizontal2) < 0.0d;
    }

    public static class_243 getAimPoint(class_1309 entity) {
        if (entity == null) {
            return null;
        }
        double minX = entity.method_5829().field_1323;
        double minY = entity.method_5829().field_1322;
        double minZ = entity.method_5829().field_1321;
        double maxX = entity.method_5829().field_1320;
        double maxY = entity.method_5829().field_1325;
        double maxZ = entity.method_5829().field_1324;
        class_243 eyes = mc.field_1724.method_33571();
        double x = class_3532.method_15350(eyes.field_1352, minX, maxX);
        double y = class_3532.method_15350(eyes.field_1351, minY, maxY);
        double z = class_3532.method_15350(eyes.field_1350, minZ, maxZ);
        return new class_243(x, y, z);
    }

    public static float getAngleToTarget(class_243 target) {
        if (mc.field_1724 == null || target == null) {
            return Float.MAX_VALUE;
        }
        class_243 lookVec = mc.field_1724.method_5828(1.0f);
        class_243 diffVec = target.method_1020(mc.field_1724.method_33571()).method_1029();
        double dot = lookVec.method_1026(diffVec);
        return (float) Math.toDegrees(Math.acos(class_3532.method_15350(dot, -1.0d, 1.0d)));
    }

    public static boolean isTargetInFov(class_1309 entity, double fov) {
        class_243 aimPoint = getAimPoint(entity);
        return aimPoint != null && ((double) getAngleToTarget(aimPoint)) <= fov / 2.0d;
    }

    public static double getDistanceToBox(class_243 point, class_238 box) {
        double x = class_3532.method_15350(point.field_1352, box.field_1323, box.field_1320);
        double y = class_3532.method_15350(point.field_1351, box.field_1322, box.field_1325);
        double z = class_3532.method_15350(point.field_1350, box.field_1321, box.field_1324);
        return point.method_1022(new class_243(x, y, z));
    }
}
