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
import static com.hexhaki.piece.client.galaxy.V.*;

/** Local model geometry in pixels, converted into blocks around the actual player origin. */
final class Rig {
    final double[] p=new double[25];
    static final double PX=.9375/16.0;
    final boolean slim;
    Rig(double t,double aimPitch,boolean slim){
        this.slim=slim;
        double[][] keys=PoseTrack.TRACK;
        int n=1;
        while(n<keys.length-1 && keys[n][0]<t)n++;
        double[] a=keys[n-1],b=keys[n];
        double u=.5-.5*cos(PI*sat((t-a[0])/(b[0]-a[0])));
        for(int i=1;i<25;i++)p[i]=lerp(a[i],b[i],u)*(i==5?1:PI/180);
        p[5]+=Cast.lift(t);
        // Keep the humerus in a comfortable range. The beam itself reaches the exact hit point.
        double k=smooth(210,212,t)*(1-smooth(240,250,t));
        if(k>0){
            double angle=max(-1.0,min(.98,aimPitch));
            V v=new V(-.09,-sin(angle),-cos(angle)).unit().ry(-p[2]);
            v=new V(-v.x(),-v.y(),v.z()).rx(-p[4]);
            double pitch=-acos(max(-1,min(1,v.y()))),yaw=atan2(-v.x(),-v.z());
            p[9]=lerp(p[9],pitch,k);
            p[10]=lerp(p[10],yaw,k);
            p[6]+=angle*.7*k;
        }
    }
    V body(V v){
        return new V(-v.x()*PX,(24.016-v.y())*PX-.7,v.z()*PX)
            .rot(p[1],p[2],p[3]).add(0,.7+p[5],0);
    }
    V upper(V v){return v.add(0,-6,0).rx(p[4]).add(0,6,0);}
    V arm(V v,boolean right){
        int i=right?9:13;
        int side=right?-1:1;
        return body(upper(v.rot(p[i],p[i+1],p[i+2]).add(5*side,2,0)));
    }
    V hand(){return arm(new V(slim?-.5:-1,4.5,0).rx(p[12]).add(0,4,0),true);}
    // Front and rear rings meet at a common miter, like Bendy Lib.
    static V bent(V v,double top,double end,double amount){
        double mid=(top+end)*.5;
        double y=v.y()-mid, shear=tan(.5*amount)*v.z()*(1-abs(y)/(mid-top));
        V q=new V(v.x(),y+(y>0?shear:-shear),v.z());
        return (y>0?q.rx(amount):q).add(0,mid,0);
    }
    V point(int part,V q){
        if(part==0)return body(upper(q.rot(p[6],p[7],p[8])));
        if(part==1)return body(bent(q,0,12,-p[4]).add(0,-6,0).rx(p[4]).add(0,6,0));
        if(part<4)return arm(bent(q,-2,10,p[part==2?12:16]),part==2);
        int i=part==4?17:21;
        return body(bent(q,0,12,p[i+3]).rot(p[i],p[i+1],p[i+2]).add(part==4?-1.9:1.9,12,0));
    }
}
