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
    /** The kinds (PUNCH, the first of them, is no longer sent: the attack button is the game's own). */
    public static final int IDLE=0, PUNCH=920, OPEN=921, SAW=922, THROW=923, ORB=924, PIT=925, LAUNCH=926,
        ROCKET=927, BOOTS=928, FORM=929, FIRE=930, FLASH=931, BURST=932, SHIELD=933, CUT=934, CLEAR=935, RETURN=936, IRON=937, BORE=938;
    /**
     * Damned Punk's beam eats into the block that stops it every BORE_EVERY ticks once its head is there (a ball of BORE_SIZE blocks plus
     * BORE_GROWTH times the charge), so it works its way through a wall a block or so at a time; its final blast tears a crater of
     * CRATER plus CRATER_GROWTH times the charge. Both grow back as every crater does (server/Craters).
     */
    public static final int BORE_EVERY=4;
    public static final double BORE_SIZE=1.2, BORE_GROWTH=.6, CRATER=2.4, CRATER_GROWTH=2.4;
    public static final int[] COOLDOWN={120,240,200,500,2400};
    /**
     * The jaws' whole gesture; the scrap thrown on the lob's THROW_AT, LOB in the air, the dynamo up for ZONE with a pulse every PULSE; told, or
     * at the end of its time, it is drawn in for CRUSH and goes off. The fist leaves on FIST_AT, is out for FIST, and is JOINED on its arm again
     * that long after it is home.
     */
    public static final int FLIGHT=700, OPEN_TICKS=22, THROW_AT=7, THROW_TICKS=16, LOB=14, ZONE=100, PULSE=10, CRUSH=7, FIST_AT=7, FIST=15, JOINED=7;
    /** The longest the fist may take home (its user carried far off): then it is back on the arm all the same. */
    public static final int FIST_LOST=50;
    /** What a message of the kinds SAW, PIT and ROCKET tells (its bx): let go; stopped (a saw biting, the dynamo drawn in); on its way home; gone (the dynamo's blast). */
    public static final int OUT=0, STOPPED=1, HOME=2, GONE=3;
    /** How long a saw bites into what stopped it before it lets go. */
    public static final int BITE=8;
    /** How sharply a saw bends toward the foe nearest its line (radians a tick), how fast it is drawn home, how fast the fist is (blocks a tick). */
    public static final double SAW_TURN=.06, SAW_HOME=1.9, FIST_HOME=2.4;
    /** Damned Punk: the barrel run out, its full strength, the longest it can be held, the recoil's length, the folding away after. */
    public static final int UNFOLD=30, FULL=58, HOLD=600, CHANNEL=32, RECOVER=39;
    /** Its beam fires for as long as the charge was held, within these (ticks), and only then explodes. */
    public static final int BEAM_LEAST=40, BEAM_MOST=140;
    /** When the beam's steady roar takes over from the sound of its letting go (ticks into it; tools/owner_sounds.py). */
    public static final int BEAM_ON=44;
    public static final double SAW_RANGE=25, SAW_SPEED=1.7, FIELD=5, FIST_RANGE=32, RANGE=52;
    public static double clamp(double t){return Math.max(0,Math.min(1,t));}
    public static double smooth(double t){double v=clamp(t);return v*v*(3-2*v);}
    /** How high over the straight line the thrown scrap is, {@code t} (0 to 1) of its way. */
    public static double arc(double t){return 12*t*(1-t);}
    public static double power(double held){return .36+.64*clamp((held-UNFOLD)/(FULL-UNFOLD));}
    public static double beam(double t){return RANGE*clamp((t+1)/6);}
    /** How long the beam of a charge held {@code held} ticks fires before its explosion. */
    public static int lasts(double held){return (int)Math.max(BEAM_LEAST,Math.min(BEAM_MOST,held));}
    /** The charge's pitch, rising for as long as holding on still makes the beam longer. */
    public static double tone(double held){return .94+.34*smooth(held/BEAM_MOST);}
    public static double width(double power){return .78+power*.92;}
    public static int bladeTick(int index){return 7+index*4;}
    /** How far the beam swings toward the look each tick while it fires (radians): it follows the aim, heavily. */
    public static final double TURN=Math.toRadians(5);
    /**
     * {@code from} turned toward {@code to} by at most {@code most} radians (both unit vectors, x y z): the beam's aim a tick later.
     * The server's hits and every client's beam take the same steps.
     */
    public static double[] turn(double[] from,double[] to,double most){
        double dot=Math.max(-1,Math.min(1,from[0]*to[0]+from[1]*to[1]+from[2]*to[2])),angle=Math.acos(dot);
        if(angle<=most)return to.clone();
        double sin=Math.sin(angle);
        if(sin<1e-6){
            // straight behind: swing round the vertical
            double c=Math.cos(most),s=Math.sin(most);
            return new double[]{from[0]*c-from[2]*s,from[1],from[0]*s+from[2]*c};
        }
        double k=most/angle,a=Math.sin((1-k)*angle)/sin,b=Math.sin(k*angle)/sin;
        double x=from[0]*a+to[0]*b,y=from[1]*a+to[1]*b,z=from[2]*a+to[2]*b,len=Math.sqrt(x*x+y*y+z*z);
        return new double[]{x/len,y/len,z/len};
    }
}
