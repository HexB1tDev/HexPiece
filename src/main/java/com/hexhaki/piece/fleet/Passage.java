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
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 1.8.7: the ways through a hull that takes over another's furniture. A flagship's rooms hold more than the room at the foot of a design's
 * stairs, and pieces set there by {@link Dockyard#moved} one after another walled the stairs in: none of her crew got below. A piece moved
 * aboard a design stands where it leaves every flight of a floor reached from the others and shuts nobody out of more than a corner; what
 * finds no such place is given back. What a captain sets by hand is theirs to set.
 *
 * Each floor is a sheet of spots {@link #STEP} apart, a body's width clear about each, as her crew walks her ({@link DeckNav}).
 */
final class Passage {
    static final double STEP = 0.25;
    /** Half a body's width, and its height. */
    static final double HALF = DeckNav.W;
    static final double HIGH = 1.75;
    /** The most floor one piece may shut off behind it (square blocks). */
    static final double CORNER = 1.5;
    /** How far off a flight's first and last tread one steps on and off it (tools/deck_grid.py keeps as much free of furniture). */
    static final double DEEP = 1.0;

    private final Dockyard.Rooms rooms;
    private final Sheet[] sheets;

    Passage(Dockyard.Rooms rooms, ShipType t) {
        this(rooms, t, false);
    }

    /** {@code helm}: her helm, too, is a place everybody's way leads to (1.8.8: the guns, fleet/GunPlaces). */
    Passage(Dockyard.Rooms rooms, ShipType t, boolean helm) {
        this.rooms = rooms;
        List<double[]> ways = ways(t);
        for (ShipType.Point p : helm ? t.points.values() : List.<ShipType.Point>of()) {
            if (p.kind().equals("steer")) {
                ways.add(new double[] {p.x() - 0.4, p.x() + 0.4, p.z() - 0.4, p.z() + 0.4, p.y()});
            }
        }
        this.sheets = new Sheet[rooms.grid.floors.size()];
        for (DeckGrid.Floor f : rooms.grid.floors) {
            this.sheets[f.index] = new Sheet(f, ways, rooms.grid.res);
        }
    }

    /** Whether {@code piece} set at {@code id} leaves the ways through, beside what {@link #take} set before it. */
    boolean lets(Map<String, String> furniture, String id, String piece) {
        List<double[]> boxes = this.boxes(furniture, id, piece);
        return boxes.isEmpty() || this.sheets[this.rooms.floorOf(id).index].lets(boxes);
    }

    /** {@code piece} stands at {@code id} from now on. */
    void take(Map<String, String> furniture, String id, String piece) {
        List<double[]> boxes = this.boxes(furniture, id, piece);
        if (!boxes.isEmpty()) {
            Sheet s = this.sheets[this.rooms.floorOf(id).index];
            boxes.forEach(box -> s.shut(box, s.shut));
            s.reached = s.flood(s.shut);
        }
    }

    /** 1.8.8: as {@link #lets} and {@link #take} for a gun's footing on floor {@code floor}. */
    boolean lets(int floor, Prism foot) {
        return this.sheets[floor].lets(List.of(new double[] {foot.minX, foot.minZ, foot.maxX, foot.maxZ}));
    }

    void take(int floor, Prism foot) {
        Sheet s = this.sheets[floor];
        s.shut(new double[] {foot.minX, foot.minZ, foot.maxX, foot.maxZ}, s.shut);
        s.reached = s.flood(s.shut);
    }

    /** The room it takes from whoever walks by: none for a rug, for a piece on top of another and for what hangs over their heads. */
    private List<double[]> boxes(Map<String, String> furniture, String id, String piece) {
        Dockyard.Socket s = this.rooms.socket(furniture, id, piece);
        DeckGrid.Floor f = this.rooms.floorOf(id);
        List<double[]> out = new ArrayList<>();
        for (Prism p : s == null || f == null || s.onSocket() != null ? List.<Prism>of() : Dockyard.solids(s, Dockyard.piece(piece))) {
            if (p.minY < f.y + HIGH) {
                out.add(new double[] {p.minX, p.minZ, p.maxX, p.maxZ});
            }
        }
        return out;
    }

    /** One floor's spots. */
    private static final class Sheet {
        final double x0;
        final double z0;
        final int w;
        final int h;
        /** A body stands there with no furniture about. */
        final boolean[] stands;
        /** A piece stands in its way there. */
        final boolean[] shut;
        /** The spots of each of her flights' feet and heads on this floor. */
        final List<int[]> ends = new ArrayList<>();
        /** The spots reached from the first of them, as things stand. */
        boolean[] reached;

        Sheet(DeckGrid.Floor f, List<double[]> ways, int res) {
            this.x0 = Math.floor(f.x0 / STEP) * STEP;
            this.z0 = Math.floor(f.z0 / STEP) * STEP;
            this.w = (int) Math.ceil((f.x0 + f.w / (double) res - this.x0) / STEP) + 1;
            this.h = (int) Math.ceil((f.z0 + f.h / (double) res - this.z0) / STEP) + 1;
            this.stands = new boolean[this.w * this.h];
            this.shut = new boolean[this.w * this.h];
            List<double[]> here = new ArrayList<>();
            for (double[] way : ways) {
                if (Math.abs(way[4] - f.y) < 0.3) {
                    here.add(way);
                }
            }
            for (int i = 0; i < this.w; i++) {
                for (int k = 0; k < this.h; k++) {
                    this.stands[i * this.h + k] = stands(f, here, this.x0 + i * STEP, this.z0 + k * STEP);
                }
            }
            for (double[] way : here) {
                int[] spots = new int[this.stands.length];
                int n = 0;
                for (int i = 0; i < this.w; i++) {
                    for (int k = 0; k < this.h; k++) {
                        if (this.stands[i * this.h + k] && in(way, this.x0 + i * STEP, this.z0 + k * STEP)) {
                            spots[n++] = i * this.h + k;
                        }
                    }
                }
                if (n > 0) {
                    this.ends.add(Arrays.copyOf(spots, n));
                }
            }
            this.reached = this.flood(this.shut);
            boolean[] bare = this.reached;
            this.ends.removeIf(end -> Arrays.stream(end).noneMatch(s -> bare[s]));
        }

        private static boolean in(double[] way, double x, double z) {
            return x >= way[0] && x <= way[1] && z >= way[2] && z <= way[3];
        }

        private static boolean stands(DeckGrid.Floor f, List<double[]> ways, double x, double z) {
            boolean floor = f.has(f.ix(x), f.iz(z));
            for (double[] way : ways) {
                floor |= in(way, x, z);
            }
            for (int ix = f.ix(x - HALF); floor && ix <= f.ix(x + HALF); ix++) {
                for (int iz = f.iz(z - HALF); iz <= f.iz(z + HALF); iz++) {
                    if (f.room(ix, iz) < HIGH) {
                        return false;
                    }
                }
            }
            return floor;
        }

        /** Marks the spots in {@code out} where a body would stand in {@code box}. */
        void shut(double[] box, boolean[] out) {
            int i1 = Math.min(this.w - 1, (int) Math.floor((box[2] + HALF - this.x0) / STEP - 1e-6));
            int k1 = Math.min(this.h - 1, (int) Math.floor((box[3] + HALF - this.z0) / STEP - 1e-6));
            for (int i = Math.max(0, (int) Math.ceil((box[0] - HALF - this.x0) / STEP + 1e-6)); i <= i1; i++) {
                for (int k = Math.max(0, (int) Math.ceil((box[1] - HALF - this.z0) / STEP + 1e-6)); k <= k1; k++) {
                    out[i * this.h + k] = true;
                }
            }
        }

        boolean lets(List<double[]> boxes) {
            if (this.ends.isEmpty()) {
                return true;
            }
            boolean[] then = this.shut.clone();
            boxes.forEach(box -> this.shut(box, then));
            boolean[] still = this.flood(then);
            for (int[] end : this.ends) {
                boolean open = false;
                for (int s : end) {
                    open |= still[s];
                }
                if (!open) {
                    return false;
                }
            }
            int lost = 0;
            for (int s = 0; s < still.length; s++) {
                lost += this.reached[s] && !then[s] && !still[s] ? 1 : 0;
            }
            return lost * STEP * STEP <= CORNER;
        }

        /** The spots walked to from the first flight's end, those in {@code shut} left out. */
        boolean[] flood(boolean[] shut) {
            boolean[] out = new boolean[this.stands.length];
            if (this.ends.isEmpty()) {
                return out;
            }
            int[] queue = new int[this.stands.length];
            int tail = 0;
            for (int s : this.ends.get(0)) {
                if (!shut[s]) {
                    out[s] = true;
                    queue[tail++] = s;
                    break;
                }
            }
            for (int head = 0; head < tail; head++) {
                int i = queue[head] / this.h;
                int k = queue[head] % this.h;
                for (int d = 0; d < 4; d++) {
                    int ni = i + DeckGrid.DIRS[d][0];
                    int nk = k + DeckGrid.DIRS[d][1];
                    int n = ni * this.h + nk;
                    if (ni >= 0 && nk >= 0 && ni < this.w && nk < this.h && this.stands[n] && !shut[n] && !out[n]) {
                        out[n] = true;
                        queue[tail++] = n;
                    }
                }
            }
            return out;
        }
    }

    /** Where one steps on and off each of her flights: {x0, x1, z0, z1, the floor's height} (as tools/deck_grid.py's ways). */
    static List<double[]> ways(ShipType t) {
        List<Prism> treads = new ArrayList<>();
        for (Prism p : t.solids) {
            if (p.id.contains("tread")) {
                treads.add(p);
            }
        }
        treads.sort((a, b) -> Double.compare(a.maxY, b.maxY));
        List<List<Prism>> flights = new ArrayList<>();
        for (Prism p : treads) {
            List<Prism> into = null;
            for (List<Prism> f : flights) {
                Prism last = f.get(f.size() - 1);
                double rise = p.maxY - last.maxY;
                if (rise > 0.2 && rise < 0.6 && Math.abs(p.cx - last.cx) < 0.1
                    && (Math.abs(p.minZ - last.maxZ) < 0.1 || Math.abs(p.maxZ - last.minZ) < 0.1)) {
                    into = f;
                    break;
                }
            }
            if (into == null) {
                into = new ArrayList<>();
                flights.add(into);
            }
            into.add(p);
        }
        List<double[]> out = new ArrayList<>();
        for (List<Prism> f : flights) {
            if (f.size() < 2) {
                continue;
            }
            Prism lo = f.get(0);
            Prism hi = f.get(f.size() - 1);
            boolean aft = hi.cz > lo.cz;
            double rise = (hi.maxY - lo.maxY) / (f.size() - 1);
            out.add(new double[] {lo.minX, lo.maxX, aft ? lo.minZ - DEEP : lo.maxZ, aft ? lo.minZ : lo.maxZ + DEEP, lo.maxY - rise});
            out.add(new double[] {lo.minX, lo.maxX, aft ? hi.maxZ : hi.minZ - DEEP, aft ? hi.maxZ + DEEP : hi.minZ, hi.maxY});
        }
        return out;
    }
}
