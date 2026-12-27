package dev.vexffa;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VexClient implements ClientModInitializer {
    public static Config config;
    public static KeyBinding menuKey, zoomKey;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        var category = KeyBinding.Category.create(Identifier.of("vexffa", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vexffa.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vexffa.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.of("vexffa", "hud"), (ctx, ticks) -> {
            if (!(net.minecraft.client.MinecraftClient.getInstance().currentScreen instanceof VexScreen))
                Hud.render(ctx);
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new VexScreen());
            if (config.toggleSprint && client.player != null && client.currentScreen == null)
                client.options.sprintKey.setPressed(true);
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof TitleScreen)) return;
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                Snow.draw(ctx, w, h);
                ctx.drawTextWithShadow(client.textRenderer, "❄ VEX FFA CLIENT", 6, 6,
                        Theme.current().accent());
            });
        });
    }
}
