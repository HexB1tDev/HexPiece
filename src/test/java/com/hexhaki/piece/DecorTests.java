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
package com.hexhaki.piece;

import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.fleet.DecorCues;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.SeaTales;
import com.hexhaki.piece.ui.DecorView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The ship's decorations (fleet/Decor, DecorCues, SeaTales, server/DecorServer, client/fleet/DecorFx, ui/DecorView): every one of the
 * collection's does something, each moves by parts its model has, smoothly, and stands as it stood once it is done; the clock is right, the
 * needle holds north, a day's gift is a day's; the words stay short and clear of the rest of the screen.
 */
public final class DecorTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    /** What is there to be put on, not to be used. */
    private static final Set<String> TABLES = Set.of("salon_side_table", "grove_marble_kitchen_island", "grove_dining_table", "grove_low_tea_table",
        "grove_sunroom_table");
    private static final Set<String> RUGS = Set.of("captains_runner", "seafoam_rug", "round_compass_mat", "grove_koi_runner", "grove_checkerboard_mat",
        "grove_indigo_star_rug", "grove_palm_weave_mat", "grove_crimson_kilim", "grove_sunburst_rug");
    /** What is there to be looked at, or to stand under. */
    private static final Set<String> SHOWN = Set.of("grove_draughts_table", "grove_brass_vise", "grove_tool_ladder", "grove_buoy_stand", "grove_canvas_parasol",
        "grove_striped_awning", "grove_sunset_seascape", "grove_mountains_at_dawn", "grove_crossed_oars", "grove_brass_porthole", "grove_sword_display",
        "grove_mounted_marlin", "grove_key_rail");
    /** Used, and nothing of it moves. */
    private static final Set<String> STILL = Set.of("grove_rose_trellis", "grove_cabin_screen");

    private DecorTests() {
    }

    public static void main(String[] args) throws Exception {
        pieces();
        parts();
        moves();
        hours();
        north();
        days();
        cues();
        words();
        wiring();
        Check.done("DecorTests");
    }

    static void pieces() {
        Set<Decor> done = new HashSet<>(Decor.pieces().values());
        Check.that(done.size() == Decor.values().length, "each stands for a piece");
        for (Map.Entry<String, Decor> e : Decor.pieces().entrySet()) {
            Dockyard.Piece p = Dockyard.piece(e.getKey());
            Check.that(p != null, e.getKey() + " is in the collection");
            Check.that(p.used() && e.getValue().verb.equals(Dockyard.verb(p)) && e.getValue().does.equals(Dockyard.does(p)), e.getKey() + " is used, and says how");
        }
        int idle = 0;
        for (Dockyard.Piece p : Dockyard.pieces()) {
            String id = p.id();
            if (!p.used() && !Dockyard.LAMP.equals(p.behavior()) && !TABLES.contains(id) && !RUGS.contains(id) && !SHOWN.contains(id)) {
                System.out.println("does nothing: " + id + " (" + p.behavior() + ")");
                idle++;
            }
        }
        Check.that(idle == 0, idle + " pieces do nothing");
    }

    /** The parts each piece moves by, and those tools/decor_parts.py gives its model. */
    static Map<String, Set<String>> given() throws Exception {
        Map<String, Set<String>> out = new TreeMap<>();
        String text = Files.readString(Path.of("tools/decor_parts.py"));
        for (String id : Decor.pieces().keySet()) {
            if (id.startsWith("grove_")) {
                out.put(id, bones(id));
                continue;
            }
            Matcher m = Pattern.compile("\"" + id + "\": (.*(?:\n {4,}\\S.*)*)").matcher(text);
            if (!m.find()) {
                continue;
            }
            Set<String> names = new HashSet<>();
            Matcher n = Pattern.compile("\"([a-z_]+(?:_\\d)?)\": \\(").matcher(m.group(1));
            while (n.find()) {
                names.add(n.group(1));
            }
            out.put(id, names);
        }
        return out;
    }

    /** The bones of a piece's model as it is in the jar (tools/orchard.py gives it its parts). */
    static Set<String> bones(String id) throws Exception {
        Set<String> out = new HashSet<>();
        try (var in = DecorTests.class.getResourceAsStream("/assets/hexpiece/geo/dockyard/" + id + ".geo.json")) {
            Check.that(in != null, id + " has its model");
            Matcher name = Pattern.compile("\"name\"\\s*:\\s*\"([a-z_0-9]+)\"").matcher(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            while (name.find()) {
                out.add(name.group(1));
            }
        }
        return out;
    }

    static Decor.View at(Decor d, double since, int arg, int mark) {
        return new Decor.View(5000.0 + Math.max(0.0, since), 77, since, arg, mark, 3L, 4500.0 + Math.max(0.0, since), 30.0);
    }

    static void parts() throws Exception {
        Map<String, Set<String>> given = given();
        String made = Files.readString(Path.of("tools/decor_parts.py"));
        Map<Decor, Set<String>> asked = new TreeMap<>();
        Map<Decor, Set<String>> had = new TreeMap<>();
        for (Map.Entry<String, Decor> e : Decor.pieces().entrySet()) {
            Decor.Pose pose = new Decor.Pose();
            e.getValue().pose(at(e.getValue(), 5.0, 1, 0), pose);
            Check.that(e.getValue().poses() == !pose.bones.isEmpty(), e.getKey() + " moves, or has nothing to move");
            Set<String> has = given.getOrDefault(e.getKey(), Set.of());
            int moved = 0;
            for (String bone : pose.bones.keySet()) {
                boolean stems = bone.startsWith("stem_") && made.contains("\"" + e.getKey() + "\"") && made.contains("stem_");
                boolean its = has.contains(bone) || stems || !e.getKey().startsWith("grove_") && bone.matches(".*_\\d") && made.contains(bone.substring(0, bone.length() - 1));
                asked.computeIfAbsent(e.getValue(), k -> new HashSet<>()).add(bone);
                if (its) {
                    had.computeIfAbsent(e.getValue(), k -> new HashSet<>()).add(bone);
                    moved++;
                }
            }
            Check.that(moved > 0 == (e.getValue().poses() && !STILL.contains(e.getKey())), e.getKey() + "'s model has something its use moves: " + has);
            for (String bone : e.getKey().startsWith("grove_") ? has : Set.<String>of()) {
                Check.that(bone.equals("root") || pose.bones.containsKey(bone), e.getKey() + "'s " + bone + " is moved");
            }
        }
        // (pieces of one use share its parts between them: a cauldron has the spoon, a steamer the lid)
        for (Decor d : asked.keySet()) {
            Set<String> none = new HashSet<>(asked.get(d));
            none.removeAll(had.getOrDefault(d, Set.of()));
            Check.that(none.isEmpty(), d + " moves no part that no model of its has: " + none);
        }
    }

    /** Every part from one tick to the next, all the way through a use: no jump in it, and back at rest after it. */
    static void moves() {
        for (Decor d : Decor.values()) {
            if (!d.poses()) {
                continue;
            }
            int arg = d.plays() || d == Decor.RING ? -1 : 1;
            int mark = Decor.mark(3L, d == Decor.BREAD ? 2 : 0);
            Map<String, double[]> was = null;
            for (double t = -0.25; t <= d.moves + 4.0; t += 0.25) {
                Decor.Pose pose = new Decor.Pose();
                d.pose(at(d, t, arg, mark), pose);
                if (was != null) {
                    for (Map.Entry<String, double[]> e : pose.bones.entrySet()) {
                        double[] a = was.get(e.getKey());
                        double[] b = e.getValue();
                        boolean seen = a[Decor.Pose.SX] > 0.02 && b[Decor.Pose.SX] > 0.02;
                        for (int i = 0; i < 9 && seen; i++) {
                            double by = Math.abs(b[i] - a[i]);
                            if (i < 3) {
                                by = Math.min(by % 360.0, 360.0 - by % 360.0);
                                // (the sandglass and the coil look the same turned half round)
                                by = d == Decor.SANDGLASS || d == Decor.NET ? Math.min(by, Math.abs(180.0 - by)) : by;
                            }
                            Check.that(by < (i < 3 ? 12.0 : i < 6 ? 0.9 : 0.35), d + "'s " + e.getKey() + " jumps at " + t + ": " + a[i] + " to " + b[i]);
                        }
                    }
                }
                was = new java.util.HashMap<>();
                for (Map.Entry<String, double[]> e : pose.bones.entrySet()) {
                    was.put(e.getKey(), e.getValue().clone());
                }
            }
            Decor.Pose rest = new Decor.Pose();
            Decor.Pose after = new Decor.Pose();
            d.pose(new Decor.View(9000.0, 77, -1.0, arg, mark, 3L, 4500.0, 30.0), rest);
            d.pose(new Decor.View(9000.0, 77, d.moves + 1.0, arg, mark, 3L, 4500.0, 30.0), after);
            for (String bone : rest.bones.keySet()) {
                for (int i = 0; i < 9; i++) {
                    Check.that(Math.abs(rest.bones.get(bone)[i] - after.bones.get(bone)[i]) < 0.8, d + "'s " + bone + " stands as it stood once it is done");
                }
            }
        }
        // six slices, then an empty board till the morning
        for (int used = 0; used <= 6; used++) {
            Decor.Pose pose = new Decor.Pose();
            Decor.BREAD.pose(new Decor.View(0.0, 1, -1.0, 0, Decor.mark(3L, used), 3L, 0.0, 0.0), pose);
            Check.that(pose.at("loaf") != null, "a loaf");
            Decor.BREAD.pose(new Decor.View(0.0, 1, -1.0, 0, Decor.mark(3L, used), 3L, 0.0, 0.0), pose);
            Check.that(pose.bones.get("loaf")[Decor.Pose.SX] > 0.2 == used < 6, "bread left after " + used);
        }
    }

    static void hours() {
        // the world's day begins at six in the morning
        Check.that(Decor.hour(0L).equals("06:00") && Decor.hour(6000L).equals("12:00") && Decor.hour(18000L).equals("00:00") && Decor.hour(8500L).equals("14:30"),
            "the hour: " + Decor.hour(8500L));
        Check.that(Decor.bells(6000L) == 8 && Decor.bells(6500L) == 1 && Decor.bells(8500L) == 5 && Decor.bells(10000L) == 8, "a ship's bells");
        Check.that(Decor.stroke(1) - Decor.stroke(0) < Decor.stroke(2) - Decor.stroke(1), "struck in pairs");
        // the hands: 66 and -15 degrees from twelve as the model was made
        for (long time = 0L; time < 24000L; time += 250L) {
            Decor.Pose pose = new Decor.Pose();
            Decor.CLOCK.pose(new Decor.View(0.0, 0, -1.0, 0, 0, 0L, time, 0.0), pose);
            int m = Decor.minutes(time);
            double hour = pose.bones.get("hour")[Decor.Pose.RZ] + 66.0;
            double minute = pose.bones.get("minute")[Decor.Pose.RZ] - 15.0;
            Check.that(turned(hour - m % 720 / 720.0 * 360.0) < 0.6 && turned(minute - m % 60 / 60.0 * 360.0) < 6.1, "the hands at " + Decor.hour(time));
        }
    }

    private static double turned(double by) {
        double a = Math.abs(by) % 360.0;
        return Math.min(a, 360.0 - a);
    }

    static void north() {
        for (double turned = -720.0; turned <= 720.0; turned += 15.0) {
            Decor.Pose pose = new Decor.Pose();
            Decor.COMPASS.pose(new Decor.View(0.0, 0, -1.0, 0, 0, 0L, 0.0, turned), pose);
            Check.that(turned(pose.bones.get("needle")[Decor.Pose.RY] + 28.0 + turned) < 2.0, "north, however she turns: " + turned);
        }
        Check.that(Decor.way(0.0, -10.0).equals("N") && Decor.way(10.0, 0.0).equals("E") && Decor.way(-5.0, 5.0).equals("SW") && Decor.way(-1.0, -100.0).equals("N"), "the way");
        Check.that(Decor.heading(0.0).equals("S") && Decor.heading(180.0).equals("N") && Decor.heading(-90.0).equals("E") && Decor.heading(90.0).equals("W"), "her heading");
    }

    static void days() {
        int mark = Decor.mark(41L, 3);
        Check.that(Decor.used(mark, 41L) == 3 && Decor.used(mark, 42L) == 0 && Decor.used(0, 5L) == 0, "a day's gift is that day's");
        int fern = 0;
        int[] want = {1, 2, 3, 1, 2};
        for (int i = 0; i < want.length; i++) {
            int days = Decor.watered(fern, 100L + i);
            Check.that(days == want[i], "the fern on day " + i + ": " + days);
            fern = Decor.mark(100L + i, days);
        }
        Check.that(Decor.watered(fern, 110L) == 1, "left dry, it begins again");
        Check.that(Decor.BREAD.verb(Decor.mark(9L, 6), 9L, false, false) == null && Decor.BREAD.verb(Decor.mark(9L, 6), 10L, false, false) != null
            && Decor.FERN.verb(Decor.mark(9L, 2), 9L, false, false) == null, "nothing offered of what has been had");
        Check.that(Decor.BITTS.verb(0, 0L, true, false).equals("Weigh the anchor") && Decor.MUSIC.verb(0, 0L, false, true).equals("Stop the music")
            && Decor.COAT.verb(1, 0L, false, false).equals("Put the outfit on"), "what was done is undone");
        Check.that(Decor.left(20L).equals("1 s") && Decor.left(1180L).equals("59 s") && Decor.left(2500L).equals("2:05"), "how long: " + Decor.left(2500L));
    }

    static void cues() {
        for (Decor d : Decor.values()) {
            for (int arg = -1; arg <= 8; arg++) {
                int last = 0;
                for (DecorCues.Cue cue : DecorCues.of(d, arg)) {
                    Check.that(cue.tick() >= last && cue.pitch() >= 0.5F && cue.pitch() <= 2.0F && cue.loud() > 0.0F && cue.loud() <= 1.0F, d + "'s sounds in order: " + cue);
                    Check.that(cue.tick() <= Math.max(Math.max(d.moves, 24), Decor.stroke(8)), d + "'s sounds end with it: " + cue);
                    Check.that(cue.sound().matches("[a-z_]+(\\.[a-z_]+)+"), "a sound's name: " + cue.sound());
                    last = cue.tick();
                }
            }
        }
    }

    static void words() throws Exception {
        MenuTests.Measure c = new MenuTests.Measure();
        for (Decor d : Decor.values()) {
            Check.that(d.verb.length() <= 24 && d.does.length() <= 66, d + "'s words are few: " + d.does.length());
        }
        SeaTales tales;
        try (var in = Files.newInputStream(Path.of("src/main/resources" + SeaTales.PATH))) {
            tales = SeaTales.read(in);
        }
        Check.that(tales.pages.size() >= 40 && new HashSet<>(tales.pages).size() == tales.pages.size(), "many pages, no two alike");
        for (String page : tales.pages) {
            Check.that(page.length() <= SeaTales.LONGEST && DecorView.lines(c, page, DecorView.WIDE).size() <= 5, "a short page: " + page);
        }
        // clear of the bars over the hotbar on the smallest screen the game has (240 high), and of the crosshair
        Check.that(120 + DecorView.DOWN + 5 * DecorView.LINE + 2 <= 240 - 59 + 12 && DecorView.DOWN - 4 >= 9, "clear of the crosshair and of the bars");
        Check.that(DecorView.shown(-1.0, 50.0) == 0.0 && DecorView.shown(20.0, 50.0) == 1.0 && DecorView.shown(49.0, 50.0) < 0.2 && DecorView.shown(51.0, 50.0) == 0.0,
            "it comes and goes");
    }

    static void wiring() throws Exception {
        String server = Files.readString(SRC.resolve("server/DecorServer.java"));
        String furniture = Files.readString(SRC.resolve("server/FurnitureServer.java"));
        String ship = Files.readString(SRC.resolve("fleet/FleetShip.java"));
        Check.that(furniture.contains("DecorServer.use(p, level, ship") && furniture.contains("DecorServer.say(p, reckoning(ship))"), "a right-click reaches it");
        Check.that(Files.readString(SRC.resolve("server/EnergyServer.java")).contains("DecorServer.calm(player)"), "the mat");
        for (String kept : new String[] {"fleet_outfits", "\"marks\"", "this.outfits.remove(socket)", "from.outfits.remove(was)", "this.outfits.remove(was)"}) {
            Check.that(ship.contains(kept), "nothing hung up is ever lost: " + kept);
        }
        String fx = Files.readString(SRC.resolve("client/fleet/DecorFx.java"));
        Check.that(fx.contains("void scopeHand(RenderHandEvent event)") && fx.contains("steady(event.phase == TickEvent.Phase.START)"),
            "through the spyglass no hand is in the way, and the mouse is as calm as it is close");
        Check.that(!server.contains("m_213846_") && !server.contains("m_5661_"), "never a word in the chat");
        for (Decor d : Decor.values()) {
            Check.that(Pattern.compile("case (\\w+, )*" + d + "( |,)").matcher(server).find() || Set.of(Decor.SPYGLASS, Decor.CHART, Decor.DESK, Decor.MIRROR).contains(d), d + " does something");
        }
    }
}
