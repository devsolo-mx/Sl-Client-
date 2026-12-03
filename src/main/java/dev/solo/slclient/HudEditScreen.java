package dev.solo.slclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditScreen extends Screen {
    static final int RED = 0xFFE02040;
    Hud.W sel;

    public HudEditScreen() { super(Component.literal("Edit HUD")); }

    int cw(Hud.W w) { return Hud.chipW(font, w); }
    int cx(Hud.W w) { return Math.max(0, Math.min((int) (w.fx * width), width - cw(w))); }
    int cy(Hud.W w) { return Math.max(0, Math.min((int) (w.fy * height), height - 14)); }
    int barW() { return Math.min(width - 12, 340); }
    int barX() { return (width - barW()) / 2; }
    int barY() { return height - 30; }
    int doneW() { return font.width("Done") + 14; }
    int resetW() { return font.width("Reset") + 14; }
    int doneX() { return barX() + barW() - doneW() - 6; }
    int resetX() { return doneX() - resetW() - 4; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        // NO background fill: fully transparent
        g.fill(width / 2, 0, width / 2 + 1, height, 0x33FF3040);
        g.fill(0, height / 2, width, height / 2 + 1, 0x33FF3040);
        for (Hud.W w : Hud.WS) {
            int x = cx(w), y = cy(w), ww = cw(w);
            g.fill(x - 1, y - 1, x + ww + 1, y + 15, w == sel ? 0xFFFF7090 : RED);
            g.fill(x, y, x + ww, y + 14, 0xEE141018);
            g.text(font, "+ " + w.name, x + 6, y + 3, 0xFFFFFFFF, false);
        }
        int bx = barX(), by = barY(), bw = barW();
        g.fill(bx - 1, by - 1, bx + bw + 1, by + 23, RED);
        g.fill(bx, by, bx + bw, by + 22, 0xEE101018);
        g.text(font, sel == null ? "Tap a widget, then tap to place" : "Now tap where to place", bx + 8, by + 7, 0xFFAAAAAA, false);
        g.fill(resetX(), by + 4, resetX() + resetW(), by + 18, 0xFF2A2F3F);
        g.text(font, "Reset", resetX() + 7, by + 7, 0xFFFFFFFF, false);
        g.fill(doneX() - 1, by + 3, doneX() + doneW() + 1, by + 19, RED);
        g.fill(doneX(), by + 4, doneX() + doneW(), by + 18, 0xFF3A0F18);
        g.text(font, "Done", doneX() + 7, by + 7, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        int by = barY();
        if (my >= by - 2) {
            if (my >= by + 4 && my <= by + 18) {
                if (mx >= doneX() && mx <= doneX() + doneW()) { Hud.save(); Minecraft.getInstance().setScreenAndShow(new SLScreen()); return true; }
                if (mx >= resetX() && mx <= resetX() + resetW()) { Hud.reset(); sel = null; return true; }
            }
            return true;
        }
        for (int i = Hud.WS.length - 1; i >= 0; i--) {
            Hud.W w = Hud.WS[i];
            if (mx >= cx(w) && mx <= cx(w) + cw(w) && my >= cy(w) && my <= cy(w) + 14) { sel = (sel == w) ? null : w; return true; }
        }
        if (sel != null) {
            sel.fx = Math.max(0f, (float) (mx - cw(sel) / 2.0) / width);
            sel.fy = Math.max(0f, (float) (my - 7) / height);
            Hud.save();
            sel = null;
            return true;
        }
        return super.mouseClicked(e, dbl);
    }
}
