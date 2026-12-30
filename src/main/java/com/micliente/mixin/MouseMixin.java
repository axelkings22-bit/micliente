package com.micliente.mixin;

import com.micliente.Clicks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void micliente$clicks(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS || MinecraftClient.getInstance().currentScreen != null) return;
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) Clicks.LEFT.add(System.currentTimeMillis());
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) Clicks.RIGHT.add(System.currentTimeMillis());
    }
}
