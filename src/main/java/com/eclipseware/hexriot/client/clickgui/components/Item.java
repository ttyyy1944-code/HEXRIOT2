package com.eclipseware.hexriot.client.clickgui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/Item.class */
@Environment(EnvType.CLIENT)
public class Item {
    protected final class_310 mc = class_310.method_1551();
    public static class_332 context;
    private final String name;
    protected float x;
    protected float y;
    protected int width;
    protected int height;
    private boolean hidden;

    public Item(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setLocation(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void drawScreen(class_332 context2, int mouseX, int mouseY, float partialTicks) {
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
    }

    public void update() {
    }

    public void onKeyTyped(String typedChar, int keyCode) {
    }

    public void onKeyPressed(int key) {
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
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

    public boolean isHidden() {
        return this.hidden;
    }

    public boolean setHidden(boolean hidden) {
        this.hidden = hidden;
        return this.hidden;
    }

    protected void drawString(String text, double x, double y, int color) {
        context.method_51433(this.mc.field_1772, text, (int) x, (int) y, color, false);
    }

    public boolean isHovering(int mouseX, int mouseY) {
        return ((float) mouseX) >= getX() && ((float) mouseX) <= getX() + ((float) getWidth()) && ((float) mouseY) >= getY() && ((float) mouseY) <= getY() + ((float) getHeight());
    }
}
