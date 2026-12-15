package rolano.totemcpm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.minecraft.client.renderer.block.model.ItemTransform;
import org.joml.Vector3f;

final class DollDisplay {
    private static final ItemTransform STANDING_THIRD_PERSON_RIGHT_HAND = DollDisplay.pose(6.78f, 0.05f, -0.1f, 0.03f, 0.6f, 1.13f, 0.23f);
    private static final ItemTransform STANDING_THIRD_PERSON_LEFT_HAND = DollDisplay.pose(6.78f, 0.05f, -0.1f, 0.03f, 0.6f, 1.13f, 0.23f);
    private static final ItemTransform STANDING_FIRST_PERSON_RIGHT_HAND = DollDisplay.pose(-3.21f, -52.26f, -1.7f, -2.35f, 4.4f, 0.95f, 0.18f);
    private static final ItemTransform STANDING_FIRST_PERSON_LEFT_HAND = DollDisplay.pose(-3.21f, -52.26f, -1.7f, -2.35f, 4.4f, 0.95f, 0.18f);
    private static final ItemTransform STANDING_HEAD = DollDisplay.pose(0.0f, 0.0f, 0.0f, 0.0f, 16.5f, 0.0f, 1.0f);
    private static final ItemTransform SEATED_THIRD_PERSON_RIGHT_HAND = DollDisplay.pose(6.78f, 0.05f, -0.1f, 0.03f, 0.6f, 0.13f, 0.23f);
    private static final ItemTransform SEATED_THIRD_PERSON_LEFT_HAND = DollDisplay.pose(6.78f, 0.05f, -0.1f, 0.03f, 0.6f, 0.13f, 0.23f);
    private static final ItemTransform SEATED_FIRST_PERSON_RIGHT_HAND = DollDisplay.pose(-3.21f, -52.26f, -1.7f, -2.35f, 4.4f, 0.95f, 0.18f);
    private static final ItemTransform SEATED_FIRST_PERSON_LEFT_HAND = DollDisplay.pose(-3.19f, -52.26f, -1.7f, -2.35f, 4.4f, 0.95f, 0.18f);
    private static final ItemTransform SEATED_HEAD = DollDisplay.pose(-180.0f, 0.0f, -180.0f, 0.0f, 6.25f, 0.0f, 1.0f);

    private DollDisplay() {
    }

    private static ItemTransform pose(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return new ItemTransform(new Vector3f(f, f2, f3), new Vector3f(f4 / 16.0f, f5 / 16.0f, f6 / 16.0f), new Vector3f(f7));
    }

    static void apply(PoseStack poseStack, DollRenderContext dollRenderContext, boolean bl) {
        ItemTransform itemTransform = switch (dollRenderContext) {
            case DollRenderContext.D_THIRD_PERSON_RIGHT_HAND -> {
                if (bl) {
                    yield SEATED_THIRD_PERSON_RIGHT_HAND;
                }
                yield STANDING_THIRD_PERSON_RIGHT_HAND;
            }
            case DollRenderContext.D_THIRD_PERSON_LEFT_HAND -> {
                if (bl) {
                    yield SEATED_THIRD_PERSON_LEFT_HAND;
                }
                yield STANDING_THIRD_PERSON_LEFT_HAND;
            }
            case DollRenderContext.D_FIRST_PERSON_RIGHT_HAND -> {
                if (bl) {
                    yield SEATED_FIRST_PERSON_RIGHT_HAND;
                }
                yield STANDING_FIRST_PERSON_RIGHT_HAND;
            }
            case DollRenderContext.D_FIRST_PERSON_LEFT_HAND -> {
                if (bl) {
                    yield SEATED_FIRST_PERSON_LEFT_HAND;
                }
                yield STANDING_FIRST_PERSON_LEFT_HAND;
            }
            case DollRenderContext.D_HEAD -> {
                if (bl) {
                    yield SEATED_HEAD;
                }
                yield STANDING_HEAD;
            }
            default -> throw new IllegalArgumentException(dollRenderContext.name());
        };
        itemTransform.apply(dollRenderContext.isLeftHanded(), poseStack);
        if (dollRenderContext != DollRenderContext.D_THIRD_PERSON_LEFT_HAND
                && dollRenderContext != DollRenderContext.D_THIRD_PERSON_RIGHT_HAND) {
            poseStack.translate(0.5f, 0.5f, 0.5f);
        }
        poseStack.translate(0.0f, -0.626f, 0.0f);
        float f = 1.0666667f;
        poseStack.scale(f, f, f);
    }
}

