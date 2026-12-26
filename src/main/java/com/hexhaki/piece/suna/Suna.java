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

/** Time in server ticks, distances in blocks. Angles in radians. */
public final class Suna {
    private Suna() {}
    public static final int WIND=860, CUT=861, FAN=862, ARC=863, PALM=864, STORM=865, ORB=866,
        BURST=867, PIT=868, DEATH=869, STREAM=870, SCATTER=871, DRY=872, SINK=873,
        CANCEL=875, WRAP=876, STOP=878;
    public static final int HOLD=14, AUTO=60, RANGE=30, PIT_LIFE=140, DEATH_CAST=80, DESERT=500;
    /** How long a cut lasts, and how long it is shown for: the sand it blows apart into settles after it. */
    public static final int CUT_LIFE=24, CUT_SHOWN=54;
    /** How long Ground Death is shown for: its last columns of sand have come down by then. */
    public static final int DEATH_SHOWN=124;
    /** How soon after it is thrown (ticks) a vortex can be let go and a pit made to erupt, by the same key pressed again. */
    public static final int LOOSE=8, ERUPT=30;
    public static final int[] COOLDOWN={120,180,300,440,1800};
    public static final int[] STRIKE={4,6,6,10,0};
    public static final int FLIGHT=42;
    public static final double[] FAN_ANGLES={-.54,-.18,.18,.54};
    public static double sat(double x){return Math.max(0,Math.min(1,x));}
    public static double ease(double x){x=sat(x);return x*x*(3-2*x);}
    public static double blade(double t){return Math.min(RANGE,Math.max(0,t*1.5));}
    public static double front(double t){return 35*sat((t-20)/52);}
    public static double secco(double t){return 35*sat((t-13)/39);}
    public static double stormRadius(double t){return .67+3.45*ease(t/48);}
    public static double power(boolean sand,boolean field){return field?1.38:sand?1.18:1;}
    public static double heal(int stacks){return 1-.16*Math.min(5,stacks);}
    public static double regen(int stacks){return 1-.14*Math.min(5,stacks);}
    public static boolean arc(double forward,double side,double reach){return forward>=-1e-6 && forward*forward+side*side<=reach*reach;}
    public static double jump(double depth){return 1-.95*sat(depth);}
    public static boolean heavy(int ticks){return ticks>=HOLD;}
    /**
     * How long C is held for Sables Pesado (ticks): the little vortex on the palm turns into the sphere from tick 12 and the sphere has
     * grown to its full size here (DuneArt.palm); let go before, the vortex is thrown.
     */
    public static final int CHARGE=30;
    public static final class Taps {
        private int n; private long last=-100;
        public boolean press(long t){
            if(t-last>7||t<last)n=0;
            last=t;
            if(++n!=3)return false;
            n=0;return true;
        }
    }
}
