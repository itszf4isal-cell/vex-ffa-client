package dev.vexffa;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class VexScreen extends Ui {
    private static final String[] COLORS = { "Theme", "White", "Cyan", "Blue", "Mint", "Pink" };
    private static final String[] CAPES = { "Glacier", "Aurora", "Night" };
    private final Screen parent;
    private final Map<Config.Module, int[]> sizes = new HashMap<>();
    private String selected = "FPS";
    private Config.Module dragging;
    private int offX, offY;

    public VexScreen(Screen parent) {
        super("Vex FFA Settings");
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xB0061426, 0xB0124A73);
        Snow.draw(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        begin();
        Config c = VexClient.config;
        sizes.clear();
        // HUD preview, only in a world
        if (client.player != null) {
            c.modules.forEach((name, m) -> {
                if (!m.on) return;
                int[] s = Hud.draw(ctx, name, m);
                sizes.put(m, s);
                if (name.equals(selected))
                    ctx.drawStrokedRectangle(m.x - 1, m.y - 1, s[0] + 2, s[1] + 2, Theme.current().accent());
            });
        }
        int left = width / 2 - 150, mid = width / 2 - 45, right = width / 2 + 60, top = 26;
        title(ctx, "❄ VEX FFA SETTINGS ❄", 10, 1.3f);

        int row = 0;
        for (String name : c.modules.keySet()) {
            button(ctx, name, left, top + row++ * 15, 90, 14, mx, my, name.equals(selected),
                    () -> selected = name);
        }

        Config.Module m = c.modules.get(selected);
        option(ctx, mid, 0, selected + ": " + onOff(m.on), mx, my, () -> m.on = !m.on);
        option(ctx, mid, 1, "Background: " + onOff(m.background), mx, my, () -> m.background = !m.background);
        option(ctx, mid, 2, "Text Shadow: " + onOff(m.shadow), mx, my, () -> m.shadow = !m.shadow);
        option(ctx, mid, 3, "Label Text: " + onOff(m.label), mx, my, () -> m.label = !m.label);
        option(ctx, mid, 4, "Color: " + COLORS[Math.floorMod(m.color, 6)], mx, my, () -> m.color = (m.color + 1) % 6);
        option(ctx, mid, 5, "Bigger", mx, my, () -> m.scale = Math.min(2f, m.scale + 0.1f));
        option(ctx, mid, 6, "Smaller", mx, my, () -> m.scale = Math.max(0.5f, m.scale - 0.1f));
        option(ctx, mid, 7, "Reset Position", mx, my, () -> { m.x = 5; m.y = 5; m.scale = 1f; });

        option(ctx, right, 0, "Theme: " + Theme.current().name(), mx, my, () -> c.theme = (c.theme + 1) % Theme.ALL.length);
        option(ctx, right, 1, "Cape: " + onOff(c.cape), mx, my, () -> c.cape = !c.cape);
        option(ctx, right, 2, "Style: " + CAPES[Math.floorMod(c.capeStyle, 3)], mx, my, () -> c.capeStyle = (c.capeStyle + 1) % 3);
        option(ctx, right, 3, "Ice Menu: " + onOff(c.customMenu), mx, my, () -> c.customMenu = !c.customMenu);
        option(ctx, right, 4, "Sprint Lock: " + onOff(c.toggleSprint), mx, my, () -> {
            c.toggleSprint = !c.toggleSprint;
            if (!c.toggleSprint) client.options.sprintKey.setPressed(false);
        });
        option(ctx, right, 5, "Apply FPS Boost", mx, my, this::boost);
        option(ctx, right, 6, "Done", mx, my, this::close);
        if (c.cape) {
            Identifier cape = Identifier.of("vexffa", "textures/cape" + Math.floorMod(c.capeStyle, 3) + ".png");
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, cape, right + 30, top + 118,
                    4f, 4f, 40, 64, 256, 128);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag HUD items in a world to move them",
                width / 2, height - 12, Theme.current().text());
    }

    private void option(DrawContext ctx, int x, int row, String s, int mx, int my, Runnable action) {
        button(ctx, s, x, 26 + row * 17, 100, 15, mx, my, false, action);
    }

    private static String onOff(boolean on) { return on ? "ON" : "OFF"; }

    private void boost() {
        var o = client.options;
        o.getEnableVsync().setValue(false);
        o.getEntityShadows().setValue(false);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getBiomeBlendRadius().setValue(0);
        o.write();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        for (var entry : VexClient.config.modules.entrySet()) {
            Config.Module m = entry.getValue();
            int[] s = sizes.get(m);
            if (s != null && click.x() >= m.x && click.x() < m.x + s[0]
                    && click.y() >= m.y && click.y() < m.y + s[1]) {
                selected = entry.getKey();
                dragging = m;
                offX = (int) click.x() - m.x;
                offY = (int) click.y() - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging == null) return false;
        dragging.x = Math.max(0, Math.min(width - 10, (int) click.x() - offX));
        dragging.y = Math.max(0, Math.min(height - 10, (int) click.y() - offY));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { VexClient.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
