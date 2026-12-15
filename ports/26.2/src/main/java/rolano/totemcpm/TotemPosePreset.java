package rolano.totemcpm;

import com.tom.cpm.shared.animation.CustomPose;
import net.minecraft.client.resources.language.I18n;

public enum TotemPosePreset {
    STANDING("totem_standing", "totem_cpm_compat.pose.standing"),
    SEATED("totem_seated", "totem_cpm_compat.pose.seated");

    private final String id;
    private final String key;

    private TotemPosePreset(String string2, String string3) {
        this.id = string2;
        this.key = string3;
    }

    public String id() {
        return this.id;
    }

    public String label() {
        return I18n.get((String)this.key, (Object[])new Object[0]);
    }

    public static TotemPosePreset from(Object object) {
        if (!(object instanceof CustomPose)) {
            return null;
        }
        CustomPose customPose = (CustomPose)object;
        return TotemPosePreset.byId(customPose.getName());
    }

    public static TotemPosePreset byId(String string) {
        for (TotemPosePreset totemPosePreset : TotemPosePreset.values()) {
            if (!totemPosePreset.id.equals(string)) continue;
            return totemPosePreset;
        }
        return null;
    }

    public static TotemPosePreset selected(Object object) {
        TotemPosePreset totemPosePreset;
        if (object instanceof Choice) {
            Choice choice = (Choice)object;
            totemPosePreset = choice.totemcpm$getPreset();
        } else {
            totemPosePreset = null;
        }
        return totemPosePreset;
    }

    public static interface Choice {
        public TotemPosePreset totemcpm$getPreset();

        public void totemcpm$setPreset(TotemPosePreset var1);
    }
}
