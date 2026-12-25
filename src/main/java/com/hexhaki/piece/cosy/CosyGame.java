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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * An evening in bed as a game of two (pure, tested; run by server/CosyServer). Nothing happens of itself: every touch is a key the player
 * holds ({@link Act}), every way of lying one they choose. What is held warms the evening, more of it when it is what this heart loves and
 * less when it is always the same; let go at the right moment ({@link #sweet}) it warms it at once, and a run of right moments counts for
 * more. Now and then the spouse wishes for something ({@link Want}): given in time it warms them most of all, forgotten they pout. Five
 * hearts full and the evening is one to remember.
 */
public final class CosyGame {
    /** What the spouse can wish for (sent by ordinal: new ones at the end): the touch or the way of lying that grants it. */
    public enum Want {
        HAIR("Play with my hair?", Act.HAIR, null, 30),
        HOLD("Hold me tight.", Act.SQUEEZE, null, 30),
        KISS("Kiss me?", Act.KISS, null, 18),
        LONG_KISS("A long kiss.", Act.KISS, null, 90),
        HANDS("Give me your hand.", Act.HANDS, null, 24),
        TICKLE("Bet I'm not ticklish.", Act.TICKLE, null, 24),
        SPOON("Hold me from behind?", null, Posture.SPOON, 0),
        FACE("Look at me?", null, Posture.FACE, 0),
        CHEST("Can I lie on your chest?", null, Posture.CHEST, 0),
        LAP("Come, lay your head down.", null, Posture.LAP, 0),
        WORDS("Say something sweet?", null, null, 0),
        HUM("Hum me something?", null, null, 0);

        public final String text;
        public final Act act;
        public final Posture lying;
        /** How long the touch must be held for it (ticks). */
        public final int held;

        Want(String text, Act act, Posture lying, int held) {
            this.text = text;
            this.act = act;
            this.lying = lying;
            this.held = held;
        }

        public static Want byOrdinal(int ordinal) {
            Want[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
        }
    }

    /** What the player can say (right click; sent by ordinal: new ones at the end). */
    public enum Word {
        LOVE("I love you."), DAY("How was your day?"), THINK("What's on your mind?"), WHISPER("Come closer..."), HUM("Hum a tune."), SLEEP("Let's sleep."), BABY("Let's have a baby.");

        public final String text;

        Word(String text) {
            this.text = text;
        }

        public static Word byOrdinal(int ordinal) {
            Word[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
        }
    }

    /** What came of a tick or a key: the server has the spouse speak of it (cosy/CosyLines). */
    public enum Event {
        /** The hand came to the end of a stroke. */
        STROKE,
        /** Let go at the right moment. */
        SWEET,
        /** A new wish; granted; forgotten. */
        WISH, GRANTED, POUT,
        /** Tickled too long: they wriggle free. */
        ENOUGH,
        /** A heart is full; all five are. */
        HEART, FULL
    }

    /** What each heart loves most, and what it can do without. */
    public static final class Taste {
        public final Act first;
        public final Act second;
        public final Act least;

        Taste(Act first, Act second, Act least) {
            this.first = first;
            this.second = second;
            this.least = least;
        }
    }

    public static Taste taste(SeaTalk.Temper temper) {
        return switch (temper) {
            case ROWDY -> new Taste(Act.TICKLE, Act.SQUEEZE, Act.HANDS);
            case CUNNING -> new Taste(Act.KISS, Act.HAIR, Act.SQUEEZE);
            case LOYAL -> new Taste(Act.SQUEEZE, Act.HANDS, Act.TICKLE);
            case DUTIFUL -> new Taste(Act.HANDS, Act.HAIR, Act.TICKLE);
            case STERN -> new Taste(Act.HAIR, Act.SQUEEZE, Act.TICKLE);
            case EASY -> new Taste(Act.HAIR, Act.TICKLE, Act.HANDS);
            case TIMID -> new Taste(Act.HANDS, Act.KISS, Act.TICKLE);
            case GRUFF -> new Taste(Act.SQUEEZE, Act.KISS, Act.TICKLE);
            case CHATTY -> new Taste(Act.TICKLE, Act.KISS, Act.HAIR);
            case SHREWD -> new Taste(Act.KISS, Act.HANDS, Act.TICKLE);
            default -> new Taste(Act.HAIR, Act.KISS, Act.TICKLE);
        };
    }

    public static final double FULL = 100.0;
    public static final int HEARTS = 5;
    /** Warmth a second of what is neither loved nor minded. */
    static final double WARMS = 0.55;
    /**
     * Ticks a wish waits to be granted; between two of them, at least and at most, and before the first: a wish is something now and then, with
     * minutes of only lying there between one and the next.
     */
    public static final int WAITS = 400;
    static final int REST_LEAST = 1800;
    static final int REST_MOST = 3600;
    static final int REST_FIRST = 1200;
    /** Tickled this long they wriggle free. */
    public static final int TICKLED = 84;

    private final Taste taste;
    private final Random random;
    private final double[] tired = new double[Act.values().length];
    private double warmth;
    private int hearts;
    private Act act = Act.NONE;
    private int age;
    private int gone = -1;
    private Posture before;
    private Posture lying;
    private int since = 1000;
    private Want want;
    private Want last;
    private int waited;
    private int rest;
    private int run;
    private int granted;
    private boolean calm;
    private final List<Event> events = new ArrayList<>();

    public CosyGame(SeaTalk.Temper temper, Posture lying, long seed) {
        this.taste = taste(temper);
        this.random = new Random(seed);
        this.lying = lying;
        this.before = lying;
        this.rest = REST_FIRST + this.random.nextInt(REST_FIRST / 2);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** The player takes up {@code next}; whether they do. */
    public boolean begin(Act next) {
        if (next == Act.NONE || next.most > 0 && next != Act.WHISPER && next != Act.HUM && next != Act.NOSE && next != Act.NUZZLE || this.since < CosyScene.TURNS) {
            return false;
        }
        this.act = next;
        this.age = 0;
        this.gone = -1;
        return true;
    }

    /** The player lets go; whether anything was held. */
    public boolean let() {
        if (this.act == Act.NONE || this.gone >= 0 || this.act.most > 0) {
            return false;
        }
        this.gone = 0;
        if (sweet(this.act, this.age)) {
            this.run = Math.min(5, this.run + 1);
            this.warm(2.0 + this.run);
            this.events.add(Event.SWEET);
        } else {
            this.run = 0;
        }
        return true;
    }

    /** They turn to lie as {@code next}; whether they do. */
    public boolean lie(Posture next) {
        if (next == this.lying || this.since < CosyScene.TURNS) {
            return false;
        }
        this.before = this.lying;
        this.lying = next;
        this.since = 0;
        this.act = Act.NONE;
        this.gone = -1;
        if (this.want != null && this.want.lying == next) {
            this.grant();
        }
        return true;
    }

    /** A tick goes by in which nothing is asked of either of them. */
    public void passes() {
        this.since++;
    }

    /** There is something else to look at: nothing is wished for (stars/StarGame). */
    public void calm() {
        this.calm = true;
    }

    /** Something else has warmed them. */
    public void warms(double by) {
        this.warm(by);
    }

    /** They lie as {@code next} from now on, nothing going on and nothing wished for. */
    public void settle(Posture next) {
        this.before = next;
        this.lying = next;
        this.since = 1000;
        this.act = Act.NONE;
        this.gone = -1;
        this.want = null;
        this.rest = REST_MOST;
    }

    /** The player says something. */
    public void say(Word word) {
        if (this.want == Want.WORDS && (word == Word.LOVE || word == Word.WHISPER) || this.want == Want.HUM && word == Word.HUM) {
            this.grant();
        } else {
            this.warm(word == Word.LOVE || word == Word.BABY ? 1.5 : 0.8);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    /** A tick goes by. */
    public void tick() {
        this.since++;
        if (this.act != Act.NONE) {
            this.age++;
            if (this.gone >= 0) {
                this.gone++;
            }
            if (CosyScene.over(this.act, this.age, this.gone)) {
                this.act = Act.NONE;
                this.gone = -1;
            }
        }
        boolean held = this.act != Act.NONE && this.gone < 0;
        for (Act each : Act.values()) {
            int i = each.ordinal();
            this.tired[i] = Math.max(0.0, Math.min(0.85, this.tired[i] + (held && each == this.act ? 0.0040 : -0.0028)));
        }
        if (held) {
            this.warm(WARMS / 20.0 * this.loves(this.act) * (1.0 - this.tired[this.act.ordinal()]));
            if (this.act == Act.HAIR && this.age % (int) CosyScene.STROKE == (int) (CosyScene.STROKE * CosyScene.DOWN)) {
                this.events.add(Event.STROKE);
            }
            if (this.want != null && this.want.act == this.act && this.age >= this.want.held) {
                this.grant();
            }
            if (this.act == Act.TICKLE && this.age >= TICKLED) {
                this.gone = 0;
                this.run = 0;
                this.warm(-4.0);
                this.events.add(Event.ENOUGH);
            }
        }
        if (this.want != null) {
            if (++this.waited >= WAITS) {
                this.want = null;
                this.rest = REST_MOST;
                this.warm(-3.0);
                this.events.add(Event.POUT);
            }
        } else if (!this.calm && --this.rest <= 0 && !held && this.since > CosyScene.TURNS + 20) {
            this.wish(this.pick());
        }
    }

    /** What has come of it since the last time. */
    public List<Event> events() {
        List<Event> out = new ArrayList<>(this.events);
        this.events.clear();
        return out;
    }

    private void warm(double by) {
        this.warmth = Math.max(this.hearts * FULL / HEARTS, Math.min(FULL, this.warmth + by));
        int now = (int) Math.floor(this.warmth / FULL * HEARTS + 1.0E-9);
        if (now > this.hearts) {
            this.hearts = now;
            this.events.add(now >= HEARTS ? Event.FULL : Event.HEART);
        }
    }

    private void grant() {
        this.warm(this.waited < 120 ? 16.0 : 12.0);
        this.granted++;
        this.want = null;
        this.rest = REST_LEAST + this.random.nextInt(REST_MOST - REST_LEAST);
        this.events.add(Event.GRANTED);
    }

    /** They wish for {@code next} now. */
    public void wish(Want next) {
        this.want = next;
        this.last = next;
        this.waited = 0;
        this.events.add(Event.WISH);
    }

    /** Something they have not now, not what they last wished for; what they love oftener. */
    Want pick() {
        List<Want> from = new ArrayList<>();
        for (Want w : Want.values()) {
            if (w == this.last || w.lying == this.lying || w.act == this.taste.least) {
                continue;
            }
            from.add(w);
            if (w.act == this.taste.first || w.act == this.taste.second) {
                from.add(w);
            }
        }
        return from.get(this.random.nextInt(from.size()));
    }

    double loves(Act what) {
        return what == this.taste.first ? 1.7 : what == this.taste.second ? 1.35 : what == this.taste.least ? 0.5 : 1.0;
    }

    // ------------------------------------------------------------------------------------------------------ the right moment

    /** How long the ring about a held key takes to close (ticks; a stroke's: again and again). */
    public static double round(Act act) {
        return switch (act) {
            case HAIR -> CosyScene.STROKE;
            case KISS -> 150.0;
            case SQUEEZE -> 110.0;
            case HANDS -> 130.0;
            case TICKLE -> TICKLED;
            default -> 1.0;
        };
    }

    /** How far the ring has closed after {@code age} ticks (0..1). */
    public static double ring(Act act, double age) {
        double r = round(act);
        return act == Act.HAIR ? age / r - Math.floor(age / r) : Math.min(1.0, age / r);
    }

    /** Where on the ring the right moments are (from, until; 0..1). */
    public static double[][] moments(Act act) {
        return switch (act) {
            case HAIR -> new double[][] {{0.56, 0.82}};
            case KISS -> new double[][] {{0.24, 0.40}, {0.72, 0.94}};
            case SQUEEZE -> new double[][] {{0.50, 0.78}};
            case HANDS -> new double[][] {{0.46, 0.72}};
            case TICKLE -> new double[][] {{0.32, 0.60}};
            default -> new double[0][];
        };
    }

    /** Whether {@code act} let go after {@code age} ticks is let go at the right moment. */
    public static boolean sweet(Act act, double age) {
        double at = ring(act, age);
        for (double[] m : moments(act)) {
            if (at >= m[0] && at <= m[1]) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ how it stands

    public double warmth() {
        return this.warmth;
    }

    public int hearts() {
        return this.hearts;
    }

    public Act act() {
        return this.act;
    }

    public int age() {
        return this.age;
    }

    public int gone() {
        return this.gone;
    }

    public Posture lying() {
        return this.lying;
    }

    public Posture before() {
        return this.before;
    }

    public int since() {
        return this.since;
    }

    public Want want() {
        return this.want;
    }

    public int waited() {
        return this.waited;
    }

    public int run() {
        return this.run;
    }

    public int granted() {
        return this.granted;
    }
}
