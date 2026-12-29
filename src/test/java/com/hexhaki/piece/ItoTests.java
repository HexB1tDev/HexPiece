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
import com.hexhaki.piece.ito.ItoArt;
import com.hexhaki.piece.ito.ItoAwaken;
import com.hexhaki.piece.ito.ItoSounds;
import com.hexhaki.piece.ito.Loom;
import com.hexhaki.piece.ito.Silk;
import com.hexhaki.piece.server.ItoKit;
import com.hexhaki.piece.server.ItoMoves;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * The Ito Ito no Mi: its clips stand upright and are its own; a sound for each thing the strings do, every one played, one to a blow;
 * everything drawn is finite, light and gone when over; Goshikito cuts what its strings come down on and nothing behind a wall; Overheat
 * grows with its hold and kicks its user on top of the way they go; what Parasite and the web hold is let go, flung or thrown on again.
 */
public final class ItoTests {
    private ItoTests() {
    }

    static int quads;
    static double reach;
    static final FireMesh.Sink COUNTED = (xyz, argb) -> {
        quads++;
        for (double v : xyz) {
            if (Double.isNaN(v) || Double.isInfinite(v) || Math.abs(v) > 500.0) {
                throw new AssertionError("a corner at " + v);
            }
            reach = Math.max(reach, Math.abs(v));
        }
    };

    public static void main(String[] args) throws Exception {
        Clips.upright("ito_slash", 2);
        for (String clip : new String[] {"shot", "burst", "goshiki", "heat", "parasite", "fling", "web", "cage", "knight", "breaker", "sixteen"}) {
            Clips.upright("ito_" + clip, 1);
        }
        sounds();
        light();
        five();
        breaker();
        sixteen();
        left();
        moves();
        Check.done("ItoTests");
    }

    static String read(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/").resolve(name));
    }

    /** The body of the first method that begins with {@code from}. */
    static String method(String text, String from) {
        int a = text.indexOf(from);
        Check.that(a >= 0, "there is " + from);
        return text.substring(a, text.indexOf("\n    }\n", a));
    }

    static void sounds() throws Exception {
        String moves = read("server/ItoMoves.java");
        int names = 0;
        for (Field field : ItoSounds.class.getFields()) {
            if (field.getType() == String.class) {
                names++;
                Object event = field.get(null);
                Check.that(Arrays.stream(ItoSounds.EVENTS).anyMatch(e -> e[0].equals(event) && e.length > 1), field.getName() + " has clips");
                Check.that(moves.contains("ItoSounds." + field.getName() + ",") || moves.contains("ItoSounds." + field.getName() + ";"), field.getName() + " is played");
            }
        }
        Check.that(names == ItoSounds.EVENTS.length, "every sound named: " + names);
        // a blow with a sound of its own says so where it cuts, so that no crowd cut at once adds its slices to it
        for (String move : new String[] {"static void rake(", "public static void knightBurst(", "static void cageShut(", "static void bind("}) {
            String body = method(moves, move);
            Check.that(body.contains("cut(") && body.replaceAll("\\s+", " ").contains(", false);"), move + " one sound to the blow");
        }
        Check.that(moves.split("ItoSounds\\.BLAST", -1).length == 2, "one explosion");
        Check.that(read("client/ito/ItoFx.java").contains("OwnerSounds.ITO_CHARGE") && read("client/ito/ItoFx.java").contains("OwnerSounds.ITO_CAGE_CHARGE"), "the charges keep their own sounds");
    }

    static int drawn(Runnable drawing) {
        quads = 0;
        reach = 0.0;
        drawing.run();
        return quads;
    }

    /** Heavier than {@code most} or never seen: a fault; and nothing is left of it at {@code to}, plain or coated. */
    static void light(String name, int most, double to, boolean ends, java.util.function.BiConsumer<Double, Boolean> at) {
        int heaviest = 0;
        for (double age = 0.0; age <= to; age += 0.5) {
            double a = age;
            heaviest = Math.max(heaviest, Math.max(drawn(() -> at.accept(a, false)), drawn(() -> at.accept(a, true))));
        }
        Check.that(heaviest > 20 && heaviest <= most, name + ": " + heaviest + " pieces at the most (of " + most + ")");
        if (ends) {
            Check.that(drawn(() -> at.accept(to + 0.6, false)) + drawn(() -> at.accept(-1.0, true)) == 0, name + ": gone when over, nothing before it begins");
        }
    }

    static void light() {
        FireMesh.quality = 1.0;
        double[] to = {0, 0.2, 5, 0.3, -0.3, 5, -0.3, -0.3, 5, 0.15, -1.4, 5, -0.15, -1.4, 5};
        double[] far = {22, 21, 22, 3, 22};
        light("String Slash", 1500, Silk.CLAW_LIFE, true, (a, c) -> Silk.claw(COUNTED, 0, -0.4, 0.2, 0, 0, 1, ItoMoves.SLASH_REACH, 1, a, c, 3));
        light("a strike", 700, Silk.STRIKE_LIFE, true, (a, c) -> Silk.strike(COUNTED, 0, 0, 5, 0, 0, 1, 1.2, 3, a, c, 3));
        light("a string bullet", 700, 16, false, (a, c) -> Silk.bullet(COUNTED, 0, 0, 4, 0, 0, 1, a, c, 3));
        light("a shot leaving the finger", 500, 6, true, (a, c) -> Silk.leave(COUNTED, 0.2, -0.2, 1.5, 0, 0, 1, 1.0, a, c, 3));
        light("Goshikito", 2500, Silk.FIVE_LIFE, true, (a, c) -> Silk.five(COUNTED, -0.4, -0.3, 0.8, 0, 0, 1, far, a, c, 3));
        light("Goshikito's cuts", 700, Silk.STRIKE_LIFE, true, (a, c) -> Silk.fiveCuts(COUNTED, 0, 0, 5, 0, 0, 1, 1.0, a, c, 3));
        light("Overheat winding", 3500, 96, false, (a, c) -> Silk.wind(COUNTED, -0.4, -0.3, 3, 0, 0, 1, ItoMoves.heatCharge(a), a, c, 3, 1.0));
        light("Overheat's whip", 6500, 8 + Silk.WHIP_LEFT, true, (a, c) -> Silk.whip(COUNTED, -0.4, -0.3, 0.8, 0, 0, 1, 40, 1.0, a, 8, c, 3, false));
        light("Overheat's explosion", 8000, Silk.BLAZE_LIFE, true, (a, c) -> Silk.blaze(COUNTED, 0, 0, 12, 7.6, a, c, 3));
        light("Parasite", 1500, 100, false, (a, c) -> Silk.puppet(COUNTED, -0.4, -0.4, 0.5, to, a, 0.0, c, 3));
        Check.that(drawn(() -> Silk.puppet(COUNTED, -0.4, -0.4, 0.5, to, 50, 1.0, false, 3)) == 0, "the threads gone once parted");
        light("Spider's Web", 1800, 120, true, (a, c) -> Silk.web(COUNTED, 0, -0.5, 2.6, 0, 0, 1, ItoMoves.WEB_RADIUS, a, 120, a - 30, 0.0, c, 1.0, 3));
        light("wrapped in the web", 800, 48, true, (a, c) -> Silk.bound(COUNTED, 0, -1.6, 5, 1.8, 0.45, a, 40, c, 3));
        light("a knight woven", 2000, Silk.WEAVING, true, (a, c) -> Silk.weaving(COUNTED, 1.4, -1.6, 2, 1.8, a, c, 3));
        light("a knight's threads", 400, 40, false, (a, c) -> Silk.threads(COUNTED, 1.4, -1.6, 2, 1.8, a, c, 3));
        light("a burst of strings", 2500, Silk.BURST_LIFE, true, (a, c) -> Silk.burst(COUNTED, 0, 0, 6, 7.0, a, c, 3));
        light("the Birdcage's stream", 1700, 96, false, (a, c) -> Silk.pour(COUNTED, -0.4, 0.7, 0.1, 0, ItoMoves.cageSize(a) - 1.6, 0, ItoMoves.cageSize(a), a, c, 3));
        light("the breaker", 9500, ItoAwaken.BREAKER_LIFE, true, (a, c) -> Loom.breaker(COUNTED, 0, -1.6, 0, 0, 0, 12, ItoAwaken.BREAKER_RADIUS, a, c, 3));
        light("a lance waiting", 260, ItoAwaken.WOVEN, false, (a, c) -> Loom.lance(COUNTED, 2, 1, 3, 0, 0, 1, ItoAwaken.LENGTH, ItoAwaken.wound(3, a), a, 1.0, 1.0, 3));
        light("a lance thrown", 700, 12, false, (a, c) -> Loom.thrown(COUNTED, 2, 1, 1, 0, 0, 12, ItoAwaken.LENGTH, a, 3, 1.0, 3));
        // held longer, more of it, full in a second and a half
        Check.that(ItoMoves.heatCharge(0) < ItoMoves.heatCharge(12) && ItoMoves.heatCharge(12) < ItoMoves.heatCharge(25) && ItoMoves.heatCharge(ItoMoves.HEAT_FULL) == 1.0
            && ItoMoves.HEAT_FULL <= 30, "Overheat grows with its hold, full in a second and a half");
    }

    /** Goshikito: whom its strings come down on, and that they stop where something stands in their way. */
    static void five() throws Exception {
        Check.that(Silk.FIVE_DOWN == ItoMoves.GOSHIKI_RAKE, "the strings are seen to land on the tick they cut");
        Method raked = new Method();
        Check.that(raked.at(8, 0, 0) && raked.at(21, 2.5, 0) && raked.at(1, 0.9, 0), "ahead of the hand, the wider the further");
        Check.that(!raked.at(1, 2.6, 0) && !raked.at(8, 4.5, 0) && !raked.at(24, 0, 0) && !raked.at(-1, 0, 0), "not beside it, past its end or behind");
        Check.that(raked.at(8, 0, 3.5) && !raked.at(8, 0, 5) && raked.at(8, 0, -2) && !raked.at(8, 0, -3.5), "from above: further over the way than under it");
        String rake = method(read("server/ItoMoves.java"), "static void rake(");
        Check.that(rake.contains("Hulls.clip(level, from, middle, player)") && !rake.contains("ground("), "nobody is cut through a wall; it needs no ground");
        // a string with something in its way ends there
        double[] near = {4, 4, 4, 4, 4};
        drawn(() -> Silk.five(COUNTED, 0, 0, 0, 0, 0, 1, near, Silk.FIVE_DOWN, false, 3));
        Check.that(reach < 6.0, "no string through what stands in its way: " + reach);
    }

    private static final class Method {
        private final java.lang.reflect.Method raked;

        Method() throws Exception {
            this.raked = ItoMoves.class.getDeclaredMethod("raked", double.class, double.class, double.class, double.class, double.class);
            this.raked.setAccessible(true);
        }

        /** Somebody a man's size, there. */
        boolean at(double along, double across, double over) throws Exception {
            return (boolean) this.raked.invoke(null, along, across, over, 0.3, 0.9);
        }
    }

    /** The Awakening's breaker: rooted at both sides, clear of its user, closing over them, down on its tick, and gone. */
    static void breaker() throws Exception {
        double[] p = new double[3];
        double[] q = new double[3];
        for (double far : new double[] {ItoAwaken.BREAKER_LEAST, 11.0, ItoAwaken.BREAKER_REACH}) {
            for (int k = 0; k < ItoAwaken.CORDS; k++) {
                ItoAwaken.breaker(k, 0.0, 0, 1, far, 0.0, ItoAwaken.BREAKER_RADIUS, p);
                Check.that(Math.abs(p[0]) >= 2.4 && p[1] < 0.0, "it tears out of the ground beside its user: " + p[0]);
                ItoAwaken.breaker(k, 1.0, 0, 1, far, 0.0, ItoAwaken.BREAKER_RADIUS, q);
                Check.that(Math.abs(q[2] - far) < 1.0E-9 && Math.abs(q[1]) < 1.0E-9 && Math.abs(q[0]) < ItoAwaken.BREAKER_RADIUS * 0.5, "and comes down on the spot: " + q[2]);
                for (double s = 0.0; s <= 1.0; s += 0.05) {
                    ItoAwaken.breaker(k, s, 0, 1, far, 0.0, ItoAwaken.BREAKER_RADIUS, p);
                    Check.that(Math.hypot(p[0], p[2]) > 1.6 || p[1] > 3.2, "never through its user or their view: " + p[0] + " " + p[1] + " " + p[2]);
                }
            }
        }
        Check.that(ItoAwaken.head(0) == 0.0 && ItoAwaken.head(ItoAwaken.REARS) < 0.6 && ItoAwaken.head(ItoAwaken.CRASH) == 1.0, "it hangs over them, then falls");
        Check.that(ItoAwaken.tail(ItoAwaken.CRASH) == 0.0 && ItoAwaken.tail(ItoAwaken.POURED) == 1.0, "and is poured after its head");
        Check.that(ItoAwaken.breakerDamage(0) == ItoAwaken.BREAKER_DAMAGE && ItoAwaken.breakerDamage(ItoAwaken.BREAKER_RADIUS) == ItoAwaken.BREAKER_EDGE, "hardest at its heart");
    }

    /** The sixteen: eight to a side, apart from each other and clear of their user, each thrown once, all standing before they let go. */
    static void sixteen() throws Exception {
        double[][] seats = new double[ItoAwaken.LANCES][3];
        int[] at = new int[ItoAwaken.BREAKS + 1];
        for (int k = 0; k < ItoAwaken.LANCES; k++) {
            ItoAwaken.seat(k, 0, 1, seats[k]);
            Check.that(Math.abs(seats[k][0]) > 0.7 && seats[k][1] > 0.6 && (seats[k][0] < 0.0) == (k % 2 == 0), "beside its user, off the ground: " + seats[k][0] + " " + seats[k][1]);
            for (int j = 0; j < k; j++) {
                Check.that(Math.hypot(seats[k][0] - seats[j][0], seats[k][1] - seats[j][1]) > 0.4, "no lance in another: " + k + " " + j);
            }
            Check.that(ItoAwaken.wound(k, ItoAwaken.leaves(k)) > 0.99 && ItoAwaken.wound(k, 0) == 0.0, "whole before it is thrown");
            at[ItoAwaken.leaves(k)]++;
            Check.that(ItoAwaken.leaves(k) + ItoAwaken.flight(ItoAwaken.RANGE) <= ItoAwaken.BREAKS + 1, "it has landed when they let go: " + ItoAwaken.leaves(k));
        }
        Check.that(Arrays.stream(at).allMatch(n -> n == 0 || n == 2) && Arrays.stream(at).sum() == ItoAwaken.LANCES, "two at a time");
        float most = ItoAwaken.THROWS * ItoAwaken.PAIR_DAMAGE + ItoAwaken.LANCES * ItoAwaken.BREAK_DAMAGE;
        Check.that(most > ItoAwaken.BREAKER_DAMAGE && most <= 30.0F && ItoAwaken.SIXTEEN_COOL > ItoAwaken.BREAKER_COOL, "worth its longer rest, no more: " + most);
        com.hexhaki.piece.progress.MoveBook.Line line = com.hexhaki.piece.progress.MoveBook.line("ito_awaken");
        Check.that(line.most() == ItoAwaken.SIXTEEN_COOL && line.seconds() * 20.0 == ItoAwaken.SIXTEEN_COOL, "the book has its rest");
    }

    /** Whatever ends the Awakening (the fruit taken out, the powers off, a death, another world), none of its string stays behind. */
    static void left() throws Exception {
        String server = read("server/ItoMoves.java");
        String forget = method(server, "static void forget(");
        for (String end : new String[] {"release(player, s);", "webEnd(player, s);", "skyEnd(player, s);", "cageEnd(player, s);", "s.sixteen.off();"}) {
            Check.that(forget.contains(end) && forget.indexOf(end) < forget.indexOf("STATES.remove("), "a fruit gone ends what it holds: " + end);
        }
        Check.that(method(server, "static void breaker(").contains("if (STATES.get(player.m_20148_()) == s) {"), "a breaker without its fruit strikes nobody");
        Check.that(server.contains("if (!user.m_6084_() || user.m_9236_() != level || STATES.get(user.m_20148_()) != state) {"), "nor do the lances");
        String client = read("client/ito/ItoFx.java");
        Check.that(client.contains("clock - l.born > com.hexhaki.piece.ito.ItoAwaken.BREAKS + LET_GO + 1") && client.contains("clock - b.born > com.hexhaki.piece.ito.ItoAwaken.BREAKER_LIFE + 1"),
            "every client drops them by its own clock, told of their end or not");
    }

    static void moves() throws Exception {
        String moves = read("server/ItoMoves.java");
        String fire = method(moves, "static void heatFire(");
        Check.that(fire.contains("HEAT_KICK") && fire.contains("Vec3 v = s.going;") && !fire.contains("player.m_20184_()") && fire.contains("Impact.quake(level, from")
            && fire.contains("lightning(player, from)"), "the release kicks its user on top of the way they go, shakes the ground, the Conqueror's lightning out of the palm");
        String press = method(moves, "static void press(");
        Check.that(press.contains("fling(player, s);") && press.contains("webThrow(player, s);") && press.contains("knightBurst(player, s.knight);")
            && press.contains("cageClose(player, s);"), "the second presses");
        String thrown = method(moves, "static void webThrow(");
        Check.that(thrown.contains("Borrowed.weightBack(shot)") && thrown.contains("m_5602_(player)"), "the shots it caught fall again and are its thrower's");
        Check.that(method(moves, "static void bind(").contains("BossGuard.immovable(body)"), "a boss is never held in the web");
        Check.that(method(moves, "public static void knightTick(").contains("Silk.WEAVING"), "a knight stands still while it is woven");
        Check.that(read("client/ito/KnightRenderer.java").contains("Silk.WOVEN"), "and is seen once the threads have closed");
        for (String clip : new String[] {"hie_", "pika_", "magu_"}) {
            Check.that(!moves.contains("animate(player, \"" + clip), "no clip of another fruit's: " + clip);
        }
        for (String file : new String[] {"ito/ItoArt.java", "ito/Silk.java", "ito/ItoAwaken.java", "ito/Loom.java", "ito/ItoSounds.java", "ito/StringKnight.java", "server/ItoMoves.java",
            "server/ItoKit.java", "client/ito/ItoFx.java", "client/ito/KnightRenderer.java"}) {
            Check.that(!read(file).contains("the owner"), file + ": design notes only");
        }
        for (com.hexhaki.fruit.FruitMove move : ItoKit.MOVES) {
            Check.that(!move.description().toLowerCase().contains("you"), move.name() + ": its text never addresses the player");
        }
        Check.that(ItoArt.CAGE_SPREAD > 0 && ItoMoves.CAGE_CLOSE == 600, "the Birdcage closes in half a minute");
        cage();
    }

    /** The Birdcage's strings push and do not cut; its blow is the burst at the end, and nobody shut in its middle is thrown to and fro. */
    static void cage() throws Exception {
        String moves = read("server/ItoMoves.java");
        String tick = moves.substring(moves.indexOf("static void cageTick("), moves.indexOf("static final double CAGE_TOUCH"));
        Check.that(!tick.contains("cut(player") && tick.contains("tight ? CAGE_BLEED_EVERY : 10"), "touching the cage hurts nobody; tight, it draws a little blood");
        Check.near(ItoMoves.cageBlow(0.0), ItoMoves.CAGE_DAMAGE, 1.0E-6, "the burst strikes in full at its middle");
        Check.near(ItoMoves.cageBlow(ItoMoves.CAGE_BURST), ItoMoves.CAGE_DAMAGE * 0.5, 1.0E-4, "and half as hard at its edge");
        Check.that(ItoMoves.cageBlow(ItoMoves.CAGE_BURST + 0.1) == 0.0F, "whoever stands further off is not struck");
        // half a minute's bleeding from the tight strings is far less than the burst
        double tight = 0.0;
        for (int t = 0; t < ItoMoves.CAGE_CLOSE; t += 2) {
            tight += ItoMoves.cageRadius(ItoMoves.CAGE_RADIUS, t, ItoMoves.CAGE_CLOSE) <= ItoMoves.CAGE_TIGHT ? 2.0 : 0.0;
        }
        Check.that(tight / 20.0 * 0.8 < ItoMoves.CAGE_DAMAGE * 0.35, "the strings draw far less than the burst (" + tight + " ticks tight)");
        // the last seconds, shut small: a body in it comes to rest at the middle
        double x = 1.1;
        double v = 0.4;
        for (int t = 0; t < 40; t++) {
            double dist = Math.abs(x);
            double[] s = dist < 1.0E-4 ? null : ItoMoves.cageShove(Math.signum(x), 0, 0, dist - ItoMoves.CAGE_SHUT, v, 0, 0, true, 0.02, dist);
            v = (s == null ? v : s[0]) * 0.6;
            x += v;
            Check.that(Math.abs(x) < 1.6, "shut in, it is not thrown out of the cage (" + x + " at " + t + ")");
        }
        Check.that(Math.abs(x) < 0.6, "it comes to rest near the middle (" + x + ")");
    }
}
