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
import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunAimView;
import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunRules;

/**
 * A gun in the first person as client/gun/GunHand draws it: held relaxed, fired out of it, reloaded and let down again, then aimed.
 * {@code GunEyes string:longarm|flintlock OUT/ WxH FROM-TO:STEP}.
 */
public final class GunEyes extends EyeShots {
    private static final double SIZE = Gun.SCALE * GunAimView.LARGER;
    private Gun gun;
    private KatanaMesh mesh;
    private GunAimView.View view;
    private float flash;

    public static void main(String[] args) throws Exception {
        run(args, GunEyes::new);
    }

    @Override
    void set(String move, int t) {
        super.set("string:GROUND:gryphon", t);
        this.now = t;
        if (this.gun == null) {
            for (Gun g : Gun.values()) {
                if (g.key().equals(move.substring(move.indexOf(':') + 1))) {
                    this.gun = g;
                }
            }
            try {
                this.mesh = KatanaMesh.read("/assets/hexhaki/gun/" + this.gun.key() + ".hkm", this.gun.key());
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        }
        GunRules.Spec spec = GunRules.of(this.gun);
        int shot = 20;
        int load = shot + this.gun.spec().fireTicks();
        int end = load + spec.reload();
        int anim = t < shot ? GunAnims.HOLD : t < load ? GunAnims.FIRE + GunAnims.bucket(0.0F) : t < end ? GunAnims.RELOAD : GunAnims.HOLD;
        float into = t < shot ? t : t < load ? t - shot : t < end ? t - load : t - end;
        // as client/gun/GunAim has it: up for the shot, held, sinking; then the aim
        double up = t < shot ? 0.0 : Math.min(1.0, (t - shot + 1.0) / spec.aim());
        if (t >= load + 14) {
            up = Math.max(0.0, 1.0 - (t - load - 14) * 0.12);
        }
        if (t >= end + 10) {
            up = Math.min(1.0, (t - end - 10) * 0.25);
        }
        float aim = (float) (up * up * (3.0 - 2.0 * up));
        this.view = GunAimView.view(this.gun, aim, anim, into, false, 0.0F, t);
        this.flash = GunAnims.firing(anim) && into >= spec.aim() && into < spec.aim() + 2 ? (into - spec.aim()) / 2.0F : -1.0F;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        People.Frame eye = this.hand(to);
        People.Frame f = apply(eye.copy(), this.view.gun()).size(SIZE, SIZE, SIZE);
        AimShots.mesh(to, f, this.mesh, this.gun.rank() < 0 ? "gun" : "grand_line");
        arm(to, eye, this.view.right(), true);
        arm(to, eye, this.view.left(), false);
    }
}
