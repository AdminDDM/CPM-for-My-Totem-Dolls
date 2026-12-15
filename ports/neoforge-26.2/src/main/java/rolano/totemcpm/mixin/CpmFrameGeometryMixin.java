package rolano.totemcpm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tom.cpl.render.RecordBuffer;
import com.tom.cpl.render.VBuffers;
import com.tom.cpm.client.SelfRenderer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.CpmDollRenderer;

@Mixin(value={SelfRenderer.RenderCollector.class}, remap=false)
public abstract class CpmFrameGeometryMixin {
    @Shadow
    @Final
    private PoseStack pose;

    @Inject(method={"submitVanilla"}, at={@At(value="HEAD")})
    private void totemcpm$measureVanilla(ModelPart modelPart, CallbackInfo callbackInfo) {
        CpmDollRenderer.measureFramePart(modelPart, this.pose);
    }

    @Inject(method={"lambda$recordBuffer$1"}, at={@At(value="HEAD")})
    private void totemcpm$measure(VBuffers.NativeRenderType nativeRenderType, RecordBuffer recordBuffer, CallbackInfo callbackInfo) {
        CpmDollRenderer.measureFrameVertices(recordBuffer, this.pose);
    }

    @Inject(method={"lambda$recordBuffer$0"}, at={@At(value="HEAD")})
    private void totemcpm$measureDirect(SubmitNodeCollector submitNodeCollector, VBuffers.NativeRenderType nativeRenderType, RecordBuffer recordBuffer, CallbackInfo callbackInfo) {
        CpmDollRenderer.measureFrameVertices(recordBuffer, this.pose);
    }
}
