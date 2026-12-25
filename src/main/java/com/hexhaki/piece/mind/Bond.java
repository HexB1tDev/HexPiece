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

import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.List;

/**
 * How one of a player's own takes danger with the player beside them (pure, one step at a time; server/Bonds carries it out). They do not run
 * for the nearest house as a stranger does. Whoever sees it first says where it comes from. Then, by their heart and by how the player
 * stands against it, they keep behind the player's back, or stand by their shoulder and help. The one who loves them and their children never
 * leave them for bad odds, only badly hurt, and then for home (server/Homefront); a crew's hand gets out of a fight that cannot be won. Once it
 * is over they come to the player, and see to a wound.
 */
public final class Bond {
    public enum Stage {
        /** Nothing is the matter. */
        CALM(null),
        /** Something is: they turn to it. */
        START(null),
        /** The first who saw it: an arm out at it, and a word where it is. */
        WARN(Gesture.POINT),
        /** The player between it and them. */
        BEHIND(Gesture.SHELTER),
        /** At the player's shoulder, the fists up, a stone now and then. */
        BESIDE(Gesture.FISTS),
        /** Away from there, the children first: home (server/Homefront), or wherever their own fright takes them (server/Fear). */
        AWAY(null),
        /** It is over: to the player. */
        AFTER(null),
        /** The player is hurt: that is seen to. */
        TEND(Gesture.TEND);

        /** What their body does once they stand where they want to (null: nothing of this). */
        public final Gesture gesture;

        Stage(Gesture gesture) {
            this.gesture = gesture;
        }
    }

    /**
     * What they know at one step.
     *
     * @param now the time (ticks)
     * @param threats how many there are
     * @param near how far off the nearest of them is from them (blocks)
     * @param player how far off the player is
     * @param odds the player's strength, with whoever stands by them, over what they face ({@link Danger})
     * @param health what is left of their own (0 to 1)
     * @param theirs what is left of the player's
     * @param kids whether there are little ones of theirs about whom they have to take away
     * @param cares whether a wound of the player's can be seen to now
     * @param insists whether nothing keeps them from standing up to it beside the one they love: a man for his, and whoever has a gun and can use it
     */
    public record In(long now, int threats, double near, double player, double odds, double health, double theirs, boolean kids, boolean cares, boolean insists) {
        public In(long now, int threats, double near, double player, double odds, double health, double theirs, boolean kids, boolean cares) {
            this(now, threats, near, player, odds, health, theirs, kids, cares, false);
        }
    }

    /** Whoever is further from the player than this looks after themselves (blocks). */
    public static final double REACH = 18.0;
    static final double LEFT = 24.0;
    /** Their own health under which nobody stays; a child goes sooner. */
    static final double HURT = 0.35;
    static final double HURT_CHILD = 0.6;
    /** The odds, each times their heart, under which a hand of the crew goes; from which they stand up to it. */
    static final double GOES = 0.3;
    static final double STANDS = 1.0;
    /** How far past them the scales must tip for a change of mind, and how long one is kept (ticks). */
    static final double KEEPS = 0.2;
    static final int KEPT = 50;
    static final int WARNS = 34;
    /** So long with nothing there, and it is over; so long they stand by the player then. */
    static final int QUIET = 50;
    static final int AFTER = 70;
    /** What is ahead of the player but further off than this may not have been noticed (blocks). */
    static final double FAR_OFF = 13.0;
    /** A player with less than this left is seen to. */
    static final double WOUND = 0.7;

    private final Awe.Who who;
    private final SeaTalk.Temper temper;
    private Stage stage = Stage.CALM;
    private long since;
    private long seen;
    private boolean told;

    public Bond(Awe.Who who, SeaTalk.Temper temper) {
        this.who = who;
        this.temper = temper;
    }

    public Awe.Who who() {
        return this.who;
    }

    public Stage stage() {
        return this.stage;
    }

    /** How long they have been at this stage (ticks). */
    public long at(long now) {
        return now - this.since;
    }

    private Stage go(Stage next, long now) {
        if (next != this.stage) {
            this.stage = next;
            this.since = now;
        }
        return next;
    }

    /** They notice it; {@code warns}: they are the first, and the player does not know. */
    public Stage alarm(boolean warns, long now) {
        this.seen = now;
        if (this.stage == Stage.CALM || this.stage == Stage.AFTER || this.stage == Stage.TEND || warns && this.stage != Stage.WARN && this.stage != Stage.AWAY) {
            this.told |= warns;
            return this.go(warns ? Stage.WARN : Stage.START, now);
        }
        return this.stage;
    }

    /** Somebody grown calls them away: they go at once. */
    public Stage called(long now) {
        return this.stage == Stage.CALM || this.stage == Stage.AFTER ? this.stage : this.go(Stage.AWAY, now);
    }

    /** Their heart: by their temper, and nobody is as brave as with the one they love. */
    public static double heart(Awe.Who who, SeaTalk.Temper temper) {
        double heart = switch (temper) {
            case GRUFF -> 1.3;
            case KIND -> 1.0;
            case CHATTY -> 0.9;
            case SHREWD -> 0.85;
            case TIMID -> 0.55;
            case CHEEKY -> 0.9;
            case CHEERFUL -> 0.8;
            case SHY -> 0.5;
            default -> Nerve.heart(temper);
        };
        return heart + (who == Awe.Who.LOVE ? 0.15 : 0.0);
    }

    /** What they do about it, having done {@code was} (null: just met). */
    public static Stage choose(Awe.Who who, SeaTalk.Temper temper, In in, Stage was) {
        double heart = heart(who, temper);
        double odds = in.odds() * heart;
        double keeps = was == Stage.BEHIND || was == Stage.BESIDE ? KEEPS : 0.0;
        if (who == Awe.Who.CHILD) {
            return in.health() < HURT_CHILD ? Stage.AWAY : Stage.BEHIND;
        }
        if (in.health() < HURT) {
            return Stage.AWAY;
        }
        if (who == Awe.Who.LOVE) {
            if (in.insists() && in.health() > (was == Stage.BESIDE ? HURT : 0.5)) {
                return Stage.BESIDE;
            }
        } else if (odds < GOES * (1.0 - keeps)) {
            return Stage.AWAY;
        }
        double stands = STANDS * (was == Stage.BESIDE ? 1.0 - KEEPS : was == Stage.BEHIND ? 1.0 + KEEPS : 1.0);
        return odds >= stands && heart >= 0.95 && in.health() > 0.5 ? Stage.BESIDE : Stage.BEHIND;
    }

    /** Whether they stay where anybody else would go: they would sooner fall beside the one they love than leave them. */
    public static boolean stubborn(Awe.Who who, SeaTalk.Temper temper, In in) {
        return who == Awe.Who.LOVE && in.health() >= HURT && in.odds() * heart(who, temper) < GOES;
    }

    /** One step. */
    public Stage step(In in) {
        long now = in.now();
        long t = now - this.since;
        if (in.threats() > 0) {
            this.seen = now;
        }
        boolean over = now - this.seen >= QUIET;
        switch (this.stage) {
            case START, WARN -> {
                if (t >= (this.stage == Stage.WARN ? WARNS : 6 + (int) (12.0 * Math.max(0.0, 1.2 - heart(this.who, this.temper))))) {
                    return this.go(in.threats() == 0 ? Stage.AFTER : choose(this.who, this.temper, in, null), now);
                }
            }
            case BEHIND, BESIDE -> {
                if (over) {
                    return this.go(Stage.AFTER, now);
                }
                if (in.player() > LEFT) {
                    // left behind: a hand of the crew runs, the family catches up with them (server/Homefront)
                    return this.go(in.threats() > 0 && in.near() < REACH && this.who == Awe.Who.CREW ? Stage.AWAY : Stage.CALM, now);
                }
                Stage next = choose(this.who, this.temper, in, this.stage);
                if (next == Stage.AWAY || next != this.stage && t >= KEPT) {
                    return this.go(next, now);
                }
            }
            case AFTER -> {
                if (in.threats() > 0) {
                    return this.go(Stage.START, now); // there it is again
                }
                if (in.cares() && in.theirs() < WOUND && this.who != Awe.Who.CHILD && in.player() < 2.6 && t >= 20) {
                    return this.go(Stage.TEND, now);
                }
                if (t >= AFTER + (in.cares() && in.theirs() < WOUND ? 60 : 0) || in.player() > LEFT) {
                    return this.go(Stage.CALM, now);
                }
            }
            case TEND -> {
                if (in.threats() > 0) {
                    return this.go(Stage.START, now);
                }
                if (t >= Gesture.TEND.ticks || in.player() > 4.5) {
                    return this.go(Stage.CALM, now);
                }
            }
            default -> {
            }
        }
        return this.stage;
    }

    /** Whether they have been the one to warn the player since they were last calm. */
    public boolean told() {
        return this.told;
    }

    // ---------------------------------------------------------------------------------------------------------------- where they stand

    /**
     * Where the {@code place}-th of them stands (x, z): the player at (px, pz), {@code threats} each {x, z}. Well behind the player's back
     * while it is far off, in a row and further back row by row; further off as soon as it is upon the player, out of the reach of what is
     * thrown about there. {@code beside}: at the player's shoulders instead.
     */
    public static double[] spot(double px, double pz, List<double[]> threats, boolean beside, int place) {
        double x = 0.0;
        double z = 0.0;
        double gap = 1.0e6;
        for (double[] threat : threats) {
            double dx = px - threat[0];
            double dz = pz - threat[1];
            double far = Math.max(0.3, Math.hypot(dx, dz));
            gap = Math.min(gap, far);
            x += dx / (far * far);
            z += dz / (far * far);
        }
        double long_ = Math.hypot(x, z);
        if (long_ < 1.0e-6) {
            return new double[] {px, pz}; // from every side at once
        }
        x /= long_;
        z /= long_;
        double pressed = Math.max(0.0, Math.min(1.0, (9.0 - gap) / 5.0));
        double back;
        double side;
        if (beside) {
            side = (place % 2 == 0 ? 1 : -1) * (1.7 + place / 2 * 1.2 + 1.6 * pressed); // (wider in a brawl: a stone has to get past the player)
            back = 0.5 + 1.9 * pressed;
        } else {
            int row = place / 3;
            side = (place % 3 == 0 ? 0.0 : place % 3 == 1 ? 1.15 : -1.15) + (row % 2) * 0.55;
            back = 1.35 + 3.4 * pressed + row * 1.2;
        }
        return new double[] {px + x * back - z * side, pz + z * back + x * side};
    }

    /** From which side it comes at one who looks along {@code yaw} (degrees, the game's): "ahead", "behind", "left" or "right". */
    public static String way(double yaw, double dx, double dz) {
        double r = Math.toRadians(yaw);
        double far = Math.max(1.0e-6, Math.hypot(dx, dz));
        double forward = (-Math.sin(r) * dx + Math.cos(r) * dz) / far;
        double right = (-Math.cos(r) * dx - Math.sin(r) * dz) / far;
        return forward > 0.6 ? "ahead" : forward < -0.6 ? "behind" : right > 0.0 ? "right" : "left";
    }

    /**
     * Whether the player is told of it: what they cannot see, what is still so {@code far} off that they may not have seen it, more than they
     * can count at a glance, or somebody truly dangerous.
     */
    public static boolean worth(String way, double far, int threats, double danger) {
        return !way.equals("ahead") || far > FAR_OFF || threats >= 3 || danger >= Danger.GREAT;
    }

    /** What is called out: the number of them, how bad it is, or the side it comes from. */
    public static String call(String way, int threats, double danger) {
        return danger >= Danger.GREAT ? "great" : threats >= 3 ? "many" : way;
    }

    /** Whether nothing of (px, pz) stands in the line from (x, z) to (tx, tz): room for a stone past the player. */
    public static boolean clear(double x, double z, double tx, double tz, double px, double pz) {
        return clear(x, z, tx, tz, px, pz, 0.9);
    }

    /** The same for something that must pass them by {@code berth} blocks. */
    public static boolean clear(double x, double z, double tx, double tz, double px, double pz, double berth) {
        double wx = tx - x;
        double wz = tz - z;
        double long_ = wx * wx + wz * wz;
        double t = long_ < 1.0e-6 ? 0.0 : ((px - x) * wx + (pz - z) * wz) / long_;
        return t <= 0.0 || t >= 1.0 || Math.hypot(x + wx * t - px, z + wz * t - pz) > berth;
    }
}
