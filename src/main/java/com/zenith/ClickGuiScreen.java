package com.zenith;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int W = 130, HEAD = 20, ROW = 16;
    private static final int ACCENT = 0xFF7C5CFF;

    private static class Panel {
        final Category cat;
        int x, y;
        boolean open = true, dragging;
        int dx, dy;
        final List<Module> mods = new ArrayList<>();

        Panel(Category cat, int x, int y) {
            this.cat = cat;
            this.x = x;
            this.y = y;
        }
    }

    private static List<Panel> panels;

    public ClickGuiScreen() {
        super(Text.literal("Zenith"));
        if (panels == null) {
            panels = new ArrayList<>();
            int i = 0;
            for (Category c : Category.values()) {
                Panel p = new Panel(c, 20 + i * (W + 10), 30);
                for (Module m : ModuleManager.modules) if (m.category == c) p.mods.add(m);
                if (!p.mods.isEmpty()) {
                    panels.add(p);
                    i++;
                }
            }
        }
    }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        for (Panel p : panels) {
            if (p.dragging) {
                p.x = mouseX - p.dx;
                p.y = mouseY - p.dy;
            }
            int bodyH = p.open ? p.mods.size() * ROW + 4 : 0;
            ctx.fill(p.x - 1, p.y - 1, p.x + W + 1, p.y + HEAD + bodyH + 1, 0xFF0C0B14);
            ctx.fill(p.x, p.y, p.x + W, p.y + HEAD, 0xFF1E1B33);
            ctx.fill(p.x, p.y + HEAD - 2, p.x + W, p.y + HEAD, ACCENT);
            ctx.drawText(textRenderer, p.cat.title, p.x + 8, p.y + 6, 0xFFFFFFFF, true);
            ctx.drawText(textRenderer, p.open ? "-" : "+", p.x + W - 12, p.y + 6, 0xFFAAAAAA, false);

            if (!p.open) continue;
            ctx.fill(p.x, p.y + HEAD, p.x + W, p.y + HEAD + bodyH, 0xF0151322);
            for (int i = 0; i < p.mods.size(); i++) {
                Module m = p.mods.get(i);
                int ry = p.y + HEAD + 2 + i * ROW;
                boolean hover = mouseX >= p.x && mouseX < p.x + W && mouseY >= ry && mouseY < ry + ROW;
                int bg = m.enabled ? ACCENT : (hover ? 0xFF2A2748 : 0x00000000);
                if (bg != 0) ctx.fill(p.x + 3, ry, p.x + W - 3, ry + ROW - 1, bg);
                ctx.drawText(textRenderer, m.name, p.x + 8, ry + 4, m.enabled ? 0xFFFFFFFF : 0xFFC8C8D8, false);
                if (m.valueName != null) {
                    String v = String.format("%.1f", m.value);
                    ctx.drawText(textRenderer, v, p.x + W - 8 - textRenderer.getWidth(v), ry + 4,
                            m.enabled ? 0xFFE8E0FF : 0xFF77779A, false);
                }
            }
        }

        String hint = "Sol tık: aç/kapat  |  Tekerlek: ayar  |  Başlık sağ tık: katla  |  Sağ Shift: kapat";
        ctx.drawText(textRenderer, hint, width / 2 - textRenderer.getWidth(hint) / 2, height - 14, 0xFF9A9ABB, true);
    }

    private Module rowAt(double mx, double my) {
        for (int pi = panels.size() - 1; pi >= 0; pi--) {
            Panel p = panels.get(pi);
            if (!p.open || mx < p.x || mx >= p.x + W) continue;
            for (int i = 0; i < p.mods.size(); i++) {
                int ry = p.y + HEAD + 2 + i * ROW;
                if (my >= ry && my < ry + ROW) return p.mods.get(i);
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int button = click.button();
        for (int pi = panels.size() - 1; pi >= 0; pi--) {
            Panel p = panels.get(pi);
            if (mx >= p.x && mx < p.x + W && my >= p.y && my < p.y + HEAD) {
                if (button == 0) {
                    p.dragging = true;
                    p.dx = (int) mx - p.x;
                    p.dy = (int) my - p.y;
                    panels.remove(pi);
                    panels.add(p);
                } else if (button == 1) {
                    p.open = !p.open;
                }
                return true;
            }
        }
        Module m = rowAt(mx, my);
        if (m != null && button == 0) {
            m.toggle();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        for (Panel p : panels) p.dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        Module m = rowAt(mx, my);
        if (m != null && m.valueName != null) {
            m.adjust(v > 0 ? 1 : -1);
            return true;
        }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }
}
