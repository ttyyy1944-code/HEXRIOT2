package com.eclipseware.hexriot.client.clickgui;

import com.eclipseware.hexriot.client.ui.HudOverlay;
import com.eclipseware.hexriot.client.utils.FontUtils;
import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public class HudEditorScreen extends class_437 {
    private String dragging;
    private int dragOffsetX, dragOffsetY;
    private final long openedAt = System.currentTimeMillis();

    public HudEditorScreen() { super(class_2561.method_43470("HEXRIOT2 HUD Editor")); }

    @Override public boolean method_25421() { return false; }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        int w = this.field_22789, h = this.field_22790;
        ctx.method_25294(0, 0, w, h, new Color(5, 10, 20, 105).getRGB());
        ctx.method_25294(10, 10, w - 10, 48, new Color(8, 24, 44, 225).getRGB());
        FontUtils.drawString(ctx, "HEXRIOT2  /  HUD EDITOR", 20, 22, Color.WHITE.getRGB(), true);
        FontUtils.drawRightAlignedString(ctx, "Drag items  |  ESC = save & close", w - 22, 22, new Color(170, 205, 240).getRGB());
        drawDraggable(ctx, "KEYSTROKES", HudOverlay.keysX, HudOverlay.keysY, 82, 78, mouseX, mouseY);
        drawDraggable(ctx, "CPS", HudOverlay.cpsX, HudOverlay.cpsY, 112, 24, mouseX, mouseY);
        drawDraggable(ctx, "NOX MASCOT", HudOverlay.mascotX, HudOverlay.mascotY, 54, 64, mouseX, mouseY);
        int panelX = Math.max(12, w - 194), panelY = 62;
        ctx.method_25294(panelX, panelY, panelX + 182, panelY + 174, new Color(8, 24, 44, 230).getRGB());
        FontUtils.drawString(ctx, "CROSSHAIR", panelX + 12, panelY + 12, new Color(100, 180, 255).getRGB(), true);
        drawButton(ctx, panelX + 12, panelY + 34, "+ SIZE", mouseX, mouseY);
        drawButton(ctx, panelX + 96, panelY + 34, "- SIZE", mouseX, mouseY);
        drawButton(ctx, panelX + 12, panelY + 62, "+ GAP", mouseX, mouseY);
        drawButton(ctx, panelX + 96, panelY + 62, "- GAP", mouseX, mouseY);
        drawButton(ctx, panelX + 12, panelY + 90, "+ THICK", mouseX, mouseY);
        drawButton(ctx, panelX + 96, panelY + 90, "- THICK", mouseX, mouseY);
        drawButton(ctx, panelX + 12, panelY + 118, "COLOR", mouseX, mouseY);
        drawButton(ctx, panelX + 96, panelY + 118, "DYNAMIC", mouseX, mouseY);
        FontUtils.drawString(ctx, "Size " + HudOverlay.crosshairSize + "  Gap " + HudOverlay.crosshairGap + "  Thick " + HudOverlay.crosshairThickness, panelX + 12, panelY + 152, Color.WHITE.getRGB(), false);
        int cx = w / 2, cy = h / 2;
        ctx.method_25294(cx - 8, cy - 1, cx + 8, cy + 1, 0xAAFFFFFF);
        ctx.method_25294(cx - 1, cy - 8, cx + 1, cy + 8, 0xAAFFFFFF);
        ctx.method_25294(10, h - 34, 150, h - 10, new Color(25, 100, 180, 220).getRGB());
        FontUtils.drawCenteredString(ctx, "SAVE & CLOSE  (ESC)", 80, h - 26, Color.WHITE.getRGB());
    }

    private void drawDraggable(class_332 ctx, String label, int x, int y, int width, int height, int mx, int my) {
        boolean hover = mx >= x && mx <= x + width && my >= y && my <= y + height;
        ctx.method_25294(x - 2, y - 2, x + width + 2, y + height + 2, hover ? 0xAA55AAFF : 0xAA3976B8);
        ctx.method_25294(x, y, x + width, y + height, new Color(8, 20, 36, 220).getRGB());
        FontUtils.drawCenteredString(ctx, label, x + width / 2, y + height / 2 - 4, Color.WHITE.getRGB());
    }

    private void drawButton(class_332 ctx, int x, int y, String text, int mx, int my) {
        boolean hover = mx >= x && mx <= x + 74 && my >= y && my <= y + 22;
        ctx.method_25294(x, y, x + 74, y + 22, hover ? 0xFF347FCB : 0xFF183A60);
        FontUtils.drawCenteredString(ctx, text, x + 37, y + 7, Color.WHITE.getRGB());
    }

    @Override
    public boolean method_25402(class_11909 event, boolean doubleClick) {
        if (event.method_74245() != 0) return super.method_25402(event, doubleClick);
        int mx = (int) event.comp_4798(), my = (int) event.comp_4799();
        int w = this.field_22789, panelX = Math.max(12, w - 194), panelY = 62;
        if (hit(mx, my, panelX + 12, panelY + 34, 74, 22)) HudOverlay.adjustCrosshair(HudOverlay.crosshairSize + 1, HudOverlay.crosshairGap, HudOverlay.crosshairThickness);
        else if (hit(mx, my, panelX + 96, panelY + 34, 74, 22)) HudOverlay.adjustCrosshair(HudOverlay.crosshairSize - 1, HudOverlay.crosshairGap, HudOverlay.crosshairThickness);
        else if (hit(mx, my, panelX + 12, panelY + 62, 74, 22)) HudOverlay.adjustCrosshair(HudOverlay.crosshairSize, HudOverlay.crosshairGap + 1, HudOverlay.crosshairThickness);
        else if (hit(mx, my, panelX + 96, panelY + 62, 74, 22)) HudOverlay.adjustCrosshair(HudOverlay.crosshairSize, HudOverlay.crosshairGap - 1, HudOverlay.crosshairThickness);
        else if (hit(mx, my, panelX + 12, panelY + 90, 74, 22)) HudOverlay.adjustCrosshair(HudOverlay.crosshairSize, HudOverlay.crosshairGap, HudOverlay.crosshairThickness + 1);
        else if (hit(mx, my, panelX + 96, panelY + 90, 74, 22)) HudOverlay.adjustCrosshair(HudOverlay.crosshairSize, HudOverlay.crosshairGap, HudOverlay.crosshairThickness - 1);
        else if (hit(mx, my, panelX + 12, panelY + 118, 74, 22)) HudOverlay.cycleCrosshairColor();
        else if (hit(mx, my, panelX + 96, panelY + 118, 74, 22)) HudOverlay.toggleDynamicColor();
        else if (hit(mx, my, HudOverlay.keysX, HudOverlay.keysY, 82, 78)) startDrag("keys", mx, my, HudOverlay.keysX, HudOverlay.keysY);
        else if (hit(mx, my, HudOverlay.cpsX, HudOverlay.cpsY, 112, 24)) startDrag("cps", mx, my, HudOverlay.cpsX, HudOverlay.cpsY);
        else if (hit(mx, my, HudOverlay.mascotX, HudOverlay.mascotY, 54, 64)) startDrag("mascot", mx, my, HudOverlay.mascotX, HudOverlay.mascotY);
        else return super.method_25402(event, doubleClick);
        HudOverlay.save();
        return true;
    }

    private void startDrag(String id, int mx, int my, int x, int y) {
        dragging = id; dragOffsetX = mx - x; dragOffsetY = my - y;
    }

    @Override
    public boolean method_25406(class_11909 event) {
        dragging = null;
        HudOverlay.save();
        return super.method_25406(event);
    }

    @Override
    public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
        if (dragging != null) {
            int mouseX = (int) event.comp_4798();
            int mouseY = (int) event.comp_4799();
            HudOverlay.move(dragging, Math.max(0, mouseX - dragOffsetX), Math.max(0, mouseY - dragOffsetY));
            return true;
        }
        return super.method_25403(event, deltaX, deltaY);
    }

    @Override
    public boolean method_25404(class_11908 key) {
        if (key.method_74228() == 256) {
            HudOverlay.save();
            class_310.method_1551().method_1507(null);
            return true;
        }
        return super.method_25404(key);
    }

    private boolean hit(int mx, int my, int x, int y, int width, int height) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }
}
