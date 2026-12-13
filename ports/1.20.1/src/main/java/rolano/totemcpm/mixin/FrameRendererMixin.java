package rolano.totemcpm.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import rolano.totemcpm.CpmDollRenderer;

@Mixin(ItemFrameRenderer.class)
public abstract class FrameRendererMixin {
    @WrapMethod(method = "render(Lnet/minecraft/world/entity/decoration/ItemFrame;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void totemcpm$frame(ItemFrame frame, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, Operation<Void> original) {
        CpmDollRenderer.frame(frame.getDirection(), frame.getRotation());
        try {
            original.call(frame, yaw, partialTick, pose, buffers, light);
        } finally {
            CpmDollRenderer.frame(null, 0);
        }
    }
}
