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
package com.hexhaki.piece.soru;

/**
 * Conquest of the Sea's numbers (pure). 5.3.4 made it a horizontal tornado rolling along the flat look into an explosion; 5.3.7 (the
 * owner: "you can't aim it ... it's always going forward instead of where the player is looking. Also ... it's getting smaller and
 * small ... a small projectile ... instead of being like a big vortex ... I don't think that Conquest of the Sea is an explosion move. I
 * think it's a drill move. I think it should just like go through everything that it touches and then self repair afterwards. And ... it
 * should come from the right where the sword is ... whatever is like caught in it is gonna continuously take damage") made it a drill:
 * the swing (sword_conquest) lets it go at {@link #LAUNCH} from over the right shoulder ({@link #UP}, {@link #RIGHT}), aimed at the point
 * {@link #AIM} blocks down the look; its point bores on at {@link #SPEED} blocks a tick up to {@link #REACH} blocks, the vortex one long
 * body from the blade to its point ({@link #radius} round, soru/ConquestMesh draws the same), through every block (torn out and grown
 * back {@link #REPAIR} ticks after it is gone); it spins there {@link #HOLD} ticks, then unwinds into its point over {@link #FADE}. All
 * the while it drags whoever it catches round it and on to its point, hurting them every {@link #HURT_EVERY} ticks. No explosion.
 */
public final class ConquestRules {
    /** The swing: how long it lasts, and the tick the vortex leaves the blade. */
    public static final int SWING = 34;
    public static final int LAUNCH = 12;
    /** Where it leaves from: this far over the eye and to the right of it (the blade's side), and ahead. */
    public static final double UP = 0.9;
    public static final double RIGHT = 1.1;
    public static final double AHEAD = 0.6;
    /** It is aimed at the point this far down the look (from the eye), so it meets the crosshair. */
    public static final double AIM = 28.0;
    /** Its point: blocks a tick, and how far it bores. */
    public static final double SPEED = 0.55;
    public static final double REACH = 40.0;
    /** Its whole length out, spinning (ticks); then unwinding into its point. */
    public static final int HOLD = 16;
    public static final int FADE = 14;
    /** It bores (ticks); its life. */
    public static final int DRILL = (int) Math.ceil(REACH / SPEED);
    public static final int LIFE = DRILL + HOLD + FADE;
    /** The tunnel it bores is this share of its girth; the blocks grow back this long after it is gone (ticks). */
    public static final double TUNNEL = 0.8;
    public static final long REPAIR = 60L;
    /** Each one in it is hurt this often (ticks). */
    public static final int HURT_EVERY = 5;
    /** The drag: pulled to a ring inside it (a share of the distance a tick), carried on to the point (times its speed), spun round
     *  it (blocks a tick). */
    public static final double PULL = 0.22;
    public static final double CARRY = 1.2;
    public static final double SPIN = 0.36;
    /** The Conqueror's lightning crackles along it every few ticks (client: client/soru/ConquestFx, ConquerorStorm.between). */
    public static final int CRACKLE_EVERY = 3;

    private ConquestRules() {
    }

    /** Its girth (blocks) for a hold of {@code charge} (0 to 1). */
    public static double radius(double charge) {
        return 2.8 + 1.6 * clamp(charge);
    }

    /** What it hurts every {@link #HURT_EVERY} ticks, before the blade's edge and the mastery. */
    public static float hurt(double charge) {
        return (float) (3.5 + 3.5 * clamp(charge));
    }

    /** How far its point is from the blade {@code age} ticks after it left (blocks): boring on, then still. */
    public static double length(double age) {
        return Math.min(REACH, Math.max(0.0, age) * SPEED);
    }

    /** How far it has unwound {@code age} ticks after it left: 0 until its hold is over, 1 when it is gone. */
    public static double unwound(double age) {
        return clamp((age - DRILL - HOLD) / FADE);
    }

    static double clamp(double x) {
        return x < 0.0 ? 0.0 : Math.min(1.0, x);
    }
}
