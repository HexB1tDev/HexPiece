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
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunAimView;
import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunRules;

/**
 * 4.2.1: prints GunAimView's first-person aims as JSON for tools/aim_preview.py: the rise (aim 0 to 1), the shot and its kick, the
 * reload with the left hand and the ball. 4.9.4: a gun's key after it (the Longarm's: shouldered, both hands).
 * java -cp build/preview:build/classes AimDump [slim|wide] [gun]
 */
public final class AimDump {
    public static void main(String[] args) {
        boolean slim = args.length > 0 && args[0].equals("slim");
        Gun gun = Gun.FLINTLOCK;
        for (Gun g : Gun.values()) {
            if (args.length > 1 && g.key().equals(args[1])) {
                gun = g;
            }
        }
        GunRules.Spec spec = gun.spec();
        int fireTicks = spec.fireTicks();
        int reload = spec.reload();
        int step = reload > 30 ? 3 : 2;
        StringBuilder out = new StringBuilder("{\"rise\": [");
        for (int i = 0; i <= 6; i++) {
            out.append(i == 0 ? "" : ", ").append(view("aim " + i / 6.0, GunAimView.view(gun, i / 6.0F, GunAnims.HOLD, 0, slim, 0, 0)));
        }
        out.append("], \"fire\": [");
        int fire = GunAnims.FIRE + GunAnims.bucket(0);
        for (int t = 0; t <= fireTicks; t++) {
            out.append(t == 0 ? "" : ", ").append(view("fire t" + t, GunAimView.view(gun, 1, fire, t, slim, 0, 0)));
        }
        out.append("], \"reload\": [");
        for (int t = 0; t <= reload; t += step) {
            out.append(t == 0 ? "" : ", ").append(view("reload t" + t, GunAimView.view(gun, 1, GunAnims.RELOAD, t, slim, 0, 0)));
        }
        // every half tick of the shot and the reload and every step of the rise, for the checks (tools/aim_preview.py)
        out.append("], \"all\": [");
        boolean first = true;
        for (int i = 0; i <= 20; i++) {
            out.append(first ? "" : ", ").append(view("aim " + i / 20.0, GunAimView.view(gun, i / 20.0F, GunAnims.HOLD, 0, slim, 0, 0)));
            first = false;
        }
        for (float t = 0; t <= fireTicks; t += 0.5F) {
            out.append(", ").append(view("fire t" + t, GunAimView.view(gun, 1, fire, t, slim, 0, 0)));
        }
        for (float t = 0; t <= reload; t += 0.5F) {
            out.append(", ").append(view("reload t" + t, GunAimView.view(gun, 1, GunAnims.RELOAD, t, slim, 0, 0)));
        }
        System.out.println(out.append("]}"));
    }

    static String view(String label, GunAimView.View v) {
        return "{\"label\": \"" + label + "\", \"gun\": " + json(v.gun()) + ", \"right\": " + json(v.right()) + ", \"left\": " + json(v.left())
            + ", \"ball\": " + json(v.ball()) + ", \"ballIn\": " + v.ballIn() + ", \"kick\": " + v.kick() + ", \"muzzle\": ["
            + v.muzzle()[0] + ", " + v.muzzle()[1] + ", " + v.muzzle()[2] + "]}";
    }

    static String json(float[][] steps) {
        if (steps == null) {
            return "null";
        }
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < steps.length; i++) {
            b.append(i == 0 ? "" : ", ").append("[");
            for (int k = 0; k < steps[i].length; k++) {
                b.append(k == 0 ? "" : ", ").append(steps[i][k]);
            }
            b.append("]");
        }
        return b.append("]").toString();
    }
}
