package dev.vexffa;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class Hud {
    private static final MinecraftClient MC = MinecraftClient.getInstance();
    private static final long START = System.currentTimeMillis();
    private static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static int w, h;

    public static void render(DrawContext ctx) {
        if (MC.player == null || MC.options.hudHidden) return;
        VexClient.config.modules.forEach((name, m) -> {
            if (m.on) draw(ctx, name, m);
        });
    }

    /** Draws one module and returns its on-screen size. */
    public static int[] draw(DrawContext ctx, String name, Config.Module m) {
        w = 30;
        h = 14;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(m.x, m.y);
        ctx.getMatrices().scale(m.scale, m.scale);
        switch (name) {
            case "FPS" -> stat(ctx, m, "FPS", String.valueOf(MC.getCurrentFps()));
            case "CPS" -> stat(ctx, m, "CPS", Clicks.left() + " | " + Clicks.right());
            case "Ping" -> {
                PlayerListEntry e = MC.getNetworkHandler() == null ? null
                        : MC.getNetworkHandler().getPlayerListEntry(MC.player.getUuid());
                stat(ctx, m, "Ping", (e == null ? 0 : e.getLatency()) + " ms");
            }
            case "Coords" -> stat(ctx, m, "XYZ", String.format("%.0f %.0f %.0f",
                    MC.player.getX(), MC.player.getY(), MC.player.getZ()));
            case "Clock" -> stat(ctx, m, "Time",
                    LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            case "Speed" -> stat(ctx, m, "Speed", String.format("%.1f b/s", 20 * Math.hypot(
                    MC.player.getX() - MC.player.lastX, MC.player.getZ() - MC.player.lastZ)));
            case "Direction" -> stat(ctx, m, "Facing", MC.player.getHorizontalFacing().asString());
            case "Session" -> {
                long s = (System.currentTimeMillis() - START) / 1000;
                stat(ctx, m, "Played", String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
            }
            case "Server" -> stat(ctx, m, "Server", MC.getCurrentServerEntry() == null
                    ? "Singleplayer" : MC.getCurrentServerEntry().address);
            case "Items" -> {
                item(ctx, m, Items.TOTEM_OF_UNDYING, 0);
                item(ctx, m, Items.GOLDEN_APPLE, 36);
                item(ctx, m, Items.ENDER_PEARL, 72);
                item(ctx, m, Items.ARROW, 108);
                w = 144;
                h = 18;
            }
            case "Keystrokes" -> {
                key(ctx, m, "W", MC.options.forwardKey, 22, 0, 20);
                key(ctx, m, "A", MC.options.leftKey, 0, 22, 20);
                key(ctx, m, "S", MC.options.backKey, 22, 22, 20);
                key(ctx, m, "D", MC.options.rightKey, 44, 22, 20);
                key(ctx, m, "LMB", MC.options.attackKey, 0, 44, 31);
                key(ctx, m, "RMB", MC.options.useKey, 33, 44, 31);
                key(ctx, m, "___", MC.options.jumpKey, 0, 66, 64);
                w = 64;
                h = 86;
            }
            case "Armor" -> {
                int y = 0;
                for (EquipmentSlot slot : ARMOR) {
                    ItemStack stack = MC.player.getEquippedStack(slot);
                    if (stack.isEmpty()) continue;
                    ctx.drawItem(stack, 0, y);
                    if (stack.isDamageable()) text(ctx, m,
                            String.valueOf(stack.getMaxDamage() - stack.getDamage()), 19, y + 4);
                    y += 18;
                }
                w = 45;
                h = Math.max(y, 18);
            }
            case "Potions" -> {
                int y = 0;
                for (StatusEffectInstance fx : MC.player.getStatusEffects()) {
                    box(ctx, m, y, fx.getEffectType().value().getName().getString() + " "
                            + (fx.getAmplifier() + 1) + "  "
                            + StatusEffectUtil.getDurationText(fx, 1f, 20f).getString());
                    y += 15;
                }
                h = Math.max(y, 14);
            }
            default -> {}
        }
        ctx.getMatrices().popMatrix();
        return new int[] { (int) (w * m.scale), (int) (h * m.scale) };
    }

    public static int color(Config.Module m) {
        int[] colors = { Theme.current().text(), 0xFFFFFFFF, 0xFF7FDBFF,
                0xFF5C9DFF, 0xFF7DFFD4, 0xFFFF9EDB };
        return colors[Math.floorMod(m.color, colors.length)];
    }

    private static void stat(DrawContext ctx, Config.Module m, String label, String value) {
        box(ctx, m, 0, m.label ? label + " " + value : value);
    }

    private static void box(DrawContext ctx, Config.Module m, int y, String s) {
        int width = MC.textRenderer.getWidth(s) + 12;
        if (m.background) {
            ctx.fill(0, y, width, y + 14, Theme.current().panel());
            ctx.fill(0, y, 2, y + 14, Theme.current().accent());
        }
        text(ctx, m, s, 6, y + 3);
        w = Math.max(w, width);
    }

    private static void text(DrawContext ctx, Config.Module m, String s, int x, int y) {
        ctx.drawText(MC.textRenderer, s, x, y, color(m), m.shadow);
    }

    private static void item(DrawContext ctx, Config.Module m, Item item, int x) {
        ctx.drawItem(new ItemStack(item), x, 0);
        text(ctx, m, String.valueOf(MC.player.getInventory().count(item)), x + 17, 5);
    }

    private static void key(DrawContext ctx, Config.Module m, String s, KeyBinding bind,
                            int x, int y, int width) {
        boolean down = bind.isPressed();
        if (down) ctx.fill(x, y, x + width, y + 20, Theme.current().accent());
        else if (m.background) ctx.fill(x, y, x + width, y + 20, Theme.current().panel());
        if (m.background) ctx.drawStrokedRectangle(x, y, width, 20, Theme.current().accent());
        ctx.drawText(MC.textRenderer, s, x + (width - MC.textRenderer.getWidth(s)) / 2, y + 6,
                down ? 0xFF06202E : color(m), m.shadow && !down);
    }
}
