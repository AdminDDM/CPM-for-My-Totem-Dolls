package rolano.totemcpm.mixin;

import com.tom.cpl.render.RecordBuffer;
import com.tom.cpl.render.VertexBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rolano.totemcpm.CpmDollRenderer;

@Mixin(value={RecordBuffer.class}, remap=false)
public abstract class CpmFrameVertexMixin {
    @Inject(method={"pos(FFF)Lcom/tom/cpl/render/VertexBuffer;"}, at={@At(value="HEAD")})
    private void totemcpm$record(float f, float f2, float f3, CallbackInfoReturnable<VertexBuffer> callbackInfoReturnable) {
        CpmDollRenderer.recordFrameVertex((RecordBuffer)((Object)this), f, f2, f3);
    }
}

