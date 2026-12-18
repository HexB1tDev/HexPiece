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

import com.hexhaki.piece.client.wild.WildPose;
import com.hexhaki.piece.wild.WildBrain;
import com.hexhaki.piece.wild.WildKind;

import java.util.Map;

/**
 * A wild animal's bones as the client lays them (client/wild/WildPose), for tools/wild_view.py. Args: species seconds speed [action
 * actionSeconds] (action: attack, warn, rest, display, death, hurt; turn: its turn in degrees a tick). Prints
 * "B name rx ry rz px py pz sx sy sz" and "H width height".
 */
public final class WildDump {
    public static void main(String[] args) {
        WildKind kind = null;
        for (WildKind k : WildKind.values()) {
            if (k.id.equals(args[0])) {
                kind = k;
            }
        }
        WildPose pose = new WildPose(kind);
        WildPose.State s = new WildPose.State();
        s.seconds = Double.parseDouble(args[1]);
        s.speed = Double.parseDouble(args[2]) * kind.pace;
        s.walkTime = s.seconds / kind.stride;
        s.runTime = s.seconds / kind.stride;
        if (args.length > 4) {
            double t = Double.parseDouble(args[4]);
            switch (args[3]) {
                case "attack" -> s.action = WildBrain.ATTACK;
                case "warn" -> s.action = WildBrain.WARN;
                case "rest" -> s.action = WildBrain.REST;
                case "display" -> s.action = WildBrain.DISPLAY;
                case "death" -> s.deathSeconds = t;
                case "hurt" -> s.hurtSeconds = t;
                case "turn" -> s.turn = t;
                default -> { }
            }
            s.actionSeconds = t;
        }
        for (Map.Entry<String, double[]> e : pose.pose(s).entrySet()) {
            double[] p = e.getValue();
            System.out.println("B " + e.getKey() + " " + p[0] + " " + p[1] + " " + p[2] + " " + p[3] + " " + p[4] + " " + p[5] + " " + p[6]
                + " " + p[7] + " " + p[8]);
        }
        System.out.println("H " + kind.width + " " + kind.height);
    }
}
