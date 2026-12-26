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
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.hexhaki.fruit.client.*;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.jiki.JikiSounds;
import com.hexhaki.piece.jiki.Magnet;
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
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import com.hexhaki.fx.client.FxDraw;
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
 * cannon (jiki/ScrapArt), and every effect of the moves (jiki/Magnet) as 3D geometry; client/dragon/UoFx hands it S2CUoFx kinds 920 to 938, and
 * client/jiki/ScrapPhoton adds the Photon effects when Photon is installed.
 * <p>
 * The arm belongs to the body: it turns with the body's own yaw, and while a move aims (the jaws, the lob, the rocket fist, the cannon) the
 * body is turned to the aim. It rides the body's own right arm as the body is drawn ({@link Grip}): the walk's swing, a swing of the hand, the
 * playing clip and the body's lean move it as they move the arm it takes the place of, the forearm bent at the elbow as the clip bends the
 * arm's (so a held sword stays in the scrap fist); only the cannon is moved by the rig's own clip. The rocket boots are built on the legs as
 * they are held, their jets out of the soles, whatever else the arm is doing. The worn armour's right sleeve is left out with the arm it covers
 * (client/armor/ArmourFollowsBody).
 * <p>
 * Saws and the fist fly here by the server's own rules ({@link Saw}, {@link Fist}: ForgeClock's speeds and turns), each to the arm as it is held
 * now. The beam leaves the barrel's own mouth wherever the body is and swings after the look one step a tick (ForgeClock.turn, the server's
 * own steps); it stops at the first block it meets and eats its way through it a little at a time, and its blast tears the ground out there; the
 * blocks torn out are thrown ({@link FlungBlocks}). In the first person the arm takes the game arm's place through the game's own arm pass (its
 * swing, its sway, held items as ever). With every power off the arm breaks apart and the real arm shows; switched back on, the scrap flies back
 * together.
 */
@Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT)
public final class JikiFx implements ClientKit {
    @Override public Fruit fruit(){return Fruit.JIKI;}
    @Override public List<FruitMove> moves(){return JikiKit.MOVES;}
    private static final class Fx{
        final S2CUoFx m;final long born;
        /** When it is over (ticks after it began), and since when the fist it sent off is home (-1: still out). */
        int ticks;long home=-1;
        /** A blast's floor (its height, NaN in the open air). */
        double floor=Double.NaN;
        Fx(S2CUoFx m,long born){this.m=m;this.born=born;this.ticks=m.ticks();}
        double age(float dt){return max(0,clock-born-1+dt);}
    }
    /** A saw in the air: where it is and was, its way, whom it is after (-1 no one), which of the three, what it is doing and since when. */
    private static final class Saw{
        final int user,after,index;final long born;
        int what=OUT;long since;
        double[] at,was,way;
        Saw(S2CUoFx m,long now){
            user=m.user();after=(int)m.by();index=m.ticks();born=now;since=now;
            at=new double[]{m.x(),m.y(),m.z()};was=at.clone();way=unit(m.ax(),m.ay(),m.az());
        }
        void tick(ClientLevel level){
            was=at.clone();
            if(what==STOPPED)return;
            if(what==HOME){
                if(!(level.m_6815_(user) instanceof AbstractClientPlayer p))return;
                double[] to=palm(p,1);double x=to[0]-at[0],y=to[1]-at[1],z=to[2]-at[2],far=max(1e-6,sqrt(x*x+y*y+z*z)),k=min(1,SAW_HOME/far);
                way=new double[]{x/far,y/far,z/far};
                at=new double[]{at[0]+x*k,at[1]+y*k,at[2]+z*k};
                return;
            }
            if(after>=0&&level.m_6815_(after) instanceof net.minecraft.world.entity.LivingEntity body&&body.m_6084_()){
                double x=body.m_20185_()-at[0],y=body.m_20186_()+body.m_20206_()*.5-at[1],z=body.m_20189_()-at[2];
                if(x*way[0]+y*way[1]+z*way[2]>0)way=turn(way,unit(x,y,z),SAW_TURN);
            }
            at=new double[]{at[0]+way[0]*SAW_SPEED,at[1]+way[1]*SAW_SPEED,at[2]+way[2]*SAW_SPEED};
        }
    }
    /** The fist off its arm: its way out and how far, then (home) where it is and was. */
    private static final class Fist{
        final double[] from,way;final double range;final long born;final int seed;
        int what=OUT;long since;
        double[] at,was;
        Fist(S2CUoFx m,long now){
            from=new double[]{m.x(),m.y(),m.z()};way=unit(m.ax(),m.ay(),m.az());range=m.size();born=now;since=now;at=from;was=from;seed=(int)now*7;
        }
        void tick(ClientLevel level,int user){
            was=at;
            if(what==OUT){
                double k=min(FIST,clock-born)*range/FIST;
                at=new double[]{from[0]+way[0]*k,from[1]+way[1]*k,from[2]+way[2]*k};
                return;
            }
            if(!(level.m_6815_(user) instanceof AbstractClientPlayer p))return;
            double[] to=palm(p,1);double x=to[0]-at[0],y=to[1]-at[1],z=to[2]-at[2],far=max(1e-6,sqrt(x*x+y*y+z*z)),k=min(1,FIST_HOME/far);
            at=new double[]{at[0]+x*k,at[1]+y*k,at[2]+z*k};
        }
    }
    /** The dynamo: where it stands, since when, when it began to be drawn in (-1: not), how high the ground is under each of its splinters. */
    private static final class Dynamo{
        final Vec3 foot;final long born;final int ticks,user;long drawn=-1;final double[] floors=new double[Magnet.STAND];
        Dynamo(S2CUoFx m,long now){
            foot=new Vec3(m.x(),m.y(),m.z());born=now;ticks=m.ticks();user=m.user();
            SandFloor.Cells cells=SandFloor.cells(scene);
            for(int i=0;i<floors.length;i++){
                double[] at=Magnet.stand(i,FIELD);
                try{floors[i]=SandFloor.at(cells,foot.f_82479_+at[0],foot.f_82480_+.6,foot.f_82481_+at[1],2,3)-foot.f_82480_;}
                catch(RuntimeException failure){floors[i]=Double.NaN;}
            }
        }
    }
    /** A beam's aim while it fires: a step a tick toward the look, as the server takes it. */
    private static final class Aim{double[] now,before;Aim(double[] d){now=d;before=d;}}
    /**
     * The scrap arm's switch: on for as long as the powers are on, whatever the eater does; and the tick it last switched (the arm breaks
     * off, or flies back together).
     */
    private static final class Arm{boolean on;long since=-100000;}
    /** How long the arm takes to break apart as the powers go off, and to come back together as they come on (ticks). */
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
    /** The boots' flights, by who flies; the saws and dynamos by their own numbers; the fists off their arms by whose they are. */
    private static final Map<Integer,Fx> boots=new HashMap<>();
    private static final Map<Integer,Saw> saws=new HashMap<>();
    private static final Map<Integer,Dynamo> dynamos=new HashMap<>();
    private static final Map<Integer,Fist> fists=new HashMap<>();
    private static final Map<Integer,Aim> aims=new HashMap<>();
    private static final Map<Integer,Arm> arms=new HashMap<>();
    private static final Map<Integer,LoopSound> voices=new HashMap<>();
    private static final List<Fx> effects=new ArrayList<>();
    private static final Set<AbstractClientPlayer> visible=new LinkedHashSet<>();
    private static final Map<Integer,Map<ModelPart,Boolean>> hidden=new HashMap<>();
    /**
     * The right arm and legs as the body holds them in this frame (camera relative), read in the body's own pass ({@link Grip}): the shoulder
     * line carried by the arm and the arm's frame, then each leg (left, right) as {sole, right, up, ahead}, and the world's light on them.
     */
    private record Hold(V at,V right,V up,V ahead,V[] fore,V[][] legs,double light){}
    private static final Map<Integer,Hold> holds=new HashMap<>();
    /** How long the arm takes to leave the body's arm for a rigged gesture's own clip, and to come back to it (ticks). */
    static final double FOLLOW=4;
    private static ClientLevel scene;
    private static long clock;
    private static boolean ready;
    private static void world(ClientLevel level){
        if(level==scene)return;
        gestures.clear();effects.clear();visible.clear();aims.clear();arms.clear();boots.clear();saws.clear();dynamos.clear();fists.clear();clock=0;scene=level;
        voices.values().forEach(LoopSound::end);voices.clear();
        hidden.values().forEach(m->m.forEach((part,old)->part.f_104207_=old));hidden.clear();
        holds.clear();FlungBlocks.clear();
    }
    public static void accept(S2CUoFx m){
        world(Minecraft.m_91087_().f_91073_);if(scene==null)return;
        int k=m.kind(),id=m.user();
        ScrapPhoton.event(m,clock);
        if(k==CLEAR){
            gestures.remove(id);aims.remove(id);boots.remove(id);fists.remove(id);
            saws.values().removeIf(w->w.user==id);dynamos.values().removeIf(d->d.user==id);effects.removeIf(f->f.m.user()==id&&f.m.kind()==ORB);
            return;
        }
        if(k==BOOTS){
            if(m.ticks()>0){
                Fx f=new Fx(m,clock);boots.put(id,f);
                if(scene.m_6815_(id) instanceof AbstractClientPlayer p)LoopSound.play(JikiSounds.JETS,p,.55f,1f,true,true,1.0,()->boots.get(id)==f);
                effect(m); // the ground blown at as they light
            }else boots.remove(id);
            return;
        }
        if(k==SAW){saw(m);return;}
        if(k==ROCKET){fist(m,id);return;}
        if(k==PIT){dynamo(m);return;}
        if(k==OPEN||k==THROW||k==LAUNCH||k==FORM||k==FIRE||k==RETURN){
            gestures.remove(id);aims.remove(id);
            if(m.ticks()>0)gestures.put(id,new Fx(m,clock));
            if(k==FIRE)aims.put(id,new Aim(unit(m.ax(),m.ay(),m.az())));
            if(k==FORM||k==FIRE)voice(id,k==FORM?JikiSounds.CHARGE:JikiSounds.BEAM,k==FORM,false);
            return;
        }
        if(k==BORE||k==BURST&&m.bx()>0){
            // the ground the server tears out there (its radius in bx), thrown out of the struck face toward the one who fired
            Vec3 at=new Vec3(m.x(),m.y(),m.z()),back=new Vec3(-m.ax(),-m.ay(),-m.az());
            double torn=m.bx();
            // only the blocks well inside the crater's rough edge (server/Craters tears every one within four fifths of it)
            if(k==BORE)FlungBlocks.toss(scene,at,at.m_82549_(back.m_82490_(1.2)),.8*torn,.34,back,7,m.user()*31+(int)clock,clock);
            else FlungBlocks.toss(scene,at,at.m_82549_(back.m_82490_(.8)),.8*torn,.62+.05*torn,back,48,m.user()*17+(int)clock,clock);
            if(k==BORE)return;
        }
        if(m.ticks()>0)effect(m);
    }
    private static Fx effect(S2CUoFx m){
        if(effects.size()>=96)effects.remove(0);
        Fx f=new Fx(m,clock);
        if(m.kind()==BURST||m.kind()==BOOTS)ground(f);
        effects.add(f);
        return f;
    }
    private static void saw(S2CUoFx m){
        int what=(int)m.bx();
        if(what==OUT){
            if(saws.size()<64)saws.put(m.id(),new Saw(m,clock));
            if(m.ticks()==0)effects.add(new Fx(m,clock)); // the palm sprung open, with the first of them
            return;
        }
        Saw w=saws.get(m.id());
        if(w==null)return;
        if(what==GONE){saws.remove(m.id());effects.add(new Fx(m,clock));return;}
        w.what=what;w.since=clock;w.at=new double[]{m.x(),m.y(),m.z()};
        if(what==STOPPED)w.was=w.at;
    }
    private static void fist(S2CUoFx m,int id){
        int what=(int)m.bx();
        if(what==OUT){fists.put(id,new Fist(m,clock));effects.add(new Fx(m,clock));return;}
        Fist f=fists.get(id);
        if(what==GONE){
            fists.remove(id);
            Fx g=gestures.get(id);
            if(g!=null&&g.m.kind()==LAUNCH){g.home=clock;g.ticks=(int)(clock-g.born)+JOINED;}
            effects.add(new Fx(m,clock));
            return;
        }
        if(f!=null){f.what=what;f.since=clock;f.at=new double[]{m.x(),m.y(),m.z()};}
    }
    private static void dynamo(S2CUoFx m){
        int what=(int)m.bx();
        if(what==OUT){effects.removeIf(f->f.m.kind()==ORB&&f.m.id()==m.id());if(dynamos.size()<16)dynamos.put(m.id(),new Dynamo(m,clock));return;}
        if(what==STOPPED){Dynamo d=dynamos.get(m.id());if(d!=null)d.drawn=clock;return;}
        dynamos.remove(m.id());effects.add(new Fx(m,clock));
    }
    /** How long an effect is drawn: its message's own time, or its art's. */
    private static int life(Fx f){
        return switch(f.m.kind()){
            case SAW->(int)f.m.bx()==GONE?Magnet.JOIN_LIFE:Magnet.LAUNCH_LIFE;
            case ROCKET->(int)f.m.bx()==GONE?Magnet.JOIN_LIFE:Magnet.LAUNCH_LIFE;
            case PIT->Magnet.CRUSH_LIFE;
            case BURST->Magnet.BLAST_LIFE;
            case BOOTS->Magnet.LAUNCH_LIFE;
            default->f.m.ticks();
        };
    }
    /** The hand of the scrap arm held out along the look (the world's x, y, z): where the saws and the fist come home to, as server/JikiMoves.mount has it. */
    private static double[] palm(AbstractClientPlayer p,float partial){
        Vec3 feet=p.m_20318_(partial);double[] d=look(p,partial);
        double flat=hypot(d[0],d[2]);double rx=flat<1e-4?-1:-d[2]/flat,rz=flat<1e-4?0:d[0]/flat;
        return new double[]{feet.f_82479_+.41*rx+.6*d[0],feet.f_82480_+1.375+.6*d[1],feet.f_82481_+.41*rz+.6*d[2]};
    }
    private static double[] unit(double x,double y,double z){double l=sqrt(x*x+y*y+z*z);return l<1e-9?new double[]{0,0,1}:new double[]{x/l,y/l,z/l};}
    /** The floor under a blast (within its own size below it), for the dust it drives out over it. */
    private static void ground(Fx f){
        var m=f.m;
        try{f.floor=SandFloor.at(scene,m.x(),m.y()+.5,m.z(),2,(int)ceil(m.size()+2));}
        catch(RuntimeException failure){f.floor=Double.NaN;}
    }
    /**
     * Damned Punk's voice on its cannon for as long as its gesture lasts, fading out the moment that ends: the charge going round, its
     * pitch climbing for as long as holding on makes the beam longer; the beam let go, then ({@code after}, over the end of that) its
     * steady roar going round until it explodes.
     */
    private static void voice(int id,String name,boolean charge,boolean after){
        Fx g=gestures.get(id);
        if(g==null||!(scene.m_6815_(id) instanceof AbstractClientPlayer p))return;
        if(!after){LoopSound old=voices.remove(id);if(old!=null)old.end();}
        java.util.function.BooleanSupplier on=()->gestures.get(id)==g;
        double[] held={0};
        LoopSound s=charge?LoopSound.rising(name,p,1f,()->{
            if(gestures.get(id)==g)held[0]=g.age(0);
            return tone(held[0]);
        },1.4,on):LoopSound.play(name,p,1f,1f,after,after,1.4,on);
        if(s!=null&&!after)voices.put(id,s);
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!ready){ClientKits.KITS.put(Fruit.JIKI,new JikiFx());ready=true;}
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);if(scene==null||mc.m_91104_())return;
        effects.removeIf(f->clock-f.born>=life(f));
        gestures.values().removeIf(f->clock-f.born>=f.ticks);
        boots.entrySet().removeIf(b->clock-b.getValue().born>=b.getValue().ticks||!(scene.m_6815_(b.getKey()) instanceof AbstractClientPlayer));
        saws.values().removeIf(w->clock-w.since>80);
        fists.values().removeIf(f->clock-f.since>FIST_LOST+20);
        dynamos.values().removeIf(d->clock-d.born>d.ticks+10);
        for(Saw w:saws.values())w.tick(scene);
        for(var f:fists.entrySet())f.getValue().tick(scene,f.getKey());
        FlungBlocks.tick(clock);
        aims.keySet().removeIf(id->{Fx g=gestures.get(id);return g==null||g.m.kind()!=FIRE;});
        voices.keySet().removeIf(id->{Fx g=gestures.get(id);return g==null||g.m.kind()!=FORM&&g.m.kind()!=FIRE;});
        for(var a:aims.entrySet()){
            Entity who=scene.m_6815_(a.getKey());
            Aim aim=a.getValue();aim.before=aim.now;
            if(who instanceof AbstractClientPlayer p)aim.now=turn(aim.now,look(p,1),TURN);
        }
        for(Map.Entry<Integer,Fx> g:gestures.entrySet()){
            Fx f=g.getValue();
            long held=clock-f.born;
            // two cues in the charge: its full strength, and the longest beam it can fire
            if(f.m.kind()==FORM&&(held==FULL||held==BEAM_MOST)&&scene.m_6815_(g.getKey()) instanceof AbstractClientPlayer p)
                play(p,JikiSounds.PULSE,.9f,held==FULL?1.35f:1.7f);
            if(f.m.kind()==FIRE&&held==BEAM_ON)voice(g.getKey(),JikiSounds.BEAM_HOLD,false,true);
        }
        for(AbstractClientPlayer p:scene.m_6907_()){
            int id=p.m_19879_();
            if(FruitClient.fruit(id)!=Fruit.JIKI){arms.remove(id);continue;}
            boolean on=FruitClient.active(id);
            Arm a=arms.get(id);
            if(a==null){a=new Arm();a.on=on;arms.put(id,a);continue;}
            if(a.on==on)continue;
            a.on=on;a.since=clock;
            if(on)play(p,JikiSounds.JOIN,.85f,.95f);
            else play(p,JikiSounds.THROW,.7f,1.1f);
        }
        if(clock%200==0)arms.keySet().removeIf(id->!(scene.m_6815_(id) instanceof AbstractClientPlayer));
        clock++;
    }
    private static void play(AbstractClientPlayer p,String name,float volume,float pitch){
        var event=com.hexhaki.piece.PieceSounds.event(name);
        if(event!=null)scene.m_7785_(p.m_20185_(),p.m_20186_()+1.2,p.m_20189_(),event,SoundSource.PLAYERS,volume,pitch,false);
    }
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
        if(Shaders.shadowPass()||!covered(p,partial))return; // the game's arm casts the arm's shadow under a shader pack
        var values=hidden.computeIfAbsent(id,k->new HashMap<>());
        for(ModelPart part:new ModelPart[]{model.f_102811_,model.f_103375_}){
            values.putIfAbsent(part,part.f_104207_);part.f_104207_=false;
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void post(RenderLivingEvent.Post<?,?> e){
        var old=hidden.remove(e.getEntity().m_19879_());
        if(old!=null)old.forEach((part,v)->part.f_104207_=v);
        if(!Shaders.shadowPass()&&e.getEntity() instanceof AbstractClientPlayer p&&eater(p))visible.add(p);
    }
    /**
     * The world's light on the eater (0.3 to 1), from the light the game draws them in and the time of day, so the metal darkens in a cave
     * and at night as the body it is on does; in full to eyes that see in the dark.
     */
    private static double light(int packed){
        Minecraft mc=Minecraft.m_91087_();
        if(mc.f_91074_!=null&&mc.f_91074_.m_21023_(net.minecraft.world.effect.MobEffects.f_19611_))return 1;
        double block=(packed>>4&15)/15.,sky=(packed>>20&15)/15.;
        if(scene!=null)sky*=max(.2,min(1,scene.m_104805_(1f)));
        return .3+.7*max(block,sky);
    }
    /**
     * Quads into a buffer: through {@code matrix}, or as they are (points already in the view's own space) when it is null; each corner
     * with a place on the white texture too when the type takes one ({@link Glow#mesh}). {@code sorted}: the moves' effects, drawn far to near among
     * every other power's.
     */
    private record Writer(VertexConsumer buffer,Matrix4f matrix,boolean textured,boolean sorted) implements FireMesh.Sink {
        @Override public void quad(double[] p,int[] c){
            if(sorted&&Glow.take(matrix,p,c))return; // kept for the one sorted effect pass
            for(int j=0;j<4;j++){
                int k=c[j];
                VertexConsumer v=matrix==null?buffer.m_5483_(p[j*3],p[j*3+1],p[j*3+2])
                    :buffer.m_252986_(matrix,(float)p[j*3],(float)p[j*3+1],(float)p[j*3+2]);
                if(textured)v=v.m_7421_(.5f,.5f);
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
    /** What a gesture's id tells the arm: for the fist off it, how long after it left it is home (long yet, while it is out). */
    private static int away(Fx f){
        if(f==null)return 0;
        return f.m.kind()==LAUNCH?f.home<0?100000:(int)(f.home-f.born)-FIST_AT:f.m.id();
    }
    private static double gestureTime(Fx f,int k,float partial){
        return f==null?clock%1024+partial:f.age(partial);
    }
    private static void draw(ScrapArt art,AbstractClientPlayer p,V feet,float partial){
        Fx f=gestures.get(p.m_19879_());
        int k=f==null?IDLE:f.m.kind();
        double broken=broken(p,partial);
        // the boots are built on the legs as they are held, whatever the arm is doing
        if(boots.containsKey(p.m_19879_()))art.boots(feet,facing(p,f,partial),clock%1024+partial,holdLegs(p));
        if(broken>=1)return;
        boolean slim="slim".equals(p.m_108564_());
        int id=away(f);
        double t=gestureTime(f,k,partial);
        Hold h=holds.get(p.m_19879_());
        if(h==null){
            // the body's pass was not read (a renderer without the layers): the arm on the body's yaw, the boots upright at the feet
            art.wearer(feet,facing(p,f,partial),slim,k,id,t,f==null?1:f.m.size(),false,broken);
            return;
        }
        double w=follow(f,k,partial);
        V[] fr=ScrapArt.frame(feet,facing(p,f,partial),k,id,t);
        V[] fore=h.fore()==null?null:new V[]{mix(fr[0],h.fore()[0],w),mix(fr[1],h.fore()[1],w),mix(fr[2],h.fore()[2],w),mix(fr[3],h.fore()[3],w)};
        art.lit(h.light()).worn(mix(fr[0],h.at(),w),mix(fr[1],h.right(),w),mix(fr[2],h.up(),w),mix(fr[3],h.ahead(),w),fore,1-(1-ScrapArt.HELD)*w,feet,slim,k,id,t,
            broken,h.legs());
        art.lit(1);
    }
    /**
     * How far the arm rides the body's own arm (1) rather than the frame a rigged gesture's clip moves it on (0): wholly but in a rigged
     * gesture, which it leaves over its first {@link #FOLLOW} ticks and comes back to over its last.
     */
    static double follow(Fx f,int k,float partial){
        if(f==null||!ScrapArt.rigged(k))return 1;
        double age=f.age(partial),left=f.m.ticks()-age;
        return 1-smooth(age/FOLLOW)*smooth(left/FOLLOW);
    }
    private static V mix(V a,V b,double w){return a.mul(1-w).add(b,w);}
    /** The legs as the body's pass last read them (each {sole, right, up, ahead}), or null. */
    private static V[][] holdLegs(AbstractClientPlayer p){
        Hold h=holds.get(p.m_19879_());
        return h==null?null:h.legs();
    }
    /**
     * Reads the right arm and the legs as the body is drawn, once the walk's swing, a swing of the hand, the playing clip and the body's lean
     * are all on them (the model's own frame: y down, the front at -z, 1/16 block to the pixel). The shoulder line is the rig's origin (the
     * middle of the body at the arm's pivot height, 5 pixels left of the right arm's pivot, half a pixel above it on the slim arm), carried
     * with the arm. In the world this only reads: the arm is drawn once every body is ({@link #stage}). A body drawn in a screen (the
     * inventory's figure), told by its place far from the player in the world, has its arm drawn on it here and now.
     */
    public static final class Grip extends RenderLayer<AbstractClientPlayer,EntityModel<AbstractClientPlayer>>{
        public Grip(RenderLayerParent<AbstractClientPlayer,EntityModel<AbstractClientPlayer>> parent){super(parent);}
        @Override public void m_6494_(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer p,float swing,float amount,
                                      float partial,float age,float yaw,float pitch){
            if(!(m_117386_() instanceof PlayerModel<?> model)||!eater(p)||Shaders.shadowPass())return;
            Vec3 feet=p.m_20318_(partial).m_82546_(FxDraw.camera().m_90583_());
            boolean screen=FxDraw.world(pose,0,0,0).m_82554_(feet)>=8;
            float x=5/16f,y=("slim".equals(p.m_108564_())?-.5f:0)/16f;
            pose.m_85836_();
            model.f_102811_.m_104299_(pose);
            V at=at(pose,x,y,0);
            V right=at(pose,x-1,y,0).add(at,-1),up=at(pose,x,y-1,0).add(at,-1),ahead=at(pose,x,y,-1).add(at,-1);
            // the forearm as the playing clip bends it at the elbow (bendy-lib's bend, which the game gives a held item too)
            float[] bend=SwordLayer.bend(p,"rightArm");
            V[] fore=null;
            if(Math.abs(bend[1])>1e-4F){
                SwordLayer.bendAbout(pose,.25F,bend[0],bend[1]);
                V o=at(pose,x,y,0);
                fore=new V[]{o,at(pose,x-1,y,0).add(o,-1),at(pose,x,y-1,0).add(o,-1),at(pose,x,y,-1).add(o,-1)};
            }
            pose.m_85849_();
            if(screen){
                double apart=broken(p,partial);
                RenderType type=Glow.mesh();
                if(apart<1)new ScrapArt(new Writer(buffers.m_6299_(type),null,Glow.textured(type),false),.8).lit(light(light))
                    .figure(at,right,up,ahead,fore,"slim".equals(p.m_108564_()),clock%1024+partial,apart);
                return;
            }
            ModelPart[] limbs={model.f_102814_,model.f_102813_};
            V[][] legs=new V[2][];
            for(int i=0;i<2;i++){
                pose.m_85836_();
                limbs[i].m_104299_(pose);
                V sole=at(pose,0,.75f,0);
                legs[i]=new V[]{sole,at(pose,-1,.75f,0).add(sole,-1),at(pose,0,-.25f,0).add(sole,-1),at(pose,0,.75f,-1).add(sole,-1)};
                pose.m_85849_();
            }
            holds.put(p.m_19879_(),new Hold(at,right,up,ahead,fore,legs,light(light)));
        }
        private static V at(PoseStack pose,float x,float y,float z){Vec3 w=FxDraw.world(pose,x,y,z);return new V(w.f_82479_,w.f_82480_,w.f_82481_);}
    }
    /** The reader on both player renderers (wide and slim arms) and any other player skin, as they are built. */
    @Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration{
        private Registration(){}
        @SubscribeEvent
        @SuppressWarnings({"rawtypes","unchecked"})
        public static void addGrip(EntityRenderersEvent.AddLayers event){
            for(String skin:event.getSkins()){
                LivingEntityRenderer renderer=event.getSkin(skin);
                if(renderer!=null)renderer.m_115326_(new Grip(renderer));
            }
        }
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
        RenderType type=Glow.mesh();
        ScrapArt art=new ScrapArt(new Writer(buffers.m_6299_(type),null,Glow.textured(type),false),.8).lit(light(e.getPackedLight()));
        double t=gestureTime(f,k,partial),scale=ScrapArt.handScale(k,t,HAND,CANNON);
        art.hand(at,right,up,ahead,slim,k,away(f),t,f==null?1:f.m.size(),scale,broken);
        if(k==FIRE&&p==Minecraft.m_91087_().f_91074_){
            // where the own beam leaves: the mouth as it shows on the screen, so the world's beam meets the barrel at any field of view
            V mouth=art.handMouth(at,right,up,ahead,slim,k,t,scale)[0];
            Vector3f n=RenderSystem.getProjectionMatrix().transformProject(new Vector3f((float)mouth.x(),(float)mouth.y(),(float)mouth.z()));
            SIGHT[0]=n.x;SIGHT[1]=n.y;SIGHT[2]=sqrt(mouth.dot(mouth));sightAt=System.nanoTime();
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
            var hit=Hulls.clip(scene, from, to, who);
            return hit.m_6662_()==HitResult.Type.BLOCK?hit.m_82450_().m_82554_(from):RANGE;
        }catch(RuntimeException failure){return RANGE;}
    }
    @SubscribeEvent public static void stage(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);
        if(scene!=null&&!FlungBlocks.empty()){
            // the thrown blocks first: solid, the world's own models, under the blast's own see-through fire
            var blocks=mc.m_91269_().m_110104_();
            try{FlungBlocks.draw(e.getPoseStack(),blocks,mc.m_91289_(),e.getCamera().m_90583_(),clock,e.getPartialTick());}
            catch(RuntimeException failure){
                com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: Damned Punk's thrown blocks could not be drawn",failure);
                FlungBlocks.clear();
            }
            blocks.m_109911_();
        }
        if(scene==null||effects.isEmpty()&&visible.isEmpty()&&saws.isEmpty()&&dynamos.isEmpty()&&fists.isEmpty()){holds.clear();return;}
        var buffers=mc.m_91269_().m_110104_();RenderType type=Glow.mesh();
        FireMesh.quality=max(.35,com.hexhaki.piece.client.fx.PieceFx.density());
        try{
            Vec3 cam=e.getCamera().m_90583_();float dt=e.getPartialTick();
            Matrix4f view=e.getPoseStack().m_85850_().m_252922_();
            ScrapArt worn=new ScrapArt(new Writer(buffers.m_6299_(type),view,Glow.textured(type),false),1);
            for(var p:visible){
                if(!eater(p)||p==mc.f_91074_&&mc.f_91066_.m_92176_()==CameraType.FIRST_PERSON)continue;
                draw(worn,p,v(p.m_20318_(dt).m_82546_(cam)),dt);
            }
            moves(new ScrapArt(new Writer(buffers.m_6299_(type),view,Glow.textured(type),true),1),mc,e.getPoseStack(),cam,dt);
        }catch(RuntimeException failure){
            com.hexhaki.piece.Guard.failed(failure,"JikiFx.stage");
            effects.clear();saws.clear();dynamos.clear();fists.clear();
        }finally{visible.clear();holds.clear();buffers.m_109912_(type);}
    }
    /** How far off something is still drawn (blocks). */
    private static final double FAR=144;
    private static V near(double[] was,double[] at,Vec3 cam,float dt){
        return new V(was[0]+(at[0]-was[0])*dt-cam.f_82479_,was[1]+(at[1]-was[1])*dt-cam.f_82480_,was[2]+(at[2]-was[2])*dt-cam.f_82481_);
    }
    private static boolean far(V at){return at.dot(at)>FAR*FAR;}
    /** The moves' effects: what flies, the dynamos, then what has just happened. */
    private static void moves(ScrapArt art,Minecraft mc,PoseStack pose,Vec3 cam,float dt){
        FireMesh.Sink sink=art.sink();double time=clock%4096+dt;
        for(var w:saws.entrySet()){
            Saw saw=w.getValue();V at=near(saw.was,saw.at,cam,dt);
            if(far(at))continue;
            V way=new V(saw.way[0],saw.way[1],saw.way[2]);double age=clock-saw.since-1+dt;
            Magnet.saw(art,at,way,saw.what==STOPPED?.3:saw.what==HOME?SAW_HOME:SAW_SPEED,(saw.index-1)*.42,time,saw.what==STOPPED?.6:max(0,age),1,w.getKey());
            if(saw.what==STOPPED)Magnet.bite(art,at.add(way,.3),way.mul(-1),time,w.getKey());
        }
        for(var d:dynamos.entrySet()){
            Dynamo field=d.getValue();V foot=v(field.foot.m_82546_(cam));
            if(far(foot))continue;
            double age=max(0,clock-field.born-1+dt),drawn=field.drawn<0?0:clamp((clock-field.drawn-1+dt)/CRUSH);
            Magnet.dynamo(art,foot,FIELD,age,1,drawn,field.floors,d.getKey());
        }
        for(var f:fists.entrySet()){
            Fist fist=f.getValue();V at=near(fist.was,fist.at,cam,dt);
            if(far(at)||!(scene.m_6815_(f.getKey()) instanceof AbstractClientPlayer p))continue;
            double[] to=palm(p,dt);V hand=new V(to[0]-cam.f_82479_,to[1]-cam.f_82480_,to[2]-cam.f_82481_);
            V way=new V(fist.way[0],fist.way[1],fist.way[2]);
            if(fist.what!=OUT){V back=at.add(hand,-1);if(back.dot(back)>.04)way=back.unit();} // (drawn home by the wrist, its knuckles still away)
            Magnet.fist(art,at,way,hand,fist.what!=OUT,fist.what==STOPPED,time,max(0,clock-fist.born-1+dt),fist.seed);
        }
        for(Fx f:effects){
            var m=f.m;V at=new V(m.x()-cam.f_82479_,m.y()-cam.f_82480_,m.z()-cam.f_82481_);
            if(far(at)&&m.kind()!=FLASH)continue;
            V way=axis(m);double age=f.age(dt);int seed=m.id()+(int)f.born;
            switch(m.kind()){
                case FLASH->beam(art,mc,pose,f,cam,dt);
                case SAW->{
                    if((int)m.bx()==GONE)Magnet.join(sink,at,way.unit(),.5,age,seed);
                    else Magnet.launch(sink,at,way.unit(),.42,age,seed);
                }
                case ORB->{
                    double q=clamp(age/LOB),was=clamp((age-1)/LOB);
                    V now=at.add(way,q).add(new V(0,arc(q),0)),before=at.add(way,was).add(new V(0,arc(was),0));
                    V step=now.add(before,-1);
                    Magnet.ball(art,now,step.dot(step)<1e-6?way.mul(1./LOB):step,time,age,seed);
                }
                case ROCKET->{
                    if((int)m.bx()==GONE)Magnet.join(sink,at,way.unit(),1,age,seed);
                    else Magnet.launch(sink,at,way.unit(),1,age,seed);
                }
                case PIT->Magnet.blast(art,at,m.size(),age,Magnet.CRUSH_LIFE,seed);
                case BURST->{
                    Magnet.blast(art,at,m.size(),age,Magnet.BLAST_LIFE,seed);
                    if(!Double.isNaN(f.floor)&&age>1.5)QuakeArt.dust(sink,at.x(),f.floor-cam.f_82480_,at.z(),m.size()*2.1,m.size()*.34,.8,age-1.5,Magnet.BLAST_LIFE-4,seed);
                }
                case BOOTS->{
                    if(!Double.isNaN(f.floor)&&abs(f.floor-m.y())<2.5)QuakeArt.dust(sink,at.x(),f.floor-cam.f_82480_,at.z(),2.6,.5,.7,age,Magnet.LAUNCH_LIFE,seed);
                }
                case CUT->{
                    if((int)m.bx()==STOPPED){V to=at.add(way);Magnet.zap(sink,at,to,age,m.ticks(),seed);}
                    else Magnet.cut(sink,at,way.unit(),age,seed);
                }
                case SHIELD->Magnet.turned(sink,at,way.unit(),age,seed);
                case IRON->Magnet.slam(sink,at,way.unit(),m.size(),age,seed);
                default->{}
            }
        }
    }
    /**
     * Damned Punk's beam: out of the barrel's own mouth, along the beam's own aim, wherever the body is now; with no cannon firing it (its shooter
     * gone from sight) there is no beam.
     */
    private static void beam(ScrapArt art,Minecraft mc,PoseStack pose,Fx f,Vec3 cam,float dt){
        var m=f.m;Fx g=gestures.get(m.user());
        if(g==null||g.m.kind()!=FIRE||!(scene.m_6815_(m.user()) instanceof AbstractClientPlayer p))return;
        V way=aim(p,g,dt);double age=f.age(dt);
        V from=p==mc.f_91074_&&mc.f_91066_.m_92176_()==CameraType.FIRST_PERSON&&System.nanoTime()-sightAt<250_000_000L
            ?sight(pose):ScrapArt.muzzle(v(p.m_20318_(dt).m_82546_(cam)),way,"slim".equals(p.m_108564_()),FIRE,g.age(dt));
        if(far(from))return;
        double reach=reach(p,cam.m_82520_(from.x(),from.y(),from.z()),way),head=com.hexhaki.piece.jiki.ForgeClock.beam(age);
        Magnet.beam(art,from,way,min(head,reach),width(m.size()),reach<RANGE-.01&&head>=reach,age,clamp((m.ticks()-age)/3),m.user());
    }
}
