package com.micliente;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class Hud {
    public static final int[] COLORS = {0xFFFFFFFF, 0xFF55FF55, 0xFF55FFFF, 0xFFFF5555, 0xFFFFFF55, 0xFFFF55FF};
    private static final int BG = 0x80000000;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.inGameHud.getDebugHud().shouldShowDebugHud()) return;
        if (mc.currentScreen instanceof HudEditorScreen) return;
        for (Module m : Module.values()) {
            if (m.enabled && m.isHud()) draw(ctx, m);
        }
    }

    public static void draw(DrawContext ctx, Module m) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(m.x, m.y, 0);
        ctx.getMatrices().scale(m.scale, m.scale, 1);
        switch (m) {
            case FPS -> line(ctx, m, "FPS: " + mc.getCurrentFps());
            case CPS -> line(ctx, m, "CPS: " + Clicks.count(Clicks.LEFT) + " | " + Clicks.count(Clicks.RIGHT));
            case PING -> {
                PlayerListEntry entry = mc.getNetworkHandler() == null ? null
                        : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                line(ctx, m, "Ping: " + (entry == null ? "-" : entry.getLatency() + " ms"));
            }
            case COORDS -> line(ctx, m, String.format("XYZ: %d %d %d (%s)", mc.player.getBlockX(),
                    mc.player.getBlockY(), mc.player.getBlockZ(), mc.player.getHorizontalFacing().asString()));
            case KEYSTROKES -> keystrokes(ctx, m);
            case ARMOR -> armor(ctx, m);
            case POTIONS -> potions(ctx, m);
            case ITEMS -> items(ctx, m);
            default -> { }
        }
        ctx.getMatrices().pop();
    }

    private static void line(DrawContext ctx, Module m, String text) {
        var font = MinecraftClient.getInstance().textRenderer;
        m.width = font.getWidth(text) + 6;
        m.height = 12;
        ctx.fill(0, 0, m.width, m.height, BG);
        ctx.drawTextWithShadow(font, text, 3, 2, 0xFFFFFFFF);
    }

    private static void key(DrawContext ctx, int x, int y, int w, String text, boolean down) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(x, y, x + w, y + 20, down ? 0xC0FFFFFF : BG);
        ctx.drawText(font, text, x + (w - font.getWidth(text)) / 2, y + 6, down ? 0xFF000000 : 0xFFFFFFFF, false);
    }

    private static void keystrokes(DrawContext ctx, Module m) {
        var o = MinecraftClient.getInstance().options;
        KeyBinding[] row = {o.leftKey, o.backKey, o.rightKey};
        String[] names = {"A", "S", "D"};
        key(ctx, 22, 0, 20, "W", o.forwardKey.isPressed());
        for (int i = 0; i < 3; i++) key(ctx, i * 22, 22, 20, names[i], row[i].isPressed());
        key(ctx, 0, 44, 31, "LMB", o.attackKey.isPressed());
        key(ctx, 33, 44, 31, "RMB", o.useKey.isPressed());
        m.width = 64;
        m.height = 64;
    }

    private static void armor(DrawContext ctx, Module m) {
        var mc = MinecraftClient.getInstance();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        int y = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, 0, y);
            ctx.drawStackOverlay(mc.textRenderer, stack, 0, y);
            if (stack.isDamageable()) {
                String left = String.valueOf(stack.getMaxDamage() - stack.getDamage());
                ctx.drawTextWithShadow(mc.textRenderer, left, 19, y + 5, 0xFFFFFFFF);
            }
            y += 18;
        }
        m.width = 48;
        m.height = Math.max(18, y);
    }

    private static void potions(DrawContext ctx, Module m) {
        var font = MinecraftClient.getInstance().textRenderer;
        int y = 0, width = 60;
        for (StatusEffectInstance effect : MinecraftClient.getInstance().player.getStatusEffects()) {
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "inf" : String.format("%d:%02d", seconds / 60, seconds % 60);
            String text = effect.getEffectType().value().getName().getString()
                    + " " + (effect.getAmplifier() + 1) + "  " + time;
            ctx.drawTextWithShadow(font, text, 0, y, 0xFFFFFFFF);
            width = Math.max(width, font.getWidth(text));
            y += 10;
        }
        m.width = width;
        m.height = Math.max(10, y);
    }

    private static int count(Item item) {
        var inventory = MinecraftClient.getInstance().player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    private static void items(DrawContext ctx, Module m) {
        var font = MinecraftClient.getInstance().textRenderer;
        Item[] items = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL};
        for (int i = 0; i < items.length; i++) {
            ctx.drawItem(new ItemStack(items[i]), 0, i * 18);
            ctx.drawTextWithShadow(font, "x" + count(items[i]), 19, i * 18 + 5, 0xFFFFFFFF);
        }
        m.width = 44;
        m.height = 54;
    }

    public static void crosshair(DrawContext ctx) {
        int x = ctx.getScaledWindowWidth() / 2;
        int y = ctx.getScaledWindowHeight() / 2;
        int c = COLORS[Config.crosshairColor];
        switch (Config.crosshairStyle) {
            case 0 -> {
                ctx.fill(x - 5, y, x + 6, y + 1, c);
                ctx.fill(x, y - 5, x + 1, y, c);
                ctx.fill(x, y + 1, x + 1, y + 6, c);
            }
            case 1 -> ctx.fill(x - 1, y - 1, x + 1, y + 1, c);
            default -> {
                ctx.fill(x - 5, y, x + 6, y + 1, c);
                ctx.fill(x, y + 1, x + 1, y + 6, c);
            }
        }
    }
}
