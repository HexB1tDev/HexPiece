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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.kuku.KukuArt;
import com.hexhaki.piece.kuku.KukuSounds;
import com.hexhaki.piece.server.KukuKit;
import com.hexhaki.piece.style.HandMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * The Kuku Kuku no Mi: a cook's four clips and eight sounds; the bites that add up to the meal; the flare that reaches what is in front and
 * nothing behind; what is never cooked; the dome that falls onto its tray, stands and is gone, every corner of it finite and all of it light
 * enough; the dishes that leap out and come home; what the server tells known to the client.
 */
public final class KukuTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final List<String> CLIPS = List.of("kuku_convert", "kuku_sweep", "kuku_meal", "kuku_feast");

    private KukuTests() {
    }

    public static void main(String[] args) throws Exception {
        clips();
        sounds();
        meal();
        flare();
        dishes();
        art();
        kinds();
        rules();
        Check.done("KukuTests");
    }

    static String read(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void clips() throws Exception {
        Clips.upright("kuku_", 4);
        String kit = read("server/KukuKit.java");
        for (String clip : CLIPS) {
            Check.that(kit.contains("Lesser.animate(player, \"" + clip + "\");"), clip + " is played");
            Check.that(HandMoves.moves(clip), "the first-person hand moves with " + clip);
        }
        String tool = Files.readString(Path.of("tools/kuku_anims.py"));
        Check.that(tool.contains("TOSS = " + KukuKit.TOSS + "\n") && tool.contains("BITES = (" + KukuKit.BITES[0] + ", " + KukuKit.BITES[1] + ", " + KukuKit.BITES[2] + ")\n")
            && tool.contains("LANDS = " + KukuArt.FALL + "\n") && tool.contains("OPENS = " + (KukuArt.FALL + KukuArt.SHUT) + "\n"), "the clips keep the server's time");
    }

    static void sounds() throws Exception {
        Check.that(KukuSounds.EVENTS.length == 8 && read("PieceSounds.java").contains("com.hexhaki.piece.kuku.KukuSounds.EVENTS"), "eight sounds, registered");
        String kit = read("server/KukuKit.java");
        for (String name : new String[] {"TOSS", "FLARE", "POP", "BITE", "GULP", "DROP", "DOME", "FEAST"}) {
            Check.that(kit.contains("KukuSounds." + name), "played: " + name);
        }
        Check.that(Arrays.stream(KukuSounds.EVENTS).allMatch(e -> e[0].startsWith("piece.kuku.") && e.length > 1), "each with clips of its own");
    }

    static void meal() {
        int whole = 0;
        for (int food : KukuKit.BITE_FOOD) {
            whole += food;
        }
        Check.that(whole == 8 && KukuKit.BITES.length == KukuKit.BITE_FOOD.length, "the bites add up to a steak's food");
        double last = 1.01;
        for (int tick : new int[] {5, 9, 14, 19}) {
            double left = KukuArt.left(tick, KukuKit.BITES);
            Check.that(left < last, "less of the dish after each bite (" + left + ")");
            last = left;
        }
        Check.near(last, 0.0, 1e-9, "nothing left after the last");
        for (int bite : KukuKit.BITES) {
            Check.near(KukuArt.bitten(bite, KukuKit.BITES), 1.0, 1e-9, "at the mouth for the bite at " + bite);
        }
        Check.near(KukuArt.bitten(0, KukuKit.BITES), 0.0, 1e-9, "away from it before");
    }

    static void flare() {
        double r = KukuKit.FLARE_REACH;
        Check.that(KukuKit.flared(0, 0, 3, 0, 0, 1, r), "what is ahead is in the flare");
        Check.that(KukuKit.flared(2, 0, 2, 0, 0, 1, r) && KukuKit.flared(-2, 0, 2, 0, 0, 1, r), "to either side as well");
        Check.that(!KukuKit.flared(0, 0, -3, 0, 0, 1, r) && !KukuKit.flared(3, 0, 0, 0, 0, 1, r), "not behind, not beside");
        Check.that(!KukuKit.flared(0, 0, r + 0.1, 0, 0, 1, r), "not past its reach");
        Check.that(KukuKit.flared(0, 0, -0.4, 0, 0, 1, r), "what is upon the cook already is");
        Check.that(KukuKit.FLARE_UNTIL + 1 <= KukuKit.CONVERT_REST && KukuKit.TOSS < KukuKit.CONVERT_REST, "over before the move has rested");
    }

    static void dishes() {
        double[] out = new double[4];
        double[] from = {1, 5, 2};
        double[] to = {1, 4, 1};
        double[] side = new double[4];
        for (int k = 0; k < 4; k++) {
            KukuArt.dish(from, to, 1, 0, k, 4, 0.0, out);
            Check.that(Math.abs(out[0] - from[0]) < 1e-9 && Math.abs(out[1] - from[1]) < 1e-9 && out[3] < 1e-9, "dish " + k + " out of the pan");
            KukuArt.dish(from, to, 1, 0, k, 4, 8.5, out);
            Check.that(out[1] > from[1] + 0.8 && out[3] > 0.99, "dish " + k + " leaps up, whole");
            side[k] = out[0];
            KukuArt.dish(from, to, 1, 0, k, 4, KukuArt.HOME, out);
            Check.that(Math.abs(out[0] - to[0]) < 1e-9 && Math.abs(out[1] - to[1]) < 1e-9 && Math.abs(out[2] - to[2]) < 1e-9 && out[3] < 1e-9, "dish " + k + " comes home");
        }
        for (int k = 1; k < 4; k++) {
            Check.that(side[k] - side[k - 1] > 0.4, "the dishes fan out, none on another");
        }
        KukuArt.dish(from, to, 1, 0, 0, 1, 8.5, out);
        Check.near(out[0], from[0], 1e-9, "one alone goes straight up");
    }

    /** What is drawn: counted, finite, near. */
    static final class Count implements FireMesh.Sink {
        int quads;
        double far;
        double high = -99;
        boolean broken;

        @Override
        public void quad(double[] xyz, int[] argb) {
            this.quads++;
            for (int k = 0; k < 4; k++) {
                double x = xyz[k * 3];
                double y = xyz[k * 3 + 1];
                double z = xyz[k * 3 + 2];
                this.broken |= !Double.isFinite(x + y + z);
                this.far = Math.max(this.far, Math.sqrt(x * x + y * y + (z - 6.0) * (z - 6.0)));
                this.high = Math.max(this.high, y);
            }
        }
    }

    static void art() {
        FireMesh.quality = 1.0;
        int most = 0;
        for (double age = 0.0; age < KukuArt.serving(); age += 0.5) {
            Count c = new Count();
            KukuArt.serve(c, 0, -1.6, 6, 0, 1, age, 5);
            Check.that(!c.broken, "the feast finite at " + age);
            Check.that(c.far < 14.0, "the feast near its table at " + age + " (" + c.far + ")");
            Check.that(age < 0.5 || age > KukuArt.serving() - 3 || c.quads > 40, "the feast drawn at " + age);
            most = Math.max(most, c.quads);
        }
        Check.that(most < 9000, "the feast light enough (" + most + ")");
        Count none = new Count();
        KukuArt.serve(none, 0, -1.6, 6, 0, 1, KukuArt.serving(), 5);
        KukuArt.serve(none, 0, -1.6, 6, 0, 1, -1, 5);
        KukuArt.pop(none, 0, 0, 6, 1, KukuArt.POP_LIFE, 5);
        KukuArt.flambe(none, 0, 0, 6, 1, KukuArt.FLAMBE_LIFE, 5);
        KukuArt.crumbs(none, 0, 0, 6, 0, 1, 12, 0xD9A05A, 5);
        KukuArt.sweep(none, 0, 0, 2, 0, 0, 1, KukuKit.FLARE_REACH, 7, KukuKit.FLARE_UNTIL + KukuArt.FLAMBE_LIFE, 5);
        Check.that(none.quads == 0, "nothing before it begins, nothing once it is over (" + none.quads + ")");
        // the dome comes down faster and faster, and stands on its tray when the server strikes
        double last = 99;
        double step = 0;
        for (int t = 1; t <= KukuArt.FALL; t++) {
            Count c = new Count();
            KukuArt.serve(c, 0, 0, 6, 0, 1, t, 5);
            Check.that(c.high < last && (t == 1 || last - c.high > step), "the dome falls, faster at " + t);
            step = t == 1 ? 0 : last - c.high;
            last = c.high;
        }
        Check.that(last < 2.0, "landed as the server strikes (" + last + ")");
        most = 0;
        for (double age = 0.0; age < 24.0; age += 1.0) {
            Count c = new Count();
            KukuArt.sweep(c, 0, -0.35, 0, 0, 0, 1, KukuKit.FLARE_REACH, 7, age, 5);
            Check.that(!c.broken, "the swept flare finite at " + age);
            most = Math.max(most, c.quads);
        }
        Check.that(most > 200 && most < 9000, "the swept flare drawn, and light enough (" + most + ")");
        for (double age = 0.0; age < KukuArt.POP_LIFE; age++) {
            Count c = new Count();
            KukuArt.pop(c, 0, 0, 6, 0.8, age, 5);
            KukuArt.flambe(c, 0, 0, 6, 0.5, age, 5);
            KukuArt.crumbs(c, 0, 0, 6, 0, 1, age, 0xD9A05A, 5);
            Check.that(!c.broken && c.quads > 0 && c.quads < 4000, "a small thing drawn at " + age + " (" + c.quads + ")");
        }
    }

    static void kinds() throws Exception {
        int[] kinds = {KukuKit.COOK_FX, KukuKit.SWEEP_FX, KukuKit.DISH_FX, KukuKit.MEAL_FX, KukuKit.FEAST_FX, KukuKit.POP_FX};
        Check.that(Arrays.stream(kinds).distinct().count() == kinds.length && Arrays.stream(kinds).allMatch(k -> k >= 493 && k <= 499), "kinds of their own among the lesser fruits'");
        String route = read("client/lesser/LesserFx.java");
        String fx = read("client/kuku/KukuFx.java");
        Check.that(route.contains("KukuFx.accept(m)"), "handed on by the lesser fruits' messages");
        for (String name : new String[] {"COOK_FX", "SWEEP_FX", "DISH_FX", "MEAL_FX", "FEAST_FX", "POP_FX"}) {
            Check.that(route.contains("KukuKit." + name) && fx.contains("KukuKit." + name + " ->"), name + " known to the client");
        }
        Check.that(read("client/npc/StylePoser.java").contains("n.startsWith(\"kuku_\") ? KukuPoses.of(n)") && com.hexhaki.piece.style.ClipLayers.fruit("kuku_cook"),
            "its clips on the fruits' layer, the hand found in them");
    }

    static void rules() throws Exception {
        String kit = read("server/KukuKit.java");
        Check.that(KukuKit.KEPT.containsAll(List.of("minecraft:trident", "minecraft:fishing_bobber", "minecraft:ender_pearl")), "what comes back to its thrower is not cooked");
        Check.that(kit.contains("stack.m_41619_() || stack.m_41782_()"), "a packed box and a named thing are not cooked");
        int toss = kit.indexOf("private static void toss(");
        Check.that(toss > 0 && kit.indexOf("held.m_41774_(n);") > toss, "nothing is taken from the hand before the pan is tossed");
        Check.that(kit.contains("ConquerorAura.exploded(player, level, c.table"), "the Conqueror's lightning thrown out of the burst");
        Check.that(kit.contains("c.level != player.m_9236_()"), "no feast in another world");
        Check.that(KukuKit.DOME_DAMAGE + KukuKit.STEAM_DAMAGE <= 10 && KukuKit.FLARE_DAMAGE <= 5, "its blows below the great fruits'");
        String lesser = read("server/Lesser.java");
        Check.that(kit.contains("Lesser.keep(player, ability);") && kit.contains("Lesser.tick(player, this);") && lesser.contains("kit.action(player, 0, ability, 0);"),
            "a key pressed just before a move ends is kept");
        for (com.hexhaki.fruit.FruitMove move : KukuKit.MOVES) {
            Check.that(move.description().length() <= 260 && !move.description().toLowerCase(java.util.Locale.ROOT).matches(".*\\byou(r)?\\b.*"), move.name() + ": a short, plain description");
        }
    }
}
