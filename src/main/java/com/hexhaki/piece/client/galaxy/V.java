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

import static java.lang.Math.*;

/** Right-handed scene space. +X is the player's right and -Z is forward at yaw 180. */
record V(double x, double y, double z) {
    static final V X=new V(1,0,0), Y=new V(0,1,0), Z=new V(0,0,1), O=new V(0,0,0);
    V add(V v){return new V(x+v.x,y+v.y,z+v.z);}
    V add(double a,double b,double c){return new V(x+a,y+b,z+c);}
    V sub(V v){return new V(x-v.x,y-v.y,z-v.z);}
    V mul(double a){return new V(x*a,y*a,z*a);}
    double dot(V v){return x*v.x+y*v.y+z*v.z;}
    V cross(V v){return new V(y*v.z-z*v.y,z*v.x-x*v.z,x*v.y-y*v.x);}
    double len(){return sqrt(dot(this));}
    V unit(){double d=len();return d<1e-8?O:mul(1/d);}
    V mix(V b,double k){return add(b.sub(this).mul(k));}
    V rx(double a){return new V(x,y*cos(a)-z*sin(a),y*sin(a)+z*cos(a));}
    V ry(double a){return new V(x*cos(a)+z*sin(a),y,z*cos(a)-x*sin(a));}
    V rz(double a){return new V(x*cos(a)-y*sin(a),x*sin(a)+y*cos(a),z);}
    V rot(double pitch,double yaw,double roll){return rx(pitch).ry(yaw).rz(roll);}
    static double sat(double v){return min(1,max(0,v));}
    static double smooth(double a,double b,double x){double t=sat((x-a)/(b-a));return t*t*(3-2*t);}
    static double lerp(double a,double b,double u){return a+(b-a)*u;}
    static double wrap(double angle){return atan2(sin(angle),cos(angle));}
    static V orbit(double a){return new V(cos(a),0,sin(a));}
}
