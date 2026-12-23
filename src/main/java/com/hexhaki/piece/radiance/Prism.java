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
package com.hexhaki.piece.radiance;

import com.hexhaki.piece.dragon.FireMesh.Sink;
import static java.lang.Math.*;

/** Stateless client art, in camera-relative blocks and fractional game ticks. */
public final class Prism {
    private Prism(){}
    public interface Sheet {
        void dot(int tile,int rgb,double opacity,double x,double y,double z,double rx,double ry,double rotation);
    }
    private static Sheet sheet;
    private static double detail=1;
    public static void begin(Sheet pass,double density){sheet=pass;detail=max(.25,min(1,density));}
    public static void end(){sheet=null;}
    public record V(double x,double y,double z){
        public V add(V d,double k){return new V(x+d.x*k,y+d.y*k,z+d.z*k);}
        public V mul(double k){return new V(x*k,y*k,z*k);}
        public V sub(V b){return add(b,-1);}
        public double len(){return sqrt(x*x+y*y+z*z);}
        public V unit(){double k=len();return k<1e-8?Z:mul(1/k);}
        public V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
        public V side(){return (abs(y)>.975?X:Y).cross(this).unit();}
    }
    static final V X=new V(1,0,0),Y=new V(0,1,0),Z=new V(0,0,1);
    static final int SUN=0xffdb44,FLAME=0xff7816,SKY=0x9fffff,VIOLET=0x811cff,
        ROSE=0xff54e2,BLUE=0x575aff,WHITE=0xffffff,PEARL=0xfffbc3,LILAC=0xf2bcff;
    static final double TAU=2*PI;
    static double r(int s){s=(s^(s>>>16))*0x7feb352d;s=(s^(s>>>15))*0x846ca68b;return ((s^(s>>>16))&0x7fffffff)/2147483648.;}
    static double sat(double v){return min(1,max(v,0));}
    static double ease(double v){v=sat(v);return v*v*(3-2*v);}
    static double frac(double v){return v-floor(v);}
    static V circ(V x,V y,double a){return x.mul(cos(a)).add(y,sin(a));}
    static V sphere(int s){double y=r(s)*2-1;return circ(X,Z,r(s+1)*TAU).mul(sqrt(1-y*y)).add(Y,y);}
    static double bell(double x){return exp(-x*x);}
    static int c(int rgb,double op){return rgb|((int)(sat(op)*255)<<24);}
    public static void dot(int i,V p,int rgb,double a,double x,double y,double angle){
        if(sheet!=null&&a>.005&&x>.0001&&y>.0001)sheet.dot(i,rgb,sat(a),p.x,p.y,p.z,x,y,angle);
    }
    public static void gas(V p,int rgb,double rad,double op){dot(1,p,rgb,op,rad,rad,0);}
    public static void spark(V p,int rgb,double rad,double op,double angle){
        gas(p,rgb,rad*1.17,op*.43);
        dot(2,p,rgb,op,rad,rad*1.3,angle);
        dot(3,p,WHITE,op,rad*.091,rad*.091,0);
    }
    public static void sun(V p,double size,double t,boolean mag,double a){
        int h=mag?ROSE:SUN;
        gas(p,mag?VIOLET:FLAME,size*4.9,.45*a);gas(p,h,size*2.9,a);
        gas(p,WHITE,size*1.8,a);gas(p,WHITE,size,a);
        dot(2,p,mag?LILAC:PEARL,a,size*4.3,size*2.6,.33+t*.019);
        dot(2,p,WHITE,a,size*6,size*1.25,-.08);
        dot(1,p,h,.37*a,size*7.5,size*.155,-.08);
    }
    private static final double[] xyz=new double[12];
    private static final int[] rgba=new int[4];
    static void put(int i,V p){xyz[i]=p.x;xyz[i+1]=p.y;xyz[i+2]=p.z;}
    static void segment(Sink f,V a,V b,V u,V v,int ca,int cb){
        put(0,a.sub(u));put(3,a.add(u,1));put(6,b.add(v,1));put(9,b.sub(v));
        rgba[0]=rgba[1]=ca;rgba[2]=rgba[3]=cb;f.quad(xyz,rgba);
    }
    /** The envelope fades to zero offset at both authoritative endpoints. */
    static V flow(V p,V d,V x,V y,double length,double w,double t,double k,int j,boolean mag){
        double env=sin(PI*k),q=k*(mag?13:6.9)-t*(mag?.23:.34);
        double a=q*.76+j*2.4+.42*sin(q+1.6*j);
        V core=p.add(d,k*length).add(x,w*env*(mag?.25:.84)*cos(q*.7)).add(y,w*env*(mag?.38:1.04)*sin(q));
        if(j==0)return core;
        return core.add(circ(x,y,a),w*env*(.48+.38*j)*(mag?.86:1.08)*(.83+.29*sin(q+2.7*j)));
    }
    public static void beam(Sink f,V p,V end,double width,double t,double life,int seed,boolean mag){
        if(t<0||t>=life)return;
        double len=end.sub(p).len();if(len<.002)return;
        V d=end.sub(p).unit(),x=d.side(),y=d.cross(x);
        // it thins over its last moments: the magnetic beam burns whole until the few ticks before its explosion, however long it fires
        double thin=mag?min(life*.45,6):life*.45,fade=1-ease((t-(life-thin))/thin),w=min(len*.19,width*(mag?1.:.78))*(.45+.55*fade);
        int warm=mag?ROSE:SUN,rim=mag?VIOLET:FLAME,cool=mag?BLUE:SKY,inner=mag?LILAC:PEARL;
        int n=(int)(max(30,min(106,25+len*1.85))*(.7+detail*.3));
        for(int j=6;j>=-2;j--){
            int lane=max(0,j),col=j>0?(j%3==0?cool:j%3==1?inner:warm):j==0?rim:j==-1?warm:WHITE;
            V last=p,side=x.mul(0);int lc=0;
            for(int i=0;i<=n;i++){
                double k=i/(double)n,e=sin(k*PI),q=k*17-t*1.56;
                V here=flow(p,d,x,y,len,w,t,k,lane,mag);
                // The rim, warm and white ribbons share one centre line: each inner one is drawn a hair nearer the camera
                // (scaled toward it, so it lands on the same pixels) so the sorted, depth-written glow pass never ties them.
                if(j<0)here=here.mul(1-.006*-j);
                double lobe=.29+.43*pow(.5+.5*cos(q+lane*1.87),2)+.18*e;
                double grow=mag?.17+.83*ease(k*5):.53+.47*sqrt(max(0,e));
                double s=w*grow*(lane>0?(.028+.069*lobe)*pow(max(0,e),.61):
                    (j==0?1.26:j==-1?.84:.46)*(.64+.49*lobe+.23*sin(k*9-t*.7)));
                V u=here.cross(d).unit().mul(s);
                int color=c(col,fade*(lane>0?.25+.62*lobe:j==0?.23:j==-1?.75:1));
                if(i!=0)segment(f,last,here,side,u,lc,color);
                last=here;side=u;lc=color;
            }
        }
        if(sheet==null)return;
        int m=(int)((mag?521:width<.4?82:234)*detail);
        for(int pass=0;pass<3;pass++)for(int i=0;i<m;i++){
            int s=seed+937*i+pass*195311;
            double k=frac(r(s)+t*(.024+.054*r(s+1))),a=r(s+2)*TAU+t*.24+k*5;
            double e=sin(PI*k),q=.41+.59*pow(.5+.5*sin(k*19-t*1.48),2);
            double grow=(mag?.17+.83*ease(k*5):.58+.42*e),b=w*grow;
            V core=flow(p,d,x,y,len,w,t,k,0,mag);
            V radial=circ(x,y,a);
            double off=(pass==0?.38+1.07*r(s+3):pass==1?.46*r(s+3):.59+pow(r(s+3),2)*4.65)*q;
            V pos=core.add(radial,b*off);
            double opacity=fade*min(1,e*6),sz=b*(.47+.65*r(s+5))*(.58+.64*q);
            if(pass==0)gas(pos,i%4==0?cool:rim,sz*2.25,opacity*(mag?.29:.21));
            else if(pass==1)gas(pos,i%3==0?WHITE:i%3==1?warm:inner,sz*1.38,opacity*.62);
            else{
                int col=i%5==1?cool:i%3==0?warm:inner;
                double rad=(.026+.105*r(s+6))*sqrt(b);
                if(i%9==0)spark(pos,col,rad*4,opacity,a);
                else{
                    gas(pos,col,rad*2.9,opacity*.75);
                    dot(3,pos,col,opacity,rad*.39,rad*.39,0);
                    if(i%4==0)segment(f,pos,pos.add(d,-min(k*len,sz*1.76)),pos.cross(d).unit().mul(rad*.28),x.mul(0),c(col,opacity),0);
                }
            }
        }
        sun(p,w*(mag?.61:1.06),t,mag,fade);
        sun(end,w*(mag?1.6:1.2),t,mag,fade);
    }
    /** Separate propagation times for the shock, the rolling corona and the late sparks. */
    public static void blast(Sink f,V p,double radius,double t,double life,int seed,boolean mag){
        if(t<0||t>=life||radius<=0)return;
        int hot=mag?ROSE:SUN,edge=mag?VIOLET:FLAME,cold=mag?BLUE:SKY,core=mag?LILAC:PEARL;
        double age=t/life,expansion=1-exp(-t*.33-.045),fade=1-ease((age-.11)/.89);
        double R=radius*expansion;
        double shock=1-ease((t-1)/14);
        if(t<15){
            for(int i=0;i<32*detail;i++){
                int s=i*43+seed;V d=sphere(s);
                double l=R*(.75+1.44*r(s+3)),u=pow(sat(t/15),.62);
                V a=p.add(d,l*(.14+.79*u)),b=p.add(d,l*(.81+.4*u));
                segment(f,a,b,d.cross(p).unit().mul(radius*(.006+.04*r(s+11))*shock),d.mul(0),c(i%4==1?cold:core,shock*.92),c(hot,0));
            }
        }
        if(sheet==null)return;
        int clouds=(int)(detail*(radius>3?365:88));
        for(int pass=0;pass<3;pass++)for(int i=0;i<clouds;i++){
            int s=i*397+seed,cluster=seed+(i%29)*113;
            V d=sphere(cluster).add(sphere(s+6),.42).unit();
            double q=r(s+4),lifeK=sat((age-.08*q)*1.12),a=1-ease((lifeK-.19)/.81);
            double billow=.76+.25*r(cluster+2)+.09*sin(t*.27+q*4);
            double dist=R*billow*(.59+.42*q)*(pass==0?1.15:pass==1?.88:.51);
            V at=p.add(d,dist).add(Y,R*(.11+.78*lifeK*lifeK)*(1+q));
            double rad=R*(.28+.47*r(s+11))*(1-.59*lifeK)*(.85+.24*cos(7*lifeK+q*4));
            if(pass==0)gas(at,i%4==1?cold:edge,rad*1.71,.38*fade*fade*a);
            if(pass==1)gas(at,q<.26?edge:hot,rad*1.43,.52*fade*fade*fade*a);
            if(pass==2)gas(at,q<.33?core:WHITE,rad*1.44,.57*fade*fade*fade*a*a);
        }
        if(shock>.01){
            for(int i=0;i<210*detail;i++){
                int s=seed+i*537;V d=circ(X,Z,TAU*r(s));
                V at=p.add(d,R*(1.16+.93*(1-shock)+.21*r(s+5))).add(Y,R*(.025+r(s+1)*.056));
                gas(at,i%3==0?core:hot,R*(.18+.31*r(s+3)),shock*.71);
            }
        }
        sun(p.add(Y,R*.21),radius*(.18+.55*exp(-t*.48))*fade,t,mag,fade);
        int count=(int)((radius>3?1390:215)*detail);
        for(int i=0;i<count;i++){
            int s=seed+i*91;
            double q=r(s+3),time=max(0,t-q*3.4),l=sat(time/(life*(.83+.24*r(s+5))));
            if(time==0||l>=1)continue;
            double a=1-ease((l-.23)/.77),reach=radius*(.79+1.63*pow(r(s+4),2))*(1-exp(-time*(.095+q*.17)));
            V d=sphere(s);V at=p.add(d,reach).add(Y,radius*(.28*sin(l*PI)-.62*l*l));
            double sz=radius*(.006+.026*r(s+7))*a*(1+.45*cos(i+t*.47));
            int hue=i%9==0?cold:i%4==0?hot:core;
            if(i%11==0)spark(at,hue,sz*5.6,a,i+t*.02);
            else {gas(at,hue,sz*3.6,a*.63);dot(3,at,hue,a,sz*.59,sz*.59,0);}
        }
    }

    /** Captured motes accelerate into the focal point. */
    public static void gather(V p,V axis,double radius,double t,int seed,boolean mag){
        if(radius<=0||sheet==null)return;
        V d=axis.unit(),x=d.side(),y=d.cross(x);
        sun(p,radius*1.14,t,mag,1);
        for(int i=0;i<detail*(mag?178:75);i++){
            int s=seed+111*i;
            double q=frac(r(s)+t*(.033+.042*r(s+1))),k=1-q*q,a=TAU*(i%3)/3+4.4*k+.13*t+r(s+2)*.75;
            V at=p.add(circ(x,y,a),radius*(.37+k*(1+3.1*r(s+4)))).add(d,radius*k*(r(s+3)-.44)*4);
            int color=i%3==0?(mag?BLUE:SKY):i%2==0?(mag?ROSE:SUN):WHITE;
            double rad=radius*(.031+.105*r(s+5)),op=sin(q*PI);
            if(i%10==0)spark(at,color,rad*3.1,op,a);
            else {gas(at,color,rad*3,op*.7);dot(3,at,color,op,rad*.56,rad*.56,0);}
        }
    }
    public static void wake(V p,V axis,double width,double length,double t,int seed,boolean mag,int count){
        if(sheet==null)return;
        V d=axis.unit(),x=d.side(),y=d.cross(x);
        for(int i=0;i<count*detail;i++){
            int s=seed+317*i;double u=frac(r(s)+t*(.09+.035*r(s+1))),a=i*2.4+3*u+.19*t;
            V at=p.add(d,-u*length).add(circ(x,y,a),width*(.36+1.9*r(s+2))*sqrt(u));
            double sz=width*(.065+r(s+3)*.14);
            int color=i%3==1?(mag?VIOLET:FLAME):i%4==0?WHITE:mag?LILAC:PEARL;
            gas(at,color,sz*3,(1-u)*.74);
            if(i%7==0)spark(at,color,sz*2,1-u,a);
            else dot(3,at,color,1-u,sz*.5,sz*.5,0);
        }
    }
    public static void field(V p,double radius,double t,double opacity,int seed){
        if(sheet==null)return;
        for(int i=0;i<detail*236;i++){
            int s=seed+i*112;double u=frac(r(s)+t*(.023+.024*r(s+3))),a=i*2.4+t*.06+u;
            double dist=radius*(i%3==0?.93+.1*r(s+6):sqrt(r(s+4)));
            V at=p.add(circ(X,Z,a),dist).add(Y,u*u*(1+1.22*r(s+2)));
            int color=i%4==1?BLUE:i%3==0?LILAC:ROSE;
            double alpha=opacity*(1-u),w=.04+r(s+7)*.09;
            gas(at,color,w*5.7,alpha*.52);dot(3,at,color,alpha,w*.35,w*.35,0);
            if(i%11==0)spark(at,color,w*3,alpha,a);
        }
    }
}
