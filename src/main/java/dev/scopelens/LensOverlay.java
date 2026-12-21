package dev.scopelens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.joml.Matrix4f;

/**
 * Рисует поверх линзы прицела: тень-полумесяц, виньетку и цветную кайму.
 * Центр линзы считается центром экрана (в TaCZ при прицеливании прицел стоит по центру).
 */
public final class LensOverlay {
    private static final int SEGMENTS = 96;

    private LensOverlay() {}

    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!Config.ENABLED.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        float aim = Config.DEBUG_ALWAYS_ON.get() ? 1f : TaczBridge.aimProgress(mc, player, partial);
        float fade = Mth.clamp((aim - 0.6f) / 0.4f, 0f, 1f);
        if (fade <= 0f) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int w = g.guiWidth();
        int h = g.guiHeight();
        float radius = Config.LENS_RADIUS.get().floatValue() * h;
        float cx = w / 2f + Config.LENS_OFFSET_X.get().floatValue() * h;
        float cy = h / 2f + Config.LENS_OFFSET_Y.get().floatValue() * h;

        float dx = EyeTracker.getX(partial);
        float dy = EyeTracker.getY(partial);

        Matrix4f m = g.pose().last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        // 1. Виньетка: плавное затемнение к краю
        float vig = Config.VIGNETTE_STRENGTH.get().floatValue() * fade;
        if (vig > 0f) {
            float width = Config.VIGNETTE_WIDTH.get().floatValue();
            float r0 = radius * (1f - width);
            float rMid = radius * (1f - width * 0.45f);
            ring(m, cx, cy, r0, 0f, rMid, vig * 0.25f, 0f, 0f, 0f);
            ring(m, cx, cy, rMid, vig * 0.25f, radius, vig, 0f, 0f, 0f);
        }

        // 2. Цветная кайма по краю (упрощённая имитация хроматической аберрации)
        float ca = Config.CA_STRENGTH.get().floatValue() * fade;
        if (ca > 0f) {
            band(m, cx, cy, radius * 0.955f, radius * 0.035f, ca * 0.55f, 0.15f, 0.45f, 1.0f);
            band(m, cx, cy, radius * 0.985f, radius * 0.030f, ca * 0.55f, 1.0f, 0.45f, 0.10f);
        }

        // 3. Тень-полумесяц от смещения глаза
        float shadow = Config.SHADOW_STRENGTH.get().floatValue() * fade;
        if (shadow > 0f) {
            crescent(m, cx, cy, radius, dx, dy, Config.SHADOW_FEATHER.get().floatValue(), shadow);
        }

        // Отладочное кольцо
        if (Config.DEBUG_OUTLINE.get()) {
            band(m, cx, cy, radius, 1.5f, 0.9f, 1f, 1f, 1f);
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /** Кольцо с плавным переходом прозрачности от rIn к rOut. */
    private static void ring(Matrix4f m, float cx, float cy,
                             float rIn, float aIn, float rOut, float aOut,
                             float r, float g, float b) {
        BufferBuilder bb = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = i * 2.0 * Math.PI / SEGMENTS;
            float c = (float) Math.cos(a);
            float s = (float) Math.sin(a);
            bb.addVertex(m, cx + c * rIn, cy + s * rIn, 0f).setColor(r, g, b, aIn);
            bb.addVertex(m, cx + c * rOut, cy + s * rOut, 0f).setColor(r, g, b, aOut);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    /** Мягкая полоса вокруг радиуса rCenter. */
    private static void band(Matrix4f m, float cx, float cy,
                             float rCenter, float halfWidth, float alpha,
                             float r, float g, float b) {
        ring(m, cx, cy, rCenter - halfWidth, 0f, rCenter, alpha, r, g, b);
        ring(m, cx, cy, rCenter, alpha, rCenter + halfWidth, 0f, r, g, b);
    }

    /**
     * Полумесяц: часть круга линзы, не попавшая в «смещённый» круг того же радиуса.
     * dx, dy измеряются в радиусах линзы.
     */
    private static void crescent(Matrix4f m, float cx, float cy, float radius,
                                 float dx, float dy, float feather, float alpha) {
        float d2 = dx * dx + dy * dy;
        BufferBuilder bb = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = i * 2.0 * Math.PI / SEGMENTS;
            float c = (float) Math.cos(a);
            float s = (float) Math.sin(a);

            // расстояние от центра линзы до дальнего края смещённого круга вдоль луча (c, s)
            float b2 = c * dx + s * dy;
            float t = b2 + (float) Math.sqrt(Math.max(0f, b2 * b2 - d2 + 1f));

            float inner = Mth.clamp(t - feather, 0f, 1f);
            float outerAlpha = alpha;
            if (t > 1f) {
                outerAlpha = alpha * Mth.clamp(1f - (t - 1f) / feather, 0f, 1f);
            }

            bb.addVertex(m, cx + c * inner * radius, cy + s * inner * radius, 0f).setColor(0f, 0f, 0f, 0f);
            bb.addVertex(m, cx + c * radius, cy + s * radius, 0f).setColor(0f, 0f, 0f, outerAlpha);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }
}
