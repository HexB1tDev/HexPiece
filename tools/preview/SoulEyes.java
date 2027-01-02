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
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.style.OwnArms;
import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.NapoleonView;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwingView;

/**
 * The Soru Soru no Mi's moves through their own player's eyes (soru/SoulArms, sword/NapoleonView): {@code SoulEyes MOVE OUT/ WxH FROM-TO:STEP}, MOVE
 * one of SoulShots's, or napoleon, napoleon_back, held or a cut (CUTS, at half speed); HEAD=1: Napoleon comes off the head.
 */
public final class SoulEyes extends SoulShots {
    private static final java.util.Set<String> CUTS = java.util.Set.of("yoko", "kesa", "gyaku_yoko", "gyaku_kesa", "makko", "kiriage", "tsuki", "flurry");
    public static void main(String[] args) throws Exception {
        run(args, SoulEyes::new);
    }

    private boolean grabbing;
    private int into;

    @Override
    void set(String move, int t) {
        boolean alone = move.startsWith("napoleon") || move.equals("held") || CUTS.contains(move);
        this.grabbing = move.equals("pocus") && t < SoruRules.POCUS_GRAB;
        this.into = t;
        super.set(alone ? "rest" : move, alone ? 0 : move.equals("pocus") ? Math.max(0, t - SoruRules.POCUS_GRAB) : t);
        this.gone = true;
        this.met = false;
        this.aim = null;
        this.from = System.getenv("HEAD") != null ? IkokuRules.FROM_HEAD : IkokuRules.FROM_BLADE;
        this.eye = new double[] {this.me[0], this.me[1] + 1.62, this.me[2]};
        this.at = new double[] {this.eye[0] + this.look[0], this.eye[1] + this.look[1], this.eye[2] + this.look[2]};
    }

    @Override
    void napoleon(People.Canvas to, int t, int end) {
        // (drawn in the hand's own pass)
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        super.effects(move.startsWith("napoleon") || move.equals("held") || CUTS.contains(move) ? "rest" : move, move.equals("pocus") ? Math.max(0, t - SoruRules.POCUS_GRAB) : t, to);
        java.util.Arrays.fill(to.depth, 1e9);
        to.look(this.eye, this.myYaw, this.pitch, 0.0, 70.0);
        People.Frame view = new People.Frame().move(this.eye[0], this.eye[1], this.eye[2]).turnDeg(1, 180.0 - this.myYaw).turnDeg(0, -this.pitch);
        DrawView.Pose p = null;
        int form = NapoleonRules.BLADE;
        double age = 1000.0;
        switch (move) {
            case "ikoku" -> {
                p = NapoleonView.ikoku(this.from, t, false, 0.0F, 0.0F).pose();
                form = IkokuRules.turn(this.from, t);
                age = IkokuRules.turnAge(this.from, t);
            }
            case "napoleon", "napoleon_back" -> {
                form = move.equals("napoleon") ? NapoleonRules.DEPLOY : NapoleonRules.RETRACT;
                age = t;
                p = NapoleonView.turning(form, t, false, 0.0F, 0.0F).pose();
            }
            case "held" -> p = DrawView.held(Katana.NAPOLEON, false, 0.0F, 0.0F);
            case "yoko", "kesa", "gyaku_yoko", "gyaku_kesa", "makko", "kiriage", "tsuki" -> p = SwingView.at(Katana.NAPOLEON,
                SwordAnims.MOVES + SwordMove.valueOf(move.toUpperCase(java.util.Locale.ROOT)).ordinal(), t / 2.0, null, true).pose(Katana.NAPOLEON, false, 0.0F, 0.0F);
            case "flurry" -> p = SwingView.at(Katana.NAPOLEON, SwordAnims.FLURRY, t / 2.0, null, true).pose(Katana.NAPOLEON, false, 0.0F, 0.0F);
            default -> {
            }
        }
        if (p != null) {
            if (p.blade() != null) {
                this.him(to, EyeShots.apply(view.copy(), p.blade().length > 2 ? p.blade() : NapoleonView.fighting(p.blade())).size(1 / 16.0, 1 / 16.0, 1 / 16.0), form, age, t);
            }
            EyeShots.arm(to, view, p.right(), true);
            return;
        }
        String clip = this.grabbing ? "soru_grab" : SoulShots.clip(move);
        OwnArms.Seen was = move.equals("pocus") && !this.grabbing ? OwnArms.at("soru_grab", SoruRules.POCUS_GRAB, null) : null;
        OwnArms.Seen seen = clip == null ? null : OwnArms.at(clip, this.grabbing || !move.equals("pocus") ? this.into : this.into - SoruRules.POCUS_GRAB, was);
        if (seen == null) {
            seen = OwnArms.still();
        }
        EyeShots.arm(to, view, DrawView.rightArm(seen.right(), false), true);
        if (seen.leftSeen()) {
            EyeShots.arm(to, view, DrawView.leftArm(seen.left(), false), false);
        }
    }

    /** Napoleon in the katanas' frame, as client/sword/NapoleonDraw.inKatanaFrame draws him. */
    private void him(People.Canvas to, People.Frame g, int form, double age, int t) {
        double[] held = new double[8];
        NapoleonRules.held(NapoleonRules.hold(form, age, true), NapoleonRules.size(form, age), true, held);
        g.move(held[0], held[1], held[2]);
        EyeShots.about(g, held[3], held[4], held[5], held[6]);
        g.size(held[7], held[7], held[7]);
        boolean hat = !NapoleonRules.angry(form, age);
        if (hat) {
            g.move(NapoleonRules.GUARD_X, NapoleonRules.GUARD_Y, 0.0).turnDeg(2, NapoleonRules.GUARD_TURN).size(NapoleonRules.GUARD, NapoleonRules.GUARD, NapoleonRules.GUARD);
        }
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.scale = 1.0;
        pose.alpha = 1.0;
        pose.own = true;
        pose.age = 1000.0 + t;
        pose.seed = 5;
        pose.dye = -1;
        pose.glare = NapoleonRules.grim(form, age);
        pose.blade = NapoleonRules.blade(form, age);
        pose.grip = NapoleonRules.grip(form, age, true);
        pose.plume = NapoleonRules.plume(form, age);
        pose.snapped = form == NapoleonRules.DEPLOY && age >= NapoleonRules.SNAP ? age - NapoleonRules.SNAP : 1000.0;
        String name = hat ? HomieRig.NAPOLEON_HAT : HomieRig.NAPOLEON_SWORD;
        HomieRig.Sink drawn = RigShots.on(to, name, 0.0, 0.0, 0.0);
        double[] world = new double[12];
        SoruArt.homie((xyz, uv, nx, ny, nz, argb, bright) -> {
            for (int k = 0; k < 4; k++) {
                System.arraycopy(g.at(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]), 0, world, k * 3, 3);
            }
            drawn.quad(world, uv, nx, ny, nz, argb, bright);
        }, RigShots.rig().form(name), pose);
        if (pose.snapped < 14.0 && !hat) {
            com.hexhaki.piece.soru.SoulMotes.snap((xyz, argb) -> {
                for (int k = 0; k < 4; k++) {
                    double[] at = g.at(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]);
                    world[k * 3] = at[0] - this.eye[0];
                    world[k * 3 + 1] = at[1] - this.eye[1];
                    world[k * 3 + 2] = at[2] - this.eye[2];
                }
                this.sink.quad(world, argb);
            }, NapoleonRules.FOOT_AT[0], NapoleonRules.FOOT_AT[1], NapoleonRules.TIP_AT[0], NapoleonRules.TIP_AT[1], pose.snapped, 5);
        }
    }
}
