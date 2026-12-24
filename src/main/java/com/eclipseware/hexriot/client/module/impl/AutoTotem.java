package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1802;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_490;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoTotem.class */
@Environment(EnvType.CLIENT)
public class AutoTotem extends Module {
    private static final int MIN_DURATION_MS = 5;
    private static final int MAX_DURATION_MS = 175;
    private final Setting durationMs;
    private volatile boolean sequenceRunning;
    private volatile long lastPopMs;

    public AutoTotem() {
        super("AutoTotem", Category.Crystal, "Re-equips a totem right after a pop with a timed inventory macro.");
        this.sequenceRunning = false;
        this.lastPopMs = 0L;
        setSubCategory("Crystal PvP");
        this.durationMs = new Setting("Duration (ms)", this, 45.0d, 5.0d, 175.0d, true);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.durationMs);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        this.sequenceRunning = false;
        this.lastPopMs = 0L;
    }

    public void onLocalTotemPop() {
        int totemSlot;
        if (!isToggled() || mc.field_1724 == null || mc.field_1761 == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (this.sequenceRunning || now - this.lastPopMs < 50 || (totemSlot = findTotemSlot()) == -1) {
            return;
        }
        this.lastPopMs = now;
        int requestedDuration = clampDuration((int) Math.round(this.durationMs.getValDouble()));
        this.sequenceRunning = true;
        Thread worker = new Thread(() -> {
            runTimedSwapSequence(totemSlot, requestedDuration);
        }, "AutoTotemSequence");
        worker.setDaemon(true);
        worker.start();
    }

    private void runTimedSwapSequence(int totemSlot, int durationMs) {
        long startNanos = System.nanoTime();
        long totalNanos = Math.max(0L, durationMs) * 1000000;
        long swapAtNanos = totalNanos / 2;
        try {
            if (findTotemSlot() == -1) {
                return;
            }
            executeOnClientThread(() -> {
                if (mc.field_1724 != null && !(mc.field_1755 instanceof class_490)) {
                    mc.method_1507(new class_490(mc.field_1724));
                }
            });
            sleepUntil(startNanos + swapAtNanos);
            executeOnClientThread(() -> {
                performMouseSwapToOffhand(totemSlot);
            });
            sleepUntil(startNanos + totalNanos);
            executeOnClientThread(() -> {
                if (mc.field_1755 instanceof class_490) {
                    mc.method_1507((class_437) null);
                }
            });
        } finally {
            this.sequenceRunning = false;
        }
    }

    private void performMouseSwapToOffhand(int totemSlot) {
        if (mc.field_1724 == null || mc.field_1761 == null) {
            return;
        }
        class_437 class_437Var = mc.field_1755;
        if (class_437Var instanceof class_490) {
            class_490 invScreen = (class_490) class_437Var;
            if (totemSlot < 0 || totemSlot >= invScreen.method_17577().field_7761.size()) {
                return;
            }
            moveCursorToSlot(invScreen, invScreen.method_17577().method_7611(totemSlot));
            mc.field_1761.method_2906(mc.field_1724.field_7498.field_7763, totemSlot, 40, class_1713.field_7791, mc.field_1724);
        }
    }

    private void moveCursorToSlot(class_490 screen, class_1735 slot) {
        try {
            Field leftPosField = class_465.class.getDeclaredField("leftPos");
            Field topPosField = class_465.class.getDeclaredField("topPos");
            leftPosField.setAccessible(true);
            topPosField.setAccessible(true);
            int leftPos = leftPosField.getInt(screen);
            int topPos = topPosField.getInt(screen);
            double targetX = slot.field_7873 + leftPos + 8;
            double targetY = slot.field_7872 + topPos + 8;
            long windowHandle = 0;
            for (Field field : mc.method_22683().getClass().getDeclaredFields()) {
                if (field.getType() == Long.TYPE) {
                    field.setAccessible(true);
                    windowHandle = field.getLong(mc.method_22683());
                    break;
                }
            }
            if (windowHandle != 0) {
                double scale = mc.method_22683().method_4495();
                GLFW.glfwSetCursorPos(windowHandle, targetX * scale, targetY * scale);
            }
        } catch (Exception e) {
        }
    }

    private int findTotemSlot() {
        if (mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < 9; i++) {
            if (mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8288)) {
                return i + 36;
            }
        }
        for (int i2 = 9; i2 < 36; i2++) {
            if (mc.field_1724.method_31548().method_5438(i2).method_31574(class_1802.field_8288)) {
                return i2;
            }
        }
        return -1;
    }

    private void executeOnClientThread(Runnable task) {
        CountDownLatch latch = new CountDownLatch(1);
        mc.execute(() -> {
            try {
                task.run();
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(1L, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void sleep(int ms) {
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private int clampDuration(int inputMs) {
        return Math.max(MIN_DURATION_MS, Math.min(MAX_DURATION_MS, inputMs));
    }

    private void sleepUntil(long targetNanos) {
        while (true) {
            long remainingNanos = targetNanos - System.nanoTime();
            if (remainingNanos <= 0) {
                return;
            }
            long sleepMillis = remainingNanos / 1000000;
            if (sleepMillis > 1) {
                sleep((int) Math.min(2147483647L, sleepMillis - 1));
            } else {
                sleep(1);
            }
        }
    }
}
