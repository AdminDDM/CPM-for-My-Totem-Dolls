package rolano.totemcpm.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import rolano.totemcpm.DollItemSubmission;

@Mixin(ItemStackRenderState.class)
public abstract class TotemSubmitMixin {
    @WrapMethod(method="submit")
    private void totemcpm$capture(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outline, Operation<Void> original) {
        SubmitNodeCollector previous = DollItemSubmission.get();
        DollItemSubmission.set(collector);
        try {
            original.call(pose, collector, light, overlay, outline);
        } finally {
            DollItemSubmission.set(previous);
        }
    }
}
