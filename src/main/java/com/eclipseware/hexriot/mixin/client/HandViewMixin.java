package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.HandView;
import com.eclipseware.hexriot.client.module.impl.RenderOptimizer;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/HandViewMixin.class */
@Mixin({class_759.class})
@Environment(EnvType.CLIENT)
public class HandViewMixin {
    @Inject(method = {"method_3228"}, at = {@At("HEAD")})
    private void onRenderArmWithItem(class_742 player, float partialTicks, float pitch, class_1268 hand, float swingProgress, class_1799 stack, float equipProgress, class_4587 poseStack, class_11659 buffer, int combinedLight, CallbackInfo ci) {
        Setting lowTotem;
        if (HandView.INSTANCE != null && HandView.INSTANCE.isToggled()) {
            String handPrefix = hand == class_1268.field_5808 ? "Main " : "Off ";
            Setting scaleX = HexRiotClient.INSTANCE.settingsManager.getSettingByName(HandView.INSTANCE, handPrefix + "Scale X");
            Setting scaleY = HexRiotClient.INSTANCE.settingsManager.getSettingByName(HandView.INSTANCE, handPrefix + "Scale Y");
            Setting scaleZ = HexRiotClient.INSTANCE.settingsManager.getSettingByName(HandView.INSTANCE, handPrefix + "Scale Z");
            Setting posX = HexRiotClient.INSTANCE.settingsManager.getSettingByName(HandView.INSTANCE, handPrefix + "Pos X");
            Setting posY = HexRiotClient.INSTANCE.settingsManager.getSettingByName(HandView.INSTANCE, handPrefix + "Pos Y");
            Setting posZ = HexRiotClient.INSTANCE.settingsManager.getSettingByName(HandView.INSTANCE, handPrefix + "Pos Z");
            float sX = scaleX != null ? (float) scaleX.getValDouble() : 1.0f;
            float sY = scaleY != null ? (float) scaleY.getValDouble() : 1.0f;
            float sZ = scaleZ != null ? (float) scaleZ.getValDouble() : 1.0f;
            poseStack.method_22905(sX, sY, sZ);
            float pX = posX != null ? (float) posX.getValDouble() : 0.0f;
            float pY = posY != null ? (float) posY.getValDouble() : 0.0f;
            float pZ = posZ != null ? (float) posZ.getValDouble() : 0.0f;
            poseStack.method_46416(pX, pY, pZ);
        }
        if (RenderOptimizer.INSTANCE != null && RenderOptimizer.INSTANCE.isToggled()) {
            if (stack.method_31574(class_1802.field_8255)) {
                Setting lowShield = HexRiotClient.INSTANCE.settingsManager.getSettingByName(RenderOptimizer.INSTANCE, "Low Shield");
                if (lowShield != null && lowShield.getValBoolean()) {
                    poseStack.method_22904(0.0d, -0.2d, 0.0d);
                    return;
                }
                return;
            }
            if (stack.method_31574(class_1802.field_8288) && (lowTotem = HexRiotClient.INSTANCE.settingsManager.getSettingByName(RenderOptimizer.INSTANCE, "Low Totem")) != null && lowTotem.getValBoolean()) {
                poseStack.method_22904(0.0d, -0.35d, 0.0d);
            }
        }
    }
}
