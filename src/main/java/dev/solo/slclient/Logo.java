package dev.solo.slclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class Logo {
    static final Identifier TEX = Identifier.fromNamespaceAndPath("slclient", "textures/gui/logo.png");
    static boolean warned;
    static void draw(GuiGraphicsExtractor g, int x, int y, int size) {
        try { g.blit(RenderPipelines.GUI_TEXTURED, TEX, x, y, 0f, 0f, size, size, 256, 256, 256, 256); }
        catch (Throwable t) { if (!warned) { warned = true; SLClient.warn("logo draw failed: " + t); } }
    }
}
