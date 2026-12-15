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
    @WrapMethod(method={"submit"})
    private static boolean totemcpm$render(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, ItemStack itemStack, DollRenderContext dollRenderContext, int n, int n2, int n3, Operation<Boolean> operation) {
        if (!TotemConfig.thirdPerson()
                && (dollRenderContext == DollRenderContext.D_THIRD_PERSON_LEFT_HAND
                || dollRenderContext == DollRenderContext.D_THIRD_PERSON_RIGHT_HAND)
                && TotemDollRenderer.canSubmit(itemStack)) {
            return true;
        }
        TotemName totemName = TotemName.parse(itemStack);
        if (totemName != null && TotemDollRenderer.canSubmit(itemStack) && CpmDollRenderer.submit(submitNodeCollector, poseStack, dollRenderContext, totemName, n, n3)) {
            return true;
        }
        return operation.call(new Object[]{submitNodeCollector, poseStack, itemStack, dollRenderContext, n, n2, n3});
    }
}

