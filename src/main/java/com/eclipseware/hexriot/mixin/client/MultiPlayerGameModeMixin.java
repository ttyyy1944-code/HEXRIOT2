package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.module.impl.AttributeSwap;
import com.eclipseware.hexriot.client.module.impl.AutoShieldBreaker;
import com.eclipseware.hexriot.client.module.impl.Backtrack;
import com.eclipseware.hexriot.client.module.impl.BreachSwap;
import com.eclipseware.hexriot.client.module.impl.HitSelect;
import com.eclipseware.hexriot.client.module.impl.HitSwap;
import com.eclipseware.hexriot.client.module.impl.KnockbackDisplacement;
import com.eclipseware.hexriot.client.module.impl.Triggerbot;
import com.eclipseware.hexriot.client.utils.SilentAimUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/MultiPlayerGameModeMixin.class */
@Mixin({class_636.class})
@Environment(EnvType.CLIENT)
public class MultiPlayerGameModeMixin {

    @Unique
    private boolean kbShouldRevert = false;

    @Inject(method = {"method_2918"}, at = {@At("HEAD")}, cancellable = true)
    private void onAttack(class_1657 player, class_1297 target, CallbackInfo ci) {
        Module silentAim;
        Module kbMod;
        if (HitSwap.INSTANCE != null) {
            HitSwap.INSTANCE.onPreAttack(target);
        }
        Module triggerBotMod = HexRiotClient.INSTANCE.moduleManager.getModule("Triggerbot");
        if (triggerBotMod != null && triggerBotMod.isToggled() && (triggerBotMod instanceof Triggerbot)) {
            Triggerbot tb = (Triggerbot) triggerBotMod;
            if (tb.shouldBlock(target)) {
                ci.cancel();
                return;
            }
        }
        Module shieldBreakerMod = HexRiotClient.INSTANCE.moduleManager.getModule("AutoShieldBreaker");
        if (shieldBreakerMod != null && shieldBreakerMod.isToggled() && (shieldBreakerMod instanceof AutoShieldBreaker)) {
            AutoShieldBreaker asb = (AutoShieldBreaker) shieldBreakerMod;
            if (asb.shouldCancelAttack(target)) {
                ci.cancel();
                return;
            }
        }
        Module hitSelectMod = HexRiotClient.INSTANCE.moduleManager.getModule("HitSelect");
        if (hitSelectMod != null && hitSelectMod.isToggled() && (hitSelectMod instanceof HitSelect)) {
            HitSelect hs = (HitSelect) hitSelectMod;
            if (!hs.canAttack(target)) {
                ci.cancel();
                return;
            }
        }
        Module breachSwapMod = HexRiotClient.INSTANCE.moduleManager.getModule("BreachSwap");
        if (breachSwapMod != null && (breachSwapMod instanceof BreachSwap)) {
            BreachSwap bs = (BreachSwap) breachSwapMod;
            if (bs.handleAttack(target, player)) {
                ci.cancel();
                return;
            }
        }
        if (!ci.isCancelled() && (kbMod = HexRiotClient.INSTANCE.moduleManager.getModule("KBDisplacement")) != null && kbMod.isToggled() && (kbMod instanceof KnockbackDisplacement)) {
            KnockbackDisplacement kbd = (KnockbackDisplacement) kbMod;
            float[] flip = kbd.getFlipRotation(target);
            if (flip != null && class_310.method_1551().method_1562() != null) {
                class_310.method_1551().method_1562().method_52787(new class_2828.class_2831(flip[0], flip[1], player.method_24828(), false));
                this.kbShouldRevert = true;
            }
        }
        if (!ci.isCancelled() && (silentAim = HexRiotClient.INSTANCE.moduleManager.getModule("SilentAim")) != null && silentAim.isToggled() && SilentAimUtil.isActive()) {
            if (class_310.method_1551().method_1562() != null) {
                class_310.method_1551().method_1562().method_52787(new class_2828.class_2831(SilentAimUtil.getYaw(), SilentAimUtil.getPitch(), player.method_24828(), false));
            }
            SilentAimUtil.consume();
        }
    }

    @Inject(method = {"method_2918"}, at = {@At("RETURN")})
    private void afterAttack(class_1657 player, class_1297 target, CallbackInfo ci) {
        if (HitSwap.INSTANCE != null) {
            HitSwap.INSTANCE.onPostAttack(target);
        }
        if (AttributeSwap.INSTANCE != null) {
            AttributeSwap.INSTANCE.onAttack(target);
        }
        if (Backtrack.INSTANCE != null) {
            Backtrack.INSTANCE.onAttack(target);
        }
        if (this.kbShouldRevert) {
            class_310 mc = class_310.method_1551();
            if (mc.method_1562() != null) {
                mc.method_1562().method_52787(new class_2828.class_2831(mc.field_1724.method_36454(), mc.field_1724.method_36455(), mc.field_1724.method_24828(), false));
            }
            this.kbShouldRevert = false;
        }
    }
}
