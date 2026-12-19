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

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;
import static com.hexhaki.piece.client.galaxy.V.*;

/**
 * Client presentation for one existing Galaxy Impact cast. The caller owns the layer,
 * phase clock, charge, target and lifecycle. Supply a sample before rendering the player.
 */
public final class GalaxyVisuals implements IAnimation, AutoCloseable {
    static Minecraft mc(){ return Minecraft.m_91087_(); }
    static ResourceLocation id(String key){ return ResourceLocation.m_214293_("hexhaki",key); }
    static V vec(Vec3 v){ return new V(v.f_82479_,v.f_82480_,v.f_82481_); }
    static Vec3 worldVec(V v){ return new Vec3(v.x(),v.y(),v.z()); }

    record Frame(double t,double charge,double pulse,V base,double angle,double body,
                 double pitch,Rig rig,V target,V floor) {
        V world(V local){ return base.add(local.ry(angle)); }
        V local(V world){ return world.sub(base).ry(-angle); }
    }

    final ClientLevel level;
    final int lifetime;
    final boolean slim, visualJump;
    private final KeyframeAnimation clip;
    private KeyframeAnimationPlayer player;
    private float fraction;
    private boolean closed;
    Frame frame;
    GalaxyParticle fx;
    Throwable fault;

    /** Return null if resources are unavailable. Keep gameplay running even without the visual. */
    public static GalaxyVisuals create(ClientLevel level,boolean slim,boolean visualJump,int maxHostTicks){
        if(level==null || level!=mc().f_91073_)return null;
        KeyframeAnimation clip=PlayerAnimationRegistry.getAnimation(id("galaxy_impact_v2"));
        return clip==null?null:new GalaxyVisuals(level,clip,slim,visualJump,maxHostTicks);
    }
    private GalaxyVisuals(ClientLevel level,KeyframeAnimation clip,boolean slim,boolean visualJump,int maxHostTicks){
        this.level=level;
        this.clip=clip;
        this.slim=slim;
        this.visualJump=visualJump;
        lifetime=(int)min(Integer.MAX_VALUE,4L+max(1,maxHostTicks));
    }

    /** Map the host's interpolated phase fraction to the authored track. No gameplay clock here. */
    public static double segment(double from,double to,double progress){
        return lerp(from,to,sat(progress));
    }

    /**
     * Render-thread call, once per frame before camera, pose and effects. Tick includes sub-ticks.
     * Both yaw arguments use Minecraft degrees. Positions are world coordinates in blocks.
     * Keep the final charge and the existing hit point latched through the follow-through.
     */
    public void sample(double tick,double charge,double pulse,Vec3 feet,double bodyYawDegrees,
                       double aimYawDegrees,Vec3 target){
        sample(tick,charge,pulse,feet,bodyYawDegrees,aimYawDegrees,target,null);
    }

    /**
     * As above, with the ground the cast leaves from: where the dust of the leap is raised when the host's own ascent is not the
     * authored one (null: under the authored lift, as above).
     */
    public void sample(double tick,double charge,double pulse,Vec3 feet,double bodyYawDegrees,
                       double aimYawDegrees,Vec3 target,Vec3 ground){
        if(closed || fault!=null || mc().f_91073_!=level)return;
        if(feet==null || target==null || !Double.isFinite(tick+charge+pulse+bodyYawDegrees+aimYawDegrees)
           || !Double.isFinite(vec(feet).len()+vec(target).len()) || ground!=null && !Double.isFinite(vec(ground).len())
           || tick>=Cast.END){
            frame=null;
            return;
        }
        double t=max(0,tick);
        double angle=PI-toRadians(aimYawDegrees),body=PI-toRadians(bodyYawDegrees);
        // Keep a single world origin for the particles and rig. A physical jump already
        // supplies the altitude, so remove the authored lift from the root in that mode.
        V base=vec(feet).add(0,visualJump?0:-Cast.lift(t),0);
        V localTarget=vec(target).sub(base).ry(-angle);
        V floor=ground==null?O:vec(ground).sub(base).ry(-angle);
        double pitch=atan2(1.62+Cast.lift(t)-localTarget.y(),hypot(localTarget.x(),localTarget.z()));
        int whole=(int)t;
        if(player==null || whole<player.getTick() || whole-player.getTick()>8)
            player=new KeyframeAnimationPlayer(clip,whole);
        else for(int i=player.getTick();i<whole;i++)player.tick();
        fraction=(float)(t-whole);
        player.setupAnim(fraction);
        frame=new Frame(t,sat(charge),sat(pulse),base,angle,body,pitch,new Rig(t,pitch,slim),localTarget,floor);
    }

    /** Call on the client thread after the first sample, outside particle iteration. */
    public void startParticles(){
        if(isActive() && fx==null)fx=GalaxyParticle.launch(this);
    }

    /** Optional camera animation data. This never changes the active camera. */
    public record Shot(Vec3 eye,Vec3 focus,float rollDegrees){}
    public Shot shot(){
        if(!isActive())return null;
        Frame f=frame;
        Cast.Shot s=Cast.camera(f.t(),f.rig().hand(),f.target(),f.pitch());
        return new Shot(worldVec(f.world(s.eye())),worldVec(f.world(s.focus())),(float)s.roll());
    }
    public Vec3 fist(){
        return isActive()?worldVec(frame.world(frame.rig().hand())):null;
    }

    @Override public boolean isActive(){
        return !closed && fault==null && frame!=null && mc().f_91073_==level;
    }
    @Override public void tick(){} // Only the host advances the visual timeline.
    @Override public void setupAnim(float partial){} // sample already interpolated the full pose.

    @Override public Vec3f get3DTransform(String name,TransformType type,float partial,Vec3f fallback){
        if(!isActive())return fallback;
        Frame f=frame;
        double t=f.t();
        double[] pose=f.rig().p;
        if(type==TransformType.POSITION && name.equals("body"))
            return new Vec3f(0,(float)(pose[5]-(visualJump?0:Cast.lift(t))),0);
        if(type==TransformType.ROTATION){
            if(name.equals("body")){
                double align=wrap(f.angle()-f.body())*smooth(0,7,t)*(1-smooth(282,299,t));
                return new Vec3f((float)pose[1],(float)(pose[2]+align),(float)pose[3]);
            }
            if(t>=210 && t<250 && (name.equals("head") || name.equals("rightArm"))){
                int i=name.equals("head")?6:9;
                return new Vec3f((float)pose[i],(float)pose[i+1],(float)pose[i+2]);
            }
        }
        return player.get3DTransform(name,type,fraction,fallback);
    }

    /** The caller also detaches this instance from its own animation layer. */
    @Override public void close(){
        if(closed)return;
        closed=true;
        frame=null;
        player=null;
        GalaxyParticle old=fx;
        fx=null;
        if(old!=null)old.dispose();
    }
}
