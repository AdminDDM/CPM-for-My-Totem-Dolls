package rolano.totemcpm;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("totem_cpm_compat")
public final class ForgeTotemMod {
    public ForgeTotemMod() {
        if (FMLEnvironment.dist == Dist.CLIENT) Client.register();
    }

    private static final class Client {
        static void register() {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class,
                () -> new ConfigScreenFactory((minecraft, parent) -> TotemModMenu.create(parent)));
        }
    }
}
