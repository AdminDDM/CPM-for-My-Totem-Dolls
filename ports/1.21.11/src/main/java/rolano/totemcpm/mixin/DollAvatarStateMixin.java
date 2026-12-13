package rolano.totemcpm.mixin;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import rolano.totemcpm.DollAvatarStateAccess;

@Mixin(value={AvatarRenderState.class})
public abstract class DollAvatarStateMixin
implements DollAvatarStateAccess {
    @Unique
    private boolean totemcpm$doll;

    @Override
    public boolean totemcpm$isDoll() {
        return this.totemcpm$doll;
    }

    @Override
    public void totemcpm$markDoll() {
        this.totemcpm$doll = true;
    }
}

