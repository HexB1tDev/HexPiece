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
 * moves keep the reach and the cooldowns of its design, and it is the slowest of the forms. Every human move's clip, hand move and
 * energy cost is there.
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
            for (String clip : new String[] {"worm_attract", "worm_rupture"}) {
                Check.that(zip.getEntry("assets/hexhaki/player_animation/" + clip + ".json") != null, clip + ": its player clip");
                Check.that(com.hexhaki.piece.style.HandMoves.moves(clip), clip + ": its first-person hand move");
            }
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

    /** The slithers' weights and pace over every speed it can go (under the ground at twice its pace the fastest). */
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
        Check.that(com.hexhaki.piece.server.WormServer.SPEED < 0.0
            && com.hexhaki.piece.server.WormServer.SPEED < com.hexhaki.piece.server.BakoServer.SPEED,
            "the slowest of the forms: under a player's own pace and the Bakotsu's");
    }

    /** Its moves' reach and cooldowns as its design gives them. */
    static void reach() {
        Check.that(WormMoves.ATTRACT_REACH == 20.0, "Abyssal Attraction: a 20-block cone");
        Check.that(WormMoves.RUPTURE_STEPS * WormMoves.RUPTURE_STEP == 25.0 && WormMoves.RUPTURE_WIDE == 5.0,
            "Subterranean Rupture: 25 blocks long, 5 wide");
        Check.that(WormMoves.DEVOUR_REACH == 40.0 && WormMoves.DEVOUR_MOST == 120 && WormForm.TICKS[WormForm.DEVOUR_CHARGE] == 50,
            "Abyssal Devourer: a 40-block cone, held up to 6 s after a 2.5 s charge");
        Check.that(WormMoves.HORROR_MOST == 160 && WormMoves.HORROR_RADIUS == 8.0,
            "Subterranean Horror: up to 8 s under the ground, an 8-block eruption");
        Check.that(WormMoves.SLAM_RADIUS == 15.0 && WormMoves.SLAM_STUN == 40 && WormForm.SLAM_CHARGE == 70,
            "Cataclysmic Body Slam: 15 blocks, a 2 s stun, after a 3.5 s charge");
        Check.that(WormMoves.ATTRACT_COOL == 300 && WormMoves.RUPTURE_COOL == 400 && WormMoves.DEVOUR_COOL == 600
            && WormMoves.HORROR_COOL == 500 && WormMoves.SLAM_COOL == 800, "the cooldowns: 15, 20, 30, 25 and 40 s");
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
