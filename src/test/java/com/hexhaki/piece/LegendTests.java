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
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.legend.MyLegend;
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
        wiring();
        Check.done("LegendTests");
    }

    static void depths() {
        for (int d = 1; d <= Dread.DEEPEST; d++) {
            Check.that(Dread.health(d) > Dread.health(d - 1) && Dread.blow(d) > Dread.blow(d - 1) && Dread.hexes(d) > Dread.hexes(d - 1)
                && Dread.rest(100, d) < Dread.rest(100, d - 1) && Dread.xp(d, 700) > Dread.xp(d - 1, 700), "each depth harder and worth more: " + d);
            Check.that(Dread.fallStars(d) >= Dread.fallStars(d - 1) && Dread.warlordHealth(900, d) >= 15_000 && Dread.warlordBlow(20, d) >= 170, "the weakest stands with the strongest");
            Check.that(Dread.label(d).startsWith("Dread ") && Dread.title(d, "Lord").startsWith("DREAD ") && !Dread.says(d).isEmpty(), "it reads as what it is");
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
                AuraArt.draw(near, a, 0, 0, 0, 1.8, t, t, 7, 1.0, 1.0);
                Check.that(near.count > 0 && near.count <= 700, a + ": " + near.count + " shapes");
                Check.that(near.finite && near.reach < 1.9 && near.low > -0.35 && near.high < 3.6, a + " at " + at + " stays about the body: " + near);
                Shapes far = new Shapes(1.0);
                AuraArt.draw(far, a, 0, 0, 0, 1.8, t, t, 7, 0.25, 1.0);
                Check.that(far.count <= near.count && far.count <= 360, a + ": fewer far off: " + far.count);
                Shapes again = new Shapes(1.0);
                AuraArt.draw(again, a, 0, 0, 0, 1.8, t, t, 7, 1.0, 1.0);
                Check.that(again.count == near.count && again.sum == near.sum, a + ": the time alone tells it");
            }
            Shapes unseen = new Shapes(1.0);
            AuraArt.draw(unseen, a, 0, 0, 0, 1.8, 0, 3, 7, 1.0, 0.0);
            Check.that(unseen.count == 0, a + ": nothing drawn when it cannot be seen");
        }
        for (int d = 1; d <= Dread.DEEPEST; d++) {
            for (double[] body : new double[][] {{2.1, 1.05}, {9.0, 12.0}}) {
                Shapes s = new Shapes(1.0);
                AuraArt.dread(s, 0, 0, 0, body[0], body[1], d, 4.2, 7, 1.0);
                Check.that(s.finite && s.count > 0 && s.count <= 800 && s.reach < body[1] * 1.6 + 1.5, "the fire of depth " + d + ": " + s);
            }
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
    }

    /** Every line and the button where they are drawn, at every size, and what a press asks of the server. */
    static void page() {
        LegendView.sample();
        LogbookView.Data data = LogbookView.sample(0, false);
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            for (int list = 0; list < 3; list++) {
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
                int lines = list == LegendView.TITLES ? Titles.all().size() : list == LegendView.AURAS ? Aura.values().length : Dread.DEEPEST + 1;
                Check.that(found.contains("legend:do") && found.contains("legend:list:0") && found.contains("legend:list:2"), "the button and the lists at " + size[0]);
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
        Check.that(LegendView.click(s, "legend:do", 0) == null, "the depth set already");
        LegendView.click(s, "legend:row:3", 0);
        Check.that("dread:3".equals(LegendView.click(s, "legend:do", 0)), "a depth that is open");
        LegendView.click(s, "legend:row:4", 0);
        Check.that(LegendView.click(s, "legend:do", 0) == null, "one that is not");
        QuestsView.titles(List.of(), "");
        MyLegend.set(0, 0, 0, new int[0], 0, 0, null);
        LogbookView.State fresh = new LogbookView.State(LogbookView.LEGEND);
        for (int list = 0; list < 3; list++) {
            LegendView.open(fresh, list);
            LogbookView.draw(new MenuTests.Measure(), LogbookView.Layout.of(427, 240), data, fresh, "", 0.1);
            Check.that(LegendView.click(fresh, "legend:do", 0) == null, "someone new has nothing to wear, buy or set");
        }
    }

    static void wiring() throws Exception {
        String aura = Files.readString(SRC.resolve("client/legend/AuraFx.java"));
        Check.that(aura.contains("Shaders.shadowPass()") && aura.contains("m_20145_()") && aura.contains("m_6047_()") && aura.contains("m_90612_()"),
            "no aura in a shadow pass, on an unseen or sneaking body, nor over one's own eyes");
        String tag = Files.readString(SRC.resolve("client/NameTitlesClient.java"));
        Check.that(tag.contains("m_20177_(") && tag.contains("Result.DENY"), "no title where no name is drawn");
        String server = Files.readString(SRC.resolve("server/LegendServer.java"));
        Check.that(server.contains("ProgressServer.free(player) >= a.points") && server.contains("Math.min(Dread.clamp(depth), open(player))"),
            "the server decides what is bought and how deep it goes");
        String mine = Files.readString(SRC.resolve("server/ProgressServer.java"));
        Check.that(mine.contains("LegendServer.spent("), "points in auras are spent points");
        String stars = Files.readString(SRC.resolve("server/Dreadfall.java"));
        Check.that(stars.contains("WorldMemory.of") && !stars.contains("m_46961_") && !stars.contains("m_7731_"), "the stars forget a closed world and break nothing");
    }
}
