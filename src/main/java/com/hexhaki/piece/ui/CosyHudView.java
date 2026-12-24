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

import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import java.util.ArrayList;
import java.util.List;

/**
 * What the screen shows in bed, in place of every other bar (pure, on any {@link UiCanvas}): seven quilted patches along the foot of the
 * screen, one a key, with what it does; the evening's five hearts over them; the ring that closes round a held patch, golden where letting
 * go is just right; what the spouse says, and what they wish for in a thought beside their face. N turns the patches over to the ways of
 * lying, a right click to what there is to say.
 */
public final class CosyHudView {
    /** Which patches are up. */
    public enum Row {
        TOUCH, LYING, WORDS,
        /** Under the open sky, looking up (stars/StarGame). */
        STARS
    }

    /** One patch: its picture (tools/cosy_art.py's order), its words. */
    public record Patch(int icon, String text) {
    }

    static final Patch[] TOUCH = {new Patch(0, "Pet hair"), new Patch(1, "Hold close"), new Patch(2, "Kiss"), new Patch(3, "Hold hands"),
        new Patch(4, "Tickle"), new Patch(5, "Turn over"), new Patch(6, "Get up")};
    static final Patch[] LYING = {new Patch(7, "Beside"), new Patch(8, "Behind"), new Patch(9, "Facing"), new Patch(10, "My chest"),
        new Patch(11, "Their lap"), new Patch(18, "Back"), new Patch(6, "Get up")};
    static final Patch[] WORDS = {new Patch(12, "I love you"), new Patch(13, "Your day?"), new Patch(14, "Thoughts?"), new Patch(15, "Whisper"),
        new Patch(16, "Hum a tune"), new Patch(17, "Sleep"), new Patch(18, "Back")};
    /** What there is to say in its place while the two of them can wish for one. */
    static final Patch BABY = new Patch(19, "Have a baby");
    public static final int BABY_KEY = 2;
    static final Patch[] STARS = {new Patch(20, "Draw"), new Patch(23, "Come closer"), new Patch(2, "Kiss"), new Patch(3, "Hold hands"), new Patch(21, "Wish"),
        new Patch(22, "Look at them"), new Patch(6, "Get up")};
    static final Patch CLOSER = new Patch(7, "Beside me");
    static final Patch ANOTHER = new Patch(20, "Another");
    static final Patch SKYWARD = new Patch(22, "Look up");
    /** What a touch key holds, what a lying key lies as. */
    private static final Act[] ACTS = {Act.HAIR, Act.SQUEEZE, Act.KISS, Act.HANDS, Act.TICKLE, null, null};
    private static final Posture[] LIES = {Posture.BACK, Posture.SPOON, Posture.FACE, Posture.CHEST, Posture.LAP, null, null};

    /** What there is to show. */
    public static final class State {
        public String name = "";
        public String[] keys = {"Z", "X", "C", "V", "B", "N", "M"};
        public Row row = Row.TOUCH;
        /** 0..1: the patches turned over (1 done). */
        public double turned = 1.0;
        public Posture lying = Posture.SPOON;
        public Act act = Act.NONE;
        public double age;
        public boolean held;
        /** 0..1 of the five hearts. */
        public double warmth;
        public CosyGame.Want want;
        /** 0..1: how much of the time to grant it is left. */
        public double left = 1.0;
        /** What they say now, and for how many ticks it has been up (negative: nothing). */
        public String said = "";
        public double saidFor = -1.0;
        /** A word over the hearts ("Just right!"), ticks since. */
        public String pop = "";
        public double popFor = -1.0;
        /** Holding the key that gets up (0..1). */
        public double rising;
        /** It is night: they can fall asleep. */
        public boolean night;
        public double time;
        /** 0..1: in and out with the scene. */
        public double shown = 1.0;
        /** They can wish for a baby. */
        public boolean baby;
        /** Under the blanket: nothing but what is said. */
        public boolean under;
        /** Out under the stars. What the first key can do there now: draw, or ask for another; whether there is one to wish on. */
        public boolean sky;
        public boolean draws;
        public boolean another;
        public boolean wish;
        /** A figure's name across the sky, ticks since (negative: none), and a word below it. */
        public String title = "";
        public String below = "";
        public double titleFor = -1.0;
        /** Where the hand is: the middle of the view (0: not shown), and whether it draws. */
        public double hand;
        public boolean drawing;
        /** The hint about the right button (the first moments). */
        public boolean hint = true;
    }

    static final String SHEET = "hexhaki:textures/piece/cosy/hud.png";
    static final int INK = 0xFF3A1822;
    static final int CREAM = 0xFFF7EAD6;
    static final int CREAM_LOW = 0xFFE6D0B4;
    static final int ROSE = 0xFFF4A3B1;
    static final int ROSE_LOW = 0xFFE27E94;
    static final int STITCH = 0xFFC98A86;
    static final int GOLD = 0xFFFFD166;
    static final int WINE = 0xFF6E2438;
    static final int PATCH = 26;
    static final int PITCH = 44;
    /** What it takes of the screen: to either side of the middle, and from the bottom up, three lines of theirs included. */
    public static final int HALF = 158;
    public static final int HIGH = 114;
    public static final int SAID = 110;
    /** A figure's name is up for so long (ticks). */
    public static final double TITLED = 130.0;

    private CosyHudView() {
    }

    public static Patch[] patches(Row row) {
        return switch (row) {
            case TOUCH -> TOUCH;
            case LYING -> LYING;
            case WORDS -> WORDS;
            case STARS -> STARS;
        };
    }

    public static Act act(int key) {
        return ACTS[key];
    }

    public static Posture lying(int key) {
        return LIES[key];
    }

    /** Which patch of {@code row} leads to {@code want}, or -1. */
    static int leads(Row row, CosyGame.Want want) {
        if (want == null) {
            return -1;
        }
        if (row == Row.TOUCH) {
            for (int i = 0; i < 5; i++) {
                if (want.act == ACTS[i] && want.act != null) {
                    return i;
                }
            }
            return want.lying != null ? 5 : -1;
        }
        if (row == Row.LYING) {
            for (int i = 0; i < 5; i++) {
                if (want.lying == LIES[i] && want.lying != null) {
                    return i;
                }
            }
            return want.lying == null ? 5 : -1;
        }
        return want == CosyGame.Want.WORDS ? 0 : want == CosyGame.Want.HUM ? 4 : 6;
    }

    static boolean open(State s, int key) {
        if (s.row == Row.STARS) {
            return key == 0 ? s.draws || s.another : key != 4 || s.wish;
        }
        return !(s.row == Row.WORDS && key == 5 && !s.night) && !(s.row == Row.LYING && LIES[key] == s.lying);
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        double k = CosyScene.smooth(s.shown);
        if (k <= 0.01) {
            return;
        }
        int pitch = Math.min(PITCH, (width - 24) / 7);
        int left = width / 2 - pitch * 7 / 2;
        int top = height - 42 + (int) Math.round((1.0 - k) * 60.0);
        if (s.under) {
            said(c, width, height - 34, s);
            return;
        }
        // the light goes down toward the foot of the screen, so that the patches read over anything
        c.gradient(0, top - 46, width, height, 0x00200A12, 0xB4200A12);
        Patch[] row = patches(s.row);
        int wanted = leads(s.row, s.want);
        double flip = CosyScene.smooth(s.turned);
        for (int i = 0; i < 7; i++) {
            int x = left + i * pitch + (pitch - PATCH) / 2;
            Act does = s.row == Row.STARS ? i == 2 ? Act.KISS : i == 3 ? Act.HANDS : null : ACTS[i];
            boolean on = (s.row == Row.TOUCH || s.row == Row.STARS) && s.held && does != null && does == s.act || s.row == Row.STARS && i == 0 && s.drawing;
            boolean here = s.row == Row.LYING && LIES[i] == s.lying && LIES[i] != null;
            // each turns over a moment after the one before it
            double own = Math.max(0.0, Math.min(1.0, flip * 1.6 - i * 0.1));
            patch(c, x, top, patch(s, row, i), s, i, on, here, i == wanted || s.row == Row.STARS && i == 4 && s.wish, open(s, i), own);
        }
        if (s.row == Row.STARS) {
            hand(c, width, height, s);
        }
        title(c, width, height, s);
        hearts(c, width / 2, top - 19, s);
        said(c, width, top - 36, s);
        if (s.want != null) {
            wish(c, width, height, s);
        }
        if (s.hint && (s.row == Row.TOUCH || s.row == Row.STARS)) {
            c.bigText("Right click: talk", width / 2 + 44, top - 15, 0xFFD9B8B0, true, 0.8F);
        }
    }

    /** What is on patch {@code i} as things stand. */
    private static Patch patch(State s, Patch[] row, int i) {
        if (s.row == Row.WORDS && s.baby && i == BABY_KEY) {
            return BABY;
        }
        if (s.row == Row.TOUCH && s.sky && i == 5) {
            return SKYWARD;
        }
        if (s.row == Row.STARS && i == 0 && s.another) {
            return ANOTHER;
        }
        return s.row == Row.STARS && i == 1 && s.lying == Posture.CHEST ? CLOSER : row[i];
    }

    /** The hand in the sky: a soft dot where one looks, a ring round it while it draws. */
    private static void hand(UiCanvas c, int width, int height, State s) {
        if (s.hand <= 0.02) {
            return;
        }
        int a = (int) (200 * Math.min(1.0, s.hand));
        float x = width / 2.0F;
        float y = height / 2.0F;
        PirateUi.circle(c, x, y, s.drawing ? 1.8F : 1.3F, a << 24 | 0xFFF1CF);
        if (s.drawing) {
            for (int i = 0; i < 12; i++) {
                double p = i * Math.PI / 6.0;
                double q = (i + 1) * Math.PI / 6.0;
                PirateUi.line(c, (float) (x + 5.0 * Math.sin(p)), (float) (y - 5.0 * Math.cos(p)), (float) (x + 5.0 * Math.sin(q)), (float) (y - 5.0 * Math.cos(q)), 0.8F,
                    a * 3 / 4 << 24 | 0xFFD98A);
            }
        }
    }

    /** The name of what is up there. */
    private static void title(UiCanvas c, int width, int height, State s) {
        if (s.titleFor < 0.0 || s.titleFor > TITLED || s.title.isEmpty()) {
            return;
        }
        double k = CosyScene.smooth((s.titleFor - 6.0) / 16.0) * CosyScene.smooth((TITLED - s.titleFor) / 24.0);
        int a = (int) (255 * k);
        if (a < 10) {
            return;
        }
        int y = Math.round(height * 0.12F);
        c.bigCentered(s.title, width / 2, y, a << 24 | 0xFFE9B8, true, 1.6F);
        int half = (int) (c.width(s.title) * 0.8 * CosyScene.smooth((s.titleFor - 10.0) / 26.0)) + 6;
        c.fill(width / 2 - half, y + 17, width / 2 + half, y + 18, a / 2 << 24 | 0xFFD98A);
        if (!s.below.isEmpty()) {
            small(c, s.below, width / 2, y + 22, a << 24 | 0xCFD9F4, 0.8F);
        }
    }

    private static void patch(UiCanvas c, int x, int y, Patch p, State s, int key, boolean on, boolean here, boolean wanted, boolean open, double turned) {
        int lift = on ? 1 : 0;
        float cx = x + PATCH / 2.0F;
        float cy = y + PATCH / 2.0F + lift;
        c.push();
        c.translate(cx, cy);
        if (wanted) {
            // it asks to be picked
            c.scale((float) (1.0 + 0.05 * Math.sin(s.time * 0.25)));
        }
        int half = Math.max(2, (int) Math.round(PATCH / 2.0 * turned));
        int h = PATCH / 2;
        quilt(c, half, wanted ? GOLD : INK, on ? ROSE : here ? 0xFFF9D6A8 : CREAM, on ? ROSE_LOW : here ? 0xFFEDB97C : CREAM_LOW);
        if (turned > 0.55) {
            c.texture(SHEET, -8, -8, 16, 16, p.icon() % 8 * 16, p.icon() / 8 * 16, 16, 16, 128, 64);
        }
        if (!open) {
            c.fill(-half + 1, -h + 1, half - 1, h - 1, 0x9A3A1822);
        }
        c.pop();
        if (on && s.act != Act.NONE && !(s.row == Row.STARS && key == 0)) {
            ring(c, cx, cy, s);
        }
        if (key == 6 && s.row != Row.WORDS && s.rising > 0.0) {
            arc(c, cx, cy, 17.0, 0.0, s.rising, 2.4F, 0xFFFFF1CF);
        }
        // its key on a tag at the corner, what it does below
        String cap = s.keys[key];
        int w = c.width(cap) + 5;
        int kx = x - 3;
        int ky = y - 5 + lift;
        c.fill(kx, ky, kx + w, ky + 10, INK);
        c.fill(kx + 1, ky + 1, kx + w - 1, ky + 9, wanted ? 0xFF9A5A1C : WINE);
        c.text(cap, kx + 3, ky + 1, 0xFFFFF4E4, false);
        String text = p.text();
        small(c, text, x + PATCH / 2, y + PATCH + 5, wanted ? GOLD : open ? 0xFFFFF0DE : 0xFFA08880, c.width(text) > PITCH * 1.2F ? 0.7F : 0.8F);
    }

    /** A quilted patch about the canvas' middle, {@code half} as wide as it shows now, stitched all round. */
    static void quilt(UiCanvas c, int half, int border, int face, int low) {
        int h = PATCH / 2;
        c.batch(() -> {
            c.fill(-half + 1, h, half - 1, h + 2, 0x66200A12);
            c.fill(-half + 1, -h, half - 1, h, border);
            c.fill(-half, -h + 1, half, h - 1, border);
            c.fill(-half + 1, -h + 1, half - 1, 2, face);
            c.fill(-half + 1, 2, half - 1, h - 1, low);
            // stitched all round
            for (int i = -h + 3; i < h - 3; i += 4) {
                if (i > -half + 1 && i + 2 < half - 1) {
                    c.fill(i, -h + 2, i + 2, -h + 3, STITCH);
                    c.fill(i, h - 3, i + 2, h - 2, STITCH);
                }
                if (half > 6) {
                    c.fill(-half + 2, i, -half + 3, i + 2, STITCH);
                    c.fill(half - 3, i, half - 2, i + 2, STITCH);
                }
            }
        });
    }

    /** A line of text of {@code size}, its middle at {@code cx}. */
    static void small(UiCanvas c, String text, int cx, int y, int argb, float size) {
        c.bigText(text, Math.round(cx - c.width(text) * size / 2.0F), y, argb, true, size);
    }

    private static void ring(UiCanvas c, float cx, float cy, State s) {
        double at = CosyGame.ring(s.act, s.age);
        arc(c, cx, cy, 18.0, 0.0, 1.0, 3.0F, 0xB0200A12);
        for (double[] m : CosyGame.moments(s.act)) {
            arc(c, cx, cy, 18.0, m[0], m[1], 3.0F, GOLD);
        }
        boolean sweet = CosyGame.sweet(s.act, s.age);
        arc(c, cx, cy, 18.0, 0.0, at, 1.6F, sweet ? 0xFFFFFFFF : 0xFFFF8FA6);
        double a = at * Math.PI * 2.0;
        float x = (float) (cx + 18.0 * Math.sin(a));
        float y = (float) (cy - 18.0 * Math.cos(a));
        PirateUi.circle(c, x, y, sweet ? 3.4F : 2.6F, INK);
        PirateUi.circle(c, x, y, sweet ? 2.4F : 1.6F, sweet ? 0xFFFFFFFF : 0xFFFFC2CE);
    }

    /** Part of a circle, from the top round to the right ({@code from}, {@code until}: 0..1). */
    static void arc(UiCanvas c, float cx, float cy, double r, double from, double until, float wide, int argb) {
        int n = Math.max(1, (int) Math.ceil((until - from) * 40.0));
        for (int i = 0; i < n; i++) {
            double a = (from + (until - from) * i / n) * Math.PI * 2.0;
            double b = (from + (until - from) * (i + 1) / n) * Math.PI * 2.0;
            PirateUi.line(c, (float) (cx + r * Math.sin(a)), (float) (cy - r * Math.cos(a)), (float) (cx + r * Math.sin(b)), (float) (cy - r * Math.cos(b)), wide, argb);
        }
    }

    /** Five hearts about {@code cx}, {@code warmth} (0..1) of them full. */
    static void hearts(UiCanvas c, int cx, int y, double warmth, double time) {
        for (int i = 0; i < CosyGame.HEARTS; i++) {
            double full = Math.max(0.0, Math.min(1.0, warmth * CosyGame.HEARTS - i));
            int x = cx - CosyGame.HEARTS * 7 + i * 14;
            int up = full >= 1.0 && Math.floorMod((int) (time / 3.0) - i * 2, 30) < 2 ? 1 : 0; // (a beat runs along the full ones)
            c.texture(SHEET, x, y - up, 14, 14, 16, 48, 14, 14, 128, 64);
            int w = (int) Math.round(full * 14.0);
            if (w > 0) {
                c.texture(SHEET, x, y - up, w, 14, 0, 48, w, 14, 128, 64);
            }
        }
    }

    private static void hearts(UiCanvas c, int cx, int y, State s) {
        hearts(c, cx, y, s.warmth, s.time);
        if (s.popFor >= 0.0 && s.popFor < 34.0) {
            double k = s.popFor / 34.0;
            int alpha = (int) (255 * (1.0 - CosyScene.smooth((k - 0.6) / 0.4)));
            if (alpha > 8) {
                c.bigCentered(s.pop, cx - 72, (int) (y + 4 - 10 * CosyScene.smooth(k * 2.0)), alpha << 24 | GOLD & 0xFFFFFF, true, 1.0F);
            }
        }
    }

    /** What the spouse says, like a line of a story over the hearts. */
    private static void said(UiCanvas c, int width, int y, State s) {
        said(c, width, y, s.name, s.said, s.saidFor);
    }

    /** ... {@code name}'s {@code said}, up for {@code age} ticks (negative: nothing). */
    static void said(UiCanvas c, int width, int y, String who, String said, double age) {
        double life = Math.max(SAID, 40 + said.length() * 1.6);
        if (age < 0.0 || age > life || said.isEmpty()) {
            return;
        }
        double k = CosyScene.smooth(age / 6.0) * CosyScene.smooth((life - age) / 12.0);
        int alpha = (int) (255 * k);
        if (alpha < 10) {
            return;
        }
        String name = who + "  ";
        int nameWide = c.width(name);
        List<String> lines = lines(c, said, Math.min(300, width - 60) - nameWide);
        int wide = 0;
        for (String line : lines) {
            wide = Math.max(wide, c.width(line));
        }
        int x = (width - wide - nameWide) / 2;
        int top = y - 2 - lines.size() * 10;
        c.fill(x - 7, top - 3, x + nameWide + wide + 7, y, (int) (0xA8 * k) << 24 | 0x200A12);
        c.fill(x - 7, top - 3, x - 5, y, alpha << 24 | ROSE & 0xFFFFFF);
        c.text(name, x, top, alpha << 24 | ROSE & 0xFFFFFF, true);
        for (int i = 0; i < lines.size(); i++) {
            c.text(lines.get(i), x + nameWide, top + i * 10, alpha << 24 | 0xFFF6EA, true);
        }
    }

    /** {@code text} broken at its words into lines no wider than {@code width}. */
    static List<String> lines(UiCanvas c, String text, int width) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && c.width(line + " " + word) > width) {
                out.add(line.toString());
                line.setLength(0);
            }
            line.append(line.length() > 0 ? " " : "").append(word);
        }
        out.add(line.toString());
        return out;
    }

    /** What they wish for: a thought beside their face, and how long it will wait. */
    private static void wish(UiCanvas c, int width, int height, State s) {
        CosyGame.Want want = s.want;
        int icon = switch (want) {
            case HAIR -> 0;
            case HOLD -> 1;
            case KISS, LONG_KISS -> 2;
            case HANDS -> 3;
            case TICKLE -> 4;
            case SPOON -> 8;
            case FACE -> 9;
            case CHEST -> 10;
            case LAP -> 11;
            case WORDS -> 12;
            case HUM -> 16;
        };
        int w = c.width(want.text) + 30;
        int h = 22;
        int x = Math.min(width - w - 6, (int) (width * 0.66));
        int y = (int) (height * 0.13 + 1.5 * Math.sin(s.time * 0.08));
        c.batch(() -> {
            // a soft cloud, two puffs trailing down to them
            PirateUi.circle(c, x + 6, y + h + 7, 4.0F, INK);
            PirateUi.circle(c, x + 6, y + h + 7, 3.0F, CREAM);
            PirateUi.circle(c, x - 1, y + h + 13, 2.6F, INK);
            PirateUi.circle(c, x - 1, y + h + 13, 1.6F, CREAM);
            c.fill(x + 3, y - 1, x + w - 3, y + h + 1, INK);
            c.fill(x + 1, y + 1, x + w - 1, y + h - 1, INK);
            c.fill(x - 1, y + 3, x + w + 1, y + h - 3, INK);
            c.fill(x + 3, y, x + w - 3, y + h, CREAM);
            c.fill(x + 1, y + 2, x + w - 1, y + h - 2, CREAM);
            c.fill(x, y + 3, x + w, y + h - 3, CREAM);
            c.fill(x + 4, y + h - 4, x + w - 4, y + h - 2, 0xFFE3CDB8);
            c.fill(x + 4, y + h - 4, x + 4 + (int) Math.round((w - 8) * Math.max(0.0, Math.min(1.0, s.left))), y + h - 2, s.left < 0.3 ? 0xFFE5566E : 0xFFF08CA0);
        });
        c.texture(SHEET, x + 4, y + 2, 16, 16, icon % 8 * 16, icon / 8 * 16, 16, 16, 128, 64);
        c.text(want.text, x + 24, y + 6, INK, false);
    }
}
