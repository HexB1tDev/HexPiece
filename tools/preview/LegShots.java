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

import com.hexhaki.piece.blackleg.LegFire;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.style.StyleRig;

/**
 * Black Leg's previews for FxPreview: {@code |bleg:tick:clip[:power][:h]} the user in a clip at a tick, the right leg alight
 * (sixpowers' preview's camera numbers apply; {@code h}: Ifrit Jambe, the blue fire of Armament Haki); {@code |bstride:age[:h]} Sky
 * Walk's stride of a burning leg.
 */
public final class LegShots {
    private LegShots() {
    }

    static double[] leg(String clip, double tick, double along) {
        return StyleRig.limb(StylePoser.sample(clip, (float) Math.max(0.0, tick)), StyleRig.RIGHT_LEG, 0.0, along, 0.0);
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (move[0].equals("bscorch")) {
            // a burning blow landing 1.6 blocks ahead at chest height, kicked straight ahead: bscorch:age[:h]
            double age = Double.parseDouble(move[1]);
            boolean blue = move[move.length - 1].equals("h");
            LegFire.scorch(sink, -eye[0], 1.2 - eye[1], 1.6 - eye[2], 0.0, 0.0, 1.0, age, blue, 11);
            return true;
        }
        if (move[0].equals("bstride")) {
            // a burning leg's kick off the air (Moon Walk): bstride:age[:h] (the user in the kick clip, the fire under the sole at the feet)
            double age = Double.parseDouble(move[1]);
            boolean blue = move[move.length - 1].equals("h");
            double lift = 2.0; // in midair, as it is thrown
            IronShots.user(sink, com.hexhaki.piece.sixpowers.Geppo.CLIPS[0], age, eye[0], eye[1] - lift, eye[2]);
            LegFire.stride(sink, -eye[0], lift - eye[1], -eye[2], age, 1, blue, 13);
            return true;
        }
        if (move[0].equals("bswipe")) {
            // a burning kick: bswipe:tick:MOVE[:blow][:h] (the user in its clip, the leg alight, and the fire of that blow's swing, the
            // first unless named)
            com.hexhaki.piece.style.StyleMove m = com.hexhaki.piece.style.StyleMove.valueOf(move[2]);
            double tick = Double.parseDouble(move[1]);
            boolean blue = move[move.length - 1].equals("h");
            String clip = m.animation();
            IronShots.user(sink, clip, tick, eye[0], eye[1], eye[2]);
            double[] knee = leg(clip, tick, 0.5);
            double[] foot = leg(clip, tick, 0.95);
            double[] was = leg(clip, tick - 1.0, 0.95);
            LegFire.leg(sink, knee[0] - eye[0], knee[1] - eye[1], knee[2] - eye[2], foot[0] - eye[0], foot[1] - eye[1], foot[2] - eye[2],
                foot[0] - was[0], foot[1] - was[1], foot[2] - was[2], 1.0, tick, blue, 5);
            int blow = move.length > 3 && move[3].matches("\\d+") ? Integer.parseInt(move[3]) : 0;
            int hit = m.hits()[Math.min(blow, m.hits().length - 1)].tick();
            double[] a = LegFire.arc(m, false, blow, StylePoser::sample);
            LegFire.swipe(sink, a[5] - eye[0], a[4] - eye[1], a[6] - eye[2], 0.0, 1.0, a[0], a[1], a[2], a[3], tick - hit + LegFire.SWEEP, blue, 7);
            return true;
        }
        if (!move[0].equals("bleg")) {
            return false;
        }
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double tick = Double.parseDouble(move[1]);
        String clip = move.length > 2 ? move[2] : "style_black_leg_stance";
        double power = move.length > 3 && !move[3].equals("h") ? Double.parseDouble(move[3]) : 1.0;
        boolean ifrit = move[move.length - 1].equals("h");
        IronShots.user(sink, clip, tick, ex, ey, ez);
        double[] knee = leg(clip, tick, 0.5);
        double[] foot = leg(clip, tick, 0.95);
        double[] was = leg(clip, tick - 1.0, 0.95);
        LegFire.leg(sink, knee[0] - ex, knee[1] - ey, knee[2] - ez, foot[0] - ex, foot[1] - ey, foot[2] - ez, foot[0] - was[0],
            foot[1] - was[1], foot[2] - was[2], power, tick, ifrit, 5);
        return true;
    }
}
