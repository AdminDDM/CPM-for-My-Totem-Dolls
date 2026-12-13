package rolano.totemcpm.mixin;

import com.mojang.math.Axis;
import net.lopymine.mtd.doll.renderer.TotemDollRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.CpmDollRenderer;
import rolano.totemcpm.TotemName;

@Mixin(value={GuiGraphicsExtractor.class}, priority=1200)
public abstract class GuiItemMixin {
    @Inject(method={"item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void totemcpm$icon(LivingEntity livingEntity, Level level, ItemStack itemStack, int n, int n2, int n3, CallbackInfo callbackInfo) {
        TotemName totemName = TotemName.parse(itemStack);
        if (totemName == null || !TotemDollRenderer.canSubmit(itemStack)) {
            return;
        }
        CpmDollRenderer.Preview preview = CpmDollRenderer.preview(totemName, 0xF000F0, 0);
        if (preview == null) {
            return;
        }
        preview.state().bodyRot = 165.0f;
        GuiGraphicsExtractor guiGraphicsExtractor = (GuiGraphicsExtractor)((Object)this);
        Vector2f vector2f = guiGraphicsExtractor.pose().transformPosition(n, n2, new Vector2f());
        Vector2f vector2f2 = guiGraphicsExtractor.pose().transformPosition(n + 16, n2 + 16, new Vector2f());
        int n4 = Math.round(Math.min(vector2f.x, vector2f2.x));
        int n5 = Math.round(Math.min(vector2f.y, vector2f2.y));
        int n6 = Math.round(Math.max(vector2f.x, vector2f2.x));
        int n7 = Math.round(Math.max(vector2f.y, vector2f2.y));
        if (n6 <= n4 || n7 <= n5) {
            return;
        }
        guiGraphicsExtractor.entity(preview.state(), (float)Math.min(n6 - n4, n7 - n5) * 0.46f, new Vector3f(0.0f, totemName.seated() ? 0.94f : 0.89f, 0.0f), Axis.ZP.rotationDegrees(180.0f), null, n4, n5, n6, n7);
        callbackInfo.cancel();
    }
}

