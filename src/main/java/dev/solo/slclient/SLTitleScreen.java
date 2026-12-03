package dev.solo.slclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SLTitleScreen extends Screen {
    static final Identifier BG = Identifier.fromNamespaceAndPath("slclient", "textures/gui/background.png");
    static final String[] BTN = {"Singleplayer", "Multiplayer", "Options", "Mod Menu"};

    public SLTitleScreen() { super(Component.literal("SL Client")); }

    int bw() { return Math.min(150, width - 20); }
    int bx() { return (width - bw()) / 2; }
    int y0() { return Math.max(6, (height - 150) / 2); }
    int by(int i) { return y0() + 28 + i * 20; }
    int modsY() { return y0() + 112; }
    int quitY() { return y0() + 136; }

    String user() {
        Object u = Refl.any(Minecraft.getInstance(), "getUser", "user");
        Object n = u == null ? null : Refl.any(u, "getName", "name");
        return n == null ? "Player" : n.toString();
    }

    void open(String cls) {
        try {
            Object s = Class.forName(cls).getConstructor(Screen.class).newInstance(this);
            Minecraft.getInstance().setScreenAndShow((Screen) s);
        } catch (Throwable t) { SLClient.warn("open " + cls + ": " + t); }
    }
    void openOptions() {
        for (String cls : new String[]{"net.minecraft.client.gui.screens.options.OptionsScreen", "net.minecraft.client.gui.screens.OptionsScreen"}) {
            try {
                Object s = Class.forName(cls).getConstructor(Screen.class, Options.class).newInstance(this, Minecraft.getInstance().options);
                Minecraft.getInstance().setScreenAndShow((Screen) s);
                return;
            } catch (Throwable t) { }
        }
    }

    void btn(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, boolean hover, boolean red) {
        Hud.panel(g, x, y, w, h);
        int c = red ? (hover ? 0xEEFF3030 : 0xCCE02020) : (hover ? 0x88FFFFFF : 0x44000000);
        g.fill(x, y, x + w, y + h, c);
        g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
    }
    boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        try { g.blit(RenderPipelines.GUI_TEXTURED, BG, 0, 0, 0f, 0f, width, height, 736, 414, 736, 414); }
        catch (Throwable t) { g.fill(0, 0, width, height, 0xFF101010); }
        g.fill(0, 0, width, height, 0x66000000);

        // top right: username
        String u = user();
        int uw = font.width(u) + 16;
        Hud.panel(g, width - uw - 8, 8, uw, 14);
        g.text(font, u, width - uw, 12, 0xFFFFFFFF, false);

        // logo + name
        int tw = 26 + font.width("SL CLIENT");
        int lx = (width - tw) / 2;
        Logo.draw(g, lx, y0(), 20);
        g.text(font, "SL", lx + 26, y0() + 6, 0xFFFF3030, false);
        g.text(font, "CLIENT", lx + 26 + font.width("SL "), y0() + 6, 0xFFFFFFFF, false);

        for (int i = 0; i < BTN.length; i++)
            btn(g, bx(), by(i), bw(), 16, BTN[i], in(mx, my, bx(), by(i), bw(), 16), false);
        btn(g, bx(), modsY(), bw(), 18, "MODS & FPS BOOST", in(mx, my, bx(), modsY(), bw(), 18), true);
        String q = "QUIT GAME";
        g.text(font, q, (width - font.width(q)) / 2, quitY() + 2, in(mx, my, bx(), quitY(), bw(), 12) ? 0xFFFF6060 : 0xFFE02020, false);

        String v = "SL Client v1.0 (26.2) by SOLO";
        g.text(font, v, (width - font.width(v)) / 2, height - 12, 0xFFAAAAAA, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        if (in(mx, my, bx(), by(0), bw(), 16)) { open("net.minecraft.client.gui.screens.worldselection.SelectWorldScreen"); return true; }
        if (in(mx, my, bx(), by(1), bw(), 16)) { open("net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen"); return true; }
        if (in(mx, my, bx(), by(2), bw(), 16)) { openOptions(); return true; }
        if (in(mx, my, bx(), by(3), bw(), 16)) { Minecraft.getInstance().setScreenAndShow(new SLScreen(0)); return true; }
        if (in(mx, my, bx(), modsY(), bw(), 18)) { Minecraft.getInstance().setScreenAndShow(new SLScreen(3)); return true; }
        if (in(mx, my, bx(), quitY(), bw(), 12)) { Refl.any(Minecraft.getInstance(), "stop"); return true; }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
