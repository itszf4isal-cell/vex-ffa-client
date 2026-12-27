package dev.vexffa.mixin;

import dev.vexffa.VexClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void vex$cape(CallbackInfoReturnable<SkinTextures> cir) {
        if (!VexClient.config.cape || (Object) this != MinecraftClient.getInstance().player) return;
        var cape = new AssetInfo.TextureAssetInfo(
                Identifier.of("vexffa", "cape" + Math.floorMod(VexClient.config.capeStyle, 3)));
        SkinTextures s = cir.getReturnValue();
        cir.setReturnValue(SkinTextures.create(s.body(), cape, cape, s.model()));
    }
}
