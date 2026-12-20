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

/** Simulation ticks. The packet carries an absolute origin and a unit direction, or a displacement for the lob. */
public final class ForgeClock {
    private ForgeClock(){}
    public static final int IDLE=0, PUNCH=920, OPEN=921, SAW=922, THROW=923, ORB=924, PIT=925, LAUNCH=926,
        ROCKET=927, BOOTS=928, FORM=929, FIRE=930, FLASH=931, BURST=932, SHIELD=933, CUT=934, CLEAR=935, RETURN=936, IRON=937;
    public static final int[] LENGTH={14,17,16,22}, HIT={7,9,8,12}, COOLDOWN={120,240,200,500,2400};
    public static final int FLIGHT=700, CYCLE=20, OPEN_TICKS=29, LOB=16, ZONE=100, FIST=17, REBUILD=18;
    public static final int UNFOLD=30, FULL=58, HOLD=600, CHANNEL=32, RECOVER=39;
    public static final double SAW_RANGE=25, SAW_SPEED=1.8, FIELD=5, FIST_RANGE=32, RANGE=52;
    public static double clamp(double t){return Math.max(0,Math.min(1,t));}
    public static double smooth(double t){double v=clamp(t);return v*v*(3-2*v);}
    public static double raised(double t,double last){return t<10?Math.max(0,t):Math.max(0,Math.min(10,last-t));}
    public static double arc(double t){return 12*t*(1-t);}
    public static double power(double held){return .36+.64*clamp((held-UNFOLD)/(FULL-UNFOLD));}
    public static double beam(double t){return RANGE*clamp((t+1)/6);}
    public static double width(double power){return .78+power*.92;}
    public static int bladeTick(int index){return 11+index*4;}
    /** The fruit's sound events (assets/hexhaki/sounds/piece/jiki, registered by PieceSounds). */
    public static final String[] SOUNDS={"piece.jiki.ram","piece.jiki.strike","piece.jiki.return","piece.jiki.saw","piece.jiki.field",
        "piece.jiki.pulse","piece.jiki.fist","piece.jiki.rebuild","piece.jiki.boots","piece.jiki.charge","piece.jiki.beam","piece.jiki.burst"};
}
