package visuals.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import visuals.Visuals;

@Mixin(ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void visuals$sky(Vec3d pos, float delta, CallbackInfoReturnable<Integer> cir) {
        if (Visuals.cfg.sky != 0) cir.setReturnValue(Visuals.color(Visuals.cfg.sky));
    }
}
