package com.zenith;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Hud {
    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Freecam.updateLook();

        Module hud = ModuleManager.get("HUD");
        if (hud == null || !hud.enabled || mc.options.hudHidden) return;

        ctx.drawText(mc.textRenderer, "Zenith", 6, 6, 0xFF9D7CFF, true);

        List<Module> on = new ArrayList<>();
        for (Module m : ModuleManager.modules) if (m.enabled && m != hud) on.add(m);
        on.sort(Comparator.comparingInt((Module m) -> -mc.textRenderer.getWidth(m.name)));

        int w = ctx.getScaledWindowWidth();
        int y = 4;
        for (Module m : on) {
            int tw = mc.textRenderer.getWidth(m.name);
            ctx.fill(w - tw - 8, y - 1, w - 2, y + 10, 0x90101018);
            ctx.fill(w - 2, y - 1, w, y + 10, 0xFF9D7CFF);
            ctx.drawText(mc.textRenderer, m.name, w - tw - 5, y + 1, 0xFFFFFFFF, false);
            y += 11;
        }
    }
}
