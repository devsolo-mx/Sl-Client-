package dev.solo.slclient;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.lwjgl.glfw.GLFW;

final class Hud {
    static final class W {
        final String name; final String[] feats; final float dfx, dfy; float fx, fy;
        List<String> cache = new ArrayList<>(); long next; int tw;
        W(String name, float x, float y, String... feats) { this.name = name; this.feats = feats; this.dfx = x; this.dfy = y; this.fx = x; this.fy = y; }
    }
    static final W[] WS = {
        new W("Watermark", 0.01f, 0.02f, "Watermark"),
        new W("FPS & Telemetry", 0.01f, 0.12f, "FPS", "FPS 1% Low", "Frame Time", "FPS Min/Max", "Average FPS", "Total Frames", "Ping", "Memory", "Allocated RAM", "CPU Cores", "Java Version", "GUI Size"),
        new W("CPS Counter", 0.01f, 0.50f, "CPS"),
        new W("Information HUD", 0.01f, 0.58f, "Coordinates", "Block XYZ", "Nether Coords", "Chunk Pos", "Speed", "Speed km/h", "Vertical Speed", "Fall Distance", "Health", "Hunger", "Saturation", "Air", "XP Level", "Sprint State", "Sneak State"),
        new W("Direction Compass", 0.42f, 0.02f, "Direction", "Yaw/Pitch"),
        new W("Session Timer", 0.80f, 0.02f, "Session Time", "Clock", "Time 12h", "Date", "Day Counter", "World Time", "Day or Night"),
        new W("Armor Status", 0.80f, 0.40f, "Armor Durability"),
        new W("Item Info", 0.62f, 0.80f, "Held Item Count", "Held Item Name", "Held Durability", "Hotbar Slot"),
        new W("Keystrokes", 0.01f, 0.80f, "Keystrokes")
    };
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("slclient_hud.properties");
    static { load(); }

    static void load() {
        Properties p = new Properties();
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) { p.load(in); } catch (IOException e) { return; }
        for (W w : WS) {
            try {
                w.fx = Float.parseFloat(p.getProperty(w.name + ".x", "" + w.dfx));
                w.fy = Float.parseFloat(p.getProperty(w.name + ".y", "" + w.dfy));
            } catch (Throwable t) { }
        }
    }
    static void save() {
        Properties p = new Properties();
        for (W w : WS) { p.setProperty(w.name + ".x", "" + w.fx); p.setProperty(w.name + ".y", "" + w.fy); }
        try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "SL Client HUD positions"); } catch (IOException e) { }
    }
    static void reset() { for (W w : WS) { w.fx = w.dfx; w.fy = w.dfy; } save(); }
    static int chipW(Font f, W w) { return f.width("+ " + w.name) + 12; }

    @SuppressWarnings("unchecked")
    static final ArrayDeque<Long>[] clicks = new ArrayDeque[]{new ArrayDeque<Long>(), new ArrayDeque<Long>()};
    static final boolean[] down = new boolean[2];
    static int wmW = -1;

    static int cps(int b) {
        long now = System.currentTimeMillis();
        while (!clicks[b].isEmpty() && now - clicks[b].peekFirst() > 1000) clicks[b].pollFirst();
        return clicks[b].size();
    }

    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0x22000000);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0x33000000);
        g.fill(x, y, x + w, y + h, 0x55000000);
    }

    static List<String> lines(W w) {
        List<String> l = new ArrayList<>();
        for (String n : w.feats) {
            Feature f = Features.BY.get(n);
            if (f == null || !f.on || f.hud == null) continue;
            String s; try { s = f.hud.get(); } catch (Throwable t) { s = null; }
            if (s == null) continue;
            for (String x : s.split("\n")) l.add(x);
        }
        return l;
    }
    static int[] pos(W w, int ww, int hh, int gw, int gh) {
        int x = Math.max(0, Math.min((int) (w.fx * gw), gw - ww));
        int y = Math.max(0, Math.min((int) (w.fy * gh), gh - hh));
        return new int[]{x, y};
    }

    static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        FrameStats.frame();
        Minecraft mc = Minecraft.getInstance();
        long h = mc.getWindow().handle();
        Feature cpsF = Features.BY.get("CPS");
        if (cpsF != null && cpsF.on) {
            for (int b = 0; b < 2; b++) {
                boolean d = GLFW.glfwGetMouseButton(h, b) == GLFW.GLFW_PRESS;
                if (d && !down[b]) clicks[b].addLast(System.currentTimeMillis());
                down[b] = d;
            }
        }
        Object scr = Refl.screen();
        if (Refl.hideGui() || scr instanceof SLScreen || scr instanceof HudEditScreen) return;
        int gw = mc.getWindow().getGuiScaledWidth(), gh = mc.getWindow().getGuiScaledHeight();
        for (W w : WS) drawWidget(g, mc, w, gw, gh);
    }

    static void drawWidget(GuiGraphicsExtractor g, Minecraft mc, W w, int gw, int gh) {
        if (w.name.equals("Watermark")) {
            Feature f = Features.BY.get("Watermark");
            if (f == null || !f.on) return;
            if (wmW < 0) wmW = 24 + mc.font.width("SL CLIENT");
            int[] p = pos(w, wmW, 16, gw, gh);
            panel(g, p[0], p[1], wmW, 16);
            Logo.draw(g, p[0] + 2, p[1] + 2, 12);
            g.text(mc.font, "SL", p[0] + 18, p[1] + 4, 0xFFFF3040, false);
            g.text(mc.font, "CLIENT", p[0] + 18 + mc.font.width("SL "), p[1] + 4, 0xFFFFFFFF, false);
            return;
        }
        if (w.name.equals("Keystrokes")) {
            Feature f = Features.BY.get("Keystrokes");
            if (f == null || !f.on) return;
            int[] p = pos(w, 64, 56, gw, gh);
            key(g, mc, "W", p[0] + 22, p[1], 20, mc.options.keyUp.isDown());
            key(g, mc, "A", p[0], p[1] + 22, 20, mc.options.keyLeft.isDown());
            key(g, mc, "S", p[0] + 22, p[1] + 22, 20, mc.options.keyDown.isDown());
            key(g, mc, "D", p[0] + 44, p[1] + 22, 20, mc.options.keyRight.isDown());
            key(g, mc, "SPACE", p[0], p[1] + 44, 64, mc.options.keyJump.isDown());
            return;
        }
        long now = System.currentTimeMillis();
        if (now >= w.next) {
            w.next = now + 100;
            w.cache = lines(w);
            int m = 0;
            for (String l : w.cache) m = Math.max(m, mc.font.width(l));
            w.tw = m;
        }
        if (w.cache.isEmpty()) return;
        int ww = w.tw + 8, hh = w.cache.size() * 10 + 4;
        int[] p = pos(w, ww, hh, gw, gh);
        panel(g, p[0], p[1], ww, hh);
        int ty = p[1] + 3;
        for (String l : w.cache) { g.text(mc.font, l, p[0] + 4, ty, 0xFFFFFFFF, false); ty += 10; }
    }

    static void key(GuiGraphicsExtractor g, Minecraft mc, String t, int x, int y, int w, boolean pressed) {
        boolean sp = t.equals("SPACE");
        g.fill(x - 1, y - 1, x + w + 1, y + (sp ? 12 : 20) + 1, 0x22000000);
        g.fill(x, y, x + w, y + (sp ? 12 : 20), pressed ? 0xAAFF2020 : 0x55000000);
        g.text(mc.font, t, x + (w - mc.font.width(t)) / 2, y + (sp ? 2 : 6), 0xFFFFFFFF, false);
    }
}
