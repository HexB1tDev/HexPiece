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

import static com.hexhaki.piece.cosy.CosyScene.BLUSH;
import static com.hexhaki.piece.cosy.CosyScene.BREATH;
import static com.hexhaki.piece.cosy.CosyScene.HEAD;
import static com.hexhaki.piece.cosy.CosyScene.LEFT_HAND;
import static com.hexhaki.piece.cosy.CosyScene.RIGHT_HAND;
import static com.hexhaki.piece.cosy.CosyScene.SHUT;
import static com.hexhaki.piece.cosy.CosyScene.smooth;
import static com.hexhaki.piece.cosy.DuoScene.on;
import static com.hexhaki.piece.cosy.DuoScene.they;
import static com.hexhaki.piece.cosy.DuoScene.turn;

import com.hexhaki.piece.duo.Solo;

/**
 * One by themselves at a ship's decoration ({@link Solo}), on the feet before it, the whole body and every joint of it as in
 * {@link DuoScene}: from their own rest into it, through it, and back. The frame is from their feet, the piece {@code far} ahead of them,
 * its middle {@code high} over the floor. What they hold is {@link DuoProps}'.
 */
public final class SoloScene {
    /** Out of the body's own rest, and back to it (ticks). */
    static final double IN = 10.0;

    private SoloScene() {
    }

    /** The moment {@code t} of it. */
    public static void at(Solo what, double t, int seed, double far, double high, double wide, double tall, double[] c, double[] legs) {
        at(what, t, 1.0, seed, far, high, wide, tall, c, legs);
    }

    /** ... {@code weight} of it (0..1): put down before its time, the body eases out of it. */
    public static void at(Solo what, double t, double weight, int seed, double far, double high, double wide, double tall, double[] c, double[] legs) {
        DuoScene.begin(c, legs, wide, tall, t, seed);
        they(c, legs, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        CarryScene.rest(c, HEAD, RIGHT_HAND, LEFT_HAND, 0.0, -1.0);
        double k = weight * on(t, 0.0, what.ticks(), IN, IN);
        if (k <= 0.0) {
            return;
        }
        double[] to = new double[c.length];
        double[] stand = new double[legs.length];
        DuoScene.begin(to, stand, wide, tall, t, seed);
        does(what, t, what.ticks(), seed, far, high, to, stand);
        DuoScene.blend(c, to, k);
        DuoScene.blend(legs, stand, k);
        c[SHUT] = k > 0.7 ? to[SHUT] : 0.0;
        DuoScene.within(c, HEAD);
    }

    /** How far they have what they hold in hand. */
    static double taken(Solo what, double t) {
        return on(t, 8.0, what.ticks() - 6.0, 7.0, 7.0);
    }

    /** {@code k} of the way of {@code hand} to a place of their own body, or of their head. */
    private static void own(double[] c, int hand, double k, boolean head, double x, double y, double z) {
        double[] p = new double[3];
        if (head) {
            CosyScene.head(c, HEAD, x, y, z, p);
        } else {
            CosyScene.body(c, HEAD, x, y, z, p);
        }
        out(c, hand, k, p[0], p[1], p[2]);
    }

    /** ... to a place before them. */
    private static void out(double[] c, int hand, double k, double r, double u, double h) {
        double[] pole = DuoScene.pole(c, HEAD, hand == RIGHT_HAND);
        CosyStand.hand(c, hand, k, r, u, h, pole[0], pole[1], pole[2]);
    }

    /** Their eyes on the piece, {@code k} of the way. */
    private static void see(double[] c, double k, double far, double high) {
        CosyStand.gaze(c, HEAD, 0.0, far, high, k);
    }

    private static void does(Solo what, double t, double all, int seed, double far, double high, double[] c, double[] legs) {
        double breath = c[BREATH];
        double sway = Math.sin(t * 0.06 + seed % 11);
        // to the piece with a hand at either end of it
        double reach = Math.max(on(t, 2.0, 16.0, 7.0, 7.0), on(t, all - 16.0, all - 2.0, 7.0, 7.0));
        c[BLUSH] = 0.2;
        switch (what) {
            case SIP -> {
                double sip = Math.max(on(t, 44.0, 82.0, 9.0, 9.0), on(t, 116.0, 154.0, 9.0, 9.0));
                they(c, legs, 0.0, 0.0, 6.0 * sway * (1.0 - sip), 1.4 * sway, 1.5 - 3.0 * sip, 0.0);
                turn(c, HEAD, 5.0 - 11.0 * sip, 22.0 * Math.sin(t * 0.045) * (1.0 - sip), 5.0 * sway * (1.0 - sip));
                own(c, RIGHT_HAND, 1.0, false, -1.6, 5.4 + 0.1 * breath, -6.2);
                own(c, LEFT_HAND, 1.0, false, 0.6, 6.4 + 0.1 * breath, -5.8);
                own(c, RIGHT_HAND, sip, true, -1.5, 0.3, -7.2);
                own(c, LEFT_HAND, sip, true, 1.0, 1.5, -6.6);
                out(c, RIGHT_HAND, reach, 0.08, far - 0.14, high + 0.08);
                see(c, reach, far, high);
                c[SHUT] = sip > 0.6 ? 1.0 : 0.0;
                c[BLUSH] = 0.2 + 0.3 * sip;
            }
            case NIBBLE -> {
                double bite = bites(t);
                double chew = Math.max(on(t, 48.0, 74.0, 4.0, 6.0), Math.max(on(t, 86.0, 112.0, 4.0, 6.0), on(t, 124.0, 146.0, 4.0, 6.0)))
                    * Math.abs(Math.sin(t * 0.42));
                they(c, legs, 0.0, 0.0, 5.0 * sway, 1.2 * sway, 1.0, 0.0);
                turn(c, HEAD, 4.0 + 4.0 * bite + 3.0 * chew, 16.0 * Math.sin(t * 0.05) * (1.0 - bite), 5.0 * sway);
                own(c, RIGHT_HAND, 1.0, false, -1.8, 5.2, -6.0);
                own(c, LEFT_HAND, 1.0, false, 0.8, 5.6, -5.8);
                own(c, RIGHT_HAND, bite, true, -1.4, 0.2, -7.6);
                own(c, LEFT_HAND, bite, true, 1.2, 1.2, -6.4);
                out(c, RIGHT_HAND, reach, 0.08, far - 0.14, high + 0.06);
                see(c, reach, far, high);
                c[SHUT] = chew > 0.0 && t % 38.0 < 26.0 ? 1.0 : 0.0;
            }
            case WATER -> {
                double pour = on(t, 26.0, 96.0, 10.0, 10.0);
                they(c, legs, 0.0, 0.0, 6.0, 1.5 * sway, 2.0 + 4.0 * pour, 0.0);
                see(c, 0.9, far, high + 0.1);
                c[HEAD + CosyScene.COCK] = 9.0 * Math.sin(t * 0.05);
                own(c, LEFT_HAND, 1.0, false, 5.4, 9.8, -0.2);
                own(c, RIGHT_HAND, 1.0, false, -5.4, 6.6, -7.2);
                out(c, RIGHT_HAND, pour, 0.24 + 0.04 * Math.sin(t * 0.12), far - 0.20, high + 0.34);
                c[SHUT] = on(t, 98.0, 118.0, 2.0, 2.0) > 0.5 ? 1.0 : 0.0;
            }
            case TRIM -> {
                double admire = on(t, 128.0, all + 20.0, 10.0, 10.0);
                double spot = Math.floor(t / 26.0);
                double go = smooth((t - spot * 26.0) / 8.0);
                double r = spot(spot - 1.0, 0) + (spot(spot, 0) - spot(spot - 1.0, 0)) * go;
                double h = spot(spot - 1.0, 1) + (spot(spot, 1) - spot(spot - 1.0, 1)) * go;
                they(c, legs, 0.0, 0.0, -8.0 * r / 0.14, 0.0, 9.0 - 13.0 * admire, 0.02 * (1.0 - admire));
                see(c, 0.95, far, high + 0.05);
                c[HEAD + CosyScene.COCK] = 8.0 * Math.sin(spot * 2.1) * (1.0 - admire) + 14.0 * admire;
                out(c, RIGHT_HAND, 1.0, 0.13 + r, far - 0.22, high + 0.04 + h);
                out(c, LEFT_HAND, 1.0, -0.14, far - 0.20, high - 0.02);
                own(c, RIGHT_HAND, admire, false, -5.4, 7.4, -4.4);
                own(c, LEFT_HAND, admire, true, 1.4, 0.6, -5.2);
            }
            case PREEN -> {
                // the hair put right, one side and the other, a look over the shoulder, and closer: perfect
                double hair = on(t, 6.0, 76.0, 9.0, 10.0);
                double side = on(t, 74.0, 150.0, 18.0, 18.0);
                double close = on(t, 146.0, all + 20.0, 12.0, 10.0);
                double way = Math.sin((t - 76.0) * Math.PI / 35.0);
                they(c, legs, 0.0, 0.0, 22.0 * side * way, 2.0 * side * way, -1.0 + 9.0 * close, 0.0);
                turn(c, HEAD, 1.0, -24.0 * side * way, 7.0 * Math.sin(t * 0.09) * hair + 6.0 * side * way);
                own(c, LEFT_HAND, 1.0, false, 5.4, 9.8, -0.2);
                own(c, RIGHT_HAND, 1.0, false, -5.4, 9.8, -0.2);
                double stroke = CosyScene.stroke(t);
                own(c, RIGHT_HAND, hair, true, -5.4 - 0.8 * CosyScene.lifted(t), -7.0 + 7.4 * stroke, -1.4);
                own(c, LEFT_HAND, on(t, 6.0, 118.0, 9.0, 18.0), true, 5.4, -4.6 + 1.2 * Math.sin(t * 0.12), -1.4);
                own(c, RIGHT_HAND, close, true, -4.6, -0.8, -3.6);
                own(c, LEFT_HAND, close, true, 4.6, -0.8, -3.6);
                c[SHUT] = on(t, 172.0, 186.0, 2.0, 2.0) > 0.5 ? 1.0 : 0.0;
                c[BLUSH] = 0.25 + 0.4 * close;
            }
            case SCAN -> {
                double seen = on(t, 104.0, 150.0, 8.0, 10.0);
                double pan = 26.0 * Math.sin(t * 0.045) * (1.0 - seen);
                they(c, legs, 0.0, 0.0, 0.7 * pan, 0.0, 2.0 + 3.0 * seen, -0.02 * seen * Math.abs(Math.sin(t * 0.3)));
                turn(c, HEAD, -1.0, 0.3 * pan, 0.0);
                DuoScene.glass(c);
                own(c, LEFT_HAND, seen, false, 5.6, 1.4 + 1.2 * Math.sin(t * 0.5), -8.4);
            }
            case READ -> {
                double page = Math.max(on(t, 76.0, 96.0, 8.0, 8.0), on(t, 156.0, 176.0, 8.0, 8.0));
                double laugh = on(t, 196.0, 230.0, 6.0, 8.0);
                they(c, legs, 0.0, 0.0, 4.0 * sway, 2.0 * sway, 1.0 - 3.0 * laugh, 0.0);
                double line = 6.0 * Math.sin(t * 0.22);
                turn(c, HEAD, 19.0 - 8.0 * laugh, line * (1.0 - laugh), 4.0 * sway + 9.0 * laugh + laugh * Math.sin(t * 0.9));
                own(c, RIGHT_HAND, 1.0, false, -2.9, 6.2 + 0.1 * breath, -6.0);
                own(c, LEFT_HAND, 1.0, false, 2.9, 6.2 + 0.1 * breath, -6.0);
                own(c, RIGHT_HAND, page, false, -2.4 + 3.4 * turned(t), 4.6, -6.8);
                own(c, RIGHT_HAND, laugh, true, -0.6, 0.6, -5.8);
                c[SHUT] = laugh > 0.6 ? 1.0 : 0.0;
                c[BLUSH] = 0.15 + 0.4 * laugh;
            }
            case SNIFF -> {
                double smell = on(t, 22.0, 104.0, 10.0, 10.0);
                double in = Math.sin(t * 0.10);
                they(c, legs, 0.0, 0.0, 0.0, 2.0 * sway, 3.0 - 3.0 * smell * in, 0.0);
                turn(c, HEAD, 9.0 - 6.0 * smell * in, 0.0, 9.0 * smell);
                own(c, RIGHT_HAND, 1.0, false, -1.0, 4.8, -6.6);
                own(c, LEFT_HAND, 1.0, false, 1.4, 5.6, -6.0);
                own(c, RIGHT_HAND, smell, true, -0.6, 3.0, -7.0);
                own(c, LEFT_HAND, smell, true, 1.2, 3.8, -6.6);
                out(c, RIGHT_HAND, reach, 0.05, far - 0.12, high + 0.10);
                see(c, reach, far, high);
                c[SHUT] = smell > 0.6 ? 1.0 : 0.0;
                c[BLUSH] = 0.2 + 0.4 * smell;
            }
            case WRITE -> {
                double dream = on(t, 84.0, 118.0, 8.0, 8.0);
                double kiss = on(t, 176.0, all - 8.0, 10.0, 8.0);
                double line = (t % 34.0) / 34.0;
                they(c, legs, 0.0, 0.0, 0.0, 0.0, 13.0 - 9.0 * dream - 12.0 * kiss, 0.02);
                see(c, (1.0 - dream) * (1.0 - kiss), far, high);
                c[HEAD + CosyScene.NOD] += -8.0 * dream;
                c[HEAD + CosyScene.COCK] = 14.0 * dream + 8.0 * kiss;
                double r = -0.02 + 0.15 * line;
                out(c, RIGHT_HAND, 1.0, r + 0.02, far - 0.14 + 0.008 * Math.sin(t * 1.9), high + 0.15 + 0.008 * Math.sin(t * 1.3));
                out(c, LEFT_HAND, 1.0, -0.17, far - 0.16, high + 0.11);
                own(c, RIGHT_HAND, dream, true, -1.6, 0.8, -5.4);
                own(c, LEFT_HAND, kiss, true, 1.3, 1.6, -6.6);
                own(c, RIGHT_HAND, kiss, true, -1.3, 1.6, -6.6);
                c[SHUT] = kiss > 0.7 ? 1.0 : 0.0;
                c[BLUSH] = 0.25 + 0.5 * Math.max(dream, kiss);
            }
            case FOLD -> {
                double first = smooth((t - 34.0) / 16.0);
                double second = smooth((t - 66.0) / 14.0);
                double hug = on(t, 92.0, all - 14.0, 10.0, 8.0);
                they(c, legs, 0.0, 0.0, 0.0, 1.2 * sway, 1.0 - 2.0 * hug, 0.0);
                turn(c, HEAD, 11.0 - 4.0 * hug, 0.0, 14.0 * hug);
                double apart = 5.0 - 2.6 * first;
                double up = 2.6 + 2.6 * second;
                own(c, RIGHT_HAND, 1.0, false, -apart, up, -7.4 + 1.6 * second);
                own(c, LEFT_HAND, 1.0, false, apart, up, -7.4 + 1.6 * second);
                own(c, RIGHT_HAND, hug, true, -2.0, 1.8, -6.0);
                own(c, LEFT_HAND, hug, true, 2.0, 1.8, -6.0);
                out(c, RIGHT_HAND, reach, 0.10, far - 0.16, high + 0.06);
                out(c, LEFT_HAND, reach, -0.10, far - 0.16, high + 0.06);
                see(c, reach, far, high);
                c[SHUT] = hug > 0.6 ? 1.0 : 0.0;
                c[BLUSH] = 0.2 + 0.4 * hug;
            }
            case PICK -> {
                // up on the toes for one and then another, each looked at and laid in the basket on the arm; a last look at what there is
                double grown = c[CosyScene.TALL];
                double up = Math.max(picks(t, 0), picks(t, 1));
                double tug = Math.max(on(t, Solo.PLUCKED - 4.0, Solo.PLUCKED + 3.0, 3.0, 3.0), on(t, Solo.GATHERED - 4.0, Solo.GATHERED + 3.0, 3.0, 3.0));
                double smell = on(t, 42.0, 54.0, 5.0, 5.0);
                double lay = Math.max(on(t, 54.0, 64.0, 6.0, 6.0), on(t, 98.0, 108.0, 6.0, 6.0));
                double glad = on(t, 112.0, all + 20.0, 8.0, 10.0);
                double top = Math.min(high, REACH * grown);
                they(c, legs, 0.0, 0.0, 5.0 * sway * (1.0 - up), -2.0 * up, 1.0 - 4.0 * up + 3.0 * lay, -0.035 * up);
                turn(c, HEAD, 2.0 - 30.0 * up + 14.0 * lay + 8.0 * glad, 6.0 * up * (t < 66.0 ? -1.0 : 1.0) + 14.0 * lay, 7.0 * smell + 9.0 * glad);
                own(c, LEFT_HAND, 1.0, false, 5.0, 5.4 + 0.1 * breath, -5.2);
                own(c, RIGHT_HAND, 1.0, false, -3.6, 5.8, -6.0);
                out(c, RIGHT_HAND, picks(t, 0), 0.02, far - 0.04, top - 0.05 * tug);
                out(c, RIGHT_HAND, picks(t, 1), 0.26, far - 0.02, top - 0.08 - 0.05 * tug);
                own(c, RIGHT_HAND, smell, true, -0.8, 2.6, -7.2);
                own(c, RIGHT_HAND, lay, false, 3.0, 7.0, -6.4);
                own(c, RIGHT_HAND, glad, false, 2.4, 6.4, -6.6);
                c[SHUT] = smell > 0.6 || t > 122.0 && t < 130.0 ? 1.0 : 0.0;
                c[BLUSH] = 0.2 + 0.3 * Math.max(smell, glad);
            }
            case OFFER -> {
                // the basket held out in both hands, up on the toes a little; taken from: drawn back to the heart, glad
                double give = on(t, 10.0, 62.0, 12.0, 12.0);
                double glad = on(t, 60.0, all + 20.0, 10.0, 10.0);
                double hop = Math.abs(Math.sin((t - 62.0) * 0.30)) * on(t, 62.0, 84.0, 3.0, 4.0);
                they(c, legs, 0.0, 0.0, 4.0 * sway * (1.0 - give), 2.0 * sway * glad, 3.0 * give - 3.0 * glad, -0.02 * give - 0.03 * hop);
                turn(c, HEAD, -1.0 + 3.0 * give, 0.0, 10.0 * give - 9.0 * glad);
                own(c, RIGHT_HAND, 1.0, false, -2.7, 6.2 - 1.6 * give, -5.4 - 3.2 * give);
                own(c, LEFT_HAND, 1.0, false, 2.7, 6.2 - 1.6 * give, -5.4 - 3.2 * give);
                own(c, RIGHT_HAND, glad, false, -0.4, 2.6, -5.0);
                own(c, LEFT_HAND, glad, false, 5.0, 5.4 + 0.1 * breath, -5.2);
                c[SHUT] = glad > 0.6 && t < 84.0 ? 1.0 : 0.0;
                c[BLUSH] = 0.25 + 0.5 * Math.max(give * 0.5, glad);
            }
            case STORE -> {
                // the lid, then one after the other out of the basket on the arm and in
                double lid = on(t, 4.0, 20.0, 7.0, 7.0);
                double in = Math.max(on(t, 30.0, 42.0, 7.0, 6.0), Math.max(on(t, 48.0, 60.0, 7.0, 6.0), on(t, 66.0, 78.0, 7.0, 6.0)));
                double shut = on(t, 84.0, 98.0, 6.0, 8.0);
                double low = Math.max(lid, Math.max(in, shut));
                double reachTo = Math.max(0.62, Math.min(1.0, high)); // (a tall one is opened at its front)
                they(c, legs, 0.0, 0.0, -4.0 * low, 0.0, 3.0 + 5.0 * low, 0.05 * low);
                see(c, 0.35 + 0.6 * low, far, reachTo);
                c[HEAD + CosyScene.COCK] = 6.0 * sway * (1.0 - low);
                own(c, LEFT_HAND, 1.0, false, 5.0, 5.4 + 0.1 * breath, -5.0);
                own(c, RIGHT_HAND, 1.0, false, 2.4, 6.6, -6.4);
                out(c, RIGHT_HAND, lid, 0.10, Math.max(0.42, far - 0.20), reachTo + 0.06 + 0.08 * lid);
                out(c, RIGHT_HAND, in, 0.04, far - 0.10, reachTo + 0.06);
                out(c, RIGHT_HAND, shut, 0.08, Math.max(0.42, far - 0.20), reachTo + 0.12 - 0.06 * shut);
                c[BLUSH] = 0.2;
            }
            case TIDY -> {
                // the lid up with both hands, a rummage, one thing out and looked at with the head on one side, laid down where it belongs, the lid
                double lid = on(t, 3.0, 19.0, 7.0, 7.0);
                double in = on(t, 15.0, 40.0, 7.0, 7.0);
                double look = on(t, 38.0, 60.0, 8.0, 8.0);
                double lay = on(t, 56.0, 76.0, 7.0, 7.0);
                double shut = on(t, 78.0, 93.0, 6.0, 8.0);
                double low = Math.max(Math.max(lid, in), Math.max(lay, shut));
                double reachTo = Math.max(0.62, Math.min(1.0, high));
                double front = Math.max(0.42, far - 0.20);
                double stir = Math.sin(t * 0.46);
                they(c, legs, 0.0, 0.0, 3.0 * stir * in, 0.0, 3.0 + 5.0 * low, 0.05 * low);
                see(c, 0.35 + 0.6 * low, far, reachTo);
                turn(c, HEAD, 13.0 * look, -5.0 * look, 0.0);
                c[HEAD + CosyScene.COCK] = 13.0 * look;
                own(c, RIGHT_HAND, 1.0, false, -3.0, 6.2 + 0.1 * breath, -6.0);
                own(c, LEFT_HAND, 1.0, false, 3.0, 6.2 + 0.1 * breath, -6.0);
                out(c, RIGHT_HAND, lid, 0.16, front, reachTo + 0.06 + 0.08 * lid);
                out(c, LEFT_HAND, lid, -0.16, front, reachTo + 0.06 + 0.08 * lid);
                out(c, RIGHT_HAND, in, 0.12 + 0.05 * stir, far - 0.12, reachTo + 0.06 + 0.02 * stir);
                out(c, LEFT_HAND, in, -0.12 + 0.05 * stir, far - 0.12, reachTo + 0.06 - 0.02 * stir);
                out(c, LEFT_HAND, look, -0.15, front, reachTo + 0.07);
                own(c, RIGHT_HAND, look, false, -1.6, 4.4, -7.4);
                out(c, RIGHT_HAND, lay, 0.03, far - 0.12, reachTo + 0.06);
                out(c, LEFT_HAND, lay, -0.15, front, reachTo + 0.07);
                out(c, RIGHT_HAND, shut, 0.15, front, reachTo + 0.12 - 0.06 * shut);
                out(c, LEFT_HAND, shut, -0.15, front, reachTo + 0.12 - 0.06 * shut);
                c[BLUSH] = 0.2;
            }
        }
    }

    /** How high the hand goes for a fruit, up on the toes (of one's own height, as {@link CosyScene#TALL} has it). */
    static final double REACH = 2.02;

    /** The hand up in the tree for the first fruit, and for the second. */
    private static double picks(double t, int which) {
        return which == 0 ? on(t, 12.0, Solo.PLUCKED + 6.0, 14.0, 7.0) : on(t, 64.0, 90.0, 12.0, 8.0);
    }

    /** Whether the right hand has a fruit in it at tick {@code t} of {@code what}, on its way to or from the basket. */
    public static boolean holds(Solo what, double t) {
        return switch (what) {
            case PICK -> t > Solo.PLUCKED - 1.0 && t < 60.0 || t > Solo.GATHERED - 1.0 && t < 104.0;
            case STORE -> t > 26.0 && t < 38.0 || t > 45.0 && t < 56.0 || t > 63.0 && t < Solo.STORED;
            case TIDY -> t > 38.0 && t < Solo.TIDIED;
            default -> false;
        };
    }

    /** How far the basket {@link Solo#OFFER} holds out has gone back onto the arm it is carried on (0 to 1). */
    static double carried(double t) {
        return smooth((t - 58.0) / 10.0);
    }

    /** How full the basket is (0 to 1): as they pick, once it is taken from, as it is emptied. */
    public static double full(Solo what, double t) {
        return switch (what) {
            case PICK -> t < 60.0 ? 0.4 : t < 104.0 ? 0.7 : 1.0;
            case OFFER -> t < Solo.GIVEN + 4.0 ? 1.0 : 0.0;
            case STORE -> t < 26.0 ? 1.0 : t < 45.0 ? 0.7 : t < 63.0 ? 0.4 : 0.0;
            default -> 0.0;
        };
    }

    /** Where they trim: across, and over the piece's middle. */
    private static double spot(double i, int n) {
        int at = (int) Math.max(0.0, i);
        return n == 0 ? new double[] {0.02, 0.12, -0.06, 0.08, -0.02}[at % 5] : new double[] {0.08, 0.02, 0.12, 0.14, 0.05}[at % 5];
    }

    /** The slice at their lips. */
    private static double bites(double t) {
        return Math.max(on(t, 36.0, 52.0, 7.0, 7.0), Math.max(on(t, 74.0, 90.0, 7.0, 7.0), on(t, 112.0, 128.0, 7.0, 7.0)));
    }

    /** How many bites are out of it. */
    static int bitten(double t) {
        return t < 45.0 ? 0 : t < 83.0 ? 1 : t < 121.0 ? 2 : 3;
    }

    /** The page on its way over (0 to 1). */
    static double turned(double t) {
        return t < 130.0 ? smooth((t - 80.0) / 12.0) : smooth((t - 160.0) / 12.0);
    }

    /** How far the scissors are open. */
    static double snip(double t) {
        return t > 126.0 ? 0.2 : t % 26.0 < 9.0 ? 0.8 : Math.abs(Math.cos((t % 26.0 - 9.0) * Math.PI / 5.6));
    }

    /** How far the can is tipped (degrees). */
    static double poured(double t) {
        return 38.0 * on(t, 30.0, 92.0, 8.0, 8.0);
    }
}
