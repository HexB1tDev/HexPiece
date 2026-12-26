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
import com.hexhaki.piece.fleet.GunPlaces;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 1.8.8: a gun's kit in hand aboard a ship, moment by moment, as client/fleet/GunHand and fleet/GunPlaces have it, for tools/gun_hand.py.
 * Usage: GunHandDump SHIP KIND FOLDER WIDTH HEIGHT (GUI pixels), each line of the input a moment: "x y z lookX lookY lookZ turn click"
 * (her frame; turn: the wheel's steps; click 1: a right-click; kind "-" instead of a number of steps: the kit put away). Prints for each
 * moment "T n", "H bone" (hidden), "B bone rx ry rz px py pz sx sy sz", "G bone turn x y z" and "N bone" (the likeness's roots and bones),
 * "W fits|refused" (its words, drawn to FOLDER/n.png by ui/DecorView as the game draws them).
 */
public final class GunHandDump {
    public static void main(String[] a) throws Exception {
        String id = a[0];
        String kind = a[1];
        int w = Integer.parseInt(a[3]);
        int h = Integer.parseInt(a[4]);
        ShipType bare = ShipTypes.get(id);
        List<String> installed = new ArrayList<>();
        for (ShipType.Slot s : bare.slots) {
            if (!GunPlaces.holds(s)) {
                installed.add(s.socket());
            }
        }
        Map<String, GunPlaces.Place> places = new TreeMap<>();
        Map<String, ShipPose> poses = new HashMap<>();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder out = new StringBuilder();
        int turned = -1;
        int n = 0;
        for (String line = in.readLine(); line != null; line = in.readLine(), n++) {
            String[] p = line.trim().split("\\s+");
            double[] eye = {Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2])};
            double[] look = {Double.parseDouble(p[3]), Double.parseDouble(p[4]), Double.parseDouble(p[5])};
            ShipType now = ShipTypes.fitted(bare, installed, Map.of(), places);
            GunPlaces.Aim aim = p[6].equals("-") ? null : GunPlaces.aim(now, kind, turned, eye, look);
            int way = p[6].equals("-") ? 0 : Integer.parseInt(p[6]);
            if (aim != null && way != 0) {
                turned = GunPlaces.more(aim.heading(), way);
                aim = GunPlaces.aim(now, kind, turned, eye, look);
            }
            out.append("T ").append(n).append('\n');
            BufferedImage image = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.scale(2, 2);
            UiPreview.ImageCanvas c = new UiPreview.ImageCanvas(g);
            if (aim != null) {
                String what = Shipwright.kindName(kind).toLowerCase(java.util.Locale.ROOT);
                com.hexhaki.piece.ui.DecorView.placing(c, w / 2, h / 2, "Right-click", aim.why() == null ? "Set the " + what + ", facing " + GunPlaces.side(aim.heading()) : aim.why(),
                    aim.why() == null, "Shift + wheel turns it", 1.0);
                out.append("W ").append(aim.why() == null ? "fits" : "refused").append('\n');
                if (!aim.socket().isEmpty()) {
                    for (Map.Entry<String, double[]> e : GunPlaces.roots(bare, aim).entrySet()) {
                        row(out.append("G ").append(e.getKey()), e.getValue());
                    }
                    for (String bone : GunPlaces.bones(bare, aim.socket())) {
                        out.append("N ").append(bone).append('\n');
                    }
                }
            }
            g.dispose();
            javax.imageio.ImageIO.write(image, "png", new File(a[2], n + ".png"));
            if (aim != null && aim.why() == null && p[7].equals("1")) {
                installed.add(aim.socket());
                if (aim.place() != null) {
                    places.put(aim.socket(), aim.place());
                }
                now = ShipTypes.fitted(bare, installed, Map.of(), places);
                System.err.println(n + ": " + aim.socket() + " set at " + aim.place());
            }
            for (String b : ShipPose.GONE) {
                out.append("H ").append(b).append('\n');
            }
            for (ShipType.Slot slot : now.slots) {
                for (String b : now.installed.contains(slot.socket()) ? List.<String>of() : slot.bones()) {
                    out.append("H ").append(b).append('\n');
                }
            }
            for (Map<String, List<String>> choices : now.optionBones.values()) {
                for (Map.Entry<String, List<String>> choice : choices.entrySet()) {
                    for (String b : choice.getKey().equals("default") ? List.<String>of() : choice.getValue()) {
                        out.append("H ").append(b).append('\n');
                    }
                }
            }
            ShipType drawn = now;
            int guns = now.guns.size();
            double[] since = new double[guns];
            java.util.Arrays.fill(since, 99.0);
            for (Map.Entry<String, double[]> e : poses.computeIfAbsent(now.key, k -> new ShipPose(drawn, ShipClips.get(id)))
                .compute(30.0 + n * 0.08, 0.0, 1.0, 1.0, 0.0, new float[guns], new float[guns], since).entrySet()) {
                row(out.append("B ").append(e.getKey()), e.getValue());
            }
        }
        System.out.print(out);
    }

    private static void row(StringBuilder out, double[] values) {
        for (double v : values) {
            out.append(' ').append((float) v);
        }
        out.append('\n');
    }
}
