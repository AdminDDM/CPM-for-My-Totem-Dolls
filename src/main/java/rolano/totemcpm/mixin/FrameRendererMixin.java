package rolano.totemcpm.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.mtd.config.MyTotemDollConfig;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.CpmDollRenderer;
import rolano.totemcpm.FrameStateAccess;
import rolano.totemcpm.TotemName;

@Mixin(value={ItemFrameRenderer.class})
public abstract class FrameRendererMixin {
    @Inject(method={"extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V"}, at={@At(value="TAIL")})
    private void totemcpm$remember(ItemFrame itemFrame, ItemFrameRenderState itemFrameRenderState, float f, CallbackInfo callbackInfo) {
        ((FrameStateAccess)((Object)itemFrameRenderState)).totemcpm$setName(MyTotemDollConfig.getInstance().isModEnabled() ? TotemName.parse(itemFrame.getItem()) : null);
    }

    @ModifyExpressionValue(method={"submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/renderer/item/ItemStackRenderState;isEmpty()Z")})
    private boolean totemcpm$include(boolean bl, @Local(argsOnly=true) ItemFrameRenderState itemFrameRenderState) {
        return bl && ((FrameStateAccess)((Object)itemFrameRenderState)).totemcpm$getName() == null;
    }

    @WrapOperation(method={"submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V")})
    private void totemcpm$render(ItemStackRenderState itemStackRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, int n2, int n3, Operation<Void> operation, @Local(argsOnly=true) ItemFrameRenderState itemFrameRenderState) {
        TotemName totemName = ((FrameStateAccess)((Object)itemFrameRenderState)).totemcpm$getName();
        if (totemName != null && CpmDollRenderer.submit(submitNodeCollector, poseStack, DollRenderContext.D_FIXED, totemName, n, n3, itemFrameRenderState.direction, itemFrameRenderState.rotation)) {
            return;
        }
        operation.call(itemStackRenderState, poseStack, submitNodeCollector, n, n2, n3);
    }
}

