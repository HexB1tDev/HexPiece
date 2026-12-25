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
package com.hexhaki.piece.mind;

import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.List;

/**
 * Somebody with a gun pointed at them (pure): most put their hands up and shake, some run for it, a few stand there and dare whoever holds
 * it. It lasts as long as the gun is on them, and what is said to them has an answer that fits who they are. Once the gun is down they wait
 * a moment, not believing it, and get away.
 */
public final class Holdup {
    /** What they do at first. */
    public enum React {
        HANDS, RUN, STAND
    }

    /** What can be said to them, gun in hand. */
    public enum Word {
        /** Whatever they have on them; once they gave it, that this cannot be all; */
        VALUABLES, MORE,
        /** down on the knees; who has money here; to go; */
        KNEEL, RICH, GO,
        /** and that it was a joke. */
        JOKE;

        public static Word byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
        }
    }

    /** What comes of a word. */
    public enum Answer {
        /** They hand it over; the last of it as well; there is nothing left; not to you. */
        GIVES, GIVES_MORE, NOTHING, REFUSES,
        /** They go down; tell; run as told; let their hands fall, and are angry. */
        KNEELS, TELLS, GOES, ANGRY
    }

    /** How it stands with them. */
    public enum Stage {
        /** It sinks in. */
        START,
        /** Hands up; on their knees; arms folded, looking whoever it is in the eye. */
        UP, KNEES, STANDS,
        /** The gun is down: is it over? */
        DOWN,
        /** They run; they are done with it and turn their back on it. */
        RUN, OVER
    }

    /** It sinks in for this long, and then they ask what this is about (ticks). */
    static final int START = 14;
    static final int ASKS = 16;
    /** The gun counts as down this long after it was last on them; so long they stand there still. */
    static final int LOWERED = 16;
    static final int WAITS = 46;
    /** A word of their own again every so often while nobody says anything; who stands up to it turns away after this long. */
    static final int BEGS = 190;
    static final int BLUFF = 260;
    /** Nobody stands there forever: then they take their chance. */
    static final int LONGEST = 2400;
    /** The fewest who see it, and the fewest with the heart for it, before a street stands together against whoever does this. */
    public static final int STREET = 3;
    public static final int HEARTS = 2;

    private Holdup() {
    }

    private static double roll(int seed, int salt) {
        return Math.floorMod((seed ^ seed >>> 13) * 7919 + salt * 104729, 10007) / 10007.0;
    }

    /** The share of a temper that runs; that stands up to it. */
    static double runs(SeaTalk.Temper temper) {
        return switch (temper) {
            case TIMID -> 0.32;
            case SHREWD, EASY -> 0.14;
            case GRUFF, STERN, ROWDY -> 0.05;
            default -> 0.10;
        };
    }

    static double stands(SeaTalk.Temper temper) {
        return switch (temper) {
            case GRUFF, STERN, ROWDY -> 0.32;
            case TIMID -> 0.0;
            case KIND, CHATTY -> 0.07;
            default -> 0.09;
        };
    }

    /** What somebody of {@code temper} does with the gun of one as dangerous as {@code danger} (mind/Danger) on them; {@code seed}: who they are. */
    public static React react(SeaTalk.Temper temper, int seed, double danger) {
        double great = Math.min(1.0, danger / Danger.GREAT); // nobody dares a Yonko, and few turn their back on one
        double r = roll(seed, 3);
        if (r < stands(temper) * (1.0 - great)) {
            return React.STAND;
        }
        return r > 1.0 - runs(temper) * (1.0 - 0.6 * great) ? React.RUN : React.HANDS;
    }

    /** Whether somebody who sees it would stand up for the one held, with enough others beside them. */
    public static boolean heart(SeaTalk.Temper temper, int seed, double danger) {
        double most = switch (temper) {
            case GRUFF, STERN, ROWDY, LOYAL, DUTIFUL -> 0.85;
            case KIND -> 0.65;
            case CHATTY -> 0.5;
            case TIMID -> 0.06;
            default -> 0.4;
        };
        return roll(seed, 5) < most * Math.max(0.0, 1.0 - danger / (Danger.GREAT * 1.4));
    }

    /** One held at gunpoint, from the first moment to the last. */
    public static final class Held {
        private final SeaTalk.Temper temper;
        private final int seed;
        private final React react;
        private Stage stage = Stage.START;
        private long since;
        private final long begun;
        private long on;
        private long spoke;
        private boolean asked;
        private boolean knees;
        private boolean angry;
        private int asks;
        private boolean gave;
        private boolean more;
        /** Whether there is anything on them to take: not once this player has robbed them before. */
        private final boolean empty;

        public Held(SeaTalk.Temper temper, int seed, double danger, boolean empty, long now) {
            this.temper = temper;
            this.seed = seed;
            this.react = Holdup.react(temper, seed, danger);
            this.begun = now;
            this.since = now;
            this.on = now;
            this.spoke = now;
            this.empty = empty;
        }

        public React react() {
            return this.react;
        }

        public Stage stage() {
            return this.stage;
        }

        public boolean gave() {
            return this.gave;
        }

        /** Whether it is to be read off them that they are on their knees. */
        public boolean knees() {
            return this.knees;
        }

        private void go(Stage next, long now) {
            this.stage = next;
            this.since = now;
        }

        private Stage held() {
            return this.react == React.STAND && !this.gave && !this.knees ? Stage.STANDS : this.knees ? Stage.KNEES : Stage.UP;
        }

        /** A tick of it: {@code aimed} whether the gun is on them now. */
        public Stage step(long now, boolean aimed) {
            if (aimed) {
                this.on = now;
            }
            long t = now - this.since;
            switch (this.stage) {
                case START -> {
                    if (t >= START) {
                        this.go(this.react == React.RUN ? Stage.RUN : this.held(), now);
                    }
                }
                case UP, KNEES, STANDS -> {
                    if (now - this.on >= LOWERED) {
                        this.go(this.angry || this.stage == Stage.STANDS ? Stage.OVER : Stage.DOWN, now);
                    } else if (this.stage == Stage.STANDS && now - this.begun >= BLUFF) {
                        this.go(Stage.OVER, now); // they will not shoot, and both of them know it
                    } else if (now - this.begun >= LONGEST) {
                        this.go(Stage.RUN, now);
                    }
                }
                case DOWN -> {
                    if (now == this.on) {
                        this.go(this.held(), now);
                    } else if (t >= WAITS) {
                        this.go(Stage.RUN, now);
                    }
                }
                default -> {
                }
            }
            return this.stage;
        }

        /** Whether they say something of their own now: true once at the first ("what do you want?"), then every so often. */
        public boolean speaks(long now) {
            if (this.stage != Stage.UP && this.stage != Stage.KNEES && this.stage != Stage.STANDS) {
                return false;
            }
            if (!this.asked) {
                if (now - this.begun < START + ASKS) {
                    return false;
                }
                this.asked = true;
                this.spoke = now;
                return true;
            }
            if (now - this.spoke < BEGS + Math.floorMod(this.seed, 60)) {
                return false;
            }
            this.spoke = now;
            return true;
        }

        /** Whether they have asked what this is about: from then on they can be answered. */
        public boolean asked() {
            return this.asked;
        }

        /** What can be said to them now ({@code robs}: whether this player is one to take what is not theirs), in the order of the keys. */
        public List<Word> words(boolean robs) {
            List<Word> out = new ArrayList<>();
            if (!this.asked || this.angry || this.stage != Stage.UP && this.stage != Stage.KNEES && this.stage != Stage.STANDS) {
                return out;
            }
            if (robs) {
                out.add(this.asks > 0 ? Word.MORE : Word.VALUABLES);
            }
            if (!this.knees) {
                out.add(Word.KNEEL);
            }
            out.add(Word.RICH);
            out.add(Word.GO);
            if (!this.gave) {
                out.add(Word.JOKE);
            }
            return out;
        }

        /** Their answer to {@code word}. */
        public Answer say(Word word, long now) {
            this.spoke = now;
            boolean proud = this.stage == Stage.STANDS;
            return switch (word) {
                case VALUABLES, MORE -> {
                    this.asks++;
                    if (this.empty) {
                        yield Answer.NOTHING;
                    }
                    if (proud && (this.asks < 2 || roll(this.seed, 11) < 0.5)) {
                        yield Answer.REFUSES;
                    }
                    if (!this.gave) {
                        this.gave = true;
                        this.go(this.held(), now);
                        yield Answer.GIVES;
                    }
                    // some of them had kept something back
                    if (!this.more && this.asks == 2 && roll(this.seed, 13) < keeps(this.temper)) {
                        this.more = true;
                        yield Answer.GIVES_MORE;
                    }
                    yield Answer.NOTHING;
                }
                case KNEEL -> {
                    if (proud) {
                        yield Answer.REFUSES;
                    }
                    this.knees = true;
                    this.go(this.held(), now);
                    yield Answer.KNEELS;
                }
                case RICH -> proud ? Answer.REFUSES : Answer.TELLS;
                case GO -> {
                    if (proud) {
                        yield Answer.REFUSES;
                    }
                    this.go(Stage.RUN, now);
                    yield Answer.GOES;
                }
                case JOKE -> {
                    this.angry = true;
                    this.go(Stage.OVER, now);
                    yield Answer.ANGRY;
                }
            };
        }
    }

    /** The share of a temper that keeps something back at first. */
    static double keeps(SeaTalk.Temper temper) {
        return switch (temper) {
            case SHREWD -> 0.8;
            case GRUFF -> 0.5;
            case CHATTY -> 0.4;
            case TIMID -> 0.05;
            default -> 0.25;
        };
    }

    // ---------------------------------------------------------------------------------------------------------------- the Marines' order

    /** How a Marine who sees it goes about it: told to put it down, told again, for the last time; then they come and take it. */
    public enum Order {
        FIRST, AGAIN, LAST, TAKE, LEAVE, LEAVE_NOW, GONE
    }

    /** Between one order and the next; to be gone in; and how far off is gone (ticks, blocks). */
    static final int EVERY = 90;
    static final int LEAVES = 420;
    static final int NOW = 200;
    public static final double AWAY = 26.0;

    /** The Marines' patience with one who holds a gun on somebody. They never fire first: whoever does not listen is taken by hand. */
    public static final class Ward {
        private Order order = Order.FIRST;
        private long since;
        private long on;

        public Ward(long now) {
            this.since = now;
            this.on = now;
        }

        public Order order() {
            return this.order;
        }

        /** A tick of it: {@code aimed} whether the gun is up, {@code away} how far they are from where it was; true: a new order. */
        public boolean step(long now, boolean aimed, double away) {
            if (aimed) {
                this.on = now;
            }
            long t = now - this.since;
            Order was = this.order;
            Order next = was;
            switch (was) {
                case FIRST, AGAIN, LAST -> {
                    if (now - this.on >= LOWERED) {
                        next = Order.LEAVE;
                    } else if (t >= EVERY) {
                        next = Order.values()[was.ordinal() + 1];
                    }
                }
                case LEAVE, LEAVE_NOW -> {
                    if (away >= AWAY) {
                        next = Order.GONE;
                    } else if (now == this.on && t > 5) {
                        next = Order.LAST; // up with it again: they have been told
                    } else if (t >= (was == Order.LEAVE ? LEAVES : NOW)) {
                        next = was == Order.LEAVE ? Order.LEAVE_NOW : Order.TAKE;
                    }
                }
                default -> {
                }
            }
            if (next == was) {
                return false;
            }
            this.order = next;
            this.since = now;
            return true;
        }
    }
}
