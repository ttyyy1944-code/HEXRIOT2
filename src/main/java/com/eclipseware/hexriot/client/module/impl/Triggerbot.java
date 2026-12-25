package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FriendManager;
import com.eclipseware.hexriot.client.utils.cheat.AntiCheatProfile;
import com.eclipseware.hexriot.client.utils.cheat.ClickConsistency;
import com.eclipseware.hexriot.client.utils.cheat.GCDFix;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_239;
import net.minecraft.class_3966;
import net.minecraft.class_2868;
import net.minecraft.class_304;
import net.minecraft.class_7923;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Triggerbot.class */
@Environment(EnvType.CLIENT)
public class Triggerbot extends Module {
    private int tickCounter;
    private int currentTargetDelay;
    private long lastAttackMs;
    private int clickGraceTicks;

    public Triggerbot() {
        super("Triggerbot", Category.Combat);
        this.tickCounter = 0;
        this.currentTargetDelay = 0;
        this.lastAttackMs = 0L;
        this.clickGraceTicks = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        GCDFix.update(((Double) mc.field_1690.method_42495().method_41753()).doubleValue());
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Legit";
        if ("Legit".equalsIgnoreCase(mode)) {
            runLegit();
        } else {
            runBlatant();
        }
    }

    private void runLegit() {
        if (mc.field_1755 != null) {
            this.tickCounter = 0;
            return;
        }
        if (mc.field_1765 == null || mc.field_1765.method_17783() != class_239.class_240.field_1331) {
            this.tickCounter = 0;
            return;
        }
        Setting requireClickSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Require Click");
        if (requireClickSetting != null && requireClickSetting.getValBoolean() && !mc.field_1690.field_1886.method_1434()) {
            this.tickCounter = 0;
            return;
        }
        class_1297 target = ((class_3966) mc.field_1765).method_17782();
        if (!isValidTarget(target)) {
            this.tickCounter = 0;
            return;
        }
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        double range = rangeSetting != null ? rangeSetting.getValDouble() : 4.25d;
        if (mc.field_1724.method_5858(target) > range * range) {
            this.tickCounter = 0;
            return;
        }
        if (mc.field_1724.method_7261(0.5f) < 1.0f) {
            this.tickCounter = 0;
            return;
        }
        this.tickCounter++;
        if (this.tickCounter >= this.currentTargetDelay) {
            long profileMin = AntiCheatProfile.safeTriggerMinDelayMs();
            if (ClickConsistency.shouldClick(profileMin, 14)) {
                Module hitSelectMod = HexRiotClient.INSTANCE.moduleManager.getModule("HitSelect");
                if (hitSelectMod != null && hitSelectMod.isToggled() && (hitSelectMod instanceof HitSelect)) {
                    HitSelect hs = (HitSelect) hitSelectMod;
                    if (!hs.canAttack(target)) {
                        return;
                    }
                }
                Setting simulateClick = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Simulate Mouse Click");
                if (simulateClick != null && simulateClick.getValBoolean()) {
                    pressAttackKey();
                } else {
                    mc.field_1761.method_2918(mc.field_1724, target);
                    mc.field_1724.method_6104(class_1268.field_5808);
                }
                this.lastAttackMs = System.currentTimeMillis();
                Setting minSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Min Delay (Ticks)");
                Setting maxSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Max Delay (Ticks)");
                int min = minSetting != null ? (int) minSetting.getValDouble() : 1;
                int max = maxSetting != null ? (int) maxSetting.getValDouble() : 4;
                if (min > max) {
                    min = max;
                    max = min;
                }
                this.currentTargetDelay = min + ((int) (Math.random() * ((double) ((max - min) + 1))));
                this.tickCounter = 0;
            }
        }
    }

    private void runBlatant() {
        if (mc.field_1755 != null) {
            this.tickCounter = 0;
            return;
        }
        if (mc.field_1765 == null || mc.field_1765.method_17783() != class_239.class_240.field_1331) {
            this.tickCounter = 0;
            return;
        }
        class_1297 target = ((class_3966) mc.field_1765).method_17782();
        if (!isValidTarget(target)) {
            this.tickCounter = 0;
            return;
        }
        if (mc.field_1724.method_7261(1.0f) < 1.0f) {
            this.tickCounter = 0;
            return;
        }
        this.tickCounter++;
        if (this.tickCounter < this.currentTargetDelay) {
            return;
        }
        Module hitSelectMod = HexRiotClient.INSTANCE.moduleManager.getModule("HitSelect");
        if (hitSelectMod != null && hitSelectMod.isToggled() && (hitSelectMod instanceof HitSelect)) {
            HitSelect hs = (HitSelect) hitSelectMod;
            if (!hs.canAttack(target)) {
                return;
            }
        }
        Setting bypassSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Packet Bypass");
        if (bypassSetting != null && bypassSetting.getValBoolean()) {
            runPacketBypass();
        }
        mc.field_1761.method_2918(mc.field_1724, target);
        mc.field_1724.method_6104(class_1268.field_5808);
        this.tickCounter = 0;
    }

    private void runPacketBypass() {
        if (mc.method_1562() == null) {
            return;
        }
        int cur = mc.field_1724.method_31548().method_67532();
        int fake = (cur + 1) % 9;
        mc.method_1562().method_52787(new class_2868(fake));
        mc.method_1562().method_52787(new class_2868(cur));
    }

    private void pressAttackKey() {
        class_304.method_1420(mc.field_1690.field_1886.method_1429());
    }

    public boolean shouldBlock(class_1297 target) {
        Module hitSelectMod;
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null || mc.field_1765 == null || mc.field_1765.method_17783() != class_239.class_240.field_1331 || target != ((class_3966) mc.field_1765).method_17782() || !isValidTarget(target)) {
            return false;
        }
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        double range = rangeSetting != null ? rangeSetting.getValDouble() : 4.25d;
        if (mc.field_1724.method_5858(target) > range * range || mc.field_1724.method_7261(0.0f) < 1.0f || (hitSelectMod = HexRiotClient.INSTANCE.moduleManager.getModule("HitSelect")) == null || !hitSelectMod.isToggled() || !(hitSelectMod instanceof HitSelect)) {
            return false;
        }
        HitSelect hs = (HitSelect) hitSelectMod;
        return !hs.canAttack(target);
    }

    private boolean isValidTarget(class_1297 entity) {
        if (!(entity instanceof class_1309) || !entity.method_5805() || entity == mc.field_1724) {
            return false;
        }
        if (entity instanceof class_1657) {
            class_1657 p = (class_1657) entity;
            if (FriendManager.isFriend(p)) {
                return false;
            }
        }
        Setting weaponsOnlySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Weapons Only");
        if (weaponsOnlySetting != null && weaponsOnlySetting.getValBoolean()) {
            class_1792 mainHand = mc.field_1724.method_6047().method_7909();
            String name = class_7923.field_41178.method_10221(mainHand).method_12832();
            if (!name.contains("sword") && !name.contains("axe")) {
                return false;
            }
        }
        Setting playersSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Players");
        Setting hostileSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Hostile Mobs");
        Setting passiveSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Passive Mobs");
        if (entity instanceof class_1657) {
            return playersSetting != null && playersSetting.getValBoolean();
        }
        Module npcMod = HexRiotClient.INSTANCE.moduleManager.getModule("NPC");
        if (npcMod == null || !npcMod.isToggled()) {
            return false;
        }
        if (entity instanceof class_1569) {
            return hostileSetting != null && hostileSetting.getValBoolean();
        }
        return ((entity instanceof class_1429) || (entity instanceof class_1309)) && passiveSetting != null && passiveSetting.getValBoolean();
    }
}
