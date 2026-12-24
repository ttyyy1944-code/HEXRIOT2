package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.module.impl.RenderOptimizer;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1058;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/ScreenEffectRendererMixin.class */
@Mixin({class_4603.class})
@Environment(EnvType.CLIENT)
public class ScreenEffectRendererMixin {
    @Inject(method = {"method_23070"}, at = {@At("HEAD")}, cancellable = true)
    private static void onRenderFire(class_4587 poseStack, class_4597 multiBufferSource, class_1058 textureAtlasSprite, CallbackInfo ci) {
        Setting lowFire;
        Module lowFireModule;
        if (HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (lowFireModule = HexRiotClient.INSTANCE.moduleManager.getModule("LowFire")) != null && lowFireModule.isToggled()) {
            ci.cancel();
        } else if (RenderOptimizer.INSTANCE != null && RenderOptimizer.INSTANCE.isToggled() && (lowFire = HexRiotClient.INSTANCE.settingsManager.getSettingByName(RenderOptimizer.INSTANCE, "Low Fire")) != null && lowFire.getValBoolean()) {
            poseStack.method_46416(0.0f, -0.3f, 0.0f);
        }
    }
}
