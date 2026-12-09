package dev.prism.mixin;

import dev.prism.PrismConfig;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyMixin {
    // require = 0: if this method name changes in another MC version, the mixin is skipped instead of crashing.
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void prism$skyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        if (PrismConfig.customSky) {
            cir.setReturnValue(PrismConfig.skyColor());
        }
    }
}
