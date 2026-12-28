package rolano.totemcpm;

import com.tom.cpm.client.CustomPlayerModelsClient;
import com.tom.cpm.client.PlayerProfile;
import com.tom.cpm.shared.animation.*;
import com.tom.cpm.shared.animation.AnimationEngine.AnimationMode;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.definition.ModelDefinitionLoader;
import com.tom.cpm.shared.io.ChecksumOutputStream;
import com.tom.cpm.shared.io.IOHelper;
import com.tom.cpm.shared.model.SkinType;
import com.tom.cpm.shared.parts.ModelPartEnd;
import com.tom.cpm.shared.parts.ModelPartSkinType;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import net.lopymine.mtd.doll.renderer.DollRenderContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.Difficulty;

/** Test-only fixture, copied into the dev client after the production JAR has been built. */
public final class SkinQa {
    private record Case(String nick, boolean seated, String model, int mode, boolean legacy) {
        String tag() { return nick + (seated ? legacy ? " | cpm | k" : " | cpm2" : " | cpm"); }
    }
    private static final String MISSING = "QAx9z8v7b6n5m4q";
    private static final List<Case> CASES = new ArrayList<>();
    private static final IdentityHashMap<ModelDefinition, Boolean> REGISTERED = new IdentityHashMap<>();
    private static final Map<String, String> SKINS = new HashMap<>();
    private static final List<Long> animationTimes = new ArrayList<>();
    private static int phase, elapsed, caseIndex, caseTicks, readyTicks;
    private static boolean first, third, fixtureSet, readyForCase;
    private static Case current;
    private static boolean wrongAnimation;
    private static ModelDefinition activeDefinition;
    static {
        CASES.add(new Case("jeb_", false, "wide", 0, false));
        CASES.add(new Case("jeb_", true, "wide", 0, false));
        CASES.add(new Case("Dream", false, "slim", 0, false));
        CASES.add(new Case("Dream", true, "slim", 0, true));
        CASES.add(new Case(MISSING, false, "", 0, false));
        CASES.add(new Case(MISSING, true, "", 0, false));
    }
    private static void log(String s) { System.out.println("MTD-QA: " + s); }
    private static void require(boolean good,String message) { if (!good) throw new AssertionError(message); }

    // Invoked at the return of the actual production renderer, only in the QA dev client.
    public static void rendered(TotemName name, DollRenderContext context, boolean accepted) {
        if (phase != 2 || !readyForCase || !accepted || name == null || current == null) return;
        if (!name.nick().equalsIgnoreCase(current.nick()) || name.seated() != current.seated()) return;
        if (context.name().startsWith("D_FIRST_PERSON")) first = true;
        if (context.name().startsWith("D_THIRD_PERSON")) third = true;
    }

    public static void tick(Minecraft mc) {
        if (phase < 0) return;
        try {
            if (++elapsed > 6000) throw new AssertionError("overall QA timeout phase=" + phase + " case=" + caseIndex);
            if (phase == 0) {
                Object screen = screen(mc), overlay = overlay(mc);
                if (elapsed % 100 == 0) log("startup screen=" + (screen == null ? "null" : screen.getClass().getName()) + " overlay=" + (overlay == null ? "null" : overlay.getClass().getName()));
                // Dev clients sometimes show an onboarding screen instead of the title; use a
                // clean TitleScreen as the parent after the initial resources have finished.
                if (overlay == null && (screen instanceof TitleScreen || elapsed >= 200)) {
                    phase=1;
                    log("opening test world");
                    mc.options.pauseOnLostFocus=false;
                    openWorld(mc,screen instanceof TitleScreen ? screen : new TitleScreen());
                } else if (elapsed >= 800) throw new AssertionError("startup overlay did not finish");
                return;
            }
            if (phase == 1) {
                if (mc.player == null || mc.level == null) { if (elapsed>2000) throw new AssertionError("world did not open: "+screen(mc)); return; }
                if (++readyTicks < 40) return;
                String nick = mc.getUser().getName();
                CASES.add(new Case(nick,false,"",1,false));
                CASES.add(new Case(nick,true,"",1,false));
                CASES.add(new Case(nick,false,"",2,false));
                CASES.add(new Case(nick,true,"",2,false));
                CASES.add(new Case(nick,false,"",3,false));
                CASES.add(new Case(nick,true,"",3,false));
                phase=2;
                begin(mc);
                return;
            }
            if (mc.player == null || mc.level == null) throw new AssertionError("world disconnected");
            if (++caseTicks > 1000) throw new AssertionError("case timeout: " + current.tag() + " mode " + current.mode() + " first=" + first + " third=" + third);
            Object result = prepared(new TotemName(current.nick(),current.seated()));
            if (result == null) return;
            ModelDefinition def = (ModelDefinition) accessor(result,"definition");
            boolean fixture = current.mode() > 0;
            if (fixture && def == null) return;
            if (!fixture && def != null) throw new AssertionError("ordinary skin unexpectedly loaded a CPM model");
            SkinInfo skin=skin(result);
            if (!fixture && !current.nick().equals(MISSING)) {
                if (!skin.path().contains("skins/")) return;
                require(skin.slim()==current.model().equals("slim"), "wrong arm width " + current.tag() + ": " + skin);
                String previous=SKINS.putIfAbsent(current.nick(),skin.path());
                require(previous==null || previous.equals(skin.path()),"skin differs between standing/seated");
                if (SKINS.size()>1) require(new HashSet<>(SKINS.values()).size()==SKINS.size(),"different players share wrong skin");
            } else if (!fixture) {
                require(skin.path().contains("alex") || skin.path().contains("steve"), "missing name should use Steve/Alex: " + skin);
            }
            if (fixture && current.mode() >= 2 && REGISTERED.putIfAbsent(def,true)==null) register(def);
            activeDefinition=def;
            if (!readyForCase) { readyForCase=true; first=false; third=false; animationTimes.clear(); return; }
            if (current.mode() >= 2) {
                require(!wrongAnimation,"incorrect custom standing/seated pose selected");
                if (animationTimes.size()<4) return;
                if (current.mode()==2 && new HashSet<>(animationTimes).size()<2) return;
                if (current.mode()==3) require(animationTimes.stream().allMatch(t->t==0L),"disabled animation did not freeze on first frame");
            }
            if (caseTicks < 100 || !first) return;
            if (!third) { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return; }
            log("PASS " + current.tag() + " mode=" + current.mode() + " " + skin + " FIRST_PERSON THIRD_PERSON");
            if (++caseIndex == CASES.size()) {
                require(SKINS.size()==2,"both public skins were not verified");
                log("ALL_CASES_PASS count="+caseIndex);
                phase=-1;
                mc.stop();
            } else begin(mc);
        } catch(Throwable t) {
            log("FAIL " + t);
            t.printStackTrace();
            phase=-1;
            mc.stop();
        }
    }

    private static void begin(Minecraft mc) throws Exception {
        current = CASES.get(caseIndex);
        log("begin case " + current.tag() + " mode=" + current.mode());
        caseTicks=0; first=false; third=false; readyForCase=false; activeDefinition=null; wrongAnimation=false; animationTimes.clear();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        TotemConfig.setAnimations(current.mode()!=3);
        if (current.mode()>0 && !fixtureSet) {
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            bytes.write(ModelDefinitionLoader.HEADER);
            try (ChecksumOutputStream check=new ChecksumOutputStream(bytes)) {
                IOHelper io=new IOHelper(check);
                io.writeObjectBlock(new ModelPartSkinType(SkinType.DEFAULT));
                io.writeObjectBlock(ModelPartEnd.END);
            }
            CustomPlayerModelsClient.mc.getDefinitionLoader().setModel(PlayerProfile.getPlayerProfile(mc.player), bytes.toByteArray(), false);
            fixtureSet=true;
        }
        var server=mc.getSingleplayerServer();
        var id=mc.player.getUUID();
        String tag=current.tag();
        ItemStack item=new ItemStack(Items.TOTEM_OF_UNDYING);
        if (Arrays.stream(ItemStack.class.getMethods()).anyMatch(m->m.getName().equals("setHoverName"))) {
            call(item,"setHoverName",Component.literal(tag));
        } else {
            Object component=Class.forName("net.minecraft.core.component.DataComponents").getField("CUSTOM_NAME").get(null);
            call(item,"set",component,Component.literal(tag));
        }
        require(TotemName.parse(item).equals(new TotemName(current.nick(),current.seated())),"tag parse failed");
        server.execute(()->{
            var p=server.getPlayerList().getPlayer(id);
            if (p!=null) p.setItemSlot(EquipmentSlot.MAINHAND,item);
        });
    }

    public static void legacyPose(boolean seated, float left, float right) {
        if (phase!=2 || !readyForCase || current==null || current.mode()!=0) return;
        float expected=seated?-1.4137167f:0f;
        require(Math.abs(left-expected)<0.0001f && Math.abs(right-expected)<0.0001f,"wrong vanilla leg pose");
    }
    private static void register(ModelDefinition definition) {
        AnimationRegistry reg=definition.getAnimations();
        for (boolean seated : new boolean[]{false,true}) {
            String id=seated?"totem_seated":"totem_standing";
            CustomPose pose=new CustomPose(id,0);
            reg.getCustomPoses().put(id,pose);
            IAnimation anim=new IAnimation(){
                public int getDuration(AnimationMode mode){return 800;}
                public int getPriority(AnimationMode mode){return 0;}
                public void animate(AnimationState state,long time,ModelDefinition def,AnimationMode mode){
                    if (current==null || current.mode()<2 || def!=activeDefinition || !readyForCase) return;
                    if (seated!=current.seated() || state.riding!=current.seated()) wrongAnimation=true;
                    animationTimes.add(time);
                }
            };
            reg.register(new AnimationTrigger(reg,Set.of(pose),null,List.of(anim),true,false));
        }
    }

    private record SkinInfo(String path,Boolean slim) {}
    private static SkinInfo skin(Object result) throws Exception {
        Object s;
        try {
            Object state=accessor(result,"state");
            require((boolean)field(state,"isPassenger")==current.seated(),"wrong avatar pose");
            s=field(state,"skin");
        } catch(NoSuchMethodException old) { s=accessor(result,"skin"); }
        try {
            String model=accessor(s,"model").toString().toLowerCase(Locale.ROOT);
            Object texture;
            try { texture=accessor(accessor(s,"body"),"texturePath"); }
            catch(NoSuchMethodException earlier){ texture=accessor(s,"texture"); }
            return new SkinInfo(texture.toString(),model.equals("slim"));
        } catch(NoSuchMethodException old) {
            Field f=CpmDollRenderer.class.getDeclaredField("slim"); f.setAccessible(true);
            return new SkinInfo(s.toString(),accessor(result,"model")==f.get(null));
        }
    }
    private static Object prepared(TotemName name) throws Exception {
        try { return CpmDollRenderer.class.getMethod("preview",TotemName.class,int.class,int.class).invoke(null,name,0xF000F0,0); }
        catch(NoSuchMethodException old) {
            Method m;
            try { m=CpmDollRenderer.class.getDeclaredMethod("prepare",TotemName.class); }
            catch(NoSuchMethodException mid){m=CpmDollRenderer.class.getDeclaredMethod("find",TotemName.class);}
            m.setAccessible(true);return m.invoke(null,name);
        }
    }
    private static Object accessor(Object obj,String name) throws Exception {
        Method m=obj.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(obj);
    }
    private static Object field(Object obj,String name) throws Exception {
        for(Class<?> c=obj.getClass();c!=null;c=c.getSuperclass()){
            try { Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(obj); }
            catch(NoSuchFieldException ignored){}
        }
        throw new NoSuchFieldException(name);
    }
    private static Object call(Object o,String name,Object...args) throws Exception {
        for(Method m:o.getClass().getMethods()){
            if(!m.getName().equals(name)||m.getParameterCount()!=args.length) continue;
            try{return m.invoke(o,args);}catch(IllegalArgumentException ignored){}
        }
        throw new NoSuchMethodException(o.getClass()+"."+name);
    }
    private static Object screen(Minecraft mc) throws Exception {
        try{return field(mc,"screen");}catch(NoSuchFieldException n){return call(field(mc,"gui"),"screen");}
    }
    private static Object overlay(Minecraft mc) throws Exception {
        try{return field(mc,"overlay");}catch(NoSuchFieldException n){return call(field(mc,"gui"),"overlay");}
    }
    private static void openWorld(Minecraft mc,Object screen) throws Exception {
        LevelSettings settings=null;
        for(Constructor<?> c:LevelSettings.class.getConstructors()){
            Object[] args=new Object[c.getParameterCount()];
            Class<?>[] ts=c.getParameterTypes();int bool=0;
            for(int i=0;i<ts.length;i++){
                Class<?> t=ts[i];
                if(t==String.class)args[i]="MTD Skin QA";
                else if(t==GameType.class)args[i]=GameType.CREATIVE;
                else if(t==boolean.class)args[i]=++bool>1;
                else if(t==Difficulty.class)args[i]=Difficulty.PEACEFUL;
                else if(t==WorldDataConfiguration.class)args[i]=WorldDataConfiguration.DEFAULT;
                else if(t.getSimpleName().equals("DifficultySettings"))args[i]=t.getField("DEFAULT").get(null);
                else if(t.getSimpleName().equals("GameRules")){
                    try{args[i]=t.getConstructor().newInstance();}catch(NoSuchMethodException old){
                        Class<?> f=Class.forName("net.minecraft.world.flag.FeatureFlags");
                        Object flags=f.getField("DEFAULT_FLAGS").get(null);
                        args[i]=t.getConstructor(flags.getClass()).newInstance(flags);
                    }
                } else throw new AssertionError("unknown LevelSettings parameter "+t);
            }
            settings=(LevelSettings)c.newInstance(args);break;
        }
        require(settings!=null,"LevelSettings");
        Function<Object,Object> dims=registry->{
            try {
                for(String n:new String[]{"createTestWorldDimensions","createNormalWorldDimensions"})
                    for(Method m:WorldPresets.class.getMethods())
                        if(m.getName().equals(n)&&m.getParameterCount()==1)return m.invoke(null,registry);
                throw new AssertionError("no dimensions factory");
            }catch(Exception e){throw new RuntimeException(e);}
        };
        Object flow=call(mc,"createWorldOpenFlows");
        for(Method m:flow.getClass().getMethods()){
            if(!m.getName().equals("createFreshLevel"))continue;
            Object[] args=m.getParameterCount()==4?
                new Object[]{"MTD-QA",settings,new WorldOptions(735921L,false,false),dims}:
                new Object[]{"MTD-QA",settings,new WorldOptions(735921L,false,false),dims,screen};
            m.invoke(flow,args);return;
        }
        throw new AssertionError("world creation method unavailable");
    }
}
