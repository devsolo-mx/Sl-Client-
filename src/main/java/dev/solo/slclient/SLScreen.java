package dev.solo.slclient;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SLScreen extends Screen {
    static final String[] SHORT = {"Perf", "Gfx", "Presets", "Game", "Util", "HUD"};
    int tab = 0, scroll = 0;

    public SLScreen() { super(Component.literal("SL Clint")); }

    List<Feature> rows() {
        List<Feature> l = new ArrayList<>();
        for (Feature f : Features.ALL) if (f.cat.equals(Features.TABS[tab])) l.add(f);
        return l;
    }
    int top() { return 50; }
    int bottom() { return height - 10; }
    int maxScroll() { return Math.max(0, rows().size() * 22 - (bottom() - top())); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        for (int y = 0; y < height; y += 2) {
            float t = (float) y / height;
            int r = (int) (0xB4 * (1 - t));
            g.fill(0, y, width, y + 2, (0x99 << 24) | (r << 16));
        }
        Logo.draw(g, 8, 6, 16);
        g.text(font, "SL Clint", 28, 6, 0xFFFF3030, false);
        g.text(font, "A optimization mod made by SOLO", 28, 16, 0xFFCCCCCC, false);

        int n = Features.TABS.length, tw = (width - 16) / n;
        for (int i = 0; i < n; i++) {
            int x = 8 + i * tw;
            Hud.panel(g, x + 1, 30, tw - 3, 14);
            if (i == tab) g.fill(x + 1, 30, x + tw - 2, 44, 0x88FF2020);
            g.text(font, SHORT[i], x + 5, 34, 0xFFFFFFFF, false);
        }

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(0, top(), width, bottom());
        int rw = width - 40, y = top() - scroll;
        for (Feature f : rows()) {
            if (y + 18 > top() - 6 && y < bottom() + 6) {
                Hud.panel(g, 12, y, rw, 18);
                g.text(font, f.name, 18, y + 5, 0xFFFFFFFF, false);
                int sx = 12 + rw - 30;
                g.fill(sx, y + 4, sx + 24, y + 14, f.on ? 0xFF22CC55 : 0xFF000000);
                int k = f.on ? sx + 14 : sx;
                g.fill(k, y + 4, k + 10, y + 14, 0xFFFFFFFF);
            }
            y += 22;
        }
        g.disableScissor();
        Hud.panel(g, width - 22, top(), 14, 14);  g.text(font, "^", width - 18, top() + 3, 0xFFFFFFFF, false);
        Hud.panel(g, width - 22, bottom() - 14, 14, 14); g.text(font, "v", width - 18, bottom() - 11, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        int n = Features.TABS.length, tw = (width - 16) / n;
        if (my >= 30 && my <= 44) {
            int i = (int) ((mx - 8) / tw);
            if (i >= 0 && i < n) { tab = i; scroll = 0; return true; }
        }
        if (mx >= width - 22 && mx <= width - 8) {
            if (my >= top() && my <= top() + 14) { scroll -= 44; return true; }
            if (my >= bottom() - 14 && my <= bottom()) { scroll += 44; return true; }
        }
        if (my >= top() && my <= bottom()) {
            int rw = width - 40, y = top() - scroll;
            for (Feature f : rows()) {
                if (mx >= 12 && mx <= 12 + rw && my >= y && my <= y + 18) { f.toggle(); return true; }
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
