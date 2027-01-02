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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.mera.MeraArt;
import com.hexhaki.piece.mera.MeraSounds;
import com.hexhaki.piece.server.MeraKit;
import com.hexhaki.piece.server.MeraMoves;
import com.hexhaki.piece.style.HandMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * The Mera Mera no Mi (Portgas D. Ace's): its place among the fruits (a Rare Logia), its kit and keys, the spec's numbers, the fireflies'
 * shared flight, the Sun touching the raised hand, its clips (no leg, no head) and first-person hands, one sound of its own a blow, its
 * item and icon, its effects finite and within the draw budget, and its wiring (the Conqueror's lightning out of every blast).
 */
public final class MeraTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");
    static final Path ANIMATIONS = RES.resolve("player_animation");
    static final String[] CLIPS = {"mera_fist_charge", "mera_fist", "mera_fireflies", "mera_ace", "mera_lances", "mera_sun",
        "mera_sun_throw"};

    private MeraTests() {
    }

    public static void main(String[] args) throws Exception {
        fruit();
        kit();
        spec();
        fireflies();
        sun();
        clips();
        Clips.upright("mera_", 7);
        hands();
        sounds();
        item();
        effects();
        whole();
        reach();
        oneFire();
        wiring();
        Check.done("MeraTests");
    }

    /** A Rare Logia, added after the Neko fruit and before the Ryu fruit (every saved fruit keeps its id), with its lore. */
    static void fruit() throws Exception {
        Check.that(Fruit.MERA.ordinal() == Fruit.NEKO.ordinal() + 1 && Fruit.RYU.ordinal() == Fruit.MERA.ordinal() + 1,
            "the Mera fruit after the Neko fruit, before the Ryu fruit");
        Check.that(FruitRanks.of(Fruit.MERA) == FruitRanks.Rank.RARE, "the Mera fruit is Rare");
        FruitLore.Lore lore = FruitLore.LORE.get("MERA");
        Check.that(lore != null && lore.kind().equals("Logia") && lore.english().equals("Flame-Flame Fruit"), "its lore: a Logia, the Flame-Flame Fruit");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("static final String[] MERA = {\"mera\", \"Mera Mera no Mi\", \"Fire\"")
            && patch.contains("\"NEKO\", \"MERA\", ") && patch.contains("false, false, false, true, false, true, false, false};"),
            "added to the original's fruits as a Logia");
        Check.that(Files.readString(SRC.resolve("HexPiece.java")).contains("Fruit.MERA, com.hexhaki.piece.server.MeraKit::new"), "its kit registered");
    }

    /** Z, X, C, V, B and the Logia body; each move's energy cost. */
    static void kit() {
        MeraKit kit = new MeraKit();
        Check.that(kit.fruit() == Fruit.MERA, "the kit's fruit");
        List<FruitMove> moves = kit.moves();
        Check.that(moves.size() == 6, "five moves and the passive");
        String[] names = {"Flaming Fist", "Fireflies", "Ace", "Flaming Lances", "The Sun"};
        String[] keys = {"[Z]", "[X]", "[C]", "[V]", "[B]"};
        String[] cools = {"mera_fist", "mera_fireflies", "mera_ace", "mera_lances", "mera_sun"};
        for (int i = 0; i < 5; i++) {
            FruitMove m = moves.get(i);
            Check.that(m.name().equals(names[i]) && m.key().startsWith(keys[i]) && cools[i].equals(m.cooldown()),
                "move " + i + ": " + names[i] + " on " + keys[i]);
            Check.that(com.hexhaki.piece.progress.MoveBook.seconds(m) > 0, names[i] + " rests after it");
        }
        Check.that(moves.get(4).key().contains("hold") && moves.get(0).key().contains("hold"), "The Sun and the Flaming Fist are held");
        Check.that(moves.get(5).cooldown() == null, "the body of fire is a passive");
    }

    /** The spec's numbers. */
    static void spec() {
        Check.that(MeraMoves.FIST_CHARGE == 40 && MeraMoves.FIST_RANGE == 35.0, "Flaming Fist: a two-second charge, 35 blocks");
        Check.that(MeraMoves.fistPower(0) == 0.0 && MeraMoves.fistPower(MeraMoves.FIST_LEAST) == 0.0 && MeraMoves.fistPower(MeraMoves.FIST_CHARGE) == 1.0
            && MeraMoves.fistPower(24) > 0.4 && MeraMoves.fistPower(24) < 0.6, "let go sooner it is a smaller one, from a tap's to the full one's");
        Check.that(Math.abs(MeraMoves.fistSize(1.0) - MeraMoves.FIST_SIZE) < 1.0E-9 && Math.abs(MeraMoves.fistBlast(1.0) - MeraMoves.FIST_BLAST) < 1.0E-9
            && MeraMoves.fistSize(0.0) > 0.5 && MeraMoves.fistBlast(0.0) > 2.0, "at its full the giant fist, tapped still a fist");
        Check.that(MeraMoves.FLIES == 10 && MeraMoves.FLY_LIT == 60, "Fireflies: ten, lit after three seconds");
        Check.that(MeraMoves.ACE_RANGE == 64.0, "Ace: 64 blocks");
        Check.that(MeraMoves.LANCE_STAY == 200, "Flaming Lances: they burst ten seconds after they went in");
        Check.that(MeraMoves.SUN_HIGH == 6.0, "The Sun: six blocks above the hand");
        Check.that(MeraMoves.ARM_ON == 800 && MeraMoves.LIT < 830, "its messages within 800 to 829");
    }

    /** The scatter: from the hand, slowing, then hanging still; both sides draw it from the same formula. */
    static void fireflies() {
        double[] a = MeraMoves.flyAt(0, 0, 0, 1, 0, 0, 0);
        Check.that(a[0] == 0.0, "a firefly starts at the hand");
        double[] b = MeraMoves.flyAt(0, 0, 0, 1, 0, 0, MeraMoves.FLY_SCATTER);
        double[] c = MeraMoves.flyAt(0, 0, 0, 1, 0, 0, MeraMoves.FLY_SCATTER + 30);
        Check.that(b[0] == c[0] && b[0] > 3.0 && b[0] < 1.0 / (1.0 - MeraMoves.FLY_DRAG), "it scatters a few blocks out, then hangs still: " + b[0]);
        double last = 0.0;
        boolean slowing = true;
        for (int t = 1; t <= MeraMoves.FLY_SCATTER; t++) {
            double step = MeraMoves.flyAt(0, 0, 0, 1, 0, 0, t)[0] - MeraMoves.flyAt(0, 0, 0, 1, 0, 0, t - 1)[0];
            slowing &= t == 1 || step < last;
            last = step;
        }
        Check.that(slowing, "each tick of the scatter slower than the one before");
        Check.that(MeraMoves.homeSpeed(0) < MeraMoves.homeSpeed(10) && MeraMoves.homeSpeed(1000) == MeraMoves.FLY_HOME_MOST,
            "a lit firefly speeds up after its foe, to a cap");
    }

    /** The Sun grows while held, to a full charge; at its full size it touches the raised hand. */
    static void sun() {
        Check.that(MeraMoves.sunRadius(0) == MeraMoves.SUN_SMALL && Math.abs(MeraMoves.sunRadius(MeraMoves.SUN_FULL) - MeraMoves.SUN_BIG) < 1e-9
            && MeraMoves.sunRadius(MeraMoves.SUN_FULL * 3) == MeraMoves.SUN_BIG, "the Sun from small to its full size, then no bigger");
        boolean growing = true;
        for (int t = 1; t <= MeraMoves.SUN_FULL; t++) {
            growing &= MeraMoves.sunRadius(t) > MeraMoves.sunRadius(t - 1);
        }
        Check.that(growing, "the Sun grows every tick it is held");
        double[] c = MeraMoves.sunPoint(0.0, 0.0, 0.0, 0.0);
        double bottom = c[1] - MeraMoves.SUN_BIG;
        Check.that(bottom > 2.2 && bottom < 2.8, "the full Sun's underside on the raised hand (2.2 to 2.8 above the feet): " + bottom);
        Check.that(c[0] < -0.2 && Math.abs(c[2]) < 1e-9, "over the right hand (facing south the right is -x)");
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> emote(String name) throws Exception {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(Files.readString(ANIMATIONS.resolve(name + ".json")));
        return (Map<String, Object>) root.get("emote");
    }

    @SuppressWarnings("unchecked")
    static boolean keyed(Map<String, Object> emote, int tick, String part) {
        for (Object o : (List<Object>) emote.get("moves")) {
            Map<String, Object> m = (Map<String, Object>) o;
            if (((Number) m.get("tick")).intValue() == tick && (part == null || m.containsKey(part))) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    static boolean anyKey(Map<String, Object> emote, String part) {
        for (Object o : (List<Object>) emote.get("moves")) {
            if (((Map<String, Object>) o).containsKey(part)) {
                return true;
            }
        }
        return false;
    }

    /** Every clip there, no head and no leg keyed, each beat on the tick the server lands it. */
    static void clips() throws Exception {
        for (String clip : CLIPS) {
            Map<String, Object> e = emote(clip);
            Check.that(!anyKey(e, "head") && !anyKey(e, "rightLeg") && !anyKey(e, "leftLeg"), clip + ": no head, no leg keyed");
        }
        Check.that(((Number) emote("mera_fist_charge").get("endTick")).intValue() >= MeraMoves.FIST_CHARGE, "the charge lasts until the fist goes");
        Check.that(keyed(emote("mera_fist"), 1, "rightArm"), "the fist driven out at once");
        Check.that(keyed(emote("mera_fireflies"), 3, "rightArm"), "the arm flung out as the fireflies scatter (3)");
        Check.that(keyed(emote("mera_lances"), 3, "rightArm") && keyed(emote("mera_lances"), 5, "leftArm"),
            "the right arm's lance on 3, the left's on 5");
        Check.that(((Number) emote("mera_sun").get("endTick")).intValue() >= 200, "the arm held up as long as the Sun can be");
        String poser = Files.readString(SRC.resolve("client/npc/StylePoser.java"));
        Check.that(poser.contains("n.startsWith(\"mera_\") ? MeraPoses.of(n)"), "the arm of fire finds the posed fist (MeraPoses)");
        for (String clip : CLIPS) {
            float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample(clip, 6.0F);
            Check.that(pose[com.hexhaki.piece.style.StyleRig.RIGHT_ARM][com.hexhaki.piece.client.npc.StylePoser.WEIGHT] > 0.5F,
                clip + "'s keyframes for the arm of fire");
        }
    }

    /** A first-person hand move with every move, on screen and never jumping. */
    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String clip : CLIPS) {
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            boolean seen = true;
            boolean smooth = true;
            for (int i = 0; i <= 160; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                seen &= at[2] < -0.3 && Math.abs(at[0] / -at[2]) < 1.15 && Math.abs(at[1] / -at[2]) < 0.8;
                if (i > 0) {
                    double step = Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1])
                        + (at[2] - was[2]) * (at[2] - was[2]));
                    smooth &= step < 0.2;
                }
                System.arraycopy(at, 0, was, 0, 3);
            }
            Check.that(seen, "hands: " + clip + " keeps the fist on screen");
            Check.that(smooth, "hands: " + clip + " never jumps the fist");
        }
    }

    /** One sound of its own a blow, each with a subtitle; what others share is Minecraft's own; the shared explosion nowhere among its moves. */
    static void sounds() throws Exception {
        String json = Files.readString(RES.resolve("sounds.json"));
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        for (String[] event : MeraSounds.EVENTS) {
            String name = event[0];
            int at = json.indexOf("\"" + name + "\": {");
            Check.that(at >= 0, name + " in sounds.json");
            String entry = json.substring(at, json.indexOf("\n  }", at));
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + "'s subtitle");
            Check.that(event.length > 1 == entry.contains("\"hexhaki:piece/mera/") && event.length > 1 != entry.contains("\"minecraft:"), name + " plays its own, or Minecraft's");
        }
        Check.that(Files.readString(SRC.resolve("PieceSounds.java")).contains("com.hexhaki.piece.mera.MeraSounds.EVENTS"), "its sounds registered");
        String moves = Files.readString(SRC.resolve("server/MeraMoves.java"));
        Check.that(!moves.contains("MaguSounds") && moves.contains("MeraSounds.BLAST") && moves.contains("MeraSounds.NOVA"), "its explosions its own");
    }

    /** Its item, its name in its colour, its icon HexB1tDev's logo (64 by 64). */
    static void item() throws Exception {
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        FruitLore.Lore lore = FruitLore.LORE.get("MERA");
        Check.that(lang.contains("\"item.hexhaki.mera_mera_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        Check.that(Files.readString(RES.resolve("models/item/mera_mera_no_mi.json")).contains("hexhaki:item/mera_mera_no_mi"), "its item model");
        byte[] png = Files.readAllBytes(RES.resolve("textures/item/mera_mera_no_mi.png"));
        int w = ((png[16] & 255) << 24) | ((png[17] & 255) << 16) | ((png[18] & 255) << 8) | (png[19] & 255);
        int h = ((png[20] & 255) << 24) | ((png[21] & 255) << 16) | ((png[22] & 255) << 8) | (png[23] & 255);
        Check.that(w == 64 && h == 64, "its icon 64 by 64");
    }

    /**
     * Every effect finite, within the draw budget, and gone at the end of its life: each move's effects within the budget every fruit
     * keeps (Ace's three at once), the Sun and the busiest moment of its blast (the blast over the fire it leaves) within the ultimate's.
     */
    static void effects() {
        long[] count = {0};
        boolean[] finite = {true};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        FireMesh.quality = 1.0;
        long most = 0;
        long sun = 0;
        long blast = 0;
        for (double age = 0.0; age <= 80.0; age += 0.5) {
            long[] each = new long[8];
            count[0] = 0;
            MeraArt.arm(sink, 0.4, 1.4, 0, 0.4, 1.3, 0.7, 1.0, Math.min(1.0, age / 40.0), age, 1);
            each[0] = count[0];
            count[0] = 0;
            MeraArt.fist(sink, 0, 1.6, 4 + age, 0, 0, 1, MeraMoves.FIST_SIZE, 2.0 * age, age, 2);
            each[1] = count[0];
            count[0] = 0;
            MeraArt.burst(sink, 0, 1, 8, MeraMoves.FIST_BLAST, age, 3);
            each[2] = count[0];
            count[0] = 0;
            for (int i = 0; i < MeraMoves.FLIES; i++) {
                MeraArt.firefly(sink, i, 2, 5, 0.1, 0, 0.1, age / 40.0, age, 4 + i);
            }
            each[3] = count[0];
            count[0] = 0;
            MeraArt.lance(sink, 0, 1.5, 6 + age, 0, 0, 1, MeraMoves.LANCE_LENGTH, true, 0.0, age, 20);
            MeraArt.lance(sink, 1, 1.5, 6, 0.6, 0, 0.8, 1.5, false, age / 40.0, age, 21);
            each[4] = count[0];
            count[0] = 0;
            MeraArt.vanish(sink, 0, 0, 3, age, 22);
            MeraArt.streak(sink, 0, 1.1, 3, 9, 1.1, 12, age, 23);
            MeraArt.appear(sink, 9, 0, 12, age, age, 24);
            each[5] = count[0];
            count[0] = 0;
            MeraArt.hole(sink, 0, 1.1, 2.8, 0, 0, -1, 0.32, age, age, 28);
            each[6] = count[0];
            for (long c : each) {
                most = Math.max(most, c);
            }
            count[0] = 0;
            MeraArt.sun(sink, 0, 8.3, 0, MeraMoves.sunRadius(age * 2.5), age, 25);
            sun = Math.max(sun, count[0]);
            count[0] = 0;
            MeraArt.nova(sink, 0, 0, 20, 16.0, age, 26);
            MeraArt.field(sink, 0, 0, 20, 16.0 * 0.7, age, 240, age, 27);
            blast = Math.max(blast, count[0]);
        }
        Check.that(finite[0], "every effect's geometry finite");
        Check.that(most > 300 && most < 9000, "each move's effects within the budget: " + most + " quads at most");
        Check.that(sun < 14000, "the full Sun within the ultimate's budget: " + sun + " quads");
        Check.that(blast < 14000, "the Sun's blast at its busiest, over the fire it leaves, within the ultimate's budget: " + blast + " quads");
        count[0] = 0;
        MeraArt.burst(sink, 0, 0, 0, 4.0, MeraArt.burstLife(4.0) + 1, 1);
        MeraArt.nova(sink, 0, 0, 0, 16.0, MeraArt.novaLife(16.0) + 1, 1);
        MeraArt.vanish(sink, 0, 0, 0, MeraArt.ACE_LIFE + 1, 1);
        MeraArt.appear(sink, 0, 0, 0, MeraArt.ACE_LIFE + 1, 0, 1);
        MeraArt.hole(sink, 0, 0, 0, 0, 0, 1, 0.3, MeraArt.HOLE_LIFE + 1, 0, 1);
        MeraArt.field(sink, 0, 0, 0, 3.0, 201, 200, 0, 1);
        Check.that(count[0] == 0, "nothing drawn past an effect's life");
    }

    /** What is drawn: how many pieces, how low, how high, how near and how far ahead; every point somewhere, every colour with a sound alpha. */
    private static double[] drawn(java.util.function.Consumer<FireMesh.Sink> draw) {
        double[] out = {0, Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
        draw.accept((xyz, argb) -> {
            out[0]++;
            for (int k = 0; k < 4; k++) {
                Check.that(Double.isFinite(xyz[k * 3] + xyz[k * 3 + 1] + xyz[k * 3 + 2]), "every point is somewhere");
                if ((argb[k] >>> 24) > 24) {
                    out[1] = Math.min(out[1], xyz[k * 3 + 1]);
                    out[2] = Math.max(out[2], xyz[k * 3 + 1]);
                    out[3] = Math.min(out[3], xyz[k * 3 + 2]);
                    out[4] = Math.max(out[4], xyz[k * 3 + 2]);
                }
            }
        });
        return out;
    }

    /** Every effect whole at every age, from every side, big and small, near and far: before it begins, as it goes, and past its end. */
    static void whole() {
        for (int seed = 0; seed < 20; seed++) {
            int s = seed;
            double part = seed / 19.0;
            double pitch = Math.toRadians(seed * 9.0 - 86.0);
            double uy = Math.sin(pitch);
            double uz = Math.cos(pitch);
            for (double at = -1.0; at <= 76.0; at += 0.5) {
                double age = at;
                drawn(sink -> MeraArt.arm(sink, 0.4, -0.2, 0.3 + 3.0 * part, 0.4, -0.2 + 0.6 * uy, 0.3 + 3.0 * part + 0.6 * uz, part, part, age, s));
                drawn(sink -> MeraArt.arm(sink, 0.4, -0.2, 1.0, 0.4, -0.2, 1.0, 1.0, 1.0, age, s));
                drawn(sink -> MeraArt.fist(sink, 0.3, -0.2, 1.0 + 2.0 * age, 0, uy, uz, MeraMoves.fistSize(part), 2.0 * age, age, s));
                drawn(sink -> MeraArt.burst(sink, 0, -1.0, 1.0 + 20.0 * part, 0.6 + 7.0 * part, age, s));
                drawn(sink -> MeraArt.firefly(sink, 0.2, 0.1, 0.4 + 6.0 * part, uy * part, part, uz * part, age / 40.0, age, s));
                drawn(sink -> MeraArt.lance(sink, 0.2, 0, 1.0 + 9.0 * part, 0, uy, uz, 0.7 + 2.0 * part, s % 2 == 0, part, age, s));
                drawn(sink -> MeraArt.vanish(sink, 0, -1.6, 1.0 + 9.0 * part, age, s));
                drawn(sink -> MeraArt.streak(sink, 0, -0.5, 2.0, 60.0 * part * uz, 60.0 * part * uy, 2.0 + 9.0 * part, age, s));
                drawn(sink -> MeraArt.appear(sink, 0, -1.6, 9.0 * part, age, age, s));
                drawn(sink -> MeraArt.sun(sink, 0, 8.0 * uy, 8.0 * uz, MeraMoves.sunRadius(100.0 * part), age, s));
                drawn(sink -> MeraArt.nova(sink, 0, -1.0, 40.0 * part, 5.0 + 11.0 * part, age, s));
                drawn(sink -> MeraArt.hole(sink, 0, 0, 1.0 + 4.0 * part, 0, uy, -uz, 0.32, age, age, s));
            }
        }
    }

    /**
     * The fist drags no fire past the one who threw it, however little it has flown; fire left burning stands on the ground of each of its
     * places, and nowhere that has none.
     */
    static void reach() {
        for (double gone = 0.0; gone <= 12.0; gone += 0.5) {
            double g = gone;
            for (double size : new double[] {MeraMoves.fistSize(0.0), MeraMoves.fistSize(1.0)}) {
                double back = drawn(sink -> MeraArt.fist(sink, 0, 0, 5.0 + g, 0, 0, 1, size, g, 7.0, 4))[3];
                Check.that(back > 5.0 - 2.01 * size, "the fire off the fist ends short of who threw it: " + back + " after " + gone);
            }
        }
        double radius = 6.0;
        double[] heights = new double[MeraArt.fieldPlaces(radius)];
        java.util.Arrays.fill(heights, 2.0);
        double[] high = drawn(sink -> MeraArt.field(sink, 0, 0, 20, radius, 60, 200, 60, 5, heights));
        double[] level = drawn(sink -> MeraArt.field(sink, 0, 0, 20, radius, 60, 200, 60, 5, null));
        Check.that(high[0] > 0 && Math.abs(high[1] - level[1] - 2.0) < 1.0E-6, "it stands on the ground of its places: " + high[1] + " over " + level[1]);
        java.util.Arrays.fill(heights, Double.NaN);
        Check.that(drawn(sink -> MeraArt.field(sink, 0, 0, 20, radius, 60, 200, 60, 5, heights))[0] == 0, "and nowhere that has none");
        for (int k = 0; k < heights.length; k++) {
            Check.that(MeraArt.fieldPlace(5, k, radius)[1] <= radius, "every place within it");
        }
    }

    /**
     * One fire for the whole mod: Black Leg's, torn puffs in its bands. A flame is never a ribbon or a tube: the fruit's art and the tongues
     * other fruits borrow are made of FireMesh's puffs, and draw nothing across the eye themselves.
     */
    static void oneFire() throws Exception {
        String art = Files.readString(SRC.resolve("mera/MeraArt.java"));
        String flame = Files.readString(SRC.resolve("mera/FlameArt.java"));
        Check.that(art.contains("FireMesh.puff(") && art.contains("LegFire.flames(") && !art.contains("FlameArt"), "Ace's fire is Black Leg's");
        Check.that(flame.contains("FireMesh.puff(") && !flame.contains("FireMesh.quad(") && !flame.contains("PATH") && !flame.contains("band("),
            "what other fruits burn in is the same, never ribbons along a path");
    }

    /** The Conqueror's lightning out of every blast; the body of fire; no fire blocks; the client's wiring. */
    static void wiring() throws Exception {
        String moves = Files.readString(SRC.resolve("server/MeraMoves.java"));
        Check.that(moves.contains("UoMoves.explode(") && moves.contains("ConquerorAura.exploded(") && moves.contains("ConquerorAura.mixed("),
            "the Conqueror's lightning with every move, out of every explosion");
        Check.that(moves.contains("DamageTypeTags.f_268745_") && moves.contains("DamageTypes.f_268546_"), "fire cannot hurt the body of fire; lava can");
        Check.that(moves.contains("m_21205_().m_41619_()"), "only a bare-handed blow is burned by the body of fire");
        Check.that(moves.contains("m_20069_()"), "water puts the lances in a body out");
        Check.that(!moves.contains("Blocks.f_50083_") && !moves.contains("m_7731_("), "no fire block is ever set: the fire is drawn");
        Check.that(moves.contains("ClashFlights.open("), "the fist of fire clashes as every flying blow");
        Check.that(moves.contains("now - s.fistSince >= (s.fistLet ? FIST_LEAST : FIST_CHARGE)") && moves.contains("s.fistLet = true;"),
            "the fist goes when Z is let go, or on its own at its full");
        Check.that(moves.indexOf("if (light(player, now))") < moves.indexOf("ready(player, MeraKit.FIREFLIES)") && moves.contains("if (light(player, now))"),
            "X again lights the fireflies, whether or not the next ones are ready");
        Check.that(moves.indexOf("if (blow(player, now))") < moves.indexOf("ready(player, MeraKit.FLAMING_LANCES)") && moves.contains("if (blow(player, now))"),
            "V again sets the lances off");
        Check.that(moves.contains("return; // nothing burns under water"), "no fire left burning under water");
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.contains("m.kind() >= 800 && m.kind() < 830") && uo.indexOf("MeraFx.accept") < uo.indexOf("ConquerorSparksClient.accept"),
            "the fruit's messages reach its client before the Conqueror's catch-all");
        String hand = Files.readString(SRC.resolve("client/HandPass.java"));
        Check.that(hand.contains("MeraFx.handWanted(id)") && hand.contains("MeraFx.handPass(SINK, id, partial)"),
            "the arm of fire on the game's own first-person arm");
        Check.that(com.hexhaki.piece.client.PieceHooks.fruitClip("mera_fist"), "its clips on the fruit's layer");
        String fx = Files.readString(SRC.resolve("client/mera/MeraFx.java"));
        Check.that(fx.contains("ClientKits.KITS.put(Fruit.MERA"), "its client kit");
        Check.that(fx.contains("scattered(at, a)") && fx.contains("ground(at, m.size(), m.id())"), "the fireflies hang short of a wall, the fire lies on the ground");
        Check.that(!fx.contains("impactLines") && !moves.contains("impactLines"), "no black impact lines");
    }
}
