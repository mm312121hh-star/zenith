package com.zenith;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static Module get(String name) {
        for (Module m : modules) if (m.name.equalsIgnoreCase(name)) return m;
        return null;
    }

    public static boolean freecamActive() {
        Module m = get("Freecam");
        return m != null && m.enabled;
    }

    public static void tick() {
        for (Module m : modules) {
            if (m.enabled) {
                try {
                    m.onTick();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void disableAll() {
        for (Module m : modules) {
            if (m.enabled && !m.name.equals("HUD")) m.setEnabled(false);
        }
    }

    public static void init() {
        // ---------------- MOVEMENT ----------------
        modules.add(new Module("Fly", Category.MOVEMENT) {
            { setting("Speed", 2.0, 0.5, 10.0, 0.5); }

            @Override public void onTick() {
                var p = mc.player;
                double yaw = Math.toRadians(p.getYaw());
                int f = fwd(), s = side();
                double dx = -Math.sin(yaw) * f + Math.cos(yaw) * s;
                double dz = Math.cos(yaw) * f + Math.sin(yaw) * s;
                double len = Math.sqrt(dx * dx + dz * dz);
                double sp = value * 0.25;
                if (len > 0) { dx = dx / len * sp; dz = dz / len * sp; }
                p.setVelocity(dx, up() * sp, dz);
                p.fallDistance = 0;
            }

        });

        modules.add(new Module("Speed", Category.MOVEMENT) {
            { setting("Speed", 1.5, 0.5, 5.0, 0.1); }

            @Override public void onTick() {
                var p = mc.player;
                float f = fwd(), s = side();
                if (f == 0 && s == 0) return;
                double yaw = Math.toRadians(p.getYaw());
                double dx = -Math.sin(yaw) * f + Math.cos(yaw) * s;
                double dz = Math.cos(yaw) * f + Math.sin(yaw) * s;
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len == 0) return;
                double sp = 0.2 * value;
                p.setVelocity(dx / len * sp, p.getVelocity().y, dz / len * sp);
            }
        });

        modules.add(new Module("Sprint", Category.MOVEMENT) {
            @Override public void onTick() {
                var p = mc.player;
                if (fwd() > 0 && !p.horizontalCollision && !p.isSneaking()) p.setSprinting(true);
            }
        });

        modules.add(new Module("Step", Category.MOVEMENT) {
            { setting("Height", 2.0, 1.0, 5.0, 0.5); }

            @Override public void onTick() {
                var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
                if (attr != null) attr.setBaseValue(value);
            }

            @Override public void onDisable() {
                if (mc.player == null) return;
                var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
                if (attr != null) attr.setBaseValue(0.6);
            }
        });

        modules.add(new Module("Spider", Category.MOVEMENT) {
            @Override public void onTick() {
                var p = mc.player;
                if (p.horizontalCollision) {
                    var v = p.getVelocity();
                    p.setVelocity(v.x, 0.2, v.z);
                }
            }
        });

        modules.add(new Module("No Fall", Category.MOVEMENT) {
            @Override public void onTick() {
                var p = mc.player;
                if (p.fallDistance > 2 && mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(
                            new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
                }
            }
        });

        // ---------------- RENDER ----------------
        modules.add(new Module("ESP", Category.RENDER) {
            @Override public void onTick() {
                for (Entity e : mc.world.getEntities()) {
                    if (e instanceof LivingEntity && e != mc.player) e.setGlowing(true);
                }
            }

            @Override public void onDisable() {
                if (mc.world == null) return;
                for (Entity e : mc.world.getEntities()) {
                    if (e instanceof LivingEntity && e != mc.player) e.setGlowing(false);
                }
            }
        });

        modules.add(new Module("Item ESP", Category.RENDER) {
            @Override public void onTick() {
                for (Entity e : mc.world.getEntities()) if (e instanceof ItemEntity) e.setGlowing(true);
            }

            @Override public void onDisable() {
                if (mc.world == null) return;
                for (Entity e : mc.world.getEntities()) if (e instanceof ItemEntity) e.setGlowing(false);
            }
        });

        modules.add(new Module("Fullbright", Category.RENDER) {
            @Override public void onTick() {
                var eff = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
                if (eff == null || eff.getDuration() < 400) {
                    mc.player.addStatusEffect(
                            new StatusEffectInstance(StatusEffects.NIGHT_VISION, 16000, 0, false, false, false));
                }
            }

            @Override public void onDisable() {
                if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        });

        modules.add(new Freecam());

        // ---------------- COMBAT ----------------
        modules.add(new Module("Kill Aura", Category.COMBAT) {
            { setting("Range", 4.0, 2.0, 6.0, 0.1); }

            @Override public void onTick() {
                var p = mc.player;
                if (p.getAttackCooldownProgress(0.5f) < 1.0f) return;
                PlayerEntity best = null;
                double bd = value * value;
                for (PlayerEntity t : mc.world.getPlayers()) {
                    if (t == p || !t.isAlive() || t.isSpectator()) continue;
                    double d = p.squaredDistanceTo(t);
                    if (d < bd) {
                        bd = d;
                        best = t;
                    }
                }
                if (best != null) {
                    mc.interactionManager.attackEntity(p, best);
                    p.swingHand(Hand.MAIN_HAND);
                }
            }
        });

        // ---------------- CLIENT ----------------
        Module hud = new Module("HUD", Category.CLIENT) {};
        hud.enabled = true;
        modules.add(hud);
    }
}
