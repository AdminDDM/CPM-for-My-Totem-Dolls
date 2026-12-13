package rolano.totemcpm;

import rolano.totemcpm.TotemConfig;

public interface TotemAnimationState {
    public boolean totemcpm$isTotem();

    public void totemcpm$setTotem();

    public static void mark(Object object) {
        if (object instanceof TotemAnimationState) {
            TotemAnimationState totemAnimationState = (TotemAnimationState)object;
            totemAnimationState.totemcpm$setTotem();
        }
    }

    public static boolean disabledFor(Object object) {
        TotemAnimationState totemAnimationState;
        return object instanceof TotemAnimationState && (totemAnimationState = (TotemAnimationState)object).totemcpm$isTotem() && !TotemConfig.animations();
    }
}

