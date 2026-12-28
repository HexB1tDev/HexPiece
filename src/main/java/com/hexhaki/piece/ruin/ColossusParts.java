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
package com.hexhaki.piece.ruin;

/**
 * The guardians of the vaults part by part (pure): the sun king's champion, the dragon's, the sea's, each of the stones of its own vault.
 * Every part has its joint at the origin and looks south; limbs hang down from theirs. How they move: vault/Colossus.
 */
public final class ColossusParts {
    private ColossusParts() {
    }

    private static double[] p(double... v) {
        return v;
    }

    private record Skin(Stone body, Stone plate, Stone trim, Stone cloth, Stone deep) {
    }

    private static Skin skin(int look) {
        return look == 0 ? new Skin(Stone.PALE, Stone.MARBLE, Stone.GOLD, Stone.RED, Stone.NIGHT) : look == 1 ? new Skin(Stone.DARK, Stone.RED, Stone.GOLD, Stone.ASH, Stone.NIGHT) : new Skin(Stone.SEA, Stone.WHITE, Stone.BRONZE, Stone.CORAL, Stone.NIGHT);
    }

    /** The part {@code word} names, of its right side (0) or its left (1). */
    public static Sculpture part(String word, int side, int look) {
        Sculpture s = new Sculpture(700 + look * 31L + word.hashCode() % 97).worn(0.05, 0.0).dry(9999);
        Skin k = skin(look);
        int e = side == 0 ? -1 : 1;
        switch (word) {
            case "hips" -> hips(s, k, look);
            case "torso" -> torso(s, k, look);
            case "skull" -> head(s, k, look);
            case "arm" -> arm(s, k, look, e);
            case "fore" -> fore(s, k, look, e);
            case "thigh" -> thigh(s, k, e);
            case "shin" -> shin(s, k);
            case "foot" -> foot(s, k, look);
            case "boulder" -> s.add(Stone.GREY, Shape.join(0.8, Shape.block(0, 0, 0, 3.0, 2.6, 2.8, 1.2), Shape.block(1.2, 1.0, -0.6, 2.4, 2.4, 2.2, 0.8), Shape.block(-1.2, -1.0, 0.8, 2.4, 1.8, 2.4, 0.8)));
            default -> weapon(s, k, look);
        }
        return s;
    }

    private static void hips(Sculpture s, Skin k, int look) {
        s.add(k.body, Shape.join(0.8, Shape.block(0, 0.2, 0, 3.9, 1.7, 2.7, 1.0), Shape.ball(-2.9, -0.4, 0, 2.3), Shape.ball(2.9, -0.4, 0, 2.3)));
        s.add(k.trim, Shape.block(0, 1.4, 0, 4.3, 0.7, 3.1, 0.9), Shape.block(0, 1.2, 3.2, 1.6, 1.5, 0.7, 0.5));
        s.paint(look == 1 ? Stone.EMBER : look == 0 ? Stone.RED : Stone.TIDE, Shape.block(0, 1.2, 3.9, 0.6, 0.6, 0.6, 0.0));
        // a war skirt all round it, wider below: strips of plate over cloth, one straight hem across both thighs, nothing that hangs between them
        double[][] tiers = {{0.0, 5.0, 3.6}, {-2.0, 6.0, 4.4}};
        for (double[] t : tiers) {
            Shape within = Shape.block(0, t[0], 0, t[1] - 1.0, 2.0, t[2] - 1.0, 0.8);
            s.add(k.cloth, Shape.block(0, t[0], 0, t[1], 1.0, t[2], 0.0).cut(0.0, within));
            for (int i = -1; i <= 1; i++) {
                for (int e = -1; e <= 1; e += 2) {
                    s.add(k.plate, Shape.block(i * 3.0, t[0], e * (t[2] - 0.5), 0.9, 1.0, 0.5, 0.0), Shape.block(e * (t[1] - 0.5), t[0], i * 3.0, 0.5, 1.0, 0.9, 0.0));
                }
            }
        }
        s.add(k.trim, Shape.block(0, -3.0, 0, 6.0, 0.5, 4.4, 0.0).cut(0.0, Shape.block(0, -3.0, 0, 5.0, 2.0, 3.4, 0.8)));
        // its corners taken off
        for (int e = -1; e <= 1; e += 2) {
            for (int f = -1; f <= 1; f += 2) {
                s.lost(Shape.block(e * 5.5, -2.0, f * 4.0, 0.6, 1.9, 0.6, 0.0), Shape.block(e * 4.6, 0.0, f * 3.2, 0.6, 0.9, 0.6, 0.0));
            }
        }
    }

    private static void torso(Sculpture s, Skin k, int look) {
        s.add(k.body, Shape.join(1.6, Shape.block(0, 1.6, 0, 3.4, 2.4, 2.4, 1.2), Shape.block(0, 6.6, 0.2, 5.0, 3.4, 3.2, 1.6), Shape.limb(p(-5.4, 9.0, -0.2), 2.2, p(5.4, 9.0, -0.2), 2.2)), Shape.limb(p(0, 9.6, 0.2), 1.9, p(0, 11.6, 0.6), 1.7));
        // the belly's plates, three over each other
        for (int i = 0; i < 3; i++) {
            s.add(k.plate, Shape.block(0, 0.6 + 1.5 * i, 2.5 + 0.18 * i, 2.7 + 0.3 * i, 0.6, 0.6, 0.3));
        }
        // the breastplate, cut open over the heart; the heart burns behind it
        Shape heart = Shape.ball(0, 6.4, 3.4, 1.7);
        s.add(k.plate, Shape.join(0.6, Shape.block(-2.5, 7.0, 2.9, 2.3, 2.3, 0.9, 0.7), Shape.block(2.5, 7.0, 2.9, 2.3, 2.3, 0.9, 0.7)).cut(0.0, heart));
        s.lost(Shape.ball(0, 6.4, 4.0, 1.9));
        s.add(look == 2 ? Stone.TIDE : Stone.EMBER, Shape.ball(0, 6.4, 2.7, 1.55));
        s.add(k.trim, Shape.ring(0, 0, 0, 2.2, 0.55).placed(Turn.to(0, 6.4, 3.8).pitch(90)));
        for (int i = 0; i < 4; i++) {
            double a = Math.PI * (0.25 + 0.5 * i);
            s.add(k.trim, Shape.limb(p(Math.sin(a) * 2.4, 6.4 + Math.cos(a) * 2.4, 3.8), 0.55, p(Math.sin(a) * 4.0, 6.4 + Math.cos(a) * 3.4, 3.2), 0.5));
        }
        // the back: a spine of plates
        for (int i = 0; i < 4; i++) {
            s.add(k.plate, Shape.block(0, 1.4 + 2.3 * i, -2.9 - 0.2 * i, 1.0, 0.9, 0.9, 0.3));
        }
        switch (look) {
            case 0 -> {
                // the sun behind its head
                Turn on = Turn.to(0, 14.4, -3.4).pitch(90);
                s.add(Stone.GOLD, Shape.ring(0, 0, 0, 4.6, 0.75).placed(on), Shape.block(0, 9.6, -3.2, 0.7, 2.0, 0.6, 0.0));
                for (int i = 0; i < 12; i++) {
                    double a = Math.PI * 2 * i / 12;
                    if (Math.cos(a) < -0.75) {
                        continue;
                    }
                    double far = i % 2 == 0 ? 8.6 : 7.0;
                    s.add(Stone.GOLD, Shape.limb(p(Math.sin(a) * 5.0, 14.4 + Math.cos(a) * 5.0, -3.4), 0.9, p(Math.sin(a) * far, 14.4 + Math.cos(a) * far, -3.6), 0.4));
                }
                s.add(k.cloth, Shape.block(0, 4.0, -4.0, 3.8, 5.6, 0.5, 0.0));
                s.add(k.trim, Shape.block(0, -1.4, -4.0, 3.8, 0.5, 0.5, 0.0));
            }
            case 1 -> {
                // the dragon's back: scales that stand up
                for (int i = 0; i < 5; i++) {
                    double y = 1.0 + 2.2 * i;
                    double far = 1.2 + 1.2 * Math.sin(Math.PI * (i + 0.6) / 5.0);
                    s.add(Stone.RED, Shape.limb(p(0, y, -3.0), 0.9, p(0, y + 1.0, -3.6 - far), 0.4));
                }
                s.add(k.trim, Shape.rope(new double[][] {{-5.6, 10.4, 1.8, 0.6}, {-2.6, 9.8, 3.4, 0.6}, {0, 9.4, 3.9, 0.7}, {2.6, 9.8, 3.4, 0.6}, {5.6, 10.4, 1.8, 0.6}}, 4));
            }
            default -> {
                // a sail of fins, coral grown on one shoulder
                for (int i = 0; i < 6; i++) {
                    double a = Math.toRadians(-52 + 21 * i);
                    s.add(i % 2 == 0 ? Stone.BRONZE : Stone.SEA, Shape.limb(p(0, 7.4, -3.2), 0.8, p(Math.sin(a) * 6.4, 8.4 + Math.cos(a) * 7.6, -4.6), 0.45));
                }
                s.add(Stone.CORAL, Shape.limb(p(5.0, 10.6, -1.0), 1.0, p(6.6, 13.6, -1.6), 0.6), Shape.limb(p(5.6, 11.8, -1.2), 0.7, p(4.2, 13.8, -0.4), 0.5), Shape.limb(p(6.2, 12.4, -1.4), 0.6, p(8.2, 13.6, -0.8), 0.45));
            }
        }
    }

    private static void head(Sculpture s, Skin k, int look) {
        if (look == 1) {
            dragon(s);
            return;
        }
        s.add(k.body, Shape.limb(p(0, -0.8, 0), 1.8, p(0, 1.2, 0.2), 1.8));
        s.add(k.body, Shape.join(0.7, Shape.block(0, 3.6, 0.2, 2.7, 3.0, 2.7, 1.2), Shape.block(0, 1.5, 1.2, 2.0, 1.2, 1.9, 0.7), Shape.block(0, 4.9, 2.6, 2.6, 0.55, 0.8, 0.0)), Shape.block(0, 3.6, 3.4, 0.55, 1.2, 0.7, 0.0), Shape.block(-1.6, 2.6, 2.7, 0.9, 0.6, 0.7, 0.3), Shape.block(1.6, 2.6, 2.7, 0.9, 0.6, 0.7, 0.3));
        s.lost(Shape.block(-1.4, 4.0, 3.3, 0.95, 0.5, 1.0, 0.0), Shape.block(1.4, 4.0, 3.3, 0.95, 0.5, 1.0, 0.0));
        s.paint(look == 0 ? Stone.EMBER : Stone.TIDE, Shape.block(-1.4, 4.0, 1.9, 1.0, 0.6, 1.0, 0.0), Shape.block(1.4, 4.0, 1.9, 1.0, 0.6, 1.0, 0.0));
        s.paint(k.deep, Shape.block(0, 1.5, 3.4, 1.5, 0.5, 0.9, 0.0));
        if (look == 0) {
            // a crown of rays, ear plates, a square beard bound with gold
            s.add(Stone.GOLD, Shape.block(0, 6.6, 0.2, 3.3, 0.8, 3.3, 1.0), Shape.block(-3.2, 3.2, 0.2, 0.6, 1.9, 1.3, 0.3), Shape.block(3.2, 3.2, 0.2, 0.6, 1.9, 1.3, 0.3));
            for (int i = 0; i < 7; i++) {
                double a = Math.PI * (i - 3) / 5.0;
                s.add(Stone.GOLD, Shape.limb(p(Math.sin(a) * 2.8, 7.2, 0.2 + Math.cos(a) * 2.8), 0.7, p(Math.sin(a) * 3.8, 9.8 + (i % 2 == 1 ? 1.4 : 0.0), 0.2 + Math.cos(a) * 3.8), 0.4));
            }
            s.add(Stone.RED, Shape.block(0, 6.6, 3.5, 0.6, 0.6, 0.5, 0.0));
            s.add(Stone.WHITE, Shape.block(0, -0.9, 3.0, 1.6, 2.0, 0.9, 0.3));
            s.add(Stone.GOLD, Shape.block(0, -1.0, 3.0, 1.7, 0.5, 1.0, 0.0), Shape.block(0, -3.0, 3.0, 1.7, 0.5, 1.0, 0.0));
        } else {
            // fins for ears, a crown of coral and bronze, weed and arms of squid for a beard
            s.add(Stone.BRONZE, Shape.block(0, 6.7, 0.2, 3.1, 0.7, 3.1, 0.9));
            for (int i = 0; i < 5; i++) {
                double a = Math.PI * (i - 2) / 3.4;
                s.add(i % 2 == 0 ? Stone.BRONZE : Stone.CORAL, Shape.limb(p(Math.sin(a) * 2.6, 7.2, 0.2 + Math.cos(a) * 2.6), 0.7, p(Math.sin(a) * 3.9, i % 2 == 0 ? 10.6 : 9.4, 0.2 + Math.cos(a) * 3.5), 0.4));
            }
            for (int e = -1; e <= 1; e += 2) {
                for (int i = 0; i < 3; i++) {
                    double a = Math.toRadians(56 + 32 * i);
                    s.add(i == 1 ? Stone.WHITE : Stone.BRONZE, Shape.limb(p(e * 2.6, 3.8, 0), 0.7, p(e * (2.6 + 3.6 * Math.sin(a)), 3.8 + 3.6 * Math.cos(a), -1.4), 0.4));
                }
            }
            double[] x = {-2.0, -1.0, 0.0, 1.0, 2.0};
            for (int i = 0; i < 5; i++) {
                double out = x[i] * 1.25;
                s.add(i % 2 == 0 ? Stone.CORAL : Stone.BRONZE, Shape.rope(new double[][] {{x[i] * 0.9, 1.0, 2.8, 0.9}, {out, -1.4, 4.2, 0.85}, {out * 1.15, -3.6 - (i % 2) * 1.2, 4.0, 0.75}, {out * 1.45, -5.0 - (i % 2) * 1.4, 5.2, 0.6}}, 5));
            }
            s.add(Stone.TIDE, Shape.block(0, 6.8, 3.5, 1.0, 0.6, 0.5, 0.0));
        }
    }

    /** A dragon's head: a long muzzle held low, open jaws, horns swept back, a mane. */
    private static void dragon(Sculpture s) {
        for (int i = 0; i < 9; i++) {
            double a = Math.toRadians(-132 + 33 * i);
            double far = i % 2 == 0 ? 7.0 : 5.6;
            s.add(Stone.ASH, Shape.rope(new double[][] {{Math.sin(a) * 2.2, 3.6 + Math.cos(a) * 2.0, 0.4, 1.4}, {Math.sin(a) * 4.4, 3.4 + Math.cos(a) * 3.8, -1.8, 1.2}, {Math.sin(a) * far, 3.0 + Math.cos(a) * far * 0.9, -4.8, 0.6}}, 5));
        }
        Turn low = Turn.to(0, 4.4, 1.0).pitch(16);
        s.add(Stone.DARK, Shape.limb(p(0, -0.8, 0), 2.0, p(0, 2.4, 0), 2.3));
        s.add(Stone.DARK, Shape.join(0.8, Shape.egg(0, 0.2, 0, 3.2, 2.7, 3.0), Shape.block(0, -0.2, 4.6, 1.9, 1.2, 3.2, 0.6), Shape.block(0, 0.4, 7.4, 2.3, 1.1, 1.0, 0.6)).placed(low));
        s.add(Stone.GOLD, Shape.block(-2.0, 2.2, 2.6, 0.9, 0.6, 2.0, 0.0).placed(low), Shape.block(2.0, 2.2, 2.6, 0.9, 0.6, 2.0, 0.0).placed(low), Shape.block(0, 1.6, 5.4, 0.6, 0.5, 2.2, 0.0).placed(low));
        s.paint(Stone.EMBER, Shape.block(-2.4, 0.9, 3.0, 1.0, 0.7, 1.1, 0.0).placed(low), Shape.block(2.4, 0.9, 3.0, 1.0, 0.7, 1.1, 0.0).placed(low));
        s.paint(Stone.NIGHT, Shape.block(-1.2, 1.0, 8.4, 0.6, 0.6, 0.6, 0.0).placed(low), Shape.block(1.2, 1.0, 8.4, 0.6, 0.6, 0.6, 0.0).placed(low));
        Turn jaw = Turn.to(0, 2.0, 1.0).pitch(34);
        s.add(Stone.DARK, Shape.join(0.4, Shape.block(0, -0.6, 3.6, 1.7, 0.7, 3.4, 0.4), Shape.limb(p(-1.9, 0.4, 0), 1.1, p(-1.6, -0.2, 4.0), 0.7), Shape.limb(p(1.9, 0.4, 0), 1.1, p(1.6, -0.2, 4.0), 0.7)).placed(jaw));
        s.add(Stone.EMBER, Shape.block(0, 0.5, 2.8, 1.0, 0.6, 2.4, 0.0).placed(jaw));
        for (int e = -1; e <= 1; e += 2) {
            s.add(Stone.BONE, Shape.block(e * 1.5, -1.9, 7.3, 0.5, 1.0, 0.5, 0.0).placed(low), Shape.block(e * 1.5, -1.6, 5.3, 0.5, 0.6, 0.5, 0.0).placed(low), Shape.block(e * 1.5, 0.8, 6.2, 0.5, 0.9, 0.5, 0.0).placed(jaw));
            s.add(Stone.GOLD, Shape.rope(new double[][] {{e * 1.8, 6.4, 0.2, 1.1}, {e * 3.2, 8.6, -2.2, 1.0}, {e * 4.4, 10.4, -5.0, 0.85}, {e * 4.0, 12.8, -6.8, 0.6}}, 7), Shape.limb(p(e * 3.2, 8.8, -2.4), 0.9, p(e * 5.4, 10.8, -2.0), 0.6));
            s.add(Stone.RED, Shape.rope(new double[][] {{e * 2.2, 4.0, 7.6, 0.7}, {e * 4.2, 3.4, 8.4, 0.7}, {e * 5.4, 1.4, 7.4, 0.65}, {e * 6.0, -0.8, 6.6, 0.6}}, 7));
        }
        s.add(Stone.RED, Shape.limb(p(0, 7.0, 1.4), 1.0, p(0, 8.8, -1.8), 0.7));
    }

    private static void arm(Sculpture s, Skin k, int look, int e) {
        s.add(k.body, Shape.limb(p(0, 0.2, 0), 2.1, p(0, -5.4, 0), 1.6));
        s.add(k.trim, Shape.ring(0, -3.9, 0, 1.8, 0.5));
        // the shoulder's plates, one over another
        s.add(k.plate, Shape.egg(e * 0.5, 1.0, 0, 3.0, 2.3, 3.0).cut(0.0, Shape.block(0, -2.2, 0, 9, 2.4, 9, 0.0)), Shape.block(e * 1.6, -1.0, 0, 1.2, 1.0, 2.2, 0.5));
        s.add(k.trim, Shape.ring(e * 0.5, 0.4, 0, 2.9, 0.5));
        if (look == 0) {
            s.add(Stone.GOLD, Shape.block(e * 0.6, 3.4, 0, 0.6, 0.8, 0.6, 0.0));
        } else if (look == 1) {
            s.add(Stone.BONE, Shape.limb(p(e * 1.2, 2.6, 0), 1.0, p(e * 3.0, 5.0, -0.4), 0.4), Shape.limb(p(e * 2.6, 1.4, 0), 0.8, p(e * 4.6, 2.8, -0.2), 0.35));
        } else {
            for (int i = -1; i <= 1; i++) {
                s.add(Stone.BRONZE, Shape.limb(p(e * 0.6, 3.0, i * 1.4), 0.55, p(e * 2.8, 2.2, i * 2.2), 0.5));
            }
        }
    }

    private static void fore(Sculpture s, Skin k, int look, int e) {
        s.add(k.body, Shape.ball(0, 0, 0, 1.75), Shape.limb(p(0, 0, 0), 1.5, p(0, -4.4, 0), 1.6));
        // the bracer, a spike or a fin at the elbow, the fist with the seams of its fingers
        s.add(k.plate, Shape.limb(p(0, -1.6, 0), 1.9, p(0, -3.8, 0), 2.15).cut(0.0, Shape.block(0, 0.4, 0, 9, 1.6, 9, 0.0)));
        s.add(k.trim, Shape.ring(0, -4.0, 0, 2.0, 0.5));
        if (look == 1) {
            s.add(Stone.BONE, Shape.limb(p(0, 0, -1.2), 0.9, p(0, 0.6, -3.4), 0.35));
        } else if (look == 2) {
            s.add(Stone.BRONZE, Shape.limb(p(0, -1.0, -1.6), 0.7, p(0, 1.4, -3.6), 0.4), Shape.limb(p(0, -2.4, -1.8), 0.7, p(0, -0.6, -3.8), 0.4));
        } else {
            s.add(Stone.GOLD, Shape.ball(0, 0, -1.6, 0.9));
        }
        s.add(k.body, Shape.block(0, -5.7, 0.2, 1.7, 1.5, 1.8, 0.7), Shape.block(-e * 1.5, -5.2, 1.2, 0.6, 1.1, 0.8, 0.2));
        if (look == 1) {
            for (int i = -1; i <= 1; i++) {
                s.add(Stone.BONE, Shape.limb(p(i * 1.2, -6.8, 1.2), 0.5, p(i * 1.2, -7.8, 2.2), 0.35));
            }
        }
    }

    private static void thigh(Sculpture s, Skin k, int e) {
        s.add(k.body, Shape.limb(p(0, 0, 0), 2.3, p(0, -5.4, 0), 1.8));
        s.add(k.plate, Shape.block(0, -2.8, 1.8, 1.5, 1.9, 0.7, 0.5), Shape.block(e * 1.6, -3.8, 0, 0.7, 1.2, 1.4, 0.4));
    }

    private static void shin(Sculpture s, Skin k) {
        s.add(k.body, Shape.ball(0, 0, 0, 1.9), Shape.limb(p(0, 0, 0), 1.7, p(0, -4.4, 0), 1.6));
        s.add(k.plate, Shape.block(0, 0.2, 1.7, 1.5, 1.3, 0.8, 0.6), Shape.block(0, -2.4, 1.5, 1.6, 1.6, 0.8, 0.5));
        s.add(k.trim, Shape.block(0, 0.3, 2.4, 0.6, 0.6, 0.5, 0.0), Shape.ring(0, -3.6, 0.2, 1.8, 0.5));
    }

    /** From the ankle at the origin down to the floor one small block under it. */
    private static void foot(Sculpture s, Skin k, int look) {
        s.add(k.body, Shape.block(0, -0.5, 0.9, 2.0, 0.5, 2.9, 0.0), Shape.block(0, 0.4, 0.2, 1.8, 0.9, 1.9, 0.6), Shape.block(0, 0.3, 1.8, 1.6, 0.5, 1.4, 0.0));
        s.add(k.plate, Shape.block(0, 0.6, 2.2, 1.3, 0.5, 0.9, 0.0));
        for (int i = -1; i <= 1; i++) {
            s.add(look == 1 ? Stone.BONE : k.trim, Shape.block(i * 1.5, -0.5, 4.2, 0.5, 0.5, 0.5, 0.0));
        }
    }

    /** What it fights with, its shaft up through the hand at the origin: a maul with the sun for its head, a glaive, an anchor. */
    private static void weapon(Sculpture s, Skin k, int look) {
        s.add(look == 1 ? Stone.RED : look == 0 ? Stone.WOOD : Stone.BRONZE, Shape.limb(p(0.5, -7.6, 0.5), 0.75, p(0.5, 9.0, 0.5), 0.75));
        s.add(k.trim, Shape.ball(0.5, -7.5, 0.5, 1.3), Shape.block(0.5, -3.5, 0.5, 1.5, 0.5, 1.5, 0.4), Shape.block(0.5, 3.5, 0.5, 1.5, 0.5, 1.5, 0.4));
        if (look == 0) {
            Turn on = Turn.to(0.5, 11.5, 0.5).pitch(90);
            s.add(Stone.MARBLE, Shape.drum(0, 0, -2.4, 2.4, 3.2, 3.2).placed(on), Shape.block(0.5, 8.5, 0.5, 1.5, 0.5, 1.5, 0.0));
            s.add(Stone.GOLD, Shape.drum(0, 0, -3.0, 3.0, 2.2, 2.2).placed(on), Shape.ring(0, 0, 0, 3.4, 0.7).placed(on));
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 2 * i / 8;
                s.add(Stone.GOLD, Shape.limb(p(0.5 + Math.sin(a) * 3.6, 11.5 + Math.cos(a) * 3.6, 0.5), 1.0, p(0.5 + Math.sin(a) * 5.6, 11.5 + Math.cos(a) * 5.6, 0.5), 0.5));
            }
            s.paint(Stone.EMBER, Shape.block(0.5, 11.5, 0.5, 1.5, 1.5, 9, 0.8));
        } else if (look == 1) {
            // a broad blade, its edge to the front, a hook at its back, a tassel under it
            s.add(Stone.GOLD, Shape.block(0.5, 9.0, 0.5, 1.5, 1.0, 1.5, 0.4));
            s.add(Stone.WHITE, Shape.rope(new double[][] {{0.5, 10.0, 0.9, 1.5}, {0.5, 12.6, 2.0, 2.1}, {0.5, 15.4, 1.8, 1.9}, {0.5, 18.4, -0.4, 0.8}}, 8).cut(0.0, Shape.block(4.5, 14, 0, 3.5, 9, 9, 0.0), Shape.block(-3.5, 14, 0, 3.5, 9, 9, 0.0)));
            s.add(Stone.ASH, Shape.block(0.5, 13.0, 0.0, 0.5, 3.0, 0.5, 0.0), Shape.block(0.5, 12.5, -1.5, 0.5, 0.5, 1.5, 0.0), Shape.block(0.5, 13.5, -2.5, 0.5, 0.5, 0.5, 0.0));
            s.add(Stone.RED, Shape.block(0.5, 7.0, 1.5, 0.5, 1.0, 0.5, 0.0), Shape.block(0.5, 5.5, 2.0, 0.5, 1.5, 0.5, 0.0));
        } else {
            // an anchor's stock, its crown and its flukes, one before it and one behind: beside its head there is no room for them
            s.add(Stone.BRONZE, Shape.block(0.5, 5.5, 0.5, 0.5, 0.5, 3.5, 0.0), Shape.limb(p(0.5, 9.0, 0.5), 1.1, p(0.5, 13.0, 0.5), 1.4));
            for (int e = -1; e <= 1; e += 2) {
                s.add(Stone.BRONZE, Shape.rope(new double[][] {{0.5, 13.4, 0.5, 1.4}, {0.5, 12.8, 0.5 + e * 2.8, 1.25}, {0.5, 10.8, 0.5 + e * 5.0, 1.1}, {0.5, 8.0, 0.5 + e * 6.2, 0.8}}, 7), Shape.limb(p(0.5, 8.6, 0.5 + e * 4.4), 0.7, p(0.5, 9.8, 0.5 + e * 7.6), 0.6));
                s.add(Stone.WHITE, Shape.ball(0.5, 5.5, 0.5 + e * 3.5, 0.9));
            }
            s.add(Stone.CORAL, Shape.block(-1.0, 11.5, 1.5, 0.5, 1.5, 0.5, 0.0), Shape.block(-1.0, 12.5, 2.5, 0.5, 0.5, 0.5, 0.0));
            s.add(Stone.TIDE, Shape.block(-1.0, 13.5, 0.5, 0.5, 0.5, 0.5, 0.0));
        }
    }
}
