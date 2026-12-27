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

import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.mind.Shield;
import com.hexhaki.piece.mind.Shield.In;
import com.hexhaki.piece.mind.Shield.Stage;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.npc.SeaTalk.Temper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The men of the town stand between a danger and the women and the children (mind/Shield, server/Shields): who dares, whom he covers, where he
 * stands as they run and as it comes on, when he lets go; and those behind him stay there instead of cowering.
 */
public final class ShieldTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final List<Temper> TOWN = List.of(Temper.KIND, Temper.TIMID, Temper.GRUFF, Temper.CHATTY, Temper.SHREWD);

    public static void main(String[] args) throws Exception {
        dares();
        chooses();
        runs();
        circles();
        corner();
        ends();
        backed();
        wired();
        Check.done("ShieldTests");
    }

    private static int brave(Temper temper, double danger, boolean child) {
        int n = 0;
        for (int seed = 0; seed < 1000; seed++) {
            n += Shield.dares(temper, seed * 7919 + 13, danger, child) ? 1 : 0;
        }
        return n;
    }

    /** Every man stands up to a thug, for a child to far more; nearly nobody to one of the sea's legends. */
    private static void dares() {
        double thug = Danger.fighter(0, 1.0, false, 1.0);
        for (Temper temper : TOWN) {
            Check.that(brave(temper, thug, false) > 900, temper + " stands up to a thug: " + brave(temper, thug, false));
            Check.that(brave(temper, thug, true) == 1000, temper + " always does for a child");
            Check.that(brave(temper, 40.0, true) >= brave(temper, 40.0, false), "for a child he dares more");
            Check.that(brave(temper, Danger.LEGEND, true) == 0, "nobody stands up to a legend");
            Check.that(Shield.dares(temper, 77, 20.0, false) == Shield.dares(temper, 77, 20.0, false), "as brave every time");
        }
        Check.that(brave(Temper.GRUFF, Danger.WARLORD, true) > 900 && brave(Temper.TIMID, Danger.WARLORD, true) == 0, "a gruff man even to a warlord, for a child");
    }

    private static void chooses() {
        Check.that(Shield.calls(true, 6, 6, 0) < Shield.calls(false, 6, 6, 0), "a child first");
        Check.that(Shield.calls(false, 6, 3, 0) < Shield.calls(false, 6, 9, 0), "whoever it is nearer to first");
        Check.that(Shield.calls(true, 4, 4, 1) > Shield.calls(false, 6, 6, 0), "each somebody of their own while there is somebody left");
    }

    /** Somebody runs from it over open ground, it after them, he starting well off: he gets between them and stays there. */
    private static void runs() {
        for (int place = 0; place < Shield.MOST; place++) {
            double[] who = {0, 0};
            double[] it = {-5, 0};
            double[] man = {3, 6};
            int between = 0;
            int late = 0;
            for (int t = 0; t < 400; t++) {
                double a = Math.sin(t / 60.0) * 0.8;
                who[0] += Math.cos(a) * 0.19;
                who[1] += Math.sin(a) * 0.19;
                step(it, who, 0.17);
                if (!Shield.covers(man[0], man[1], who[0], who[1], it[0], it[1], place)) {
                    step(man, Shield.spot(who[0], who[1], it[0], it[1], place), 0.24);
                }
                if (t > 100) {
                    late++;
                    between += angle(man, who, it) < 1.2 && dist(man, who) < 4.0 ? 1 : 0;
                }
            }
            Check.that(between > late * 0.97, "between them as they run, the " + place + ". of them: " + between + " of " + late);
        }
        for (double far = 0.4; far < 20.0; far += 0.2) {
            for (int place = 0; place < Shield.MOST; place++) {
                double[] spot = Shield.spot(0, 0, far, 0, place);
                Check.that(Math.hypot(spot[0], spot[1]) <= far * 0.5 + 1.0e-9, "never past halfway to it");
                Check.that(far < 4.0 || Shield.covers(spot[0], spot[1], 0, 0, far, 0, place), "where he is sent he is content");
            }
        }
        double[] first = Shield.spot(0, 0, 10, 0, 0);
        double[] second = Shield.spot(0, 0, 10, 0, 1);
        double[] third = Shield.spot(0, 0, 10, 0, 2);
        Check.that(dist(first, second) > 0.9 && dist(first, third) > 0.9 && dist(second, third) > 0.9, "side by side, not one in another");
    }

    /** It walks round them: he goes round with it, and does not jitter while it stands. */
    private static void circles() {
        double[] who = {0, 0};
        double[] man = {1.9, 0};
        int moved = 0;
        for (int t = 0; t < 600; t++) {
            double a = Math.min(300, t) * 0.02;
            double[] it = {Math.cos(a) * 7, Math.sin(a) * 7};
            if (!Shield.covers(man[0], man[1], who[0], who[1], it[0], it[1], 0)) {
                step(man, Shield.spot(who[0], who[1], it[0], it[1], 0), 0.24);
                moved += t > 320 ? 1 : 0;
            }
            Check.that(angle(man, who, it) < 0.75, "always between: " + angle(man, who, it) + " at " + t);
        }
        Check.that(moved == 0, "still while it stands still");
    }

    /** With nowhere to run they keep behind his back: neither creeps toward it nor away from the other. */
    private static void corner() {
        double[] it = {6, 0};
        double[] who = {0, 0.4};
        double[] man = {-2, 3};
        for (int t = 0; t < 200; t++) {
            if (!Shield.covers(man[0], man[1], who[0], who[1], it[0], it[1], 0)) {
                step(man, Shield.spot(who[0], who[1], it[0], it[1], 0), 0.24);
            }
            if (t > 40 && !Shield.kept(who[0], who[1], man[0], man[1], it[0], it[1])) {
                step(who, Shield.behind(man[0], man[1], it[0], it[1], 0), 0.2);
            }
        }
        double[] a = man.clone();
        double[] b = who.clone();
        for (int t = 0; t < 200; t++) {
            Check.that(Shield.covers(man[0], man[1], who[0], who[1], it[0], it[1], 0) && Shield.kept(who[0], who[1], man[0], man[1], it[0], it[1]), "both at rest");
        }
        Check.that(dist(a, man) == 0 && dist(b, who) == 0 && dist(man, who) > 0.7, "nobody inside the other: " + dist(man, who));
        Check.that(dist(man, it) < dist(who, it), "he is the nearer one to it");
    }

    private static void ends() {
        Shield it = new Shield(0);
        for (int now = 0; now <= 2300; now += 5) {
            Check.that(it.step(new In(now, 5.0, now % 100 == 0, 1.0, true, now > 200)) == (now > 200 ? Stage.DOOR : Stage.HOLD), "he holds: " + now);
        }
        Check.that(it.step(new In(2500, 5.0, true, 1.0, true, true)) == Stage.OVER, "no man stands for ever");
        Check.that(new Shield(0).step(new In(5, Fright.GONE, false, 1.0, true, false)) == Stage.OVER, "it is gone");
        Check.that(new Shield(0).step(new In(5, 4.0, true, 0.2, true, false)) == Stage.BROKEN, "he can no more");
        Shield alone = new Shield(0);
        Check.that(alone.step(new In(20, 4.0, true, 1.0, false, false)).stands() && alone.step(new In(60, 4.0, true, 1.0, false, false)) == Stage.OVER, "nobody left to cover");
        Check.that(alone.step(new In(65, 4.0, true, 1.0, true, false)) == Stage.OVER, "over is over");
        Check.that(Shield.WHOLE > Shield.BROKE + 0.1, "one who broke does not begin again at once");
    }

    /** One behind a man's back neither runs on nor cowers; the word that it is over brings them out; when it is gone they do not stay for ever. */
    private static void backed() {
        Fright fright = new Fright(Nature.of(Temper.TIMID), 5);
        fright.alarm(Fright.BLOWS, 3.0, false, 0);
        for (int now = 5; now < 1000; now += 5) {
            Check.that(fright.step(new Fright.In(now, 3.0, true, true, true, Fright.Place.BACKED)) == Fright.Stage.RUN, "behind him they stay on their feet");
        }
        fright.safe(1000, 25);
        Check.that(fright.stage() == Fright.Stage.OUT, "it is over");
        Fright cowers = new Fright(Nature.of(Temper.TIMID), 5);
        cowers.alarm(Fright.BLOWS, 2.0, false, 0);
        Check.that(cowers.step(new Fright.In(5, 2.0, true, true, true, Fright.Place.NONE)) == Fright.Stage.COWER, "cornered and alone they cower");
        Check.that(cowers.step(new Fright.In(10, 2.0, true, true, true, Fright.Place.BACKED)) == Fright.Stage.RUN, "a man before them, they get up");
        Fright left = new Fright(Nature.of(Temper.KIND), 5);
        left.alarm(Fright.BLOWS, 3.0, false, 0);
        boolean calm = false;
        for (int now = 5; now < 3000 && !calm; now += 5) {
            calm = left.step(new Fright.In(now, Fright.GONE, false, false, true, Fright.Place.BACKED)) == Fright.Stage.CALM;
        }
        Check.that(calm, "it is gone: they are themselves again");
        Fright hides = new Fright(Nature.of(Temper.SHY), 5);
        hides.alarm(Fright.DEATH, 12.0, false, 0);
        int now = 5;
        while (hides.stage() != Fright.Stage.HIDE) {
            hides.step(new Fright.In(now += 5, 30.0, false, false, false, Fright.Place.THERE));
        }
        hides.safe(now, 25);
        int came = now;
        while (hides.stage() != Fright.Stage.OUT && now < came + 400) {
            hides.step(new Fright.In(now += 5, Fright.GONE, false, false, false, Fright.Place.DOOR));
        }
        Check.that(hides.stage() == Fright.Stage.OUT && now - came < 160, "called out of the house: " + (now - came));
    }

    private static void wired() throws Exception {
        String shields = Files.readString(SRC.resolve("server/Shields.java"));
        String fear = Files.readString(SRC.resolve("server/Fear.java"));
        Check.that(shields.contains("Minds.take(MindBudget.Cost.PATH, now)") && shields.contains("Minds.take(MindBudget.Cost.PLACE, now)") && shields.contains("Minds.sees(")
            && fear.contains("may && !Minds.take(MindBudget.Cost.PLACE, now)"), "every search out of the purse all share");
        Check.that(shields.contains("!man.female()") && shields.contains("Minds.own(one, this.from)"), "men; nobody shielded from their own player");
        Check.that(Files.readString(SRC.resolve("npc/Civilian.java")).contains("if (this.fear().stands(attacker)) {"), "a blow does not send him running");
        Check.that(fear.contains("this.pose(this.man() ? Gesture.FISTS : Gesture.COWER, now)") && fear.contains("this.flails = !this.man()"), "no man on his knees or flailing");
        for (String event : List.of("shield", "safe")) {
            Check.that(List.of(SeaLines.TOWN_EVENTS).contains(event), "there are words for it: " + event);
        }
    }

    private static void step(double[] who, double[] to, double by) {
        double off = dist(who, to);
        if (off > 1.0e-9) {
            who[0] += (to[0] - who[0]) / off * Math.min(by, off);
            who[1] += (to[1] - who[1]) / off * Math.min(by, off);
        }
    }

    private static double dist(double[] a, double[] b) {
        return Math.hypot(a[0] - b[0], a[1] - b[1]);
    }

    /** How far {@code man} is off the straight way from {@code who} to {@code it} (radians). */
    private static double angle(double[] man, double[] who, double[] it) {
        return Math.abs(Math.IEEEremainder(Math.atan2(man[1] - who[1], man[0] - who[0]) - Math.atan2(it[1] - who[1], it[0] - who[0]), Math.PI * 2.0));
    }
}
