package rolano.totemcpm;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "totem_cpm_compat", dist = Dist.CLIENT)
public final class TotemNeoForge {
    public TotemNeoForge(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (mod, parent) -> TotemModMenu.create(parent));
    }
}
