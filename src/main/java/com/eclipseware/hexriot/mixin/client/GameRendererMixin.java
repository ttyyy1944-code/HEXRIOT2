package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.module.impl.RenderOptimizer;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/GameRendererMixin.class */
@Mixin({class_757.class})
@Environment(EnvType.CLIENT)
public class GameRendererMixin {
    private int itemActivationTicks;

    @Inject(method = {"method_3182"}, at = {@At("HEAD")})
    private void onTick(CallbackInfo ci) {
        Setting fastTotem;
        if (RenderOptimizer.INSTANCE != null && RenderOptimizer.INSTANCE.isToggled() && (fastTotem = HexRiotClient.INSTANCE.settingsManager.getSettingByName(RenderOptimizer.INSTANCE, "Fast Totem Anim")) != null && fastTotem.getValBoolean() && this.itemActivationTicks > 0) {
            this.itemActivationTicks -= 2;
            if (this.itemActivationTicks < 0) {
                this.itemActivationTicks = 0;
            }
        }
    }

    @Inject(method = {"method_3198"}, at = {@At("HEAD")}, cancellable = true)
    private void onBobHurt(class_4587 poseStack, float partialTicks, CallbackInfo ci) {
        Setting noHurtCam;
        if (RenderOptimizer.INSTANCE != null && RenderOptimizer.INSTANCE.isToggled() && (noHurtCam = HexRiotClient.INSTANCE.settingsManager.getSettingByName(RenderOptimizer.INSTANCE, "No Hurt Cam")) != null && noHurtCam.getValBoolean()) {
            ci.cancel();
        }
    }

    @Inject(method = {"method_3189"}, at = {@At("HEAD")}, cancellable = true)
    private void onDisplayItemActivation(class_1799 stack, CallbackInfo ci) {
        Module noTotemPop;
        if (stack != null && stack.method_31574(class_1802.field_8288) && HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (noTotemPop = HexRiotClient.INSTANCE.moduleManager.getModule("NoTotemPop")) != null && noTotemPop.isToggled()) {
            ci.cancel();
        }
    }
}
