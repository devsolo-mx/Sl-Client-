package dev.solo.slclient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

final class HudExtra {
    static final DateTimeFormatter T12 = DateTimeFormatter.ofPattern("hh:mm a");
    static Player p() { return Minecraft.getInstance().player; }

    static void init() {
        Features.hud("Time 12h", () -> LocalTime.now().format(T12));
        Features.hud("Average FPS", () -> {
            long s = Math.max(1, (System.currentTimeMillis() - Features.START) / 1000);
            return "Avg FPS " + (FrameStats.total / s);
        });
        Features.hud("GUI Size", () -> {
            var w = Minecraft.getInstance().getWindow();
            return "GUI " + w.getGuiScaledWidth() + "x" + w.getGuiScaledHeight();
        });
        Features.hud("Block XYZ", () -> { Player p = p(); return p == null ? null :
            "Block " + (int) Math.floor(p.getX()) + " " + (int) Math.floor(p.getY()) + " " + (int) Math.floor(p.getZ()); });
        Features.hud("Speed km/h", () -> { Player p = p(); if (p == null) return null; var v = p.getDeltaMovement();
            return String.format("%.1f km/h", Math.sqrt(v.x * v.x + v.z * v.z) * 72); });
        Features.hud("Vertical Speed", () -> { Player p = p(); if (p == null) return null;
            return String.format("Vert %.1f b/s", p.getDeltaMovement().y * 20); });
        Features.hud("Fall Distance", () -> { Player p = p(); if (p == null) return null;
            Object f = Refl.any(p, "fallDistance", "getFallDistance");
            return f instanceof Number n ? String.format("Fall %.1f", n.doubleValue()) : null; });
        Features.hud("Sprint State", () -> { Player p = p(); return p == null ? null : "Sprint " + (p.isSprinting() ? "ON" : "off"); });
        Features.hud("Sneak State", () -> { Player p = p(); return p == null ? null : "Sneak " + (p.isShiftKeyDown() ? "ON" : "off"); });
        Features.hud("Day or Night", () -> Minecraft.getInstance().level == null ? null : (Refl.dayTime() % 24000L < 12000L ? "Day" : "Night"));
        Features.hud("Held Item Name", () -> { Player p = p(); if (p == null) return null;
            var s = p.getMainHandItem(); return s.isEmpty() ? null : s.getHoverName().getString(); });
        Features.hud("Held Durability", () -> { Player p = p(); if (p == null) return null;
            var s = p.getMainHandItem(); if (s.isEmpty() || s.getMaxDamage() == 0) return null;
            return "Dur " + (s.getMaxDamage() - s.getDamageValue()) + "/" + s.getMaxDamage(); });
        Features.hud("Hotbar Slot", () -> { Player p = p(); if (p == null) return null;
            Object s = Refl.any(p.getInventory(), "getSelectedSlot", "selected");
            return s instanceof Number n ? "Slot " + (n.intValue() + 1) : null; });
    }
}
