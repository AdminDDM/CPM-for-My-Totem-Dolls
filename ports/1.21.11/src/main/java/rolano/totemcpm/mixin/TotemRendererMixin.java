package rolano.totemcpm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.lopymine.mtd.doll.renderer.TotemDollRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rolano.totemcpm.CpmDollRenderer;
import rolano.totemcpm.DollItemSubmission;
import rolano.totemcpm.TotemName;

@Mixin(value=TotemDollRenderer.class, remap=false)
public abstract class TotemRendererMixin {
    @Inject(method="sentRenderRequest", at=@At("HEAD"), cancellable=true)
    private static void totemcpm$render(PoseStack pose, ItemStack stack, DollRenderContext context, int light, int overlay, int outline, MultiBufferSource buffer, CallbackInfoReturnable<Boolean> callback) {
        SubmitNodeCollector collector = DollItemSubmission.get();
        if (collector == null) return;
        TotemName name = TotemName.parse(stack);
        if (name != null && TotemDollRenderer.canRender(stack) && CpmDollRenderer.submit(DollItemSubmission.base(collector), pose, context, name, light, outline)) {
            callback.setReturnValue(true);
        }
    }
}
