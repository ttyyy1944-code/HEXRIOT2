package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.module.impl.AutoSign;
import com.eclipseware.hexriot.client.module.impl.Backtrack;
import com.eclipseware.hexriot.client.module.impl.BlinkModule;
import com.eclipseware.hexriot.client.utils.RotationManager;
import com.eclipseware.hexriot.client.utils.SilentAimUtil;
import io.netty.channel.ChannelHandlerContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2535;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import net.minecraft.class_2848;
import net.minecraft.class_2877;
import net.minecraft.class_2879;
import net.minecraft.class_310;
import net.minecraft.class_7439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/ConnectionMixin.class */
@Mixin({class_2535.class})
@Environment(EnvType.CLIENT)
public class ConnectionMixin {
    private static boolean isSpoofing = false;
    private static float lastSentYaw = Float.NaN;
    private static float lastSentPitch = Float.NaN;

    @Inject(method = {"method_10743"}, at = {@At("HEAD")}, cancellable = true)
    private void onSend(class_2596<?> packet, CallbackInfo ci) {
        Module freecam;
        if (BlinkModule.isActive()) {
            BlinkModule.queuePacket(packet);
            if (!(packet instanceof class_2877)) {
                ci.cancel();
                return;
            }
        }
        if (Backtrack.isActive()) {
            Backtrack.queuePacket(packet);
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return;
        }
        if (packet instanceof class_2828) {
            class_2828 movePacket = (class_2828) packet;
            if (!isSpoofing) {
                boolean rotationSpoof = RotationManager.isActive();
                boolean silentAimSpoof = SilentAimUtil.isActive();
                if (rotationSpoof || silentAimSpoof) {
                    float yaw = silentAimSpoof ? SilentAimUtil.getYaw() : RotationManager.getServerYaw();
                    float pitch = silentAimSpoof ? SilentAimUtil.getPitch() : RotationManager.getServerPitch();
                    boolean onGround = mc.field_1724.method_24828();
                    double px = movePacket.method_12269(mc.field_1724.method_23317());
                    double py = movePacket.method_12268(mc.field_1724.method_23318());
                    double pz = movePacket.method_12274(mc.field_1724.method_23321());
                    class_2828.class_2830 class_2829Var = null;
                    boolean isRot = movePacket.method_36172();
                    boolean isPos = movePacket.method_36171();
                    boolean rotChanged = Math.abs(yaw - lastSentYaw) >= 0.05f || Math.abs(pitch - lastSentPitch) >= 0.05f;
                    if (rotChanged) {
                        if (isPos) {
                            class_2829Var = new class_2828.class_2830(px, py, pz, yaw, pitch, onGround, true);
                        } else {
                            class_2829Var = new class_2828.class_2831(yaw, pitch, onGround, false);
                        }
                        lastSentYaw = yaw;
                        lastSentPitch = pitch;
                    } else if (isPos) {
                        class_2829Var = new class_2828.class_2829(px, py, pz, onGround, false);
                    } else if (isRot) {
                        ci.cancel();
                        if (silentAimSpoof) {
                            SilentAimUtil.consume();
                            return;
                        }
                        return;
                    }
                    if (silentAimSpoof) {
                        SilentAimUtil.consume();
                    }
                    if (class_2829Var != null) {
                        isSpoofing = true;
                        ci.cancel();
                        ((class_2535) this).method_10743(class_2829Var);
                        isSpoofing = false;
                        return;
                    }
                } else if (movePacket.method_36172()) {
                    lastSentYaw = movePacket.method_12271(mc.field_1724.method_36454());
                    lastSentPitch = movePacket.method_12270(mc.field_1724.method_36455());
                }
            }
        }
        if (packet instanceof class_2877) {
            class_2877 signPacket = (class_2877) packet;
            boolean hasText = false;
            for (String line : signPacket.method_12508()) {
                if (line != null && !line.isEmpty()) {
                    hasText = true;
                    break;
                }
            }
            if (hasText) {
                AutoSign.savedLines = signPacket.method_12508();
                AutoSign.isFront = signPacket.method_49751();
            }
        }
        if (((packet instanceof class_2828) || (packet instanceof class_2848) || (packet instanceof class_2879)) && HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (freecam = HexRiotClient.INSTANCE.moduleManager.getModule("Freecam")) != null && freecam.isToggled()) {
            ci.cancel();
        }
    }

    @Inject(method = {"method_10770"}, at = {@At("HEAD")}, cancellable = true)
    private void onChannelRead(ChannelHandlerContext context, class_2596<?> packet, CallbackInfo ci) {
        Module antiTrans;
        if (packet instanceof class_7439) {
            class_7439 chatPacket = (class_7439) packet;
            if (HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (antiTrans = HexRiotClient.INSTANCE.moduleManager.getModule("AntiTranslationKey")) != null && antiTrans.isToggled()) {
                String content = chatPacket.comp_763().getString();
                if (content.contains("%s%s%s%s%s")) {
                    ci.cancel();
                }
            }
        }
    }
}
