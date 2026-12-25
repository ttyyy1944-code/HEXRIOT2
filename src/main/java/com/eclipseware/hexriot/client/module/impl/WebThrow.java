package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_1802;

/**
 * Places a cobweb at the block face under the crosshair when right-clicking
 * with a sword, then restores the originally selected hotbar slot.
 */
@Environment(EnvType.CLIENT)
public final class WebThrow extends Module {
    private boolean wasUsePressed;

    public WebThrow() {
        super("WebThrow", Category.Combat, "Right-click with a sword to place a cobweb at your crosshair.");
    }

    @Override
    public void onEnable() {
        wasUsePressed = false;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null
                || mc.field_1761 == null || mc.field_1690 == null) {
            wasUsePressed = false;
            return;
        }

        boolean usePressed = mc.field_1690.field_1904.method_1436();
        boolean clicked = usePressed && !wasUsePressed;
        wasUsePressed = usePressed;
        if (!clicked || mc.field_1755 != null || !isSwordInMainHand()) return;

        class_239 crosshair = mc.field_1765;
        if (!(crosshair instanceof class_3965)) return;
        class_3965 blockHit = (class_3965) crosshair;

        class_2338 placePos = blockHit.method_17777().method_10093(blockHit.method_17780());
        if (!mc.field_1687.method_8320(placePos).method_26215()) return;

        int webSlot = ModuleUtils.findItemInHotbar(class_1802.field_8786);
        if (webSlot < 0) return;

        int swordSlot = ModuleUtils.getSelectedSlot();
        if (swordSlot == webSlot) return;

        try {
            ModuleUtils.switchToSlot(webSlot);
            mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, blockHit);
            mc.field_1724.method_6104(class_1268.field_5808);
        } finally {
            ModuleUtils.switchToSlot(swordSlot);
        }
    }

    private boolean isSwordInMainHand() {
        class_1799 held = mc.field_1724.method_5998(class_1268.field_5808);
        if (held.method_7960()) return false;
        String itemPath = class_7923.field_41178.method_10221(held.method_7909()).method_12832();
        return itemPath.endsWith("_sword");
    }

    @Override
    public void onDisable() {
        wasUsePressed = false;
    }
}
