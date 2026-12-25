package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FriendManager;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import com.eclipseware.hexriot.client.utils.RotationManager;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_746;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/CrystalAura.class */
@Environment(EnvType.CLIENT)
public class CrystalAura extends Module {
    private Setting range;
    private Setting placeDelay;
    private Setting breakDelay;
    private Setting silentAim;
    private Setting smoothAim;
    private Setting aimSpeed;
    private Setting antiSuicide;
    private Setting requireHeld;
    private int placeTicks;
    private int breakTicks;
    private final Map<class_2338, Long> recentObby;
    private int deferredRevertSlot;

    public CrystalAura() {
        super("CrystalAura", Category.Crystal, "Advanced Crystal Aura with Anti-Suicide. Use with KillAura for PVP.");
        this.placeTicks = 0;
        this.breakTicks = 0;
        this.recentObby = new HashMap();
        this.deferredRevertSlot = -1;
        setSubCategory("Semi-Blatant");
        this.range = new Setting("Range", this, 4.5d, 1.0d, 6.0d, false);
        this.placeDelay = new Setting("Place Delay", this, 1.0d, 0.0d, 10.0d, true);
        this.breakDelay = new Setting("Break Delay", this, 1.0d, 0.0d, 10.0d, true);
        this.silentAim = new Setting("Silent Aim", this, true);
        this.smoothAim = new Setting("Smooth Aim", this, true);
        this.aimSpeed = new Setting("Aim Speed", this, 45.0d, 1.0d, 180.0d, true);
        this.antiSuicide = new Setting("Anti-Suicide", this, true);
        this.requireHeld = new Setting("Require held", this, false);
        Setting facePlace = new Setting("Face Place Threshold", this, 10.0d, 1.0d, 20.0d, true);
        Setting silentSwap = new Setting("Silent Swap", this, true);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.range);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.placeDelay);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.breakDelay);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.silentAim);
        HexRiotClient.INSTANCE.settingsManager.rSetting(silentSwap);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.smoothAim);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.aimSpeed);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.antiSuicide);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.requireHeld);
        HexRiotClient.INSTANCE.settingsManager.rSetting(facePlace);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        int crystalSlot;
        class_2338 obbyPos;
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        Setting silentSwapS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Silent Swap");
        boolean silentSwap = silentSwapS != null ? silentSwapS.getValBoolean() : true;
        if (this.deferredRevertSlot != -1) {
            if (silentSwap) {
                ModuleUtils.setServerSlot(this.deferredRevertSlot);
            } else {
                ModuleUtils.switchToSlot(this.deferredRevertSlot);
            }
            this.deferredRevertSlot = -1;
        }
        long now = System.currentTimeMillis();
        this.recentObby.entrySet().removeIf(entry -> {
            return now > ((Long) entry.getValue()).longValue();
        });
        if (this.placeTicks > 0) {
            this.placeTicks--;
        }
        if (this.breakTicks > 0) {
            this.breakTicks--;
        }
        double r = this.range.getValDouble();
        getOptimalTarget(r);
        if (this.breakTicks == 0) {
            List<class_1511> crystals = mc.field_1687.method_18467(class_1511.class, mc.field_1724.method_5829().method_1014(r));
            for (class_1511 class_1511Var : crystals) {
                if (mc.field_1724.method_5739(class_1511Var) <= r && !isLethalToSelf(class_1511Var.method_24515()) && RotationManager.hasLineOfSight(mc.field_1724.method_33571(), class_1511Var.method_73189().method_1031(0.0d, 0.5d, 0.0d))) {
                    if (this.silentAim.getValBoolean()) {
                        aimAt(class_1511Var.method_73189().method_1031(0.0d, 0.5d, 0.0d));
                        class_243 eyePos = mc.field_1724.method_33571();
                        class_243 looking = class_243.method_1030(RotationManager.getServerPitch(), RotationManager.getServerYaw());
                        class_243 to = eyePos.method_1019(looking.method_1021(r + 0.5d));
                        class_238 aabb = mc.field_1724.method_5829().method_18804(looking.method_1021(r + 0.5d)).method_1014(1.0d);
                        class_3966 hitResult = class_1675.method_18075(mc.field_1724, eyePos, to, aabb, e -> {
                            return e == class_1511Var;
                        }, (r + 2.0d) * (r + 2.0d));
                        if (hitResult == null || hitResult.method_17782() != class_1511Var) {
                        }
                    }
                    mc.field_1761.method_2918(mc.field_1724, class_1511Var);
                    mc.field_1724.method_6104(class_1268.field_5808);
                    this.breakTicks = (int) this.breakDelay.getValDouble();
                    return;
                }
            }
        }
        if (this.placeTicks == 0) {
            if ((!this.requireHeld.getValBoolean() || isHoldingCrystal()) && (crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301)) != -1) {
                class_2338 targetPos = findBestPlacement();
                if (targetPos != null) {
                    if (this.silentAim.getValBoolean()) {
                        aimAt(class_243.method_24953(targetPos));
                    }
                    this.deferredRevertSlot = mc.field_1724.method_31548().method_67532();
                    if (silentSwap) {
                        ModuleUtils.setServerSlot(crystalSlot);
                    } else {
                        ModuleUtils.switchToSlot(crystalSlot);
                    }
                    ModuleUtils.placeBlockPacket(targetPos, class_2350.field_11036);
                    this.placeTicks = Math.max(1, (int) this.placeDelay.getValDouble());
                    return;
                }
                int obbySlot = ModuleUtils.findItemInHotbar(class_1802.field_8281);
                if (obbySlot != -1 && (obbyPos = findBestObbyPlacement()) != null) {
                    if (this.silentAim.getValBoolean()) {
                        aimAt(class_243.method_24953(obbyPos.method_10074()));
                    }
                    this.deferredRevertSlot = mc.field_1724.method_31548().method_67532();
                    if (silentSwap) {
                        ModuleUtils.setServerSlot(obbySlot);
                    } else {
                        ModuleUtils.switchToSlot(obbySlot);
                    }
                    ModuleUtils.placeBlockPacket(obbyPos.method_10074(), class_2350.field_11036);
                    this.recentObby.put(obbyPos.method_10074(), Long.valueOf(now + 1500));
                    this.placeTicks = Math.max(1, (int) this.placeDelay.getValDouble());
                }
            }
        }
    }

    private boolean isHoldingCrystal() {
        return mc.field_1724.method_6047().method_31574(class_1802.field_8301) || mc.field_1724.method_6079().method_31574(class_1802.field_8301);
    }

    private void aimAt(class_243 pos) {
        float speed = this.smoothAim.getValBoolean() ? (float) this.aimSpeed.getValDouble() : 180.0f;
        float[] rots = ModuleUtils.getRotations(mc.field_1724.method_33571(), pos);
        RotationManager.keepRotated(rots[0], rots[1], speed, false);
    }

    private class_1657 getOptimalTarget(double r) {
        return (class_1657) mc.field_1687.method_18456().stream().filter(p -> {
            return (p == mc.field_1724 || !p.method_5805() || FriendManager.isFriend((class_1657) p) || AntiBot.isBot(p) || Teams.isTeam(p) || ((double) mc.field_1724.method_5739(p)) > r) ? false : true;
        }).min(Comparator.comparingDouble(p2 -> {
            return mc.field_1724.method_5858(p2) + (((double) p2.method_6032()) * 2.0d);
        })).orElse(null);
    }

    private int getBestWeaponSlot() {
        int bestSlot = -1;
        double bestDamage = 0.0d;
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960()) {
                double damage = 1.0d;
                String name = stack.method_7909().toString().toLowerCase();
                if (name.contains("sword")) {
                    if (name.contains("netherite")) {
                        damage = 8.0d;
                    } else if (name.contains("diamond")) {
                        damage = 7.0d;
                    } else {
                        damage = name.contains("iron") ? 6.0d : 5.0d;
                    }
                } else if (name.contains("axe")) {
                    damage = (name.contains("netherite") || name.contains("diamond")) ? 9.0d : 7.0d;
                }
                if (damage > bestDamage) {
                    bestDamage = damage;
                    bestSlot = i;
                }
            }
        }
        return bestSlot;
    }

    private class_2338 findBestPlacement() {
        double r = this.range.getValDouble();
        class_2338 playerPos = mc.field_1724.method_24515();
        class_2338 bestPos = null;
        double bestScore = 0.0d;
        for (int x = (int) (-r); x <= r; x++) {
            for (int y = (int) (-r); y <= r; y++) {
                for (int z = (int) (-r); z <= r; z++) {
                    class_2338 pos = playerPos.method_10069(x, y, z);
                    if (mc.field_1724.method_5649(((double) pos.method_10263()) + 0.5d, ((double) pos.method_10264()) + 0.5d, ((double) pos.method_10260()) + 0.5d) <= r * r) {
                        class_2680 state = mc.field_1687.method_8320(pos);
                        if ((state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987) || this.recentObby.containsKey(pos)) && mc.field_1687.method_22347(pos.method_10084()) && mc.field_1687.method_22347(pos.method_10086(2)) && RotationManager.hasLineOfSight(mc.field_1724.method_33571(), new class_243(((double) pos.method_10263()) + 0.5d, ((double) pos.method_10264()) + 1.0d, ((double) pos.method_10260()) + 0.5d)) && !isLethalToSelf(pos.method_10084())) {
                            double damage = calculateDamage(pos.method_10084());
                            if (damage > 0.0d) {
                                double score = damage + ((state.method_27852(class_2246.field_10540) || this.recentObby.containsKey(pos)) ? 2.0d : 0.0d);
                                if (score > bestScore) {
                                    bestScore = score;
                                    bestPos = pos;
                                }
                            }
                        }
                    }
                }
            }
        }
        return bestPos;
    }

    private class_2338 findBestObbyPlacement() {
        double r = this.range.getValDouble();
        class_1657 target = getOptimalTarget(r + 4.0d);
        if (target == null) {
            return null;
        }
        class_2338 bestObby = null;
        double bestScore = 0.0d;
        class_2338 targetFeet = target.method_24515();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -1; y <= 1; y++) {
                    class_2338 pos = targetFeet.method_10069(x, y, z);
                    if (mc.field_1724.method_5649(((double) pos.method_10263()) + 0.5d, ((double) pos.method_10264()) + 0.5d, ((double) pos.method_10260()) + 0.5d) <= r * r && ((mc.field_1687.method_8320(pos.method_10074()).method_51367() || this.recentObby.containsKey(pos.method_10074())) && mc.field_1687.method_8320(pos).method_45474() && mc.field_1687.method_22347(pos.method_10084()) && mc.field_1687.method_22347(pos.method_10086(2)) && RotationManager.hasLineOfSight(mc.field_1724.method_33571(), new class_243(((double) pos.method_10263()) + 0.5d, ((double) pos.method_10264()) + 0.5d, ((double) pos.method_10260()) + 0.5d)) && !isLethalToSelf(pos.method_10084()))) {
                        double damage = calcDmgToPlayer(pos.method_10084(), target);
                        if (damage > bestScore) {
                            bestScore = damage;
                            bestObby = pos;
                        }
                    }
                }
            }
        }
        return bestObby;
    }

    private boolean isLethalToSelf(class_2338 crystalPos) {
        if (!this.antiSuicide.getValBoolean()) {
            return false;
        }
        class_1657 target = getOptimalTarget(this.range.getValDouble() + 2.0d);
        Setting facePlaceSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Face Place Threshold");
        double fpThresh = facePlaceSetting != null ? facePlaceSetting.getValDouble() : 10.0d;
        if (target != null && target.method_6032() <= fpThresh && mc.field_1724.method_6032() > 8.0f) {
            return false;
        }
        double distSq = mc.field_1724.method_5649(((double) crystalPos.method_10263()) + 0.5d, ((double) crystalPos.method_10264()) + 1.0d, ((double) crystalPos.method_10260()) + 0.5d);
        if (distSq > 16.0d) {
            return false;
        }
        class_243 crystalVec = new class_243(((double) crystalPos.method_10263()) + 0.5d, ((double) crystalPos.method_10264()) + 1.0d, ((double) crystalPos.method_10260()) + 0.5d);
        class_243 playerLegs = mc.field_1724.method_73189().method_1031(0.0d, 0.2d, 0.0d);
        if (mc.field_1687.method_17742(new class_3959(crystalVec, playerLegs, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, mc.field_1724)).method_17783() == class_239.class_240.field_1333) {
            double dmg = (20.0d / Math.max(1.0d, distSq)) * (1.0d - (((double) mc.field_1724.method_6096()) / 30.0d));
            return dmg >= ((double) mc.field_1724.method_6032());
        }
        return false;
    }

    private double calculateDamage(class_2338 crystalPos) {
        double best = 0.0d;
        for (class_1657 class_746Var : mc.field_1687.method_18456()) {
            if (class_746Var != mc.field_1724 && class_746Var.method_5805() && !FriendManager.isFriend((class_1657) class_746Var) && !AntiBot.isBot(class_746Var) && !Teams.isTeam(class_746Var)) {
                best = Math.max(best, calcDmgToPlayer(crystalPos, class_746Var));
            }
        }
        return best;
    }

    private double calcDmgToPlayer(class_2338 crystalPos, class_1657 target) {
        double distSq = target.method_5649(((double) crystalPos.method_10263()) + 0.5d, ((double) crystalPos.method_10264()) + 1.0d, ((double) crystalPos.method_10260()) + 0.5d);
        if (distSq > 100.0d) {
            return 0.0d;
        }
        class_243 crystalVec = new class_243(((double) crystalPos.method_10263()) + 0.5d, ((double) crystalPos.method_10264()) + 1.0d, ((double) crystalPos.method_10260()) + 0.5d);
        class_243 targetBody = target.method_73189().method_1031(0.0d, 1.0d, 0.0d);
        class_243 targetFeet = target.method_73189().method_1031(0.0d, 0.2d, 0.0d);
        class_3965 class_3965VarMethod_17742 = mc.field_1687.method_17742(new class_3959(crystalVec, targetBody, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, target));
        class_3965 class_3965VarMethod_17743 = mc.field_1687.method_17742(new class_3959(crystalVec, targetFeet, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, target));
        double exposure = 0.0d;
        if (class_3965VarMethod_17742.method_17783() == class_239.class_240.field_1333) {
            exposure = 0.0d + 0.5d;
        }
        if (class_3965VarMethod_17743.method_17783() == class_239.class_240.field_1333) {
            exposure += 0.5d;
        }
        if (exposure == 0.0d) {
            return 0.0d;
        }
        double rawDamage = (20.0d / Math.max(1.0d, distSq)) * exposure;
        double armorMod = 1.0d - (((double) target.method_6096()) / 25.0d);
        return rawDamage * armorMod;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.recentObby.clear();
        RotationManager.requestReturn();
    }
}
