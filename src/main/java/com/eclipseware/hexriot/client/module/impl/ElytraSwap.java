package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1713;
import net.minecraft.class_1738;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2848;

/**
 * Swaps chest armor with an Elytra using the module keybind.
 * While gliding, it can select and fire one rocket automatically.
 */
@Environment(EnvType.CLIENT)
public final class ElytraSwap extends Module {
    private final Setting rocketSwap;
    private final Setting autoStartGlide;
    private long lastSwapTime;
    private long lastRocketSwapTime;
    private boolean elytraEquipped;
    private boolean rocketUsed;

    public ElytraSwap() {
        super("ElytraSwap", Category.Movement,
                "Swaps between an Elytra and chestplate; optionally selects a rocket and starts gliding.");
        this.rocketSwap = new Setting("Rocket Swap", this, true);
        this.autoStartGlide = new Setting("Auto Start Glide", this, true);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.rocketSwap);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.autoStartGlide);
        this.lastSwapTime = 0L;
        this.lastRocketSwapTime = 0L;
        this.elytraEquipped = false;
        this.rocketUsed = false;
    }

    @Override
    public void onEnable() {
        this.lastSwapTime = 0L;
        this.lastRocketSwapTime = 0L;
        this.elytraEquipped = isWearingElytra();
        this.rocketUsed = false;
    }

    @Override
    public void onDisable() {
        this.rocketUsed = false;
    }

    /**
     * The normal module keybind is used as the Elytra swap key while enabled.
     * It does not toggle the module off.
     */
    @Override
    public void onKeybind() {
        if (!isToggled() || mc == null || mc.field_1724 == null || mc.field_1761 == null
                || mc.field_1755 != null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastSwapTime < 500L) {
            return;
        }

        if (isWearingElytra()) {
            int chestplateSlot = findChestplate();
            if (chestplateSlot == -1) return;
            swapArmorSlot(chestplateSlot);
            this.elytraEquipped = false;
            this.rocketUsed = false;
        } else {
            int elytraSlot = findElytra();
            if (elytraSlot == -1) return;
            swapArmorSlot(elytraSlot);
            this.elytraEquipped = true;
        }
        this.lastSwapTime = now;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null) {
            return;
        }

        boolean wearingElytra = isWearingElytra();
        this.elytraEquipped = wearingElytra;

        if (!wearingElytra || !mc.field_1724.method_6128()) {
            this.rocketUsed = false;
        }

        if (wearingElytra && mc.field_1724.method_6128()
                && this.rocketSwap.getValBoolean() && !this.rocketUsed
                && System.currentTimeMillis() - this.lastRocketSwapTime > 1000L) {
            int rocketSlot = findRocket();
            if (rocketSlot != -1) {
                ModuleUtils.switchToSlot(rocketSlot);
                mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                mc.field_1724.method_6104(class_1268.field_5808);
                this.rocketUsed = true;
                this.lastRocketSwapTime = System.currentTimeMillis();
            }
        }

        if (this.autoStartGlide.getValBoolean() && wearingElytra
                && !mc.field_1724.method_24828() && !mc.field_1724.method_6128()
                && mc.field_1724.method_18798().field_1351 < 0.0d
                && mc.method_1562() != null) {
            mc.method_1562().method_52787(new class_2848(
                    mc.field_1724, class_2848.class_2849.field_12982));
        }

        setSuffix(wearingElytra ? "Elytra" : "Chestplate");
    }

    private boolean isWearingElytra() {
        if (mc == null || mc.field_1724 == null) return false;
        for (class_1799 stack : mc.field_1724.method_5661()) {
            if (stack.method_7909() == class_1802.field_8833) return true;
        }
        return false;
    }

    private int findElytra() {
        if (mc == null || mc.field_1724 == null) return -1;
        for (int i = 0; i < 36; i++) {
            if (mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8833)) {
                return i;
            }
        }
        return -1;
    }

    private int findChestplate() {
        if (mc == null || mc.field_1724 == null) return -1;
        for (int i = 0; i < 36; i++) {
            class_1792 item = mc.field_1724.method_31548().method_5438(i).method_7909();
            if (item instanceof class_1738 armor
                    && armor.method_7685() == class_1304.field_6174) {
                return i;
            }
        }
        return -1;
    }

    private int findRocket() {
        if (mc == null || mc.field_1724 == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8639)) {
                return i;
            }
        }
        return -1;
    }

    private void swapArmorSlot(int inventorySlot) {
        if (mc == null || mc.field_1724 == null || mc.field_1761 == null) return;

        int screenSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
        int syncId = mc.field_1724.field_7498.field_7763;
        int chestArmorSlot = 6;

        mc.field_1761.method_2906(syncId, screenSlot, 0, class_1713.field_7790, mc.field_1724);
        mc.field_1761.method_2906(syncId, chestArmorSlot, 0, class_1713.field_7790, mc.field_1724);
        mc.field_1761.method_2906(syncId, screenSlot, 0, class_1713.field_7790, mc.field_1724);
    }
}
