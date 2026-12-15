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
    private static void totemcpm$render(PoseStack pose, ItemStack stack, DollRenderContext type, int light, int overlay, int seed, MultiBufferSource buffer, CallbackInfoReturnable<Boolean> cir) {
        if (totemcpm$try(pose, stack, type, light, overlay, buffer)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderAnyway", at = @At("HEAD"), cancellable = true)
    private static void totemcpm$renderAnyway(PoseStack pose, ItemStack stack, DollRenderContext type, int light, int overlay, int seed, MultiBufferSource buffer, CallbackInfo ci) {
        if (totemcpm$try(pose, stack, type, light, overlay, buffer)) {
            ci.cancel();
        }
    }

    private static boolean totemcpm$try(PoseStack pose, ItemStack stack, DollRenderContext type, int light, int overlay, MultiBufferSource buffer) {
        if (totemcpm$hide(type) && TotemDollRenderer.canRender(stack)) return true;
        TotemName name = TotemName.parse(stack);
        return name != null && TotemDollRenderer.canRender(stack) && CpmDollRenderer.render(pose, buffer, type, name, light, overlay);
    }
    private static boolean totemcpm$hide(DollRenderContext context) {
        return !TotemConfig.thirdPerson()
                && (context == DollRenderContext.D_THIRD_PERSON_LEFT_HAND
                || context == DollRenderContext.D_THIRD_PERSON_RIGHT_HAND);
    }
}
