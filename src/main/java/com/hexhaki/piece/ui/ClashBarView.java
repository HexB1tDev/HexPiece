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

/**
 * 3.8.2: the Conqueror's Haki clash's bar, drawn on any {@link UiCanvas} (the game's GuiCanvas, the UiPreview renders): one's own colour
 * fills from the left, the foe's from the right; where they meet a white-hot jagged seam throws sparks. A black iron frame with a gold
 * inlay, spiked ends, a crown of spikes over the middle; at the end VICTORY or DEFEATED. Pure: everything from {@link State}. 4.4.6: the
 * bar at a side, it cracks from the seam where the winner's colour struck the loser's end, flares white and bursts: its pieces (the
 * iron frame, the gold, the colour inside, the gems, the crowned medallion) flung out spinning and falling, glinting, gone in a second
 * ({@link #shatter}).
 *
 * <p>6.2.6 (THE WILL OF BATTLE, stage 6): the Battle of Wills ({@code haki/BattleOfWills}) under the bar: a lane in the same iron and
 * gold, its timing region a band of one's own colour round a white-gold Perfect core, the indicator a white-hot needle crossing it with
 * a short glow behind; one's press marked where it fell (at once, as one sees it; coloured by its grade when the server's comes); the
 * grade rising over the lane (PERFECT, GOOD, MISSED); each side's six results as gems at the lane's ends, one's own on the left; "M1 ON
 * THE MARK" over the bar. The bar itself shows the pressure each side has built. An even contest ends in a DRAW.
 */
public final class ClashBarView {
    /** What the bar shows. */
    public static final class State {
        /** -1 (all the foe's) .. 1 (all one's own), 0 at the start. */
        public double mine;
        public int myColor = 0xFFE0242C;
        public int foeColor = 0xFF2A7BFF;
        public String myName = "You";
        public String foeName = "Foe";
        /** 0..1: the bar growing in out of the collision. */
        public double shown = 1.0;
        /** Ticks since the clash began (drives the bar's life), with the partial tick. */
        public double age;
        /** 0..1: how fresh one's last tap is (1 the moment it lands). */
        public double tap;
        /** Seconds left. */
        public int left = 15;
        /** 1 won, -1 lost, 0 still on. */
        public int won;
        /** 4.4.6: ticks since the bar reached a side (with the partial tick; below 0 not yet): it shatters (haki/ClashFinale). */
        public double since = -1.0;
        /** 6.2.6: the Battle of Wills' lane is shown (the contest has begun). */
        public boolean lane;
        /** The indicator's place in the lane (0 to 1), the timing region's middle, its Perfect and Good half widths (shares of the lane). */
        public double indicator;
        public double target = 0.6;
        public double perfect = 0.075;
        public double good = 0.175;
        /** The opportunity now (0 to 5), and how many there are. */
        public int opportunity;
        public int opportunities = 6;
        /** Each side's grades so far (codes: 0 none, 1 missed, 2 good, 3 perfect). */
        public int[] myGrades = new int[6];
        public int[] foeGrades = new int[6];
        /** Where in the lane one pressed this opportunity (below 0: not yet), and its grade once the server's has come (0: waiting). */
        public double pressedAt = -1.0;
        public int pressedGrade;
        /** The last grade one was given (code) and ticks since (the word rising over the lane), and where it was (lane share). */
        public int popGrade;
        public double popSince = -1.0;
        public double popAt = 0.5;
        /** The contest ended even. */
        public boolean draw;
    }

    static final int INK = 0xFF07050A;
    static final int IRON = 0xFF1C1822;
    static final int IRON_HI = 0xFF3A3442;
    static final int GOLD = 0xFFE2B04A;
    static final int GOLD_DEEP = 0xFF9A6A1E;
    static final int WHITE = 0xFFFFFFFF;

    private ClashBarView() {
    }

    /** The bar's half width on a screen {@code width} GUI pixels wide. */
    public static int halfWidth(int width) {
        return Math.max(70, Math.min(150, (int) (width * 0.34)));
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        if (s.won != 0 && s.since >= 0.0) {
            shatter(c, width, height, s);
            return;
        }
        double shown = clamp(s.shown, 0.0, 1.0);
        if (shown <= 0.0) {
            return;
        }
        int cx = width / 2;
        int cy = (int) (height * 0.72);
        int half = (int) Math.round(halfWidth(width) * ease(shown));
        int barH = 14;
        int top = cy - barH / 2;
        int bottom = top + barH;
        int left = cx - half;
        int right = cx + half;
        int alpha = (int) (255 * shown);
        c.batch(() -> {
            // a dark band behind it all, fading out toward its edges, so it reads over any sky
            for (int k = 0; k < 10; k++) {
                c.fill(left - 46 + k * 4, top - 46 + k * 2, right + 46 - k * 4, bottom + 24 - k, 14 << 24);
            }
            frame(c, left, top, right, bottom, cx, s.age, s.tap);
            fills(c, left, top, right, bottom, s);
            spikes(c, left, right, cy, barH);
            gem(c, left - 3, cy, s.myColor, s.age);
            gem(c, right + 3, cy, s.foeColor, s.age + 7);
            medallion(c, cx, top, s.age, s.tap);
        });
        // the words: TAP M1 over it (or how it ended), the time left and the two names under it
        if (s.draw) {
            outlined(c, "DRAW", cx, top - 38, withAlpha(0xFFE8E0D0, alpha), 2.0F);
        } else if (s.won == 0) {
            float pulse = (float) (1.0 + 0.16 * s.tap + 0.04 * Math.sin(s.age * 0.5));
            int glow = mix(GOLD, WHITE, 0.55 * s.tap);
            int y = top - 36;
            String words = s.lane ? "M1 ON THE MARK" : "BATTLE OF WILLS";
            outlined(c, words, cx, y, withAlpha(glow, alpha), 1.4F * pulse);
            int reach = (int) (c.width(words) * 0.7F * pulse) + 8;
            double bob = 2.0 * Math.sin(s.age * 0.6);
            chevrons(c, (int) (cx - reach - bob), y + 5, 1, withAlpha(GOLD, alpha));
            chevrons(c, (int) (cx + reach + bob), y + 5, -1, withAlpha(GOLD, alpha));
        } else {
            boolean won = s.won > 0;
            outlined(c, won ? "VICTORY" : "DEFEATED", cx, top - 38, withAlpha(won ? GOLD : 0xFFB8B0C0, alpha), 2.0F);
        }
        if (s.lane && s.won == 0 && !s.draw) {
            lane(c, cx, bottom + LANE_GAP, half, s, alpha);
        }
        String mine = c.fit(s.myName, half - 16);
        String foe = c.fit(s.foeName, half - 16);
        // with the lane, the names go under it (the space between the bar and the lane is the grades')
        boolean laneOn = s.lane && s.won == 0 && !s.draw;
        int names = laneOn ? bottom + LANE_GAP + LANE_H + 8 : bottom + 8;
        c.text(mine, left + 6, names, withAlpha(mix(s.myColor, WHITE, 0.45), alpha), true);
        c.text(foe, right - 6 - c.width(foe), names, withAlpha(mix(s.foeColor, WHITE, 0.45), alpha), true);
    }

    /** The lane's height and how much narrower than the bar it is. */
    static final int LANE_H = 9;
    static final int LANE_GAP = 26;
    static final double LANE_SHARE = 0.86;

    /**
     * 6.2.6: the Battle of Wills' lane, its top at {@code top}: the iron frame, the timing region (one's colour round a white-gold Perfect
     * core), the indicator, one's press, the grade rising, both sides' results at its ends.
     */
    static void lane(UiCanvas c, int cx, int top, int barHalf, State s, int alpha) {
        int half = (int) Math.round(barHalf * LANE_SHARE);
        int left = cx - half;
        int right = cx + half;
        int bottom = top + LANE_H;
        int span = right - left;
        double ind = clamp(s.indicator, 0.0, 1.0);
        c.batch(() -> {
            // the frame: a dark iron rail, a gold hairline above and below, rivets
            c.fill(left - 4, top - 3, right + 4, bottom + 3, withAlpha(0xD0000000, alpha));
            c.fill(left - 3, top - 2, right + 3, bottom + 2, withAlpha(IRON, alpha));
            c.fill(left - 2, top - 1, right + 2, top, withAlpha(GOLD_DEEP, alpha));
            c.fill(left - 2, bottom, right + 2, bottom + 1, withAlpha(GOLD_DEEP, alpha));
            c.fill(left, top, right, bottom, withAlpha(INK, alpha));
            // the timing region: the Good band in one's colour, the Perfect core white-gold, gilt edges
            int g0 = (int) Math.round(left + span * clamp(s.target - s.good, 0.0, 1.0));
            int g1 = (int) Math.round(left + span * clamp(s.target + s.good, 0.0, 1.0));
            int p0 = (int) Math.round(left + span * clamp(s.target - s.perfect, 0.0, 1.0));
            int p1 = (int) Math.round(left + span * clamp(s.target + s.perfect, 0.0, 1.0));
            double breathe = 0.85 + 0.15 * Math.sin(s.age * 0.45);
            c.gradient(g0, top + 1, g1, bottom - 1, withAlpha(mix(s.myColor, WHITE, 0.15), (int) (alpha * 0.85)),
                withAlpha(scale(s.myColor, 0.55), (int) (alpha * 0.85)));
            c.gradient(p0, top, p1, bottom, withAlpha(mix(GOLD, WHITE, 0.55 * breathe), alpha), withAlpha(GOLD, alpha));
            c.fill(p0 - 1, top - 2, p0, bottom + 2, withAlpha(GOLD, alpha));
            c.fill(p1, top - 2, p1 + 1, bottom + 2, withAlpha(GOLD, alpha));
            c.fill(g0, top - 1, g0 + 1, bottom + 1, withAlpha(mix(s.myColor, WHITE, 0.4), alpha));
            c.fill(g1 - 1, top - 1, g1, bottom + 1, withAlpha(mix(s.myColor, WHITE, 0.4), alpha));
            // ticks along the rail
            for (int k = 1; k < 10; k++) {
                int x = left + span * k / 10;
                if (x < g0 || x > g1) {
                    c.fill(x, bottom - 2, x + 1, bottom, withAlpha(IRON_HI, alpha));
                }
            }
            // one's press, where it fell: white while the server's grade is on its way, then the grade's colour
            if (s.pressedAt >= 0.0) {
                float px = (float) (left + span * clamp(s.pressedAt, 0.0, 1.0));
                int col = s.pressedGrade == 0 ? WHITE : gradeColor(s.pressedGrade, s.myColor);
                float my = (top + bottom) / 2.0F;
                c.shape(new float[] {px - 4, px, px + 4, px}, new float[] {my, top - 5, my, bottom + 5}, withAlpha(INK, alpha));
                c.shape(new float[] {px - 2.5F, px, px + 2.5F, px}, new float[] {my, top - 3.5F, my, bottom + 3.5F}, withAlpha(col, alpha));
            }
            // the indicator: a short glow behind it, a white-hot needle over an ink outline
            float ix = (float) (left + span * ind);
            for (int k = 0; k < 6; k++) {
                float tx = ix - k * 3;
                if (tx > left) {
                    c.fill((int) tx - 3, top + 2, (int) tx, bottom - 2, withAlpha(mix(GOLD, WHITE, 0.75), (int) (alpha * 0.3 * (1.0 - k / 6.0))));
                }
            }
            c.shape(new float[] {ix - 2.5F, ix + 2.5F, ix + 2.5F, ix - 2.5F}, new float[] {top - 5, top - 5, bottom + 5, bottom + 5},
                withAlpha(INK, alpha));
            c.shape(new float[] {ix - 1.2F, ix + 1.2F, ix + 1.2F, ix - 1.2F}, new float[] {top - 4, top - 4, bottom + 4, bottom + 4},
                withAlpha(WHITE, alpha));
            c.shape(new float[] {ix - 3.5F, ix + 3.5F, ix}, new float[] {top - 8, top - 8, top - 3}, withAlpha(WHITE, alpha));
            c.shape(new float[] {ix - 3.5F, ix, ix + 3.5F}, new float[] {bottom + 8, bottom + 3, bottom + 8}, withAlpha(WHITE, alpha));
            // both sides' results: one's own gems from the left end, the foe's from the right; the one now ringed
            for (int k = 0; k < s.opportunities; k++) {
                pip(c, left - 14 - (s.opportunities - 1 - k) * 9, (top + bottom) / 2, s.myGrades[k], s.myColor, k == s.opportunity, alpha);
                pip(c, right + 14 + k * 9, (top + bottom) / 2, s.foeGrades[k], s.foeColor, false, alpha);
            }
        });
        // the grade, rising over the lane where it was pressed, fading
        if (s.popSince >= 0.0 && s.popSince < POP && s.popGrade > 0) {
            double u = s.popSince / POP;
            int a = (int) (alpha * (u < 0.7 ? 1.0 : 1.0 - (u - 0.7) / 0.3));
            float grow = (float) (s.popSince < 2.0 ? 0.8 + 0.4 * s.popSince / 2.0 : 1.2 - 0.1 * Math.min(1.0, (s.popSince - 2.0) / 4.0));
            int x = (int) Math.round(left + span * clamp(s.popAt, 0.15, 0.85));
            int y = (int) (top - 17 - 4 * u);
            String word = s.popGrade == 3 ? "PERFECT" : s.popGrade == 2 ? "GOOD" : "MISSED";
            outlined(c, word, x, y, withAlpha(gradeColor(s.popGrade, s.myColor), a), (s.popGrade == 3 ? 1.15F : 1.0F) * grow);
        }
        String count = Math.min(s.opportunity + 1, s.opportunities) + " / " + s.opportunities;
        c.centered(count, cx, bottom + 10, withAlpha(0xFFD8D0C0, alpha), true);
    }

    /** Ticks a grade's word rises over the lane. */
    static final double POP = 16.0;

    /** A grade's colour: Perfect white-gold, Good one's own colour lit, Missed ash. */
    static int gradeColor(int grade, int color) {
        return grade == 3 ? mix(GOLD, WHITE, 0.45) : grade == 2 ? mix(color, WHITE, 0.45) : 0xFF9A929E;
    }

    /** One result gem: empty iron before its opportunity, ash for a miss, the side's colour for Good, white-gold for Perfect. */
    static void pip(UiCanvas c, int x, int y, int grade, int color, boolean now, int alpha) {
        c.shape(new float[] {x - 4.5F, x, x + 4.5F, x}, new float[] {y, y - 4.5F, y, y + 4.5F}, withAlpha(INK, alpha));
        int fill = grade == 0 ? IRON_HI : gradeColor(grade, color);
        if (grade == 2) {
            fill = mix(color, WHITE, 0.2);
        }
        c.shape(new float[] {x - 3, x, x + 3, x}, new float[] {y, y - 3, y, y + 3}, withAlpha(fill, alpha));
        if (grade == 3) {
            c.shape(new float[] {x - 1.2F, x, x + 1.2F, x}, new float[] {y, y - 1.2F, y, y + 1.2F}, withAlpha(WHITE, alpha));
        }
        if (now && grade == 0) {
            c.shape(new float[] {x - 1.5F, x, x + 1.5F, x}, new float[] {y, y - 1.5F, y, y + 1.5F}, withAlpha(GOLD, alpha));
        }
    }

    /** Ticks the bar cracks before it bursts; how long its pieces fly. */
    static final double CRACK = 4.0;
    static final double FLY = 16.0;

    /**
     * 4.4.6: the bar shattering, {@code s.since} ticks after it reached a side: cracks running out of the struck end (the loser's), the
     * bar flaring white; then it bursts into its pieces, flung out from there, spinning, falling, fading, with white glints.
     */
    static void shatter(UiCanvas c, int width, int height, State s) {
        double t = s.since;
        if (t > CRACK + FLY) {
            return;
        }
        int cx = width / 2;
        int cy = (int) (height * 0.72);
        int half = halfWidth(width);
        int barH = 14;
        int top = cy - barH / 2;
        int bottom = top + barH;
        int left = cx - half;
        int right = cx + half;
        int winner = s.won > 0 ? s.myColor : s.foeColor;
        // the struck end: the loser's (one's foe's end on the right when one won)
        int ox = s.won > 0 ? right : left;
        int way = s.won > 0 ? -1 : 1;
        if (t < CRACK) {
            double k = t / CRACK;
            State whole = new State();
            whole.mine = s.won > 0 ? 1.0 : -1.0;
            whole.myColor = s.myColor;
            whole.foeColor = s.foeColor;
            whole.age = s.age;
            whole.won = 0;
            c.batch(() -> {
                frame(c, left, top, right, bottom, cx, s.age, 1.0);
                fills(c, left, top, right, bottom, whole);
                spikes(c, left, right, cy, barH);
                gem(c, left - 3, cy, s.myColor, s.age);
                gem(c, right + 3, cy, s.foeColor, s.age + 7);
                medallion(c, cx, top, s.age, 1.0);
                // the cracks: jagged white lines running out of the struck end across the bar, longer each tick
                java.util.SplittableRandom r = new java.util.SplittableRandom(0x5348_4154L);
                for (int n = 0; n < 7; n++) {
                    double angle = (n - 3) * 0.32 + r.nextDouble() * 0.2;
                    double reach = (0.25 + 0.75 * k) * (half * 2.0 + 20) * (0.45 + 0.55 * r.nextDouble());
                    float x = ox;
                    float y = cy + (float) ((r.nextDouble() - 0.5) * 6);
                    double done = 0;
                    while (done < reach) {
                        double step = 6 + r.nextDouble() * 8;
                        double a = angle + (r.nextDouble() - 0.5) * 0.9;
                        float nx = (float) (x + way * Math.cos(a) * step);
                        float ny = (float) (y + Math.sin(a) * step * 0.5);
                        ny = (float) clamp(ny, top - 6, bottom + 6);
                        line(c, x, y, nx, ny, 1.6F, withAlpha(WHITE, 240));
                        x = nx;
                        y = ny;
                        done += step;
                    }
                }
                // the bar flaring white as it gives, brightest at the struck end
                int glow = withAlpha(mix(winner, WHITE, 0.75), (int) (190 * k * k));
                c.gradient(left, top, right, bottom, glow, withAlpha(glow, (int) (120 * k * k)));
                int hx0 = way > 0 ? ox : ox - half;
                int hx1 = way > 0 ? ox + half : ox;
                c.fill(hx0, top, hx1, bottom, withAlpha(WHITE, (int) (140 * k * k)));
            });
            return;
        }
        double u = t - CRACK;
        double fade = 1.0 - clamp((u - FLY * 0.45) / (FLY * 0.55), 0.0, 1.0);
        c.batch(() -> {
            // the burst: a white streak along the bar's line, out of the struck end, gone in a few ticks
            if (u < 5.0) {
                double f = 1.0 - u / 5.0;
                int reach = (int) ((half * 2 + 60) * (0.4 + 0.6 * u / 5.0));
                // a lens of light from the struck end along the bar, tapering to points
                float far = ox + way * reach;
                float back = ox - way * 10;
                float thick = (float) (9 * f) + 1;
                c.shape(new float[] {back, ox, far, ox}, new float[] {cy, cy - thick, cy, cy + thick},
                    withAlpha(mix(winner, WHITE, 0.6), (int) (200 * f)));
                c.shape(new float[] {back, ox, far, ox}, new float[] {cy, cy - 1.5F, cy, cy + 1.5F}, withAlpha(WHITE, (int) (255 * f)));
            }
            // the pieces: the bar cut into columns of uneven width, each broken into shards round a point inside it (glass breaking)
            java.util.SplittableRandom r = new java.util.SplittableRandom(0x5348_4152_4453L);
            float y0 = top - 6;
            float y1 = bottom + 6;
            float x = left - 12;
            float lastTop = y0;
            float lastBottom = y1;
            while (x < right + 12) {
                float nx = (float) Math.min(right + 12, x + 9 + r.nextDouble() * 18);
                float topR = y0 + (float) (r.nextDouble() * 3);
                float botR = y1 - (float) (r.nextDouble() * 3);
                float px = (float) (x + (nx - x) * (0.3 + 0.4 * r.nextDouble()));
                float py = (float) (cy + (r.nextDouble() - 0.5) * 8);
                float[][] corners = {{x, lastTop}, {nx, topR}, {nx, botR}, {x, lastBottom}};
                for (int k = 0; k < 4; k++) {
                    float[] p0 = corners[k];
                    float[] p1 = corners[(k + 1) % 4];
                    float[] xs = {p0[0], p1[0], px};
                    float[] ys = {p0[1], p1[1], py};
                    int col = k == 0 ? mix(winner, WHITE, 0.35) : k == 2 ? scale(winner, 0.55) : winner;
                    piece(c, xs, ys, ox, cy, way, u, r, col, fade, k == 0 || k == 2);
                }
                x = nx;
                lastTop = topR;
                lastBottom = botR;
            }
            // the gems and the crowned medallion, flung too
            for (int g = 0; g < 3; g++) {
                float gx = g == 0 ? left - 3 : g == 1 ? right + 3 : cx;
                float gy = g == 2 ? top - 6 : cy;
                float size = g == 2 ? 10 : 7;
                float[] xs = {gx - size, gx, gx + size, gx};
                float[] ys = {gy, gy - size, gy, gy + size};
                piece(c, xs, ys, ox, cy, way, u, r, g == 0 ? s.myColor : g == 1 ? s.foeColor : GOLD, fade, true);
            }
            // glints: white sparks thrown out of the break
            for (int n = 0; n < 22; n++) {
                double a = r.nextDouble() * Math.PI * 2.0;
                double speed = 3.0 + r.nextDouble() * 6.0;
                double life = clamp(u / (6.0 + r.nextDouble() * 8.0), 0.0, 1.0);
                if (life >= 1.0) {
                    continue;
                }
                float gx = (float) (ox + way * Math.abs(Math.cos(a)) * speed * u * 1.4);
                float gy = (float) (cy + Math.sin(a) * speed * u * 0.7 + 0.25 * u * u);
                float size = (float) (2.2 * (1.0 - life) + 0.4);
                c.shape(new float[] {gx - size, gx, gx + size, gx}, new float[] {gy, gy - size * 1.6F, gy, gy + size * 1.6F},
                    withAlpha(mix(winner, WHITE, 0.75), (int) (255 * (1.0 - life))));
            }
        });
    }

    /**
     * One piece of the shattered bar (its outline at rest: {@code xs}, {@code ys}), {@code u} ticks after the burst: blown away from the
     * struck end ({@code ox}, {@code oy}; {@code way} the way along the bar from it), fastest near it, up and down off the bar's line,
     * its burst slowing as it goes, then falling, spinning about its middle; ink round it, its colour in it, gold on its outer edge.
     */
    static void piece(UiCanvas c, float[] xs, float[] ys, float ox, float oy, int way, double u, java.util.SplittableRandom r, int color,
                      double fade, boolean gilt) {
        float mx = 0;
        float my = 0;
        for (int i = 0; i < xs.length; i++) {
            mx += xs[i] / xs.length;
            my += ys[i] / xs.length;
        }
        double along = Math.abs(mx - ox);
        double near = Math.exp(-along / 140.0);
        double vx = way * (3.0 + 9.0 * near) * (0.6 + 0.8 * r.nextDouble());
        double vy = (my - oy) * 0.35 + (r.nextDouble() - 0.62) * 9.0 * (0.4 + near);
        double spin = (r.nextDouble() - 0.5) * 0.7;
        // the burst slows (it has spent itself in 4 ticks or so), then it falls
        double spent = 4.0 * (1.0 - Math.exp(-u / 4.0));
        double px = mx + vx * spent;
        double py = my + vy * spent + 0.28 * u * u;
        double angle = spin * u;
        double shrink = 1.0 - 0.3 * clamp(u / FLY, 0.0, 1.0);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        int n = xs.length;
        float[] ax = new float[n];
        float[] ay = new float[n];
        float[] ix = new float[n];
        float[] iy = new float[n];
        for (int i = 0; i < n; i++) {
            double lx = (xs[i] - mx) * shrink;
            double ly = (ys[i] - my) * shrink;
            ax[i] = (float) (px + lx * cos - ly * sin);
            ay[i] = (float) (py + lx * sin + ly * cos);
            ix[i] = (float) (px + (lx * cos - ly * sin) * 0.8);
            iy[i] = (float) (py + (lx * sin + ly * cos) * 0.8);
        }
        int alpha = (int) (255 * fade);
        if (alpha <= 0) {
            return;
        }
        c.shape(ax, ay, withAlpha(INK, alpha));
        c.shape(ix, iy, withAlpha(color, alpha));
        if (gilt) {
            line(c, ax[0], ay[0], ax[1], ay[1], 1.2F, withAlpha(GOLD, alpha));
        }
        double catchLight = Math.max(0.0, Math.sin(angle * 2.0 + mx * 0.1));
        if (catchLight > 0.6) {
            c.shape(ix, iy, withAlpha(WHITE, (int) (alpha * (catchLight - 0.6) * 1.5)));
        }
    }

    /** A line from (x0, y0) to (x1, y1), {@code w} thick. */
    static void line(UiCanvas c, float x0, float y0, float x1, float y1, float w, int argb) {
        double dx = x1 - x0;
        double dy = y1 - y0;
        double l = Math.max(1.0E-6, Math.hypot(dx, dy));
        float nx = (float) (-dy / l * w / 2.0);
        float ny = (float) (dx / l * w / 2.0);
        c.shape(new float[] {x0 + nx, x1 + nx, x1 - nx, x0 - nx}, new float[] {y0 + ny, y1 + ny, y1 - ny, y0 - ny}, argb);
    }

    /** Three gold chevrons pointing at the words ({@code way} 1 rightward). */
    static void chevrons(UiCanvas c, int x, int y, int way, int argb) {
        for (int k = 0; k < 3; k++) {
            float bx = x - way * k * 5;
            int a = (int) (((argb >>> 24) & 255) * (1.0 - k * 0.3));
            c.shape(new float[] {bx - way * 3, bx + way * 1, bx - way * 3, bx - way * 1}, new float[] {y - 4, y, y + 4, y}, a << 24 | argb & 0xFFFFFF);
        }
    }

    /** A cut gem at the end of the bar in a fighter's colour, catching the light. */
    static void gem(UiCanvas c, int x, int y, int color, double age) {
        c.shape(new float[] {x - 8, x, x + 8, x}, new float[] {y, y - 9, y, y + 9}, INK);
        c.shape(new float[] {x - 6, x, x + 6, x}, new float[] {y, y - 7, y, y + 7}, GOLD);
        c.shape(new float[] {x - 4.5F, x, x + 4.5F, x}, new float[] {y, y - 5.5F, y, y + 5.5F}, scale(color, 0.7));
        c.shape(new float[] {x - 4.5F, x, x, x - 1}, new float[] {y, y - 5.5F, y, y + 1}, mix(color, WHITE, 0.35));
        double glint = 0.5 + 0.5 * Math.sin(age * 0.25);
        c.shape(new float[] {x - 2, x - 1, x, x - 1}, new float[] {y - 2, y - 3.5F, y - 2, y - 0.5F}, withAlpha(WHITE, (int) (120 + 135 * glint)));
    }

    /** The medallion over the middle of the bar: black and gold, the crown of spikes on it, white-hot as a tap lands. */
    static void medallion(UiCanvas c, int cx, int top, double age, double tap) {
        int y = top - 6;
        c.shape(new float[] {cx - 11, cx, cx + 11, cx}, new float[] {y, y - 11, y, y + 11}, INK);
        c.shape(new float[] {cx - 9, cx, cx + 9, cx}, new float[] {y, y - 9, y, y + 9}, GOLD_DEEP);
        c.shape(new float[] {cx - 7, cx, cx + 7, cx}, new float[] {y, y - 7, y, y + 7}, IRON);
        crown(c, cx, y + 3, age, tap);
        c.fill(cx - 1, top, cx + 1, top + 14, 0x60FFFFFF);
    }

    /** The black iron frame round the bar, its double gold inlay, rivets, a light running along it; brighter as a tap lands. */
    static void frame(UiCanvas c, int left, int top, int right, int bottom, int cx, double age, double tap) {
        int pad = 5;
        float mid = (top + bottom) / 2.0F;
        c.shape(new float[] {left - pad - 7, left - pad, right + pad, right + pad + 7, right + pad, left - pad},
            new float[] {mid, top - pad, top - pad, mid, bottom + pad, bottom + pad}, 0xD0000000);
        c.shape(new float[] {left - pad - 5, left - pad + 1, right + pad - 1, right + pad + 5, right + pad - 1, left - pad + 1},
            new float[] {mid, top - pad + 1, top - pad + 1, mid, bottom + pad - 1, bottom + pad - 1}, IRON);
        int gold = mix(GOLD, WHITE, 0.6 * tap);
        // the outer inlay on the iron, the inner one round the bar
        c.fill(left - pad + 2, top - pad + 2, right + pad - 2, top - pad + 3, mix(GOLD_DEEP, gold, 0.5));
        c.fill(left - pad + 2, bottom + pad - 3, right + pad - 2, bottom + pad - 2, GOLD_DEEP);
        c.fill(left - 2, top - 2, right + 2, top - 1, gold);
        c.fill(left - 2, bottom + 1, right + 2, bottom + 2, GOLD_DEEP);
        c.fill(left - 2, top - 1, left - 1, bottom + 1, GOLD_DEEP);
        c.fill(right + 1, top - 1, right + 2, bottom + 1, GOLD_DEEP);
        for (int x = left + 12; x < right - 8; x += 24) {
            if (Math.abs(x - cx) > 14) {
                c.fill(x, top - pad + 1, x + 1, top - pad + 2, IRON_HI);
                c.fill(x, bottom + pad - 2, x + 1, bottom + pad - 1, IRON_HI);
            }
        }
        double run = (age * 3.0) % Math.max(1, right - left + 40) - 20;
        int sx = (int) (left + run);
        if (sx > left && sx < right - 10) {
            c.fill(sx, top - 2, sx + 10, top - 1, 0xFFFFF1C8);
            c.fill(sx + 3, top - 2, sx + 6, top - 1, WHITE);
        }
        c.fill(left, top, right, bottom, INK);
    }

    /** The two colours: one's own from the left, the foe's from the right, a jagged white-hot seam where they meet. */
    static void fills(UiCanvas c, int left, int top, int right, int bottom, State s) {
        double t = (clamp(s.mine, -1.0, 1.0) + 1.0) / 2.0;
        int seam = (int) Math.round(left + (right - left) * t);
        int h = bottom - top;
        if (seam > left) {
            c.gradient(left, top, seam, bottom, mix(s.myColor, WHITE, 0.25), scale(s.myColor, 0.55));
            streaks(c, left, top, seam, bottom, s.age, 1, s.myColor);
        }
        if (seam < right) {
            c.gradient(seam, top, right, bottom, mix(s.foeColor, WHITE, 0.25), scale(s.foeColor, 0.55));
            streaks(c, seam, top, right, bottom, s.age, -1, s.foeColor);
        }
        // the gloss along the top third
        c.fill(left, top + 1, right, top + Math.max(2, h / 3), 0x30FFFFFF);
        c.fill(left, bottom - 1, right, bottom, 0x50000000);
        if (seam > left && seam < right) {
            // the seam: a zig-zag of white-hot light, ink either side, flickering
            int jag = (int) (Math.floor(s.age * 2.0) % 3);
            float[] xs = {seam - 2, seam + 2 + jag - 1, seam - 1, seam + 3, seam, seam - 3 + jag, seam + 1};
            float[] ys = {top - 3, top + h * 0.3F, top + h * 0.45F, top + h * 0.7F, bottom + 3, top + h * 0.6F, top + h * 0.35F};
            c.shape(new float[] {seam - 4, seam + 4, seam + 4, seam - 4}, new float[] {top, top, bottom, bottom}, 0x90FFFFFF);
            c.shape(xs, ys, WHITE);
            sparks(c, seam, (top + bottom) / 2, s.age, s.myColor, s.foeColor);
        }
    }

    /** Light moving along a fill toward the seam ({@code way} 1 rightward, -1 leftward). */
    static void streaks(UiCanvas c, int x0, int top, int x1, int bottom, double age, int way, int color) {
        int span = x1 - x0;
        if (span < 6) {
            return;
        }
        int light = withAlpha(mix(color, WHITE, 0.7), 110);
        for (int k = 0; k < 4; k++) {
            double p = ((age * 4.0 + k * 37.0) % 60.0) / 60.0;
            int x = way > 0 ? (int) (x0 + span * p) : (int) (x1 - span * p);
            int len = 6 + k * 2;
            int from = way > 0 ? x - len : x;
            int to = way > 0 ? x : x + len;
            from = Math.max(x0, from);
            to = Math.min(x1, to);
            if (to > from) {
                int row = top + 2 + (k % 3) * Math.max(1, (bottom - top - 4) / 3);
                c.fill(from, row, to, row + 1, light);
            }
        }
    }

    /** Sparks thrown out of the seam, both colours. */
    static void sparks(UiCanvas c, int x, int y, double age, int a, int b) {
        for (int k = 0; k < 8; k++) {
            double life = ((age * 0.9 + k * 0.37) % 1.0);
            double angle = k * 2.399963 + Math.floor(age * 0.9 + k * 0.37) * 1.7;
            double r = 4 + life * 16;
            float sx = (float) (x + Math.cos(angle) * r);
            float sy = (float) (y + Math.sin(angle) * r * 0.6);
            float size = (float) (1.6 * (1.0 - life) + 0.4);
            int col = withAlpha(mix(k % 2 == 0 ? a : b, WHITE, 0.5), (int) (230 * (1.0 - life)));
            c.shape(new float[] {sx - size, sx, sx + size, sx}, new float[] {sy, sy - size, sy, sy + size}, col);
        }
    }

    /** The spiked ends of the frame. */
    static void spikes(UiCanvas c, int left, int right, int cy, int barH) {
        for (int side = -1; side <= 1; side += 2) {
            int x = side < 0 ? left - 10 : right + 10;
            c.shape(new float[] {x, x + side * 16, x}, new float[] {cy - 7, cy, cy + 7}, INK);
            c.shape(new float[] {x, x + side * 12, x}, new float[] {cy - 4, cy, cy + 4}, GOLD_DEEP);
            c.shape(new float[] {x, x + side * 9, x}, new float[] {cy - 2, cy, cy}, GOLD);
        }
    }

    /** The crown of spikes over the middle of the frame: the Haki's mark, brighter with each tap. */
    static void crown(UiCanvas c, int cx, int top, double age, double tap) {
        int base = top;
        int n = 5;
        float[] xs = new float[n * 2 + 2];
        float[] ys = new float[n * 2 + 2];
        xs[0] = cx - 6;
        ys[0] = base;
        for (int i = 0; i < n; i++) {
            float x = cx - 6 + 12.0F * (i + 0.5F) / n;
            float tall = (i == n / 2 ? 8 : i % 2 == 0 ? 5 : 6) + (float) (tap * 2);
            xs[1 + i * 2] = x;
            ys[1 + i * 2] = base - tall;
            xs[2 + i * 2] = cx - 6 + 12.0F * (i + 1) / n;
            ys[2 + i * 2] = base - 1.5F;
        }
        xs[n * 2 + 1] = cx + 6;
        ys[n * 2 + 1] = base;
        c.shape(xs, ys, 0xFF000000);
        // the gold inside it, and the heart of it white-hot when a tap lands
        float[] gx = xs.clone();
        float[] gy = ys.clone();
        for (int i = 0; i < gx.length; i++) {
            gx[i] = cx + (gx[i] - cx) * 0.75F;
            gy[i] = base - 1 + (gy[i] - base) * 0.75F;
        }
        c.shape(gx, gy, mix(GOLD, WHITE, 0.6 * tap));
        c.shape(new float[] {cx - 1.5F, cx, cx + 1.5F, cx}, new float[] {base - 2.5F, base - 5, base - 2.5F, base}, mix(0xFF1A0A0A, WHITE, 0.3 + 0.7 * tap));
    }

    /** Big words with a black outline round them. */
    static void outlined(UiCanvas c, String text, int cx, int y, int argb, float factor) {
        int ink = argb & 0xFF000000 | 0x07050A;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    c.bigCentered(text, cx + dx, y + dy, ink, false, factor);
                }
            }
        }
        c.bigCentered(text, cx, y, argb, false, factor);
    }

    static double ease(double t) {
        return 1.0 - Math.pow(1.0 - t, 3.0);
    }

    static double clamp(double x, double lo, double hi) {
        return Math.max(lo, Math.min(hi, x));
    }

    static int withAlpha(int argb, int alpha) {
        int a = (int) Math.round(((argb >>> 24) & 255) * clamp(alpha, 0, 255) / 255.0);
        return a << 24 | argb & 0xFFFFFF;
    }

    static int scale(int argb, double k) {
        int r = (int) Math.min(255, ((argb >> 16) & 255) * k);
        int g = (int) Math.min(255, ((argb >> 8) & 255) * k);
        int b = (int) Math.min(255, (argb & 255) * k);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    static int mix(int a, int b, double t) {
        t = clamp(t, 0.0, 1.0);
        int ar = (a >> 16) & 255;
        int ag = (a >> 8) & 255;
        int ab = a & 255;
        int br = (b >> 16) & 255;
        int bg = (b >> 8) & 255;
        int bb = b & 255;
        int aa = (a >>> 24) & 255;
        int ba = (b >>> 24) & 255;
        return (int) (aa + (ba - aa) * t) << 24 | (int) (ar + (br - ar) * t) << 16 | (int) (ag + (bg - ag) * t) << 8 | (int) (ab + (bb - ab) * t);
    }
}
