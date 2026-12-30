package com.micliente;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("Mi Cliente"));
    }

    @Override
    protected void init() {
        Module[] modules = Module.values();
        for (int i = 0; i < modules.length; i++) {
            Module m = modules[i];
            int x = width / 2 - 154 + (i % 2) * 158;
            int y = 40 + (i / 2) * 24;
            addDrawableChild(ButtonWidget.builder(label(m), b -> {
                m.enabled = !m.enabled;
                b.setMessage(label(m));
            }).dimensions(x, y, 150, 20).build());
        }
        int bottom = 40 + ((modules.length + 1) / 2) * 24 + 8;
        addDrawableChild(ButtonWidget.builder(Text.literal("Forma de la mira"),
                b -> Config.crosshairStyle = (Config.crosshairStyle + 1) % 3)
                .dimensions(width / 2 - 154, bottom, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Color de la mira"),
                b -> Config.crosshairColor = (Config.crosshairColor + 1) % Hud.COLORS.length)
                .dimensions(width / 2 + 4, bottom, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Mover HUD"),
                b -> client.setScreen(new HudEditorScreen()))
                .dimensions(width / 2 - 75, bottom + 28, 150, 20).build());
    }

    private Text label(Module m) {
        return Text.literal(m.label + (m.enabled ? ": §aSI" : ": §cNO"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
