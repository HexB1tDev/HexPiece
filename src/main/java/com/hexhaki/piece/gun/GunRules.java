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
package com.hexhaki.piece.gun;

/**
 * 3.8.8: the guns' rules, pure (tested: GunTests). The owner's category Gun: "Pistols, usually held with one hand (right)
 * in a badass pose, all weapons only shoot 1 bullet at a time, and auto reloads after, bullets are also the same model from now one ...
 * when haki is on, bullets come out black (pure black), those bullets are much much faster and go through blocks (10 blocks max), simple
 * reload animation, put 1 bullet in the hole of the barrel" and "Make sure guns are lowered in a really relaxed way, pointing down at the
 * floor sometimes playing with them by spinning them on the hand, running animation, etc (these animations will serve for every gun
 * from now on)".
 *
 * <p>A shot: M1 raises the gun from its relaxed hold and fires {@link #AIM} ticks later (the arm level, the muzzle on the crosshair),
 * one ball; the gun is empty until it is reloaded ({@link #RELOAD} ticks: the ball pressed into the muzzle), then it can fire again. A
 * ball flies {@link #SPEED} blocks a tick (falling {@link #GRAVITY} a tick each tick) up to {@link #RANGE} blocks, stopped by the first
 * block it meets; with Armament Haki on it flies pure black {@link #HAKI_SPEED} blocks a tick, straight, through up to {@link #PIERCE}
 * blocks.
 *
 * <p>4.9.4: each gun's own numbers ({@link Spec}, {@link #of}): the flintlock's are the constants below; the Marine Longarm,
 * slower to load and harder hitting, through 2 blocks without Haki and 20 with it, is {@link #LONGARM}: shouldered in {@code aim} ticks, a long muzzle-loader's reload, a faster and
 * flatter ball that goes through {@link Spec#pierce} blocks even without Haki, a Haki ball {@link #LONGARM_HAKI_SPEED} blocks a tick.
 */
public final class GunRules {
    public static final int AIM = 3;
    public static final int RELOAD = 26;
    /** The ticks after the shot the reload begins (the recoil settles first). */
    public static final int RELOAD_FROM = 6;
    public static final double SPEED = 3.2;
    public static final double HAKI_SPEED = 9.5;
    public static final double GRAVITY = 0.012;
    public static final double RANGE = 110.0;
    public static final int PIERCE = 10;
    public static final float DAMAGE = 7.0F;
    public static final float HAKI_DAMAGE = 8.0F;
    /** How much a body is grown when the ball's line is tested against it (blocks): the ball's own size. */
    public static final double BALL = 0.12;
    /**
     * Where the ball leaves the muzzle, from the eye along the look (blocks): {@link #MUZZLE_AHEAD} ahead, {@link #MUZZLE_RIGHT} to the
     * right, {@link #MUZZLE_DOWN} below (tools/gun_anims.py's aims put the muzzle there, 1.1 ahead and 0.37 right at every pitch).
     */
    public static final double MUZZLE_AHEAD = 1.1;
    public static final double MUZZLE_RIGHT = 0.37;
    public static final double MUZZLE_DOWN = 0.17;
    /** How far (degrees) the aim the client sends may be off the look before the server takes the look itself. */
    public static final double AIM_SLACK = 25.0;
    /** The relaxed hold's spin of the gun on the hand: after this many ticks standing still with it, now and then. */
    public static final int SPIN_AFTER = 120;
    public static final int SPIN_EVERY = 260;

    /** The Longarm's: its shot heavier and further, its Haki ball "insanely fast" (a range of {@link #LONGARM_RANGE} in 8 ticks). */
    public static final double LONGARM_SPEED = 5.2;
    public static final double LONGARM_HAKI_SPEED = 22.0;
    public static final double LONGARM_RANGE = 170.0;

    /**
     * A gun's numbers: its aim (ticks from M1 to the shot), when the reload begins after the shot and how long it is, the ball's speed
     * plain and with Haki (blocks a tick), its fall a tick, its range, the blocks it goes through plain and with Haki, its damage plain
     * and with Haki, how long it is spun or swung into the hand, how long its idle flourish lasts and how often it plays, and the
     * reload's moments (the ball in the left hand from {@code ballFrom}, at the muzzle at {@code ballAt}, pressed home by
     * {@code ballHome}; the rifle's butt knocked to seat it at {@code thumpAt}, its hammer cocked at {@code cockAt}; -1 none), the clips'
     * prefix (tools/gun_anims.py), how much of the view the first-person aim takes away, where the ball leaves the muzzle from the eye
     * along the look (blocks ahead, right, down: where its fire clips put the muzzle).
     */
    public record Spec(int aim, int reloadFrom, int reload, double speed, double hakiSpeed, double gravity, double range, int pierce,
                       int hakiPierce, float damage, float hakiDamage, int drawTicks, int fidgetTicks, int fidgetAfter, int fidgetEvery,
                       int ballFrom, int ballAt, int ballHome, int thumpAt, int cockAt, String clips, double zoom, double muzzleAhead,
                       double muzzleRight, double muzzleDown) {
        /** The fire clip's length: the aim, the shot, the recoil settling until the reload begins. */
        public int fireTicks() {
            return this.aim + this.reloadFrom;
        }

        /** The same gun with balls {@code times} as fast, the plain one and the one with Haki. */
        Spec faster(double times) {
            return new Spec(this.aim, this.reloadFrom, this.reload, this.speed * times, this.hakiSpeed * times, this.gravity, this.range, this.pierce, this.hakiPierce, this.damage,
                this.hakiDamage, this.drawTicks, this.fidgetTicks, this.fidgetAfter, this.fidgetEvery, this.ballFrom, this.ballAt, this.ballHome, this.thumpAt, this.cockAt, this.clips,
                this.zoom, this.muzzleAhead, this.muzzleRight, this.muzzleDown);
        }

        /** The same gun with another ball's damage, plain and with Haki, and another aim's zoom. */
        Spec of(float damage, float hakiDamage, double zoom) {
            return new Spec(this.aim, this.reloadFrom, this.reload, this.speed, this.hakiSpeed, this.gravity, this.range, this.pierce, this.hakiPierce, damage, hakiDamage,
                this.drawTicks, this.fidgetTicks, this.fidgetAfter, this.fidgetEvery, this.ballFrom, this.ballAt, this.ballHome, this.thumpAt, this.cockAt, this.clips, zoom,
                this.muzzleAhead, this.muzzleRight, this.muzzleDown);
        }
    }

    public static final Spec FLINTLOCK = new Spec(AIM, RELOAD_FROM, RELOAD, SPEED, HAKI_SPEED, GRAVITY, RANGE, 0, PIERCE, DAMAGE,
        HAKI_DAMAGE, 16, 30, SPIN_AFTER, SPIN_EVERY, 4, 12, 15, -1, -1, "gun", 0.22, MUZZLE_AHEAD, MUZZLE_RIGHT, MUZZLE_DOWN);
    public static final Spec LONGARM = new Spec(5, 8, 56, LONGARM_SPEED, LONGARM_HAKI_SPEED, 0.007, LONGARM_RANGE, 2, 20, 12.0F, 13.5F,
        20, 60, 160, 300, 9, 22, 26, 33, 46, "rifle", 0.34, 1.46, 0.15, 0.20);

    /** The named guns: their one ball hits far harder than a common gun's, every pistol's as hard, every rifle's as hard, and
     * with all it leaves on a body (the wound, the fire) no one of them takes the whole life of somebody unhurt with no armour on. */
    public static final Spec NAMED_PISTOL = FLINTLOCK.of(12.0F, 13.5F, 0.22);
    public static final Spec NAMED_RIFLE = LONGARM.of(17.0F, 17.5F, 0.34);
    /** The Dead Reckoning's glass brings what it looks at more than three times closer, and its ball flies three times as fast as any other rifle's, with Haki too. */
    public static final double SCOPED_FASTER = 3.0;
    public static final Spec SCOPED_RIFLE = LONGARM.of(17.0F, 17.5F, 0.72).faster(SCOPED_FASTER);

    private GunRules() {
    }

    /** A gun's numbers (the flintlock's for none). */
    public static Spec of(Gun gun) {
        if (gun == null || gun.rank() < 0) {
            return gun == Gun.LONGARM ? LONGARM : FLINTLOCK;
        }
        return !gun.twoHanded() ? NAMED_PISTOL : gun.scoped() ? SCOPED_RIFLE : NAMED_RIFLE;
    }

    /** A ball's speed (blocks a tick) from {@code gun}: a Haki ball much faster. */
    public static double speed(Gun gun, boolean haki) {
        Spec spec = of(gun);
        return haki ? spec.hakiSpeed() : spec.speed();
    }

    /** How far down a ball of {@code gun} has fallen after {@code ticks} (none for a Haki ball, which flies straight). */
    public static double drop(Gun gun, boolean haki, double ticks) {
        return haki ? 0.0 : 0.5 * of(gun).gravity() * ticks * ticks;
    }

    /** One coordinate of a ball of {@code gun} {@code ticks} into its flight ({@code down}: its height). */
    public static double at(Gun gun, double start, double velocity, double ticks, boolean haki, boolean down) {
        return start + velocity * ticks - (down ? drop(gun, haki, ticks) : 0.0);
    }

    /** The ticks a ball of {@code gun} flies before it is gone (out of range). */
    public static int life(Gun gun, boolean haki) {
        return (int) Math.ceil(of(gun).range() / speed(gun, haki));
    }

    /** Whether a ball of {@code gun} that has gone through {@code blocks} solid blocks goes on through another. */
    public static boolean through(Gun gun, boolean haki, int blocks) {
        Spec spec = of(gun);
        return blocks < (haki ? spec.hakiPierce() : spec.pierce());
    }

    /** Whether a ball of {@code gun} goes through any block at all (walked block by block, not stopped at the first). */
    public static boolean pierces(Gun gun, boolean haki) {
        return through(gun, haki, 0);
    }

    /** The ball's damage from {@code gun}. */
    public static float damage(Gun gun, boolean haki) {
        Spec spec = of(gun);
        return haki ? spec.hakiDamage() : spec.damage();
    }

    /** When {@code gun} fired at {@code firedAt} is loaded again. */
    public static long loadedAt(Gun gun, long firedAt) {
        Spec spec = of(gun);
        return firedAt + spec.aim() + spec.reloadFrom() + spec.reload();
    }

    /** Whether the relaxed {@code gun} plays its flourish now (standing still {@code still} ticks): the pistol's spin, the rifle's. */
    public static boolean spins(Gun gun, long still) {
        Spec spec = of(gun);
        return still >= spec.fidgetAfter() && (still - spec.fidgetAfter()) % spec.fidgetEvery() == 0;
    }

    /** A ball's speed (blocks a tick): a Haki ball much faster. */
    public static double speed(boolean haki) {
        return haki ? HAKI_SPEED : SPEED;
    }

    /** How far down a ball has fallen after {@code ticks} (blocks; none for a Haki ball, which flies straight). */
    public static double drop(boolean haki, double ticks) {
        return haki ? 0.0 : 0.5 * GRAVITY * ticks * ticks;
    }

    /** One coordinate of a ball {@code ticks} into its flight: from {@code start} at {@code velocity} a tick ({@code down}: its height). */
    public static double at(double start, double velocity, double ticks, boolean haki, boolean down) {
        return start + velocity * ticks - (down ? drop(haki, ticks) : 0.0);
    }

    /** The ticks a ball flies before it is gone (out of range). */
    public static int life(boolean haki) {
        return (int) Math.ceil(RANGE / speed(haki));
    }

    /** Whether a ball that has gone through {@code blocks} solid blocks goes on through another: a Haki ball through {@link #PIERCE}. */
    public static boolean through(boolean haki, int blocks) {
        return haki && blocks < PIERCE;
    }

    /** The ball's damage. */
    public static float damage(boolean haki) {
        return haki ? HAKI_DAMAGE : DAMAGE;
    }

    /** Whether the gun can fire {@code now}: loaded (its reload done). */
    public static boolean ready(long now, long loadedAt) {
        return now >= loadedAt;
    }

    /** When a gun fired at {@code firedAt} is loaded again. */
    public static long loadedAt(long firedAt) {
        return firedAt + AIM + RELOAD_FROM + RELOAD;
    }

    /** Whether the relaxed gun spins on the hand now (standing still {@code still} ticks). */
    public static boolean spins(long still) {
        return still >= SPIN_AFTER && (still - SPIN_AFTER) % SPIN_EVERY == 0;
    }
}
