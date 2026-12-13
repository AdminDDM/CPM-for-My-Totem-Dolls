package rolano.totemcpm.mixin;

import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import rolano.totemcpm.mixin.CpmCollectorAccess;

@Mixin(targets={"net.lopymine.mtd.renderer.TotemDollFeatureRenderer"}, remap=false)
public abstract class TotemSubmitMixin {
    @ModifyVariable(method={"submit"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0)
    private static SubmitNodeCollector totemcpm$unwrap(SubmitNodeCollector submitNodeCollector) {
        OrderedSubmitNodeCollector collector = submitNodeCollector;
        for (int i = 0; i < 8 && collector instanceof CpmCollectorAccess access; ++i) {
            collector = access.totemcpm$getDelegate();
        }
        return collector instanceof SubmitNodeStorage storage ? storage : submitNodeCollector;
    }
}

