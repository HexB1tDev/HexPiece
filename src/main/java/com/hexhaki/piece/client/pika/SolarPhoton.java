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
package com.hexhaki.piece.client.pika;

import java.lang.reflect.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.PikaMoves;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

/** Photon 1.20.1 FXRuntime. The bridge keeps the offline build independent of Photon.
 * Each flash lives briefly at an existing attack cue, in world space.
 * Only methods are cached so a resource reload can replace every effect. */
final class SolarPhoton {
    private static Method get,make,root,position,emit;
    private static Constructor<?> vector;
    private static Class<?> effect;
    private static boolean disabled;
    private static final Set<String> missing=new HashSet<>();
    private SolarPhoton(){}
    private static long lastTick=Long.MIN_VALUE;
    private static int used;
    static final ResourceLocation GRAIN=ResourceLocation.m_214293_("hexpiece","textures/particle/pika_gold/diamond.png");
    static void event(S2CUoFx m,Vec3 at,Vec3 end,long tick){
        switch(m.kind()){
            case PikaMoves.LASER -> cue("pin",end,.64,tick);
            case PikaMoves.BEAM -> cue(m.id()==1?"heel":"corona",at,1.3,tick);
            case PikaMoves.BURST -> cue(m.size()>3?"sunburst":"cinders",at,m.size()>3?3.6:1.75,tick);
            case PikaMoves.REFLECT -> cue("mirror",at,1.2,tick);
            case PikaMoves.LIGHT_ON, PikaMoves.LIGHT_OFF -> cue("transit",at,.95,tick);
            case PikaMoves.SLASH -> cue("cut",at,1.35,tick);
            case PikaMoves.KICK -> cue("strike",at,1.38,tick);
            case PikaMoves.CLONE -> { if(m.ticks()==3)cue("echo",at,1.15,tick); }
            case PikaMoves.DODGE -> cue("scatter",at,.89,tick);
            default -> {}
        }
    }
    static void cue(String name,Vec3 p,double clearance,long tick){
        if(disabled)return;
        ClientLevel level=Minecraft.m_91087_().f_91073_;
        if(level==null||!PieceFx.near(p,78)||PieceFx.inFace(p,clearance))return;
        if(lastTick!=tick){used=0;lastTick=tick;}
        if(used>=Math.max(1,(int)(5*PieceFx.density())))return;
        if(PieceFx.density()<.5f&&("bead".equals(name)||"pin".equals(name)))return;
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
            Object fx=get.invoke(null,ResourceLocation.m_214293_("hexpiece","pika_gold/"+name));
            if(fx==null){
                if(missing.add(name))System.err.println("[HexPiece] Photon could not load pika_gold/"+name);
                return;
            }
            Object runtime=make.invoke(fx);
            position.invoke(root.invoke(runtime),vector.newInstance((float)x,(float)y,(float)z));
            Object anchor=Proxy.newProxyInstance(effect.getClassLoader(),new Class<?>[]{effect},(self,method,args)->switch(method.getName()){
                case "getLevel"->level;
                case "hashCode"->System.identityHashCode(self);
                case "equals"->self==args[0];
                case "toString"->"Pika "+name;
                default->null;
            });
            emit.invoke(runtime,anchor);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){
            disabled=true;System.err.println("[HexPiece] Pika Photon binding unavailable. Keeping Light geometry. "+e);
        }
    }
}
