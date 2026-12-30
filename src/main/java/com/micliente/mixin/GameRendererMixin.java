package com.micliente.mixin;

import com.micliente.MiCliente;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void micliente$zoom(Camera camera, float tickDelta, boolean changingFov,
                                CallbackInfoReturnable<Float> cir) {
        if (changingFov && MiCliente.zoomKey != null && MiCliente.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValueF() / 4f);
        }
    }
}
