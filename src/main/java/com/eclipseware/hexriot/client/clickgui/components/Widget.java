package com.eclipseware.hexriot.client.clickgui.components;

import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/Widget.class */
@Environment(EnvType.CLIENT)
public class Widget {
    protected class_332 context;
    private final String name;
    public boolean drag;
    private int x;
    private int y;
    private int x2;
    private int y2;
    private boolean open;
    protected final class_310 mc = class_310.method_1551();
    private final List<Item> items = new ArrayList();
    private int width = 110;
    private int height = 18;

    public Widget(String name, int x, int y, boolean open) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.open = open;
    }

    private void drag(int mouseX, int mouseY) {
        if (!this.drag) {
            return;
        }
        this.x = this.x2 + mouseX;
        this.y = this.y2 + mouseY;
    }

    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        this.context = context;
        drag(mouseX, mouseY);
        int color = RenderUtils.getThemeAccentColor().getRGB();
        Color secondary = RenderUtils.getThemeSecondaryColor();
        int darkBg = new Color(secondary.getRed(), secondary.getGreen(), secondary.getBlue(), 238).getRGB();
        context.method_25294(this.x, this.y, this.x + this.width, this.y + this.height, darkBg);
        context.method_51433(this.mc.field_1772, this.name, this.x + 4, this.y + 5, color, false);
        context.method_25294(this.x, (this.y + this.height) - 1, this.x + this.width, this.y + this.height, color);
        if (this.open) {
            float totalItemHeight = getTotalItemHeight();
            int itemsBg = new Color(secondary.getRed(), secondary.getGreen(), secondary.getBlue(), 153).getRGB();
            context.method_25294(this.x, this.y + this.height, this.x + this.width, (int) (this.y + this.height + totalItemHeight), itemsBg);
            float currentY = this.y + this.height;
            for (Item item : getItems()) {
                if (!item.isHidden()) {
                    item.setLocation(this.x, currentY);
                    item.setWidth(this.width);
                    item.drawScreen(context, mouseX, mouseY, partialTicks);
                    currentY += item.getHeight() + 1.0f;
                }
            }
            context.method_25294(this.x, (int) currentY, this.x + this.width, ((int) currentY) + 2, color);
        }
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && isHovering(mouseX, mouseY)) {
            this.x2 = this.x - mouseX;
            this.y2 = this.y - mouseY;
            Clickgui.getInstance().getComponents().forEach(component -> {
                if (component.drag) {
                    component.drag = false;
                }
            });
            this.drag = true;
            return;
        }
        if (mouseButton == 1 && isHovering(mouseX, mouseY)) {
            this.open = !this.open;
            Clickgui.playSound();
        } else {
            if (!this.open) {
                return;
            }
            getItems().forEach(item -> {
                item.mouseClicked(mouseX, mouseY, mouseButton);
            });
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.drag = false;
        }
        if (!this.open) {
            return;
        }
        getItems().forEach(item -> {
            item.mouseReleased(mouseX, mouseY, releaseButton);
        });
    }

    public void onKeyTyped(String typedChar, int keyCode) {
        if (this.open) {
            getItems().forEach(item -> {
                item.onKeyTyped(typedChar, keyCode);
            });
        }
    }

    public void onKeyPressed(int key) {
        if (this.open) {
            getItems().forEach(item -> {
                item.onKeyPressed(key);
            });
        }
    }

    public void addButton(Button button) {
        this.items.add(button);
    }

    public int getX() {
        return this.x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return this.height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isOpen() {
        return this.open;
    }

    public final List<Item> getItems() {
        return this.items;
    }

    public boolean isHovering(int mouseX, int mouseY) {
        return mouseX >= getX() && mouseX <= getX() + getWidth() && mouseY >= getY() && mouseY <= getY() + getHeight();
    }

    private float getTotalItemHeight() {
        float height = 0.0f;
        for (Item item : getItems()) {
            height += item.getHeight() + 1.0f;
        }
        return height;
    }
}
