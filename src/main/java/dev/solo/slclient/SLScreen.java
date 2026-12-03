package dev.solo.slclient;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SLScreen extends Screen {
    static final String[] SIDE = {"Mods", "Visuals", "Settings", "Profiles"};
    static final String[] PILLS = {"All", "FPS", "HUD", "Game"};
    static final int SB = 56, CH = 34, GAP = 6;
    int side = 0, pill = 0, scroll = 0;

    public SLScreen() { super(Component.literal("SL Client")); }
    public SLScreen(int side) { super(Component.literal("SL Client")); this.side = side; }

    int bw() { return Math.min(width - 12, 380); }
    int bh() { return height - 16; }
    int bx() { return (width - bw()) / 2; }
    int by() { return 8; }
    int cx() { return bx() + SB + 6; }
    int areaW() { return bx() + bw() - 22 - cx(); }
    int cols() { return areaW() >= 340 ? 3 : 2; }
    int cw() { return (areaW() - (cols() - 1) * GAP) / cols(); }
    int top() { return by() + 30; }
    int bot() { return by() + bh() - 6; }

    boolean match(Feature f) {
        if (side == 0) {
            if (pill == 0) return !f.cat.equals("Presets");
            if (pill == 1) return f.cat.equals("Performance") || f.cat.equals("Utility");
            if (pill == 2) return f.cat.equals("HUD");
            return f.cat.equals("Gameplay");
        }
        if (side == 1) return f.cat.equals("Graphics");
        if (side == 2) return f.cat.equals("Performance");
        return f.cat.equals("Presets");
    }
    List<Feature> items() {
        List<Feature> l = new ArrayList<>();
        for (Feature f : Features.ALL) if (match(f)) l.add(f);
        return l;
    }
    int maxScroll() {
        int rows = (items().size() + cols() - 1) / cols();
        return Math.max(0, rows * (CH + GAP) - (bot() - top()));
    }
    int pillX(int i) {
        int px = cx() + font.width("Mod Menu") + 12;
        for (int k = 0; k < i; k++) px += font.width(PILLS[k]) + 14;
        return px;
    }
    String fit(String s, int w) {
        while (font.width(s) > w && s.length() > 2) s = s.substring(0, s.length() - 1);
        return s;
    }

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
        g.fill(0, 0, width, height, 0x55000000);
        liquid(g, bx(), by(), bw(), bh());
        g.fill(bx(), by(), bx() + SB, by() + bh(), 0x55000000);

        Logo.draw(g, bx() + 8, by() + 6, 14);
        g.text(font, "SL", bx() + 26, by() + 10, 0xFFFF4040, false);
        for (int i = 0; i < SIDE.length; i++) {
            int ty = by() + 28 + i * 24;
            g.fill(bx() + 3, ty, bx() + SB - 3, ty + 20, i == side ? 0x99FF2020 : 0x33000000);
            g.text(font, SIDE[i], bx() + 8, ty + 6, 0xFFFFFFFF, false);
        }

        g.text(font, "Mod Menu", cx(), by() + 10, 0xFFFFFFFF, false);
        if (side == 0) {
            for (int i = 0; i < PILLS.length; i++) {
                int px = pillX(i), pw = font.width(PILLS[i]) + 10;
                g.fill(px, by() + 6, px + pw, by() + 20, i == pill ? 0xCCFF2020 : 0x55000000);
                g.text(font, PILLS[i], px + 5, by() + 10, 0xFFFFFFFF, false);
            }
        }

        List<Feature> items = items();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(cx() - 2, top(), cx() + areaW() + 2, bot());
        for (int i = 0; i < items.size(); i++) {
            Feature f = items.get(i);
            int x = cx() + (i % cols()) * (cw() + GAP);
            int y = top() + (i / cols()) * (CH + GAP) - scroll;
            if (y + CH < top() || y > bot()) continue;
            g.fill(x - 1, y - 1, x + cw() + 1, y + CH + 1, 0x30000000);
            g.fill(x, y, x + cw(), y + CH, f.on ? 0x66AA1010 : 0x55000000);
            g.fill(x + 4, y + 4, x + 18, y + 18, 0x88FF3030);
            g.text(font, f.name.substring(0, 1), x + 9, y + 7, 0xFFFFFFFF, false);
            int sx = x + cw() - 28;
            g.fill(sx, y + 7, sx + 24, y + 17, f.on ? 0xFF22CC55 : 0xFF000000);
            int k = f.on ? sx + 14 : sx;
            g.fill(k, y + 7, k + 10, y + 17, 0xFFFFFFFF);
            g.text(font, fit(f.name, cw() - 8), x + 4, y + 23, 0xFFFFFFFF, false);
        }
        g.disableScissor();

        int sbx = bx() + bw() - 18;
        g.fill(sbx, top(), sbx + 14, top() + 14, 0x66000000);
        g.text(font, "^", sbx + 4, top() + 3, 0xFFFFFFFF, false);
        g.fill(sbx, bot() - 14, sbx + 14, bot(), 0x66000000);
        g.text(font, "v", sbx + 4, bot() - 11, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        for (int i = 0; i < SIDE.length; i++) {
            int ty = by() + 28 + i * 24;
            if (mx >= bx() + 3 && mx <= bx() + SB - 3 && my >= ty && my <= ty + 20) { side = i; scroll = 0; return true; }
        }
        if (side == 0 && my >= by() + 6 && my <= by() + 20) {
            for (int i = 0; i < PILLS.length; i++) {
                int px = pillX(i), pw = font.width(PILLS[i]) + 10;
                if (mx >= px && mx <= px + pw) { pill = i; scroll = 0; return true; }
            }
        }
        int sbx = bx() + bw() - 18;
        if (mx >= sbx && mx <= sbx + 14) {
            if (my >= top() && my <= top() + 14) { scroll -= 44; return true; }
            if (my >= bot() - 14 && my <= bot()) { scroll += 44; return true; }
        }
        if (my >= top() && my <= bot()) {
            List<Feature> items = items();
            for (int i = 0; i < items.size(); i++) {
                int x = cx() + (i % cols()) * (cw() + GAP);
                int y = top() + (i / cols()) * (CH + GAP) - scroll;
                if (mx >= x && mx <= x + cw() && my >= y && my <= y + CH) { items.get(i).toggle(); return true; }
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
