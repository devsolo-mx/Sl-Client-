package dev.solo.slclient;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public final class Features {
    public static final List<Feature> ALL = new ArrayList<>();
    public static final Map<String, Feature> BY = new HashMap<>();
    public static final String[] TABS = {"Performance", "Graphics", "Presets", "Gameplay", "Utility", "HUD"};
    static final long START = System.currentTimeMillis();
    static final Path CFG = FabricLoader.getInstance().getConfigDir().resolve("slclient3.properties");

    static Minecraft mc() { return Minecraft.getInstance(); }
    static Feature add(Feature f) { ALL.add(f); BY.put(f.name, f); return f; }

    static void opts(String cat, String group, String[]... rows) {
        for (String[] r : rows) { Feature f = new Feature(r[0], cat, group); f.kv = new String[]{r[1], r[2]}; add(f); }
    }
    static Feature hud(String name, java.util.function.Supplier<String> s) {
        Feature f = new Feature(name, "HUD", null); f.hud = s; return add(f);
    }
    static Feature tick(String name, String cat, Runnable t) {
        Feature f = new Feature(name, cat, null); f.onTick = t; return add(f);
    }
    static Feature preset(String name, String... names) {
        Feature f = new Feature(name, "Presets", "Preset"); f.preset = names; return add(f);
    }

    static boolean zooming, unf, afk;
    static Object zoomSaved, unfSaved, afkSaved;
    static int idle, drd = 8;
    static double lx, ly, lz; static float lyaw;

    public static void init() {
        opts("Performance", "RD",
            new String[]{"Render Distance 4", "renderDistance", "4"}, new String[]{"Render Distance 6", "renderDistance", "6"},
            new String[]{"Render Distance 8", "renderDistance", "8"}, new String[]{"Render Distance 10", "renderDistance", "10"},
            new String[]{"Render Distance 12", "renderDistance", "12"}, new String[]{"Render Distance 16", "renderDistance", "16"});
        opts("Performance", "SD",
            new String[]{"Simulation Distance 4", "simulationDistance", "4"}, new String[]{"Simulation Distance 6", "simulationDistance", "6"},
            new String[]{"Simulation Distance 8", "simulationDistance", "8"}, new String[]{"Simulation Distance 10", "simulationDistance", "10"});
        opts("Performance", "ED",
            new String[]{"Entity Distance 25%", "entityDistanceScaling", "0.25"}, new String[]{"Entity Distance 50%", "entityDistanceScaling", "0.5"},
            new String[]{"Entity Distance 75%", "entityDistanceScaling", "0.75"}, new String[]{"Entity Distance 100%", "entityDistanceScaling", "1.0"});
        opts("Performance", "CAP",
            new String[]{"FPS Cap 30", "framerateLimit", "30"}, new String[]{"FPS Cap 60", "framerateLimit", "60"},
            new String[]{"FPS Cap 90", "framerateLimit", "90"}, new String[]{"FPS Cap 120", "framerateLimit", "120"},
            new String[]{"FPS Cap 144", "framerateLimit", "144"}, new String[]{"FPS Cap 240", "framerateLimit", "240"},
            new String[]{"FPS Cap Unlimited", "framerateLimit", "260"});
        opts("Performance", null,
            new String[]{"VSync Off", "enableVsync", "false"},
            new String[]{"Menu Blur Off", "menuBackgroundBlurriness", "0"},
            new String[]{"Autosave Indicator Off", "showAutosaveIndicator", "false"},
            new String[]{"Realms Notifications Off", "realmsNotifications", "false"});

        opts("Graphics", "PART",
            new String[]{"Particles Minimal", "particles", "MINIMAL"}, new String[]{"Particles Decreased", "particles", "DECREASED"},
            new String[]{"Particles All", "particles", "ALL"});
        opts("Graphics", "GFX",
            new String[]{"Graphics Fast", "graphicsMode", "FAST"}, new String[]{"Graphics Fancy", "graphicsMode", "FANCY"});
        opts("Graphics", "CLOUD",
            new String[]{"Clouds Off", "cloudStatus", "OFF"}, new String[]{"Clouds Fast", "cloudStatus", "FAST"});
        opts("Graphics", "MIP",
            new String[]{"Mipmaps 0", "mipmapLevels", "0"}, new String[]{"Mipmaps 2", "mipmapLevels", "2"}, new String[]{"Mipmaps 4", "mipmapLevels", "4"});
        opts("Graphics", "BLEND",
            new String[]{"Biome Blend Off", "biomeBlendRadius", "0"}, new String[]{"Biome Blend 3x3", "biomeBlendRadius", "1"},
            new String[]{"Biome Blend 7x7", "biomeBlendRadius", "3"});
        opts("Graphics", "FOV",
            new String[]{"FOV 70", "fov", "70"}, new String[]{"FOV 80", "fov", "80"}, new String[]{"FOV 90", "fov", "90"},
            new String[]{"FOV 100", "fov", "100"}, new String[]{"FOV 110", "fov", "110"});
        opts("Graphics", "GUI",
            new String[]{"GUI Scale Auto", "guiScale", "0"}, new String[]{"GUI Scale 2", "guiScale", "2"},
            new String[]{"GUI Scale 3", "guiScale", "3"}, new String[]{"GUI Scale 4", "guiScale", "4"});
        opts("Graphics", null,
            new String[]{"Entity Shadows Off", "entityShadows", "false"},
            new String[]{"Smooth Lighting Off", "ambientOcclusion", "false"},
            new String[]{"View Bobbing Off", "bobView", "false"},
            new String[]{"FOV Effects Off", "fovEffectScale", "0.0"},
            new String[]{"Distortion Effects Off", "screenEffectScale", "0.0"},
            new String[]{"Damage Tilt Off", "damageTiltStrength", "0.0"},
            new String[]{"Max Brightness (Safe)", "gamma", "1.0"});
        add(new Feature("Custom Home Screen", "Graphics", null));
        Feature fb = new Feature("Fullbright", "Graphics", null);
        fb.onEnable = () -> { try { Object oi = Opt.inst("gamma"); fb.saved(Opt.get(oi)); Opt.force(oi, 100.0); } catch (Throwable t) { SLClient.warn("fullbright " + t); } };
        fb.onDisable = () -> { try { Object oi = Opt.inst("gamma"); Opt.force(oi, fb.saved()); } catch (Throwable t) { SLClient.warn("fullbright " + t); } };
        add(fb);

        preset("Mobile Heat Saver", "Render Distance 6", "Simulation Distance 4", "FPS Cap 60", "Particles Minimal",
               "Clouds Off", "Entity Shadows Off", "Entity Distance 50%", "Graphics Fast", "Menu Blur Off");
        preset("Max FPS Mode", "Render Distance 8", "Simulation Distance 6", "FPS Cap Unlimited", "VSync Off", "Particles Minimal",
               "Clouds Off", "Entity Shadows Off", "Mipmaps 0", "Graphics Fast", "Biome Blend Off", "Entity Distance 50%");
        preset("Potato Mode", "Render Distance 4", "Simulation Distance 4", "FPS Cap 60", "Particles Minimal", "Clouds Off",
               "Entity Shadows Off", "Mipmaps 0", "Graphics Fast", "Smooth Lighting Off", "Entity Distance 25%", "Biome Blend Off");
        preset("Balanced Mode", "Render Distance 10", "Simulation Distance 8", "FPS Cap 144", "Particles Decreased", "Clouds Fast", "Entity Distance 75%");
        preset("Cinematic Mode", "Render Distance 16", "Simulation Distance 10", "FPS Cap 60", "Particles All", "Graphics Fancy", "Clouds Fast", "Mipmaps 4");

        opts("Gameplay", null,
            new String[]{"Toggle Sprint", "toggleSprint", "true"}, new String[]{"Toggle Sneak", "toggleCrouch", "true"},
            new String[]{"Auto Jump Off", "autoJump", "false"}, new String[]{"Attack Indicator Off", "attackIndicator", "OFF"},
            new String[]{"Raw Mouse Input", "rawMouseInput", "true"}, new String[]{"Show Subtitles", "showSubtitles", "true"},
            new String[]{"Hide Chat", "chatVisibility", "HIDDEN"}, new String[]{"Reduced Debug Info", "reducedDebugInfo", "true"},
            new String[]{"Fullscreen", "fullscreen", "true"});
        tick("Zoom (hold C)", "Gameplay", () -> {
            Minecraft mc = mc();
            boolean held = Refl.screen() == null && GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
            if (held && !zooming) { zooming = true; zoomSaved = Opt.read("fov"); Opt.write("fov", 30); }
            else if (!held && zooming) { zooming = false; Opt.write("fov", zoomSaved); }
        }).onDisable = () -> { if (zooming) { zooming = false; Opt.write("fov", zoomSaved); } };
        tick("Auto Respawn", "Gameplay", () -> {
            Minecraft mc = mc();
            if (mc.player != null && mc.player.isDeadOrDying()) mc.player.respawn();
        });

        tick("Dynamic Render Distance", "Utility", () -> {
            if (FrameStats.total % 60 != 0 || mc().level == null) return;
            int f = FrameStats.fps;
            if (f > 0 && f < 110 && drd > 3) { drd--; Opt.quick("renderDistance", "" + drd); }
            else if (f > 190 && drd < 12) { drd++; Opt.quick("renderDistance", "" + drd); }
        });
        tick("Unfocused FPS Saver", "Utility", () -> {
            boolean active = mc().isWindowActive();
            if (!active && !unf) { unf = true; unfSaved = Opt.read("framerateLimit"); Opt.write("framerateLimit", 15); }
            else if (active && unf) { unf = false; Opt.write("framerateLimit", unfSaved); }
        });
        tick("AFK FPS Saver", "Utility", () -> {
            Minecraft mc = mc(); Player p = mc.player; if (p == null) return;
            boolean moved = Math.abs(p.getX() - lx) + Math.abs(p.getY() - ly) + Math.abs(p.getZ() - lz) + Math.abs(p.getYRot() - lyaw) > 0.01;
            lx = p.getX(); ly = p.getY(); lz = p.getZ(); lyaw = p.getYRot();
            if (moved) idle = 0; else idle++;
            if (idle > 3000 && !afk) { afk = true; afkSaved = Opt.read("framerateLimit"); Opt.write("framerateLimit", 20); }
            else if (idle == 0 && afk) { afk = false; Opt.write("framerateLimit", afkSaved); }
        });
        tick("RAM Cleaner", "Utility", () -> {
            if (FrameStats.total % 600 != 0) return;
            Runtime r = Runtime.getRuntime();
            if ((double) (r.totalMemory() - r.freeMemory()) / r.maxMemory() > 0.85) System.gc();
        });

        hud("Watermark", () -> null);
        hud("FPS", () -> FrameStats.fps + " FPS");
        hud("FPS 1% Low", () -> "1% Low " + FrameStats.low1());
        hud("Frame Time", () -> String.format("%.1f ms", FrameStats.frameMs()));
        hud("FPS Min/Max", () -> "Min " + (FrameStats.min == Integer.MAX_VALUE ? 0 : FrameStats.min) + " / Max " + FrameStats.max);
        hud("Total Frames", () -> "Frames " + FrameStats.total);
        hud("CPS", () -> "CPS " + Hud.cps(0) + " | " + Hud.cps(1));
        hud("Coordinates", () -> { Player p = mc().player; return p == null ? null : String.format("XYZ %.1f %.1f %.1f", p.getX(), p.getY(), p.getZ()); });
        hud("Nether Coords", () -> { Player p = mc().player; return p == null ? null : String.format("Nether %.0f %.0f", p.getX() / 8, p.getZ() / 8); });
        hud("Chunk Pos", () -> { Player p = mc().player; return p == null ? null : "Chunk " + ((int) Math.floor(p.getX()) >> 4) + " " + ((int) Math.floor(p.getZ()) >> 4); });
        hud("Direction", () -> { Player p = mc().player; if (p == null) return null;
            String[] d = {"South", "West", "North", "East"}; return "Facing " + d[((int) Math.floor(p.getYRot() * 4 / 360 + 0.5)) & 3]; });
        hud("Yaw/Pitch", () -> { Player p = mc().player; return p == null ? null : String.format("Yaw %.0f Pitch %.0f", p.getYRot(), p.getXRot()); });
        hud("Ping", () -> { try { var c = mc().getConnection(); var i = c.getPlayerInfo(mc().player.getUUID()); return "Ping " + i.getLatency() + " ms"; } catch (Throwable t) { return null; } });
        hud("Speed", () -> { Player p = mc().player; if (p == null) return null; var v = p.getDeltaMovement();
            return String.format("Speed %.1f b/s", Math.sqrt(v.x * v.x + v.z * v.z) * 20); });
        hud("Health", () -> { Player p = mc().player; return p == null ? null : String.format("HP %.1f", p.getHealth()); });
        hud("Hunger", () -> { Player p = mc().player; return p == null ? null : "Food " + p.getFoodData().getFoodLevel(); });
        hud("Saturation", () -> { Player p = mc().player; return p == null ? null : String.format("Sat %.1f", p.getFoodData().getSaturationLevel()); });
        hud("Air", () -> { Player p = mc().player; return p == null ? null : "Air " + p.getAirSupply(); });
        hud("XP Level", () -> { Player p = mc().player; return p == null ? null : "XP " + p.experienceLevel; });
        hud("Held Item Count", () -> { Player p = mc().player; return p == null ? null : "Held x" + p.getMainHandItem().getCount(); });
        hud("Armor Durability", () -> { Player p = mc().player; if (p == null) return null; StringBuilder sb = new StringBuilder();
            EquipmentSlot[] s = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] n = {"Helm", "Chest", "Legs", "Boots"};
            for (int i = 0; i < 4; i++) { var st = p.getItemBySlot(s[i]); if (st.isEmpty() || st.getMaxDamage() == 0) continue;
                if (sb.length() > 0) sb.append('\n'); sb.append(n[i]).append(' ').append(st.getMaxDamage() - st.getDamageValue()).append('/').append(st.getMaxDamage()); }
            return sb.length() == 0 ? null : sb.toString(); });
        hud("Memory", () -> { Runtime r = Runtime.getRuntime(); return "RAM " + ((r.totalMemory() - r.freeMemory()) >> 20) + "/" + (r.maxMemory() >> 20) + " MB"; });
        hud("Allocated RAM", () -> "Alloc " + (Runtime.getRuntime().totalMemory() >> 20) + " MB");
        hud("CPU Cores", () -> "CPU " + Runtime.getRuntime().availableProcessors() + " cores");
        hud("Java Version", () -> "Java " + System.getProperty("java.version"));
        hud("Clock", () -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        hud("Date", () -> LocalDate.now().toString());
        hud("Session Time", () -> { long s = (System.currentTimeMillis() - START) / 1000; return String.format("Session %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60); });
        hud("Day Counter", () -> mc().level == null ? null : "Day " + (Refl.dayTime() / 24000L));
        hud("World Time", () -> mc().level == null ? null : "Time " + (Refl.dayTime() % 24000L));
        hud("Keystrokes", () -> null);
    }

    static final Set<String> DEFAULTS = Set.of("FPS Cap Unlimited", "VSync Off", "Render Distance 8", "Simulation Distance 6",
        "Entity Distance 50%", "Particles Minimal", "Clouds Off", "Entity Shadows Off", "Graphics Fast", "Mipmaps 0",
        "Biome Blend Off", "Zoom (hold C)", "Custom Home Screen");

    public static void load() {
        Properties p = new Properties();
        boolean first = !Files.exists(CFG);
        if (!first) try (InputStream in = Files.newInputStream(CFG)) { p.load(in); } catch (IOException e) { SLClient.warn("" + e); }
        for (Feature f : new ArrayList<>(ALL)) {
            boolean v = first ? DEFAULTS.contains(f.name) : Boolean.parseBoolean(p.getProperty(f.name, "false"));
            if (v) f.set(true);
        }
        if (first) save();
    }
    public static void save() {
        Properties p = new Properties();
        for (Feature f : ALL) p.setProperty(f.name, "" + f.on);
        try (OutputStream out = Files.newOutputStream(CFG)) { p.store(out, "SL Clint - A optimization mod made by SOLO"); } catch (IOException e) { SLClient.warn("" + e); }
    }
    public static void tickAll() { for (Feature f : ALL) if (f.on && f.onTick != null) try { f.onTick.run(); } catch (Throwable t) { SLClient.warn(f.name + " " + t); } }
}
