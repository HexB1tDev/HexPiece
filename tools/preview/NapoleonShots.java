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
import com.hexhaki.piece.style.SoulView;

/**
 * Napoleon's blade in its owner's hand, seen as client/sword/SwordCamera shows it from behind: {@code NapoleonShots CLIP OUT/ WxH FROM-TO:STEP}, CLIP
 * one of his sword clips without "sword_" and "_napoleon" (idle, guard, yoko ...) or a whole clip's name; HOMIES=1: with the homies out, in their frame;
 * FRAME=side,up,back,turned: another place for the camera.
 */
public final class NapoleonShots extends SoulShots {
    public static void main(String[] args) throws Exception {
        run(args, NapoleonShots::new);
    }

    @Override
    void set(String move, int t) {
        super.set("rest", 0);
        boolean homies = System.getenv("HOMIES") != null;
        SoulView.Frame frame = homies ? SoulView.REST : SoulView.BLADE;
        boolean turned = true;
        String own = System.getenv("FRAME");
        if (own != null) {
            double[] v = java.util.Arrays.stream(own.split(",")).mapToDouble(Double::parseDouble).toArray();
            frame = new SoulView.Frame(v[0], v[1], v[2]);
            turned = v[3] > 0;
        }
        double[] cam = new double[5];
        SoulView.place(this.look[0], this.look[1], this.look[2], this.myYaw, frame, cam);
        double yaw = Math.toRadians(this.myYaw + (turned ? cam[3] : 0.0));
        double down = Math.toRadians(this.pitch + (turned ? cam[4] : 0.0));
        this.eye = new double[] {this.me[0] + cam[0], this.me[1] + 1.62 + cam[1], this.me[2] + cam[2]};
        this.at = new double[] {this.eye[0] - Math.sin(yaw) * Math.cos(down), this.eye[1] - Math.sin(down), this.eye[2] + Math.cos(yaw) * Math.cos(down)};
        String round = System.getenv("ROUND");
        if (round != null) {
            // from round him: degrees off his own facing (0: from behind, 90: his right side), how far, how high, looking how far ahead of him
            double[] v = java.util.Arrays.stream(round.split(",")).mapToDouble(Double::parseDouble).toArray();
            double r = Math.toRadians(this.myYaw + v[0]);
            double ahead = Math.toRadians(this.myYaw);
            this.at = new double[] {this.me[0] - Math.sin(ahead) * v[3], this.me[1] + 1.0, this.me[2] + Math.cos(ahead) * v[3]};
            this.eye = new double[] {this.at[0] + Math.sin(r) * v[1], this.me[1] + v[2], this.at[2] - Math.cos(r) * v[1]};
        }
        String clip = "sword_" + move + "_napoleon";
        this.clip = new java.io.File("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json").exists() ? clip : move;
        this.tick = t;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        if (System.getenv("HOMIES") != null) {
            super.effects("rest", t, to);
        }
        this.napoleon(to, t, 1000);
        // the crosshair
        to.look(this.eye, this.myYaw, this.pitch, 0.0, 70.0);
    }
}
