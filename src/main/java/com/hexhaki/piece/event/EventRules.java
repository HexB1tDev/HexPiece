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
package com.hexhaki.piece.event;

import com.hexhaki.piece.quest.Deed;
import java.util.List;

/**
 * Phase 6 (the owner's timed world events): the rules, pure. When the next event comes, how hard it is for who is online, how many of
 * its foes, what a deed is worth to it, and what each hand's share of its rewards comes to. server/WorldEvents runs them.
 *
 * <p>Rewards by contribution: an average share of the points earns the event's XP and Hexes (scaled by its difficulty); more earns
 * more, up to {@link #MOST_SHARE} times the average, less earns less, down to {@link #LEAST_SHARE}; under {@link #QUALIFY} points earns
 * nothing (no reward for showing up). The objective met: {@link #SUCCESS} times for its side. Crewmates who each earned a share:
 * {@link #CREW_BONUS} more for every other crewmate who did too, up to {@link #CREW_MOST}. The top hand takes the event's prize too.
 */
public final class EventRules {
    /** The clock: ticks a second, a minute. */
    public static final long SECOND = 20L;
    public static final long MINUTE = 1200L;
    /** The first event after the server starts (ticks). */
    public static final long FIRST = 60L * MINUTE;
    /** Points a hand needs to earn a share. */
    public static final double QUALIFY = 10.0;
    /** A share's bounds, against the average. */
    public static final double LEAST_SHARE = 0.4;
    public static final double MOST_SHARE = 2.5;
    /** The objective met: its side's rewards this many times. */
    public static final double SUCCESS = 1.5;
    /** Each other crewmate with a share: this much more; at most this much in all. */
    public static final double CREW_BONUS = 0.10;
    public static final double CREW_MOST = 0.30;
    /** The chests the treasure ship throws up as she goes down, where fewer than that have a share in them. */
    public static final int CARGO = 4;
    /** The part of an even share that makes a hand in the treasure ship's fall. */
    static final double HAND = 0.25;
    /** The most difficulty (a full server of high levels). */
    public static final double HARDEST = 4.0;

    /** Worth, in points: a whole foe hurt from full to nothing (its kill on top, below), a ship's hull, a repair of her whole hull. */
    public static final double BEAST = 100.0;
    public static final double BEAST_KILL = 50.0;
    public static final double SHIP = 150.0;
    public static final double SHIP_SUNK = 100.0;
    public static final double TREASURE_SHIP = 200.0;
    public static final double RAIDER = 60.0;
    public static final double WANTED_MAN = 300.0;
    public static final double WANTED_KILL = 150.0;
    public static final double MEND = 300.0;

    /** How far from an event's middle counts as there (blocks): the sea's, round an island past its shore. */
    public static final double SEA_REACH = 200.0;
    public static final double SHORE_REACH = 80.0;
    /** How near a player must be for the event's foes to come up (blocks; the world is loaded there). */
    public static final double SPAWN_NEAR = 176.0;
    /** A sea event's middle from the player it is drawn round (blocks), and how clear of every island. */
    public static final double SEA_FROM = 350.0;
    public static final double SEA_FROM_MORE = 250.0;
    public static final double ISLAND_CLEAR = 150.0;

    /** The sinking ship: her hull at the start (of her most), lost a second, and mended enough to be saved. */
    public static final double RESCUE_START = 0.22;
    public static final double RESCUE_LEAK = 0.0006;
    public static final double RESCUE_SAVED = 0.9;

    private EventRules() {
    }

    /** Ticks until the next event: between {@code least} and {@code most} minutes, by {@code roll} (0 to 1). */
    public static long gap(double roll, double least, double most) {
        double lo = Math.max(1.0, Math.min(least, most));
        double hi = Math.max(lo, Math.max(least, most));
        return Math.round((lo + (hi - lo) * Math.max(0.0, Math.min(1.0, roll))) * MINUTE);
    }

    /** The event drawn by {@code roll} among {@code open} (never {@code last} when another is open), or null if none is. */
    public static WorldEvent pick(double roll, WorldEvent last, List<WorldEvent> open) {
        List<WorldEvent> pool = new java.util.ArrayList<>(open);
        if (pool.size() > 1) {
            pool.remove(last);
        }
        if (pool.isEmpty()) {
            return null;
        }
        return pool.get(Math.min(pool.size() - 1, (int) Math.floor(Math.max(0.0, roll) * pool.size())));
    }

    /** How hard it is for {@code players} able to take part, of {@code averageLevel}: 1 for one fresh hand, more for more and stronger. */
    public static double difficulty(int players, double averageLevel) {
        double d = 1.0 + 0.25 * Math.max(0, players - 1) + Math.max(0.0, averageLevel) / 200.0;
        return Math.min(HARDEST, d);
    }

    /** Its ships' tier by the hands' average level. */
    public static int tier(double averageLevel) {
        return averageLevel < 80 ? 1 : averageLevel < 200 ? 2 : 3;
    }

    /** How many of its foes (beasts, ships, raiders, guards) for {@code players} able to take part. */
    public static int count(WorldEvent e, int players) {
        int p = Math.max(1, players);
        return switch (e) {
            case SEA_BEASTS -> clamp(2 + p / 2, 2, 6);
            case BLOCKADE -> clamp(2 + p / 2, 2, 5);
            case RAID -> clamp(6 + 3 * p, 6, 24);
            case NAVAL_BATTLE -> clamp(2 + p / 3, 2, 4);
            case MERCHANT_FLEET -> clamp(1 + p / 3, 2, 3);
            case MANHUNT -> 2; // his guards
            default -> 1;
        };
    }

    /** The objective's target for {@code players} (beasts to beat, dishes to cook, cheer to raise; 100 for a percentage). */
    public static int target(WorldEvent e, int players) {
        int p = Math.max(1, players);
        return switch (e) {
            case SEA_BEASTS, BLOCKADE, RAID, NAVAL_BATTLE -> count(e, players);
            case COOKING -> clamp(20 * p, 20, 200);
            case FESTIVAL -> clamp(150 * p, 150, 1500);
            case RESCUE -> 100;
            case MERCHANT_FLEET -> clamp(5 * p, 5, 40);
            default -> 1;
        };
    }

    /**
     * 5.8.9: the most ships an event may ever launch for {@code players}: each of its ships three times over (one lost from sight when
     * no one is near is sent again when someone returns), and two more. A ceiling no fault can pass: an event never fills the sea.
     */
    public static int mostShips(WorldEvent e, int players) {
        int ships = switch (e) {
            case BLOCKADE, MERCHANT_FLEET -> count(e, players);
            case NAVAL_BATTLE -> 2 * count(e, players);
            case TREASURE_FLEET, RESCUE -> 1;
            default -> 0;
        };
        return ships == 0 ? 0 : 3 * ships + 2;
    }

    /** How many of its foes stand at once. */
    public static int atOnce(WorldEvent e) {
        return e == WorldEvent.RAID ? 6 : 64;
    }

    /** A foe's worth hurt from full to nothing, by the event. */
    public static double worth(WorldEvent e) {
        return switch (e) {
            case SEA_BEASTS -> BEAST;
            case RAID -> RAIDER;
            case MANHUNT -> WANTED_MAN;
            case TREASURE_FLEET -> TREASURE_SHIP;
            default -> SHIP;
        };
    }

    /** Points for {@code damage} done to a foe of {@code most} health, worth {@code worth} whole. */
    public static double hurt(double damage, double most, double worth) {
        if (damage <= 0.0 || most <= 0.0) {
            return 0.0;
        }
        return worth * Math.min(damage, most) / most;
    }

    /** A sea fighter's kill, by its rank (0 a grunt, 1 an officer, 2 a captain). */
    public static double fighterKill(int rank) {
        return rank >= 2 ? 80.0 : rank == 1 ? 40.0 : 20.0;
    }

    /**
     * What {@code count} of {@code deed} ({@code detail}) is worth to event {@code e} for a player of {@code side} ("PIRATE", or ""
     * before they set sail), where it counts ({@code there}: they are in its place), {@code dishes} the cooking festival's. 0: nothing.
     */
    public static double deed(WorldEvent e, Deed deed, String detail, int count, String side, boolean there, List<String> dishes) {
        String d = detail == null ? "" : detail;
        boolean pirate = "PIRATE".equals(side);
        int n = Math.max(1, Math.min(count, 64));
        switch (e) {
            case COOKING -> {
                if (deed != Deed.COOK) {
                    return 0.0;
                }
                boolean first = d.startsWith("new:");
                String id = first ? d.substring(4) : d;
                return dishes.contains(id) ? 15.0 * n + (first ? 30.0 : 0.0) : 0.0;
            }
            case FESTIVAL -> {
                if (!there) {
                    return 0.0;
                }
                return switch (deed) {
                    case TRADE -> 15.0;
                    case COOK -> Math.min(40.0, 5.0 * n);
                    case CHAT -> 10.0;
                    case BEFRIEND -> 20.0;
                    case FAMILY_GIFT -> 15.0;
                    case ROB -> -50.0;
                    default -> 0.0;
                };
            }
            case TREASURE_FLEET -> {
                return deed == Deed.CRATE && there ? 25.0 : 0.0;
            }
            case RAID -> {
                return deed == Deed.ROB && there && pirate ? 60.0 : 0.0;
            }
            default -> {
                return 0.0;
            }
        }
    }

    /** Whether {@code side} ("PIRATE" or "") gets the success bonus of event {@code e} that {@code met} its objective ({@code winner}: the naval battle's winning side). */
    public static boolean bonus(WorldEvent e, String side, boolean met, String winner) {
        return switch (e.goal) {
            case ALL -> met;
            case SIDES -> winner != null && !winner.isEmpty() && (side.isEmpty() ? met : winner.equals(side));
        };
    }

    /** Whose work was a real part of the event's, by their {@code points}: whoever has most first. */
    public static java.util.List<java.util.UUID> hands(java.util.Map<java.util.UUID, Double> points) {
        double all = 0.0;
        for (double p : points.values()) {
            all += Math.max(0.0, p);
        }
        double least = Math.max(QUALIFY, all / Math.max(1, points.size()) * HAND);
        java.util.List<java.util.UUID> out = new java.util.ArrayList<>();
        points.forEach((id, p) -> {
            if (p >= least) {
                out.add(id);
            }
        });
        out.sort((a, b) -> Double.compare(points.get(b), points.get(a)));
        return out;
    }

    /**
     * One hand's reward: {xp, hexes} for {@code points} of a total {@code total} among {@code qualified} hands with a share, the
     * event's {@code xp} and {@code hexes} for an average share, at {@code difficulty}, {@code bonus} the success's, {@code crewmates}
     * the other crewmates with a share. {0, 0} under {@link #QUALIFY}.
     */
    public static long[] reward(double points, double total, int qualified, double xp, int hexes, double difficulty, boolean bonus,
        int crewmates) {
        if (points < QUALIFY || total <= 0.0 || qualified <= 0) {
            return new long[] {0L, 0L};
        }
        double average = total / qualified;
        double share = Math.max(LEAST_SHARE, Math.min(MOST_SHARE, points / average));
        double scale = share * Math.max(1.0, Math.min(HARDEST, difficulty)) * (bonus ? SUCCESS : 1.0)
            * (1.0 + Math.min(CREW_MOST, CREW_BONUS * Math.max(0, crewmates)));
        return new long[] {Math.round(xp * scale), Math.max(1L, Math.round(hexes * scale))};
    }

    /** "2:59", "1h 04m" (seconds). */
    public static String clock(long seconds) {
        long s = Math.max(0L, seconds);
        if (s >= 3600) {
            return s / 3600 + "h " + (s % 3600 / 60 < 10 ? "0" : "") + s % 3600 / 60 + "m";
        }
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    /** The compass word for a bearing from (fx, fz) to (tx, tz) ("north-east"; Minecraft's north is -z). */
    public static String compass(double fx, double fz, double tx, double tz) {
        double a = Math.toDegrees(Math.atan2(tx - fx, -(tz - fz)));
        String[] words = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};
        return words[Math.floorMod((int) Math.round(a / 45.0), 8)];
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
