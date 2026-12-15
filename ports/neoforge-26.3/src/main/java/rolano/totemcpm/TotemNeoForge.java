package rolano.totemcpm;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import rolano.totemcpm.TotemConfig;

@net.neoforged.fml.common.Mod(value = "totem_cpm_compat", dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class TotemNeoForge
{
    public TotemNeoForge(net.neoforged.fml.ModContainer container) {
        container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class, (owner, parent) -> new SettingsScreen(parent));
    }

    private static final class SettingsScreen
    extends Screen {
        private final Screen parent;
        private boolean saveFailed;

        private SettingsScreen(Screen screen) {
            super(Component.translatable("totem_cpm_compat.settings"));
            this.parent = screen;
        }

        @Override
        protected void init() {
            int n = (this.width - 228) / 2;
            int n2 = this.height / 2;
            this.addRenderableWidget(CycleButton.onOffBuilder(TotemConfig.animations()).create(n, n2 - 16, 228, 20, Component.translatable("totem_cpm_compat.animations"), (cycleButton, bl) -> {
                this.saveFailed = !TotemConfig.setAnimations(bl);
            }));
            this.addRenderableWidget(CycleButton.onOffBuilder(TotemConfig.thirdPerson()).create(n, n2 + 8, 228, 20, Component.translatable("totem_cpm_compat.third_person"), (button, enabled) -> {
                this.saveFailed = !TotemConfig.setThirdPerson(enabled);
            }));
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose()).bounds(n, n2 + 52, 228, 20).build());
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
            super.extractRenderState(guiGraphicsExtractor, n, n2, f);
            guiGraphicsExtractor.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 38, -1);
            if (this.saveFailed) {
                guiGraphicsExtractor.centeredText(this.font, Component.translatable("totem_cpm_compat.save_failed"), this.width / 2, this.height / 2 + 33, -34953);
            }
        }

        @Override
        public void onClose() {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
