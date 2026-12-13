package rolano.totemcpm.mixin;

import net.lopymine.mtd.tag.manager.TagsManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rolano.totemcpm.TotemName;

@Mixin(value={TagsManager.class}, remap=false)
public abstract class TagsMixin {
    @Inject(method={"getTagsFromName"}, at={@At(value="HEAD")}, cancellable=true)
    private static void totemcpm$tags(String string, CallbackInfoReturnable<String> callbackInfoReturnable) {
        TotemName totemName = TotemName.parse(string);
        if (totemName != null) {
            callbackInfoReturnable.setReturnValue(totemName.seated() ? "k" : null);
        }
    }
}

