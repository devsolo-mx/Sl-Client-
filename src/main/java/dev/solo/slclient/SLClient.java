package dev.solo.slclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SLClient implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("SL Clint");
    static boolean wasDown, applied;
    static void warn(String s) { LOG.warn(s); }

    @Override
    public void onInitializeClient() {
        Features.init();
        HudExtra.init();
        LOG.info("SL Clint loaded with {} features", Features.ALL.size());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("slclient", "hud"), Hud::render);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!applied && mc.options != null) { applied = true; Features.load(); }
            Object scr = Refl.screen();
            boolean down = GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown && scr == null) mc.setScreenAndShow(new SLScreen());
            wasDown = down;
            if (scr != null && scr.getClass().getSimpleName().equals("TitleScreen")) {
                Feature f = Features.BY.get("Custom Home Screen");
                if (f != null && f.on) mc.setScreenAndShow(new SLTitleScreen());
            }
            Features.tickAll();
        });
    }
}
