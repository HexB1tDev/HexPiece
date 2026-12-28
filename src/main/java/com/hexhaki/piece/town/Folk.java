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
package com.hexhaki.piece.town;

import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Sculpture;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Who lives in a town (town/TownPlan), and where each of them is found (pure): the mayor, the noble, the innkeeper and the cook, the doctor and
 * the merchants within their own four walls, as far from the door as one walks without a stair; everybody else on the street before theirs.
 */
public final class Folk {
    /** One of them: their trade, the block they stand in, whose house it is, whether they are within it. */
    public record One(SeaTalk.Trade trade, int x, int y, int z, String at, boolean within) {
    }

    /** People of no trade, at most: with the others the most a town is lively with and no server slow. */
    static final int TOWNSFOLK = 11;
    /** How far from their door somebody within a house stands, at most (steps). */
    private static final int DEEP = 9;

    private Folk() {
    }

    /** The people of the town {@code plan}, but for the houses it has to leave out ({@code keep}). */
    public static List<One> of(TownPlan plan, TownWork.Keep keep) {
        List<One> out = new ArrayList<>();
        Map<SeaTalk.Trade, Integer> many = new HashMap<>();
        for (TownPlan.Lot l : plan.lots) {
            for (SeaTalk.Trade trade : TownWork.kept(l, keep) ? List.<SeaTalk.Trade>of() : trades(l.what, plan, l)) {
                int most = trade == SeaTalk.Trade.TOWNSFOLK ? TOWNSFOLK : trade == SeaTalk.Trade.FISHER || trade == SeaTalk.Trade.DOCKHAND || trade == SeaTalk.Trade.MERCHANT ? 2 : 1;
                if (many.getOrDefault(trade, 0) >= most) {
                    continue;
                }
                int[] at = indoors(trade, l.what) ? within(l, out) : null;
                boolean within = at != null;
                at = at == null ? before(plan, l, out) : at;
                if (at != null) {
                    many.merge(trade, 1, Integer::sum);
                    out.add(new One(trade, at[0], at[1], at[2], l.what, within));
                }
            }
        }
        return out;
    }

    private static List<SeaTalk.Trade> trades(String what, TownPlan plan, TownPlan.Lot l) {
        return switch (what) {
            case "MAYOR" -> List.of(SeaTalk.Trade.MAYOR);
            case "NOBLE" -> List.of(SeaTalk.Trade.NOBLE);
            case "INN" -> List.of(SeaTalk.Trade.INNKEEPER, SeaTalk.Trade.COOK);
            case "STORE", "BAKERY" -> List.of(SeaTalk.Trade.MERCHANT);
            case "DOCTOR" -> List.of(SeaTalk.Trade.DOCTOR);
            case "SHIPWRIGHT" -> List.of(SeaTalk.Trade.SHIPWRIGHT);
            case "WAREHOUSE" -> List.of(SeaTalk.Trade.DOCKHAND);
            case "FARM" -> List.of(SeaTalk.Trade.FARMER);
            // the first stall is the dealer's, the next the jeweler's; in a town with one stall the jeweler is found before the smithy
            case "STALL" -> List.of(l == first(plan, what) ? SeaTalk.Trade.DEALER : SeaTalk.Trade.JEWELER);
            case "SMITHY" -> List.of(SeaTalk.Trade.JEWELER, SeaTalk.Trade.TOWNSFOLK);
            case "HOME" -> List.of(plan.what(l.front(1)[0], l.front(1)[1]) == TownPlan.QUAY ? SeaTalk.Trade.FISHER : SeaTalk.Trade.TOWNSFOLK);
            default -> List.of();
        };
    }

    private static TownPlan.Lot first(TownPlan plan, String what) {
        return plan.lots.stream().filter(l -> l.what.equals(what)).findFirst().orElse(null);
    }

    private static boolean indoors(SeaTalk.Trade trade, String what) {
        return trade != SeaTalk.Trade.TOWNSFOLK && trade != SeaTalk.Trade.DEALER && trade != SeaTalk.Trade.DOCKHAND && trade != SeaTalk.Trade.FISHER && trade != SeaTalk.Trade.FARMER
            && trade != SeaTalk.Trade.SHIPWRIGHT && trade != SeaTalk.Trade.JEWELER;
    }

    /** On the street two or three steps before the door of {@code l}, beside whoever stands there already. */
    private static int[] before(TownPlan plan, TownPlan.Lot l, List<One> others) {
        int[] door = door(l);
        int mid = door == null ? 0 : door[0];
        for (int k = 0; k < 15; k++) {
            int[] at = l.front(2 + k / 5);
            int side = mid + (k % 5 + 1) / 2 * (k % 2 == 0 ? 1 : -1);
            int x = at[0] + OldWorld.turnX(l.turn, side, 0);
            int z = at[1] + OldWorld.turnZ(l.turn, side, 0);
            byte what = plan.what(x, z);
            if (what == TownPlan.WILD || what == TownPlan.BRIDGE || !plan.over(x, z).isEmpty() || !plan.step(x, z).isEmpty() || !apart(others, x, z)) {
                continue;
            }
            return new int[] {x, plan.level(x, z) + 1, z};
        }
        return null;
    }

    private static boolean apart(List<One> others, int x, int z) {
        for (One o : others) {
            if (Math.abs(o.x - x) < 2 && Math.abs(o.z - z) < 2) {
                return false;
            }
        }
        return true;
    }

    /** Within the house on the floor its door opens on, the farthest from the door with room to turn; null: nobody could stand there. */
    private static int[] within(TownPlan.Lot l, List<One> others) {
        Carving of = l.of;
        Map<Long, Integer> far = new HashMap<>();
        ArrayDeque<int[]> next = new ArrayDeque<>();
        int[] door = door(l);
        if (door == null) {
            return null;
        }
        next.add(door);
        far.put(Plot.key(door[0], door[2]), 0);
        int[] best = null;
        int most = 2;
        while (!next.isEmpty()) {
            int[] c = next.poll();
            int steps = far.get(Plot.key(c[0], c[2]));
            int room = 0;
            for (int k = 0; k < 4; k++) {
                int x = c[0] + (k == 0 ? 1 : k == 1 ? -1 : 0);
                int z = c[2] + (k == 2 ? 1 : k == 3 ? -1 : 0);
                if (!stands(of, x, c[1], z)) {
                    continue;
                }
                room++;
                if (steps < DEEP && z < door[2] && roofed(of, x, c[1], z) && far.putIfAbsent(Plot.key(x, z), steps + 1) == null) {
                    next.add(new int[] {x, c[1], z});
                }
            }
            int x = l.x + OldWorld.turnX(l.turn, c[0], c[2]);
            int z = l.z + OldWorld.turnZ(l.turn, c[0], c[2]);
            if (steps > most && room >= 3 && apart(others, x, z)) {
                most = steps;
                best = new int[] {x, l.y + c[1], z};
            }
        }
        return best;
    }

    /** The house's door on the street: the foremost on its first floor (its own x, y, z); null: it has none. */
    private static int[] door(TownPlan.Lot l) {
        Carving of = l.of;
        for (int z = of.z0 + of.nz - 1; z >= of.z0; z--) {
            for (int x = of.x0; x < of.x0 + of.nx; x++) {
                if (of.block(x, 0, z).contains("_door[")) {
                    return new int[] {x, 0, z};
                }
            }
        }
        return null;
    }

    private static boolean stands(Carving of, int x, int y, int z) {
        String under = of.block(x, y - 1, z);
        return free(of.block(x, y, z)) && free(of.block(x, y + 1, z)) && !free(under) && !under.contains("_fence") && !under.contains("_wall") && !under.contains("campfire");
    }

    private static boolean free(String s) {
        return s.isEmpty() || s.equals(Sculpture.AIR) || s.endsWith("_carpet") || s.contains("_door[");
    }

    private static boolean roofed(Carving of, int x, int y, int z) {
        for (int k = y + 2; k < of.y0 + of.ny; k++) {
            if (!free(of.block(x, k, z))) {
                return true;
            }
        }
        return false;
    }
}
