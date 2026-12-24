package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.cheat.AntiCheatProfile;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2848;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/WTap.class */
@Environment(EnvType.CLIENT)
public class WTap extends Module {
    private int phase;
    private int ticksRemaining;
    private int jitterTicks;

    public WTap() {
        super("WTap", Category.Combat, "Releases forward key on hit to reset sprint knockback.");
        this.phase = 0;
        this.ticksRemaining = 0;
        this.jitterTicks = 0;
    }

    public void onAttackLanded() {
        if (isToggled() && mc.field_1724 != null && mc.field_1690 != null && this.phase == 0 && mc.field_1690.field_1894.method_1434()) {
            this.phase = 1;
            Setting waitSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Wait Ticks");
            int base = waitSetting != null ? (int) waitSetting.getValDouble() : 0;
            this.jitterTicks = (int) (Math.random() * 2.0d);
            this.ticksRemaining = base + this.jitterTicks;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.field_1690 == null || this.phase == 0) {
            return;
        }
        switch (this.phase) {
            case 1:
                if (!mc.field_1690.field_1894.method_1434()) {
                    this.phase = 0;
                } else {
                    this.ticksRemaining--;
                    if (this.ticksRemaining <= 0) {
                        if (AntiCheatProfile.wtapSilentMode()) {
                            sendSprintPacket(false);
                        } else {
                            mc.field_1690.field_1894.method_23481(false);
                        }
                        this.phase = 2;
                        Setting actionSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Action Ticks");
                        int base = actionSetting != null ? (int) actionSetting.getValDouble() : 1;
                        this.ticksRemaining = base + ((int) (Math.random() * 2.0d));
                    }
                }
                break;
            case 2:
                this.ticksRemaining--;
                if (this.ticksRemaining <= 0) {
                    if (AntiCheatProfile.wtapSilentMode()) {
                        sendSprintPacket(true);
                    } else if (isPhysicallyHoldingW()) {
                        mc.field_1690.field_1894.method_23481(true);
                    }
                    this.phase = 0;
                }
                break;
        }
    }

    private void sendSprintPacket(boolean start) {
        class_2848.class_2849 class_2849Var;
        if (mc.method_1562() == null || mc.field_1724 == null) {
            return;
        }
        if (start) {
            class_2849Var = class_2848.class_2849.field_12981;
        } else {
            class_2849Var = class_2848.class_2849.field_12985;
        }
        class_2848.class_2849 action = class_2849Var;
        mc.method_1562().method_52787(new class_2848(mc.field_1724, action));
    }

    private boolean isPhysicallyHoldingW() {
        long window = getWindowHandle();
        return window != 0 && GLFW.glfwGetKey(window, mc.field_1690.field_1894.method_1429().method_1444()) == 1;
    }

    private long getWindowHandle() {
        try {
            for (Field f : mc.method_22683().getClass().getDeclaredFields()) {
                if (f.getType() == Long.TYPE) {
                    f.setAccessible(true);
                    return f.getLong(mc.method_22683());
                }
            }
            return 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.phase == 2 && mc.field_1690 != null && isPhysicallyHoldingW()) {
            mc.field_1690.field_1894.method_23481(true);
        }
        this.phase = 0;
        this.ticksRemaining = 0;
    }
}
