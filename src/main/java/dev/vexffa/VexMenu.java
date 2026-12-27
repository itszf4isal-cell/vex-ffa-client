package dev.vexffa;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.util.Identifier;

public class VexMenu extends Ui {
    private static final Identifier ART = Identifier.of("vexffa", "textures/menu.png");

    public VexMenu() { super("Vex FFA"); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, ART, 0, 0, 0f, 0f, width, height, width, height);
        Snow.draw(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        begin();
        int x = width / 2 - 90, y = height / 2 - 40;
        title(ctx, "❄ VEX FFA ❄", y - 48, 4f);
        title(ctx, "I C E   C L I E N T", y - 12, 1f);
        button(ctx, "Singleplayer", x, y + 4, 180, 22, mx, my, false,
                () -> client.setScreen(new SelectWorldScreen(this)));
        button(ctx, "Multiplayer", x, y + 30, 180, 22, mx, my, false,
                () -> client.setScreen(new MultiplayerScreen(this)));
        button(ctx, "Client Settings", x, y + 56, 180, 22, mx, my, true,
                () -> client.setScreen(new VexScreen(this)));
        button(ctx, "Options", x, y + 82, 88, 22, mx, my, false,
                () -> client.setScreen(new OptionsScreen(this, client.options)));
        button(ctx, "Quit", x + 92, y + 82, 88, 22, mx, my, false, client::scheduleStop);
        ctx.drawTextWithShadow(textRenderer, "Vex FFA Client 2.0 | " + client.getSession().getUsername(),
                6, height - 12, Theme.current().text());
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
