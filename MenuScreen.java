package shuden.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] HOW = {
        "The last train has gone. Climb from B7 to the surface.",
        "Walk the passage and look carefully.",
        "Something wrong?  Turn back.",
        "Nothing wrong?  Keep going.",
        "A mistake takes you back to B7.  Leave early: /shuden stop"};
    private static final String[] CREDITS = {
        "SHUDEN: The Last Passage", "An original anomaly-spotting horror mod.",
        "Code, textures, models and sounds generated with Claude.", "Fonts: Noto Sans CJK."};

    private final Screen parent;
    private String[] page;

    public MenuScreen(Screen parent) {
        super(Text.literal("SHUDEN"));
        this.parent = parent;
    }

    private void button(String label, int row, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
            .dimensions(width / 2 - 80, height / 2 - 20 + row * 24, 160, 20).build());
    }

    @Override
    protected void init() {
        if (page != null) {
            button("Back", 4, () -> { page = null; clearAndInit(); });
            return;
        }
        button("Start Game", 0, () -> {
            if (client.player != null) {
                client.setScreen(null);
                client.player.networkHandler.sendChatCommand("shuden start");
            } else {
                client.setScreen(new SelectWorldScreen(this)); // pick a world; this menu reappears on join
            }
        });
        button("Settings", 1, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("How to Play", 2, () -> { page = HOW; clearAndInit(); });
        button("Credits", 3, () -> { page = CREDITS; clearAndInit(); });
        button("Close", 4, this::close);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF07090A);
        // A passage receding into the dark, drifting slowly toward the viewer.
        double drift = (System.currentTimeMillis() % 2400) / 2400.0;
        for (int i = 0; i < 8; i++) {
            double depth = (i + drift) / 8, k = depth * depth;
            int w = (int) (width * (0.08 + 0.95 * k) / 2), h = (int) (height * (0.08 + 0.95 * k) / 2);
            int cx = width / 2, cy = height / 2, shade = (int) (20 + 90 * depth);
            context.fill(cx - w, cy - h, cx - w + 2, cy + h, 0xFF000000 | shade / 3 << 16 | shade << 8 | shade * 3 / 4);
            context.fill(cx + w - 2, cy - h, cx + w, cy + h, 0xFF000000 | shade / 3 << 16 | shade << 8 | shade * 3 / 4);
            boolean flicker = i == 3 && System.currentTimeMillis() % 3100 < 120;
            if (!flicker) context.fill(cx - w / 4, cy - h, cx + w / 4, cy - h + 2, 0xFF000000 | shade * 0x020202);
            context.fill(cx - w / 16, cy + h - 2, cx + w / 16, cy + h, 0xFF000000 | shade << 16 | shade / 4 << 8 | shade / 4);
        }
        context.drawCenteredTextWithShadow(textRenderer, "終  電  通  路", width / 2, height / 2 - 68, 0xFFE8E4D8);
        context.drawCenteredTextWithShadow(textRenderer, "SHUDEN: THE LAST PASSAGE", width / 2, height / 2 - 52, 0xFFB8443C);
        if (page != null)
            for (int i = 0; i < page.length; i++)
                context.drawCenteredTextWithShadow(textRenderer, page[i], width / 2, height / 2 - 22 + i * 14, 0xFFD0D0D0);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
