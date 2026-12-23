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
package com.hexhaki.piece.haki;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * Which way a player with Visual Haki gets out of the way, and the path it takes (pure, tested; server/ObservationServer rolls the chance,
 * checks the room and orders it, client/haki/DodgeFx carries it out).
 * <p>{@code random} is given a bound and answers a number below it. Directions are in the player's own frame: {@code r} to their right, {@code f} ahead of them; heights are from their feet.
 */
public final class DodgeRules {
    /** Above this share of the body a shot is at the head, above the next at the chest, below at the legs. */
    public static final double HEAD = 0.76;
    public static final double CHEST = 0.42;
    /** A blow worth this share of the full health is a middling one, and this a heavy one. */
    public static final double MIDDLING = 0.08;
    public static final double HEAVY = 0.25;
    /** Whoever struck stands this near (blocks) for a dodge round them or over them. */
    public static final double CLOSE = 4.2;
    /** The tallest body that is flipped over (blocks). */
    public static final double OVER_HEIGHT = 2.4;
    /** How long after a dodge begins the same attacker's blows miss as well: another player's, and a creature's (its whole length). */
    public static final int GRACE_PVP = 4;

    /** How heavy a blow is. */
    public enum Weight { LIGHT, MIDDLING, HEAVY }

    private DodgeRules() {
    }

    public static Weight weight(double damage, double health) {
        double share = damage / Math.max(1.0, health);
        return share >= HEAVY ? Weight.HEAVY : share >= MIDDLING ? Weight.MIDDLING : Weight.LIGHT;
    }

    /**
     * The dodge for a shot flying along ({@code dr}, {@code df}) that would pass the body's middle line {@code or} to its right and
     * {@code of} ahead of it, {@code height} of the way up: the part it would strike goes the other way, square to the shot's line. A shot
     * dead on goes to either side.
     */
    public static Dodge shot(double dr, double df, double or, double of, double height, IntUnaryOperator random) {
        double l = Math.sqrt(dr * dr + df * df);
        if (l < 1.0E-6) {
            return height >= HEAD ? Dodge.BOW : Dodge.HOP; // straight down or up on them
        }
        // square to its line, and away from the side it passes on
        double pr = -df / l;
        double pf = dr / l;
        double side = pr * or + pf * of;
        if (Math.abs(side) < 0.03 ? random.applyAsInt(2) == 0 : side > 0) {
            pr = -pr;
            pf = -pf;
        }
        boolean across = Math.abs(pf) > Math.abs(pr); // it crosses before or behind: away means back or forward
        boolean ahead = df < 0; // it comes from ahead of them
        if (height >= HEAD) {
            return across ? pf < 0 ? Dodge.HEAD_BACK : Dodge.BOW : pr < 0 ? Dodge.HEAD_LEFT : Dodge.HEAD_RIGHT;
        }
        if (height >= CHEST) {
            if (across) {
                return pf < 0 ? Dodge.LEAN : Dodge.BOW;
            }
            if (ahead && height > 0.6 && random.applyAsInt(4) == 0) {
                return Dodge.LEAN; // now and then bent right back under it instead
            }
            return pr < 0 ? Dodge.CHEST_LEFT : Dodge.CHEST_RIGHT;
        }
        if (across || Math.abs(or) < 0.05) {
            return Dodge.HOP; // it would go through both legs
        }
        return or < 0 ? Dodge.LEG_LEFT : Dodge.LEG_RIGHT;
    }

    /**
     * The dodges that would do for a blow of {@code weight} from ({@code r}, {@code f}) (blocks, whoever or whatever struck, in the
     * player's frame), best first: the caller takes the first there is room for. {@code last}: the kind done last ("" none), kept for the
     * end. {@code tall}: the attacker's height (0: no body to go round or over). {@code ground}: whether they stand on it.
     */
    public static List<Dodge> blow(Weight weight, double r, double f, double tall, boolean ground, String last, IntUnaryOperator random) {
        double distance = Math.sqrt(r * r + f * f);
        boolean near = tall > 0 && distance <= CLOSE;
        boolean front = f >= Math.abs(r) * 0.6;
        boolean back = -f >= Math.abs(r) * 0.6;
        // away from the side it came from; from straight ahead or behind either will do
        boolean left = Math.abs(r) < 0.35 * Math.max(0.5, distance) ? random.applyAsInt(2) == 0 : r > 0;
        List<Dodge> out = new ArrayList<>();
        if (!ground) {
            add(out, left ? Dodge.TWIST_LEFT : Dodge.TWIST_RIGHT, left ? Dodge.TWIST_RIGHT : Dodge.TWIST_LEFT);
            return out;
        }
        List<Dodge> best = new ArrayList<>();
        List<Dodge> spare = new ArrayList<>();
        Dodge step = left ? Dodge.STEP_LEFT : Dodge.STEP_RIGHT;
        Dodge spin = left ? Dodge.SPIN_LEFT : Dodge.SPIN_RIGHT;
        Dodge wheel = left ? Dodge.CARTWHEEL_LEFT : Dodge.CARTWHEEL_RIGHT;
        Dodge flip = left ? Dodge.SIDEFLIP_LEFT : Dodge.SIDEFLIP_RIGHT;
        Dodge twist = left ? Dodge.TWIST_LEFT : Dodge.TWIST_RIGHT;
        switch (weight) {
            case LIGHT -> {
                add(best, step, step);
                if (near && !back) {
                    add(best, spin, spin);
                }
                add(best, wheel);
                add(spare, flip);
                if (!back) {
                    add(spare, Dodge.BACKFLIP);
                }
            }
            case MIDDLING -> {
                add(best, wheel, flip);
                if (!back) {
                    add(best, Dodge.BACKFLIP);
                }
                if (near && front && tall <= OVER_HEIGHT) {
                    add(best, Dodge.OVER);
                }
                if (near && !back) {
                    add(best, spin);
                }
                add(spare, twist, step);
            }
            case HEAVY -> {
                add(best, twist, twist);
                if (!back) {
                    add(best, Dodge.BACKSPRING);
                }
                if (near && front && tall <= OVER_HEIGHT) {
                    add(best, Dodge.OVER);
                }
                add(spare, flip, wheel, step);
            }
        }
        for (int i = best.size() - 1; i > 0; i--) {
            java.util.Collections.swap(best, i, random.applyAsInt(i + 1));
        }
        List<Dodge> late = new ArrayList<>();
        for (List<Dodge> some : List.of(best, spare)) {
            for (Dodge d : some) {
                if (d.kind().equals(last)) {
                    late.add(d);
                } else if (!out.contains(d)) {
                    out.add(d);
                }
            }
        }
        // no room on that side: the other, then the last one done again
        for (Dodge d : new ArrayList<>(out)) {
            Dodge other = other(d);
            if (other != d && !out.contains(other)) {
                out.add(other);
            }
        }
        for (Dodge d : late) {
            if (!out.contains(d)) {
                out.add(d);
            }
        }
        return out;
    }

    private static void add(List<Dodge> to, Dodge... some) {
        to.addAll(List.of(some));
    }

    /** The same dodge to the other side (itself when it has none). */
    public static Dodge other(Dodge d) {
        String name = d.name();
        return d.left() ? Dodge.valueOf(name.replace("_LEFT", "_RIGHT")) : name.endsWith("_RIGHT") ? Dodge.valueOf(name.replace("_RIGHT", "_LEFT")) : d;
    }

    /** What a blow with no room to go anywhere is let by with, on the spot: low under it, back from it, or edge on. */
    public static Dodge spot(double r, double f, IntUnaryOperator random) {
        if (Math.abs(r) > Math.abs(f)) {
            return r > 0 ? Dodge.HEAD_LEFT : Dodge.HEAD_RIGHT;
        }
        return switch (random.applyAsInt(4)) {
            case 0 -> f > 0 ? Dodge.LEAN : Dodge.BOW;
            case 1 -> Dodge.CHEST_LEFT;
            case 2 -> Dodge.CHEST_RIGHT;
            default -> Dodge.DUCK;
        };
    }

    /** How far a blow's weight carries a dodge, of its usual distance. */
    public static double stretch(Dodge d, Weight weight) {
        return switch (weight) {
            case LIGHT -> d == Dodge.TWIST_LEFT || d == Dodge.TWIST_RIGHT ? 0.7 : 1.0;
            case MIDDLING -> 1.0;
            case HEAVY -> 1.2;
        };
    }

    /**
     * Where the whole of dodge {@code d} goes: {along the player's right, ahead of them, how high at its top}, for a blow from
     * ({@code r}, {@code f}). A step or a wheel goes to its side and a little away from the blow; over them lands behind them.
     */
    public static double[] reach(Dodge d, Weight weight, double r, double f) {
        double far = d.far * stretch(d, weight);
        double l = Math.max(1.0E-6, Math.sqrt(r * r + f * f));
        return switch (d) {
            case OVER -> {
                double go = Math.max(3.0, l + 2.0);
                yield new double[] {r / l * go, f / l * go, d.rise};
            }
            case BACKFLIP, BACKSPRING -> new double[] {-r / l * far * 0.35, -far, d.rise};
            case SPIN_LEFT, SPIN_RIGHT -> {
                // round the one who struck: from here to their flank, on that side
                double s = d.left() ? -1.0 : 1.0;
                double wide = Math.max(1.4, Math.min(2.2, l));
                double ux = r / l;
                double uf = f / l;
                yield new double[] {ux * l + uf * s * wide, uf * l - ux * s * wide, 0.0};
            }
            default -> {
                double s = d.left() ? -1.0 : 1.0;
                double away = 0.25 * far;
                yield new double[] {s * far * 0.97 - r / l * away * 0.3, -f / l * away, d.rise};
            }
        };
    }

    /** How much of its way dodge {@code d} has gone at {@code t} of its time (0 to 1): off at once, easing to its end. */
    public static double along(Dodge d, double t) {
        double left = 1.0 - Math.max(0.0, Math.min(1.0, t));
        return switch (d.kind()) {
            case "STEP" -> 1.0 - left * left * left;
            case "SPIN" -> 1.0 - left * left;
            case "OVER", "BACKSPRING" -> 1.0 - Math.pow(left, 1.15);
            default -> 1.0 - Math.pow(left, 1.5);
        };
    }

    /** How high it is at {@code t}, of its rise: up and down again like anything thrown. */
    public static double up(double t) {
        double x = Math.max(0.0, Math.min(1.0, t));
        return 4.0 * x * (1.0 - x);
    }

    /**
     * How far aside of the straight line a dodge bows at {@code t}, of the line's length: a spin goes round, the rest go straight. Toward
     * the side it goes.
     */
    public static double bow(Dodge d, double t) {
        return d.kind().equals("SPIN") ? 0.28 * Math.sin(Math.PI * along(d, t)) : 0.0;
    }

    /** How long (ticks) blows go on missing after {@code d}: while it lasts, less against another player. */
    public static int grace(Dodge d, boolean pvp) {
        return pvp ? GRACE_PVP : d.part() ? 3 : d.ticks;
    }
}
