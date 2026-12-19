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
package com.hexhaki.piece.ironfist;

/**
 * Galaxy Impact's presentation clock: where each moment of the live move falls on the authored track of its clip and effects
 * ({@code hexhaki:galaxy_impact_v2} and client/galaxy, 0 to {@link #END} ticks). The track follows the move's own phases
 * (server/IronFist, {@link IronMove}'s timings) and never leads them: nothing past the wind-up is shown before the punch is confirmed,
 * the punch reaches {@link #FIRE} at the server's punch, and the beam reaches the ground ({@link #HIT}) when the force lands there.
 * Nothing here decides gameplay. Pure arithmetic, shared by the client and the tests.
 *
 * <pre>
 *   track      the live move
 *   0 to 38    the look at the fist and the crouch      0 to IMPACT_JUMP
 *   38 to 54   the leap                                  IMPACT_JUMP to IMPACT_TOP
 *   54 to 80   the first stars, the galaxy opening       IMPACT_TOP to IMPACT_KEYS_FROM
 *   80 to 144  the galaxy growing as the keys run        IMPACT_KEYS_FROM to the run's end (approached, never reached)
 *   to 212     the stars poured into the fist, the punch the run's end to the punch (its wind-up)
 *   212 to 219 the beam down to the ground               the punch to the force's landing (IronMove.impactLanding)
 *   219 to 258 the burst, the follow-through             the landing to the end of the hang (IronMove.impactHang)
 *   258 to 278 the way down                              IronMove.IMPACT_DOWN
 *   278 to 300 the landing and the recovery              SETTLE ticks after the move
 * </pre>
 */
public final class GalaxyClock {
    public static final double LOOK = 38.0;
    public static final double LEAP = 54.0;
    public static final double OPEN = 80.0;
    public static final double GATHER = 144.0;
    public static final double FIRE = 212.0;
    public static final double HIT = 219.0;
    public static final double FALL = 258.0;
    public static final double LAND = 278.0;
    public static final double END = 300.0;
    /**
     * The charge's room on the track and its pace: the galaxy turns at the authored pace when the keys come up, then more slowly the
     * longer the run lasts, approaching {@link #GATHER} without reaching it before the server's own deadline.
     */
    public static final double CHARGE_ROOM = GATHER - OPEN;
    /** How far short of the punch the wind-up waits until the punch is confirmed. */
    public static final double HOLD = 0.1;
    /** The landing's recovery after the move has set the body down (ticks). */
    public static final double SETTLE = 22.0;
    /** How long a key's pulse lasts on the galaxy (ticks), and how quickly a gain in charge is shown (ticks to two thirds of it). */
    public static final double PULSE = 8.0;
    public static final double EASE = 3.0;

    private GalaxyClock() {
    }

    static double segment(double from, double to, double progress) {
        double u = progress < 0.0 ? 0.0 : progress > 1.0 ? 1.0 : progress;
        return from + (to - from) * u;
    }

    /** The track {@code t} ticks into the move while the keys have not yet ended. */
    public static double charging(double t) {
        if (t < IronMove.IMPACT_JUMP) {
            return segment(0.0, LOOK, t / IronMove.IMPACT_JUMP);
        }
        if (t < IronMove.IMPACT_TOP) {
            return segment(LOOK, LEAP, (t - IronMove.IMPACT_JUMP) / (IronMove.IMPACT_TOP - IronMove.IMPACT_JUMP));
        }
        if (t < IronMove.IMPACT_KEYS_FROM) {
            return segment(LEAP, OPEN, (t - IronMove.IMPACT_TOP) / (IronMove.IMPACT_KEYS_FROM - IronMove.IMPACT_TOP));
        }
        return OPEN + CHARGE_ROOM * (1.0 - Math.exp(-(t - IronMove.IMPACT_KEYS_FROM) / CHARGE_ROOM));
    }

    /** Ticks after the punch the hang ends (the burst's room, at least a few ticks past the landing). */
    static double hangEnd(double power, double land) {
        return Math.max(IronMove.impactHang(power), land + 4.0);
    }

    /**
     * The track {@code t} ticks into the move. {@code release} and {@code punch}: when the keys' run ended and when the punch was
     * thrown (ticks into the move; NaN until each is known); {@code power} and {@code drop} the punch's ({@link IronMove#impactPower},
     * the blocks from the fist down to the ground struck).
     */
    public static double track(double t, double release, double punch, double power, double drop) {
        if (Double.isNaN(release) || t < release) {
            return charging(t);
        }
        double from = charging(release);
        if (Double.isNaN(punch) || t < punch) {
            double windup = Math.max(1.0, IronMove.impactWindup(power));
            return Math.min(FIRE - HOLD, segment(from, FIRE, (t - release) / windup));
        }
        double a = t - punch;
        double land = IronMove.impactLanding(drop);
        if (a < land) {
            return segment(FIRE, HIT, a / land);
        }
        double hang = hangEnd(power, land);
        if (a < hang) {
            return segment(HIT, FALL, (a - land) / (hang - land));
        }
        double down = hang + IronMove.IMPACT_DOWN;
        if (a < down) {
            return segment(FALL, LAND, (a - hang) / IronMove.IMPACT_DOWN);
        }
        return segment(LAND, END, (a - down) / SETTLE);
    }

    /** The charge the galaxy is drawn at: the move's own (IronMove.impactCharge), held from the run's end on. */
    public static double charge(double t, double release, int hits) {
        return IronMove.impactCharge(Double.isNaN(release) ? t : Math.min(t, release), hits);
    }

    /** The charge shown, {@code dt} ticks on from {@code shown}, eased toward {@code target}. */
    public static double ease(double shown, double target, double dt) {
        return shown + (target - shown) * (1.0 - Math.exp(-Math.max(0.0, dt) / EASE));
    }

    /** A key's pulse {@code since} ticks after it was accepted (1 at once, 0 after {@link #PULSE}; 0 for none). */
    public static double pulse(double since) {
        return since < 0.0 || Double.isNaN(since) ? 0.0 : Math.max(0.0, 1.0 - since / PULSE);
    }
}
