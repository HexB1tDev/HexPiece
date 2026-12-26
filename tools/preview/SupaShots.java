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
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.supa.SupaArt;
import com.hexhaki.piece.supa.SupaRig;
import com.hexhaki.piece.supa.SupaSteel;

/**
 * The Supa Supa no Mi's shots for FxPreview: {@code supa:clip:tick:mask[:coat[:grown[:first]]]} a body in a clip with its blades and their
 * trails (mask as server/SupaMoves: 1 arm blades, 2 finger blades, 4 drills, 8 skates, 16 Spider's steel), and its cuts in the air by age:
 * supaslash, supacross, supagash, supabrand, supabloom, supaburst, supabore, supapass, supasaw, supawhirl, supathrust, supasparks, supaglance.
 */
final class SupaShots {
    private SupaShots() {
    }

    /** The steel into the scene, solid. */
    static SupaSteel.Plates plates(FireMesh.Sink sink) {
        return (xyz, nrm, argb) -> {
            boolean was = BajrangShots.solid;
            BajrangShots.solid = true;
            sink.quad(xyz, argb);
            BajrangShots.solid = was;
        };
    }

    /** The eye's own axes, looking at the body's middle. */
    static void view(double[] eye, SupaSteel.Frame f) {
        double[] back = {eye[0], eye[1] - 1.1, eye[2]};
        double l = Math.sqrt(back[0] * back[0] + back[1] * back[1] + back[2] * back[2]);
        for (int k = 0; k < 3; k++) {
            back[k] /= l;
        }
        double h = Math.max(1.0E-6, Math.hypot(back[0], back[2]));
        double[] right = {back[2] / h, 0, -back[0] / h};
        double[] up = {back[1] * right[2] - back[2] * right[1], back[2] * right[0] - back[0] * right[2], back[0] * right[1] - back[1] * right[0]};
        double[][] rows = {right, up, back};
        for (int r = 0; r < 3; r++) {
            System.arraycopy(rows[r], 0, f.view, r * 3, 3);
        }
    }

    static void body(FireMesh.Sink sink, double[] eye, String clip, double tick, int mask, double coat, double grown, double heat) {
        float[][] pose = clip.equals("none") ? new float[8][8] : StylePoser.sample(clip, (float) tick);
        StyleShow.Place place = new StyleShow.Place(-eye[0], -eye[1], -eye[2], 0.0);
        AstralArt.left(RageShots.clear(sink), pose, place);
        SupaSteel.Frame f = new SupaSteel.Frame();
        f.coat = coat;
        f.heat = heat;
        view(eye, f);
        SupaSteel.Plates out = plates(sink);
        if ((mask & 16) != 0) {
            for (int part = 0; part < SupaSteel.BOXES.length; part++) {
                skin(out, f, pose, place, part, grown);
            }
        }
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            if ((mask & 7) != 0) {
                SupaRig.frame(pose, false, right, place, f);
                SupaSteel.arm(out, f, mask, grown, grown, grown, tick * SupaSteel.DRILL_SPIN * (right ? 1 : -1), false);
            }
            if ((mask & 8) != 0) {
                SupaRig.frame(pose, true, right, place, f);
                SupaSteel.blade(out, f, SupaSteel.SKATE, SupaSteel.SKATE_MOUNT, grown, 1.0);
            }
            SupaArt.Cut cut = SupaArt.cut(clip);
            if (cut != null && (cut.sides() & (right ? 1 : 2)) != 0) {
                SupaArt.trail(sink, t -> StylePoser.sample(clip, (float) t), cut, tick, right, place, coat, 1.0);
            }
        }
    }

    /** One box of Spider's steel, its frame taken from the rig (0 head, 1 torso's upper half, 2 its lower, then arms and legs by halves). */
    static void skin(SupaSteel.Plates out, SupaSteel.Frame f, float[][] pose, StyleShow.Place place, int part, double grown) {
        double[] o = new double[3];
        double[] a = new double[3];
        place.put(SupaRig.skin(pose, part, 0, 0, 0), o);
        for (int c = 0; c < 3; c++) {
            place.put(SupaRig.skin(pose, part, c == 0 ? 1 : 0, c == 1 ? 1 : 0, c == 2 ? 1 : 0), a);
            for (int r = 0; r < 3; r++) {
                f.m[r * 4 + c] = a[r] - o[r];
                f.m[r * 4 + 3] = o[r];
            }
        }
        SupaSteel.skin(out, f, SupaSteel.BOXES[part], SupaSteel.climbed(part, grown), part == 0 ? 0.45 : 0.0);
        SupaSteel.Mount fin = SupaSteel.fin(part);
        if (fin != null) {
            SupaSteel.blade(out, f, SupaSteel.FIN, fin, SupaSteel.finned(part, grown), 1.0);
        }
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double x = -eye[0];
        double y = 1.1 - eye[1];
        double z = -eye[2];
        double age = move[0].equals("supa") ? 0 : GomuShots.arg(move, 1, 3);
        double coat = GomuShots.arg(move, move[0].equals("supa") ? 4 : 2, 0);
        switch (move[0]) {
            case "supa" -> body(sink, eye, move[1], GomuShots.arg(move, 2, 0), Integer.parseInt(move[3]), coat, GomuShots.arg(move, 5, 1), GomuShots.arg(move, 6, 0));
            case "supaslash" -> SupaArt.crescent(sink, x, y, z + age * 1.5, 0, 0, 1, GomuShots.arg(move, 4, 0.22), GomuShots.arg(move, 3, 1), age, 1.0, coat);
            case "supacross" -> SupaArt.crossed(sink, x, y, z + age * 1.5, 0, 0, 1, 0.0, 1.6, age, 1.0, coat);
            case "supagash" -> SupaArt.gash(sink, x, y, z, 0.5, 1.2, 0.09, age, SupaArt.GASH_LIFE, coat);
            case "supabrand" -> SupaArt.brand(sink, x, y, z, 0.9, 8, age, coat, 3);
            case "supabloom" -> SupaArt.bloom(sink, x, y, z, 1.2, SupaArt.BREATH, age, coat, 3);
            case "supaburst" -> SupaArt.burst(sink, x, y, z, 4.6, 10, age, coat, 2);
            case "supabore" -> SupaArt.bore(sink, x, y, z + 1.6, 0, 0, 1, age, 1.0, coat, 3);
            case "supapass" -> SupaArt.pass(sink, x, y, z - 6, x, y, z, 1.0, coat, 3);
            case "supasaw" -> SupaArt.saw(sink, x, y, z, 0, 0, 1, 2.5, age * 0.95, 1.0, coat, 3);
            case "supawhirl" -> SupaArt.whirl(sink, x, y, z, 3.8, age * SupaArt.WHIRLS, 1.0, age, coat, 3, 1.0);
            case "supathrust" -> SupaArt.thrust(sink, x, y, z, 0, 0, 1, 1.15, age, coat, 3);
            case "supasparks" -> SupaArt.sparks(sink, x, y, z, 0, 0.2, 1, 1.0, age, 5);
            case "supaglance" -> SupaArt.glance(sink, x, y, z, 0, 1, age, 5);
            default -> {
                return false;
            }
        }
        return true;
    }
}
