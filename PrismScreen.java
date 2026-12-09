package dev.prism;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class PrismScreen extends Screen {
    private static final int PANEL_W = 360;
    private static final int ROW_H = 22;
    private static final int ACCENT = 0xFFB388FF;
    private static final int PINK = 0xFFFF6FD8;

    private static class Row {
        final String label;
        final BooleanSupplier state;     // null for "cycle" rows
        final Supplier<String> value;    // null for toggle rows
        final Runnable click;
        float anim;
        int x, y, w;

        Row(String label, BooleanSupplier state, Supplier<String> value, Runnable click) {
            this.label = label;
            this.state = state;
            this.value = value;
            this.click = click;
            this.anim = (state != null && state.getAsBoolean()) ? 1f : 0f;
        }

        boolean hit(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + ROW_H - 2;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private int px, py, ph;
    private int doneX, doneY, doneW = 120, doneH = 18;
    private long opened = -1;

    public PrismScreen() {
        super(Text.literal("Prism Client"));
    }

    private Row toggle(String label, BooleanSupplier get, Runnable flip) {
        return new Row(label, get, null, flip);
    }

    @Override
    protected void init() {
        rows.clear();
        int colW = (PANEL_W - 30) / 2;
        px = (this.width - PANEL_W) / 2;
        ph = 60 + 6 * ROW_H + 40;
        py = (this.height - ph) / 2;

        int lx = px + 10;
        int rx = px + PANEL_W / 2 + 5;
        int y0 = py + 62;

        Row[] left = {
                toggle("HUD", () -> PrismConfig.hud, () -> PrismConfig.hud = !PrismConfig.hud),
                toggle("FPS", () -> PrismConfig.fps, () -> PrismConfig.fps = !PrismConfig.fps),
                toggle("CPS", () -> PrismConfig.cps, () -> PrismConfig.cps = !PrismConfig.cps),
                toggle("Coordinates", () -> PrismConfig.coords, () -> PrismConfig.coords = !PrismConfig.coords),
                toggle("Keystrokes", () -> PrismConfig.keystrokes, () -> PrismConfig.keystrokes = !PrismConfig.keystrokes),
                toggle("Clock", () -> PrismConfig.clock, () -> PrismConfig.clock = !PrismConfig.clock),
        };
        Row[] right = {
                toggle("Nebula Sky", () -> PrismConfig.nebula, () -> PrismConfig.nebula = !PrismConfig.nebula),
                new Row("Sky Speed", null, () -> PrismConfig.SPEED_NAMES[PrismConfig.speedIdx], PrismConfig::nextSpeed),
                toggle("Sky Tint", () -> PrismConfig.customSky, () -> PrismConfig.customSky = !PrismConfig.customSky),
                new Row("Tint Color", null, () -> PrismConfig.SKY_NAMES[PrismConfig.skyPreset], PrismConfig::nextSky),
        };
        for (int i = 0; i < left.length; i++) {
            left[i].x = lx;
            left[i].y = y0 + i * ROW_H;
            left[i].w = colW;
            rows.add(left[i]);
        }
        for (int i = 0; i < right.length; i++) {
            right[i].x = rx;
            right[i].y = y0 + i * ROW_H;
            right[i].w = colW;
            rows.add(right[i]);
        }

        doneX = px + (PANEL_W - doneW) / 2;
        doneY = py + ph - 28;
    }

    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        if (opened < 0) opened = System.currentTimeMillis();

        // panel
        ctx.fill(px - 1, py - 1, px + PANEL_W + 1, py + ph + 1, 0xFF3A2A66);
        ctx.fill(px, py, px + PANEL_W, py + ph, 0xF0100A1E);
        ctx.fillGradient(px, py, px + PANEL_W, py + 40, 0xFF2A1458, 0xF0100A1E);
        ctx.fill(px, py, px + PANEL_W / 2, py + 2, ACCENT);
        ctx.fill(px + PANEL_W / 2, py, px + PANEL_W, py + 2, PINK);

        // title
        ctx.getMatrices().push();
        ctx.getMatrices().translate(px + 12, py + 11, 0);
        ctx.getMatrices().scale(1.6f, 1.6f, 1f);
        ctx.drawText(this.textRenderer, "PRISM", 0, 0, ACCENT, true);
        ctx.drawText(this.textRenderer, "CLIENT", this.textRenderer.getWidth("PRISM") + 2, 0, 0xFFFFFFFF, true);
        ctx.getMatrices().pop();
        ctx.drawText(this.textRenderer, "v1.0  |  press L to open", px + PANEL_W - 12 - this.textRenderer.getWidth("v1.0  |  press L to open"), py + 16, 0xFF8F82B8, false);

        // section headers
        ctx.drawText(this.textRenderer, "HUD", px + 12, py + 46, ACCENT, false);
        ctx.fill(px + 12 + this.textRenderer.getWidth("HUD") + 6, py + 50, px + PANEL_W / 2 - 6, py + 51, 0xFF3A2A66);
        ctx.drawText(this.textRenderer, "SKY", px + PANEL_W / 2 + 7, py + 46, PINK, false);
        ctx.fill(px + PANEL_W / 2 + 7 + this.textRenderer.getWidth("SKY") + 6, py + 50, px + PANEL_W - 12, py + 51, 0xFF3A2A66);

        // rows
        for (Row r : rows) {
            boolean hover = r.hit(mouseX, mouseY);
            ctx.fill(r.x, r.y, r.x + r.w, r.y + ROW_H - 2, hover ? 0xFF2A1E4A : 0xFF1A1230);
            ctx.fill(r.x, r.y, r.x + 2, r.y + ROW_H - 2, hover ? PINK : 0xFF3A2A66);
            ctx.drawText(this.textRenderer, r.label, r.x + 8, r.y + 6, 0xFFFFFFFF, false);

            if (r.state != null) {
                float target = r.state.getAsBoolean() ? 1f : 0f;
                r.anim += (target - r.anim) * 0.3f;
                int tw = 26, th = 12;
                int tx = r.x + r.w - tw - 8;
                int ty = r.y + (ROW_H - 2 - th) / 2;
                ctx.fill(tx, ty, tx + tw, ty + th, lerpColor(0x3A3450, 0xB388FF, r.anim));
                int kx = tx + 2 + (int) (r.anim * (tw - 12));
                ctx.fill(kx, ty + 2, kx + 8, ty + th - 2, 0xFFFFFFFF);
            } else {
                String v = r.value.get();
                int vw = this.textRenderer.getWidth(v);
                int bx = r.x + r.w - vw - 16;
                ctx.fill(bx, r.y + 3, r.x + r.w - 6, r.y + ROW_H - 5, 0xFF3A2A66);
                ctx.drawText(this.textRenderer, v, bx + 5, r.y + 6, ACCENT, false);
            }
        }

        // done button
        boolean doneHover = mouseX >= doneX && mouseX < doneX + doneW && mouseY >= doneY && mouseY < doneY + doneH;
        ctx.fill(doneX, doneY, doneX + doneW, doneY + doneH, doneHover ? PINK : ACCENT);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Done", doneX + doneW / 2, doneY + 5, 0xFF10061E);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Row r : rows) {
                if (r.hit(mouseX, mouseY)) {
                    r.click.run();
                    return true;
                }
            }
            if (mouseX >= doneX && mouseX < doneX + doneW && mouseY >= doneY && mouseY < doneY + doneH) {
                close();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        PrismConfig.save();
        super.close();
    }
}
