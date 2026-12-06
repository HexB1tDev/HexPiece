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
    public static final int POCUS_PULL_PLAYER = 200;
    public static final int POCUS_PULL_OTHER = 100;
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
    public static final double LUNGE_MOST = 4.0;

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

    // ------------------------------------------------------------------------------------------------------ the homies' state (synced)

    /** A homie's state, as its owner's clients are told it (server/SoruMoves, S2CUoFx HOMIES): calm, or its attack model. */
    public static final int CALM = 0;
    public static final int ENRAGED = 1;

    /** The state of both homies in one number: Prometheus's in the low bits, Zeus's above, whether they show in bit 8. */
    public static int pack(int prometheus, int zeus, boolean shown) {
        return (prometheus & 15) | (zeus & 15) << 4 | (shown ? 1 << 8 : 0);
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
