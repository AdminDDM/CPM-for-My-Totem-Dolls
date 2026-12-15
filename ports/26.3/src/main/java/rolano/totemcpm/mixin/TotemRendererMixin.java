package rolano.totemcpm.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.lopymine.mtd.doll.renderer.TotemDollRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import rolano.totemcpm.CpmDollRenderer;
import rolano.totemcpm.TotemName;
import rolano.totemcpm.TotemConfig;

@Mixin(value={TotemDollRenderer.class}, remap=false)
public abstract class TotemRendererMixin {
    @WrapMethod(method={"submitItem"})
    private static boolean totemcpm$render(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, DollRenderContext dollRenderContext, String renderId, ItemStack itemStack, int n, int n2, int n3, Operation<Boolean> operation) {
        if (totemcpm$hide(dollRenderContext) && TotemDollRenderer.canSubmit(itemStack)) return true;
        TotemName totemName = TotemName.parse(itemStack);
        if (totemName != null && TotemDollRenderer.canSubmit(itemStack) && CpmDollRenderer.submit(submitNodeCollector, poseStack, dollRenderContext, totemName, n, n3)) {
            return true;
        }
        return operation.call(new Object[]{submitNodeCollector, poseStack, dollRenderContext, renderId, itemStack, n, n2, n3});
    }
    private static boolean totemcpm$hide(DollRenderContext context) {
        return !TotemConfig.thirdPerson()
                && (context == DollRenderContext.D_THIRD_PERSON_LEFT_HAND
                || context == DollRenderContext.D_THIRD_PERSON_RIGHT_HAND);
    }
}
