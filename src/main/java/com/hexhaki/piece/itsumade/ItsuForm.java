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
package com.hexhaki.piece.itsumade;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;

/**
 * 5.8.4 (the owner: "New Itsumade model, adapt it to our fruit ... The only thing needed from the model is to adapt the animations to each
 * move"): the owner's Blockbench Lite Itsumade (input/itsumade_v5, tools/itsumade_lite_bake.py: ten meshes skinned to their 48 bones,
 * their colours, their arch, their clips), posed on its own bones by the owner's own clips, one for each thing it does:
 * <ul>
 *   <li>on the ground their Walk (run by the ground walked: client/itsumade/ItsuFx), standing their Walk's mid stance (both legs
 *       planted, the right as the left);</li>
 *   <li>in the air their Flight - Slow (hovering and cruising), their Flight - Fast (at speed), gliding and diving their slow flight
 *       held with the wings out level; the take-off and the Wind Gust their slow flight's strokes taken slower and harder;</li>
 *   <li>the Enormous Bite their Bite (its snap on the server's), the Yokai Beam and Devil Embers their Bill and throat study's widest jaws
 *       with the beak aimed down the look;</li>
 *   <li>on top: the look (the neck and the head after it), the tail and the mane swinging after the turns, the talon strike and the
 *       carry, braking to land, the change (each part grown).</li>
 * </ul>
 * Pure (no Minecraft API): the game's renderer (client/itsumade/ItsuFx), the server (the beam's start: {@link #mouthOffset}), the
 * previews (tools/preview/ItsuPreview) and the tests share it.
 *
 * <p>The model's space: +Y up, the face toward -Z, +X the creature's right ("_R" bones; "_L" at -X); units the bake's ({@link #SCALE}
 * blocks a unit). Every bone's rest frame is the model's own axes.
 */
public final class ItsuForm {
    private ItsuForm() {
    }

    /** The form's phases (server/ItsuServer), how long it takes to form and to go back (ticks). */
    public static final int HUMAN = 0;
    public static final int FORMING = 1;
    public static final int ITSU = 2;
    public static final int UNFORMING = 3;
    public static final int FORM_TICKS = 64;
    public static final int UNFORM_TICKS = 34;

    /** Blocks a model unit: its wingspan about 31 blocks, its crown about 8 up standing. */
    public static final float SCALE = 1.8F;

    /** The parts' kinds (the bake's): the body, fire (alive), the owner's black flame arch, the copper mane. */
    public static final int BODY = 0;
    public static final int FIRE = 2;
    public static final int RIBBON = 3;
    public static final int HAIR = 4;

    // ------------------------------------------------------------------------------------------------------------------ the change

    /**
     * The change (the owner: "Z - Transforms (DIsturbing progressive transformation)"): the human swells in jolts ({@link #humanScale});
     * at {@link #SWAP} that swollen body IS the Itsumade, upright as the human stood, its wings thrown wide ({@link Motion#spread}); from
     * there it swells in jolts to its own size while its body bends over into the bird's, the neck stretching, the tail unrolling, the
     * talons coming, the black arch snapping alight, the fire catching last, the jaws thrown open in a scream. Going back: the fire out,
     * the arch gone, the whole shrinking in lurches, its body straightening upright, until at {@link #UNSWAP} it is the swollen human.
     */
    public static final float SWAP = 24.0F;
    public static final float UNSWAP = 20.0F;
    public static final float HUMAN_BIG = 1.7F;
    public static final float SWAP_SIZE = 0.6F;
    static final float FULL = 54.0F;
    public static final float HUMAN_GONE = SWAP;
    public static final float HUMAN_BACK = UNSWAP;

    /** Its size (of its own: 0 not drawn, SWAP_SIZE to 1), {@code ticks} into {@code phase}: swelling in jolts. */
    public static float size(int phase, float ticks) {
        return switch (phase) {
            case FORMING -> ticks < SWAP ? 0.0F : SWAP_SIZE + (1.0F - SWAP_SIZE) * lurch((ticks - SWAP) / (FULL - SWAP), 4);
            case UNFORMING -> ticks >= UNSWAP ? 0.0F : 1.0F - (1.0F - SWAP_SIZE) * lurch(ticks / UNSWAP, 4);
            case ITSU -> 1.0F;
            default -> 0.0F;
        };
    }

    /** The human's own size while it is still the human (1 itself): swelling in jolts toward the swap, shrinking back after the unswap. */
    public static float humanScale(int phase, float ticks) {
        return switch (phase) {
            case FORMING -> ticks >= SWAP ? 1.0F : 1.0F + (HUMAN_BIG - 1.0F) * lurch((ticks - 2.0F) / (SWAP - 3.0F), 4);
            case UNFORMING -> ticks < UNSWAP ? 1.0F : HUMAN_BIG - (HUMAN_BIG - 1.0F) * lurch((ticks - UNSWAP) / 11.0F, 3);
            default -> 1.0F;
        };
    }

    /** Whether the human is hidden (it is the creature now). */
    public static boolean humanHidden(int phase, float ticks) {
        return phase == ITSU || phase == FORMING && ticks >= SWAP || phase == UNFORMING && ticks < UNSWAP;
    }

    /** The change's motion {@code ticks} into {@code phase}: each group's growth, its own shape, its wings, the scream. */
    public static void change(int phase, float ticks, Motion mo) {
        if (phase == FORMING) {
            mo.grown[G_RIBBON] = lurch((ticks - 34.0F) / 10.0F, 2);
            mo.grown[G_WINGS] = lurch((ticks - SWAP) / 24.0F, 3);
            mo.grown[G_TAIL] = lurch((ticks - 26.0F) / 24.0F, 3);
            mo.grown[G_NECK] = lurch((ticks - 28.0F) / 16.0F, 3);
            mo.grown[G_LEGS] = lurch((ticks - SWAP) / 16.0F, 2);
            mo.grown[G_FIRE] = smooth((ticks - 42.0F) / 12.0F);
            mo.form = smooth((ticks - 28.0F) / 24.0F);
            mo.spread = smooth((ticks - SWAP + 4.0F) / 4.0F) * (1.0F - smooth((ticks - 57.0F) / 7.0F));
            float scream = smooth((ticks - 48.0F) / 4.0F) * (1.0F - smooth((ticks - 58.0F) / 6.0F));
            mo.mouth = Math.max(0.05F, scream);
        } else if (phase == UNFORMING) {
            mo.grown[G_FIRE] = 1.0F - smooth(ticks / 6.0F);
            mo.grown[G_RIBBON] = 1.0F - lurch(ticks / 10.0F, 2);
            mo.grown[G_TAIL] = 1.0F - lurch((ticks - 2.0F) / 15.0F, 3);
            mo.grown[G_NECK] = 1.0F - lurch((ticks - 4.0F) / 13.0F, 3);
            mo.grown[G_WINGS] = 1.0F - lurch(ticks / UNSWAP, 3);
            mo.grown[G_LEGS] = 1.0F - lurch((ticks - 4.0F) / 14.0F, 2);
            mo.form = 1.0F - smooth((ticks - 2.0F) / 15.0F);
            mo.spread = 0.0F;
            mo.mouth = 0.5F * (1.0F - smooth(ticks / 8.0F));
        } else {
            for (int g = 0; g < 6; g++) {
                mo.grown[g] = 1.0F;
            }
            mo.form = 1.0F;
            mo.spread = 0.0F;
        }
    }

    /** 0 to 1 over t in jolts: {@code steps} quick surges (each a hard ease out, stopping dead) with a stall between. */
    public static float lurch(float t, int steps) {
        t = clamp(t);
        if (t >= 1.0F) {
            return 1.0F;
        }
        float x = t * steps;
        int k = (int) Math.floor(x);
        float f = x - k;
        float u = clamp(f / 0.45F);
        float surge = 1.0F - (float) Math.pow(1.0F - u, 4);
        return Math.min(1.0F, (k + surge) / steps);
    }

    /** Groups that grow out in the change (Motion.grown). */
    public static final int G_RIBBON = 0;
    public static final int G_WINGS = 1;
    public static final int G_TAIL = 2;
    public static final int G_NECK = 3;
    public static final int G_LEGS = 4;
    public static final int G_FIRE = 5;

    // ------------------------------------------------------------------------------------------------------------------ the shape

    /** The rig's bones found once, their rest places, the owner's clips, each part's kind and each flame vertex's reach and phase. */
    public static final class Shape {
        public final int root;
        public final int chest;
        /** neck_01, neck_02. */
        public final int[] neck;
        public final int head;
        public final int jaw;
        /** The bone the black arch hangs on (the chest: the owner weighted it there). */
        public final int halo;
        /** tail_01 .. tail_08. */
        public final int[] tail;
        /** [side 0 "_L", 1 "_R"][arm, forearm, hand, tip]. */
        public final int[][] wing;
        /** [side][thigh, hock, foot, toes]. */
        public final int[][] leg;
        /** [side][digit 1 to 4][base, tip]. */
        public final int[][][] toes;
        /** mane_L, mane_R. */
        public final int[] mane;
        /** Each side's sign along x (the "_L" side -1, "_R" +1). */
        public final float[] sideSign = {-1.0F, 1.0F};
        /** The old rig's fire places (none: the owner's flames are their model's, drawn alive: {@link #flow}). */
        public final int[] archBones = new int[0];
        public final int[] fireBone = new int[0];
        public final float[][] fireRoot = new float[0][];
        public final float[][] fireTip = new float[0][];
        public final boolean[] fireHot = new boolean[0];
        /** Parts not drawn (none). */
        public final boolean[] hiddenPart;
        /** Each bone's rest place (model space), 3 a bone. */
        public final float[] rest;
        public final int[] parent;
        /** Each part's kind; for a fire part each vertex's reach (0 at its root, 1 at its tips: the bake's, in its uv) and phase. */
        public final int[] kind;
        public final float[][] reach;
        public final float[][] phase;
        /** The lowest point of its talons at rest (model y). */
        public final float feet;
        /** How far a talon's underside lies below its tip's joint (units). */
        final float toeDepth;
        /** Each bone's group ({@link #GR_BODY} ...). */
        public final byte[] group;
        /** The owner's clips (null where the file has none). */
        public Take walk;
        public Take bite;
        public Take slow;
        public Take fast;
        public Take roar;
        /** The clips' mix this pose (each bone's turn and place). */
        final float[] mixQ;
        final float[] mixT;
        /** The jaw's turn at its widest (the owner's Bill and throat study at its widest moment). */
        float[] jawWide = {0, 0, 0, 1};
        /** Standing: the Walk's moment of the left leg's mid stance (seconds); gliding: the slow flight's wings out level (seconds). */
        float standAt;
        float levelAt;
        /** The Bite's moment its jaws snap shut (seconds into it). */
        float biteSnap;
        /** The mouth's middle at rest on the upper bill (carried by the head) and on the lower (carried by the jaw); the beak's way. */
        float[] mouthUp = {0, 0, 0};
        float[] mouthLow = {0, 0, 0};
        float[] beak = {0, 0, -1};
        /** The middle of its brow between the eyes at rest (the camera's place: ItsuView). */
        float[] eye = {0, 0, 0};
        /** The black arch's middle at rest (its growth in the change is about it). */
        float[] archMid = {0, 0, 0};
        /** How far it walks a whole cycle of the owner's Walk (blocks: client/itsumade/ItsuFx runs the clip by the ground walked). */
        public float strideBlocks = 3.0F;
        /** 4.1.3: the ground under it as the last pose found it (model y), and how high its chest stands standing (found once). */
        float floorNow = -1000.0F;
        float standHeight = Float.NaN;
        boolean measuring;

        public Shape(DragonModel m) {
            this.root = m.bone("root");
            this.chest = m.bone("chest");
            this.neck = new int[] {m.bone("neck_01"), m.bone("neck_02")};
            this.head = m.bone("head");
            this.jaw = m.bone("jaw");
            this.halo = this.chest;
            int n = 0;
            while (m.bone(String.format("tail_%02d", n + 1)) >= 0) {
                n++;
            }
            this.tail = new int[n];
            for (int i = 0; i < n; i++) {
                this.tail[i] = m.bone(String.format("tail_%02d", i + 1));
            }
            String[] sides = {"L", "R"};
            this.wing = new int[2][];
            this.leg = new int[2][];
            this.toes = new int[2][4][];
            for (int s = 0; s < 2; s++) {
                String sd = sides[s];
                this.wing[s] = new int[] {m.bone("wing_arm_" + sd), m.bone("wing_forearm_" + sd), m.bone("wing_hand_" + sd),
                    m.bone("wing_tip_" + sd)};
                this.leg[s] = new int[] {m.bone("thigh_" + sd), m.bone("hock_" + sd), m.bone("foot_" + sd), m.bone("toes_" + sd)};
                for (int d = 0; d < 4; d++) {
                    this.toes[s][d] = new int[] {m.bone("digit" + (d + 1) + "_base_" + sd), m.bone("digit" + (d + 1) + "_tip_" + sd)};
                }
            }
            this.mane = new int[] {m.bone("mane_L"), m.bone("mane_R")};
            this.parent = m.parent;
            this.mixQ = new float[m.bones() * 4];
            this.mixT = new float[m.bones() * 3];
            this.rest = new float[m.bones() * 3];
            for (int b = 0; b < m.bones(); b++) {
                this.rest[b * 3] = -m.inverseBind[b * 12 + 3];
                this.rest[b * 3 + 1] = -m.inverseBind[b * 12 + 7];
                this.rest[b * 3 + 2] = -m.inverseBind[b * 12 + 11];
            }
            for (int s = 0; s < 2; s++) {
                if (this.wing[s][0] >= 0) {
                    this.sideSign[s] = Math.signum(rx(this.wing[s][0])) == 0.0F ? (s == 0 ? -1.0F : 1.0F) : Math.signum(rx(this.wing[s][0]));
                }
            }
            this.group = new byte[m.bones()];
            for (int b = 0; b < m.bones(); b++) {
                this.group[b] = groupOf(m.names[b]);
            }
            this.hiddenPart = new boolean[m.parts.length];
            this.kind = new int[m.parts.length];
            this.reach = new float[m.parts.length][];
            this.phase = new float[m.parts.length][];
            float low = Float.MAX_VALUE;
            float[] up = null;
            float[] lowTip = null;
            float eyeX = 0.0F;
            float eyeY = 0.0F;
            float eyeZ = 0.0F;
            int eyeN = 0;
            float ax = 0.0F;
            float ay = 0.0F;
            float az = 0.0F;
            int an = 0;
            for (int i = 0; i < m.parts.length; i++) {
                DragonModel.Part part = m.parts[i];
                this.kind[i] = part.kind;
                int nv = part.vertices();
                if (part.kind == FIRE) {
                    // the bake's reach along each flame (its uv's v) and a phase of each vertex's own
                    float[] r = new float[nv];
                    float[] ph = new float[nv];
                    for (int v = 0; v < nv; v++) {
                        r[v] = clamp(part.uv[v * 2 + 1]);
                        float wobble = 0.5F + 0.5F * (float) Math.sin(part.pos[v * 3] * 3.1 + part.pos[v * 3 + 1] * 2.3 + part.pos[v * 3 + 2] * 1.7);
                        ph[v] = ((hash(i * 7919 + (int) Math.floor(part.pos[v * 3 + 2] * 3.0F)) + 1.0F) * 0.5F + 0.2F * wobble) % 1.0F;
                    }
                    this.reach[i] = r;
                    this.phase[i] = ph;
                }
                if (part.name.contains("leg and talons")) {
                    for (int v = 0; v < nv; v++) {
                        low = Math.min(low, part.pos[v * 3 + 1]);
                    }
                }
                if (part.name.startsWith("Beak")) {
                    // the upper bill's tip: its point farthest ahead; the eyes: the teal of the mask round them
                    for (int v = 0; v < nv; v++) {
                        if (up == null || part.pos[v * 3 + 2] < up[2]) {
                            up = new float[] {part.pos[v * 3], part.pos[v * 3 + 1], part.pos[v * 3 + 2]};
                        }
                        if (part.col != null && Math.abs(part.col[v * 3] - 117 / 255.0F) < 0.02F
                            && Math.abs(part.col[v * 3 + 1] - 165 / 255.0F) < 0.02F && Math.abs(part.col[v * 3 + 2] - 170 / 255.0F) < 0.02F) {
                            eyeX += part.pos[v * 3];
                            eyeY += part.pos[v * 3 + 1];
                            eyeZ += part.pos[v * 3 + 2];
                            eyeN++;
                        }
                    }
                }
                if (part.name.startsWith("Jaw")) {
                    for (int v = 0; v < nv; v++) {
                        if (lowTip == null || part.pos[v * 3 + 2] < lowTip[2]) {
                            lowTip = new float[] {part.pos[v * 3], part.pos[v * 3 + 1], part.pos[v * 3 + 2]};
                        }
                    }
                }
                if (part.kind == RIBBON) {
                    for (int v = 0; v < nv; v++) {
                        ax += part.pos[v * 3];
                        ay += part.pos[v * 3 + 1];
                        az += part.pos[v * 3 + 2];
                        an++;
                    }
                }
            }
            this.feet = low == Float.MAX_VALUE ? 0.95F : low;
            float tipLow = Float.MAX_VALUE;
            for (int s = 0; s < 2; s++) {
                for (int d = 0; d < 4; d++) {
                    if (this.toes[s][d][1] >= 0) {
                        tipLow = Math.min(tipLow, ry(this.toes[s][d][1]));
                    }
                }
            }
            this.toeDepth = tipLow == Float.MAX_VALUE ? 0.1F : Math.max(0.0F, Math.min(0.4F, tipLow - this.feet));
            if (an > 0) {
                this.archMid = new float[] {ax / an, ay / an, az / an};
            }
            // the mouth: between the bills, most of the way from the jaw's hinge out to their tips
            if (this.jaw >= 0 && up != null && lowTip != null) {
                float hx = rx(this.jaw);
                float hy = ry(this.jaw);
                float hz = rz(this.jaw);
                this.mouthUp = new float[] {hx + (up[0] - hx) * MOUTH_ALONG, hy + (up[1] - hy) * MOUTH_ALONG, hz + (up[2] - hz) * MOUTH_ALONG};
                this.mouthLow = new float[] {hx + (lowTip[0] - hx) * MOUTH_ALONG, hy + (lowTip[1] - hy) * MOUTH_ALONG,
                    hz + (lowTip[2] - hz) * MOUTH_ALONG};
                float mx = (up[0] + lowTip[0]) * 0.5F - hx;
                float my = (up[1] + lowTip[1]) * 0.5F - hy;
                float mz = (up[2] + lowTip[2]) * 0.5F - hz;
                this.beak = norm(0.0F, my, mz + (mx * 0.0F));
            }
            if (eyeN > 0) {
                this.eye = new float[] {0.0F, eyeY / eyeN, eyeZ / eyeN};
            } else if (this.head >= 0) {
                this.eye = new float[] {0.0F, ry(this.head) + 0.2F, rz(this.head) - 0.4F};
            }
            this.walk = Take.of(m, "walk");
            this.bite = Take.of(m, "bite");
            this.slow = Take.of(m, "flight_slow");
            this.fast = Take.of(m, "flight_fast");
            this.roar = Take.of(m, "roar");
            moments(m);
        }

        /** The clips' own moments: the walk's mid stance and its stride, the wings out level, the bite's snap, the widest jaws. */
        void moments(DragonModel m) {
            DragonPose p = new DragonPose(m);
            float[] q = new float[4];
            float[] t = new float[3];
            if (this.walk != null && this.toes[0][1][1] >= 0) {
                int tip = this.toes[0][1][1];
                // the left talon's way along the ground over the cycle: its mid stance is the middle of its planted reach
                float lo = Float.MAX_VALUE;
                float hi = -Float.MAX_VALUE;
                float lowest = Float.MAX_VALUE;
                float highest = -Float.MAX_VALUE;
                int frames = 48;
                float[] zs = new float[frames];
                float[] ys = new float[frames];
                for (int i = 0; i < frames; i++) {
                    float sec = this.walk.seconds * i / frames;
                    posedClip(m, p, this.walk, sec, true);
                    zs[i] = p.global[tip * 12 + 11];
                    ys[i] = p.global[tip * 12 + 7];
                    lowest = Math.min(lowest, ys[i]);
                    highest = Math.max(highest, ys[i]);
                }
                // planted: in the lower half of its rise (the owner's foot sinks a little through its stance)
                float planted = lowest + 0.55F * (highest - lowest);
                for (int i = 0; i < frames; i++) {
                    if (ys[i] < planted) {
                        lo = Math.min(lo, zs[i]);
                        hi = Math.max(hi, zs[i]);
                    }
                }
                float mid = (lo + hi) * 0.5F;
                float best = Float.MAX_VALUE;
                for (int i = 0; i < frames; i++) {
                    if (ys[i] < planted && Math.abs(zs[i] - mid) < best) {
                        best = Math.abs(zs[i] - mid);
                        this.standAt = this.walk.seconds * i / frames;
                    }
                }
                // a whole cycle is two steps, each as long as a foot's planted reach
                this.strideBlocks = Math.max(0.5F, 2.0F * (hi - lo) * SCALE);
            }
            if (this.slow != null && this.wing[0][3] >= 0) {
                int tip = this.wing[0][3];
                int arm = this.wing[0][0];
                float best = Float.MAX_VALUE;
                int frames = 48;
                boolean down = false;
                float last = Float.NaN;
                for (int i = 0; i < frames; i++) {
                    float sec = this.slow.seconds * i / frames;
                    posedClip(m, p, this.slow, sec, true);
                    float h = p.global[tip * 12 + 7] - p.global[arm * 12 + 7];
                    down = !Float.isNaN(last) && h < last;
                    last = h;
                    // the wings level on their way down (the downstroke: the glide's held wings)
                    if (down && Math.abs(h) < best) {
                        best = Math.abs(h);
                        this.levelAt = sec;
                    }
                }
            }
            if (this.roar != null && this.jaw >= 0) {
                float most = -1.0F;
                for (int i = 0; i <= 60; i++) {
                    float sec = this.roar.seconds * i / 60.0F;
                    if (this.roar.turn(this.jaw, sec, false, q)) {
                        float a = axisAngle(q)[3];
                        if (a > most) {
                            most = a;
                            this.jawWide = q.clone();
                        }
                    }
                }
            }
            if (this.bite != null && this.jaw >= 0) {
                // the snap: the moment the jaws, thrown wide, are shut again
                float widest = -1.0F;
                float at = 0.0F;
                for (int i = 0; i <= 60; i++) {
                    float sec = this.bite.seconds * i / 60.0F;
                    if (this.bite.turn(this.jaw, sec, false, q)) {
                        float a = axisAngle(q)[3];
                        if (a > widest) {
                            widest = a;
                            at = sec;
                        }
                    }
                }
                this.biteSnap = at;
                for (int i = 0; i <= 60; i++) {
                    float sec = at + (this.bite.seconds - at) * i / 60.0F;
                    if (this.bite.turn(this.jaw, sec, false, q) && axisAngle(q)[3] < widest * 0.15F) {
                        this.biteSnap = sec;
                        break;
                    }
                }
            }
        }

        /** A pose of one clip alone at {@code sec}, solved. */
        static void posedClip(DragonModel m, DragonPose p, Take take, float sec, boolean loop) {
            p.rest();
            float[] q = new float[4];
            float[] t = new float[3];
            for (int b = 0; b < m.bones(); b++) {
                if (take.turn(b, sec, loop, q)) {
                    System.arraycopy(q, 0, p.q, b * 4, 4);
                }
                if (take.move(b, sec, loop, t)) {
                    System.arraycopy(t, 0, p.t, b * 3, 3);
                }
            }
            p.solve();
        }

        public float rx(int bone) {
            return this.rest[bone * 3];
        }

        public float ry(int bone) {
            return this.rest[bone * 3 + 1];
        }

        public float rz(int bone) {
            return this.rest[bone * 3 + 2];
        }
    }

    /** The mouth's middle: this share of the way from the jaw's hinge out to the bills' tips. */
    static final float MOUTH_ALONG = 0.72F;

    // ------------------------------------------------------------------------------------------------------------------ the motion

    /** What it is doing now (set by the renderer from the player and the moves; the previews and the tests set it themselves). */
    public static final class Motion {
        /** Flying speed (0 hovering, 1 its fastest), gliding, diving. */
        public float speed;
        public float glide;
        public float dive;
        /** On the ground (0 in the air), walking (0 standing, 1 its pace), its stride's phase (radians, run on by the distance walked). */
        public float perch;
        public float walk;
        public float stride;
        /** Braking to land (wings spread and swept forward, legs thrown ahead), the touchdown's give. */
        public float flare;
        public float land;
        /** The mouth: 0 shut, 1 wide (-1: its own breath); the bite: 0 none, its run from 0 to 1. */
        public float mouth = -1.0F;
        public float bite;
        /** The look's pitch (degrees, the game's: + down); how far the look is turned from where the body faces (degrees, + right). */
        public float look;
        public float turn;
        /** The change: how far it has its own shape (0: the human's upright, 1: its own); each group's growth. */
        public float form = 1.0F;
        public final float[] grown = {1, 1, 1, 1, 1, 1};
        /** Its wings thrown wide (the change). */
        public float spread;
        /** The Wind Gust's run (-1 none, else 0 to 1), the talons closed on what they carry, the Yokai Beam's charge and pour. */
        public float gust = -1.0F;
        public float grip;
        public float charge;
        public float pour;
        /** How fast its body turns (degrees a second, + right) and climbs (blocks a second, + up): the tail and the mane swing after. */
        public float turnRate;
        public float climb;
        public Springs springs = new Springs();
        /** The beat's phase (in beats; -1: seconds x the rate), as the springs carry it on. */
        public float beat = -1.0F;
        /** In the air, how far the ground is below where it stands (blocks); far when none is near. */
        public float below = 1000.0F;
        /** The take-off's run (-1 none, else 0 to 1 over {@link #TAKEOFF_TICKS}). */
        public float takeoff = -1.0F;
        /** The talons' strike (-1 none, else 0 to 1 over {@link #GRAB_TICKS}). */
        public float grab = -1.0F;
        /** How far the owner's clips lifted the body this pose (units; pose sets it, heave reads it). */
        public float heaved;
    }

    /** The tail's and the mane's swing, carried from one moment to the next (one per creature). */
    public static final class Springs {
        final float[] tailYaw = new float[24];
        final float[] tailPitch = new float[24];
        /** The swing a tick ago: each frame draws it between that and this tick's by {@link #partial}. */
        final float[] tailYawO = new float[24];
        final float[] tailPitchO = new float[24];
        public float partial = 1.0F;

        float yaw(int k) {
            return this.tailYawO[k] + (this.tailYaw[k] - this.tailYawO[k]) * this.partial;
        }

        float pitch(int k) {
            return this.tailPitchO[k] + (this.tailPitch[k] - this.tailPitchO[k]) * this.partial;
        }
        /** Each mane root's swing (degrees: about its across axis, about its fore-and-aft axis) and their speeds. */
        final float[] hairX = new float[8];
        final float[] hairZ = new float[8];
        final float[] hairVX = new float[8];
        final float[] hairVZ = new float[8];
        float lastTurn;
        float lastClimb;
        float lastSpeed;
        /** The beat's phase (in beats) now and a tick ago, carried on at the rate of the moment. */
        public float beat;
        public float beatO;
        /** The look as the neck's base has caught up with it (the head leads, the neck follows). */
        float neckTurn;
        float neckLook;
        boolean neckOn;
    }

    // ------------------------------------------------------------------------------------------------------------------ the clips

    /** The bones' groups (Shape.group): what moves them where. */
    public static final byte GR_BODY = 0;
    public static final byte GR_NECK = 1;
    public static final byte GR_WING = 2;
    public static final byte GR_LEG = 3;
    public static final byte GR_TAIL = 4;
    public static final byte GR_MANE = 5;
    public static final byte GR_JAW = 8;

    static byte groupOf(String name) {
        if (name.startsWith("mane_")) {
            return GR_MANE;
        }
        if (name.startsWith("wing_")) {
            return GR_WING;
        }
        if (name.startsWith("thigh_") || name.startsWith("hock_") || name.startsWith("foot_") || name.startsWith("toes_")
            || name.startsWith("digit")) {
            return GR_LEG;
        }
        if (name.startsWith("tail_")) {
            return GR_TAIL;
        }
        if (name.startsWith("neck_") || name.equals("head")) {
            return GR_NECK;
        }
        if (name.equals("jaw")) {
            return GR_JAW;
        }
        return GR_BODY;
    }

    /** One of the owner's own clips (tools/itsumade_lite_bake.py), each bone's turn and place channels found once. */
    public static final class Take {
        public final DragonModel.Clip clip;
        final int[] turn;
        final int[] move;
        /** Its length (seconds). */
        public final float seconds;

        Take(DragonModel m, DragonModel.Clip clip) {
            this.clip = clip;
            this.turn = new int[m.bones()];
            this.move = new int[m.bones()];
            java.util.Arrays.fill(this.turn, -1);
            java.util.Arrays.fill(this.move, -1);
            for (int c = 0; c < clip.bone.length; c++) {
                int b = clip.bone[c];
                if (b < 0 || b >= m.bones()) {
                    continue;
                }
                if (clip.kind[c] == 0) {
                    this.turn[b] = c;
                } else if (clip.kind[c] == 1) {
                    this.move[b] = c;
                }
            }
            this.seconds = (clip.frames - 1) / clip.fps;
        }

        /** The model's clip of that name, or null. */
        static Take of(DragonModel m, String name) {
            DragonModel.Clip c = m.clips.get(name);
            return c == null ? null : new Take(m, c);
        }

        /** Where {@code sec} falls in it (frames): looped or held at its ends. */
        float frame(float sec, boolean loop) {
            float f = sec * this.clip.fps;
            int last = this.clip.frames - 1;
            if (loop && last > 0) {
                f %= last;
                if (f < 0.0F) {
                    f += last;
                }
            } else {
                f = Math.max(0.0F, Math.min(last, f));
            }
            return f;
        }

        /** The bone's turn at {@code sec} into {@code out} (x, y, z, w); false (and no turn) if the clip leaves it alone. */
        boolean turn(int bone, float sec, boolean loop, float[] out) {
            int c = this.turn[bone];
            if (c < 0) {
                out[0] = 0.0F;
                out[1] = 0.0F;
                out[2] = 0.0F;
                out[3] = 1.0F;
                return false;
            }
            float f = frame(sec, loop);
            int a = (int) Math.floor(f);
            int b = Math.min(this.clip.frames - 1, a + 1);
            DragonPose.nlerp(this.clip.values[c], a * 4, this.clip.values[c], b * 4, f - a, out);
            return true;
        }

        /** The bone's place (its parent's frame) at {@code sec} into {@code out}; false (left as it is) if the clip leaves it. */
        boolean move(int bone, float sec, boolean loop, float[] out) {
            int c = this.move[bone];
            if (c < 0) {
                return false;
            }
            float f = frame(sec, loop);
            int a = (int) Math.floor(f);
            int b = Math.min(this.clip.frames - 1, a + 1);
            float u = f - a;
            float[] v = this.clip.values[c];
            for (int k = 0; k < 3; k++) {
                out[k] = v[a * 3 + k] + (v[b * 3 + k] - v[a * 3 + k]) * u;
            }
            return true;
        }
    }

    /**
     * The mix of the owner's clips into Shape.mixQ / mixT (each bone's turn and place): the weighted sum of each clip's own (a clip
     * leaving a bone alone counts as its rest), the turns kept on one side of the sphere and made unit.
     */
    static void mix(DragonModel m, Shape sh, Take[] takes, float[] at, boolean[] loop, float[] weight) {
        int n = m.bones();
        float[] q = new float[4];
        float[] t = new float[3];
        for (int b = 0; b < n; b++) {
            float qx = 0.0F;
            float qy = 0.0F;
            float qz = 0.0F;
            float qw = 0.0F;
            float tx = 0.0F;
            float ty = 0.0F;
            float tz = 0.0F;
            float sum = 0.0F;
            for (int k = 0; k < takes.length; k++) {
                float w = weight[k];
                if (w <= 0.0F || takes[k] == null) {
                    continue;
                }
                takes[k].turn(b, at[k], loop[k], q);
                if (qx * q[0] + qy * q[1] + qz * q[2] + qw * q[3] < 0.0F) {
                    w = -w;
                }
                qx += q[0] * w;
                qy += q[1] * w;
                qz += q[2] * w;
                qw += q[3] * w;
                float aw = Math.abs(w);
                t[0] = m.restT[b * 3];
                t[1] = m.restT[b * 3 + 1];
                t[2] = m.restT[b * 3 + 2];
                takes[k].move(b, at[k], loop[k], t);
                tx += t[0] * aw;
                ty += t[1] * aw;
                tz += t[2] * aw;
                sum += aw;
            }
            float l = (float) Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
            if (sum <= 0.0F || l < 1.0E-6F) {
                sh.mixQ[b * 4] = 0.0F;
                sh.mixQ[b * 4 + 1] = 0.0F;
                sh.mixQ[b * 4 + 2] = 0.0F;
                sh.mixQ[b * 4 + 3] = 1.0F;
                sh.mixT[b * 3] = m.restT[b * 3];
                sh.mixT[b * 3 + 1] = m.restT[b * 3 + 1];
                sh.mixT[b * 3 + 2] = m.restT[b * 3 + 2];
                continue;
            }
            sh.mixQ[b * 4] = qx / l;
            sh.mixQ[b * 4 + 1] = qy / l;
            sh.mixQ[b * 4 + 2] = qz / l;
            sh.mixQ[b * 4 + 3] = qw / l;
            sh.mixT[b * 3] = tx / sum;
            sh.mixT[b * 3 + 1] = ty / sum;
            sh.mixT[b * 3 + 2] = tz / sum;
        }
    }

    /** A bone taken toward the clips' mix by {@code w} (1: wholly the clips'). */
    static void apply(DragonModel m, Shape sh, DragonPose pose, int b, float w) {
        if (w <= 0.0F || b < 0) {
            return;
        }
        w = Math.min(1.0F, w);
        int o = b * 4;
        float[] mq = {sh.mixQ[o], sh.mixQ[o + 1], sh.mixQ[o + 2], sh.mixQ[o + 3]};
        float[] q = {pose.q[o], pose.q[o + 1], pose.q[o + 2], pose.q[o + 3]};
        System.arraycopy(nlerp(q, mq, w), 0, pose.q, o, 4);
        for (int k = 0; k < 3; k++) {
            pose.t[b * 3 + k] += (sh.mixT[b * 3 + k] - pose.t[b * 3 + k]) * w;
        }
    }

    /** Every bone of a group taken toward the clips' mix (see {@link #apply}). */
    static void applyGroup(DragonModel m, Shape sh, DragonPose pose, byte group, float w) {
        if (w <= 0.0F) {
            return;
        }
        for (int b = 0; b < m.bones(); b++) {
            if (sh.group[b] == group) {
                apply(m, sh, pose, b, w);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the springs

    /** How quickly the neck's base catches up with the head's look (per second). */
    static float NECK_FOLLOW = 3.2F;
    /** How far the tail swings out per degree a second of turning, the most, and how quickly each joint follows the one before it. */
    static final float TAIL_SWING = 0.22F;
    static final float TAIL_SWING_MOST = 34.0F;
    static final float TAIL_FOLLOW = 7.0F;
    /** The mane's springs: stiffness, damping, and how hard the turns and climbs throw it. */
    static final float HAIR_K = 38.0F;
    static final float HAIR_D = 5.5F;
    static final float HAIR_TURN = 0.9F;
    static final float HAIR_CLIMB = 70.0F;

    /**
     * The swing carried on by {@code dt} seconds: the beat at the rate of the moment (the owner's slow flight's two seconds a beat,
     * their fast flight's one); the tail's first joint swings out against the turn and the climb, each joint after follows the one before
     * (a wave running down to its flame); each mane root a damped spring thrown by the turn's, the climb's and the speed's changes.
     */
    public static void step(Motion mo, float dt) {
        Springs sp = mo.springs;
        dt = Math.max(0.0F, Math.min(0.1F, dt));
        sp.beatO = sp.beat;
        sp.beat += (BEAT_SLOW + (BEAT_FAST - BEAT_SLOW) * smooth((mo.speed - FAST_FROM) / FAST_OVER)) * dt;
        if (sp.beat > 4096.0F) {
            sp.beat -= 4096.0F;
            sp.beatO -= 4096.0F;
        }
        float air = 1.0F - mo.perch;
        float nk = 1.0F - (float) Math.exp(-NECK_FOLLOW * dt);
        if (!sp.neckOn) {
            sp.neckTurn = mo.turn;
            sp.neckLook = mo.look;
            sp.neckOn = true;
        }
        sp.neckTurn += (mo.turn - sp.neckTurn) * nk;
        sp.neckLook += (mo.look - sp.neckLook) * nk;
        float yawGoal = clampf(-mo.turnRate * TAIL_SWING * (0.4F + 0.6F * air), -TAIL_SWING_MOST, TAIL_SWING_MOST);
        float pitchGoal = clampf(mo.climb * 3.0F * air, -18.0F, 18.0F);
        float k = 1.0F - (float) Math.exp(-TAIL_FOLLOW * dt);
        System.arraycopy(sp.tailYaw, 0, sp.tailYawO, 0, sp.tailYaw.length);
        System.arraycopy(sp.tailPitch, 0, sp.tailPitchO, 0, sp.tailPitch.length);
        for (int i = sp.tailYaw.length - 1; i > 0; i--) {
            sp.tailYaw[i] += (sp.tailYaw[i - 1] - sp.tailYaw[i]) * k;
            sp.tailPitch[i] += (sp.tailPitch[i - 1] - sp.tailPitch[i]) * k;
        }
        sp.tailYaw[0] += (yawGoal - sp.tailYaw[0]) * k;
        sp.tailPitch[0] += (pitchGoal - sp.tailPitch[0]) * k;
        float dTurn = mo.turnRate - sp.lastTurn;
        float dClimb = mo.climb - sp.lastClimb;
        float dSpeed = mo.speed - sp.lastSpeed;
        sp.lastTurn = mo.turnRate;
        sp.lastClimb = mo.climb;
        sp.lastSpeed = mo.speed;
        for (int r = 0; r < sp.hairX.length; r++) {
            float fz = -dTurn * HAIR_TURN - mo.turnRate * 0.05F;
            float fx = dClimb * HAIR_CLIMB + dSpeed * 120.0F;
            sp.hairVX[r] += fx - HAIR_K * sp.hairX[r] * dt - HAIR_D * sp.hairVX[r] * dt;
            sp.hairVZ[r] += fz - HAIR_K * sp.hairZ[r] * dt - HAIR_D * sp.hairVZ[r] * dt;
            sp.hairX[r] = clampf(sp.hairX[r] + sp.hairVX[r] * dt, -30.0F, 30.0F);
            sp.hairZ[r] = clampf(sp.hairZ[r] + sp.hairVZ[r] * dt, -30.0F, 30.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ timings

    /** Beats a second: the owner's slow flight (a beat in two seconds) and their fast flight (a beat a second). */
    static final float BEAT_SLOW = 0.5F;
    static final float BEAT_FAST = 1.0F;
    /** From what speed the fast flight takes over, and over how much more. */
    static float FAST_FROM = 0.5F;
    static float FAST_OVER = 0.35F;
    /**
     * The body's pitch (degrees, + nose up) on top of the owner's clips (made level): hovering a little upright, cruising and fast as they
     * made it, diving nose down, braking to land reared up into the stall, its body upright as the human's before it has its own shape.
     */
    static float PITCH_HOVER = 0.0F;
    static float PITCH_FLY = 0.0F;
    static float PITCH_FAST = -3.0F;
    static float PITCH_GLIDE = -4.0F;
    static float PITCH_DIVE = -48.0F;
    static float PITCH_STALL = 38.0F;
    static float UPRIGHT = 78.0F;

    /** The beat's phase now (in beats): the creature's own, carried on by {@link #step}; with none (a preview, a test) seconds x the rate. */
    static float beatOf(Motion mo, float seconds) {
        return mo.beat >= 0.0F ? mo.beat : seconds * (BEAT_SLOW + (BEAT_FAST - BEAT_SLOW) * smooth((mo.speed - FAST_FROM) / FAST_OVER));
    }

    /** The body's rise (units) on the beat now: the owner's own rise and fall in their clips, as the last pose took it. */
    public static float heave(Motion mo, float seconds) {
        return mo.heaved;
    }

    /** The take-off: how far it runs (ticks), its crouch (its share of the run before the first beat), the crouch's dip (units). */
    public static final float TAKEOFF_TICKS = 26.0F;
    static float TAKEOFF_CROUCH = 0.16F;
    static float TAKEOFF_DIP = 0.3F;
    static float TAKEOFF_PITCH = 18.0F;
    /** The talon strike: its run (ticks) and the share of it at which the talons snap shut. */
    public static final float GRAB_TICKS = 48.0F;
    static final float GRAB_SNAP = 0.42F;
    /** The Wind Gust: the share of its run the wings are raised for, and the share at which their stroke lands. */
    public static final float GUST_RAISE = 0.35F;
    public static final float GUST_FLAP = 0.5F;
    /** How far the jaws open for the Yokai Beam (shares of the owner's widest): as it starts to gather, full, pouring. */
    static float CHARGE_GAPE = 0.7F;
    static float BEAM_GAPE = 1.1F;
    /** The bite's run (Motion.bite) at which the server's jaws shut (server/ItsuMoves.BITE_AT of BITE_TICKS). */
    static float BITE_SHUT = 9.0F / 26.0F;

    // ------------------------------------------------------------------------------------------------------------------ the pose

    /**
     * Poses the rig for {@code mo} at {@code seconds}: the owner's clips mixed for what it does, its body pitched as it hovers, dives or
     * brakes, its neck and head after the look, its jaws as the mouth asks, the talons striking or carrying, the tail and the mane
     * swinging after the turns, each part grown as the change has it.
     */
    public static void pose(DragonModel m, Shape sh, DragonPose pose, Motion mo, float seconds) {
        // pouring the Yokai Beam it hovers whatever it was doing (the server starts the beam where a hovering beak is: mouthOffset)
        float speed0 = mo.speed;
        float glide0 = mo.glide;
        float dive0 = mo.dive;
        float hold = clamp(mo.pour);
        mo.speed *= 1.0F - hold;
        mo.glide *= 1.0F - hold;
        mo.dive *= 1.0F - hold;
        try {
            posed(m, sh, pose, mo, seconds);
        } finally {
            mo.speed = speed0;
            mo.glide = glide0;
            mo.dive = dive0;
        }
    }

    /** The clips' slots in a mix. */
    static final int T_STAND = 0;
    static final int T_WALK = 1;
    static final int T_SLOW = 2;
    static final int T_FAST = 3;
    static final int T_GLIDE = 4;
    static final int TAKES = 5;

    static void posed(DragonModel m, Shape sh, DragonPose pose, Motion mo, float seconds) {
        pose.rest();
        float t = seconds;
        float air = 1.0F - mo.perch;
        float beat = beatOf(mo, t);
        float cyc = beat - (float) Math.floor(beat);
        float gw = gustWeight(mo.gust);
        float tw = takeoffWeight(mo.takeoff);
        float strike = grabWeight(mo.grab);
        // ---- the base: the owner's walk on the ground (standing: its mid stance), their flights in the air
        float[] w = new float[TAKES];
        float[] at = new float[TAKES];
        boolean[] loop = new boolean[TAKES];
        float walking = smooth(mo.walk / 0.35F);
        float glideW = Math.max(mo.glide, mo.dive) * (1.0F - gw) * (1.0F - tw);
        float fastW = (1.0F - glideW) * smooth((mo.speed - FAST_FROM) / FAST_OVER) * (1.0F - mo.flare) * (1.0F - gw) * (1.0F - tw);
        float slowW = Math.max(0.0F, 1.0F - glideW - fastW);
        w[T_STAND] = mo.perch * (1.0F - walking);
        w[T_WALK] = mo.perch * walking;
        w[T_SLOW] = air * slowW;
        w[T_FAST] = air * fastW;
        w[T_GLIDE] = air * glideW;
        float slowAt = cyc * (sh.slow != null ? sh.slow.seconds : 2.0F);
        if (tw > 0.0F) {
            // the take-off: the wings raised to the stroke's top in the crouch, then two great beats of the owner's slow flight, quick
            float u = mo.takeoff;
            slowAt = u < TAKEOFF_CROUCH ? 0.0F : (u - TAKEOFF_CROUCH) / (1.0F - TAKEOFF_CROUCH) * 2.0F * (sh.slow != null ? sh.slow.seconds : 2.0F);
        }
        if (gw > 0.0F) {
            // the gust: held at the stroke's top while it rears, one huge stroke down, then let back up slowly
            float u = mo.gust;
            float down = sh.slow != null ? sh.slow.seconds * 0.5F : 1.0F;
            slowAt = u < GUST_RAISE ? 0.0F : u < GUST_FLAP ? down * outQuad((u - GUST_RAISE) / (GUST_FLAP - GUST_RAISE))
                : down + down * smooth((u - GUST_FLAP) / (1.0F - GUST_FLAP));
        }
        if (tw > 0.0F || gw > 0.0F) {
            // (on the ground too: the gust and the take-off are the wings' whole stroke)
            float k = Math.max(tw, gw);
            w[T_SLOW] = w[T_SLOW] + mo.perch * k;
            w[T_STAND] *= 1.0F - k;
            w[T_WALK] *= 1.0F - k;
        }
        at[T_STAND] = sh.standAt;
        at[T_WALK] = mo.stride / (float) (Math.PI * 2.0) * (sh.walk != null ? sh.walk.seconds : 1.67F);
        at[T_SLOW] = slowAt;
        at[T_FAST] = cyc * (sh.fast != null ? sh.fast.seconds : 1.0F);
        at[T_GLIDE] = sh.levelAt;
        loop[T_WALK] = true;
        loop[T_SLOW] = true;
        loop[T_FAST] = true;
        Take[] takes = {sh.walk, sh.walk, sh.slow, sh.fast, sh.slow};
        mix(m, sh, takes, at, loop, w);
        for (int b = 0; b < m.bones(); b++) {
            apply(m, sh, pose, b, 1.0F);
        }
        // standing: both legs planted as the left is in its mid stance (the right its mirror)
        float stand = w[T_STAND];
        if (stand > 0.0F) {
            for (int k = 0; k < 4; k++) {
                mirrorLeg(pose, sh.leg[0][k], sh.leg[1][k], stand);
            }
            for (int d = 0; d < 4; d++) {
                mirrorLeg(pose, sh.toes[0][d][0], sh.toes[1][d][0], stand);
                mirrorLeg(pose, sh.toes[0][d][1], sh.toes[1][d][1], stand);
            }
        }
        // pouring the Yokai Beam in the air: the body, the neck and the head held as the owner's slow flight has them at its start (the
        // server's mouth: mouthOffset), the wings and the tail beating on: steady to aim
        float hold = clamp(mo.pour) * air;
        if (hold > 0.0F && sh.slow != null) {
            Take[] one = {sh.slow};
            mix(m, sh, one, new float[] {0.0F}, new boolean[] {true}, new float[] {1.0F});
            for (int b = 0; b < m.bones(); b++) {
                byte g = sh.group[b];
                if (g == GR_BODY || g == GR_NECK || g == GR_JAW) {
                    apply(m, sh, pose, b, hold);
                }
            }
        }
        // the owner's rise and fall in their clips (the heave the game's anchor leaves to show)
        mo.heaved = (pose.t[sh.root * 3 + 1] - m.restT[sh.root * 3 + 1]) * air;
        // ---- the Enormous Bite: the owner's Bite, its snap on the server's (on the ground all of it; in the air its neck and jaws)
        float bw = biteWeight(mo.bite);
        if (bw > 0.0F && sh.bite != null) {
            float u = mo.bite;
            float snap = sh.biteSnap;
            float sec = u < BITE_SHUT ? snap * u / BITE_SHUT : snap + (sh.bite.seconds - snap) * (u - BITE_SHUT) / (1.0F - BITE_SHUT);
            Take[] one = {sh.bite};
            mix(m, sh, one, new float[] {sec}, new boolean[] {false}, new float[] {1.0F});
            for (int b = 0; b < m.bones(); b++) {
                byte g = sh.group[b];
                float k = g == GR_NECK || g == GR_JAW ? bw : g == GR_WING ? 0.0F : bw * mo.perch;
                apply(m, sh, pose, b, k);
            }
        }
        // ---- the body's pitch on top of the owner's level clips
        float hover = (1.0F - smooth(mo.speed / 0.45F)) * (1.0F - mo.flare) * (1.0F - mo.dive);
        float pitchAir = lerp(PITCH_FLY, PITCH_HOVER, hover) * (1.0F - glideW - fastW) + PITCH_FAST * fastW
            + lerp(PITCH_GLIDE, PITCH_DIVE, mo.dive) * glideW;
        pitchAir = lerp(pitchAir, PITCH_STALL, mo.flare);
        float pitch = air * pitchAir;
        if (gw > 0.0F) {
            // rearing up into the stroke, rocking back as it lands
            float rear = 22.0F * smooth(mo.gust / 0.25F);
            float rock = mo.gust < GUST_RAISE ? 0.0F : -10.0F * smooth((mo.gust - GUST_RAISE) / 0.15F);
            pitch += gw * (rear + rock);
        }
        if (tw > 0.0F) {
            pitch = lerp(pitch, TAKEOFF_PITCH * (float) Math.sin(Math.PI * clamp(mo.takeoff / 0.6F)), tw);
        }
        pitch += mo.perch * 1.2F * (float) Math.sin(t * 1.3);
        // the change: upright as the human stood until it has its own shape
        pitch = lerp(UPRIGHT, pitch, mo.form);
        turn(pose, sh.root, pitch, 1, 0, 0);
        pose.t[sh.root * 3 + 1] -= mo.land * 0.25F + tw * TAKEOFF_DIP * crouch(mo.takeoff);
        // ---- the wings: thrown wide in the change (their rest: spread), swept back to dive, forward to brake
        if (mo.spread > 0.0F) {
            for (int s = 0; s < 2; s++) {
                for (int b : sh.wing[s]) {
                    restTurn(pose, b, mo.spread);
                }
            }
        }
        for (int s = 0; s < 2; s++) {
            float sg = sh.sideSign[s];
            int arm = sh.wing[s][0];
            // diving: the arms drawn back along the body, the hands folded in
            turn(pose, arm, -sg * 38.0F * mo.dive * air, 0, 1, 0);
            turn(pose, sh.wing[s][1], -sg * 30.0F * mo.dive * air, 0, 1, 0);
            // braking: swept forward, cupped
            turn(pose, arm, sg * 22.0F * mo.flare * air, 0, 1, 0);
            turn(pose, sh.wing[s][2], sg * 12.0F * mo.flare * air, 0, 0, 1);
        }
        // ---- the legs: the talon strike, the carry, thrown forward to land
        legs(pose, sh, mo, air, strike);
        // ---- the neck and the head after the look; the jaws
        neck(pose, sh, mo, t, air);
        float mouth = mo.mouth >= 0.0F ? mo.mouth : ambientMouth(t, mo.perch);
        if (mo.charge > 0.0F || mo.pour > 0.0F) {
            mouth = Math.max(mouth, Math.max(mo.charge > 0.0F ? CHARGE_GAPE + (1.0F - CHARGE_GAPE) * mo.charge : 0.0F, mo.pour * BEAM_GAPE));
        }
        if (sh.jaw >= 0 && mouth > 0.0F) {
            float[] own = {pose.q[sh.jaw * 4], pose.q[sh.jaw * 4 + 1], pose.q[sh.jaw * 4 + 2], pose.q[sh.jaw * 4 + 3]};
            float[] open = nlerp(new float[] {0, 0, 0, 1}, sh.jawWide, Math.min(1.0F, mouth));
            if (mouth > 1.0F) {
                open = qMul(open, nlerp(new float[] {0, 0, 0, 1}, sh.jawWide, mouth - 1.0F));
            }
            // the wider of the clip's own and the mouth's
            float[] q = axisAngle(own)[3] >= axisAngle(open)[3] ? own : open;
            System.arraycopy(q, 0, pose.q, sh.jaw * 4, 4);
        }
        // ---- the tail and the mane swinging after the turns; the change
        tailSwing(sh, pose, mo, air);
        hair(sh, pose, mo, t);
        grow(pose, sh, mo);
        pose.solve();
        // ---- the tail never through the ground
        float ground = floor(m, sh, pose, mo, t);
        sh.floorNow = ground;
        tailClear(sh, pose, ground);
        pose.solve();
    }

    /** The right leg's bone set as the left's mirror (its turn across the midline) by {@code k}. */
    static void mirrorLeg(DragonPose pose, int left, int right, float k) {
        if (left < 0 || right < 0) {
            return;
        }
        float[] l = {pose.q[left * 4], -pose.q[left * 4 + 1], -pose.q[left * 4 + 2], pose.q[left * 4 + 3]};
        float[] r = {pose.q[right * 4], pose.q[right * 4 + 1], pose.q[right * 4 + 2], pose.q[right * 4 + 3]};
        System.arraycopy(nlerp(r, l, k), 0, pose.q, right * 4, 4);
    }

    /** A bone taken back toward its rest turn by {@code k}. */
    static void restTurn(DragonPose pose, int b, float k) {
        if (b < 0) {
            return;
        }
        float[] q = {pose.q[b * 4], pose.q[b * 4 + 1], pose.q[b * 4 + 2], pose.q[b * 4 + 3]};
        System.arraycopy(nlerp(q, new float[] {0, 0, 0, 1}, clamp(k)), 0, pose.q, b * 4, 4);
    }

    /**
     * The legs on top of the clips: the talon strike (thrown forward and down, the talons opened wide, snapping shut at GRAB_SNAP, drawn
     * back up), the carry (held down under the chest, the talons shut on what they hold), braking to land (thrown forward, opened).
     */
    static void legs(DragonPose pose, Shape sh, Motion mo, float air, float strike) {
        float reach = strike * grabReach(Math.max(0.0F, mo.grab));
        float carry = mo.grip * air * (1.0F - strike);
        float flare = mo.flare * air;
        float open = mo.grab >= 0.0F && mo.grab < GRAB_SNAP ? smooth(mo.grab / (GRAB_SNAP * 0.6F)) * strike : 0.0F;
        float shut = Math.max(mo.grab >= GRAB_SNAP ? smooth((mo.grab - GRAB_SNAP) / 0.06F) * strike : 0.0F, carry);
        open = Math.max(open, flare * 0.8F);
        for (int s = 0; s < 2; s++) {
            int[] l = sh.leg[s];
            // forward (+ about x swings a hanging leg's foot ahead), the hock straightened to reach
            turn(pose, l[0], 78.0F * reach + 24.0F * carry + 48.0F * flare, 1, 0, 0);
            turn(pose, l[1], -36.0F * reach - 10.0F * carry - 18.0F * flare, 1, 0, 0);
            turn(pose, l[2], 20.0F * reach + 12.0F * flare, 1, 0, 0);
            for (int d = 0; d < 4; d++) {
                int base = sh.toes[s][d][0];
                int tip = sh.toes[s][d][1];
                if (base < 0 || tip < 0) {
                    continue;
                }
                // each digit curled about the line across it (its way at rest crossed with the up), opened the other way
                float dx = sh.rx(tip) - sh.rx(base);
                float dz = sh.rz(tip) - sh.rz(base);
                float dl = (float) Math.sqrt(dx * dx + dz * dz);
                if (dl < 1.0E-5F) {
                    continue;
                }
                float cx = -dz / dl;
                float cz = dx / dl;
                float curl = 55.0F * shut - 30.0F * open;
                turn(pose, base, curl, cx, 0, cz);
                turn(pose, tip, curl * 0.9F, cx, 0, cz);
            }
        }
    }

    /**
     * The neck and the head after the look (the head leads, the neck's base catching up: Springs.neckTurn): the turn shared along
     * neck_01, neck_02 and the head; the pitch the same; the beak aimed exactly down the look while it charges or pours the Yokai Beam
     * (the server starts it there).
     */
    static void neck(DragonPose pose, Shape sh, Motion mo, float t, float air) {
        Springs sp = mo.springs;
        float yaw = clampf(mo.turn, -110.0F, 110.0F);
        float pitch = clampf(mo.look, -70.0F, 75.0F);
        float baseYaw = sp != null && sp.neckOn ? clampf(sp.neckTurn, -110.0F, 110.0F) : yaw;
        float basePitch = sp != null && sp.neckOn ? clampf(sp.neckLook, -70.0F, 75.0F) : pitch;
        float[] share = {0.3F, 0.35F};
        // a slow sway of its own on the ground (looking about), none while it aims
        float aiming = Math.max(clamp(mo.pour), mo.charge > 0.0F ? 1.0F : 0.0F);
        float idle = mo.perch * (1.0F - aiming) * (1.0F - clamp(biteWeight(mo.bite) * 2.0F));
        float swayYaw = idle * 9.0F * (float) Math.sin(t * 0.37) * (float) Math.sin(t * 0.23 + 1.0);
        for (int i = 0; i < 2; i++) {
            int b = sh.neck[i];
            if (b < 0) {
                continue;
            }
            float y = (i == 0 ? baseYaw : yaw) * share[i] + swayYaw * 0.3F;
            float p = (i == 0 ? basePitch : pitch) * share[i];
            bendWorld(pose, sh, b, -y, 0, 1, 0);
            bendAcross(pose, sh, b, -p);
        }
        if (sh.head >= 0) {
            bendWorld(pose, sh, sh.head, -(yaw * 0.35F + swayYaw * 0.4F), 0, 1, 0);
            bendAcross(pose, sh, sh.head, -pitch * 0.35F);
            if (aiming > 0.0F) {
                // the beak exactly down the look (yaw + right, pitch + down) from the body's facing
                double ry = Math.toRadians(yaw);
                double rp = Math.toRadians(pitch);
                float dx = (float) (Math.sin(ry) * Math.cos(rp));
                float dy = (float) -Math.sin(rp);
                float dz = (float) (-Math.cos(ry) * Math.cos(rp));
                float[] was = {pose.q[sh.head * 4], pose.q[sh.head * 4 + 1], pose.q[sh.head * 4 + 2], pose.q[sh.head * 4 + 3]};
                aim(pose, sh, sh.head, sh.beak, dx, dy, dz);
                float[] aimed = {pose.q[sh.head * 4], pose.q[sh.head * 4 + 1], pose.q[sh.head * 4 + 2], pose.q[sh.head * 4 + 3]};
                System.arraycopy(nlerp(was, aimed, aiming), 0, pose.q, sh.head * 4, 4);
            }
        }
    }

    /** A bone bent by degrees about a model-space axis (taken into its parent's frame as posed now). */
    static void bendWorld(DragonPose pose, Shape sh, int bone, float degrees, float ax, float ay, float az) {
        if (bone < 0 || degrees == 0.0F) {
            return;
        }
        float[] pq = globalQ(pose, sh.parent[bone]);
        float[] a = qRotate(qConj(pq), new float[] {ax, ay, az});
        turn(pose, bone, degrees, a[0], a[1], a[2]);
    }

    /** A bone pitched (degrees, + nose up) about the level line across its way now. */
    static void bendAcross(DragonPose pose, Shape sh, int bone, float degrees) {
        if (bone < 0 || degrees == 0.0F) {
            return;
        }
        float[] gq = globalQ(pose, bone);
        float[] fwd = qRotate(gq, new float[] {0, 0, -1});
        float ax = -fwd[2];
        float az = fwd[0];
        float l = (float) Math.sqrt(ax * ax + az * az);
        if (l < 1.0E-5F) {
            ax = 1.0F;
            az = 0.0F;
        } else {
            ax /= l;
            az /= l;
        }
        // (ax, 0, az) = forward x up (its right): + about it lifts the nose
        bendWorld(pose, sh, bone, degrees, ax, 0, az);
    }

    /** The tail swinging after the turns and the climbs (the springs' wave running down it), each joint by its own share. */
    static void tailSwing(Shape sh, DragonPose pose, Motion mo, float air) {
        Springs sp = mo.springs;
        if (sp == null) {
            return;
        }
        for (int i = 0; i < sh.tail.length; i++) {
            int b = sh.tail[i];
            float yaw = sp.yaw(Math.min(i, sp.tailYaw.length - 1)) - (i > 0 ? sp.yaw(Math.min(i - 1, sp.tailYaw.length - 1)) * 0.0F : 0.0F);
            float pitch = sp.pitch(Math.min(i, sp.tailPitch.length - 1));
            float share = 0.45F + 0.1F * i / Math.max(1, sh.tail.length - 1);
            bendWorld(pose, sh, b, yaw * share, 0, 1, 0);
            turn(pose, b, -pitch * share * 0.6F, 1, 0, 0);
        }
    }

    /** The tail kept over the ground: its joints lifted (its first joints turned up) until none is under it (a little over). */
    static void tailClear(Shape sh, DragonPose pose, float ground) {
        if (sh.tail.length == 0) {
            return;
        }
        for (int pass = 0; pass < 4; pass++) {
            float low = Float.MAX_VALUE;
            for (int b : sh.tail) {
                low = Math.min(low, pose.global[b * 12 + 7]);
            }
            float need = ground + TAIL_CLEAR - low;
            if (need <= 0.01F) {
                return;
            }
            // lift by turning its root joints up (about the line across the body: a tail joint's nose down lifts what trails it)
            float deg = Math.min(25.0F, need * 14.0F);
            for (int i = 0; i < Math.min(3, sh.tail.length); i++) {
                bendAcross(pose, sh, sh.tail[i], -deg / 3.0F);
            }
            pose.solve();
        }
    }

    static final float TAIL_CLEAR = 0.25F;

    /** The mane's two roots swaying on their springs (blown back by the speed, thrown out by the turns), and breathing a little. */
    static void hair(Shape sh, DragonPose pose, Motion mo, float t) {
        Springs sp = mo.springs;
        for (int r = 0; r < sh.mane.length; r++) {
            int b = sh.mane[r];
            if (b < 0) {
                continue;
            }
            float sx = sp != null ? sp.hairX[r] : 0.0F;
            float sz = sp != null ? sp.hairZ[r] : 0.0F;
            float breath = 2.5F * (float) Math.sin(t * 1.1 + r * 1.7);
            float blow = 14.0F * mo.speed * (1.0F - mo.perch);
            turn(pose, b, sx + breath - blow, 1, 0, 0);
            turn(pose, b, sz * (r == 0 ? -1.0F : 1.0F), 0, 0, 1);
        }
    }

    /** The change: each group grown (wings, tail joint by joint, neck, legs) as Motion.grown has it. */
    static void grow(DragonPose pose, Shape sh, Motion mo) {
        if (mo.grown[G_WINGS] >= 1.0F && mo.grown[G_TAIL] >= 1.0F && mo.grown[G_NECK] >= 1.0F && mo.grown[G_LEGS] >= 1.0F) {
            return;
        }
        float wings = 0.72F + 0.28F * mo.grown[G_WINGS];
        scale(pose, sh.wing[0][0], wings);
        scale(pose, sh.wing[1][0], wings);
        int n = sh.tail.length;
        for (int i = 0; i < n; i++) {
            float k = clamp(mo.grown[G_TAIL] * (n + 3) - i);
            scale(pose, sh.tail[i], 0.25F + 0.75F * k);
        }
        scale(pose, sh.neck[0], 0.6F + 0.4F * mo.grown[G_NECK]);
        float legs = 0.75F + 0.25F * mo.grown[G_LEGS];
        scale(pose, sh.leg[0][0], legs);
        scale(pose, sh.leg[1][0], legs);
    }

    static void scale(DragonPose pose, int bone, float s) {
        if (bone < 0) {
            return;
        }
        s = Math.max(0.001F, s);
        pose.s[bone * 3] = s;
        pose.s[bone * 3 + 1] = s;
        pose.s[bone * 3 + 2] = s;
    }

    /**
     * The owner's black arch drawn in toward its middle by {@code k} (0 gone, 1 itself): it snaps alight in the change as a whole (its
     * shape kept, only its size).
     */
    public static void ribbonGrown(Shape sh, DragonPose pose, int part, float[] pos, float k) {
        if (sh.kind[part] != RIBBON || k >= 1.0F) {
            return;
        }
        float[] c = new float[3];
        carried(sh, pose, sh.halo, sh.archMid, c);
        for (int v = 0; v < pos.length / 3; v++) {
            pos[v * 3] = c[0] + (pos[v * 3] - c[0]) * k;
            pos[v * 3 + 1] = c[1] + (pos[v * 3 + 1] - c[1]) * k;
            pos[v * 3 + 2] = c[2] + (pos[v * 3 + 2] - c[2]) * k;
        }
    }

    /** The old rig's ribbon fitting (the owner's arch is drawn as they made it: nothing to do). */
    static void fit(Shape sh, DragonPose pose, int part, float[] pos) {
    }

    // ------------------------------------------------------------------------------------------------------------------ places

    /** Where it stands (model space): under its talons (the lowest of its talons' tips, less a talon's depth), between its feet. */
    public static void footing(Shape sh, DragonPose pose, float[] out) {
        float[] g = pose.global;
        float low = Float.MAX_VALUE;
        for (int s = 0; s < 2; s++) {
            for (int d = 0; d < 4; d++) {
                for (int k = 0; k < 2; k++) {
                    int b = sh.toes[s][d][k];
                    if (b >= 0) {
                        low = Math.min(low, g[b * 12 + 7]);
                    }
                }
            }
        }
        int a = sh.leg[0][2];
        int b = sh.leg[1][2];
        out[0] = (g[a * 12 + 3] + g[b * 12 + 3]) * 0.5F;
        out[1] = low - sh.toeDepth;
        out[2] = (g[a * 12 + 11] + g[b * 12 + 11]) * 0.5F;
    }

    /** How high its chest stands over its feet on the ground (units): in the air its feet are kept that far under its chest. */
    public static float chestHeight(DragonModel m, Shape sh) {
        DragonPose pose = new DragonPose(m);
        Motion mo = new Motion();
        mo.perch = 1.0F;
        pose(m, sh, pose, mo, 0.0F);
        float[] f = new float[3];
        footing(sh, pose, f);
        return pose.global[sh.chest * 12 + 7] - f[1];
    }

    /** The ground under it now (model y): under its talons standing; in the air what lies below its feet as the game found it. */
    public static float floor(DragonModel m, Shape sh, DragonPose pose, Motion mo, float t) {
        float[] f = new float[3];
        footing(sh, pose, f);
        if (mo.perch >= 0.5F) {
            return f[1];
        }
        if (Float.isNaN(sh.standHeight)) {
            if (sh.measuring) {
                return f[1];
            }
            sh.measuring = true;
            sh.standHeight = chestHeight(m, sh);
            sh.measuring = false;
        }
        float stands = pose.global[sh.chest * 12 + 7] - heave(mo, t) - sh.standHeight;
        return Math.min(f[1], stands - mo.below / SCALE);
    }

    /**
     * Its mouth now: {@code out} gets the point between its bills near their tips (0..2, model space: the upper bill's carried by the head,
     * the lower's by the jaw) and the beak's way (3..5, unit): every move from the mouth comes out of the beak.
     */
    public static void mouth(Shape sh, DragonPose pose, float[] out) {
        float[] up = new float[3];
        float[] low = new float[3];
        carried(sh, pose, sh.head, sh.mouthUp, up);
        carried(sh, pose, sh.jaw >= 0 ? sh.jaw : sh.head, sh.mouthLow, low);
        out[0] = (up[0] + low[0]) * 0.5F;
        out[1] = (up[1] + low[1]) * 0.5F;
        out[2] = (up[2] + low[2]) * 0.5F;
        float[] d = qRotate(globalQ(pose, sh.head), sh.beak);
        out[3] = d[0];
        out[4] = d[1];
        out[5] = d[2];
    }

    /** How wide the beak gapes now at the mouth's middle (model units: the upper bill to the lower there). */
    public static float gape(Shape sh, DragonPose pose) {
        float[] up = new float[3];
        float[] low = new float[3];
        carried(sh, pose, sh.head, sh.mouthUp, up);
        carried(sh, pose, sh.jaw >= 0 ? sh.jaw : sh.head, sh.mouthLow, low);
        float dx = up[0] - low[0];
        float dy = up[1] - low[1];
        float dz = up[2] - low[2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Where the rest point {@code p} (model space) is now, carried by {@code bone} as posed. */
    static void carried(Shape sh, DragonPose pose, int bone, float[] p, float[] out) {
        float[] g = pose.global;
        float[] q = globalQ(pose, bone);
        float[] o = qRotate(q, new float[] {p[0] - sh.rx(bone), p[1] - sh.ry(bone), p[2] - sh.rz(bone)});
        float sc = (float) Math.sqrt(g[bone * 12] * g[bone * 12] + g[bone * 12 + 4] * g[bone * 12 + 4] + g[bone * 12 + 8] * g[bone * 12 + 8]);
        out[0] = g[bone * 12 + 3] + o[0] * sc;
        out[1] = g[bone * 12 + 7] + o[1] * sc;
        out[2] = g[bone * 12 + 11] + o[2] * sc;
    }

    /** Laid after skinning, vertex by vertex: nothing (kept for the renderer's and the previews' calls). */
    public static void fold(Shape sh, DragonPose pose, Motion mo, int part, float[] pos, float[] nrm) {
    }

    /**
     * Where its mouth is from the point the game anchors it at (on the ground the ground under its talons, in the air
     * {@link #chestHeight} under its chest, as client/itsumade/ItsuFx places it), in blocks along its own axes (+x its right, +y up, -z
     * ahead; turn it by the body's facing), and the beak's way, posed as it pours the Yokai Beam ({@code ground}, looking {@code look}
     * degrees, the game's: + down). The server starts the beam there.
     */
    public static void mouthOffset(DragonModel m, Shape sh, DragonPose pose, boolean ground, float look, float chestHeight, float[] out) {
        Motion mo = new Motion();
        mo.perch = ground ? 1.0F : 0.0F;
        mo.look = look;
        mo.pour = 1.0F;
        pose(m, sh, pose, mo, 0.0F);
        float[] mouth = new float[6];
        mouth(sh, pose, mouth);
        float[] a = new float[3];
        anchor(sh, pose, mo, ground, chestHeight, a);
        out[0] = (mouth[0] - a[0]) * SCALE;
        out[1] = (mouth[1] - a[1]) * SCALE;
        out[2] = (mouth[2] - a[2]) * SCALE;
        out[3] = mouth[3];
        out[4] = mouth[4];
        out[5] = mouth[5];
    }

    /** The point the game anchors it at (model space): on the ground under its talons, in the air chestHeight under its chest. */
    static void anchor(Shape sh, DragonPose pose, Motion mo, boolean ground, float chestHeight, float[] out) {
        if (ground) {
            footing(sh, pose, out);
        } else {
            float[] g = pose.global;
            out[0] = g[sh.chest * 12 + 3];
            out[1] = g[sh.chest * 12 + 7] - heave(mo, 0.0F) - chestHeight;
            out[2] = g[sh.chest * 12 + 11];
        }
    }

    /**
     * The old rig's fire places as {@code pose} carries them: the arch's points and each flame's root, way and length (none now: the
     * owner's arch and flames are their model's own; itsumade/ItsuFlames draws nothing over them).
     */
    public static void flames(Shape sh, DragonPose pose, float[] arch, float[] roots, float[] ways, float[] sizes) {
    }

    /** Its brow between the eyes as {@code pose} carries it now (model space). */
    public static float[] eyeNow(Shape sh, DragonPose pose) {
        float[] eye = new float[3];
        carried(sh, pose, sh.head, sh.eye, eye);
        return eye;
    }

    /**
     * Where its eyes are from the point the game anchors it at (as {@link #mouthOffset}: blocks along its own axes), standing ({@code
     * ground}) or hovering, looking ahead: their middle over its idle (EYE_SAMPLES poses EYE_STEP s apart), on its body's midline.
     */
    public static void eyeOffset(DragonModel m, Shape sh, DragonPose pose, boolean ground, float chestHeight, float[] out) {
        Motion mo = new Motion();
        mo.perch = ground ? 1.0F : 0.0F;
        float[] eye = new float[3];
        float[] a = new float[3];
        out[0] = 0.0F;
        out[1] = 0.0F;
        out[2] = 0.0F;
        for (int i = 0; i < EYE_SAMPLES; i++) {
            pose(m, sh, pose, mo, i * EYE_STEP);
            carried(sh, pose, sh.head, sh.eye, eye);
            anchor(sh, pose, mo, ground, chestHeight, a);
            out[1] += (eye[1] - a[1]) * SCALE / EYE_SAMPLES;
            out[2] += (eye[2] - a[2]) * SCALE / EYE_SAMPLES;
        }
    }

    static final int EYE_SAMPLES = 20;
    static final float EYE_STEP = 0.5F;

    // ------------------------------------------------------------------------------------------------------------------ alive

    /** Whether a part moves on its own (its fire). */
    public static boolean flowing(Shape sh, int part) {
        return sh.reach[part] != null;
    }

    /**
     * The fire alive (the owner: "All fire should feel alive"): after skinning, each vertex of a fire part (the owner's flames down the
     * tail's back, its burning end, the throat collar's) licks up the world's up ({@code upX..upZ} in model space), ripples out along
     * its normal in waves running out to the tips and flickers out of step with its neighbours, its root still, its tips most; blown
     * back by the wind of the flight. {@code alive} scales it (the change lights it).
     */
    public static void flow(Shape sh, int part, float[] pos, float[] nrm, float seconds, float upX, float upY, float upZ, float windX,
                            float windY, float windZ, float wind, float alive) {
        float[] reach = sh.reach[part];
        if (reach == null || alive <= 0.0F) {
            return;
        }
        float[] ph = sh.phase[part];
        int nv = Math.min(reach.length, pos.length / 3);
        float t = seconds;
        for (int v = 0; v < nv; v++) {
            float r = reach[v];
            if (r <= 0.0F) {
                continue;
            }
            float p = ph[v];
            float nx = nrm[v * 3];
            float ny = nrm[v * 3 + 1];
            float nz = nrm[v * 3 + 2];
            float k = r * (float) Math.sqrt(r) * FLAME_SIZE;
            float lick = 0.11F + 0.08F * (float) Math.sin(t * 7.3 + p * 31.0 - r * 4.0);
            float ripple = 0.06F * (float) Math.sin(t * 11.0 + p * 17.0 - r * 7.0);
            float flick = 0.035F * (float) Math.sin(t * 17.0 + p * 53.0 + r * 3.0);
            pos[v * 3] += ((upX * lick + nx * ripple + windX * wind * 0.1F) * k + flick * k * nz) * alive;
            pos[v * 3 + 1] += (upY * lick + ny * ripple + windY * wind * 0.1F) * k * alive;
            pos[v * 3 + 2] += ((upZ * lick + nz * ripple + windZ * wind * 0.1F) * k - flick * k * nx) * alive;
        }
    }

    /** How far the owner's flames lick (a share of the old model's licks: theirs are smaller pieces). */
    static final float FLAME_SIZE = 0.55F;

    /** The fire's heat at a vertex (0 to 1): bright bands running out along each flame to its tips (its colour toward white-gold). */
    public static float heat(Shape sh, int part, int v, float seconds) {
        float[] reach = sh.reach[part];
        if (reach == null || sh.kind[part] != FIRE) {
            return 0.0F;
        }
        float r = reach[v];
        float band = 0.5F + 0.5F * (float) Math.sin(seconds * 6.0 - r * 9.0 + sh.phase[part][v] * 20.0);
        return clamp((1.0F - r) * 0.3F + band * band * band * 0.5F * (0.3F + 0.7F * r));
    }

    /** The black fire's colour (kept for the old rig's callers): the model's own, untouched. */
    public static void ribbonColour(float r, float g, float b, float heat, float[] out) {
        out[0] = r;
        out[1] = g;
        out[2] = b;
    }

    // ------------------------------------------------------------------------------------------------------------------ the runs

    /** How much of its pose the gust takes {@code u} through it (fading back in at the end). */
    static float gustWeight(float u) {
        if (u < 0.0F || u > 1.0F) {
            return 0.0F;
        }
        return Math.min(smooth(u / 0.12F), 1.0F - smooth((u - 0.8F) / 0.2F));
    }

    /** How much of its pose the take-off takes {@code u} through it (all of it at once, handing back over its last quarter). */
    static float takeoffWeight(float u) {
        if (u < 0.0F || u > 1.0F) {
            return 0.0F;
        }
        return 1.0F - smooth((u - 0.75F) / 0.25F);
    }

    /** The crouch before the spring (0 to 1 and back over the run's first fifth). */
    static float crouch(float u) {
        return u < 0.0F ? 0.0F : (float) Math.sin(Math.PI * clamp(u / 0.2F));
    }

    /** How much of its pose the talon strike takes {@code u} through it. */
    static float grabWeight(float u) {
        if (u < 0.0F || u > 1.0F) {
            return 0.0F;
        }
        return Math.min(smooth(u / 0.1F), 1.0F - smooth((u - 0.66F) / 0.34F));
    }

    /** How far the talons reach out in the strike (0 to 1: thrown out to the snap, held, drawn back after). */
    static float grabReach(float u) {
        return smooth(u / GRAB_SNAP) * (1.0F - smooth((u - GRAB_SNAP - 0.12F) / 0.3F));
    }

    /** How much of its pose the owner's Bite takes {@code bite} through it (in fast, out over its last fifth). */
    static float biteWeight(float bite) {
        if (bite <= 0.0F || bite >= 1.0F) {
            return 0.0F;
        }
        return Math.min(smooth(bite / 0.06F), 1.0F - smooth((bite - 0.8F) / 0.2F));
    }

    /** The ambient mouth: shut, opening slowly now and then (a hungry, silent gape), shutting again. */
    static float ambientMouth(float t, float perch) {
        float cycle = (float) ((t * 0.16) % 1.0);
        float gape = smooth((cycle - 0.55F) / 0.15F) * (1.0F - smooth((cycle - 0.82F) / 0.12F));
        return 0.35F * gape * (0.6F + 0.4F * perch);
    }

    static float hash(int k) {
        int h = k * 0x27D4EB2D;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return ((h & 0xFFFF) / 65535.0F) * 2.0F - 1.0F;
    }

    // ------------------------------------------------------------------------------------------------------------------ the math

    /** Turns a bone by degrees about an axis of its parent's frame (applied after its own turn). */
    static void turn(DragonPose pose, int bone, float degrees, float ax, float ay, float az) {
        if (bone < 0 || degrees == 0.0F) {
            return;
        }
        float l = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        if (l < 1.0E-9F) {
            return;
        }
        pose.bend(bone, degrees, ax / l, ay / l, az / l);
    }

    /** A bone's turn set so its rest way {@code rest} (model axes) points along (dx, dy, dz) in model space, its parent as posed now. */
    static void aim(DragonPose pose, Shape sh, int bone, float[] rest, float dx, float dy, float dz) {
        if (bone < 0) {
            return;
        }
        float[] pq = globalQ(pose, sh.parent[bone]);
        float[] local = qRotate(qConj(pq), new float[] {dx, dy, dz});
        float[] q = onto(rest[0], rest[1], rest[2], local[0], local[1], local[2]);
        System.arraycopy(q, 0, pose.q, bone * 4, 4);
    }

    static float[] globalQ(DragonPose pose, int bone) {
        float[] q = {0, 0, 0, 1};
        int[] parent = pose.parents();
        while (bone >= 0) {
            float[] l = {pose.q[bone * 4], pose.q[bone * 4 + 1], pose.q[bone * 4 + 2], pose.q[bone * 4 + 3]};
            q = qMul(l, q);
            bone = parent[bone];
        }
        return q;
    }

    static float[] qMul(float[] a, float[] b) {
        return new float[] {
            a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
            a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
            a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
            a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2]};
    }

    static float[] nlerp(float[] a, float[] b, float t) {
        float dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3];
        float sg = dot < 0.0F ? -1.0F : 1.0F;
        float[] o = new float[4];
        float l = 0.0F;
        for (int i = 0; i < 4; i++) {
            o[i] = a[i] + (b[i] * sg - a[i]) * t;
            l += o[i] * o[i];
        }
        l = (float) Math.sqrt(l);
        for (int i = 0; i < 4; i++) {
            o[i] /= l;
        }
        return o;
    }

    static float[] qConj(float[] q) {
        return new float[] {-q[0], -q[1], -q[2], q[3]};
    }

    static float[] qRotate(float[] q, float[] v) {
        float[] p = qMul(qMul(q, new float[] {v[0], v[1], v[2], 0.0F}), qConj(q));
        return new float[] {p[0], p[1], p[2]};
    }

    /** A rotation as (axis x, y, z, degrees), the short way round. */
    static float[] axisAngle(float[] q) {
        float w = q[3];
        float x = q[0];
        float y = q[1];
        float z = q[2];
        if (w < 0.0F) {
            w = -w;
            x = -x;
            y = -y;
            z = -z;
        }
        float s = (float) Math.sqrt(x * x + y * y + z * z);
        if (s < 1.0E-7F) {
            return new float[] {0, 1, 0, 0};
        }
        float angle = (float) Math.toDegrees(2.0 * Math.atan2(s, w));
        return new float[] {x / s, y / s, z / s, angle};
    }

    /** The least turn (quaternion x, y, z, w) taking unit a onto b. */
    static float[] onto(float ax, float ay, float az, float bx, float by, float bz) {
        float bl = (float) Math.sqrt(bx * bx + by * by + bz * bz);
        if (bl < 1.0E-9F) {
            return new float[] {0, 0, 0, 1};
        }
        bx /= bl;
        by /= bl;
        bz /= bl;
        float d = ax * bx + ay * by + az * bz;
        float cx = ay * bz - az * by;
        float cy = az * bx - ax * bz;
        float cz = ax * by - ay * bx;
        float w = 1.0F + d;
        if (w < 1.0E-5F) {
            float px = Math.abs(ax) < 0.9F ? 1.0F : 0.0F;
            float py = px == 1.0F ? 0.0F : 1.0F;
            cx = -az * py;
            cy = az * px;
            cz = ax * py - ay * px;
            w = 0.0F;
        }
        float l = (float) Math.sqrt(cx * cx + cy * cy + cz * cz + w * w);
        return new float[] {cx / l, cy / l, cz / l, w / l};
    }

    static float[] norm(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-9F) {
            return new float[] {0.0F, 0.0F, -1.0F};
        }
        return new float[] {x / l, y / l, z / l};
    }

    static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    static float clamp(float t) {
        return Math.max(0.0F, Math.min(1.0F, t));
    }

    static float clampf(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static float smooth(float t) {
        t = clamp(t);
        return t * t * (3.0F - 2.0F * t);
    }

    static float outQuad(float t) {
        t = clamp(t);
        return 1.0F - (1.0F - t) * (1.0F - t);
    }
}
