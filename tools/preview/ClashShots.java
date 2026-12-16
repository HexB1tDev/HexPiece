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
import com.hexhaki.piece.clash.Attack;
import com.hexhaki.piece.clash.ClashMesh;
import com.hexhaki.piece.clash.ClashOutcome;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * 6.2.6: the clashes' 3D look (clash/ClashMesh) for FxPreview: two fighters (blocks for scale) facing each other across x, 4.4 blocks
 * apart, their attacks meeting 1.3 over the ground at z 7 (or high in the air: {@code air}). Shots after the camera:
 * {@code |clash:age:power:outcome:winner:kind} with kind {@code bare} (two fists), {@code steel} (blade on blade), {@code arm} (Armament on
 * both), {@code ryou} (two Ryou users, red and blue; their spherical lightning drawn with it; {@code ryoumesh} without it), {@code air} (an aerial clash, the line
 * pitched), or {@code fruit:<lookA>:<lookB>} (two powers: magma, ice, quake, light, fire, air).
 */
public final class ClashShots {
    private ClashShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].equals("clash")) {
            return false;
        }
        double age = Double.parseDouble(move[1]);
        float power = Float.parseFloat(move[2]);
        ClashOutcome.Kind outcome = ClashOutcome.Kind.values()[Integer.parseInt(move[3])];
        int winner = Integer.parseInt(move[4]);
        String kind = move[5];
        Attack.Look lookA = Attack.Look.PLAIN;
        Attack.Look lookB = Attack.Look.PLAIN;
        if (kind.equals("fruit")) {
            lookA = Attack.Look.valueOf(move[6].toUpperCase());
            lookB = Attack.Look.valueOf(move[7].toUpperCase());
        }
        boolean air = kind.equals("air");
        double hy = air ? 6.0 : 0.0;
        double cx = 0.0;
        double cy = air ? 7.6 : 1.3;
        double cz = 7.0;
        double lx = 1.0;
        double ly = air ? -0.45 : 0.0;
        // the fighters, as blocks (a body's height and width), each a stride off the point along the line
        HieShots.body(sink, -2.2 - eye[0], hy + (air ? 1.0 : 0.0) - eye[1], cz - eye[2]);
        HieShots.body(sink, 2.2 - eye[0], hy - (air ? 1.0 : 0.0) - eye[1], cz - eye[2]);
        boolean steel = kind.equals("steel");
        boolean armed = kind.equals("arm") || kind.startsWith("ryou") || steel;
        boolean ryouKind = kind.startsWith("ryou");
        int ryouA = ryouKind ? 0xFFE0242C : 0;
        int ryouB = ryouKind ? 0xFF2A7BFF : 0;
        if (steel) {
            lookA = Attack.Look.STEEL;
            lookB = Attack.Look.STEEL;
        }
        ClashMesh.Clash c = new ClashMesh.Clash(cx - eye[0], cy - eye[1], cz - eye[2], lx, ly, 0.0, power, outcome, winner, armed && !steel,
            armed && !steel, steel, ryouA, ryouB, lookA, lookB, air ? 7.6 : 1.3, 23);
        ClashMesh.draw(sink, c, age);
        if (ryouA != 0 && !kind.equals("ryoumesh")) {
            // the Haki lightning of both colours bursting out of the point in a sphere (client/haki/HakiBolts.clash builds these bolts)
            for (com.hexhaki.piece.haki.Bolt bolt : com.hexhaki.piece.haki.ClashBurst.bolts(power, ryouA & 0xFFFFFF, ryouB & 0xFFFFFF, 1.3, 23L)) {
                com.hexhaki.piece.haki.BoltMesh.build(bolt, com.hexhaki.piece.haki.BoltMesh.Frame.at(cx - eye[0], cy - eye[1], cz - eye[2]),
                    age - bolt.delay, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5, (glow, xyz, argb) -> sink.quad(xyz, argb));
            }
        }
        return true;
    }
}
