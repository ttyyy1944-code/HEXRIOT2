package com.eclipseware.hexriot.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2720;
import net.minecraft.class_8673;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/ClientPacketListenerMixin.class */
@Mixin({class_8673.class})
@Environment(EnvType.CLIENT)
public class ClientPacketListenerMixin {
    @Inject(method = {"method_52784"}, at = {@At("HEAD")}, cancellable = true)
    private void onResourcePackPush(class_2720 packet, CallbackInfo ci) {
        String url = packet.comp_2159().toLowerCase();
        if (url.contains("localhost") || url.contains("127.0.0.1") || url.contains("192.168.") || url.contains("10.") || url.contains("172.16.") || url.contains("0.0.0.0")) {
            System.err.println("[EclipseWare] Blocked malicious local SSRF resource pack exploit from server: " + url);
            ci.cancel();
        }
    }
}
