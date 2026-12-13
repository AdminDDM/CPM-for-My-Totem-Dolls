package rolano.totemcpm.mixin;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.CpmDollRenderer;

@Mixin(value={AvatarRenderer.class})
public abstract class AvatarContextMixin {
    @Inject(method={"<init>"}, at={@At(value="RETURN")})
    private void totemcpm$context(EntityRendererProvider.Context context, boolean bl, CallbackInfo callbackInfo) {
        CpmDollRenderer.remember(context);
    }
}

