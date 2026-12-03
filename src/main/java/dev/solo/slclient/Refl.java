package dev.solo.slclient;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;

final class Refl {
    private static final Object NONE = new Object();
    private static final Map<Class<?>, Map<String, Object>> CACHE = new HashMap<>();

    private static Object find(Class<?> k, String n) {
        Map<String, Object> m = CACHE.computeIfAbsent(k, x -> new HashMap<>());
        Object a = m.get(n);
        if (a != null) return a;
        a = NONE;
        try { a = k.getMethod(n); } catch (Throwable ignored) {
            Class<?> c = k;
            while (c != null) {
                try { Field f = c.getDeclaredField(n); f.setAccessible(true); a = f; break; }
                catch (Throwable e) { c = c.getSuperclass(); }
            }
        }
        m.put(n, a);
        return a;
    }

    static Object any(Object o, String... names) {
        if (o == null) return null;
        Class<?> k = o.getClass();
        for (String n : names) {
            Object a = find(k, n);
            if (a == NONE) continue;
            try { return a instanceof Method me ? me.invoke(o) : ((Field) a).get(o); } catch (Throwable t) { }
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
