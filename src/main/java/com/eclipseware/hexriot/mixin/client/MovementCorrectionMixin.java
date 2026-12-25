package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/MovementCorrectionMixin.class */
@Mixin({class_746.class})
@Environment(EnvType.CLIENT)
public class MovementCorrectionMixin {

    @Unique
    private float eclipseSavedYRot;

    @Unique
    private boolean eclipseWasCorrecting = false;

    @Inject(method = {"method_6007"}, at = {@At("HEAD")})
    private void onAiStepHead(CallbackInfo ci) {
        this.eclipseWasCorrecting = false;
        if (RotationManager.isMovementCorrection() && RotationManager.isActive()) {
            class_746 player = (class_746) (Object) this;
            this.eclipseSavedYRot = player.method_36454();
            this.eclipseWasCorrecting = true;
            player.method_36456(RotationManager.getServerYaw());
        }
    }

    @Inject(method = {"method_6007"}, at = {@At("RETURN")})
    private void onAiStepReturn(CallbackInfo ci) {
        if (this.eclipseWasCorrecting) {
            class_746 player = (class_746) (Object) this;
            player.method_36456(this.eclipseSavedYRot);
            this.eclipseWasCorrecting = false;
        }
    }
}
