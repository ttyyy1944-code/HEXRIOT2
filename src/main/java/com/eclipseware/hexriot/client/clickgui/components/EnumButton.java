package com.eclipseware.hexriot.client.clickgui.components;

import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.setting.Setting;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_124;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/EnumButton.class */
@Environment(EnvType.CLIENT)
public class EnumButton extends Button {
    public Setting setting;

    public EnumButton(Setting setting) {
        super(setting.getName());
        this.setting = setting;
        this.width = 15;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        int i;
        if (!isHovering(mouseX, mouseY)) {
            i = 570425344;
        } else {
            i = 1143087650;
        }
        int fill = i;
        context.method_25294((int) this.x, (int) this.y, (int) (this.x + this.width), (int) (this.y + this.height), fill);
        drawString(this.setting.getName() + " " + String.valueOf(class_124.field_1080) + this.setting.getValString(), this.x + 2.3f, (this.y - 1.7f) + 6.0f, -1);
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
        ArrayList<String> options = this.setting.getOptions();
        int index = options.indexOf(this.setting.getValString());
        if (index + 1 >= options.size()) {
            this.setting.setValString(options.get(0));
        } else {
            this.setting.setValString(options.get(index + 1));
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public boolean getState() {
        return true;
    }
}
