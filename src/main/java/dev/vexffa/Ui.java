package dev.vexffa;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Shared ice-style buttons for Vex screens. */
public abstract class Ui extends Screen {
    private record Button(int x, int y, int w, int h, Runnable action) {}
    private final List<Button> buttons = new ArrayList<>();

    protected Ui(String title) { super(Text.literal(title)); }

    protected void begin() { buttons.clear(); }

    protected void button(DrawContext ctx, String s, int x, int y, int w, int h,
                          int mx, int my, boolean active, Runnable action) {
        Theme t = Theme.current();
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + h;
        ctx.fill(x, y, x + w, y + h, hover ? 0xD01D5578 : t.panel());
        ctx.drawStrokedRectangle(x, y, w, h, hover || active ? t.accent() : 0x40FFFFFF);
        if (active) ctx.fill(x, y, x + 2, y + h, t.accent());
        ctx.drawCenteredTextWithShadow(textRenderer, s, x + w / 2, y + (h - 8) / 2, t.text());
        buttons.add(new Button(x, y, w, h, action));
    }

    protected void title(DrawContext ctx, String s, int y, float scale) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, y);
        ctx.getMatrices().scale(scale, scale);
        ctx.drawCenteredTextWithShadow(textRenderer, s, 0, 0, Theme.current().accent());
        ctx.getMatrices().popMatrix();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Button b : buttons) {
            if (click.x() >= b.x && click.x() < b.x + b.w && click.y() >= b.y && click.y() < b.y + b.h) {
                b.action.run();
                return true;
            }
        }
        return false;
    }
}
