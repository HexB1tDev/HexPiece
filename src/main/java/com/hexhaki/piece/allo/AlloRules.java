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
package com.hexhaki.piece.allo;

/**
 * The Ryu Ryu no Mi, Model: Allosaurus (a Rare Zoan, X Drake's): its numbers and its pure rules, shared by the server
 * (server/AlloServer, AlloMoves), the clients (client/allo) and the tests. Distances in blocks, times in ticks. The clips and the
 * moments they strike on are allo/AlloForm's (the pack's cue sheet).
 * <p>
 * Z Ancient Transformation: a tap turns the human into the hybrid and either form back into the human; Z held drops the human or the
 * hybrid into the full beast (Awakening: Ancient Beast, the last power the fruit unlocks) and, held in the beast, rises back into the
 * hybrid. Passive, Apex Predator:
 * landed blows build ferocity (speed, footing against knockback, the bite's and the claws' damage); misses and time apart drain it.
 * The attack button: four bites in a row. X Predator's Grasp (seize, carry while held, shake, throw where the user looks, or slam when
 * looking down; the beast's a massive bite and a slam), C Cretaceous Whiplash (a full turn of the tail that sweeps foes off their feet,
 * C again an upward strike that launches them; the beast's two turns), V Tyrant's Roar (held, inhaled and charged; let go, a roar
 * down a cone that staggers, throws back, turns aside projectiles and, charged full, breaks a guard; the beast's all round, shaking the
 * ground), B X Calibur (a dash, two diagonal claws round the foe and a crossed blow from above; the beast's a stampede that carries
 * what it catches and tosses it), M Extinction Event (the ultimate: a hunt,
 * a charge that can be dodged, and if it lands, a savage assault, the beast's rampage and the extinction from the sky).
 */
public final class AlloRules {
    private AlloRules() {
    }

    // ------------------------------------------------------------------------------------------------------ cooldowns (ticks)

    public static final int GRASP_COOL = 180;
    public static final int WHIP_COOL = 140;
    public static final int ROAR_COOL = 280;
    public static final int CALIBUR_COOL = 360;
    public static final int STAMPEDE_COOL = 360;
    public static final int EXTINCTION_COOL = 1800;
    /** Extinction Event's charge dodged: the cinematic never starts and the cooldown is this much shorter. */
    public static final int EXTINCTION_MISSED_COOL = 600;
    /** After the form changes, how long before Z or N is heard again. */
    public static final int FORM_REST = 10;

    // ------------------------------------------------------------------------------------------------------ the bodies

    /** The hybrid's hitbox and eyes (3.9 blocks to its crown, the skull 3.3 up). */
    public static final float HYBRID_WIDTH = 1.4F;
    public static final float HYBRID_HEIGHT = 3.9F;
    public static final float HYBRID_EYE = 3.4F;
    /**
     * The beast's: its body (the hips 5.8 blocks up, the back near 8) rather than its whole length (23.5 blocks, the tail and the
     * outstretched skull are not body), its eyes at the skull's height less a little.
     */
    public static final float BEAST_WIDTH = 4.2F;
    public static final float BEAST_HEIGHT = 8.5F;
    public static final float BEAST_EYE = 8.2F;
    /** The forms' longer stride (Forge's step height addition): the hybrid climbs a block, the beast two. */
    public static final double HYBRID_STEP = 0.5;
    public static final double BEAST_STEP = 1.5;
    /** The forms' own speed (a share added to the movement speed): the hybrid a little, the beast a great deal. */
    public static final double HYBRID_SPEED = 0.1;
    public static final double BEAST_SPEED = 0.45;
    /** How far the chest stands over the feet (blocks): where the forms' blows leave from. */
    public static final double HYBRID_CHEST = 2.6;
    public static final double BEAST_CHEST = 6.8;

    public static float width(boolean beast) {
        return beast ? BEAST_WIDTH : HYBRID_WIDTH;
    }

    public static float height(boolean beast) {
        return beast ? BEAST_HEIGHT : HYBRID_HEIGHT;
    }

    public static float eye(boolean beast) {
        return beast ? BEAST_EYE : HYBRID_EYE;
    }

    // ------------------------------------------------------------------------------------------------------ the form keys

    /**
     * What Z does: nothing, into the hybrid, into the beast (from the hybrid), back to the hybrid, back to the human, the beast not yet
     * unlocked, and from the human through the hybrid on into the beast.
     */
    public static final int STAY = 0;
    public static final int TO_HYBRID = 1;
    public static final int TO_BEAST = 2;
    public static final int BACK_TO_HYBRID = 3;
    public static final int TO_HUMAN = 4;
    public static final int LOCKED = 5;
    public static final int THROUGH_TO_BEAST = 6;
    /** How long Z is held (ticks) before it is a hold: the Ancient Beast; let go sooner, a tap. */
    public static final int Z_HOLD = 12;

    /**
     * Z in {@code phase}, tapped or ({@code held}) held: a tap turns the human into the hybrid and the hybrid or the beast back into the
     * human; held, the human or the hybrid grows into the beast (the human through the hybrid's change first) once it is unlocked
     * ({@code beastOpen}), and the beast sinks back into the hybrid. Never in the middle of a change or the ultimate.
     */
    public static int form(int phase, boolean held, boolean beastOpen) {
        if (held) {
            return switch (phase) {
                case AlloForm.HUMAN -> beastOpen ? THROUGH_TO_BEAST : LOCKED;
                case AlloForm.HYBRID -> beastOpen ? TO_BEAST : LOCKED;
                case AlloForm.BEAST -> BACK_TO_HYBRID;
                default -> STAY;
            };
        }
        return switch (phase) {
            case AlloForm.HUMAN -> TO_HYBRID;
            case AlloForm.HYBRID, AlloForm.BEAST -> TO_HUMAN;
            default -> STAY;
        };
    }

    // ------------------------------------------------------------------------------------------------------ Apex Predator

    /** Ferocity: 0 to {@link #FEROCITY_MAX}; each blow landed adds {@link #FEROCITY_HIT}, each attack that lands on nothing takes away. */
    public static final int FEROCITY_MAX = 100;
    public static final int FEROCITY_HIT = 12;
    public static final int FEROCITY_MISS = 15;
    /** Disengaged (no blow landed for this long), it drains this much a tick. */
    public static final int FEROCITY_HOLD = 60;
    public static final double FEROCITY_DRAIN = 0.75;
    /** At full ferocity: this much faster, this much footing against knockback, this much more damage from the bites and claws. */
    public static final double FEROCITY_SPEED = 0.25;
    public static final double FEROCITY_FOOTING = 0.6;
    public static final double FEROCITY_DAMAGE = 0.3;

    /** Ferocity after a blow lands. */
    public static double landed(double ferocity) {
        return Math.min(FEROCITY_MAX, ferocity + FEROCITY_HIT);
    }

    /** Ferocity after an attack lands on nothing. */
    public static double missed(double ferocity) {
        return Math.max(0.0, ferocity - FEROCITY_MISS);
    }

    /** Ferocity a tick later, {@code since} ticks after the last blow landed. */
    public static double drained(double ferocity, long since) {
        return since < FEROCITY_HOLD ? ferocity : Math.max(0.0, ferocity - FEROCITY_DRAIN);
    }

    /** The share (0 to 1) of the full bonuses {@code ferocity} gives. */
    public static double share(double ferocity) {
        return Math.max(0.0, Math.min(1.0, ferocity / FEROCITY_MAX));
    }

    /** {@code damage} as ferocity raises it. */
    public static float fierce(float damage, double ferocity) {
        return (float) (damage * (1.0 + FEROCITY_DAMAGE * share(ferocity)));
    }

    // ------------------------------------------------------------------------------------------------------ the bites (attack button)

    /** Four bites in a row: the next within this many ticks of the last one's end continues the chain, else it starts again. */
    public static final int CHAIN = 8;
    /** The bites' reach (from the feet's middle to the near side of a foe), the half-angle of their arc, their damage, the fourth's throw. */
    public static final double HYBRID_BITE_REACH = 3.8;
    public static final double BEAST_BITE_REACH = 12.0;
    public static final double BITE_ARC = 45.0;
    public static final float[] HYBRID_BITES = {5.0F, 5.0F, 5.5F, 7.5F};
    public static final float[] BEAST_BITES = {7.5F, 7.5F, 8.5F, 12.0F};
    public static final double HYBRID_BITE_THROW = 2.5;
    public static final double BEAST_BITE_THROW = 5.0;

    /** A foe ahead no more than this far out of a bite's reach is stepped up to as the jaws come round (blocks). */
    public static final double BITE_STEP = 2.0;

    /** How far a bite steps in on a foe whose near side is {@code away}: enough to have it well within {@code reach}, {@link #BITE_STEP} at most. */
    public static double stepIn(double away, double reach) {
        return away > reach + BITE_STEP ? 0.0 : Math.max(0.0, Math.min(BITE_STEP, away - reach * 0.8));
    }

    /** How long the spectral jaws of a bite are (blocks), the hybrid's and the beast's. */
    public static final double HYBRID_JAWS = 2.1;
    public static final double BEAST_JAWS = 6.6;

    // ------------------------------------------------------------------------------------------------------ X Predator's Grasp

    /** The lunge's lane (from the chest, the hybrid's and the beast's reach and half-width) the first foe is seized in. */
    public static final double HYBRID_GRASP_REACH = 4.5;
    public static final double BEAST_GRASP_REACH = 13.0;
    public static final double HYBRID_GRASP_HALF = 1.3;
    public static final double BEAST_GRASP_HALF = 3.0;
    /** The lunge forward as the jaws open (blocks over the grab's first ticks). */
    public static final double HYBRID_LUNGE = 2.5;
    public static final double BEAST_LUNGE = 3.5;
    /** A foe in the air ahead within this much is leapt at instead: how fast at most, and how near the jaws must come to close on it. */
    public static final double LEAP = 10.0;
    public static final double LEAP_SPEED = 1.7;
    public static final double LEAP_CATCH = 2.6;

    /** Whether a foe off its feet is one to leap at: {@code up} over the ground of the user, {@code flat} away of which {@code ahead} is forward. */
    public static boolean aloft(double ahead, double flat, double up) {
        return up >= 1.2 && (flat < 1.5 || ahead >= flat * 0.5);
    }

    /** A body thrown out of the jaws: how long it may still crash into somebody (ticks), what the crash does, how far it breaks the ground. */
    public static final int THROWN_TICKS = 40;
    public static final float CRASH_DAMAGE = 5.0F;
    public static final double CRASH_RADIUS = 1.8;

    /** How fast a body falls a tick later (blocks a tick, never up): not at all while it stands. */
    public static double falling(double was, boolean stands) {
        return stands ? 0.0 : (Math.min(was, 0.0) - 0.08) * 0.98;
    }

    /** X held: the one seized is carried for up to this long, the user slowed to this share of its speed. */
    public static final int CARRY_MOST = 60;
    public static final double CARRY_SPEED = 0.7;
    /** The shake's blows (each side to side) and the throw where the user looks; looking this far down, a slam instead. */
    public static final int[] SHAKE_AT = {5, 11, 16};
    public static final float SHAKE_DAMAGE = 2.0F;
    public static final float GRASP_BITE = 6.0F;
    public static final float BEAST_GRASP_BITE = 9.0F;
    public static final float THROW_DAMAGE = 6.0F;
    public static final float SLAM_DAMAGE = 10.0F;
    public static final float BEAST_SLAM_DAMAGE = 16.0F;
    public static final double THROW_BLOCKS = 11.0;
    public static final double SLAM_PITCH = 45.0;
    /** The beast's slam shakes the ground round where it lands: this radius, this damage to the others there. */
    public static final double BEAST_SLAM_RADIUS = 5.0;
    public static final float BEAST_SLAM_AROUND = 7.0F;

    /** Whether the user looking {@code pitch} degrees (the game's: positive down) slams rather than throws. */
    public static boolean slams(double pitch) {
        return pitch >= SLAM_PITCH;
    }

    // ------------------------------------------------------------------------------------------------------ C Cretaceous Whiplash

    /** The sweep: everyone within this radius (the tail's reach about the body) on the tail's turn; the beast's twice over. */
    public static final double HYBRID_SWEEP_RADIUS = 4.0;
    public static final double BEAST_SWEEP_RADIUS = 11.5;
    public static final float SWEEP_DAMAGE = 8.0F;
    public static final float BEAST_SWEEP_DAMAGE = 11.0F;
    /** Swept off their feet: knocked flat (a stagger this long) and nudged out. */
    public static final int SWEPT = 24;
    public static final double SWEEP_PUSH = 1.2;
    /** C again within this many ticks of the sweep's end: the upward strike, launching everyone in front this high. */
    public static final int RETURN_WINDOW = 14;
    public static final double RETURN_REACH = 4.5;
    public static final double RETURN_ARC = 70.0;
    public static final float RETURN_DAMAGE = 7.0F;
    public static final double LAUNCH_UP = 1.1;

    // ------------------------------------------------------------------------------------------------------ V Tyrant's Roar

    /** The charge: V held after the inhale, up to this long (its share of a full charge). */
    public static final int ROAR_CHARGE = 40;
    /** The roar's cone (the hybrid's: reach growing with the charge, half-angle) and the beast's circle; how long it sounds. */
    public static final double ROAR_REACH = 9.0;
    public static final double ROAR_REACH_CHARGED = 15.0;
    public static final double ROAR_HALF = 35.0;
    public static final double BEAST_ROAR_RADIUS = 14.0;
    public static final double BEAST_ROAR_RADIUS_CHARGED = 22.0;
    public static final int ROAR_SUSTAIN = 20;
    public static final int ROAR_SUSTAIN_CHARGED = 36;
    /** What it does: a stagger, a push back, its damage (point-blank, falling off with distance); a full charge breaks a guard. */
    public static final int ROAR_STAGGER = 30;
    public static final double ROAR_PUSH = 6.0;
    public static final float ROAR_DAMAGE = 6.0F;
    public static final float BEAST_ROAR_DAMAGE = 9.0F;
    public static final double ROAR_FAR = 0.4;
    /** How much of a full charge breaks a guard. */
    public static final double GUARD_BREAK = 0.95;

    /** How much of a full charge {@code held} ticks of charging is. */
    public static double charge(int held) {
        return Math.max(0.0, Math.min(1.0, held / (double) ROAR_CHARGE));
    }

    /** The hybrid's cone reach at {@code charge}. */
    public static double roarReach(double charge) {
        return ROAR_REACH + (ROAR_REACH_CHARGED - ROAR_REACH) * charge;
    }

    /** The beast's circle at {@code charge}. */
    public static double beastRoarRadius(double charge) {
        return BEAST_ROAR_RADIUS + (BEAST_ROAR_RADIUS_CHARGED - BEAST_ROAR_RADIUS) * charge;
    }

    /** How long the roar sounds at {@code charge}. */
    public static int sustain(double charge) {
        return (int) Math.round(ROAR_SUSTAIN + (ROAR_SUSTAIN_CHARGED - ROAR_SUSTAIN) * charge);
    }

    /** The roar's share of its damage at {@code distance} of {@code reach}: all of it point-blank, {@link #ROAR_FAR} at its edge. */
    public static double falloff(double distance, double reach) {
        double u = Math.max(0.0, Math.min(1.0, distance / reach));
        return 1.0 - (1.0 - ROAR_FAR) * u;
    }

    // ------------------------------------------------------------------------------------------------------ B X Calibur, Stampede

    /** X Calibur: B held after the ready, up to this long; the foe it is aimed at within this reach (in sight). */
    public static final int CALIBUR_CHARGE = 30;
    public static final double CALIBUR_REACH = 12.0;
    /** Its blows (the two diagonals, the crossed blow from above): reach about the claws, damage; the last throws the foe down. */
    public static final double CALIBUR_CLAW = 3.2;
    public static final float[] CALIBUR_DAMAGE = {7.0F, 7.0F, 13.0F};
    /** A full charge's share more damage. */
    public static final double CALIBUR_CHARGED = 0.3;
    /** The X-shaped fracture the last blow leaves (its arms' length). */
    public static final double CALIBUR_SCAR = 3.5;
    /** Stampede: B held after the wind-up, the beast charging up to this long at this speed, carrying what it catches in front. */
    public static final int STAMPEDE_MOST = 60;
    public static final double STAMPEDE_SPEED = 0.95;
    public static final double STAMPEDE_CATCH = 4.5;
    public static final float STAMPEDE_DAMAGE = 3.0F;
    public static final int STAMPEDE_EVERY = 10;
    public static final float TOSS_DAMAGE = 10.0F;
    /** A foot of the charge comes down this often (ticks), breaking the ground this far round it; the wall of air ahead of the snout. */
    public static final int STOMP_EVERY = 6;
    public static final double STOMP = 4.0;
    public static final double BOW = 6.5;
    /** How high over the feet the tail goes round in each of the beast's two turns; how far round it the ground breaks as it bursts out. */
    public static final double[] TWIN_HEIGHT = {4.6, 6.2};
    public static final double BURST = 5.0;
    /** Run into a wall with somebody on the snout; how many blocks of a tree the charge tears out a tick. */
    public static final float WALL_DAMAGE = 6.0F;
    public static final int TRAMPLE = 48;
    /** The toss throws them airborne: this far up, this far on. */
    public static final double TOSS_UP = 1.6;
    public static final double TOSS_ON = 1.2;

    // ------------------------------------------------------------------------------------------------------ M Extinction Event

    /** The one hunted: the foe in sight within this reach when M is pressed (none: no ultimate). */
    public static final double EXTINCTION_REACH = 16.0;
    /** The charge lands if the foe's middle is within this of the snout at the rising check (else it was dodged). */
    public static final double EXTINCTION_CATCH = 3.0;
    /** The blows: the rising check, the catch, the landing stomp, each rush, the scoop, the aerial catch, the final impact. */
    public static final float EX_CHECK_DAMAGE = 5.0F;
    public static final float EX_CATCH_DAMAGE = 5.0F;
    public static final float EX_LANDING_DAMAGE = 8.0F;
    public static final float EX_RUSH_DAMAGE = 5.0F;
    public static final float EX_SCOOP_DAMAGE = 3.0F;
    public static final float EX_AERIAL_DAMAGE = 5.0F;
    public static final float EX_IMPACT_DAMAGE = 18.0F;
    /** The final impact's crater and the shock round it (everyone else within it is hurt and thrown). */
    public static final double CRATER = 7.0;
    public static final float CRATER_DAMAGE = 8.0F;
    /** The toss: how high the one caught is thrown (blocks above the ground). */
    public static final double TOSS_HIGH = 16.0;

    /** Every blow of Extinction Event together. */
    public static float extinctionTotal() {
        return EX_CHECK_DAMAGE + EX_CATCH_DAMAGE + EX_LANDING_DAMAGE + EX_RUSH_DAMAGE * AlloForm.EX_RUSHES.length + EX_SCOOP_DAMAGE
            + EX_AERIAL_DAMAGE + EX_IMPACT_DAMAGE;
    }

    // ------------------------------------------------------------------------------------------------------ the geometry (pure)

    /** The bearing (degrees, + to the left of the facing) of a flat offset (x, z) from a body facing (fx, fz) (unit). */
    public static double bearing(double x, double z, double fx, double fz) {
        double ahead = x * fx + z * fz;
        double left = x * fz - z * fx;
        return Math.toDegrees(Math.atan2(left, ahead));
    }

    /** Whether a body at {@code bearing} degrees and {@code flat} blocks (to its near side) is within a frontal arc. */
    public static boolean inArc(double bearing, double flat, double reach, double arc) {
        return flat <= reach && Math.abs(bearing) <= arc;
    }

    /**
     * The flat speed (blocks a tick) and lift that throw a body {@code blocks} along the ground: a short hop, then a slide, as Minecraft
     * moves it.
     */
    public static double[] throwing(double blocks) {
        return new double[] {blocks / 4.4, 0.18};
    }

    /**
     * A place {@code forward} blocks ahead, {@code right} to the right and {@code up} over {@code (x, y, z)} for a body facing
     * {@code yaw} degrees (the game's: 0 south, 90 west), into {@code out}.
     */
    public static double[] ahead(double x, double y, double z, float yaw, double forward, double right, double up, double[] out) {
        double r = Math.toRadians(yaw);
        double fx = -Math.sin(r);
        double fz = Math.cos(r);
        out[0] = x + fx * forward - fz * right;
        out[1] = y + up;
        out[2] = z + fz * forward + fx * right;
        return out;
    }
}
