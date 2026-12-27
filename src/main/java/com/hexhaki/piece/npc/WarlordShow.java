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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.npc.WarlordRules.Act;
import com.hexhaki.piece.npc.WarlordRules.Stroke;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.sword.BladePaths;
import com.hexhaki.piece.sword.Katana;

/**
 * What a warlord's body shows, pure (client/npc/WarlordRenderer draws it): the clip and its tick for what he does (npc/Warlord.act) and
 * how long he has done it, and whether his weapon is in his hand. A clip's tick runs on past its end: client/npc/StylePoser.warlord holds
 * the last keyframe or goes round. {@code clip} null: at his ease, his limbs his own.
 */
public record WarlordShow(String clip, double tick, boolean drawn) {
    /** The ticks of his introduction before he reaches for his weapon, and those the body takes from one clip into the next. */
    public static final double SPEAKS = 12.0;
    public static final double BLENDS = 3.5;

    public static WarlordShow of(Who who, int act, double ticks) {
        double t = Math.max(0.0, ticks);
        if (act >= 0 && act < who.acts().size()) {
            Act one = who.acts().get(act);
            double[] start = new double[1];
            Stroke stroke = one.at(t, start);
            return new WarlordShow(stroke.clip(), Math.min(stroke.to(), stroke.clip(t - start[0])), who.blade != null);
        }
        String own = WarlordWill.clip(who, act);
        if (own != null) {
            // (his weapon put away while it is fist against fist)
            return new WarlordShow(own, t, act != Warlord.FISTED && act != Warlord.PRESSING);
        }
        if (act == Warlord.FALLING) {
            return new WarlordShow("warlord_fall", t, false);
        }
        if (act == Warlord.RISING) {
            return rising(who, t);
        }
        return act == Warlord.CALM ? calm(who, t) : new WarlordShow(who.guard, t, true);
    }

    /** Whether his weapon cuts at this moment, a little before a blow sets off to a little after it is over: it leaves its light then. */
    public static boolean cutting(Who who, int act, double ticks) {
        if (who.blade == null || act < 0 || act >= who.acts().size()) {
            return false;
        }
        double[] start = new double[1];
        Stroke stroke = who.acts().get(act).at(Math.max(0.0, ticks), start);
        double clip = stroke.clip(ticks - start[0]);
        for (WarlordRules.Blow b : stroke.blows()) {
            boolean swung = switch (b.hit()) {
                case BLADE, SLASH, SLAM, WHIRL, DASH, HAKI -> true;
                default -> false;
            };
            if (swung && clip > b.at() - 2.5 * stroke.speed() && clip < b.to() + 1.5 * stroke.speed()) {
                return true;
            }
        }
        return false;
    }

    private static WarlordShow calm(Who who, double t) {
        return new WarlordShow(who.idle, t, who.blade != null && carried(who.blade));
    }

    /** He speaks, then draws (or swings up what he holds), then stands behind it. */
    private static WarlordShow rising(Who who, double t) {
        if (who.commander()) {
            // down on one knee where he landed, up, and behind his fists
            return t > LANDS ? new WarlordShow(who.guard, t - LANDS, false) : new WarlordShow(who.rise, t, false);
        }
        double at = t - SPEAKS;
        if (at < 0.0) {
            return calm(who, t);
        }
        if (at > RISES) {
            return new WarlordShow(who.guard, at - RISES, true);
        }
        return new WarlordShow(who.rise, at, carried(who.blade) || at >= BladePaths.drawTick(who.rise));
    }

    /** How long a commander takes to stand up from his landing (ticks: the length of its clip, tools/warlord_anims.py). */
    static final double LANDS = 60.0;
    /** How long the drawing lasts (ticks). */
    static final double RISES = 28.0;

    /** Too big for a scabbard or a rope: always in the hand. */
    public static boolean carried(Katana blade) {
        return blade.category() == Katana.Category.MACE || blade.category() == Katana.Category.NAGINATA;
    }

    /** The angle nearest {@code from} (degrees) that says the same as {@code to}. */
    static float near(float from, float to) {
        return to - 360.0F * Math.round((to - from) / 360.0F);
    }

    /**
     * {@code from} moved {@code u} of the way (0..1) to {@code to}, both {@code [part][x, y, z, pitch, yaw, roll, bend, weight]}
     * (client/npc/StylePoser.sample): a part one of them leaves alone keeps the other's shape while its weight comes or goes, and an
     * angle goes the short way round.
     */
    public static float[][] mix(float[][] from, float[][] to, float u) {
        float[][] out = new float[to.length][];
        for (int part = 0; part < to.length; part++) {
            float[] a = from[part];
            float[] b = to[part];
            int weight = b.length - 1;
            float[] m = new float[b.length];
            for (int c = 0; c < weight; c++) {
                if (a[weight] <= 0.0F) {
                    m[c] = b[c];
                } else if (b[weight] <= 0.0F) {
                    m[c] = a[c];
                } else {
                    float want = c >= 3 && c <= 5 ? near(a[c], b[c]) : b[c];
                    m[c] = a[c] + (want - a[c]) * u;
                }
            }
            m[weight] = a[weight] + (b[weight] - a[weight]) * u;
            out[part] = m;
        }
        return out;
    }
}
