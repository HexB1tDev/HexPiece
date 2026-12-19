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

import static com.hexhaki.piece.client.galaxy.V.*;
import static java.lang.Math.*;

/** All particles use a single ordered Photon batch. */
final class Nova {
    interface Sink { void quad(int tile,int rgb,double alpha,V a,V b,V c,V d); }
    static final int PAPER=0,SOFT=1,STAR=2,DISC=3;
    static final int WHITE=0xfffbe0,GOLD=0xffc143,FIRE=0xff560d,RED=0xfe112c,INK=0x190b29,
        BLUE=0x62dfff,LILAC=0xc593ff,PINK=0xff4a90;
    static final double TAU=2*PI;
    final double t,p,pulse,density;
    final V eye,right,up,hand,hit,floor;
    final Sink out;

    Nova(double charge,double brightnessPulse,double time,double density,V eye,V view,V hand,V target,V floor,Sink sink){
        this.t=time;this.density=density;this.eye=eye;this.hand=hand;hit=target;this.floor=floor;out=sink;
        right=(abs(view.y())>.9999?X:view.cross(Y).unit());
        up=right.cross(view).unit();
        p=.27+.73*sat(charge);pulse=sat(brightnessPulse);
    }
    static double rand(int i,int stream){
        int n=i*0x63d83595+stream*0x9e3779b9;
        n=(n^(n>>>16))*0x7feb352d;
        n=(n^(n>>>15))*0x846ca68b;
        return ((n^(n>>>16)) & 0x7fffffff)/2147483648.;
    }
    static int tint(int a,int b,double k){
        k=sat(k);
        return (int)lerp(a>>16,b>>16,k)<<16 | (int)lerp(a>>8&255,b>>8&255,k)<<8 | (int)lerp(a&255,b&255,k);
    }
    void tile(int tex,V pos,V x,V y,int c,double a){
        if(a<.009 || pos.sub(eye).len()<.19)return;
        out.quad(tex,c,sat(a),pos.sub(x).sub(y),pos.sub(x).add(y),pos.add(x).add(y),pos.add(x).sub(y));
    }
    void dot(int tex,V pos,double r,int c,double a){
        if(r>.001)tile(tex,pos,right.mul(r),up.mul(r),c,a);
    }
    void sun(V pos,double r,int color,double a){
        dot(SOFT,pos,r*4.4,color,a*.64);
        dot(SOFT,pos,r*2.35,color,a);
        dot(DISC,pos,r,color,.95*a);
        dot(DISC,pos,r*.76,WHITE,a);
        dot(STAR,pos,r*1.93,WHITE,a);
        tile(STAR,pos,right.mul(r*4.8),up.mul(.25*r),WHITE,.86*a);
    }
    void line(V a,V b,double wa,double wb,int rgb,double alpha){
        if(alpha<.009||max(wa,wb)<.00015)return;
        V side=b.sub(a).cross(eye.sub(a)).unit(),s=side.mul(wa),e=side.mul(wb);
        out.quad(PAPER,rgb,sat(alpha),a.sub(s),a.add(s),b.add(e),b.sub(e));
    }
    void draw(){
        if(t<38 || t>=Cast.END)return;
        // The leap's dust rises from the ground left behind, the landing's at the feet.
        if(t<62) dust(t-38,1,floor);
        if(t>=278) dust(t-278,.74,O);
        if(t>54 && t<202) galaxy();
        if(t>158 && t<242) grip();
        if(t>=212 && t<242) beam();
        if(t>=219 && t<279) blast();
    }
    void dust(double tick,double force,V at){
        for(int i=0;i<122*density;i++){
            double f=sat((tick-rand(i,3)*2)/(12+rand(i,4)*10));
            double r=(.32+(1-pow(1-f,2))*(1.9+rand(i,8)*2.1))*force;
            V pos=at.add(orbit(rand(i,5)*TAU).mul(r)).add(0,.04+(1.1*rand(i,14)+.26)*sin(f*PI)*force,0);
            double alpha=smooth(0,.09,f)*(1-smooth(.2,1,f));
            dot(SOFT,pos,(.47+f*.79)*force,0xe3ccbe,.41*alpha);
            if(i%3==0)dot(DISC,pos,.041*force,0xffdda8,.85*alpha);
        }
    }
    // A front sweeps from the near rim across the *unscaled* star field. Each particle
    // has its own departure time and route. The nucleus travels separately, at the end.
    static double radius(double power){return 3.0+16.8*power;}
    V spiral(double r,double q,double dy){
        double tilt=.19+.04*sin(t*.052);
        return orbit(q).mul(r).add(0,dy,0).rx(tilt).rz(-.104+.06*cos(t*.045));
    }
    static double depart(double f,double q,int seed){
        double sweep=sat(.5-.48*f*cos(q+.54));
        return 144+21*sweep+3.4*rand(seed,61)+5*pow(1-sat(f),2);
    }
    static double passage(double time,double start,int seed){
        return sat((time-start)/(20+6*rand(seed,120)));
    }
    static V flow(V p,V dest,double f,double phase,double size){
        if(f<=0)return p;
        if(f>=1)return dest;
        // Orbiting stars are diverted sideways before they fall into the upward-facing hand.
        // Match the source and moving destination velocities at the endpoints.
        double u=smooth(0,1,f),arc=sin(PI*u);
        V gate=new V(2.6+cos(phase)*.71,2.52+sin(phase)*.46,1.88+sin(phase)*.94);
        V along=p.mix(dest,u);
        V sway=gate.mul(arc*size).add(orbit(phase+.85*u).mul(arc*size*.85));
        return along.add(sway).add(0,-arc*(1.05+size*.7),0);
    }
    V nucleus(V c,double progress){
        double u=smooth(0,1,progress);
        return c.mix(hand,u).add(2.14*sin(PI*u),.58*sin(TAU*u),1.57*sin(PI*u));
    }
    void galaxy(){
        double birth=smooth(54,80,t),spin=(t-54)*.036;
        double R=(radius(p)+.33*pulse)*birth;
        if(R<.045)return;
        double h=Cast.HEIGHT+3.7+6.85*birth+.1*sin(t*.1);
        V c=Y.mul(h);
        V u=spiral(1,0,0),v=spiral(1,PI/2,0);
        double field=birth*(1-smooth(144,166,t));
        tile(SOFT,c,u.mul(R*1.52),v.mul(R*1.52),0x241458,.92*field);
        tile(SOFT,c,u.mul(R*1.14),v.mul(R*1.14),0x140f46,.8*field);
        // Billowing violet, sapphire and rose lanes. No path is joined to another by a line.
        for(int arm=0;arm<4;arm++){
            double bias=arm*PI*.5;
            for(int j=0;j<133;j++){
                double f=(j+1)/134.,q=bias-5.3*sqrt(f);
                int id=arm*172+j;
                double travel=passage(t,depart(f,q+3.24,id),id);
                if(travel>=1)continue;
                double theta=spin+q;
                V source=c.add(spiral(R*f,theta,sin(3*theta+t*.03)*R*.029*f));
                V pos=flow(source,hand,travel,q,R/12);
                double loaded=smooth(.04,.91,travel);
                double r=R*(.15+.18*rand(j,arm))*(1-.5*f);
                int hue=tint(0xff4b2b,arm%2==0?0x9e32ff:0x355dff,f*2.35);
                double a=(.31+.12*sin(j*2.))*birth*(1-smooth(.79,1,travel));
                dot(SOFT,pos,lerp(r,.59,loaded),hue,a);
                dot(SOFT,pos,lerp(r*.32,.23,loaded),arm%2==0?0xff84e4:0x8be5ff,.82*a);
            }
        }
        // Glowing interstellar dust, with independent travel times within each spiral arm.
        for(int i=0;i<3650*density;i++){
            double f=.027+pow(rand(i,87),.83);
            double q=(i%4)*PI/2-5.3*sqrt(f)+(rand(i,13)+rand(i,9)-1)*(.38+(i%5==0?1.77:0));
            double depart=depart(f,q+3.24,i),flight=passage(t,depart,i);
            if(flight>=1)continue;
            double theta=q+spin;
            double dy=R*((rand(i,38)+rand(i,39)-1)*(.062+(i%9==0?.21:0))+sin(3*theta+t*.03)*.029*f);
            V start=c.add(spiral(R*f,theta,dy)),pos=flow(start,hand,flight,q,R/12);
            double tw=.67+.33*sin(i*1.21+t*(.24+rand(i,3)*.06));
            int color=i%11==0?GOLD:i%4==0?BLUE:i%3==0?LILAC:WHITE;
            double r=R*(.0012+.00315*rand(i,22))*(.69+.48*tw);
            double a=birth*(1-smooth(.91,1,flight));
            double fast=sin(PI*flight);
            r=min(r,max(.013,eye.sub(pos).len()*.005));
            if(i%38==0){
                dot(SOFT,pos,r*16,color,.75*a);
                dot(STAR,pos,r*9.5,WHITE,a);
            }else{
                dot(DISC,pos,r,color,a*tw);
                if(i%11==0 || (flight>0 && i%4==1))
                    dot(SOFT,pos,r*(5+fast*3.5),color,(.29+.48*fast)*a);
            }
        }
        // The last golden star keeps its diameter as it moves down. Its light transfers
        // into the hand on contact. Its orbiting dust follows with a slight delay.
        double phase=sat((t-175)/26),arrive=smooth(.83,1,phase);
        V core=nucleus(c,phase);
        double coreR=birth*(.34+.42*p+.065*pulse),a=birth*(1-arrive);
        for(int j=0;j<295*density;j++){
            double q=TAU*rand(j,4)+t*.11,z=rand(j,61);
            double progress=sat((t-174-z*4)/24.0);
            V at=nucleus(c,progress).add(spiral((1.28+z*2.2)*coreR,q,(rand(j,25)-.5)*.81)
                .mul(1-smooth(.45,1,progress)));
            dot(j%17==0?STAR:DISC,at,coreR*(j%17==0?.16:.033),j%3==0?GOLD:WHITE,
                    birth*(1-smooth(.80,1,progress))*(.48+.46*sin(j+t*.16)));
        }
        dot(SOFT,core,coreR*6.4,0xff448e,.87*a);
        sun(core,coreR,0xff9928,a);
    }
    void grip(){
        double k=smooth(158,201,t)*(1-smooth(233,242,t));
        double r=.078+.110*p+.042*sin(t*.64);
        dot(SOFT,hand,1.45,0x732dff,k*.62);
        dot(SOFT,hand,.85,0xf955d7,k*.70);
        for(int i=0;i<126*density;i++){
            double q=rand(i,21)*TAU+t*(.13+.14*rand(i,2)),b=rand(i,7)*PI-PI/2;
            V at=hand.add(orbit(q).mul(cos(b)*(.20+.18*rand(i,35))).add(0,sin(b)*.29,0));
            dot(i%9==0?STAR:DISC,at,i%9==0?.11:.013,i%3==0?GOLD:i%2==0?BLUE:WHITE,
                k*(.61+.37*sin(t*.42+i)));
        }
        sun(hand,r,0xffb948,k);
    }
    void beam(){
        V path=hit.sub(hand),n=path.unit(),u=n.cross(abs(n.y())>.95?Z:Y).unit(),v=n.cross(u);
        double travel=sat((t-212)/7),exit=smooth(233,242,t),a=1-exit;
        double W=(.58+1.15*p)*(.74+.26*smooth(212,217,t))*(1-.88*exit);
        double len=path.len();
        V end=hand.mix(hit,travel);
        if(travel<.001 ||len<.2)return;
        int[] colors={0x6327ff,0xa657ff,0xff72ba,0xffbd51,0xffefac,WHITE};
        double[] widths={1.74,1.39,1.13,.91,.72,.57};
        for(int k=0;k<6;k++){
            double w=W*widths[k];
            line(hand,end,.22*w,w,colors[k],a*(k==0?.31:k==1?.69:1));
        }
        for(int i=0;i<=36;i++){
            double d=i/36.;
            V q=hand.mix(end,d);
            dot(SOFT,q,W*(.68+2.25*d),i%3==0?0x8e51ff:0xffae6a,a*.24);
        }
        for(int i=0;i<540*density;i++){
            double f=(rand(i,27)+(t-212)*(.046+.03*rand(i,31)))%1;
            if(f>travel)continue;
            double q=rand(i,4)*TAU+f*7,r=(.29+1.06*f)*W*(.86+.84*rand(i,3));
            V at=hand.mix(hit,f).add(u.mul(r*cos(q))).add(v.mul(r*sin(q)));
            dot(i%6==0?STAR:DISC,at,(i%6==0?.21:.045)*(.4+f),i%3==0?GOLD:WHITE,a);
            if(i%4==0)dot(SOFT,at,.56,BLUE,.64*a);
        }
        sun(end,W*.72,0xffce68,a);
    }
    void blast(){
        double age=t-219,f=sat(age/60),fade=1-smooth(19,58,age),grow=1-exp(-age*.155);
        double R=(4.5+8.45*p)*grow*min(1,.062*hit.sub(eye).len());
        if(R<.01)return;
        // Dense clouds billow into a hemispherical shell. Each colored lobe rises at its own rate.
        V center=hit.add(0,.24+R*(.14+f*.48),0);
        double hot=1-smooth(4,31,age),mature=smooth(6,43,age);
        dot(SOFT,center,R*2.14,0x9041ff,fade);
        for(int j=0;j<2;j++)for(int i=0;i<161*density;i++){
            double az=rand(i,3)*TAU+t*.004,alt=rand(i,7)*1.62;
            V dir=orbit(az).mul(cos(alt)).add(0,sin(alt),0);
            double r=.55+.32*rand(i,9)+.07*sin(i+t*.133);
            V pos=center.add(dir.mul(R*(r-.162*j))).add(0,R*(.09*sin(i+age*.144)+f*.34*rand(i,45)),0);
            double scale=R*(.17+.19*rand(i,36))*(1-.05*j);
            int base=tint(i%3==0?0x3e46ef:0x842bef,i%4==0?0x172258:0x331866,mature);
            int rim=tint(i%4==0?0x55a7ff:0xc569ff,0x744ad7,mature);
            double opacity=fade*(j==0?.86:.80);
            if(j==1){
                base=tint(0xef518e,0x362178,mature);
                rim=tint(0xffad59,0xad6acf,mature);
            }
            dot(SOFT,pos,scale*1.89,rim,opacity*.76);
            dot(DISC,pos,scale,base,opacity*.65);
            dot(SOFT,pos.add(0,scale*.33,0),scale*1.43,rim,opacity);
        }
        // A hot bubble, followed by a wash of starlight. No forks, spokes or wire rings.
        V front=center.add(eye.sub(center).unit().mul(.48*R));
        dot(SOFT,front,1.87*R,0xff59b1,hot);
        dot(SOFT,front,1.38*R,0xffbb60,hot);
        dot(SOFT,front,1.17*R,0xffb346,hot*.93);
        dot(DISC,front,.43*R,0xffecba,hot*.86);
        dot(SOFT,front,.77*R,0xffffff,hot);
        for(int i=0;i<80*density;i++){
            // Violet rolling folds moving out over the exposed photosphere.
            double q=TAU*rand(i,27)+.013*age;
            double d=.19+.56*rand(i,23);
            V lobe=front.add(right.mul(R*d*cos(q))).add(up.mul(R*d*sin(q)));
            double width=(.16+.30*rand(i,4))*R;
            dot(SOFT,lobe,width,i%3==0?0xc440dd:0xfe7838,hot*.61);
            dot(SOFT,lobe.add(0,.042*R,0),width*.71,0xffde9b,hot*.78);
        }
        double wave=sat(age/35),waveR=(1-pow(1-wave,3))*(11+10*p);
        for(int i=0;i<450*density && wave<1;i++){
            double q=rand(i,2)*TAU;
            V at=hit.add(orbit(q).mul(waveR*(.95+.10*rand(i,72)))).add(0,.12+(.37+rand(i,17))*wave,0);
            dot(SOFT,at,(.8+.5*wave)*(.6+rand(i,16)),i%2==0?BLUE:LILAC,(1-wave)*.72);
            if(i%4==0)dot(STAR,at,.31,WHITE,1-wave);
        }
        for(int i=0;i<1510*density;i++){
            double q=rand(i,2)*TAU+age*.012,alt=rand(i,17)*PI*.5;
            double dt=max(0,age-6*rand(i,83));
            V dir=orbit(q).mul(cos(alt)).add(0,sin(alt),0);
            double d=(1-exp(-dt*.077))*(.66+.86*rand(i,29))*(6+9.3*p);
            V pos=hit.add(dir.mul(d)).add(0,.12+dt*.12-dt*dt*.0033,0);
            if(pos.y()<hit.y())continue;
            double k=(1-smooth(25+rand(i,11)*16,60,age))*smooth(0,3,dt)*(.71+.28*sin(i+age*.29));
            int c=i%4==0?GOLD:i%3==0?BLUE:WHITE;
            if(i%10==0)dot(SOFT,pos,.97,c,k*.50);
            dot(i%12==0?STAR:DISC,pos,(i%12==0?.42:.061)*(.57+rand(i,83)),c,k);
        }
    }
}
