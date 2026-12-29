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
import com.hexhaki.piece.sword.BackCarry;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordCombo;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwordRules;

/**
 * Pirates with the crews' blades as client/npc/SeaFighterRenderer draws them: their poses from the NPCs' own tables, the blade worn, taken out
 * and swung through the ground string. {@code DeckhandShots crew:KEY,KEY...[:back] OUT/ WxH FROM-TO:STEP}.
 */
public class DeckhandShots extends BladeShots {
    private static final int CALM = 10;

    public static void main(String[] args) throws Exception {
        run(args, DeckhandShots::new);
    }

    private Katana[] blades;
    private People.Body[] crew;
    private boolean[] drawn;

    @Override
    void set(String move, int t) {
        String[] say = move.split(":");
        String[] keys = say[1].split(",");
        this.gone = true;
        this.blades = new Katana[keys.length];
        this.crew = new People.Body[keys.length];
        this.drawn = new boolean[keys.length];
        double yaw = say.length > 2 ? 180.0 : 0.0;
        for (int i = 0; i < keys.length; i++) {
            this.blades[i] = Katana.byKey(keys[i]);
            this.crew[i] = this.somebody((i - (keys.length - 1) * 0.5) * 2.3, 0.0, "pirate_" + (i + 1), yaw - 24.0);
            this.play(i, t);
        }
        this.eye = new double[] {0.0, 1.6, 1.25 * keys.length + 1.2};
        this.at = new double[] {0.0, 1.05, 0.0};
        this.wide = 34.0 + 6.0 / keys.length;
    }

    /** What fighter {@code i} does at {@code t}, as npc/SeaFighter has it: calm, the blade out, then cut after cut. */
    private void play(int i, int t) {
        Katana k = this.blades[i];
        int anim = SwordAnims.NONE;
        double ticks = 0.0;
        double at = CALM;
        if (k.patrolMace() && t >= at) {
            anim = SwordAnims.DRAW;
            ticks = t - at;
            at += SwordRules.drawTicks(k);
        }
        SwordMove last = null;
        while (t >= at) {
            SwordMove move = SwordCombo.next(SwordMove.Branch.GROUND, last == null && !k.patrolMace(), last, (long) at, (long) at);
            int slow = k.patrolMace() && SwordAnims.slowed(SwordAnims.npcName(SwordAnims.of(move), k)) ? SwordRules.MACE_SLOW : 1;
            anim = SwordAnims.of(move);
            ticks = t - at;
            at += (move.finisher() ? move.duration() + 8 : move.cancel()) * slow;
            last = move;
        }
        String name = SwordAnims.npcName(anim, k);
        if (name != null && last != null && ticks > SwordAnims.duration(anim, k) * SwordAnims.pace(name)) {
            anim = SwordAnims.GUARD;
            name = SwordAnims.npcName(anim, k);
        }
        this.drawn[i] = SwordAnims.drawn(anim, (float) ticks, k);
        this.crew[i].elbows = true;
        this.crew[i].pose = name == null ? null : StylePoser.sample(name, SwordAnims.frame(anim, (float) ticks));
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        for (int i = 0; i < this.crew.length; i++) {
            Katana k = this.blades[i];
            People.Body b = this.crew[i];
            if (k.patrolMace()) {
                double px = px(k);
                People.Frame back = b.parts[1].copy().move(BackCarry.GUARD[0] / 16, BackCarry.GUARD[1] / 16, BackCarry.GUARD[2] / 16).turnDeg(2, -BackCarry.TILT)
                    .turnDeg(0, -BackCarry.LEAN).size(px, px, px);
                this.blade(to, this.drawn[i] ? hand(b, k) : back, k, false, 0.0, 0.0, t);
            } else {
                this.blade(to, saya(b, k), k, true, 0.0, 0.0, t);
                this.blade(to, this.drawn[i] ? hand(b, k) : saya(b, k), k, false, this.drawn[i] ? 1.0 : 0.0, 0.0, t);
            }
        }
    }
}
