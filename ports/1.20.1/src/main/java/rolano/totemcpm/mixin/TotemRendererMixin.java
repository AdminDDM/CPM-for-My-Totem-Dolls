package rolano.totemcpm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.lopymine.mtd.doll.renderer.TotemDollRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rolano.totemcpm.CpmDollRenderer;
import rolano.totemcpm.TotemName;
import rolano.totemcpm.TotemConfig;

@Mixin(value = TotemDollRenderer.class, remap = false)
public abstract class TotemRendererMixin {
    @Inject(method = "sentRenderRequest", at = @At("HEAD"), cancellable = true)
    private static void totemcpm$render(PoseStack pose, ItemStack stack, DollRenderContext context, int light, int overlay, int seed, MultiBufferSource buffers, CallbackInfoReturnable<Boolean> callback) {
        if (totemcpm$hide(context) && TotemDollRenderer.canRender(stack)) {
            callback.setReturnValue(true);
            return;
        }
        TotemName name = TotemName.parse(stack);
        if (name != null && TotemDollRenderer.canRender(stack) && CpmDollRenderer.render(pose, buffers, context, name, light, overlay)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "renderAnyway", at = @At("HEAD"), cancellable = true)
    private static void totemcpm$renderAny(PoseStack pose, ItemStack stack, DollRenderContext context, int light, int overlay, int seed, MultiBufferSource buffers, CallbackInfo callback) {
        if (totemcpm$hide(context) && TotemDollRenderer.canRender(stack)) {
            callback.cancel();
            return;
        }
        if (CpmDollRenderer.render(pose, buffers, context, TotemName.parse(stack), light, overlay)) {
            callback.cancel();
        }
    }
    private static boolean totemcpm$hide(DollRenderContext context) {
        return !TotemConfig.thirdPerson()
                && (context == DollRenderContext.D_THIRD_PERSON_LEFT_HAND
                || context == DollRenderContext.D_THIRD_PERSON_RIGHT_HAND);
    }
}
