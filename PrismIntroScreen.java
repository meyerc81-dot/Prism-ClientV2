package dev.prism;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Short animated PRISMCLIENT intro shown once, right before the title screen. */
public class PrismIntroScreen extends Screen {
    private static final String TEXT = "PRISMCLIENT";
    private static final long DURATION = 3800;
    private static final long FADE_OUT = 500;

    private final Screen next;
    private long start = -1;

    public PrismIntroScreen(Screen next) {
        super(Text.literal("Prism"));
        this.next = next;
    }

    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        if (start < 0) start = now;
        long el = now - start;

        ctx.fillGradient(0, 0, this.width, this.height, 0xFF07031A, 0xFF1E0A3C);

        float scale = 4.0f;
        int letterGap = 3;
        int totalW = 0;
        for (int i = 0; i < TEXT.length(); i++) {
            totalW += (int) (this.textRenderer.getWidth(String.valueOf(TEXT.charAt(i))) * scale) + letterGap;
        }
        totalW -= letterGap;

        int x = (this.width - totalW) / 2;
        int baseY = this.height / 2 - (int) (4 * scale);

        for (int i = 0; i < TEXT.length(); i++) {
            String c = String.valueOf(TEXT.charAt(i));
            long appear = 350L + i * 170L;
            float p = ease((el - appear) / 450f);
            int cw = (int) (this.textRenderer.getWidth(c) * scale);
            if (p > 0.02f) {
                int alpha = Math.max(8, (int) (p * 255));
                int rgb = lerpColor(0xB388FF, 0xFF6FD8, (float) i / (TEXT.length() - 1));
                float yOff = (1f - p) * 14f;

                // soft glow behind the letter
                ctx.getMatrices().push();
                ctx.getMatrices().translate(x - 1, baseY + yOff + 1, 0);
                ctx.getMatrices().scale(scale, scale, 1f);
                ctx.drawText(this.textRenderer, c, 0, 0, ((alpha / 3) << 24) | rgb, false);
                ctx.getMatrices().pop();

                ctx.getMatrices().push();
                ctx.getMatrices().translate(x, baseY + yOff, 0);
                ctx.getMatrices().scale(scale, scale, 1f);
                ctx.drawText(this.textRenderer, c, 0, 0, (alpha << 24) | rgb, false);
                ctx.getMatrices().pop();
            }
            x += cw + letterGap;
        }

        // underline sweeps out from the center
        float lineP = ease((el - 2300f) / 700f);
        int half = (int) (totalW / 2f * lineP);
        int cx = this.width / 2;
        int ly = baseY + (int) (10 * scale);
        if (half > 0) {
            ctx.fill(cx - half, ly, cx + half, ly + 2, 0xFFB388FF);
        }

        // little subtitle
        float subP = ease((el - 2700f) / 500f);
        if (subP > 0.05f) {
            String sub = "visual client";
            int sa = Math.max(8, (int) (subP * 200));
            ctx.drawCenteredTextWithShadow(this.textRenderer, sub, cx, ly + 10, (sa << 24) | 0xCDB8FF);
        }

        // fade out to black at the end
        if (el > DURATION - FADE_OUT) {
            float f = Math.min(1f, (el - (DURATION - FADE_OUT)) / (float) FADE_OUT);
            int fa = Math.max(0, Math.min(255, (int) (f * 255)));
            ctx.fill(0, 0, this.width, this.height, fa << 24);
        }

        if (el >= DURATION && this.client != null) {
            this.client.setScreen(next);
        }
    }

    private void skip() {
        start = System.currentTimeMillis() - (DURATION - 120);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        skip();
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        skip();
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
