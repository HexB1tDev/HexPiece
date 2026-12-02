package com.hexhaki.piece.itsumade;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;

/**
 * 4.0.5: the owner's RIGGED Itsumade (input/itsumade/rigged/Saint_Marcus_Mars_Itsumade.blend, tools/itsumade_rig_bake.py; the owner: "All
 * you have to do in this model is animate it properly. I gave every fucking bone a fucking bending thing ... give it hair physics, proper
 * flight animations, proper talon animations for grabbing, walking, whatsoever to adapt to the ground. And properly put the beams and
 * like the abilities on the body"), posed on its own bones. Pure (no Minecraft API): the game's renderer (client/itsumade/ItsuFx), the
 * previews (tools/preview/ItsuPreview) and the tests share it.
 *
 * <p>The model's space: +Y up, the face toward -Z, +X the creature's right (".L" bones, the owner's naming); units the file's
 * ({@link #SCALE} blocks a unit). Every bone's rest frame is the model's own axes (the bake builds it so), so a bone turned about an axis
 * of its parent's frame is turned about the model's axes before its parents turn it, and a chain's equal turns about one axis add up.
 *
 * <p>How real birds move (the research the owner asked for: docs/handoff/next-ai-3.8.1.md section 49): on the ground the wing is folded in
 * a Z (the humerus back along the flank, the forearm forward over it, the hand back again, the elbow and wrist flexed together), its upper
 * side out, the primaries' tips crossing over the rump (birdfact.com bird-wing-anatomy; sicb.org/?p=12414; PMC6810231). Large birds beat
 * slowly and flap-glide, a few strong beats then a glide with the wings held out (arxiv 2412.00231: a golden eagle ~2.5 Hz; Philippine
 * eagle: two beats, then a glide); the downstroke with the wing spread, the upstroke with the wrist flexed and the hand drawn in. Landing:
 * a glide in, a pitch up, then a deep stall, spread-eagled, the tail pressed down, the legs swung forward before touchdown (Carruthers et
 * al. 2007, J Exp Biol 210:4136). The legs are tucked back under the tail in cruising flight, lowered to slow, thrown forward to land or
 * strike (Jenkins 1976; the toe-locking tendons of the grip).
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

    /** Blocks a model unit (the owner: "10 blocks tall", then "the monster is way too small"): its crown about 10 blocks up standing. */
    public static final float SCALE = 1.8F;

    /** The parts' kinds (the bake's): the body, fire (alive), the black ribbon (rigid: its arch is always its arch), the mane's hair. */
    public static final int BODY = 0;
    public static final int FIRE = 2;
    public static final int RIBBON = 3;
    public static final int HAIR = 4;

    // ------------------------------------------------------------------------------------------------------------------ the change

    /**
     * The change (the owner: "Z - Transforms (DIsturbing progressive transformation)"; then, of the creature growing out of the human:
     * "it's just growing out of me. Instead of like the player progressively transforming"): the human's own body transforms. First the
     * human convulses (the clip itsu_form) and swells in jolts ({@link #humanScale}: to {@link #HUMAN_BIG} its height); at {@link #SWAP}
     * that swollen body IS the Itsumade, the same height ({@link #SWAP_SIZE}), upright as the human stood, its arms thrown wide now its
     * wings spread wide ({@link Motion#spread}); from there it keeps swelling in jolts to its own size while its body bends over into the
     * bird's, the neck stretching, the tail unrolling joint by joint, the talons coming, the black ribbon snapping alight, the fire
     * catching last; the jaw thrown open in a scream, the wings folded at the end. Going back: the fire out, the ribbon gone, the whole
     * shrinking in lurches, its body straightening upright, until at {@link #UNSWAP} it is the swollen human again.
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

    // ------------------------------------------------------------------------------------------------------------------ the shape

    /** The rig's bones found once, their rest places and directions, each part's kind and each flame vertex's reach and phase. */
    public static final class Shape {
        public final int root;
        public final int spine;
        public final int chest;
        public final int[] neck;
        public final int head;
        public final int jaw;
        /** The black ribbon's root bone ("Aura"). */
        public final int halo;
        public final int[] tail;
        public final int flameBase;
        public final int flameTip;
        /**
         * 4.3.4: each tail joint's fiery fin side at rest (unit, across its segment: the mean way out to the dorsal flicks it carries),
         * turned up whenever the tail is laid by the game (the owner: the fiery mane down the middle of the tail's back).
         */
        float[][] fin;
        /** [side][Shoulder, Upper, Elbow, Forearm, Wrist, Palm, Finger, Tip]: side 0 ".L" (+X), 1 ".R". */
        public final int[][] wing;
        /** [side][Camber.01 .. 08]. */
        public final int[][] camber;
        /** [side][Thigh, Shank, Foot]. */
        public final int[][] leg;
        /** [side][Inner, Middle, Outer, Hallux][01, 02, 03, Claw]. */
        public final int[][][] toes;
        /**
         * After 4.8.2 (the owner chose "Remake mane and flames"): the file's fire and its arch's pieces are no longer drawn
         * ({@link #hiddenPart}); itsumade/ItsuFlames draws the fire in their places: the arch through {@link #archBones} (one end over
         * the top to the other), a tongue at each of the file's flame pieces ({@link #fireBone}: where it grew from, {@link
         * #fireRoot}, and its farthest point, {@link #fireTip}, at rest, carried by the bone; {@link #fireHot} the tail's tip).
         */
        public final boolean[] hiddenPart;
        public final int[] archBones;
        public final int[] fireBone;
        public final float[][] fireRoot;
        public final float[][] fireTip;
        public final boolean[] fireHot;
        /** After 4.8.2: the neck's last joints, toward the head (Neck.08 to Neck.11): neckEase shares the head's turn along them. */
        public final int[] neckEnd;
        /** After 4.8.2: whether the locks are the remade mane's (tools/itsumade_mane.py). */
        public final boolean remadeMane;
        /** The mane's six roots on the head, and its locks (each its three bones, root first). */
        public final int[] mane;
        /** The owner's sculpted mane's pieces' pivots (empty for the old model). */
        public final int[] sculpted;
        public final int[][] locks;
        /** 4.3.6: each lock's tip at rest from its last joint (model axes: the farthest point of what that joint carries). */
        float[][] lockTip;
        /**
         * 4.3.6: for each lock's three joints, points of what each carries at rest from the joint (model axes): its farthest, its
         * lowest, its frontmost, rearmost and either side's, and the next joint: the mane's lowest points whatever way it is turned.
         */
        float[][][][] lockPoints;
        /** The sculpted mane's pieces' extreme points (rest, from each pivot): kept over the ground as the locks' are (maneClear). */
        float[][][] sculptPoints;
        /** Each bone's rest place (model space), 3 a bone. */
        public final float[] rest;
        public final int[] parent;
        /** Each part's kind; for a fire part each vertex's reach (0 at its root, 1 at its tips) and phase (0 to 1). */
        public final int[] kind;
        public final float[][] reach;
        public final float[][] phase;
        /** The lowest point of its toes at rest (model y). */
        public final float feet;
        /** How far the black ribbon's arch reaches below its root bone (units, its lowest point's height less the root's). */
        final float ribbonLow;
        /** The wing's rest lift off level, each side (degrees about the body's back axis), undone in every pose. */
        final float[] level = new float[2];
        /** The front toes' headings at rest turned so their fan points ahead (x, z unit), each side, each toe; the hallux back. */
        final float[][][] heading = new float[2][4][];
        /**
         * 4.3.4 (the owner's Blockbench Itsumade: every feather its own chain of bones): each feather chain's root ("Flight.NN.01.L",
         * "Celadon...", "Saffron...", "DorsalGold...", "DorsalMint...", "Shoulder.NN.01.L"), its side (0 ".L", 1 ".R"), the arm bone it
         * hangs from (its index in {@link #wing}, -1 none), its family ({@link #REMEX}, {@link #GREATER}, {@link #MEDIAN},
         * {@link #DORSAL}, {@link #SCAPULAR}), its number in its family (1 the nearest the body), its bones (root first), its rest way
         * (its root to its tip, unit) and its upper side at rest (unit, across its way).
         */
        public int[] chainRoot = new int[0];
        int[] chainSide;
        int[] chainArm;
        int[] chainFamily;
        int[] chainNumber;
        /** Its column (the number in its name: a remex and the coverts over it share one, and their root). */
        int[] chainColumn;
        int[][] chainBones;
        float[][] chainWay;
        float[][] chainUp;
        /** The most a family's chains are numbered, each side. */
        final int[] familyMost = new int[5];
        /** 4.3.4: each bone's group ({@link #GR_BODY} ...). */
        public byte[] group;
        /** 4.3.4: the owner's own clips (null where the file has none). */
        public Take flight;
        public Take carry;
        public Take glide;
        public Take fast;
        public Take grab;
        public Take spread;
        public Take fire;
        public Take beak;
        /** 4.3.4: the clips' mix this pose (each bone's turn and place), worked out once a pose. */
        final float[] mixQ;
        final float[] mixT;
        /** 4.3.4: the jaw's turn at its widest (the owner's beak_open_close at its widest moment). */
        float[] jawWide = {0, 0, 0, 1};
        /**
         * 4.3.6: the mouth's middle at rest, on the upper rows of teeth (carried by the head) and on the lower (carried by the jaw):
         * between the port and the starboard rows, {@link #MOUTH_ALONG} of the way out along them (the old model's MOUTH_IN put the
         * charge's ball up by the new head's port-side upper beak).
         */
        float[] mouthUp = MOUTH_IN.clone();
        float[] mouthLow = MOUTH_IN.clone();
        /**
         * 4.0.5: each feather part's fold (null for the rest): {side, row (its camber, 0 to 7), its root vertex (nearest the arm)} and
         * its rest way (root to tip, unit).
         */
        final int[][] feather;
        final float[][] featherDir;
        final float[] thighLen = new float[2];
        final float[] shankLen = new float[2];

        public Shape(DragonModel m) {
            this.root = m.bone("Body.Root");
            this.spine = m.bone("Spine.01");
            this.chest = m.bone("Chest");
            this.neck = new int[11];
            for (int i = 0; i < 11; i++) {
                this.neck[i] = m.bone(String.format("Neck.%02d", i + 1));
            }
            this.head = m.bone("Head");
            this.jaw = m.bone("Jaw");
            this.halo = m.bone("Aura");
            int n = 0;
            while (m.bone(String.format("Tail.%02d", n + 1)) >= 0) {
                n++;
            }
            this.tail = new int[n];
            for (int i = 0; i < n; i++) {
                this.tail[i] = m.bone(String.format("Tail.%02d", i + 1));
            }
            this.flameBase = m.bone("Tail.Flame.base");
            this.flameTip = m.bone("Tail.Flame.tip");
            String[] sides = {"L", "R"};
            String[] arm = {"Shoulder", "Upper", "Elbow", "Forearm", "Wrist", "Palm", "Finger", "Tip"};
            String[] toe = {"Inner", "Middle", "Outer", "Hallux"};
            String[] seg = {"01", "02", "03", "Claw"};
            this.wing = new int[2][8];
            this.camber = new int[2][8];
            this.leg = new int[2][3];
            this.toes = new int[2][4][4];
            for (int s = 0; s < 2; s++) {
                for (int k = 0; k < 8; k++) {
                    this.wing[s][k] = m.bone("Wing." + arm[k] + "." + sides[s]);
                    this.camber[s][k] = m.bone(String.format("Wing.Camber.%02d.%s", k + 1, sides[s]));
                }
                this.leg[s] = new int[] {m.bone("Thigh." + sides[s]), m.bone("Shank." + sides[s]), m.bone("Foot." + sides[s])};
                for (int c = 0; c < 4; c++) {
                    for (int k = 0; k < 4; k++) {
                        this.toes[s][c][k] = m.bone(toe[c] + "." + seg[k] + "." + sides[s]);
                    }
                }
            }
            this.parent = m.parent;
            this.mixQ = new float[m.bones() * 4];
            this.mixT = new float[m.bones() * 3];
            this.rest = new float[m.bones() * 3];
            for (int b = 0; b < m.bones(); b++) {
                this.rest[b * 3] = -m.inverseBind[b * 12 + 3];
                this.rest[b * 3 + 1] = -m.inverseBind[b * 12 + 7];
                this.rest[b * 3 + 2] = -m.inverseBind[b * 12 + 11];
            }
            // the mane: the head's "Mane.Sway" roots and the three-bone locks under them
            java.util.List<Integer> roots = new java.util.ArrayList<>();
            java.util.List<int[]> chains = new java.util.ArrayList<>();
            for (int b = 0; b < m.bones(); b++) {
                if (m.names[b].startsWith("Mane.Sway")) {
                    roots.add(b);
                }
            }
            // after 4.8.2: the remade mane's locks (tools/itsumade_mane.py: "Lock.Hair.*") when the model has them, alone (the file's
            // old lock bones are left with nothing on them)
            boolean remade = false;
            for (int b = 0; b < m.bones() && !remade; b++) {
                remade = m.names[b].startsWith("Lock.Hair.");
            }
            for (int b = 0; b < m.bones(); b++) {
                String name = m.names[b];
                if (name.startsWith(remade ? "Lock.Hair." : "Lock.") && name.endsWith(".01")) {
                    String stem = name.substring(0, name.length() - 3);
                    chains.add(new int[] {b, m.bone(stem + ".02"), m.bone(stem + ".03")});
                }
            }
            this.mane = roots.stream().mapToInt(Integer::intValue).toArray();
            // after 4.8.2: the owner's own sculpted mane ("Updated mane model for the head"), each lock and undercoat piece on its own
            // pivot on the head (tools/itsumade_bb_bake.py): swayed and blown back about it (hair)
            java.util.List<Integer> sculpted = new java.util.ArrayList<>();
            for (int b = 0; b < m.bones(); b++) {
                if (m.names[b].startsWith("Sculpted mane")) {
                    sculpted.add(b);
                }
            }
            this.sculpted = sculpted.stream().mapToInt(Integer::intValue).toArray();
            this.locks = chains.toArray(new int[0][]);
            this.remadeMane = remade;
            java.util.List<Integer> ends = new java.util.ArrayList<>();
            for (String end : new String[] {"Neck.08", "Neck.09", "Neck.10", "Neck.11"}) {
                int b = m.bone(end);
                if (b >= 0) {
                    ends.add(b);
                }
            }
            this.neckEnd = ends.stream().mapToInt(Integer::intValue).toArray();
            // after 4.8.2: the remade fire's places (the file's flame pieces, no longer drawn)
            this.hiddenPart = new boolean[m.parts.length];
            java.util.List<Integer> fBone = new java.util.ArrayList<>();
            java.util.List<float[]> fRoot = new java.util.ArrayList<>();
            java.util.List<float[]> fTip = new java.util.ArrayList<>();
            java.util.List<Boolean> fHot = new java.util.ArrayList<>();
            for (int i = 0; i < m.parts.length; i++) {
                DragonModel.Part part = m.parts[i];
                String pn = part.name;
                int pk = part.kind;
                boolean archPiece = pk == RIBBON && (pn.startsWith("Black cloud") || pn.startsWith("Cloud mantle"));
                this.hiddenPart[i] = archPiece || pk == FIRE;
                if (pk != FIRE || pn.startsWith("Continuous flame-edged") || pn.contains("continuous base") || part.vertices() == 0) {
                    continue;
                }
                int fb = part.bone16 != null ? part.bone16[0] : part.bone[0];
                float bx = -m.inverseBind[fb * 12 + 3];
                float by = -m.inverseBind[fb * 12 + 7];
                float bz = -m.inverseBind[fb * 12 + 11];
                int near = 0;
                float nearD = Float.MAX_VALUE;
                for (int v = 0; v < part.vertices(); v++) {
                    float dx = part.pos[v * 3] - bx;
                    float dy = part.pos[v * 3 + 1] - by;
                    float dz = part.pos[v * 3 + 2] - bz;
                    float d = dx * dx + dy * dy + dz * dz;
                    if (d < nearD) {
                        nearD = d;
                        near = v;
                    }
                }
                int far = near;
                float farD = -1.0F;
                for (int v = 0; v < part.vertices(); v++) {
                    float dx = part.pos[v * 3] - part.pos[near * 3];
                    float dy = part.pos[v * 3 + 1] - part.pos[near * 3 + 1];
                    float dz = part.pos[v * 3 + 2] - part.pos[near * 3 + 2];
                    float d = dx * dx + dy * dy + dz * dz;
                    if (d > farD) {
                        farD = d;
                        far = v;
                    }
                }
                fBone.add(fb);
                fRoot.add(new float[] {part.pos[near * 3], part.pos[near * 3 + 1], part.pos[near * 3 + 2]});
                fTip.add(new float[] {part.pos[far * 3], part.pos[far * 3 + 1], part.pos[far * 3 + 2]});
                fHot.add(pn.startsWith("Terminal fire"));
            }
            this.fireBone = fBone.stream().mapToInt(Integer::intValue).toArray();
            this.fireRoot = fRoot.toArray(new float[0][]);
            this.fireTip = fTip.toArray(new float[0][]);
            this.fireHot = new boolean[fHot.size()];
            for (int i = 0; i < this.fireHot.length; i++) {
                this.fireHot[i] = fHot.get(i);
            }
            java.util.List<Integer> arch = new java.util.ArrayList<>();
            for (String an : new String[] {"Aura.R.05", "Aura.R.04", "Aura.R.03", "Aura.R.02", "Aura.L.01", "Aura.L.02", "Aura.L.03",
                "Aura.L.04", "Aura.L.05"}) {
                int b = m.bone(an);
                if (b >= 0) {
                    arch.add(b);
                }
            }
            this.archBones = arch.stream().mapToInt(Integer::intValue).toArray();
            for (int s = 0; s < 2; s++) {
                float sgn = s == 0 ? 1.0F : -1.0F;
                int[] w = this.wing[s];
                // the rest wing raised off level (toward the head) in the body's frontal plane: undone about the back axis
                float dx = rx(w[7]) - rx(w[0]);
                float dy = ry(w[7]) - ry(w[0]);
                this.level[s] = -(float) Math.toDegrees(Math.atan2(dy, Math.abs(dx)));
                int[] l = this.leg[s];
                this.thighLen[s] = dist(l[0], l[1]);
                this.shankLen[s] = dist(l[1], l[2]);
                // the front toes' fan turned so its middle points ahead, a little out; the hallux straight back, a little in
                float[][] raw = new float[3][];
                float mx = 0.0F;
                float mz = 0.0F;
                for (int c = 0; c < 3; c++) {
                    int[] t = this.toes[s][c];
                    float hx = rx(t[3]) - rx(t[0]);
                    float hz = rz(t[3]) - rz(t[0]);
                    float hl = (float) Math.sqrt(hx * hx + hz * hz);
                    raw[c] = new float[] {hx / hl, hz / hl};
                    mx += hx / hl;
                    mz += hz / hl;
                }
                float fan = (float) Math.atan2(mx, -mz);
                float want = sgn * (float) Math.toRadians(TOE_OUT);
                float turn = want - fan;
                for (int c = 0; c < 3; c++) {
                    float a = (float) Math.atan2(raw[c][0], -raw[c][1]) + turn;
                    // spread the fan a little wider than the rest's (a raptor's toes splayed on the ground)
                    float spread = (a - want) * TOE_FAN;
                    a = want + spread;
                    this.heading[s][c] = new float[] {(float) Math.sin(a), -(float) Math.cos(a)};
                }
                float back = -sgn * (float) Math.toRadians(8.0);
                this.heading[s][3] = new float[] {(float) Math.sin(back), (float) Math.cos(back)};
            }
            this.feather = new int[m.parts.length][];
            this.featherDir = new float[m.parts.length][];
            chains(m);
            this.kind = new int[m.parts.length];
            this.reach = new float[m.parts.length][];
            this.phase = new float[m.parts.length][];
            float low = Float.MAX_VALUE;
            for (int i = 0; i < m.parts.length; i++) {
                DragonModel.Part part = m.parts[i];
                this.kind[i] = part.kind;
                // 4.0.9 (the owner: "the black flame ribbon has to ACTUALLY look like flames"; "I meant animate the ribbon not change
                // it"; "give it the same fire animation as the mane etc"): the black ribbon's fire (its mantle, its horns, its wisps and
                // its curls) alive as the mane's flames are; its cream cloud collar is cloud, not fire
                if (part.kind == FIRE || part.kind == RIBBON && !part.name.startsWith("Cloud collar") && !part.name.startsWith("Black cloud")) {
                    flame(m, part, i);
                }
                if (part.name.contains("digit") || part.name.contains("talon") || part.name.contains("hallux")) {
                    for (int v = 0; v < part.vertices(); v++) {
                        low = Math.min(low, part.pos[v * 3 + 1]);
                    }
                }
            }
            this.feet = low == Float.MAX_VALUE ? 2.7F : low;
            // 4.3.4: the tail's fin side, joint by joint (the flicks each joint carries; a joint with none: the one before's)
            this.fin = new float[this.tail.length][];
            float[] lastFin = {0.0F, 0.0F, -1.0F};
            for (int i = 0; i < this.tail.length; i++) {
                int b = this.tail[i];
                int next = i + 1 < this.tail.length ? this.tail[i + 1] : this.flameBase;
                float[] d = next >= 0 ? dir(b, next) : new float[] {0.0F, -1.0F, 0.0F};
                float sx = 0.0F;
                float sy = 0.0F;
                float sz = 0.0F;
                for (int c = 0; c < m.bones(); c++) {
                    if (m.parent[c] == b && m.names[c].startsWith("Dorsal flick")) {
                        float ox = rx(c) - rx(b);
                        float oy = ry(c) - ry(b);
                        float oz = rz(c) - rz(b);
                        float along = ox * d[0] + oy * d[1] + oz * d[2];
                        sx += ox - d[0] * along;
                        sy += oy - d[1] * along;
                        sz += oz - d[2] * along;
                    }
                }
                if (sx * sx + sy * sy + sz * sz > 1.0E-8F) {
                    lastFin = norm(sx, sy, sz);
                }
                this.fin[i] = lastFin;
            }
            // the last joint carries the end's flame burst (its lobes reach 2 to 3 units): its side up is the flame's own (a torch)
            int last = this.tail.length - 1;
            if (last >= 0 && this.flameBase >= 0 && this.flameTip >= 0) {
                int b = this.tail[last];
                float[] d = dir(b, this.flameBase);
                float[] f = dir(this.flameBase, this.flameTip);
                float along = f[0] * d[0] + f[1] * d[1] + f[2] * d[2];
                this.fin[last] = norm(f[0] - d[0] * along, f[1] - d[1] * along, f[2] - d[2] * along);
            }
            // 4.3.4: the bones' groups and the owner's clips
            this.group = new byte[m.bones()];
            for (int b = 0; b < m.bones(); b++) {
                this.group[b] = groupOf(m.names[b]);
            }
            this.flight = Take.of(m, "flight");
            this.carry = Take.of(m, "carry_flight");
            this.glide = Take.of(m, "glide");
            this.fast = Take.of(m, "fast_forward_flight");
            this.grab = Take.of(m, "aerial_talon_grab");
            this.spread = Take.of(m, "spread_wings");
            this.fire = Take.of(m, "ribbon_fire");
            this.beak = Take.of(m, "beak_open_close");
            // 4.3.6: each mane lock's tip from its last joint
            this.lockTip = new float[this.locks.length][];
            java.util.Map<Integer, Integer> lastOf = new java.util.HashMap<>();
            for (int k = 0; k < this.locks.length; k++) {
                lastOf.put(this.locks[k][2], k);
                this.lockTip[k] = new float[3];
            }
            this.lockPoints = new float[this.locks.length][3][][];
            java.util.Map<Integer, int[]> jointOf = new java.util.HashMap<>();
            for (int k = 0; k < this.locks.length; k++) {
                for (int j = 0; j < 3; j++) {
                    jointOf.put(this.locks[k][j], new int[] {k, j});
                }
            }
            // per joint: its farthest point and its extremes along the axes and the diagonals (and their measure)
            float[][][] lockBest = new float[this.locks.length * 3][15][];
            float[][] lockScore = new float[this.locks.length * 3][15];
            for (float[] row : lockScore) {
                java.util.Arrays.fill(row, -Float.MAX_VALUE);
            }
            for (DragonModel.Part part : m.parts) {
                if (part.bone16 == null) {
                    continue;
                }
                for (int v = 0; v < part.vertices(); v++) {
                    int[] kj = jointOf.get(part.bone16[v * 4] & 0xFFFF);
                    if (kj == null) {
                        continue;
                    }
                    int b = this.locks[kj[0]][kj[1]];
                    float[] o = {part.pos[v * 3] - rx(b), part.pos[v * 3 + 1] - ry(b), part.pos[v * 3 + 2] - rz(b)};
                    float[] sc = {o[0] * o[0] + o[1] * o[1] + o[2] * o[2], -o[1], o[1], -o[2], o[2], -o[0], o[0],
                        o[0] + o[1] + o[2], o[0] + o[1] - o[2], o[0] - o[1] + o[2], o[0] - o[1] - o[2], -o[0] + o[1] + o[2],
                        -o[0] + o[1] - o[2], -o[0] - o[1] + o[2], -o[0] - o[1] - o[2]};
                    int row = kj[0] * 3 + kj[1];
                    for (int c = 0; c < 15; c++) {
                        if (sc[c] > lockScore[row][c]) {
                            lockScore[row][c] = sc[c];
                            lockBest[row][c] = o;
                        }
                    }
                }
            }
            for (int k = 0; k < this.locks.length; k++) {
                for (int j = 0; j < 3; j++) {
                    java.util.List<float[]> pts = new java.util.ArrayList<>();
                    for (float[] o : lockBest[k * 3 + j]) {
                        if (o != null) {
                            pts.add(o);
                        }
                    }
                    if (j < 2) {
                        int b = this.locks[k][j];
                        int c = this.locks[k][j + 1];
                        pts.add(new float[] {rx(c) - rx(b), ry(c) - ry(b), rz(c) - rz(b)});
                    }
                    this.lockPoints[k][j] = pts.toArray(new float[0][]);
                }
            }
            // the sculpted mane's pieces: each one's extreme points from its pivot, as the locks' joints'
            this.sculptPoints = new float[this.sculpted.length][][];
            java.util.Map<Integer, Integer> pieceOf = new java.util.HashMap<>();
            for (int k = 0; k < this.sculpted.length; k++) {
                pieceOf.put(this.sculpted[k], k);
            }
            float[][][] pieceBest = new float[this.sculpted.length][15][];
            float[][] pieceScore = new float[this.sculpted.length][15];
            for (float[] row : pieceScore) {
                java.util.Arrays.fill(row, -Float.MAX_VALUE);
            }
            for (DragonModel.Part part : m.parts) {
                if (part.bone16 == null || pieceOf.isEmpty()) {
                    continue;
                }
                for (int v = 0; v < part.vertices(); v++) {
                    Integer k = pieceOf.get(part.bone16[v * 4] & 0xFFFF);
                    if (k == null) {
                        continue;
                    }
                    int b = this.sculpted[k];
                    float[] o = {part.pos[v * 3] - rx(b), part.pos[v * 3 + 1] - ry(b), part.pos[v * 3 + 2] - rz(b)};
                    float[] sc = {o[0] * o[0] + o[1] * o[1] + o[2] * o[2], -o[1], o[1], -o[2], o[2], -o[0], o[0],
                        o[0] + o[1] + o[2], o[0] + o[1] - o[2], o[0] - o[1] + o[2], o[0] - o[1] - o[2], -o[0] + o[1] + o[2],
                        -o[0] + o[1] - o[2], -o[0] - o[1] + o[2], -o[0] - o[1] - o[2]};
                    for (int c = 0; c < 15; c++) {
                        if (sc[c] > pieceScore[k][c]) {
                            pieceScore[k][c] = sc[c];
                            pieceBest[k][c] = o;
                        }
                    }
                }
            }
            for (int k = 0; k < this.sculpted.length; k++) {
                java.util.List<float[]> pts = new java.util.ArrayList<>();
                for (float[] o : pieceBest[k]) {
                    if (o != null) {
                        pts.add(o);
                    }
                }
                this.sculptPoints[k] = pts.toArray(new float[0][]);
            }
            float[] far = new float[this.locks.length];
            for (DragonModel.Part part : m.parts) {
                if (part.bone16 == null) {
                    continue;
                }
                for (int v = 0; v < part.vertices(); v++) {
                    Integer k = lastOf.get(part.bone16[v * 4] & 0xFFFF);
                    if (k == null) {
                        continue;
                    }
                    int b = this.locks[k][2];
                    float dx = part.pos[v * 3] - rx(b);
                    float dy = part.pos[v * 3 + 1] - ry(b);
                    float dz = part.pos[v * 3 + 2] - rz(b);
                    float d = dx * dx + dy * dy + dz * dz;
                    if (d > far[k]) {
                        far[k] = d;
                        this.lockTip[k] = new float[] {dx, dy, dz};
                    }
                }
            }
            float[] up = teeth(m, "Upper tooth");
            float[] down = teeth(m, "Lower tooth");
            if (up != null && down != null) {
                this.mouthUp = up;
                this.mouthLow = down;
            }
            if (this.beak != null && this.jaw >= 0) {
                // the widest the owner's beak opens (its clip's widest moment: the jaw turned furthest from shut)
                float best = -1.0F;
                float[] q = new float[4];
                for (int f = 0; f < this.beak.clip.frames; f++) {
                    if (this.beak.turn(this.jaw, f / this.beak.clip.fps, false, q) && 1.0F - Math.abs(q[3]) > best) {
                        best = 1.0F - Math.abs(q[3]);
                        this.jawWide = q.clone();
                    }
                }
            }
            float ribbon = Float.MAX_VALUE;
            for (DragonModel.Part part : m.parts) {
                if (part.kind == RIBBON && part.name.startsWith("Black cloud")) {
                    for (int v = 0; v < part.vertices(); v++) {
                        ribbon = Math.min(ribbon, part.pos[v * 3 + 1]);
                    }
                }
            }
            this.ribbonLow = ribbon == Float.MAX_VALUE || this.halo < 0 ? 0.0F : ribbon - ry(this.halo);
            // 4.1.2: the arch's middle across and front to back (its mantle's extent; relative to its bone at rest), and the cream
            // cloud collar's parts (left where they are: ItsuForm.fit)
            float lo = Float.MAX_VALUE;
            float hi = -Float.MAX_VALUE;
            float zlo = Float.MAX_VALUE;
            float zhi = -Float.MAX_VALUE;
            this.collar = new boolean[m.parts.length];
            for (int i = 0; i < m.parts.length; i++) {
                DragonModel.Part part = m.parts[i];
                this.collar[i] = part.kind == RIBBON && part.name.startsWith("Cloud collar");
                if (part.kind == RIBBON && part.name.startsWith("Black cloud")) {
                    for (int v = 0; v < part.vertices(); v++) {
                        lo = Math.min(lo, part.pos[v * 3]);
                        hi = Math.max(hi, part.pos[v * 3]);
                        zlo = Math.min(zlo, part.pos[v * 3 + 2]);
                        zhi = Math.max(zhi, part.pos[v * 3 + 2]);
                    }
                }
            }
            float top = -Float.MAX_VALUE;
            for (DragonModel.Part part : m.parts) {
                if (part.kind == RIBBON && part.name.startsWith("Black cloud")) {
                    for (int v = 0; v < part.vertices(); v++) {
                        top = Math.max(top, part.pos[v * 3 + 1]);
                    }
                }
            }
            this.ribbonTop = top == -Float.MAX_VALUE || this.halo < 0 ? 0.0F : top - ry(this.halo);
            this.ribbonMidX = lo == Float.MAX_VALUE || this.halo < 0 ? 0.0F : (lo + hi) * 0.5F - rx(this.halo);
            this.ribbonMidZ = zlo == Float.MAX_VALUE || this.halo < 0 ? 0.0F : (zlo + zhi) * 0.5F - rz(this.halo);
            // 4.3.4: the owner's new ribbon is no tube of rings (the old bake kept its mantle so): its arch is held by its bones
            int mantle = -1;
            this.mantle = mantle;
        }

        /**
         * 4.0.9: the black ribbon's arch (its mantle: rings of {@link #MANTLE_RING} round its line, one after another, as the bake keeps
         * the owner's tube), -1 if none: its surface burns round its line, its line never moves.
         */
        public final int mantle;
        /** 4.1.2: the ribbon arch's middle across and front to back (relative to its bone at rest); the cream cloud collar's parts. */
        public final float ribbonMidX;
        public final float ribbonMidZ;
        public final float ribbonTop;
        /** 4.1.3: how high its chest stands over its feet (ItsuForm.chestHeight, measured once on first use). */
        float standHeight = Float.NaN;
        boolean measuring;
        /** 4.1.5: the ground under it in the last pose (ItsuForm.floor), for the ribbon's fit after skinning (the same draw). */
        float floorNow = -1000.0F;
        public final boolean[] collar;

        /**
         * 4.3.4: the feather chains (the owner's file: every remex and covert its own chain of bones, ".01" its root on an arm bone): each
         * chain's bones, its side, its arm bone, its family and number, and its rest way and upper side from the vertices it carries (its
         * root to its farthest point; the side its flat faces turn up toward at rest).
         */
        void chains(DragonModel m) {
            String[] families = {"Flight.", "Celadon.", "Saffron.", "DorsalGold.", "DorsalMint.", "Shoulder."};
            int[] code = {REMEX, GREATER, MEDIAN, DORSAL, DORSAL, SCAPULAR};
            java.util.List<int[]> found = new java.util.ArrayList<>();
            for (int b = 0; b < m.bones(); b++) {
                String name = m.names[b];
                for (int f = 0; f < families.length; f++) {
                    if (!name.startsWith(families[f]) || !(name.endsWith(".01.L") || name.endsWith(".01.R"))) {
                        continue;
                    }
                    String mid = name.substring(families[f].length(), name.length() - 5);
                    int number;
                    try {
                        number = Integer.parseInt(mid);
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    // the gold and mint dorsal coverts are one family: the mint numbered after the gold
                    if (f == 4) {
                        number += 100;
                    }
                    found.add(new int[] {b, name.endsWith(".L") ? 0 : 1, code[f], number, Integer.parseInt(mid)});
                }
            }
            int n = found.size();
            this.chainRoot = new int[n];
            this.chainSide = new int[n];
            this.chainArm = new int[n];
            this.chainFamily = new int[n];
            this.chainNumber = new int[n];
            this.chainColumn = new int[n];
            this.chainBones = new int[n][];
            this.chainWay = new float[n][];
            this.chainUp = new float[n][];
            int[] chainOf = new int[m.bones()];
            java.util.Arrays.fill(chainOf, -1);
            for (int i = 0; i < n; i++) {
                int[] c = found.get(i);
                this.chainRoot[i] = c[0];
                this.chainSide[i] = c[1];
                this.chainFamily[i] = c[2];
                this.chainNumber[i] = c[3];
                this.chainColumn[i] = c[4];
                java.util.List<Integer> bones = new java.util.ArrayList<>();
                int b = c[0];
                while (b >= 0) {
                    bones.add(b);
                    chainOf[b] = i;
                    int next = -1;
                    for (int k = b + 1; k < m.bones(); k++) {
                        if (m.parent[k] == b) {
                            next = k;
                            break;
                        }
                    }
                    b = next;
                }
                this.chainBones[i] = bones.stream().mapToInt(Integer::intValue).toArray();
                int arm = -1;
                for (int k = 0; k < 8; k++) {
                    if (this.wing[c[1]][k] == m.parent[c[0]]) {
                        arm = k;
                    }
                }
                this.chainArm[i] = arm;
            }
            // the families renumbered 1.. by their order out from the body (the dorsal mint after the gold)
            for (int f = 0; f < 5; f++) {
                for (int s = 0; s < 2; s++) {
                    java.util.List<Integer> idx = new java.util.ArrayList<>();
                    for (int i = 0; i < n; i++) {
                        if (this.chainFamily[i] == f && this.chainSide[i] == s) {
                            idx.add(i);
                        }
                    }
                    idx.sort((x, y) -> Integer.compare(this.chainNumber[x], this.chainNumber[y]));
                    for (int k = 0; k < idx.size(); k++) {
                        this.chainNumber[idx.get(k)] = k + 1;
                    }
                    this.familyMost[f] = Math.max(this.familyMost[f], idx.size());
                }
            }
            // each chain's rest way and upper side from what it carries
            float[][] far = new float[n][4];
            float[][] up = new float[n][3];
            for (DragonModel.Part part : m.parts) {
                if (part.bone16 == null) {
                    continue;
                }
                int nv = part.vertices();
                for (int v = 0; v < nv; v++) {
                    int i = chainOf[part.bone16[v * 4] & 0xFFFF];
                    if (i < 0) {
                        continue;
                    }
                    int r = this.chainRoot[i];
                    float dx = part.pos[v * 3] - rx(r);
                    float dy = part.pos[v * 3 + 1] - ry(r);
                    float dz = part.pos[v * 3 + 2] - rz(r);
                    float d = dx * dx + dy * dy + dz * dz;
                    if (d > far[i][3]) {
                        far[i][0] = dx;
                        far[i][1] = dy;
                        far[i][2] = dz;
                        far[i][3] = d;
                    }
                    // the flat faces' upper side: at rest the wings are spread in the body's frontal plane, their upper (dorsal) side
                    // turned back (+Z: up in flight, out when folded)
                    float sg = part.nrm[v * 3 + 2] < 0.0F ? -1.0F : 1.0F;
                    up[i][0] += part.nrm[v * 3] * sg;
                    up[i][1] += part.nrm[v * 3 + 1] * sg;
                    up[i][2] += part.nrm[v * 3 + 2] * sg;
                }
            }
            for (int i = 0; i < n; i++) {
                int[] bones = this.chainBones[i];
                if (far[i][3] <= 0.0F) {
                    int last = bones[bones.length - 1];
                    far[i][0] = rx(last) - rx(bones[0]);
                    far[i][1] = ry(last) - ry(bones[0]);
                    far[i][2] = rz(last) - rz(bones[0]);
                }
                this.chainWay[i] = norm(far[i][0], far[i][1], far[i][2]);
                float[] w = this.chainWay[i];
                float[] u = up[i];
                float d = u[0] * w[0] + u[1] * w[1] + u[2] * w[2];
                float ux = u[0] - w[0] * d;
                float uy = u[1] - w[1] * d;
                float uz = u[2] - w[2] * d;
                if (ux * ux + uy * uy + uz * uz < 1.0E-8F) {
                    ux = 0.0F;
                    uy = 0.0F;
                    uz = 1.0F;
                }
                this.chainUp[i] = norm(ux, uy, uz);
            }
            // each wing's plane at rest (its remiges' mean upper side and mean way) and each chain's angle in it: its column's remex's
            this.chainAngle = new float[n];
            for (int s = 0; s < 2; s++) {
                float[] nu = new float[3];
                float[] wy = new float[3];
                for (int i = 0; i < n; i++) {
                    if (this.chainSide[i] == s && this.chainFamily[i] == REMEX) {
                        for (int k = 0; k < 3; k++) {
                            nu[k] += this.chainUp[i][k];
                            wy[k] += this.chainWay[i][k];
                        }
                    }
                }
                float[] nw = norm(nu[0], nu[1], nu[2] + 1.0E-6F);
                float d = wy[0] * nw[0] + wy[1] * nw[1] + wy[2] * nw[2];
                float[] e1 = norm(wy[0] - nw[0] * d, wy[1] - nw[1] * d, wy[2] - nw[2] * d);
                float[] e2 = {nw[1] * e1[2] - nw[2] * e1[1], nw[2] * e1[0] - nw[0] * e1[2], nw[0] * e1[1] - nw[1] * e1[0]};
                this.wingNormal[s] = nw;
                this.wingWay[s] = e1;
                for (int i = 0; i < n; i++) {
                    if (this.chainSide[i] != s) {
                        continue;
                    }
                    // the column's remex (the scapulars and any column without one: its own way)
                    float[] w = this.chainWay[i];
                    for (int j = 0; j < n; j++) {
                        if (this.chainSide[j] == s && this.chainFamily[j] == REMEX && this.chainColumn[j] == this.chainColumn[i]
                            && this.chainFamily[i] != SCAPULAR) {
                            w = this.chainWay[j];
                        }
                    }
                    this.chainAngle[i] = (float) Math.atan2(w[0] * e2[0] + w[1] * e2[1] + w[2] * e2[2], w[0] * e1[0] + w[1] * e1[1]
                        + w[2] * e1[2]);
                }
            }
        }

        /** 4.3.4: each chain's angle in its wing's plane (radians, off the remiges' mean way); each wing's plane: upper side, mean way. */
        float[] chainAngle;
        final float[][] wingNormal = new float[2][];
        final float[][] wingWay = new float[2][];

        /**
         * A fire part's reach and phase from its own shape (the bake keeps no code in its uvs now): each vertex's distance from the line
         * of the bone carrying it most (that bone to its child), 0 at the part's nearest and 1 at its farthest (a tongue's root to its
         * tip); the phase a hash of the part and its place, so neighbouring tongues flicker out of step.
         */
        void flame(DragonModel m, DragonModel.Part part, int index) {
            // 4.3.4: the owner's fire hangs on its own bones (each tongue, flick, lobe and wisp): a vertex's reach is its distance from
            // its bone's joint over the farthest of that bone's in the part (its root 0, its tip 1)
            int nv = part.vertices();
            float[] d = new float[nv];
            short[] wide = part.bone16;
            java.util.Map<Integer, Float> most = new java.util.HashMap<>();
            for (int v = 0; v < nv; v++) {
                int b = wide != null ? wide[v * 4] & 0xFFFF : part.bone[v * 4] & 0xFF;
                float qx = part.pos[v * 3] - rx(b);
                float qy = part.pos[v * 3 + 1] - ry(b);
                float qz = part.pos[v * 3 + 2] - rz(b);
                d[v] = (float) Math.sqrt(qx * qx + qy * qy + qz * qz);
                most.merge(b, d[v], Math::max);
            }
            float[] r = new float[nv];
            float[] ph = new float[nv];
            for (int v = 0; v < nv; v++) {
                int b = wide != null ? wide[v * 4] & 0xFFFF : part.bone[v * 4] & 0xFF;
                float far = most.get(b);
                r[v] = far < 1.0E-6F ? 0.0F : clamp(d[v] / far);
                float base = (hash(index * 7919 + b * 31) + 1.0F) * 0.5F;
                float wobble = 0.5F + 0.5F * (float) Math.sin(part.pos[v * 3] * 3.1 + part.pos[v * 3 + 1] * 2.3 + part.pos[v * 3 + 2] * 1.7);
                ph[v] = (base + 0.15F * wobble) % 1.0F;
            }
            this.reach[index] = r;
            this.phase[index] = ph;
        }

        static int childOf(DragonModel m, int b) {
            for (int c = b + 1; c < m.bones(); c++) {
                if (m.parent[c] == b) {
                    return c;
                }
            }
            return -1;
        }

        float dist(int a, int b) {
            float x = rx(b) - rx(a);
            float y = ry(b) - ry(a);
            float z = rz(b) - rz(a);
            return (float) Math.sqrt(x * x + y * y + z * z);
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

        /** A bone's rest direction toward another (unit, model space). */
        /**
         * 4.3.6: the middle of a set of teeth (parts named {@code rows}...) at {@link #MOUTH_ALONG} of their reach along the beak from the
         * jaw's hinge: the mean of the vertices about there (both rows: the middle between them); null if the model has none.
         */
        float[] teeth(DragonModel m, String rows) {
            int hinge = this.jaw >= 0 ? this.jaw : this.head;
            if (hinge < 0) {
                return null;
            }
            float most = 0.0F;
            for (DragonModel.Part part : m.parts) {
                if (part.name.startsWith(rows)) {
                    for (int v = 0; v < part.vertices(); v++) {
                        most = Math.max(most, along(part, v, hinge));
                    }
                }
            }
            if (most <= 0.0F) {
                return null;
            }
            float[] sum = new float[3];
            int n = 0;
            for (DragonModel.Part part : m.parts) {
                if (!part.name.startsWith(rows)) {
                    continue;
                }
                for (int v = 0; v < part.vertices(); v++) {
                    float a = along(part, v, hinge) / most;
                    if (Math.abs(a - MOUTH_ALONG) < 0.08F) {
                        sum[0] += part.pos[v * 3];
                        sum[1] += part.pos[v * 3 + 1];
                        sum[2] += part.pos[v * 3 + 2];
                        n++;
                    }
                }
            }
            return n == 0 ? null : new float[] {sum[0] / n, sum[1] / n, sum[2] / n};
        }

        float along(DragonModel.Part part, int v, int hinge) {
            return (part.pos[v * 3] - rx(hinge)) * BEAK[0] + (part.pos[v * 3 + 1] - ry(hinge)) * BEAK[1]
                + (part.pos[v * 3 + 2] - rz(hinge)) * BEAK[2];
        }

        /** 4.3.4: whether {@code ancestor} is {@code bone}'s ancestor. */
        boolean isAbove(int bone, int ancestor) {
            for (int b = this.parent[bone]; b >= 0; b = this.parent[b]) {
                if (b == ancestor) {
                    return true;
                }
            }
            return false;
        }

        float[] dir(int from, int to) {
            float x = rx(to) - rx(from);
            float y = ry(to) - ry(from);
            float z = rz(to) - rz(from);
            float l = (float) Math.sqrt(x * x + y * y + z * z);
            return l < 1.0E-6F ? new float[] {0, -1, 0} : new float[] {x / l, y / l, z / l};
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the motion

    /** How it moves now (each 0 to 1 unless said, eased by the caller). */
    public static final class Motion {
        /** Flying speed (0 hovering, 1 its fastest), gliding, diving. */
        public float speed;
        public float glide;
        public float dive;
        /** On the ground (0 in the air), walking (0 standing, 1 its pace), its stride's phase (radians, run on by the distance walked). */
        public float perch;
        public float walk;
        public float stride;
        /** Braking to land (the deep stall: wings spread and swept forward, tail pressed down, legs thrown ahead), the touchdown's give. */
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
        /**
         * 4.0.5: how fast its body turns (degrees a second, + right) and climbs (blocks a second, + up), for its tail and its mane to
         * swing after (the owner: "The tail also has no physics when flying ... instead of turning with the player"; "the hair ... is
         * stiff"); and their springs (stepped by {@link #step}).
         */
        public float turnRate;
        public float climb;
        public Springs springs = new Springs();
        /** 4.0.6: the beat's phase (in beats; -1: seconds x the rate), as the springs carry it on (Springs.beat). */
        public float beat = -1.0F;
        /**
         * 4.1.3: in the air, how far the ground is below where it stands (blocks: client/itsumade/ItsuFx, from the player's feet);
         * far when none is near. The tail hangs and trails down to it, never through it.
         */
        public float below = 1000.0F;
        /**
         * 4.1.4 (the owner: "I need a take off animation it's poor currently"): the take-off's run (-1 none, else 0 to 1 over
         * {@link #TAKEOFF_TICKS} from the moment it leaves the ground): a crouch with the wings raised high, a spring with a huge
         * downstroke, a second beat as the legs tuck, then flight.
         */
        public float takeoff = -1.0F;
        /**
         * 4.1.4 (the owner: "grab also needs an animation (M2)"): the talons' strike (-1 none, else 0 to 1 over {@link #GRAB_TICKS}): the
         * legs thrown forward and down with the talons opened wide, snapping shut, then drawn up (to carry, or tucked again).
         */
        public float grab = -1.0F;
        /** 4.3.4: how far the owner's clips lifted the body this pose (units; ItsuForm.pose sets it, heave reads it). */
        public float heaved;
    }

    /** 4.0.5: the tail's and the mane's swing, carried from one moment to the next (one per creature). */
    public static final class Springs {
        /** Each tail joint's swing to the side and up (degrees), lagging the one before it: the turn running down the tail. */
        final float[] tailYaw = new float[24];
        final float[] tailPitch = new float[24];
        /**
         * The owner (after 4.8.2: "the tail when flying keeps like freaking out and jittering non-stop"): the swing is carried on once a
         * game tick, the creature drawn every frame: each frame draws it between the last tick's ({@code tailYawO}, {@code tailPitchO})
         * and this one's by {@link #partial} (it stepped twenty times a second before, a shudder while it swung).
         */
        final float[] tailYawO = new float[24];
        final float[] tailPitchO = new float[24];
        public float partial = 1.0F;

        float yaw(int k) {
            return this.tailYawO[k] + (this.tailYaw[k] - this.tailYawO[k]) * this.partial;
        }

        float pitch(int k) {
            return this.tailPitchO[k] + (this.tailPitch[k] - this.tailPitchO[k]) * this.partial;
        }
        /** Each mane root's swing (degrees: about the head's across axis, about its fore-and-aft axis) and their speeds. */
        final float[] hairX = new float[8];
        final float[] hairZ = new float[8];
        final float[] hairVX = new float[8];
        final float[] hairVZ = new float[8];
        float lastTurn;
        float lastClimb;
        float lastSpeed;
        /** 4.0.6: the beat's phase (in beats) now and a tick ago, carried on at the rate of the moment. */
        public float beat;
        public float beatO;
        /**
         * 4.0.9 (the owner: "the neck of the bird still feels stiff"): the look (its turn and its pitch, degrees) as the neck's base
         * has caught up with it: the head leads, the neck follows after it. Unset (a pose without springs): the look itself.
         */
        float neckTurn;
        float neckLook;
        boolean neckOn;
    }

    // ------------------------------------------------------------------------------------------------------------------ 4.3.4: the clips

    /** 4.3.4: the feather families (Shape.chainFamily). */
    public static final int REMEX = 0;
    public static final int GREATER = 1;
    public static final int MEDIAN = 2;
    public static final int DORSAL = 3;
    public static final int SCAPULAR = 4;

    /** 4.3.4: the bones' groups (Shape.group): what moves them where. */
    public static final byte GR_BODY = 0;
    public static final byte GR_NECK = 1;
    public static final byte GR_WING = 2;
    public static final byte GR_LEG = 3;
    public static final byte GR_TAIL = 4;
    public static final byte GR_MANE = 5;
    public static final byte GR_FIRE = 6;
    public static final byte GR_RIBBON = 7;
    public static final byte GR_JAW = 8;

    /** 4.3.4: a bone's group by its name (the owner's file's names). */
    static byte groupOf(String name) {
        if (name.startsWith("Dorsal flick") || name.startsWith("Cloud mantle") || name.startsWith("Flame collar")
            || name.startsWith("Terminal fire")) {
            return GR_FIRE;
        }
        if (name.startsWith("Lock.") || name.startsWith("Mane.")) {
            return GR_MANE;
        }
        if (name.startsWith("Aura")) {
            return GR_RIBBON;
        }
        if (name.startsWith("Wing.") || name.startsWith("Flight.") || name.startsWith("Celadon.") || name.startsWith("Saffron.")
            || name.startsWith("DorsalGold.") || name.startsWith("DorsalMint.") || name.startsWith("Shoulder.")) {
            return GR_WING;
        }
        if (name.startsWith("Thigh.") || name.startsWith("Shank.") || name.startsWith("Foot.") || name.startsWith("Inner.")
            || name.startsWith("Middle.") || name.startsWith("Outer.") || name.startsWith("Hallux.")) {
            return GR_LEG;
        }
        if (name.startsWith("Tail.")) {
            return GR_TAIL;
        }
        if (name.startsWith("Neck.") || name.equals("Head")) {
            return GR_NECK;
        }
        if (name.equals("Jaw")) {
            return GR_JAW;
        }
        return GR_BODY;
    }

    /**
     * 4.3.4 (the owner: "use my animations"): one of the owner's own clips (tools/itsumade_bb_bake.py bakes their Blockbench animations
     * into the model), each bone's turn and place channels found once.
     */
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

        /** Where {@code sec} falls in it: the frame before and the share toward the next (looped or held at its ends). */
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

    /** 4.3.4: the clips mixed this pose: which, at what moment, how much (weights summing to 1, or all 0: none). */
    static final int T_FLIGHT = 0;
    static final int T_CARRY = 1;
    static final int T_GLIDE = 2;
    static final int T_FAST = 3;
    static final int T_GRAB = 4;
    static final int T_SPREAD = 5;
    static final int TAKES = 6;

    /**
     * 4.3.4: the mix of the owner's clips into Shape.mixQ / mixT (each bone's turn and place): the weighted sum of each clip's own (a clip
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

    /**
     * 4.3.4: a bone taken toward the clips' mix by {@code w}: replacing its own turn and place (1: wholly the clips'), or ({@code added})
     * the mix's turn put after its own (the clips' move on top of the game's) and its place moved by the mix's move from its rest.
     */
    static void apply(DragonModel m, Shape sh, DragonPose pose, int b, float w, boolean added) {
        if (w <= 0.0F) {
            return;
        }
        w = Math.min(1.0F, w);
        int o = b * 4;
        float[] mq = {sh.mixQ[o], sh.mixQ[o + 1], sh.mixQ[o + 2], sh.mixQ[o + 3]};
        float[] q = {pose.q[o], pose.q[o + 1], pose.q[o + 2], pose.q[o + 3]};
        float[] r = added ? qMul(q, nlerp(new float[] {0, 0, 0, 1}, mq, w)) : nlerp(q, mq, w);
        System.arraycopy(r, 0, pose.q, o, 4);
        for (int k = 0; k < 3; k++) {
            float mt = sh.mixT[b * 3 + k];
            if (added) {
                pose.t[b * 3 + k] += (mt - m.restT[b * 3 + k]) * w;
            } else {
                pose.t[b * 3 + k] += (mt - pose.t[b * 3 + k]) * w;
            }
        }
    }

    /** 4.3.4: every bone of a group taken toward the clips' mix (see {@link #apply}). */
    static void applyGroup(DragonModel m, Shape sh, DragonPose pose, byte group, float w, boolean added) {
        if (w <= 0.0F) {
            return;
        }
        for (int b = 0; b < m.bones(); b++) {
            if (sh.group[b] == group) {
                apply(m, sh, pose, b, w, added);
            }
        }
    }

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
     * 4.0.5: the tail's and the mane's swing carried on by {@code dt} seconds: the tail's first joint swings out against the turn and the
     * climb, each joint after follows the one before (so the swing runs down to its flame as a wave and settles back when the turning
     * stops); each mane root is a damped spring thrown by the turn's and the climb's changes and by the speed's (blown back).
     */
    public static void step(Motion mo, float dt) {
        Springs sp = mo.springs;
        dt = Math.max(0.0F, Math.min(0.1F, dt));
        // the beat carried on at its rate now (kept small: a whole flap-glide pattern taken off both ends together)
        sp.beatO = sp.beat;
        sp.beat += (BEAT_SLOW + (BEAT_FAST - BEAT_SLOW) * mo.speed) * dt;
        float period = FLAP_BEATS + GLIDE_BEATS;
        if (sp.beat > period * 64.0F) {
            sp.beat -= period * 64.0F;
            sp.beatO -= period * 64.0F;
        }
        float air = 1.0F - mo.perch;
        // 4.0.9: the neck's base after the head's look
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
        float dTurn = dt > 0.0F ? (mo.turnRate - sp.lastTurn) : 0.0F;
        float dClimb = dt > 0.0F ? (mo.climb - sp.lastClimb) : 0.0F;
        float dSpeed = dt > 0.0F ? (mo.speed - sp.lastSpeed) : 0.0F;
        sp.lastTurn = mo.turnRate;
        sp.lastClimb = mo.climb;
        sp.lastSpeed = mo.speed;
        for (int r = 0; r < sp.hairX.length; r++) {
            float kick = 1.0F;
            // the turn throws it out to the side (the turning's change), the climb's and the speed's changes back and forth
            float fz = -dTurn * HAIR_TURN * kick - mo.turnRate * 0.05F;
            float fx = (dClimb * HAIR_CLIMB + dSpeed * 120.0F) * kick;
            sp.hairVX[r] += (fx - HAIR_K * sp.hairX[r] * dt - HAIR_D * sp.hairVX[r] * dt);
            sp.hairVZ[r] += (fz - HAIR_K * sp.hairZ[r] * dt - HAIR_D * sp.hairVZ[r] * dt);
            sp.hairX[r] = clampf(sp.hairX[r] + sp.hairVX[r] * dt, -30.0F, 30.0F);
            sp.hairZ[r] = clampf(sp.hairZ[r] + sp.hairVZ[r] * dt, -30.0F, 30.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ timings

    /** Groups that grow out in the change (Motion.grown). */
    public static final int G_RIBBON = 0;
    public static final int G_WINGS = 1;
    public static final int G_TAIL = 2;
    public static final int G_NECK = 3;
    public static final int G_LEGS = 4;
    public static final int G_FIRE = 5;

    /**
     * The beat (the owner: "the wings are way too fast. He looks like a fucking mosquito"): beats a second hovering and at its fastest (a
     * great eagle ~2.5 Hz at a tenth of this size; this one slower still), the share of a beat the downstroke takes.
     */
    static final float BEAT_SLOW = 1.0F / 1.2F;
    static final float BEAT_FAST = 1.0F / 1.2F;
    static final float DOWN_PART = 0.55F;
    /** Flap-gliding when cruising: this many beats, then a glide as long as this many beats (whole: the beats come back at a stroke's top). */
    static final float FLAP_BEATS = 3.0F;
    static final float GLIDE_BEATS = 2.0F;
    /** How high the body heaves on each downstroke (units). */
    static final float HEAVE = 0.18F;
    /** Its body upright as the human's (the change, before it takes its own shape): the body's pitch (degrees). */
    static final float UPRIGHT = 0.0F;
    /** The body's pitch on the ground (degrees, forward: the owner: "ITS A BIRD LIKE MONSTER": leaning forward over its legs). */
    static float GROUND_PITCH = -64.0F;
    /** The body's pitch in the air: hovering, cruising, fast, diving, in the landing's deep stall (degrees). */
    static float PITCH_HOVER = -6.0F;
    static float PITCH_FLY = -38.0F;
    static float PITCH_FAST = 0.0F;
    static float PITCH_DIVE = -105.0F;
    static float PITCH_STALL = 2.0F;
    /** 4.3.4: carrying (the owner's carry_flight, upright) and gliding (their glide, upright: laid along its way). */
    static float PITCH_CARRY = -16.0F;
    static float PITCH_GLIDE = -78.0F;

    /**
     * The flap-glide: how much of the beat is beating now (1) or held out in a glide (0) at {@code seconds}, cruising {@code cruise} (0:
     * always beating, as hovering or climbing).
     */
    static float beating(float beat, float cruise) {
        if (cruise <= 0.0F) {
            return 1.0F;
        }
        float period = FLAP_BEATS + GLIDE_BEATS;
        float u = beat % period;
        if (u < 0.0F) {
            u += period;
        }
        // the glide sets in as the last downstroke ends (the wings held out level) and the beats come back from the top of a stroke
        float into = smooth((u - FLAP_BEATS + 0.1F) / 0.3F) * (1.0F - smooth((u - period + 0.2F) / 0.2F));
        return 1.0F - cruise * into;
    }

    /**
     * 4.0.6 (the owner: "Fly animation is completely busted, the wings flap uncontrollably fast"): the beat's phase now (in beats): the
     * creature's own, carried on tick by tick by {@link #step} ({@link Motion#beat}); with none (a preview, a test) seconds x the rate.
     * Seconds x a rate that eased with the speed, with seconds the game's whole running clock (thousands), jumped the wings to another
     * point of their beat at every small change of speed, every frame.
     */
    static float beatOf(Motion mo, float seconds) {
        return mo.beat >= 0.0F ? mo.beat : seconds * (BEAT_SLOW + (BEAT_FAST - BEAT_SLOW) * mo.speed);
    }

    /** The body's rise (units) on the beat now: up through the downstroke, settling through the recovery. */
    public static float heave(Motion mo, float seconds) {
        // 4.3.4: the owner's own rise and fall in their clips, as the last pose took it (Motion.heaved)
        return mo.heaved;
    }

    /** How hard it beats now (0 gliding or perched, 1 full beats). */
    static float flapping(Motion mo, float beat) {
        float cruise = smooth((mo.speed - 0.3F) / 0.25F) * (1.0F - mo.flare) * (1.0F - mo.dive);
        float beats = beating(beat, cruise) * (1.0F - mo.glide) * (1.0F - 0.85F * mo.dive);
        return Math.max(beats, mo.flare * 0.85F);
    }

    // ------------------------------------------------------------------------------------------------------------------ the pose

    /** Degrees the rest beak turns to face ahead (the file turns the head 58 degrees to its right). */
    static final float BEAK_TURN = 58.0F;
    /** The beak's rest way (unit, model space) and the mouth's rest place (model space): where its fire comes from. */
    static final float[] BEAK = norm(0.847F, 0.007F, -0.53F);
    static final float[] MOUTH = {3.05F, 7.47F, -2.25F};
    /** The jaw's hinge (unit, the head's frame) and how far it opens (degrees). */
    static final float[] JAW_AXIS = norm(0.53F, 0.0F, 0.85F);
    static float JAW_WIDE = -38.0F;
    /** How far the front toes' fan is turned out (degrees) and spread more than the rest's. */
    static final float TOE_OUT = 8.0F;
    static final float TOE_FAN = 1.15F;
    /** The ground under the feet standing (model y), the Foot joint's height over it, the most the legs reach. */
    static float GROUND = 2.1F;
    static final float FOOT_LIFT = 0.28F;
    static final float REACH = 0.97F;
    /** Walking: the part of a stride a foot is down, how far a foot travels either way (units), how high it lifts. */
    public static final float STANCE = 0.6F;
    /**
     * 4.1.5: half a step's length (units). The game walks it 7 blocks a stride (client/itsumade/ItsuFx.STRIDE), 4.2 of them while a foot
     * is planted (STANCE): planted, a foot must travel 4.2 blocks back = 2 STEP x SCALE, so 1.17 (at 0.75 the feet slid along the
     * ground and the steps looked tiny under the body).
     */
    public static final float STEP = 1.15F;
    static final float LIFT = 0.72F;

    /**
     * Poses the rig for {@code mo} at {@code seconds}: its body pitched as it stands, flies, dives or stalls to land; its neck free and
     * its head level, looking where the player looks; the wings beating as a great bird's (or folded in a Z on the ground); the legs on
     * the ground by their reach (tucked in flight, thrown forward to land, the talons closed to grip); the tail laid along the ground or
     * streaming behind and swinging after the turns; the mane hanging, blown and swinging; the black ribbon held as its arch.
     */
    public static void pose(DragonModel m, Shape sh, DragonPose pose, Motion mo, float seconds) {
        // 4.3.4: pouring the Yokai Beam it hovers whatever it was doing (the server starts the beam where a hovering beak is:
        // ItsuForm.mouthOffset; flying on at speed it drew the beak 3.4 blocks off it)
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

    static void posed(DragonModel m, Shape sh, DragonPose pose, Motion mo, float seconds) {
        pose.rest();
        float t = seconds;
        float air = 1.0F - mo.perch;
        float beat = beatOf(mo, t);
        float cyc = beat - (float) Math.floor(beat);
        float flap = air * flapping(mo, beat);
        // ---- 4.3.4: the owner's clips (their own flight, glide, fast flight, carry, talon strike and wings spread), mixed by the motion
        float[] w = new float[TAKES];
        float[] at = new float[TAKES];
        boolean[] loop = new boolean[TAKES];
        float gw = gustWeight(mo.gust);
        float tw = takeoffWeight(mo.takeoff);
        float strike = grabWeight(mo.grab);
        float glideW = Math.max(mo.glide, mo.dive);
        float fastW = (1.0F - glideW) * smooth((mo.speed - FAST_FROM) / FAST_OVER) * (1.0F - mo.flare);
        float carryW = (1.0F - glideW - fastW) * mo.grip;
        float flightW = Math.max(0.0F, 1.0F - glideW - fastW - carryW);
        // a move on top takes its share: the strike (the owner's talon grab), the gust and the take-off (beats of the owner's flight)
        float special = Math.max(gw, tw);
        float keep = (1.0F - strike) * (1.0F - special) * (1.0F - mo.spread);
        w[T_FLIGHT] = flightW * keep + special * (1.0F - strike) * (1.0F - mo.spread);
        w[T_CARRY] = carryW * keep;
        w[T_GLIDE] = glideW * keep;
        w[T_FAST] = fastW * keep;
        w[T_GRAB] = strike * (1.0F - mo.spread);
        w[T_SPREAD] = mo.spread;
        float flightAt = cyc * (sh.flight != null ? sh.flight.seconds : 1.2F);
        if (tw > 0.0F) {
            // the take-off: the wings raised to the top of the stroke in the crouch, then two quick great beats of the owner's flight
            float u = mo.takeoff;
            flightAt = u < TAKEOFF_CROUCH ? 0.0F : (u - TAKEOFF_CROUCH) / (1.0F - TAKEOFF_CROUCH) * 2.0F * (sh.flight != null
                ? sh.flight.seconds : 1.2F);
        }
        if (gw > 0.0F) {
            // the gust: held at the stroke's top while it rears, one huge stroke down, then let back up slowly
            float u = mo.gust;
            float down = sh.flight != null ? sh.flight.seconds * 0.5F : 0.6F;
            flightAt = u < GUST_RAISE ? 0.0F : u < GUST_FLAP ? down * outQuad((u - GUST_RAISE) / (GUST_FLAP - GUST_RAISE))
                : down + down * smooth((u - GUST_FLAP) / (1.0F - GUST_FLAP));
        }
        at[T_FLIGHT] = flightAt;
        at[T_CARRY] = flightAt;
        at[T_GLIDE] = t;
        at[T_FAST] = t;
        at[T_GRAB] = clamp(mo.grab) * (sh.grab != null ? sh.grab.seconds : 2.4F);
        at[T_SPREAD] = mo.spread * (sh.spread != null ? sh.spread.seconds : 1.2F);
        loop[T_FLIGHT] = true;
        loop[T_CARRY] = true;
        loop[T_GLIDE] = true;
        loop[T_FAST] = true;
        Take[] takes = {sh.flight, sh.carry, sh.glide, sh.fast, sh.grab, sh.spread};
        mix(m, sh, takes, at, loop, w);
        // ---- the body's pitch, on top of the owner's clips (upright as they made them: hovering they are as they are; flying on
        // it leans into its way; gliding and diving it lies along it; the fast flight's pitch is the owner's own)
        float pitchAir = lerp(PITCH_HOVER, PITCH_FLY, smooth(mo.speed / 0.6F)) * (w[T_FLIGHT] + w[T_GRAB])
            + PITCH_CARRY * w[T_CARRY] + lerp(PITCH_GLIDE, PITCH_DIVE, mo.dive) * w[T_GLIDE] + PITCH_FAST * w[T_FAST];
        pitchAir = lerp(pitchAir, PITCH_STALL, mo.flare);
        float groundPitch = lerp(UPRIGHT, GROUND_PITCH - 6.0F * mo.walk, mo.form);
        float pitch = lerp(groundPitch, pitchAir, air);
        float breath = (float) Math.sin(t * 1.3);
        pitch += mo.perch * (1.0F * breath + mo.walk * 2.5F * (float) Math.sin(mo.stride * 2.0F));
        if (gw > 0.0F) {
            // (hovering it is upright already: no rearing past it)
            float rear = mo.perch * 34.0F + air * 26.0F * (1.0F - hovering(mo));
            float rock = mo.gust < GUST_RAISE ? 0.0F : -9.0F * smooth((mo.gust - GUST_RAISE) / 0.15F);
            pitch += gw * (rear * smooth(mo.gust / 0.25F) + rock);
        }
        if (tw > 0.0F) {
            // taking off it leans forward into its first beats, dips in the crouch and springs up
            pitch = lerp(pitch, TAKEOFF_PITCH + 10.0F * (float) Math.sin(mo.takeoff * Math.PI * 2.0), tw);
        }
        // 4.3.6: the Enormous Bite thrown with the whole body: rearing back a little, then lunging forward and down into the strike
        float biteThrow = biteLunge(mo.bite);
        pitch += BITE_LEAN * biteThrow;
        turn(pose, sh.root, pitch, 1, 0, 0);
        pose.t[sh.root * 3 + 2] -= BITE_STEP * biteThrow;
        // walking it rolls onto each planted foot (the weight of a big bird)
        turn(pose, sh.root, mo.perch * mo.walk * 5.0F * (float) Math.sin(mo.stride), 0, 0, 1);
        // the owner's own body motion in the air (its rise and fall on the beat, the fast flight's lean and weave) on top
        float lift0 = pose.t[sh.root * 3 + 1];
        apply(m, sh, pose, sh.root, air, true);
        mo.heaved = pose.t[sh.root * 3 + 1] - lift0;
        pose.t[sh.root * 3 + 1] += -mo.perch * mo.walk * 0.1F * (0.5F + 0.5F * (float) Math.cos(mo.stride * 2.0F)) - mo.land * 0.35F
            - tw * TAKEOFF_DIP * crouch(mo.takeoff);
        // the chest swelling with the breath, lifted a little over the hips standing (a raptor's proud chest)
        turn(pose, sh.chest, mo.perch * (6.0F + 1.5F * breath) * mo.form, 1, 0, 0);
        apply(m, sh, pose, sh.spine, air, false);
        apply(m, sh, pose, sh.chest, air, true);
        pose.solve();
        // ---- the legs (on the ground first: everything below the hips stands on them); in the air the owner's (tucked, carrying,
        // striking), but thrown forward to land and driven down to take off as ours
        for (int s = 0; s < 2; s++) {
            leg(pose, sh, s, mo, air, t);
        }
        float push = takeoffWeight(mo.takeoff) * (float) Math.sin(Math.PI * clamp((mo.takeoff - 0.06F) / 0.44F));
        // (cruising on the owner's upright flight its legs would dangle as they hover: ours tucked back, as a bird's in cruise)
        float tucked = w[T_FLIGHT] * smooth((mo.speed - 0.15F) / 0.3F);
        applyGroup(m, sh, pose, GR_LEG, Math.max(air * (1.0F - mo.flare) * (1.0F - tucked), strike) * (1.0F - push), false);
        // ---- the neck and the head (the look; the owner's own sway on top in the air)
        neck(pose, sh, mo, t, flap, beat);
        // (not while the beak aims the Yokai Beam: it points exactly down the look, as the server starts it)
        float aiming = Math.max(clamp(mo.pour), mo.charge > 0.0F ? 1.0F : 0.0F);
        // after 4.8.2 (the owner: "when it's going at max speed, the head looks like he's retarded ... it doesn't look menacing when it's
        // flying fast"): the owner's fast flight's own neck curled it up and dropped the head into a hook: at speed the stretched neck
        // holds (the head level down the look, the beak ahead), the clip's neck only a trace on it
        applyGroup(m, sh, pose, GR_NECK, air * NECK_CLIP * (1.0F - aiming) * (1.0F - FAST_NECK_CALM * w[T_FAST]), true);
        neckEase(sh, pose);
        // ---- the jaw (the owner's own beak, opened as far as the mouth asks)
        float mouth = mo.mouth >= 0.0F ? mo.mouth : ambientMouth(t, mo.perch);
        mouth = Math.max(mouth, biteMouth(mo.bite));
        if (mo.charge > 0.0F || mo.pour > 0.0F) {
            // 4.3.6 (the owner, of the charge's white speck by the mouth's corner: "Do i even need to say anything"): the jaws thrown
            // wide for the Yokai Beam, wider as it gathers (past the owner's own widest beak), the ball in their middle
            mouth = Math.max(mouth, Math.max(mo.charge > 0.0F ? CHARGE_GAPE + (BEAM_GAPE - CHARGE_GAPE) * mo.charge : 0.0F,
                mo.pour * BEAM_GAPE));
        }
        if (sh.jaw >= 0) {
            float[] q = nlerp(new float[] {0, 0, 0, 1}, sh.jawWide, Math.min(1.0F, mouth));
            if (mouth > 1.0F) {
                q = qMul(q, nlerp(new float[] {0, 0, 0, 1}, sh.jawWide, mouth - 1.0F));
            }
            System.arraycopy(q, 0, pose.q, sh.jaw * 4, 4);
        }
        // ---- the wings: folded on the ground (ours); in the air the owner's, with our sweeps for diving and braking on top
        for (int s = 0; s < 2; s++) {
            wing(pose, sh, s, mo, t);
        }
        applyGroup(m, sh, pose, GR_WING, Math.max(air, Math.max(mo.spread, Math.max(gw, Math.max(tw, strike)))), false);
        for (int s = 0; s < 2; s++) {
            wingOnTop(pose, sh, s, mo, air, gw);
        }
        // ---- the change: each group grown
        if (mo.form < 1.0F || mo.grown[G_WINGS] < 1.0F || mo.grown[G_TAIL] < 1.0F || mo.grown[G_NECK] < 1.0F
            || mo.grown[G_LEGS] < 1.0F || mo.grown[G_RIBBON] < 1.0F) {
            grow(pose, sh, mo);
        }
        pose.solve();
        // ---- the tail (ours on the ground; the owner's in the air, swinging after the turns), the mane, the ribbon, the fire
        float ground = floor(m, sh, pose, mo, t);
        sh.floorNow = ground;
        tail(sh, pose, mo, air, t, ground);
        // the owner's tail hovering (hanging), in their fast flight, glide, strike and spread; flying on at a cruise ours streams it back
        float cruising = (w[T_FLIGHT] + w[T_CARRY] + w[T_GRAB]) * smooth(mo.speed / 0.45F);
        applyGroup(m, sh, pose, GR_TAIL, air * (1.0F - cruising), false);
        if (air > 0.0F) {
            tailSwing(sh, pose, mo, air);
            pose.solve();
            tailClear(sh, pose, ground);
        }
        hair(sh, pose, mo, t);
        for (int b = 0; b < m.bones(); b++) {
            if (sh.group[b] == GR_MANE) {
                // the roots' sway the owner's on top; the locks streaming as theirs in the fast flight
                boolean lock = m.names[b].startsWith("Lock.");
                if (lock && sh.remadeMane) {
                    continue; // after 4.8.2: the remade mane is in none of the owner's clips (hair alone hangs and blows it)
                }
                apply(m, sh, pose, b, lock ? air * w[T_FAST] * MANE_CLIP : air, !lock);
            }
        }
        ribbon(sh, pose);
        // 4.3.6: the mane never through the ground (the head low in the bite's lunge: its locks hang 2 to 3 units)
        pose.solve();
        maneClear(sh, pose, sh.floorNow);
        sculptClear(sh, pose, sh.floorNow);
        // the fire alive: the owner's own (ribbon_fire: the tail's flicks and lobes, the collar's lappets, the ribbon's wisps)
        if (sh.fire != null) {
            float[] q = new float[4];
            float[] tt = new float[3];
            for (int b = 0; b < m.bones(); b++) {
                if (sh.group[b] == GR_FIRE && sh.fire.turn(b, t, true, q)) {
                    System.arraycopy(q, 0, pose.q, b * 4, 4);
                    if (sh.fire.move(b, t, true, tt)) {
                        System.arraycopy(tt, 0, pose.t, b * 3, 3);
                    }
                }
            }
        }
        pose.solve();
    }

    /**
     * After 4.8.2 (the owner: "the neck is not even attached to the head"): the head's turn against the neck's last joint (at rest none:
     * the neck runs into the skull as the owner modelled it) shared out along the neck's last joints, the head kept facing exactly as it
     * was. Flying, the neck stretched ahead and the head held level down the look turned the head some 90 degrees on the neck's end at
     * that one joint (the neck and the head are rigid pieces, a piece a bone): the neck's end stood out under the head like a stump, the
     * head floating over it. Shared, the neck curves up into the head and meets it as it does at rest.
     */
    static void neckEase(Shape sh, DragonPose pose) {
        if (sh.neckEnd.length == 0 || sh.head < 0) {
            return;
        }
        int head = sh.head;
        float[] was = globalQ(pose, head);
        float[] kink = {pose.q[head * 4], pose.q[head * 4 + 1], pose.q[head * 4 + 2], pose.q[head * 4 + 3]};
        for (int i = 0; i < sh.neckEnd.length; i++) {
            int b = sh.neckEnd[i];
            float[] r = nlerp(new float[] {0, 0, 0, 1}, kink, NECK_EASE[Math.min(i, NECK_EASE.length - 1)]);
            float[] l = {pose.q[b * 4], pose.q[b * 4 + 1], pose.q[b * 4 + 2], pose.q[b * 4 + 3]};
            System.arraycopy(qMul(l, r), 0, pose.q, b * 4, 4);
        }
        float[] local = qMul(qConj(globalQ(pose, sh.parent[head])), was);
        System.arraycopy(local, 0, pose.q, head * 4, 4);
    }

    /** How much of the head's turn on the neck each of the neck's last joints takes (Neck.08 to Neck.11); the head keeps the rest. */
    static final float[] NECK_EASE = {0.14F, 0.16F, 0.18F, 0.2F};

    /** 4.3.4: past this speed the owner's fast flight takes over from their flight, over this much more. */
    static float FAST_FROM = 0.5F;
    static float FAST_OVER = 0.35F;
    /** 4.3.4: how much of the owner's own neck sway rides on the look in the air, and of their streaming mane in the fast flight. */
    static float NECK_CLIP = 0.6F;
    /** How much of the owner's own neck sway the fast flight takes off (the stretched neck and the level head kept). */
    static float FAST_NECK_CALM = 0.9F;
    static float MANE_CLIP = 0.8F;
    /** 4.3.4: the take-off's crouch (its share of the run before the first beat). */
    static float TAKEOFF_CROUCH = 0.16F;

    /**
     * 4.3.4: the tail's swing after the turns and the climbs (the springs: the turn running down it as a wave and settling) put on the
     * owner's tail in the air: each joint turned by its own swing less the one before it's, about the world's up and the body's across.
     */
    static void tailSwing(Shape sh, DragonPose pose, Motion mo, float air) {
        Springs sp = mo.springs;
        int n = sh.tail.length;
        float lastYaw = 0.0F;
        float lastPitch = 0.0F;
        float[] rq = globalQ(pose, sh.root);
        float[] across = qRotate(rq, new float[] {1.0F, 0.0F, 0.0F});
        for (int i = 0; i < n; i++) {
            int k = Math.min(i * sp.tailYaw.length / n, sp.tailYaw.length - 1);
            float yaw = sp.yaw(k) * air;
            float pitch = sp.pitch(k) * air;
            float[] pq = globalQ(pose, sh.parent[sh.tail[i]]);
            float[] up = qRotate(qConj(pq), new float[] {0.0F, 1.0F, 0.0F});
            float[] ac = qRotate(qConj(pq), across);
            turn(pose, sh.tail[i], yaw - lastYaw, up[0], up[1], up[2]);
            turn(pose, sh.tail[i], -(pitch - lastPitch), ac[0], ac[1], ac[2]);
            lastYaw = yaw;
            lastPitch = pitch;
        }
    }

    /** 4.3.4: the tail kept out of the ground: a joint heading below it laid along it instead (its heading kept), the flame end clear. */
    static void tailClear(Shape sh, DragonPose pose, float ground) {
        int n = sh.tail.length;
        float floor = ground + 0.08F;
        for (int i = 0; i < n; i++) {
            int b = sh.tail[i];
            int next = i + 1 < n ? sh.tail[i + 1] : sh.flameBase;
            if (next < 0) {
                continue;
            }
            float[] g = pose.global;
            float px = g[b * 12 + 3];
            float py = g[b * 12 + 7];
            float pz = g[b * 12 + 11];
            float tx = g[next * 12 + 3] - px;
            float ty = g[next * 12 + 7] - py;
            float tz = g[next * 12 + 11] - pz;
            float len = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            float radius = 0.55F - 0.35F * i / (float) (n - 1);
            float lowest = floor + radius * 0.6F + (i >= n - 3 ? 0.18F * (i - (n - 4)) : 0.0F);
            if (len < 1.0E-5F || py + ty < lowest) {
                if (len < 1.0E-5F) {
                    continue;
                }
                float ny = Math.max(-1.0F, Math.min(1.0F, (lowest - py) / len));
                float hz = (float) Math.sqrt(Math.max(0.0F, 1.0F - ny * ny));
                float hh = (float) Math.sqrt(tx * tx + tz * tz);
                float dx = hh > 1.0E-6F ? tx / hh * hz : 0.0F;
                float dz = hh > 1.0E-6F ? tz / hh * hz : hz;
                aimFin(pose, sh, i, b, next, new float[] {dx, ny, dz}, new float[] {0.0F, 1.0F, 0.0F});
                pose.solve();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the neck

    /**
     * The neck free (the owner: "The neck should be more free, and it's still like a stiff fucking stick"): the head's wanted turn (level,
     * the beak toward the look; snapping between still looks as a bird's head does on the ground, thrust forward with each step, a slow
     * sway, the twitch) is shared out along the eleven neck joints about one axis (so they add up exactly), the lower neck carrying more;
     * an S drawn into it (the base reaching forward, the top curling back up) and the bite's lunge on top; the head takes the rest.
     */
    static void neck(DragonPose pose, Shape sh, Motion mo, float t, float flap, float beat) {
        float jerkYaw = mo.perch * jerk(t, 0.9F) * (16.0F - 8.0F * mo.walk);
        float jerkPitch = mo.perch * jerk(t + 37.0F, 1.3F) * 6.0F;
        float swayYaw = 7.0F * (float) Math.sin(t * 0.37) + 3.0F * (float) Math.sin(t * 0.91 + 1.3);
        float swayPitch = 4.0F * (float) Math.sin(t * 0.6) * (1.0F - 0.8F * mo.dive);
        float thrust = mo.perch * mo.walk * thrust(mo.stride * 2.0F);
        float lunge = biteLunge(mo.bite);
        float wave = flap * 4.0F * (float) Math.sin((beat - 0.25F) * Math.PI * 2.0);
        // 4.0.8 (the owner: "the yokai beam is still off"): gathering and pouring the Yokai Beam the beak points exactly where the beam
        // goes (the look, wholly), held still
        float aim = mo.charge > 0.0F || mo.pour > 0.0F ? 1.0F : 0.0F;
        // 4.0.9 (the owner: "the neck of the bird still feels stiff"): the head leads, the neck's base follows after it (Springs)
        Springs sp = mo.springs;
        float baseTurn = sp.neckOn ? lerp(sp.neckTurn, mo.turn, aim) : mo.turn;
        float baseLook = sp.neckOn ? lerp(sp.neckLook, mo.look, aim) : mo.look;
        float roll = mo.perch * twitch(t) * (1.0F - aim);
        float[] g = headFrame(mo.turn, mo.look, jerkYaw, jerkPitch, swayYaw, swayPitch, wave, lunge, roll, aim, mo.perch);
        float[] gBase = headFrame(baseTurn, baseLook, jerkYaw * 0.4F, jerkPitch * 0.4F, swayYaw, swayPitch, wave, lunge, roll, aim,
            mo.perch);
        float[] c = globalQ(pose, sh.chest);
        float[] aa = axisAngle(qMul(qConj(c), g));
        float[] ab = axisAngle(qMul(qConj(c), gBase));
        int n = sh.neck.length;
        // the S: the neck's base reaching forward and down, its top curling back up under the head (about the body's across axis)
        float s = mo.form * (NECK_S + 6.0F * mo.perch * thrust + lunge * 9.0F - 8.0F * mo.dive);
        for (int i = 0; i < n; i++) {
            float u = i / (float) (n - 1);
            float share = NECK_SHARE * (1.6F - 1.2F * u) / n / 1.0F;
            // the lower joints turned toward where the neck's base has got to, the upper toward where the head looks now
            float[] q = nlerp(qAxis(ab[0], ab[1], ab[2], ab[3] * share), qAxis(aa[0], aa[1], aa[2], aa[3] * share), smooth(u));
            float bend = s * (u < 0.5F ? 1.0F : -1.0F) * (float) Math.sin(Math.PI * (u < 0.5F ? u * 2.0F : u * 2.0F - 1.0F));
            // the lift's lower joints raised, its upper joints curling back down by as much (so the head's own joint stays near its
            // rest: the undercoat and the nape are woven between the head and the neck and tore when the head took it all)
            // 4.1.3: hovering upright too (the anime: the head carried on top)
            float lift = NECK_LIFT * mo.form * Math.min(1.0F, mo.perch + hovering(mo)) * (u < 0.45F ? 1.0F : -LIFT_LOWER / (float) (n - LIFT_LOWER));
            q = qMul(qAxis(1, 0, 0, -bend + lift), q);
            // 4.3.6: the bite's lunge: the neck thrown out forward and down from its base (the head still aimed down the look)
            q = qMul(qAxis(1, 0, 0, -lunge * BITE_NECK * (1.0F - u)), q);
            // 4.0.9: the upright neck swung out toward the look's side (turning an upright neck only twisted it: the head turned on a
            // still post), its base after the head; its top curled back the other way a little, the slow sway in it too
            float side = mo.form * mo.perch * (1.0F - aim) * (-clampf(baseTurn, -80.0F, 80.0F) * NECK_SWING - swayYaw * 0.4F)
                * (u < 0.6F ? 1.0F : -0.5F) / n;
            q = qMul(qAxis(0, 0, 1, side), q);
            int o = sh.neck[i] * 4;
            System.arraycopy(q, 0, pose.q, o, 4);
        }
        // 4.0.9 (the owner: "when flying the neck should also be stretched forward"): in the air the neck reaches straight out ahead of
        // the body in a long low arc (each joint laid along it, the base a little raised off the body's line), bending toward the look
        // (the base after it, the top with it), alive: a slow wave running down it and a give against each beat
        // 4.1.3: hovering upright (the anime) the neck rises from the body in its own S, the head on top: stretched only going somewhere
        float stretch = mo.form * (1.0F - mo.perch) * (1.0F - NECK_STALL * mo.flare) * mo.grown[G_NECK] * (1.0F - hovering(mo));
        if (stretch > 0.0F) {
            pose.solve();
            float[] axis = qRotate(c, new float[] {0.0F, 1.0F, 0.0F});
            float hl = (float) Math.sqrt(axis[0] * axis[0] + axis[2] * axis[2]);
            float hx = hl > 1.0E-4F ? axis[0] / hl : 0.0F;
            float hz = hl > 1.0E-4F ? axis[2] / hl : -1.0F;
            if (axis[1] < -0.99F) {
                hx = 0.0F;
                hz = -1.0F;
            }
            float body = (float) Math.toDegrees(Math.asin(clampf(axis[1], -1.0F, 1.0F)));
            float rise = clampf(body, NECK_LOWEST, NECK_HIGHEST);
            for (int i = 0; i < n - 1; i++) {
                float u = i / (float) (n - 2);
                float turnU = lerp(baseTurn, mo.turn, smooth(u));
                float lookU = lerp(baseLook, mo.look, smooth(u));
                float yawU = -clampf(turnU, -80.0F, 80.0F) * NECK_FOLLOWS * u - swayYaw * 0.35F * u
                    + NECK_WAVE * (float) Math.sin(t * 1.3F - u * 3.0F) * u;
                float pitchU = rise + NECK_ARC * (1.0F - u) - NECK_DROOP * u * u - clampf(lookU, -55.0F, 55.0F) * NECK_BOWS * u
                    - flap * NECK_GIVE * (float) Math.sin((beat - 0.1F) * Math.PI * 2.0) * (1.0F - u)
                    + 2.0F * (float) Math.sin(t * 0.8F - u * 2.0F) * u;
                double pr = Math.toRadians(pitchU);
                double yr = Math.toRadians(yawU);
                float fx = (float) (hx * Math.cos(yr) + hz * Math.sin(yr));
                float fz = (float) (-hx * Math.sin(yr) + hz * Math.cos(yr));
                float[] want = {(float) (fx * Math.cos(pr)), (float) Math.sin(pr), (float) (fz * Math.cos(pr))};
                settleSegment(pose, sh, sh.neck[i], sh.neck[i + 1], want, stretch);
            }
        }
        // the head exactly as wanted, whatever the neck did
        pose.solve();
        float[] parent = globalQ(pose, sh.neck[n - 1]);
        float[] q = qMul(qConj(parent), g);
        System.arraycopy(q, 0, pose.q, sh.head * 4, 4);
    }

    /**
     * The head's wanted frame (model space): the rest beak turned ahead, rolled (the twitch), pitched and turned to a look (turn from the
     * body, + right; pitch, the game's: + down), with the snaps, the sway, the beat's wave and the bite's lunge; pointing exactly down the
     * look while {@code aim} (the Yokai Beam).
     */
    static float[] headFrame(float turn, float lookPitch, float jerkYaw, float jerkPitch, float swayYaw, float swayPitch, float wave,
        float lunge, float roll, float aim, float perch) {
        float look = clampf(lookPitch, -55.0F, 55.0F);
        float follow = clampf(turn, -80.0F, 80.0F);
        float yaw = -follow * 0.85F - jerkYaw - swayYaw;
        float pitch = -look * 0.75F - jerkPitch + swayPitch + wave + 6.0F * perch - lunge * 4.0F;
        yaw = lerp(yaw, -clampf(turn, -100.0F, 100.0F), aim);
        pitch = lerp(pitch, -clampf(lookPitch, -85.0F, 85.0F), aim);
        return qMul(qAxis(0, 1, 0, yaw), qMul(qAxis(1, 0, 0, pitch), qMul(qAxis(0, 0, 1, roll), qAxis(0, 1, 0, BEAK_TURN))));
    }

    /**
     * 4.0.9, the neck stretched out in flight: its base's rise off level, kept between these (degrees: the body's line, as steep as it
     * is, clamped), the arc's extra lift at the base and droop at the top, the share of the look's turn and pitch it bends with, the
     * running wave's sway and the give against each beat (degrees), and how much of it the landing's stall takes back (its neck raised).
     */
    static float NECK_LOWEST = -18.0F;
    static float NECK_HIGHEST = 22.0F;
    static float NECK_ARC = 14.0F;
    static float NECK_DROOP = 10.0F;
    static float NECK_FOLLOWS = 0.55F;
    static float NECK_BOWS = 0.45F;
    static float NECK_WAVE = 3.0F;
    static float NECK_GIVE = 4.0F;
    static float NECK_STALL = 0.5F;
    /** Standing, how far the neck swings out to the look's side (degrees of lean, all its joints together, per degree of turn). */
    static float NECK_SWING = 0.55F;

    /** The share of the head's turn the neck carries (the rest by the head), and the S drawn into it (degrees a joint at its most). */
    static float NECK_SHARE = 0.92F;
    static float NECK_S = 7.0F;
    /** Standing, the neck's lower joints lifted back (degrees each): the neck reaching up and forward, the head carried high. */
    static float NECK_LIFT = 10.0F;
    /** How many of the neck's joints (from its base) are lifted (u < 0.45 of eleven). */
    static final int LIFT_LOWER = 5;
    /** 4.3.4: the neck joint whose line from the neck's base carries the ribbon (Neck.06: the upright part of the owner's neck). */
    static final int RIBBON_NECK = 5;
    /** 4.3.4: how far the ribbon's wisps reach past their joints (units: the lowest joint is not its lowest tip). */
    static final float RIBBON_TIP = 0.5F;
    /** How far the ribbon's lowest point keeps over the ground (units). */
    static final float RIBBON_CLEAR = 0.15F;

    // ------------------------------------------------------------------------------------------------------------------ the wings

    /**
     * Folded on the ground, the Z of a real bird's wing (the elbow and the wrist flexed together): the humerus swept back along the body
     * ({@link #FOLD_SWEEP}), the forearm folded forward over it ({@link #FOLD_ELBOW}), the hand folded back ({@link #FOLD_WRIST}), then
     * the whole wing lowered onto the flank ({@link #FOLD_DROP}) with its upper side out; the tips crossing over the rump.
     */
    static float FOLD_SWEEP = -78.0F;
    static float FOLD_ELBOW = 150.0F;
    static float FOLD_WRIST = -150.0F;
    static float FOLD_DROP = -78.0F;
    static float FOLD_TWIST = 0.0F;

    /**
     * A wing. In the air: the DOWNSTROKE (the first {@link #DOWN_PART} of a beat) with the wing fully spread, from high over the back to low
     * under the body; the UPSTROKE with the wrist flexed and the hand drawn in, swept back, opening again at the top. Gliding: held out
     * level with a dihedral, the tips curled up. The landing's deep stall: raised and swept forward, beating to brake. Diving: half folded,
     * swept back. On the ground: folded in the Z, breathing, now and then shrugged or roused; the change's spread: thrown wide.
     */
    static void wing(DragonPose pose, Shape sh, int s, Motion mo, float t) {
        float sgn = s == 0 ? 1.0F : -1.0F;
        int[] w = sh.wing[s];
        // ---- the ground: the Z fold, breathing, shrugged now and then, roused (a shake) now and then, lifted a little walking
        float breath = 1.5F * (float) Math.sin(t * 1.3);
        float shrug = 6.0F * smooth(((float) Math.sin(t * 0.43 + s * 0.6) - 0.8F) / 0.2F);
        float rouse = smooth(((float) Math.sin(t * 0.19 + 2.0) - 0.9F) / 0.1F);
        float shake = rouse * 4.0F * (float) Math.sin(t * 30.0 + s);
        float balance = mo.walk * 5.0F * Math.max(0.0F, (float) Math.sin(mo.stride + (s == 0 ? Math.PI : 0.0)));
        float elev = FOLD_DROP + breath + shrug + shake + balance + rouse * 8.0F;
        float elbow = FOLD_ELBOW - rouse * 14.0F;
        float wrist = FOLD_WRIST + rouse * 18.0F;
        turn(pose, w[0], sgn * (FOLD_SWEEP + sh.level[s]), 0, 0, 1);
        turn(pose, w[0], -sgn * elev, 0, 1, 0);
        turn(pose, w[2], sgn * elbow * 0.7F, 0, 0, 1);
        turn(pose, w[3], sgn * elbow * 0.3F, 0, 0, 1);
        turn(pose, w[4], sgn * wrist * 0.65F, 0, 0, 1);
        turn(pose, w[5], sgn * wrist * 0.35F, 0, 0, 1);
        // each segment of the arm set on its way in the body's frame, flat along the flank whatever the body's lean: the humerus back
        // and a little down, the forearm forward beside it, the hand back again beside that
        float[] rq = globalQ(pose, sh.root);
        float[] bk = qRotate(rq, new float[] {0.0F, -1.0F, 0.0F});
        float[] ot = qRotate(rq, new float[] {sgn, 0.0F, 0.0F});
        float[] hb = level(bk);
        float[] down = {0.0F, -1.0F, 0.0F};
        // 4.3.4: the three folded flat on one another, one slope (seen from the side one band, the leading edge: at three slopes they
        // zig-zagged at the shoulder)
        float[] humerus = mix(hb, 1.0F, down, FOLD_SLOPE, ot, 0.1F);
        float[] forearm = mix(hb, -1.0F, down, -FOLD_SLOPE, ot, 0.16F);
        float[] hand = mix(hb, 1.0F, down, FOLD_SLOPE, ot, 0.08F);
        settleSegment(pose, sh, w[1], w[2], humerus, HAND_SETTLE);
        settleSegment(pose, sh, w[2], w[4], forearm, HAND_SETTLE);
        settleSegment(pose, sh, w[4], w[7], hand, HAND_SETTLE);
        // ---- 4.3.4: every feather (the owner's: each its own chain of bones) laid back along the flank as a real bird's folded wing
        // (49): its shaft back toward the tail, the inner ones draped lower over the flank, the outer primaries straight back, their tips
        // crossing over the rump; its upper side out; layered (the coverts over the flight feathers, the inner over the outer: shingled
        // as a bird's), each a little curved in round the body
        pose.solve();
        float[] up = {0.0F, 1.0F, 0.0F};
        // the closed wing on the flank: its mean way back along the body (a little down), its upper side out (tilted up off the flank)
        float[] onFlank = mix(hb, 1.0F, down, FOLD_DOWN, ot, -FOLD_IN);
        float[] outSide = mix(ot, 1.0F, up, FOLD_TILT, hb, 0.0F);
        float[] laid = frame(sh.wingWay[s], sh.wingNormal[s], onFlank, outSide);
        float[] nw = sh.wingNormal[s];
        for (int i = 0; i < sh.chainRoot.length; i++) {
            if (sh.chainSide[i] != s) {
                continue;
            }
            int fam = sh.chainFamily[i];
            int root = sh.chainRoot[i];
            float[] target;
            if (fam == SCAPULAR) {
                // the shoulder's feathers lie down the back's slope over the folded arm, their upper side up and out
                float[] way = mix(bk, 0.6F, hb, 0.4F, ot, 0.05F);
                target = frame(sh.chainWay[i], sh.chainUp[i], way, mix(ot, 0.6F, up, 1.0F, hb, 0.0F));
            } else {
                // the fan closed in the wing's own plane (a real wing's feathers slide over each other as it folds: each column turned
                // about the wing's upper side, its remex and its coverts together, so the coverts stay over the remex), a little of
                // its spread kept so the feathers lie shingled; then the closed wing laid on the flank
                float a0 = sh.chainAngle[i];
                float close = (FOLD_FAN - 1.0F) * a0;
                // the inner feathers drape lower over the flank (turned down in the plane)
                int most = Math.max(2, sh.familyMost[fam]);
                float u = (sh.chainNumber[i] - 1) / (float) (most - 1);
                close += (float) Math.toRadians(FOLD_DRAPE_DEG) * (1.0F - u) * sgn;
                target = qMul(laid, qAxis(nw[0], nw[1], nw[2], (float) Math.toDegrees(close)));
            }
            float[] pq = globalQ(pose, sh.parent[root]);
            System.arraycopy(qMul(qConj(pq), target), 0, pose.q, root * 4, 4);
            // layered out from the flank (its place moved out in its arm bone's frame): the inner columns over the outer
            float layer = fam == SCAPULAR ? FOLD_LAYER * 3.0F : FOLD_SHINGLE * (1.0F - (sh.chainColumn[i] - 1) / 22.0F);
            float[] off = qRotate(qConj(pq), ot);
            pose.t[root * 3] += off[0] * layer;
            pose.t[root * 3 + 1] += off[1] * layer;
            pose.t[root * 3 + 2] += off[2] * layer;
            // curved a little in round the body along its length (about its own across axis, its tip toward the body)
            float[] cw = sh.chainWay[i];
            float[] cu = sh.chainUp[i];
            float ax = cw[1] * cu[2] - cw[2] * cu[1];
            float ay = cw[2] * cu[0] - cw[0] * cu[2];
            float az = cw[0] * cu[1] - cw[1] * cu[0];
            int[] bones = sh.chainBones[i];
            for (int k = 1; k < bones.length; k++) {
                turn(pose, bones[k], -FOLD_CURL, ax, ay, az);
            }
        }
    }

    /**
     * 4.3.4: the folded feathers' lie: how much lower the innermost drape over the flank (a share of down), all of them a little down,
     * the outer ones turned in over the rump and the inner ones out over the flank (shares across), their upper side tilted up off the
     * flank, how far each family lies out over the one under it and the inner over the outer (units), and each joint's curl (degrees).
     */
    static float FOLD_DRAPE_DEG = 10.0F;
    static float FOLD_DOWN = 0.12F;
    static float FOLD_IN = 0.04F;
    static float FOLD_TILT = 0.3F;
    static float FOLD_LAYER = 0.025F;
    static float FOLD_SHINGLE = 0.06F;
    static float FOLD_CURL = 2.0F;
    /** 4.3.4: how much of the fan's spread the folded wing keeps (0: every feather along one way, 1: spread as at rest). */
    static float FOLD_FAN = 0.12F;

    /**
     * 4.3.4: in the air, on top of the owner's wings: swept back diving, raised and thrown forward braking to land (the deep stall), and
     * the gust's wings reared high and back, then clapped forward with its stroke.
     */
    static void wingOnTop(DragonPose pose, Shape sh, int s, Motion mo, float air, float gw) {
        float sgn = s == 0 ? 1.0F : -1.0F;
        int[] w = sh.wing[s];
        float back = air * (DIVE_SWEEP * mo.dive) - air * FLARE_FORWARD * mo.flare;
        float raise = air * FLARE_RAISE * mo.flare;
        if (gw > 0.0F) {
            float u = mo.gust;
            float rear = u < GUST_RAISE ? smooth(u / GUST_RAISE) : 1.0F - smooth((u - GUST_RAISE) / (GUST_FLAP - GUST_RAISE));
            float clap = u < GUST_RAISE ? 0.0F : (float) Math.sin(Math.PI * clamp((u - GUST_RAISE) / (1.0F - GUST_RAISE) * 1.6F));
            back += gw * (GUST_BACK * rear - GUST_CLAP * clap);
            raise += gw * GUST_HIGH_UP * rear;
        }
        // back: the wing swept toward the tail (in the wing's plane, about the body's dorsal axis); raised: lifted over the back
        turn(pose, w[0], -sgn * back, 0, 0, 1);
        turn(pose, w[0], -sgn * raise, 0, 1, 0);
        if (mo.dive > 0.0F && air > 0.0F) {
            // diving: the wrists drawn in, the wing half closed
            turn(pose, w[2], sgn * DIVE_ELBOW * mo.dive * air, 0, 0, 1);
            turn(pose, w[4], -sgn * DIVE_ELBOW * mo.dive * air, 0, 0, 1);
        }
    }

    /** 4.3.4: the wings' sweeps on the owner's (degrees): back diving, forward and up braking, the gust's rear and clap. */
    static float DIVE_SWEEP = 35.0F;
    static float DIVE_ELBOW = 30.0F;
    static float FLARE_FORWARD = 18.0F;
    static float FLARE_RAISE = 20.0F;
    static float GUST_BACK = 30.0F;
    static float GUST_CLAP = 40.0F;
    static float GUST_HIGH_UP = 25.0F;

    /** 4.1.4: how long the talons' strike runs (ticks), when in it they snap shut (share), its lean back (degrees). */
    public static final float GRAB_TICKS = 48.0F;
    static final float GRAB_SNAP = 0.42F;
    static float GRAB_PITCH = 22.0F;

    /** 4.1.4: how much of its pose the strike takes {@code u} through it (in at once, handing back over its last third). */
    static float grabWeight(float u) {
        if (u < 0.0F || u > 1.0F) {
            return 0.0F;
        }
        return Math.min(smooth(u / 0.1F), 1.0F - smooth((u - 0.66F) / 0.34F));
    }

    /** 4.1.4: how far the talons reach out in the strike (0 to 1: thrown out to the snap, held, drawn back after). */
    static float grabReach(float u) {
        return smooth(u / GRAB_SNAP) * (1.0F - smooth((u - GRAB_SNAP - 0.12F) / 0.3F));
    }

    /** 4.1.4: how far the take-off runs (ticks), its lean (degrees), the crouch's dip (units). */
    public static final float TAKEOFF_TICKS = 26.0F;
    static float TAKEOFF_PITCH = -46.0F;
    static float TAKEOFF_DIP = 0.45F;

    /** 4.1.4: how much of its pose the take-off takes {@code u} through it (all of it at once, handing back over its last quarter). */
    static float takeoffWeight(float u) {
        if (u < 0.0F || u > 1.0F) {
            return 0.0F;
        }
        return 1.0F - smooth((u - 0.75F) / 0.25F);
    }

    /** 4.1.4: the crouch before the spring (0 to 1 and back over the run's first fifth). */
    static float crouch(float u) {
        return u < 0.0F ? 0.0F : (float) Math.sin(Math.PI * clamp(u / 0.2F));
    }

    /**
     * 4.1.4: the take-off's wings {@code u} through it: two great beats (each a fast downstroke from high over the back to low under
     * the body, the wing fully open and swept forward, then a slower upstroke with the wrist drawn in), the first from wings raised high
     * in the crouch. Out: elevation, sweep, elbow, wrist, tip (degrees, as wing() takes them).
     */
    static void takeoffWings(float u, float[] out) {
        float beats = u < 0.12F ? 0.0F : (u - 0.12F) / 0.88F * 2.2F;
        float cyc = beats - (float) Math.floor(beats);
        float elev;
        float flex;
        float sweep;
        if (u < 0.12F) {
            // the crouch: raised high over the back, opening
            float k = smooth(u / 0.12F);
            elev = lerp(20.0F, 72.0F, k);
            flex = 0.4F * (1.0F - k);
            sweep = 6.0F * k;
        } else if (cyc < 0.42F) {
            float k = smooth(cyc / 0.42F);
            elev = lerp(72.0F, -58.0F, k) * (beats < 1.0F ? 1.0F : 0.85F);
            flex = 0.0F;
            sweep = 14.0F * (float) Math.sin(Math.PI * k);
        } else {
            float k = smooth((cyc - 0.42F) / 0.58F);
            elev = lerp(-58.0F, 66.0F, k);
            flex = (float) Math.sin(Math.PI * k);
            sweep = -10.0F * flex;
        }
        out[0] = elev;
        out[1] = sweep;
        out[2] = -30.0F * flex;
        out[3] = 46.0F * flex;
        out[4] = cyc < 0.42F && u >= 0.12F ? 12.0F * (float) Math.sin(Math.PI * cyc / 0.42F) : 0.0F;
    }

    /** 4.1.3: how much it hovers (in the air, slow, not braking to land, not diving): upright, the wings an M. */
    static float hovering(Motion mo) {
        return (1.0F - mo.perch) * (1.0F - smooth(mo.speed / 0.45F)) * (1.0F - mo.flare) * (1.0F - mo.dive);
    }

    /**
     * 4.1.3: the hover's wings (degrees): the arm raised in the frontal plane (the sweep, upright), the elbow and the wrist letting the
     * forearm and the hand down (an M; each joint no more than about 25: past that the flight feathers over the wrist stand out of the
     * wing as slabs), held a little in front of the body and stroked back and forth about that.
     */
    static float HOVER_RAISE = 34.0F;
    static float HOVER_ELBOW = -20.0F;
    static float HOVER_WRIST = -20.0F;
    static float HOVER_BACK = -6.0F;
    static float HOVER_STROKE = 12.0F;

    /** 4.3.4: the folded arm's slope (a share of down, back along it). */
    static float FOLD_SLOPE = -0.06F;
    /** How far the folded arm's segments are set on their ways (1: exactly). */
    static float HAND_SETTLE = 1.0F;
    /** The folded hand's rise over level back (a share of up): it lies high along the flank, its tip over the rump. */
    static float HAND_UP = 0.1F;

    /**
     * The turn (model space) taking a rest frame onto a wanted one: the way {@code a} onto {@code a2} exactly and the side {@code n} as
     * near {@code n2} as it can lie across it.
     */
    static float[] frame(float[] a, float[] n, float[] a2, float[] n2) {
        float[][] from = basis(a, n);
        float[][] to = basis(a2, n2);
        float[] m = new float[9];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                m[r * 3 + c] = to[0][r] * from[0][c] + to[1][r] * from[1][c] + to[2][r] * from[2][c];
            }
        }
        return fromMatrix(m);
    }

    static float[][] basis(float[] a, float[] n) {
        float[] x = norm(a[0], a[1], a[2]);
        float d = n[0] * x[0] + n[1] * x[1] + n[2] * x[2];
        float[] y = {n[0] - x[0] * d, n[1] - x[1] * d, n[2] - x[2] * d};
        float yl = (float) Math.sqrt(y[0] * y[0] + y[1] * y[1] + y[2] * y[2]);
        if (yl < 1.0E-5F) {
            y = Math.abs(x[1]) < 0.9F ? new float[] {0, 1, 0} : new float[] {1, 0, 0};
            d = y[0] * x[0] + y[1] * x[1] + y[2] * x[2];
            y = new float[] {y[0] - x[0] * d, y[1] - x[1] * d, y[2] - x[2] * d};
            yl = (float) Math.sqrt(y[0] * y[0] + y[1] * y[1] + y[2] * y[2]);
        }
        y = new float[] {y[0] / yl, y[1] / yl, y[2] / yl};
        float[] z = {x[1] * y[2] - x[2] * y[1], x[2] * y[0] - x[0] * y[2], x[0] * y[1] - x[1] * y[0]};
        return new float[][] {x, y, z};
    }

    /** A rotation matrix (row-major 3 x 3) as a quaternion (x, y, z, w). */
    static float[] fromMatrix(float[] m) {
        float tr = m[0] + m[4] + m[8];
        float x;
        float y;
        float z;
        float w;
        if (tr > 0.0F) {
            float s = (float) Math.sqrt(tr + 1.0F) * 2.0F;
            w = 0.25F * s;
            x = (m[7] - m[5]) / s;
            y = (m[2] - m[6]) / s;
            z = (m[3] - m[1]) / s;
        } else if (m[0] > m[4] && m[0] > m[8]) {
            float s = (float) Math.sqrt(1.0F + m[0] - m[4] - m[8]) * 2.0F;
            w = (m[7] - m[5]) / s;
            x = 0.25F * s;
            y = (m[1] + m[3]) / s;
            z = (m[2] + m[6]) / s;
        } else if (m[4] > m[8]) {
            float s = (float) Math.sqrt(1.0F + m[4] - m[0] - m[8]) * 2.0F;
            w = (m[2] - m[6]) / s;
            x = (m[1] + m[3]) / s;
            y = 0.25F * s;
            z = (m[5] + m[7]) / s;
        } else {
            float s = (float) Math.sqrt(1.0F + m[8] - m[0] - m[4]) * 2.0F;
            w = (m[3] - m[1]) / s;
            x = (m[2] + m[6]) / s;
            y = (m[5] + m[7]) / s;
            z = 0.25F * s;
        }
        float l = (float) Math.sqrt(x * x + y * y + z * z + w * w);
        return new float[] {x / l, y / l, z / l, w / l};
    }

    /** A way made level (its height dropped, unit); straight up or down (the change's upright body): straight back. */
    static float[] level(float[] d) {
        float l = (float) Math.sqrt(d[0] * d[0] + d[2] * d[2]);
        return l < 1.0E-3F ? new float[] {0.0F, 0.0F, 1.0F} : new float[] {d[0] / l, 0.0F, d[2] / l};
    }

    /** a x ka + b x kb + c x kc, made unit. */
    static float[] mix(float[] a, float ka, float[] b, float kb, float[] c, float kc) {
        float x = a[0] * ka + b[0] * kb + c[0] * kc;
        float y = a[1] * ka + b[1] * kb + c[1] * kc;
        float z = a[2] * ka + b[2] * kb + c[2] * kc;
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return new float[] {x / l, y / l, z / l};
    }

    /**
     * The bone {@code from} turned by the least turn that brings the segment from it to {@code to} (where the pose puts that joint now,
     * the bones between included) onto {@code want}, by {@code k}.
     */
    static void settleSegment(DragonPose pose, Shape sh, int from, int to, float[] want, float k) {
        pose.solve();
        float[] g = pose.global;
        float[] now = norm(g[to * 12 + 3] - g[from * 12 + 3], g[to * 12 + 7] - g[from * 12 + 7], g[to * 12 + 11] - g[from * 12 + 11]);
        float[] pq = globalQ(pose, sh.parent[from]);
        float[] a = qRotate(qConj(pq), now);
        float[] b = qRotate(qConj(pq), want);
        float[] fix = onto(a[0], a[1], a[2], b[0], b[1], b[2]);
        float[] q = {pose.q[from * 4], pose.q[from * 4 + 1], pose.q[from * 4 + 2], pose.q[from * 4 + 3]};
        System.arraycopy(nlerp(q, qMul(fix, q), k), 0, pose.q, from * 4, 4);
    }


    // ------------------------------------------------------------------------------------------------------------------ the legs

    /**
     * A leg by its reach (the owner: "talon animations for grabbing, walking, whatsoever to adapt to the ground"): the foot set where it
     * should be and the two bones (the drumstick and the scaly tarsus) solved to it, their joint bent BACK as a bird's; the foot level and
     * each toe laid along the ground, the talons curving into it. Walking: each foot planted and drawn back under the body, then lifted
     * and swung forward, the toes closing as it lifts and spreading to plant. Standing: the weight shifting, now and then a foot lifted,
     * its talons clenching. In the air: tucked back under the tail, the toes closed; thrown forward and spread to land (the deep stall);
     * the talons shut round what they carry.
     */
    static void leg(DragonPose pose, Shape sh, int s, Motion mo, float air, float t) {
        int[] l = sh.leg[s];
        float sgn = s == 0 ? 1.0F : -1.0F;
        float[] g = pose.global;
        float hx = g[l[0] * 12 + 3];
        float hy = g[l[0] * 12 + 7];
        float hz = g[l[0] * 12 + 11];
        float len = sh.thighLen[s] + sh.shankLen[s];
        // ---- the ground: the stride
        float step = mo.perch * mo.walk;
        double ph = mo.stride + (s == 0 ? 0.0 : Math.PI);
        float c = (float) (ph / (Math.PI * 2.0));
        c -= (float) Math.floor(c);
        float along;
        float lift;
        float curl;
        if (c < STANCE) {
            float u = c / STANCE;
            along = STEP - 2.0F * STEP * u;
            lift = 0.0F;
            curl = 0.0F;
        } else {
            float u = (c - STANCE) / (1.0F - STANCE);
            along = -STEP + 2.0F * STEP * smooth(u);
            lift = LIFT * (float) Math.sin(Math.PI * u);
            float open = smooth((u - 0.6F) / 0.4F);
            curl = (float) Math.sin(Math.PI * Math.min(1.0F, u * 1.4F)) * (1.0F - open);
        }
        along *= step;
        lift *= step;
        curl *= step;
        // standing: the weight shifting, a foot lifted now and then and its talons flexing (scratching at the ground)
        float still = mo.perch * (1.0F - mo.walk);
        float raise = still * smooth(((float) Math.sin(t * 0.47 + s * 2.4) - 0.82F) / 0.18F);
        float clench = raise * (0.5F + 0.5F * (float) Math.sin(t * 5.0 + s));
        lift += 0.45F * raise;
        curl = Math.max(curl, clench);
        float gx = hx + sgn * 0.22F;
        float gz = hz - 0.25F - along;
        float gy = GROUND + FOOT_LIFT + lift - mo.land * 0.25F;
        // ---- the air: tucked back under the tail; thrown forward and down to land; reached down to carry
        float tuck = air * (1.0F - mo.flare) * (1.0F - mo.grip);
        float[] rq = globalQ(pose, sh.root);
        float[] bk = qRotate(rq, new float[] {0.0F, -1.0F, 0.0F});
        float[] dn = qRotate(rq, new float[] {0.0F, 0.0F, -1.0F});
        // 4.1.3 (the owner: "the talons should go back when flying"): flying, the leg laid straight back along the body under the tail
        // (the foot following the tarsus, the toes shut: foot()); hovering upright, drawn up folded under the belly
        float hov = hovering(mo);
        float backBy = lerp(len * LEG_BACK, len * 0.55F, hov);
        float underBy = lerp(LEG_UNDER, 0.55F, hov);
        float ax = hx + sgn * 0.2F + bk[0] * backBy + dn[0] * underBy;
        float ay = hy + bk[1] * backBy + dn[1] * underBy;
        float az = hz + bk[2] * backBy + dn[2] * underBy;
        float fx = hx + sgn * 0.35F;
        float fy = hy - len * 0.92F;
        float fz = hz - 0.9F;
        float cx = hx + sgn * 0.25F;
        float cy = hy - len * 0.88F;
        float cz = hz - 0.2F;
        float reachDown = air * mo.flare;
        float carry = air * mo.grip * (1.0F - mo.flare);
        float tx = lerp(gx, ax, tuck) + (fx - gx) * reachDown + (cx - gx) * carry;
        float ty = lerp(gy, ay, tuck) + (fy - gy) * reachDown + (cy - gy) * carry;
        float tz = lerp(gz, az, tuck) + (fz - gz) * reachDown + (cz - gz) * carry;
        // 4.1.4: the strike: the legs thrown forward and down (under the chest), the talons opening wide, snapping shut at GRAB_SNAP
        float sw = grabWeight(mo.grab) * air;
        if (sw > 0.0F) {
            float r = grabReach(mo.grab);
            float sx = hx + sgn * 0.3F + dn[0] * len * 0.15F + bk[0] * len * 0.1F;
            float sy = hy - len * 0.55F;
            float sz = hz - len * 0.75F;
            float fx2 = lerp(tx, sx, r);
            float fy2 = lerp(ty, sy, r);
            float fz2 = lerp(tz, sz, r);
            tx = lerp(tx, fx2, sw);
            ty = lerp(ty, fy2, sw);
            tz = lerp(tz, fz2, sw);
            tuck *= 1.0F - sw * r;
        }
        // 4.1.4: taking off, the legs driven straight down off the ground (the spring) as the first beat lifts it, then tucked
        float push = takeoffWeight(mo.takeoff) * (float) Math.sin(Math.PI * clamp((mo.takeoff - 0.06F) / 0.44F));
        if (push > 0.0F) {
            tx = lerp(tx, hx + sgn * 0.25F, push);
            ty = lerp(ty, hy - len * 0.98F, push);
            tz = lerp(tz, hz - 0.15F, push);
            tuck *= 1.0F - push;
        }
        // the joint between bends back (+z), a little out
        ik(pose, sh, s, hx, hy, hz, tx, ty, tz, sgn * 0.25F, 0.0F, 1.0F);
        // ---- the foot level and its toes: flat on the ground; curled in flight; spread to land; shut round what it carries
        float toeCurl = Math.max(curl, air * (1.0F - mo.flare) * (0.85F + 0.15F * mo.grip));
        toeCurl = Math.max(toeCurl, mo.grip);
        toeCurl = lerp(toeCurl, 0.15F, push); // pushing off: the toes flat, then they close as it rises
        float spread = air * mo.flare;
        // 4.1.4: the strike's talons: spread wide as they reach, shut hard at the snap
        if (sw > 0.0F) {
            float open = mo.grab < GRAB_SNAP ? smooth(mo.grab / (GRAB_SNAP * 0.6F)) : 0.0F;
            float shut = smooth((mo.grab - GRAB_SNAP) / 0.06F);
            toeCurl = lerp(toeCurl, shut, sw);
            spread = Math.max(spread, sw * open);
        }
        foot(pose, sh, s, toeCurl, spread, mo.perch, mo.grip, tuck);
    }

    /** 4.1.3: following the tarsus in flight, the toes turned down along it (degrees) before it carries them back. */
    static float TOE_ALONG = 80.0F;

    /** 4.1.3: flying, the leg's reach back along the body (of its length) and how far under the body's line the foot rides (units). */
    static float LEG_BACK = 0.96F;
    static float LEG_UNDER = 0.12F;

    /** The two leg bones solved so the foot's joint lands on (tx, ty, tz), their joint bent toward (px, py, pz). */
    static void ik(DragonPose pose, Shape sh, int s, float hx, float hy, float hz, float tx, float ty, float tz, float px, float py,
                   float pz) {
        int[] l = sh.leg[s];
        float a = sh.thighLen[s];
        float b = sh.shankLen[s];
        float dx = tx - hx;
        float dy = ty - hy;
        float dz = tz - hz;
        float d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float most = (a + b) * REACH;
        float least = Math.abs(a - b) + 0.05F;
        float dd = clampf(d, least, most);
        float nx = dx / Math.max(d, 1.0E-6F);
        float ny = dy / Math.max(d, 1.0E-6F);
        float nz = dz / Math.max(d, 1.0E-6F);
        float pd = px * nx + py * ny + pz * nz;
        float ux = px - nx * pd;
        float uy = py - ny * pd;
        float uz = pz - nz * pd;
        float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= ul;
        uy /= ul;
        uz /= ul;
        float cosA = clampf((a * a + dd * dd - b * b) / (2.0F * a * dd), -1.0F, 1.0F);
        float sinA = (float) Math.sqrt(1.0F - cosA * cosA);
        float jx = hx + (nx * cosA + ux * sinA) * a;
        float jy = hy + (ny * cosA + uy * sinA) * a;
        float jz = hz + (nz * cosA + uz * sinA) * a;
        float ex = hx + nx * dd;
        float ey = hy + ny * dd;
        float ez = hz + nz * dd;
        aim(pose, sh, l[0], sh.dir(l[0], l[1]), jx - hx, jy - hy, jz - hz);
        aim(pose, sh, l[1], sh.dir(l[1], l[2]), ex - jx, ey - jy, ez - jz);
    }

    /**
     * The foot: level (its toes' bases in the ground's plane), each front toe laid out along its heading, its joints pitched down by
     * {@code curl} (0 flat, the talons into the ground; 1 shut), the fan spread wider by {@code spread} (reaching to land); the hallux back.
     */
    static void foot(DragonPose pose, Shape sh, int s, float curl, float spread, float perch, float grip, float follow) {
        int foot = sh.leg[s][2];
        // the foot bone held level (as at rest, turned no way): its toes are laid by their own bones. 4.1.3: tucked in flight it follows
        // the tarsus instead (turned as the tarsus is turned from its rest), so the shut toes lie at its end as a fist, back along it
        float[] g = pose.global;
        int sk = sh.leg[s][1];
        float[] now = norm(g[foot * 12 + 3] - g[sk * 12 + 3], g[foot * 12 + 7] - g[sk * 12 + 7], g[foot * 12 + 11] - g[sk * 12 + 11]);
        float[] rest = sh.dir(sk, foot);
        float[] follows = nlerp(new float[] {0, 0, 0, 1}, onto(rest[0], rest[1], rest[2], now[0], now[1], now[2]), Math.max(0.0F, follow));
        float[] parentQ = globalQ(pose, sh.parent[foot]);
        System.arraycopy(qMul(qConj(parentQ), follows), 0, pose.q, foot * 4, 4);
        float sgn = s == 0 ? 1.0F : -1.0F;
        for (int c = 0; c < 4; c++) {
            int[] bones = sh.toes[s][c];
            float[] h = sh.heading[s][c];
            float hx = h[0];
            float hz = h[1];
            if (spread > 0.0F && c < 3) {
                float a = (float) Math.atan2(hx, -hz);
                float want = sgn * (float) Math.toRadians(TOE_OUT);
                a = want + (a - want) * (1.0F + 0.5F * spread);
                hx = (float) Math.sin(a);
                hz = -(float) Math.cos(a);
            }
            // pitch down at each joint (degrees): flat on the ground, the talons hooked into it; shut: curled right under
            float[] flat = c == 3 ? new float[] {8, 4, 6, 30} : new float[] {6, 0, 4, 32};
            float[] shut = c == 3 ? new float[] {25, 70, 110, 150} : new float[] {35, 75, 115, 150};
            float[] open = c == 3 ? new float[] {-8, -6, 0, 30} : new float[] {-14, -8, -2, 35};
            for (int k = 0; k < 3; k++) {
                // 4.1.3: following the tarsus, the toes turned down along it first (then the tarsus' turn takes them back with it)
                float pd = lerp(lerp(flat[k], open[k], spread), shut[k], curl) + TOE_ALONG * Math.max(0.0F, follow);
                float pr = (float) Math.toRadians(pd);
                float[] d = qRotate(follows, new float[] {hx * (float) Math.cos(pr), -(float) Math.sin(pr), hz * (float) Math.cos(pr)});
                aim(pose, sh, bones[k], sh.dir(bones[k], bones[k + 1]), d[0], d[1], d[2]);
            }
            // the claw itself hooked down off the last joint
            float claw = lerp(lerp(flat[3], open[3], spread), shut[3], curl) - lerp(lerp(flat[2], open[2], spread), shut[2], curl);
            float[] across = qRotate(follows, new float[] {-hz, 0.0F, hx});
            float[] pq = globalQ(pose, bones[2]);
            float[] local = qRotate(qConj(pq), across);
            turn(pose, bones[3], -claw, local[0], local[1], local[2]);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the tail

    /** The most a tail joint bends from the one before it (degrees); its droop in the air (the way's y). */
    static final float TAIL_BEND = 26.0F;
    static float TAIL_DROP = -0.04F;
    /** 4.1.3: the tail's serpent wave: how fast it runs (radians a second) hovering and flying, how wide at the tip, how many S along it. */
    static float TAIL_RUN_HOVER = 1.4F;
    static float TAIL_RUN_FLY = 2.4F;
    static float TAIL_SNAKE = 0.42F;
    static float TAIL_WAVES = 1.1F;
    /** The S it lies in along the ground (the way's sideways share at its widest). */
    static float TAIL_S = 0.55F;

    /**
     * 4.1.3: the ground's height (model space) under it now: on the ground under its toes; in the air {@link Motion#below} under where
     * the game stands it (its chest {@link #chestHeight} over the player's feet), so the tail hangs and trails down to the real ground
     * (it was kept over its talons in the air: it could never hang below its feet).
     */
    static float floor(DragonModel m, Shape sh, DragonPose pose, Motion mo, float t) {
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
     * The tail laid along a line, each joint aimed down its own way: in the air streaming back from the body (4.1.3: hanging, hovering), a serpent's wave
     * running down it, swinging out against the turns and the climbs (the springs); in the landing's stall pressed down as a brake; on the ground going
     * down to the ground behind the legs and along it, swaying slowly, crawling in an S as it walks, the flame end lifted.
     */
    static void tail(Shape sh, DragonPose pose, Motion mo, float air, float t, float ground) {
        int n = sh.tail.length;
        float[] g = pose.global;
        // the body's backward way (its rest -Y as the root turns it now) and its across way
        float[] rq = globalQ(pose, sh.root);
        float[] backDir = qRotate(rq, new float[] {0.0F, -1.0F, 0.0F});
        float[] upDir = qRotate(rq, new float[] {0.0F, 0.0F, 1.0F});
        // the ground where its toes stand now (the body bobs with each step: a fixed height let the tail sink); 4.1.3: in the air the
        // real ground below (ItsuForm.floor)
        float floor = ground + 0.08F;
        float[] acrossDir = qRotate(rq, new float[] {1.0F, 0.0F, 0.0F});
        float px = g[sh.tail[0] * 12 + 3];
        float py = g[sh.tail[0] * 12 + 7];
        float pz = g[sh.tail[0] * 12 + 11];
        float[] prev = null;
        Springs sp = mo.springs;
        float wave = t * 1.7F; // steady (seconds x a rate that eased with the speed jumped it about)
        float crawl = mo.stride * 1.2F + t * 0.5F;
        for (int i = 0; i < n; i++) {
            int b = sh.tail[i];
            int next = i + 1 < n ? sh.tail[i + 1] : sh.flameBase;
            float len = sh.dist(b, next);
            float u = i / (float) (n - 1);
            float radius = 0.55F - 0.35F * u;
            // ---- the air: back along the body, a little low, a slow wave; pressed down in the stall
            float swingYaw = (float) Math.toRadians(sp.yaw(Math.min(i * sp.tailYaw.length / n, sp.tailYaw.length - 1)));
            float swingPitch = (float) Math.toRadians(sp.pitch(Math.min(i * sp.tailPitch.length / n, sp.tailPitch.length - 1)));
            // 4.1.3 (the owner: "the body overall is stiff"; the anime: its tail a thin serpent): a wave running down it to its tip,
            // across and (less) up and down, growing toward the tip; slow and wide hovering (hanging), quicker and flatter flying
            float hov = 1.0F - smooth(mo.speed / 0.5F);
            float run = t * lerp(TAIL_RUN_FLY, TAIL_RUN_HOVER, hov);
            float amp = (0.06F + TAIL_SNAKE * u) * lerp(0.75F, 1.25F, hov) * (1.0F - 0.5F * mo.glide);
            float across = amp * (float) Math.sin(run - u * TAIL_WAVES * 6.2832F);
            float upDown = 0.45F * amp * (float) Math.sin(run * 0.8F - u * TAIL_WAVES * 5.0F + 1.3F);
            float drop = TAIL_DROP * (1.0F - hov) - 0.5F * mo.flare;
            float ax = backDir[0] + acrossDir[0] * across + upDir[0] * upDown;
            float ay = backDir[1] * lerp(0.4F, 1.0F, hov) + acrossDir[1] * across + upDir[1] * upDown + drop;
            float az = backDir[2] + acrossDir[2] * across + upDir[2] * upDown;
            // the swing after the turns (about the world's up) and the climbs
            float cy = (float) Math.cos(swingYaw);
            float sy = (float) Math.sin(swingYaw);
            float rx = ax * cy + az * sy;
            float rz = -ax * sy + az * cy;
            ax = rx;
            az = rz;
            ay += (float) Math.sin(swingPitch) * -1.0F;
            // ---- the ground: down behind the legs to the ground, then along it; swaying, crawling in an S walking
            float sway = (0.3F + 0.5F * u) * (mo.walk * (float) Math.sin(crawl - u * 7.0) + (1.0F - mo.walk) * 0.45F * (float) Math.sin(t * 0.5
                - u * 3.5)) + TAIL_S * (float) Math.sin(u * Math.PI * 1.6);
            float gx = sway;
            float gy;
            float gz = 1.0F;
            if (py > floor + radius + 0.08F) {
                gy = -(0.55F + 0.6F * (1.0F - u));
            } else {
                gy = 0.9F * (floor + radius - py);
            }
            if (i >= n - 3) {
                gy += 0.22F * (i - (n - 4)) * (0.6F + 0.4F * (float) Math.sin(t * 1.9)); // the flame end lifted, curling
            }
            float tx = lerp(gx, ax, air);
            float ty = lerp(gy, ay, air);
            float tz = lerp(gz, az, air);
            float tl = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            tx /= tl;
            ty /= tl;
            tz /= tl;
            if (prev != null) {
                float cos = tx * prev[0] + ty * prev[1] + tz * prev[2];
                float lim = (float) Math.cos(Math.toRadians(TAIL_BEND));
                if (cos < lim) {
                    float ox = tx - prev[0] * cos;
                    float oy = ty - prev[1] * cos;
                    float oz = tz - prev[2] * cos;
                    float ol = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
                    float sn = (float) Math.sin(Math.toRadians(TAIL_BEND));
                    if (ol > 1.0E-6F) {
                        tx = prev[0] * lim + ox / ol * sn;
                        ty = prev[1] * lim + oy / ol * sn;
                        tz = prev[2] * lim + oz / ol * sn;
                    }
                }
            }
            // never through the ground: a segment heading down ends on it at the lowest (its thickness over it)
            // the flame end carried clear (4.3.4: the owner's terminal flame burst hangs its lobes round the tip)
            float lowest = floor + radius * 0.6F + (i >= n - 3 ? 0.3F * (i - (n - 4)) : 0.0F);
            if (py + ty * len < lowest) {
                float ny = Math.max(-1.0F, Math.min(1.0F, (lowest - py) / len));
                float hz = (float) Math.sqrt(Math.max(0.0F, 1.0F - ny * ny));
                float hh = (float) Math.sqrt(tx * tx + tz * tz);
                if (hh > 1.0E-6F) {
                    tx = tx / hh * hz;
                    tz = tz / hh * hz;
                } else {
                    tz = hz;
                }
                ty = ny;
            }
            prev = new float[] {tx, ty, tz};
            // 4.3.4: its fin up (the world's up on the ground, the back's in the air)
            float[] dorsal = qRotate(rq, new float[] {0.0F, 0.0F, 1.0F});
            float[] up = norm(dorsal[0] * air, 1.0F - air + dorsal[1] * air, dorsal[2] * air);
            aimFin(pose, sh, i, b, next, new float[] {tx, ty, tz}, up);
            px += tx * len;
            py += ty * len;
            pz += tz * len;
        }
        // the flame at its end licking up (and streaming back in the wind)
        float wind = air * (0.4F + 0.6F * mo.speed);
        float[] back = qRotate(rq, new float[] {0.0F, -1.0F, 0.0F});
        aim(pose, sh, sh.flameBase, sh.dir(sh.flameBase, sh.flameTip), back[0] * wind * 1.4F + 0.08F * (float) Math.sin(t * 3.1),
            1.0F - wind * 0.4F, back[2] * wind * 1.4F + 0.08F * (float) Math.cos(t * 2.7));
    }

    // ------------------------------------------------------------------------------------------------------------------ the mane

    /**
     * The mane's hair alive (the owner: "the hair, again, is stiff instead of having animations that I specifically asked for multiple
     * times"): each lock hangs by its weight whatever the head does (each joint drawn more toward the world's down the further down the
     * lock), blown back by the wind of its going, its root a spring thrown by the turns, the climbs and the speed's changes, and a slow
     * sway running down each lock out of step with its neighbours.
     */
    static void hair(Shape sh, DragonPose pose, Motion mo, float t) {
        Springs sp = mo.springs;
        float air = 1.0F - mo.perch;
        float wind = (air * (0.35F + 0.65F * mo.speed) + mo.perch * mo.walk * 0.25F) * (1.0F - 0.45F * mo.dive);
        for (int r = 0; r < sh.mane.length; r++) {
            int root = sh.mane[r];
            float sx = sp.hairX[r % sp.hairX.length];
            float sz = sp.hairZ[r % sp.hairZ.length];
            turn(pose, root, sx, 1, 0, 0);
            turn(pose, root, sz, 0, 0, 1);
        }
        // the owner's sculpted mane: every piece a little alive on its pivot, out of step with its neighbours, laid back by the wind of
        // the flight (about its across axis: its tip back toward +z)
        for (int i = 0; i < sh.sculpted.length; i++) {
            int b = sh.sculpted[i];
            float ph = 6.2832F * hash(b * 37 + 11);
            turn(pose, b, SCULPT_SWAY * (float) Math.sin(t * 1.6F + ph) - SCULPT_WIND * wind, 1, 0, 0);
            turn(pose, b, SCULPT_SWAY * 0.7F * (float) Math.sin(t * 1.1F + ph * 1.3F), 0, 0, 1);
        }
        // the world's down and the wind (backward: the body's travel) in model space
        float[] rq = globalQ(pose, sh.root);
        float[] back = qRotate(rq, new float[] {0.0F, -1.0F, 0.0F});
        for (int k = 0; k < sh.locks.length; k++) {
            int[] lock = sh.locks[k];
            // the whole mane sways as one (its undercoat is woven between locks of different roots: out of step they tore it),
            // each lock only a little its own
            int root = 0;
            for (int r = 0; r < sh.mane.length; r++) {
                if (sh.mane[r] == sh.parent[lock[0]]) {
                    root = r;
                }
            }
            float ph = 0.08F * hash(k * 131 + 17) + 0.0F * root;
            for (int j = 0; j < 3; j++) {
                int b = lock[j];
                int to = j < 2 ? lock[j + 1] : -1;
                float[] rest = to >= 0 ? sh.dir(b, to) : sh.dir(sh.parent[b], b);
                float[] pq = globalQ(pose, sh.parent[b]);
                float[] carried = qRotate(pq, rest);
                if (sh.remadeMane) {
                    // after 4.8.2, the remade mane: straight hair, hanging by its weight whatever the head does (each joint mostly to
                    // the world's down, a little of the head's tilt kept at the root), laid back by the wind of its flight as it gathers
                    // speed (hovering, it hangs), a slow sway down each lock
                    float g = MANE_WEIGHT[j];
                    float own = 0.8F + 0.4F * hash(k * 71 + 5);
                    float blow = own * MANE_WIND * (air * (0.04F + 0.96F * mo.speed) * (1.0F - 0.45F * mo.dive) + mo.perch * mo.walk * 0.12F);
                    // the flutter: each lock rippling in the wind, out of step with its neighbours, more the faster it goes
                    float flutter = MANE_SWAY * (1.0F + MANE_FLUTTER * blow) * (j + 1);
                    float sx = flutter * (float) Math.sin(t * (1.3 + 5.0 * blow) + ph * 40.0F - j * 0.9);
                    float sz = flutter * 0.6F * (float) Math.sin(t * (0.9 + 3.5 * blow) + ph * 53.0F - j * 0.7);
                    float sy = flutter * 0.8F * blow * (float) Math.sin(t * (1.1 + 6.0 * blow) + ph * 29.0F - j * 1.1);
                    // the wind of its going: it flies along its own -z (the clips pitch its body under the root, so the root's down
                    // is no guide to it), the wind toward +z
                    aim(pose, sh, b, rest, carried[0] * (1.0F - g) + sx, carried[1] * (1.0F - g) - g + sy, carried[2] * (1.0F - g) + blow + sz);
                    continue;
                }
                float wgt = HAIR_HANG[j];
                float sway = HAIR_SWAY * (j + 1) * (float) Math.sin(t * 1.7 + ph - j * 0.9);
                float swayZ = HAIR_SWAY * 0.7F * (j + 1) * (float) Math.sin(t * 1.1 + ph * 1.3 - j * 0.7);
                // in the air the wind of its going lays the mane back along the neck; standing it hangs
                float fall = 1.0F - 0.75F * air;
                float blow = wind * HAIR_WIND;
                float dx = carried[0] + wgt * (back[0] * blow) + sway;
                float dy = carried[1] + wgt * (-fall + back[1] * blow);
                float dz = carried[2] + wgt * (back[2] * blow) + swayZ;
                aim(pose, sh, b, rest, dx, dy, dz);
            }
        }
    }

    /** After 4.8.2, the remade mane: how much each joint hangs to the world's down (the rest the head's tilt), the wind, the sway. */
    static final float[] MANE_WEIGHT = {0.7F, 0.85F, 0.95F};
    static float MANE_WIND = 1.7F;
    static float MANE_SWAY = 0.025F;
    /** How much more the remade mane's locks ripple in the wind (times the wind's push). */
    static float MANE_FLUTTER = 3.0F;

    /** How much each joint of a lock is drawn to the world's down (and the wind): its root least. */
    static final float[] HAIR_HANG = {0.1F, 0.22F, 0.36F};
    /** The sculpted mane's idle sway and how far the wind of its flight lays it back (degrees). */
    static float SCULPT_SWAY = 3.0F;
    static float SCULPT_WIND = -22.0F;
    /** How hard the wind of its flight blows the mane back. */
    static float HAIR_WIND = 2.4F;
    /** The mane's idle sway (a lock's last joint about three times this: a few degrees, all the mane together). */
    static float HAIR_SWAY = 0.05F;

    // ------------------------------------------------------------------------------------------------------------------ the ribbon

    /**
     * The black ribbon (the owner: "The Ribbon should have ALWAYS A PERFECT SHAPE", with the drawing of its one clean arch): never bent,
     * never moved apart; the whole arch held upright as modelled (the body's pitch undone at its root), its place carried with the top of
     * the neck at the rest offset from it, so the head stays framed in it as the owner's file has it (and so in front of the wings).
     */
    static void ribbon(Shape sh, DragonPose pose) {
        int a = sh.halo;
        if (a < 0) {
            return;
        }
        // 4.3.4 (the owner's new ribbon: an arch round the neck and the head, its legs at the fiery collar): carried as one piece round
        // the neck as it is now: the rest neck's line (its base to the head) turned onto the posed neck's, the arch's face turned as the
        // chest faces; placed off the neck's base as it was at rest. Never bent.
        int base = sh.neck[0];
        // the neck's line: its base to its middle (upright at rest: the head itself is turned aside in the owner's file)
        int mid = sh.neck[RIBBON_NECK];
        float[] g = pose.global;
        float[] now = norm(g[mid * 12 + 3] - g[base * 12 + 3], g[mid * 12 + 7] - g[base * 12 + 7], g[mid * 12 + 11] - g[base * 12 + 11]);
        float[] rest = norm(sh.rx(mid) - sh.rx(base), sh.ry(mid) - sh.ry(base), sh.rz(mid) - sh.rz(base));
        float[] cq = globalQ(pose, sh.chest);
        float[] face = qRotate(cq, new float[] {0.0F, 0.0F, 1.0F});
        float[] r = frame(rest, new float[] {0.0F, 0.0F, 1.0F}, now, face);
        float[] off = qRotate(r, new float[] {sh.rx(a) - sh.rx(base), sh.ry(a) - sh.ry(base), sh.rz(a) - sh.rz(base)});
        float wx = g[base * 12 + 3] + off[0];
        float wy = g[base * 12 + 7] + off[1];
        float wz = g[base * 12 + 11] + off[2];
        // never into the ground (lifted whole: its arch stays its arch): its lowest joint as it is turned now clear of the real ground
        // (on the ground where its toes stand; in the air the ground under it: in flight the toes are no ground)
        float low = 0.0F;
        for (int b = 0; b < sh.group.length; b++) {
            if (sh.group[b] == GR_RIBBON || sh.group[b] == GR_FIRE && sh.isAbove(b, a)) {
                float[] o = qRotate(r, new float[] {sh.rx(b) - sh.rx(a), sh.ry(b) - sh.ry(a), sh.rz(b) - sh.rz(a)});
                low = Math.min(low, o[1]);
            }
        }
        wy = Math.max(wy, sh.floorNow + RIBBON_CLEAR + RIBBON_TIP - low);
        float[] pq = globalQ(pose, sh.parent[a]);
        System.arraycopy(qMul(qConj(pq), r), 0, pose.q, a * 4, 4);
        int p = sh.parent[a];
        float[] d = qRotate(qConj(pq), new float[] {wx - g[p * 12 + 3], wy - g[p * 12 + 7], wz - g[p * 12 + 11]});
        float sc = (float) Math.sqrt(g[p * 12] * g[p * 12] + g[p * 12 + 4] * g[p * 12 + 4] + g[p * 12 + 8] * g[p * 12 + 8]);
        pose.t[a * 3] = d[0] / Math.max(sc, 1.0E-4F);
        pose.t[a * 3 + 1] = d[1] / Math.max(sc, 1.0E-4F);
        pose.t[a * 3 + 2] = d[2] / Math.max(sc, 1.0E-4F);
    }

    // ------------------------------------------------------------------------------------------------------------------ the change

    /** Each group grown in the change: the ribbon alight from nothing, the wings, the neck and the legs to their size, the tail unrolling. */
    static void grow(DragonPose pose, Shape sh, Motion mo) {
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

    /**
     * The black ribbon drawn in toward its root by {@code k} (0 gone, 1 itself): it snaps alight in the change as a whole (its shape kept,
     * only its size).
     */
    public static void ribbonGrown(Shape sh, DragonPose pose, int part, float[] pos, float k) {
        if (sh.kind[part] != RIBBON) {
            return;
        }
        // 4.3.4: the owner's new ribbon as they made it (fit() drew the old one in round the head)
        if (k >= 1.0F) {
            return;
        }
        float[] g = pose.global;
        float cx = g[sh.halo * 12 + 3];
        float cy = g[sh.halo * 12 + 7];
        float cz = g[sh.halo * 12 + 11];
        for (int v = 0; v < pos.length / 3; v++) {
            pos[v * 3] = cx + (pos[v * 3] - cx) * k;
            pos[v * 3 + 1] = cy + (pos[v * 3 + 1] - cy) * k;
            pos[v * 3 + 2] = cz + (pos[v * 3 + 2] - cz) * k;
        }
    }

    /**
     * 4.1.2 (the owner, of the ribbon in flight seen from behind: "also look at the ribbon it's completely off", with a green arch drawn
     * where it belongs: narrow and tall, hugging the head, its top just over the mane, its sides straight down close by the head and the
     * neck, its legs ending at the fiery collar): the arch (every ribbon part but the cream cloud collar) drawn in, as one rigid piece:
     * narrowed by {@link #RIBBON_SX} about its middle, which is put over the head, shortened by {@link #RIBBON_SY} from its top, which is
     * put {@link #RIBBON_OVER} over the head (whatever the neck does), thinned front to back by {@link #RIBBON_SZ}. Its shape is still its own, only its size.
     */
    static void fit(Shape sh, DragonPose pose, int part, float[] pos) {
        if (sh.collar[part]) {
            return;
        }
        float[] g = pose.global;
        int h = sh.halo;
        float midX = g[h * 12 + 3] + sh.ribbonMidX;
        float topY = g[h * 12 + 7] + sh.ribbonTop;
        float midZ = g[h * 12 + 11] + sh.ribbonMidZ;
        float toX = g[sh.head * 12 + 3] + RIBBON_SHIFT;
        float toY = g[sh.head * 12 + 7] + RIBBON_OVER;
        // its legs' tips never into the ground (lifted whole): the real ground (4.1.5: under the talons in the air, it lifted the arch
        // off the head in a dive)
        float low = toY + (sh.ribbonLow - sh.ribbonTop) * RIBBON_SY;
        if (low < sh.floorNow + RIBBON_CLEAR) {
            toY += sh.floorNow + RIBBON_CLEAR - low;
        }
        for (int v = 0; v < pos.length / 3; v++) {
            pos[v * 3] = toX + (pos[v * 3] - midX) * RIBBON_SX;
            pos[v * 3 + 1] = toY + (pos[v * 3 + 1] - topY) * RIBBON_SY;
            pos[v * 3 + 2] = midZ + (pos[v * 3 + 2] - midZ) * RIBBON_SZ;
        }
    }

    /**
     * 4.1.2: the ribbon's arch drawn in: across, up, front to back; its middle's shift across from the head; its top (its mantle's) this
     * far over the head's joint (just over the mane's top).
     */
    public static float RIBBON_SX = 0.5F;
    public static float RIBBON_SY = 0.7F;
    public static float RIBBON_SZ = 0.65F;
    static float RIBBON_SHIFT = 0.0F;
    static float RIBBON_OVER = 1.7F;

    static void scale(DragonPose pose, int bone, float s) {
        s = Math.max(0.001F, s);
        pose.s[bone * 3] = s;
        pose.s[bone * 3 + 1] = s;
        pose.s[bone * 3 + 2] = s;
    }

    // ------------------------------------------------------------------------------------------------------------------ places

    /**
     * Where it stands (model space): under its feet (the lowest of its toes' joints, less a toe's depth: the ground) at the middle
     * between its two feet. In the air the same point, under its talons.
     */
    public static void footing(Shape sh, DragonPose pose, float[] out) {
        float[] g = pose.global;
        float low = Float.MAX_VALUE;
        for (int s = 0; s < 2; s++) {
            for (int c = 0; c < 4; c++) {
                for (int k = 0; k < 3; k++) {
                    low = Math.min(low, g[sh.toes[s][c][k] * 12 + 7]);
                }
            }
        }
        int a = sh.leg[0][2];
        int b = sh.leg[1][2];
        out[0] = (g[a * 12 + 3] + g[b * 12 + 3]) * 0.5F;
        out[1] = low - TOE_DEPTH;
        out[2] = (g[a * 12 + 11] + g[b * 12 + 11]) * 0.5F;
    }

    /** How far a toe's underside lies below its joints (units). */
    static final float TOE_DEPTH = 0.2F;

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

    /**
     * Its mouth now (the owner: "The moves are not centered. Like, they're not in the beak"): {@code out} gets the point between its jaws
     * near the beak's tip (0..2, model space) and the beak's way (3..5, unit): every move from the mouth comes out of the beak.
     */
    public static void mouth(Shape sh, DragonPose pose, float[] out) {
        // 4.1.2 (the owner: "the beam is still off too", their screenshot: the charge's ball over the forehead, not in the beak): the
        // middle of the gape, between the upper beak and the open lower jaw (each carried by its own bone), set back from the tip into
        // the mouth (MOUTH_IN): it opens with the jaw, so the ball and the beam sit in the open beak
        float[] up = new float[3];
        float[] low = new float[3];
        carried(sh, pose, sh.head, sh.mouthUp, up);
        carried(sh, pose, sh.jaw >= 0 ? sh.jaw : sh.head, sh.mouthLow, low);
        out[0] = (up[0] + low[0]) * 0.5F;
        out[1] = (up[1] + low[1]) * 0.5F;
        out[2] = (up[2] + low[2]) * 0.5F;
        float[] hq = globalQ(pose, sh.head);
        float[] d = qRotate(hq, BEAK);
        out[3] = d[0];
        out[4] = d[1];
        out[5] = d[2];
    }

    /** 4.1.2: how wide the beak gapes now at the mouth's middle (model units: the upper beak to the lower jaw there). */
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

    /**
     * 4.1.2: the mouth's middle at rest: about 60% of the way along the lower jaw from its hinge (Jaw at 1.35, 7.68, -1.39; its teeth out
     * to 3.14, 7.35, -2.26), between the lower and the upper teeth's rows.
     */
    static final float[] MOUTH_IN = {2.62F, 7.57F, -1.74F};
    /**
     * 4.3.6 (the owner's GIFs: the Enormous Bite barely moved): the bite's lean of the body (degrees, at the lunge's height; it rears
     * back a quarter of it first), its step forward (units) and each neck joint's throw forward (degrees at the base, none at the head).
     */
    static float BITE_LEAN = -9.0F;
    static float BITE_STEP = 1.1F;
    static float BITE_NECK = 6.0F;
    /** 4.3.6: how far the jaws open for the Yokai Beam (shares of the owner's widest beak): as it starts to gather, full, pouring. */
    static float CHARGE_GAPE = 0.7F;
    static float BEAM_GAPE = 1.35F;
    /** 4.3.6: how far along the teeth's rows the mouth's middle is (a share of their length from the hinge). */
    static final float MOUTH_ALONG = 0.88F;

    // ------------------------------------------------------------------------------------------------------------------ the fold

    /**
     * 4.0.5's folded feathers laid after skinning, vertex by vertex. 4.3.4: the owner's feathers are chains of bones now and are laid by
     * their bones ({@link #wing}): nothing is left to do here (kept for the renderer's and the previews' calls).
     */
    public static void fold(Shape sh, DragonPose pose, Motion mo, int part, float[] pos, float[] nrm) {
    }

    /** A quaternion as a rotation matrix (row-major 3 x 3). */
    static float[] rotation(float[] q) {
        float x = q[0];
        float y = q[1];
        float z = q[2];
        float w = q[3];
        return new float[] {1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w), 2 * (x * y + z * w), 1 - 2 * (x * x + z * z),
            2 * (y * z - x * w), 2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)};
    }

    /**
     * 4.0.8 (the owner: "the yokai beam is still off"): where its mouth is from the point the game anchors it at (the player's feet: on
     * the ground the ground under its toes, in the air {@link #chestHeight} under its chest, as client/itsumade/ItsuFx places it), in
     * blocks along its own axes (+x its right, +y up, -z ahead; turn it by the body's facing), and the beak's way, posed as it pours the
     * Yokai Beam ({@code ground}, looking {@code look} degrees, the game's: + down). The server starts the beam there, so what burns and
     * blows up is where the beak is drawn (it guessed 5 ahead and 6.2 up: the old model's).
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

    /** The point the game anchors it at (model space), posed as {@code mo}: on the ground under its toes, in the air chestHeight under its chest. */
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
     * After 4.8.2 (the owner: "when you're on the floor, you can clearly tell that the camera angle does not reflect the size of the
     * creature. It's like you're just playing as a normal player ... Take the example of the dragon. The dragon does it right. The camera
     * is well placed"): the middle of its brow between the eyes, at rest (model space): the middle of the teal marking on the Painted
     * Head (found by its colour in the atlas), on the beak's midline (MOUTH_IN's z). The first-person camera sits there
     * (client/itsumade/ItsuFx.camera).
     */
    static final float[] EYE = {1.97F, 7.73F, -1.76F};

    /**
     * After 4.8.2: the remade fire's places as {@code pose} carries them (model space): the arch's points ({@code arch}, x y z each, one
     * end over the top to the other: Shape.archBones' pivots), and each flame's root, its way (unit) and its length ({@code roots},
     * {@code ways}, {@code sizes}: Shape.fireBone's).
     */
    public static void flames(Shape sh, DragonPose pose, float[] arch, float[] roots, float[] ways, float[] sizes) {
        float[] g = pose.global;
        ring(sh, pose, arch, sh.archBones.length);
        float[] r = new float[3];
        float[] tip = new float[3];
        for (int i = 0; i < sh.fireBone.length; i++) {
            carried(sh, pose, sh.fireBone[i], sh.fireRoot[i], r);
            carried(sh, pose, sh.fireBone[i], sh.fireTip[i], tip);
            float dx = tip[0] - r[0];
            float dy = tip[1] - r[1];
            float dz = tip[2] - r[2];
            float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            roots[i * 3] = r[0];
            roots[i * 3 + 1] = r[1];
            roots[i * 3 + 2] = r[2];
            ways[i * 3] = l > 1.0E-6F ? dx / l : 0.0F;
            ways[i * 3 + 1] = l > 1.0E-6F ? dy / l : 1.0F;
            ways[i * 3 + 2] = l > 1.0E-6F ? dz / l : 0.0F;
            sizes[i] = l;
        }
    }

    /**
     * 4.8.4 (the owner: "the fucking ribbon is still misshapen. Do you not understand the concept of a nice ring? ... it's misplaced and
     * it's too fucking big", with a drawing: a ring close round the head and its mane, down to its sides): the arch's {@code count}
     * points (model space, one end over the top to the other) on a ring round the head, in the plane square to the beak's way (its up
     * the world's, so it never rolls with the head): its middle {@link #RING_BACK} behind the head's pivot and {@link #RING_DOWN} under
     * it, {@link #RING_WIDE} out to each side and {@link #RING_HIGH} over the crown, from {@link #RING_SPAN} degrees round one side over
     * the top to as far round the other. It goes where the head goes. Was the owner's aura bones (wider than the wings' roots, a third
     * of its height over the head, off to its right).
     */
    static void ring(Shape sh, DragonPose pose, float[] arch, int count) {
        float[] g = pose.global;
        int h = sh.head;
        float[] eye = new float[3];
        carried(sh, pose, h, EYE, eye);
        float hx = g[h * 12 + 3];
        float hy = g[h * 12 + 7];
        float hz = g[h * 12 + 11];
        float fx = eye[0] - hx;
        float fz = eye[2] - hz;
        float fl = (float) Math.sqrt(fx * fx + fz * fz);
        if (fl < 1.0E-5F) {
            fx = 0.0F;
            fz = -1.0F;
        } else {
            fx /= fl;
            fz /= fl;
        }
        // across: square to the (level) beak's way; up: the world's
        float ax = -fz;
        float az = fx;
        float cx = hx - fx * RING_BACK;
        float cy = hy - RING_DOWN;
        float cz = hz - fz * RING_BACK;
        for (int i = 0; i < count; i++) {
            double a = Math.toRadians(-RING_SPAN + 2.0 * RING_SPAN * i / Math.max(1, count - 1));
            float across = (float) Math.sin(a) * RING_WIDE;
            float up = (float) Math.cos(a) * RING_HIGH;
            arch[i * 3] = cx + ax * across;
            arch[i * 3 + 1] = cy + up;
            arch[i * 3 + 2] = cz + az * across;
        }
    }

    /** The ring round the head (model units): behind the head's pivot, under it, out to each side, over it, and how far round it goes. */
    static final float RING_BACK = 0.9F;
    static final float RING_DOWN = 0.5F;
    static final float RING_WIDE = 1.9F;
    static final float RING_HIGH = 2.1F;
    static final float RING_SPAN = 142.0F;

    /** Its brow between the eyes as {@code pose} carries it now (model space). */
    public static float[] eyeNow(Shape sh, DragonPose pose) {
        float[] eye = new float[3];
        carried(sh, pose, sh.head, EYE, eye);
        return eye;
    }

    /**
     * Where its eyes are from the point the game anchors it at (as {@link #mouthOffset}: blocks along its own axes, +x its right, +y
     * up, -z ahead; turn it by the body's facing), standing ({@code ground}) or hovering, looking ahead: their middle over its idle
     * ({@link #EYE_SAMPLES} poses {@link #EYE_STEP} s apart; the idle sways the head a block and a half and bobs it one), on its body's
     * midline (a camera there never sways).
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
            carried(sh, pose, sh.head, EYE, eye);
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
     * The fire alive (the owner: "All fire should feel alive, not particles, the actual model should act like Tori Tori No Mi"): after
     * skinning, each vertex of a fire part (the tail's mane down its back, its flicks, the ruff and the collar's flames, the tail's end)
     * licks up the world's up ({@code upX..upZ} in model space), ripples out along its normal in waves running out to the tips and
     * flickers out of step with its neighbours, its root still, its tips most; blown back by the wind of the flight. 4.0.9: the black
     * ribbon's fire the same (its horns and curls licking, its mantle's surface rippling; its arch as a whole never bent: the bones hold
     * it rigid, only its surface burns); the mane moves by its bones. {@code alive} scales it (the change lights it).
     */
    public static void flow(Shape sh, int part, float[] pos, float[] nrm, float seconds, float upX, float upY, float upZ, float windX,
                            float windY, float windZ, float wind, float alive) {
        float[] reach = sh.reach[part];
        if (reach == null || alive <= 0.0F) {
            return;
        }
        float[] ph = sh.phase[part];
        int nv = reach.length;
        float t = seconds;
        // 4.0.9: the ribbon's mantle burns round its line: each ring's mean move taken back off it (its arch never bent)
        boolean held = part == sh.mantle;
        float sx = 0.0F;
        float sy = 0.0F;
        float sz = 0.0F;
        for (int v = 0; v < nv; v++) {
            if (held && v % MANTLE_RING == 0 && v > 0) {
                hold(pos, v - MANTLE_RING, sx, sy, sz);
                sx = 0.0F;
                sy = 0.0F;
                sz = 0.0F;
            }
            float r = reach[v];
            if (r <= 0.0F) {
                continue;
            }
            float p = ph[v];
            float nx = nrm[v * 3];
            float ny = nrm[v * 3 + 1];
            float nz = nrm[v * 3 + 2];
            float k = r * (float) Math.sqrt(r);
            float lick = 0.11F + 0.08F * (float) Math.sin(t * 7.3 + p * 31.0 - r * 4.0);
            float ripple = 0.06F * (float) Math.sin(t * 11.0 + p * 17.0 - r * 7.0);
            float flick = 0.035F * (float) Math.sin(t * 17.0 + p * 53.0 + r * 3.0);
            float dx = (upX * lick + nx * ripple + windX * wind * 0.1F) * k + flick * k * nz;
            float dy = (upY * lick + ny * ripple + windY * wind * 0.1F) * k;
            float dz = (upZ * lick + nz * ripple + windZ * wind * 0.1F) * k - flick * k * nx;
            pos[v * 3] += dx * alive;
            pos[v * 3 + 1] += dy * alive;
            pos[v * 3 + 2] += dz * alive;
            sx += dx * alive;
            sy += dy * alive;
            sz += dz * alive;
        }
        if (held && nv >= MANTLE_RING) {
            hold(pos, nv - MANTLE_RING, sx, sy, sz);
        }
    }

    /** The ribbon mantle's tube: points a ring (the bake keeps 12 of the owner's). */
    public static final int MANTLE_RING = 12;

    /** A ring of the mantle from {@code from} moved back by its mean move (sum / ring). */
    static void hold(float[] pos, int from, float sx, float sy, float sz) {
        float k = 1.0F / MANTLE_RING;
        for (int u = from; u < from + MANTLE_RING; u++) {
            pos[u * 3] -= sx * k;
            pos[u * 3 + 1] -= sy * k;
            pos[u * 3 + 2] -= sz * k;
        }
    }

    /**
     * The fire's heat at a vertex (0 to 1): bright bands running out along each flame to its tips (its colour toward white-gold; 4.0.9:
     * the black ribbon's toward its violet glow, {@link #RIBBON_GLOW}).
     */
    public static float heat(Shape sh, int part, int v, float seconds) {
        float[] reach = sh.reach[part];
        if (reach == null || sh.kind[part] != FIRE && sh.kind[part] != RIBBON) {
            return 0.0F;
        }
        float r = reach[v];
        float band = 0.5F + 0.5F * (float) Math.sin(seconds * 6.0 - r * 9.0 + sh.phase[part][v] * 20.0);
        if (sh.kind[part] == RIBBON) {
            // black: only thin glints of its glow running out along its tongues, none at their roots
            float b4 = band * band * band * band;
            return clamp(b4 * 0.8F * r);
        }
        return clamp((1.0F - r) * 0.3F + band * band * band * 0.5F * (0.3F + 0.7F * r));
    }

    /** 4.0.9: the black fire's heat colour (r, g, b added at full heat): a deep violet glow running along its tongues. */
    public static final float[] RIBBON_GLOW = {0.26F, 0.05F, 0.40F};

    /**
     * The owner (after 4.8.2: "The arch is meant to be black flames, not purple"): the black ribbon's colour from the model's ({@code
     * r, g, b}) and its {@code heat}: taken down to a near black (its own light and dark kept, its purple gone), only a faint smoky sheen
     * running along its tongues as they burn; into out.
     */
    public static void ribbonColour(float r, float g, float b, float heat, float[] out) {
        float lum = 0.3F * r + 0.55F * g + 0.15F * b;
        float base = BLACK_FLAME * lum;
        out[0] = Math.min(1.0F, base + heat * BLACK_SHEEN[0]);
        out[1] = Math.min(1.0F, base + heat * BLACK_SHEEN[1]);
        out[2] = Math.min(1.0F, base * 1.08F + heat * BLACK_SHEEN[2]);
    }

    /** How much of the model's lightness the black flames keep, and their burning sheen (a cold smoky grey, never violet). */
    static final float BLACK_FLAME = 0.16F;
    static final float[] BLACK_SHEEN = {0.10F, 0.10F, 0.12F};

    // ------------------------------------------------------------------------------------------------------------------ the gust

    public static final float GUST_RAISE = 0.35F;
    public static final float GUST_FLAP = 0.5F;
    static final float GUST_HIGH = 60.0F;
    /** 4.1.8: hovering, the gust's wings drawn back behind it and raised high, and the clap forward (degrees). */
    static float GUST_UP_BACK = 45.0F;
    static float GUST_UP_RAISE = 70.0F;
    static float GUST_UP_CLAP = -62.0F;
    static final float GUST_LOW = -70.0F;

    /** The Wind Gust's wing lift (degrees, + up) {@code u} through its run: raised high and spread, one huge flap down, let back. */
    static float gustLift(float u) {
        if (u < GUST_RAISE) {
            return GUST_HIGH * smooth(u / GUST_RAISE);
        }
        if (u < GUST_FLAP) {
            return GUST_HIGH + (GUST_LOW - GUST_HIGH) * outQuad((u - GUST_RAISE) / (GUST_FLAP - GUST_RAISE));
        }
        return GUST_LOW * (1.0F - smooth((u - GUST_FLAP - 0.12F) / (1.0F - GUST_FLAP - 0.12F)));
    }

    /** How much of its pose the gust takes {@code u} through it (fading back in at the end). */
    static float gustWeight(float u) {
        if (u < 0.0F || u > 1.0F) {
            return 0.0F;
        }
        return Math.min(smooth(u / 0.12F), 1.0F - smooth((u - 0.8F) / 0.2F));
    }

    // ------------------------------------------------------------------------------------------------------------------ timings

    /** The ambient mouth: shut, opening slowly now and then (a hungry, silent gape), shutting again. */
    static float ambientMouth(float t, float perch) {
        float cycle = (float) ((t * 0.16) % 1.0);
        float gape = smooth((cycle - 0.55F) / 0.15F) * (1.0F - smooth((cycle - 0.82F) / 0.12F));
        return 0.45F * gape * (0.6F + 0.4F * perch);
    }

    /** The bite's lunge (0 to 1 and back over its run: the neck thrown forward). */
    public static float biteLunge(float bite) {
        if (bite <= 0.0F || bite >= 1.0F) {
            return 0.0F;
        }
        return bite < 0.35F ? -0.25F * smooth(bite / 0.35F) : bite < 0.55F ? -0.25F + 1.25F * outQuad((bite - 0.35F) / 0.2F)
            : 1.0F - smooth((bite - 0.55F) / 0.45F);
    }

    /** The bite's mouth: thrown wide as it rears back, snapped shut at the lunge's end, opened a little after. */
    public static float biteMouth(float bite) {
        if (bite <= 0.0F || bite >= 1.0F) {
            return 0.0F;
        }
        return bite < 0.4F ? smooth(bite / 0.3F) : bite < 0.55F ? 1.0F - outQuad((bite - 0.4F) / 0.15F) : 0.15F * (1.0F - smooth((bite - 0.6F) / 0.4F));
    }

    /** The disturbing twitch on the ground: now and then the head snaps over to one side (an owl's tilt, too far), holds, snaps back. */
    static float twitch(float t) {
        float c = (float) ((t * 0.21) % 1.0);
        float side = ((int) Math.floor(t * 0.21) & 1) == 0 ? 1.0F : -1.0F;
        float snap = smooth((c - 0.70F) / 0.04F) * (1.0F - smooth((c - 0.86F) / 0.05F));
        return side * 30.0F * snap + 3.0F * (float) Math.sin(t * 23.0) * snap;
    }

    /** A jerk: the head's look snapping between still angles (no glide between them), -1 to 1. */
    static float jerk(float t, float every) {
        int k = (int) Math.floor(t / every);
        float c = t / every - k;
        float a = hash(k);
        float b = hash(k + 1);
        return a + (b - a) * smooth((c - 0.85F) / 0.1F);
    }

    /** The pigeon's head bob over one step: held back most of the step, then thrust forward fast; -1 to 1. */
    static float thrust(float phase) {
        float c = (float) ((phase / (Math.PI * 2.0)) % 1.0);
        if (c < 0) {
            c += 1.0F;
        }
        return c < 0.75F ? 1.0F - 2.0F * smooth(c / 0.75F) : -1.0F + 2.0F * outQuad((c - 0.75F) / 0.25F);
    }

    static float hash(int k) {
        int h = k * 0x27D4EB2D;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return ((h & 0xFFFF) / 65535.0F) * 2.0F - 1.0F;
    }

    // ------------------------------------------------------------------------------------------------------------------ the math

    /** Turns a bone by degrees about an axis of its parent's frame (applied before its own turn). */
    static void turn(DragonPose pose, int bone, float degrees, float ax, float ay, float az) {
        if (bone < 0 || degrees == 0.0F) {
            return;
        }
        float l = (float) Math.sqrt(ax * ax + ay * ay + az * az);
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

    /**
     * 4.3.6: each mane lock kept out of the ground: its joints and its tip followed down its chain (from its root as the pose has it);
     * a joint whose end would go under the ground (a little over it) is laid along it instead, its heading kept.
     */
    static void maneClear(Shape sh, DragonPose pose, float ground) {
        float floor = ground + MANE_CLEAR;
        float[] g = pose.global;
        for (int k = 0; k < sh.locks.length; k++) {
            int[] lock = sh.locks[k];
            if (lock[0] < 0 || lock[1] < 0 || lock[2] < 0) {
                continue;
            }
            float[] p = {g[lock[0] * 12 + 3], g[lock[0] * 12 + 7], g[lock[0] * 12 + 11]};
            for (int j = 0; j < 3; j++) {
                int b = lock[j];
                float[][] pts = sh.lockPoints[k][j];
                if (pts.length == 0) {
                    continue;
                }
                float[] q = globalQ(pose, b);
                for (int pass = 0; pass < 4; pass++) {
                    // the lowest of its points as it is turned now, and how far out it lies across the way it would swing
                    float low = Float.MAX_VALUE;
                    float[] lowest = null;
                    for (float[] o : pts) {
                        float[] d = qRotate(q, o);
                        if (p[1] + d[1] < low) {
                            low = p[1] + d[1];
                            lowest = d;
                        }
                    }
                    if (low >= floor || lowest == null) {
                        break;
                    }
                    // turned up about the level axis across it (its heading kept) by as much as lifts that point to the ground
                    float hx = lowest[0];
                    float hz = lowest[2];
                    float hh = (float) Math.sqrt(hx * hx + hz * hz);
                    float[] axis = hh > 1.0E-5F ? new float[] {-hz / hh, 0.0F, hx / hh} : new float[] {1.0F, 0.0F, 0.0F};
                    float reach = (float) Math.sqrt(lowest[0] * lowest[0] + lowest[1] * lowest[1] + lowest[2] * lowest[2]);
                    float now = (float) Math.asin(clampf(lowest[1] / Math.max(reach, 1.0E-5F), -1.0F, 1.0F));
                    float want = (float) Math.asin(clampf((floor - p[1]) / Math.max(reach, 1.0E-5F), -1.0F, 1.0F));
                    float lift = (float) Math.toDegrees(want - now) + 1.0F;
                    // turning about axis (-hz, 0, hx) by + raises a point heading (hx, hz)
                    float[] r = qAxis(axis[0], axis[1], axis[2], -lift);
                    float[] r2 = qAxis(axis[0], axis[1], axis[2], lift);
                    q = qRotate(r, lowest)[1] >= qRotate(r2, lowest)[1] ? qMul(r, q) : qMul(r2, q);
                }
                float[] pq = globalQ(pose, sh.parent[b]);
                System.arraycopy(qMul(qConj(pq), q), 0, pose.q, b * 4, 4);
                if (j < 2) {
                    float[] o = pts[pts.length - 1];
                    float[] d = qRotate(q, o);
                    p = new float[] {p[0] + d[0], p[1] + d[1], p[2] + d[2]};
                }
            }
        }
    }

    /** The owner's sculpted mane's pieces kept over the ground as the locks are: each turned up about its pivot until its lowest point clears it. */
    static void sculptClear(Shape sh, DragonPose pose, float ground) {
        float floor = ground + MANE_CLEAR;
        float[] g = pose.global;
        for (int k = 0; k < sh.sculpted.length; k++) {
            int b = sh.sculpted[k];
            float[][] pts = sh.sculptPoints[k];
            if (pts.length == 0) {
                continue;
            }
            float[] p = {g[b * 12 + 3], g[b * 12 + 7], g[b * 12 + 11]};
            float[] q = globalQ(pose, b);
            boolean turned = false;
            for (int pass = 0; pass < 4; pass++) {
                float low = Float.MAX_VALUE;
                float[] lowest = null;
                for (float[] o : pts) {
                    float[] d = qRotate(q, o);
                    if (p[1] + d[1] < low) {
                        low = p[1] + d[1];
                        lowest = d;
                    }
                }
                if (low >= floor || lowest == null) {
                    break;
                }
                float hx = lowest[0];
                float hz = lowest[2];
                float hh = (float) Math.sqrt(hx * hx + hz * hz);
                float[] axis = hh > 1.0E-5F ? new float[] {-hz / hh, 0.0F, hx / hh} : new float[] {1.0F, 0.0F, 0.0F};
                float reach = (float) Math.sqrt(lowest[0] * lowest[0] + lowest[1] * lowest[1] + lowest[2] * lowest[2]);
                float now = (float) Math.asin(clampf(lowest[1] / Math.max(reach, 1.0E-5F), -1.0F, 1.0F));
                float want = (float) Math.asin(clampf((floor - p[1]) / Math.max(reach, 1.0E-5F), -1.0F, 1.0F));
                float lift = (float) Math.toDegrees(want - now) + 1.0F;
                float[] r = qAxis(axis[0], axis[1], axis[2], -lift);
                float[] r2 = qAxis(axis[0], axis[1], axis[2], lift);
                q = qRotate(r, lowest)[1] >= qRotate(r2, lowest)[1] ? qMul(r, q) : qMul(r2, q);
                turned = true;
            }
            if (turned) {
                float[] pq = globalQ(pose, sh.parent[b]);
                System.arraycopy(qMul(qConj(pq), q), 0, pose.q, b * 4, 4);
            }
        }
    }

    /** 4.3.6: how far over the ground the mane's locks keep (units). */
    static final float MANE_CLEAR = 0.06F;

    /**
     * 4.3.4: a tail joint set along {@code way} (model space) with its fiery fin turned as near {@code up} as it can lie across it (the
     * shortest turn left the tail rolled anyhow: its fin along its side or under it).
     */
    static void aimFin(DragonPose pose, Shape sh, int i, int bone, int next, float[] way, float[] up) {
        float[] target = frame(sh.dir(bone, next), sh.fin[i], way, up);
        float[] pq = globalQ(pose, sh.parent[bone]);
        System.arraycopy(qMul(qConj(pq), target), 0, pose.q, bone * 4, 4);
    }

    /** A bone's turn in model space now (its parents' turns and its own, the pose's quaternions multiplied down the chain). */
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

    static float[] qAxis(float ax, float ay, float az, float degrees) {
        float l = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        if (l < 1.0E-9F) {
            return new float[] {0, 0, 0, 1};
        }
        float h = (float) Math.toRadians(degrees) * 0.5F;
        float s = (float) Math.sin(h) / l;
        return new float[] {ax * s, ay * s, az * s, (float) Math.cos(h)};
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
