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

import java.lang.reflect.*;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

/** Photon 1.20.1 FXRuntime. The bridge keeps the offline build independent of Photon.
 * Each grain burst is world-space. Do not retain hundreds of per-block effect bindings.
 * Only methods are cached so a resource reload can replace every effect. */
final class SandPhoton {
    private static Method get,make,root,position,emit;
    private static Constructor<?> vector;
    private static Class<?> effect;
    private static boolean disabled;
    private static final Set<String> missing=new HashSet<>();
    private SandPhoton(){}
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
            Object fx=get.invoke(null,new ResourceLocation("hexpiece","suna/"+name));
            if(fx==null){
                if(missing.add(name))System.err.println("[HexPiece] Photon could not load suna/"+name);
                return;
            }
            Object runtime=make.invoke(fx);
            position.invoke(root.invoke(runtime),vector.newInstance((float)x,(float)y,(float)z));
            Object anchor=Proxy.newProxyInstance(effect.getClassLoader(),new Class<?>[]{effect},(self,method,args)->switch(method.getName()){
                case "getLevel"->level;
                case "hashCode"->System.identityHashCode(self);
                case "equals"->self==args[0];
                case "toString"->"Suna "+name;
                default->null;
            });
            emit.invoke(runtime,anchor);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){
            disabled=true;System.err.println("[HexPiece] Suna Photon binding unavailable. Keeping sand meshes. "+e);
        }
    }
}
