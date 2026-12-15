package rolano.totemcpm.mixin;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.CpmDollRenderer;

@Mixin(PlayerRenderer.class)
public abstract class RendererContextMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void totemcpm$context(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        CpmDollRenderer.remember(context);
    }
}
