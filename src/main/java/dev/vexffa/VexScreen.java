package dev.vexffa;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.text.Text;

public class VexScreen extends Screen {
    private Config.Module dragging;
    private int offX, offY;

    public VexScreen() { super(Text.literal("Vex FFA")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        Theme t = Theme.current();
        ctx.fillGradient(0, 0, width, height, t.top(), t.bottom());
        Snow.draw(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Theme t = Theme.current();
        ctx.drawCenteredTextWithShadow(textRenderer, "❄ VEX FFA ❄", width / 2, 12, t.accent());
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag to move, scroll to resize",
                width / 2, 25, t.text());
        String[] labels = buttons();
        for (int i = 0; i < labels.length; i++) {
            int y = 42 + i * 17, x = width - 135;
            ctx.fill(x, y, x + 125, y + 15, t.panel());
            boolean hover = mx >= x && mx < x + 125 && my >= y && my < y + 15;
            if (hover) ctx.drawStrokedRectangle(x, y, 125, 15, t.accent());
            ctx.drawTextWithShadow(textRenderer, labels[i], x + 5, y + 4, t.text());
        }
        if (client.player != null) {
            VexClient.config.modules.forEach((name, m) -> {
                if (!m.on) return;
                Hud.draw(ctx, name, m);
                ctx.drawStrokedRectangle(m.x - 1, m.y - 1, w(m), h(m), t.accent());
            });
        }
    }

    private int w(Config.Module m) { return (int) (70 * m.scale); }
    private int h(Config.Module m) { return (int) (16 * m.scale); }

    private String[] buttons() {
        Config c = VexClient.config;
        java.util.List<String> out = new java.util.ArrayList<>();
        c.modules.forEach((name, m) -> out.add(name + ": " + (m.on ? "ON" : "OFF")));
        out.add("Toggle Sprint: " + (c.toggleSprint ? "ON" : "OFF"));
        out.add("Background: " + (c.background ? "ON" : "OFF"));
        out.add("Theme: " + Theme.current().name());
        out.add("Apply FPS Boost");
        return out.toArray(String[]::new);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        Config c = VexClient.config;
        int i = (int) Math.floor((my - 42) / 17);
        if (mx >= width - 135 && mx < width - 10 && i >= 0 && i < buttons().length) {
            var mods = c.modules.values().stream().toList();
            int extra = i - mods.size();
            if (extra < 0) mods.get(i).on = !mods.get(i).on;
            else if (extra == 0) {
                c.toggleSprint = !c.toggleSprint;
                if (!c.toggleSprint) client.options.sprintKey.setPressed(false);
            }
            else if (extra == 1) c.background = !c.background;
            else if (extra == 2) c.theme = (c.theme + 1) % Theme.ALL.length;
            else boost();
            return true;
        }
        for (Config.Module m : c.modules.values()) {
            if (m.on && mx >= m.x && mx < m.x + w(m) && my >= m.y && my < m.y + h(m)) {
                dragging = m;
                offX = (int) mx - m.x;
                offY = (int) my - m.y;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private void boost() {
        var o = client.options;
        o.getEnableVsync().setValue(false);
        o.getEntityShadows().setValue(false);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getBiomeBlendRadius().setValue(0);
        o.write();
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
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        for (Config.Module m : VexClient.config.modules.values()) {
            if (m.on && mx >= m.x && mx < m.x + w(m) && my >= m.y && my < m.y + h(m)) {
                m.scale = Math.max(0.5f, Math.min(2f, m.scale + (float) vertical * 0.1f));
                return true;
            }
        }
        return false;
    }

    @Override
    public void removed() { VexClient.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
