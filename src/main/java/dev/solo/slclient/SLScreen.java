package dev.solo.slclient;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SLScreen extends Screen {
    static final String[] NAMES = {"FPS Boost", "HUD", "Gameplay", "Advanced"};
    static final String[][] CATS = {{"Presets", "Utility"}, {"HUD"}, {"Gameplay"}, {"Performance", "Graphics"}};
    int tab = 0, scroll = 0;

    public SLScreen() { super(Component.literal("SL Clint")); }

    int bw() { return Math.min(width - 16, 340); }
    int bh() { return height - 24; }
    int bx() { return (width - bw()) / 2; }
    int by() { return 12; }
    int sw() { return 66; }
    int x0() { return bx() + sw() + 6; }
    int x1() { return bx() + bw() - 20; }
    int ct() { return by() + 8; }
    int cb() { return by() + bh() - 8; }

    List<Feature> rows() {
        List<Feature> l = new ArrayList<>();
        for (String c : CATS[tab]) for (Feature f : Features.ALL) if (f.cat.equals(c)) l.add(f);
        return l;
    }
    int maxScroll() { return Math.max(0, rows().size() * 22 - (cb() - ct())); }

    static void liquid(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int i = 6; i >= 1; i--) g.fill(x - i, y - i, x + w + i, y + h + i, 0x10300000);
        for (int j = 0; j < h; j += 2) {
            float t = (float) j / h;
            int r = (int) (0x90 * (1 - t) + 0x18 * t);
            int a = (int) (0x70 * (1 - t * 0.4f));
            g.fill(x, y + j, x + w, Math.min(y + j + 2, y + h), (a << 24) | (r << 16));
        }
        g.fill(x, y, x + w, y + 1, 0x66FF5050);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x40000000);
        liquid(g, bx(), by(), bw(), bh());

        Logo.draw(g, bx() + 6, by() + 6, 16);
        g.text(font, "SL Clint", bx() + 26, by() + 7, 0xFFFFFFFF, false);
        g.text(font, "by SOLO", bx() + 26, by() + 17, 0xFFFFAAAA, false);

        for (int i = 0; i < NAMES.length; i++) {
            int ty = by() + 34 + i * 20;
            Hud.panel(g, bx() + 4, ty, sw() - 6, 16);
            if (i == tab) g.fill(bx() + 4, ty, bx() + sw() - 2, ty + 16, 0x88FF2020);
            g.text(font, NAMES[i], bx() + 9, ty + 4, 0xFFFFFFFF, false);
        }

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(x0() - 4, ct(), x1() + 4, cb());
        int rw = x1() - x0(), y = ct() - scroll;
        for (Feature f : rows()) {
            if (y + 18 > ct() - 6 && y < cb() + 6) {
                Hud.panel(g, x0(), y, rw, 18);
                g.text(font, f.name, x0() + 6, y + 5, 0xFFFFFFFF, false);
                int sx = x0() + rw - 30;
                g.fill(sx, y + 4, sx + 24, y + 14, f.on ? 0xFF22CC55 : 0xFF000000);
                int k = f.on ? sx + 14 : sx;
                g.fill(k, y + 4, k + 10, y + 14, 0xFFFFFFFF);
            }
            y += 22;
        }
        g.disableScissor();
        Hud.panel(g, bx() + bw() - 18, ct(), 14, 14);
        g.text(font, "^", bx() + bw() - 14, ct() + 3, 0xFFFFFFFF, false);
        Hud.panel(g, bx() + bw() - 18, cb() - 14, 14, 14);
        g.text(font, "v", bx() + bw() - 14, cb() - 11, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        for (int i = 0; i < NAMES.length; i++) {
            int ty = by() + 34 + i * 20;
            if (mx >= bx() + 4 && mx <= bx() + sw() && my >= ty && my <= ty + 16) { tab = i; scroll = 0; return true; }
        }
        if (mx >= bx() + bw() - 18 && mx <= bx() + bw() - 4) {
            if (my >= ct() && my <= ct() + 14) { scroll -= 44; return true; }
            if (my >= cb() - 14 && my <= cb()) { scroll += 44; return true; }
        }
        if (my >= ct() && my <= cb()) {
            int rw = x1() - x0(), y = ct() - scroll;
            for (Feature f : rows()) {
                if (mx >= x0() && mx <= x0() + rw && my >= y && my <= y + 18) { f.toggle(); return true; }
                y += 22;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= (int) (sy * 20);
        return true;
    }
}
