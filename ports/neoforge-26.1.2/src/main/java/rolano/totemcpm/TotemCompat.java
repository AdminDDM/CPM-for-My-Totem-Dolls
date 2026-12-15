package rolano.totemcpm;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "totem_cpm_compat", dist = Dist.CLIENT)
public final class TotemCompat {
    public TotemCompat(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (sender, parent) -> new TotemSettingsScreen(parent));
    }
}
