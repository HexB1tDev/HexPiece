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

import java.lang.reflect.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.network.S2CUoFx;
import static com.hexhaki.piece.jiki.ForgeClock.*;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

/** Photon 1.20.1 FXRuntime. The bridge keeps the offline build independent of Photon.
 * Each flash lives briefly at an existing attack cue, in world space.
 * Only methods are cached so a resource reload can replace every effect. */
final class ScrapPhoton {
    private static Method get,make,root,position,emit;
    private static Constructor<?> vector;
    private static Class<?> effect;
    private static boolean disabled;
    private static final Set<String> missing=new HashSet<>();
    private ScrapPhoton(){}
    private static long lastTick=Long.MIN_VALUE;
    private static int used;
    static void event(S2CUoFx m,long tick){
        Vec3 at=new Vec3(m.x(),m.y(),m.z());
        switch(m.kind()){
            case SHIELD -> cue("return",at,.6,tick);
            case IRON -> cue("punch",at,.75,tick);
            case SAW -> cue("saw",at,.54,tick);
            case PIT -> cue("field",at,2.4,tick);
            case BOOTS -> {if(m.ticks()>0)cue("thrust",at.m_82520_(0,-.31,0),.7,tick);}
            case RETURN -> cue("reform",at.m_82520_(0,1.38,0),1.2,tick);
            case FLASH -> cue("muzzle",at,1.4,tick);
            case BURST -> cue("blast",at,4.2,tick);
            default -> {}
        }
    }
    static void cue(String name,Vec3 p,double clearance,long tick){
        if(disabled)return;
        ClientLevel level=Minecraft.m_91087_().f_91073_;
        if(level==null||!PieceFx.near(p,78)||PieceFx.inFace(p,clearance))return;
        if(lastTick!=tick){used=0;lastTick=tick;}
        if(used>=Math.max(1,(int)(5*PieceFx.density())))return;
        if(PieceFx.density()<.5f&&("saw".equals(name)||"thrust".equals(name)))return;
        used++;
        puff(level,name,p.f_82479_,p.f_82480_,p.f_82481_);
    }
    private static void bind() throws ReflectiveOperationException{
        String pkg="com.lowdragmc.photon.client.";
        Class<?> v=Class.forName("org.joml.Vector3f");
        vector=v.getConstructor(float.class,float.class,float.class);
        effect=Class.forName(pkg+"fx.IEffect");
        get=Class.forName(pkg+"fx.FXHelper").getMethod("getFX",ResourceLocation.class);
        make=get.getReturnType().getMethod("createRuntime");
        root=make.getReturnType().getMethod("getRoot");
        position=Class.forName(pkg+"gameobject.IFXObject").getMethod("updatePos",v);
        emit=make.getReturnType().getMethod("emmit",effect);
    }
    static void puff(ClientLevel level,String name,double x,double y,double z){
        if(disabled)return;
        try{
            if(emit==null)bind();
            Object fx=get.invoke(null,ResourceLocation.m_214293_("hexpiece","jiki_flux/"+name));
            if(fx==null){
                if(missing.add(name))System.err.println("[HexPiece] Photon could not load jiki_flux/"+name);
                return;
            }
            Object runtime=make.invoke(fx);
            position.invoke(root.invoke(runtime),vector.newInstance((float)x,(float)y,(float)z));
            Object anchor=Proxy.newProxyInstance(effect.getClassLoader(),new Class<?>[]{effect},(self,method,args)->switch(method.getName()){
                case "getLevel"->level;
                case "hashCode"->System.identityHashCode(self);
                case "equals"->self==args[0];
                case "toString"->"Jiki "+name;
                default->null;
            });
            emit.invoke(runtime,anchor);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){
            disabled=true;System.err.println("[HexPiece] Jiki Photon binding unavailable. Keeping scrap geometry. "+e);
        }
    }
}
