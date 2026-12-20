/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.client.jiki;
import com.hexhaki.fruit.*;
import com.hexhaki.piece.client.LoopSound;
import com.hexhaki.piece.client.radiance.PrismPass;
import com.hexhaki.fruit.client.*;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.jiki.ScrapArt.V;
import com.hexhaki.piece.server.JikiKit;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.suna.SandFloor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.*;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.client.event.*;
import java.util.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import static java.lang.Math.*;
import static com.hexhaki.piece.jiki.ForgeClock.*;

/**
 * The Jiki Jiki no Mi on the client: the scrap arm worn in place of the right arm and sleeve (both model widths), the rocket boots, the
 * cannon, and every effect as 3D scrap geometry (jiki/ScrapArt) with the shared glow pass (client/radiance/PrismPass); client/dragon/UoFx
 * hands it S2CUoFx kinds 920 to 937, and client/jiki/ScrapPhoton adds the Photon effects when Photon is installed.
 * <p>
 * The arm belongs to the body: it turns with the body's own yaw, and while a move aims (the jaws, the lob, the rocket fist, the cannon)
 * the body is turned to the aim so the shoulder never leaves it. The beam leaves the barrel's own mouth wherever the body is and swings
 * after the look one step a tick (ForgeClock.turn, the server's own steps); it stops at the first block it meets, and its blast there
 * breaks the floor. In the first person the arm takes the game arm's place through the game's own arm pass (its swing, its sway, held
 * items as ever). With every power off the arm breaks apart and the real arm shows; switched back on, the scrap flies back together.
 */
@Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT)
public final class JikiFx implements ClientKit {
    @Override public Fruit fruit(){return Fruit.JIKI;}
    @Override public List<FruitMove> moves(){return JikiKit.MOVES;}
    private static final class Fx{
        final S2CUoFx m;final long born;
        /** A blast's floor (its height, NaN in the open air) and that floor's colour. */
        double floor=Double.NaN;int colour=0x7a6a58;
        Fx(S2CUoFx m,long born){this.m=m;this.born=born;}
        double age(float dt){return max(0,clock-born-1+dt);}
    }
    /** A beam's aim while it fires: a step a tick toward the look, as the server takes it. */
    private static final class Aim{double[] now,before;Aim(double[] d){now=d;before=d;}}
    /** The arm's switch: the powers on or off, and the tick they last switched (the arm breaks off, or flies back together). */
    private static final class Arm{boolean on;long since=-100000;}
    /** How long the arm takes to break apart, and to come back together (ticks). */
    static final int BREAK=16,FORGE=14;
    /**
     * The first-person arm's size against the third person's: the scrap fist where the game's own fist is; the cannon smaller, kept to the
     * lower right of the view.
     */
    static final double HAND=.85,CANNON=.6;
    /** The cannon's mouth as the own first-person view last drew it: {x, y on the screen (-1 to 1), distance from the eye}. */
    private static final double[] SIGHT=new double[3];
    private static long sightAt;
    private static final Map<Integer,Fx> gestures=new HashMap<>();
    private static final Map<Integer,Aim> aims=new HashMap<>();
    private static final Map<Integer,Arm> arms=new HashMap<>();
    private static final Map<Integer,LoopSound> hums=new HashMap<>();
    private static final List<Fx> effects=new ArrayList<>();
    private static final Set<AbstractClientPlayer> visible=new LinkedHashSet<>();
    private static final Map<Integer,Map<ModelPart,Boolean>> hidden=new HashMap<>();
    private static ClientLevel scene;
    private static long clock;
    private static boolean ready;
    private static void world(ClientLevel level){
        if(level==scene)return;
        gestures.clear();effects.clear();visible.clear();aims.clear();arms.clear();clock=0;scene=level;
        hums.values().forEach(LoopSound::end);hums.clear();
        hidden.values().forEach(m->m.forEach((part,old)->part.f_104207_=old));hidden.clear();
    }
    public static void accept(S2CUoFx m){
        world(Minecraft.m_91087_().f_91073_);if(scene==null)return;
        int k=m.kind(),id=m.user();
        ScrapPhoton.event(m,clock);
        if(k==CLEAR){gestures.remove(id);aims.remove(id);effects.removeIf(f->f.m.user()==id);return;}
        if(k==PUNCH||k==OPEN||k==THROW||k==LAUNCH||k==BOOTS||k==FORM||k==FIRE||k==RETURN){
            gestures.remove(id);aims.remove(id);
            if(m.ticks()>0)gestures.put(id,new Fx(m,clock));
            if(k==FIRE)aims.put(id,new Aim(unit(m.ax(),m.ay(),m.az())));
            if(k==FORM)hum(id);
            return;
        }
        if(effects.size()>=96)effects.remove(0);
        if(m.ticks()<=0)return;
        Fx f=new Fx(m,clock);
        if(k==BURST)ground(f);
        effects.add(f);
    }
    private static double[] unit(double x,double y,double z){double l=sqrt(x*x+y*y+z*z);return l<1e-9?new double[]{0,0,1}:new double[]{x/l,y/l,z/l};}
    /** The floor under a blast (within its own size below it) and its colour, for the ground it breaks. */
    private static void ground(Fx f){
        var m=f.m;
        try{
            double top=SandFloor.at(scene,m.x(),m.y()+.5,m.z(),2,(int)ceil(m.size()+2));
            if(Double.isNaN(top))return;
            f.floor=top;
            BlockPos pos=new BlockPos((int)floor(m.x()),(int)floor(top-.2),(int)floor(m.z()));
            int rgb=scene.m_8055_(pos).m_284242_(scene,pos).f_283871_;
            if(rgb!=0)f.colour=rgb;
        }catch(RuntimeException failure){f.floor=Double.NaN;}
    }
    /** The cannon's hum while it charges: rising as the charge builds, fading out the moment it fires or stops. */
    private static void hum(int id){
        Entity e=scene.m_6815_(id);
        if(!(e instanceof AbstractClientPlayer p))return;
        LoopSound old=hums.remove(id);if(old!=null)old.end();
        Fx g=gestures.get(id);
        LoopSound s=LoopSound.rising("piece.jiki.hum",p,.95f,()->{
            Fx now=gestures.get(id);
            double held=now==null||now.m.kind()!=FORM?FULL:now.age(0);
            return .74+.52*smooth((held-6)/(FULL-6));
        },1.4,()->{Fx now=gestures.get(id);return now!=null&&now==g;});
        if(s!=null)hums.put(id,s);
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!ready){ClientKits.KITS.put(Fruit.JIKI,new JikiFx());ready=true;}
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);if(scene==null||mc.m_91104_())return;
        effects.removeIf(f->clock-f.born>=(f.m.kind()==BURST?BLAST:f.m.ticks()));
        gestures.values().removeIf(f->clock-f.born>=f.m.ticks());
        aims.keySet().removeIf(id->{Fx g=gestures.get(id);return g==null||g.m.kind()!=FIRE;});
        hums.keySet().removeIf(id->{Fx g=gestures.get(id);return g==null||g.m.kind()!=FORM;});
        for(var a:aims.entrySet()){
            Entity who=scene.m_6815_(a.getKey());
            Aim aim=a.getValue();aim.before=aim.now;
            if(who instanceof AbstractClientPlayer p)aim.now=turn(aim.now,look(p,1),TURN);
        }
        for(Map.Entry<Integer,Fx> g:gestures.entrySet()){
            Fx f=g.getValue();
            if(f.m.kind()==FORM&&clock-f.born==FULL&&scene.m_6815_(g.getKey()) instanceof AbstractClientPlayer p)
                play(p,"piece.jiki.pulse",.9f,1.45f);
        }
        for(AbstractClientPlayer p:scene.m_6907_()){
            int id=p.m_19879_();
            if(FruitClient.fruit(id)!=Fruit.JIKI){arms.remove(id);continue;}
            boolean on=FruitClient.active(id);
            Arm a=arms.get(id);
            if(a==null){a=new Arm();a.on=on;arms.put(id,a);continue;}
            if(a.on==on)continue;
            a.on=on;a.since=clock;
            if(on)play(p,"piece.jiki.rebuild",.85f,1.05f);
            else play(p,"piece.jiki.field",.75f,1.35f);
        }
        if(clock%200==0)arms.keySet().removeIf(id->!(scene.m_6815_(id) instanceof AbstractClientPlayer));
        clock++;
    }
    private static void play(AbstractClientPlayer p,String name,float volume,float pitch){
        var event=com.hexhaki.piece.PieceSounds.event(name);
        if(event!=null)scene.m_7785_(p.m_20185_(),p.m_20186_()+1.2,p.m_20189_(),event,SoundSource.PLAYERS,volume,pitch,false);
    }
    /** A blast's floor stays broken a while after its fire has gone (ticks). */
    static final int BLAST=64;
    private static boolean eater(AbstractClientPlayer p){
        return !p.m_20145_()&&p.m_6084_()&&FruitClient.fruit(p.m_19879_())==Fruit.JIKI;
    }
    /** How far the scrap arm is broken apart now: 0 whole, 1 gone (every power off). */
    static double broken(AbstractClientPlayer p,float partial){
        Arm a=arms.get(p.m_19879_());
        if(a==null)return FruitClient.active(p.m_19879_())?0:1;
        double age=max(0,clock-a.since-1+partial);
        return a.on?1-smooth(age/FORGE):smooth(age/BREAK);
    }
    /** Whether the real arm hides under the scrap one: while the powers are on and the scrap mostly together. */
    static boolean covered(AbstractClientPlayer p,float partial){
        Arm a=arms.get(p.m_19879_());
        boolean on=a==null?FruitClient.active(p.m_19879_()):a.on;
        return on&&broken(p,partial)<.35;
    }
    /** The gestures that aim: the body turns to their aim so the arm stays on its shoulder. */
    static boolean aimed(int k){return k==OPEN||k==THROW||k==LAUNCH||k==FORM||k==FIRE;}
    /** The look (unit) at {@code partial}. */
    static double[] look(AbstractClientPlayer p,float partial){
        double yaw=toRadians(p.f_20886_+IEEEremainder(p.f_20885_-p.f_20886_,360)*partial);
        double pitch=toRadians(p.f_19860_+(p.m_146909_()-p.f_19860_)*partial);
        return new double[]{-sin(yaw)*cos(pitch),-sin(pitch),cos(yaw)*cos(pitch)};
    }
    /** Where a gesture aims now: the beam's own aim while it fires, else the look. */
    static V aim(AbstractClientPlayer p,Fx f,float partial){
        if(f!=null&&f.m.kind()==FIRE){
            Aim a=aims.get(p.m_19879_());
            if(a!=null){
                double x=a.before[0]+(a.now[0]-a.before[0])*partial,y=a.before[1]+(a.now[1]-a.before[1])*partial,
                    z=a.before[2]+(a.now[2]-a.before[2])*partial,l=max(1e-6,sqrt(x*x+y*y+z*z));
                return new V(x/l,y/l,z/l);
            }
        }
        double[] d=look(p,partial);return new V(d[0],d[1],d[2]);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void pre(RenderLivingEvent.Pre<?,?> e){
        if(!(e.getEntity() instanceof AbstractClientPlayer p)||!eater(p))return;
        if(!(e.getRenderer().m_7200_() instanceof PlayerModel<?> model))return;
        world(Minecraft.m_91087_().f_91073_);
        int id=p.m_19879_();float partial=e.getPartialTick();
        Fx f=gestures.get(id);
        if(f!=null&&aimed(f.m.kind())){
            // the body turned to the aim: the arm and its cannon stay on the shoulder whichever way the player turns
            V d=aim(p,f,partial);
            float yaw=(float)toDegrees(atan2(-d.x(),d.z()));
            p.f_20883_=yaw;p.f_20884_=yaw;
        }
        if(!covered(p,partial))return;
        var values=hidden.computeIfAbsent(id,k->new HashMap<>());
        for(ModelPart part:new ModelPart[]{model.f_102811_,model.f_103375_}){
            values.putIfAbsent(part,part.f_104207_);part.f_104207_=false;
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void post(RenderLivingEvent.Post<?,?> e){
        var old=hidden.remove(e.getEntity().m_19879_());
        if(old!=null)old.forEach((part,v)->part.f_104207_=v);
        if(e.getEntity() instanceof AbstractClientPlayer p&&eater(p))visible.add(p);
    }
    /** Quads into a buffer: through {@code matrix}, or as they are (points already in the view's own space) when it is null. */
    private record Writer(VertexConsumer buffer,Matrix4f matrix) implements FireMesh.Sink {
        @Override public void quad(double[] p,int[] c){
            for(int j=0;j<4;j++){
                int k=c[j];
                VertexConsumer v=matrix==null?buffer.m_5483_(p[j*3],p[j*3+1],p[j*3+2])
                    :buffer.m_252986_(matrix,(float)p[j*3],(float)p[j*3+1],(float)p[j*3+2]);
                v.m_85950_((k>>16&255)/255f,(k>>8&255)/255f,(k&255)/255f,(k>>>24)/255f).m_5752_();
            }
        }
    }
    private static V v(Vec3 p){return new V(p.f_82479_,p.f_82480_,p.f_82481_);}
    private static V axis(S2CUoFx m){return new V(m.ax(),m.ay(),m.az());}
    /** The direction the arm's frame takes: the aim for an aiming gesture (the body is turned to it), else the body's yaw and the look's pitch. */
    private static V facing(AbstractClientPlayer p,Fx f,float partial){
        int k=f==null?IDLE:f.m.kind();
        if(aimed(k))return aim(p,f,partial);
        double yaw=toRadians(p.f_20884_+IEEEremainder(p.f_20883_-p.f_20884_,360)*partial);
        double pitch=k==RETURN?toRadians(p.f_19860_+(p.m_146909_()-p.f_19860_)*partial):0;
        return new V(-sin(yaw)*cos(pitch),-sin(pitch),cos(yaw)*cos(pitch));
    }
    private static double gestureTime(Fx f,int k,float partial){
        return f==null||k==BOOTS?clock%1024+partial:f.age(partial);
    }
    private static void draw(ScrapArt art,AbstractClientPlayer p,V feet,float partial){
        Fx f=gestures.get(p.m_19879_());
        int k=f==null?IDLE:f.m.kind();
        double broken=broken(p,partial);
        if(broken>=1)return;
        art.wearer(feet,facing(p,f,partial),"slim".equals(p.m_108564_()),k,f==null?0:f.m.id(),gestureTime(f,k,partial),
            f==null?1:f.m.size(),false,broken);
    }
    /** The game draws its own hand (held items, the swing): the arm itself is swapped in its arm pass ({@link #arm}). */
    @Override public boolean firstPerson(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,float partial){
        return false;
    }
    /**
     * The game's right arm in the first person, swapped for the scrap arm: the game's arm part is the shoulder pivot (5 pixels right of the
     * middle, 2 down from the top of the body, 2.5 for the slim arm) turned 0.1 radian about its depth (the idle sway the game gives it
     * there); the rig's frame (x right, y up, z ahead from the shoulder line) is laid on it and taken into the view's own space. The hand's
     * move for the playing clip (style/HandMoves through client/FirstPersonHand) is already on the pose, so the cannon swings onto the
     * crosshair with it; while the own beam fires, the cannon's mouth on the screen is kept for the beam to leave from ({@link #sight}).
     */
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void arm(RenderArmEvent e){
        AbstractClientPlayer p=e.getPlayer();
        if(e.getArm().ordinal()!=1||p==null||!eater(p))return;
        world(Minecraft.m_91087_().f_91073_);if(scene==null)return;
        float partial=Minecraft.m_91087_().m_91296_();
        double broken=broken(p,partial);
        if(broken>=1)return;
        Fx f=gestures.get(p.m_19879_());
        int k=f==null?IDLE:f.m.kind();
        boolean slim="slim".equals(p.m_108564_());
        Matrix4f view=e.getPoseStack().m_85850_().m_252922_();
        double px=-5/16.,py=(slim?2.5:2)/16.,c=cos(.1),s=sin(.1);
        double ox=-px,oy=.125-py;
        double[] o={px+ox*c-oy*s,py+ox*s+oy*c,0};
        V at=into(view,o[0],o[1],o[2]);
        V right=into(view,o[0]-c,o[1]-s,o[2]).add(at,-1),up=into(view,o[0]+s,o[1]-c,o[2]).add(at,-1),ahead=into(view,o[0],o[1],o[2]-1).add(at,-1);
        MultiBufferSource buffers=e.getMultiBufferSource();
        RenderType type=RenderType.m_269166_();
        ScrapArt art=new ScrapArt(new Writer(buffers.m_6299_(type),null),.8);
        boolean glow=k==FORM&&buffers instanceof MultiBufferSource.BufferSource;
        if(glow)PrismPass.begin(.54*com.hexhaki.piece.client.fx.PieceFx.density());
        double t=gestureTime(f,k,partial),scale=ScrapArt.handScale(k,t,HAND,CANNON);
        try{
            art.hand(at,right,up,ahead,slim,k,f==null?0:f.m.id(),t,f==null?1:f.m.size(),scale,broken);
            if(k==FIRE&&p==Minecraft.m_91087_().f_91074_){
                // where the own beam leaves: the mouth as it shows on the screen, so the world's beam meets the barrel at any field of view
                V mouth=art.handMouth(at,right,up,ahead,slim,k,t,scale)[0];
                Vector3f n=RenderSystem.getProjectionMatrix().transformProject(new Vector3f((float)mouth.x(),(float)mouth.y(),(float)mouth.z()));
                SIGHT[0]=n.x;SIGHT[1]=n.y;SIGHT[2]=sqrt(mouth.dot(mouth));sightAt=System.nanoTime();
            }
        }finally{
            if(glow){
                var source=(MultiBufferSource.BufferSource)buffers;
                source.m_109912_(type);PrismPass.finishRaw(source);
            }
        }
        if(covered(p,partial))e.setCanceled(true);
    }
    /**
     * The own cannon's mouth in the world (camera relative): the point the world's projection shows where the first-person cannon's mouth
     * is on the screen, as far from the eye.
     */
    private static V sight(PoseStack pose){
        Matrix4f unproject=new Matrix4f(RenderSystem.getProjectionMatrix()).invert();
        Vector3f near=unproject.transformProject(new Vector3f((float)SIGHT[0],(float)SIGHT[1],-1f));
        Vector3f far=unproject.transformProject(new Vector3f((float)SIGHT[0],(float)SIGHT[1],1f));
        V way=new V(far.x-near.x,far.y-near.y,far.z-near.z).unit();
        Vector3f at=new Matrix4f(pose.m_85850_().m_252922_()).invert().transformPosition(
            new Vector3f((float)(way.x()*SIGHT[2]),(float)(way.y()*SIGHT[2]),(float)(way.z()*SIGHT[2])));
        return new V(at.x,at.y,at.z);
    }
    private static V into(Matrix4f view,double x,double y,double z){
        Vector3f q=view.transformPosition(new Vector3f((float)x,(float)y,(float)z));
        return new V(q.x,q.y,q.z);
    }
    /** One's own body held in place while the beam fires (the look stays free: the beam follows it). */
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void still(MovementInputUpdateEvent e){
        Minecraft mc=Minecraft.m_91087_();
        if(mc.f_91074_==null||e.getEntity()!=mc.f_91074_)return;
        Fx f=gestures.get(mc.f_91074_.m_19879_());
        if(f==null||f.m.kind()!=FIRE)return;
        net.minecraft.client.player.Input input=e.getInput();
        input.f_108566_=0;input.f_108567_=0;input.f_108572_=false;input.f_108573_=false;
    }
    /** How far the beam reaches before a block stops it, from {@code from} (world) along {@code d}. */
    private static double reach(Entity who,Vec3 from,V d){
        Vec3 to=from.m_82520_(d.x()*RANGE,d.y()*RANGE,d.z()*RANGE);
        try{
            var hit=scene.m_45547_(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,who));
            return hit.m_6662_()==HitResult.Type.BLOCK?hit.m_82450_().m_82554_(from):RANGE;
        }catch(RuntimeException failure){return RANGE;}
    }
    @SubscribeEvent public static void stage(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);
        if(scene==null||effects.isEmpty()&&visible.isEmpty())return;
        var buffers=mc.m_91269_().m_110104_();RenderType type=RenderType.m_269166_();
        PrismPass.begin(com.hexhaki.piece.client.fx.PieceFx.density()/max(1.,effects.size()/12.));
        try{
            Vec3 cam=e.getCamera().m_90583_();float dt=e.getPartialTick();
            ScrapArt art=new ScrapArt(new Writer(buffers.m_6299_(type),e.getPoseStack().m_85850_().m_252922_()),
                com.hexhaki.piece.client.fx.PieceFx.density()/max(1.,effects.size()/12.));
            for(var p:visible){
                if(!eater(p)||p==mc.f_91074_&&mc.f_91066_.m_92176_()==CameraType.FIRST_PERSON)continue;
                draw(art,p,v(p.m_20318_(dt).m_82546_(cam)),dt);
            }
            for(Fx f:effects){
                var m=f.m;V origin=new V(m.x()-cam.f_82479_,m.y()-cam.f_82480_,m.z()-cam.f_82481_);
                V dir=axis(m);
                if(m.kind()==FLASH&&scene.m_6815_(m.user()) instanceof AbstractClientPlayer p){
                    // the beam leaves the barrel's own mouth, along the beam's own aim, wherever the body is now
                    Fx g=gestures.get(m.user());
                    if(g!=null&&g.m.kind()==FIRE){
                        dir=aim(p,g,dt);
                        origin=p==mc.f_91074_&&mc.f_91066_.m_92176_()==CameraType.FIRST_PERSON&&System.nanoTime()-sightAt<250_000_000L
                            ?sight(e.getPoseStack()):ScrapArt.muzzle(v(p.m_20318_(dt).m_82546_(cam)),dir,"slim".equals(p.m_108564_()),FIRE,g.age(dt));
                    }
                    art.reach(reach(p,cam.m_82520_(origin.x(),origin.y(),origin.z()),dir));
                }
                if(origin.x()*origin.x()+origin.z()*origin.z()>144*144)continue;
                // the blast's own fire is over at 48 ticks; only the broken floor stays out to BLAST
                if(m.kind()!=BURST||f.age(dt)<48)art.effect(m.kind(),origin,dir,f.age(dt),m.size(),m.id(),m.kind()==BURST?48:m.ticks());
                art.reach(RANGE);
                if(m.kind()==BURST&&!Double.isNaN(f.floor))
                    art.quake(new V(origin.x(),f.floor-cam.f_82480_,origin.z()),f.colour,f.age(dt),m.size(),m.id(),BLAST);
            }
        }finally{visible.clear();buffers.m_109912_(type);PrismPass.finish(buffers,e.getPoseStack());}
    }
}
