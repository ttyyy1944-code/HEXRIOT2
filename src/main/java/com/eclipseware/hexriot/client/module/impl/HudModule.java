package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.clickgui.HudEditorScreen;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.ui.HudOverlay;
import net.minecraft.class_310;

public class HudModule extends Module {
    public HudModule() {
        super("HUD", Category.Render, "Keystrokes, CPS, mascot and customizable crosshair.");
    }

    @Override
    public void onEnable() {
        HudOverlay.load();
        if (mc != null) mc.method_1507(new HudEditorScreen());
    }
}
