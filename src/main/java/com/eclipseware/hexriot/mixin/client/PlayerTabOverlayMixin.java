package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_355;
import net.minecraft.class_5250;
import net.minecraft.class_640;
import net.minecraft.class_8828;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/PlayerTabOverlayMixin.class */
@Mixin({class_355.class})
@Environment(EnvType.CLIENT)
public class PlayerTabOverlayMixin {
    @Inject(method = {"method_1918"}, at = {@At("RETURN")}, cancellable = true)
    private void onGetNameForDisplay(class_640 playerInfo, CallbackInfoReturnable<class_2561> cir) {
        Module np = HexRiotClient.INSTANCE.moduleManager.getModule("NameProtect");
        if (np != null && np.isToggled() && class_310.method_1551().method_1548() != null) {
            String myName = class_310.method_1551().method_1548().method_1676();
            if (playerInfo.method_2966().name().equals(myName)) {
                class_2561 current = (class_2561) cir.getReturnValue();
                Setting nameSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(np, "Name");
                String alias = nameSetting != null ? nameSetting.getValString() : "Marlowww";
                if (current == null) {
                    cir.setReturnValue(class_2561.method_43470(alias));
                } else if (current.getString().contains(myName)) {
                    cir.setReturnValue(replaceName(current, myName, alias));
                }
            }
        }
    }

    private class_2561 replaceName(class_2561 original, String target, String replacement) {
        class_5250 newComponent;
        if (original == null) {
            return null;
        }
        if (original.method_10851() instanceof class_8828) {
            class_8828 plainText = (class_8828) original.method_10851();
            String text = plainText.comp_737();
            if (text.contains(target)) {
                newComponent = class_2561.method_43470(text.replace(target, replacement));
            } else {
                newComponent = original.method_27662();
            }
        } else {
            newComponent = original.method_27662();
        }
        newComponent.method_10862(original.method_10866());
        for (class_2561 sibling : original.method_10855()) {
            newComponent.method_10852(replaceName(sibling, target, replacement));
        }
        return newComponent;
    }
}
