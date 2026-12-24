package com.eclipseware.hexriot.client.clickgui.components;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/ModuleButton.class */
@Environment(EnvType.CLIENT)
public class ModuleButton extends Button {
    private final Module module;
    private List<Item> items;
    private boolean subOpen;

    public ModuleButton(Module module) {
        super(module.getName());
        this.items = new ArrayList();
        this.module = module;
        initSettings();
    }

    public void initSettings() {
        ArrayList<Item> newItems = new ArrayList<>();
        List<Setting> settings = HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(this.module);
        if (settings != null && !settings.isEmpty()) {
            for (Setting setting : settings) {
                if (setting.isCheck()) {
                    newItems.add(new BooleanButton(setting));
                } else if (setting.isSlider()) {
                    newItems.add(new Slider(setting));
                } else if (setting.isCombo()) {
                    newItems.add(new EnumButton(setting));
                }
            }
        }
        newItems.add(new BindButton(this.module));
        this.items = newItems;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        int i;
        Color theme = RenderUtils.getThemeAccentColor();
        int accent = new Color(theme.getRed(), theme.getGreen(), theme.getBlue(), 200).getRGB();
        if (getState()) {
            i = accent;
        } else if (!isHovering(mouseX, mouseY)) {
            i = -1441722095;
        } else {
            i = -870178270;
        }
        int fill = i;
        context.method_25294((int) this.x, (int) this.y, (int) (this.x + this.width), (int) (this.y + this.height), fill);
        drawString(getName(), this.x + 4.0f, this.y + 4.0f, getState() ? -1 : -5592406);
        if (!this.items.isEmpty()) {
            drawString(this.subOpen ? "-" : "+", (this.x + this.width) - 12.0f, this.y + 4.0f, -5592406);
            if (this.subOpen) {
                float height = 14.0f;
                context.method_25294(((int) this.x) + 3, (int) (this.y + 14.0f), ((int) this.x) + 4, (int) (this.y + getHeight()), accent);
                for (Item item : this.items) {
                    if (!item.isHidden()) {
                        item.setLocation(this.x + 8.0f, this.y + height);
                        item.setWidth(this.width - 8);
                        item.drawScreen(context, mouseX, mouseY, partialTicks);
                        height += item.getHeight();
                    }
                    item.update();
                }
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (!this.items.isEmpty()) {
            if (mouseButton == 1 && isHovering(mouseX, mouseY)) {
                this.subOpen = !this.subOpen;
                Clickgui.playSound();
            }
            if (this.subOpen) {
                for (Item item : this.items) {
                    if (!item.isHidden()) {
                        item.mouseClicked(mouseX, mouseY, mouseButton);
                    }
                }
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        super.mouseReleased(mouseX, mouseY, releaseButton);
        if (!this.items.isEmpty() && this.subOpen) {
            for (Item item : this.items) {
                if (!item.isHidden()) {
                    item.mouseReleased(mouseX, mouseY, releaseButton);
                }
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void onKeyTyped(String typedChar, int keyCode) {
        super.onKeyTyped(typedChar, keyCode);
        if (!this.items.isEmpty() && this.subOpen) {
            for (Item item : this.items) {
                if (!item.isHidden()) {
                    item.onKeyTyped(typedChar, keyCode);
                }
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void onKeyPressed(int key) {
        super.onKeyPressed(key);
        if (!this.items.isEmpty() && this.subOpen) {
            for (Item item : this.items) {
                if (!item.isHidden()) {
                    item.onKeyPressed(key);
                }
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public int getHeight() {
        if (this.subOpen) {
            int height = 14;
            for (Item item : this.items) {
                if (!item.isHidden()) {
                    height += item.getHeight();
                }
            }
            return height;
        }
        return 14;
    }

    public Module getModule() {
        return this.module;
    }

    public List<Item> getItems() {
        return this.items;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public boolean isHovering(int mouseX, int mouseY) {
        return ((float) mouseX) >= this.x && ((float) mouseX) <= this.x + ((float) this.width) && ((float) mouseY) >= this.y && ((float) mouseY) <= this.y + 14.0f;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public void toggle() {
        this.module.toggle();
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public boolean getState() {
        return this.module.isToggled();
    }
}
