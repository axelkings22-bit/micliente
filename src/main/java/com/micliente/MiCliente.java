package com.micliente;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MiCliente implements ClientModInitializer {
    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Abrir menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Mi Cliente"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Mi Cliente"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
            if (Module.SPRINT.enabled && client.player != null && client.currentScreen == null) {
                client.options.sprintKey.setPressed(true);
            }
        });
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> Hud.render(ctx));
    }
}
