package rolano.totemcpm.mixin;

import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import rolano.totemcpm.FrameStateAccess;
import rolano.totemcpm.TotemName;

@Mixin(value={ItemFrameRenderState.class})
public abstract class FrameStateMixin
implements FrameStateAccess {
    @Unique
    private TotemName totemcpm$name;

    @Override
    public TotemName totemcpm$getName() {
        return this.totemcpm$name;
    }

    @Override
    public void totemcpm$setName(TotemName totemName) {
        this.totemcpm$name = totemName;
    }
}

