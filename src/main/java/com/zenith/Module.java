package com.zenith;

import net.minecraft.client.MinecraftClient;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final Category category;
    public boolean enabled;

    /** Opsiyonel sayısal ayar (menüde fare tekerleği ile değişir). */
    public String valueName;
    public double value, min, max, step;

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected Module setting(String label, double def, double min, double max, double step) {
        this.valueName = label;
        this.value = def;
        this.min = min;
        this.max = max;
        this.step = step;
        return this;
    }

    public void adjust(int dir) {
        value = Math.round((value + dir * step) * 1000.0) / 1000.0;
        value = Math.max(min, Math.min(max, value));
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean e) {
        if (e == enabled) return;
        enabled = e;
        try {
            if (e) onEnable(); else onDisable();
        } catch (Throwable ignored) {
        }
    }

    protected static int fwd() {
        return (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
    }

    protected static int side() {
        return (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
    }

    protected static int up() {
        return (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
