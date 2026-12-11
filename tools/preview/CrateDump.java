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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.fleet.HookArt;
import com.hexhaki.piece.fleet.SpearArt;
import java.util.Locale;

/**
 * 5.4.3: the very quads client/fleet/CrateRenderer, ChestItemRenderer and CrateHookRenderer draw (fleet/ChestArt, fleet/SpearArt), for
 * tools/crate_preview.py. Each argument one piece:
 * {@code chest:rank:time:yaw:roll:pitch:x:y:z:light[:open]} (its middle at x, y, z) or {@code spear:yaw:pitch:x:y:z:light} (its point there);
 * 5.4.9: {@code hook:yaw:pitch:roll:x:y:z:light} (fleet/HookArt, client/fleet/BoardingHookRenderer: its crown there).
 * Each quad one line: its 12 coordinates, then its 4 colours (argb, hex), then the piece's index.
 */
public final class CrateDump {
    private CrateDump() {
    }

    public static void main(String[] args) {
        StringBuilder out = new StringBuilder();
        for (int p = 0; p < args.length; p++) {
            String[] v = args[p].split(":");
            int piece = p;
            double[] at = new double[3];
            FireMesh.Sink sink = (xyz, argb) -> {
                for (int k = 0; k < 12; k++) {
                    out.append(String.format(Locale.ROOT, "%.5f ", xyz[k] + at[k % 3]));
                }
                for (int k = 0; k < 4; k++) {
                    out.append(Integer.toHexString(argb[k])).append(' ');
                }
                out.append(piece).append('\n');
            };
            if (v[0].equals("chest")) {
                ChestArt.chest(sink, Integer.parseInt(v[1]), ChestArt.rotation(d(v[3]), d(v[4]), d(v[5])), d(v[6]), d(v[7]), d(v[8]), d(v[9]),
                    d(v[2]), v.length > 10 ? d(v[10]) : 0.0);
            } else if (v[0].equals("hook")) {
                at[0] = d(v[4]);
                at[1] = d(v[5]);
                at[2] = d(v[6]);
                HookArt.hook(sink, d(v[1]), d(v[2]), d(v[3]), d(v[7]), 1.0);
            } else {
                at[0] = d(v[3]);
                at[1] = d(v[4]);
                at[2] = d(v[5]);
                SpearArt.spear(sink, d(v[1]), d(v[2]), d(v[6]), 1.0);
            }
        }
        System.out.print(out);
    }

    static double d(String s) {
        return Double.parseDouble(s);
    }
}
