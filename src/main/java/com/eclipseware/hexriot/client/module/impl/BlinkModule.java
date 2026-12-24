package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.cheat.TimerUtil;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2596;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/BlinkModule.class */
@Environment(EnvType.CLIENT)
public class BlinkModule extends Module {
    private static final ConcurrentLinkedQueue<class_2596<?>> PACKET_QUEUE = new ConcurrentLinkedQueue<>();
    private static volatile boolean isActive = false;
    private static volatile boolean blockAll = false;
    private TimerUtil pulseTimer;
    private TimerUtil dumpCooldown;

    public BlinkModule() {
        super("Blink", Category.Combat);
        this.pulseTimer = new TimerUtil();
        this.dumpCooldown = new TimerUtil();
    }

    public static void queuePacket(class_2596<?> packet) {
        if (!isActive || blockAll) {
            return;
        }
        PACKET_QUEUE.offer(packet);
    }

    public static boolean isActive() {
        return isActive;
    }

    public static void setBlockAll(boolean block) {
        blockAll = block;
    }

    public static ConcurrentLinkedQueue<class_2596<?>> getPacketQueue() {
        return PACKET_QUEUE;
    }

    public static void dumpPackets() {
        class_2596<?> packet;
        if (mc.method_1562() == null) {
            PACKET_QUEUE.clear();
            return;
        }
        int guard = 0;
        boolean wasActive = isActive;
        isActive = false;
        while (!PACKET_QUEUE.isEmpty()) {
            int i = guard;
            guard++;
            if (i >= 1000 || (packet = PACKET_QUEUE.poll()) == null) {
                break;
            } else {
                mc.method_1562().method_52787(packet);
            }
        }
        isActive = wasActive;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        isActive = true;
        blockAll = false;
        PACKET_QUEUE.clear();
        Setting delayMin = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Min (ms)");
        Setting delayMax = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Max (ms)");
        long valDouble = delayMin != null ? (long) delayMin.getValDouble() : 100L;
        long valDouble2 = delayMax != null ? (long) delayMax.getValDouble() : 500L;
        this.pulseTimer.reset();
        this.dumpCooldown.reset();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        isActive = false;
        blockAll = false;
        dumpPackets();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.method_1562() == null) {
            PACKET_QUEUE.clear();
            return;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Pulse";
        Setting delayMin = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Min (ms)");
        Setting delayMax = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Max (ms)");
        long min = delayMin != null ? (long) delayMin.getValDouble() : 100L;
        long max = delayMax != null ? (long) delayMax.getValDouble() : 500L;
        if ("Pulse".equals(mode) && this.pulseTimer.hasElapsedTime((long) (min + (Math.random() * (max - min))))) {
            dumpPackets();
            this.pulseTimer.reset();
        }
    }

    public static boolean shouldBlockInventory() {
        return isActive;
    }
}
