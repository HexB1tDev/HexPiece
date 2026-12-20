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
package com.hexhaki.piece.jiki;
import com.hexhaki.piece.dragon.FireMesh.Sink;
import static com.hexhaki.piece.jiki.ForgeClock.*;
import static java.lang.Math.*;
import com.hexhaki.piece.radiance.Prism;

/** All points are camera relative. Local X runs toward the wearer's right. Angles in radians. */
public final class ScrapArt {
    public record V(double x,double y,double z){
        public V add(V v){return new V(x+v.x,y+v.y,z+v.z);}
        public V add(V v,double k){return new V(x+v.x*k,y+v.y*k,z+v.z*k);}
        V mul(double k){return new V(x*k,y*k,z*k);}
        V cross(V v){return new V(y*v.z-z*v.y,z*v.x-x*v.z,x*v.y-y*v.x);}
        double dot(V v){return x*v.x+y*v.y+z*v.z;}
        V unit(){return mul(1/max(1e-8,sqrt(dot(this))));}
    }
    static final V UP=new V(0,1,0), X=new V(1,0,0), Z=new V(0,0,1), LIGHT=new V(-.44,.81,.39);
    static final int PLUM=0x8e32ff,VIOLET=0xcb69ff,ICE=0xffedff,EMBER=0xff8a2f;
    static final double TAU=2*PI;
    static double rand(int i){int v=(i^8737)*0x45d9f3b;v=(v^(v>>>16))*0x45d9f3b;return ((v^(v>>>16))&65535)/65535.;}
    static int c(int rgb,double a){return (rgb&0xffffff)|((int)(clamp(a)*255)<<24);}
    static int shade(int rgb,double a){
        return 0xfe000000|((int)min(255,(rgb>>16&255)*a)<<16)|((int)min(255,(rgb>>8&255)*a)<<8)|(int)min(255,(rgb&255)*a);
    }
    static V circ(V x,V y,double a){return x.mul(cos(a)).add(y,sin(a));}
    private final Sink sink;
    private final double[] xyz=new double[12],matrix=new double[12];
    private final int[] rgba=new int[4];
    private final V[] pts=new V[8];
    private final double detail;
    public ScrapArt(Sink sink,double density){this.sink=sink;detail=max(.28,min(1,density));}
    void put(int i,V p){xyz[i]=p.x;xyz[i+1]=p.y;xyz[i+2]=p.z;}
    void quad(V a,V b,V d,V e,int k,int l){
        put(0,a);put(3,b);put(6,d);put(9,e);
        rgba[0]=rgba[1]=k;rgba[2]=rgba[3]=l;sink.quad(xyz,rgba);
    }
    static final int[][] sides={{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
    void metal(int base){
        for(int[] s:sides){
            V a=pts[s[0]],b=pts[s[1]],d=pts[s[2]],e=pts[s[3]];
            V n=b.add(a,-1).cross(e.add(a,-1));
            if(n.dot(a.add(pts[7-s[0]],-1))<0)n=n.mul(-1);
            if(n.dot(a)>=0)continue;
            double light=.81+.4*n.unit().dot(LIGHT);
            int k=shade(base,light);quad(a,b,d,e,k,k);
        }
    }
    void part(int which,V o,V x,V y,V z,double r){
        for(var box:Foundry.PARTS[which]){
            float[] vs=box.vertices();
            for(int i=0;i<8;i++){int j=i*3;pts[i]=o.add(x,vs[j]*r).add(y,vs[j+1]*r).add(z,vs[j+2]*r);}
            metal(box.tint());
        }
    }
    void block(V at,V x,V y,V z,double w,double h,double d,int base){
        for(int i=0;i<8;i++)pts[i]=at.add(x,(i<4?-1:1)*w*.5).add(y,(i%4<2?-1:1)*h*.5).add(z,(i%2==0?-1:1)*d*.5);
        metal(base);
    }
    void arm(V at,V right,V up,V forward,boolean slim,int clip,double time,double split,double scatter,double factor,boolean projectile){
        var rig=Foundry.RIG[slim?1:0];var track=rig.poses()[clip];
        int tick=max(0,min(track.length-1,(int)time));double p=clamp(time-tick);
        var a=track[tick];var b=track[min(tick+1,track.length-1)];
        for(int j=0;j<rig.bodies().length;j++){
            var bone=rig.bodies()[j];int group=bone.group();
            if(group==3&&(clip!=5||time<26||time>71)||projectile&&group!=2)continue;
            for(int h=0;h<12;h++){int k=j*12+h;matrix[h]=a[k]+(b[k]-a[k])*p;}
            double[] m=matrix;
            double shift=0,sx=0,sz=0,scale=1;
            if(group==2&&!projectile){
                if(scatter>=1)continue;
                double u=smooth(scatter*1.35-rand(j+17)*.35);
                // Assign a whole mechanical piece to one jaw by its height at full extension.
                if(split>0){
                    float[] frame=rig.poses()[5][10];
                    int k=12*j+4;double height=0;
                    for(var part:bone.boxes()){
                        float[] v=part.vertices();
                        for(int i=0;i<24;i+=3)height+=frame[k]*v[i]+frame[k+1]*v[i+1]+frame[k+2]*v[i+2]+frame[k+3];
                    }
                    shift=split*(height>23.44*8*bone.boxes().length?.176:-.176);
                }
                shift+=u*(rand(j)*1.6-.8);
                sx=u*(rand(j+71)-.35)*1.6;sz=u*(.4+rand(j+222)*1.6);
                scale=1-u*.88;
            }
            for(var box:bone.boxes()){
                float[] v=box.vertices();
                for(int i=0;i<8;i++){
                    int k=3*i;double x=v[k],y=v[k+1],z=v[k+2];
                    double rx=-(m[0]*x+m[1]*y+m[2]*z+m[3])/16, ry=(m[4]*x+m[5]*y+m[6]*z+m[7])/16,rz=-(m[8]*x+m[9]*y+m[10]*z+m[11])/16;
                    if(projectile){rx-=.41;ry-=1.465;rz-=.625;}
                    else{
                        rx=.41+(rx-.41)*scale+sx;
                        ry=1.465+(ry-1.465)*scale+shift;rz=.625+(rz-.625)*scale+sz;
                        if(group==2&&split>0)rz+=.13*split;
                        ry-=1.375;
                    }
                    pts[i]=at.add(right,rx*factor).add(up,ry*factor).add(forward,rz*factor);
                }
                metal(group==3?0xe98aff:box.tint());
            }
        }
    }
    void line(V a,V b,double wa,double wb,int ca,int cb){
        V side=b.add(a,-1).cross(a).unit();
        quad(a.add(side,-wa),a.add(side,wa),b.add(side,wb),b.add(side,-wb),ca,cb);
    }
    void arcLight(V a,V b,double width,double jag,int seed,double alpha){
        V r=b.add(a,-1);V prev=a;
        for(int i=1;i<=9;i++){
            double f=i/9.;V q=i==9?b:a.add(r,f).add(new V(rand(seed+i)-.5,rand(seed+19+i)-.5,rand(seed-21+i)-.5),jag*sin(PI*f));
            line(prev,q,width*4,width*4,c(PLUM,alpha*.3),c(PLUM,alpha*.28));
            line(prev,q,width,width,c(VIOLET,alpha),c(ICE,alpha));
            if(i==4&&seed%3==0)line(q,q.add(UP,jag*.5).add(r,.24),width,0,c(ICE,alpha),c(PLUM,0));
            prev=q;
        }
    }
    void ring(V o,V x,V y,double r,double w,int hue,double alpha,double start,double turn,int count){
        V last=circ(x,y,start);
        for(int i=1;i<=count;i++){
            V d=circ(x,y,start+turn*i/count);
            double a=alpha*(turn>6.27?1:sin(PI*(i-.5)/count));
            quad(o.add(last,r-w),o.add(d,r-w),o.add(d,r),o.add(last,r),c(hue,0),c(hue,a));
            quad(o.add(last,r),o.add(d,r),o.add(d,r+w*.21),o.add(last,r+w*.21),c(hue,a),c(hue,0));
            last=d;
        }
    }
    void flare(V o,double r,double a,int hue){
        V n=o.unit(),x=n.cross(abs(n.y)>.96?X:UP).unit(),y=x.cross(n);
        V last=x;
        for(int i=1;i<=22;i++){
            V v=circ(x,y,i*TAU/22);
            quad(o,o,o.add(v,r),o.add(last,r),c(hue,a),c(hue,0));
            quad(o,o,o.add(v,r*.33),o.add(last,r*.33),c(ICE,a),c(ICE,0));
            last=v;
        }
    }
    private static Prism.V pt(V p){return new Prism.V(p.x,p.y,p.z);}
    void ball(V o,V x,V y,V z,double r,double time){
        if(r<.001)return;
        // A small, solid plasma seed also renders in the first-person hand pass.
        for(int j=0;j<20;j++){
            V a=circ(x,y,TAU*j/20),b=circ(x,y,TAU*(j+1)/20);
            quad(o.add(a,r),o.add(b,r),o.add(b,.23*r),o.add(a,.23*r),c(0xc870ff,.83),c(ICE,1));
            quad(o.add(b,r),o.add(a,r),o.add(z,r),o.add(z,r),c(0xff9aff,.81),c(ICE,1));
        }
        for(int j=0;j<3;j++){
            V last=o;
            for(int i=0;i<=29;i++){
                double q=i/29.,a=j*2.094+time*.19+q*4.2;
                V here=o.add(circ(x,y,a),r*(.45+q*q*3)).add(z,r*(.5-q));
                if(i>0)line(last,here,r*.077*(1-q),r*.069*(1-q),c(ICE,1-q),c(0xd482ff,1-q));
                last=here;
            }
        }
        Prism.gather(pt(o),pt(z),r*1.23,time,424,true);
    }
    void shoes(V feet,V right,V f,double t){
        for(int s:new int[]{-1,1}){
            V o=feet.add(right,s*.137);
            block(o.add(UP,.082).add(f,.023),right,UP,f,.269,.23,.356,0x35384a);
            block(o.add(UP,.23),right,UP,f,.28,.16,.29,0x712e39);
            block(o.add(UP,.287),right,UP,f,.294,.047,.318,0xc7803b);
            block(o.add(UP,.06).add(f,.152),right,UP,f,.26,.12,.12,0xa84b43);
            block(o.add(UP,.134).add(f,.186),right,UP,f,.24,.028,.043,0xf4a133);
            block(o.add(UP,.014),right,UP,f,.279,.046,.33,0x171629);
            V q=o.add(right,s*.138).add(UP,.17).add(f,-.052);
            part(6,q,f.mul(s),UP,right.mul(s),.114);
            V jet=o.add(f,-.058).add(UP,-.037);
            block(jet,right,UP,f,.188,.132,.209,0x5c5663);
            block(jet.add(UP,-.041),right,UP,f,.204,.043,.223,0xe68c38);
            jet=jet.add(UP,-.058);
            double len=1.22+.16*cos(t*2.3+s)+.1*sin(t*4.6);
            V end=jet.add(UP,-len).add(f,-.44);
            Prism.wake(pt(jet),pt(UP.add(f,.38)),.155,len,t,s,false,57);
            line(jet,end,.152,0,c(0xff7936,.99),c(0xfc4821,.03));
            line(jet,end.add(UP,.32),.085,0,c(0xffffef,1),c(0xffbe40,.45));flare(jet,.36,.78,EMBER);
            for(int i=0;i<19*detail;i++){
                double u=(rand(i+s*4)+.107*t)%1;
                V v=circ(right,f,i*3.5+t*.34);
                V a=jet.add(UP,-u*len*1.29).add(f,-.65*u).add(v,.043+u*.19);
                line(a,a.add(UP,-.22*rand(i-24)).add(f,-.06),.016,0,c(i%2==0?EMBER:0xffeb84,1-u),c(EMBER,.04));
            }
        }
    }
    public void wearer(V feet,V dir,boolean slim,int kind,int id,double t,double size,boolean first){
        double flat=hypot(dir.x,dir.z); V f=flat<.0001?Z:new V(dir.x/flat,0,dir.z/flat),right=f.cross(UP);
        int clip=0;double tick=0,split=0,scatter=0,tilt=0;
        if(kind==PUNCH){clip=id+1;tick=t;}
        if(kind==OPEN||kind==THROW||kind==LAUNCH){
            clip=5;tick=raised(t,kind==OPEN?OPEN_TICKS:kind==THROW?22:10+FIST+REBUILD+10);
            tilt=smooth(tick/10);
            if(kind==OPEN)split=smooth((t-7)/4)*smooth((23-t)/4);
            if(kind==LAUNCH&&t>=10)scatter=1-smooth((t-10-FIST)/REBUILD);
        }
        if(kind==FORM||kind==FIRE||kind==RETURN){
            clip=5;tick=kind==FORM?min(57.9,t):kind==FIRE?58+10*clamp(t/CHANNEL):68+t;
            tilt=smooth(min(tick,107-tick)/12);
        }
        V z=f.add(dir.add(f,-1),tilt).unit(),y=right.cross(z);
        V base=feet.add(UP,1.375);
        if(first)base=base.add(UP,-.1).add(z,.18);
        arm(base,right,y,z,slim,clip,tick,split,scatter,first?.78:1,false);
        if(kind==BOOTS&&!first)shoes(feet,right,f,t);
        if(kind==PUNCH){
            double u=(t-HIT[id]+3)/6;
            if(u>0&&u<1)ring(base.add(f,.56).add(UP,-.25),right,f.add(UP,id==3?-1.4:.24).unit(),1.08,.15,0xffb779,.53*sin(PI*u),.62+u*1.6,1.67,22);
        }
        if(kind==FORM&&t>=18){
            double r=smooth((t-18)/12);V o=base.add(right,(.47+.40*r)*(first?.78:1)).add(z,(1.27+1.47*r)*(first?.78:1));
            double a=.055+.32*smooth((t-18)/40);
            ball(o,right,y,z,a,t);
        }
        if(kind==OPEN&&split>.01){
            double fct=first?.78:1;
            V port=base.add(right,.41*fct).add(y,.08*fct).add(z,.48*fct);
            // Both jaws pivot out on connected brass slides.
            for(int side:new int[]{-1,1}){
                V stem=port.add(right,.091*side*fct);
                block(stem,right,y,z,.041*fct,(.14+.35*split)*fct,.061*fct,0xaa6932);
                for(int sign:new int[]{-1,1}){
                    V hinge=stem.add(y,sign*(.063+.17*split)*fct);
                    block(hinge,right,y,z,.073*fct,.071*fct,.158*fct,0x514761);
                    block(hinge.add(right,side*.039*fct),right,y,z,.021*fct,.046*fct,.067*fct,0xe29b45);
                }
            }
            flare(port.add(z,.4*fct),.17*split,.65,VIOLET);
        }
        if(kind==LAUNCH&&scatter>0){
            V o=base.add(right,.41).add(y,.09).add(z,.67);
            flare(o,.179,.78,VIOLET);
            if(t>10+FIST)ring(o,right,y,.48*scatter,.053,VIOLET,.77,t*.31,4.1,26);
        }
    }

    public void effect(int mode,V o,V axis,double t,double size,int seed,int life){
        V f=axis.unit(),right=f.cross(abs(f.y)>.98?Z:UP).unit(),up=right.cross(f);
        double fade=clamp((life-t)/4);
        switch(mode){
        case SAW -> {
            V tip=o.add(f,min(size,t*SAW_SPEED));
            Prism.wake(pt(tip),pt(f),.43,min(3,t*SAW_SPEED),t,seed,true,67);
            double a=1.13*t+seed;
            V x=circ(right,f,a),y=circ(right,f,a+PI*.5);
            part(0,tip,x,y,up,.46);
            ring(tip,right,f,.46,.085,0xffc971,.78,a,4.7,30);
            flare(tip,.21,.9,VIOLET);
            for(int j=-1;j<2;j++){
                V a1=tip.add(right,j*.22);
                line(a1,a1.add(f,-min(3,t*SAW_SPEED)),.04,0,c(j==0?ICE:VIOLET,.9),c(PLUM,0));
            }
        }
        case ORB -> {
            double q=clamp(t/LOB);V pos=o.add(axis,q).add(UP,arc(q));
            V x=circ(X,Z,t*.32);V y=circ(UP,circ(X,Z,t*.32+PI/2),t*.37);
            Prism.gather(pt(pos),pt(f),.57,t,seed,true);
            part(1,pos,x,y,x.cross(y),.81);
            for(int i=0;i<6;i++)part(i+2,pos.add(circ(x,y,i*1.05),.86),y,x,x.cross(y),.14);
            ring(pos,x,y,.94,.13,VIOLET,.93,t*.75,4.4,29);
            for(int i=0;i<3;i++){
                double u=max(0,q-.14);
                V last=o.add(axis,u).add(UP,arc(u)).add(UP,.18*i-.18);
                line(pos,last,.064,0,c(ICE,.88),c(PLUM,0));
            }
        }
        case PIT -> {
            double r=size*(.18+.82*smooth(t/6));V foot=o.add(UP,.078);
            double fill=smooth((life-t)/13);
            Prism.field(pt(foot),r,t,fill,seed);
            ring(foot,X,Z,r,r,PLUM,.29*fill,0,TAU,62);
            ring(foot,X,Z,r,.23,VIOLET,.96*fill,0,TAU,64);
            for(int i=0;i<6;i++){
                double u=(t/12.+i*.33)%1;
                ring(foot.add(UP,i*.010),X,Z,r*(.24+u*.74),.17,0xe799ff,(1-u)*fill,t*.073+i,2.44,25);
            }
            V core=foot.add(UP,.55+.1*sin(t*.4));double a=t*.086;
            part(1,core,circ(X,Z,a),UP,circ(X,Z,a+PI/2),.82*fill);flare(core,1.52,.62*fill,PLUM);
            for(int j=0;j<20*detail;j++){
                double angle=j*2.4+t*(.034+rand(j)*.04);
                V radial=circ(X,Z,angle);V x=circ(X,Z,angle+PI/2);
                V loc=foot.add(radial,r*(.38+.56*rand(j+27))).add(UP,(.38+rand(-j)+.33*sin(t*.27+j))*fill);
                V y=circ(UP,radial,t*.16+j);
                part(2+j%9,loc,x,y,x.cross(y),(.16+.27*rand(j+117))*fill);
                if(j%3==0)arcLight(core,loc,.026,.87,j*31+(int)(t*.69),fill);
                if(j%3!=0)arcLight(loc,loc.add(UP,-(loc.y-foot.y)),.017,.44,j+(int)(t*.7),fill*.81);
            }
            for(int j=0;j<6;j++){
                V rad=circ(X,Z,j*TAU/6+t*.023);
                arcLight(foot.add(rad,r),foot.add(circ(X,Z,(j+1)*TAU/6+t*.023),r),.019,.56,j*175+(int)t,fill*.85);
            }
        }
        case ROCKET -> {
            V tip=o.add(f,size*clamp(t/FIST));double a=t*.43;
            V x=circ(right,up,a),y=circ(right,up,a+PI/2);
            Prism.wake(pt(tip),pt(f),.59,min(5,t*1.94),t,seed,true,118);
            arm(tip,x,y,f,false,5,10,0,0,2.22,true);
            ring(tip.add(f,-.32),right,up,.39,.17,VIOLET,.92,a,TAU,31);
            for(int i=0;i<12*detail;i++){
                V p=tip.add(circ(right,up,i*2.4),.15+.2*rand(i));
                line(p,p.add(f,-min(t*1.94,1.3+3.1*rand(i+27))),.048,.002,c(i%3==0?ICE:VIOLET,.89),c(PLUM,0));
            }
            for(int j=1;j<=4;j++)if(t>j*3){
                double age=t-j*3;
                ring(o.add(f,size*j*3/FIST),right,up,.42+age*.16,.115,VIOLET,.55*clamp(1-age/6),a,TAU,28);
            }
        }
        case FLASH -> {
            double len=beam(t),w=width(size)*(.47+.53*smooth(t/5));
            Prism.beam(sink,pt(o),pt(o.add(f,len)),w,t,life,seed,true);
            for(int i=0;i<38*detail;i++){
                double k=(rand(i+seed)+t*(.033+.045*rand(414+i)))%1;
                double a=i*2.4+t*.29+5*k;
                V radial=circ(right,up,a);
                V pos=o.add(f,len*k).add(radial,w*(1.15+.93*rand(i+303))*smooth(k*6));
                V side=circ(radial,f,a);
                part(2+i%6,pos,side,circ(right,up,a+PI/2),side.cross(circ(right,up,a+PI/2)),.145*sin(PI*k)*fade);
                Prism.gas(pt(pos),PLUM,.47,.77*fade);
            }
        }
        case BURST -> {
            Prism.blast(sink,pt(o),size,t,life,seed,true);
            for(int i=0;i<46*detail;i++){
                double a=i*2.4,b=rand(i+57),l=clamp(t/life);
                V radial=circ(right,f,a);
                V pos=o.add(radial,size*(.71+.97*b)*(1-exp(-t*.16))).add(UP,size*l*(4*rand(i+127)+.43-5*l));
                V side=circ(radial,UP,a+t*.38);
                V across=circ(right,f,a+PI/2);
                part(2+i%6,pos,side,across,side.cross(across),.31*(1-l));
            }
        }
        case CUT,SHIELD,IRON -> {
            Prism.wake(pt(o),pt(f),.44,1.3,t,seed,mode!=CUT,71);
            int color=mode==SHIELD?VIOLET:mode==IRON?0xffbe59:0xe74654;
            double u=clamp(t/life),r=.12+.88*sqrt(u);
            flare(o,.68*(1-u),.86,color);
            if(mode==SHIELD){
                ring(o,right,up,r,.17,color,1-u,t*.2,TAU,32);
                for(int j=0;j<4;j++)arcLight(o,o.add(circ(right,up,j*1.57),r),.021,.39,(int)t+j,1-u);
            }
            for(int i=0;i<19;i++){
                V v=circ(right,up,i*2.4).add(f,rand(i+306)-.4);
                V p=o.add(v,r*(rand(i)*.78+.29)).add(UP,-u*u*.62);
                line(p,p.add(v,-.22*(1-u)),.025*(1-u),0,c(color,1-u),c(ICE,.27));
            }
        }
        default -> {}
        }
    }
}
