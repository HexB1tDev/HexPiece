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
package com.hexhaki.piece.suna;
import static java.lang.Math.*;
import static com.hexhaki.piece.suna.Suna.*;

/** Camera-independent sand geometry. All surfaces are built in right/up/forward space.
 * Opaque ridges carry the silhouette. Fine filaments tear away at different rates. */
public final class SandArt {
    public interface Sink {void quad(double[] xyz,int a,int b,int c,int d);}
    private static final double TAU=2*PI;
    private static final int[] PALETTE={0x4b2d21,0x71452b,0x986039,0xb47c48,0xca9557,0xdcae6e,0xe9c488,0xf5dba3,0xffedbf};
    private final double[] v=new double[12];
    private final Sink sink;
    private final double quality;
    private double t,life,size,alpha;
    private int seed;
    private double ox,oy,oz,scale;
    public SandArt(Sink sink,double density){this.sink=sink;quality=max(.22,min(1,density));}
    static double rand(int n){
        n^=n>>>16;n*=0x7feb352d;n^=n>>>15;n*=0x846ca68b;n^=n>>>16;
        return (n & 0x7fffffff)/2147483648.;
    }
    static double frac(double u){return u-floor(u);}
    static int colour(double n,double a){
        n=max(0,min(7.999,n));int i=(int)n; double f=n-i;int lo=PALETTE[i], hi=PALETTE[i+1];
        return (int)(sat(a)*255)<<24 | (int)((lo>>16)*(1-f)+(hi>>16)*f)<<16
          | (int)(((lo>>8)&255)*(1-f)+((hi>>8)&255)*f)<<8 | (int)((lo&255)*(1-f)+(hi&255)*f);
    }
    void p(int i,double x,double y,double z){v[i*3]=ox+x*scale;v[i*3+1]=oy+y*scale;v[i*3+2]=oz+z*scale;}
    void polar(int i,double a,double r,double y){p(i,cos(a)*r,y,sin(a)*r);}
    void q(double n,double m,double a){int c=colour(n,alpha*a),d=colour(m,alpha*a);sink.quad(v,c,c,d,d);}
    void grit(double x,double y,double z,double s,double n,double a){
        if(s<.001||a<.015)return;
        p(0,x-s,y-s,z);p(1,x+s,y-s,z);p(2,x+s,y+s,z);p(3,x-s,y+s,z);q(n-1,n+.6,a);
        p(0,x,y-s,z-s);p(1,x,y-s,z+s);p(2,x,y+s,z+s);p(3,x,y+s,z-s);q(n-1,n+.6,a);
        if(s>.036){p(0,x-s,y,z-s);p(1,x-s,y,z+s);p(2,x+s,y,z+s);p(3,x+s,y,z-s);q(n,n+.6,a);}
    }
    void flat(double x,double z,double u,double w,double r,double h,double shade,double a){
        double d=hypot(u-x,w-z)+.0001,dx=(z-w)*r/d,dz=(u-x)*r/d;
        p(0,x+dx,h,z+dz);p(1,u+dx*.6,h,w+dz*.6);p(2,u-dx*.6,h,w-dz*.6);p(3,x-dx,h,z-dz);q(shade,shade+.38,a);
    }
    void funnelPoint(int k,double a,double u,double spread,double height,double width,double phase){
        double b=u*6.7-phase, r=(.092+.18*u+.74*u*u)*spread*width;
        r*=1+.066*sin(a*3+u*6-phase)+.033*sin(7*a-11*u+phase*.6)+.02*sin(13*a+phase);
        double h=height*(u+.014*u*sin(4*a+u*10-phase));
        p(k,cos(a)*r+width*.108*u*cos(b),h,sin(a)*r+width*.13*u*sin(b));
    }
    void funnel(double w,double h,boolean mini){
        double phase=t*(mini?.43:.276);
        int n=mini?18:32,rows=mini?10:21;
        // A dark, faceted inner column under independent shear layers.
        for(int j=0;j<rows;j++){
            double u=(double)j/rows,b=(j+1.)/rows;
            for(int i=0;i<n;i++){
                double a=i*TAU/n+phase+u*3,c=a+TAU/n;
                funnelPoint(0,a,u,.83,h,w,phase);funnelPoint(1,c,u,.83,h,w,phase);
                funnelPoint(2,c+.1,b,.83,h,w,phase);funnelPoint(3,a+.1,b,.83,h,w,phase);
                double l=3.15+cos(a-2.2)*.94+rand(i+j*37)*.68+u*.75;
                q(l-.9,l+.5,1-ease((u-.83)/.18)*.9);
            }
        }
        for(int j=0;j<(mini?16:33);j++){
            double offset=rand(71*j+2), base=(j-3.)/(mini?13:33), speed=phase*(.84+.37*rand(j+18));
            double thick=(.012+.073*rand(j+33))*(mini?1.65:1),spread=.86+.37*rand(39*j+7);
            double bend=.08+rand(145*j)*.22, len=2.3+4.4*rand(46+j);
            int steps=mini?14:32;
            for(int i=0;i<steps;i++){
                for(int l=0;l<2;l++){
                    double f=(i+l)/(double)steps,a=f*len+offset*TAU+speed+base*5.2;
                    double u=base+f*bend+.016*sin(f*7+offset*10)+.013*sin(t*.2+j);
                    double s=thick*pow(max(0,sin(f*PI)),.67)*(1+.12*sin(40*f));
                    funnelPoint(l,a,sat(u),spread,h,w,phase);
                    funnelPoint(3-l,a,sat(u+s),spread+.049,h,w,phase);
                }
                double light=3.3+rand(j+62)*2.8+.66*sin((i+.5)*len/steps+speed+base*5.2)+.62*rand(i+j*71);
                q(light-1.6,light+1,(.54+.43*rand(j*5))*sat((1-base)*8));
            }
        }
        for(int i=0;i<(mini?48:440)*quality;i++){
            double u=frac(rand(i*11)+t*(.008+.017*rand(i+8))),a=TAU*rand(i+1)+phase*(.85+.44*rand(i+11))+u*5;
            double r=w*(.16+.93*u*u)*(.9+.84*rand(i+34));
            grit(r*cos(a),h*u,r*sin(a),w*(.003+.015*pow(rand(i+79),3)),2+6*rand(i+61),sat((1-u)*7));
        }
    }
    void spire(double x,double z,double h,double len,double width,double tilt,int id){
        // Tapered ridged cross section, swept back, with a sharply hooked crest.
        for(int i=0;i<21;i++)for(int j=0;j<10;j++){
            for(int u=0;u<2;u++){
                double f=(i+u)/21., lead=z+tilt*f+len*.22*sin(f*PI);
                for(int l=0;l<2;l++){
                    double a=TAU*(j+l)/10, r=pow(1-f,.72)*(.94+.05*sin(22*f+id)+.04*cos(3*a+17*f));
                    double d=(1-cos(a))*.5*r;
                    p(l==0?u:3-u,x+width*r*sin(a)+.11*f*f*sin(id),h*f,lead-len*d);
                }
            }
            double l=3.2+2.8*cos(TAU*(j+.5)/10)+1.08*rand(id+i*31+j)+.72*i/21.;
            q(l,l+.55,1);
        }
    }
    void slash(boolean big){
        double k=ease((t+.6)/3)*(1-ease((t-19)/5)),h=(big?6.8:5.5)*k;
        if(k<.005)return;
        spire(0,0,h,3.7*k,.34*k,-2.15*k,0);
        for(int j=0;j<5;j++){
            double sign=j%2==0?1:-1;
            spire(sign*(.24+.09*j)*k,-(.95+j*.64)*k,h*(.59-j*.084),2.6*k,.24*k,-(2.7+j*.19)*k,j+1);
        }
        for(int i=0;i<230*quality;i++){
            double f=frac(rand(i+70)+.065*t),x=rand(i+16)-.5;
            grit(x*.95*k,h*f,(-2.15*f+.81*sin(PI*f)-rand(i*3)*1.4)*k,k*(.014+.039*rand(i+11)),2+6*rand(i+1),.83);
        }
        for(int i=0;i<360*quality;i++){
            double u=frac(t*.09+rand(i+8)),x=(rand(i+10)-.5)*(.6+u*3);
            grit(x*k,(.04+sin(u*2.9)*rand(i+20)*h*.83),-u*8*k+.3,k*(.012+.093*pow(rand(i),4)),2+rand(i+12)*6,1-u*u);
        }
    }
    void arc(){
        double a0=-.22+3.54*ease(t/6),span=3.42*ease((t+1.5)/6);
        for(int j=0;j<16;j++)for(int i=0;i<48;i++){
            for(int l=0;l<2;l++)for(int k=0;k<2;k++){
                double f=(i+l)/48., u=(j+k)*TAU/16, a=a0-span*f;
                double r=size*(.985-(.36-.36*cos(u))*pow(sin(PI*f),.62))*(1-.12*f);
                polar(k==0?l:3-l,a,r,1.15+.33*sin(u)*sin(PI*f)+.52*(f-.5)+.19*sin(3*a));
            }
            double l=4.5+2.3*cos((j+.5)*TAU/16)+.53*rand(i+j*50);
            q(l-.5,l+.45,1);
        }
        for(int j=0;j<16;j++)for(int i=0;i<29;i++){
            double shift=.05+.56*rand(j+18);
            for(int k=0;k<2;k++){
                double f=(i+k)/29., a=a0-span*f,r=size*(.87+.28*rand(j+4))*(1-.09*f);
                double h=.79+rand(j+3)*.74+.23*sin(a*3+shift+t*.4);
                polar(k,a,r,h);polar(3-k,a,r+shift*sin(PI*f),h+.052);
            }
            q(2+rand(j)*3,6+rand(j+1)*1.8,.78);
        }
        for(int i=0;i<400*quality;i++){
            double f=rand(i+1),a=a0-span*f+rand(i+80)*.14,r=size*(.85+.26*rand(i+17));
            grit(r*cos(a),1.04+rand(i+33)*1.3-f*.5,r*sin(a),.018+.046*rand(i+24),2+rand(i+113)*6,1-f*.63);
        }
    }
    void sphere(double r){
        for(int j=0;j<23;j++){
            double b=-PI*.5+j*PI/23;
            for(int i=0;i<32;i++){
                for(int l=0;l<2;l++)for(int k=0;k<2;k++){
                    double a=(i+l)*TAU/32+t*.32+b*3.4, u=b+k*PI/23;
                    polar(k==0?l:3-l,a,r*cos(u)*(1+.018*sin(4*a+5*u)),sin(u)*r);
                }
                double s=4.15+sin(b)*1.45+1.3*sin(i*TAU/32+t*.32+b*3.4)*cos(b)+rand(i+j*55);
                q(s-1.3,s+.6,1);
            }
        }
        for(int j=0;j<13;j++)for(int i=0;i<29;i++){
            for(int k=0;k<2;k++){
                double f=(i+k)/29., a=TAU*rand(j+1)+f*4.8+t*.42,b=(j/13.-.5)*2.8+.28*sin(a-j);
                double s=r*(1.025+.26*pow(f,4));polar(k,a,s*cos(b),s*sin(b));
                b+=.093*sin(PI*f);polar(3-k,a,s*cos(b),s*sin(b));
            }
            q(2+rand(j)*3,6+rand(j)*2,.9);
        }
    }
    void ripple(double radius,double rise,double phase,double opacity){
        for(int j=0;j<24;j++)for(int i=0;i<29;i++){
            for(int k=0;k<2;k++){
                double f=(i+k)/29.,a=TAU*j/24+f*(.36+1.44*rand(j+2))+phase*(.9+.2*rand(j+4));
                double r=radius*(.865+.16*rand(j+11)+.017*sin(6*a+j)), s=sin(PI*f);
                polar(k,a,r,.04+rise*.14*s);
                polar(3-k,a,r+rise*(.24+.21*rand(j+22))*s,.05+rise*s*(.21+rand(j+8)));
            }
            q(2.6+rand(j)*2.3,6.6+rand(j),opacity*(.56+.42*rand(j+3)));
        }
    }
    void whirlpool(){
        double r=size*ease((t+1)/11), phase=t*.086;
        if(r<.01)return;
        // A dark recessed eye. The high lips stand above world depth, never clipping into flat terrain.
        for(int j=0;j<30;j++)for(int i=0;i<60;i++){
            for(int l=0;l<2;l++)for(int k=0;k<2;k++){
                double u=(j+k)/30., a=TAU*(i+l)/60+u*3.6+phase;
                double h=.055+(.12+.34*u)*(.5+.5*sin(u*39-a*3+t*.24))*ease(u*5);
                polar(k==0?l:3-l,a,r*u,h);
            }
            double l=.25+3.82*ease(j/15.)+.9*sin(j*1.3-i*TAU/20-j*.36-t*.018)+rand(j*91+i)*.76;
            q(l-.54,l+.57,1);
        }
        for(int j=0;j<39;j++)for(int i=0;i<39;i++){
            for(int k=0;k<2;k++){
                double f=(i+k)/39., u=.04+.96*rand(10+j)-.29*f;
                double a=TAU*rand(j+65)+5.5*f+phase*(1.22-u*.68),s=sin(PI*f);
                double r0=r*max(.025,u);
                polar(k,a,r0,.21+.27*u);polar(3-k,a,r0+s*.48,.18+s*(.1+.68*rand(j+12))*max(.08,u));
            }
            q(2.2+rand(j+4)*2,5.5+rand(j+7)*1.9,.83);
        }
        for(int i=0;i<540*quality;i++){
            double u=1-frac(rand(i+11)+t*.014), a=rand(i+70)*TAU+phase*1.2-5*u;
            grit(r*u*cos(a),.16+u*pow(rand(i+36),3)*1.5,r*u*sin(a),.024+.093*pow(rand(i+28),3),2+rand(i+80)*5,sat(u*4));
        }
    }
    void cracks(double reach, double n){
        for(int j=0;j<23;j++){
            double x=0,z=0,a=j*TAU/23;
            for(int i=0;i<24;i++){
                int m=j*42+i;
                double d=min(reach,(i+1)*1.55),b=a+.062*(rand(m)-.5)+.057*sin(i*.88+j);
                double u=d*cos(b),w=d*sin(b);
                flat(x,z,u,w,.19*(1-d/56),.052,n,.92);
                if(i%3==1)flat(x,z,x+3*cos(b+.9),z+3*sin(b+.9),.076,.051,n+.6,.86);
                if(d>=reach)break;
                x=u;z=w;
            }
        }
    }
    void erupt(double r,double amount,double h){
        for(int i=0;i<760*quality*amount;i++){
            double a=rand(i+19)*TAU, u=frac(rand(i+88)+t*.052), d=r*(.89+.21*rand(i+183))+u*h*.39;
            grit(d*cos(a),h*4*u*(1-u)*pow(rand(i+43),2),d*sin(a),(.035+.23*pow(rand(i+4),5))*sqrt(h),1+rand(i+7)*6,1-u*.63);
        }
    }
    void stream(boolean hit){
        double f=hit?sin(PI*sat(t/life)):1;
        for(int j=0;j<16;j++)for(int i=0;i<21;i++){
            for(int k=0;k<2;k++){
                double u=(i+k)/21.,a=j*TAU/16+u*8-t*.34, r=(.18+.16*rand(j+4))*(1-u*.65);
                double y=.96-1.55*u,z=-u*u*(size+.5);
                if(hit){y=.62+u;r+=f*.63*sin(u*PI);z=0;}
                p(k,r*cos(a),y,z+r*sin(a));
                p(3-k,r*cos(a+.76),y+.074*(1-u),z+r*sin(a+.76));
            }
            q(2.6+rand(j)*2,5.4+rand(j+20)*2,hit?.83:1-i/27.);
        }
        for(int i=0;i<220*quality;i++){
            double u=frac(rand(i+5)+t*.043), a=TAU*rand(i+80)-t*.23+u*8,r=(.17+rand(i+4)*.43)*(hit?1+f:1);
            grit(r*cos(a),hit?.35+u*1.58:1-u*1.6,r*sin(a)-(hit?0:u*u*(size+.5)),.012+.045*rand(i+4),2+rand(i+7)*6,1-u*.5);
        }
    }
    public void draw(int kind,double age,double duration,double radius,int key){
        seed=key;t=age;life=duration;size=radius;scale=1;ox=oy=oz=0;
        if(t<0||t>=life)return;
        alpha=sat((life-t)/min(6,life*.32));
        switch(kind){
            case CUT,FAN->slash(kind==FAN);
            case ARC->arc();
            case WIND,WRAP->{
                double r=.185*ease((t+1)/4);
                for(int j=0;j<6;j++)for(int i=0;i<12;i++){
                    for(int k=0;k<2;k++){
                        double a=j*TAU/6+t*.43+i*.38+k*.38;
                        // Cover the square wrist, then narrow the sand past the fingertips.
                        double width=kind==WIND?r*(1.28-.49*ease((i+k-6)/6.)):r;
                        p(k,width*cos(a),width*sin(a),(i+k)*.069-.22);
                        p(3-k,width*cos(a+1.3),width*sin(a+1.3),(i+k)*.069-.19);
                    }q(2.4+rand(j),6.2+rand(j),.92);
                }
            }
            case PALM->{double f=ease((t+1)/6),d=ease((t-12)/(CHARGE-12.));
                if(d<1)funnel(.39*f*(1-d),.83*f*(1-d),true);
                if(d>0){oy=.27;sphere(.34*d);}}
            case STORM->{double v=stormRadius(t);funnel(v,v*2.46,false);ripple(v*.65,.46,t*.23,.78);}
            case ORB->sphere(radius);
            case BURST->{double k=1-pow(1-sat(t/14),2);ripple(radius*k,2.1*(1-k)+.75,t*.074,1);erupt(radius*k,.94,3.8*(1-k)+.65);
                // with Haki (key 1 Armament, 2 Ryou) a column of sand thrown high out of the middle; with Ryou a second shock behind the first
                if(seed>=1)erupt(radius*.24*k,.55,7.5*(1-k)+1.4);
                if(seed>=2){double k2=1-pow(1-sat((t-4)/15),2);if(k2>0)ripple(radius*1.12*k2,1.7*(1-k2)+.5,t*.061+1.9,.85);}}
            case PIT->whirlpool();
            case DEATH->{
                if(t>=13&&t<89)cracks(secco(t),.25);
                if(t>20&&t<82){double r=front(t);ripple(r,1.4+t*.015,t*.028,1);erupt(r,.92,3.2);}
                if(t>=74){double q=sat((t-74)/23);ripple(35*q,4*(1-q)+.55,t*.018,1);erupt(35*q,1,6.2*(1-q)+1);}
            }
            case STREAM,SCATTER->stream(kind==SCATTER);
            case TRACK,CRACK->{
                double x=0,z=0;for(int j=0;j<38;j++){
                    double d=min(radius,kind==TRACK?blade(t):radius*sat(t/10));
                    double u=(rand(j+key)-.5)*.49,w=min(d,(j+1.)*radius/38);
                    flat(x,z,u,w,kind==TRACK?.24:.12,.046,1,.95);
                    flat(x+.14,z,u+.14,w,.12,.06,5.6,.95);
                    x=u;z=w;if(w>=d)break;
                }
            }
            case DRY->{for(int i=0;i<45*quality;i++){
                double u=frac(rand(i+key)+t*.036),a=rand(i)*TAU;grit(.38*cos(a),1.8-1.75*u,.38*sin(a),.01+.022*rand(i+5),4+rand(i+2)*3,.72);}}
        }
    }
}
