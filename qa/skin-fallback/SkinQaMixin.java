package rolano.totemcpm.mixin;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.SkinQa;
@Mixin(Minecraft.class)
public abstract class SkinQaMixin {
    @Inject(method="tick",at=@At("TAIL"))
    private void mtdqa$tick(CallbackInfo ci){SkinQa.tick((Minecraft)(Object)this);}
}
