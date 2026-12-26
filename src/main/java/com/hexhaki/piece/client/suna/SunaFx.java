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
package com.hexhaki.piece.client.suna;

import com.hexhaki.fruit.*;
import com.hexhaki.fruit.client.*;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SunaKit;
import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.suna.DuneArt;
import com.hexhaki.piece.suna.SandFloor;
import com.hexhaki.piece.suna.SunaSounds;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import static java.lang.Math.*;
import static com.hexhaki.piece.suna.Suna.*;

/**
 * The Suna Suna no Mi on the client: its kit's move list, its moves in sand (suna/DuneArt) drawn in the world for every effect the server
 * sends (S2CUoFx 860 to 878, routed by client/dragon/UoFx), the Photon bursts layered over them when Photon is installed
 * (client/suna/SandPhoton), the body sunk in the pit, dusty while dehydrated and gone to sand while it flies or scatters.
 * <p>
 * The ground moves lie on the floor (suna/SandFloor): the cut and the vortex ride it, the cracks, the wave and the pit follow every step,
 * slope and stretch of water under them; a cut cast in the air flies along the look. The sand on the arm follows the clip's pose
 * (client/FirstPersonLight.arm). In first person the caster's arm sand is drawn on the game's own hand (client/HandPass) as it moves
 * (style/HandMoves), and what the caster throws clears near the camera: they see through it while everyone else sees all of it.
 */
@Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT)
public final class SunaFx implements ClientKit {
    @Override public Fruit fruit(){return Fruit.SUNA;}
    @Override public List<FruitMove> moves(){return SunaKit.MOVES;}
    private static final class Fx {
        final S2CUoFx m;final long born;final int winding;
        /** The tick it is gone by: the end of its life, sooner once the server ends it. */
        long ends;
        SandFloor.Path path;
        Fx(S2CUoFx m,long born,int winding){this.m=m;this.born=born;this.winding=winding;ends=born+m.ticks();}
    }
    private static final List<Fx> active=new ArrayList<>();
    private static ClientLevel scene;
    private static boolean registered;
    private static long clock;
    private static int budget;
    /** How near the camera (blocks) the caster's own sand starts to clear, and the Photon bursts they do not see. */
    static final double CLEAR=5.5, UNSEEN=14;
    /** How long a vortex or a pit takes to fall apart once the server ends it. */
    static final int SETTLE=8;
    private static void world(ClientLevel l){
        if(l!=scene){scene=l;active.clear();streaming.clear();clock=0;hidden.clear();tinted.clear();offset.clear();cells++;}
    }
    public static void accept(S2CUoFx m){
        world(Minecraft.m_91087_().f_91073_);if(scene==null)return;
        int k=m.kind();
        if(k==CANCEL||k==STOP){
            if(k==STOP)for(Fx f:active)if(f.m.user()==m.user()&&f.m.id()==m.id()&&settles(f.m.kind()))f.ends=min(f.ends,clock+SETTLE);
            active.removeIf(e->e.m.user()==m.user()&&(k==CANCEL?(e.m.kind()==WIND||e.m.kind()==PALM):
                e.m.id()==m.id()&&e.m.kind()!=DRY&&e.m.kind()!=SINK&&e.m.kind()!=STREAM&&!settles(e.m.kind())));
            return;
        }
        // Releasing Z changes the pose track. Keep the existing sand at full width and in phase.
        int winding=0;
        if(k==WIND&&m.id()!=0){
            winding=5;
            for(Fx f:active)if(f.m.user()==m.user()&&f.m.kind()==WIND&&f.m.id()==0){
                winding=max(3,(int)(clock-f.born));
                break;
            }
        }
        if(k==DRY||k==STREAM||k==SINK||k==PALM||k==WIND||k==WRAP||k==SCATTER)
            active.removeIf(e->e.m.user()==m.user()&&e.m.kind()==k);
        if(m.ticks()<=0)return;
        if(active.size()>=144)active.remove(0);
        Fx fx=new Fx(m,clock,winding);active.add(fx);
        switch(k){
            case STORM->SandSound.play(SunaSounds.STORM,()->center(fx,clock-fx.born,1).m_82520_(0,2,0),1,()->lasts(fx));
            case PIT->SandSound.play(SunaSounds.PIT,()->center(fx,0,1),1,()->lasts(fx));
            case STREAM->{if(!streaming.contains(m.user())){
                int user=m.user();streaming.add(user);
                SandSound.play(SunaSounds.STREAM,()->{Entity e=scene==null?null:scene.m_6815_(user);return e==null?null:e.m_20182_();},1,()->{
                    for(Fx f:active)if(f.m.kind()==STREAM&&f.m.user()==user)return true;
                    streaming.remove(user);return false;
                });
            }}
            default->{}
        }
    }
    /** Who is heard flying on sand: one loop each, however often the server tells of it. */
    private static final Set<Integer> streaming=new HashSet<>();
    private static boolean lasts(Fx f){return active.contains(f)&&clock<f.ends-SETTLE;}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!registered){ClientKits.KITS.put(Fruit.SUNA,new SunaFx());registered=true;}
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);if(scene==null||mc.m_91104_())return;
        budget=16;if(clock%4==0)cells++; // the floor is read afresh five times a second (what stands on it changes under the moves)
        active.removeIf(f->clock>=f.ends);
        for(Fx f:active)emit(f,(int)(clock-f.born));
        clock++;
    }

    // ------------------------------------------------------------------------------------------------------ the floor

    private static final int CELLS=1<<14;
    private static final long[] cellKey=new long[CELLS];
    private static final double[] cellTop=new double[CELLS];
    private static final int[] cellAge=new int[CELLS];
    private static int cells=1;
    /** The floor under a world point near height y (suna/SandFloor.at), remembered per block cell for the tick; NaN when none. */
    static double floor(double x,double y,double z){
        if(scene==null)return Double.NaN;
        int bx=(int)Math.floor(x),by=(int)Math.floor(y),bz=(int)Math.floor(z);
        long key=((long)bx&0x3FFFFFFL)<<38|((long)by&0xFFFL)<<26|((long)bz&0x3FFFFFFL);
        int h=(int)(key^key>>>17^key>>>37)&(CELLS-1);
        for(int probe=0;probe<8;probe++){
            int i=(h+probe)&(CELLS-1);
            if(cellAge[i]!=cells){cellAge[i]=cells;cellKey[i]=key;return cellTop[i]=SandFloor.at(scene,bx+.5,by+.5,bz+.5,12,16);}
            if(cellKey[i]==key)return cellTop[i];
        }
        return SandFloor.at(scene,x,y,z,12,16);
    }
    /** A move's line along the floor: the cut's and the vortex's, as the server follows it (SunaMoves.path). */
    private static SandFloor.Path path(Fx f){
        if(f.path==null){
            S2CUoFx m=f.m;
            f.path=new SandFloor.Path(SandFloor.cells(scene),m.x(),m.y(),m.z(),m.ax(),m.az(),3,12);
        }
        return f.path;
    }
    /** The point {@code (x, z)} off {@code at} laid on the floor there, {@code h} over it. */
    static Vec3 laid(Vec3 at,double x,double h,double z){
        double y=floor(at.f_82479_+x,at.f_82480_+.25,at.f_82481_+z);
        return new Vec3(at.f_82479_+x,(Double.isNaN(y)?at.f_82480_:y)+h,at.f_82481_+z);
    }
    /** Whether the cut {@code m} flies through the air instead of running along the floor (SunaMoves.spada). */
    static boolean flying(S2CUoFx m){return m.bx()>.5f;}
    /** How far a cut goes: to where its floor cannot be followed, or to the wall it flies into. */
    private static double reach(Fx f){return flying(f.m)?f.m.size():min(RANGE,path(f).end(RANGE));}
    /** What comes apart over {@link #SETTLE} ticks once the server ends it. */
    static boolean settles(int kind){return kind==STORM||kind==PIT;}

    // ------------------------------------------------------------------------------------------------------ the arm

    /** A place on {@code user}'s right arm, {@code along} from the shoulder (0) to the fist (1), as its clip poses it. */
    static Vec3 arm(Entity user,double along,float partial){
        Vec3 at=user instanceof Player p?FirstPersonLight.arm(p,StyleRig.RIGHT_ARM,along,"suna_",partial):null;
        if(at!=null)return at;
        Vec3 look=user.m_20252_(partial),right=look.m_82537_(new Vec3(0,1,0));
        right=right.m_82556_()<1e-6?new Vec3(1,0,0):right.m_82541_();
        return user.m_20318_(partial).m_82520_(0,1.38,0).m_82549_(right.m_82490_(.36)).m_82549_(look.m_82490_(.7*along));
    }
    private static boolean hand(int kind){return kind==WIND||kind==WRAP||kind==PALM;}
    /** Whether {@code id} is the local player seen from their own eyes: their arm sand is drawn on the game's hand, not the body's. */
    static boolean firstPerson(int id){
        Minecraft mc=Minecraft.m_91087_();
        return mc.f_91074_!=null&&mc.f_91074_.m_19879_()==id&&mc.f_91066_.m_92176_()==CameraType.FIRST_PERSON;
    }
    static boolean own(int id){
        var self=Minecraft.m_91087_().f_91074_;
        return self!=null&&self.m_19879_()==id;
    }
    private static Vec3 center(Fx f,double t,float partial){
        S2CUoFx m=f.m;
        int kind=m.kind();Vec3 o=new Vec3(m.x(),m.y(),m.z()),a=new Vec3(m.ax(),m.ay(),m.az());
        if(kind==CUT||kind==FAN){
            double r=min(blade(t),reach(f));Vec3 c=o.m_82549_(a.m_82490_(r));
            return flying(m)?c:new Vec3(c.f_82479_,path(f).height(r),c.f_82481_);
        }
        if(kind==STORM){
            Vec3 c=o.m_82549_(a.m_82490_(t));
            return new Vec3(c.f_82479_,path(f).height(t*hypot(m.ax(),m.az())),c.f_82481_);
        }
        if(kind==ORB)return o.m_82549_(a.m_82490_(t));
        if(kind==STREAM||kind==SCATTER||kind==PALM||kind==WIND||kind==WRAP||kind==DRY){
            Entity user=scene.m_6815_(m.user());
            if(user!=null){
                o=user.m_20318_(partial);
                if(hand(kind))o=arm(user,1,partial);
            }
        }
        return o;
    }
    static void puff(String name,Vec3 p,double x,double y,double z,boolean own){
        if(budget<=0)return;
        var player=Minecraft.m_91087_().f_91074_;
        if(player==null)return;
        double d=player.m_20182_().m_82557_(new Vec3(p.f_82479_+x,p.f_82480_+y-1.4,p.f_82481_+z));
        if(d>112*112||own&&d<UNSEEN*UNSEEN)return; // the caster sees through their own sand
        budget--;SandPhoton.puff(scene,name,p.f_82479_+x,p.f_82480_+y,p.f_82481_+z);
    }
    static void emit(Fx f,int t){
        S2CUoFx m=f.m;int kind=m.kind();boolean own=own(m.user());
        if(own&&hand(kind)&&firstPerson(m.user()))return; // on the game's own hand: no burst left where the body's hand would be
        if((kind==CUT||kind==FAN)&&blade(t)>reach(f)+.5)return;
        Vec3 p=center(f,t,1);double a=t*2.39996+m.id()*.91;
        switch(kind){
            case CUT,FAN->{if(t<21&&t%2==0)puff("edge",p,-m.ax()*1.6,flying(m)?0:2.4,-m.az()*1.6,own);}
            case ARC->{if(t<7)for(int j=0;j<2;j++){
                double r=PI*(t+j*.5)/7,x=cos(r)*6,z=sin(r)*6;
                puff("barjan",p,-m.az()*x+m.ax()*z,1.15,m.ax()*x+m.az()*z,own); // Barjan's crescent cuts level from where it is thrown
            }}
            case PALM,WIND,WRAP->{if(t%3==0)puff("palm",p,0,.15,0,false);}
            case STORM->{if(t%2==0){
                double r=stormRadius(t);puff("sables",p,r*.32*cos(a),.25,r*.32*sin(a),own);
                puff("crown",p,r*.88*cos(a),r*2.2,r*.88*sin(a),own);
            }}
            case ORB->{if(t%2==0)puff("pesado",p,cos(a),sin(a),0,own);}
            case BURST->{if(t<=12)for(int j=0;j<4;j++){double q=a+j*PI/2,r=m.size()*(1-pow(1-t/14.,2));puff("shock",p,r*cos(q),.42,r*sin(q),own);}}
            case PIT->{if(t%2==0)for(int j=0;j<2;j++){
                double q=t*.133+j*PI,r=11*ease((t+1)/11.);
                puff("girasole",laid(p,r*cos(q),.52,r*sin(q)),0,0,0,own);
                if(t%6==0)puff("undertow",laid(p,cos(q),.5,sin(q)),0,0,0,own);
            }}
            case DEATH->{
                if(t>=13&&t<52)for(int j=0;j<3;j++){double q=a+j*2.094;puff("secco",laid(p,secco(t)*cos(q),.2,secco(t)*sin(q)),0,0,0,own);}
                if(t>=20&&t<75)for(int j=0;j<5;j++){double q=a+j*1.257;puff("wave",laid(p,front(t)*cos(q),.5,front(t)*sin(q)),0,0,0,own);}
                if(t>=76&&t<94)for(int j=0;j<7;j++){double q=a+j*.898,r=35*sat((t-75)/18.);puff("collapse",laid(p,r*cos(q),1,r*sin(q)),0,0,0,own);}
            }
            case DRY->{if(t%9==0)puff("wither",p,.3*cos(a),1,.3*sin(a),false);}
            case STREAM->{if(t%2==0)puff("flight",p,0,.33,0,false);}
            case SCATTER->{if(t==0||t==7)puff(t==0?"pass":"return",p,0,1.12,0,false);}
        }
    }

    // ------------------------------------------------------------------------------------------------------ drawing

    /** The caster's own sand that clears near their camera: every cloud and form that can stand round them, not the arm, the body or the pit. */
    static boolean clears(int kind){
        return kind==CUT||kind==FAN||kind==ARC||kind==STORM||kind==ORB||kind==BURST||kind==DEATH;
    }
    /** Writes the sand into the frame: what the caster threw thins out near their own camera ({@link #clear}). */
    private static final class Writer implements FireMesh.Sink{
        VertexConsumer buf;Matrix4f matrix;boolean clear;
        @Override public void quad(double[] xyz,int[] argb){
            if(clear){
                int left=0;
                for(int k=0;k<4;k++){
                    double x=xyz[k*3],y=xyz[k*3+1],z=xyz[k*3+2];
                    double q=ease((sqrt(x*x+y*y+z*z)-CLEAR/3)/(CLEAR*2/3));
                    int a=(int)((argb[k]>>>24)*q);
                    argb[k]=a<<24|argb[k]&0xFFFFFF;left|=a;
                }
                if(left==0)return;
            }
            if(com.hexhaki.piece.client.fx.Glow.take(matrix,xyz,argb))return; // kept for the one sorted effect pass
            for(int k=0;k<4;k++){
                int c=argb[k];
                buf.m_252986_(matrix,(float)xyz[k*3],(float)xyz[k*3+1],(float)xyz[k*3+2])
                    .m_85950_((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,(c>>>24)/255f).m_5752_();
            }
        }
    }
    private static final Writer OUT=new Writer();
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||active.isEmpty()||scene==null)return;
        Minecraft mc=Minecraft.m_91087_();if(scene!=mc.f_91073_)return;
        var buffers=mc.m_91269_().m_110104_();RenderType type=RenderType.m_269166_();
        Vec3 cam=e.getCamera().m_90583_();float dt=e.getPartialTick();
        OUT.matrix=e.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality=max(.35,com.hexhaki.piece.client.fx.PieceFx.density()/max(1.,active.size()/14.));
        try{
            OUT.buf=buffers.m_6299_(type);
            for(Fx f:active)draw(f,cam,dt);
        }catch(RuntimeException failure){
            com.hexhaki.piece.Guard.failed(failure,"SunaFx.render");active.clear();
        }finally{OUT.clear=false;OUT.buf=null;buffers.m_109912_(type);}
    }
    /** One effect this frame, everything relative to the camera. */
    private static void draw(Fx f,Vec3 cam,float dt){
        S2CUoFx m=f.m;int kind=m.kind(),seed=m.id();
        double t=max(0,clock-f.born-1+dt),time=clock%24000+dt;
        if(kind==SINK||hand(kind)&&firstPerson(m.user()))return; // (the arm's sand is on the game's own hand: handPass)
        Vec3 o=center(f,t,dt).m_82546_(cam);
        double x=o.f_82479_,y=o.f_82480_,z=o.f_82481_;
        if(x*x+y*y+z*z>160*160)return;
        OUT.clear=clears(kind)&&own(m.user());
        double torn=settles(kind)?sat(1-(f.ends-clock+1-dt)/SETTLE):0;
        DuneArt.Ground ground=(px,pz)->floor(px+cam.f_82479_,m.y()+.25,pz+cam.f_82481_)-cam.f_82480_;
        switch(kind){
            case CUT,FAN->{
                double to=reach(f),stops=to/1.5;
                double lead=DuneArt.lead(t);
                if(blade(t)<to+.5||to>=RANGE)
                    DuneArt.blade(OUT,x+m.ax()*lead,y+m.ay()*lead,z+m.az()*lead,m.ax(),m.ay(),m.az(),1,flying(m),t,CUT_LIFE,time,seed);
                if(t>=stops)DuneArt.burst(OUT,x,y+.3,z,3.4,flying(m)?0:.45,.4,0,t-stops,seed+3);
            }
            case ARC->DuneArt.sweep(OUT,x,y+1.1,z,m.ax(),m.az(),m.size(),t,m.ticks(),time,seed);
            case STORM->{double r=stormRadius(t);DuneArt.vortex(OUT,x,y,z,r,r*2.46,torn,time,seed);}
            case ORB->{
                double v=max(1e-6,sqrt(m.ax()*m.ax()+m.ay()*m.ay()+m.az()*m.az()));
                DuneArt.orb(OUT,x,y,z,m.size(),m.ax()/v,m.ay()/v,m.az()/v,v*t,time,seed);
            }
            case BURST->DuneArt.burst(OUT,x,y,z,m.size(),m.ay(),m.ay()>.9?.8:1,seed,t,(int)(m.x()*31+m.z()*17));
            case PIT->DuneArt.pit(OUT,ground,x,z,m.size(),t,f.ends-f.born,time,seed);
            case DEATH->{
                double front=front(t);
                Entity user=scene.m_6815_(m.user());
                if(user!=null&&t>=4&&t<DEATH_CAST&&!firstPerson(m.user())){
                    Vec3 hand=arm(user,1,dt).m_82546_(cam);
                    DuneArt.pour(OUT,hand.f_82479_,hand.f_82480_,hand.f_82481_,y,sat((t-4)/6)*sat((DEATH_CAST-t)/6),time,seed);
                }
                if(t>=13&&t<DEATH_CAST+4)DuneArt.cracks(OUT,ground,x,z,secco(t),front,1,seed);
                if(t>=20&&t<DEATH_CAST+4)DuneArt.wave(OUT,ground,x,z,front,2.5,sat((t-72)/12),time,seed);
                if(t>=DEATH_CAST-3)DuneArt.collapse(OUT,ground,x,z,35,t-(DEATH_CAST-3),seed);
            }
            case WIND,WRAP->{
                Entity user=scene.m_6815_(m.user());
                if(user==null)return;
                Vec3 s=arm(user,.08,dt).m_82546_(cam);
                DuneArt.arm(OUT,s.f_82479_,s.f_82480_,s.f_82481_,x,y,z,power(f,t),ready(f,t),1,time,m.user());
            }
            case PALM->DuneArt.palm(OUT,x,y+.05,z,held(m,t),1,time,m.user());
            case STREAM->{
                Entity user=scene.m_6815_(m.user());
                Vec3 v=user==null?Vec3.f_82478_:user.m_20184_();
                DuneArt.tail(OUT,x,y+.75,z,v.f_82479_,v.f_82480_,v.f_82481_,time,m.user());
            }
            case SCATTER->{if(!firstPerson(m.user()))DuneArt.scatter(OUT,x,y+1.12,z,-m.ax(),-m.az(),t,time,seed);}
            case DRY->{if(!firstPerson(m.user()))DuneArt.wither(OUT,x,y,z,seed,sat((m.ticks()-t)/15),time,m.user());}
            default->{}
        }
    }
    /** How much sand has gathered on the arm {@code t} ticks into it. */
    private static double power(Fx f,double t){
        return f.m.kind()==WRAP?sat(.35+t/5)*sat((f.m.ticks()-t)/6):sat(.25+(t+f.winding)/8);
    }
    /** How far the sand on the forearm has honed itself into a blade: whole when a held Desert Spada is Desert La Spada. */
    private static double ready(Fx f,double t){
        return f.m.kind()!=WIND||f.m.id()==1?0:f.m.id()==2?1:sat((t-HOLD*.4)/(HOLD*.6));
    }
    /** How long Sables has gathered on the palm: as long as it is held, what was reached once thrown. */
    private static double held(S2CUoFx m,double t){return m.id()==0?t:m.id()==1?9:CHARGE;}

    // ------------------------------------------------------------------------------------------------------ first person

    /** client/HandPass: whether the local player ({@code id}) has sand on their first-person hand to draw. */
    public static boolean handWanted(int id){
        if(!firstPerson(id))return false;
        for(Fx f:active)if(f.m.user()==id&&hand(f.m.kind()))return true;
        return false;
    }
    /** How big the sand on one's own arm is in the first person, right before the eye. */
    static final double OWN_SLIM=.45;
    /**
     * client/HandPass: the caster's arm sand on the game's own first-person hand, in the hand's pass (its pose, with the move style/
     * HandMoves gives it): the sand running down the forearm and off the fist (Desert Spada and Barjan), the little vortex and the ball
     * over the palm (Sables).
     */
    public static void handPass(FireMesh.Sink sink,int id,float partial){
        double[] back=com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-.95);
        double[] fist=com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-.05);
        for(Fx f:active){
            S2CUoFx m=f.m;int kind=m.kind();
            if(m.user()!=id||!hand(kind))continue;
            double t=max(0,clock-f.born-1+partial),time=clock%24000+partial;
            if(kind==PALM)DuneArt.palm(sink,fist[0],fist[1]+.05,fist[2],held(m,t),OWN_SLIM,time,id);
            else DuneArt.arm(sink,back[0],back[1],back[2],fist[0],fist[1],fist[2],power(f,t),ready(f,t),OWN_SLIM,time,id);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the body

    private static final Map<Integer,Map<ModelPart,Boolean>> hidden=new HashMap<>();
    private static final Set<Integer> tinted=new HashSet<>();
    private static final Set<Integer> offset=new HashSet<>();
    static void hide(int id,ModelPart... parts){
        var old=hidden.computeIfAbsent(id,k->new HashMap<>());
        for(ModelPart p:parts){old.putIfAbsent(p,p.f_104207_);p.f_104207_=false;}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void before(RenderLivingEvent.Pre<?,?> event){
        if(active.isEmpty())return;
        int id=event.getEntity().m_19879_();
        for(Fx f:active)if(f.m.user()==id){
            int k=f.m.kind();
            if(k==SINK&&offset.add(id))event.getPoseStack().m_85837_(0,-.96*f.m.size(),0);
            if(k==DRY&&event.getMultiBufferSource() instanceof MultiBufferSource.BufferSource b&&tinted.add(id)){
                b.m_109911_();RenderSystem.setShaderColor(.9f,.79f,.63f,1);
            }
            if(event.getRenderer().m_7200_() instanceof PlayerModel<?> model){
                if(k==STREAM)hide(id,model.f_102813_,model.f_102814_,model.f_103376_,model.f_103377_);
                if(k==SCATTER&&clock-f.born>=2&&clock-f.born<=8)hide(id,model.f_102810_,model.f_103378_);
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void after(RenderLivingEvent.Post<?,?> event){
        int id=event.getEntity().m_19879_();
        var values=hidden.remove(id);if(values!=null)values.forEach((p,v)->p.f_104207_=v);
        if(offset.remove(id))for(Fx f:active)if(f.m.user()==id&&f.m.kind()==SINK){event.getPoseStack().m_85837_(0,.96*f.m.size(),0);break;}
        if(tinted.remove(id)){
            try{if(event.getMultiBufferSource() instanceof MultiBufferSource.BufferSource b)b.m_109911_();}
            finally{RenderSystem.setShaderColor(1,1,1,1);}
        }
    }
}
