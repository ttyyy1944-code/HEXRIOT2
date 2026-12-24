package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/ParticleEngineMixin.class */
@Mixin({class_702.class})
@Environment(EnvType.CLIENT)
public class ParticleEngineMixin {
    @Inject(method = {"method_3058"}, at = {@At("HEAD")}, cancellable = true)
    private void onAddParticle(class_703 particle, CallbackInfo ci) {
        Module noParticles;
        if (HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (noParticles = HexRiotClient.INSTANCE.moduleManager.getModule("NoParticles")) != null && noParticles.isToggled()) {
            ci.cancel();
        }
    }
}
