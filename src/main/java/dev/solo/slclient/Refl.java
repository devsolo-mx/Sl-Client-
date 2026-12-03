package dev.solo.slclient;

import java.lang.reflect.*;
import net.minecraft.client.Minecraft;

final class Refl {
    static Object any(Object o, String... names) {
        for (String n : names) {
            try { return o.getClass().getMethod(n).invoke(o); } catch (Throwable ignored) { }
            Class<?> c = o.getClass();
            while (c != null) {
                try { Field f = c.getDeclaredField(n); f.setAccessible(true); return f.get(o); }
                catch (Throwable e) { c = c.getSuperclass(); }
            }
        }
        return null;
    }
    static Object screen() {
        Minecraft mc = Minecraft.getInstance();
        Object r = any(mc, "screen", "getScreen");
        if (r == null) { Object gui = any(mc, "gui"); if (gui != null) r = any(gui, "screen", "getScreen"); }
        return r;
    }
    static boolean hideGui() {
        Object r = any(Minecraft.getInstance().options, "hideGui");
        return r instanceof Boolean b && b;
    }
    static long dayTime() {
        Object l = Minecraft.getInstance().level;
        if (l == null) return 0;
        Object r = any(l, "getDayTime", "getGameTime");
        return r instanceof Number n ? n.longValue() : 0;
    }
}
