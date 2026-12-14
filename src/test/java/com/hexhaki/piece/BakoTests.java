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

import com.hexhaki.piece.bakotsu.BakoForm;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.itsumade.ItsuForm;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

/**
 * 5.8.8: the Bakotsu and the yokai's black bubble. The bubble's beats keep one body in sight at every tick (never both, never neither
 * unless the closed film hides it), its radius closes round the one body and bursts round the other; the Itsumade's change keeps the
 * same beats. The gaits always add to one and play at a sane pace. The baked model carries every labelled clip at the length the
 * form's table gives, every move's strike inside its clip, every pose finite and standing on its hooves at the height the camera and
 * the hitbox assume. Every move's clip, hand move and energy cost is there.
 */
public final class BakoTests {
    private BakoTests() {
    }

    public static void main(String[] args) throws Exception {
        bubble();
        gaits();
        moves();
        Path jar;
        try (var files = Files.list(Path.of("build"))) {
            jar = files.filter(p -> p.getFileName().toString().matches("hexpiece-.*\\.jar"))
                .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified())).orElseThrow();
        }
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Check.that(zip.getEntry("assets/hexhaki/textures/item/bako_bako_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/bako_bako_no_mi.json") != null
                && zip.getEntry("assets/hexhaki/textures/piece/bakotsu/bakotsu.png") != null, "the Bakotsu's icon, item model and atlas");
            for (String clip : new String[] {"bako_awaken", "bako_impact", "bako_rush", "bako_rush_end", "bako_slash", "bako_pulse"}) {
                Check.that(zip.getEntry("assets/hexhaki/player_animation/" + clip + ".json") != null, clip + ": its player clip");
                Check.that(com.hexhaki.piece.style.HandMoves.moves(clip), clip + ": its first-person hand move");
            }
            try (InputStream in = zip.getInputStream(zip.getEntry("assets/hexhaki/bakotsu/bakotsu.sry"))) {
                model(DragonModel.read(in));
            }
        }
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.BAKO) == com.hexhaki.piece.FruitRanks.Rank.MYTHICAL,
            "the Bakotsu is Mythical");
        Check.that(com.hexhaki.piece.FruitLore.of("BAKO") != null, "the Bakotsu has its lore");
        Check.that(java.util.Arrays.asList(FormPain.SOUNDS).contains(FormPain.BAKOTSU), "the Bakotsu cries when hurt");
        Check.done("BakoTests");
    }

    /**
     * 6.1.3, the Bakotsu reimagined: its effects' kinds each its own, in BakoMoves' block (600 and 601 are BakoServer's); none left
     * for the ground tracers it lost (Glacial Rupture's row, Frozen Impact's fan, the gallop's hoofprints and trail, Absolute Zero's
     * bloom); every form move entered past its slow opening and striking within a second of its key; Glacial Slash thrown at once and
     * flying its whole reach in under a second; cooldowns in the Gura fruit's range.
     */
    static void moves() throws Exception {
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (String name : new String[] {"CIRCLE", "RUSH", "SLASH", "GATHER", "PULSE", "BEAM", "GALLOP", "CUT", "DOMAIN", "BOLT", "BLAST",
            "STOMP", "GRASP", "BITE", "SLAM", "CHILL"}) {
            int kind = com.hexhaki.piece.server.BakoMoves.class.getField(name).getInt(null);
            Check.that(kind >= 602 && kind < 640 && seen.add(kind), name + ": its own effect kind in 602..639 (" + kind + ")");
        }
        for (String gone : new String[] {"PRINT", "TRAIL", "ERUPT", "BLOOM", "FAN", "CRACK"}) {
            boolean there;
            try {
                com.hexhaki.piece.server.BakoMoves.class.getDeclaredField(gone);
                there = true;
            } catch (NoSuchFieldException none) {
                there = false;
            }
            Check.that(!there, gone + ": the ground tracer is gone");
        }
        int[][] entered = {
            {com.hexhaki.piece.server.BakoMoves.ZERO_ENTER, BakoForm.ZERO_FROM},
            {com.hexhaki.piece.server.BakoMoves.GALLOP_ENTER, BakoForm.GALLOP_FROM},
            {com.hexhaki.piece.server.BakoMoves.STOMP_ENTER, BakoForm.STOMP_AT},
            {com.hexhaki.piece.server.BakoMoves.SLAM_ENTER, BakoForm.SLAM_AT}};
        for (int[] e : entered) {
            Check.that(e[0] > 0 && e[0] < e[1] && e[1] - e[0] <= 20, "a form move entered at " + e[0] + ", before its strike at " + e[1]
                + ", which comes within a second");
        }
        Check.that(BakoForm.BITE_AT <= 12, "the bite within 0.6 s");
        double flight = com.hexhaki.piece.server.BakoMoves.SLASH_RANGE / com.hexhaki.piece.server.BakoMoves.SLASH_SPEED;
        Check.that(com.hexhaki.piece.server.BakoMoves.SLASH_AT <= 8 && flight <= 20.0,
            "Glacial Slash thrown at once and its whole reach flown in under a second: " + flight + " ticks");
        String src = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/BakoMoves.java"));
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("static final int (\\w+)_COOL = (\\d+);").matcher(src);
        int cools = 0;
        while (m.find()) {
            int ticks = Integer.parseInt(m.group(2));
            cools++;
            Check.that(ticks <= (m.group(1).equals("UNDERWORLD") ? 600 : 320), m.group(1) + ": its cooldown " + ticks / 20.0 + " s");
        }
        Check.that(cools >= 8, "every move's cooldown checked (" + cools + ")");
        // the clip art of the moves that lost their tracers draws in the air or where struck: the slash flies along the full look
        String art = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/bakotsu/BakoMoveFx.java"));
        Check.that(art.contains("e.ax(), e.ay(), e.az(), e.size(), e.by()") && art.contains("case BakoMoves.CUT -> BakoArt.cut(")
            && art.contains("case BakoMoves.CHILL -> BakoArt.chill("), "the slash, the cut and the chill drawn");
    }

    /** The bubble's beats, the Bakotsu's and the Itsumade's change on them. */
    static void bubble() {
        Check.that(FormBubble.HIDE < FormBubble.BURST && FormBubble.BURST < FormBubble.TICKS, "the film closes, then bursts, then settles");
        Check.that(BakoForm.FORM_TICKS == FormBubble.TICKS && BakoForm.UNFORM_TICKS == FormBubble.TICKS
            && ItsuForm.FORM_TICKS == FormBubble.TICKS && ItsuForm.UNFORM_TICKS == FormBubble.TICKS, "both yokai change in one bubble's time");
        for (int phase : new int[] {BakoForm.FORMING, BakoForm.UNFORMING}) {
            boolean forming = phase == BakoForm.FORMING;
            for (float t = 0.0F; t <= FormBubble.TICKS; t += 0.25F) {
                boolean human = !BakoForm.humanHidden(phase, t);
                boolean creature = BakoForm.shown(phase, t);
                Check.that(!(human && creature), (forming ? "forming" : "going back") + " " + t + ": never both bodies at once");
                Check.that(human || creature || FormBubble.hides(t), (forming ? "forming" : "going back") + " " + t
                    + ": a body in sight unless the closed film hides it");
                int itsu = forming ? ItsuForm.FORMING : ItsuForm.UNFORMING;
                boolean itsuHuman = !ItsuForm.humanHidden(itsu, t);
                boolean itsuShown = ItsuForm.size(itsu, t) > 0.0F;
                Check.that(!(itsuHuman && itsuShown) && (itsuHuman || itsuShown || FormBubble.hides(t)),
                    "the Itsumade's change " + t + ": the same beats");
                double r = BakoForm.bubble(phase, t);
                Check.that(r >= Math.min(FormBubble.HUMAN_RADIUS, BakoForm.BUBBLE) - 1.0E-6
                    && r <= Math.max(FormBubble.HUMAN_RADIUS, BakoForm.BUBBLE) + 1.0E-6, "the bubble between its two bodies' sizes");
            }
            Check.near(BakoForm.bubble(phase, 0.0F), forming ? FormBubble.HUMAN_RADIUS : BakoForm.BUBBLE, 1.0E-6,
                "the bubble closes round the body there");
            Check.near(BakoForm.bubble(phase, FormBubble.BURST), forming ? BakoForm.BUBBLE : FormBubble.HUMAN_RADIUS, 1.0E-6,
                "and bursts round the other");
        }
        Check.that(ItsuForm.size(ItsuForm.FORMING, FormBubble.TICKS) > 0.999F
            && ItsuForm.size(ItsuForm.UNFORMING, FormBubble.TICKS) == 0.0F, "the Itsumade whole once formed, gone once back");
    }

    /** The gaits' weights and pace over every speed it can go (Death's Gallop the fastest). */
    static void gaits() {
        float[] w = new float[4];
        for (float speed = 0.0F; speed <= 2.0F; speed += 0.0025F) {
            float rate = BakoForm.gait(speed, w);
            float sum = 0.0F;
            for (float x : w) {
                Check.that(x >= -1.0E-6F && x <= 1.0F + 1.0E-6F, "a gait's weight within 0..1 at " + speed);
                sum += x;
            }
            Check.near(sum, 1.0, 1.0E-4, "the gaits add to one at " + speed);
            Check.that(rate >= 0.7F && rate <= 1.9F, "played at a sane pace at " + speed + ": " + rate);
        }
        BakoForm.gait(0.0F, w);
        Check.that(w[0] == 1.0F, "standing still: its idle");
        BakoForm.gait(0.6F, w);
        Check.that(w[3] == 1.0F, "at full speed: its sprint");
        double[] eye = new double[3];
        BakoForm.aimEye(0.0, 0.0, 0.0, 0.0F, eye);
        Check.that(eye[1] > BakoForm.HEIGHT && eye[2] > 0.0 && Math.abs(eye[0]) < 1.0E-9,
            "the aim's eye over its skull, ahead along its facing (+z at yaw 0)");
    }

    /** The baked model: its clips, their lengths, the strikes inside them, and every pose standing on its hooves. */
    static void model(DragonModel m) {
        for (int i = 0; i < BakoForm.CLIPS.length; i++) {
            DragonModel.Clip clip = m.clips.get(BakoForm.CLIPS[i]);
            Check.that(clip != null, BakoForm.CLIPS[i] + ": the labelled clip is in the model");
            if (clip != null) {
                Check.that(Math.abs(Math.round(clip.seconds() * 20.0F) - BakoForm.TICKS[i]) <= 1,
                    BakoForm.CLIPS[i] + ": its length " + clip.seconds() * 20.0F + " ticks as the table says " + BakoForm.TICKS[i]);
            }
        }
        Check.that(BakoForm.BITE_AT < BakoForm.TICKS[BakoForm.BITE] && BakoForm.SLAM_AT < BakoForm.TICKS[BakoForm.HOOF_SLAM]
            && BakoForm.ZERO_FROM + BakoForm.ZERO_TICKS <= BakoForm.TICKS[BakoForm.ABSOLUTE_ZERO]
            && BakoForm.GALLOP_FROM + BakoForm.GALLOP_TICKS <= BakoForm.TICKS[BakoForm.DEATHS_GALLOP]
            && BakoForm.STOMP_AT < BakoForm.TICKS[BakoForm.HELLS_STOMP]
            && BakoForm.UNDERWORLD_AT < BakoForm.TICKS[BakoForm.FROZEN_UNDERWORLD], "every move strikes inside its own clip");
        Check.that(m.bone("Skull") >= 0 && m.bone("Neck_06") >= 0, "the skull and the neck the look turns");
        DragonPose pose = new DragonPose(m);
        BakoForm.Motion mo = new BakoForm.Motion();
        double lowest = Double.MAX_VALUE;
        double highest = -Double.MAX_VALUE;
        for (int g = 0; g < 4; g++) {
            for (int c = 0; c < BakoForm.CLIPS.length; c++) {
                java.util.Arrays.fill(mo.gaits, 0.0F);
                mo.gaits[g] = 1.0F;
                mo.cycle = 0.37F;
                mo.action = c;
                mo.actionTicks = BakoForm.TICKS[c] * 0.5F;
                mo.actionWeight = 1.0F;
                mo.look = 20.0F;
                mo.turn = -30.0F;
                BakoForm.pose(m, pose, mo, 1.3F);
                double low = Double.MAX_VALUE;
                for (DragonModel.Part part : m.parts) {
                    float[] pos = new float[part.pos.length];
                    float[] nrm = new float[part.nrm.length];
                    pose.skin(part, pos, nrm);
                    for (int k = 0; k < pos.length; k += 3) {
                        Check.that(Float.isFinite(pos[k] + pos[k + 1] + pos[k + 2]), BakoForm.CLIPS[c] + ": a finite pose");
                        low = Math.min(low, pos[k + 1]);
                        highest = Math.max(highest, pos[k + 1]);
                    }
                }
                if (c == BakoForm.IDLE || c == BakoForm.WALK || c == BakoForm.GALLOP || c == BakoForm.SPRINT) {
                    lowest = Math.min(lowest, low);
                }
            }
        }
        // its gaits keep its hooves at the ground (the model's feet at y 0), never sunk under it
        Check.that(lowest > -0.6 && lowest < 1.0, "its hooves at the ground in its gaits: lowest " + lowest);
        // its crest standing at HEIGHT; reared up (its rearing clips) at most a third over it
        Check.that(highest * BakoForm.SCALE > BakoForm.HEIGHT * 0.85 && highest * BakoForm.SCALE < BakoForm.HEIGHT * 1.33,
            "its height as the camera and the effects assume: " + highest * BakoForm.SCALE + " blocks");
    }
}
