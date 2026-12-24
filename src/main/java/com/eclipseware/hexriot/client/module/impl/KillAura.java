package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FriendManager;
import com.eclipseware.hexriot.client.utils.RotationManager;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3966;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/KillAura.class */
@Environment(EnvType.CLIENT)
public class KillAura extends Module {
    private class_1309 target;
    private long lastAttackTime;
    private long nextDelay;
    private int readyTicks;

    public KillAura() {
        super("KillAura", Category.Combat, "Automatically attacks entities around you.");
        this.lastAttackTime = 0L;
        this.nextDelay = 0L;
        this.readyTicks = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.target = null;
        RotationManager.requestReturn();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1724.method_29504()) {
            return;
        }
        double range = getSettingDouble("Range");
        boolean modernMode = getSettingCombo("Combat System").equalsIgnoreCase("Modern (1.9+)");
        boolean critOnly = getSettingBoolean("Criticals Only");
        float turnSpeed = (float) getSettingDouble("Turn Speed");
        boolean moveCorrect = getSettingBoolean("Movement Correction");
        this.target = getBestTarget(range);
        if (this.target == null) {
            return;
        }
        class_243 targetPos = this.target.method_73189().method_1031(0.0d, this.target.method_17682() / 2.0f, 0.0d);
        float[] rotations = getRotationsTo(targetPos);
        RotationManager.keepRotated(rotations[0], rotations[1], turnSpeed, moveCorrect);
        if (isWeaponReady(modernMode)) {
            if (!(critOnly && (mc.field_1724.method_24828() || mc.field_1724.field_6017 <= 0.0d || mc.field_1724.method_5765() || mc.field_1724.method_5799() || mc.field_1724.method_6059(class_1294.field_5919))) && mc.field_1724.method_5739(this.target) <= range) {
                class_243 eyePos = mc.field_1724.method_33571();
                class_243 targetCenter = this.target.method_73189().method_1031(0.0d, this.target.method_17682() / 2.0f, 0.0d);
                if (RotationManager.hasLineOfSight(eyePos, targetCenter)) {
                    float currentYaw = RotationManager.getServerYaw();
                    float currentPitch = RotationManager.getServerPitch();
                    class_243 from = mc.field_1724.method_33571();
                    class_243 looking = class_243.method_1030(currentPitch, currentYaw);
                    class_243 to = from.method_1019(looking.method_1021(range + 0.5d));
                    class_238 aabb = mc.field_1724.method_5829().method_18804(looking.method_1021(range + 0.5d)).method_1014(1.0d);
                    class_3966 hitResult = class_1675.method_18075(mc.field_1724, from, to, aabb, e -> {
                        return e == this.target;
                    }, range * range);
                    if (hitResult != null && hitResult.method_17782() == this.target) {
                        mc.field_1761.method_2918(mc.field_1724, this.target);
                        mc.field_1724.method_6104(class_1268.field_5808);
                        this.lastAttackTime = System.currentTimeMillis();
                        if (!modernMode) {
                            double minCPS = getSettingDouble("1.8.9 Min CPS");
                            double maxCPS = getSettingDouble("1.8.9 Max CPS");
                            double cps = minCPS + (Math.random() * (maxCPS - minCPS));
                            this.nextDelay = (long) (1000.0d / cps);
                        }
                    }
                }
            }
        }
    }

    private boolean isWeaponReady(boolean modern) {
        if (!modern) {
            return System.currentTimeMillis() - this.lastAttackTime >= this.nextDelay;
        }
        if (mc.field_1724.method_7261(0.0f) >= 1.0f) {
            this.readyTicks++;
        } else {
            this.readyTicks = 0;
        }
        float cooldownDelay = (float) getSettingDouble("Modern Delay (Ticks)");
        return ((float) this.readyTicks) > cooldownDelay;
    }

    private class_1309 getBestTarget(double range) {
        boolean targetPlayers = getSettingBoolean("Target Players");
        boolean targetMobs = getSettingBoolean("Target Mobs");
        boolean targetAnimals = getSettingBoolean("Target Animals");
        class_243 eyePos = mc.field_1724.method_33571();
        List<class_1297> entities = mc.field_1687.method_8333(mc.field_1724, mc.field_1724.method_5829().method_1009(range, range, range), entity -> {
            if (!(entity instanceof class_1309)) {
                return false;
            }
            class_1309 le = (class_1309) entity;
            if (!entity.method_5805() || mc.field_1724.method_5739(entity) > range) {
                return false;
            }
            class_243 entityCenter = entity.method_73189().method_1031(0.0d, le.method_17682() / 2.0f, 0.0d);
            if (!RotationManager.hasLineOfSight(eyePos, entityCenter)) {
                return false;
            }
            if (entity instanceof class_1657) {
                class_1657 player = (class_1657) entity;
                return (!targetPlayers || player.method_7325() || player.method_68878() || FriendManager.isFriend(player.method_7334().name())) ? false : true;
            }
            Module npcMod = HexRiotClient.INSTANCE.moduleManager.getModule("NPC");
            if (npcMod == null || !npcMod.isToggled()) {
                return false;
            }
            if (entity instanceof class_1569) {
                return targetMobs;
            }
            if (entity instanceof class_1429) {
                return targetAnimals;
            }
            return targetMobs;
        });
        if (entities.isEmpty()) {
            return null;
        }
        entities.sort(Comparator.comparingDouble(e -> {
            return mc.field_1724.method_5739(e);
        }));
        return (class_1309) entities.get(0);
    }

    private float[] getRotationsTo(class_243 targetPos) {
        class_243 eyePos = mc.field_1724.method_33571();
        double dX = targetPos.field_1352 - eyePos.field_1352;
        double dY = targetPos.field_1351 - eyePos.field_1351;
        double dZ = targetPos.field_1350 - eyePos.field_1350;
        double dist = Math.sqrt((dX * dX) + (dZ * dZ));
        float yaw = (float) (Math.toDegrees(Math.atan2(dZ, dX)) - 90.0d);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dY, dist)));
        return new float[]{yaw, pitch};
    }

    private double getSettingDouble(String name) {
        for (Setting s : HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(this)) {
            if (s.getName().equals(name)) {
                return s.getValDouble();
            }
        }
        return 0.0d;
    }

    private boolean getSettingBoolean(String name) {
        for (Setting s : HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(this)) {
            if (s.getName().equals(name)) {
                return s.getValBoolean();
            }
        }
        return false;
    }

    private String getSettingCombo(String name) {
        for (Setting s : HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(this)) {
            if (s.getName().equals(name)) {
                return s.getValString();
            }
        }
        return "";
    }
}
