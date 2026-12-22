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

import com.hexhaki.piece.Check;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The beds of a ship as her people see them (fleet/Beds): pairs, and who goes to which; for ShipLifeTests. */
public final class BedProbe {
    private static final String BED = "captains_single_bed";

    private BedProbe() {
    }

    private static ShipType.Point bed(double x, double y, double z, double facing) {
        return new ShipType.Point("b" + x + "," + z, "bed", "root", x, y, z, facing);
    }

    public static void pairs() {
        for (double f : new double[] {0.0, 90.0, 180.0, 270.0}) {
            double c = Math.cos(Math.toRadians(f));
            double s = Math.sin(Math.toRadians(f));
            for (double off : new double[] {1.52, 1.75, 2.0}) {
                int[] p = Beds.pairs(List.of(bed(0, 1, 0, f), bed(off * c, 1, off * s, f)));
                Check.that(p[0] == 1 && p[1] == 0, "side by side, " + off + " apart, heads to " + f);
                Check.that(Beds.pairs(List.of(bed(0, 1, 0, f), bed(-off * s, 1, off * c, f)))[0] == -1, "end to end is no couple's bed");
            }
            Check.that(Beds.pairs(List.of(bed(0, 1, 0, f), bed(2.5 * c, 1, 2.5 * s, f)))[0] == -1, "a square between them: two singles");
            Check.that(Beds.pairs(List.of(bed(0, 1, 0, f), bed(1.6 * c, 1, 1.6 * s, f + 180.0)))[0] == -1, "head to foot: two singles");
            Check.that(Beds.pairs(List.of(bed(0, 1, 0, f), bed(1.6 * c, 3.5, 1.6 * s, f)))[0] == -1, "a deck apart: two singles");
        }
        int[] row = Beds.pairs(List.of(bed(0, 1, 0, 0), bed(1.75, 1, 0, 0), bed(3.27, 1, 0, 0), bed(9, 1, 0, 0)));
        Check.that(Arrays.equals(row, new int[] {-1, 2, 1, -1}), "three in a row: the closest two a couple's, the third a single: " + Arrays.toString(row));
        Check.that(Beds.pairs(List.of()).length == 0, "no beds");
    }

    public static void chosen() {
        int[] pairs = {-1, 2, 1, -1};
        double[] way = {5.0, 1.0, 2.0, 9.0};
        boolean[] all = {true, true, true, true};
        Check.that(Beds.choose(Beds.Who.PARTNER, all, way, pairs, -1, true) == 1, "a partner: the nearest half of the couple's bed");
        Check.that(Beds.choose(Beds.Who.PARTNER, new boolean[] {true, false, true, true}, way, pairs, 1, true) == 2, "beside the captain");
        Check.that(Beds.choose(Beds.Who.PARTNER, new boolean[] {false, true, true, true}, way, pairs, 0, true) == 1, "the captain in a single: hers");
        Check.that(Beds.choose(Beds.Who.PARTNER, new boolean[] {true, false, true, true}, way, pairs, -1, true) == 0, "not beside a stranger");
        Check.that(Beds.choose(Beds.Who.CHILD, all, way, pairs, -1, true) == 0, "a child: a single, however near the couple's is");
        Check.that(Beds.choose(Beds.Who.CHILD, new boolean[] {false, true, true, false}, way, pairs, -1, true) == -1, "never the couple's");
        Check.that(Beds.choose(Beds.Who.CHILD, new boolean[] {false, true, true, false}, way, pairs, -1, false) == 1, "unless there is no couple");
        Check.that(Beds.choose(Beds.Who.FRIEND, all, way, pairs, -1, true) == 0 && Beds.choose(Beds.Who.FRIEND, all, way, pairs, 1, false) == 0,
            "a friend: a single");
        Check.that(Beds.choose(Beds.Who.PARTNER, new boolean[4], way, pairs, 1, true) == -1, "no bed free");
    }

    /** On every ship's own squares: a second bed set as near beside the first as she takes one makes the two a couple's. */
    public static void placed() throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType bare = com.hexhaki.piece.OpenLoads.load(id);
            Dockyard.Rooms rooms = Dockyard.rooms(id);
            double best = Double.MAX_VALUE;
            int paired = 0;
            int tried = 0;
            for (int turn = 0; turn < 4; turn++) {
                for (double z = bare.minZ; z <= bare.maxZ; z += 2.5) {
                    String one = Dockyard.nearest(rooms, Map.of(), BED, 0.0, -0.5, z, turn, null);
                    if (one == null) {
                        continue;
                    }
                    Map<String, String> has = new LinkedHashMap<>();
                    has.put(one, BED);
                    Dockyard.Socket at = rooms.socket(Map.of(), one, BED);
                    double f = Math.toRadians(Beds.facing(Dockyard.bed(at, Dockyard.piece(BED))));
                    for (int side = -1; side <= 1; side += 2) {
                        String two = Dockyard.nearest(rooms, has, BED, at.x() + side * 1.55 * Math.cos(f), at.y(), at.z() + side * 1.55 * Math.sin(f), turn, null);
                        if (two == null || two.equals(one)) {
                            continue;
                        }
                        ShipType.Point a = Dockyard.bed(at, Dockyard.piece(BED));
                        ShipType.Point b = Dockyard.bed(rooms.socket(has, two, BED), Dockyard.piece(BED));
                        double across = Beds.beside(a, b);
                        tried++;
                        if (!Double.isNaN(across)) {
                            best = Math.min(best, across);
                            has.put(two, BED);
                            ShipType fitted = ShipTypes.fitted(bare, List.of(), has);
                            Check.that(fitted.beds().size() == 2 && fitted.bedPairs()[0] == 1 && fitted.bedPairs()[1] == 0, id + ": a couple's bed");
                            has.remove(two);
                            paired++;
                        }
                    }
                }
            }
            System.out.printf(java.util.Locale.ROOT, "    %s: %d of %d second beds made a couple's, %.2f apart at the nearest%n", id, paired, tried, best);
            Check.that(paired > 0, id + ": nowhere for a couple's bed");
        }
    }
}
