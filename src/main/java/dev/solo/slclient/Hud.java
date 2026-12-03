package dev.solo.slclient;

import java.util.*;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.lwjgl.glfw.GLFW;

final class Hud {
    @SuppressWarnings("unchecked")
    static final ArrayDeque<Long>[] clicks = new ArrayDeque[]{new ArrayDeque<Long>(), new ArrayDeque<Long>()};
    static final boolean[] down = new boolean[2];

    static int cps(int b) {
        long now = System.currentTimeMillis();
        while (!clicks[b].isEmpty() && now - clicks[b].peekFirst() > 1000) clicks[b].pollFirst();
        return clicks[b].size();
    }

    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int i = 4; i >= 1; i--) g.fill(x - i, y - i, x + w + i, y + h + i, 0x16000000);
        g.fill(x, y, x + w, y + h, 0x55000000);
    }

    static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        FrameStats.frame();
        Minecraft mc = Minecraft.getInstance();
        long h = mc.getWindow().handle();
        for (int b = 0; b < 2; b++) {
            boolean d = GLFW.glfwGetMouseButton(h, b) == GLFW.GLFW_PRESS;
            if (d && !down[b]) clicks[b].addLast(System.currentTimeMillis());
            down[b] = d;
        }
        if (mc.options.hideGui || mc.screen instanceof SLScreen) return;

        int x = 6, y = 6;
        Feature wm = Features.BY.get("Watermark");
        if (wm != null && wm.on) {
            int w = mc.font.width("SL Clint") + 22;
            panel(g, x, y, w, 16);
            Logo.draw(g, x + 2, y + 2, 12);
            g.text(mc.font, "SL Clint", x + 18, y + 4, 0xFFFF3030, false);
            y += 24;
        }
        List<String> lines = new ArrayList<>();
        for (Feature f : Features.ALL) {
            if (!f.on || f.hud == null) continue;
            String s; try { s = f.hud.get(); } catch (Throwable t) { s = null; }
            if (s == null) continue;
            for (String l : s.split("\n")) lines.add(l);
        }
        if (!lines.isEmpty()) {
            int w = 0; for (String l : lines) w = Math.max(w, mc.font.width(l));
            panel(g, x, y, w + 8, lines.size() * 10 + 4);
            int ty = y + 3;
            for (String l : lines) { g.text(mc.font, l, x + 4, ty, 0xFFFFFFFF, false); ty += 10; }
        }
        Feature ks = Features.BY.get("Keystrokes");
        if (ks != null && ks.on) {
            int bx = 6, by = mc.getWindow().getGuiScaledHeight() - 60;
            key(g, mc, "W", bx + 22, by, 20, mc.options.keyUp.isDown());
            key(g, mc, "A", bx, by + 22, 20, mc.options.keyLeft.isDown());
            key(g, mc, "S", bx + 22, by + 22, 20, mc.options.keyDown.isDown());
            key(g, mc, "D", bx + 44, by + 22, 20, mc.options.keyRight.isDown());
            key(g, mc, "SPACE", bx, by + 44, 64, mc.options.keyJump.isDown());
        }
    }

    static void key(GuiGraphicsExtractor g, Minecraft mc, String t, int x, int y, int w, boolean pressed) {
        for (int i = 2; i >= 1; i--) g.fill(x - i, y - i, x + w + i, y + 20 + i, 0x18000000);
        g.fill(x, y, x + w, y + (t.equals("SPACE") ? 12 : 20), pressed ? 0xAAFF2020 : 0x55000000);
        g.text(mc.font, t, x + (w - mc.font.width(t)) / 2, y + (t.equals("SPACE") ? 2 : 6), 0xFFFFFFFF, false);
    }
}
