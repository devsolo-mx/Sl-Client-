package dev.solo.slclient;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;

final class Opt {
    static Object inst(String name) throws Exception {
        Object o = Minecraft.getInstance().options;
        return o.getClass().getMethod(name).invoke(o);
    }
    static Object get(Object oi) throws Exception { return oi.getClass().getMethod("get").invoke(oi); }
    static void set(Object oi, Object v) throws Exception { oi.getClass().getMethod("set", Object.class).invoke(oi, v); }
    static void force(Object oi, Object v) throws Exception {
        Field f = oi.getClass().getDeclaredField("value"); f.setAccessible(true); f.set(oi, v);
    }
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object parse(Object cur, String s) {
        if (cur instanceof Boolean) return Boolean.parseBoolean(s);
        if (cur instanceof Integer) return Integer.parseInt(s);
        if (cur instanceof Double) return Double.parseDouble(s);
        if (cur instanceof Enum<?> e) {
            if (s.equals("false")) s = "OFF";
            return Enum.valueOf((Class) e.getDeclaringClass(), s);
        }
        throw new IllegalArgumentException("unsupported option type");
    }
    static void quick(String option, String value) {
        try { Object oi = inst(option); set(oi, parse(get(oi), value)); }
        catch (Throwable t) { SLClient.warn("option " + option + ": " + t); }
    }
    static Object read(String option) {
        try { return get(inst(option)); } catch (Throwable t) { return null; }
    }
    static void write(String option, Object v) {
        try { set(inst(option), v); } catch (Throwable t) { SLClient.warn("option " + option + ": " + t); }
    }
}
