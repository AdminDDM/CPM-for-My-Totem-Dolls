package rolano.totemcpm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.CpmDollRenderer;

@Mixin(SubmitNodeCollection.class)
abstract class VanillaFrameGeometryMixin {
    @Inject(method = "submitModel", at = @At("HEAD"))
    private <S> void totemcpm$measure(Model<? super S> model, S state, PoseStack pose,
                                     RenderType type, int light, int overlay, int color,
                                     TextureAtlasSprite sprite, int outline,
                                     ModelFeatureRenderer.CrumblingOverlay crumbling, CallbackInfo ci) {
        CpmDollRenderer.measureVanilla(model, state, pose);
    }
}
