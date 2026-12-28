package rolano.totemcpm;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tom.cpm.client.CustomPlayerModelsClient;
import com.tom.cpm.client.ModelTexture;
import com.tom.cpm.client.PlayerProfile;
import com.tom.cpm.client.PlayerRenderManager;
import com.tom.cpm.shared.animation.AnimationEngine;
import com.tom.cpm.shared.animation.AnimationState;
import com.tom.cpm.shared.animation.ServerAnimationState;
import com.tom.cpm.shared.config.Player;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.definition.ModelDefinitionLoader;
import com.tom.cpm.shared.model.SkinType;
import com.tom.cpm.shared.model.TextureSheetType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.component.ResolvableProfile;
import com.mojang.authlib.properties.PropertyMap;
import java.util.UUID;
import java.util.WeakHashMap;
import net.lopymine.mtd.config.MyTotemDollConfig;
import net.lopymine.mtd.config.rendering.HandRenderingConfig;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.PlayerSkin;
import org.slf4j.LoggerFactory;

public final class CpmDollRenderer {
    private static EntityRendererProvider.Context context;
    private static PlayerModel<net.minecraft.world.entity.player.Player> wide;
    private static PlayerModel<net.minecraft.world.entity.player.Player> slim;
    private static boolean drawing;
    private static boolean warned;
    private static Object world;
    private static long generation;
    private static Direction frameDirection;
    private static int frameRotation;
    private static final Map<ModelDefinition, FrameContact.Fit[]> frameFits = new WeakHashMap<>();
    private static final FrameContact.Fit[] vanillaFrameFits =
            {new FrameContact.Fit(), new FrameContact.Fit(), new FrameContact.Fit(), new FrameContact.Fit()};
    private static final Map<String, CompletableFuture<ResolvableProfile>> names = new LinkedHashMap<>(64, 0.75f, true);
    private static final Map<DollKey, Source> sources = new LinkedHashMap<>();

    private CpmDollRenderer() {
    }

    public static void remember(EntityRendererProvider.Context current) {
        if (context != current) {
            context = current;
            wide = slim = null;
            warned = false;
        }
    }

    public static void frame(Direction direction, int rotation) {
        frameDirection = direction;
        frameRotation = rotation;
    }

    private static Target find(Minecraft mc, String nickname) {
        if (mc.level != null) {
            for (AbstractClientPlayer player : mc.level.players()) {
                if (player.getGameProfile().getName().equalsIgnoreCase(nickname)) {
                    return new Target(PlayerProfile.getPlayerProfile(player), player.getSkin());
                }
            }
        }
        if (mc.getConnection() != null) {
            for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
                if (info.getProfile().getName().equalsIgnoreCase(nickname)) {
                    return new Target(info.getProfile(), info.getSkin());
                }
            }
        }
        String key = nickname.toLowerCase(Locale.ROOT);
        if (names.size() >= 128 && !names.containsKey(key)) {
            names.remove(names.keySet().iterator().next());
        }
        ResolvableProfile profile = names.computeIfAbsent(key, k -> new ResolvableProfile(Optional.of(k), Optional.empty(), new PropertyMap()).resolve().exceptionally(error -> null)).getNow(null);
        if (profile == null || profile.id().isEmpty()) {
            return null;
        }
        GameProfile resolved = profile.gameProfile();
        return new Target(resolved, mc.getSkinManager().getInsecureSkin(resolved));
    }

    private static Doll find(TotemName name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != world) {
            world = mc.level;
            sources.clear();
            frameFits.clear();
            names.clear();
        }
        Target target = find(mc, name.nick());
        if (target == null) return fallback(name, null);
        ModelDefinitionLoader<GameProfile> loader = CustomPlayerModelsClient.mc.getDefinitionLoader();
        Player<?> original = loader.loadPlayer(target.profile(), "player");
        ModelDefinition definition = original == null ? null : original.getModelDefinition();
        if (definition == null) return fallback(name, target.skin());
        DollKey key = new DollKey(target.profile().getId(), name.seated());
        Source source = sources.get(key);
        if (source == null || source.definition() != definition) {
            if (sources.size() >= 128 && !sources.containsKey(key)) {
                sources.remove(sources.keySet().iterator().next());
            }
            source = new Source(definition, "totem_cpm_compat:" + (name.seated() ? "sitting:" : "standing:") + ++generation);
            sources.put(key, source);
        }
        Player<?> doll = loader.loadPlayer(target.profile(), source.unique());
        ModelDefinition dollDefinition = doll == null ? null : doll.getModelDefinition();
        return dollDefinition == null || dollDefinition == definition ? fallback(name, target.skin()) : new Doll(doll, dollDefinition, target.skin());
    }

    private static Doll fallback(TotemName name, PlayerSkin original) {
        boolean slim = original == null ? (name.nick().toLowerCase(Locale.ROOT).hashCode() & 1) != 0
                : original.model() == PlayerSkin.Model.SLIM;
        if (original != null && !(original.texture().getNamespace().equals("minecraft")
                && original.texture().getPath().startsWith("textures/entity/player/"))) {
            return new Doll(null, null, original);
        }
        var texture = net.minecraft.resources.ResourceLocation.withDefaultNamespace(
                slim ? "textures/entity/player/slim/alex.png" : "textures/entity/player/wide/steve.png");
        return new Doll(null, null, new PlayerSkin(texture, null, null, null,
                slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, false));
    }

    public static boolean render(PoseStack pose, MultiBufferSource buffers, DollRenderContext type, TotemName name, int light, int overlay) {
        if (drawing || context == null || buffers == null || CustomPlayerModelsClient.mc == null || !Player.isEnableRendering()) {
            return false;
        }
        drawing = true;
        pose.pushPose();
        try {
            Doll doll = find(name);
            if (doll == null) {
                return false;
            }
            FrameContact.Fit fit = null;
            if (type == DollRenderContext.D_FIXED && frameDirection == Direction.UP) {
                if (doll.definition() == null) {
                    fit = vanillaFrameFits[(doll.skin().model() == PlayerSkin.Model.SLIM ? 2 : 0) + (name.seated() ? 1 : 0)];
                } else {
                    fit = frameFits.computeIfAbsent(doll.definition(),
                            unused -> new FrameContact.Fit[] {new FrameContact.Fit(), new FrameContact.Fit()})[name.seated() ? 1 : 0];
                }
            }
            transform(pose, type, name.seated(), fit);
            FrameContact probe = fit == null ? null : fit.probe;
            renderModel(pose, probe == null ? buffers : probe.wrap(buffers), doll, name.seated(), type, light, overlay);
            if (probe != null) {
                fit.update(probe);
                fit.probe = null;
            }
            return true;
        } catch (RuntimeException | LinkageError error) {
            if (!warned) {
                warned = true;
                LoggerFactory.getLogger("CPM for My Totem Dolls").warn("Could not render a CPM totem", error);
            }
            return false;
        } finally {
            pose.popPose();
            drawing = false;
        }
    }

    private static void renderModel(PoseStack pose, MultiBufferSource buffers, Doll doll, boolean seated, DollRenderContext type, int light, int overlay) {
        SkinType skinType = doll.definition() == null ? SkinType.UNKNOWN : doll.definition().getSkinType();
        boolean thin = skinType == SkinType.SLIM || skinType == SkinType.UNKNOWN && doll.skin().model() == PlayerSkin.Model.SLIM;
        var model = model(thin);
        model.young = switch (type) {
            case D_FIRST_PERSON_LEFT_HAND, D_FIRST_PERSON_RIGHT_HAND,
                 D_THIRD_PERSON_LEFT_HAND, D_THIRD_PERSON_RIGHT_HAND, D_FIXED -> false;
            default -> true;
        };
        model.riding = seated;
        boolean referencePose = !model.young;
        model.rightArm.xRot = model.leftArm.xRot = referencePose && seated ? -0.62831855f : 0f;
        model.rightArm.yRot = model.leftArm.yRot = 0f;
        model.rightArm.zRot = referencePose ? 0.1f : 0f;
        model.leftArm.zRot = -model.rightArm.zRot;
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
        model.rightLeg.xRot = model.leftLeg.xRot = seated ? -1.4137167f : 0f;
        model.rightLeg.yRot = seated ? 0.31415927f : referencePose ? 0.005f : 0f;
        model.leftLeg.yRot = -model.rightLeg.yRot;
        model.rightLeg.zRot = seated ? 0.07853982f : referencePose ? 0.005f : 0f;
        model.leftLeg.zRot = -model.rightLeg.zRot;
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
        if (doll.definition() == null) {
            model.renderToBuffer(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(doll.skin().texture())), light, overlay, -1);
            return;
        }
        AnimationState state = new AnimationState(AnimationEngine.AnimationMode.PLAYER);
        state.syncState = new ServerAnimationState();
        state.riding = seated;
        TotemAnimationState.mark(state);
        PlayerRenderManager manager = CustomPlayerModelsClient.mc.getPlayerRenderManager();
        manager.bindModel(model, buffers, doll.definition(), doll.player(), state);
        try {
            manager.getAnimationEngine().prepareAnimations(doll.player().persistentState, state, doll.definition());
            ModelTexture texture = new ModelTexture(doll.skin().texture());
            manager.bindSkin(model, texture, TextureSheetType.SKIN);
            manager.setModelPose(model);
            model.renderToBuffer(pose, buffers.getBuffer(texture.getRenderType()), light, overlay, -1);
            manager.flushBatch(model, null);
        } finally {
            manager.unbindModel(model);
        }
    }

    private static PlayerModel<net.minecraft.world.entity.player.Player> model(boolean thin) {
        if (thin) {
            if (slim == null) {
                slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
            }
            return slim;
        }
        if (wide == null) {
            wide = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        }
        return wide;
    }

    private static void transform(PoseStack pose, DollRenderContext type, boolean seated, FrameContact.Fit fit) {
        switch (type) {
            case D_FIRST_PERSON_LEFT_HAND, D_FIRST_PERSON_RIGHT_HAND -> {
                applyHandConfig(pose, type.isLeftHanded());
                DollDisplay.apply(pose, type, seated);
            }
            case D_THIRD_PERSON_LEFT_HAND, D_THIRD_PERSON_RIGHT_HAND, D_HEAD -> DollDisplay.apply(pose, type, seated);
            case D_FIXED -> {
                if (frameDirection == Direction.UP) {
                    pose.translate(0, 0, 0.001f);
                    pose.mulPose(Axis.ZP.rotationDegrees(-45 * frameRotation));
                    pose.mulPose(Axis.YP.rotationDegrees(180));
                    pose.mulPose(Axis.XP.rotationDegrees(90));
                    pose.mulPose(Axis.YP.rotationDegrees(45 * frameRotation));
                    if (fit != null) {
                        fit.prepare(pose.last().pose());
                        pose.translate(0, fit.offset, 0);
                    }
                    pose.scale(2, 2, 2);
                } else {
                    pose.translate(0, seated ? -0.27f : -0.35f, -0.34f);
                    pose.mulPose(Axis.YP.rotationDegrees(180f));
                    pose.scale(0.4f, 0.4f, 0.4f);
                }
            }
            case D_GROUND -> {
                pose.translate(0, -0.10f, 0);
                pose.scale(0.28f, 0.28f, 0.28f);
            }
            case D_FLOATING -> {
                pose.translate(0, -0.55f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(180f));
                pose.scale(0.65f, 0.65f, 0.65f);
            }
            default -> {
                pose.translate(0, seated ? -0.34f : -0.43f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(165f));
                pose.scale(0.46f, 0.46f, 0.46f);
            }
        }
        switch (type) {
            case D_FIRST_PERSON_LEFT_HAND, D_FIRST_PERSON_RIGHT_HAND,
                 D_THIRD_PERSON_LEFT_HAND, D_THIRD_PERSON_RIGHT_HAND, D_FIXED -> {
                pose.mulPose(Axis.YP.rotationDegrees(180));
                pose.scale(-0.9375f, -0.9375f, 0.9375f);
                pose.translate(0, -1.501f, 0);
            }
            default -> {
                pose.scale(-1f, -1f, 1f);
                pose.translate(0, -1.5f, 0);
            }
        }
    }

    private static void applyHandConfig(PoseStack pose, boolean left) {
        var config = MyTotemDollConfig.getInstance().getRenderingConfig();
        HandRenderingConfig hand = left ? config.getLeftHandConfig() : config.getRightHandConfig();
        float sign = left ? -1f : 1f;
        pose.translate(-sign * hand.getOffsetZ() / 100.0, hand.getOffsetY() / 100.0, hand.getOffsetX() / 100.0);
        pose.mulPose(Axis.XP.rotationDegrees((float) hand.getRotationX()));
        pose.mulPose(Axis.YP.rotationDegrees(sign * (float) hand.getRotationY()));
        pose.mulPose(Axis.ZP.rotationDegrees(sign * (float) hand.getRotationZ()));
        float scale = (float) hand.getScale();
        pose.scale(scale, scale, scale);
    }

    private record Target(GameProfile profile, PlayerSkin skin) {
    }

    private record Doll(Player<?> player, ModelDefinition definition, PlayerSkin skin) {
    }

    private record DollKey(UUID profile, boolean seated) {
    }

    private record Source(ModelDefinition definition, String unique) {
    }
}
