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
package com.hexhaki.piece.pika;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.FireMesh.Sink;
import static java.lang.Math.*;
import com.hexhaki.piece.radiance.Prism;

/**
 * Client geometry for the Light fruit. Inputs are camera-relative doubles in blocks.
 * Time is the original local effect age in ticks. No simulation or random state is stored.
 * Each moving core is attached to a position already supplied by PikaFx.
 */
public final class SolarArt {
    private SolarArt() {}
    private static final int WHITE=0xFFFFFB, ICE=0xD4FFFC, LEMON=0xFFF588, GOLD=0xFFCA24,
        AMBER=0xFF820F, COPPER=0xEC520D;
    private static final double TAU=2*PI;
    private record P(double x,double y,double z) {
        P add(P d,double a){return new P(x+a*d.x,y+a*d.y,z+a*d.z);}
        P sub(P d){return add(d,-1);}
        P mul(double r){return new P(x*r,y*r,z*r);}
        P cross(P d){return new P(y*d.z-z*d.y,z*d.x-x*d.z,x*d.y-y*d.x);}
        double norm(){return sqrt(x*x+y*y+z*z);}
        P unit(){double r=norm();return r<1e-8?Z:mul(1/r);}
        P right(){return (abs(y)>.975?X:Y).cross(this).unit();}
    }
    private static final P X=new P(1,0,0),Y=new P(0,1,0),Z=new P(0,0,1);
    private static double sat(double v){return min(1,max(0,v));}
    private static double ease(double v){v=sat(v);return v*v*(3-2*v);}
    private static double out(double v){return 1-pow(1-sat(v),3);}
    private static double frac(double v){return v-floor(v);}
    private static double r(int s,int i){return FireMesh.rand(s,i);}
    private static int n(int full,int low){return low+(int)round((full-low)*sat(FireMesh.quality));}
    private static int c(int rgb,double a){return FireMesh.argb(a,rgb);}
    private static P angle(P u,P v,double t){return u.mul(cos(t)).add(v,sin(t));}
    private static void quad(Sink f,P a,P b,P d,P e,int ca,int cb,int cd,int ce){
        FireMesh.quad(f,a.x,a.y,a.z,ca,b.x,b.y,b.z,cb,d.x,d.y,d.z,cd,e.x,e.y,e.z,ce);
    }
    private static P vec(double[] p,int i){return new P(p[i*3],p[i*3+1],p[i*3+2]);}

    // Two halves share a luminous ridge. Their outer vertices disappear into the scene.
    private static void line(Sink f,P a,P b,double w0,double w1,int color,double a0,double a1){
        if(max(a0,a1)<.008||max(w0,w1)<.00015)return;
        P d=b.sub(a);if(d.norm()<.0001)return;
        P v=d.cross(a);
        v=v.norm()<1e-6?d.unit().right():v.unit();
        int A=c(color,a0),B=c(color,a1);
        quad(f,a,b,b.add(v,w1),a.add(v,w0),A,B,color,color);
        quad(f,b,a,a.add(v,-w0),b.add(v,-w1),B,A,color,color);
    }
    private static void wire(Sink f,P a,P b,double w,double w1,double strength,double end){
        line(f,a,b,w*3.4,w1*3.4,AMBER,strength*.32,end*.32);
        line(f,a,b,w*1.52,w1*1.52,GOLD,strength,end);
        line(f,a,b,w*.59,w1*.59,WHITE,strength,end);
    }
    private static void disc(Sink f,P p,double radius,int colour,double alpha){
        if(alpha<.008||radius<.0005)return;
        P d=p.unit(),u=d.right(),v=d.cross(u);int N=n(14,8);
        P last=p.add(u,radius);
        for(int i=1;i<=N;i++){
            P q=p.add(angle(u,v,i*TAU/N),radius);
            quad(f,p,last,q,p,c(colour,alpha),colour,colour,c(colour,alpha));
            last=q;
        }
    }
    private static void iris(Sink f,P p,P axis,double rad,double width,double start,double arc,int colour,double opacity){
        if(rad<.001||width<.0001||opacity<.012)return;
        P d=axis.unit(),u=d.right(),v=d.cross(u);
        int N=max(4,(int)(n(36,18)*abs(arc)/TAU));
        P q=angle(u,v,start);
        for(int j=0;j<N;j++){
            double t=(j+1.)/N;
            P b=angle(u,v,start+t*arc);
            double a0=opacity,a1=opacity;
            if(abs(arc)<TAU-.001){a0*=sin(PI*j/N);a1*=sin(PI*t);}
            P l=p.add(q,rad),h=p.add(b,rad);
            quad(f,l,h,h.add(b,-width),l.add(q,-width),c(colour,a0),c(colour,a1),colour,colour);
            quad(f,h,l,l.add(q,width*.23),h.add(b,width*.23),c(LEMON,a1*.86),c(LEMON,a0*.86),LEMON,LEMON);
            q=b;
        }
    }
    private static void glint(Sink f,P p,double size,double rot,double a){
        if(size<.003||a<.01)return;
        double s=min(size,max(.065,p.norm()*.64));P d=p.unit(),u=d.right(),v=d.cross(u);
        disc(f,p,s*.75,AMBER,.35*a);
        disc(f,p,s*.30,GOLD,.88*a);
        for(int i=0;i<8;i++){
            P e=angle(u,v,rot+PI*i/4);
            double w=(i%2==1?.042:.088)*s;
            double len=s*(i%2==1?.26:i%4==0?1:.77);
            line(f,p,p.add(e,len*1.14),w*2,0,GOLD,.84*a,.03*a);
            line(f,p,p.add(e,len),w,.001,WHITE,a,.42*a);
        }
        disc(f,p,s*.142,WHITE,a);
    }
    // A pointed lozenge with two differently lit faces.
    private static void facet(Sink f,P p,P travel,double len,double w,int colour,double a){
        if(a<.018||w<=0||len<=0)return;
        P across=travel.cross(p).unit();
        P head=p.add(travel,len*.42),tail=p.add(travel,-len*.58);
        quad(f,tail,p.add(across,w),head,p,c(AMBER,.12*a),c(colour,.65*a),c(WHITE,a),c(LEMON,a));
        quad(f,head,p.add(across,-w),tail,p,c(WHITE,a),c(WHITE,.88*a),c(colour,.13*a),c(WHITE,a));
    }
    private static void shatter(Sink f,P p,double reach,double age,double time,int seed,int count,double strength){
        double t=sat(age/time);if(age<0||t>=1)return;
        int N=n(count,max(3,count/3));
        for(int i=0;i<N;i++){
            double b=TAU*r(seed,i+34),h=r(seed,i+77)*1.62-.63;
            double s=sqrt(max(0,1-h*h));P d=new P(s*cos(b),h,s*sin(b));
            double k=sat((t-r(seed,i+81)*.13)*1.18);if(k<=0||k>=1)continue;
            double m=r(seed,i+103),dist=reach*(.32+.77*m)*out(k);
            P tip=p.add(d,dist).add(Y,-.16*reach*k*k);
            double life=strength*(1-ease(k));
            facet(f,tip,d,reach*(.035+.19*m)*(1-k),reach*(.006+.012*m),i%4==0?ICE:GOLD,life);
            if(i%4==0&&k<.65)line(f,tip,tip.add(d,-min(dist,reach*.41*(1-k))),reach*.008,0,LEMON,life,0);
        }
    }
    private static void orbit(Sink f,P p,double size,double age,int seed,int amount){
        P d=p.unit(),u=d.right(),v=d.cross(u);
        for(int i=0;i<n(amount,3);i++){
            double t=frac(age*.067+r(seed,i+4)),b=i*2.39996+age*.061+t*.72;
            P dir=angle(u,v,b).add(d,.73-r(seed,i+8)*1.46).unit();
            P at=p.add(dir,size*(.21+1.26*(1-t)*(1-t)));
            facet(f,at,dir.mul(-1),size*(.115+.22*(1-t)),size*.024,i%3==0?ICE:LEMON,sin(PI*t));
        }
    }
    private static void focus(Sink f,P p,double age,double charge,int seed,double scale){
        double t=sat(charge),b=age*.08;
        double size=scale*(.29+.48*t+.039*sin(age*.61));
        Prism.gather(pt(p),pt(p),size*.43,age,seed,false);
        orbit(f,p,size,age,seed,14);
        iris(f,p,p,.47*size,size*.041,b,TAU,GOLD,.8);
        for(int i=0;i<3;i++)iris(f,p,p,(.67+.067*i)*size,size*.069,i*TAU/3-b,1.63,i==1?ICE:LEMON,.94);
        glint(f,p,size*1.32,.19+.16*sin(b),.98);
        if(t>.80)iris(f,p,p,(1+frac(age*.085))*.77*size,.036*size,0,TAU,LEMON,(1-frac(age*.085))*ease((t-.8)*5));
    }
    public static void charge(Sink f,double x,double y,double z,double age,double charge,int seed){
        P p=new P(x,y,z);focus(f,p,age,charge,seed,min(1,p.norm()*.56));
    }
    public static void palm(Sink f,double x,double y,double z,double age,int seed){
        P p=new P(x,y,z);double q=frac((age-1)/5.);
        double s=(.37+.20*(1-q))*ease((age+1)/5)*min(1,p.norm()*.65);
        iris(f,p,p,s*(.42+.45*q),s*.073,.16*q,TAU,GOLD,1-q);
        Prism.sun(pt(p),s*.58,age,false,1);
        glint(f,p,s,.38+sin(age*.1)*.14,.91);
    }
    public static void ankle(Sink f,double x,double y,double z,double age,double charge,int seed){
        P p=new P(x,y,z);double s=.42+.47*charge;
        for(int j=0;j<3;j++){
            double u=frac(age*.057+j/3.);
            iris(f,p.add(Y,.62*u-.22),new P(.03,.98,.18),s*(1.17-.67*u),.106*s,age*.17+2*j,4.87,j==1?WHITE:GOLD,.94*sin(PI*u));
        }
        Prism.gather(pt(p),pt(Y),s*.39,age,seed,false);
        orbit(f,p,s,age,seed,12);
        glint(f,p,s*.93,.24,.87);
    }
    public static void mirror(Sink f,double x,double y,double z,double dx,double dy,double dz,double age,int seed){
        P p=new P(x,y,z),d=new P(dx,dy,dz);double k=out(age/4)*(1-ease((age-5)/3));
        iris(f,p,d,.89*k,.13*k,0,TAU,LEMON,k);
        glint(f,p,k,.4,k);
    }
    private static Prism.V pt(P p){return new Prism.V(p.x,p.y,p.z);}
    private static void shaft(Sink f,P a,P b,double width,double age,double life,int seed,boolean thin){
        Prism.beam(f,pt(a),pt(b),width*(thin?1.42:.93),age,life,seed,false);
    }
    public static void laser(Sink f,double x,double y,double z,double bx,double by,double bz,double width,double age,int seed){
        shaft(f,new P(x,y,z),new P(bx,by,bz),width,age,6,seed,true);
    }
    public static void beam(Sink f,double x,double y,double z,double bx,double by,double bz,double width,double age,int seed){
        shaft(f,new P(x,y,z),new P(bx,by,bz),width,age,12,seed,false);
    }
    // The impact originates on BURST, never at the predictive beam endpoint.
    public static void burst(Sink f,double x,double y,double z,double radius,double age,int seed){
        Prism.blast(f,new Prism.V(x,y,z),radius,age,LightArt.burstLife(radius),seed,false);
    }
    public static void bullet(Sink f,double x,double y,double z,double vx,double vy,double vz,double size,double age,int seed){
        if(age<0)return;
        P p=new P(x,y,z),vel=new P(vx,vy,vz),d=vel.unit(),u=d.right(),v=d.cross(u);
        double len=min(11.7*size,vel.norm()*age);
        for(int j=0;j<3;j++){
            P last=p;double w0=0;
            for(int i=1;i<=16;i++){
                double k=i/16.,phi=seed*2.39+age*.25+k*3.1+j*2.09;
                P at=p.add(d,-len*k).add(angle(u,v,phi),size*(.37+j*.57)*sin(PI*k));
                double w=(j==0?.33:.079)*size*pow(1-k,.81);
                if(j==0)wire(f,last,at,w0,w,1.05-k,1-k);
                else line(f,last,at,w0,w,j==1?ICE:LEMON,1.05-k,1-k);
                last=at;w0=w;
            }
        }
        Prism.sun(pt(p),.61*size,age,false,1);
        Prism.wake(pt(p),pt(d),size*.79,len,age,seed,false,83);
    }
    public static void beadHit(Sink f,double x,double y,double z,double size,double age,int seed){
        if(age<0||age>8)return;
        P p=new P(x,y,z);double a=1-ease(age/8);
        Prism.blast(f,pt(p),size*.86,age,8,seed,false);
        iris(f,p,Y,size*(.15+.71*out(age/7)),size*.069,0,TAU,LEMON,a);
        glint(f,p,size*.76,.16+.1*age,a);shatter(f,p,size*.91,age,8,seed,11,1);
    }
    public static void dodge(Sink f,double x,double y,double z,double size,double age,int seed){
        if(age<0||age>9)return;
        P p=new P(x,y,z),u=p.unit().right();double t=age/9,h=sin(PI*t);
        for(int j=0;j<n(23,11);j++){
            double k=r(seed,j)-.5,split=k<0?-1:1;
            P q=p.add(Y,r(seed,99+j)*1.62-.82).add(u,k*.52+h*split*(.23+.6*abs(k)));
            double len=.13+.39*h*r(seed,66+j);
            wire(f,q,q.add(u,split*len),.035,.001,h,h*.49);
            Prism.spark(pt(q),j%3==0?ICE:LEMON,len*.69,h,k);
            facet(f,q,u,len*.55,.034,LEMON,h);
        }
        glint(f,p,(.92-.44*h)*size,.31+.45*t,(1-t)*.65+.43*ease((t-.6)*3)*(1-ease((t-.9)*10)));
    }
    public static void kick(Sink f,double x,double y,double z,double dx,double dy,double dz,double size,double t,int seed){
        if(t<0||t>=15)return;
        P p=new P(x,y,z),d=new P(dx,dy,dz).unit(),u=d.right(),v=d.cross(u);
        double impulse=1-exp(-1.35*(t+.085)),fade=1-ease((t-.8)/13.9);
        double h=1-ease(t/5),s=size*(.35+.65*impulse);
        Prism.sun(pt(p),s*(.13+.30*h),t,false,fade);
        // Heel arc sweeps up into the contact point. A second arc trails by half a tick.
        for(int i=0;i<2;i++){
            double q=out((t+.58-.43*i)/1.82);
            sweep(f,p.add(d,-1.34).add(v,.14),d,v,u,1.42-.16*i,-1.68,2.52*q,h,.58-.33*i,false);
        }
        for(int i=0;i<n(176,63);i++){
            double q=r(seed,i+39),b=i*2.39996,u1=sat(t/(6.6+7.7*q)),speed=1-pow(1-u1,3);
            P side=angle(u,v,b);
            P way=d.mul(i%6==0?-.42:1.04+q).add(side,.33+1.26*r(seed,i+9)).unit();
            double len=size*(.41+2.35*r(seed,i+67)),k=1-ease(u1),rad=size*(.012+.023*r(seed,i+21));
            P head=p.add(way,len*speed).add(Y,-1.2*u1*u1);
            P tail=head.add(way,-min(speed*len,(.04+.72*h)*len));
            if(i%2==0)line(f,head,tail,rad*1.52,0,i%5==0?ICE:LEMON,k,0);
            Prism.gas(pt(head),i%4==0?ICE:GOLD,rad*3.6,k*.69);
            if(i%9==0)Prism.spark(pt(head),WHITE,rad*5,k,b);
            else Prism.dot(3,pt(head),LEMON,k,rad*.48,rad*.48,0);
        }
        // Disc of compressed air travels downrange and breaks into motes.
        for(int i=0;i<n(135,51);i++){
            double q=r(seed,i+191),b=i*2.39996;
            P at=p.add(d,(q-.5)*.51+t*.34).add(angle(u,v,b),s*(.54+.14*q+.071*t));
            Prism.gas(pt(at),i%4==0?GOLD:WHITE,(.21+.53*q)*s*.41,fade*(.13+.25*h));
        }
    }
    public static void impact(Sink f,double x,double y,double z,double size,double age,int seed){
        if(age<0||age>=9)return;
        P p=new P(x,y,z);double h=out(age/8),a=1-ease(age/9);
        Prism.sun(pt(p),size*.31,age,false,a);
        glint(f,p,size*(.65+.41*h),.37-.17*h,a);
        for(int i=0;i<2;i++)iris(f,p,p,size*(.15+h*(.53+.19*i)),size*.13*(1-.63*h),PI*i+.8*h,2.88,i==0?LEMON:WHITE,a);
        shatter(f,p,size*1.22,age,9,seed,25,1);
    }
    public static void reflect(Sink f,double x,double y,double z,double nx,double ny,double nz,double size,double age,int seed){
        if(age<0||age>=10)return;
        P axis=new P(nx,ny,nz).unit(),p=new P(x,y,z).add(axis,.045);
        double t=age/10,k=out(t),a=1-ease(t);
        for(int j=0;j<2;j++)iris(f,p.add(axis,.19*j*k),axis,(.22+1.31*k)*size*(1-.24*j),size*.14*(1-t),0,TAU,j==0?GOLD:ICE,a);
        P u=axis.right(),v=axis.cross(u);
        for(int i=0;i<n(20,8);i++){
            P way=angle(u,v,i*2.4).add(axis,.3+.81*r(seed,i)).unit();
            P tip=p.add(way,size*k*(.76+1.03*r(seed,43+i)));
            facet(f,tip,way,.64*(1-t),.047,i%3==0?ICE:LEMON,a);
        }
        glint(f,p.add(axis,.06),1.72*size,.27-t*.41,a);
    }
    public static void flare(Sink f,double x,double y,double z,double size,double age,int seed){
        if(age<0||age>=10)return;
        P p=new P(x,y,z);double t=age/10,h=out(t),a=1-ease(t);
        iris(f,p,p,size*h,size*.075,0,TAU,GOLD,a);
        glint(f,p,size*1.4,.22+.38*t,a);
        for(int i=0;i<n(14,5);i++){
            double angle=i*2.4;
            P q=p.add(new P(cos(angle),0,sin(angle)),size*(.15+.5*h)*(.51+.45*r(seed,i)));
            line(f,q.add(Y,-.66),q.add(Y,.41+1.39*r(seed,17+i)),size*.045,.002,i%2==0?WHITE:GOLD,a,0);
        }
    }
    public static void path(Sink f,double ax,double ay,double az,double bx,double by,double bz,double age,int seed){
        if(age<0||age>=8)return;
        shaft(f,new P(ax,ay,az),new P(bx,by,bz),.36,age,8,seed,true);
    }
    public static void head(Sink f,double x,double y,double z,double dx,double dy,double dz,double age,int seed){
        P p=new P(x,y,z),d=new P(dx,dy,dz).unit();
        Prism.sun(pt(p),.69,age,false,1);
        Prism.wake(pt(p),pt(d),.72,4.7,age,seed,false,122);
        glint(f,p,1.24,.45+.26*sin(age*.43),1);
    }
    // Cubic interpolation only between consecutive samples, with tangents clamped at discontinuities.
    private static P sample(double[] points,int count,double t){
        double u=sat(t)*(count-1);int i=min((int)u,count-2);u-=i;
        P a=vec(points,i),b=vec(points,i+1),prev=vec(points,max(0,i-1)),next=vec(points,min(count-1,i+2));
        if(prev.sub(a).norm()>32)prev=a;
        if(next.sub(b).norm()>32)next=b;
        return a.add(b.sub(a),ease(u)).add(b.sub(prev),.5*u*(1-u)*(1-u)).add(next.sub(a),-.5*u*u*(1-u));
    }
    private static void stream(Sink f,double[] points,int count,double width,double alpha,boolean travel){
        if(count<2||alpha<=0)return;
        for(int k=1;k<count;k++)if(vec(points,k).sub(vec(points,k-1)).norm()>32){count=k;break;}
        if(count<2)return;
        P start=vec(points,0),d=start.sub(vec(points,count-1)).unit(),u=d.right(),v=d.cross(u);
        int N=(count-1)*n(7,4);
        for(int j=0;j<6;j++){
            P last=start;double before=0;
            for(int i=0;i<=N;i++){
                double k=i/(double)N,fade=1-k,s=sin(PI*k),phi=j*2.4-k*(5.2+.49*j);
                double w=width*(j==0?.49:.114)*(1+.36*sin(13*k+j))*pow(fade,.72);
                P at=sample(points,count,k).add(angle(u,v,phi),s*width*(.23+.46*j)*(.74+.32*sin(k*7)));
                if(i!=0){
                    if(j==0)wire(f,last,at,before,w,alpha*(fade+1./N),alpha*fade);
                    else line(f,last,at,before,w,j%3==0?ICE:j%2==0?LEMON:WHITE,alpha*(fade+1./N),alpha*fade);
                }
                if(j==0){
                    Prism.gas(pt(at),GOLD,w*3.6,alpha*fade*.53);
                    for(int l=0;l<3;l++){
                        int seed=3*i+l;P spark=at.add(angle(u,v,seed*2.4),width*r(88,seed)*2.1);
                        double size=width*(.024+.076*r(31,seed));
                        if(seed%8==0)Prism.spark(pt(spark),LEMON,size*3,alpha*fade,phi);
                        else Prism.dot(3,pt(spark),seed%3==0?ICE:LEMON,alpha*fade,size*.46,size*.46,0);
                    }
                }
                last=at;before=w;
            }
        }
        if(!travel)Prism.sun(pt(start),width*.56,0,false,alpha);
    }
    public static void ribbon(Sink f,double[] p,int count,double w,double a){stream(f,p,count,w,a,true);}
    public static void trail(Sink f,double[] p,int count,double w,double a){stream(f,p,count,w,a,false);}
    public static void rush(Sink f,double dx,double dy,double dz,double age,int seed){
        P d=new P(dx,dy,dz).unit(),u=d.right(),v=d.cross(u);
        for(int i=0;i<n(24,7);i++){
            double h=frac(age*.082+r(seed,i)),b=2.4*i;
            P q=angle(u,v,b).mul(.96+.44*r(seed,i+8));
            // Keep the centre of the first-person view clear.
            P p=q.add(d,.53+1.47*(1-h));
            line(f,p,p.add(d,.84),.014,0,i%3==0?ICE:LEMON,.47*sin(PI*h),0);
        }
    }
    private static void sweep(Sink f,P center,P u,P v,P axis,double radius,double start,double arc,double fade,double body,boolean wave){
        int steps=wave?n(35,19):n(25,12);
        P prev=null,in=null,out=null,upper=null,lower=null;double prevAlpha=0;
        for(int i=0;i<=steps;i++){
            double t=(double)i/steps,s=max(0,sin(PI*t)),power=sqrt(s);
            P d=angle(u,v,start+arc*t);
            P head=center.add(d,radius);
            P inner=head.add(d,-body*power),edge=head.add(d,body*.21*power);
            P high=head.add(axis,body*.30*power),low=head.add(axis,-body*.30*power);
            double a=fade*min(1,power*1.52);
            if(i!=0){
                quad(f,prev,head,inner,in,c(GOLD,prevAlpha),c(GOLD,a),AMBER,AMBER);
                quad(f,prev,head,edge,out,c(WHITE,prevAlpha),c(WHITE,a),GOLD,GOLD);
                quad(f,prev,head,high,upper,c(WHITE,prevAlpha),c(WHITE,a),LEMON,LEMON);
                quad(f,head,prev,lower,low,c(WHITE,a),c(WHITE,prevAlpha),LEMON,LEMON);
                line(f,prev,head,body*.099,body*.099,WHITE,prevAlpha,a);
                if(wave&&i%3==0)line(f,inner,inner.add(v,-body*(.7+1.6*sin(i)*sin(i))),.047*body,0,LEMON,a,0);
            }
            if(wave||i%2==0){
                Prism.gas(pt(head),GOLD,body*.87,a*.45);
                if(i%5==1)Prism.spark(pt(head),WHITE,body*.38,a,i*.33);
            }
            prev=head;in=inner;out=edge;upper=high;lower=low;prevAlpha=a;
        }
    }
    public static void wave(Sink f,double x,double y,double z,double wx,double wz,double width,double fade){
        if(fade<=0)return;
        P p=new P(x,y,z),d=new P(wx,0,wz).unit(),side=Y.cross(d);
        double a=ease(fade*3.1),w=width*(.23+.065*fade);
        // Vertex of the horizontal crescent is always the server wave position.
        sweep(f,p.add(d,-width),side,d,Y,width,PI/2-1.23,2.46,a,w,true);
        sweep(f,p.add(d,-width-w*.79),side,d,Y,width,PI/2-1.07,2.14,a*.58,w*.33,false);
        for(int i=-1;i<=1;i+=2){
            P h=p.add(side,i*width*.76).add(d,-.36*width);
            glint(f,h,w*.64,i*.27,a*.75);
        }
    }
    public static void slash(Sink f,double x,double y,double z,double ax,double ay,double az,double radius,double start,double arc,double age){
        if(age<0||age>=6)return;
        P p=new P(x,y,z),d=new P(ax,ay,az).unit();
        P u=d.cross(abs(d.y)<.9?Y:X).unit(),v=d.cross(u);
        double a=1-ease(age/6),open=out((age+.16)/2.1),rad=radius*(.94+.08*out(age/4));
        sweep(f,p,u,v,d,rad,start,arc*open,a,radius*(.11+.17*a),false);
        if(radius>1.99)sweep(f,p.add(d,.13),u,v,d,rad*.86,start,arc*open*.92,a*.84,radius*.093,false);
        glint(f,p.add(angle(u,v,start+arc*open),rad),radius*.29,.37,a);
    }
    /** Blade-local frame. Share the existing grip, guard, edge and tip with both player render passes and the clones. */
    public static void blade(Sink f,double length,double width,double shimmer){
        // A four-sided, hollow-ground section with a bright spine and contrasting bevels.
        double w=width*2.35;
        double[] k={0,.052,.135,.21,.76,.874,.954,1};
        double[] breadth={.66,1.18,.88,.93,.76,.68,.39,.002};
        int[] color={0xb05a10,0xffcf39,0xfff9af,0xffffff,0xefffff,0xffed81,0xd58418};
        double[] z={-1,-.82,-.57,-.18,.18,.57,.82,1};
        double[] x={0,.16,.28,.48,.48,.28,.16,0};
        for(int face:new int[]{-1,1}){
            for(int j=0;j<7;j++){
                double a=w*breadth[j],b=w*breadth[j+1];
                for(int l=0;l<7;l++){
                    int m=face>0?l:6-l;
                    P A=new P(face*a*x[l],-k[j]*length,z[l]*a);
                    P B=new P(face*a*x[l+1],-k[j]*length,z[l+1]*a);
                    P C=new P(face*b*x[l+1],-k[j+1]*length,z[l+1]*b);
                    P D=new P(face*b*x[l],-k[j+1]*length,z[l]*b);
                    int start=c(color[m],1),end=c(j==6?WHITE:color[m],1);
                    quad(f,A,B,C,D,start,start,end,end);
                }
                P A=new P(0,-k[j]*length,face*a),B=new P(0,-k[j+1]*length,face*b);
                quad(f,A,B,B.add(Z,face*b*.89),A.add(Z,face*a*.89),c(GOLD,.44),c(GOLD,.44),GOLD,GOLD);
            }
            // Two swept quillons and the short inner feather form a sunburst.
            for(int wing:new int[]{-1,1}){
                P a=new P(face*.051,.019,wing*.055),b=new P(face*.038,-.007,wing*.216);
                P tip=new P(0,-.196,wing*.417),in=new P(face*.054,-.074,wing*.18);
                P h=new P(face*.053,-.046,wing*.069);
                quad(f,a,b,tip,in,c(0x9b4911,1),c(0xffad21,1),c(WHITE,1),c(GOLD,1));
                quad(f,h,in,tip,new P(face*.032,-.122,wing*.203),c(0xf49714,1),c(WHITE,1),c(LEMON,1),c(AMBER,1));
                P spur=new P(0,-.324,wing*.23);
                quad(f,in,h,new P(face*.044,-.172,wing*.126),spur,c(GOLD,1),c(AMBER,1),c(LEMON,1),c(WHITE,1));
                for(P[] e:new P[][]{{a,b},{b,tip},{in,tip},{in,spur}}){
                    P A=e[0],B=e[1];
                    quad(f,A,B,new P(0,B.y,B.z),new P(0,A.y,A.z),c(0xfbb424,1),c(LEMON,1),c(0xb75612,1),c(0x8e4214,1));
                }
            }
        }
        // Dark grip with gold ferrules. The hand remains 0.14 blocks behind the guard.
        double[] h={-.04,.046,.065,.222,.242,.272,.314};
        double[] b={.074,.069,.049,.049,.072,.062,.015};
        for(int j=0;j<h.length-1;j++)for(int i=0;i<8;i++){
            P a=angle(X,Z,i*PI/4),d=angle(X,Z,(i+1)*PI/4);
            int hue=j==2?0x522414:j==4?0xffdc50:0xd98613;
            quad(f,a.mul(b[j]).add(Y,h[j]),d.mul(b[j]).add(Y,h[j]),d.mul(b[j+1]).add(Y,h[j+1]),a.mul(b[j+1]).add(Y,h[j+1]),
                 c(hue,1),c(hue,1),c(j==2?0x261731:LEMON,1),c(j==2?0x261731:LEMON,1));
        }
        for(int face:new int[]{1,-1}){
            for(int i=0;i<12;i++){
                double a=i*PI/6,beta=(i+1)*PI/6;
                P d=angle(Y,Z,a),e=angle(Y,Z,beta),o=new P(face*.071,-.042,0);
                double l=i%3==0?.168:.097,m=(i+1)%3==0?.168:.097;
                quad(f,o.add(d,l),o.add(e,m),o.add(e,.067),o.add(d,.067),c(LEMON,1),c(0xffba24,1),c(0x984309,1),c(0xa05608,1));
                quad(f,o.add(d,.067),o.add(e,.067),o.add(X,.029*face),o.add(X,.029*face),c(0xffb911,1),c(ICE,1),c(WHITE,1),c(WHITE,1));
            }
            double yy=-length*(.38+.48*shimmer);
            P p=new P(face*.053,yy,w*.49);
            for(P axis:new P[]{Y,Z}){
                double lengthening=axis==Y?.142:.082;
                quad(f,p.add(axis,-lengthening),p.add(axis==Y?Z:Y,.015),p.add(axis,lengthening),p.add(axis==Y?Z:Y,-.015),
                     WHITE,c(WHITE,.88),WHITE,c(ICE,.88));
            }
        }
    }
    public static void echo(Sink f,double x,double y,double z,double age,int index){
        if(age<4||age>=26)return;
        P p=new P(x,y,z);
        if(age<10){
            double t=(age-4)/6;
            iris(f,p.add(Y,1.98*(1-t)-.97),Y,.54-.13*t,.087,.33,TAU,LEMON,sin(PI*t));
            glint(f,p,.69*(1-t),.3+.14*t,sin(PI*t));
        }else if(age<22){
            double u=(age-10-index%3)%6;
            if(u>=0&&u<3.25){
                double h=out(u/3.25);
                shatter(f,p,1.22,u,3.25,43+index,8,.95);
                glint(f,p,.69,.37+index,.81*(1-h));
            }
        }else{
            double t=(age-22)/4;
            for(int i=0;i<n(18,7);i++){
                double a=i*2.39+index;
                P dir=new P(cos(a),1.3+r(index,i),sin(a)).unit();
                P q=p.add(Y,-.85+1.75*r(index+5,i)).add(dir,.16+1.26*t*r(index,33+i));
                facet(f,q,dir,.42*(1-t),.069*(1-t),i%4==0?ICE:GOLD,1-t);
            }
            glint(f,p,1.19,.28+.26*t,1-ease(t));
        }
    }
}
