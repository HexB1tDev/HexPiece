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
 * 5.2.8: the Soru Soru no Mi's numbers and its souls (the owner's spec, input/soru: "Soul bar: a custom bar ... 7 segments ... persistent
 * ... no duplication, overflow or underflow"), pure: the server keeps them (server/SoruMoves), the client draws by them
 * (client/soru/SoruFx, client/soru/SoulBar), the tests check them.
 */
public final class SoruRules {
    private SoruRules() {
    }

    /** The most souls one can hold (the bar's segments). */
    public static final int MOST_SOULS = 7;

    /** {@code souls} after taking one: one more, never past {@link #MOST_SOULS} (a full bar takes none: the owner, "none when full"). */
    public static int gained(int souls) {
        return Math.max(0, Math.min(MOST_SOULS, souls < MOST_SOULS ? souls + 1 : souls));
    }

    /** Whether {@code souls} pay for {@code cost}. */
    public static boolean affords(int souls, int cost) {
        return cost <= 0 || souls >= cost;
    }

    /** {@code souls} after paying {@code cost} (never below none; an unaffordable cost takes nothing). */
    public static int spent(int souls, int cost) {
        int s = clamp(souls);
        return affords(s, cost) ? s - Math.max(0, cost) : s;
    }

    /** A saved count read back, kept in 0 to {@link #MOST_SOULS} (a hand-edited or corrupt save can never overflow the bar). */
    public static int clamp(int souls) {
        return Math.max(0, Math.min(MOST_SOULS, souls));
    }

    // ------------------------------------------------------------------------------------------------------ the homies by the shoulders

    /**
     * Where each homie floats beside its owner (the owner's picture: "Homie positioning (never blocking the player's view) (only on fruit
     * mode)": the sun up on the player's right, the cloud on the left): blocks out to the side, up from the feet, back from the shoulders.
     */
    public static final double SIDE = 1.9;
    public static final double UP = 2.55;
    public static final double BACK = 0.5;
    /**
     * Blocks per unit of the owner's models, by homie (the owner: "they have to be much bigger"): Prometheus's disc over a block across,
     * nearly two with his rays; Zeus's cloud nearly two blocks wide. Each floats a block clear of its owner's head.
     */
    public static final double PROMETHEUS_SCALE = 0.5;
    public static final double ZEUS_SCALE = 0.4;
    /** How much bigger a homie grows when it attacks (the owner: "enlargeable"). */
    public static final double ENRAGED_GROWTH = 1.1;

    /** How much further out an enraged homie floats (it is bigger: it must never crowd its owner's head). */
    public static final double ENRAGED_OUT = 0.6;

    /**
     * Where a homie floats for a body at its feet ({@code x}, {@code y}, {@code z}) facing {@code yaw} (Minecraft's), {@code right} true for
     * Prometheus (its owner's right), {@code enraged} 0 to 1 (its attack model, further out): into {@code out} (x, y, z).
     */
    public static void anchor(double x, double y, double z, double yaw, boolean right, double enraged, double[] out) {
        double r = Math.toRadians(yaw);
        double fx = -Math.sin(r);
        double fz = Math.cos(r);
        // the body's right: the facing crossed with up (Minecraft faces +z at yaw 0, and its right is then -x)
        double rx = -fz;
        double rz = fx;
        double side = (right ? 1.0 : -1.0) * (SIDE + ENRAGED_OUT * enraged);
        out[0] = x + rx * side - fx * BACK;
        out[1] = y + UP + 0.15 * enraged;
        out[2] = z + rz * side - fz * BACK;
    }

    // ------------------------------------------------------------------------------------------------------ the moves' numbers

    /**
     * M1, Prometheus's fire (the owner: "Prometheus moves upwards and in front of the player ... continuously fires a concentrated beam of
     * fire ... Beam follows the player's aim ... Gradually consumes Devil Fruit energy"): where he floats while he breathes (blocks out to
     * the right, up and ahead in the view's own frame: over the line of sight wherever it looks, only his lower rays at the top right of
     * one's own view, his fire pouring down onto the aim), how far the fire reaches, its burn
     * every {@link #BEAM_EVERY} ticks, how long a body caught burns (seconds), the longest breath, the shortest, the energy it drains a
     * tick, its cooldown once it stops.
     */
    public static final double BEAM_SIDE = 1.7;
    public static final double BEAM_UP = 1.95;
    public static final double BEAM_AHEAD = 1.3;
    public static final double BEAM_RANGE = 26.0;
    public static final double BEAM_WIDTH = 0.9;
    public static final int BEAM_EVERY = 4;
    public static final float BEAM_HURT = 3.0F;
    public static final int BEAM_FIRE = 5;
    public static final int BEAM_MAX = 120;
    public static final int BEAM_LEAST = 8;
    public static final double BEAM_DRAIN = 0.5;
    public static final int BEAM_COOL = 60;

    /**
     * Right click, Zeus's barrage (the owner: "The player reaches towards Zeus, grabs him and points him forward ... a concentrated barrage
     * of deep-purple lightning ... Damages multiple enemies. Briefly stuns affected targets"): the ticks its bolts leave his mouth (soru_point
     * kicks the arm on each), how far and how wide (degrees off the aim) he finds foes, the most he strikes, each bolt's blow, the stun, the
     * whole move's length and its cooldown.
     */
    public static final int[] BOLT_TICKS = {12, 15, 18, 21, 24};
    public static final double BARRAGE_RANGE = 24.0;
    public static final double BARRAGE_CONE = 32.0;
    public static final int BARRAGE_MOST = 5;
    public static final float BOLT_HURT = 4.0F;
    public static final int BOLT_STUN = 12;
    public static final int BARRAGE_LENGTH = 30;
    public static final int BARRAGE_COOL = 100;
    /**
     * Where Zeus is held out while he fires (blocks ahead of the eyes, out to the left, up: just past the extended left hand), and how much
     * smaller than he floats; server/SoruMoves's bolts leave from here. Seen through one's own eyes he is held further out to the left and
     * smaller still ({@code FIRST_*}: at the edge of the view, never over its middle; client/soru/SoruFx draws him there, his mouth then
     * where the bolts leave).
     */
    public static final double HELD_AHEAD = 1.15;
    public static final double HELD_LEFT = 0.45;
    public static final double HELD_UP = -0.2;
    public static final double HELD_SCALE = 0.6;
    public static final double FIRST_AHEAD = 1.2;
    public static final double FIRST_LEFT = 1.5;
    public static final double FIRST_UP = -0.3;
    public static final double FIRST_SCALE = 0.4;

    /**
     * Z, Soul Pocus (the owner, 5.2.8: "you click Z, and whoever is within 2 blocks of you gets grabbed by your hand ... when it bends,
     * it's pulling the soul out of the entity. And this is where the grace period starts. 1 second of pure immortality for the user ... If
     * the entity manages to hit the player or get away ... over 15 blocks ... then the soul is removed, is cancelled, and the user gets the
     * cooldown ... If not, this is an instantaneous death"; the spec before it: "a full extraction requires 10 seconds on a player and 5
     * seconds on an entity ... the target is inflicted slowness 5 and blindness (only while extracting)"): the grab's reach (blocks
     * between the bodies' middles, past half the target's width), the grab, the grace, the pull on a player and on anything else, how far
     * the soul stretches before it slips back, the soul's flight home, the cooldowns (after a soul taken, after it slipped back: longer,
     * after a grab at nothing).
     */
    public static final double POCUS_REACH = 2.0;
    public static final int POCUS_GRAB = 8;
    public static final int POCUS_GRACE = 20;
    // 5.3.7 (the owner: "Soul extraction ... double the time for every situation that it requires ... it's way too fast still"):
    // twenty seconds from a player, ten from anything else (were ten and five)
    public static final int POCUS_PULL_PLAYER = 400;
    public static final int POCUS_PULL_OTHER = 200;
    public static final double POCUS_BREAK = 15.0;
    public static final int POCUS_FLIGHT = 16;
    public static final int POCUS_COOL = 300;
    public static final int POCUS_COOL_SNAPPED = 500;
    public static final int POCUS_COOL_MISSED = 40;

    /** How long the soul takes to come out of {@code player}-or-not. */
    public static int pull(boolean player) {
        return player ? POCUS_PULL_PLAYER : POCUS_PULL_OTHER;
    }

    /**
     * The homies' own strikes (the owner: "Suggested activation chance: 10% every five seconds when a valid enemy is nearby ... Only one
     * Homie performs a passive attack at a time"): how often a strike is weighed (ticks) and its chance, how far a foe may be, the lunge's
     * length and the tick it strikes, the blow (fire burns {@link #STRIKE_FIRE} seconds, the bolt stuns {@link #STRIKE_STUN} ticks), how
     * far out a homie lunges (the share of the way to the foe, and the most blocks).
     */
    public static final int STRIKE_EVERY = 100;
    public static final double STRIKE_CHANCE = 0.1;
    public static final double STRIKE_RANGE = 14.0;
    public static final int STRIKE_LENGTH = 26;
    public static final int STRIKE_AT = 9;
    public static final float STRIKE_HURT = 5.0F;
    public static final int STRIKE_FIRE = 3;
    public static final int STRIKE_STUN = 8;
    public static final double LUNGE_SHARE = 0.4;
    /**
     * 5.3.3 (the owner: the homies "are very rarely attacking entities ... that are openly attacking the user. This has to be corrected.
     * They should be protecting the user"): how often a threat is looked for (ticks; a blow at the player looks at once), how long one
     * that struck at the player stays a threat, and how many are remembered. A strike lasts {@link #STRIKE_LENGTH}, so under attack a homie
     * goes for the attacker about every two seconds, the two in turn.
     */
    public static final int DEFEND_EVERY = 10;
    public static final int THREAT_MEMORY = 200;
    public static final int THREATS_MOST = 16;

    /**
     * 5.3.3, Zeus's storm while ridden (the owner: "a tap right click turns him into the dark variant, and he starts shooting lightning
     * everywhere, not repeatedly, just occasionally, from place to place ... it lasts about 15 seconds and goes on cooldown"): how long
     * (ticks), the cooldown once over, the first bolt's delay, the gap between bolts (ticks, drawn between the two), how far a foe may be,
     * how often he goes for a foe when there is one (else the ground somewhere around, between the two distances), the blow.
     */
    public static final int STORM_LENGTH = 300;
    public static final int STORM_COOL = 400;
    public static final int STORM_FIRST = 6;
    public static final int STORM_GAP_MIN = 14;
    public static final int STORM_GAP_MAX = 30;
    public static final double STORM_RANGE = 16.0;
    public static final double STORM_FOE_CHANCE = 0.7;
    public static final double STORM_SPOT_NEAR = 4.0;
    public static final double STORM_SPOT_FAR = 12.0;
    public static final float STORM_HURT = 6.0F;

    /** The ticks to Zeus's next bolt in his storm, {@code r} a random draw (0 to 1). */
    public static int stormGap(double r) {
        double u = Math.max(0.0, Math.min(1.0, r));
        return (int) Math.round(STORM_GAP_MIN + (STORM_GAP_MAX - STORM_GAP_MIN) * u);
    }
    public static final double LUNGE_MOST = 4.0;

    /**
     * 5.2.9, V, Heavenly Fire (the owner: "Prometheus flies above the player, switches to his aggressive attack model and grows into a
     * massive, furious sun. His entire body becomes surrounded by violently animated flames. The player launches Prometheus towards the
     * targeted location, creating a massive fiery explosion ... Large area of effect. Heavy fire damage. Temporary burning area ...
     * After the explosion, Prometheus returns to his original size, switches back to his normal model and returns to the player"):
     * the ticks he rises and swells over his owner's head, the tick he is thrown (the arm pointing), where he hangs (blocks over the
     * eyes, back of them, to the right), how many times his calm size he swells to, how far he can be thrown and how fast he flies
     * (blocks a tick: his flight's ticks clamped), the explosion (its radius, its blow at the heart, seconds alight, the crater, the
     * size the Dragon's bomb is drawn at), the burning ground (ticks, radius, a burn every so many ticks), his way home (ticks) and
     * the cooldown.
     */
    public static final int HEAVEN_RISE = 14;
    public static final int HEAVEN_THROW = 24;
    public static final double HEAVEN_UP = 7.5;
    public static final double HEAVEN_BACK = 0.8;
    public static final double HEAVEN_SIDE = 0.6;
    public static final double HEAVEN_GROWTH = 3.2;
    public static final double HEAVEN_RANGE = 48.0;
    public static final double HEAVEN_SPEED = 1.6;
    public static final int HEAVEN_FLIGHT_LEAST = 8;
    public static final int HEAVEN_FLIGHT_MOST = 30;
    public static final double HEAVEN_RADIUS = 7.0;
    public static final float HEAVEN_HURT = 20.0F;
    public static final int HEAVEN_FIRE = 8;
    public static final double HEAVEN_CRATER = 3.0;
    public static final double HEAVEN_BOMB = 5.0;
    public static final int HEAVEN_BURN = 170;
    public static final double HEAVEN_BURN_RADIUS = 6.0;
    public static final int HEAVEN_BURN_EVERY = 10;
    public static final float HEAVEN_BURN_HURT = 2.0F;
    public static final int HEAVEN_HOME = 24;
    public static final int HEAVEN_COOL = 400;

    /** Where Prometheus hangs while he swells, for eyes at ({@code x}, {@code y}, {@code z}) facing {@code yaw}: high over the head. */
    public static void heavenHome(double x, double y, double z, double yaw, double[] out) {
        double r = Math.toRadians(yaw);
        double fx = -Math.sin(r);
        double fz = Math.cos(r);
        double rx = -fz;
        double rz = fx;
        out[0] = x + rx * HEAVEN_SIDE - fx * HEAVEN_BACK;
        out[1] = y + HEAVEN_UP;
        out[2] = z + rz * HEAVEN_SIDE - fz * HEAVEN_BACK;
    }

    /**
     * How many times his calm size Prometheus is {@code t} ticks into Heavenly Fire: his attack model's size at once, swelling to
     * {@link #HEAVEN_GROWTH} by {@link #HEAVEN_RISE} with a throb past it and back (a sun bursting into being), then held, churning.
     */
    public static double heavenSwell(double t) {
        if (t <= 0.0) {
            return ENRAGED_GROWTH;
        }
        if (t < HEAVEN_RISE) {
            double u = t / HEAVEN_RISE;
            double e = 1.0 - Math.pow(1.0 - u, 3.0);
            double over = 0.12 * Math.sin(Math.PI * u) * u;
            return ENRAGED_GROWTH + (HEAVEN_GROWTH - ENRAGED_GROWTH) * (e + over);
        }
        return HEAVEN_GROWTH * (1.0 + 0.04 * Math.sin((t - HEAVEN_RISE) * 0.9));
    }

    /** His flight's ticks for a throw {@code distance} blocks long. */
    public static int heavenFlight(double distance) {
        int ticks = (int) Math.round(Math.max(0.0, distance) / HEAVEN_SPEED);
        return Math.max(HEAVEN_FLIGHT_LEAST, Math.min(HEAVEN_FLIGHT_MOST, ticks));
    }

    /** How far along his throw he is at {@code u} of its ticks (0 to 1): hurled, gathering speed as he goes (never past the end). */
    public static double heavenAlong(double u) {
        double c = Math.max(0.0, Math.min(1.0, u));
        return 0.35 * c + 0.65 * c * c;
    }

    /** How high above the straight line his throw bows at {@code u} (blocks), for a throw {@code distance} long. */
    public static double heavenBow(double u, double distance) {
        double c = Math.max(0.0, Math.min(1.0, u));
        return Math.sin(Math.PI * c) * Math.min(3.0, 0.08 * distance);
    }

    /** How far home Prometheus is {@code t} ticks after the explosion (0 at the blast, 1 at the shoulder): out fast, settling in. */
    public static double heavenHomeAt(double t) {
        double u = Math.max(0.0, Math.min(1.0, t / HEAVEN_HOME));
        return 1.0 - Math.pow(1.0 - u, 3.0);
    }

    /**
     * Where Prometheus floats while he breathes his fire, for eyes at ({@code x}, {@code y}, {@code z}) looking along {@code yaw} and
     * {@code pitch} (Minecraft's): ahead, up and to the right in the view's own frame (into {@code out}).
     */
    public static void beamHome(double x, double y, double z, double yaw, double pitch, double[] out) {
        double r = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        // the look, the view's right (level) and its up (the right crossed with the look)
        double lx = -Math.sin(r) * Math.cos(p);
        double ly = -Math.sin(p);
        double lz = Math.cos(r) * Math.cos(p);
        double rx = -Math.cos(r);
        double rz = -Math.sin(r);
        double ux = -rz * ly;
        double uy = rz * lx - rx * lz;
        double uz = rx * ly;
        out[0] = x + lx * BEAM_AHEAD + ux * BEAM_UP + rx * BEAM_SIDE;
        out[1] = y + ly * BEAM_AHEAD + uy * BEAM_UP;
        out[2] = z + lz * BEAM_AHEAD + uz * BEAM_UP + rz * BEAM_SIDE;
    }

    /** How far out a homie lunges toward a foe {@code distance} blocks away. */
    public static double lunge(double distance) {
        return Math.min(LUNGE_MOST, Math.max(0.0, distance) * LUNGE_SHARE);
    }

    /** How far into its lunge a striking homie is at {@code t} of {@link #STRIKE_LENGTH} (0 home, 1 furthest): out fast, back slow. */
    public static double lungeAt(double t) {
        if (t <= 0.0 || t >= STRIKE_LENGTH) {
            return 0.0;
        }
        if (t < STRIKE_AT) {
            double u = t / STRIKE_AT;
            return 1.0 - (1.0 - u) * (1.0 - u);
        }
        double u = (t - STRIKE_AT) / (STRIKE_LENGTH - STRIKE_AT);
        return 0.5 + 0.5 * Math.cos(Math.PI * u);
    }

    // ------------------------------------------------------------------------------------------------------ B: Thundercloud Rider

    /**
     * 5.3.0, B Thundercloud Rider (the owner: "Zeus enlarges and moves underneath the player, allowing them to ride him as a flying
     * mount"): how many times his size Zeus swells to under the rider, his middle under the rider's feet (in units of his own model:
     * the feet sink a little into the fluff of his top), how high the rider hovers over the ground (blocks: his cloud's foot just
     * clear of it, so he never sinks into it), the flight's speed (creative's is 0.05; sprinting doubles it), the energy a tick it
     * pours away (a full bar lasts {@link #rideSeconds} seconds), the ticks he takes to swoop under and swell, and the cooldown after
     * getting off.
     */
    public static final double RIDE_GROWTH = 1.6;
    public static final double RIDE_SINK = 1.6;
    public static final double RIDE_HOVER = 2.2;
    public static final float RIDE_SPEED = 0.07F;
    public static final double RIDE_DRAIN = 0.11;
    public static final int RIDE_SWOOP = 10;
    public static final int RIDE_COOL = 30;
    /** Zeus's cloud's lowest point under his middle (units of his model: the owner's zeus_calm reaches 1.75 down). */
    public static final double ZEUS_FOOT = 1.75;

    /** Zeus's size (times his own) {@code grow} of the way (0 to 1) into Thundercloud Rider. */
    public static double rideScale(double grow) {
        double g = Math.max(0.0, Math.min(1.0, grow));
        return 1.0 + (RIDE_GROWTH - 1.0) * g * g * (3.0 - 2.0 * g);
    }

    /** How far under the rider's feet Zeus's middle floats (blocks), {@code grow} of the way in. */
    public static double rideDrop(double grow) {
        return RIDE_SINK * ZEUS_SCALE * rideScale(grow);
    }

    /** How many seconds a full bar of energy carries the rider (the refill waits while it pours). */
    public static double rideSeconds(double most) {
        return most / RIDE_DRAIN / 20.0;
    }

    /** How far Zeus leans into the flight (degrees, + nose down) at {@code forward} blocks a tick along the rider's facing. */
    public static double rideLean(double forward) {
        return Math.max(-10.0, Math.min(14.0, forward * 32.0));
    }

    /** How far he banks (degrees) as the rider turns {@code turn} degrees a tick (into the turn, as a bird does). */
    public static double rideBank(double turn) {
        return Math.max(-18.0, Math.min(18.0, -turn * 1.6));
    }

    /** How squashed (-) or stretched (+) he is climbing or dropping at {@code up} blocks a tick. */
    public static double rideSquash(double up) {
        return Math.max(-0.22, Math.min(0.22, up * 0.9));
    }

    /**
     * How fast (blocks a tick, up) the rider is lifted at {@code above} blocks over the ground under them, already rising at
     * {@code rising}: nothing at the hover height or over it, a soft spring up below it (never a jolt), firmer the lower they are.
     */
    public static double rideLift(double above, double rising) {
        if (above >= RIDE_HOVER) {
            return rising;
        }
        double want = Math.min(0.42, (RIDE_HOVER - above) * 0.3);
        return Math.max(rising, want);
    }

    // ------------------------------------------------------------------------------------------------------ N: Heavenly Feuer Blitz

    /**
     * 5.3.1, N Heavenly Feuer Blitz (the owner: "Prometheus and Zeus fly towards the targeted location ... Together, they create a
     * devastating elemental storm consisting of swirling flames, repeated deep-purple lightning strikes and powerful wind ... Large
     * persistent area of effect ... Repeatedly damages enemies inside the storm. Consumes two stored souls"): how far it can be cast,
     * the souls it costs, the ticks the homies fly there, how long the storm rages, its radius and the height of its fire funnel (Zeus
     * over its top, Prometheus in it), its burn (every so many ticks, the blow, seconds alight), its bolts (every so many ticks, the
     * blow, the stun), its wind (round, in, up: blocks a tick), how much bigger the homies grow in it, how far round they circle and
     * how fast, and the cooldown. 5.3.7 (the owner: "Heavenly Fury Blitz, that move should also be like bigger. It should be a bigger
     * AoE. Like in every way, like a bigger tornado, like the homies like twirling like around more wider ... just overall just bigger
     * things so it's easier to hit"): half as wide again and as tall (radius 8 to 12, its funnel 8 to 12 high), the homies circling
     * wider (Zeus's ring 2.4 to 4.2) and growing more in it (1.45 to 1.8 times), a bolt every five ticks over the wider ground.
     */
    public static final double BLITZ_RANGE = 40.0;
    public static final int BLITZ_SOULS = 2;
    public static final int BLITZ_FLY = 12;
    public static final int BLITZ_STORM = 140;
    public static final double BLITZ_RADIUS = 12.0;
    public static final double BLITZ_TALL = 12.0;
    public static final int BLITZ_EVERY = 10;
    public static final float BLITZ_HURT = 3.0F;
    public static final int BLITZ_FIRE = 3;
    public static final int BLITZ_BOLT_EVERY = 5;
    public static final float BLITZ_BOLT_HURT = 5.0F;
    public static final int BLITZ_STUN = 10;
    public static final double BLITZ_SPIN = 0.32;
    public static final double BLITZ_PULL = 0.12;
    public static final double BLITZ_UP = 0.05;
    public static final double BLITZ_GROW = 1.8;
    public static final double BLITZ_ORBIT = 4.2;
    public static final double BLITZ_TURN = 0.1;
    public static final int BLITZ_COOL = 360;

    /** The whole move (ticks): the flight there and the storm. */
    public static int blitzLength() {
        return BLITZ_FLY + BLITZ_STORM;
    }

    /**
     * Where a homie is {@code t} ticks into the storm over its foot at ({@code x}, {@code y}, {@code z}) (into {@code out}): Zeus high over
     * the fire funnel's top (the fire rises into his cloud, his bolts come down through it), Prometheus circling it halfway up, just
     * outside its flames (so his angry face is seen), feeding it.
     */
    public static void blitzSeat(double x, double y, double z, double t, boolean prometheus, double[] out) {
        double a = t * BLITZ_TURN + (prometheus ? 0.0 : Math.PI);
        double r = prometheus ? BLITZ_RADIUS * 0.62 : BLITZ_ORBIT * 0.5;
        out[0] = x + Math.cos(a) * r;
        out[1] = y + (prometheus ? BLITZ_TALL * 0.45 : BLITZ_TALL + 1.4) + 0.35 * Math.sin(t * 0.17 + (prometheus ? 0.0 : 1.7));
        out[2] = z + Math.sin(a) * r;
    }

    /** How far along their flight to the storm the homies are {@code t} ticks in (0 to 1: off fast, settling in over it). */
    public static double blitzFlight(double t) {
        double u = Math.max(0.0, Math.min(1.0, t / BLITZ_FLY));
        return 1.0 - Math.pow(1.0 - u, 3.0);
    }

    /** How strong the storm is {@code t} ticks after it starts (0 to 1): roaring up within a second, raging, dying down at its end. */
    public static double blitzStrength(double t) {
        if (t <= 0.0 || t >= BLITZ_STORM) {
            return 0.0;
        }
        return Math.min(1.0, t / 16.0) * Math.min(1.0, (BLITZ_STORM - t) / 12.0);
    }

    /**
     * The storm's wind on a body ({@code dx}, {@code dz}) from its middle (into {@code out}: x, y, z blocks a tick): round it
     * (counter-clockwise from above), drawn in to a ring at half its radius, lifted a little; nothing outside it.
     */
    public static void blitzWind(double dx, double dz, double strength, double[] out) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > BLITZ_RADIUS || strength <= 0.0) {
            out[0] = 0.0;
            out[1] = 0.0;
            out[2] = 0.0;
            return;
        }
        double ux = r < 1.0E-3 ? 1.0 : dx / r;
        double uz = r < 1.0E-3 ? 0.0 : dz / r;
        double pull = Math.max(-1.0, Math.min(1.0, (BLITZ_RADIUS * 0.5 - r) / (BLITZ_RADIUS * 0.5))) * BLITZ_PULL;
        out[0] = (-uz * BLITZ_SPIN + ux * pull) * strength;
        out[1] = BLITZ_UP * strength;
        out[2] = (ux * BLITZ_SPIN + uz * pull) * strength;
    }

    // ------------------------------------------------------------------------------------------------------ the homies' state (synced)

    /** A homie's state, as its owner's clients are told it (server/SoruMoves, S2CUoFx HOMIES): calm, or its attack model. */
    public static final int CALM = 0;
    public static final int ENRAGED = 1;

    /** The state of both homies in one number: Prometheus's in the low bits, Zeus's above, whether they show in bit 8. */
    public static int pack(int prometheus, int zeus, boolean shown) {
        return pack(prometheus, zeus, shown, false);
    }

    /** As {@link #pack(int, int, boolean)}, and 5.3.0: whether the owner rides Zeus (Thundercloud Rider) in bit 9. */
    public static int pack(int prometheus, int zeus, boolean shown, boolean riding) {
        return (prometheus & 15) | (zeus & 15) << 4 | (shown ? 1 << 8 : 0) | (riding ? 1 << 9 : 0);
    }

    public static boolean riding(int packed) {
        return (packed & 1 << 9) != 0;
    }

    public static int prometheus(int packed) {
        return packed & 15;
    }

    public static int zeus(int packed) {
        return packed >> 4 & 15;
    }

    public static boolean shown(int packed) {
        return (packed & 1 << 8) != 0;
    }
}
