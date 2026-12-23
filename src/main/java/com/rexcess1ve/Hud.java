package com.rexcess1ve;

import com.rexcess1ve.Config.Module;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayDeque;
import java.util.Deque;

public class Hud implements HudElement {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int ACCENT = 0xFFFF4466;
    private static final int BG = 0x90000000;
    private static final int PRESSED = 0xD0FF4466;

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();
    private boolean leftWasDown;
    private boolean rightWasDown;

    @Override
    public void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        trackClicks(mc);

        int y = 4;
        if (Module.WATERMARK.enabled) y = line(ctx, mc, "Rexcess1ve Client", y, ACCENT);
        if (Module.FPS.enabled) y = line(ctx, mc, "FPS: " + mc.getCurrentFps(), y, WHITE);
        if (Module.PING.enabled) y = line(ctx, mc, "Ping: " + ping(mc) + " ms", y, WHITE);
        if (Module.COORDS.enabled) {
            String pos = String.format("XYZ: %d %d %d",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
            y = line(ctx, mc, pos, y, WHITE);
        }
        if (Module.CPS.enabled) y = line(ctx, mc, "CPS: " + leftClicks.size() + " | " + rightClicks.size(), y, WHITE);
        if (Module.TOTEMS.enabled) y = line(ctx, mc, "Totems: " + totems(mc), y, WHITE);
        if (Module.KEYSTROKES.enabled) y = keystrokes(ctx, mc, y + 2);
        if (Module.POTIONS.enabled) potions(ctx, mc, y + 2);
        if (Module.ARMOR.enabled) armor(ctx, mc);
    }

    private int line(DrawContext ctx, MinecraftClient mc, String text, int y, int color) {
        ctx.fill(2, y - 2, 8 + mc.textRenderer.getWidth(text), y + 10, BG);
        ctx.drawTextWithShadow(mc.textRenderer, text, 5, y, color);
        return y + 13;
    }

    private void trackClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean left = mc.options.attackKey.isPressed();
        boolean right = mc.options.useKey.isPressed();
        if (left && !leftWasDown) leftClicks.add(now);
        if (right && !rightWasDown) rightClicks.add(now);
        leftWasDown = left;
        rightWasDown = right;
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000) leftClicks.pollFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000) rightClicks.pollFirst();
    }

    private int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    private int totems(MinecraftClient mc) {
        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        return count;
    }

    private int keystrokes(DrawContext ctx, MinecraftClient mc, int y) {
        key(ctx, mc, mc.options.forwardKey, "W", 24, y, 20);
        key(ctx, mc, mc.options.leftKey, "A", 2, y + 22, 20);
        key(ctx, mc, mc.options.backKey, "S", 24, y + 22, 20);
        key(ctx, mc, mc.options.rightKey, "D", 46, y + 22, 20);
        key(ctx, mc, mc.options.attackKey, "LMB", 2, y + 44, 31);
        key(ctx, mc, mc.options.useKey, "RMB", 35, y + 44, 31);
        key(ctx, mc, mc.options.jumpKey, "SPACE", 2, y + 66, 64);
        return y + 88;
    }

    private void key(DrawContext ctx, MinecraftClient mc, KeyBinding binding, String label, int x, int y, int width) {
        ctx.fill(x, y, x + width, y + 20, binding.isPressed() ? PRESSED : BG);
        int textX = x + (width - mc.textRenderer.getWidth(label)) / 2;
        ctx.drawTextWithShadow(mc.textRenderer, label, textX, y + 6, WHITE);
    }

    private void potions(DrawContext ctx, MinecraftClient mc, int y) {
        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            String name = effect.getEffectType().value().getName().getString();
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "inf" : String.format("%d:%02d", seconds / 60, seconds % 60);
            y = line(ctx, mc, name + " " + (effect.getAmplifier() + 1) + " - " + time, y, WHITE);
        }
    }

    private void armor(DrawContext ctx, MinecraftClient mc) {
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
        };
        int x = ctx.getScaledWindowWidth() - 52;
        int y = ctx.getScaledWindowHeight() / 2 - 54;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, x, y);
            if (stack.isDamageable()) {
                int percent = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
                int color = percent > 50 ? 0xFF55FF55 : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
                ctx.drawTextWithShadow(mc.textRenderer, percent + "%", x + 20, y + 5, color);
            }
            y += 18;
        }
    }
}
