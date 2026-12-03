package dev.solo.slclient;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SLScreen extends Screen {
    static final String[] ORDER = {"HUD", "Presets", "Performance", "Utility", "Graphics", "Gameplay"};
    static final int CH = 46, GAP = 6, RED = 0xFFE02040;
    final List<Feature> items = new ArrayList<>();
    int scroll = 0;
    boolean jump;
    String[] fitted;
    int fittedCw = -1;

    public SLScreen() { this(0); }
    public SLScreen(int mode) {
        super(Component.literal("SL Client"));
        jump = mode == 3;
        for (String c : ORDER) for (Feature f : Features.ALL) if (f.cat.equals(c)) items.add(f);
    }

    int pw() { return Math.min(width - 12, 420); }
    int ph() { return height - 16; }
    int px() { return (width - pw()) / 2; }
    int py() { return 8; }
    int areaX() { return px() + 8; }
    int areaW() { return pw() - 16 - 18; }
    int cols() { return areaW() >= 260 ? 3 : 2; }
    int cw() { return (areaW() - (cols() - 1) * GAP) / cols(); }
    int top() { return py() + 36; }
    int bot() { return py() + ph() - 8; }
    int rowH() { return CH + GAP; }
    int totalRows() { return (items.size() + cols() - 1) / cols(); }
    int maxScroll() { return Math.max(0, totalRows() * rowH() - (bot() - top())); }
    int editW() { return font.width("Edit HUD") + 14; }
    int editX() { return px() + pw() - editW() - 32; }
    int closeX() { return px() + pw() - 26; }

    String fit(String s, int w) {
        while (font.width(s) > w && s.length() > 2) s = s.substring(0, s.length() - 1);
        return s;
    }
    String[] names() {
        if (fitted == null || fittedCw != cw()) {
            fittedCw = cw();
            fitted = new String[items.size()];
            for (int i = 0; i < fitted.length; i++) fitted[i] = fit(items.get(i).name, cw() - 6);
        }
        return fitted;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        if (jump) {
            jump = false;
            for (int i = 0; i < items.size(); i++)
                if (items.get(i).cat.equals("Presets")) { scroll = (i / cols()) * rowH(); break; }
        }
        g.fill(0, 0, width, height, 0x66000000);
        g.fill(px() - 3, py() - 3, px() + pw() + 3, py() + ph() + 3, 0x22E02040);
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

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        String[] nm = names();
        int cols = cols(), cw = cw(), rh = rowH();
        int r0 = Math.max(0, scroll / rh);
        int r1 = Math.min(totalRows() - 1, (scroll + (bot() - top())) / rh);
        int enW = font.width("ENABLED") + 10, disW = font.width("DISABLED") + 10;
        g.enableScissor(areaX() - 2, top(), areaX() + areaW() + 2, bot());
        for (int r = r0; r <= r1; r++) {
            int y = top() + r * rh - scroll;
            for (int c = 0; c < cols; c++) {
                int i = r * cols + c;
                if (i >= items.size()) break;
                Feature f = items.get(i);
                int x = areaX() + c * (cw + GAP);
                boolean on = f.on;
                g.fill(x - 1, y - 1, x + cw + 1, y + CH + 1, on ? RED : 0xFF2A2F3F);
                g.fill(x, y, x + cw, y + CH, on ? 0xFF2A0F18 : 0xFF181B26);
                int mid = x + cw / 2;
                g.fill(mid - 7, y + 4, mid + 7, y + 18, on ? 0x66FF3050 : 0x33FFFFFF);
                g.text(font, f.name.substring(0, 1), mid - 2, y + 8, on ? 0xFFFF4A66 : 0xFFCCCCCC, false);
                g.text(font, nm[i], x + (cw - font.width(nm[i])) / 2, y + 22, 0xFFFFFFFF, false);
                String st = on ? "ENABLED" : "DISABLED";
                int sw = on ? enW : disW, sx = x + (cw - sw) / 2;
                g.fill(sx, y + 33, sx + sw, y + 43, on ? 0xFF4A1020 : 0xFF10121A);
                g.text(font, st, sx + 5, y + 35, on ? 0xFFFF4A66 : 0xFF8890A0, false);
            }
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
        int sbx = px() + pw() - 18;
        if (mx >= sbx && mx <= sbx + 14) {
            if (my >= top() && my <= top() + 14) { scroll -= 52; return true; }
            if (my >= bot() - 14 && my <= bot()) { scroll += 52; return true; }
        }
        if (my >= top() && my <= bot()) {
            int cols = cols(), cw = cw(), rh = rowH();
            int r = (int) ((my - top() + scroll) / rh);
            int yIn = (int) ((my - top() + scroll) % rh);
            if (yIn <= CH) {
                for (int c = 0; c < cols; c++) {
                    int x = areaX() + c * (cw + GAP);
                    int i = r * cols + c;
                    if (i < items.size() && mx >= x && mx <= x + cw) { items.get(i).toggle(); return true; }
                }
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
