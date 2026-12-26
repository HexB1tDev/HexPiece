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
import com.hexhaki.piece.suna.SandArt;
import com.hexhaki.piece.suna.SandFloor;
import com.hexhaki.piece.suna.SandFrame;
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
import net.minecraft.world.entity.LivingEntity;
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
 * The Suna Suna no Mi on the client: its kit's move list, the sand meshes (suna/SandArt) drawn in the world for every effect the server
 * sends (S2CUoFx 860 to 878, routed by client/dragon/UoFx), the Photon bursts layered over them when Photon is installed
 * (client/suna/SandPhoton), the sand following the right forearm (client/suna/SandHand), the body sunk in the pit, dusty while dehydrated
 * and hidden while it flies or scatters.
 * <p>
 * The ground moves lie on the floor (suna/SandFloor, suna/SandFrame): the cut and the vortex ride it, the fissure, the cracks, the
 * sweep and the pit follow every step, slope and stretch of water under them. The sand on the arm follows the body's turn, never the
 * head's, so it stays on the forearm whichever way the player looks. In first person the caster's arm sand is drawn on the game's own
 * hand (client/HandPass) as it moves (style/HandMoves), and the caster's own sand clears near the camera: they see through it while
 * everyone else sees all of it.
 */
@Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT)
public final class SunaFx implements ClientKit {
    @Override public Fruit fruit(){return Fruit.SUNA;}
    @Override public List<FruitMove> moves(){return SunaKit.MOVES;}
    private static final class Fx {
        final S2CUoFx m;final long born;final int winding;
        SandFloor.Path path;
        Fx(S2CUoFx m,long born,int winding){this.m=m;this.born=born;this.winding=winding;}
    }
    private static final List<Fx> active=new ArrayList<>();
    private static ClientLevel scene;
    private static boolean registered;
    private static long clock;
    private static int budget;
    /** How near the camera (blocks) the caster's own sand starts to clear, and the Photon bursts they do not see. */
    static final double CLEAR=8, UNSEEN=14;
    private static void world(ClientLevel l){
        if(l!=scene){scene=l;active.clear();clock=0;hidden.clear();tinted.clear();offset.clear();cells++;}
    }
    public static void accept(S2CUoFx m){
        world(Minecraft.m_91087_().f_91073_);if(scene==null)return;
        int k=m.kind();
        if(k==CANCEL||k==STOP){
            active.removeIf(e->e.m.user()==m.user()&&(k==CANCEL?(e.m.kind()==WIND||e.m.kind()==PALM):
                e.m.id()==m.id()&&e.m.kind()!=DRY&&e.m.kind()!=SINK&&e.m.kind()!=STREAM));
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
        active.add(new Fx(m,clock,winding));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!registered){ClientKits.KITS.put(Fruit.SUNA,new SunaFx());registered=true;}
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);if(scene==null||mc.m_91104_())return;
        budget=16;cells++; // the floor is read afresh each tick (the ground the moves dry out changes under them)
        active.removeIf(f->clock-f.born>=f.m.ticks());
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
    /** A move's line along the floor: the cut, the fissure, the vortex and the crack, as the server follows it (SunaMoves.path). */
    private static SandFloor.Path path(Fx f){
        if(f.path==null){
            S2CUoFx m=f.m;boolean crack=m.kind()==CRACK;
            f.path=new SandFloor.Path(SandFloor.cells(scene),m.x(),m.y(),m.z(),m.ax(),m.az(),crack?6:3,crack?16:12);
        }
        return f.path;
    }
    /** The point {@code (x, z)} off {@code at} laid on the floor there, {@code h} over it. */
    static Vec3 laid(Vec3 at,double x,double h,double z){
        double y=floor(at.f_82479_+x,at.f_82480_+.25,at.f_82481_+z);
        return new Vec3(at.f_82479_+x,(Double.isNaN(y)?at.f_82480_:y)+h,at.f_82481_+z);
    }
    /** Whether a cut has run off the floor it follows (a wall too high, a drop too deep): it is gone past that point. */
    private static boolean spent(Fx f,double t){
        return blade(t)>path(f).end(blade(t))+.5;
    }

    // ------------------------------------------------------------------------------------------------------ the arm

    /** The body's turn this frame: the arm sand follows the body as the clip moves it, never the head. */
    static double body(Entity user,float partial){
        if(user instanceof LivingEntity b){
            float from=b.f_20884_,to=b.f_20883_;
            float d=to-from;d-=360f*(float)Math.floor((d+180f)/360f);
            return from+d*partial;
        }
        return user.m_146908_();
    }
    static Vec3 joint(S2CUoFx m,Entity user,double t,float partial,int column){
        float[] track=switch(m.kind()){
            case WRAP -> SandHand.BARJAN;
            case WIND -> m.id()==0?SandHand.GATHER:m.id()==1?SandHand.SPADA:SandHand.LA_SPADA;
            default -> m.id()==0?SandHand.SABLES:m.id()==1?SandHand.THROW:SandHand.PESADO;
        };
        double yaw=toRadians(body(user,partial)),s=sin(yaw),c=cos(yaw);
        double x=SandHand.value(track,t,column),y=SandHand.value(track,t,column+1),z=SandHand.value(track,t,column+2);
        return user.m_20318_(partial).m_82520_(-c*x-s*z,y,-s*x+c*z);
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
            double r=min(blade(t),path(f).end(blade(t)));Vec3 c=o.m_82549_(a.m_82490_(r));
            return new Vec3(c.f_82479_,path(f).height(r),c.f_82481_);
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
                if(hand(kind))o=joint(m,user,t,partial,3);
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
        if((kind==CUT||kind==FAN)&&spent(f,t))return;
        Vec3 p=center(f,t,1);double a=t*2.39996+m.id()*.91;
        switch(kind){
            case CUT,FAN->{if(t<21&&t%2==0){puff("fissure",p,0,.12,0,own);puff("edge",p,-m.ax()*1.6,2.4,-m.az()*1.6,own);}}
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

    /** The kinds that lie on the ground, and how (suna/SandFrame). */
    static int ground(int kind){
        return switch(kind){
            case CUT,FAN->SandFrame.ALONG;
            case TRACK,CRACK,PIT,DEATH->SandFrame.EXACT;
            default->SandFrame.NONE;
        };
    }
    /** The caster's own sand that clears near their camera: every cloud and form that can stand round them, not the arm, the body or the ground's cracks. */
    static boolean clears(int kind){
        return kind==CUT||kind==FAN||kind==ARC||kind==STORM||kind==ORB||kind==BURST||kind==PIT||kind==DEATH;
    }
    private static final class Writer implements SandFrame.Out{
        VertexConsumer buf;Matrix4f matrix;boolean textured;
        @Override public void quad(double[] xyz,int[] argb){
            for(int k=0;k<4;k++){
                int c=argb[k];
                VertexConsumer v=buf.m_252986_(matrix,(float)xyz[k*3],(float)xyz[k*3+1],(float)xyz[k*3+2]);
                if(textured)v=v.m_7421_(.5f,.5f);
                v.m_85950_((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,(c>>>24)/255f).m_5752_();
            }
        }
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||active.isEmpty()||scene==null)return;
        Minecraft mc=Minecraft.m_91087_();if(scene!=mc.f_91073_)return;
        var buffers=mc.m_91269_().m_110104_();RenderType type=com.hexhaki.piece.client.fx.Glow.mesh();
        Vec3 cam=e.getCamera().m_90583_();float dt=e.getPartialTick();
        Writer out=new Writer();out.matrix=e.getPoseStack().m_85850_().m_252922_();
        out.textured=com.hexhaki.piece.client.fx.Glow.textured(type);
        SandFrame frame=new SandFrame(out);frame.floor=SunaFx::floor;
        frame.camX=cam.f_82479_;frame.camY=cam.f_82480_;frame.camZ=cam.f_82481_;
        SandArt mesh=new SandArt(frame,com.hexhaki.piece.client.fx.PieceFx.density()/max(1.,active.size()/14.));
        try{
            out.buf=buffers.m_6299_(type);
            for(Fx f:active){
                S2CUoFx m=f.m;double t=max(0,clock-f.born-1+dt);int kind=m.kind();
                if(kind==SINK)continue;
                if(hand(kind)&&firstPerson(m.user()))continue; // drawn on the game's own hand (handPass)
                if((kind==CUT||kind==FAN)&&spent(f,t))continue;
                Vec3 o=center(f,t,dt).m_82546_(cam);
                if(o.m_82556_()>144*144)continue;
                frame.x=o.f_82479_;frame.y=o.f_82480_;frame.z=o.f_82481_;
                double dx=m.ax(),dz=m.az(),size=m.size();
                frame.dy=0;frame.flat=1;
                frame.ground=ground(kind);frame.path=null;frame.base=m.y();
                if(kind==CUT||kind==FAN||kind==TRACK||kind==CRACK)frame.path=path(f);
                if(kind==TRACK||kind==CRACK)size=min(size,path(f).end(size));
                frame.clear=clears(kind)&&own(m.user())?CLEAR:0;
                if(kind==WRAP||kind==WIND){
                    Entity body=scene.m_6815_(m.user());
                    if(body!=null){
                        Vec3 pivot=joint(m,body,t,dt,0).m_82546_(cam);
                        Vec3 axis=o.m_82546_(pivot).m_82541_();
                        double reach=kind==WIND?.40:.26;
                        frame.x=pivot.f_82479_+reach*axis.f_82479_;
                        frame.y=pivot.f_82480_+reach*axis.f_82480_;
                        frame.z=pivot.f_82481_+reach*axis.f_82481_;
                        dx=axis.f_82479_;dz=axis.f_82481_;frame.dy=axis.f_82480_;frame.flat=hypot(dx,dz);
                    }
                }
                if(kind==PALM&&m.id()!=0)t=m.id()==1?9:CHARGE;
                if(kind==STREAM){
                    Entity body=scene.m_6815_(m.user());
                    if(body!=null){Vec3 v=body.m_20184_();if(hypot(v.f_82479_,v.f_82481_)>.04){dx=v.f_82479_;dz=v.f_82481_;}
                        size=.14+min(3.9,hypot(v.f_82479_,v.f_82481_)*6);}
                    t=clock%1000+dt;
                }
                double len=hypot(dx,dz);frame.dx=len<.0001?0:dx/len;frame.dz=len<.0001?1:dz/len;
                if(kind==WIND){
                    if(f.winding==0&&t<1)continue;
                    mesh.draw(WIND,t+f.winding,m.ticks()+f.winding,size,m.id());
                }else mesh.draw(kind,t,kind==STREAM?1010:kind==PALM?73:m.ticks(),size,m.id());
            }
        }finally{buffers.m_109912_(type);}
    }

    // ------------------------------------------------------------------------------------------------------ first person

    /** client/HandPass: whether the local player ({@code id}) has sand on their first-person hand to draw. */
    public static boolean handWanted(int id){
        if(!firstPerson(id))return false;
        for(Fx f:active)if(f.m.user()==id&&hand(f.m.kind()))return true;
        return false;
    }
    /**
     * client/HandPass: the caster's arm sand on the game's own first-person hand, in the hand's pass (its pose, with the move style/
     * HandMoves gives it): the sand round the forearm from the shoulder down past the fist (Desert Spada and Barjan), the little vortex
     * and the sphere over the palm (Sables), as SandArt draws them round the body's arm, the palm's a little smaller so close to the eye.
     */
    public static void handPass(FireMesh.Sink sink,int id,float partial){
        SandFrame frame=new SandFrame(sink::quad);
        double[] shoulder=com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.6);
        double[] fist=com.hexhaki.piece.pika.LightArt.firstPersonFingertip(0.0);
        double ax=fist[0]-shoulder[0],ay=fist[1]-shoulder[1],az=fist[2]-shoulder[2],l=sqrt(ax*ax+ay*ay+az*az);
        ax/=l;ay/=l;az/=l;
        for(Fx f:active){
            S2CUoFx m=f.m;int kind=m.kind();
            if(m.user()!=id||!hand(kind))continue;
            double t=max(0,clock-f.born-1+partial);
            if(kind==PALM){
                double small=.6;
                SandArt.Sink scaled=(v,a,b,c,d)->{
                    double[] w=v.clone();for(int i=0;i<12;i++)w[i]*=small;
                    frame.quad(w,a,b,c,d);
                };
                frame.x=fist[0];frame.y=fist[1]+.04;frame.z=fist[2];frame.dx=0;frame.dz=-1;frame.dy=0;frame.flat=1;
                if(m.id()!=0)t=m.id()==1?9:CHARGE;
                new SandArt(scaled,com.hexhaki.piece.client.fx.PieceFx.density()).draw(PALM,t,73,m.size(),m.id());
                continue;
            }
            double reach=kind==WIND?.40:.26,flat=hypot(ax,az);
            frame.x=shoulder[0]+reach*ax;frame.y=shoulder[1]+reach*ay;frame.z=shoulder[2]+reach*az;
            frame.dx=flat<.0001?0:ax/flat;frame.dz=flat<.0001?1:az/flat;frame.dy=ay;frame.flat=flat;
            SandArt mesh=new SandArt(frame,com.hexhaki.piece.client.fx.PieceFx.density());
            if(kind==WIND){
                if(f.winding==0&&t<1)continue;
                mesh.draw(WIND,t+f.winding,m.ticks()+f.winding,m.size(),m.id());
            }else mesh.draw(kind,t,m.ticks(),m.size(),m.id());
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
                if(k==SCATTER&&clock-f.born>=2&&clock-f.born<=7)
                    hide(id,model.f_102810_,model.f_103378_,model.f_102811_,model.f_103375_);
                // Spada forms around the forearm. Keep the sleeve visible at the shoulder.
                if(k==WRAP)hide(id,model.f_102811_,model.f_103375_);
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
