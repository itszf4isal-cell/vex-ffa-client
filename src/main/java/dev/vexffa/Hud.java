package dev.vexffa;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.item.ItemStack;

public final class Hud {
    private static final MinecraftClient MC = MinecraftClient.getInstance();
    private static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    public static void render(DrawContext ctx) {
        if (MC.player == null || MC.options.hudHidden) return;
        VexClient.config.modules.forEach((name, m) -> {
            if (m.on) draw(ctx, name, m);
        });
    }

    public static void draw(DrawContext ctx, String name, Config.Module m) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(m.x, m.y);
        ctx.getMatrices().scale(m.scale, m.scale);
        switch (name) {
            case "FPS" -> label(ctx, "FPS " + MC.getCurrentFps(), 0);
            case "CPS" -> label(ctx, "CPS " + Clicks.left() + " | " + Clicks.right(), 0);
            case "Ping" -> {
                PlayerListEntry e = MC.getNetworkHandler() == null ? null
                        : MC.getNetworkHandler().getPlayerListEntry(MC.player.getUuid());
                label(ctx, "Ping " + (e == null ? 0 : e.getLatency()) + " ms", 0);
            }
            case "Coords" -> label(ctx, String.format("%.0f %.0f %.0f %s", MC.player.getX(),
                    MC.player.getY(), MC.player.getZ(), MC.player.getHorizontalFacing().asString()), 0);
            case "Keystrokes" -> {
                key(ctx, "W", MC.options.forwardKey, 22, 0, 20);
                key(ctx, "A", MC.options.leftKey, 0, 22, 20);
                key(ctx, "S", MC.options.backKey, 22, 22, 20);
                key(ctx, "D", MC.options.rightKey, 44, 22, 20);
                key(ctx, "LMB", MC.options.attackKey, 0, 44, 31);
                key(ctx, "RMB", MC.options.useKey, 33, 44, 31);
            }
            case "Armor" -> {
                int y = 0;
                for (EquipmentSlot slot : ARMOR) {
                    ItemStack stack = MC.player.getEquippedStack(slot);
                    if (stack.isEmpty()) continue;
                    ctx.drawItem(stack, 0, y);
                    if (stack.isDamageable())
                        label(ctx, String.valueOf(stack.getMaxDamage() - stack.getDamage()), 19, y + 1);
                    y += 18;
                }
            }
            case "Potions" -> {
                int y = 0;
                for (StatusEffectInstance fx : MC.player.getStatusEffects()) {
                    String time = StatusEffectUtil.getDurationText(fx, 1f, 20f).getString();
                    label(ctx, fx.getEffectType().value().getName().getString() + " "
                            + (fx.getAmplifier() + 1) + "  " + time, y);
                    y += 15;
                }
            }
            default -> {}
        }
        ctx.getMatrices().popMatrix();
    }

    private static void label(DrawContext ctx, String s, int y) { label(ctx, s, 0, y); }

    private static void label(DrawContext ctx, String s, int x, int y) {
        Theme t = Theme.current();
        if (VexClient.config.background) {
            ctx.fill(x, y, x + MC.textRenderer.getWidth(s) + 10, y + 14, t.panel());
            ctx.fill(x, y, x + 2, y + 14, t.accent());
        }
        ctx.drawTextWithShadow(MC.textRenderer, s, x + 6, y + 3, t.text());
    }

    private static void key(DrawContext ctx, String s, KeyBinding bind, int x, int y, int w) {
        Theme t = Theme.current();
        boolean down = bind.isPressed();
        ctx.fill(x, y, x + w, y + 20, down ? t.accent() : t.panel());
        ctx.drawStrokedRectangle(x, y, w, 20, t.accent());
        ctx.drawText(MC.textRenderer, s, x + (w - MC.textRenderer.getWidth(s)) / 2, y + 6,
                down ? 0xFF06202E : t.text(), false);
    }
}
