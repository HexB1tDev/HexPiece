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

import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;
import com.hexhaki.piece.legend.Crest;
import com.hexhaki.piece.legend.CrestArt;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.legend.MyLegend;
import com.hexhaki.piece.legend.Sway;
import com.hexhaki.piece.legend.TitleArt;
import com.hexhaki.piece.legend.Titles;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import com.hexhaki.piece.ui.LegendView;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.QuestsView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What there is to show for it all: the Dread's depths, the auras, the titles and the log's page for them. */
public final class LegendTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        depths();
        opening();
        auras();
        art();
        titles();
        page();
        crests();
        crestArt();
        sway();
        wiring();
        Check.done("LegendTests");
    }

    static void depths() {
        for (int d = 1; d <= Dread.DEEPEST; d++) {
            Check.that(Dread.health(d) > Dread.health(d - 1) && Dread.blow(d) > Dread.blow(d - 1) && Dread.hexes(d) > Dread.hexes(d - 1)
                && Dread.rest(100, d) < Dread.rest(100, d - 1) && Dread.xp(d, 700) > Dread.xp(d - 1, 700), "each depth harder and worth more: " + d);
            Check.that(Dread.fallStars(d) >= Dread.fallStars(d - 1) && Dread.warlordHealth(900, d) >= 20_000 && Dread.warlordBlow(20, d) >= 200, "the weakest stands with the strongest");
            Check.that(Dread.label(d).startsWith("Dread ") && Dread.title(d, "Lord").startsWith("DREAD ") && Dread.gets(d).size() >= 3 && Dread.gives(d).size() >= 3, "it reads as what it is");
        }
        Check.that(Dread.health(0) == 1.0 && Dread.blow(0) == 1.0 && Dread.rest(37, 0) == 37 && Dread.hexes(0) == 0 && Dread.xp(0, 700) == 0.0 && Dread.fallEvery(0) == 0
            && Dread.warlordHealth(900, 0) == 900 && Dread.warlordBlow(20, 0) == 20 && Dread.title(0, "Lord").equals("Lord") && Dread.label(0).isEmpty(),
            "no Dread: the foe as it always was");
        Check.that(Dread.fallEvery(1) == 0 && Dread.fallEvery(2) > 0, "stars from the second depth on");
        Check.that(Dread.clamp(-3) == 0 && Dread.clamp(99) == Dread.DEEPEST && Dread.health(99) == Dread.health(5), "whatever is asked, a depth there is");
        // the deepest blow of a star, worst case, against someone with every point: hurts, and no single one ends them
        double most = (20.0 + com.hexhaki.piece.progress.ProgressRules.health(100)) * com.hexhaki.piece.progress.ProgressRules.toughness(100);
        Check.that(Dread.fallBlow(5) < most / 6, "a star leaves someone with full Vitality standing: " + Dread.fallBlow(5) + " of " + most);
    }

    static void opening() {
        Check.that(Dread.all().size() == 7, "seven great foes");
        for (Dread.Foe foe : Dread.all()) {
            Check.that(Dread.place(foe.key()) == Dread.all().indexOf(foe) && QuestBook.get(foe.quest()) != null, foe.key() + ": its place, and the quest of its first fall");
        }
        Check.that(Dread.place("boss:nobody") == -1, "no one else");
        int[] none = new int[Dread.DEEPEST];
        Check.that(Dread.open(0x3F, none) == 0 && Dread.open(0x7F, none) == 1 && Dread.open(0xFF80, none) == 0, "open once all seven fell");
        int[] beaten = none;
        beaten = Dread.mark(beaten, 0, 1, 1);
        beaten = Dread.mark(beaten, 0, 1, 1);
        beaten = Dread.mark(beaten, 4, 1, 1);
        Check.that(Dread.open(0x7F, beaten) == 1, "two different ones are not three, however often");
        beaten = Dread.mark(beaten, 6, 1, 1);
        Check.that(Dread.open(0x7F, beaten) == 2 && Dread.open(0x3F, beaten) == 0, "three open the next");
        Check.that(Dread.at(Dread.mark(beaten, 2, 5, 2), 2) == 4 && Dread.at(Dread.mark(beaten, 2, 5, 2), 5) == 0, "one woken deeper by another counts at the deepest open");
        Check.that(Dread.at(Dread.mark(none, 2, 5, 0), 1) == 0 && Dread.at(Dread.mark(none, -1, 1, 1), 1) == 0, "nothing for whoever has not opened it, nor for another foe");
        Check.that(none[0] == 0, "marks are written on a copy");
        int[] all = {0x7F, 0x7F, 0x7F, 0x7F, 0x7F};
        Check.that(Dread.open(0x7F, all) == Dread.DEEPEST, "and no deeper than the deepest");
    }

    static void auras() {
        Set<String> keys = new HashSet<>();
        for (Aura a : Aura.values()) {
            Check.that(keys.add(a.key) && Aura.of(a.key) == a && !a.how().isEmpty() && !a.about.isEmpty(), a + ": its key, how it is won");
            Check.that(a.sold() == a.quest.isEmpty() && (a.sold() || QuestBook.get(a.quest) != null), a + ": a quest there is, or a price");
            Check.that(Aura.open(a.sold() ? List.of() : List.of(a.quest), a.sold() ? a.bit() : 0) == a.bit(), a + ": won alone, open alone");
            Check.that(a.sold() || Aura.open(List.of(), a.bit()) == 0, a + ": a won one cannot be bought");
        }
        Check.that(Aura.values().length <= 31 && Aura.of("") == null && Aura.of("nothing") == null, "a set fits a number");
        Check.that(Aura.spent(~0) == Aura.FROST.points + Aura.CONSTELLATION.points && Aura.spent(0) == 0, "the points in them");
    }

    /** Every aura and every depth's fire: finite, about the body, its shapes few enough, fewer far off, the same at the same time. */
    static void art() {
        for (Aura a : Aura.values()) {
            for (double t = 0.0; t < 30.0; t += 1.37) {
                double at = t;
                Shapes near = new Shapes(1.0);
                AuraArt.draw(near, a, 0, 0, 0, 1.8, t, t, 7, 1.0, 1.0, 1.0);
                Check.that(near.count > 0 && near.count <= 1300, a + ": " + near.count + " shapes");
                Check.that(near.finite && near.reach < 1.9 && near.low > -0.35 && near.high < 3.6, a + " at " + at + " stays about the body: " + near);
                Shapes far = new Shapes(1.0);
                AuraArt.draw(far, a, 0, 0, 0, 1.8, t, t, 7, 0.25, 1.0, 1.0);
                Check.that(far.count <= near.count && far.count <= 420, a + ": fewer far off: " + far.count);
                Shapes again = new Shapes(1.0);
                AuraArt.draw(again, a, 0, 0, 0, 1.8, t, t, 7, 1.0, 1.0, 1.0);
                Check.that(again.count == near.count && again.sum == near.sum, a + ": the time alone tells it");
            }
            Shapes unseen = new Shapes(1.0);
            AuraArt.draw(unseen, a, 0, 0, 0, 1.8, 0, 3, 7, 1.0, 0.0, 1.0);
            AuraArt.draw(unseen, a, 0, 0, 0, 1.8, 0, 3, 7, 1.0, 1.0, 0.0);
            Check.that(unseen.count == 0, a + ": nothing drawn when it cannot be seen, nor when it has not come yet");
            for (double yaw = 0.0; yaw < 6.2; yaw += 0.7) { // behind the back, whichever way they face: no quad's middle before it
                double[] most = {-9.0};
                double bx = Math.sin(yaw);
                double bz = -Math.cos(yaw);
                AuraArt.draw((q, c) -> most[0] = Math.max(most[0], 0.0 - (q[0] + q[3] + q[6] + q[9]) / 4 * bx - (q[2] + q[5] + q[8] + q[11] - 4 * 5.0) / 4 * bz), a, 0, -1.5, 5.0, 1.8, yaw, 4.4, 7, 1.0, 1.0, 1.0);
                Check.that(most[0] < -0.3, a + " stands behind the back at " + yaw + ": " + most[0]);
            }
            int last = 0;
            for (double shown : new double[] {0.12, 0.3, 0.5, 0.75, 1.0}) { // it comes from its middle outward
                int[] bright = {0};
                double[] out = {0.0};
                AuraArt.draw((q, c) -> {
                    for (int k = 0; k < 4; k++) {
                        if (c[k] >>> 24 > 60) {
                            bright[0]++;
                            out[0] = Math.max(out[0], Math.hypot(q[k * 3], q[k * 3 + 1] - 1.7));
                        }
                    }
                }, a, 0, 0, 0, 1.8, 0.0, 4.4, 7, 1.0, 1.0, shown);
                Check.that(shown > 0.2 || out[0] < 0.95, a + " begins at its middle: " + out[0]);
                Check.that(shown < 0.4 || bright[0] >= last * 0.7, a + " grows as it comes: " + bright[0] + " after " + last);
                last = bright[0];
            }
        }
        for (int d = 1; d <= Dread.DEEPEST; d++) {
            for (double[] body : new double[][] {{2.1, 1.05}, {9.0, 12.0}}) {
                Shapes s = new Shapes(1.0);
                AuraArt.dread(s, 0, 0, 0, body[0], body[1], d, 4.2, 7, 1.0);
                Check.that(s.finite && s.count > 0 && s.count <= 800 && s.reach < body[1] * 1.6 + 1.5, "the fire of depth " + d + ": " + s);
            }
        }
    }

    /** The head effects: each won one way, its luck, and what is drawn of it. */
    static void crests() {
        Set<String> keys = new HashSet<>();
        int found = 0;
        for (Crest c : Crest.values()) {
            Check.that(keys.add(c.key) && Crest.of(c.key) == c && !c.how().isEmpty() && !c.about.isEmpty() && !c.key.contains(","), c + ": its key, how it is won");
            Check.that(c.found() || QuestBook.get(c.quest) != null, c + ": a quest there is, or luck");
            Check.that(Crest.open(c.found() ? List.of() : List.of(c.quest), c.found() ? List.of(c.key) : List.of()) == c.bit(), c + ": won alone, open alone");
            Check.that(c.found() || Crest.open(List.of(), List.of(c.key)) == 0, c + ": one a quest wins is not opened by a find");
            found += c.found() ? 1 : 0;
        }
        Check.that(Crest.values().length <= 31 && Crest.of("") == null && Crest.of("nothing") == null && found == 7, "a set fits a number, seven are found");
        List<String> have = new java.util.ArrayList<>();
        for (int i = 0; i < found; i++) {
            Crest c = Crest.find(have, i % 2 == 0 ? 0.0 : 0.999999);
            Check.that(c != null && c.found() && !have.contains(c.key), "a find is one not had yet");
            have.add(c.key);
        }
        Check.that(Crest.find(have, 0.5) == null && Crest.find(List.of(), 1.0) != null, "none once they all are");
        for (int d = -1; d <= Dread.DEEPEST; d++) {
            Check.that(Crest.chance(d, 0) > 0.0 && Crest.chance(d, 0) < 0.35 && Crest.chance(d, 1) > Crest.chance(d, 0) && Crest.chance(d, 40) >= 1.0, "rare, likelier with every miss, sure in the end: " + d);
            Check.that(d < 1 || Crest.chance(d, 0) > Crest.chance(d - 1, 0), "the harder the foe, the likelier");
        }
    }

    static void crestArt() {
        Sway still = new Sway();
        Sway hard = new Sway();
        for (int i = 0; i < 90; i++) { // a sprint, a turn, a fall
            hard.step(1.0 / 60, 0.11 * i, i > 60 ? 0.3 * (60 - i) : 0.0, 0.0, 0.03 * i, 0, 0.11 * i, 0.0, 0.0);
        }
        for (Crest c : Crest.values()) {
            for (double t = 0.0; t < 24.0; t += 1.37) {
                for (Sway way : new Sway[] {still, hard}) {
                    Shapes near = new Shapes(1.0);
                    CrestArt.draw(near, c, 0, 0.2, 4.0, 1.0, t, 0.3, t, 7, 1.0, 1.0, way);
                    Check.that(near.count > 0 && near.count <= 1500, c + ": " + near.count + " shapes");
                    Check.that(near.finite && near.high < (way == still ? 1.9 : 3.0) && near.low > -1.2, c + " stays about the head: " + near);
                }
                Shapes far = new Shapes(1.0);
                CrestArt.draw(far, c, 0, 0.2, 4.0, 1.0, t, 0.3, t, 7, 0.25, 1.0, still);
                Check.that(far.count <= 420, c + ": few far off: " + far.count);
                Shapes one = new Shapes(1.0);
                Shapes two = new Shapes(1.0);
                CrestArt.draw(one, c, 0, 0.2, 4.0, 1.0, t, 0.3, t, 7, 1.0, 1.0, still);
                CrestArt.draw(two, c, 0, 0.2, 4.0, 1.0, t, 0.3, t, 7, 1.0, 1.0, null);
                Check.that(one.sum == two.sum && one.count == two.count, c + ": the time alone tells it of someone who stands still");
            }
            Shapes unseen = new Shapes(1.0);
            CrestArt.draw(unseen, c, 0, 0, 3, 1.0, 0, 0, 3, 7, 1.0, 0.0, still);
            Check.that(unseen.count == 0, c + ": nothing drawn when it cannot be seen");
        }
    }

    /** How a wearer's movement is felt: the lean, the settling, and the aura that closes as they walk and comes back slowly. */
    static void sway() {
        for (double fps : new double[] {20, 60, 240}) {
            double dt = 1.0 / fps;
            Sway s = new Sway();
            double x = 0.0;
            double shown = 0.0;
            for (double t = 0.0; t < 5.0; t += dt) {
                s.step(dt, x, 64, 0, 0, 0, x, 64, 0);
                Check.that(s.shown >= shown && s.shown - shown <= dt / 2.0, "it comes back slowly, never at once");
                shown = s.shown;
            }
            Check.that(s.shown == 1.0 && Math.abs(s.x) + Math.abs(s.y) + Math.abs(s.z) + s.pace + s.jolt < 1.0E-6, "whole on someone who stands, nothing leans");
            double gone = -1.0;
            for (double t = 0.0; t < 1.5; t += dt) {
                x += 4.3 * dt;
                s.step(dt, x, 64, 0, 0, 0, x, 64, 0);
                gone = gone < 0.0 && s.shown == 0.0 ? t : gone;
            }
            Check.that(gone >= 0.0 && gone < 0.75, "closed soon after they walk, at " + fps + ": " + gone);
            Check.that(s.x < -0.2 && Math.abs(s.x) < 1.2 && Math.abs(s.z) < 0.01 && s.pace > 0.5, "it streams back from the way they go: " + s.x);
            double swing = -9.0;
            for (double t = 0.0; t < 6.0; t += dt) {
                s.step(dt, x, 64, 0, 0, 0, x, 64, 0);
                swing = Math.max(swing, s.x);
            }
            Check.that(swing > 0.02 && Math.abs(s.x) < 0.01 && s.shown == 1.0, "it swings past as they stop, and settles: " + swing);
            // aboard: carried, not walking; then a jump to another place
            for (double t = 0.0; t < 2.0; t += dt) {
                x += 9.0 * dt;
                s.step(dt, x, 64, 0, 0, 5, 1.0, 0, 2.0);
            }
            Check.that(s.shown == 1.0, "a ship under way carries whoever stands still: their aura stays");
            s.step(dt, x + 500, 80, -90, 2, 0, x + 500, 80, -90);
            Check.that(Math.abs(s.x) + Math.abs(s.y) + Math.abs(s.z) + Math.abs(s.twist) == 0.0 && Double.isFinite(s.ahead), "a jump to another place throws nothing");
            s.step(0.0, x + 500, 80, -90, 2, 0, x + 500, 80, -90);
            Check.that(Double.isFinite(s.x) && Double.isFinite(s.twist), "a frame of no time");
            s.again();
            Check.that(s.shown == 0.0, "another aura begins anew");
        }
    }

    private static final class Shapes implements com.hexhaki.piece.dragon.FireMesh.Sink {
        int count;
        boolean finite = true;
        double reach;
        double low = 99;
        double high = -99;
        double sum;

        Shapes(double scale) {
        }

        @Override
        public void quad(double[] xyz, int[] argb) {
            this.count++;
            for (int k = 0; k < 4; k++) {
                this.finite &= Double.isFinite(xyz[k * 3]) && Double.isFinite(xyz[k * 3 + 1]) && Double.isFinite(xyz[k * 3 + 2]);
                this.reach = Math.max(this.reach, Math.hypot(xyz[k * 3], xyz[k * 3 + 2]));
                this.low = Math.min(this.low, xyz[k * 3 + 1]);
                this.high = Math.max(this.high, xyz[k * 3 + 1]);
                this.sum += xyz[k * 3] + 3 * xyz[k * 3 + 1] + 7 * xyz[k * 3 + 2] + argb[k];
            }
        }

        @Override
        public String toString() {
            return this.count + " shapes, " + this.reach + " out, from " + this.low + " to " + this.high;
        }
    }

    static void titles() {
        List<Titles.Title> all = Titles.all();
        Set<String> names = new HashSet<>();
        int[] metals = new int[Titles.Metal.values().length];
        for (Titles.Title t : all) {
            Check.that(names.add(t.name()), "one title, one quest: " + t.name());
            Check.that(!t.name().contains(",") && t.name().length() <= 40 && !t.how().isEmpty(), "it fits the message and the page: " + t.name());
            Check.that(Titles.colour(t.name()) == t.metal().colour, "worn in its metal");
            metals[t.metal().ordinal()]++;
        }
        for (Titles.Metal m : Titles.Metal.values()) {
            Check.that(metals[m.ordinal()] > 0, "titles of " + m);
        }
        for (String dread : new String[] {"lt_dread_1", "lt_dread_3", "lt_dread_5", "lt_warlords", "lt_fortune"}) {
            QuestDef q = QuestBook.get(dread);
            Check.that(q != null && !q.reward().title().isEmpty(), dread + " gives a title");
        }
        Check.that(Titles.colour("no such title") == Titles.Metal.BRONZE.colour, "one no quest gives any more");
        Check.that(all.size() >= 70 && metals[Titles.Metal.LEGEND.ordinal()] >= 6 && metals[Titles.Metal.LEGEND.ordinal()] <= 12, "many to win, few of a legend: " + all.size());
        double last = 0.0;
        for (Titles.Metal m : Titles.Metal.values()) {
            Check.that(TitleArt.size(m) >= last && TitleArt.size(m) <= 1.25, "the greater the larger, none a banner");
            last = TitleArt.size(m);
            boolean gleams = false;
            for (double t = 0.0; t < 15.0; t += 0.05) {
                for (double x = -40.0; x <= 40.0; x += 8.0) {
                    int top = TitleArt.colour(m, x, 0.0, 80.0, t);
                    int foot = TitleArt.colour(m, x, 1.0, 80.0, t);
                    Check.that(bright(foot) > 0.24 && bright(top) >= bright(foot) - 0.02, m + " reads by night, lit from above: " + Integer.toHexString(foot));
                    gleams |= bright(foot) > 0.85;
                }
                Check.that(TitleArt.stone(m, t) >>> 24 > 150, "its stones never go out");
            }
            Check.that(gleams == (m != Titles.Metal.BRONZE), m + ": a gleam passes over all but bronze");
        }
        for (Crest c : Crest.values()) {
            Check.that(CrestArt.lift(c) >= 0.0 && CrestArt.lift(c) < 1.0, "a name keeps near its head: " + c);
        }
    }

    private static double bright(int rgb) {
        return (0.3 * (rgb >> 16 & 255) + 0.59 * (rgb >> 8 & 255) + 0.11 * (rgb & 255)) / 255.0;
    }

    /** Every line and the button where they are drawn, at every size, and what a press asks of the server. */
    static void page() {
        LegendView.sample();
        LogbookView.Data data = LogbookView.sample(0, false);
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            for (int list = 0; list <= LegendView.DREAD; list++) {
                LogbookView.State s = new LogbookView.State(LogbookView.LEGEND);
                LegendView.open(s, list);
                Set<String> found = new HashSet<>();
                for (int scroll = 0; scroll <= LegendView.maxScroll(l, s); scroll++) {
                    s.scroll = scroll;
                    for (int y = l.top(); y < l.bottom(); y += 4) {
                        for (int x = l.x0(); x < l.x1(); x += 9) {
                            String at = LogbookView.at(new MenuTests.Measure(), l, data, s, x, y);
                            if (at != null) {
                                found.add(at);
                            }
                        }
                    }
                    LogbookView.draw(new MenuTests.Measure(), l, data, s, "", 3.3);
                }
                int lines = list == LegendView.TITLES ? Titles.all().size() : list == LegendView.AURAS ? Aura.values().length : list == LegendView.CRESTS ? Crest.values().length : list == LegendView.JEWELS ? LegendView.PACKED + MyLegend.pack.size() + MyLegend.hoard.size() : Dread.DEEPEST + 1;
                Check.that(found.contains("legend:do") && found.contains("legend:list:0") && found.contains("legend:list:3") && found.contains("legend:list:4"), "the button and the lists at " + size[0]);
                for (int i = 0; i < lines; i++) {
                    Check.that(found.contains("legend:row:" + i), "line " + i + " of list " + list + " reached at " + size[0]);
                }
                for (int i = 0; i < lines + 3; i++) {
                    LegendView.step(l, s, 1);
                }
                Check.that(s.legendPick[list] == lines - 1 && s.scroll == LegendView.maxScroll(l, s), "the keys go to the last line, kept in sight");
            }
        }
        LogbookView.State s = new LogbookView.State(LogbookView.LEGEND);
        Check.that("title:".equals(LegendView.click(s, "legend:do", 0)), "the title worn taken off");
        LegendView.click(s, "legend:row:1", 0);
        Check.that(("title:" + "Throne Breaker").equals(LegendView.click(s, "legend:do", 0)), "another worn");
        LegendView.click(s, "legend:row:" + (Titles.all().size() - 1), 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "one not won is not asked for");
        LegendView.click(s, "legend:list:1", 0);
        Check.that("aura:".equals(LegendView.click(s, "legend:do", 0)), "the aura worn taken off");
        LegendView.click(s, "legend:row:" + Aura.TIDE.ordinal(), 0);
        Check.that("aura:tide".equals(LegendView.click(s, "legend:do", 0)), "another worn");
        LegendView.click(s, "legend:row:" + Aura.FROST.ordinal(), 0);
        Check.that(LegendView.click(s, "legend:do", 59) == null && s.armed.isEmpty(), "not bought without the points");
        s.time = 10.0;
        Check.that(LegendView.click(s, "legend:do", 60) == null && !s.armed.isEmpty(), "the first press asks again");
        s.time = 20.0;
        Check.that(LegendView.click(s, "legend:do", 60) == null, "too late a second is a first again");
        s.time = 21.0;
        Check.that("buy:frost".equals(LegendView.click(s, "legend:do", 60)), "the second buys");
        LegendView.click(s, "legend:row:" + Aura.SOVEREIGN.ordinal(), 0);
        Check.that(LegendView.click(s, "legend:do", 999) == null, "a won one has no price");
        LegendView.click(s, "legend:list:2", 0);
        Check.that("head:".equals(LegendView.click(s, "legend:do", 0)), "the head effect worn taken off");
        LegendView.click(s, "legend:row:" + Crest.NEBULA.ordinal(), 0);
        Check.that("head:nebula".equals(LegendView.click(s, "legend:do", 0)), "another worn");
        LegendView.click(s, "legend:row:" + Crest.SCORCHING.ordinal(), 0);
        Check.that(LegendView.click(s, "legend:do", 999) == null, "one not found has no price");
        LegendView.click(s, "legend:list:3", 0);
        Check.that("jewel:HEAD".equals(LegendView.click(s, "legend:do", 0)), "the crown worn taken off");
        LegendView.click(s, "legend:row:5", 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "nothing on the left hand to take off");
        // those in the pack are under the six places: worn by name, and the place it went to is looked at next
        Check.that(MyLegend.pack.get(0) == com.hexhaki.piece.jewel.Jewel.DIAMOND_COLLAR && MyLegend.pack.size() == 4, "the pack's, the finest first: " + MyLegend.pack);
        LegendView.click(s, "legend:row:7", 0);
        Check.that("wear:DIAMOND_COLLAR".equals(LegendView.click(s, "legend:do", 0)) && s.legendPick[LegendView.JEWELS] == com.hexhaki.piece.jewel.Wear.NECK.ordinal(), "one of the pack's worn");
        // the named treasure has a line of its own, and those of the pack are the last
        LegendView.click(s, "legend:row:6", 0);
        Check.that("trove:".equals(LegendView.click(s, "legend:do", 0)), "the treasure worn taken off");
        LegendView.click(s, "legend:row:" + (LegendView.PACKED + MyLegend.pack.size()), 0);
        Check.that("hoard:halo".equals(LegendView.click(s, "legend:do", 0)) && s.legendPick[LegendView.JEWELS] == LegendView.PACKED - 1, "one of the pack's worn");
        MyLegend.trove = com.hexhaki.piece.jewel.Trove.HALO;
        LegendView.click(s, "legend:row:" + (LegendView.PACKED + MyLegend.pack.size()), 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "not another of the same");
        MyLegend.trove = null;
        LegendView.click(s, "legend:row:6", 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "no treasure, nothing to take off");
        MyLegend.hoard = List.of();
        MyLegend.pack = List.of(com.hexhaki.piece.jewel.Jewel.PEARL_EARRINGS);
        LegendView.click(s, "legend:row:7", 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "not another of the same");
        MyLegend.pack = List.of();
        Check.that(LegendView.click(s, "legend:do", 0) == null, "gone from the pack, it is no more to wear");
        LegendView.click(s, "legend:list:4", 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "the depth set already");
        LegendView.click(s, "legend:row:3", 0);
        Check.that("dread:3".equals(LegendView.click(s, "legend:do", 0)), "a depth that is open");
        LegendView.click(s, "legend:row:4", 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "one that is not");
        QuestsView.titles(List.of(), "");
        MyLegend.set(0, 0, 0, new int[0], 0, 0, null, 0, null);
        MyLegend.jewels = 0;
        LogbookView.State fresh = new LogbookView.State(LogbookView.LEGEND);
        for (int list = 0; list <= LegendView.DREAD; list++) {
            LegendView.open(fresh, list);
            LogbookView.draw(new MenuTests.Measure(), LogbookView.Layout.of(427, 240), data, fresh, "", 0.1);
            Check.that(LegendView.click(fresh, "legend:do", 0) == null, "someone new has nothing to wear, buy or set");
        }
    }

    static void wiring() throws Exception {
        String aura = Files.readString(SRC.resolve("client/legend/AuraFx.java"));
        Check.that(aura.contains("Shaders.shadowPass()") && aura.contains("m_20145_()") && aura.contains("m_6047_()") && aura.contains("m_90612_()"),
            "no aura in a shadow pass, on an unseen or sneaking body, nor over one's own eyes");
        Check.that(aura.contains("Decks.aboard(p)") && aura.contains("SINK.count > ROOM") && aura.contains("w.head == frame") && aura.contains("WEARERS.values().removeIf"),
            "a deck carries, a crowd has fewer shapes, the head is this frame's own, no one is kept for good");
        String layer = Files.readString(SRC.resolve("client/legend/CrestLayer.java"));
        Check.that(layer.contains("Glow.on()") && layer.contains("Shaders.shadowPass()") && layer.contains("isFirstPersonPass()") && layer.contains("m_20145_()"), "a head is read in the level's own pass alone");
        String tag = Files.readString(SRC.resolve("client/NameTitlesClient.java"));
        Check.that(tag.contains("m_20177_(") && tag.contains("Result.DENY"), "no title where no name is drawn");
        Check.that(tag.contains("pose.m_252880_(0.0F, lift, 0.0F)") && tag.contains("m_252880_(0.0F, -lift, 0.0F)") && tag.contains("RenderPlayerEvent.Post"), "what is lifted is lowered again");
        Check.that(Files.readString(SRC.resolve("server/Quests.java")).contains("owed(player);"), "a quest done before it gave a title gives it still");
        String server = Files.readString(SRC.resolve("server/LegendServer.java"));
        Check.that(server.contains("ProgressServer.free(player) >= a.points") && server.contains("Math.min(Dread.clamp(depth), open(player))"),
            "the server decides what is bought and how deep it goes");
        Check.that(server.contains("(crests(player) & c.bit()) != 0") && server.contains("OpMode.on(player) || Crest.find(found, 0.0) == null"), "and which head effects are open, none found in op mode");
        String mine = Files.readString(SRC.resolve("server/ProgressServer.java"));
        Check.that(mine.contains("LegendServer.spent("), "points in auras are spent points");
        String stars = Files.readString(SRC.resolve("server/Dreadfall.java"));
        Check.that(stars.contains("WorldMemory.of") && !stars.contains("m_46961_") && !stars.contains("m_7731_"), "the stars forget a closed world and break nothing");
    }
}
