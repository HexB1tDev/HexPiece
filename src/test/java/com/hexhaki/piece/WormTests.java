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
package com.hexhaki.piece;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.sandworm.WormForm;
import com.hexhaki.piece.server.WormMoves;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

/**
 * The SandWorm. Its bubble keeps one body in sight at every tick and closes and bursts round the right one; its slithers always add
 * to one and play at a sane pace; the baked model carries every labelled clip at the length the form's table gives, every move's
 * strike inside its clip, every pose finite, lying on the ground and standing as tall as the camera and the effects assume. Its
 * moves keep the reach and the cooldowns of its design: quick to strike (every clip entered past its slow opening still strikes
 * after it begins, within a second and a half of the key), short cooldowns, a pace over a player's own. Only what fits its maw is
 * swallowed. Every human move's clip, hand move and energy cost is there.
 */
public final class WormTests {
    private WormTests() {
    }

    public static void main(String[] args) throws Exception {
        bubble();
        gaits();
        reach();
        Path jar;
        try (var files = Files.list(Path.of("build"))) {
            jar = files.filter(p -> p.getFileName().toString().matches("hexpiece-.*\\.jar"))
                .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified())).orElseThrow();
        }
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Check.that(zip.getEntry("assets/hexhaki/textures/item/worm_worm_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/worm_worm_no_mi.json") != null
                && zip.getEntry("assets/hexhaki/textures/piece/sandworm/sandworm.png") != null, "the SandWorm's icon, item model and atlas");
            for (String clip : new String[] {"worm_attract", "worm_fangs"}) {
                Check.that(zip.getEntry("assets/hexhaki/player_animation/" + clip + ".json") != null, clip + ": its player clip");
                Check.that(com.hexhaki.piece.style.HandMoves.moves(clip), clip + ": its first-person hand move");
            }
            Check.that(zip.getEntry("assets/hexhaki/player_animation/worm_rupture.json") == null, "the old Subterranean Rupture's clip is gone");
            try (InputStream in = zip.getInputStream(zip.getEntry("assets/hexhaki/sandworm/sandworm.sry"))) {
                model(DragonModel.read(in));
            }
        }
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.WORM) == com.hexhaki.piece.FruitRanks.Rank.MYTHICAL,
            "the SandWorm is Mythical");
        Check.that(com.hexhaki.piece.FruitLore.of("WORM") != null, "the SandWorm has its lore");
        Check.that(java.util.Arrays.asList(FormPain.SOUNDS).contains(FormPain.SANDWORM), "the SandWorm cries when hurt");
        for (com.hexhaki.fruit.FruitMove move : com.hexhaki.piece.server.WormKit.MOVES) {
            if (move.cooldown() != null) {
                Check.that(com.hexhaki.piece.server.FruitEnergy.listed(move), move.name() + ": its energy cost listed");
            }
        }
        Check.done("WormTests");
    }

    /** The bubble's beats for the SandWorm's change. */
    static void bubble() {
        Check.that(WormForm.FORM_TICKS == FormBubble.TICKS && WormForm.UNFORM_TICKS == FormBubble.TICKS, "it changes in one bubble's time");
        for (int phase : new int[] {WormForm.FORMING, WormForm.UNFORMING}) {
            boolean forming = phase == WormForm.FORMING;
            for (float t = 0.0F; t <= FormBubble.TICKS; t += 0.25F) {
                boolean human = !WormForm.humanHidden(phase, t);
                boolean creature = WormForm.shown(phase, t);
                Check.that(!(human && creature), (forming ? "forming" : "going back") + " " + t + ": never both bodies at once");
                Check.that(human || creature || FormBubble.hides(t), (forming ? "forming" : "going back") + " " + t
                    + ": a body in sight unless the closed film hides it");
                double r = WormForm.bubble(phase, t);
                Check.that(r >= Math.min(FormBubble.HUMAN_RADIUS, WormForm.BUBBLE) - 1.0E-6
                    && r <= Math.max(FormBubble.HUMAN_RADIUS, WormForm.BUBBLE) + 1.0E-6, "the bubble between its two bodies' sizes");
            }
            Check.near(WormForm.bubble(phase, 0.0F), forming ? FormBubble.HUMAN_RADIUS : WormForm.BUBBLE, 1.0E-6,
                "the bubble closes round the body there");
            Check.near(WormForm.bubble(phase, FormBubble.BURST), forming ? WormForm.BUBBLE : FormBubble.HUMAN_RADIUS, 1.0E-6,
                "and bursts round the other");
        }
        Check.that(WormForm.shown(WormForm.WORM, 0.0F) && WormForm.humanHidden(WormForm.WORM, 0.0F)
            && !WormForm.shown(WormForm.HUMAN, 0.0F) && !WormForm.humanHidden(WormForm.HUMAN, 0.0F), "the SandWorm, or the human");
    }

    /** The slithers' weights and pace over every speed it can go (under the ground at three times a player's pace the fastest). */
    static void gaits() {
        float[] w = new float[3];
        for (float speed = 0.0F; speed <= 1.0F; speed += 0.0025F) {
            float rate = WormForm.gait(speed, w);
            float sum = 0.0F;
            for (float x : w) {
                Check.that(x >= -1.0E-6F && x <= 1.0F + 1.0E-6F, "a slither's weight within 0..1 at " + speed);
                sum += x;
            }
            Check.near(sum, 1.0, 1.0E-4, "the slithers add to one at " + speed);
            Check.that(rate >= 0.7F && rate <= 1.9F, "played at a sane pace at " + speed + ": " + rate);
        }
        WormForm.gait(0.0F, w);
        Check.that(w[0] == 1.0F, "lying still: its idle");
        WormForm.gait(0.3F, w);
        Check.that(w[2] == 1.0F, "at a sprint: its fast slither");
        double[] eye = new double[3];
        WormForm.aimEye(0.0, 0.0, 0.0, 0.0F, eye);
        Check.that(eye[1] > WormForm.HEIGHT && eye[2] > 0.0 && Math.abs(eye[0]) < 1.0E-9,
            "the aim's eye over its skull, ahead along its facing (+z at yaw 0)");
        Check.that(com.hexhaki.piece.server.WormServer.SPEED > 0.0, "a pace over a player's own on the ground");
    }

    /** Its moves' reach, timing and cooldowns as its design gives them. */
    static void reach() {
        Check.that(WormMoves.ATTRACT_REACH == 20.0, "Abyssal Attraction: a 20-block cone");
        Check.that(WormMoves.FANGS_RANGE == 28.0 && WormMoves.FANGS_RADIUS == 4.5, "Sandworm Fangs: up to 28 blocks off, 4.5 round");
        Check.that(WormMoves.DEVOUR_REACH == 40.0 && WormMoves.DEVOUR_MOST == 100, "Abyssal Devourer: a 40-block cone, held up to 5 s");
        Check.that(WormMoves.DIVE_MOST == 200 && WormMoves.BREACH_RADIUS == 8.0, "Sand Dive: up to 10 s under the ground, an 8-block breach");
        Check.that(WormMoves.SLAM_RADIUS == 15.0 && WormMoves.SLAM_STUN == 40, "Cataclysmic Body Slam: 15 blocks, a 2 s stun");
        Check.that(WormMoves.AMBUSH_RANGE == 32.0 && WormMoves.AMBUSH_RADIUS == 12.0 && WormMoves.AMBUSH_PULL == 30,
            "Abyssal Ambush: up to 32 blocks off, a whirlpool 12 round pulling for 1.5 s");
        Check.that(WormMoves.ATTRACT_COOL == 140 && WormMoves.FANGS_COOL == 160 && WormMoves.DEVOUR_COOL == 240
            && WormMoves.DIVE_COOL == 120 && WormMoves.SLAM_COOL == 280 && WormMoves.AMBUSH_COOL == 600,
            "the cooldowns: 7, 8, 12, 6, 14 and 30 s");
        // every clip entered past its opening: the entry before the strike, and the strike within a second and a half of the key
        int[][] entered = {{WormForm.BITE, WormMoves.BITE_FROM, WormForm.BITE_AT}, {WormForm.TAIL_LEFT, WormMoves.LASH_FROM, WormForm.LASH_AT},
            {WormForm.DEVOUR_CHARGE, WormMoves.DEVOUR_FROM, WormForm.TICKS[WormForm.DEVOUR_CHARGE]},
            {WormForm.HORROR_DIVE, WormMoves.DIVE_FROM, WormForm.UNDER_AT}, {WormForm.BODY_SLAM, WormMoves.SLAM_FROM, WormForm.SLAM_AT}};
        for (int[] e : entered) {
            Check.that(e[1] >= 0 && e[1] < e[2] && e[1] < WormForm.TICKS[e[0]], WormForm.CLIPS[e[0]] + ": entered before its strike");
            Check.that(e[2] - e[1] <= 30, WormForm.CLIPS[e[0]] + ": strikes " + (e[2] - e[1]) + " ticks after the key");
        }
        Check.that(WormMoves.BITE_LOCK > WormForm.BITE_AT - WormMoves.BITE_FROM && WormMoves.LASH_LOCK > WormForm.LASH_AT - WormMoves.LASH_FROM,
            "the bite and the lash hold the keys past their strikes");
        Check.that(WormMoves.FANGS_SNAP > 0 && WormMoves.FANGS_SNAP < 10, "the fangs snap shut soon after they burst out");
        Check.that(com.hexhaki.piece.server.WormBelly.HELD == 60 && com.hexhaki.piece.server.WormBelly.WIDE == 2.0
            && com.hexhaki.piece.server.WormBelly.TALL == 3.5, "swallowed for 3 s; only what fits the maw");
        // its messages: every kind its own, all inside the SandWorm's range (client/sandworm/WormFx takes 640 to 679)
        int[] kinds = {com.hexhaki.piece.server.WormServer.PHASE, com.hexhaki.piece.server.WormServer.CLIP, WormMoves.VORTEX, WormMoves.BLAST,
            WormMoves.FANGS, WormMoves.PIT, WormMoves.ERUPTION, WormMoves.WAVE, WormMoves.GLOW, WormMoves.BOLT, WormMoves.SNAP, WormMoves.LASH,
            WormMoves.GUST};
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (int k : kinds) {
            Check.that(k >= 640 && k < 680 && seen.add(k), "the SandWorm's message " + k + ": its own, inside 640 to 679");
        }
        Check.that(WormMoves.LASH_OUT >= 10.0, "the tail lash's sand reaches out " + WormMoves.LASH_OUT + " blocks along the flank");
        // the bite's strike: the skull reared up as the maw gapes, driven down onto the bite, still before and after
        Check.that(WormForm.strike(WormForm.BITE, 0.0F) == 0.0F && WormForm.strike(WormForm.BITE, 13.0F) > 15.0F
            && WormForm.strike(WormForm.BITE, WormForm.BITE_AT) < -10.0F && Math.abs(WormForm.strike(WormForm.BITE, WormForm.BITE_AT + 10.0F)) < 0.5F
            && WormForm.strike(WormForm.SLITHER, 10.0F) == 0.0F, "the lunge bite rears the skull and drives it down onto the bite");
    }

    /**
     * Where the tail's tip lies across the body (model units, the model's own x: placed facing its way, the model's -x lies on its left)
     * {@code ticks} into {@code clip}: the rest vertex furthest back, skinned.
     */
    static float tailSide(DragonModel m, int clip, float ticks) {
        int bestPart = 0;
        int bestVertex = 0;
        float back = -Float.MAX_VALUE;
        DragonPose rest = new DragonPose(m);
        rest.rest();
        rest.solve();
        for (int p = 0; p < m.parts.length; p++) {
            float[] pos = new float[m.parts[p].vertices() * 3];
            rest.skin(m.parts[p], pos, new float[pos.length]);
            for (int v = 0; v < m.parts[p].vertices(); v++) {
                if (pos[v * 3 + 2] > back) {
                    back = pos[v * 3 + 2];
                    bestPart = p;
                    bestVertex = v;
                }
            }
        }
        WormForm.Motion mo = new WormForm.Motion();
        mo.action = clip;
        mo.actionTicks = ticks;
        mo.actionWeight = 1.0F;
        DragonPose pose = new DragonPose(m);
        WormForm.pose(m, pose, mo, ticks / 20.0F);
        float[] pos = new float[m.parts[bestPart].vertices() * 3];
        pose.skin(m.parts[bestPart], pos, new float[pos.length]);
        return pos[bestVertex * 3];
    }

    /** The baked model: its clips, their lengths, the strikes inside them, and every pose lying on the ground. */
    static void model(DragonModel m) {
        for (int i = 0; i < WormForm.CLIPS.length; i++) {
            DragonModel.Clip clip = m.clips.get(WormForm.CLIPS[i]);
            Check.that(clip != null, WormForm.CLIPS[i] + ": the labelled clip is in the model");
            if (clip != null) {
                Check.that(Math.abs(Math.round(clip.seconds() * 20.0F) - WormForm.TICKS[i]) <= 1,
                    WormForm.CLIPS[i] + ": its length " + clip.seconds() * 20.0F + " ticks as the table says " + WormForm.TICKS[i]);
            }
        }
        Check.that(WormForm.BITE_AT < WormForm.TICKS[WormForm.BITE] && WormForm.DEVOUR_AT < WormForm.TICKS[WormForm.DEVOUR_BITE]
            && WormForm.UNDER_AT < WormForm.TICKS[WormForm.HORROR_DIVE] && WormForm.ERUPT_AT < WormForm.TICKS[WormForm.HORROR_ERUPT]
            && WormForm.SLAM_CHARGE < WormForm.SLAM_AT && WormForm.SLAM_AT < WormForm.SWEEP_AT
            && WormForm.SWEEP_AT < WormForm.TICKS[WormForm.BODY_SLAM]
            && WormForm.LASH_AT < WormForm.TICKS[WormForm.TAIL_LEFT] && WormForm.LASH_AT < WormForm.TICKS[WormForm.TAIL_RIGHT],
            "every move strikes inside its own clip");
        Check.that(m.bone("Skull") >= 0, "the skull the look turns");
        // the lash throws its sand the way the tail whips (server/WormMoves.use): tail_left winds the tail up on the left and whips it
        // across to the right, tail_right the other way
        Check.that(tailSide(m, WormForm.TAIL_LEFT, WormForm.LASH_AT - 5) < -2.0F && tailSide(m, WormForm.TAIL_LEFT, WormForm.LASH_AT + 1) > 2.0F,
            "tail_left whips the tail from the left across to the right");
        Check.that(tailSide(m, WormForm.TAIL_RIGHT, WormForm.LASH_AT - 5) > 2.0F && tailSide(m, WormForm.TAIL_RIGHT, WormForm.LASH_AT + 1) < -2.0F,
            "tail_right whips the tail from the right across to the left");
        DragonPose pose = new DragonPose(m);
        WormForm.Motion mo = new WormForm.Motion();
        double lowest = Double.MAX_VALUE;
        double highest = -Double.MAX_VALUE;
        for (int g = 0; g < 3; g++) {
            for (int c = 0; c < WormForm.CLIPS.length + 3; c++) {
                // every clip over each slither, then the slither alone looking up, level and down
                boolean alone = c >= WormForm.CLIPS.length;
                java.util.Arrays.fill(mo.gaits, 0.0F);
                mo.gaits[g] = 1.0F;
                mo.cycle = 0.37F;
                mo.action = alone ? -1 : c;
                mo.actionTicks = alone ? 0.0F : WormForm.TICKS[c] * 0.5F;
                mo.actionWeight = alone ? 0.0F : 1.0F;
                mo.look = alone ? -30.0F + 25.0F * (c - WormForm.CLIPS.length) : 20.0F;
                mo.turn = -30.0F;
                String what = alone ? "a slither" : WormForm.CLIPS[c];
                WormForm.pose(m, pose, mo, 1.3F);
                double low = Double.MAX_VALUE;
                for (DragonModel.Part part : m.parts) {
                    float[] pos = new float[part.pos.length];
                    float[] nrm = new float[part.nrm.length];
                    pose.skin(part, pos, nrm);
                    for (int k = 0; k < pos.length; k += 3) {
                        Check.that(Float.isFinite(pos[k] + pos[k + 1] + pos[k + 2]), what + ": a finite pose");
                        low = Math.min(low, pos[k + 1]);
                        if (alone) {
                            highest = Math.max(highest, pos[k + 1]);
                        }
                    }
                }
                if (alone) {
                    lowest = Math.min(lowest, low);
                }
            }
        }
        // its slithers keep its belly on the ground (the model's ground at y 0), never sunk under it nor floating over it
        Check.that(lowest > -0.6 && lowest < 1.0, "its belly on the ground as it slithers: lowest " + lowest);
        // its crown's top at HEIGHT as it slithers, wherever it looks, and the aim's eye clear over it
        Check.that(highest * WormForm.SCALE > WormForm.HEIGHT * 0.85 && highest * WormForm.SCALE < WormForm.HEIGHT * 1.1
            && highest * WormForm.SCALE < WormForm.AIM_UP - 0.5, "its height as the camera and the aim assume: " + highest * WormForm.SCALE
            + " blocks");
    }
}
