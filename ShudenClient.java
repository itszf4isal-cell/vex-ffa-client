package shuden.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import shuden.ShudenMod;

public class ShudenClient implements ClientModInitializer {
    private boolean showMenu, hiding, hudBefore;

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> showMenu = true);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (showMenu && client.player != null && client.currentScreen == null) {
                showMenu = false;
                client.setScreen(new MenuScreen(null));
            }
            boolean inside = client.player != null
                && Math.abs(client.player.getX() - ShudenMod.OX - 30) < 40
                && Math.abs(client.player.getZ() - ShudenMod.OZ - 3) < 10
                && Math.abs(client.player.getY() - ShudenMod.OY - 2) < 6;
            if (inside && !hiding) {
                hiding = true;
                hudBefore = client.options.hudHidden;
                client.options.hudHidden = true;
                client.options.getBobView().setValue(true); // subtle first-person head movement
            } else if (!inside && hiding) {
                hiding = false;
                client.options.hudHidden = hudBefore;
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen || screen instanceof GameMenuScreen)
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("終電 SHUDEN"),
                    b -> client.setScreen(new MenuScreen(screen))).dimensions(8, 8, 100, 20).build());
        });
    }
}
