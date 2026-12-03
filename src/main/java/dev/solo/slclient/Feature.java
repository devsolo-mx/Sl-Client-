package dev.solo.slclient;

import java.util.*;
import java.util.function.Supplier;

public class Feature {
    public final String name, cat, group;
    public boolean on;
    String[] kv = new String[0];
    String[] preset = new String[0];
    Runnable onEnable, onDisable, onTick;
    Supplier<String> hud;
    private final Map<String, Object> saved = new LinkedHashMap<>();

    Feature(String name, String cat, String group) { this.name = name; this.cat = cat; this.group = group; }

    public void set(boolean v) {
        if (v == on) return;
        on = v;
        if (v) {
            if (group != null)
                for (Feature f : Features.ALL) if (f != this && group.equals(f.group) && f.on) f.set(false);
            for (int i = 0; i + 1 < kv.length; i += 2) {
                try {
                    Object oi = Opt.inst(kv[i]);
                    Object cur = Opt.get(oi);
                    saved.put(kv[i], cur);
                    Opt.set(oi, Opt.parse(cur, kv[i + 1]));
                } catch (Throwable t) { SLClient.warn(name + " -> " + kv[i] + ": " + t); }
            }
            for (String p : preset) { Feature f = Features.BY.get(p); if (f != null) f.set(true); }
            if (onEnable != null) try { onEnable.run(); } catch (Throwable t) { SLClient.warn(name + ": " + t); }
        } else {
            for (var e : saved.entrySet()) Opt.write(e.getKey(), e.getValue());
            saved.clear();
            for (String p : preset) { Feature f = Features.BY.get(p); if (f != null) f.set(false); }
            if (onDisable != null) try { onDisable.run(); } catch (Throwable t) { SLClient.warn(name + ": " + t); }
        }
    }

    private Object extra;
    Object saved() { return extra; }
    void saved(Object o) { extra = o; }

    public void toggle() { set(!on); Features.save(); }
}
