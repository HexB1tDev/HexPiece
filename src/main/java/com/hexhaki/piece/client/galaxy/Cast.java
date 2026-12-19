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

final class Cast {
    static final int FIRE=212,HIT=219,END=300;
    static final double HEIGHT=12;
    static double lift(double t){
        if(t<=38 || t>=278)return 0;
        if(t<54){double x=(54-t)/16;return HEIGHT*(1-x*x);}
        if(t>258){double x=(t-258)/20;return HEIGHT*(1-x*x);}
        return HEIGHT;
    }
    record Shot(V eye,V focus,double roll){}
    static Shot camera(double t,V hand,V target,double pitch){
        double lift=lift(t);
        V feet=Y.mul(lift),pivot=feet.add(0,1.22,0);
        double glance=smooth(2,23,t),brace=smooth(27,39,t);
        V eye=new V(.75+glance*.35,1.28+glance*.47,-2.36+glance*1.14);
        V focus=Y.mul(1.11).mix(new V(.14,1.36,-.16),glance);
        eye=eye.mix(new V(1.48,.63,-3.69),brace);
        focus=focus.mix(Y.mul(.89),brace);
        double roll=-2.5*glance;
        if(t>=38 && t<209){
            double jump=smooth(38,54,t),reveal=smooth(52,106,t),turn=smooth(59,162,t);
            double distance=lerp(3.98,9.3,jump)+25.1*reveal;
            double az=lerp(-1.19,-.43,turn);
            double high=.63-3.1*jump+3.26*reveal;
            roll=-2.5+5*jump-5*turn;
            // Keep the entire transfer in the shot until the last star reaches the wrist.
            double follow=smooth(151,187,t),dive=smooth(185,203,t);
            double camDist=distance*pow(11.9/distance,follow)*pow(2.62/11.9,dive);
            eye=orbit(lerp(az,-.71,follow)).mul(camDist).add(0,lift+lerp(high,1.52,follow),0);
            focus=Y.mul(lift+.89+.52*jump+5.88*smooth(54,82,t)+1.06*smooth(104,135,t)-2.57*follow);
            V anchor=feet.add(0,1.29,0).mix(hand,.48);
            focus=focus.mix(anchor,smooth(182,201,t));
            focus=focus.add(1.0*sin(PI*dive),.25*sin(PI*dive),.93*sin(PI*dive));
            double close=smooth(200,209,t);
            eye=eye.mix(feet.add(1.56,1.5,-1.34),close);
            roll+=4*follow;
        }
        if(t>=209){
            double trail=smooth(210,226,t),wide=smooth(221,249,t);
            V offset=new V(lerp(1.55,5.18,trail)+1.88*wide,lerp(.6,1.4,trail)+.44*wide,
                lerp(2.45,4.95,trail)+1.55*wide).rx(-pitch*.40);
            eye=pivot.add(offset);
            double distance=target.sub(pivot).len();
            double forward=min(5.65,distance*.25);
            focus=pivot.mix(target,min(.46,(forward+wide*1.5)/max(1,distance)));
            focus=focus.add(0,-.42+.90*smooth(217,233,t),0);
            double shake=.091*exp(-abs(t-HIT)*.20)+.055*exp(-abs(t-FIRE)*.42);
            eye=eye.add(shake*sin(5*t),shake*cos(4.2*t),0);
            roll=-3.6*exp(-abs(t-HIT)*.09)*cos(.6*t);
            double land=smooth(248,270,t),out=smooth(282,300,t);
            eye=eye.mix(feet.add(2.42,1.47,4.17),land);
            focus=focus.mix(feet.add(0,.93,0),land);
            eye=eye.mix(Y.mul(1.62).add(Z.mul(4).rx(-pitch)),out);
            focus=focus.mix(Y.mul(1.62),out);
        }
        return new Shot(eye,focus,roll);
    }
}
