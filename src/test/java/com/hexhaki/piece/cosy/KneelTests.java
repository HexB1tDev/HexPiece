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

import com.hexhaki.piece.Check;
import com.hexhaki.piece.npc.Gesture;
import java.nio.file.Files;
import java.nio.file.Path;

/** Somebody down on the ground (cosy/KneelScene): on knees that bend, the back straight, nothing of them in the ground, and no jump on the way. */
public final class KneelTests {
    private static final Gesture[] ALL = {Gesture.HOMAGE, Gesture.COWER, Gesture.HUDDLE};
    private static final double[][] SIZES = {{0.94, 0.94}, {0.9, 0.88}, {1.0, 1.0}, {1.08, 1.06}};

    private KneelTests() {
    }

    public static void main(String[] args) throws Exception {
        for (Gesture gesture : Gesture.values()) {
            Check.that(KneelScene.is(gesture) == (gesture == Gesture.HOMAGE || gesture == Gesture.COWER || gesture == Gesture.HUDDLE), "which go down: " + gesture);
        }
        for (Gesture gesture : ALL) {
            for (int who = 0; who < 2; who++) {
                for (double[] size : SIZES) {
                    body(gesture, who == 1, size[0], size[1]);
                }
            }
        }
        wired();
        Check.done("Kneel");
    }

    /** The whole of one, down and up again. */
    private static void body(Gesture gesture, boolean woman, double wide, double tall) {
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        double[] was = null;
        String name = gesture + (woman ? " (a woman, " : " (a man, ") + tall + ")";
        double knees = 9.0;
        for (int i = 0; i <= 4 * 200; i++) {
            double t = i * 0.25;
            KneelScene.at(gesture, woman, t, 1.0, 5, wide, tall, c, legs);
            double[] now = new double[27];
            places(c, legs, now);
            double lean = Math.toDegrees(Math.atan2(now[1] - now[4], now[2] - now[5]));
            Check.that(Math.abs(lean) <= KneelScene.LEANS, name + ": the back is straight (" + lean + " at " + t + ")");
            for (int side = 0; side < 2; side++) {
                double knee = now[6 + side * 3 + 2];
                double sole = now[12 + side * 3 + 2];
                // half a leg's thickness is under a knee that kneels
                Check.that(knee > 0.10 * tall, name + ": no knee in the ground (" + knee + " at " + t + ")");
                Check.that(sole >= -1.0E-6 && sole < 0.2, name + ": the feet are at the ground (" + sole + " at " + t + ")");
                // ahead of the line from the hip to the sole, as a person's
                double bent = (now[7 + side * 3] - now[4]) * (sole - now[5]) - (knee - now[5]) * (now[13 + side * 3] - now[4]);
                Check.that(bent < 2.0E-3, name + ": a knee bends the way a knee does (" + bent + " at " + t + ")");
                if (t > KneelScene.IN) {
                    knees = Math.min(knees, knee);
                }
                Check.that(now[18 + side * 3 + 2] > 0.05, name + ": no hand in the ground (" + now[18 + side * 3 + 2] + " at " + t + ")");
            }
            if (was != null) {
                for (int k = 0; k < now.length; k += 3) {
                    double far = Math.sqrt(Math.pow(now[k] - was[k], 2) + Math.pow(now[k + 1] - was[k + 1], 2) + Math.pow(now[k + 2] - was[k + 2], 2));
                    Check.that(far < 0.09, name + ": nothing of them jumps (" + k / 3 + ": " + far + " at " + t + ")");
                }
            }
            was = now;
        }
        if (gesture != Gesture.HUDDLE) {
            Check.that(knees < 0.2 * tall, name + ": a knee is on the ground (" + knees + ")");
        }
        // put down at once from the middle of it, they are on their feet again as smoothly
        for (int i = 0; i <= 40; i++) {
            KneelScene.at(gesture, woman, 60.0, 1.0 - i / 40.0, 5, wide, tall, c, legs);
            double[] now = new double[27];
            places(c, legs, now);
            Check.that(now[2] > 0.5 * tall, name + ": the shoulders stay up on the way (" + now[2] + ")");
        }
        double[] feet = new double[CosyStand.LEGS];
        double[] stands = new double[CosyScene.CHANNELS];
        KneelScene.at(gesture, woman, 0.0, 1.0, 5, wide, tall, stands, feet);
        for (int i = 0; i < legs.length; i++) {
            Check.near(legs[i], feet[i], 1.0E-9, name + ": it begins and ends on their feet");
        }
    }

    /** The neck, the hips, both knees, both soles, both hands, the crown (r, u, h each). */
    private static void places(double[] c, double[] legs, double[] out) {
        double[] p = new double[3];
        CosyScene.body(c, CosyScene.HEAD, 0.0, 0.0, 0.0, p);
        System.arraycopy(p, 0, out, 0, 3);
        CosyScene.body(c, CosyScene.HEAD, 0.0, 12.0, 0.0, p);
        System.arraycopy(p, 0, out, 3, 3);
        double half = 6.0 / 16.0 * c[CosyScene.TALL];
        for (int side = 0; side < 2; side++) {
            int at = CosyStand.HERS + side * 6;
            double[] hip = new double[3];
            CosyScene.body(c, CosyScene.HEAD, side == 0 ? -1.9 : 1.9, 12.0, 0.0, hip);
            double[] b = CosyLimb.bend(hip, new double[] {legs[at], legs[at + 1], legs[at + 2]}, new double[] {legs[at + 3], legs[at + 4], legs[at + 5]}, half, half);
            System.arraycopy(b, 0, out, 6 + side * 3, 3);
            System.arraycopy(b, 3, out, 12 + side * 3, 3);
            System.arraycopy(c, side == 0 ? CosyScene.RIGHT_HAND : CosyScene.LEFT_HAND, out, 18 + side * 3, 3);
        }
        CosyScene.head(c, CosyScene.HEAD, 0.0, -8.0, 0.0, p);
        System.arraycopy(p, 0, out, 24, 3);
    }

    /** Both renderers of the sea's people ask for them, and a body in a fight is never one of them. */
    private static void wired() throws Exception {
        Path src = Path.of("src/main/java/com/hexhaki/piece/client");
        for (String file : new String[] {"npc/CivilianRenderer.java", "npc/SeaFighterRenderer.java"}) {
            Check.that(Files.readString(src.resolve(file)).contains("KneelFx.draws("), file + " draws them down on the ground");
        }
        Check.that(Files.readString(src.resolve("npc/SeaFighterRenderer.java")).contains("fighter.shownMove() == null && !fighter.shownClash()"), "never in a move");
        Check.that(Files.readString(src.resolve("cosy/KneelFx.java")).contains("ClientMemory.of("), "who is down is forgotten with the world");
    }
}
