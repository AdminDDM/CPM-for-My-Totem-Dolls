package rolano.totemcpm.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.tom.cpl.gui.IGui;
import com.tom.cpl.gui.elements.Checkbox;
import com.tom.cpl.gui.elements.DropDownBox;
import com.tom.cpl.gui.elements.ListPicker;
import com.tom.cpl.gui.elements.TextField;
import com.tom.cpl.util.NamedElement;
import com.tom.cpm.shared.animation.AnimationType;
import com.tom.cpm.shared.editor.Editor;
import com.tom.cpm.shared.editor.gui.popup.AnimationSettingsPopup;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.TotemPosePreset;

@Mixin(value={AnimationSettingsPopup.class}, remap=false)
public abstract class CpmTotemPoseEditorMixin {
    @Unique
    private Map<TotemPosePreset, Object> totemcpm$choices;

    @ModifyArg(method={"<init>"}, at=@At(value="INVOKE", ordinal=0, target="Lcom/tom/cpl/gui/elements/ListPicker;<init>(Lcom/tom/cpl/gui/Frame;Ljava/util/List;)V"), index=1)
    private List<?> totemcpm$addChoices(List<?> list) {
        try {
            Class<?> clazz = Class.forName("com.tom.cpm.shared.editor.gui.popup.AnimationSettingsPopup$AnimType");
            Constructor<?> constructor = clazz.getDeclaredConstructor(AnimationSettingsPopup.class, AnimationType.class);
            constructor.setAccessible(true);
            ArrayList arrayList = new ArrayList(list);
            this.totemcpm$choices = new EnumMap<TotemPosePreset, Object>(TotemPosePreset.class);
            for (TotemPosePreset totemPosePreset : TotemPosePreset.values()) {
                Object obj = constructor.newInstance(new Object[]{this, AnimationType.CUSTOM_POSE});
                ((TotemPosePreset.Choice)obj).totemcpm$setPreset(totemPosePreset);
                this.totemcpm$choices.put(totemPosePreset, obj);
                arrayList.add(obj);
            }
            return arrayList;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("Could not add CPM totem pose choices", reflectiveOperationException);
        }
    }

    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void totemcpm$restoreChoice(IGui iGui, Editor editor, boolean bl, CallbackInfo callbackInfo, @Local(ordinal=0) ListPicker<Object> listPicker, @Local TextField textField) {
        if (!bl || editor.selectedAnim == null) {
            return;
        }
        TotemPosePreset totemPosePreset = TotemPosePreset.from(editor.selectedAnim.pose);
        if (totemPosePreset == null) {
            return;
        }
        listPicker.setSelected(this.totemcpm$choices.get((Object)totemPosePreset));
        textField.setText(totemPosePreset.id());
        textField.setEnabled(false);
    }

    @Inject(method={"lambda$new$12"}, at={@At(value="TAIL")})
    private static void totemcpm$bindChoice(ListPicker<?> listPicker, Checkbox checkbox, Checkbox checkbox2, Checkbox checkbox3, boolean bl, NamedElement.NameMapper<?> nameMapper, DropDownBox<?> dropDownBox, TextField textField, ListPicker<?> listPicker2, Checkbox checkbox4, Checkbox checkbox5, CallbackInfo callbackInfo) {
        TotemPosePreset totemPosePreset = TotemPosePreset.selected(listPicker.getSelected());
        textField.setEnabled(totemPosePreset == null);
        if (totemPosePreset != null) {
            textField.setText(totemPosePreset.id());
        } else if (TotemPosePreset.byId(textField.getText()) != null) {
            textField.setText("");
        }
    }

    @Inject(method={"lambda$new$18"}, at={@At(value="HEAD")})
    private void totemcpm$applyChoice(TextField textField, ListPicker<?> listPicker, ListPicker<?> listPicker2, Checkbox checkbox, Checkbox checkbox2, DropDownBox<?> dropDownBox, Checkbox checkbox3, Checkbox checkbox4, Checkbox checkbox5, Checkbox checkbox6, boolean bl, Editor editor, CallbackInfo callbackInfo) {
        TotemPosePreset totemPosePreset = TotemPosePreset.selected(listPicker.getSelected());
        if (totemPosePreset == null) {
            return;
        }
        textField.setText(totemPosePreset.id());
        checkbox3.setSelected(false);
        checkbox4.setSelected(false);
        checkbox6.setSelected(true);
    }
}

