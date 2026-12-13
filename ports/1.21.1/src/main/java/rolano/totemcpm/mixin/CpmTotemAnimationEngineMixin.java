package rolano.totemcpm.mixin;

import com.tom.cpm.shared.animation.AnimationEngine;
import com.tom.cpm.shared.animation.AnimationHandler;
import com.tom.cpm.shared.animation.AnimationRegistry;
import com.tom.cpm.shared.animation.AnimationState;
import com.tom.cpm.shared.animation.AnimationTrigger;
import com.tom.cpm.shared.animation.CustomPose;
import com.tom.cpm.shared.animation.PersistentAnimationState;
import com.tom.cpm.shared.config.Player;
import com.tom.cpm.shared.definition.ModelDefinition;
import java.util.Comparator;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.totemcpm.TotemAnimationState;
import rolano.totemcpm.TotemPosePreset;

@Mixin(value={AnimationEngine.class}, remap=false)
public abstract class CpmTotemAnimationEngineMixin {
    @Shadow
    public abstract long getTime();

    @Inject(method={"prepareAnimations"}, at={@At(value="HEAD")}, cancellable=true)
    private void totemcpm$stopTextureTicks(PersistentAnimationState persistentAnimationState, AnimationState animationState, ModelDefinition modelDefinition, CallbackInfo callbackInfo) {
        if (TotemAnimationState.disabledFor(animationState)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"handleAnimation"}, at={@At(value="HEAD")}, cancellable=true)
    private void totemcpm$renderPose(AnimationState animationState, Player<?> player, ModelDefinition modelDefinition, CallbackInfo callbackInfo) {
        List<AnimationTrigger> list;
        TotemAnimationState totemAnimationState;
        AnimationState animationState2 = animationState;
        if (!(animationState2 instanceof TotemAnimationState) || !(totemAnimationState = (TotemAnimationState)((Object)animationState2)).totemcpm$isTotem()) {
            return;
        }
        boolean bl = TotemAnimationState.disabledFor(animationState);
        TotemPosePreset totemPosePreset = animationState.riding ? TotemPosePreset.SEATED : TotemPosePreset.STANDING;
        AnimationRegistry animationRegistry = modelDefinition.getAnimations();
        CustomPose customPose = animationRegistry.getCustomPoses().get(totemPosePreset.id());
        List<AnimationTrigger> list2 = list = customPose == null ? List.of() : animationRegistry.getPoseAnimations(customPose);
        if (bl) {
            modelDefinition.resetAnimationPos();
            if (!list.isEmpty()) {
                animationState.currentPose = customPose;
                list.stream().filter(animationTrigger -> animationTrigger.canPlay(animationState, AnimationEngine.AnimationMode.PLAYER)).flatMap(animationTrigger -> animationTrigger.animations.stream()).distinct().sorted(Comparator.comparingInt(iAnimation -> iAnimation.getPriority(AnimationEngine.AnimationMode.PLAYER))).forEach(iAnimation -> {
                    iAnimation.prepare(AnimationEngine.AnimationMode.PLAYER);
                    iAnimation.animate(animationState, 0L, modelDefinition, AnimationEngine.AnimationMode.PLAYER);
                });
            }
            callbackInfo.cancel();
        } else if (!list.isEmpty()) {
            animationState.currentPose = customPose;
            AnimationHandler animationHandler = player.getAnimationHandler(AnimationEngine.AnimationMode.PLAYER);
            animationHandler.addAnimations(animationState, list, customPose);
            animationHandler.animate(animationState, this.getTime());
            callbackInfo.cancel();
        }
    }
}

