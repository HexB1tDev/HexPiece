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
import com.hexhaki.piece.client.radiance.PrismPass;
import com.hexhaki.fruit.client.*;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.jiki.ScrapArt.V;
import com.hexhaki.piece.server.JikiKit;
import com.hexhaki.piece.network.S2CUoFx;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.*;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.client.event.*;
import java.util.*;
import org.joml.Matrix4f;
import static java.lang.Math.*;
import static com.hexhaki.piece.jiki.ForgeClock.*;

/**
 * The Jiki Jiki no Mi on the client: the scrap arm worn in place of the right arm and sleeve (both model widths), the rocket boots, the
 * cannon, and every effect as 3D scrap geometry (jiki/ScrapArt) with the shared glow pass (client/radiance/PrismPass); client/dragon/UoFx
 * hands it S2CUoFx kinds 920 to 937, and client/jiki/ScrapPhoton adds the Photon effects when Photon is installed.
 */
@Mod.EventBusSubscriber(modid="hexhaki",value=Dist.CLIENT)
public final class JikiFx implements ClientKit {
    @Override public Fruit fruit(){return Fruit.JIKI;}
    @Override public List<FruitMove> moves(){return JikiKit.MOVES;}
    private record Fx(S2CUoFx m,long born){
        double age(float dt){return max(0,clock-born-1+dt);}
    }
    private static final Map<Integer,Fx> gestures=new HashMap<>();
    private static final List<Fx> effects=new ArrayList<>();
    private static final Set<AbstractClientPlayer> visible=new LinkedHashSet<>();
    private static final Map<Integer,Map<ModelPart,Boolean>> hidden=new HashMap<>();
    private static ClientLevel scene;
    private static long clock;
    private static boolean ready;
    private static void world(ClientLevel level){
        if(level==scene)return;
        gestures.clear();effects.clear();visible.clear();clock=0;scene=level;
        hidden.values().forEach(m->m.forEach((part,old)->part.f_104207_=old));hidden.clear();
    }
    public static void accept(S2CUoFx m){
        world(Minecraft.m_91087_().f_91073_);if(scene==null)return;
        int k=m.kind(),id=m.user();
        ScrapPhoton.event(m,clock);
        if(k==CLEAR){gestures.remove(id);effects.removeIf(f->f.m.user()==id);return;}
        if(k==PUNCH||k==OPEN||k==THROW||k==LAUNCH||k==BOOTS||k==FORM||k==FIRE||k==RETURN){
            gestures.remove(id);if(m.ticks()>0)gestures.put(id,new Fx(m,clock));return;
        }
        if(effects.size()>=96)effects.remove(0);
        if(m.ticks()>0)effects.add(new Fx(m,clock));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!ready){ClientKits.KITS.put(Fruit.JIKI,new JikiFx());ready=true;}
        Minecraft mc=Minecraft.m_91087_();world(mc.f_91073_);if(scene==null||mc.m_91104_())return;
        effects.removeIf(f->clock-f.born>=(f.m.kind()==BURST?48:f.m.ticks()));
        gestures.values().removeIf(f->clock-f.born>=f.m.ticks());
        clock++;
    }
    private static boolean active(AbstractClientPlayer p){
        return !p.m_20145_()&&p.m_6084_()&&FruitClient.fruit(p.m_19879_())==Fruit.JIKI;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void pre(RenderLivingEvent.Pre<?,?> e){
        if(!(e.getEntity() instanceof AbstractClientPlayer p)||!active(p))return;
        if(!(e.getRenderer().m_7200_() instanceof PlayerModel<?> model))return;
        world(Minecraft.m_91087_().f_91073_);
        int id=p.m_19879_();
        var values=hidden.computeIfAbsent(id,k->new HashMap<>());
        for(ModelPart part:new ModelPart[]{model.f_102811_,model.f_103375_}){
            values.putIfAbsent(part,part.f_104207_);part.f_104207_=false;
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void post(RenderLivingEvent.Post<?,?> e){
        var old=hidden.remove(e.getEntity().m_19879_());if(old==null)return;
        old.forEach((part,v)->part.f_104207_=v);
        if(e.getEntity() instanceof AbstractClientPlayer p)visible.add(p);
    }
    private record Writer(VertexConsumer buffer,Matrix4f matrix) implements FireMesh.Sink {
        @Override public void quad(double[] p,int[] c){
            for(int j=0;j<4;j++){
                int k=c[j];
                buffer.m_252986_(matrix,(float)p[j*3],(float)p[j*3+1],(float)p[j*3+2])
                    .m_85950_((k>>16&255)/255f,(k>>8&255)/255f,(k&255)/255f,(k>>>24)/255f).m_5752_();
            }
        }
    }
    private static V v(Vec3 p){return new V(p.f_82479_,p.f_82480_,p.f_82481_);}
    private static V axis(S2CUoFx m){return new V(m.ax(),m.ay(),m.az());}
    private static void draw(ScrapArt art,AbstractClientPlayer p,V feet,float partial,boolean first){
        Fx f=gestures.get(p.m_19879_());
        int k=f==null?IDLE:f.m.kind();
        double yaw=toRadians(p.f_20884_+IEEEremainder(p.f_20883_-p.f_20884_,360)*partial);
        V dir=new V(-sin(yaw),0,cos(yaw));
        if(k==FORM)dir=v(p.m_20154_());
        else if(k!=IDLE&&k!=BOOTS&&k!=PUNCH)dir=axis(f.m);
        if(first)dir=new V(0,0,-1);
        art.wearer(feet,dir,"slim".equals(p.m_108564_()),k,f==null?0:f.m.id(),
            f==null||k==BOOTS?clock%1024+partial:f.age(partial),f==null?1:f.m.size(),first);
    }
    @Override public boolean firstPerson(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,float partial){
        if(!active(player))return false;
        ScrapArt art=new ScrapArt(new Writer(buffers.m_6299_(RenderType.m_269166_()),pose.m_85850_().m_252922_()),.6);
        Fx held=gestures.get(player.m_19879_());
        if(held!=null&&held.m.kind()==FORM&&buffers instanceof MultiBufferSource.BufferSource source){
            PrismPass.begin(.54*com.hexhaki.piece.client.fx.PieceFx.density());
            try{draw(art,player,new V(.04,-1.47,-.39),partial,true);}
            finally{source.m_109912_(RenderType.m_269166_());PrismPass.finish(source,pose);}
        }else draw(art,player,new V(.04,-1.47,-.39),partial,true);
        return true;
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
                if(!active(p)||p==mc.f_91074_&&mc.f_91066_.m_92176_()==CameraType.FIRST_PERSON)continue;
                Vec3 feet=p.m_20318_(dt).m_82546_(cam);
                draw(art,p,v(feet),dt,false);
            }
            for(Fx f:effects){
                var m=f.m;V origin=new V(m.x()-cam.f_82479_,m.y()-cam.f_82480_,m.z()-cam.f_82481_);
                if(origin.x()*origin.x()+origin.z()*origin.z()>144*144)continue;
                art.effect(m.kind(),origin,axis(m),f.age(dt),m.size(),m.id(),m.kind()==BURST?48:m.ticks());
            }
        }finally{visible.clear();buffers.m_109912_(type);PrismPass.finish(buffers,e.getPoseStack());}
    }
}
