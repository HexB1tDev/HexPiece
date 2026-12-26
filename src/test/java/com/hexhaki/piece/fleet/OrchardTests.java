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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The furnishings of the Orchard collection aboard her: her fruit trees (fleet/Orchard) bear one fruit in two days and never more than six,
 * whatever is picked and whatever the clock does; a tree stands on its tub alone, its crown over the rail and what is low enough; every piece
 * can be set down somewhere on every ship it can fit, turned by eighths and back; a bed for two takes two, side by side.
 */
public final class OrchardTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private OrchardTests() {
    }

    /** Dockyard.cushions, for the fleet's own suite. */
    public static double[] cushions(Dockyard.Piece piece) {
        return Dockyard.cushions(piece);
    }

    public static void main(String[] args) throws Exception {
        grows();
        clocks();
        words();
        stands();
        pieces();
        rooms();
        trees();
        turns();
        beds();
        wiring();
        Check.done("OrchardTests");
    }

    static void grows() {
        for (long planted : new long[] {0L, 7L, 5000L, 24000L * 400L + 13L}) {
            int mark = Orchard.plant(planted);
            Check.that(mark != 0 && Orchard.ripe(mark, planted) == 0 && Orchard.next(mark, planted) > Orchard.RIPENS - 40L, "newly planted, nothing on it");
            Check.that(Orchard.ripe(mark, planted + 47900L) == 0 && Orchard.ripe(mark, planted + 48000L) == 1, "one in two days");
            Check.that(Orchard.ripe(mark, planted + 24000L * 9L) == 4 && Orchard.ripe(mark, planted + 24000L * 500L) == Orchard.MOST, "six at the most, however long");
        }
        for (int seed = 0; seed < 64; seed++) {
            Set<Integer> all = new HashSet<>();
            for (int k = 0; k < Orchard.MOST; k++) {
                all.add(Orchard.place(k, seed));
            }
            Check.that(all.size() == Orchard.MOST, "each ripens in its turn");
        }
        // picked at once or left hanging, a tree gives the same: one in two days
        int often = Orchard.plant(100L);
        int seldom = often;
        int had = 0;
        int got = 0;
        for (long t = 100L; t <= 100L + 24000L * 60L; t += 50L) {
            if (Orchard.ripe(often, t) > 0) {
                often = Orchard.pick(often, t, 1);
                had++;
            }
            if ((t - 100L) % (24000L * 10L) == 0L) {
                int many = Orchard.ripe(seldom, t);
                seldom = Orchard.pick(seldom, t, many);
                got += many;
            }
        }
        Check.that(had >= 29 && had <= 30 && got >= 29 && got <= 30, "sixty days give thirty: " + had + ", " + got);
        // what still grew goes on from where it was
        int mark = Orchard.plant(0L);
        long now = 48000L * 2L + 30000L;
        int left = Orchard.pick(mark, now, 1);
        Check.that(Orchard.ripe(left, now) == 1 && Math.abs(Orchard.next(left, now) - 18000L) <= Orchard.UNIT, "one picked, the rest as it was: " + Orchard.next(left, now));
        Check.that(Orchard.ripe(Orchard.pick(left, now, 9), now) == 0 && Orchard.pick(0, now, 1) != 0, "never more than there is");
    }

    static void clocks() {
        int mark = Orchard.plant(500000L);
        // the days stand still for ten thousand ticks: made up for
        Check.that(Orchard.behind(500000L, 500000L, 20L) == 20L && Orchard.behind(500000L, 500020L, 20L) == 0L && Orchard.behind(500000L, 510000L, 20L) == 0L,
            "how far the days fell behind, a night slept through is no loss");
        long before = Orchard.age(mark, 520000L);
        int right = Orchard.catchUp(mark, Orchard.behind(520000L, 520000L, 10000L));
        Check.that(Math.abs(Orchard.age(right, 520000L) - before - 10000L) <= Orchard.UNIT, "a clock standing still");
        // ... and are set back to the first morning
        right = Orchard.catchUp(mark, Orchard.behind(560000L, 1000L, 20L));
        Check.that(Math.abs(Orchard.age(right, 1000L) - Orchard.age(mark, 560000L) - 20L) <= Orchard.UNIT * 2, "a clock set back");
        Check.that(Orchard.catchUp(0, 5000L) == 0 && Orchard.age(0, 90000L) == 0L, "no tree there, nothing to make up for");
    }

    static void words() {
        Check.that(Orchard.crops().size() == 12 && Orchard.fruits().size() == 12, "twelve trees, twelve fruits");
        int mark = Orchard.plant(0L);
        for (String tree : Orchard.crops().keySet()) {
            Check.that(Orchard.verb(tree, mark, 1000L) == null && Orchard.verb(tree, mark, 100000L).endsWith(" · 2 ripe") && Orchard.verb(tree, mark, 1L << 40).length() <= 34,
                tree + " says what it has");
            Check.that(Files.exists(Path.of("input/orchard_fruits/" + Orchard.fruit(tree) + ".png")), tree + "'s fruit has its icon");
        }
        Check.that(Orchard.verb("barrel", mark, 100000L) == null && Orchard.fruit(null) == null, "a barrel bears nothing");
        Check.that(Orchard.waits(mark, 0L).equals("Ripe in about 2 days") && Orchard.waits(0, 0L).equals("Ripe in about 2 days")
            && Orchard.waits(mark, 24000L).equals("Ripe in about a day") && Orchard.waits(mark, 40000L).equals("Ripe in about 8 hours")
            && Orchard.waits(mark, 47990L).equals("Ripe in less than an hour"), "how long yet: " + Orchard.waits(mark, 40000L));
        Check.that(Decor.forecast(false, false, 3000L, 9000L).equals("Fair. Rain in about 12 hours") && Decor.forecast(true, true, 0L, 5000L).equals("A storm, for about 5 hours yet"),
            "the weather to come");
        Check.that(Decor.knots(0.0).equals("The ship lies still") && Decor.knots(-0.25).equals("Running at 9.7 knots"), "the log: " + Decor.knots(-0.25));
    }

    /** Its fruit on it: none larger than it is, the ripe ones whole, the picked one gone from its branch and a new one set there. */
    static void stands() {
        for (int seed : new int[] {3, 77, 40001}) {
            int mark = Orchard.plant(0L);
            for (int days = 0; days <= 14; days++) {
                Decor.Pose pose = new Decor.Pose();
                long time = days * 24000L + 100L;
                Decor.ORCHARD.pose(new Decor.View(10.0, seed, -1.0, 0, mark, days, time, 0.0), pose);
                int whole = 0;
                for (int i = 1; i <= Orchard.MOST; i++) {
                    double size = pose.bones.get("fruit_" + i)[Decor.Pose.SX];
                    Check.that(size >= Orchard.SET - 1e-9 && size <= 1.0 + 1e-9, "a fruit's size: " + size);
                    whole += size > 0.99 ? 1 : 0;
                }
                Check.that(whole == Orchard.ripe(mark, time) && pose.bones.size() == Orchard.MOST, "day " + days + ": as many whole as are ripe: " + whole);
            }
        }
    }

    static List<Dockyard.Piece> grove() {
        return Dockyard.pieces().stream().filter(p -> p.id().startsWith("grove_") && !Doors.is(p)).toList(); // (her doors: DoorsTests)
    }

    static void pieces() {
        List<Dockyard.Piece> grove = grove();
        Check.that(grove.size() == 116, "116 pieces: " + grove.size());
        Set<String> names = new HashSet<>();
        for (Dockyard.Piece p : Dockyard.pieces()) {
            Check.that(names.add(Dockyard.name(p.id())), "two pieces are called " + Dockyard.name(p.id()));
        }
        for (Dockyard.Piece p : grove) {
            Check.that(!Dockyard.materials(p.id()).isEmpty(), p.id() + " is made of something");
            Check.that(!Dockyard.name(p.id()).toLowerCase(java.util.Locale.ROOT).contains("grove"), p.id() + " has a name of its own: " + Dockyard.name(p.id()));
            Check.that(!Dockyard.does(p).isEmpty() && !Dockyard.where(p.id()).isEmpty(), p.id() + " says what it is for and where it goes");
        }
        Check.that(Dockyard.name("grove_captains_globe").equals("Captain's Globe") && Dockyard.name("grove_orange_tree").equals("Orange Tree"), "their names");
        // each finds a place on the middle ship, whatever stands about
        for (String ship : new String[] {"cinderfin_sloop", "pirate_brig", "vermilion_wyrm", "clover", "crownwake"}) {
            Dockyard.Rooms rooms = Dockyard.rooms(ship);
            Set<String> none = new HashSet<>();
            for (Dockyard.Piece p : grove) {
                if (anywhere(rooms, Map.of(), p.id()) == null) {
                    none.add(p.id());
                }
            }
            Check.that(none.size() <= (ship.startsWith("cinder") ? 12 : 0), ship + " has no place for " + none);
        }
    }

    /**
     * The rooms of a design are to furnish: wherever a captain can stand on a floor of hers, a piece no bigger than they are stands too, but
     * for the edges, the stairs and the ways through; and a double bed has a place on every deck that is a room.
     */
    static void rooms() {
        Dockyard.Piece small = Dockyard.pieces().stream().filter(p -> !Dockyard.hangs(p) && !p.id().contains("rug") && p.stands()[3] - p.stands()[0] > 0.4)
            .min(java.util.Comparator.comparingDouble(p -> (p.stands()[3] - p.stands()[0]) * (p.stands()[5] - p.stands()[2]))).orElseThrow();
        for (String ship : ShipTypes.IDS) {
            ShipType type = ShipTypes.get(ship);
            if (!type.design) {
                continue;
            }
            Dockyard.Rooms rooms = Dockyard.rooms(ship);
            DeckSolver solver = new DeckSolver();
            int[] bed = DeckGrid.footprint(Dockyard.piece("grove_royal_double_bed").stands(), 0);
            int rest = 0;
            for (DeckGrid.Floor f : rooms.grid.floors) {
                int stood = 0;
                int took = 0;
                int beds = 0;
                for (double x = f.x0; x <= f.x0 + (double) f.w / rooms.grid.res; x += 0.5) {
                    for (double z = f.z0; z <= f.z0 + (double) f.h / rooms.grid.res; z += 0.5) {
                        double floor = solver.floorUnder(type, x, f.y + 0.4, z, 0.3, 0.6);
                        if (Double.isNaN(floor) || Math.abs(floor - f.y) > 0.1 || solver.penetration(type, x, floor, z, 0.3, 1.8) > 1e-9) {
                            continue;
                        }
                        stood++;
                        int[] n = DeckGrid.footprint(small.stands(), 0);
                        String at = Dockyard.floorSocket(f.index, DeckGrid.snap(x, n[0]), DeckGrid.snap(z, n[1]), 0);
                        took += Dockyard.refused(rooms, Map.of(), at, small.id()) == null ? 1 : 0;
                        beds += Dockyard.refused(rooms, Map.of(), Dockyard.floorSocket(f.index, DeckGrid.snap(x, bed[0]), DeckGrid.snap(z, bed[1]), 0),
                            "grove_royal_double_bed") == null ? 1 : 0;
                    }
                }
                System.out.println("    " + ship + ", " + f.name + ": a " + small.id() + " on " + took + " of the " + stood + " places one can stand, a double bed on " + beds);
                Check.that(took >= stood * (stood > 150 ? 0.85 : 0.7), ship + ", " + f.name + ": hers to furnish, " + took + " of " + stood);
                rest += stood > 300 && beds == 0 ? 1 : 0;
            }
            Check.that(rest == 0, ship + ": a place for a double bed on every deck of a size for one");
        }
    }

    /** The first place aboard that takes {@code piece} beside {@code furniture}, null if none does. */
    static String anywhere(Dockyard.Rooms rooms, Map<String, String> furniture, String piece) {
        Dockyard.Piece p = Dockyard.piece(piece);
        for (DeckGrid.Floor f : rooms.grid.floors) {
            for (double x = -8.0; x <= 8.0; x += DeckGrid.CELL) {
                for (double z = -26.0; z <= 26.0; z += DeckGrid.CELL) {
                    for (int turn = 0; turn < 4; turn++) {
                        String id;
                        if (Dockyard.hangs(p)) {
                            id = Dockyard.wallSocket(f.index, (int) Math.floor(x / DeckGrid.CELL), (int) Math.floor(z / DeckGrid.CELL), turn, p);
                        } else {
                            int[] n = DeckGrid.footprint(p.stands(), turn);
                            id = Dockyard.floorSocket(f.index, DeckGrid.snap(x, n[0]), DeckGrid.snap(z, n[1]), turn);
                        }
                        if (id != null && Dockyard.refused(rooms, furniture, id, piece) == null) {
                            return id;
                        }
                    }
                }
            }
        }
        return null;
    }

    /** A tree is its tub, its trunk and its crown: a bench goes under it, no second tree into it, and one walks up to it. */
    static void trees() {
        Dockyard.Rooms rooms = Dockyard.rooms("vermilion_wyrm");
        for (String tree : Orchard.crops().keySet()) {
            Dockyard.Piece p = Dockyard.piece(tree);
            double[] b = p.stands();
            Check.that(b[3] - b[0] <= 1.21 && b[5] - b[2] <= 1.21 && p.width() > 1.8 && p.height() > 2.6, tree + " stands on its tub, its crown wide over it");
            double[][] fruits = Dockyard.fruits(tree);
            Check.that(fruits.length == Orchard.MOST, tree + " has its six fruits' places");
            for (double[] f : fruits) {
                Check.that(Math.hypot(f[0], f[2]) > 0.35 && Math.hypot(f[0], f[2]) < 1.2 && f[1] > 1.5 && f[1] < 2.8, tree + "'s fruit hangs over the floor beside it");
            }
            String at = anywhere(rooms, Map.of(), tree);
            Dockyard.Socket s = rooms.socket(Map.of(at, tree), at);
            List<Prism> solids = Dockyard.solids(s, p);
            Check.that(solids.size() == 1 && solids.get(0).a <= 0.5 && solids.get(0).b <= 0.5, tree + " is walked up to, its trunk alone in the way");
            Map<String, String> with = new HashMap<>(Map.of(at, tree));
            Check.that(Dockyard.refused(rooms, with, at, tree) != null, "no second " + tree + " in it");
        }
    }

    /** Eighths of a turn, there and back; a crate by quarters; a turned piece keeps to its floor. */
    static void turns() {
        for (int t = 0; t < DeckGrid.TURNS; t++) {
            Check.that(DeckGrid.turnOf(DeckGrid.degrees(t)) == t && DeckGrid.more(DeckGrid.more(t, 3), -3) == t && DeckGrid.more(t, 8) == t, "turn " + t + " there and back");
        }
        Dockyard.Rooms rooms = Dockyard.rooms("vermilion_wyrm");
        for (Dockyard.Piece p : grove()) {
            if (Dockyard.hangs(p)) {
                continue;
            }
            String at = anywhere(rooms, Map.of(), p.id());
            Map<String, String> one = Map.of(at, p.id());
            String on = Dockyard.turned(rooms, one, at, p.id(), 1);
            if (on != null) {
                Check.that(Dockyard.refused(rooms, Map.of(), on, p.id()) == null && !on.equals(at), p.id() + " turned stands well");
                String back = Dockyard.turned(rooms, Map.of(on, p.id()), on, p.id(), -1);
                Check.that(back != null, p.id() + " turns back");
            }
        }
    }

    static void beds() {
        Dockyard.Piece twin = Dockyard.piece("grove_royal_double_bed");
        Check.that(Dockyard.twin(twin) && !Dockyard.twin(Dockyard.piece("captains_bed")), "a bed for two");
        Dockyard.Rooms rooms = Dockyard.rooms("vermilion_wyrm");
        String at = anywhere(rooms, Map.of(), twin.id());
        Dockyard.Socket s = rooms.socket(Map.of(at, twin.id()), at);
        List<ShipType.Point> two = Dockyard.beds(s, twin);
        double apart = Math.hypot(two.get(0).x() - two.get(1).x(), two.get(0).z() - two.get(1).z());
        Check.that(two.size() == 2 && apart > 0.75 && apart < com.hexhaki.piece.cosy.CosyBed.TWO, "two lie side by side: " + apart);
        Check.that(Dockyard.bedAt(two.get(0).name()).equals(at), "both its halves are the one bed's: " + two.get(0).name());
        Check.that(Dockyard.bedAt(two.get(1).name()).equals(at) && !two.get(0).name().equals(two.get(1).name()), "both its halves are the one bed's: " + two.get(1).name());
    }

    static void wiring() throws Exception {
        String ship = Files.readString(SRC.resolve("fleet/FleetShip.java"));
        Check.that(ship.contains("this.picked.values().forEach(back::addAll);") && ship.contains("Harvest.lost(this, level);"), "what is picked is saved with her, and never lost");
        String home = Files.readString(SRC.resolve("fleet/DeckHome.java"));
        Check.that(home.contains("partner(ship, mob) && ShipLife.picks(next, spell, seed)"), "the captain's partner alone picks");
        String aim = Files.readString(SRC.resolve("client/fleet/FurnitureAim.java"));
        Check.that(aim.contains("Dockyard.aimTurned(") && aim.contains("event.setCanceled(true);") && !aim.contains("m_5661_"), "a piece keeps its turn, its words are under the crosshair");
        String view = Files.readString(SRC.resolve("client/fleet/Furnishing.java"));
        Check.that(view.contains("likeness(ship, rooms, Dockyard.piece(held)"), "it is seen standing there before it is set down");
    }
}
