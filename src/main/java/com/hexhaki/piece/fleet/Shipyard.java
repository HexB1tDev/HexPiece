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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 5.1.2 (the pack's prompt, "Required shipwright NPC and fleet progression": "Implement the faction shipwright as the survival entry point
 * to sailing. A new player visits the dock, previews a starter, purchases it, takes the helm, comes back for a physical mast-and-sail
 * refit, then eventually trades into a larger hull"): the shipwright's counter's rules (pure; the server checks and pays them,
 * server/ShipwrightServer; the counter shows them, client/fleet/CounterScreen and ui/CounterView; FleetTests).
 *
 * <p>The starters are the first hull of each line (the Cinderfin Sloop, the Tern Patrol Cutter); they are launched, owned, at the
 * shipwright's berth: the nearest open water near them where the whole hull fits ({@link #berthOrder}, her bow away from the shore). A
 * ship within {@link #DOCK} of the shipwright is "at the dock": her owner may refit her there (the hammer's menu, without the hammer) or
 * commission her line's next hull, paying its catalog price less the trade-in allowance of the old hull ({@link #allowance}: the
 * catalog's {@code trade_in}, 55 % of her price, her damage weighing half), when their standing is high enough ({@link #standingNeeded}).
 * HexPiece has no money: every price is paid in materials (fleet/Shipwright.priced).
 */
public final class Shipyard {
    /** How near the shipwright one must stand to deal with them (blocks). */
    public static final double TALK = 8.0;
    /** How far from the shipwright, or from one of their berths, a ship may lie and still be at the dock (blocks, her nearest side). */
    public static final double DOCK = 48.0;
    /** How far from the shipwright a berth is looked for (blocks) and in what steps. */
    public static final int BERTH_RANGE = 40;
    public static final int BERTH_STEP = 2;
    /**
     * 6.8.4: an inland shipwright's (a village at its island's heart, no open water within {@link #BERTH_RANGE}): the shore is looked
     * for along {@link #SHORE_RAYS} headings out to {@link #SHORE_RANGE} blocks, and a berth within {@link #SHORE_BERTH} of the
     * nearest open water found, at most {@link #SHORE_TRIES} shore points, each {@link #SHORE_APART} blocks from the others.
     */
    public static final int SHORE_RANGE = 240;
    public static final int SHORE_RAYS = 64;
    public static final int SHORE_BERTH = 32;
    public static final int SHORE_TRIES = 6;
    public static final int SHORE_APART = 16;
    /** The catalog's trade-in: the fraction of her price allowed, and how much her condition weighs in it. */
    public static final double TRADE_FRACTION = 0.55;
    public static final double CONDITION_WEIGHT = 0.5;
    /** The standing (Standing.level: a pirate's bounty band, a marine's honor band) a second- and a third-tier hull ask by default. */
    public static final int BRIG_STANDING = 1;
    public static final int FLAGSHIP_STANDING = 2;
    /** The counter's actions (network/C2SShipwright). */
    public static final int BUY = 0;
    public static final int HAMMER = 1;
    public static final int COMMISSION = 2;
    public static final int REFIT = 3;
    /** 5.1.3: the counter closed (the shipwright free again). */
    public static final int LEAVE = 4;

    private Shipyard() {
    }

    /** The starters: every first-tier hull no other hull trades up into, pirates' first. */
    public static List<String> starters() {
        List<String> out = new ArrayList<>();
        for (String side : new String[] {"pirate", "marine"}) {
            for (String id : ShipTypes.IDS) {
                ShipType t = ShipTypes.get(id);
                if (t.side.equals(side) && t.tier == 1 && !tradedInto(id)) {
                    out.add(id);
                }
            }
        }
        return out;
    }

    static boolean tradedInto(String id) {
        for (String other : ShipTypes.IDS) {
            if (id.equals(ShipTypes.get(other).upgradeTo)) {
                return true;
            }
        }
        return false;
    }

    /** What a starter costs. */
    public static List<Shipwright.Part> starterCost(ShipType t) {
        return Shipwright.priced(t.price);
    }

    /** The shipwright's Hammer's price (an iron head on a plank handle). */
    public static List<Shipwright.Part> hammerCost() {
        return List.of(new Shipwright.Part(Shipwright.IRON, 3), new Shipwright.Part(Shipwright.PLANKS, 2));
    }

    /** The trade-in allowance for {@code old} (catalog price units) in {@code condition} (her health, 0..1). */
    public static int allowance(ShipType old, double condition) {
        double c = Math.max(0.0, Math.min(1.0, condition));
        return (int) Math.round(old.price * TRADE_FRACTION * (1.0 - CONDITION_WEIGHT * (1.0 - c)));
    }

    /** What commissioning {@code next} costs, trading in {@code old} in {@code condition}. */
    public static List<Shipwright.Part> commission(ShipType old, ShipType next, double condition) {
        return Shipwright.priced(Math.max(0, next.price - allowance(old, condition)));
    }

    /** The standing a hull of {@code tier} asks ({@code brig}, {@code flagship}: the server's config). */
    public static int standingNeeded(int tier, int brig, int flagship) {
        return tier >= 3 ? flagship : tier == 2 ? brig : 0;
    }

    /** Why {@code player} of {@code level} may not commission a hull of {@code tier} (null: they may); creative: always. */
    public static String standingBlocked(int tier, int level, int brig, int flagship, boolean creative) {
        int needed = standingNeeded(tier, brig, flagship);
        if (creative || level >= needed) {
            return null;
        }
        long renown = renownFor(needed);
        return "Needs a " + com.hexhaki.piece.PieceRules.berries(renown) + " bounty or a "
            + com.hexhaki.piece.PieceRules.title(com.hexhaki.piece.Faction.MARINE, renown) + "'s honor";
    }

    /** The least renown of a standing level. */
    public static long renownFor(int level) {
        return com.hexhaki.piece.Standing.least(level);
    }

    /** A hull as the counter describes her; 5.2.4: her floors and their squares (fleet/DeckGrid), each hers to furnish by hand. */
    public record Facts(String side, String name, int tier, int length, int beam, int seats, int mounts, int floors, int squares,
                        String sails, String handling) {
    }

    /** {@code t}'s facts, carrying {@code rig} ("working", "topsail"). */
    public static Facts facts(ShipType t, String rig) {
        ShipType bare = t.bare;
        int seats = 0;
        for (ShipType.Point p : bare.points.values()) {
            if ("seat".equals(p.kind())) {
                seats++;
            }
        }
        int mounts = 0;
        for (ShipType.Slot s : bare.slots) {
            if (s.kind().contains("cannon") || s.kind().contains("turret")) {
                mounts++;
            }
        }
        // 5.2.4: her floors and their squares, every one hers to furnish by hand (fleet/DeckGrid)
        Dockyard.Rooms rooms = Dockyard.rooms(bare.id);
        int floors = 0;
        int squares = 0;
        if (rooms != null) {
            for (DeckGrid.Floor f : rooms.grid.floors) {
                floors++;
                int gx0 = (int) Math.floor(f.x0 / DeckGrid.CELL);
                int gz0 = (int) Math.floor(f.z0 / DeckGrid.CELL);
                int gx1 = (int) Math.ceil((f.x0 + (double) f.w / rooms.grid.res) / DeckGrid.CELL);
                int gz1 = (int) Math.ceil((f.z0 + (double) f.h / rooms.grid.res) / DeckGrid.CELL);
                for (int gx = gx0; gx <= gx1; gx++) {
                    for (int gz = gz0; gz <= gz1; gz++) {
                        squares += rooms.grid.square(f, gx, gz) ? 1 : 0;
                    }
                }
            }
        }
        int length = (int) Math.round(bare.hullLength > 0 ? bare.hullLength : bare.maxZ - bare.minZ);
        int beam = (int) Math.round(bare.beam > 0 ? bare.beam : bare.maxX - bare.minX);
        ShipType.Rig r = bare.rig(rig);
        String sails = sails(bare, r);
        return new Facts(bare.side, bare.name, bare.tier, length, beam, seats, mounts, floors, squares, sails, handling(r));
    }

    /** Her sail plan in words: "Working rig" / "Topsail rig" and her masts. */
    static String sails(ShipType bare, ShipType.Rig rig) {
        int masts = 0;
        for (String bone : bare.pivots.keySet()) {
            if (bone.toLowerCase(Locale.ROOT).matches("mast_\\d+")) {
                masts++; // the pack's masts: mast_1, mast_2, mast_3
            }
        }
        String plan = rig == null || "working".equals(rig.id()) ? "Working rig" : Shipwright.words(rig.id()) + " rig";
        return masts > 0 ? plan + ", " + masts + (masts == 1 ? " mast" : " masts") : plan;
    }

    /** Her handling under full sail (ShipMotion's own numbers with her rig's factors): "7.2 blocks/s, turns 24°/s". */
    static String handling(ShipType.Rig rig) {
        double[] f = rig == null ? null : rig.factors();
        double sail = f == null ? 1.0 : Math.max(0.5, Math.min(2.0, f[0]));
        double turn = f == null ? 1.0 : Math.max(0.5, Math.min(2.0, f[2]));
        double speed = ShipMotion.SAIL_SPEED[ShipMotion.SAIL_SPEED.length - 1] * 20.0 * Math.sqrt(sail);
        double turns = Math.toDegrees(ShipMotion.MAX_TURN) * 20.0 * turn;
        return String.format(Locale.ROOT, "%.1f blocks/s, turns %.0f°/s", speed, turns);
    }

    /**
     * The berth's search: offsets (dx, dz) from the shipwright out to {@code range} in {@code step}s, nearest first (ties in a fixed
     * order: the same berth every time for the same shore).
     */
    public static List<int[]> berthOrder(int range, int step) {
        List<int[]> out = new ArrayList<>();
        for (int dx = -range; dx <= range; dx += step) {
            for (int dz = -range; dz <= range; dz += step) {
                if (dx * dx + dz * dz <= range * range) {
                    out.add(new int[] {dx, dz});
                }
            }
        }
        out.sort((a, b) -> {
            int c = Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]);
            if (c != 0) {
                return c;
            }
            c = Integer.compare(a[0], b[0]);
            return c != 0 ? c : Integer.compare(a[1], b[1]);
        });
        return out;
    }

    /** The points along heading {@code ray} (of {@link #SHORE_RAYS}) out from the shipwright, past BERTH_RANGE to SHORE_RANGE (dx, dz). */
    public static List<int[]> ray(int ray) {
        double a = 2.0 * Math.PI * ray / SHORE_RAYS;
        List<int[]> out = new ArrayList<>();
        for (int d = BERTH_RANGE; d <= SHORE_RANGE; d += BERTH_STEP) {
            out.add(new int[] {(int) Math.round(Math.sin(a) * d), (int) Math.round(Math.cos(a) * d)});
        }
        return out;
    }

    /**
     * The shore points to look for a berth round, nearest first: of the open water found along each ray (dx, dz), at most SHORE_TRIES,
     * each SHORE_APART from those taken before it.
     */
    public static List<int[]> shores(List<int[]> found) {
        List<int[]> sorted = new ArrayList<>(found);
        sorted.sort((a, b) -> Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]));
        List<int[]> out = new ArrayList<>();
        for (int[] s : sorted) {
            boolean near = false;
            for (int[] t : out) {
                int dx = s[0] - t[0];
                int dz = s[1] - t[1];
                near |= dx * dx + dz * dz < SHORE_APART * SHORE_APART;
            }
            if (!near) {
                out.add(s);
            }
            if (out.size() == SHORE_TRIES) {
                break;
            }
        }
        return out;
    }

    /**
     * The headings tried at a berth offset (dx, dz) from the shipwright (radians, Minecraft's yaw: 0 toward +Z), best first: her bow
     * straight away from the shipwright (out to sea), then turned a little either way, then broadside to the shore.
     */
    public static double[] headings(int dx, int dz) {
        double away = dx == 0 && dz == 0 ? 0.0 : Math.atan2(-dx, dz);
        double q = Math.PI / 4.0;
        return new double[] {away, away + q, away - q, away + 2 * q, away - 2 * q, away + 3 * q, away - 3 * q, away + Math.PI};
    }
}
