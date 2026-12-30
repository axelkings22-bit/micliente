package com.micliente;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private Module dragging;
    private double offsetX, offsetY;

    public HudEditorScreen() {
        super(Text.literal("Mover HUD"));
    }

    private Module at(double mouseX, double mouseY) {
        for (Module m : Module.values()) {
            if (m.enabled && m.isHud() && mouseX >= m.x && mouseY >= m.y
                    && mouseX <= m.x + m.width * m.scale && mouseY <= m.y + m.height * m.scale) return m;
        }
        return null;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        for (Module m : Module.values()) {
            if (!m.enabled || !m.isHud()) continue;
            Hud.draw(ctx, m);
            ctx.drawBorder(m.x, m.y, (int) (m.width * m.scale), (int) (m.height * m.scale), 0x80FFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Arrastra para mover, rueda para cambiar el tamaño",
                width / 2, height / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        dragging = at(mouseX, mouseY);
        if (dragging == null) return super.mouseClicked(mouseX, mouseY, button);
        offsetX = mouseX - dragging.x;
        offsetY = mouseY - dragging.y;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging == null) return false;
        dragging.x = (int) Math.max(0, Math.min(width - 10, mouseX - offsetX));
        dragging.y = (int) Math.max(0, Math.min(height - 10, mouseY - offsetY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        Module m = at(mouseX, mouseY);
        if (m == null) return false;
        m.scale = (float) Math.max(0.5, Math.min(3, m.scale + vertical * 0.1));
        return true;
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
