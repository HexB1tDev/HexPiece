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
import com.hexhaki.piece.fleet.Decor;
import java.util.Map;
import java.util.TreeMap;

/**
 * How a decoration's parts stand (fleet/Decor.pose), for tools/decor_preview.py: {@code piece since,since,... [arg] [mark] [day time] [turned]};
 * a line a frame ("F since") and a line a bone (its name and nine values).
 */
public final class DecorDump {
    private DecorDump() {
    }

    public static void main(String[] a) {
        Decor d = Decor.of(a[0]);
        int arg = a.length > 2 ? Integer.parseInt(a[2]) : 0;
        int mark = a.length > 3 ? Integer.parseInt(a[3]) : 0;
        double time = a.length > 4 ? Double.parseDouble(a[4]) : 4500.0;
        double turned = a.length > 5 ? Double.parseDouble(a[5]) : 0.0;
        for (String s : a[1].split(",")) {
            double since = Double.parseDouble(s);
            Decor.Pose pose = new Decor.Pose();
            d.pose(new Decor.View(1000.0 + Math.max(0.0, since), 7, since, arg, mark, 3, time, turned), pose);
            System.out.println("F " + since);
            for (Map.Entry<String, double[]> e : new TreeMap<>(pose.bones).entrySet()) {
                StringBuilder line = new StringBuilder("B ").append(e.getKey());
                for (double v : e.getValue()) {
                    line.append(' ').append(v);
                }
                System.out.println(line);
            }
        }
    }
}
