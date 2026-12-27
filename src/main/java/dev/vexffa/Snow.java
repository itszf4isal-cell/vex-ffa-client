package dev.vexffa;

import net.minecraft.client.gui.DrawContext;

public final class Snow {
    public static void draw(DrawContext ctx, int width, int height) {
        long time = System.currentTimeMillis();
        for (int i = 0; i < 70; i++) {
            int speed = 25 + i % 5 * 9;
            int y = (int) ((time * speed / 1000 + i * 53L) % (height + 4));
            int x = (int) ((i * 97L + Math.sin(time / 900.0 + i) * 8 + width) % width);
            int size = i % 7 == 0 ? 2 : 1;
            ctx.fill(x, y, x + size, y + size, 0xB0DDF6FF);
        }
    }
}
