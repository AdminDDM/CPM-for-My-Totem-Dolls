package rolano.totemcpm.mixin;

import com.tom.cpm.shared.animation.AnimationState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import rolano.totemcpm.TotemAnimationState;

@Mixin(value={AnimationState.class}, remap=false)
public abstract class CpmTotemAnimationStateMixin
implements TotemAnimationState {
    @Unique
    private boolean totemcpm$totem;

    @Override
    public boolean totemcpm$isTotem() {
        return this.totemcpm$totem;
    }

    @Override
    public void totemcpm$setTotem() {
        this.totemcpm$totem = true;
    }
}

