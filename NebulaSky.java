package dev.prism;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/**
 * Animated nebula skybox. Two sphere layers (a nebula and translucent wisps/stars)
 * rotate at different speeds in different directions, and the wisps slowly pulse.
 * Drawn after terrain so terrain always covers it correctly.
 */
public class NebulaSky {
    private static final Identifier NEBULA = Identifier.of("prismclient", "textures/sky/nebula.png");
    private static final Identifier WISPS = Identifier.of("prismclient", "textures/sky/wisps.png");
    private static final int SEG_X = 64;
    private static final int SEG_Y = 32;
    private static final long START = System.nanoTime();

    public static void init() {
        WorldRenderEvents.BEFORE_ENTITIES.register(NebulaSky::render);
    }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!PrismConfig.nebula || mc.world == null) return;
        if (mc.world.getRegistryKey() != World.OVERWORLD) return;

        float t = (System.nanoTime() - START) / 1.0e9f * PrismConfig.speed();
        float radius = Math.max(64f, mc.options.getClampedViewDistance() * 48f);
        Matrix4f base = ctx.positionMatrix();

        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f m1 = new Matrix4f(base).rotateY(t * 0.020f).rotateX(0.35f);
        layer(NEBULA, m1, radius, 1.0f);

        float pulse = 0.60f + 0.30f * (float) Math.sin(t * 0.45f);
        Matrix4f m2 = new Matrix4f(base).rotateY(-t * 0.035f).rotateZ(0.6f).rotateX(t * 0.008f);
        layer(WISPS, m2, radius * 0.98f, pulse);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void layer(Identifier tex, Matrix4f m, float r, float alpha) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, tex);
        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        int a = Math.max(0, Math.min(255, (int) (alpha * 255f)));

        for (int iy = 0; iy < SEG_Y; iy++) {
            double lat0 = Math.PI * (0.5 - (double) iy / SEG_Y);
            double lat1 = Math.PI * (0.5 - (double) (iy + 1) / SEG_Y);
            float v0 = (float) iy / SEG_Y;
            float v1 = (float) (iy + 1) / SEG_Y;
            for (int ix = 0; ix < SEG_X; ix++) {
                double lon0 = 2.0 * Math.PI * ix / SEG_X;
                double lon1 = 2.0 * Math.PI * (ix + 1) / SEG_X;
                float u0 = (float) ix / SEG_X;
                float u1 = (float) (ix + 1) / SEG_X;
                vert(b, m, r, lat0, lon0, u0, v0, a);
                vert(b, m, r, lat1, lon0, u0, v1, a);
                vert(b, m, r, lat1, lon1, u1, v1, a);
                vert(b, m, r, lat0, lon1, u1, v0, a);
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    private static void vert(BufferBuilder b, Matrix4f m, float r, double lat, double lon, float u, float v, int a) {
        float x = (float) (r * Math.cos(lat) * Math.sin(lon));
        float y = (float) (r * Math.sin(lat));
        float z = (float) (r * Math.cos(lat) * Math.cos(lon));
        b.vertex(m, x, y, z).texture(u, v).color(255, 255, 255, a);
    }
}
