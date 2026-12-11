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
package com.hexhaki.piece.phoenix;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.server.PhoenixMoves;

/**
 * 5.6.5 (the owner, with input/phoenix/Marco_-_Phoenix_Animation_Library.blend: "wait I got animations done for you, apropriate them to
 * the apropriate moves"): the full phoenix posed by the owner's own 19 clips (tools/phoenix_full_bake.py), in place of the old bird's coded
 * pose ({@link PhoenixForm#pose}, kept for the half form's wings, untouched). Each frame its ground and air clips are blended by how it
 * moves ({@link PhoenixForm.Motion}), the takeoff and the landing played through as it leaves and meets the ground, a move's own clip laid
 * over them with the clip's contact on the move's blow, the flamethrower's bite held while it breathes, the recoil when it is hurt, and
 * the change into and out of the human's shape. Where each clip goes:
 * <ul>
 * <li>idle (01 Ground Idle) standing; walk (02 Ground Walk) walking, a cycle every {@link #STRIDE} blocks;</li>
 * <li>takeoff (03) as it leaves the ground, and the Phoenix Brand's climb;</li>
 * <li>hover (04), fly (05 Slow Flight), fly_fast (06 Fast Flight) by its speed, one wingbeat's phase for all three ({@link #rate});
 * glide (07) soaring; bank_left and bank_right (08, 09) turning;</li>
 * <li>dive (10 Dive and Pullout) dropping fast, and the Brand's dive;</li>
 * <li>land (11 Landing) by its height over the ground as it comes in, its "Feet down" at the touchdown;</li>
 * <li>slash (15 Wing Slash) X, the Fire Tornado; snatch (13 Talon Snatch) C, Hawk Rush; cry (18 Phoenix Cry) at the top of V, the
 * Brand, and kick (12 Phoenix Kick) its impact; beam (16 Beam Charge) B, the Phoenix Cannon (server/PhoenixMoves.ACT_*);</li>
 * <li>bite (14 Air Bite) M1, the flamethrower: the lunge held with the beak open;</li>
 * <li>recoil (17 Hit Recoil) when it is hurt;</li>
 * <li>flare (19 Healing Flare) the transformation: the bird bursting out of the human's shape, its wings opening to the flare cue as it
 * takes its own.</li>
 * </ul>
 * The model's ground is its y = 0 in every clip (the owner's file keeps the ground at Z = 0), so it is placed by its feet: the takeoff's
 * and the landing's own rise and fall carry it.
 */
public final class PhoenixClips {
    /** The owner's pose markers (seconds into each clip). */
    public static final float TAKEOFF_PUSH = 0.4583F;
    public static final float LAND_FEET = 1.75F;
    public static final float KICK_CONTACT = 0.8333F;
    public static final float SNATCH_CLOSE = 0.9583F;
    public static final float SNATCH_RELEASE = 1.5833F;
    public static final float BITE_SNAP = 0.7083F;
    public static final float SLASH_CONTACT = 0.7917F;
    public static final float CRY_PEAK = 0.9583F;
    public static final float FLARE_CUE = 0.9583F;
    /** Where the transformation lets the flare go (seconds into it: its wings spread wide and settling). */
    static final float FLARE_END = 2.3F;

    /** Blocks walked a walk cycle (a step of each foot; the owner's clip walks 0.74 in place: a big bird's stride, a little brisk). */
    public static final float STRIDE = 2.6F;
    /** How high over the ground (blocks) its landing starts as it drops in (PhoenixFx's own braking height). */
    public static final float LAND_FROM = 3.5F;
    /** Where in the takeoff it leaves the ground (seconds: a little of its crouch, the push still to come). */
    static final float TAKEOFF_FROM = 0.3F;
    /** How long a move's clip takes to come in and to let go when held (seconds). */
    static final float FADE_IN = 0.12F;
    static final float FADE_OUT = 0.2F;

    /** A move's clip, how it is timed (server/PhoenixMoves.ACT_*: 1 to 10). */
    static final String[] MOVE_CLIP = {null, "slash", "snatch", "snatch", "takeoff", "cry", "dive", "kick", "kick", "beam", "beam"};
    /** WIND: from {@code FROM} to {@code TO} (the contact) over the act, then on at the clip's own pace to its end; HOLD: from FROM to TO in
     * {@code HOLD_IN} seconds, held there (breathing a little) until the act lets go; PLAY: from FROM at the clip's own pace to its end. */
    static final int WIND = 0;
    static final int HOLD = 1;
    static final int PLAY = 2;
    static final int[] MOVE_MODE = {0, WIND, HOLD, WIND, WIND, WIND, HOLD, WIND, PLAY, HOLD, PLAY};
    static final float[] MOVE_FROM = {0.0F, 0.35F, 0.2F, SNATCH_CLOSE, TAKEOFF_PUSH, 0.5F, 0.6F, 0.5F, KICK_CONTACT, 0.0F, 1.45F};
    static final float[] MOVE_TO = {0.0F, SLASH_CONTACT, 0.7F, SNATCH_RELEASE, 1.2F, CRY_PEAK, 1.1F, KICK_CONTACT, 0.0F, 1.3F, 0.0F};
    static final float[] HOLD_IN = {0.0F, 0.0F, 0.3F, 0.0F, 0.0F, 0.0F, 0.2F, 0.0F, 0.0F, 1.3F, 0.0F};

    private PhoenixClips() {
    }

    /** Whether a model is posed by the owner's clips (the new full bird) rather than the old coded pose. */
    public static boolean drives(DragonModel m) {
        return m != null && m.clips.containsKey("hover") && m.clips.containsKey("idle");
    }

    /** The flight's wingbeat rate (radians a second) for how it flies now: the hover's, slow flight's and fast flight's own, blended. */
    public static float rate(DragonModel m, PhoenixForm.Motion mo) {
        float[] w = flightWeights(mo.speed);
        return (float) (2.0 * Math.PI) * (w[0] / length(m, "hover") + w[1] / length(m, "fly") + w[2] / length(m, "fly_fast"));
    }

    static float length(DragonModel m, String clip) {
        DragonModel.Clip c = m.clips.get(clip);
        return c == null ? 1.0F : Math.max(0.05F, c.seconds());
    }

    /** The hover, slow flight and fast flight's shares (summing to 1) at a speed (0 still to 1 full). */
    static float[] flightWeights(float speed) {
        float s = PhoenixForm.clamp(speed);
        float fast = PhoenixForm.smooth((s - 0.55F) / 0.35F);
        float hover = 1.0F - PhoenixForm.smooth(s / 0.4F);
        float fly = Math.max(0.0F, 1.0F - fast - hover);
        return new float[] {hover, fly, fast};
    }

    /** The pending blend: up to 12 clips, each with its time, whether it loops and its weight. */
    private static final DragonModel.Clip[] CLIP = new DragonModel.Clip[12];
    private static final float[] AT = new float[12];
    private static final boolean[] LOOP = new boolean[12];
    private static final float[] WEIGHT = new float[12];
    private static int count;
    private static float left;

    /** Takes {@code share} of what is left of the blend for a clip at {@code at} seconds (the layers in order: the first the strongest). */
    private static void take(DragonModel m, String clip, float at, boolean loop, float share) {
        add(m, clip, at, loop, left * PhoenixForm.clamp(share));
    }

    /** A clip at {@code at} seconds with its own weight {@code w} out of what is left. */
    private static void add(DragonModel m, String clip, float at, boolean loop, float w) {
        w = Math.min(w, left);
        DragonModel.Clip c = m.clips.get(clip);
        if (w <= 1.0E-4F || c == null || count == CLIP.length) {
            return;
        }
        CLIP[count] = c;
        AT[count] = at;
        LOOP[count] = loop;
        WEIGHT[count] = w;
        count++;
        left -= w;
    }

    /**
     * The full bird posed for this frame ({@code beat} the wingbeat's phase, radians, run on at {@link #rate}; {@code seconds} the clock):
     * the clips blended, then the move, the flamethrower and the recoil over them, then the change from the human's shape.
     */
    public static void pose(DragonModel m, PhoenixForm.Shape sh, DragonPose pose, PhoenixForm.Motion mo, float beat, float seconds) {
        PhoenixForm.LAST_MOTION = mo;
        float form = PhoenixForm.clamp(mo.form);
        // the human's shape (the change): upright out of the figure of fire, its wings held out level as the arms were
        pose.rest();
        human(pose, sh);
        // the moving layers, strongest first: the touchdown, the takeoff, the landing coming in, the ground, the dive, the glide, the
        // turns, then the wingbeat
        count = 0;
        left = 1.0F;
        float ground = PhoenixForm.clamp(mo.perch);
        float landLength = length(m, "land");
        float takeoffLength = length(m, "takeoff");
        if (mo.down < landLength - LAND_FEET) {
            take(m, "land", LAND_FEET + mo.down, false, ground * (1.0F - PhoenixForm.smooth(mo.down / (landLength - LAND_FEET))));
        }
        float flying = takeoffLength - TAKEOFF_FROM;
        if (mo.aloft < flying) {
            take(m, "takeoff", TAKEOFF_FROM + mo.aloft, false, (1.0F - ground) * (1.0F - PhoenixForm.smooth((mo.aloft - (flying - 0.35F)) / 0.35F)));
        }
        float coming = PhoenixForm.clamp(mo.flare) * (1.0F - ground);
        if (coming > 0.0F) {
            take(m, "land", LAND_FEET * (1.0F - PhoenixForm.clamp(mo.height / LAND_FROM)), false, coming);
        }
        float walk = PhoenixForm.clamp(mo.walk);
        float stride = (float) (((mo.stride / (2.0 * Math.PI)) % 1.0 + 1.0) % 1.0);
        float standing = left * ground;
        add(m, "walk", stride * length(m, "walk"), true, standing * walk);
        add(m, "idle", seconds, true, standing * (1.0F - walk));
        take(m, "dive", 1.0F + 0.08F * (float) Math.sin(seconds * 3.0F), false, mo.dive);
        take(m, "glide", seconds, true, mo.glide);
        float u = (float) (((beat / (2.0 * Math.PI)) % 1.0 + 1.0) % 1.0);
        float turn = Math.max(-1.0F, Math.min(1.0F, mo.turn));
        take(m, turn > 0.0F ? "bank_left" : "bank_right", u * length(m, turn > 0.0F ? "bank_left" : "bank_right"), true, Math.abs(turn));
        float[] fw = flightWeights(mo.speed);
        float flight = left;
        take(m, "fly_fast", u * length(m, "fly_fast"), true, fw[2]);
        take(m, "fly", u * length(m, "fly"), true, left <= 1.0E-6F ? 0.0F : fw[1] * flight / left);
        take(m, "hover", u * length(m, "hover"), true, 1.0F);
        // the layers laid over the human's shape (all of them at full form): w_k / (1 - F + S_k), F the whole layer's weight (the form),
        // S_k the weights so far, gives each clip its own share and the human's shape 1 - F
        float sum = 0.0F;
        for (int k = 0; k < count; k++) {
            float wk = WEIGHT[k] * form;
            sum += wk;
            pose.clip(CLIP[k], AT[k], LOOP[k], wk / Math.max(1.0E-6F, 1.0F - form + sum));
        }
        // the transformation: bursting out of the human's shape, the wings rising and opening wide to the flare cue as it takes its own
        if (mo.formed < FLARE_END - FLARE_CUE) {
            float at = mo.formed < 0.0F ? 0.3F + (FLARE_CUE - 0.3F) * form : FLARE_CUE + mo.formed;
            float k = form * (1.0F - PhoenixForm.smooth((at - (FLARE_END - 0.45F)) / 0.45F)) * (1.0F - 0.8F * PhoenixForm.clamp(mo.speed));
            pose.clip(m.clips.get("flare"), at, false, k);
        }
        // a move's clip (the one before it letting go as it comes in)
        if (mo.lastMove > 0) {
            move(m, pose, mo.lastMove, mo.lastAge, mo.lastLength, mo.lastOver, form * (1.0F - PhoenixForm.clamp(mo.moveAge / FADE_IN)));
        }
        if (mo.move > 0) {
            move(m, pose, mo.move, mo.moveAge, mo.moveLength, mo.moveOver, form);
        }
        // the flamethrower: the bite's lunge held, the beak open, the head and neck aimed down the look
        float breath = PhoenixForm.clamp(mo.breath) * form;
        if (breath > 0.0F) {
            float shudder = 0.02F * (float) Math.sin(seconds * 31.0F);
            pose.clip(m.clips.get("bite"), 0.45F + (BITE_SNAP + 0.06F - 0.45F) * breath + shudder, false, breath);
            float aim = Math.max(-50.0F, Math.min(60.0F, mo.aim));
            PhoenixForm.turn(pose, sh, sh.neck, -0.4F * aim * breath, 1, 0, 0);
            PhoenixForm.turn(pose, sh, sh.head, -0.35F * aim * breath, 1, 0, 0);
        }
        if (sh.jawBone >= 0 && mo.beak > 0.001F) {
            PhoenixForm.turn(pose, sh, sh.jawBone, PhoenixForm.JAW_OPEN * PhoenixForm.clamp(mo.beak) * form, 1, 0, 0);
        }
        // hurt: the recoil, played through from the blow
        float recoil = length(m, "recoil");
        if (mo.hurt < recoil) {
            float k = form * (1.0F - PhoenixForm.smooth((mo.hurt - (recoil - 0.35F)) / 0.35F)) * PhoenixForm.clamp(mo.hurt / 0.06F + 0.3F);
            pose.clip(m.clips.get("recoil"), mo.hurt, false, k);
        }
        pose.solve();
    }

    /** A move's clip at {@code age} seconds into its act ({@code length} the act's, {@code over} seconds since it let go, -1 still held). */
    static void move(DragonModel m, DragonPose pose, int act, float age, float length, float over, float weight) {
        if (act <= 0 || act >= MOVE_CLIP.length || weight <= 0.0F) {
            return;
        }
        DragonModel.Clip clip = m.clips.get(MOVE_CLIP[act]);
        if (clip == null) {
            return;
        }
        float end = clip.seconds();
        float from = MOVE_FROM[act];
        float to = MOVE_TO[act];
        float at;
        float k = PhoenixForm.clamp(age / FADE_IN);
        switch (MOVE_MODE[act]) {
            case WIND -> {
                at = age < length ? from + (to - from) * age / Math.max(1.0E-3F, length) : to + (age - length);
                k *= 1.0F - PhoenixForm.smooth((at - (end - 0.3F)) / 0.3F);
            }
            case HOLD -> {
                float in = HOLD_IN[act];
                at = age < in ? from + (to - from) * PhoenixForm.smooth(age / in) : to + 0.03F * (float) Math.sin((age - in) * 4.0F);
                if (over >= 0.0F) {
                    k *= 1.0F - PhoenixForm.clamp(over / FADE_OUT);
                }
            }
            default -> {
                at = from + age;
                k *= 1.0F - PhoenixForm.smooth((at - (end - 0.3F)) / 0.3F);
            }
        }
        pose.clip(clip, at, false, k * weight);
    }

    /** How long a move's clip still plays after its act started ({@code age} seconds in; 0: done): its client keeps the act till then. */
    public static float remaining(DragonModel m, int act, float age, float length, float over) {
        if (act <= 0 || act >= MOVE_CLIP.length) {
            return 0.0F;
        }
        float end = length(m, MOVE_CLIP[act]);
        return switch (MOVE_MODE[act]) {
            case WIND -> Math.max(0.0F, length + (end - MOVE_TO[act]) - age);
            case HOLD -> over < 0.0F ? 1.0F : Math.max(0.0F, FADE_OUT - over);
            default -> Math.max(0.0F, end - MOVE_FROM[act] - age);
        };
    }

    /** The human's shape: the bird stood upright (its head up, its tail and legs down), its wings out level at its sides. */
    static void human(DragonPose pose, PhoenixForm.Shape sh) {
        pose.bend(sh.root, HUMAN_UPRIGHT, 1.0F, 0.0F, 0.0F);
    }

    /** How far the bird is turned up to stand as the human (degrees about x: its head from ahead to up). */
    static final float HUMAN_UPRIGHT = 90.0F;

    /** The chest's height hovering (model units: the body bone in the hover's first frame). */
    public static float flightChest(DragonModel m, PhoenixForm.Shape sh) {
        DragonPose pose = new DragonPose(m);
        pose.rest();
        pose.clip(m.clips.get("hover"), 0.0F, true, 1.0F);
        pose.solve();
        return sh.body < 0 ? sh.chest : pose.global[sh.body * 12 + 7];
    }

    /** The wings' roots' height in the human's shape (model units), where the human's shoulders hold them during the change. */
    public static float humanShoulder(DragonModel m, PhoenixForm.Shape sh) {
        DragonPose pose = new DragonPose(m);
        pose.rest();
        human(pose, sh);
        pose.solve();
        int wing = sh.wing[0][0];
        return wing < 0 ? sh.chest : pose.global[wing * 12 + 7];
    }

    /**
     * The off-game preview (tools/preview/PhoenixPreview, via PhoenixForm.preview) of the full bird on its clips, {@code seconds} into a
     * state: idle, walk, takeoff, hover, fly, fast, glide, bankl, bankr, dive, landseq (coming in from its landing height, the touchdown at
     * 1 s), flame, hurt, kform and kunform (the change), and the moves x (the Fire Tornado), c (Hawk Rush: the rush, the grab at 1 s), v
     * (the Phoenix Brand: the climb, the cry, the dive, the kick, the impact) and b (the Phoenix Cannon: the charge, the shot at 1.2 s).
     * {@code place} the model's place (3 x 4: its ground on the preview's, lifted in the air).
     */
    public static void preview(DragonModel m, PhoenixForm.Shape sh, DragonPose pose, String state, float seconds, float[] place) {
        PhoenixForm.Motion mo = new PhoenixForm.Motion();
        float t = seconds;
        float lift = 1.5F;
        float grow = 1.0F;
        switch (state) {
            case "idle" -> {
                mo.perch = 1.0F;
                lift = 0.0F;
            }
            case "walk" -> {
                mo.perch = 1.0F;
                mo.walk = 1.0F;
                mo.stride = t * (float) (2.0 * Math.PI) * 4.3F / STRIDE;
                lift = 0.0F;
            }
            case "takeoff" -> {
                mo.aloft = t;
                lift = Math.min(t, 1.5F) * 0.6F;
            }
            case "fly" -> mo.speed = 0.5F;
            case "fast" -> mo.speed = 1.0F;
            case "glide" -> {
                mo.speed = 1.0F;
                mo.glide = 1.0F;
            }
            case "bankl", "bankr" -> {
                mo.speed = 0.5F;
                mo.turn = state.equals("bankl") ? 1.0F : -1.0F;
            }
            case "dive" -> {
                mo.speed = 1.0F;
                mo.dive = 1.0F;
            }
            case "landseq" -> {
                if (t < 1.0F) {
                    mo.flare = 1.0F;
                    mo.height = LAND_FROM * (1.0F - t);
                    lift = mo.height;
                } else {
                    mo.perch = 1.0F;
                    mo.down = t - 1.0F;
                    lift = 0.0F;
                }
            }
            case "flame" -> {
                mo.breath = PhoenixForm.clamp(t / 0.25F);
                mo.beak = mo.breath;
            }
            case "hurt" -> mo.hurt = t;
            case "kform", "kunform" -> {
                float ticks = t * 20.0F;
                int phase = state.equals("kform") ? (ticks < PhoenixForm.FORM_TICKS ? PhoenixForm.FORMING : PhoenixForm.PHOENIX)
                    : PhoenixForm.UNFORMING;
                float in = phase == PhoenixForm.PHOENIX ? ticks - PhoenixForm.FORM_TICKS : ticks;
                mo.form = PhoenixForm.shaped(phase, in);
                grow = PhoenixForm.grow(phase, in);
                int formedAt = (int) PhoenixForm.HUMAN_GONE + 16;
                mo.formed = state.equals("kform") ? (ticks - formedAt) / 20.0F : 99.0F;
                lift = 0.0F;
            }
            case "x" -> act(mo, PhoenixMoves.ACT_SLASH, t, 0.3F, -1, 0.0F, 0.0F);
            case "c" -> {
                if (t < 1.0F) {
                    act(mo, PhoenixMoves.ACT_SNATCH, t, 5.15F, -1, 0.0F, 0.0F);
                } else {
                    act(mo, PhoenixMoves.ACT_SEIZE, t - 1.0F, 0.5F, PhoenixMoves.ACT_SNATCH, t, 5.15F);
                }
            }
            case "v" -> {
                float[] at = {0.0F, 0.5F, 0.8F, 1.25F, 1.4F};
                int[] acts = {PhoenixMoves.ACT_RISE, PhoenixMoves.ACT_CRY, PhoenixMoves.ACT_DIVE, PhoenixMoves.ACT_KICK, PhoenixMoves.ACT_IMPACT};
                float[] len = {0.5F, 0.3F, 0.9F, 0.15F, 0.5F};
                int k = 0;
                while (k + 1 < at.length && t >= at[k + 1]) {
                    k++;
                }
                act(mo, acts[k], t - at[k], len[k], k > 0 ? acts[k - 1] : -1, k > 0 ? t - at[k - 1] : 0.0F, k > 0 ? len[k - 1] : 0.0F);
                lift = t < 0.8F ? 1.5F + 4.0F * PhoenixForm.smooth(t / 0.8F) : t < 1.4F ? 5.5F - 5.5F * PhoenixForm.clamp((t - 0.8F) / 0.6F) : 0.3F;
            }
            case "b" -> {
                if (t < 1.2F) {
                    act(mo, PhoenixMoves.ACT_BEAM, t, 1.5F, -1, 0.0F, 0.0F);
                } else {
                    act(mo, PhoenixMoves.ACT_FIRE, t - 1.2F, 0.4F, PhoenixMoves.ACT_BEAM, t, 1.5F);
                }
            }
            default -> {
            }
        }
        pose(m, sh, pose, mo, t * rate(m, mo), t);
        float s = PhoenixLook.SCALE * grow;
        // the change: its wings' roots held at the shoulders (1.4 blocks up) while it has the human's shape
        float anchor = sh.humanShoulder + (sh.flightChest - sh.humanShoulder) * mo.form;
        float rise = 1.4F + (sh.flightChest * s - 1.4F) * mo.form;
        float base = state.startsWith("k") ? rise - anchor * s : lift;
        float[] p = {s, 0, 0, 0, 0, s, 0, base, 0, 0, s, 0};
        System.arraycopy(p, 0, place, 0, 12);
    }

    /** A preview's move: the act, seconds into it, its length; the act before it ({@code last} -1 none), seconds into that, its length. */
    static void act(PhoenixForm.Motion mo, int move, float age, float length, int last, float lastAge, float lastLength) {
        mo.move = move;
        mo.moveAge = age;
        mo.moveLength = length;
        mo.moveOver = -1.0F;
        mo.lastMove = Math.max(0, last);
        mo.lastAge = lastAge;
        mo.lastLength = lastLength;
        mo.lastOver = -1.0F;
    }
}
