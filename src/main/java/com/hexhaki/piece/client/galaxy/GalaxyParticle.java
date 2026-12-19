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
package com.hexhaki.piece.client.galaxy;

import com.lowdragmc.photon.client.gameobject.emitter.data.material.TextureMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.particle.TileParticle;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import static com.hexhaki.piece.client.galaxy.GalaxyVisuals.*;

/** Ordered procedural particles in a single draw. Photon owns the lifetime, material, depth and bloom. */
final class GalaxyParticle extends TileParticle implements Nova.Sink {
    private final ParticleEmitter owner;
    private final GalaxyVisuals session;
    private final double density;
    private VertexConsumer consumer;
    private V eye;
    private double cos,sin;
    static GalaxyParticle launch(GalaxyVisuals session){
        ParticleEmitter emitter=new ParticleEmitter();
        var config=emitter.config;
        config.setDuration(session.lifetime);
        config.setLooping(false);
        config.setMaxParticles(1);
        config.setParallelUpdate(false);
        config.setParallelRendering(false);
        config.emission.setEmissionRate(NumberFunction.constant(0));
        config.setStartLifetime(NumberFunction.constant(session.lifetime));
        config.setStartSpeed(NumberFunction.constant(0));
        config.physics.setEnable(false);
        config.material.setMaterial(new TextureMaterial(id("textures/piece/particle/galaxy_impact_v2.png")));
        config.material.setCull(false);
        config.material.setDepthTest(true);
        config.material.setDepthMask(false);
        config.renderer.setBloomEffect(true);
        config.renderer.getCull().setEnable(false);
        emitter.setLevel(session.level);
        V q=session.frame.base();
        emitter.m_107264_(q.x(),q.y(),q.z());
        GalaxyParticle batch=new GalaxyParticle(emitter,session);
        emitter.emitParticle(batch);
        mc().f_91061_.m_107344_(emitter);
        return batch;
    }
    private GalaxyParticle(ParticleEmitter owner,GalaxyVisuals s){
        super(owner,owner.config,owner.getRandomSource());
        this.owner=owner;session=s;
        setLifetime(session.lifetime);
        Object mode=mc().f_91066_.m_231929_().m_231551_();
        int setting=mode instanceof Enum<?> v?v.ordinal():0;
        density=setting==0?1:setting==1?.58:.24;
    }
    void dispose(){owner.remove(true);}
    @Override public void renderInternal(VertexConsumer buffer,Camera camera,float partial){
        if(!session.isActive())return;
        try{
            Frame f=session.frame;
            consumer=buffer;eye=f.local(vec(camera.m_90583_()));
            cos=Math.cos(f.angle());sin=Math.sin(f.angle());
            org.joml.Vector3f look=camera.m_253058_(); // the camera's forward: (-sin yaw cos pitch, -sin pitch, cos yaw cos pitch)
            V view=new V(look.x,look.y,look.z).ry(-f.angle());
            new Nova(f.charge(),f.pulse(),f.t(),density,eye,view,f.rig().hand(),f.target(),f.floor(),this).draw();
        }catch(RuntimeException|LinkageError ex){
            session.fault=ex;
            System.getLogger("hexhaki").log(System.Logger.Level.ERROR,"Galaxy Impact visual failed",ex);
        }
        finally{consumer=null;}
    }
    @Override public void quad(int tex,int c,double opacity,V a,V b,V d,V e){
        float u=(tex&1)*.5f+.002f,v=(tex>>1)*.5f+.002f;
        int alpha=(int)(255*opacity+.5);
        vertex(a,u,v+.496f,c,alpha);vertex(b,u,v,c,alpha);
        vertex(d,u+.496f,v,c,alpha);vertex(e,u+.496f,v+.496f,c,alpha);
    }
    private void vertex(V q,float u,float v,int c,int a){
        V d=q.sub(eye);
        consumer.m_5483_(cos*d.x()+sin*d.z(),d.y(),cos*d.z()-sin*d.x())
            .m_7421_(u,v).m_6122_(c>>16,(c>>8)&255,c&255,a).m_85969_(0xf000f0).m_5752_();
    }
}
