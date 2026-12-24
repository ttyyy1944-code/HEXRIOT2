package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.module.impl.Xray;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2464;
import net.minecraft.class_2680;
import net.minecraft.class_4970;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/BlockBehaviourMixin.class */
@Mixin({class_4970.class})
@Environment(EnvType.CLIENT)
public class BlockBehaviourMixin {
    @Inject(method = {"method_9604"}, at = {@At("HEAD")}, cancellable = true)
    private void onGetRenderShape(class_2680 state, CallbackInfoReturnable<class_2464> cir) {
        if (Xray.INSTANCE != null && Xray.INSTANCE.isToggled() && !isImportant(state)) {
            cir.setReturnValue(class_2464.field_11455);
        }
    }

    @Inject(method = {"method_9575"}, at = {@At("HEAD")}, cancellable = true)
    private void onGetShadeBrightness(class_2680 state, class_1922 level, class_2338 pos, CallbackInfoReturnable<Float> cir) {
        if (Xray.INSTANCE != null && Xray.INSTANCE.isToggled()) {
            cir.setReturnValue(Float.valueOf(1.0f));
        }
    }

    @Inject(method = {"method_9579"}, at = {@At("HEAD")}, cancellable = true)
    private void onPropagatesSkylightDown(class_2680 state, CallbackInfoReturnable<Boolean> cir) {
        if (Xray.INSTANCE != null && Xray.INSTANCE.isToggled()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = {"method_9522"}, at = {@At("RETURN")}, cancellable = true)
    private void onSkipRendering(class_2680 state, class_2680 adjacentBlockState, class_2350 direction, CallbackInfoReturnable<Boolean> cir) {
        if (Xray.INSTANCE != null && Xray.INSTANCE.isToggled() && isImportant(state)) {
            cir.setReturnValue(false);
        }
    }

    private boolean isImportant(class_2680 state) {
        String name = class_7923.field_41175.method_10221(state.method_26204()).method_12832();
        if (Xray.INSTANCE != null) {
            return Xray.INSTANCE.isImportantBlock(name);
        }
        return false;
    }
}
