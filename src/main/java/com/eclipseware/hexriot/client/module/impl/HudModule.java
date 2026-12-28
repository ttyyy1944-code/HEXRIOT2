package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.ui.HudOverlay;

public class HudModule extends Module {
    public HudModule() {
        super("HUD", Category.Render, "Keystrokes, CPS, mascot and customizable crosshair.");
    }

    @Override
    public void onEnable() {
        // Enabling HUD must never open a screen during config loading.
        // The overlay is rendered by the client HUD callback.
        HudOverlay.load();
    }
}
