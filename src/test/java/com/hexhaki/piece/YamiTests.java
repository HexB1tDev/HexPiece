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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.npc.PowerLines;
import com.hexhaki.piece.server.YamiKit;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.yami.DarkArt;
import com.hexhaki.piece.yami.DarkMoves;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.Mire;
import com.hexhaki.piece.yami.OwnView;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * The Yami Yami no Mi: its place among the fruits (Mythical, a Logia nothing passes through), its keys, the Hoard, the hold by the neck and
 * the kick that ends it, what it does to every other Devil Fruit, its clips and first-person hands, its sounds, its one picture (black and
 * grey alone), its effects finite and within the draw budget, and its wiring.
 */
public final class YamiTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");
    /** Every clip of its own moves; the two whose arms are not the eater's have no first-person hand. */
    static final String[] CLIPS = {"awaken", "ball", "call", "close", "fist", "grip", "hole", "lay", "kick", "liberate", "punch", "rain", "reach",
        "rip", "rise", "sink", "slam", "spread", "vortex", "world"};
    static final Set<String> KICKS = Set.of("kick");

    private YamiTests() {
    }

    public static void main(String[] args) throws Exception {
        fruit();
        kit();
        hoard();
        hold();
        clock();
        clips();
        hands();
        sounds();
        picture();
        effects();
        called();
        overWater();
        onSteps();
        underfoot();
        swallowed();
        quicksand();
        sealed();
        wiring();
        talk();
        Check.done("YamiTests");
    }

    /** The last of the fruits (every saved fruit keeps its id), Mythical, with its lore and its picture of 64 by 64. */
    static void fruit() throws Exception {
        Fruit[] all = Fruit.values();
        Check.that(Fruit.YAMI.ordinal() == all.length - 1, "the Yami fruit after every other");
        Check.that(FruitRanks.of(Fruit.YAMI) == FruitRanks.Rank.MYTHICAL, "it is Mythical");
        FruitLore.Lore lore = FruitLore.LORE.get("YAMI");
        Check.that(lore != null && lore.kind().equals("Logia"), "its lore: a Logia");
        Check.that(Files.readString(RES.resolve("lang/en_us.json")).contains("\"item.hexhaki.yami_yami_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        BufferedImage icon = ImageIO.read(RES.resolve("textures/item/yami_yami_no_mi.png").toFile());
        Check.that(icon.getWidth() == 64 && icon.getHeight() == 64, "its icon 64 by 64");
        Check.that(Files.mismatch(Path.of("input/yami/yami_yami_no_mi.png"), RES.resolve("textures/item/yami_yami_no_mi.png")) < 0, "its icon is the original picture, byte for byte");
        BufferedImage held = ImageIO.read(RES.resolve("textures/mob_effect/darkness_held.png").toFile());
        Check.that(held.getWidth() == 18 && held.getHeight() == 18, "the effect's icon 18 by 18");
    }

    /** Six keys, Z to N with none left out between them, and two things it simply is. */
    static void kit() {
        List<FruitMove> moves = new YamiKit().moves();
        String[][] want = {{"Black Vortex", "[Z]"}, {"Black Hole", "[X]"}, {"Liberation", "[C]"}, {"Sink", "[V]"}, {"Singularity", "[B]"},
            {"The Dark Awakens", "[N]"}, {"The Hoard", "passive"}, {"Body of Darkness", "passive"}};
        Check.that(new YamiKit().fruit() == Fruit.YAMI && moves.size() == want.length, "six moves and two passives");
        for (int i = 0; i < want.length; i++) {
            Check.that(moves.get(i).name().equals(want[i][0]) && moves.get(i).key().startsWith(want[i][1]), want[i][0] + " on " + want[i][1]);
        }
        Check.that(YamiKit.pressed(com.hexhaki.piece.server.SoruKit.N_SLOT) == YamiKit.AWAKEN && YamiKit.pressed(com.hexhaki.piece.server.SoruKit.M_SLOT) == null,
            "N by its own number, and nothing past it");
        for (int i = 0; i < 5; i++) {
            Check.that(YamiKit.pressed(moves.get(i).slot()) == moves.get(i), moves.get(i).name() + " by its key's number");
        }
        Check.near(YamiKit.DRAWN_IN, 1.2, 1.0E-6, "every blow hurts a fifth more");
    }

    static void hoard() {
        Hoard h = new Hoard();
        Check.that(h.held() == 0.0 && !h.full(), "empty at first");
        Check.near(h.feed(30.0), 30.0, 1.0E-9, "fed what there is room for");
        Check.near(h.feed(500.0), 70.0, 1.0E-9, "and no more than that");
        Check.that(h.full(), "full");
        Check.near(h.feed(-20.0), 0.0, 1.0E-9, "nothing is ever fed out of it");
        Check.near(h.spend(true), 1.0, 1.0E-9, "a full one throws with all its might");
        Check.near(h.held(), Hoard.FULL - Hoard.AWAKE_COST, 1.0E-9, "awake a part of it alone goes");
        h.spend(false);
        Check.that(h.held() == 0.0, "asleep all of it goes");
        Check.near(h.spend(false), Hoard.LEAST_POWER, 1.0E-9, "an empty one still throws a little");
        for (int i = 0; i < Hoard.KEPT + 5; i++) {
            h.keep(i);
        }
        int[] out = h.throwOut(4);
        Check.that(out.length == 4 && out[0] == Hoard.KEPT + 4 && out[3] == Hoard.KEPT + 1, "the newest blocks come out first");
        Check.that(h.throwOut(100).length == Hoard.KEPT - 4, "and the rest once each");
        Check.that(h.throwOut(100).length == 0, "then there are none");
        Check.near(Hoard.blow(0.5), Hoard.BLOW_LEAST, 1.0E-9, "a small blow swallowed is worth something");
        Check.near(Hoard.blow(1000.0), Hoard.BLOW_MOST, 1.0E-9, "a huge one has its limit");
    }

    /** Held by the neck at arm's length, lifted off the ground, let down a little at last; the kick's reach. */
    static void hold() throws Exception {
        Check.near(YamiClock.neck(0.0), YamiClock.NECK_LOW, 1.0E-6, "taken where a throat is");
        Check.near(YamiClock.neck(YamiClock.LIFTS), YamiClock.NECK_HIGH, 1.0E-6, "and lifted");
        Check.that(YamiClock.NECK_HIGH - YamiClock.NECK_LOW > 0.2, "the feet leave the ground");
        Check.that(YamiClock.GRIP_HELD > YamiClock.GRIP && YamiClock.GRIP_LEAST < YamiClock.GRIP, "held longer while the key is");
        Check.that(YamiClock.KICK_SPEED >= 2.0, "the kick throws far");
        String moves = Files.readString(SRC.resolve("server/YamiMoves.java"));
        Check.that(moves.contains("YamiClock.KICKED") && moves.contains("YamiClock.NECKED"), "the hold and the kick are told to everyone who sees them");
        float[][] limp = StylePoser.sample("yami_choked", 30.0F);
        Check.that(limp != null, "the held one hangs by a clip of their own");
        float[][] kick = StylePoser.sample("yami_kick", YamiClock.KICKS);
        float most = Math.min(kick[4][3], kick[5][3]);
        Check.that(most < -60.0F, "a leg is up in the chest as the kick lands: " + most);
        // drawn in slowly and steadily: seconds from its edge, and still there before it shuts
        double off = YamiClock.DRAWS;
        int ticks = 0;
        for (; off > 0.5 && ticks < 400; ticks++) {
            Check.that(YamiClock.draws(off) <= 0.5 && YamiClock.draws(off) < off, "nobody is snatched in by it, nor past it");
            off -= YamiClock.draws(off);
        }
        Check.that(ticks > 60 && ticks <= YamiClock.OPEN, "from its edge it takes " + ticks + " ticks, and it stays open so long");
        double half = YamiClock.DRAWS / 2.0;
        int near = 0;
        for (; half > 0.5; near++) {
            half -= YamiClock.draws(half);
        }
        Check.that(near >= 30, "from half way still a while: " + near);
        // let go of before its time nobody is taken, and whoever hangs there is free; the kick is the end of the longest hold alone
        Check.that(moves.contains("shut(player, s, false);") && moves.contains("s.grip.open();") && !moves.contains("letGo()"), "the key let go of lets them go");
        int kicks = moves.indexOf("animate(this.player, \"yami_kick\");");
        Check.that(kicks > 0 && moves.indexOf("yami_kick", kicks + 40) < 0 && moves.lastIndexOf("if (this.near && this.kicking < 0 && now >= this.until) {", kicks) > kicks - 160, "and the kick comes as the time is up");
    }

    static void clock() {
        Check.near(YamiClock.dark(0.0, 1.0E6), 0.0, 1.0E-6, "the sun goes out, not at once");
        Check.near(YamiClock.dark(YamiClock.WORLD_DARK + 5, 1.0E6), 1.0, 1.0E-6, "but entirely");
        Check.near(YamiClock.dark(200.0 + YamiClock.WORLD_FIST + YamiClock.WORLD_FADES + 2, 200.0), 0.0, 1.0E-6, "and comes back after the fist");
        Check.that(YamiClock.AWAKE_FOR == 1200, "awake for a minute");
        Check.that(YamiClock.FX == 1100 && YamiClock.LAST < 1200, "its messages in a hundred of their own");
        Check.near(OwnView.trails(22.0, 30.0), 22.0, 1.0E-9, "a torrent far off has its whole body");
        Check.that(OwnView.trails(22.0, 6.0) <= 6.0, "and never reaches back into the eye");
    }

    /** No head keyed, no back bent, no leg but the kick's. */
    static void clips() throws Exception {
        for (String name : CLIPS) {
            String json = Files.readString(RES.resolve("player_animation/yami_" + name + ".json"));
            Check.that(json.contains("\"degrees\": true") && !json.contains("\"head\""), name + ": in degrees, the head left alone");
            boolean legs = json.contains("\"leftLeg\"") || json.contains("\"rightLeg\"");
            Check.that(legs == KICKS.contains(name), name + ": the legs move in a kick alone");
            for (float t = 0.0F; t <= StylePoser.length("yami_" + name); t += 1.0F) {
                float[][] pose = StylePoser.sample("yami_" + name, t);
                Check.that(Math.abs(pose[0][3] * pose[0][StylePoser.WEIGHT]) <= 14.0F, name + " stands upright at " + t + ": " + pose[0][3]);
            }
        }
    }

    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String name : CLIPS) {
            String clip = "yami_" + name;
            if (name.equals("world") && !HandMoves.moves(clip)) {
                continue;
            }
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            double most = 0.0;
            for (int i = 0; i <= 320; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                if (i > 0) {
                    most = Math.max(most, Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1]) + (at[2] - was[2]) * (at[2] - was[2])));
                }
                System.arraycopy(at, 0, was, 0, 3);
            }
            Check.that(most < 0.25, "hands: " + clip + " never jumps the fist: " + most);
        }
    }

    static void sounds() throws Exception {
        String json = Files.readString(RES.resolve("sounds.json"));
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        for (String[] event : YamiSounds.EVENTS) {
            int at = json.indexOf("\"" + event[0] + "\": {");
            Check.that(at >= 0, event[0] + " in sounds.json");
            String entry = json.substring(at, json.indexOf("\n  }", at));
            Check.that(event.length > 1 && !entry.contains("\"minecraft:") && entry.contains("\"attenuation_distance\": 24"), event[0] + " plays clips of its own, and fades");
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + "'s subtitle");
        }
        Check.that(Files.readString(SRC.resolve("PieceSounds.java")).contains("com.hexhaki.piece.yami.YamiSounds.EVENTS"), "its sounds registered");
        StringBuilder played = new StringBuilder();
        for (String server : new String[] {"YamiMoves", "YamiHole", "YamiBall", "YamiFall", "YamiWorld", "YamiMire", "YamiSeal", "TremorMoves", "TremorTheft"}) {
            played.append(Files.readString(SRC.resolve("server/" + server + ".java")));
        }
        played.append(Files.readString(SRC.resolve("client/yami/TremorIdle.java")));
        for (String[] event : YamiSounds.EVENTS) {
            String name = "YamiSounds." + event[0].substring("piece.yami.".length()).toUpperCase(java.util.Locale.ROOT);
            String voice = "YamiSounds." + event[0].substring("piece.yami.".length()).replace("_her", "") + "("; // his or hers, by who laughs
            Check.that(played.indexOf(name + ",") >= 0 || played.indexOf(name + ")") >= 0 || played.indexOf(voice) >= 0, event[0] + " is played");
        }
        // the clips that run into themselves: each longer than the ticks between two of them, with its ends faded
        Object[][] runs = {{"draw", YamiSounds.DRAWS}, {"spread", YamiSounds.CREEPS}, {"hang", YamiSounds.HANGS}, {"world", YamiSounds.WORLDS}, {"breath", YamiSounds.BREATHES}, {"quake_gather", YamiSounds.GATHERS}};
        for (Object[] run : runs) {
            for (int i = 1; Files.exists(RES.resolve("sounds/piece/yami/" + run[0] + i + ".ogg")); i++) {
                double length = seconds(RES.resolve("sounds/piece/yami/" + run[0] + i + ".ogg"));
                Check.that(length > (int) run[1] / 20.0 + 0.25 && length < (int) run[1] / 20.0 + 0.9, "" + run[0] + i + " runs into the next: " + length + " s");
            }
        }
        Check.that(seconds(RES.resolve("sounds/piece/yami/silence.ogg")) < (YamiClock.SILENT + 2) / 20.0, "the silence is over when the blast comes");
        Check.that(seconds(RES.resolve("sounds/piece/yami/press.ogg")) < (YamiClock.CRUSH + 2) / 20.0, "the ball's strain ends as it is thrown");
    }

    /** How long an Ogg Vorbis file plays at 44.1 kHz: the samples its last page ends at. */
    static double seconds(Path ogg) throws Exception {
        byte[] data = Files.readAllBytes(ogg);
        for (int at = data.length - 14; at >= 0; at--) {
            if (data[at] == 'O' && data[at + 1] == 'g' && data[at + 2] == 'g' && data[at + 3] == 'S') {
                return java.nio.ByteBuffer.wrap(data, at + 6, 8).order(java.nio.ByteOrder.LITTLE_ENDIAN).getLong() / 44100.0;
            }
        }
        return 0.0;
    }

    /** The one picture: the size the drawing counts on, and not a colour in it: black, and the grey that shows its shape. */
    static void picture() throws Exception {
        BufferedImage ink = ImageIO.read(RES.resolve("textures/piece/ink.png").toFile());
        Check.that(ink.getWidth() == (int) Ink.WIDE && ink.getHeight() == (int) Ink.HIGH, "the picture's size");
        long seen = 0;
        long black = 0;
        int coloured = 0;
        for (int y = 0; y < ink.getHeight(); y += 3) {
            for (int x = 0; x < ink.getWidth(); x += 3) {
                int p = ink.getRGB(x, y);
                if (p >>> 24 < 128) {
                    continue;
                }
                int r = p >> 16 & 255;
                int g = p >> 8 & 255;
                int b = p & 255;
                seen++;
                black += Math.max(r, Math.max(g, b)) < 40 ? 1 : 0;
                coloured = Math.max(coloured, Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)));
            }
        }
        Check.that(coloured <= 24, "no colour anywhere in the darkness: " + coloured);
        Check.that(black > seen * 0.6, "most of it is pure black: " + 100 * black / Math.max(1, seen) + "%");
    }

    interface Draw {
        void at(Ink ink, double t);
    }

    /** One effect over its life: every corner finite, on the picture, and how many quads it takes at most. */
    static long most(String what, double until, Draw draw) {
        long[] count = {0};
        boolean[] fine = {true};
        Ink ink = (xyz, uv, alpha) -> {
            count[0]++;
            for (double v : xyz) {
                fine[0] &= Double.isFinite(v) && Math.abs(v) < 400.0;
            }
            for (float v : uv) {
                fine[0] &= v >= -0.0001F && v <= 1.0001F || Float.isFinite(v) && Math.abs(v) < 64.0F;
            }
            fine[0] &= alpha >= 0.0 && alpha <= 1.0;
        };
        long most = 0;
        for (double t = 0.0; t <= until; t += 0.5) {
            count[0] = 0;
            draw.at(ink, t);
            most = Math.max(most, count[0]);
        }
        Check.that(fine[0], what + ": every corner finite, its strength from 0 to 1");
        Check.that(most > 0, what + " is drawn");
        return most;
    }

    static void effects() {
        long most = 0;
        most = Math.max(most, most("the reach", DarkMoves.REACH_LIFE, (i, t) -> DarkMoves.reach(i, 0, 1, 2, 3, 1, 14, t, t, 1)));
        most = Math.max(most, most("the vortex", 60, (i, t) -> DarkMoves.vortex(i, 0, 1.4, 6, 0, 0, -1, YamiClock.MOUTH_SIZE, Math.min(1, t / 8), 20, 0, t, 2)));
        most = Math.max(most, most("the pit", YamiClock.PIT_LIFE - 1, (i, t) -> DarkMoves.pit(i, 0, 0, 8, YamiClock.PIT_SIZE, t, YamiClock.PIT_LIFE, t, 3, null)));
        most = Math.max(most, most("the burst", DarkMoves.burstLife(3.0) - 1, (i, t) -> DarkMoves.burst(i, 0, 1, 8, 0, 0, 1, 3.0, t, 0, t, 4)));
        most = Math.max(most, most("the torrent", 30, (i, t) -> DarkMoves.torrent(i, 0, 1.4, 6 + t, 0, 0, 1, 2.2, Math.min(DarkMoves.TORRENT_BODY, 1 + t), 0, t, 5)));
        most = Math.max(most, most("the ball in the air", 52, (i, t) -> DarkMoves.hang(i, 0, 4, 14, t, YamiClock.HANGS, YamiClock.HANG_PULLS, 0, t, 6)));
        Check.that(most < 2500, "each move's effects are light to draw: " + most + " quads at most");
        long great = most("the nova", DarkMoves.novaLife(YamiClock.NOVA_SIZE) - 1, (i, t) -> DarkMoves.nova(i, 0, 4, 16, YamiClock.NOVA_SIZE, t, 0, t, 7));
        great = Math.max(great, most("the spread", 80, (i, t) -> DarkMoves.spread(i, 0, 0, 0, YamiClock.spread(t, YamiClock.SPREAD_SIZE), 0, t, 8, null)));
        great = Math.max(great, most("the Black World", 150, (i, t) -> DarkMoves.world(i, 0, 0, 0, YamiClock.WORLD_SIZE, t, 120, t, 9, null)));
        Check.that(great < 5000, "the greatest ones too: " + great + " quads at most");
        long hand = most("the black hand", 60, (i, t) -> DarkArt.glove(i, 0, 1, 0, 0, 1, 0.5, 1, 0, 0, 0.14, 1, t, 10));
        Check.that(hand < 400, "the hand that is always there hardly costs anything: " + hand + " quads");
    }

    /** The Hoard called up floats clear of the hand: nothing but small torn flecks between the two, however full it is. */
    static void called() {
        for (double held : new double[] {0.0, 30.0, 100.0}) {
            for (double t = 1.0; t < YamiClock.CALL_MOST; t += 1.0) {
                double[] lowest = {100.0};
                Ink ink = (xyz, uv, alpha) -> {
                    double low = Math.min(Math.min(xyz[1], xyz[4]), Math.min(xyz[7], xyz[10]));
                    double high = Math.max(Math.max(xyz[1], xyz[4]), Math.max(xyz[7], xyz[10]));
                    if (high - low > 0.7) {
                        lowest[0] = Math.min(lowest[0], low);
                    }
                };
                DarkMoves.call(new Ink() {
                    @Override
                    public void quad(double[] xyz, float[] uv, double alpha) {
                        ink.quad(xyz, uv, alpha);
                    }

                    @Override
                    public void soft(double[] xyz, float[] uv, double alpha) {
                    }
                }, 0, 2.0, 6, held, t, 0, t, 3);
                Check.that(lowest[0] > 2.0, "the Hoard floats clear of the hand: " + held + " held, tick " + t + ": " + lowest[0]);
            }
        }
    }

    /** Under Fabulous graphics whatever writes no depth is painted over by the water behind it. */
    static void overWater() throws Exception {
        String pass = Files.readString(SRC.resolve("client/yami/DarkPass.java"));
        String ink = pass.substring(pass.indexOf("RenderType INK"), pass.indexOf("RenderType SHADE"));
        Check.that(ink.contains("f_110114_") && ink.contains("f_110126_"), "the ink writes its depth, into the particles' own picture");
        Check.that(pass.contains("TremorPass.DIMS, RenderStateShard.f_110125_"), "its shade dims the water's picture");
        Check.that(Files.readString(SRC.resolve("client/yami/TremorPass.java")).contains("RenderStateShard.f_173071_") && pass.contains("TremorPass.made(\"hexpiece_ink_shade\""),
            "and has no hard rim: its shader leaves nothing out however faint it is");
        Check.that(Files.readString(SRC.resolve("client/yami/YamiFx.java")).contains("RenderType type = DarkPass.INK;"), "the world's ink is drawn with it");
        String dusk = Files.readString(SRC.resolve("client/fx/Dusk.java"));
        Check.that(dusk.contains("cube(matrix, rgb, alpha, Types.WATER, false)"), "a day gone dark is dark on the water as well");
    }

    /** The black sea lies on the ground as it is: on every step of it, in none of it, and nowhere that there is none. */
    static void onSteps() {
        DarkArt.Lie steps = (x, z) -> {
            int column = (int) Math.floor(x) * 7 + (int) Math.floor(z) * 13;
            return Math.floor(x) == 3.0 ? Double.NaN : Math.floorMod(column, 5) == 0 ? 1.0 : Math.floorMod(column, 5) == 1 ? -1.0 : 0.0;
        };
        boolean[][] black = new boolean[24][24];
        int[] under = {0};
        int[] over = {0};
        Ink ink = new Ink() {
            @Override
            public void quad(double[] q, float[] uv, double alpha) {
                double low = Math.min(Math.min(q[1], q[4]), Math.min(q[7], q[10]));
                double high = Math.max(Math.max(q[1], q[4]), Math.max(q[7], q[10]));
                if (high - low > 0.05) {
                    return; // the side of a step, or something standing in it
                }
                for (int i = 0; i < 24; i++) {
                    for (int j = 0; j < 24; j++) {
                        black[i][j] |= inside(q, (i - 11.5) * 0.25, (j - 11.5) * 0.25);
                    }
                }
                double x = (q[0] + q[3] + q[6] + q[9]) * 0.25;
                double z = (q[2] + q[5] + q[8] + q[11]) * 0.25;
                if (Math.abs(x - Math.rint(x)) < 0.05 || Math.abs(z - Math.rint(z)) < 0.05) {
                    return; // a seam, where one piece laps over the next
                }
                double ground = steps.at(x, z);
                over[0] += Double.isNaN(ground) ? 1 : 0;
                under[0] += low < ground - 0.001 ? 1 : 0;
            }

            @Override
            public void soft(double[] q, float[] uv, double alpha) {
            }
        };
        DarkArt.sea(ink, 0, 0, 0, 6.0, 0, 0.0, 10.0, 5, steps);
        int bare = 0;
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                double x = (i - 11.5) * 0.25;
                double z = (j - 11.5) * 0.25;
                bare += Math.hypot(x, z) < 3.0 && !black[i][j] && !Double.isNaN(steps.at(x, z)) ? 1 : 0;
            }
        }
        Check.that(under[0] == 0, "none of the sea lies under the ground: " + under[0]);
        Check.that(over[0] == 0, "none of it where there is no ground: " + over[0]);
        Check.that(bare == 0, "no block of the ground shows through it: " + bare);
    }

    /** What the sea lies on goes under piece by piece: it lies on what is there now, never on what was, and never through what still stands. */
    static void underfoot() throws Exception {
        int[][] top = new int[41][41]; // the height of every column round the middle, whose ground is at 0
        for (int x = 0; x < 41; x++) {
            for (int z = 0; z < 41; z++) {
                top[x][z] = x > 26 ? 9 : z > 26 ? 2 : z < 14 ? -9 : x < 14 ? -4 : 0;
            }
        }
        top[22][20] = 6; // a trunk
        com.hexhaki.piece.yami.Underfoot.World world = (x, y, z) -> y < top[x + 20][z + 20] ? 1.0 : 0.0;
        com.hexhaki.piece.yami.Underfoot lie = new com.hexhaki.piece.yami.Underfoot(world, 0.5, 0.0, 0.5, 12.0);
        Check.near(lie.at(0.0, 0.0), 0.0, 1.0E-6, "on the ground it was put on");
        Check.near(lie.at(0.0, 8.0), 2.0, 1.0E-6, "up a step");
        Check.near(lie.at(-8.0, 0.0), -4.0, 1.0E-6, "down one");
        Check.that(lie.at(8.0, 0.0) == com.hexhaki.piece.yami.Underfoot.WALL && lie.at(2.0, 0.0) == com.hexhaki.piece.yami.Underfoot.WALL, "a cliff and a trunk are walls to it");
        Check.that(Double.isNaN(lie.at(0.0, -8.0)), "and over a brink there is nothing");
        for (int x = 0; x < 41; x++) {
            for (int z = 0; z < 41; z++) {
                top[x][z] = Math.min(0, top[x][z]); // all that stood goes under
            }
        }
        double was = 2.0;
        for (int t = 0; t < 12; t++) {
            lie.tick(world);
            for (float part = 0.25F; part <= 1.0F; part += 0.25F) {
                double now = lie.shown(part).at(0.0, 8.0);
                Check.that(now <= was + 1.0E-6 && now >= 0.0, "it falls with its ground, never back up: " + was + " to " + now);
                was = now;
            }
        }
        for (int x = -11; x <= 11; x++) {
            for (int z = -5; z <= 11; z++) {
                if (x * x + z * z < 121) {
                    Check.near(lie.at(x, z), x < -6 && z < 7 ? -4.0 : 0.0, 1.0E-6, "no hole and nothing left hanging at " + x + " " + z);
                }
            }
        }
        top[20][20] = 1; // a block put there
        for (int t = 0; t < com.hexhaki.piece.yami.Underfoot.ROUND; t++) {
            lie.tick(world);
        }
        Check.near(lie.at(0.0, 0.0), 1.0, 1.0E-6, "it is over what is put into it");
        Check.near(new com.hexhaki.piece.yami.Underfoot(world, 0.5, 30.0, 0.5, 3.0).at(1.0, 1.0), 0.0, 1.0E-6, "on a deck, which is no block, it lies flat");
        String fx = Files.readString(SRC.resolve("client/yami/YamiFx.java"));
        Check.that(fx.contains("s.ground.tick(land);") && fx.contains("SPOTS.get(i).ground == null"), "the game reads it again every tick, and no small thing pushes a sea out");
    }

    /** Whether a flat quad lies over a place, whichever way round it goes. */
    static boolean inside(double[] q, double x, double z) {
        int left = 0;
        int right = 0;
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            double side = (q[j * 3] - q[i * 3]) * (z - q[i * 3 + 2]) - (q[j * 3 + 2] - q[i * 3 + 2]) * (x - q[i * 3]);
            left += side >= -1.0E-9 ? 1 : 0;
            right += side <= 1.0E-9 ? 1 : 0;
        }
        return left == 4 || right == 4;
    }

    /** The open vortex ends every power that comes at it from ahead, whatever its size; and the move that did it before is gone. */
    static void swallowed() throws Exception {
        // a mouth at the origin that looks east; the power comes from twenty blocks east of it
        Check.near(YamiClock.drawnIn(-40, 0, 0, -20, 0, 0, 1, 0, 0), 0.5, 1.0E-9, "a beam through the mouth ends there");
        Check.near(YamiClock.drawnIn(-40, 0, 0, -20, 4.5, 0, 1, 0, 0), 0.5, 1.0E-9, "one that would pass near is drawn in as well");
        Check.that(YamiClock.drawnIn(-40, 0, 0, -20, 9, 0, 1, 0, 0) < 0, "one that goes far by is not");
        Check.that(YamiClock.drawnIn(-2, 0, 0, -20, 0, 0, 1, 0, 0) < 0, "a shot still on its way flies on");
        Check.that(YamiClock.drawnIn(-2, 0, 0, -5, 0, 0, 1, 0, 0) < 0, "until it is there");
        Check.near(YamiClock.drawnIn(-2, 0, 0, -3, 0, 0, 1, 0, 0), 1.0, 1.0E-9, "then it goes in");
        Check.that(YamiClock.drawnIn(16, 0, 0, 20, 0, 0, 1, 0, 0) < 0, "what comes from behind is not drawn in");
        Check.that(YamiClock.drawnIn(0, 0, 0, 0, 0, 0, 1, 0, 0) >= 0, "what stands in it is");
        Check.that(YamiClock.heap(1, 5) < YamiClock.heap(8, 60) && YamiClock.heap(1000, 1000) <= 2.8, "the greater the power the greater the heap of it, to a limit");
        for (String[] at : new String[][] {{"fleet/Hulls", "Mouths.meets("}, {"server/UoMoves", "YamiSeal.swallowed("}, {"server/Craters", "Mouths.round("},
            {"network/PieceNetwork", "Mouths.told("}, {"server/YamiMoves", "Mouths.open("}, {"client/yami/YamiFx", "Mouths.open("}}) {
            Check.that(Files.readString(SRC.resolve(at[0] + ".java")).contains(at[1]), at[0] + " asks the open vortex");
        }
        try (var all = Files.walk(Path.of("src/main"))) {
            for (Path file : all.filter(f -> f.toString().matches(".*[yY]ami.*\\.(java|json)|.*MoveBook\\.java|.*HandMoves\\.java|.*en_us\\.json|.*/sounds\\.json")).toList()) {
                String text = Files.readString(file).toLowerCase(java.util.Locale.ROOT);
                Check.that(!text.contains("yami_devour") && !text.contains("yami.maw") && !file.toString().contains("devour"), file + " knows no Devour");
            }
        }
    }

    /** The Black Hole: deep in a few seconds left alone, out of it by pulling or by speed, hurt by nothing but going all the way under. */
    static void quicksand() throws Exception {
        Check.that(deep(0.0, 0, Mire.GOES_UNDER + 2) >= 1.0 && deep(0.0, 0, Mire.GOES_UNDER - 2) < 1.0, "left alone they are under after " + Mire.GOES_UNDER + " ticks");
        Check.that(deep(0.1, 0, Mire.GOES_UNDER + 2) >= 1.0, "walking slowly does not help");
        Check.that(deep(0.28, 0, 200) == 0.0, "a sprint goes over it");
        double half = Mire.step(0.5, 1.0, 0);
        Check.that(half < 0.5 && Mire.step(0.5, 9.0, 0) >= 0.5 - Mire.LIFTS_MOST - 1.0E-9, "a dash lifts, no more than so much a tick");
        Check.that(pulled(0.5, 20.0 / 6.0) < 90, "six presses a second get somebody half sunk out: " + pulled(0.5, 20.0 / 6.0) + " ticks");
        Check.that(pulled(0.5, 20.0 / 3.0) > 1000, "three do not");
        Check.that(Mire.PULLS * 20 <= 12.0, "no more than twelve a second count");
        Check.that(Mire.strength(20, false) * Mire.PULL < 1.0 / Mire.GOES_UNDER && Mire.strength(400, false) * Mire.PULL > 1.0 / Mire.GOES_UNDER,
            "the weak go under, the strong pull free");
        Check.that(Mire.drags(0.0) < 0 && Mire.drags(0.5) > Mire.drags(0.15) && Mire.drags(1.0) <= 4, "the deeper the slower");
        Check.that(Mire.down(0.0, 1.8) == 0.0 && Mire.down(1.0, 1.8) > 1.8, "from standing on it to over the head");
        Check.that(YamiClock.PIT_LIFE == 30 * 20 && YamiClock.SPREAD_MOST >= 2 * Mire.GOES_UNDER && YamiClock.PIT_LIFE > 2 * YamiClock.SPREAD_MOST, "the tapped one stays far longer, and either long enough to sink in twice");
        String mire = Files.readString(SRC.resolve("server/YamiMire.java"));
        Check.that(mire.split("YamiMoves\\.strike\\(", -1).length == 2 && mire.indexOf("YamiMoves.strike(") > mire.indexOf("private void thrown("), "one blow alone: for those who were under");
        Check.that(mire.contains("HakiFalls.knockDown("), "and they lie stunned after it");
        String hole = Files.readString(SRC.resolve("server/YamiHole.java"));
        Check.that(!hole.contains("strike(") && !hole.contains("burst("), "nothing else about the hole hurts");
        String fx = Files.readString(SRC.resolve("client/yami/MireFx.java"));
        Check.that(fx.contains("f_108572_ = false") && fx.contains("new C2SPull("), "the jump key pulls instead of jumping");
        Check.that(Files.readString(Path.of("src/main/resources/hexpiece.mixins.json")).contains("client.CameraMireMixin"), "one's own eyes go down as well");
        Check.that(com.hexhaki.piece.ui.MireView.black(0.0, true) == 0.0 && com.hexhaki.piece.ui.MireView.black(1.0, false) == 1.0
            && com.hexhaki.piece.ui.MireView.black(0.9, true) < 0.7, "the black climbs the screen, and shuts it only at the end");
    }

    private static double deep(double pace, int pulls, int ticks) {
        double depth = 0.0;
        for (int i = 0; i < ticks; i++) {
            depth = Mire.step(depth, pace, pulls);
        }
        return depth;
    }

    /** How long somebody that deep who pulls every {@code every} ticks needs to get out (2000: never). */
    private static int pulled(double depth, double every) {
        double next = 0.0;
        for (int t = 0; t < 2000; t++) {
            int pulls = t >= next ? 1 : 0;
            next += pulls * every;
            depth = Mire.step(depth, 0.0, pulls);
            if (depth <= 0.0) {
                return t;
            }
            if (depth >= 1.0) {
                return 2000;
            }
        }
        return 2000;
    }

    /** What makes it the end of every other fruit, without one line in the fruits' own files. */
    static void sealed() throws Exception {
        String sea = Files.readString(SRC.resolve("FruitSea.java"));
        Check.that(sea.contains("dark("), "a body the darkness holds has no fruit, as in the sea");
        String seal = Files.readString(SRC.resolve("server/YamiSeal.java"));
        Check.that(seal.contains("kit.cancel(t);") && seal.contains("putOut(t);"), "the move it is in ends, and whatever it has in flight");
        Check.that(seal.contains("GearServerController.endGearFive(t, false)"), "Gear 5 ends by the original's own way out");
        Check.that(seal.contains("ticks = BOSS_SEAL;") && seal.contains("BOSS_SEAL + BOSS_REST"), "a boss is sealed briefly, and not again at once");
        Check.that(seal.contains("seaEffect("), "the arms of whoever it holds stay strong");
        Check.that(Files.readString(SRC.resolve("PieceEffects.java")).contains("darkness_held"), "the effect is registered");
    }

    static void wiring() throws Exception {
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("static final String[] YAMI = {\"yami\", \"Yami Yami no Mi\""), "added to the original's fruits");
        Check.that(Files.readString(SRC.resolve("HexPiece.java")).contains("Fruit.YAMI, com.hexhaki.piece.server.YamiKit::new"), "its kit registered");
        String fx = Files.readString(SRC.resolve("client/yami/YamiFx.java"));
        Check.that(fx.contains("ClientKits.KITS.put(Fruit.YAMI"), "its client kit");
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.indexOf("YamiFx.accept") > 0 && uo.indexOf("YamiFx.accept") < uo.indexOf("ConquerorSparksClient.accept"),
            "its messages reach its client before the Conqueror's catch-all");
        String hand = Files.readString(SRC.resolve("client/HandPass.java"));
        Check.that(hand.contains("YamiFx.handWanted") && hand.contains("YamiFx.handPass"), "the black hand on the game's own first-person arm");
        StringBuilder all = new StringBuilder(fx);
        for (String file : new String[] {"YamiMoves", "YamiHole", "YamiMire", "YamiFall", "YamiBall", "YamiWorld"}) {
            all.append(Files.readString(SRC.resolve("server/" + file + ".java")));
        }
        String text = all.toString();
        Check.that(text.contains("UoMoves.explode(") || text.contains("ConquerorAura.exploded("), "the Conqueror's lightning out of every blast");
        Check.that(!text.contains("impactLines"), "no black impact lines");
        String hud = Files.readString(SRC.resolve("client/yami/YamiHud.java"));
        Check.that(hud.contains("registerBelowAll(\"hexpiece_hoard\"") && hud.contains("HoardView.draw("), "the Hoard on its eater's screen");
        Check.that(hud.contains("Dusk.sky(") && hud.contains("ComputeFogColor"), "the sun goes out in a Black World");
    }

    static void talk() {
        Check.that(List.of(PowerLines.POWERS).contains("yami"), "people have words of their own for it");
    }
}
