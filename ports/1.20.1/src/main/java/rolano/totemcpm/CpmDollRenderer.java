package rolano.totemcpm;

import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tom.cpm.client.CustomPlayerModelsClient;
import com.tom.cpm.client.ModelTexture;
import com.tom.cpm.client.PlayerProfile;
import com.tom.cpm.shared.animation.AnimationEngine.AnimationMode;
import com.tom.cpm.shared.animation.AnimationState;
import com.tom.cpm.shared.animation.ServerAnimationState;
import com.tom.cpm.shared.config.Player;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.model.SkinType;
import com.tom.cpm.shared.model.TextureSheetType;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import net.lopymine.mtd.config.MyTotemDollConfig;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import org.joml.Vector3f;
import org.slf4j.LoggerFactory;

public final class CpmDollRenderer {
    private static final Map<String, CompletableFuture<GameProfile>> NAMES = new LinkedHashMap<>(64, 0.75f, true);
    private static final Map<String, Target> REMOTE_SKINS = new LinkedHashMap<>();
    private static final Map<Key, Source> SOURCES = new LinkedHashMap<>(64, 0.75f, true);
    private static final Map<ModelDefinition, FloorFit> FLOOR_FITS = new WeakHashMap<>();
    private static final FloorFit[] VANILLA_FITS = {new FloorFit(), new FloorFit(), new FloorFit(), new FloorFit()};
    private static long generation;
    private static Object world;
    private static boolean drawing;
    private static boolean logged;
    private static Direction frameDirection;
    private static int frameRotation;
    private static PlayerModel<AbstractClientPlayer> wide;
    private static PlayerModel<AbstractClientPlayer> slim;

    private CpmDollRenderer() {}

    public static void frame(Direction direction, int rotation) {
        frameDirection = direction;
        frameRotation = rotation;
    }

    private static Target find(Minecraft game, String nick) {
        if (game.level != null) {
            for (AbstractClientPlayer player : game.level.players()) {
                if (nick.equalsIgnoreCase(player.getGameProfile().getName())) {
                    return new Target(PlayerProfile.getPlayerProfile(player), player.getSkinTextureLocation(), player.getModelName().equals("slim"));
                }
            }
        }
        if (game.getConnection() != null) {
            for (PlayerInfo info : game.getConnection().getOnlinePlayers()) {
                if (nick.equalsIgnoreCase(info.getProfile().getName())) {
                    return new Target(info.getProfile(), info.getSkinLocation(), info.getModelName().equals("slim"));
                }
            }
        }
        String key = nick.toLowerCase(Locale.ROOT);
        if (NAMES.size() >= 128 && !NAMES.containsKey(key)) {
            String evicted = NAMES.keySet().iterator().next();
            NAMES.remove(evicted);
            REMOTE_SKINS.remove(evicted);
        }
        CompletableFuture<GameProfile> future = NAMES.computeIfAbsent(key, k -> lookup(game, k));
        GameProfile profile = future.getNow(null);
        if (profile == null) return null;
        Target cached = REMOTE_SKINS.get(key);
        if (cached != null) return cached;
        Target pending = new Target(profile, DefaultPlayerSkin.getDefaultSkin(profile.getId()),
                DefaultPlayerSkin.getSkinModelName(profile.getId()).equals("slim"));
        REMOTE_SKINS.put(key, pending);
        game.getSkinManager().registerSkins(profile, (type, location, texture) -> {
            if (type != MinecraftProfileTexture.Type.SKIN) return;
            game.execute(() -> {
                if (NAMES.get(key) != future) return;
                REMOTE_SKINS.put(key, new Target(profile, location, "slim".equals(texture.getMetadata("model"))));
            });
        }, false);
        return REMOTE_SKINS.get(key);
    }

    private static CompletableFuture<GameProfile> lookup(Minecraft game, String name) {
        return CompletableFuture.supplyAsync(() -> {
            GameProfile[] profile = new GameProfile[1];
            new YggdrasilAuthenticationService(game.getProxy()).createProfileRepository()
                .findProfilesByNames(new String[]{name}, Agent.MINECRAFT, new ProfileLookupCallback() {
                    public void onProfileLookupSucceeded(GameProfile value) {
                        profile[0] = game.getMinecraftSessionService().fillProfileProperties(value, false);
                    }
                    public void onProfileLookupFailed(GameProfile value, Exception failure) {}
                });
            return profile[0];
        }, Util.backgroundExecutor()).exceptionally(error -> null);
    }

    private static Preview prepare(TotemName name) {
        Minecraft game = Minecraft.getInstance();
        if (world != game.level) {
            world = game.level;
            NAMES.clear();
            REMOTE_SKINS.clear();
            SOURCES.clear();
            FLOOR_FITS.clear();
        }
        Target target = find(game, name.nick());
        if (target == null) return fallback(game, name, null);
        var loader = CustomPlayerModelsClient.mc.getDefinitionLoader();
        var original = loader.loadPlayer(target.profile(), "player");
        var definition = original == null ? null : original.getModelDefinition();
        if (definition == null) return fallback(game, name, target);
        Key key = new Key(target.profile().getId(), name.seated());
        Source source = SOURCES.get(key);
        if (source == null || source.definition() != definition) {
            if (SOURCES.size() >= 128 && !SOURCES.containsKey(key)) {
                SOURCES.remove(SOURCES.keySet().iterator().next());
            }
            source = new Source(definition, "totem_cpm_compat:" + ++generation);
            SOURCES.put(key, source);
        }
        Player<?> doll = loader.loadPlayer(target.profile(), source.id());
        ModelDefinition dollModel = doll == null ? null : doll.getModelDefinition();
        if (dollModel == null || dollModel == definition) return fallback(game, name, target);
        SkinType type = dollModel.getSkinType();
        boolean narrow = type == SkinType.SLIM || type == SkinType.UNKNOWN && target.slim();
        if (narrow && slim == null) slim = new PlayerModel<>(game.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
        if (!narrow && wide == null) wide = new PlayerModel<>(game.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        return new Preview(narrow ? slim : wide, doll, dollModel, target.skin());
    }

    private static Preview fallback(Minecraft game, TotemName name, Target original) {
        boolean thin = original == null ? (name.nick().toLowerCase(Locale.ROOT).hashCode() & 1) != 0 : original.slim();
        if (thin && slim == null) slim = new PlayerModel<>(game.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
        if (!thin && wide == null) wide = new PlayerModel<>(game.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        var skin = original != null && !(original.skin().getNamespace().equals("minecraft")
                && original.skin().getPath().startsWith("textures/entity/player/"))
                ? original.skin() : new ResourceLocation(thin ? "textures/entity/player/slim/alex.png" : "textures/entity/player/wide/steve.png");
        return new Preview(thin ? slim : wide, null, null, skin);
    }

    public static boolean render(PoseStack pose, MultiBufferSource buffers, DollRenderContext mode, TotemName name, int light, int overlay) {
        if (name == null || drawing || CustomPlayerModelsClient.mc == null || !Player.isEnableRendering()) return false;
        drawing = true;
        pose.pushPose();
        try {
            Preview preview = prepare(name);
            if (preview == null) return false;
            FloorSample sample = null;
            FloorFit fit = null;
            switch (mode) {
                case D_FIRST_PERSON_LEFT_HAND, D_FIRST_PERSON_RIGHT_HAND -> {
                    handConfig(pose, mode.isLeftHanded());
                    DollDisplay.apply(pose, mode, name.seated());
                    pose.mulPose(Axis.YP.rotationDegrees(180));
                }
                case D_THIRD_PERSON_LEFT_HAND, D_THIRD_PERSON_RIGHT_HAND -> {
                    DollDisplay.apply(pose, mode, name.seated());
                    pose.mulPose(Axis.YP.rotationDegrees(180));
                }
                case D_HEAD -> DollDisplay.apply(pose, mode, name.seated());
                case D_FIXED -> {
                    if (frameDirection == Direction.UP) {
                        fit = preview.definition() == null ? VANILLA_FITS[(preview.model() == slim ? 2 : 0) + (name.seated() ? 1 : 0)]
                                : FLOOR_FITS.computeIfAbsent(preview.definition(), ignored -> new FloorFit());
                        var matrix = pose.last().pose();
                        var normal = matrix.transformDirection(0, 0, -1, new Vector3f());
                        float scale = normal.length();
                        long now = System.nanoTime();
                        if (scale > 0 && now >= fit.nextCheck) {
                            normal.div(scale);
                            var plane = matrix.transformPosition(0, 0, 0.001f, new Vector3f());
                            sample = new FloorSample(normal, plane.dot(normal), scale);
                            fit.nextCheck = now + 250_000_000L;
                        }
                        pose.translate(0, 0, 0.001 - fit.offset);
                        pose.mulPose(Axis.ZP.rotationDegrees(-45 * frameRotation));
                        pose.mulPose(Axis.YP.rotationDegrees(180));
                        pose.mulPose(Axis.XP.rotationDegrees(90));
                        pose.mulPose(Axis.YP.rotationDegrees(45 * frameRotation + 180));
                        pose.scale(2, 2, 2);
                    } else {
                        pose.translate(0, name.seated() ? -0.27 : -0.35, -0.34);
                        pose.scale(0.4f, 0.4f, 0.4f);
                    }
                }
                case D_GROUND -> {
                    pose.translate(0, -0.1, 0);
                    pose.scale(0.28f, 0.28f, 0.28f);
                }
                case D_GUI, D_NONE -> {
                    pose.translate(0, name.seated() ? -0.34 : -0.43, 0);
                    pose.mulPose(Axis.YP.rotationDegrees(165));
                    pose.scale(0.46f, 0.46f, 0.46f);
                }
                case D_FLOATING -> {
                    pose.translate(0, -0.55, 0);
                    pose.mulPose(Axis.YP.rotationDegrees(180));
                    pose.scale(0.65f, 0.65f, 0.65f);
                }
                default -> { return false; }
            }
            boolean referencePose = switch (mode) {
                case D_FIRST_PERSON_LEFT_HAND, D_FIRST_PERSON_RIGHT_HAND,
                        D_THIRD_PERSON_LEFT_HAND, D_THIRD_PERSON_RIGHT_HAND, D_FIXED -> true;
                default -> false;
            };
            if (referencePose) pose.scale(0.9375f, 0.9375f, 0.9375f);
            FloorSample measurement = sample;
            MultiBufferSource target = measurement == null ? buffers : type -> new MeasuringConsumer(buffers.getBuffer(type), measurement);
            draw(preview, name.seated(), pose, target, light, overlay, referencePose);
            if (sample != null && Float.isFinite(sample.bottom)) {
                fit.offset = Math.max(-1.5f, Math.min(1.2f, fit.offset + (sample.plane - sample.bottom) / sample.scale));
            }
            return true;
        } catch (RuntimeException | LinkageError error) {
            if (!logged) {
                LoggerFactory.getLogger("totem_cpm_compat").warn("CPM totem rendering is unavailable; using the regular doll", error);
                logged = true;
            }
            return false;
        } finally {
            pose.popPose();
            drawing = false;
        }
    }

    private static void draw(Preview preview, boolean seated, PoseStack pose, MultiBufferSource buffers, int light, int overlay, boolean referencePose) {
        var manager = CustomPlayerModelsClient.mc.getPlayerRenderManager();
        var model = preview.model();
        model.riding = seated;
        model.young = false;
        model.attackTime = 0;
        model.crouching = false;
        model.setAllVisible(true);
        if (preview.definition() == null) {
            if (referencePose) applyReferenceBasePose(model, seated);
            else {
                setArmPose(model, 0, 0);
                setLegPose(model, seated, 0, 0);
            }
            try {
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.501, 0);
                model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(preview.skin())), light, overlay, 1f, 1f, 1f, 1f);
            } finally {
                setArmPose(model, 0, 0);
                setLegPose(model, false, 0, 0);
            }
            return;
        }
        var animation = new AnimationState(AnimationMode.PLAYER);
        animation.syncState = new ServerAnimationState();
        animation.riding = seated;
        TotemAnimationState.mark(animation);
        var texture = new ModelTexture(preview.skin(), RenderType::entityTranslucent);
        preview.definition().itemTransforms.clear();
        try {
            manager.bindModel(model, null, buffers, preview.definition(), preview.player(), animation);
            if (referencePose) applyReferenceBasePose(model, seated);
            manager.getAnimationEngine().prepareAnimations(preview.player().persistentState, animation, preview.definition());
            manager.bindSkin(model, texture, TextureSheetType.SKIN);
            if (!referencePose && seated) setLegPose(model, true, 0, 0);
            manager.setModelPose(model);
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501, 0);
            var consumer = buffers.getBuffer(texture.getRenderType());
            model.head.render(pose, consumer, light, overlay);
            model.hat.render(pose, consumer, light, overlay);
            model.body.render(pose, consumer, light, overlay);
            model.jacket.render(pose, consumer, light, overlay);
            model.rightArm.render(pose, consumer, light, overlay);
            model.rightSleeve.render(pose, consumer, light, overlay);
            model.leftArm.render(pose, consumer, light, overlay);
            model.leftSleeve.render(pose, consumer, light, overlay);
            model.rightLeg.render(pose, consumer, light, overlay);
            model.rightPants.render(pose, consumer, light, overlay);
            model.leftLeg.render(pose, consumer, light, overlay);
            model.leftPants.render(pose, consumer, light, overlay);
        } finally {
            manager.unbindModel(model);
            if (referencePose) setArmPose(model, 0, 0);
            setLegPose(model, false, 0, 0);
        }
    }

    private static void applyReferenceBasePose(PlayerModel<AbstractClientPlayer> model, boolean seated) {
        setArmPose(model, seated ? -0.62831855f : 0f, 0.1f);
        setLegPose(model, seated, 0.005f, 0.005f);
    }

    private static void setArmPose(PlayerModel<AbstractClientPlayer> model, float pitch, float roll) {
        model.rightArm.xRot = model.leftArm.xRot = pitch;
        model.rightArm.yRot = model.leftArm.yRot = 0;
        model.rightArm.zRot = roll;
        model.leftArm.zRot = -roll;
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
    }

    private static void setLegPose(PlayerModel<AbstractClientPlayer> model, boolean seated, float standingYaw, float standingRoll) {
        model.rightLeg.xRot = model.leftLeg.xRot = seated ? -1.4137167f : 0f;
        model.rightLeg.yRot = seated ? 0.31415927f : standingYaw;
        model.leftLeg.yRot = -model.rightLeg.yRot;
        model.rightLeg.zRot = seated ? 0.07853982f : standingRoll;
        model.leftLeg.zRot = -model.rightLeg.zRot;
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
    }

    private static void handConfig(PoseStack pose, boolean left) {
        var config = MyTotemDollConfig.getInstance().getRenderingConfig();
        var hand = left ? config.getLeftHandConfig() : config.getRightHandConfig();
        float sign = left ? -1 : 1;
        pose.translate(-sign * hand.getOffsetZ() / 100.0, hand.getOffsetY() / 100.0, hand.getOffsetX() / 100.0);
        pose.mulPose(Axis.XP.rotationDegrees((float) hand.getRotationX()));
        pose.mulPose(Axis.YP.rotationDegrees(sign * (float) hand.getRotationY()));
        pose.mulPose(Axis.ZP.rotationDegrees(sign * (float) hand.getRotationZ()));
        float scale = (float) hand.getScale();
        pose.scale(scale, scale, scale);
    }

    private record Target(GameProfile profile, ResourceLocation skin, boolean slim) {}
    private record Key(UUID uuid, boolean seated) {}
    private record Source(ModelDefinition definition, String id) {}
    private static final class FloorFit {
        float offset;
        long nextCheck;
    }

    private static final class FloorSample {
        final Vector3f normal;
        final float plane;
        final float scale;
        float bottom = Float.POSITIVE_INFINITY;

        FloorSample(Vector3f normal, float plane, float scale) {
            this.normal = normal;
            this.plane = plane;
            this.scale = scale;
        }
    }

    private record MeasuringConsumer(VertexConsumer delegate, FloorSample sample) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) {
            var n = sample.normal;
            sample.bottom = Math.min(sample.bottom, (float)(n.x * x + n.y * y + n.z * z));
            delegate.vertex(x, y, z);
            return this;
        }
        @Override public VertexConsumer color(int r, int g, int b, int a) { delegate.color(r, g, b, a); return this; }
        @Override public VertexConsumer uv(float u, float v) { delegate.uv(u, v); return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { delegate.overlayCoords(u, v); return this; }
        @Override public VertexConsumer uv2(int u, int v) { delegate.uv2(u, v); return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { delegate.normal(x, y, z); return this; }
        @Override public void endVertex() { delegate.endVertex(); }
        @Override public void defaultColor(int r, int g, int b, int a) { delegate.defaultColor(r, g, b, a); }
        @Override public void unsetDefaultColor() { delegate.unsetDefaultColor(); }
    }

    private record Preview(PlayerModel<AbstractClientPlayer> model, Player<?> player, ModelDefinition definition, ResourceLocation skin) {}
}
