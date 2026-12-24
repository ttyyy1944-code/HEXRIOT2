package com.eclipseware.hexriot.client.clickgui.components;

import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/BooleanButton.class */
@Environment(EnvType.CLIENT)
public class BooleanButton extends Button {
    private final Setting setting;

    public BooleanButton(Setting setting) {
        super(setting.getName());
        this.setting = setting;
        this.width = 15;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        int i;
        Color theme = RenderUtils.getThemeAccentColor();
        int accent = new Color(theme.getRed(), theme.getGreen(), theme.getBlue(), 120).getRGB();
        boolean active = getState();
        if (active) {
            i = accent;
        } else if (!isHovering(mouseX, mouseY)) {
            i = 570425344;
        } else {
            i = 1143087650;
        }
        int fill = i;
        context.method_25294((int) this.x, (int) this.y, (int) (this.x + this.width), (int) (this.y + this.height), fill);
        drawString(getName(), this.x + 2.3f, (this.y - 1.7f) + 6.0f, active ? -1 : -5592406);
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (isHovering(mouseX, mouseY)) {
            Clickgui.playSound();
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public void toggle() {
        this.setting.setValBoolean(!this.setting.getValBoolean());
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public boolean getState() {
        return this.setting.getValBoolean();
    }
}
