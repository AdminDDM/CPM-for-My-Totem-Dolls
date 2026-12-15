package rolano.totemcpm.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import rolano.totemcpm.DollAvatarStateAccess;

@Mixin(value={CapeLayer.class})
public abstract class CapeLayerMixin {
    @WrapMethod(method={"submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V"})
    private void totemcpm$hideCape(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, AvatarRenderState avatarRenderState, float f, float f2, Operation<Void> operation) {
        if (!((DollAvatarStateAccess)avatarRenderState).totemcpm$isDoll()) {
            operation.call(new Object[]{poseStack, submitNodeCollector, n, avatarRenderState, Float.valueOf(f), Float.valueOf(f2)});
        }
    }
}
