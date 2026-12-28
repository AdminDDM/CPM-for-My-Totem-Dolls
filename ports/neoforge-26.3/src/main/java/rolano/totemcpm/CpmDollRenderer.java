package rolano.totemcpm;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tom.cpl.render.RecordBuffer;
import com.tom.cpm.client.CustomPlayerModelsClient;
import com.tom.cpm.client.PlayerProfile;
import com.tom.cpm.client.PlayerRenderStateAccess;
import com.tom.cpm.shared.animation.AnimationEngine;
import com.tom.cpm.shared.animation.AnimationState;
import com.tom.cpm.shared.animation.ServerAnimationState;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.definition.ModelDefinitionLoader;
import com.tom.cpm.shared.model.SkinType;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import net.lopymine.mtd.config.MyTotemDollConfig;
import net.lopymine.mtd.config.rendering.HandRenderingConfig;
import net.lopymine.mtd.config.rendering.RenderingConfig;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.slf4j.LoggerFactory;
import rolano.totemcpm.DollAvatarStateAccess;
import rolano.totemcpm.DollDisplay;
import rolano.totemcpm.TotemAnimationState;
import rolano.totemcpm.TotemName;

public final class CpmDollRenderer {
    private static EntityRendererProvider.Context context;
    private static AvatarRenderer<AbstractClientPlayer> wide;
    private static AvatarRenderer<AbstractClientPlayer> slim;
    private static boolean drawing;
    private static boolean fault;
    private static final Map<String, ResolvableProfile> names;
    private static final Map<DollKey, Source> sources;
    private static final CameraRenderState camera;
    private static Object world;
    private static long generation;
    private static final Map<ModelDefinition, FloorFit> floorFits;
    private static final Map<RecordBuffer, Matrix4fc> activeBuffers;
    private static final FloorFit[] vanillaFits = {new FloorFit(), new FloorFit(), new FloorFit(), new FloorFit()};
    private static FloorFit measuring;
    private static AvatarRenderState measuredVanilla;
    private static float measuredBottom;
    private static float floorY;
    private static final VertexConsumer FRAME_PROBE;

    private CpmDollRenderer() {
    }

    public static void remember(EntityRendererProvider.Context context) {
        if (CpmDollRenderer.context == context) {
            return;
        }
        CpmDollRenderer.context = context;
        wide = null;
        slim = null;
        fault = false;
    }

    private static Target find(Minecraft minecraft, String nickname) {
        if (minecraft.level != null) {
            for (AbstractClientPlayer player : minecraft.level.players()) {
                if (player.getGameProfile().name().equalsIgnoreCase(nickname)) {
                    return new Target(PlayerProfile.getPlayerProfile(player), player.getSkin());
                }
            }
        }
        PlayerInfo info = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfoIgnoreCase(nickname);
        if (info != null) {
            return new Target(info.getProfile(), info.getSkin());
        }
        if (minecraft.playerSkinRenderCache() == null) {
            return null;
        }
        String key = nickname.toLowerCase(Locale.ROOT);
        if (names.size() >= 128 && !names.containsKey(key)) {
            names.remove(names.keySet().iterator().next());
        }
        ResolvableProfile profile = names.computeIfAbsent(key, ignored -> ResolvableProfile.createUnresolved(nickname));
        CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>> entry = minecraft.playerSkinRenderCache().lookup(profile);
        if (!entry.isDone() || entry.isCompletedExceptionally()) {
            return null;
        }
        PlayerSkinRenderCache.RenderInfo renderInfo = entry.getNow(Optional.empty()).orElse(null);
        return renderInfo == null ? null : new Target(renderInfo.gameProfile(), renderInfo.playerSkin());
    }

    public static Preview preview(TotemName totemName, int n, int n2) {
        if (fault || context == null || CustomPlayerModelsClient.mc == null || !com.tom.cpm.shared.config.Player.isEnableRendering()) {
            return null;
        }
        try {
            return CpmDollRenderer.prepare(totemName, n, n2);
        }
        catch (LinkageError | RuntimeException throwable) {
            CpmDollRenderer.fail(throwable);
            return null;
        }
    }

    private static Preview prepare(TotemName totemName, int n, int n2) {
        Target target;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != world) {
            world = minecraft.level;
            names.clear();
            sources.clear();
            floorFits.clear();
        }
        if ((target = CpmDollRenderer.find(minecraft, totemName.nick())) == null) {
            return fallback(totemName, null, n, n2);
        }
        ModelDefinitionLoader<GameProfile> modelDefinitionLoader = CustomPlayerModelsClient.mc.getDefinitionLoader();
        com.tom.cpm.shared.config.Player<?> player = modelDefinitionLoader.loadPlayer(target.profile(), "player");
        ModelDefinition modelDefinition = player == null ? null : player.getModelDefinition();
        if (modelDefinition == null) {
            return fallback(totemName, target.skin(), n, n2);
        }
        DollKey dollKey = new DollKey(target.profile().id(), totemName.seated());
        Source source = sources.get(dollKey);
        if (source == null || source.definition() != modelDefinition) {
            String poseId = totemName.seated() ? "totem_cpm_compat:sitting" : "totem_cpm_compat:standing";
            if (sources.size() >= 128 && !sources.containsKey(dollKey)) {
                sources.remove(sources.keySet().iterator().next());
            }
            source = new Source(modelDefinition, poseId + ":" + ++generation);
            sources.put(dollKey, source);
        }
        com.tom.cpm.shared.config.Player<?> doll = modelDefinitionLoader.loadPlayer(target.profile(), source.unique());
        if (doll == null || doll == player) {
            return fallback(totemName, target.skin(), n, n2);
        }
        ModelDefinition modelDefinition3 = doll.getModelDefinition();
        if (modelDefinition3 == null || modelDefinition3 == modelDefinition) {
            return fallback(totemName, target.skin(), n, n2);
        }
        SkinType skinType = modelDefinition3.getSkinType();
        boolean bl = skinType == SkinType.SLIM || skinType == SkinType.UNKNOWN && target.skin().model() == PlayerModelType.SLIM;
        return createPreview(totemName, n, n2, bl, target.skin(), doll, modelDefinition3);
    }

    private static Preview fallback(TotemName name, PlayerSkin original, int light, int outline) {
        boolean slim = original == null ? (name.nick().toLowerCase(Locale.ROOT).hashCode() & 1) != 0
                : original.model() == PlayerModelType.SLIM;
        if (original != null && !(original.body().texturePath().getNamespace().equals("minecraft")
                && (original.body().texturePath().getPath().startsWith("textures/entity/player/")
                || original.body().texturePath().getPath().startsWith("entity/player/")))) {
            return createPreview(name, light, outline, slim, original, null, null);
        }
        var body = new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace(
                slim ? "entity/player/slim/alex" : "entity/player/wide/steve"));
        var model = slim ? PlayerModelType.SLIM : PlayerModelType.WIDE;
        return createPreview(name, light, outline, slim, PlayerSkin.insecure(body, null, null, model), null, null);
    }

    private static Preview createPreview(TotemName totemName, int n, int n2, boolean slim,
                                         PlayerSkin playerSkin, com.tom.cpm.shared.config.Player<?> doll,
                                         ModelDefinition definition) {
        AvatarRenderer<AbstractClientPlayer> avatarRenderer = getRenderer(slim);
        AvatarRenderState avatarRenderState = avatarRenderer.createRenderState();
        avatarRenderState.entityType = EntityTypes.PLAYER;
        avatarRenderState.skin = playerSkin.cape() == null ? playerSkin : new PlayerSkin(playerSkin.body(), null, playerSkin.elytra(), playerSkin.model(), playerSkin.secure());
        avatarRenderState.showCape = false;
        ((DollAvatarStateAccess)((Object)avatarRenderState)).totemcpm$markDoll();
        avatarRenderState.boundingBoxHeight = totemName.seated() ? 1.4f : 1.8f;
        avatarRenderState.boundingBoxWidth = 0.6f;
        avatarRenderState.isPassenger = totemName.seated();
        avatarRenderState.mainArm = HumanoidArm.RIGHT;
        avatarRenderState.showRightSleeve = true;
        avatarRenderState.showLeftSleeve = true;
        avatarRenderState.showRightPants = true;
        avatarRenderState.showLeftPants = true;
        avatarRenderState.showJacket = true;
        avatarRenderState.showHat = true;
        avatarRenderState.lightCoords = n;
        avatarRenderState.outlineColor = n2;
        if (doll == null) return new Preview(avatarRenderer, avatarRenderState, null);
        PlayerRenderStateAccess playerRenderStateAccess = (PlayerRenderStateAccess)((Object)avatarRenderState);
        playerRenderStateAccess.cpm$setPlayer((com.tom.cpm.shared.config.Player<Avatar>)doll);
        AnimationState animationState = new AnimationState(AnimationEngine.AnimationMode.PLAYER);
        animationState.syncState = new ServerAnimationState();
        animationState.riding = totemName.seated();
        AnimationState animationState2 = animationState;
        TotemAnimationState.mark(animationState2);
        playerRenderStateAccess.cpm$setAnimationState(animationState2);
        return new Preview(avatarRenderer, avatarRenderState, definition);
    }

    private static AvatarRenderer<AbstractClientPlayer> getRenderer(boolean bl) {
        if (bl) {
            if (slim == null) {
                slim = new AvatarRenderer(context, true);
            }
            return slim;
        }
        if (wide == null) {
            wide = new AvatarRenderer(context, false);
        }
        return wide;
    }

    public static boolean submit(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, DollRenderContext dollRenderContext, TotemName totemName, int n, int n2) {
        return CpmDollRenderer.submit(submitNodeCollector, poseStack, dollRenderContext, totemName, n, n2, null, 0);
    }

    public static boolean submit(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, DollRenderContext dollRenderContext, TotemName totemName, int n, int n2, Direction direction, int n3) {
        boolean bl;
        boolean bl2 = dollRenderContext == DollRenderContext.D_FIRST_PERSON_LEFT_HAND || dollRenderContext == DollRenderContext.D_FIRST_PERSON_RIGHT_HAND;
        boolean bl3 = dollRenderContext == DollRenderContext.D_THIRD_PERSON_LEFT_HAND || dollRenderContext == DollRenderContext.D_THIRD_PERSON_RIGHT_HAND;
        boolean bl4 = dollRenderContext == DollRenderContext.D_HEAD;
        boolean bl5 = dollRenderContext == DollRenderContext.D_FIXED;
        boolean bl6 = bl = dollRenderContext == DollRenderContext.D_GROUND;
        if (!bl2 && !bl3 && !bl4 && !bl5 && !bl || drawing || submitNodeCollector == null) {
            return false;
        }
        drawing = true;
        poseStack.pushPose();
        try {
            Preview preview = CpmDollRenderer.preview(totemName, n, n2);
            if (preview == null) {
                boolean bl7 = false;
                return bl7;
            }
            boolean bl8 = dollRenderContext.isLeftHanded();
            boolean bl9 = totemName.seated();
            if (bl2 || bl3 || bl4) {
                if (bl2) {
                    CpmDollRenderer.applyHandConfig(poseStack, bl8);
                }
                DollDisplay.apply(poseStack, dollRenderContext, bl9);
            } else if (bl5) {
                if (direction == Direction.UP) {
                    poseStack.translate(0.0f, 0.0f, 0.001f);
                    poseStack.rotate(Axis.ZP.rotationDegrees(-45.0f * (float)n3));
                    poseStack.rotate(Axis.YP.rotationDegrees(180.0f));
                    poseStack.rotate(Axis.XP.rotationDegrees(90.0f));
                    poseStack.rotate(Axis.YP.rotationDegrees(45.0f * (float)n3));
                    FloorFit floorFit = preview.definition() == null
                            ? vanillaFits[(preview.state().skin.model() == PlayerModelType.SLIM ? 2 : 0) + (bl9 ? 1 : 0)]
                            : floorFits.computeIfAbsent(preview.definition(), modelDefinition -> new FloorFit());
                    long l = System.nanoTime();
                    if (l >= floorFit.nextCheck) {
                        measuring = floorFit;
                        measuredVanilla = preview.definition() == null ? preview.state() : null;
                        floorY = poseStack.last().pose().m31();
                        measuredBottom = Float.POSITIVE_INFINITY;
                        floorFit.nextCheck = l + 250000000L;
                    }
                    poseStack.translate(0.0f, floorFit.offset * 2.0f, 0.0f);
                    poseStack.scale(2.0f, 2.0f, 2.0f);
                } else {
                    poseStack.translate(0.0f, bl9 ? -0.27f : -0.35f, -0.34f);
                    poseStack.rotate(Axis.YP.rotationDegrees(180.0f));
                    poseStack.scale(0.4f, 0.4f, 0.4f);
                }
            } else {
                poseStack.translate(0.0f, -0.1f, 0.0f);
                poseStack.scale(0.28f, 0.28f, 0.28f);
            }
            preview.renderer().submit(preview.state(), poseStack, submitNodeCollector, camera);
            boolean bl10 = true;
            return bl10;
        }
        catch (LinkageError | RuntimeException throwable) {
            CpmDollRenderer.fail(throwable);
            boolean bl11 = false;
            return bl11;
        }
        finally {
            if (measuring != null) {
                if (Float.isFinite(measuredBottom)) {
                    CpmDollRenderer.measuring.offset = Math.clamp(CpmDollRenderer.measuring.offset + floorY - measuredBottom, -0.75f, 0.6f);
                }
                measuring = null;
                measuredVanilla = null;
                activeBuffers.clear();
            }
            poseStack.popPose();
            drawing = false;
        }
    }

    private static void applyHandConfig(PoseStack poseStack, boolean bl) {
        RenderingConfig renderingConfig = MyTotemDollConfig.getInstance().getRenderingConfig();
        HandRenderingConfig handRenderingConfig = bl ? renderingConfig.getLeftHandConfig() : renderingConfig.getRightHandConfig();
        float f = bl ? -1.0f : 1.0f;
        poseStack.translate((double)(-f) * handRenderingConfig.getOffsetZ() / 100.0, handRenderingConfig.getOffsetY() / 100.0, handRenderingConfig.getOffsetX() / 100.0);
        poseStack.rotate(Axis.XP.rotationDegrees((float)handRenderingConfig.getRotationX()));
        poseStack.rotate(Axis.YP.rotationDegrees(f * (float)handRenderingConfig.getRotationY()));
        poseStack.rotate(Axis.ZP.rotationDegrees(f * (float)handRenderingConfig.getRotationZ()));
        float f2 = (float)handRenderingConfig.getScale();
        poseStack.scale(f2, f2, f2);
    }

    public static <S> void measureVanilla(net.minecraft.client.model.Model<? super S> model,
                                         S state, PoseStack poseStack) {
        if (measuredVanilla != null && state == measuredVanilla) {
            model.setupAnim(state);
            model.root().render(poseStack, FRAME_PROBE, 0, 0);
        }
    }

    public static void measureFrameVertices(RecordBuffer recordBuffer, PoseStack poseStack) {
        if (measuring == null) {
            return;
        }
        activeBuffers.put(recordBuffer, new Matrix4f(poseStack.last().pose()));
    }

    public static void recordFrameVertex(RecordBuffer recordBuffer, float f, float f2, float f3) {
        if (measuring == null) {
            return;
        }
        Matrix4fc matrix4fc = activeBuffers.get(recordBuffer);
        if (matrix4fc == null) {
            return;
        }
        float f4 = matrix4fc.m01() * f + matrix4fc.m11() * f2 + matrix4fc.m21() * f3 + matrix4fc.m31();
        if (Float.isFinite(f4)) {
            measuredBottom = Math.min(measuredBottom, f4);
        }
    }

    public static void measureFramePart(ModelPart modelPart, PoseStack poseStack) {
        if (measuring != null) {
            modelPart.render(poseStack, FRAME_PROBE, 0, 0);
        }
    }

    private static void fail(Throwable throwable) {
        if (!fault) {
            LoggerFactory.getLogger((String)"totem_cpm_compat").warn("CPM totem rendering is unavailable; using the regular doll", throwable);
        }
        fault = true;
    }

    static {
        floorFits = new WeakHashMap<ModelDefinition, FloorFit>();
        activeBuffers = new IdentityHashMap<RecordBuffer, Matrix4fc>();
        FRAME_PROBE = new VertexConsumer(){

            @Override
            public VertexConsumer addVertex(float f, float f2, float f3) {
                if (Float.isFinite(f2)) {
                    measuredBottom = Math.min(measuredBottom, f2);
                }
                return this;
            }

            @Override
            public VertexConsumer setColor(int n, int n2, int n3, int n4) {
                return this;
            }

            @Override
            public VertexConsumer setColor(int n) {
                return this;
            }

            @Override
            public VertexConsumer setUv(float f, float f2) {
                return this;
            }

            @Override
            public VertexConsumer setUv1(int n, int n2) {
                return this;
            }

            @Override
            public VertexConsumer setUv2(int n, int n2) {
                return this;
            }

            @Override
            public VertexConsumer setNormal(float f, float f2, float f3) {
                return this;
            }

            @Override
            public VertexConsumer setUv3(float u, float v) { return this; }

            @Override
            public VertexConsumer setLineWidth(float f) {
                return this;
            }
        };
        names = new LinkedHashMap<String, ResolvableProfile>(64, 0.75f, true);
        sources = new LinkedHashMap<DollKey, Source>(64, 0.75f, true);
        camera = new CameraRenderState();
    }

    private record Target(GameProfile profile, PlayerSkin skin) {
    }

    public record Preview(AvatarRenderer<AbstractClientPlayer> renderer, AvatarRenderState state, ModelDefinition definition) {
    }

    private record DollKey(UUID uuid, boolean seated) {
    }

    private record Source(ModelDefinition definition, String unique) {
    }

    private static final class FloorFit {
        float offset;
        long nextCheck;

        private FloorFit() {
        }
    }
}
