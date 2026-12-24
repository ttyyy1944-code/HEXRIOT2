package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.JumpReset;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_2743;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/JumpResetMixin.class */
@Mixin({class_2743.class})
@Environment(EnvType.CLIENT)
public class JumpResetMixin {
    @Inject(method = {"<init>(ILnet/minecraft/class_243;)V"}, at = {@At("TAIL")})
    private void onConstruct(int entityId, class_243 velocity, CallbackInfo ci) {
        JumpReset jumpReset;
        if (HexRiotClient.INSTANCE == null || HexRiotClient.INSTANCE.moduleManager == null || (jumpReset = (JumpReset) HexRiotClient.INSTANCE.moduleManager.getModule("JumpReset")) == null || !jumpReset.isToggled()) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 != null && entityId == mc.field_1724.method_5628()) {
            double velocityMagnitude = Math.sqrt((velocity.field_1352 * velocity.field_1352) + (velocity.field_1351 * velocity.field_1351) + (velocity.field_1350 * velocity.field_1350));
            Setting thresholdSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(jumpReset, "Velocity Threshold");
            double threshold = thresholdSetting != null ? thresholdSetting.getValDouble() : 0.1d;
            if (velocityMagnitude > threshold) {
                jumpReset.onKnockback();
            }
        }
    }
}
