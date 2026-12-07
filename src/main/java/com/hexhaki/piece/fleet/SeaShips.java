package com.hexhaki.piece.fleet;

/**
 * 5.3.8, the sea's own ships (the owner's sea exploration list: "enemy pirate crews with randomized ships, different randomized flags
 * and whatsoever. Like the ships that naturally spawn are not rideable by the player, and if the player moves too far away from them,
 * they despawn ... but the player's ships, player-owned ships, never despawn ... Marine ships, the biggest ones, are the rarest. Same for
 * the pirate"), pure: where and how often they come, which hull, how fitted, painted and flagged, how many aboard, how they sail, and
 * when they go. The server's half is server/SeaShipsServer; the ship's own half is FleetShip.natural (never a player's: no helm, no gun,
 * no chest, no bed, no hammer for a player aboard her).
 */
public final class SeaShips {
    private SeaShips() {
    }

    // ------------------------------------------------------------------------------------------------------------ where and how often

    /** Each player at sea is looked round for a new ship this often (ticks), with this chance. */
    public static final int TRY_EVERY = 600;
    public static final double CHANCE = 0.4;
    /** A new ship comes up this far from the player (blocks, level): far enough to be seen coming, near enough to be met. */
    public static final double NEAR = 72.0;
    public static final double FAR = 112.0;
    /** The sea's ships within {@link #AROUND} of a player: at most {@link #MOST_AROUND}; in a whole level at most {@link #MOST}. */
    public static final double AROUND = 192.0;
    public static final int MOST_AROUND = 2;
    public static final int MOST = 16;
    /** Never within this of the world's spawn (its harbour is for the players' own ships). */
    public static final double HOME = 320.0;
    /** The sea under her: at least this deep everywhere under her hull, and open this wide round her (blocks). */
    public static final int DEPTH = 5;
    public static final double ROOM = 6.0;
    /** A player at sea: on open water (in it, over it, or aboard a ship), so ships never come for someone walking inland. */
    public static final int SEA_UNDER = 4;

    // ------------------------------------------------------------------------------------------------------------ when they go

    /**
     * She goes (with everyone of her crew) once no player has been within {@link #GONE} of her for {@link #GONE_AFTER} ticks (where the
     * world still ticks her that far from everyone); and she is never saved: when the world lets go of her waters (every player far
     * beyond them, or gone from the game) she goes with them, her crew too. Player-owned ships are saved and never go.
     */
    public static final double GONE = 192.0;
    public static final int GONE_AFTER = 600;

    /** Whether she should go, {@code alone} ticks with no player within {@link #GONE}. */
    public static boolean gone(int alone) {
        return alone >= GONE_AFTER;
    }

    // ------------------------------------------------------------------------------------------------------------ which ship

    /** The three sizes (the line's tier): the smallest most often, the biggest the rarest (the owner's). */
    public static final double[] TIER_WEIGHT = {0.62, 0.30, 0.08};

    /** The tier (1 to 3) a roll (0 to 1) gives. */
    public static int tier(double roll) {
        double at = 0.0;
        for (int i = 0; i < TIER_WEIGHT.length; i++) {
            at += TIER_WEIGHT[i];
            if (roll < at) {
                return i + 1;
            }
        }
        return TIER_WEIGHT.length;
    }

    /** Whether the side is the pirates' (a roll 0 to 1): half and half. */
    public static boolean pirate(double roll) {
        return roll < 0.5;
    }

    /** Her crew by her tier (besides her captain at the helm's side). */
    public static int crew(int tier) {
        return tier <= 1 ? 3 : tier == 2 ? 5 : 8;
    }

    /** Her crew's captain: one in the biggest, an officer in the middling, none in the smallest. */
    public static int officers(int tier) {
        return tier <= 1 ? 0 : 1;
    }

    // ------------------------------------------------------------------------------------------------------------ how she sails

    /** Her sails while she cruises (1 to {@link ShipMotion#SAILS_MAX}). */
    public static final int CRUISE = 2;
    /** She keeps her heading this long (ticks) before she picks a new one, within {@link #VEER} degrees of it. */
    public static final int HOLD_MIN = 400;
    public static final int HOLD_MAX = 900;
    public static final double VEER = 70.0;
    /** She looks this far ahead of her bow for land or another hull (blocks), and turns away from what she finds. */
    public static final double LOOK = 18.0;
    /** The turns (degrees from her heading) she tries, nearest first, when her course runs into something. */
    public static final double[] TURNS = {45.0, -45.0, 90.0, -90.0, 135.0, -135.0, 180.0};
    /** Within this many degrees of her new heading she holds her rudder amidships. */
    public static final double ON_COURSE = 4.0;

    /** Her rudder (-1 to port, 0, 1 to starboard) to come from heading {@code yaw} to {@code want} (radians, Minecraft's yaw). */
    public static int rudder(double yaw, double want) {
        double d = Math.toDegrees(wrap(want - yaw));
        if (Math.abs(d) <= ON_COURSE) {
            return 0;
        }
        return d > 0 ? 1 : -1;
    }

    /** An angle brought within -PI .. PI. */
    public static double wrap(double a) {
        double t = (a + Math.PI) % (2.0 * Math.PI);
        if (t < 0.0) {
            t += 2.0 * Math.PI;
        }
        return t - Math.PI;
    }

    // ------------------------------------------------------------------------------------------------------------ her look

    /** Her name: a pirate crew's ship or a Marine one's, for {@code seed}. */
    public static String name(boolean pirate, long seed) {
        java.util.Random r = new java.util.Random(seed * 31L + 7L);
        if (pirate) {
            return PIRATE_FIRST[r.nextInt(PIRATE_FIRST.length)] + " " + PIRATE_SECOND[r.nextInt(PIRATE_SECOND.length)];
        }
        return MARINE_NAMES[r.nextInt(MARINE_NAMES.length)] + " " + (char) ('A' + r.nextInt(8)) + "-" + (10 + r.nextInt(90));
    }

    static final String[] PIRATE_FIRST = {"Black", "Crimson", "Rotten", "Howling", "Grinning", "Salted", "Drowned", "Wicked", "Iron",
        "Scarlet", "Hungry", "Laughing", "Cursed", "Rusty", "Bloody", "Thunder", "Gilded", "Mad", "Sea", "Bone"};
    static final String[] PIRATE_SECOND = {"Gull", "Kraken", "Serpent", "Widow", "Shark", "Marauder", "Revenge", "Fortune", "Hound",
        "Jackal", "Corsair", "Raven", "Tide", "Fang", "Barracuda", "Lantern", "Cutlass", "Skull", "Mermaid", "Storm"};
    static final String[] MARINE_NAMES = {"Justice", "Resolve", "Vigilant", "Steadfast", "Sentinel", "Bulwark", "Guardian", "Valor",
        "Order", "Warden", "Constant", "Tenacity"};
}
