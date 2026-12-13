package rolano.totemcpm.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rolano.totemcpm.TotemPosePreset;

@Mixin(targets={"com.tom.cpm.shared.editor.gui.popup.AnimationSettingsPopup$AnimType"}, remap=false)
public abstract class CpmTotemPoseChoiceMixin
implements TotemPosePreset.Choice {
    @Unique
    private TotemPosePreset totemcpm$preset;

    @Override
    public TotemPosePreset totemcpm$getPreset() {
        return this.totemcpm$preset;
    }

    @Override
    public void totemcpm$setPreset(TotemPosePreset totemPosePreset) {
        this.totemcpm$preset = totemPosePreset;
    }

    @Inject(method={"toString"}, at={@At(value="HEAD")}, cancellable=true)
    private void totemcpm$label(CallbackInfoReturnable<String> callbackInfoReturnable) {
        if (this.totemcpm$preset != null) {
            callbackInfoReturnable.setReturnValue(this.totemcpm$preset.label());
        }
    }
}

