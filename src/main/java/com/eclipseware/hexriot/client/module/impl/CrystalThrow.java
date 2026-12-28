package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1511;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3965;
import net.minecraft.class_7923;

/**
 * Hold right-click with a sword to place obsidian, place a crystal, and optionally break it.
 * The module keybind is the activation key; it uses the standard module keybind system.
 */
@Environment(EnvType.CLIENT)
public final class CrystalThrow extends Module {
    private class_2338 targetPos;
    private class_3965 supportHit;
    private int returnSlot = -1;
    private boolean waitingForObsidian;
    private long lastObsidianAttempt;
    private long lastSwitchAt;
    private long lastPlaceAt;

    public CrystalThrow() {
        super("CrystalThrow", Category.Crystal,
                "Hold right-click with a sword to place obsidian, place a crystal, and optionally detonate it.");
    }

    private boolean bool(String name, boolean fallback) {
        if (HexRiotClient.INSTANCE == null || HexRiotClient.INSTANCE.settingsManager == null) return fallback;
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, name);
        return setting == null ? fallback : setting.getValBoolean();
    }

    private long number(String name, long fallback) {
        if (HexRiotClient.INSTANCE == null || HexRiotClient.INSTANCE.settingsManager == null) return fallback;
        Setting setting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, name);
        return setting == null ? fallback : (long) setting.getValDouble();
    }

    @Override
    public void onEnable() {
        targetPos = null;
        supportHit = null;
        returnSlot = -1;
        waitingForObsidian = false;
        lastObsidianAttempt = 0L;
        lastSwitchAt = 0L;
        lastPlaceAt = 0L;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null
                || mc.field_1761 == null || mc.field_1690 == null) {
            resetCycle();
            return;
        }

        if (!mc.field_1690.field_1904.method_1436() || mc.field_1755 != null) {
            resetCycle();
            return;
        }

        if (targetPos == null) {
            class_239 crosshair = mc.field_1765;
            if (!(crosshair instanceof class_3965 hit)
                    || hit.method_17783() != class_239.class_240.field_1332) return;
            supportHit = hit;
            targetPos = hit.method_17777().method_10093(hit.method_17780());
        }

        class_2338 pos = targetPos;
        boolean bedrockBase = isBedrock(supportHit);
        if (bedrockBase) {
            if (!bool("Place on Bedrock", true)) return;
            class_2338 bedrockPos = supportHit.method_17777();
            if (bool("Check Place", true) && !hasCrystalSpace(bedrockPos)) return;
            int crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301);
            if (crystalSlot < 0 || !switchForAction(crystalSlot) || !placeDelayReady()) return;
            placeCrystal(bedrockPos);
            lastPlaceAt = System.currentTimeMillis();
            restoreOriginalSlot();
            targetPos = null;
            supportHit = null;
            return;
        }
        if (bool("Check Place", true) && !hasCrystalSpace(pos)) {
            resetCycle();
            return;
        }

        boolean isObsidian = mc.field_1687.method_8320(pos).method_27852(class_2246.field_10540);

        if (waitingForObsidian) {
            if (!isObsidian) {
                int obsidianSlot = ModuleUtils.findItemInHotbar(class_1802.field_8281);
                if (obsidianSlot >= 0 && supportHit != null
                        && System.currentTimeMillis() - lastObsidianAttempt >= Math.max(50L, number("Place Delay", 250L))) {
                    if (!switchForAction(obsidianSlot)) return;
                    interact(supportHit);
                    lastObsidianAttempt = System.currentTimeMillis();
                }
                return;
            }

            if (!bool("Place on Obsidian", true)) {
                restoreOriginalSlot();
                waitingForObsidian = false;
                return;
            }
            int crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301);
            if (crystalSlot < 0 || !switchForAction(crystalSlot)) return;
            if (!placeDelayReady()) return;
            placeCrystal(pos);
            lastPlaceAt = System.currentTimeMillis();
            restoreOriginalSlot();
            waitingForObsidian = false;
            return;
        }

        if (!isSwordInMainHand()) {
            targetPos = null;
            supportHit = null;
            return;
        }

        if (isObsidian) {
            class_1511 crystal = findCrystal(pos);
            if (crystal != null) {
                if (bool("Auto Break", true)) {
                    mc.field_1761.method_2918(mc.field_1724, crystal);
                    mc.field_1724.method_6104(class_1268.field_5808);
                }
                return;
            }
            if (!bool("Place on Obsidian", true)) return;
            int crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301);
            if (crystalSlot < 0 || !switchForAction(crystalSlot) || !placeDelayReady()) return;
            placeCrystal(pos);
            lastPlaceAt = System.currentTimeMillis();
            restoreOriginalSlot();
            return;
        }

        int obsidianSlot = ModuleUtils.findItemInHotbar(class_1802.field_8281);
        if (obsidianSlot < 0 || supportHit == null || !switchForAction(obsidianSlot) || !placeDelayReady()) return;

        if (returnSlot < 0) returnSlot = ModuleUtils.getSelectedSlot();
        interact(supportHit);
        waitingForObsidian = true;
        lastObsidianAttempt = System.currentTimeMillis();
        lastPlaceAt = lastObsidianAttempt;
    }

    private boolean hasCrystalSpace(class_2338 pos) {
        return mc.field_1687.method_22347(pos.method_10084())
                && mc.field_1687.method_22347(pos.method_10086(2));
    }

    private boolean isBedrock(class_3965 hit) {
        if (hit == null) return false;
        String blockPath = class_7923.field_41179.method_10221(
                mc.field_1687.method_8320(hit.method_17777()).method_26204()).method_12832();
        return "bedrock".equals(blockPath);
    }

    private boolean switchForAction(int slot) {
        long delay = Math.max(0L, number("Switch Delay", 0L));
        if (System.currentTimeMillis() - lastSwitchAt < delay) return false;
        if (returnSlot < 0) returnSlot = ModuleUtils.getSelectedSlot();
        if (bool("Silent Switch", false)) {
            ModuleUtils.setServerSlot(slot);
        } else {
            ModuleUtils.switchToSlot(slot);
            ModuleUtils.setServerSlot(slot);
        }
        lastSwitchAt = System.currentTimeMillis();
        return true;
    }

    private boolean placeDelayReady() {
        return System.currentTimeMillis() - lastPlaceAt >= Math.max(0L, number("Place Delay", 0L));
    }

    private void interact(class_3965 hit) {
        mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
        mc.field_1724.method_6104(class_1268.field_5808);
    }

    private void placeCrystal(class_2338 pos) {
        class_243 hitLocation = new class_243(
                pos.method_10263() + 0.5d,
                pos.method_10264() + 1.0d,
                pos.method_10260() + 0.5d);
        class_3965 crystalHit = new class_3965(hitLocation, class_2350.field_11036, pos, false);
        interact(crystalHit);
    }

    private class_1511 findCrystal(class_2338 pos) {
        for (class_1511 crystal : mc.field_1687.method_18467(class_1511.class,
                new class_238(pos.method_10263(), pos.method_10264() + 1.0d, pos.method_10260(),
                        pos.method_10263() + 1.0d, pos.method_10264() + 3.0d, pos.method_10260() + 1.0d))) {
            if (crystal.method_24515().equals(pos.method_10084())) return crystal;
        }
        return null;
    }

    private boolean isSwordInMainHand() {
        class_1799 held = mc.field_1724.method_5998(class_1268.field_5808);
        if (held.method_7960()) return false;
        String itemPath = class_7923.field_41178.method_10221(held.method_7909()).method_12832();
        return itemPath.endsWith("_sword");
    }

    private void restoreOriginalSlot() {
        if (returnSlot >= 0 && bool("Swap Back", true)) {
            if (bool("Silent Switch", false)) {
                ModuleUtils.setServerSlot(returnSlot);
            } else {
                ModuleUtils.switchToSlot(returnSlot);
                ModuleUtils.setServerSlot(returnSlot);
            }
            returnSlot = -1;
        }
    }

    private void resetCycle() {
        restoreOriginalSlot();
        targetPos = null;
        supportHit = null;
        waitingForObsidian = false;
        lastObsidianAttempt = 0L;
    }

    @Override
    public void onDisable() {
        resetCycle();
    }
}
