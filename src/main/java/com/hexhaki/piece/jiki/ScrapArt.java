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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.FireMesh.Sink;
import static com.hexhaki.piece.jiki.ForgeClock.*;
import static java.lang.Math.*;
import com.hexhaki.piece.radiance.Prism;

/** All points are camera relative. Local X runs toward the wearer's right. Angles in radians. */
public final class ScrapArt {
    public record V(double x,double y,double z){
        public V add(V v){return new V(x+v.x,y+v.y,z+v.z);}
        public V add(V v,double k){return new V(x+v.x*k,y+v.y*k,z+v.z*k);}
        public V mul(double k){return new V(x*k,y*k,z*k);}
        public V cross(V v){return new V(y*v.z-z*v.y,z*v.x-x*v.z,x*v.y-y*v.x);}
        public double dot(V v){return x*v.x+y*v.y+z*v.z;}
        public V unit(){return mul(1/max(1e-8,sqrt(dot(this))));}
    }
    /** The boxes and poses read ahead of the first arm: naming {@link Foundry}'s tables has them read. */
    public static void ahead(){com.hexhaki.piece.Shelf.later(()->{if(Foundry.RIG[0]==null)throw new IllegalStateException("no rig");});}
    static final V UP=new V(0,1,0), X=new V(1,0,0), Z=new V(0,0,1), LIGHT=new V(-.44,.81,.39), LIGHT_DOWN=new V(-.44,-.81,.39);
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
    /** First person: the shoulder bone's own move undone (rig pixel space, 3x4), so the arm keeps the game's arm pose; else null. */
    private double[] rebase;
    /** How far the arm has broken apart (0 whole, 1 scattered away): the powers switched off or back on. */
    private double broken;
    /** The legs the boots are drawn on, each {sole, right, up, ahead} as the body holds it; null for the upright figure at the feet. */
    private V[][] legs;
    /**
     * The forearm's frame {shoulder line, right, up, ahead} once the elbow is bent (the frame the forearm, the fist and the cannon are drawn
     * on, so a held item stays in the fist as the game bends it with the forearm); null: the whole arm on the shoulder's frame.
     */
    private V[] fore;
    /** How far the next beam reaches before a block stops it. */
    private double reach=RANGE;
    /** The world's light on the scrap (0 to 1): the metal alone takes it, never a glow, a flame or a charge. */
    private double lit=1;
    /** The scrap drawn from here on stands in {@code light} (0 to 1; 1 as it is made: the effects thrown from the arm). */
    public ScrapArt lit(double light){lit=clamp(light);return this;}
    /** Drawn on a screen's figure (y down, seen straight along the depth, no eye at the origin): every side drawn, lit from above. */
    private boolean flat;
    /** The next beam stops {@code r} blocks out (the first block in its way); {@link ForgeClock#RANGE} in the open. */
    public void reach(double r){reach=max(0,min(RANGE,r));}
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
            if(!flat&&n.dot(a)>=0)continue;
            double light=.81+.4*n.unit().dot(flat?LIGHT_DOWN:LIGHT);
            int k=shade(base,light*lit);quad(a,b,d,e,k,k);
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
            // the forearm, the fist and the cannon (every group past the upper arm's) ride the bent forearm's frame
            boolean lower=group>0&&fore!=null&&!projectile;
            V o=lower?fore[0]:at,ri=lower?fore[1]:right,uu=lower?fore[2]:up,fw=lower?fore[3]:forward;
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
                    if(!projectile&&rebase!=null){
                        double[] q=rebased(rx,ry,rz);rx=q[0];ry=q[1];rz=q[2];
                    }
                    if(!projectile&&broken>0){
                        // the arm breaking apart: each piece thrown off its own pivot, tumbling, shrinking and falling
                        double u=smooth(broken*1.25-rand(j+404)*.25);
                        double cx=-m[3]/16,cy=m[7]/16-1.375,cz=-m[11]/16;
                        double ox=rx-cx,oy=ry-cy,oz=rz-cz,spin=u*(2+3*rand(j+90))*(rand(j+5)<.5?-1:1);
                        double cs=cos(spin),sn=sin(spin),shrink=1-.55*u-.45*smooth((u-.7)/.3);
                        double tx=(ox*cs-oz*sn)*shrink,tz=(ox*sn+oz*cs)*shrink,ty=oy*shrink;
                        double fly=u*(.5+1.3*rand(j+33));
                        rx=cx+tx+fly*(rand(j+61)-.15);ry=cy+ty+fly*(rand(j+12)*.9-.2)-u*u*1.7;rz=cz+tz+fly*(rand(j+48)-.5);
                    }
                    pts[i]=o.add(ri,rx*factor).add(uu,ry*factor).add(fw,rz*factor);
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
    /** The rocket boots on the two feet of an upright figure standing at {@code feet}, facing {@code f}. */
    void shoes(V feet,V right,V f,double t){
        for(int s:new int[]{-1,1})shoe(feet.add(right,s*.137),right,UP,f,s,t);
    }
    /**
     * One rocket boot ({@code s} 1 the right foot, -1 the left): {@code o} the middle of the sole, {@code right} toward the wearer's right,
     * {@code up} up the leg and {@code f} ahead of the foot, as the leg is held (their length the figure's scale). The boot is built on the
     * leg's own frame, so it stays on the foot through any pose; its jet runs out of the sole straight down the leg, the thrust's line.
     */
    void shoe(V o,V right,V up,V f,int s,double t){
        block(o.add(up,.082).add(f,.023),right,up,f,.269,.23,.356,0x35384a);
        block(o.add(up,.23),right,up,f,.28,.16,.29,0x712e39);
        block(o.add(up,.287),right,up,f,.294,.047,.318,0xc7803b);
        block(o.add(up,.06).add(f,.152),right,up,f,.26,.12,.12,0xa84b43);
        block(o.add(up,.134).add(f,.186),right,up,f,.24,.028,.043,0xf4a133);
        block(o.add(up,.014),right,up,f,.279,.046,.33,0x171629);
        V q=o.add(right,s*.138).add(up,.17).add(f,-.052);
        part(6,q,f.mul(s),up,right.mul(s),.114);
        V jet=o.add(f,-.058).add(up,-.037);
        block(jet,right,up,f,.188,.132,.209,0x5c5663);
        block(jet.add(up,-.041),right,up,f,.204,.043,.223,0xe68c38);
        jet=jet.add(up,-.058);
        V along=up.unit(),side=right.unit(),ahead=f.unit();
        double len=1.22+.16*cos(t*2.3+s)+.1*sin(t*4.6);
        V end=jet.add(along,-len);
        Prism.wake(pt(jet),pt(along),.155,len,t,s,false,57);
        line(jet,end,.152,0,c(0xff7936,.99),c(0xfc4821,.03));
        line(jet,end.add(along,.32),.085,0,c(0xffffef,1),c(0xffbe40,.45));flare(jet,.36,.78,EMBER);
        for(int i=0;i<19*detail;i++){
            double u=(rand(i+s*4)+.107*t)%1;
            V v=circ(side,ahead,i*3.5+t*.34);
            V a=jet.add(along,-u*len*1.29).add(v,.043+u*.19);
            line(a,a.add(along,-.22*rand(i-24)),.016,0,c(i%2==0?EMBER:0xffeb84,1-u),c(EMBER,.04));
        }
    }
    /** The pose a gesture holds the arm in at tick {@code t}: {clip, tick, jaws split, fist scattered, barrel tilted toward the aim}. */
    static double[] pose(int kind,int id,double t){
        double clip=0,tick=0,split=0,scatter=0,tilt=0;
        if(kind==PUNCH){clip=id+1;tick=t;}
        if(kind==OPEN||kind==THROW||kind==LAUNCH){
            clip=5;tick=raised(t,kind==OPEN?OPEN_TICKS:kind==THROW?22:10+FIST+REBUILD+10);
            tilt=smooth(tick/10);
            if(kind==OPEN)split=smooth((t-7)/4)*smooth((23-t)/4);
            if(kind==LAUNCH&&t>=10)scatter=1-smooth((t-10-FIST)/REBUILD);
        }
        if(kind==FORM||kind==FIRE||kind==RETURN){
            clip=5;tick=cannonTick(kind,t);
            tilt=smooth(min(tick,107-tick)/12);
        }
        return new double[]{clip,tick,split,scatter,tilt};
    }
    /**
     * The cannon clip's tick for the beam's three gestures: raised and unfolded while charging, the recoil as it fires and then light kicks
     * of it for as long as the beam runs on, folded away after.
     */
    public static double cannonTick(int kind,double t){
        return kind==FORM?min(57.9,t):kind==FIRE?t<CHANNEL?58+10*clamp(t/CHANNEL):68-1.8*(1-cos((t-CHANNEL)*TAU/7)):68+t;
    }
    /** When the charge appears in the cannon's mouth (ticks into the charge): the barrel has run out to its length by then. */
    public static final int CHARGE=28;
    private static final double[][][] MOUTH=new double[2][][];
    /**
     * The middle of the cannon's mouth at a tick of the cannon clip, in the rig's frame (x toward the wearer's right, y up from the
     * shoulder line, z ahead): the centre of the ring of its foremost pieces, so the charge and the beam sit in the barrel's own mouth
     * through the unfolding and the recoil.
     */
    public static double[] mouth(boolean slim,double tick){
        double[][] m=mouths(slim?1:0);
        int a=max(0,min(m.length-1,(int)floor(tick))),b=min(m.length-1,a+1);double f=clamp(tick-a);
        return new double[]{m[a][0]+(m[b][0]-m[a][0])*f,m[a][1]+(m[b][1]-m[a][1])*f,m[a][2]+(m[b][2]-m[a][2])*f};
    }
    private static synchronized double[][] mouths(int which){
        if(MOUTH[which]!=null)return MOUTH[which];
        var rig=Foundry.RIG[which];var track=rig.poses()[5];
        double[][] out=new double[track.length][];
        for(int t=0;t<track.length;t++){
            float[] m=track[t];double front=-1e9;
            for(int pass=0;pass<2;pass++){
                double x0=1e9,x1=-1e9,y0=1e9,y1=-1e9;
                for(int j=0;j<rig.bodies().length;j++){
                    var bone=rig.bodies()[j];int o=j*12;
                    // the glow, and the pieces still folded away to nothing ahead of the barrel, are not its mouth
                    if(bone.group()==3||abs(m[o])+abs(m[o+1])+abs(m[o+2])<.02)continue;
                    for(var box:bone.boxes()){
                        float[] v=box.vertices();
                        for(int i=0;i<24;i+=3){
                            double x=v[i],y=v[i+1],z=v[i+2];
                            double rz=-(m[o+8]*x+m[o+9]*y+m[o+10]*z+m[o+11])/16;
                            if(pass==0){front=max(front,rz);continue;}
                            if(rz<front-.25)continue;
                            double rx=-(m[o]*x+m[o+1]*y+m[o+2]*z+m[o+3])/16,ry=(m[o+4]*x+m[o+5]*y+m[o+6]*z+m[o+7])/16-1.375;
                            x0=min(x0,rx);x1=max(x1,rx);y0=min(y0,ry);y1=max(y1,ry);
                        }
                    }
                }
                if(pass==1)out[t]=new double[]{(x0+x1)/2,(y0+y1)/2,front};
            }
        }
        return MOUTH[which]=out;
    }
    /** A rig point carried by {@link #rebase}. */
    double[] rebased(double rx,double ry,double rz){
        double[] b=rebase;double px=-rx*16,py=(ry+1.375)*16,pz=-rz*16;
        return new double[]{-(b[0]*px+b[1]*py+b[2]*pz+b[3])/16,(b[4]*px+b[5]*py+b[6]*pz+b[7])/16-1.375,-(b[8]*px+b[9]*py+b[10]*pz+b[11])/16};
    }
    /** The rebase for a tick of a clip: the shoulder bone's pose at rest times the inverse of its pose now (rig pixel space). */
    static double[] undoShoulder(boolean slim,int clip,double time){
        var rig=Foundry.RIG[slim?1:0];var track=rig.poses()[clip];
        int tick=max(0,min(track.length-1,(int)time));double p=clamp(time-tick);
        float[] a=track[tick],b=track[min(tick+1,track.length-1)],r=rig.poses()[0][0];
        double[] m=new double[12];for(int h=0;h<12;h++)m[h]=a[h]+(b[h]-a[h])*p;
        double A=m[5]*m[10]-m[6]*m[9],B=m[6]*m[8]-m[4]*m[10],C=m[4]*m[9]-m[5]*m[8];
        double det=m[0]*A+m[1]*B+m[2]*C;if(abs(det)<1e-9)return null;
        double[] inv={A/det,(m[2]*m[9]-m[1]*m[10])/det,(m[1]*m[6]-m[2]*m[5])/det,0,
            B/det,(m[0]*m[10]-m[2]*m[8])/det,(m[2]*m[4]-m[0]*m[6])/det,0,
            C/det,(m[1]*m[8]-m[0]*m[9])/det,(m[0]*m[5]-m[1]*m[4])/det,0};
        for(int i=0;i<3;i++)inv[i*4+3]=-(inv[i*4]*m[3]+inv[i*4+1]*m[7]+inv[i*4+2]*m[11]);
        double[] out=new double[12];
        for(int i=0;i<3;i++){
            for(int k=0;k<4;k++){
                double v=r[i*4]*inv[k]+r[i*4+1]*inv[4+k]+r[i*4+2]*inv[8+k];
                out[i*4+k]=k==3?v+r[i*4+3]:v;
            }
        }
        return out;
    }
    /**
     * The wearer's arm frame: {shoulder line, right, up, ahead}. {@code dir} is where the body faces, pitched toward the aim; the arm
     * turns with the body and only its barrel tilts up or down toward the aim.
     */
    public static V[] frame(V feet,V dir,int kind,int id,double t){
        double flat=hypot(dir.x,dir.z); V f=flat<.0001?Z:new V(dir.x/flat,0,dir.z/flat),right=f.cross(UP);
        double tilt=pose(kind,id,t)[4];
        V z=f.add(dir.add(f,-1),tilt).unit(),y=right.cross(z);
        return new V[]{feet.add(UP,1.375),right,y,z};
    }
    /** Where the beam leaves the cannon (camera relative, like {@code feet}) for a beam gesture at tick {@code t}. */
    public static V muzzle(V feet,V dir,boolean slim,int kind,double t){
        V[] fr=frame(feet,dir,kind,0,t);double[] q=mouth(slim,cannonTick(kind,t));
        return fr[0].add(fr[1],q[0]).add(fr[2],q[1]).add(fr[3],q[2]+.05);
    }
    /** The barrel's axis (unit) for a beam gesture: the frame's ahead. */
    public static V barrel(V dir,int kind,double t){
        return frame(new V(0,0,0),dir,kind,0,t)[3];
    }
    public void wearer(V feet,V dir,boolean slim,int kind,int id,double t,double size,boolean first){
        wearer(feet,dir,slim,kind,id,t,size,first,0);
    }
    /** The scrap arm on its wearer, {@code broken} of the way apart (0 whole). */
    public void wearer(V feet,V dir,boolean slim,int kind,int id,double t,double size,boolean first,double broken){
        V[] fr=frame(feet,dir,kind,id,t);
        V base=fr[0],right=fr[1],y=fr[2],z=fr[3];
        if(first)base=base.add(UP,-.1).add(z,.18);
        rebase=null;
        draw(base,right,y,z,feet,slim,kind,id,t,first?.78:1,!first,broken);
    }
    /** Whether a gesture moves the arm by a clip of the rig's own (the fists, the jaws, the lob, the rocket fist, the cannon). */
    public static boolean rigged(int kind){return pose(kind,0,0)[0]!=0;}
    /**
     * The scrap arm in the third person on the frame {@code at}, {@code right}, {@code up}, {@code ahead} (the shoulder line and its frame,
     * their length the figure's scale), and the rocket boots on {@code legs} (each leg's {sole, right, up, ahead}; null draws them upright
     * at {@code feet}).
     */
    public void worn(V at,V right,V up,V ahead,V feet,boolean slim,int kind,int id,double t,double broken,V[][] legs){
        worn(at,right,up,ahead,null,1,feet,slim,kind,id,t,broken,legs);
    }
    /**
     * As {@link #worn(V,V,V,V,V,boolean,int,int,double,double,V[][])}, the forearm on its own bent frame {@code fore} (null: unbent) and the
     * arm drawn {@code size} times its own size about the shoulder line.
     */
    public void worn(V at,V right,V up,V ahead,V[] fore,double size,V feet,boolean slim,int kind,int id,double t,double broken,V[][] legs){
        rebase=null;this.legs=legs;this.fore=fore;
        try{draw(at,right,up,ahead,feet,slim,kind,id,t,size,true,broken);}
        finally{this.legs=null;this.fore=null;}
    }
    /**
     * The scrap arm at rest on a figure drawn in a screen, as {@link #worn} draws it in the world: the frame is the figure's own on the
     * screen (y down, the depth toward the viewer).
     */
    public void figure(V at,V right,V up,V ahead,V[] fore,boolean slim,double t,double broken){
        flat=true;
        try{worn(at,right,up,ahead,fore,HELD,at,slim,IDLE,0,t,broken,null);}
        finally{flat=false;}
    }
    /**
     * The rocket boots alone, the arm left the wearer's own: on {@code legs} (each leg's {sole, right, up, ahead}), or upright at
     * {@code feet} facing {@code dir} when the legs were not read.
     */
    public void boots(V feet,V dir,double t,V[][] legs){
        V f=new V(dir.x,0,dir.z);f=f.dot(f)<1e-8?new V(0,0,1):f.unit();
        V right=f.cross(UP).unit();
        if(legs==null)shoes(feet,right,f,t);
        else for(int i=0;i<2;i++)shoe(legs[i][0],legs[i][1],legs[i][2],legs[i][3],i==0?-1:1,t);
    }
    /**
     * The arm's size while it rides the body's own arm: its fist's grip (the middle of the fingers' curl) then sits where the game holds an
     * item in the hand (the fist's centre, 8.5 pixels down the arm), so a held sword or tool goes through the scrap fist; the arm's own
     * gestures (the fists, the jaws, the rocket fist, the cannon) are drawn at full size.
     */
    public static final double HELD=.8;
    /**
     * The scrap arm seen in the first person, in place of the game's own arm: {@code at} is the game arm's shoulder line and {@code right},
     * {@code up}, {@code ahead} its frame as the game poses its arm (its swing and sway included). The shoulder's own move is undone so the
     * forearm, fist and cannon hold the game arm's place; the hand's move for the gesture (style/HandMoves) turns it toward the aim.
     */
    public void hand(V at,V right,V up,V ahead,boolean slim,int kind,int id,double t,double size,double scale,double broken){
        if(kind==RETURN){
            // the cannon falls apart where it fired, and the arm pulls itself back together in its own place
            if(t<16){broken=max(broken,smooth(t/14));kind=FIRE;t=CHANNEL;}
            else{broken=max(broken,1-smooth((t-18)/16));kind=IDLE;}
        }
        double[] p=pose(kind,id,t);
        rebase=p[0]==0?null:undoShoulder(slim,(int)p[0],p[1]);
        try{draw(at,right,up,ahead,at,slim,kind,id,t,scale,false,broken);}
        finally{rebase=null;}
    }
    /**
     * The cannon's mouth and the barrel's axis (unit) in the first person, on the frame {@link #hand} is given: the charge sits there and,
     * for the wearer's own view, the beam leaves it along the look.
     */
    /**
     * The first-person arm's size against the third person's for a gesture at tick {@code t}: the arm at {@code arm} (its fist where the
     * game's own fist is), the cannon drawn down to {@code cannon} as it forms so it keeps to the lower right of the view.
     */
    public static double handScale(int kind,double t,double arm,double cannon){
        if(kind==FORM)return arm+(cannon-arm)*smooth(t/14);
        return kind==FIRE||kind==RETURN&&t<16?cannon:arm;
    }
    public V[] handMouth(V at,V right,V up,V ahead,boolean slim,int kind,double t,double scale){
        double[] p=pose(kind,0,t);
        rebase=p[0]==0?null:undoShoulder(slim,(int)p[0],p[1]);
        try{
            double[] q=mouth(slim,p[1]);
            V o=place(at,right,up,ahead,scale,q[0],q[1],q[2]+.05);
            V ax=place(at,right,up,ahead,scale,q[0],q[1],q[2]+1).add(place(at,right,up,ahead,scale,q[0],q[1],q[2]),-1).unit();
            return new V[]{o,ax};
        }finally{rebase=null;}
    }
    private V place(V base,V right,V y,V z,double fct,double rx,double ry,double rz){
        if(rebase!=null){double[] q=rebased(rx,ry,rz);rx=q[0];ry=q[1];rz=q[2];}
        return base.add(right,rx*fct).add(y,ry*fct).add(z,rz*fct);
    }
    private void draw(V base,V right,V y,V z,V feet,boolean slim,int kind,int id,double t,double fct,boolean boots,double broken){
        double[] p=pose(kind,id,t);
        int clip=(int)p[0];double tick=p[1],split=p[2],scatter=p[3];
        if(broken>=1)return;
        this.broken=clamp(broken);
        try{arm(base,right,y,z,slim,clip,tick,split,scatter,fct,false);}
        finally{this.broken=0;}
        if(broken>=.99)return;
        V f=new V(z.x,0,z.z);f=f.dot(f)<1e-8?z:f.unit();
        if(kind==BOOTS&&boots){
            if(legs==null)shoes(feet,right,f,t);
            else for(int i=0;i<2;i++)shoe(legs[i][0],legs[i][1],legs[i][2],legs[i][3],i==0?-1:1,t);
        }
        if(kind==PUNCH){
            double u=(t-HIT[id]+3)/6;
            if(u>0&&u<1)ring(base.add(f,.56).add(UP,-.25),right,f.add(UP,id==3?-1.4:.24).unit(),1.08,.15,0xffb779,.53*sin(PI*u),.62+u*1.6,1.67,22);
        }
        if(kind==FORM&&t>=CHARGE){
            // the charge forms in the cannon's own mouth once the barrel has run out: a spark there that swells as it builds
            double a=(.035+.34*smooth((t-CHARGE)/36))*fct;
            double[] q=mouth(slim,tick);
            V o=place(base,right,y,z,fct,q[0],q[1],q[2]+.05+a/fct*.85);
            V ax=place(base,right,y,z,fct,q[0],q[1],q[2]+1).add(place(base,right,y,z,fct,q[0],q[1],q[2]),-1).unit();
            V side=ax.cross(abs(ax.y)>.98?Z:UP).unit(),lift=side.cross(ax);
            ball(o,side,lift,ax,a,t);
        }
        if(kind==OPEN&&split>.01){
            V port=place(base,right,y,z,fct,.41,.08,.48);
            V sx=place(base,right,y,z,fct,1.41,.08,.48).add(port,-1),sy=place(base,right,y,z,fct,.41,1.08,.48).add(port,-1),
                sz=place(base,right,y,z,fct,.41,.08,1.48).add(port,-1);
            double k=sqrt(sx.dot(sx));sx=sx.unit();sy=sy.unit();sz=sz.unit();
            // Both jaws pivot out on connected brass slides.
            for(int side:new int[]{-1,1}){
                V stem=port.add(sx,.091*side*k);
                block(stem,sx,sy,sz,.041*k,(.14+.35*split)*k,.061*k,0xaa6932);
                for(int sign:new int[]{-1,1}){
                    V hinge=stem.add(sy,sign*(.063+.17*split)*k);
                    block(hinge,sx,sy,sz,.073*k,.071*k,.158*k,0x514761);
                    block(hinge.add(sx,side*.039*k),sx,sy,sz,.021*k,.046*k,.067*k,0xe29b45);
                }
            }
            flare(port.add(sz,.4*k),.17*split*k,.65,VIOLET);
        }
        if(kind==LAUNCH&&scatter>0){
            V o=place(base,right,y,z,fct,.41,.09,.67);
            flare(o,.179*fct,.78,VIOLET);
            if(t>10+FIST)ring(o,right,y,.48*scatter*fct,.053*fct,VIOLET,.77,t*.31,4.1,26);
        }
    }

    /** A flat disc round {@code o} in the plane of {@code x} and {@code y}: {@code in} at its middle fading to {@code out} at its rim. */
    void disc(V o,V x,V y,double r,int in,int out,int count){
        V last=x;
        for(int i=1;i<=count;i++){
            V d=circ(x,y,TAU*i/count);
            quad(o,o,o.add(d,r),o.add(last,r),in,out);
            last=d;
        }
    }
    /** The floor's colour in eight shades from its shadow to its dust, for the puffs it throws up. */
    static int[] shades(int colour){
        int[] out=new int[8];
        for(int i=0;i<8;i++)out[i]=FireMesh.mix(FireMesh.mix(colour,0x120e0c,.7),FireMesh.mix(colour,0xf4efe8,.35),i/7.);
        return out;
    }
    /**
     * The floor broken under a blast ({@code foot}: the floor beneath it, camera relative): a crater scorched into it, its rim glowing
     * violet as it cools; a ring of shock running out over the floor and a wider heave behind it; dust of the floor's own colour rolling up
     * behind the shock; chunks of the floor thrown up all round, tumbling and falling back. {@code size} is the blast's reach.
     */
    public void quake(V foot,int colour,double t,double size,int seed,int life){
        double end=clamp((life-t)/14);
        if(end<=0)return;
        double crater=size*.62;
        int soot=FireMesh.mix(colour,0x15101a,.75);
        disc(foot.add(UP,.03),X,Z,crater*(.55+.45*smooth(t/3)),c(soot,.86*end),c(soot,0),36);
        ring(foot.add(UP,.04),X,Z,crater*.92,.42,VIOLET,.9*clamp(1-t/34)*end,0,TAU,44);
        ring(foot.add(UP,.05),X,Z,crater*.92,.12,0xffd6a0,.8*clamp(1-t/16)*end,0,TAU,44);
        for(int k=0;k<2;k++){
            double u=clamp((t-k*4)/(16+k*9));
            if(u<=0||u>=1)continue;
            double r=crater+size*(2.3+k*1.7)*(1-pow(1-u,2.4));
            FireMesh.ring(sink,foot.x,foot.y+.08,foot.z,0,1,0,r,.55+.12*r,.35+.05*r,k==0?0xf2e6ff:FireMesh.mix(colour,0xffffff,.35),
                (k==0?.8:.45)*(1-u));
        }
        FireMesh.palette(shades(colour));
        try{
            // dust billowing low behind the shock, spreading and thinning as it rolls out
            int n=(int)(44*detail);
            for(int i=0;i<n;i++){
                double a=TAU*(i+rand(seed+i))/n,u=clamp((t-1-3*rand(seed+i*7))/30);
                if(u<=0)continue;
                // a wall of dust riding just behind the shock front, its billows overlapping into one rolling ring
                double r=crater*.8+size*(1.1+1.1*rand(seed+i*3))*(1-pow(1-u,2.2));
                double big=(.5+.08*size)*(.7+.6*rand(seed+i*11))*(.55+1.15*sqrt(u));
                FireMesh.puff(sink,foot.x+cos(a)*r,foot.y+big*.3+u*1.1,foot.z+sin(a)*r,big,cos(a),.25,sin(a),.35,.1,
                    .62+.3*rand(seed+i*13),.05,false,.55*pow(1-u,1.4)*end,t,seed+i);
            }
        }finally{FireMesh.palette(FireMesh.BAND);}
        int chunks=(int)(36*detail);
        for(int i=0;i<chunks;i++){
            double flight=t-rand(seed*3+i*17)*2.5;
            if(flight<0)continue;
            double lift=.3+.36*rand(seed+i*13),h=lift*flight-.045*flight*flight;
            if(h<-.25)continue;
            double a=TAU*rand(seed*3+i),d=crater*.4+size*(.25+.55*rand(seed+i*5))*(1-exp(-flight*.1));
            V at=foot.add(new V(cos(a),0,sin(a)),d).add(UP,max(0,h)+.08);
            double spin=flight*(.18+.32*rand(i+seed))*(rand(i+2)<.5?-1:1);
            V x=circ(X,Z,a+spin),w=circ(X,Z,a+spin+PI/2),y=circ(UP,w,spin*1.3);
            double s=(.28+.44*rand(seed+i*19))*max(.8,size/5);
            block(at,x,y,x.cross(y),s,s*.72,s*.9,shade(colour,.62+.5*rand(i+seed*7)));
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
            double len=min(beam(t),reach),w=width(size)*(.47+.53*smooth(t/5));
            Prism.beam(sink,pt(o),pt(o.add(f,len)),w,t,life,seed,true);
            if(reach<RANGE-.01&&beam(t)>=reach){
                // where a block stops it the beam splashes: a white-hot flare and a ring of shock on the struck face
                V hit=o.add(f,len);
                flare(hit,1.1*w,.9*fade,VIOLET);flare(hit,.5*w,.95*fade,ICE);
                ring(hit,right,up,w*(1.1+.25*sin(t*1.7)),.22,0xf2e6ff,.7*fade,t*.37,TAU,26);
                for(int i=0;i<14*detail;i++){
                    double k=(rand(i+seed*5)+t*.21)%1;
                    V spray=circ(right,up,i*2.4+t*.4).add(f,-.6-rand(i+9)*.8).unit();
                    V a=hit.add(spray,.2+k*w*1.6);
                    line(a,a.add(spray,.35*(1-k)),.03*(1-k),0,c(i%3==0?ICE:VIOLET,(1-k)*fade),c(PLUM,0));
                }
            }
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
