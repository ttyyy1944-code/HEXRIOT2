package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FriendManager;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import com.eclipseware.hexriot.client.utils.cheat.TimerUtil;
import java.awt.Color;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_332;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Backtrack.class */
@Environment(EnvType.CLIENT)
public class Backtrack extends Module {
    public static Backtrack INSTANCE;
    private static final ConcurrentLinkedQueue<QueuedPacket> PACKET_QUEUE = new ConcurrentLinkedQueue<>();
    private static final AtomicLong LATENCY_TIMER = new AtomicLong(0);
    private static final List<class_1297> TRACKED_ENTITIES = new ArrayList();
    private static volatile boolean isActive = false;
    private TimerUtil pulseTimer;
    private TimerUtil dumpCooldown;
    private final Map<Integer, Deque<TrackedPos>> positionHistory;
    private class_1297 target;
    private long lastAttackTime;
    private int currentChance;

    /* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Backtrack$TrackedPos.class */
    @Environment(EnvType.CLIENT)
    private static final class TrackedPos {
        final long timestamp;
        final class_243 pos;

        TrackedPos(long timestamp, class_243 pos) {
            this.timestamp = timestamp;
            this.pos = pos;
        }
    }

    public Backtrack() {
        super("Backtrack", Category.Combat, "Delays entity position updates to extend hitbox window.");
        this.pulseTimer = new TimerUtil();
        this.dumpCooldown = new TimerUtil();
        this.positionHistory = new ConcurrentHashMap();
        this.lastAttackTime = 0L;
        this.currentChance = 0;
        INSTANCE = this;
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            renderBacktrack(guiGraphics, tickDelta);
        });
    }

    public static void queuePacket(class_2596<?> packet) {
        if (isActive) {
            PACKET_QUEUE.offer(new QueuedPacket(packet, System.currentTimeMillis()));
        }
    }

    public static boolean isActive() {
        return isActive;
    }

    public static ConcurrentLinkedQueue<QueuedPacket> getPacketQueue() {
        return PACKET_QUEUE;
    }

    public static void setLatencyTimer(long timer) {
        LATENCY_TIMER.set(timer);
    }

    public static void addTrackedEntity(class_1297 entity) {
        if (!TRACKED_ENTITIES.contains(entity)) {
            TRACKED_ENTITIES.add(entity);
        }
    }

    public static List<class_1297> getTrackedEntities() {
        return new ArrayList(TRACKED_ENTITIES);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        isActive = true;
        PACKET_QUEUE.clear();
        Setting delayMin = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Min (ms)");
        Setting delayMax = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Max (ms)");
        long min = delayMin != null ? (long) delayMin.getValDouble() : 100L;
        long max = delayMax != null ? (long) delayMax.getValDouble() : 500L;
        LATENCY_TIMER.set((long) (min + (Math.random() * (max - min))));
        this.pulseTimer.reset();
        this.dumpCooldown.reset();
        this.positionHistory.clear();
        this.target = null;
        this.currentChance = (int) (Math.random() * 100.0d);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        isActive = false;
        dumpPackets(false);
        TRACKED_ENTITIES.clear();
        this.positionHistory.clear();
        this.target = null;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null || mc.method_1562() == null) {
            PACKET_QUEUE.clear();
            return;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Latency";
        Setting delayMin = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Min (ms)");
        Setting delayMax = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Max (ms)");
        long min = delayMin != null ? (long) delayMin.getValDouble() : 100L;
        long max = delayMax != null ? (long) delayMax.getValDouble() : 500L;
        switch (mode) {
            case "Pulse":
                if (this.pulseTimer.hasElapsedTime((long) (min + (Math.random() * (max - min))))) {
                    dumpPackets(false);
                    this.pulseTimer.reset();
                    break;
                }
                break;
            case "Latency":
                dumpPackets(true);
                break;
            default:
                dumpPackets(true);
                break;
        }
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        double range = rangeSetting != null ? rangeSetting.getValDouble() : 3.0d;
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay");
        int delay = delaySetting != null ? (int) delaySetting.getValDouble() : 150;
        Setting chanceSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Chance");
        float chance = chanceSetting != null ? (float) chanceSetting.getValDouble() : 50.0f;
        Setting attackTimeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Attack Timeout");
        long attackTimeout = attackTimeSetting != null ? (long) attackTimeSetting.getValDouble() : 1000L;
        long now = System.currentTimeMillis();
        boolean recentAttack = now - this.lastAttackTime < attackTimeout;
        class_1657 class_1657Var = null;
        double bestDist = range + 1.0d;
        for (class_1657 class_1657Var2 : mc.field_1687.method_18112()) {
            if (class_1657Var2 != mc.field_1724 && (class_1657Var2 instanceof class_1309)) {
                class_1309 le = (class_1309) class_1657Var2;
                if (le.method_5805()) {
                    if (class_1657Var2 instanceof class_1657) {
                        class_1657 p = class_1657Var2;
                        if (FriendManager.isFriend(p)) {
                        }
                    }
                    double dist = mc.field_1724.method_5739(class_1657Var2);
                    if (dist <= range && dist < bestDist) {
                        bestDist = dist;
                        class_1657Var = class_1657Var2;
                    }
                }
            }
        }
        if (class_1657Var != null && recentAttack && this.currentChance < chance) {
            this.target = class_1657Var;
            int id = this.target.method_5628();
            Deque<TrackedPos> history = this.positionHistory.computeIfAbsent(Integer.valueOf(id), k -> {
                return new ArrayDeque();
            });
            history.addLast(new TrackedPos(now, this.target.method_73189()));
            while (!history.isEmpty() && now - history.peekFirst().timestamp > delay) {
                history.pollFirst();
            }
        } else {
            if (this.target != null) {
                this.positionHistory.remove(Integer.valueOf(this.target.method_5628()));
                this.target = null;
            }
            this.currentChance = (int) (Math.random() * 100.0d);
        }
        Iterator<Map.Entry<Integer, Deque<TrackedPos>>> it = this.positionHistory.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Deque<TrackedPos>> entry = it.next();
            if (this.target == null || entry.getKey().intValue() != this.target.method_5628()) {
                it.remove();
            }
        }
    }

    private void dumpPackets(boolean latencyOnly) {
        QueuedPacket queued;
        if (mc.method_1562() == null) {
            PACKET_QUEUE.clear();
            return;
        }
        int guard = 0;
        while (!PACKET_QUEUE.isEmpty()) {
            int i = guard;
            guard++;
            if (i < 1000 && (queued = PACKET_QUEUE.peek()) != null) {
                if (!latencyOnly || queued.timestamp <= 0 || queued.timestamp + LATENCY_TIMER.get() < System.currentTimeMillis()) {
                    try {
                        queued.packet.method_65081(mc.field_1724.field_3944);
                    } catch (Throwable th) {
                    }
                    PACKET_QUEUE.poll();
                } else {
                    return;
                }
            } else {
                return;
            }
        }
    }

    public static void dumpAll() {
        dumpPacketsStatic(false);
    }

    private static void dumpPacketsStatic(boolean latencyOnly) {
        QueuedPacket queued;
        if (mc.method_1562() == null) {
            PACKET_QUEUE.clear();
            return;
        }
        int guard = 0;
        while (!PACKET_QUEUE.isEmpty()) {
            int i = guard;
            guard++;
            if (i < 1000 && (queued = PACKET_QUEUE.poll()) != null) {
                queued.packet.method_65081(mc.field_1724.field_3944);
            } else {
                return;
            }
        }
    }

    /* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket.class */
    @Environment(EnvType.CLIENT)
    public static final class QueuedPacket extends Record {
        private final class_2596<?> packet;
        private final long timestamp;

        public QueuedPacket(class_2596<?> packet, long timestamp) {
            this.packet = packet;
            this.timestamp = timestamp;
        }

        @Override // java.lang.Record
        public final String toString() {
            return (String) ObjectMethods.bootstrap(MethodHandles.lookup(), "toString", MethodType.methodType(String.class, QueuedPacket.class), QueuedPacket.class, "packet;timestamp", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket;->packet:Lnet/minecraft/class_2596;", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket;->timestamp:J").dynamicInvoker().invoke(this) /* invoke-custom */;
        }

        @Override // java.lang.Record
        public final int hashCode() {
            return (int) ObjectMethods.bootstrap(MethodHandles.lookup(), "hashCode", MethodType.methodType(Integer.TYPE, QueuedPacket.class), QueuedPacket.class, "packet;timestamp", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket;->packet:Lnet/minecraft/class_2596;", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket;->timestamp:J").dynamicInvoker().invoke(this) /* invoke-custom */;
        }

        @Override // java.lang.Record
        public final boolean equals(Object o) {
            return (boolean) ObjectMethods.bootstrap(MethodHandles.lookup(), "equals", MethodType.methodType(Boolean.TYPE, QueuedPacket.class, Object.class), QueuedPacket.class, "packet;timestamp", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket;->packet:Lnet/minecraft/class_2596;", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/Backtrack$QueuedPacket;->timestamp:J").dynamicInvoker().invoke(this, o) /* invoke-custom */;
        }

        public class_2596<?> packet() {
            return this.packet;
        }

        public long timestamp() {
            return this.timestamp;
        }
    }

    public void onAttack(class_1297 entity) {
        this.lastAttackTime = System.currentTimeMillis();
        this.currentChance = (int) (Math.random() * 100.0d);
    }

    public class_243 getBacktrackedPos(class_1297 entity) {
        Deque<TrackedPos> history;
        if (!isToggled() || entity == null || (history = this.positionHistory.get(Integer.valueOf(entity.method_5628()))) == null || history.isEmpty()) {
            return null;
        }
        TrackedPos oldest = history.peekFirst();
        double myDist = mc.field_1724.method_5739(entity);
        class_243 oldPos = oldest.pos;
        double oldDist = mc.field_1724.method_73189().method_1022(oldPos);
        if (oldDist < myDist) {
            return oldPos;
        }
        return null;
    }

    public boolean isTracking() {
        return (!isToggled() || this.target == null || this.positionHistory.isEmpty()) ? false : true;
    }

    public class_1297 getTarget() {
        return this.target;
    }

    private void renderBacktrack(class_332 guiGraphics, Object tickDeltaObj) {
        class_243 btPos;
        if (!isToggled() || mc.field_1724 == null || this.target == null) {
            return;
        }
        Setting vizSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Visualizer");
        if ((vizSetting == null || vizSetting.getValBoolean()) && (btPos = getBacktrackedPos(this.target)) != null) {
            float partialTick = getTickDelta(tickDeltaObj);
            float hw = this.target.method_17681() / 2.0f;
            float h = this.target.method_17682();
            double[][] corners = {new double[]{btPos.field_1352 - ((double) hw), btPos.field_1351, btPos.field_1350 - ((double) hw)}, new double[]{btPos.field_1352 + ((double) hw), btPos.field_1351, btPos.field_1350 - ((double) hw)}, new double[]{btPos.field_1352 - ((double) hw), btPos.field_1351 + ((double) h), btPos.field_1350 - ((double) hw)}, new double[]{btPos.field_1352 + ((double) hw), btPos.field_1351 + ((double) h), btPos.field_1350 - ((double) hw)}, new double[]{btPos.field_1352 - ((double) hw), btPos.field_1351, btPos.field_1350 + ((double) hw)}, new double[]{btPos.field_1352 + ((double) hw), btPos.field_1351, btPos.field_1350 + ((double) hw)}, new double[]{btPos.field_1352 - ((double) hw), btPos.field_1351 + ((double) h), btPos.field_1350 + ((double) hw)}, new double[]{btPos.field_1352 + ((double) hw), btPos.field_1351 + ((double) h), btPos.field_1350 + ((double) hw)}};
            double minX = Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;
            double maxX = -1.7976931348623157E308d;
            double maxY = -1.7976931348623157E308d;
            boolean valid = false;
            for (double[] c : corners) {
                Vector3d proj = RenderUtils.project2D(c[0], c[1], c[2], partialTick);
                if (proj != null) {
                    valid = true;
                    if (proj.x < minX) {
                        minX = proj.x;
                    }
                    if (proj.x > maxX) {
                        maxX = proj.x;
                    }
                    if (proj.y < minY) {
                        minY = proj.y;
                    }
                    if (proj.y > maxY) {
                        maxY = proj.y;
                    }
                }
            }
            if (valid) {
                int ix = (int) minX;
                int iy = (int) minY;
                int ix2 = (int) maxX;
                int iy2 = (int) maxY;
                Color themeColor = RenderUtils.getThemeAccentColor();
                int ghostFill = new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 25).getRGB();
                int ghostOutline = new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 100).getRGB();
                int black = new Color(0, 0, 0, 100).getRGB();
                guiGraphics.method_25294(ix + 1, iy + 1, ix2 - 1, iy2 - 1, ghostFill);
                guiGraphics.method_25294(ix - 1, iy - 1, ix2 + 1, iy, black);
                guiGraphics.method_25294(ix - 1, iy2, ix2 + 1, iy2 + 1, black);
                guiGraphics.method_25294(ix - 1, iy - 1, ix, iy2 + 1, black);
                guiGraphics.method_25294(ix2, iy - 1, ix2 + 1, iy2 + 1, black);
                guiGraphics.method_25294(ix, iy, ix2, iy + 1, ghostOutline);
                guiGraphics.method_25294(ix, iy2 - 1, ix2, iy2, ghostOutline);
                guiGraphics.method_25294(ix, iy, ix + 1, iy2, ghostOutline);
                guiGraphics.method_25294(ix2 - 1, iy, ix2, iy2, ghostOutline);
            }
        }
    }

    private float getTickDelta(Object tickDeltaObj) {
        if (tickDeltaObj instanceof Float) {
            return ((Float) tickDeltaObj).floatValue();
        }
        for (Method m : tickDeltaObj.getClass().getMethods()) {
            if (m.getReturnType() == Float.TYPE) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Boolean.TYPE) {
                    try {
                        return ((Float) m.invoke(tickDeltaObj, true)).floatValue();
                    } catch (Exception e) {
                    }
                } else if (m.getParameterCount() == 0) {
                    String name = m.getName().toLowerCase();
                    if (name.contains("tick") || name.contains("delta") || name.contains("frame")) {
                        try {
                            return ((Float) m.invoke(tickDeltaObj, new Object[0])).floatValue();
                        } catch (Exception e2) {
                        }
                    }
                } else {
                    continue;
                }
            }
        }
        return 1.0f;
    }
}
