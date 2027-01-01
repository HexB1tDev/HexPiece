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
import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.SwingView;

/**
 * How a sheathed or drawn sword lies in the hand, in the first person (client/sword/HolsterHand):
 * {@code HiltEyes string:KEY/POSE[/TICK] OUT/ WxH 0-0:1}, POSE holster, held, charge, draw or sheathe.
 */
public final class HiltEyes extends EyeShots {
    /** How long the iai is held before it is let go here (ticks). */
    static final float HOLD = 30.0F;
    private String pose;
    private float tick;

    public static void main(String[] args) throws Exception {
        run(args, HiltEyes::new);
    }

    @Override
    void set(String move, int t) {
        String[] what = move.substring(move.indexOf(':') + 1).split("/");
        super.set("string:GROUND:" + what[0], t);
        this.pose = what[1];
        this.tick = what.length > 2 ? Float.parseFloat(what[2]) : 0.0F;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        People.Frame view = this.hand(to);
        DrawView.Pose p = switch (this.pose) {
            case "holster" -> DrawView.holster(this.katana, false, 0.0F, 0.0F);
            case "held" -> DrawView.held(this.katana, false, 0.0F, 0.0F);
            case "charge" -> DrawView.charge(this.katana, false, this.tick, 0.0F, 0.0F);
            case "chargedraw" -> DrawView.chargeDraw(this.katana, false, this.tick, 0.0F, 0.0F);
            case "coil" -> SwingView.coil(this.katana, this.tick, null).pose(this.katana, false, 0.0F, 0.0F, SwingView.gleam(this.katana, this.tick));
            case "iai" -> this.tick < HOLD ? SwingView.coil(this.katana, this.tick, null).pose(this.katana, false, 0.0F, 0.0F, SwingView.gleam(this.katana, this.tick))
                : SwingView.at(this.katana, com.hexhaki.piece.sword.SwordAnims.QUICK_CUT, this.tick - HOLD, SwingView.coil(this.katana, HOLD, null), false)
                    .pose(this.katana, false, 0.0F, 0.0F);
            case "draw" -> DrawView.draw(this.katana, false, this.tick, 28.0F, 20.0F, 0.0F, 0.0F);
            default -> DrawView.sheathe(this.katana, false, this.tick, 24.0F, 21.0F, 0.0F, 0.0F);
        };
        double px = px(this.katana);
        if (p.saya() != null) {
            this.blade(to, apply(view.copy(), p.saya()).size(px, px, px), this.katana, true, 0.0, 0.0, t);
        }
        if (p.blade() != null) {
            this.blade(to, apply(view.copy(), p.blade()).size(px, px, px), this.katana, false, 1.0, 0.0, t);
        }
        arm(to, view, p.left(), false);
        arm(to, view, p.right(), true);
    }
}
