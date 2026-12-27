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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.Check;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.world.IslandNames;
import com.hexhaki.piece.island.Marks;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Islands;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.imageio.ImageIO;

/** The player's own marks and finds on the chart, the album over it and the way in the world: what a mark may be, each press, and that all of it has its place on every screen. */
public final class ChartMarkTests {
    static final int[][] SCREENS = {{320, 200}, {320, 240}, {427, 240}, {480, 270}, {640, 360}, {854, 480}, {960, 540}, {1280, 720}, {1920, 1080}};

    public static void main(String[] args) throws Exception {
        kept();
        chart();
        presses();
        cards();
        album();
        pictures();
        way();
        Check.done("ChartMarkTests");
    }

    /** What a chart holds, whatever is sent to it. */
    static void kept() {
        Check.that(Marks.clean("  The   old \u00a7cwell" + Glyph.CHEST + "\n ").equals("The old cwell"), "a name keeps to what can be typed");
        Check.that(Marks.clean("x".repeat(400)).length() == Marks.NAME && Marks.clean(null).isEmpty() && Marks.clean(" \u00a7 ").isEmpty(), "and to its length");
        List<Marks.Mark> all = List.of();
        for (int k = 0; k < Marks.MOST; k++) {
            Marks.Mark m = Marks.next(all, k * 100.7, -k * 31.2);
            Check.that(m != null && all.stream().noneMatch(o -> o.id() == m.id()), "each its own number");
            all = Marks.after(all, Marks.ADD, m.named("Spot " + k).signed(k % 10));
        }
        Check.that(all.size() == Marks.MOST && Marks.next(all, 0, 0) == null, "a full chart takes no more");
        Check.that(Marks.after(all, Marks.ADD, new Marks.Mark(999, 0, 0, 0, "")).size() == Marks.MOST, "nor is one forced on it");
        Check.that(Marks.read(Marks.text(all)).equals(all), "a world keeps them as they are");
        Marks.Mark had = all.get(7);
        List<Marks.Mark> moved = Marks.after(all, Marks.SET, new Marks.Mark(had.id(), 5, 5, 200, "  New  name "));
        Check.that(moved.get(7).equals(new Marks.Mark(had.id(), had.x(), had.z(), 0, "New name")), "renamed and signed where it stands, an unknown sign the first");
        Check.that(Marks.after(all, Marks.REMOVE, had).size() == all.size() - 1 && !Marks.after(all, Marks.REMOVE, had).contains(had), "rubbed out");
        Check.that(Marks.after(all, 9, had).equals(all) && Marks.after(all, Marks.SET, new Marks.Mark(-4, 0, 0, 0, "")).equals(all), "nothing else changes them");
        Marks.Mark far = Marks.after(List.of(), Marks.ADD, new Marks.Mark(1, Integer.MAX_VALUE, Integer.MIN_VALUE, -3, null)).get(0);
        Check.that(far.x() == Marks.EDGE && far.z() == -Marks.EDGE && far.sign() == 0 && far.name().isEmpty(), "never past the edge of the world");
        Check.that(Marks.read("1 2 three 0 x\nnothing\n\n7 1 2 3 A name here\n").equals(List.of(new Marks.Mark(7, 1, 2, 3, "A name here"))), "spoilt lines are left out");
        for (String good : new String[] {"", Marks.mark(12), Marks.island(-5L), Marks.island(Long.MIN_VALUE), Marks.find(-77L, "dragon_head")}) {
            Check.that(Marks.target(good), "a target: " + good);
        }
        for (String bad : new String[] {"m", "x1", "m1 ", "f5", "f5:", "i5:x", "m99999999999", "f1:DROP"}) {
            Check.that(!Marks.target(bad), "no target: " + bad);
        }
    }

    private static Isle home;

    /** An island with one of every kind on it, and two more. */
    static void chart() {
        long seed = 9L;
        List<Isle> isles = new ArrayList<>();
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) {
                double[] is = IslandField.held(i, j, seed);
                if (is != null) {
                    long id = Islands.of(i, j);
                    isles.add(new Isle(id, IslandNames.name(seed, id), (int) is[0], (int) is[1], (float) is[2], (float) is[3], (float) is[4], (float) is[5],
                        0, true, (int) is[0], (int) is[1], 9, "Wheat", "Iron", "Ada", "", false, 0));
                }
            }
        }
        home = isles.get(3);
        Chart.set(isles, true);
        Chart.here = true;
        Chart.x = home.x() + 40;
        Chart.z = home.z() + 25;
        Chart.marks(List.of(), "");
        Chart.places(List.of(), true);
        Check.that(FindsView.found().isEmpty() && FindsView.count().equals("Finds 0/" + Find.values().length), "nothing found yet");
        Random r = new Random(6);
        List<Chart.Place> places = new ArrayList<>();
        for (Find f : Find.values()) {
            for (int k = 0; k < 1 + r.nextInt(12); k++) {
                Isle on = isles.get(k % isles.size());
                places.add(new Chart.Place(f, on.x() + r.nextInt(300) - 150, 70, on.z() + r.nextInt(300) - 150, on.id()));
            }
        }
        Chart.places(places.subList(0, 9), true);
        Chart.places(places, false);
        Check.that(Chart.places().size() == places.size(), "one sent again is not one more");
        Check.that(FindsView.found().size() == Find.values().length, "one of every kind found");
    }

    private static LogbookView.State state(double scale) {
        LogbookView.State s = new LogbookView.State(LogbookView.MAP);
        s.chartScale = scale;
        s.chartX = home.x();
        s.chartZ = home.z();
        return s;
    }

    /** A mark made, named, signed, led to and rubbed out, as the mouse and the keys do it. */
    static void presses() {
        for (int[] size : SCREENS) {
            Chart.marks(List.of(), "");
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1], LogbookView.MAP);
            LogbookView.State s = state(4.0);
            int mx = size[0] / 2 - 30;
            int my = size[1] / 2 + 20;
            List<ChartPress> made = ChartPress.mark(l, s, mx, my);
            Check.that(made.size() == 1 && made.get(0).op() == Marks.ADD && s.naming && s.markPick == made.get(0).mark().id(), "the other button makes a mark and asks its name");
            Marks.Mark m = Chart.marks().get(0);
            Check.that(Math.abs(ChartView.px(l, s, m.x()) - mx) <= 1.0 && Math.abs(ChartView.py(l, s, m.z()) - my) <= 1.0, "it stands where the mouse was");
            Check.that(("chart:mark:" + m.id()).equals(ChartView.at(null, l, s, mx, my - 8)), "and is there to be pressed");
            for (char ch : "  Old \u00a7 well, two chests and a great deal more".toCharArray()) {
                ChartPress.typed(s, ch);
            }
            Check.that(s.markTyped.length() <= Marks.NAME && s.markTyped.startsWith("Old "), "its name typed: " + s.markTyped);
            ChartPress.key(s, 259);
            List<ChartPress> named = ChartPress.key(s, 257);
            Check.that(named.size() == 1 && named.get(0).op() == Marks.SET && !s.naming && Chart.mark(m.id()).name().equals(Marks.clean(s.markTyped)), "Enter keeps it");
            Check.that(!ChartPress.typed(s, 'x'), "no letter is taken after that");
            // Escape leaves the name as it was; a press anywhere else keeps what was typed
            ChartPress.on(l, s, "chart:name");
            Check.that(s.naming && s.markTyped.equals(Chart.mark(m.id()).name()), "its name again, to be changed");
            ChartPress.typed(s, 'z');
            Check.that(ChartPress.key(s, 256).isEmpty() && !s.naming && !Chart.mark(m.id()).name().endsWith("z"), "Escape lets go of it");
            ChartPress.on(l, s, "chart:name");
            s.markTyped = "The Well";
            List<ChartPress> gone = ChartPress.on(l, s, "chart:sea");
            Check.that(gone.size() == 1 && gone.get(0).mark().name().equals("The Well") && s.markPick == null && ChartView.card(l, s) == null, "the sea pressed: the name kept, the card gone");
            ChartPress.on(l, s, "chart:mark:" + m.id());
            Check.that(ChartPress.on(l, s, "chart:sign:4").get(0).mark().sign() == 4 && Chart.mark(m.id()).name().equals("The Well"), "another sign, the name with it");
            Check.that(ChartPress.on(l, s, "chart:follow").get(0).mark().name().equals(Marks.mark(m.id())) && Chart.goal().name().equals("The Well"), "led to it");
            Check.that(ChartPress.on(l, s, "chart:follow").get(0).mark().name().isEmpty() && Chart.goal() == null, "and no more");
            ChartPress.on(l, s, "chart:follow");
            Check.that(ChartPress.on(l, s, "chart:remove").get(0).op() == Marks.REMOVE && Chart.marks().isEmpty() && Chart.follow.isEmpty() && s.markPick == null, "rubbed out, and led there no more");
            // where the player stands
            Check.that(ChartPress.on(l, s, "chart:pin").get(0).mark().x() == (int) Math.floor(Chart.x) && s.naming, "a mark where one stands");
            Check.that(ChartPress.left(s).isEmpty() && !s.naming, "left without a name: nothing to tell");
            Chart.here = false;
            Check.that(ChartPress.on(l, s, "chart:pin").isEmpty(), "none from another world");
            Chart.here = true;
            // an island and a place led to
            for (String at : new String[] {"chart:isle:" + home.id(), "chart:place:" + Chart.places().get(0).target()}) {
                ChartPress.on(l, s, at);
                ChartPress.on(l, s, "chart:follow");
                Chart.Goal to = Chart.goal();
                Check.that(to != null && Marks.target(Chart.follow) && !to.name().isEmpty(), "led to " + at);
            }
            Check.that(!ChartPress.open("chart:card") && !ChartPress.open("chart:mark:1") && !ChartPress.open("chart:in") && ChartPress.open("chart:sea"), "a mark is made on the sea, not on a button");
        }
        Chart.follow = "f123:nothing_there";
        Check.that(Chart.goal() == null, "led to nothing that is not there");
        Chart.marks(List.of(), "");
    }

    /** Each card on every screen: all its buttons on it, each its own, and it over the sea alone. */
    static void cards() {
        Chart.marks(List.of(new Marks.Mark(1, home.x(), home.z(), 0, "Here")), "");
        for (int[] size : SCREENS) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1], LogbookView.MAP);
            for (int k = 0; k < 3; k++) {
                LogbookView.State s = state(4.0);
                s.chartPick = k == 0 ? (Long) home.id() : null;
                s.markPick = k == 1 ? (Integer) 1 : null;
                s.placePick = k == 2 ? Chart.places().get(0).target() : null;
                int[] card = ChartView.card(l, s);
                int[] sea = ChartView.sea(l);
                Check.that(card[0] > sea[0] && card[1] > sea[1] && card[2] < sea[2] && card[3] < sea[3], "the card lies on the page");
                Set<String> seen = new HashSet<>();
                for (int x = card[0]; x < card[2]; x++) {
                    for (int y = card[1]; y < card[3]; y++) {
                        seen.add(ChartView.at(null, l, s, x, y));
                    }
                }
                Set<String> want = new HashSet<>(List.of("chart:card", "chart:close", "chart:follow"));
                if (k == 1) {
                    want.addAll(List.of("chart:name", "chart:remove"));
                    for (int g = 0; g < Marks.Sign.values().length; g++) {
                        want.add("chart:sign:" + g);
                    }
                } else if (k == 2) {
                    want.add("chart:album");
                }
                Check.that(seen.equals(want), "every button of it, and nothing under it: " + seen);
                int[] foot = ChartMarks.button(card, 0, k == 0 ? 1 : 2);
                Check.that(foot[3] < card[3] && foot[1] > card[1] + 40, "its buttons at its foot");
                LogbookView.draw(new Nothing(), l, LogbookView.sample(0, false), s, "chart:follow", 3.0);
            }
        }
    }

    /** The album on every screen: each kind's card on the page, apart from the others, all of them come to by the wheel and by the keys. */
    static void album() {
        int n = Find.values().length;
        for (int[] size : SCREENS) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1], LogbookView.MAP);
            LogbookView.State s = state(4.0);
            ChartPress.on(l, s, "chart:finds");
            Check.that(s.finds && s.findPick != null, "the album opens on a kind");
            Set<String> seen = new HashSet<>();
            int[] sea = ChartView.sea(l);
            int[] d = FindsView.detail(l);
            for (s.scroll = 0; s.scroll <= FindsView.maxScroll(l); s.scroll++) {
                for (int i = 0; i < n; i++) {
                    int[] c = FindsView.cell(l, s, i);
                    if (c == null) {
                        continue;
                    }
                    Check.that(c[0] >= sea[0] && c[1] >= sea[1] + FindsView.HEAD && c[2] < d[0] && c[3] <= sea[3] && c[2] - c[0] >= 40, "a card on the page");
                    String at = FindsView.at(l, s, (c[0] + c[2]) / 2.0, (c[1] + c[3]) / 2.0);
                    Check.that(at.equals("finds:pick:" + Find.values()[i].key()), "each its own");
                    seen.add(at);
                }
                LogbookView.draw(new Nothing(), l, LogbookView.sample(0, false), s, "finds:back", 3.0);
            }
            Check.that(seen.size() == n, "all of them come to: " + seen.size());
            Check.that(FindsView.shown(l) >= 2 || size[1] < 240, "two rows at least on a screen of the usual size");
            s.scroll = 0;
            s.findPick = Find.values()[0];
            for (int k = 1; k < n + 4; k++) {
                FindsView.step(l, s, 1);
                Check.that(FindsView.cell(l, s, s.findPick.ordinal()) != null, "the one stepped to is in sight");
            }
            Check.that(s.findPick.ordinal() == n - 1, "the last is the last");
            FindsView.step(l, s, -500);
            Check.that(s.findPick.ordinal() == 0 && s.scroll == 0, "and back to the first");
            // an island it was found on: its spot on the chart
            String go = null;
            for (int y = d[1]; y < d[3]; y++) {
                String at = FindsView.at(l, s, (d[0] + d[2]) / 2.0, y);
                go = at != null && at.startsWith("finds:go:") && go == null ? at : go;
            }
            Check.that(go != null, "where it was found is on the page: " + size[0]);
            FindsView.click(s, go);
            Chart.Place p = Chart.place(go.substring(9));
            Check.that(!s.finds && s.placePick.equals(p.target()) && p.find() == Find.values()[0] && Math.abs(ChartView.px(l, s, p.x()) - (sea[0] + sea[2]) / 2.0) < 1.0, "its spot on the chart, picked");
            ChartPress.on(l, s, "chart:album");
            Check.that(s.finds && s.findPick == p.find(), "and back to its page");
        }
        for (Find f : Find.values()) {
            Check.that(!FindsView.clue(f).isEmpty(), "a clue to each");
        }
    }

    /** The sheets hold a picture of every kind, no two alike, and each is drawn from its own part of them. */
    static void pictures() throws Exception {
        for (boolean found : new boolean[] {true, false}) {
            String path = "/assets/hexhaki/textures/gui/" + (found ? "finds" : "finds_dark") + ".png";
            BufferedImage sheet;
            try (InputStream in = ChartMarkTests.class.getResourceAsStream(path)) {
                Check.that(in != null, path);
                sheet = ImageIO.read(in);
            }
            Set<String> parts = new HashSet<>();
            Set<Long> looks = new HashSet<>();
            for (Find f : Find.values()) {
                ChartMarks.picture(new Nothing() {
                    @Override
                    public void texture(String id, int x, int y, int w, int h, int u, int v, int uw, int vh, int texW, int texH) {
                        Check.that(texW == sheet.getWidth() && texH == sheet.getHeight(), "the sheet's own size: " + texW + " by " + texH);
                        Check.that(u >= 0 && v >= 0 && u + uw <= texW && v + vh <= texH && Math.abs(uw * h - vh * w) <= 2 * Math.max(w, h), "a part of it, not stretched");
                        parts.add(u + " " + v);
                        long look = 0;
                        for (int i = 0; i < uw; i += 3) {
                            for (int j = 0; j < vh; j += 3) {
                                look = look * 31 + sheet.getRGB(u + i, v + j);
                            }
                        }
                        looks.add(look);
                    }
                }, f, found, new int[] {0, 0, 160, 120});
            }
            Check.that(parts.size() == Find.values().length && looks.size() == Find.values().length, "each its own picture");
        }
    }

    /** The sign in the world is where the spot is: before the eye, to its right, above it, behind it. */
    static void way() {
        double[] up = {0, 1, 0};
        double[] south = {0, 0, 1};
        double[] east = {1, 0, 0}; // to the left of one who looks south
        double[] at = GuideView.place(new double[] {0, 0, 50}, south, up, east, 70, 16 / 9.0);
        Check.that(Math.abs(at[0]) < 1.0E-9 && Math.abs(at[1]) < 1.0E-9 && at[2] > 0, "straight ahead: the middle");
        at = GuideView.place(new double[] {-20, 10, 50}, south, up, east, 70, 16 / 9.0);
        Check.that(at[0] > 0.1 && at[1] > 0.1 && at[2] > 0, "west of one who looks south is to the right");
        at = GuideView.place(new double[] {30, 0, -50}, south, up, east, 70, 16 / 9.0);
        Check.that(at[2] < 0 && at[0] < 0, "behind, nearer by the left");
        double edge = 50 * Math.tan(Math.toRadians(35));
        at = GuideView.place(new double[] {0, edge, 50}, south, up, east, 70, 16 / 9.0);
        Check.that(Math.abs(at[1] - 1.0) < 1.0E-9, "at the view's own edge");
        Chart.Goal to = new Chart.Goal("The Well", Glyph.STAR, 0xFFFFFFFF, 0, 0, 0);
        Random r = new Random(2);
        for (int k = 0; k < 4000; k++) {
            int[] size = SCREENS[r.nextInt(SCREENS.length)];
            int[] box = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
            double far = r.nextInt(5) == 0 ? r.nextDouble() * 16 : r.nextDouble() * 30_000;
            GuideView.draw(new Nothing() {
                @Override
                public void fill(int x0, int y0, int x1, int y1, int argb) {
                    box[0] = Math.min(box[0], x0);
                    box[1] = Math.min(box[1], y0);
                    box[2] = Math.max(box[2], x1);
                    box[3] = Math.max(box[3], y1);
                }
            }, size[0], size[1], to, far, new double[] {r.nextGaussian() * 2, r.nextGaussian() * 2, r.nextInt(4) == 0 ? -1 : 1}, r.nextDouble() * 9);
            if (far < GuideView.THERE) {
                Check.that(box[2] == Integer.MIN_VALUE, "gone once one is there");
            } else if (box[2] > 0) {
                Check.that(box[0] >= 0 && box[2] <= size[0] && box[1] >= 0 && box[3] < size[1] / 2, "on the screen, over the crosshair");
            }
        }
    }

    /** A canvas that draws nothing, its letters six wide. */
    static class Nothing implements UiCanvas {
        @Override
        public void fill(int x0, int y0, int x1, int y1, int argb) {
        }

        @Override
        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        }

        @Override
        public void text(String text, int x, int y, int argb, boolean shadow) {
        }

        @Override
        public int width(String text) {
            return text.length() * 6;
        }

        @Override
        public void face(int x, int y, int size) {
        }

        @Override
        public void push() {
        }

        @Override
        public void translate(float x, float y) {
        }

        @Override
        public void scale(float factor) {
        }

        @Override
        public void pop() {
        }
    }
}
