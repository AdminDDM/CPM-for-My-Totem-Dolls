package rolano.totemcpm.mixin;

import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets={"com.tom.cpm.client.CPMOrderedSubmitNodeCollector"}, remap=false)
public interface CpmCollectorAccess {
    @Accessor(value="collector")
    public OrderedSubmitNodeCollector totemcpm$getDelegate();
}

