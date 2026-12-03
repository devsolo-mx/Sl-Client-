package dev.solo.slclient;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SLScreen extends Screen {
    static final String[] PILLS = {"All", "FPS", "Visual", "HUD", "Game", "Profiles"};
    static final int CH = 46, GAP = 6, RED = 0xFFE02040;
    int pill = 0, scroll = 0;

    public SLScreen() { super(Component.literal("SL Client")); }
    public SLScreen(int mode) { super(Component.literal("SL Client")); this.pill = (mode == 3) ? 5 : 0; }

    int pw() { return Math.min(width - 12, 420); }
    int ph() { return height - 16; }
    int px() { return (width - pw()) / 2; }
    int py() { return 8; }
    int areaX() { return px() + 8; }
    int areaW() { return pw() - 16 - 18; }
    int cols() { return areaW() >= 260 ? 3 : 2; }
    int cw() { return (areaW() - (cols() - 1) * GAP) / cols(); }
    int pillY() { return py() + 34; }
    int top() { return pillY() + 20; }
    int bot() { return py() + ph() - 8; }

    boolean match(Feature f) {
        switch (pill) {
            case 0: return true;
            case 1: return f.cat.equals("Performance") || f.cat.equals("Utility");
            case 2: return f.cat.equals("Graphics");
            case 3: return f.cat.equals("HUD");
            case 4: return f.cat.equals("Gameplay");
            default: return f.cat.equals("Presets");
        }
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
        int x = areaX();
        for (int k = 0; k < i; k++) x += font.width(PILLS[k]) + 16;
        return x;
    }
    String fit(String s, int w) {
        while (font.width(s) > w && s.length() > 2) s = s.substring(0, s.length() - 1);
        return s;
    }
    int editW() { return font.width("Edit HUD") + 14; }
    int editX() { return px() + pw() - editW() - 32; }
    int closeX() { return px() + pw() - 26; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x66000000);
        for (int i = 5; i >= 1; i--) g.fill(px() - 2 - i, py() - 2 - i, px() + pw() + 2 + i, py() + ph() + 2 + i, 0x14E02040);
        g.fill(px() - 2, py() - 2, px() + pw() + 2, py() + ph() + 2, RED);
        g.fill(px(), py(), px() + pw(), py() + ph(), 0xEE10121A);

        Logo.draw(g, px() + 10, py() + 7, 16);
        g.text(font, "SL", px() + 32, py() + 12, 0xFFFF3040, false);
        g.text(font, "CLIENT", px() + 32 + font.width("SL "), py() + 12, 0xFFFFFFFF, false);
        g.fill(editX(), py() + 7, editX() + editW(), py() + 23, 0xFF2A2F3F);
        g.text(font, "Edit HUD", editX() + 7, py() + 12, 0xFFFFFFFF, false);
        g.fill(closeX() - 1, py() + 6, closeX() + 19, py() + 24, RED);
        g.fill(closeX(), py() + 7, closeX() + 18, py() + 23, 0xFF3A0F18);
        g.text(font, "x", closeX() + 7, py() + 12, 0xFFFFFFFF, false);
        g.fill(px(), py() + 28, px() + pw(), py() + 29, RED);

        for (int i = 0; i < PILLS.length; i++) {
            int x = pillX(i), w = font.width(PILLS[i]) + 10;
            g.fill(x, pillY(), x + w, pillY() + 14, i == pill ? 0xFFB01830 : 0xFF1C1F2A);
            g.text(font, PILLS[i], x + 5, pillY() + 3, 0xFFFFFFFF, false);
        }

        List<Feature> items = items();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(areaX() - 2, top(), areaX() + areaW() + 2, bot());
        for (int i = 0; i < items.size(); i++) {
            Feature f = items.get(i);
            int x = areaX() + (i % cols()) * (cw() + GAP);
            int y = top() + (i / cols()) * (CH + GAP) - scroll;
            if (y + CH < top() || y > bot()) continue;
            boolean on = f.on;
            g.fill(x - 1, y - 1, x + cw() + 1, y + CH + 1, on ? RED : 0xFF2A2F3F);
            g.fill(x, y, x + cw(), y + CH, on ? 0xFF2A0F18 : 0xFF181B26);
            String ic = f.name.substring(0, 1);
            int mid = x + cw() / 2;
            g.fill(mid - 7, y + 4, mid + 7, y + 18, on ? 0x66FF3050 : 0x33FFFFFF);
            g.text(font, ic, mid - font.width(ic) / 2, y + 8, on ? 0xFFFF4A66 : 0xFFCCCCCC, false);
            String nm = fit(f.name, cw() - 6);
            g.text(font, nm, x + (cw() - font.width(nm)) / 2, y + 22, 0xFFFFFFFF, false);
            String st = on ? "ENABLED" : "DISABLED";
            int sw = font.width(st) + 10, sx = x + (cw() - sw) / 2;
            g.fill(sx, y + 33, sx + sw, y + 43, on ? 0xFF4A1020 : 0xFF10121A);
            g.text(font, st, sx + 5, y + 35, on ? 0xFFFF4A66 : 0xFF8890A0, false);
        }
        g.disableScissor();

        int sbx = px() + pw() - 18;
        g.fill(sbx, top(), sbx + 14, top() + 14, 0xFF2A2F3F);
        g.text(font, "^", sbx + 4, top() + 3, 0xFFFFFFFF, false);
        g.fill(sbx, bot() - 14, sbx + 14, bot(), 0xFF2A2F3F);
        g.text(font, "v", sbx + 4, bot() - 11, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        if (my >= py() + 6 && my <= py() + 24) {
            if (mx >= closeX() && mx <= closeX() + 18) { onClose(); return true; }
            if (mx >= editX() && mx <= editX() + editW()) { Minecraft.getInstance().setScreenAndShow(new HudEditScreen()); return true; }
        }
        if (my >= pillY() && my <= pillY() + 14) {
            for (int i = 0; i < PILLS.length; i++) {
                int x = pillX(i), w = font.width(PILLS[i]) + 10;
                if (mx >= x && mx <= x + w) { pill = i; scroll = 0; return true; }
            }
        }
        int sbx = px() + pw() - 18;
        if (mx >= sbx && mx <= sbx + 14) {
            if (my >= top() && my <= top() + 14) { scroll -= 52; return true; }
            if (my >= bot() - 14 && my <= bot()) { scroll += 52; return true; }
        }
        if (my >= top() && my <= bot()) {
            List<Feature> items = items();
            for (int i = 0; i < items.size(); i++) {
                int x = areaX() + (i % cols()) * (cw() + GAP);
                int y = top() + (i / cols()) * (CH + GAP) - scroll;
                if (mx >= x && mx <= x + cw() && my >= y && my <= y + CH) { items.get(i).toggle(); return true; }
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= (int) (sy * 24);
        return true;
    }
}
