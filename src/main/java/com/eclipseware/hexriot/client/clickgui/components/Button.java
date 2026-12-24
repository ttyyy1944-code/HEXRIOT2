package com.eclipseware.hexriot.client.clickgui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/Button.class */
@Environment(EnvType.CLIENT)
public class Button extends Item {
    private boolean state;

    public Button(String name) {
        super(name);
        this.height = 14;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && isHovering(mouseX, mouseY)) {
            onMouseClick();
        }
    }

    public void onMouseClick() {
        this.state = !this.state;
        toggle();
    }

    public void toggle() {
    }

    public boolean getState() {
        return this.state;
    }
}
