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

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * What a ship's decorations do: the pieces of the cabin collection that are neither a bench, a chest, a bed, a seat nor a lamp. Each is used
 * with a right-click like the rest of her furniture (server/DecorServer does it, client/fleet/DecorFx shows it), and each moves as it is
 * used: the teapot tips over its cup, the clock's hands show the hour, the compass's needle finds north whichever way she turns. Pure: the
 * words, how often each may be used, how each part moves (the parts are the bones tools/decor_parts.py gives the models).
 */
public enum Decor {
    TEA("Pour some tea", "Pour tea: it warms everyone sitting close by", 1200, 0, 64),
    BREAD("Cut a slice", "Six slices of bread, fresh every morning", 10, 6, 26),
    PANS("Bang the pans", "Bang the pans and everyone aboard comes running", 600, 0, 80),
    SPICE("Take a pinch of spice", "A pinch of spice makes the next meal go further", 1200, 0, 36),
    HERBS("Pick something fresh", "Something fresh for the pot, once a day", 10, 1, 34),
    FLOWERS("Pick a flower", "A flower a day, for someone special", 10, 1, 34),
    FERN("Water it", "Water it three days running and it gives something back", 10, 1, 44),
    BONSAI("Trim the bonsai", "A moment's calm: it brings Haki energy back, once a day", 10, 1, 44),
    CLOCK("Ring the hour", "It shows the real time; ring it for the hour and the day", 100, 0, 60),
    COMPASS("Take a heading", "Its needle always finds north; it knows the way home", 20, 0, 30),
    SEXTANT("Take a bearing", "It finds the nearest island nobody has charted", 200, 0, 50),
    SANDGLASS("Turn it over", "While the sand runs, everyone aboard works faster", 3600, 0, 1200),
    SPYGLASS("Look through it", "Look far out to sea and read the name of what you see", 0, 0, 30),
    CHART("Open the chart", "Open the sea chart", 0, 0, 0),
    JOURNALS("Read a page", "Old tales of the sea, a page at a time", 20, 0, 44),
    DESK("Open the logbook", "Open the captain's log", 0, 0, 40),
    LETTER("Write a love letter", "Write to the one you love, once a day", 10, 0, 60),
    MUSIC("Wind it up", "It plays the slow dances' songs", 10, 0, 0),
    MIRROR("Look in the mirror", "Look at yourself", 0, 0, 0),
    COAT("Change outfits", "Hang up what you wear, or put on what hangs there", 10, 0, 40),
    LINEN("Take a clean towel", "A clean towel washes off fire, poison and the like", 1200, 0, 30),
    SEWING("Mend your clothes", "String mends worn armour, a quarter at a time", 20, 0, 40),
    RING("Throw it to a swimmer", "Throw it to someone in the water and pull them aboard", 40, 0, 0),
    BITTS("Drop the anchor", "Drop or weigh her anchor from here", 20, 0, 0),
    NET("Cast the net", "Cast the net and haul up fish", 3600, 0, 90),
    TACKLE("Hoist a chest aboard", "It hoists a floating chest aboard", 60, 0, 60),
    SAW("Saw a log", "It gets six planks out of a log", 8, 0, 22),
    CREST("Salute the crest", "Salute, and everyone aboard stands stronger for a while", 12000, 0, 60),
    ORCHARD("Pick a fruit", "One more fruit ripens every other day, six at the most", 4, 0, 30),
    SNACK("Help yourself", "Five helpings, fresh every morning", 10, 5, 30),
    PIANO("Play a tune", "It plays the slow dances' songs", 10, 0, 0),
    GLOBE("Spin the globe", "Spin it, and it stops at an island on the chart", 60, 0, 84),
    WEATHER("Read the weather", "It knows what the weather will do, and when", 20, 0, 44),
    LOG("Cast the log", "It measures how fast the ship runs", 20, 0, 60),
    BELLOWS("Pump the bellows", "For a minute every stove aboard burns hotter", 1200, 0, 54),
    PAINT("Mix a dye", "Two dyes a day, of any colour", 10, 2, 24),
    HELMET("Put it on for a dive", "Three minutes of breath under the sea", 6000, 0, 24);

    /** What a right-click does, in a few words (the prompt under the crosshair). */
    public final String verb;
    /** What it is for (its item's tooltip). */
    public final String does;
    /** Ticks before the same player may use one again. */
    public final int rest;
    /** How often a day one piece may be used (0: as often as its rest lets). */
    public final int daily;
    /** How long it moves when used (ticks). */
    public final int moves;

    Decor(String verb, String does, int rest, int daily, int moves) {
        this.verb = verb;
        this.does = does;
        this.rest = rest;
        this.daily = daily;
        this.moves = moves;
    }

    private static final Map<String, Decor> PIECES = new HashMap<>();

    static {
        PIECES.put("tea_service", TEA);
        PIECES.put("bread_and_board", BREAD);
        PIECES.put("hanging_pan_rack", PANS);
        PIECES.put("spice_drawers", SPICE);
        PIECES.put("galley_herbs", HERBS);
        PIECES.put("flower_vase", FLOWERS);
        PIECES.put("potted_fern", FERN);
        PIECES.put("bonsai_pine", BONSAI);
        PIECES.put("ships_clock", CLOCK);
        PIECES.put("compass_rose", COMPASS);
        PIECES.put("sextant", SEXTANT);
        PIECES.put("sandglass", SANDGLASS);
        PIECES.put("spyglass_cradle", SPYGLASS);
        PIECES.put("framed_sea_chart", CHART);
        PIECES.put("sea_charts_rack", CHART);
        PIECES.put("chart_tubes", CHART);
        PIECES.put("bound_journals", JOURNALS);
        PIECES.put("writing_desk", DESK);
        PIECES.put("ink_and_quill", LETTER);
        PIECES.put("music_box", MUSIC);
        PIECES.put("framed_mirror", MIRROR);
        PIECES.put("coat_stand", COAT);
        PIECES.put("folded_linen", LINEN);
        PIECES.put("sewing_basket", SEWING);
        PIECES.put("life_ring", RING);
        PIECES.put("mooring_bitts", BITTS);
        PIECES.put("flemished_rope", NET);
        PIECES.put("tackle_block", TACKLE);
        PIECES.put("log_sawhorse", SAW);
        PIECES.put("embroidered_crest", CREST);
        for (String tree : Orchard.crops().keySet()) {
            PIECES.put(tree, ORCHARD);
        }
        for (String snack : new String[] {"sushi_counter", "soup_cauldron", "fruit_compote", "rice_steamer", "fish_drying_rack"}) {
            PIECES.put("grove_" + snack, SNACK);
        }
        for (String green : new String[] {"aloe_bowl", "snake_plant", "elephant_ear", "blue_agave", "jade_succulent", "ruby_caladium", "parlor_palm",
            "pampas_grass", "dwarf_bamboo", "desert_cactus", "hanging_ivy"}) {
            PIECES.put("grove_" + green, FERN);
        }
        for (String blooms : new String[] {"bird_of_paradise", "coral_orchid", "sunflower_pot", "lily_trough", "lavender_box", "hydrangea_tub",
            "rose_trellis", "butterfly_bush"}) {
            PIECES.put("grove_" + blooms, FLOWERS);
        }
        PIECES.put("grove_tea_kettle", TEA);
        PIECES.put("grove_upright_piano", PIANO);
        PIECES.put("grove_grandfather_clock", CLOCK);
        PIECES.put("grove_cabin_screen", COAT);
        PIECES.put("grove_captains_globe", GLOBE);
        PIECES.put("grove_star_finder", SEXTANT);
        PIECES.put("grove_signal_compass", COMPASS);
        PIECES.put("grove_lookout_telescope", SPYGLASS);
        PIECES.put("grove_weather_vane", WEATHER);
        PIECES.put("grove_ships_barometer", WEATHER);
        PIECES.put("grove_log_reel", LOG);
        PIECES.put("grove_ships_bellows", BELLOWS);
        PIECES.put("grove_paint_mixer", PAINT);
        PIECES.put("grove_diving_helmet", HELMET);
    }

    /** The mat one sits on to gather oneself: Haki energy comes back {@link #CALM} times as fast there. */
    public static final String MAT = "round_compass_mat";
    public static final double CALM = 3.0;

    /** What the piece {@code id} does, null if it is no such decoration. */
    public static Decor of(String id) {
        return id == null ? null : PIECES.get(id);
    }

    /** Every piece that does something here, and what. */
    public static Map<String, Decor> pieces() {
        return java.util.Collections.unmodifiableMap(PIECES);
    }

    public static Decor byOrdinal(int ordinal) {
        Decor[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
    }

    // ------------------------------------------------------------------------------------------------------ the day's count

    /** A piece's mark: the day it was last used and how often that day (kept with the ship, sent with her outfit). */
    public static int mark(long day, int count) {
        return (int) (day << 4) | count & 15;
    }

    /** How often a piece with {@code mark} was used on {@code day}. */
    public static int used(int mark, long day) {
        return mark >> 4 == (int) day ? mark & 15 : 0;
    }

    /** The fern: how many days running it has been watered, today included, once it is watered on {@code day}. */
    public static int watered(int mark, long day) {
        int days = mark & 15;
        return days > 0 && mark >> 4 == (int) day - 1 ? days % FERN_DAYS + 1 : 1;
    }

    public static final int FERN_DAYS = 3;

    /** How long the bellows feed her stoves (ticks), and how many times as fast they cook. */
    public static final int STOKED = 1200;
    public static final double HOTTER = 1.5;

    /** How long the sandglass runs, and everyone aboard works faster (ticks). */
    public static final int SAND = 1200;

    /** What a right-click does now: some of them undo what they did. */
    public String verb(int mark, long day, boolean anchored, boolean playing) {
        return switch (this) {
            case BITTS -> anchored ? "Weigh the anchor" : this.verb;
            case MUSIC, PIANO -> playing ? "Stop the music" : this.verb;
            case COAT -> mark == 1 ? "Put the outfit on" : this.verb;
            case BREAD, SNACK, PAINT -> used(mark, day) >= this.daily ? null : this.verb;
            case HERBS, FLOWERS, FERN, BONSAI -> used(mark, day) > 0 ? null : this.verb;
            default -> this.verb;
        };
    }

    /** What is said of one that has given all it has for the day. */
    public String spent() {
        return switch (this) {
            case BREAD -> "Fresh bread in the morning";
            case HERBS -> "They need a night to grow back";
            case FLOWERS -> "More will open tomorrow";
            case FERN -> "It has had its water today";
            case BONSAI -> "Not a needle out of place";
            case SNACK -> "Nothing left till the morning";
            case PAINT -> "The pots are empty till tomorrow";
            default -> "Tomorrow again";
        };
    }

    // ------------------------------------------------------------------------------------------------------ the hour, the way

    static final String[] POINTS = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};

    /** The way from here to {@code dx} east and {@code dz} south, as a point of the compass. */
    public static String way(double dx, double dz) {
        double bearing = Math.toDegrees(Math.atan2(dx, -dz));
        return POINTS[Math.floorMod((int) Math.round(bearing / 22.5), 16)];
    }

    /** The point of the compass a ship of {@code yaw} (Minecraft's degrees) heads for. */
    public static String heading(double yaw) {
        return way(-Math.sin(Math.toRadians(yaw)), Math.cos(Math.toRadians(yaw)));
    }

    /** Minutes since midnight at {@code time} (the world's day time: 0 is six in the morning). */
    public static int minutes(long time) {
        return (int) (Math.floorMod(time + 6000L, 24000L) * 60L / 1000L);
    }

    /** The hour as a clock says it: "14:30". */
    public static String hour(long time) {
        int m = minutes(time);
        return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60);
    }

    /** A ship's bells: one more every half hour of a four-hour watch, eight as it ends. */
    public static int bells(long time) {
        int n = minutes(time) / 30 % 8;
        return n == 0 ? 8 : n;
    }

    /** The tick stroke {@code i} of the bell falls on: in pairs, as a ship's bell is struck. */
    public static int stroke(int i) {
        return i * 7 + i / 2 * 7;
    }

    /** "in 2:05" of {@code ticks}. */
    public static String left(long ticks) {
        long s = Math.max(1L, (ticks + 19L) / 20L);
        return s < 60L ? s + " s" : s / 60L + ":" + String.format(Locale.ROOT, "%02d", s % 60L);
    }

    /** So many ticks in the world's own hours and days: "about 3 hours", "about a day". */
    public static String about(long ticks) {
        long hours = Math.round(ticks / 1000.0);
        return hours < 1L ? "less than an hour" : hours == 1L ? "about an hour" : hours < 21L ? "about " + hours + " hours"
            : hours < 36L ? "about a day" : "about " + Math.round(hours / 24.0) + " days";
    }

    /** What the weather does and will do next: the ticks fair weather was promised for, and till the rain begins or ends. */
    public static String forecast(boolean raining, boolean storm, long fair, long turns) {
        return raining ? (storm ? "A storm, for " : "Rain, for ") + about(turns) + " yet" : "Fair. Rain in " + about(Math.max(0L, fair) + turns);
    }

    /** How fast a ship runs that makes {@code speed} blocks a tick, as a log line tells it. */
    public static String knots(double speed) {
        double knots = Math.abs(speed) * 20.0 * 1.944;
        return knots < 0.2 ? "The ship lies still" : String.format(Locale.ROOT, "Running at %.1f knots", knots);
    }

    /** Whether it plays a song once it is used, till that is over or it is used again. */
    public boolean plays() {
        return this == MUSIC || this == PIANO;
    }

    // ------------------------------------------------------------------------------------------------------ how it moves

    /** A bone's turn (degrees, as it is drawn), its shift (the model's pixels, as drawn: x to its left seen from the front) and its size. */
    public static final class Pose {
        public static final int RX = 0;
        public static final int RY = 1;
        public static final int RZ = 2;
        public static final int X = 3;
        public static final int Y = 4;
        public static final int Z = 5;
        public static final int SX = 6;
        public static final int SY = 7;
        public static final int SZ = 8;
        public final Map<String, double[]> bones = new HashMap<>();

        /** {@code name}'s nine values, at rest the first time it is asked for. */
        public double[] at(String name) {
            double[] v = this.bones.computeIfAbsent(name, n -> new double[9]);
            java.util.Arrays.fill(v, 0.0);
            v[SX] = v[SY] = v[SZ] = 1.0;
            return v;
        }

        void gone(String name) {
            double[] v = this.at(name);
            v[SX] = v[SY] = v[SZ] = 0.0;
        }
    }

    /**
     * What a piece moves by: the world's clock (ticks, with the part of one), a number of its own (no two sway alike), the ticks since it was
     * used (below 0: not lately), what came with that, its mark, the day and its time, and how far it is turned from north as it is drawn
     * (degrees about the upright).
     */
    public record View(double now, int seed, double since, int arg, int mark, long day, double time, double turned) {
        /** Whether it is moving from a use that takes {@code ticks}. */
        boolean within(double ticks) {
            return this.since >= 0.0 && this.since < ticks;
        }
    }

    static double smooth(double t) {
        double u = t < 0.0 ? 0.0 : t > 1.0 ? 1.0 : t;
        return u * u * (3.0 - 2.0 * u);
    }

    /** 0 up to 1 over {@code in}, there till {@code hold}, back at 0 at {@code out} (ticks). */
    static double hump(double t, double in, double hold, double out) {
        return smooth(t / in) * (1.0 - smooth((t - hold) / (out - hold)));
    }

    /** A push dying away: {@code amount} at first, {@code turn} radians a tick, a third left after {@code fade} ticks. */
    static double sway(double t, double amount, double turn, double fade) {
        return t < 0.0 ? 0.0 : amount * Math.sin(t * turn) * Math.exp(-t / fade);
    }

    /** What the sea does to anything that hangs or grows: a slow, small lean (degrees). */
    static double sea(View v, double amount) {
        double a = v.now * 0.045 + (v.seed & 255) * 0.11;
        return amount * (Math.sin(a) + 0.35 * Math.sin(a * 2.3 + 1.0));
    }

    /** Whether this one's parts are ever anywhere but at rest. */
    public boolean poses() {
        return switch (this) {
            case CHART, MIRROR, BITTS, PAINT, HELMET -> false;
            default -> true;
        };
    }

    static final int[][] STEMS = {{1, 4}, {6, 3}, {2, 7}, {5}};

    /** Its parts as they are at {@code v}, into {@code out} (every bone it ever moves, each time). */
    public void pose(View v, Pose out) {
        double t = v.since;
        switch (this) {
            case TEA -> {
                double lift = v.within(64) ? hump(t, 9, 38, 50) : 0.0;
                double tip = v.within(64) ? hump(t - 7, 7, 26, 34) : 0.0;
                double[] pot = out.at("pot");
                pot[Pose.X] = 0.9 * lift;
                pot[Pose.Y] = 4.4 * lift;
                pot[Pose.RZ] = -46.0 * tip;
                double[] kettle = out.at("kettle"); // (its spout is on the other side)
                kettle[Pose.X] = -0.7 * lift;
                kettle[Pose.Y] = 3.4 * lift;
                kettle[Pose.RZ] = 34.0 * tip;
                double[] tea = out.at("tea");
                tea[Pose.Y] = v.within(38) ? -1.7 * smooth(t / 8.0) * (1.0 - smooth((t - 14.0) / 20.0)) : 0.0;
            }
            case BREAD -> {
                int left = Math.max(0, this.daily - used(v.mark, v.day));
                double[] loaf = out.at("loaf");
                loaf[Pose.SX] = left == 0 ? 0.0 : 0.25 + 0.75 * left / this.daily;
                loaf[Pose.SY] = loaf[Pose.SZ] = left == 0 ? 0.0 : 1.0;
                double[] slice = out.at("slice");
                if (v.within(26)) {
                    // the cut slice lifted off the board, and the next one falling beside it
                    double up = smooth(t / 12.0);
                    slice[Pose.Y] = 5.0 * up;
                    slice[Pose.RZ] = 40.0 * up;
                    double size = t < 9.0 ? 1.0 : Math.max(0.0, 1.0 - (t - 9.0) / 4.0);
                    if (t > 16.0) {
                        size = left == 0 ? 0.0 : smooth((t - 16.0) / 8.0);
                        slice[Pose.Y] = 0.0;
                        slice[Pose.RZ] = 0.0;
                    }
                    slice[Pose.SX] = slice[Pose.SY] = slice[Pose.SZ] = size;
                } else if (left == 0) {
                    slice[Pose.SX] = slice[Pose.SY] = slice[Pose.SZ] = 0.0;
                }
            }
            case PANS -> {
                for (int i = 1; i <= 3; i++) {
                    double hit = v.within(80) ? sway(t - i * 1.5, 26.0 - 3.0 * i, 0.42 + 0.03 * i, 18.0) : 0.0;
                    out.at("pan_" + i)[Pose.RZ] = hit + sea(v, 1.6);
                }
            }
            case SPICE -> {
                int which = Math.floorMod(v.arg, 4) + 1;
                for (int i = 1; i <= 4; i++) {
                    out.at("drawer_" + i)[Pose.Z] = i == which && v.within(36) ? -2.6 * hump(t, 7, 22, 34) : 0.0;
                }
            }
            case HERBS, FLOWERS, FERN, BONSAI -> {
                double stir = v.within(this.moves) ? sway(t, 5.0, 0.62, 12.0) : 0.0;
                if (this == FLOWERS || this == FERN) { // (the larger ones, a whole pot of leaves in one)
                    double[] leaves = out.at("leaves");
                    leaves[Pose.RZ] = sea(v, 1.1) + stir;
                    leaves[Pose.RX] = 0.5 * sea(v, 1.1) + 0.3 * stir;
                }
                int[] taken = (this == HERBS || this == FLOWERS) && used(v.mark, v.day) > 0 ? STEMS[Math.floorMod(v.seed, 3)] : new int[0];
                for (int i = 1; i <= 7; i++) {
                    String name = "stem_" + i;
                    double[] stem = out.at(name);
                    double shake = v.within(this.moves) ? sway(t, this == BONSAI ? 3.0 : 7.0, 0.75 + 0.05 * i, 11.0) : 0.0;
                    stem[Pose.RZ] = sea(v, 1.3) + shake;
                    stem[Pose.RX] = 0.6 * sea(v, 1.3) + 0.4 * shake;
                    for (int gone : taken) {
                        if (gone == i) {
                            double size = v.within(10) ? 1.0 - smooth(t / 8.0) : 0.0;
                            stem[Pose.SX] = stem[Pose.SY] = stem[Pose.SZ] = size;
                            stem[Pose.Y] = v.within(10) ? 3.0 * smooth(t / 8.0) : 0.0;
                        }
                    }
                }
            }
            case CLOCK -> {
                double m = Math.floorMod((long) Math.floor(v.time) + 6000L, 24000L) + (v.time - Math.floor(v.time));
                // at rest the hands stand at 66 and -15 degrees from twelve
                out.at("hour")[Pose.RZ] = m / 12000.0 * 360.0 - 66.0;
                out.at("minute")[Pose.RZ] = m / 1000.0 * 360.0 + 15.0;
                out.at("pendulum")[Pose.RZ] = 7.0 * Math.sin(v.now * Math.PI / 20.0);
            }
            case COMPASS -> {
                double shake = v.within(30) ? sway(t, 24.0, 0.5, 9.0) : 0.0;
                out.at("needle")[Pose.RY] = -28.0 - v.turned + shake + 0.8 * Math.sin(v.now * 0.21) + 0.6 * Math.sin(v.now * 0.077);
            }
            case SEXTANT -> out.at("arm")[Pose.RZ] = v.within(50) ? 34.0 * hump(t, 16, 34, 50) + 3.0 * hump(t, 16, 34, 50) * Math.sin(t * 0.6) : 0.0;
            case SANDGLASS -> {
                // turned over: for the first half the sand above sinks, for the second it rises below, till it stands as it stood
                for (String part : new String[] {"glass", "sand"}) {
                    double[] p = out.at(part);
                    p[Pose.RZ] = v.within(SAND) ? 180.0 * smooth(t / 14.0) : 0.0;
                    p[Pose.Y] = v.within(14) ? 1.4 * Math.sin(Math.PI * t / 14.0) : 0.0;
                    if (part.equals("sand") && v.within(SAND) && t > 14.0) {
                        double left = 1.0 - 2.0 * (t - 14.0) / (SAND - 14.0);
                        p[Pose.RZ] = left > 0.0 ? 180.0 : 0.0;
                        p[Pose.SY] = Math.max(0.03, Math.abs(left));
                    }
                }
            }
            case SPYGLASS -> out.at("glass")[Pose.RY] = v.within(30) ? sway(t, 16.0, 0.3, 14.0) : 0.0;
            case JOURNALS -> {
                double up = v.within(44) ? hump(t, 9, 30, 42) : 0.0;
                double[] book = out.at("book");
                book[Pose.Y] = 5.6 * up;
                book[Pose.RX] = -38.0 * up; // its cover to the reader
                book[Pose.RY] = 21.0 * up;
            }
            case DESK -> quill(out.at("quill"), v.within(40) ? t : -1.0, 40, -7.0, -1.2, -2.6, 1.6);
            case LETTER -> quill(out.at("quill"), v.within(60) ? t : -1.0, 60, 3.2, -0.6, 0.0, 1.0);
            case MUSIC -> {
                boolean on = v.arg >= 0 && v.since >= 0.0;
                double open = on ? smooth(t / 14.0) : 0.0;
                out.at("lid")[Pose.RX] = 64.0 * open;
                out.at("crank")[Pose.RX] = on ? t * 9.0 % 360.0 : 0.0;
            }
            case COAT -> out.at("coat")[Pose.RZ] = (v.within(40) ? sway(t, 9.0, 0.35, 12.0) : 0.0) + sea(v, 0.8);
            case LINEN -> {
                double up = v.within(30) ? smooth(t / 10.0) : 0.0;
                double[] towel = out.at("towel");
                towel[Pose.Y] = t > 18.0 ? 0.0 : 5.0 * up;
                towel[Pose.RZ] = t > 18.0 ? 0.0 : 14.0 * up;
                double size = !v.within(30) || t < 8.0 ? 1.0 : t < 13.0 ? 1.0 - (t - 8.0) / 5.0 : t < 18.0 ? 0.0 : smooth((t - 18.0) / 10.0);
                towel[Pose.SX] = towel[Pose.SY] = towel[Pose.SZ] = size;
            }
            case SEWING -> {
                double[] needle = out.at("needle");
                double busy = v.within(40) ? hump(t, 5, 32, 40) : 0.0;
                needle[Pose.Y] = busy * (1.6 + 1.5 * Math.sin(t * 0.9));
                needle[Pose.X] = busy * 1.2 * Math.sin(t * 0.225);
            }
            case RING -> {
                double[] ring = out.at("ring");
                if (v.arg >= 0 && v.since >= 0.0) {
                    out.gone("ring"); // out over the water (client/fleet/DecorFx draws it there)
                } else {
                    ring[Pose.RZ] = sea(v, 1.0);
                }
            }
            case NET -> out.at("coil")[Pose.RY] = v.within(90) ? 540.0 * smooth(t / 30.0) - 540.0 * smooth((t - 40.0) / 50.0) : 0.0;
            case TACKLE -> out.at("block")[Pose.RZ] = (v.within(60) ? sway(t, 15.0, 0.4, 20.0) : 0.0) + sea(v, 1.4);
            case SAW -> {
                double[] log = out.at("log");
                double busy = v.within(22) ? hump(t, 3, 17, 21) : 0.0;
                log[Pose.X] = busy * 0.35 * Math.sin(t * 1.9);
                log[Pose.RX] = busy * 5.0 * Math.sin(t * 1.9 + 1.0);
            }
            case ORCHARD -> Orchard.pose(v, this.moves, out);
            case SNACK -> {
                // what is taken is lifted off and gone; the pot is stirred, the steamer's lid lifted for it
                int had = used(v.mark, v.day);
                boolean taking = v.within(this.moves) && had > 0;
                for (int i = 1; i <= this.daily; i++) {
                    double[] bite = out.at("bite_" + i);
                    double up = taking && i == had ? smooth(t / 9.0) : 0.0;
                    double size = i < had || i == had && !taking ? 0.0 : i == had ? 1.0 - smooth((t - 6.0) / 4.0) : 1.0;
                    bite[Pose.Y] = 3.2 * up;
                    bite[Pose.SX] = bite[Pose.SY] = bite[Pose.SZ] = size;
                }
                double busy = v.within(this.moves) ? hump(t, 7, 20, 29) : 0.0;
                double[] spoon = out.at("spoon");
                spoon[Pose.RY] = busy * 40.0 * Math.sin(t * 0.45);
                spoon[Pose.RZ] = busy * 5.0 * Math.cos(t * 0.45);
                double[] lid = out.at("lid");
                lid[Pose.RX] = 52.0 * busy;
                lid[Pose.Y] = 0.6 * busy;
            }
            case PIANO -> {
                boolean on = v.arg >= 0 && v.since >= 0.0;
                for (int i = 1; i <= 6; i++) {
                    // each key goes down in a beat of its own, as a tune wanders over them
                    double down = on ? Math.max(0.0, Math.sin(t * 0.23 + i * 2.4) * Math.sin(t * 0.057 + i)) : 0.0;
                    out.at("key_" + i)[Pose.Y] = -0.45 * smooth(down * 1.6) * smooth(t / 14.0);
                }
            }
            case GLOBE -> {
                double u = v.within(84) ? 1.0 - t / 84.0 : 0.0;
                out.at("ball")[Pose.RY] = 1080.0 * (1.0 - u * u * u); // (three times round, slower and slower, till it is as it was)
            }
            case WEATHER -> {
                double gust = v.within(44) ? sway(t, 30.0, 0.32, 12.0) : 0.0;
                out.at("vane")[Pose.RY] = -v.turned + 14.0 * Math.sin(v.now * 0.021 + (v.seed & 63)) + 5.0 * Math.sin(v.now * 0.067) + gust;
                out.at("dial")[Pose.RZ] = 3.0 * Math.sin(v.now * 0.013) + 0.6 * gust;
            }
            case LOG -> out.at("reel")[Pose.RX] = v.within(60) ? 1080.0 * smooth(t / 40.0) - 360.0 * smooth((t - 40.0) / 20.0) : 0.0;
            case BELLOWS -> {
                // three pumps: the board up, and down on the fold under it
                double up = v.within(54) ? Math.pow(Math.sin(Math.PI * t / 18.0), 2.0) : 0.0;
                out.at("board")[Pose.RX] = -10.0 * up;
                out.at("fold")[Pose.RX] = -5.0 * up;
            }
            case CREST -> {
                double[] cloth = out.at("cloth");
                cloth[Pose.RX] = Math.max(0.0, sea(v, 0.8) + 1.0) + (v.within(60) ? Math.abs(sway(t, 9.0, 0.3, 18.0)) : 0.0);
            }
            default -> {
                // it has no part that moves
            }
        }
    }

    /** A quill taken from its place to the paper ({@code x}, {@code y}, {@code z} from there), writing across it, and put back. */
    private static void quill(double[] q, double t, double all, double x, double y, double z, double wide) {
        if (t < 0.0) {
            return;
        }
        double at = hump(t, 9, all - 11, all - 1);
        double over = Math.sin(Math.PI * Math.min(1.0, at)) * 3.0; // an arch over there and back
        double writes = smooth((at - 0.85) / 0.15);
        q[Pose.X] = x * at + writes * wide * Math.sin((t - 9.0) * 0.55);
        q[Pose.Y] = y * at + over + writes * 0.35 * Math.abs(Math.sin(t * 1.3));
        q[Pose.Z] = z * at;
        q[Pose.RX] = -12.0 * at;
    }
}
