package dev.prism;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public class PrismClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean leftWas = false;
    private static boolean rightWas = false;
    private static boolean introShown = false;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a");

    private static final int ACCENT = 0xFFB388FF;
    private static final int PINK = 0xFFFF6FD8;
    private static final int PANEL = 0xB00C0818;
    private static final int KEY_OFF = 0xB00C0818;
    private static final int KEY_ON = 0xE0B388FF;

    @Override
    public void onInitializeClient() {
        PrismConfig.load();

        // Built-in resource pack (custom sun, moon, clouds). Always on, no setup needed.
        FabricLoader.getInstance().getModContainer("prismclient").ifPresent(container ->
                ResourceManagerHelper.registerBuiltinResourcePack(
                        Identifier.of("prismclient", "prism"),
                        container,
                        Text.literal("Prism Visuals"),
                        ResourcePackActivationType.ALWAYS_ENABLED));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.prism.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, "category.prism"));

        NebulaSky.init();

        // PRISMCLIENT intro, once, right before the title screen appears.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!introShown && screen instanceof TitleScreen) {
                introShown = true;
                client.execute(() -> client.setScreen(new PrismIntroScreen(screen)));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PrismScreen());
                }
            }
            long handle = client.getWindow().getHandle();
            boolean l = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean r = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
            long now = System.currentTimeMillis();
            if (l && !leftWas) leftClicks.add(now);
            if (r && !rightWas) rightClicks.add(now);
            leftWas = l;
            rightWas = r;
            while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000) leftClicks.pollFirst();
            while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000) rightClicks.pollFirst();
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> renderHud(ctx));
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!PrismConfig.hud || mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        // Stats panel (top-left)
        java.util.List<String[]> lines = new java.util.ArrayList<>();
        if (PrismConfig.fps) lines.add(new String[]{"FPS", String.valueOf(mc.getCurrentFps())});
        if (PrismConfig.cps) lines.add(new String[]{"CPS", leftClicks.size() + " | " + rightClicks.size()});
        if (PrismConfig.coords) {
            lines.add(new String[]{"XYZ", (int) Math.floor(mc.player.getX()) + " " + (int) Math.floor(mc.player.getY()) + " " + (int) Math.floor(mc.player.getZ())});
        }
        if (PrismConfig.clock) lines.add(new String[]{"TIME", LocalTime.now().format(TIME)});

        if (!lines.isEmpty()) {
            int x = 6, y = 6;
            int labelW = mc.textRenderer.getWidth("TIME") + 6;
            int valueW = 0;
            for (String[] ln : lines) valueW = Math.max(valueW, mc.textRenderer.getWidth(ln[1]));
            int w = labelW + valueW + 14;
            int h = lines.size() * 11 + 10;
            ctx.fill(x, y, x + w, y + h, PANEL);
            ctx.fill(x, y, x + w / 2, y + 2, ACCENT);
            ctx.fill(x + w / 2, y, x + w, y + 2, PINK);
            int ly = y + 6;
            for (String[] ln : lines) {
                ctx.drawText(mc.textRenderer, ln[0], x + 6, ly, 0xFFA898D8, false);
                ctx.drawText(mc.textRenderer, ln[1], x + 6 + labelW, ly, 0xFFFFFFFF, true);
                ly += 11;
            }
        }

        // Keystrokes (bottom-left)
        if (PrismConfig.keystrokes) {
            int base = mc.getWindow().getScaledHeight() - 84;
            int bx = 8;
            key(ctx, mc, bx + 24, base, 22, 22, "W", mc.options.forwardKey.isPressed());
            key(ctx, mc, bx, base + 24, 22, 22, "A", mc.options.leftKey.isPressed());
            key(ctx, mc, bx + 24, base + 24, 22, 22, "S", mc.options.backKey.isPressed());
            key(ctx, mc, bx + 48, base + 24, 22, 22, "D", mc.options.rightKey.isPressed());
            key(ctx, mc, bx, base + 48, 34, 18, "LMB", leftWas);
            key(ctx, mc, bx + 36, base + 48, 34, 18, "RMB", rightWas);
            key(ctx, mc, bx, base + 68, 70, 12, "SPACE", mc.options.jumpKey.isPressed());
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, int x, int y, int w, int h, String label, boolean pressed) {
        ctx.fill(x, y, x + w, y + h, pressed ? KEY_ON : KEY_OFF);
        ctx.fill(x, y + h - 1, x + w, y + h, pressed ? PINK : 0xFF3A2A66);
        int tw = mc.textRenderer.getWidth(label);
        ctx.drawText(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2,
                pressed ? 0xFF10061E : 0xFFFFFFFF, false);
    }
}
