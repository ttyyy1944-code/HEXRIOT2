package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.RenderOptimizer;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_266;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/GuiMixin.class */
@Mixin({class_329.class})
@Environment(EnvType.CLIENT)
public class GuiMixin {
    @Inject(method = {"method_55803"}, at = {@At("HEAD")}, cancellable = true)
    private void onRenderScoreboardSidebar(class_332 guiGraphics, class_266 objective, CallbackInfo ci) {
        Setting noScoreboard;
        if (RenderOptimizer.INSTANCE != null && RenderOptimizer.INSTANCE.isToggled() && (noScoreboard = HexRiotClient.INSTANCE.settingsManager.getSettingByName(RenderOptimizer.INSTANCE, "No Scoreboard")) != null && noScoreboard.getValBoolean()) {
            ci.cancel();
        }
    }
}
