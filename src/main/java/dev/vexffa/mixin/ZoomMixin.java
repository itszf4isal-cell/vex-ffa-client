package dev.vexffa.mixin;

import dev.vexffa.VexClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void vex$zoom(CallbackInfoReturnable<Float> cir) {
        if (VexClient.zoomKey != null && VexClient.zoomKey.isPressed())
            cir.setReturnValue(cir.getReturnValueF() / 4f);
    }
}
