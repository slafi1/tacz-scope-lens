package dev.scopelens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Имитация смещения глаза относительно оптической оси.
 * Резкий поворот мыши «толкает» глаз, пружина возвращает его в центр,
 * плюс лёгкое дыхание. Значения измеряются в радиусах линзы.
 */
public final class EyeTracker {
    private static final float SPRING = 0.12f;
    private static final float DAMPING = 0.78f;

    private static float x, y, vx, vy, prevX, prevY;
    private static float lastYaw, lastPitch;
    private static boolean initialised;
    private static long ticks;

    private EyeTracker() {}

    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            initialised = false;
            x = y = vx = vy = prevX = prevY = 0f;
            return;
        }

        ticks++;
        prevX = x;
        prevY = y;

        float yaw = player.getYRot();
        float pitch = player.getXRot();
        if (!initialised) {
            lastYaw = yaw;
            lastPitch = pitch;
            initialised = true;
        }
        float dYaw = Mth.wrapDegrees(yaw - lastYaw);
        float dPitch = pitch - lastPitch;
        lastYaw = yaw;
        lastPitch = pitch;

        float sens = Config.SWAY_SENSITIVITY.get().floatValue();
        float drift = Config.IDLE_DRIFT.get().floatValue();
        float max = Config.MAX_SHIFT.get().floatValue();

        // толчок от поворота камеры
        vx += -dYaw * sens * 0.02f;
        vy += -dPitch * sens * 0.02f;

        // «дыхание»
        vx += (float) Math.sin(ticks * 0.13) * drift * 0.01f;
        vy += (float) Math.cos(ticks * 0.09) * drift * 0.01f;

        // пружина и затухание
        vx += -SPRING * x;
        vy += -SPRING * y;
        vx *= DAMPING;
        vy *= DAMPING;
        x += vx;
        y += vy;

        // ограничение длины вектора
        float len = (float) Math.sqrt(x * x + y * y);
        if (len > max) {
            float k = max / len;
            x *= k;
            y *= k;
            vx *= 0.5f;
            vy *= 0.5f;
        }
    }

    public static float getX(float partial) {
        return Mth.lerp(partial, prevX, x);
    }

    public static float getY(float partial) {
        return Mth.lerp(partial, prevY, y);
    }
}
