package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.TimerUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_239;
import net.minecraft.class_3966;
import net.minecraft.class_5321;
import net.minecraft.class_6880;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoMace.class */
@Environment(EnvType.CLIENT)
public class AutoMace extends Module {
    private final TimerUtil attackTimer;
    private int savedSlot;
    private double fallStartY;
    private boolean isFalling;
    private boolean slamExecuted;
    private boolean maceHit;
    private int slamTick;
    private int attackDelayOverride;

    public AutoMace() {
        super("AutoMace", Category.Combat, "Automatically attacks with mace");
        this.attackTimer = new TimerUtil();
        this.savedSlot = -1;
        this.fallStartY = -1.0d;
        this.isFalling = false;
        this.slamExecuted = false;
        this.maceHit = false;
        this.slamTick = 0;
        this.attackDelayOverride = -1;
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Min Fall Distance", this, 3.0d, 1.0d, 10.0d, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Attack Delay", this, 100.0d, 0.0d, 500.0d, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Density Threshold", this, 7.0d, 1.0d, 20.0d, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Target Players", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Target Mobs", this, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Stun Slam", this, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Only Axe", this, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Auto Switch Mace", this, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Stay On Mace", this, false));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (RodCombo.isComboRunning()) {
            return;
        }
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        updateFall();
        attack();
    }

    /** Selects a mace from the hotbar for the strike requested by RodCombo. */
    public static boolean selectComboMace() {
        if (mc == null || mc.field_1724 == null) return false;
        for (int i = 0; i < 9; i++) {
            if (mc.field_1724.method_31548().method_5438(i).method_7909() == class_1802.field_49814) {
                mc.field_1724.method_31548().method_61496(i);
                return true;
            }
        }
        return false;
    }

    /** Executes the single mace strike after the selected hotbar slot has synchronized. */
    public static boolean executeComboHit(class_1309 target) {
        if (mc == null || mc.field_1724 == null || mc.field_1761 == null || target == null || !target.method_5805()) return false;
        if (mc.field_1724.method_5998(class_1268.field_5808).method_7909() != class_1802.field_49814) return false;
        mc.field_1761.method_2918(mc.field_1724, target);
        mc.field_1724.method_6104(class_1268.field_5808);
        return true;
    }

    private void updateFall() {
        boolean onGround = mc.field_1724.method_24828();
        boolean falling = mc.field_1724.method_18798().field_1351 < -0.1d;
        boolean rising = mc.field_1724.method_18798().field_1351 > 0.1d;
        double currentY = mc.field_1724.method_23318();
        if (onGround) {
            if (this.isFalling) {
                resetFall();
            }
            if (this.savedSlot != -1 && !getBoolSetting("Stay On Mace")) {
                switchToSlot(this.savedSlot);
                this.savedSlot = -1;
                return;
            }
            return;
        }
        if (rising && this.maceHit) {
            this.maceHit = false;
            this.fallStartY = currentY;
        }
        if (!this.isFalling) {
            this.isFalling = true;
            this.fallStartY = currentY;
            this.slamExecuted = false;
            this.maceHit = false;
            this.slamTick = 0;
            return;
        }
        if (falling && this.fallStartY != -1.0d && currentY > this.fallStartY) {
            this.fallStartY = currentY;
        }
    }

    private void attack() {
        class_1297 class_1297VarMethod_17782;
        if (!this.isFalling || mc.field_1724.method_18798().field_1351 >= -0.1d) {
            return;
        }
        double fallDist = this.fallStartY == -1.0d ? 0.0d : Math.max(0.0d, this.fallStartY - mc.field_1724.method_23318());
        if (fallDist < getDoubleSetting("Min Fall Distance")) {
            return;
        }
        if (mc.field_1765 != null && mc.field_1765.method_17783() == class_239.class_240.field_1331) {
            class_1297VarMethod_17782 = ((class_3966) mc.field_1765).method_17782();
        } else {
            class_1297VarMethod_17782 = null;
        }
        class_1297 target = class_1297VarMethod_17782;
        if (!isValidTarget(target)) {
            return;
        }
        if (getBoolSetting("Stun Slam")) {
            handleSlam(target, fallDist);
        }
        if (!getBoolSetting("Stun Slam") || this.slamExecuted || this.slamTick == 0) {
            handleMaceAttack(target);
        }
    }

    /* JADX WARN: Code duplicated, block: B:9:0x002a  */
    private void handleSlam(class_1297 target, double fallDist) {
        boolean z;
        if (target instanceof class_1657) {
            class_1657 player = (class_1657) target;
            if (player.method_6039() && class_1802.field_8255.equals(player.method_6030().method_7909())) {
                z = true;
            } else {
                z = false;
            }
        } else {
            z = false;
        }
        boolean targetBlocking = z;
        if (getBoolSetting("Only Axe") && !isAxe(mc.field_1724.method_5998(class_1268.field_5808))) {
            return;
        }
        if (targetBlocking && fallDist > getDoubleSetting("Min Fall Distance") && !this.slamExecuted && this.slamTick == 0) {
            if (this.savedSlot == -1) {
                this.savedSlot = mc.field_1724.method_31548().method_67532();
            }
            this.slamTick = 1;
        }
        if (this.slamTick == 1) {
            int axeSlot = getBoolSetting("Only Axe") ? mc.field_1724.method_31548().method_67532() : getAxeSlotId();
            if (axeSlot != -1) {
                mc.field_1724.method_31548().method_61496(axeSlot);
                mc.field_1761.method_2918(mc.field_1724, target);
            }
            this.slamTick = 2;
            return;
        }
        if (this.slamTick == 2) {
            switchToMace();
            this.slamExecuted = true;
            this.slamTick = 0;
        }
    }

    private void handleMaceAttack(class_1297 target) {
        if (this.maceHit) {
            return;
        }
        double fallDist = this.fallStartY == -1.0d ? 0.0d : Math.max(0.0d, this.fallStartY - mc.field_1724.method_23318());
        if (!hasMace()) {
            if (this.savedSlot == -1) {
                this.savedSlot = mc.field_1724.method_31548().method_67532();
            }
            if (getBoolSetting("Auto Switch Mace")) {
                switchToAppropriateMace(fallDist);
            } else {
                switchToMace();
            }
        } else if (getBoolSetting("Auto Switch Mace")) {
            switchToAppropriateMace(fallDist);
        }
        if (hasMace() && this.attackTimer.hasElapsedTime(getEffectiveAttackDelay(), true)) {
            mc.field_1761.method_2918(mc.field_1724, target);
            this.maceHit = true;
        }
    }

    private boolean isValidTarget(class_1297 entity) {
        if (entity == null || entity == mc.field_1724 || !(entity instanceof class_1309)) {
            return false;
        }
        class_1309 livingEntity = (class_1309) entity;
        if (!livingEntity.method_5805()) {
            return false;
        }
        if (entity instanceof class_1657) {
            return getBoolSetting("Target Players");
        }
        return getBoolSetting("Target Mobs");
    }

    private int getAxeSlotId() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (isAxe(stack)) {
                return i;
            }
        }
        return -1;
    }

    private boolean isAxe(class_1799 stack) {
        return stack.method_7909() instanceof class_1743;
    }

    private boolean hasMace() {
        return mc.field_1724.method_5998(class_1268.field_5808).method_7909() == class_1802.field_49814;
    }

    private void switchToMace() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() == class_1802.field_49814) {
                mc.field_1724.method_31548().method_61496(i);
                return;
            }
        }
    }

    private void switchToAppropriateMace(double fallDistance) {
        boolean useDensity = fallDistance >= getDoubleSetting("Density Threshold");
        int targetSlot = useDensity ? findDensityMaceSlot() : findBreachMaceSlot();
        if (targetSlot == -1) {
            targetSlot = findAnyMaceSlot();
        }
        if (targetSlot != -1) {
            mc.field_1724.method_31548().method_61496(targetSlot);
        }
    }

    private int findDensityMaceSlot() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() == class_1802.field_49814 && hasDensityEnchantment(stack)) {
                return i;
            }
        }
        return -1;
    }

    private int findBreachMaceSlot() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() == class_1802.field_49814 && hasBreachEnchantment(stack)) {
                return i;
            }
        }
        return -1;
    }

    private int findAnyMaceSlot() {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() == class_1802.field_49814) {
                return i;
            }
        }
        return -1;
    }

    private boolean hasDensityEnchantment(class_1799 stack) {
        for (class_6880<class_1887> enchant : stack.method_58657().method_57534()) {
            if (enchant.method_40230().isPresent() && ((class_5321) enchant.method_40230().get()).toString().contains("density")) {
                return true;
            }
        }
        return false;
    }

    private boolean hasBreachEnchantment(class_1799 stack) {
        for (class_6880<class_1887> enchant : stack.method_58657().method_57534()) {
            if (enchant.method_40230().isPresent() && ((class_5321) enchant.method_40230().get()).toString().contains("breach")) {
                return true;
            }
        }
        return false;
    }

    private void switchToSlot(int slot) {
        if (slot >= 0 && slot < 9) {
            mc.field_1724.method_31548().method_61496(slot);
        }
    }

    private void resetFall() {
        this.isFalling = false;
        this.fallStartY = -1.0d;
        this.slamExecuted = false;
        this.maceHit = false;
        this.slamTick = 0;
    }

    private double getDoubleSetting(String name) {
        Setting s = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, name);
        if (s != null) {
            return s.getValDouble();
        }
        return 0.0d;
    }

    private boolean getBoolSetting(String name) {
        Setting s = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, name);
        return s != null && s.getValBoolean();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        this.savedSlot = -1;
        this.fallStartY = -1.0d;
        this.isFalling = false;
        this.slamExecuted = false;
        this.maceHit = false;
        this.slamTick = 0;
        this.attackTimer.reset();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.savedSlot != -1) {
            switchToSlot(this.savedSlot);
        }
        resetAll();
    }

    private void resetAll() {
        this.savedSlot = -1;
        this.fallStartY = -1.0d;
        this.isFalling = false;
        this.slamExecuted = false;
        this.maceHit = false;
        this.slamTick = 0;
        this.attackTimer.reset();
    }

    public void setAttackDelayOverride(int delay) {
        this.attackDelayOverride = delay;
    }

    public void clearAttackDelayOverride() {
        this.attackDelayOverride = -1;
    }

    private int getEffectiveAttackDelay() {
        return this.attackDelayOverride >= 0 ? this.attackDelayOverride : (int) getDoubleSetting("Attack Delay");
    }
}
