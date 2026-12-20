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
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SunaKit;
import com.hexhaki.piece.suna.SandArt;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.world.entity.Entity;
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
 */
@Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT)
public final class SunaFx implements ClientKit {
    @Override public Fruit fruit(){return Fruit.SUNA;}
    @Override public List<FruitMove> moves(){return SunaKit.MOVES;}
    private record Fx(S2CUoFx m,long born,int winding){}
    private static final List<Fx> active=new ArrayList<>();
    private static ClientLevel scene;
    private static boolean registered;
    private static long clock;
    private static int budget;
    private static void world(ClientLevel l){
        if(l!=scene){scene=l;active.clear();clock=0;hidden.clear();tinted.clear();offset.clear();}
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
        budget=16;
        active.removeIf(f->clock-f.born>=f.m.ticks());
        for(Fx f:active)emit(f,(int)(clock-f.born));
        clock++;
    }
    static Vec3 joint(S2CUoFx m,Entity user,double t,float partial,int column){
        float[] track=switch(m.kind()){
            case WRAP -> SandHand.BARJAN;
            case WIND -> m.id()==0?SandHand.GATHER:m.id()==1?SandHand.SPADA:SandHand.LA_SPADA;
            default -> m.id()==0?SandHand.SABLES:m.id()==1?SandHand.THROW:SandHand.PESADO;
        };
        double yaw=toRadians(user.m_146908_()),s=sin(yaw),c=cos(yaw);
        double x=SandHand.value(track,t,column),y=SandHand.value(track,t,column+1),z=SandHand.value(track,t,column+2);
        return user.m_20318_(partial).m_82520_(-c*x-s*z,y,-s*x+c*z);
    }
    private static Vec3 center(S2CUoFx m,double t,float partial){
        int kind=m.kind();Vec3 o=new Vec3(m.x(),m.y(),m.z()),a=new Vec3(m.ax(),m.ay(),m.az());
        if(kind==CUT||kind==FAN)return o.m_82549_(a.m_82490_(blade(t)));
        if(kind==STORM||kind==ORB)return o.m_82549_(a.m_82490_(t));
        if(kind==STREAM||kind==SCATTER||kind==PALM||kind==WIND||kind==WRAP||kind==DRY){
            Entity user=scene.m_6815_(m.user());
            if(user!=null){
                o=user.m_20318_(partial);
                if(kind==PALM||kind==WIND||kind==WRAP){
                    o=joint(m,user,t,partial,3);
                }
            }
        }
        return o;
    }
    static void puff(String name,Vec3 p,double x,double y,double z){
        if(budget<=0)return;
        var player=Minecraft.m_91087_().f_91074_;
        if(player==null||player.m_20182_().m_82557_(p)>112*112)return;
        budget--;SandPhoton.puff(scene,name,p.f_82479_+x,p.f_82480_+y,p.f_82481_+z);
    }
    static void emit(Fx f,int t){
        S2CUoFx m=f.m;Vec3 p=center(m,t,1);double a=t*2.39996+m.id()*.91;
        switch(m.kind()){
            case CUT,FAN->{if(t<21&&t%2==0){puff("fissure",p,0,.12,0);puff("edge",p,-m.ax()*1.6,2.4,-m.az()*1.6);}}
            case ARC->{if(t<7)for(int j=0;j<2;j++){
                double r=PI*(t+j*.5)/7,x=cos(r)*6,z=sin(r)*6;
                puff("barjan",p,-m.az()*x+m.ax()*z,1.15,m.ax()*x+m.az()*z);
            }}
            case PALM,WIND,WRAP->{if(t%3==0)puff("palm",p,0,.15,0);}
            case STORM->{if(t%2==0){
                double r=stormRadius(t);puff("sables",p,r*.32*cos(a),.25,r*.32*sin(a));
                puff("crown",p,r*.88*cos(a),r*2.2,r*.88*sin(a));
            }}
            case ORB->{if(t%2==0)puff("pesado",p,cos(a),sin(a),0);}
            case BURST->{if(t<=12)for(int j=0;j<4;j++){double q=a+j*PI/2,r=8.5*(1-pow(1-t/14.,2));puff("shock",p,r*cos(q),.42,r*sin(q));}}
            case PIT->{if(t%2==0)for(int j=0;j<2;j++){
                double q=t*.133+j*PI,r=11*ease((t+1)/11.);
                puff("girasole",p,r*cos(q),.52,r*sin(q));if(t%6==0)puff("undertow",p,cos(q),.5,sin(q));
            }}
            case DEATH->{
                if(t>=13&&t<52)for(int j=0;j<3;j++){double q=a+j*2.094;puff("secco",p,secco(t)*cos(q),.2,secco(t)*sin(q));}
                if(t>=20&&t<75)for(int j=0;j<5;j++){double q=a+j*1.257;puff("wave",p,front(t)*cos(q),.5,front(t)*sin(q));}
                if(t>=76&&t<94)for(int j=0;j<7;j++){double q=a+j*.898,r=35*sat((t-75)/18.);puff("collapse",p,r*cos(q),1,r*sin(q));}
            }
            case DRY->{if(t%9==0)puff("wither",p,.3*cos(a),1,.3*sin(a));}
            case STREAM->{if(t%2==0)puff("flight",p,0,.33,0);}
            case SCATTER->{if(t==0||t==7)puff(t==0?"pass":"return",p,0,1.12,0);}
        }
    }
    private static final class Writer implements SandArt.Sink{
        VertexConsumer buf;Matrix4f matrix;double x,y,z,dx,dz,dy,flat=1;
        void vertex(double[] v,int i,int c){
            buf.m_252986_(matrix,(float)(x-v[i]*dz+(v[i+2]*flat-v[i+1]*dy)*dx),(float)(y+v[i+1]*flat+v[i+2]*dy),(float)(z+v[i]*dx+(v[i+2]*flat-v[i+1]*dy)*dz))
            .m_85950_((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,(c>>>24)/255f).m_5752_();
        }
        @Override public void quad(double[] v,int a,int b,int c,int d){vertex(v,0,a);vertex(v,3,b);vertex(v,6,c);vertex(v,9,d);}
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||active.isEmpty()||scene==null)return;
        Minecraft mc=Minecraft.m_91087_();if(scene!=mc.f_91073_)return;
        var buffers=mc.m_91269_().m_110104_();RenderType type=RenderType.m_269166_();
        Vec3 cam=e.getCamera().m_90583_();float dt=e.getPartialTick();
        Writer out=new Writer();out.matrix=e.getPoseStack().m_85850_().m_252922_();
        SandArt mesh=new SandArt(out,com.hexhaki.piece.client.fx.PieceFx.density()/max(1.,active.size()/14.));
        try{
            out.buf=buffers.m_6299_(type);
            for(Fx f:active){
                S2CUoFx m=f.m;double t=max(0,clock-f.born-1+dt);
                if(m.kind()==SINK)continue;
                Vec3 o=center(m,t,dt).m_82546_(cam);
                if(o.m_82556_()>144*144)continue;
                out.x=o.f_82479_;out.y=o.f_82480_;out.z=o.f_82481_;
                double dx=m.ax(),dz=m.az(),size=m.size();
                out.dy=0;out.flat=1;
                if(m.kind()==WRAP||m.kind()==WIND){
                    Entity body=scene.m_6815_(m.user());
                    if(body!=null){
                        Vec3 pivot=joint(m,body,t,dt,0).m_82546_(cam);
                        Vec3 axis=o.m_82546_(pivot).m_82541_();
                        double reach=m.kind()==WIND?.40:.26;
                        out.x=pivot.f_82479_+reach*axis.f_82479_;
                        out.y=pivot.f_82480_+reach*axis.f_82480_;
                        out.z=pivot.f_82481_+reach*axis.f_82481_;
                        dx=axis.f_82479_;dz=axis.f_82481_;out.dy=axis.f_82480_;out.flat=hypot(dx,dz);
                    }
                }
                if(m.kind()==PALM&&m.id()!=0)t=m.id()==1?9:24;
                if(m.kind()==STREAM){
                    Entity body=scene.m_6815_(m.user());
                    if(body!=null){Vec3 v=body.m_20184_();if(hypot(v.f_82479_,v.f_82481_)>.04){dx=v.f_82479_;dz=v.f_82481_;}
                        size=.14+min(3.9,hypot(v.f_82479_,v.f_82481_)*6);}
                    t=clock%1000+dt;
                }
                double len=hypot(dx,dz);out.dx=len<.0001?0:dx/len;out.dz=len<.0001?1:dz/len;
                if(m.kind()==WIND){
                    if(f.winding==0&&t<1)continue;
                    mesh.draw(WIND,t+f.winding,m.ticks()+f.winding,size,m.id());
                }else mesh.draw(m.kind(),t,m.kind()==STREAM?1010:m.kind()==PALM?73:m.ticks(),size,m.id());
            }
        }finally{buffers.m_109912_(type);}
    }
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
