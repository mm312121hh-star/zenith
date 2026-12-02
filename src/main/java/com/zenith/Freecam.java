package com.zenith;

import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {
    public static OtherClientPlayerEntity camera;
    private Vec3d anchor;

    public Freecam() {
        super("Freecam", Category.RENDER);
        setting("Speed", 1.0, 0.2, 5.0, 0.2);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) {
            enabled = false;
            return;
        }
        anchor = mc.player.getPos();
        camera = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
        camera.setPosition(anchor.x, anchor.y, anchor.z);
        camera.setYaw(mc.player.getYaw());
        camera.setPitch(mc.player.getPitch());
        camera.headYaw = mc.player.getYaw();
        mc.setCameraEntity(camera);
    }

    @Override
    public void onDisable() {
        if (mc.player != null) mc.setCameraEntity(mc.player);
        camera = null;
        anchor = null;
    }

    @Override
    public void onTick() {
        if (camera == null || mc.player == null) return;

        // Gerçek oyuncu olduğu yerde dursun
        mc.player.setVelocity(0, 0, 0);
        mc.player.setPosition(anchor.x, anchor.y, anchor.z);

        double yaw = Math.toRadians(mc.player.getYaw());
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        int f = fwd(), s = side(), u = up();

        double sp = value * 0.8;
        double dx = (-sin * f + cos * s) * sp;
        double dz = (cos * f + sin * s) * sp;
        double dy = u * sp;

        camera.prevX = camera.getX();
        camera.prevY = camera.getY();
        camera.prevZ = camera.getZ();
        camera.setPosition(camera.getX() + dx, camera.getY() + dy, camera.getZ() + dz);
    }

    /** Her karede çağrılır: bakış yönünü akıcı tutar. */
    public static void updateLook() {
        if (camera == null || mc.player == null) return;
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        camera.prevYaw = yaw;
        camera.prevPitch = pitch;
        camera.setYaw(yaw);
        camera.setPitch(pitch);
        camera.headYaw = yaw;
    }
}
