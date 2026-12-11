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
import com.hexhaki.piece.gear.ToonForce;

/**
 * 3.3.1: Toon Force's squash for one clip, tick by tick, as client/gear/NikaToon plays it (the clip's beats kicking the spring), for
 * tools/clip_gif.py. Usage: java -cp build/classes:build/preview ToonDump clip ticks  (prints "tick squash" lines, ticks 0 to ticks).
 */
public final class ToonDump {
    public static void main(String[] args) {
        ToonForce.Score score = ToonForce.score(args[0]);
        int ticks = Integer.parseInt(args[1]);
        double[] spring = new double[2];
        double played = -1.0E-6;
        System.out.println("0 0.0");
        for (int t = 1; t <= ticks; t++) {
            // the client's tick: the beats up to this tick, then the spring (NikaToon.tick)
            double kick = score == null ? 0 : score.kicks(played, t);
            played = t;
            ToonForce.step(spring, kick);
            System.out.println(t + " " + spring[0]);
        }
    }
}
