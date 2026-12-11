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

/**
 * 3.6.7 (the owner: "Tori Tori no Mi, Model: Phoenix ... I made the model and sent it in the zip, first of all animate it so it looks
 * good, good flying animations"; "its a burning phoenix"; "the animations have to be top tier"): the owner's phoenix (the baked model,
 * tools/phoenix_bake.py) posed: its own take ("soar": the file's soaring wingbeat) and the states built on its rig, every one alive:
 * the flames rippling all the time ({@link #flame}). Pure: the game's renderer, the previews and the tests share it.
 */
public final class PhoenixForm {
    private PhoenixForm() {
    }

    /** 3.6.9: the form's phases (server/PhoenixServer), how long it takes to form and to go (ticks). */
    public static final int HUMAN = 0;
    public static final int FORMING = 1;
    public static final int PHOENIX = 2;
    public static final int UNFORMING = 3;
    /** 3.7.0 (the owner: "improve it so the players body slowly becomes the phoenix, arms become the wings"): two seconds to form. */
    public static final int FORM_TICKS = 40;
    public static final int UNFORM_TICKS = 26;

    /**
     * 3.7.0, the change on the owner's word ("the players body slowly becomes the phoenix, arms become the wings and etc."), forming:
     * the arms rise out to the sides like wings ({@link #armRaise}, the clip phoenix_form) while blue fire catches on the hands and runs
     * up the arms to the shoulders, then over the body, the legs and the head (PhoenixFire.human: the human turned to a figure of
     * fire); the phoenix opens out of that figure at {@link #BIRD_IN}, {@link #SMALL} of its size, shaped as the human was (upright, its
     * wings out level where the arms were: {@link #shaped}), the human hidden at {@link #HUMAN_GONE}; it grows to its full size by
     * {@link #BIRD_FULL} as it takes its own shape and the fire figure burns away into it. Going: the same backwards (the phoenix
     * shrinks into the human's shape and the figure of fire by {@link #BIRD_GONE}, the human back at {@link #HUMAN_BACK} inside it, the
     * fire burning off the body and down the arms to the hands, the arms let down).
     */
    public static final float BIRD_IN = 14.0F;
    public static final float HUMAN_GONE = 16.0F;
    public static final float BIRD_FULL = 36.0F;
    public static final float BIRD_GONE = 13.0F;
    public static final float HUMAN_BACK = 12.0F;
    /** Its size as it takes the human's place: its wings then as wide as the arms held out. */
    public static final float SMALL = 0.22F;

    /** How big the phoenix is (0 to 1: grown slowly, never popping), {@code ticks} into {@code phase}; 0: not drawn. */
    public static float grow(int phase, float ticks) {
        return switch (phase) {
            case FORMING -> ticks < BIRD_IN ? 0.0F : SMALL + (1.0F - SMALL) * smooth((ticks - BIRD_IN) / (BIRD_FULL - BIRD_IN));
            case UNFORMING -> ticks >= BIRD_GONE ? 0.0F : 1.0F - (1.0F - SMALL) * smooth(ticks / HUMAN_BACK);
            case PHOENIX -> 1.0F;
            default -> 0.0F;
        };
    }

    /** How far it has its own shape (0: the human's, upright with its wings out level as arms; 1: its own), {@code ticks} into it. */
    public static float shaped(int phase, float ticks) {
        return switch (phase) {
            case FORMING -> smooth((ticks - HUMAN_GONE) / 16.0F);
            case UNFORMING -> 1.0F - smooth(ticks / (HUMAN_BACK - 1.0F));
            case PHOENIX -> 1.0F;
            default -> 0.0F;
        };
    }

    /** Whether the human body is hidden (the phoenix is out, or has taken the human's place). */
    public static boolean humanHidden(int phase, float ticks) {
        return phase == PHOENIX || phase == FORMING && ticks >= HUMAN_GONE || phase == UNFORMING && ticks < HUMAN_BACK;
    }

    /**
     * How far the arms are raised out to the sides (degrees of roll: 4 hanging, 90 level), as the clips phoenix_form and phoenix_unform
     * (tools/phoenix_anims.py, the same beats) raise them: forming, out level by tick 10, up a little past it (as wings) by 15, held;
     * going, held out until 16, let down by 26.
     */
    public static float armRaise(int phase, float ticks) {
        if (phase == FORMING) {
            return ticks < 10.0F ? 4.0F + 84.0F * outSine(ticks / 10.0F) : 88.0F + 14.0F * smooth((ticks - 10.0F) / 5.0F);
        }
        if (phase == UNFORMING) {
            return ticks < 16.0F ? 102.0F - 14.0F * smooth(ticks / 16.0F) : 88.0F - 84.0F * smooth((ticks - 16.0F) / 10.0F);
        }
        return phase == PHOENIX ? 102.0F : 4.0F;
    }

    /**
     * The fire on the human ({@code out}: how far it has run up the arms from the hands, 0 to 1; how far over the body from the
     * shoulders down, 0 to 1; how much of the figure of fire is left, 0 to 1 as it burns away into the phoenix or off the human).
     */
    public static void burning(int phase, float ticks, float[] out) {
        if (phase == FORMING) {
            out[0] = smooth((ticks - 1.0F) / 10.0F);
            out[1] = smooth((ticks - 6.0F) / 9.0F);
            out[2] = 1.0F - smooth((ticks - HUMAN_GONE) / 10.0F);
        } else if (phase == UNFORMING) {
            // the figure of fire coming back round the shrinking phoenix, then burning off the body, then down the arms to the hands
            out[0] = 1.0F - smooth((ticks - 17.0F) / 8.0F);
            out[1] = 1.0F - smooth((ticks - HUMAN_BACK - 1.0F) / 7.0F);
            out[2] = smooth((ticks - 7.0F) / 5.0F);
        } else {
            out[0] = 0.0F;
            out[1] = 0.0F;
            out[2] = 0.0F;
        }
    }

    /**
     * How far the fire has to have run over a limb ({@link #burning}: the arms', then the body's) before the human's limb is hidden and
     * is fire only (client/phoenix/PhoenixFx.hideHuman; the figure of fire is there while {@code left} is over a half).
     */
    public static final float ARMS_TAKEN = 0.85F;
    public static final float BODY_TAKEN = 0.6F;
    public static final float HEAD_TAKEN = 0.72F;
    public static final float LEGS_TAKEN = 0.97F;

    static float outSine(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return (float) Math.sin(t * Math.PI * 0.5);
    }

    static float smooth(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }


    /** The rig's bones the poses turn, found once, and the model's floor (its lowest point at rest, model units). */
    public static final class Shape {
        public final int root;
        public final int body;
        public final int neck;
        public final int head;
        public final int tailRoot;
        public final int[] tail = new int[3];
        public final int[][] wing = new int[2][5];
        public final int[] leg = new int[2];
        public final float floor;
        public final float top;
        /** 3.6.9: its claws' lowest point (standing on them), its chest's height (held at the player's middle in flight). */
        public final float feet;
        public final float chest;
        /** 3.7.0: its wings' roots' height (held at the human's shoulders while it is shaped as the human: the change). */
        public final float shoulder;
        /**
         * 3.7.1 (the owner: "when flying the tails should go straight"): each tail streamer's flame (its parts, a chain of ovals hanging
         * and curling as modelled) laid out straight: per part (null for the rest) the rigid move (3 x 4, rest space) that takes it
         * from its place on the curl to its place as far along a straight line from its streamer's root, turned to lie along it; and
         * how far along its streamer it is (0 at the root, 1 at the tip).
         */
        public final float[][] straight;
        /**
         * 3.7.4 (the owner: "I dont like the walk animations and the feet of the bird"): the feet as modelled are the flight's (the toes
         * curled down about 42 degrees, the claws pointing at the ground, the shank leaning forward): on the ground it stood on its claw
         * tips like forks. Each leg and foot part's side (-1: none), whether it is the shank (moves with the leg only), and for the toes,
         * their claws and scales: the pivot at the toe's root (rest y, z) and the turns that lay it flat on the ground (about x) and fan it
         * out (about y); each foot's ankle (rest y, z); the shank's forward lean (degrees); the lowest point standing with the feet flat
         * and level under it; the hip to the sole standing (model units).
         */
        public final int[] footSide;
        public final boolean[] shank;
        public final float[] toeX;
        public final float[] toeY;
        public final float[] toeZ;
        public final float[] toeFlat;
        public final float[] toeSpread;
        public final float[] ankleY = new float[2];
        public final float[] ankleZ = new float[2];
        public final float legSlant;
        public final float feetStand;
        public final float legLength;
        /** The same, the line lying back along the ground behind it as it stands (its tip on the ground). */
        public final float[][] lying;
        public final float[] along;
        /**
         * After 4.8.2 (the owner's new file, "give it some love with the tails as well"): which of the three streamers (0 to 2) a part
         * is a link of, or -1; each streamer's pivot (its bone's, rest) and its chain's length along its line (model units). The links
         * move whole ({@link #skin}: the chain's waves) and are never rippled one point at a time ({@link #flame}: that made each ring
         * a blob of fire).
         */
        public final int[] streamer;
        public final float[][] tailPivot = new float[3][3];
        public final float[] tailLength = new float[3];
        /** After 4.8.2: which plume of the blue tail fan a part is (0 to 8, its shaft too), or -1: the fan breathes open and shut. */
        public final int[] fan;
        public int fans;
        /** The fan's pivot (the tail's root, rest) and the axis its plumes open about (square to the fan). */
        public final float[] fanPivot = new float[3];
        public final float[] fanAxis = {0.0F, 0.0F, 1.0F};
        /**
         * After 4.8.2 (the owner, of the game's wings beside their file's: "those wings are not the same"): the wings' parts (their
         * sculpted fire, its wakes and curls, the new flight feathers and coverts) rippled smoothly, each bent whole by a wave running
         * out to its tip ({@link #flame}; their file's own "Ripple" shape keys), not shaken point by point; their heat's white bands
         * fainter ({@link #CALM_HEAT}).
         */
        public final boolean[] calm;
        /** Every bone's parent, and its rest rotation in the model's space (3 x 3 row-major): bends are given in the model's axes. */
        final int[] parent;
        final float[] restRot;
        /**
         * 3.6.7 (the owner: "the body is made of flames, my model did not burn, which is what I want. moving flames"): which parts are
         * fire (all but the bill, eyes, feet, legs, insignia and the head and breast's own mesh), each vertex's reach out along its part
         * from its bone's pivot (0 there, 1 at its farthest tip), and the points the fire's tongues stream off (part, vertex).
         */
        public final boolean[] fire;
        /** 3.7.2: the parts a human's temporary wings and tail are (the wings, the tail's streamers and its blue fan). */
        public final boolean[] wings;
        /**
         * 3.7.6 (the owner: "the arms of the player SHOULD become the wings not create a layer behind them"): which arm each wing part is
         * laid along (0 its left wing, the model's -X; 1 its right; -1 not a wing).
         */
        public final int[] wingSide;
        /** 4.8.4: the wings' wrist curls (the arms' wings leave them out: on a human's arm each stood up like a horn). */
        public final boolean[] wristCurl;
        /** 4.8.4: the tails' links (each tail a chain of them) and each one's place down its chain (0 at the root). */
        public final boolean[] link;
        public final int[] linkIndex;
        /**
         * After 4.8.2: whether a part is painted by its own vertices' colours (DragonModel.Part.col, the owner's new file: the flight
         * feathers' blue fire from the cyan edge to the molten core), multiplied into the part's colour (PhoenixFx.emit; on the arms'
         * wings with the rest of the wing, taken to the fire's blue).
         */
        public final boolean[] painted;
        public final float[][] reach;
        public final int[] anchors;
        /** Each fire point's tongues' size (1 the wings' and the mantle's). */
        public final float[] anchorSize;
        /**
         * 3.7.7 (the owner: "Transformed M1, shall make the bird open it's beak and act as a flamethrower"): the owner's model has no jaw
         * bone and its bill ("Bill | ivory tapered profile") is one closed mesh, so it is split along the mouth line drawn on its sides
         * ({@link #split}): the faces under that line are the lower jaw (their vertices made their own, in memory: the file is never
         * changed), turned down about the hinge at the mouth's corners as the beak opens ({@link #skin}, Motion.beak). The bill's part
         * (-1: none), each of its vertices whether it is the lower jaw's, the hinge (rest y, z), the upper bill's hooked tip and the lower
         * jaw's (vertices of the bill), and the mouth's two corners (part, vertex: the back ends of the mouth lines).
         */
        public final int bill;
        /**
         * 5.6.4 (the owner's new phoenix, tools/phoenix_full_bake.py): its lower jaw is a bone of its own ("jaw", -1 none: the old model's
         * jaw is cut from its bill, above), its beak's part ("Bill |", -1 none) and that beak's tip at rest (its most forward vertex: the
         * head toward -Z): the beak opens by turning the jaw, the flame leaves between the hinge and the tip ({@link #mouth}).
         */
        public final int jawBone;
        public final int beakPart;
        public final int beakTip;
        /**
         * 5.6.7: the new phoenix's eye part ("Eye |", -1 none). 5.7.0 (the owner: "I asked it to just change the model's eyes"): the
         * owner's own eye, reworked on the model ({@link PhoenixEye}: its colours, its scowl, its blink), drawn with the rest of it.
         */
        public final int eyePart;
        public final PhoenixEye.Rig eye;
        /**
         * 5.6.5: whether the model is posed by the owner's clips ({@link PhoenixClips}: the new full bird, its legs, toes and tail all in
         * its clips, skinned as they are), and where its wings' roots are in the human's shape (model units: held at the shoulders).
         */
        public final boolean clips;
        public final float humanShoulder;
        /** 5.6.5: its chest's height in flight (model units over its ground, the hover's: the turn's pivot, at the player's middle). */
        public final float flightChest;
        public final boolean[] jaw;
        public final float hingeY;
        public final float hingeZ;
        public final int billTip;
        public final int jawTip;
        public final int[] corners;

        public Shape(DragonModel m) {
            Jaw cut = split(m);
            this.bill = cut.part;
            this.jaw = cut.lower;
            this.hingeY = cut.hingeY;
            this.hingeZ = cut.hingeZ;
            this.billTip = cut.billTip;
            this.jawTip = cut.jawTip;
            this.corners = cut.corners;
            this.jawBone = m.bone("jaw");
            int beak = -1;
            for (int i = 0; i < m.parts.length; i++) {
                beak = beak < 0 && m.parts[i].name.startsWith("Bill |") ? i : beak;
            }
            this.beakPart = beak;
            int tip = -1;
            if (beak >= 0) {
                DragonModel.Part bp = m.parts[beak];
                for (int v = 0; v < bp.vertices(); v++) {
                    tip = tip < 0 || bp.pos[v * 3 + 2] < bp.pos[tip * 3 + 2] ? v : tip;
                }
            }
            this.beakTip = tip;
            int eye = -1;
            for (int i = 0; i < m.parts.length; i++) {
                eye = eye < 0 && m.parts[i].name.startsWith("Eye |") && this.jawBone >= 0 ? i : eye;
            }
            this.eyePart = eye;
            this.eye = eye >= 0 ? PhoenixEye.of(m, eye, beak) : null;
            this.parent = m.parent;
            DragonPose rest = new DragonPose(m);
            rest.solve();
            this.restRot = new float[m.bones() * 9];
            for (int b = 0; b < m.bones(); b++) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        this.restRot[b * 9 + r * 3 + c] = rest.global[b * 12 + r * 4 + c];
                    }
                }
            }
            int np = m.parts.length;
            this.fire = new boolean[np];
            this.wings = new boolean[np];
            this.wristCurl = new boolean[np];
            this.link = new boolean[np];
            this.linkIndex = new int[np];
            this.wingSide = new int[np];
            this.painted = new boolean[np];
            this.reach = new float[np][];
            // the fire points by body part (the reference: the flames stream off the wings' edges most, then the mantle, the crest
            // and the tail): each group's candidates, then each group's share of the tongues spread evenly over them
            String[] groups = {"Wing L", "Wing R", "Mantle", "Mane", "Blue tail fan", "Tail"};
            int[] quota = {6, 6, 4, 3, 2, 3};
            java.util.List<java.util.List<int[]>> pools = new java.util.ArrayList<>();
            for (int g = 0; g < groups.length; g++) {
                pools.add(new java.util.ArrayList<>());
            }
            for (int i = 0; i < np; i++) {
                DragonModel.Part part = m.parts[i];
                String name = part.name;
                this.wings[i] = name.startsWith("Wing") || name.startsWith("Tail") || name.startsWith("Blue tail fan") || feather(name);
                this.wristCurl[i] = name.startsWith("Wing") && name.endsWith("wrist curl");
                int oval = name.indexOf("closed flame oval ");
                if (name.startsWith("Tail") && oval >= 0) {
                    this.link[i] = true;
                    try {
                        this.linkIndex[i] = Integer.parseInt(name.substring(oval + 18).trim()) - 1;
                    } catch (NumberFormatException failure) {
                        this.linkIndex[i] = 0;
                    }
                    round(m.parts[i]);
                }
                float meanX = 0.0F;
                for (int v = 0; v < part.vertices(); v++) {
                    meanX += part.pos[v * 3];
                }
                this.wingSide[i] = !name.startsWith("Wing") && !feather(name) ? -1 : meanX < 0.0F ? 0 : 1;
                this.fire[i] = !(name.startsWith("Bill") || name.startsWith("Eye") || name.startsWith("Foot") || name.startsWith("Leg")
                    || name.startsWith("Insignia") || name.startsWith("Marco") || toe(name) >= 0);
                boolean painted = false;
                for (int k = 0; part.col != null && k < part.col.length && !painted; k++) {
                    painted = part.col[k] < 0.98F;
                }
                this.painted[i] = painted;
                int nv = part.vertices();
                this.reach[i] = new float[nv];
                if (nv == 0) {
                    continue;
                }
                int bone = part.bone[0] & 0xFF;
                float px = rest.global[bone * 12 + 3];
                float py = rest.global[bone * 12 + 7];
                float pz = rest.global[bone * 12 + 11];
                float most = 1.0E-6F;
                for (int v = 0; v < nv; v++) {
                    float dx = part.pos[v * 3] - px;
                    float dy = part.pos[v * 3 + 1] - py;
                    float dz = part.pos[v * 3 + 2] - pz;
                    this.reach[i][v] = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                    most = Math.max(most, this.reach[i][v]);
                }
                for (int v = 0; v < nv; v++) {
                    this.reach[i][v] /= most;
                }
                if (this.fire[i]) {
                    int g = -1;
                    for (int k = 0; k < groups.length && g < 0; k++) {
                        if (name.startsWith(groups[k])) {
                            g = k;
                        }
                    }
                    if (g >= 0) {
                        // the far part of it (its edge and tips), a few points a part
                        int step = Math.max(1, nv / 12);
                        for (int v = step / 2; v < nv; v += step) {
                            if (this.reach[i][v] > 0.6F) {
                                pools.get(g).add(new int[] {i, v});
                            }
                        }
                    }
                }
            }
            java.util.List<int[]> chosen = new java.util.ArrayList<>();
            java.util.List<Integer> group = new java.util.ArrayList<>();
            for (int g = 0; g < groups.length; g++) {
                java.util.List<int[]> pool = pools.get(g);
                int keep = Math.min(quota[g], pool.size());
                for (int k = 0; k < keep; k++) {
                    chosen.add(pool.get((int) ((long) (2 * k + 1) * pool.size() / (2L * keep))));
                    group.add(g);
                }
            }
            this.anchors = new int[chosen.size() * 2];
            this.anchorSize = new float[chosen.size()];
            for (int k = 0; k < chosen.size(); k++) {
                this.anchors[k * 2] = chosen.get(k)[0];
                this.anchors[k * 2 + 1] = chosen.get(k)[1];
                int g = group.get(k);
                // the wings' and the mantle's tongues the biggest, the crest's and tail's smaller
                this.anchorSize[k] = g <= 2 ? 1.0F : g == 3 ? 0.75F : 0.6F;
            }
            this.root = m.bone("root");
            this.body = m.bone("body");
            this.neck = m.bone("neck");
            this.head = m.bone("head");
            this.tailRoot = m.bone("tail_root");
            for (int i = 0; i < 3; i++) {
                this.tail[i] = m.bone("tail." + (i + 1));
            }
            String[] seg = {"wing_inner", "wing_elbow", "wing_outer", "wing_hand", "wing_tip"};
            for (int s = 0; s < 2; s++) {
                String side = s == 0 ? ".L" : ".R";
                for (int k = 0; k < 5; k++) {
                    this.wing[s][k] = m.bone(seg[k] + side);
                }
                this.leg[s] = m.bone("leg" + side);
            }
            float lo = Float.MAX_VALUE;
            float hi = -Float.MAX_VALUE;
            for (DragonModel.Part part : m.parts) {
                for (int v = 0; v < part.vertices(); v++) {
                    lo = Math.min(lo, part.pos[v * 3 + 1]);
                    hi = Math.max(hi, part.pos[v * 3 + 1]);
                }
            }
            this.floor = lo;
            this.top = hi;
            float feetLo = Float.MAX_VALUE;
            for (DragonModel.Part part : m.parts) {
                if (part.name.startsWith("Foot") || toe(part.name) >= 0) {
                    for (int v = 0; v < part.vertices(); v++) {
                        feetLo = Math.min(feetLo, part.pos[v * 3 + 1]);
                    }
                }
            }
            this.feet = feetLo == Float.MAX_VALUE ? lo : feetLo;
            int bodyBone = m.bone("body");
            DragonPose at = new DragonPose(m);
            at.solve();
            this.chest = bodyBone < 0 ? (lo + hi) * 0.5F : at.global[bodyBone * 12 + 7] + 0.6F;
            this.shoulder = this.wing[0][0] < 0 ? this.chest : at.global[this.wing[0][0] * 12 + 7];
            float[] feet = feet(m, at, this.leg);
            this.footSide = FOOT_SIDE;
            this.shank = FOOT_SHANK;
            this.toeX = FOOT_X;
            this.toeY = FOOT_Y;
            this.toeZ = FOOT_Z;
            this.toeFlat = FOOT_FLAT;
            this.toeSpread = FOOT_SPREAD;
            System.arraycopy(feet, 0, this.ankleY, 0, 2);
            System.arraycopy(feet, 2, this.ankleZ, 0, 2);
            this.legSlant = feet[4];
            this.feetStand = feet[5];
            this.legLength = feet[6];
            this.clips = PhoenixClips.drives(m);
            if (this.clips) {
                java.util.Arrays.fill(this.footSide, -1);
            }
            this.humanShoulder = this.clips ? PhoenixClips.humanShoulder(m, this) : this.shoulder;
            this.flightChest = this.clips ? PhoenixClips.flightChest(m, this) : this.chest;
            this.straight = new float[np][];
            this.lying = new float[np][];
            this.along = new float[np];
            this.streamer = new int[np];
            java.util.Arrays.fill(this.streamer, -1);
            for (int k = 0; k < 3; k++) {
                straighten(m, at, k, TAIL_WAY[k], this.straight, this.along);
                straighten(m, at, k, TAIL_GROUND[k], this.lying, this.along);
                int bone = m.bone("tail." + (k + 1));
                if (bone < 0) {
                    continue;
                }
                this.tailPivot[k][0] = at.global[bone * 12 + 3];
                this.tailPivot[k][1] = at.global[bone * 12 + 7];
                this.tailPivot[k][2] = at.global[bone * 12 + 11];
                float run = 0.0F;
                for (int i = 0; i < np; i++) {
                    if (this.straight[i] != null && m.parts[i].name.startsWith("Tail " + (k + 1))) {
                        this.streamer[i] = k;
                        // the line's length: the farthest link's place on it from the pivot
                        float[] mv = this.straight[i];
                        float[] c = centre(m.parts[i]);
                        float gx = mv[0] * c[0] + mv[1] * c[1] + mv[2] * c[2] + mv[3] - this.tailPivot[k][0];
                        float gy = mv[4] * c[0] + mv[5] * c[1] + mv[6] * c[2] + mv[7] - this.tailPivot[k][1];
                        float gz = mv[8] * c[0] + mv[9] * c[1] + mv[10] * c[2] + mv[11] - this.tailPivot[k][2];
                        run = Math.max(run, (float) Math.sqrt(gx * gx + gy * gy + gz * gz));
                    }
                }
                this.tailLength[k] = Math.max(1.0E-3F, run);
            }
            this.fan = new int[np];
            this.calm = new boolean[np];
            for (int i = 0; i < np; i++) {
                String name = m.parts[i].name;
                this.fan[i] = -1;
                if (name.startsWith("Blue tail fan ")) {
                    int at2 = "Blue tail fan ".length();
                    int end = at2;
                    while (end < name.length() && Character.isDigit(name.charAt(end))) {
                        end++;
                    }
                    this.fan[i] = end > at2 ? Integer.parseInt(name.substring(at2, end)) : -1;
                }
                this.calm[i] = this.wingSide[i] >= 0 && !name.contains("cinders") && !name.contains("shed wisp");
            }
            int fans = 0;
            for (int f : this.fan) {
                fans = Math.max(fans, f + 1);
            }
            this.fans = fans;
            int root = m.bone("tail_root");
            if (root >= 0 && fans > 1) {
                this.fanPivot[0] = at.global[root * 12 + 3];
                this.fanPivot[1] = at.global[root * 12 + 7];
                this.fanPivot[2] = at.global[root * 12 + 11];
                float[] first = null;
                float[] last = null;
                for (int i = 0; i < np; i++) {
                    if (this.fan[i] == 0 && !m.parts[i].name.contains("shaft")) {
                        first = centre(m.parts[i]);
                    } else if (this.fan[i] == fans - 1 && !m.parts[i].name.contains("shaft")) {
                        last = centre(m.parts[i]);
                    }
                }
                if (first != null && last != null) {
                    float ax = first[0] - this.fanPivot[0];
                    float ay = first[1] - this.fanPivot[1];
                    float az = first[2] - this.fanPivot[2];
                    float bx = last[0] - this.fanPivot[0];
                    float by = last[1] - this.fanPivot[1];
                    float bz = last[2] - this.fanPivot[2];
                    float nx = ay * bz - az * by;
                    float ny = az * bx - ax * bz;
                    float nz = ax * by - ay * bx;
                    float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                    if (nl > 1.0E-5F) {
                        this.fanAxis[0] = nx / nl;
                        this.fanAxis[1] = ny / nl;
                        this.fanAxis[2] = nz / nl;
                    }
                }
            }
        }
    }

    /** What {@link #split} found (the Shape's constructor's only). */
    static final class Jaw {
        int part = -1;
        boolean[] lower = new boolean[0];
        float hingeY;
        float hingeZ;
        int billTip = -1;
        int jawTip = -1;
        int[] corners = {-1, -1, -1, -1};
    }

    /** How far over the mouth line (model units) a face of the bill may lie and still be the lower jaw's. */
    static final float JAW_LINE = 0.004F;

    /**
     * 3.7.7: the bill split into its two jaws (see Shape.bill): the mouth lines' points (z, y) fitted with a straight line; each face of the
     * bill whose middle lies under it, within the lines' length (the hook in front of them is the upper bill's), is the lower jaw's; a
     * vertex both jaws' faces use is copied for the lower jaw's, so the two come apart; the part replaced in memory with the split mesh
     * (the same quads, more vertices). Running it again on a split model changes nothing.
     */
    static Jaw split(DragonModel m) {
        Jaw j = new Jaw();
        int bill = -1;
        double n = 0;
        double sz = 0;
        double sy = 0;
        double szz = 0;
        double szy = 0;
        float zLo = Float.MAX_VALUE;
        int corner = 0;
        for (int i = 0; i < m.parts.length; i++) {
            DragonModel.Part part = m.parts[i];
            if (part.name.startsWith("Bill |")) {
                bill = i;
            } else if (part.name.startsWith("Bill") && part.name.contains("mouth line") && part.vertices() > 0 && corner < 2) {
                int back = 0;
                for (int v = 0; v < part.vertices(); v++) {
                    float y = part.pos[v * 3 + 1];
                    float z = part.pos[v * 3 + 2];
                    n++;
                    sz += z;
                    sy += y;
                    szz += (double) z * z;
                    szy += (double) z * y;
                    zLo = Math.min(zLo, z);
                    if (z > part.pos[back * 3 + 2]) {
                        back = v;
                    }
                }
                j.corners[corner * 2] = i;
                j.corners[corner * 2 + 1] = back;
                corner++;
            }
        }
        double det = n * szz - sz * sz;
        if (bill < 0 || corner < 2 || n < 4 || Math.abs(det) < 1.0E-9) {
            return j;
        }
        double slope = (n * szy - sz * sy) / det;
        double cut = (sy - slope * sz) / n;
        DragonModel.Part p = m.parts[bill];
        int nv = p.vertices();
        int nq = p.quads.length / 4;
        boolean[] lowQuad = new boolean[nq];
        boolean[] usedLow = new boolean[nv];
        boolean[] usedUp = new boolean[nv];
        for (int q = 0; q < nq; q++) {
            float cy = 0.0F;
            float cz = 0.0F;
            for (int k = 0; k < 4; k++) {
                int v = p.quads[q * 4 + k];
                cy += p.pos[v * 3 + 1] * 0.25F;
                cz += p.pos[v * 3 + 2] * 0.25F;
            }
            lowQuad[q] = cz >= zLo && cy < cut + slope * cz + JAW_LINE;
            for (int k = 0; k < 4; k++) {
                int v = p.quads[q * 4 + k];
                if (lowQuad[q]) {
                    usedLow[v] = true;
                } else {
                    usedUp[v] = true;
                }
            }
        }
        int extra = 0;
        for (int v = 0; v < nv; v++) {
            if (usedLow[v] && usedUp[v]) {
                extra++;
            }
        }
        int total = nv + extra;
        boolean[] lower = new boolean[total];
        int[] copy = new int[nv];
        java.util.Arrays.fill(copy, -1);
        if (extra > 0) {
            float[] pos = java.util.Arrays.copyOf(p.pos, total * 3);
            float[] uv = java.util.Arrays.copyOf(p.uv, total * 2);
            float[] nrm = java.util.Arrays.copyOf(p.nrm, total * 3);
            byte[] bone = java.util.Arrays.copyOf(p.bone, total * 4);
            float[] weight = java.util.Arrays.copyOf(p.weight, total * 4);
            int next = nv;
            for (int v = 0; v < nv; v++) {
                if (usedLow[v] && usedUp[v]) {
                    copy[v] = next;
                    System.arraycopy(p.pos, v * 3, pos, next * 3, 3);
                    System.arraycopy(p.uv, v * 2, uv, next * 2, 2);
                    System.arraycopy(p.nrm, v * 3, nrm, next * 3, 3);
                    System.arraycopy(p.bone, v * 4, bone, next * 4, 4);
                    System.arraycopy(p.weight, v * 4, weight, next * 4, 4);
                    next++;
                }
            }
            int[] quads = p.quads.clone();
            for (int q = 0; q < nq; q++) {
                if (lowQuad[q]) {
                    for (int k = 0; k < 4; k++) {
                        int v = quads[q * 4 + k];
                        if (copy[v] >= 0) {
                            quads[q * 4 + k] = copy[v];
                        }
                    }
                }
            }
            m.replace(bill, pos, uv, nrm, bone, weight, quads);
            p = m.parts[bill];
        }
        for (int v = 0; v < nv; v++) {
            lower[v] = usedLow[v] && !usedUp[v];
            if (copy[v] >= 0) {
                lower[copy[v]] = true;
            }
        }
        j.part = bill;
        j.lower = lower;
        float hy = 0.0F;
        float hz = 0.0F;
        for (int k = 0; k < 2; k++) {
            DragonModel.Part line = m.parts[j.corners[k * 2]];
            hy += line.pos[j.corners[k * 2 + 1] * 3 + 1] * 0.5F;
            hz += line.pos[j.corners[k * 2 + 1] * 3 + 2] * 0.5F;
        }
        j.hingeY = hy;
        j.hingeZ = hz;
        for (int v = 0; v < total; v++) {
            if (lower[v]) {
                if (j.jawTip < 0 || p.pos[v * 3 + 2] < p.pos[j.jawTip * 3 + 2]) {
                    j.jawTip = v;
                }
            } else if (j.billTip < 0 || p.pos[v * 3 + 2] < p.pos[j.billTip * 3 + 2]) {
                j.billTip = v;
            }
        }
        return j;
    }

    /** Scratch of feet() (the constructor's only), handed to the Shape's fields. */
    private static int[] FOOT_SIDE;
    private static boolean[] FOOT_SHANK;
    private static float[] FOOT_X;
    private static float[] FOOT_Y;
    private static float[] FOOT_Z;
    private static float[] FOOT_FLAT;
    private static float[] FOOT_SPREAD;

    /**
     * 3.7.4: the feet read from the model (Shape.footSide and the rest): each foot's parts by name ("Foot L/R ...": the palm, the three
     * forward toes, their claws and scales, the rear toe and its claw; "Leg L/R ... shank"); each toe's root (its highest point, by the
     * palm) and its way to its tip; the turn about x that lays that way level (the forward toes' tips lifted, the rear toe's let down), a
     * fan of 12 degrees for the outer toes. Returns the ankles (y, z), the shank's lean, the lowest point standing (the feet flat and
     * level, the legs turned back by {@link #STAND_BACK} of the lean) and the hip to that sole.
     */
    static float[] feet(DragonModel m, DragonPose at, int[] legs) {
        int np = m.parts.length;
        FOOT_SIDE = new int[np];
        FOOT_SHANK = new boolean[np];
        FOOT_X = new float[np];
        FOOT_Y = new float[np];
        FOOT_Z = new float[np];
        FOOT_FLAT = new float[np];
        FOOT_SPREAD = new float[np];
        java.util.Arrays.fill(FOOT_SIDE, -1);
        float[] out = new float[7];
        float slant = 0.0F;
        float lowest = Float.MAX_VALUE;
        float hipY = 0.0F;
        for (int side = 0; side < 2; side++) {
            String foot = side == 0 ? "Foot L" : "Foot R";
            String legName = side == 0 ? "Leg L" : "Leg R";
            // after 4.8.2, the owner's new file's articulated toes: "L · foretoe 1" to 3 the forward toes, "L · opposing hallux" the rear
            // one, each with its dorsal scutes and hooked talon ("L · foretoe 1 · hooked talon")
            String mark = side == 0 ? "L · " : "R · ";
            String[] newToes = {mark + "foretoe 1", mark + "foretoe 2", mark + "foretoe 3", mark + "opposing hallux"};
            // the toes first (each one's root and the turn laying it flat), then the parts that ride on them
            float palmX = 0.0F;
            float palmY = 0.0F;
            float palmZ = 0.0F;
            for (int i = 0; i < np; i++) {
                DragonModel.Part part = m.parts[i];
                if (part.name.startsWith(foot) && part.name.contains("palm")) {
                    float[] c = centre(part);
                    palmX = c[0];
                    palmY = c[1];
                    palmZ = c[2];
                }
            }
            out[side] = palmY;
            out[2 + side] = palmZ;
            String[] toes = {"forward toe 0", "forward toe 1", "forward toe 2", "rear toe"};
            String[][] riders = {{"pointed claw 0", "toe scale 0"}, {"pointed claw 1", "toe scale 1"}, {"pointed claw 2", "toe scale 2"}, {"rear claw"}};
            for (int k = 0; k < toes.length; k++) {
                int toe = -1;
                for (int i = 0; i < np; i++) {
                    if (m.parts[i].name.startsWith(foot) && m.parts[i].name.contains(toes[k]) || m.parts[i].name.equals(newToes[k])) {
                        toe = i;
                    }
                }
                if (toe < 0) {
                    continue;
                }
                DragonModel.Part part = m.parts[toe];
                // its root: the highest point; its tip: the farthest from the root
                int nv = part.vertices();
                int root = 0;
                for (int v = 1; v < nv; v++) {
                    if (part.pos[v * 3 + 1] > part.pos[root * 3 + 1]) {
                        root = v;
                    }
                }
                float rx = part.pos[root * 3];
                float ry = part.pos[root * 3 + 1];
                float rz = part.pos[root * 3 + 2];
                float far = -1.0F;
                float dy = 0.0F;
                float dz = 0.0F;
                for (int v = 0; v < nv; v++) {
                    float ey = part.pos[v * 3 + 1] - ry;
                    float ez = part.pos[v * 3 + 2] - rz;
                    if (ey * ey + ez * ez > far) {
                        far = ey * ey + ez * ez;
                        dy = ey;
                        dz = ez;
                    }
                }
                float flat = Math.abs(dz) < 1.0E-4F ? 0.0F : (float) Math.toDegrees(Math.atan(dy / dz)) * 0.92F;
                float[] c = centre(part);
                float spread = k == 3 ? 0.0F : -12.0F * Math.signum(c[0] - palmX) * (Math.abs(c[0] - palmX) > 0.08F ? 1.0F : 0.0F);
                for (int i = 0; i < np; i++) {
                    String name = m.parts[i].name;
                    boolean mine = i == toe;
                    for (String r : riders[k]) {
                        mine |= name.startsWith(foot) && name.contains(r);
                    }
                    mine |= name.startsWith(newToes[k] + " · ");
                    if (mine) {
                        FOOT_X[i] = rx;
                        FOOT_Y[i] = ry;
                        FOOT_Z[i] = rz;
                        FOOT_FLAT[i] = flat;
                        FOOT_SPREAD[i] = spread;
                    }
                }
            }
            for (int i = 0; i < np; i++) {
                String name = m.parts[i].name;
                if (name.startsWith(foot) || name.startsWith(legName) || toe(name) == side) {
                    FOOT_SIDE[i] = side;
                    FOOT_SHANK[i] = name.startsWith(legName);
                    if (FOOT_SHANK[i]) {
                        // the shank's lean: from its highest point to its lowest
                        DragonModel.Part part = m.parts[i];
                        int hi = 0;
                        int lo = 0;
                        for (int v = 1; v < part.vertices(); v++) {
                            hi = part.pos[v * 3 + 1] > part.pos[hi * 3 + 1] ? v : hi;
                            lo = part.pos[v * 3 + 1] < part.pos[lo * 3 + 1] ? v : lo;
                        }
                        float ly = part.pos[hi * 3 + 1] - part.pos[lo * 3 + 1];
                        float lz = part.pos[hi * 3 + 2] - part.pos[lo * 3 + 2];
                        slant = (float) Math.toDegrees(Math.atan2(lz, ly));
                    }
                }
            }
            int bone = legs[side];
            hipY = bone < 0 ? palmY + 1.0F : at.global[bone * 12 + 7];
            float hipZ = bone < 0 ? palmZ : at.global[bone * 12 + 11];
            // standing: the legs turned back (the ankle round the hip), the feet laid flat and level: the lowest point of them
            double back = Math.toRadians(-slant * STAND_BACK);
            double ay = palmY - hipY;
            double az = palmZ - hipZ;
            double ankleY = hipY + ay * Math.cos(back) - az * Math.sin(back);
            for (int i = 0; i < np; i++) {
                DragonModel.Part part = m.parts[i];
                if (FOOT_SIDE[i] != side || FOOT_SHANK[i]) {
                    continue;
                }
                for (int v = 0; v < part.vertices(); v++) {
                    float y = part.pos[v * 3 + 1];
                    float z = part.pos[v * 3 + 2];
                    if (FOOT_FLAT[i] != 0.0F) {
                        double f = Math.toRadians(FOOT_FLAT[i]);
                        float ty = y - FOOT_Y[i];
                        float tz = z - FOOT_Z[i];
                        y = FOOT_Y[i] + (float) (ty * Math.cos(f) - tz * Math.sin(f));
                    }
                    lowest = (float) Math.min(lowest, ankleY + (y - palmY));
                }
            }
        }
        out[4] = slant;
        out[5] = lowest == Float.MAX_VALUE ? 0.0F : lowest;
        out[6] = hipY - out[5];
        return out;
    }

    /**
     * After 4.8.2, the owner's new file: whether a part is one of a wing's flight feathers or its cinders ("L · swept primary 07",
     * "R · lesser covert 03", "L · scattered flame cinders"): the wing's (Shape.wings, wingSide), alive as fire.
     */
    static boolean feather(String name) {
        return (name.startsWith("L · ") || name.startsWith("R · "))
            && (name.contains("swept primary") || name.contains("lesser covert") || name.contains("flame cinders"));
    }

    /** After 4.8.2, the new file's articulated toes and what rides on them (scutes, talons): their foot's side (0 left, 1 right), or -1. */
    static int toe(String name) {
        if (!name.contains("foretoe") && !name.contains("hallux")) {
            return -1;
        }
        return name.startsWith("L · ") ? 0 : name.startsWith("R · ") ? 1 : -1;
    }

    static float[] centre(DragonModel.Part part) {
        float[] c = new float[3];
        int n = Math.max(1, part.vertices());
        for (int v = 0; v < part.vertices(); v++) {
            for (int r = 0; r < 3; r++) {
                c[r] += part.pos[v * 3 + r] / n;
            }
        }
        return c;
    }

    /** How much of the shank's forward lean is taken back standing (its feet under its body). */
    static final float STAND_BACK = 0.6F;
    /** Walking: each leg's swing each way (degrees), how high a foot is lifted (model units). */
    static final float WALK_SWING = 50.0F;
    static final float WALK_LIFT = 0.45F;

    /** Blocks walked for one stride (a step of each foot): the feet planted (a little over, so the step is never fussy). */
    public static float stride(Shape sh) {
        return (float) (4.0 * sh.legLength * Math.sin(Math.toRadians(WALK_SWING)) * PhoenixLook.SCALE * 1.35);
    }

    /**
     * The streamer {@code k}'s straight line (Shape.straight): its parts ordered from its root along the curl (each to the nearest
     * left, from the bone's pivot), each one's way along the curl (from the one before to the one after), how far along it is; its
     * place on the line from the pivot along {@link #TAIL_WAY} (fanned out: the first streamer to the right, the last to the left) as
     * far as it was along the curl, turned by the least turn that takes its way onto the line's.
     */
    static void straighten(DragonModel m, DragonPose rest, int k, float[] way, float[][] out, float[] along) {
        int bone = m.bone("tail." + (k + 1));
        if (bone < 0) {
            return;
        }
        java.util.List<Integer> parts = new java.util.ArrayList<>();
        for (int i = 0; i < m.parts.length; i++) {
            if (m.parts[i].name.startsWith("Tail " + (k + 1)) && m.parts[i].vertices() > 0) {
                parts.add(i);
            }
        }
        int n = parts.size();
        if (n < 2) {
            return;
        }
        float[][] c = new float[n][3];
        for (int j = 0; j < n; j++) {
            DragonModel.Part part = m.parts[parts.get(j)];
            int nv = part.vertices();
            for (int v = 0; v < nv; v++) {
                for (int r = 0; r < 3; r++) {
                    c[j][r] += part.pos[v * 3 + r] / nv;
                }
            }
        }
        // the chain, from the pivot
        int[] order = new int[n];
        float[] s = new float[n];
        boolean[] used = new boolean[n];
        float px = rest.global[bone * 12 + 3];
        float py = rest.global[bone * 12 + 7];
        float pz = rest.global[bone * 12 + 11];
        float cx = px;
        float cy = py;
        float cz = pz;
        float run = 0.0F;
        for (int j = 0; j < n; j++) {
            int best = -1;
            float bd = Float.MAX_VALUE;
            for (int q = 0; q < n; q++) {
                if (!used[q]) {
                    float d = dist(c[q], cx, cy, cz);
                    if (d < bd) {
                        bd = d;
                        best = q;
                    }
                }
            }
            used[best] = true;
            order[j] = best;
            run += bd;
            s[j] = run;
            cx = c[best][0];
            cy = c[best][1];
            cz = c[best][2];
        }
        float total = Math.max(1.0E-3F, run);
        float wl = (float) Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);
        float dx = way[0] / wl;
        float dy = way[1] / wl;
        float dz = way[2] / wl;
        for (int j = 0; j < n; j++) {
            int q = order[j];
            // its way along the curl: from the one before (or the pivot) to the one after (or itself), past any at the same place
            float[] a = j > 0 ? c[order[j - 1]] : new float[] {px, py, pz};
            float[] b = c[order[Math.min(n - 1, j + 1)]];
            for (int f = j + 1; f < n && dist(b, a[0], a[1], a[2]) < 0.05F; f++) {
                b = c[order[f]];
            }
            float tx = b[0] - a[0];
            float ty = b[1] - a[1];
            float tz = b[2] - a[2];
            float tl = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            float[] r = tl < 1.0E-4F ? new float[] {1, 0, 0, 0, 1, 0, 0, 0, 1} : onto(tx / tl, ty / tl, tz / tl, dx, dy, dz);
            float gx = px + dx * s[j];
            float gy = py + dy * s[j];
            float gz = pz + dz * s[j];
            float[] mv = new float[12];
            for (int row = 0; row < 3; row++) {
                mv[row * 4] = r[row * 3];
                mv[row * 4 + 1] = r[row * 3 + 1];
                mv[row * 4 + 2] = r[row * 3 + 2];
            }
            // v' = R (v - c) + g
            mv[3] = gx - (r[0] * c[q][0] + r[1] * c[q][1] + r[2] * c[q][2]);
            mv[7] = gy - (r[3] * c[q][0] + r[4] * c[q][1] + r[5] * c[q][2]);
            mv[11] = gz - (r[6] * c[q][0] + r[7] * c[q][1] + r[8] * c[q][2]);
            out[parts.get(q)] = mv;
            along[parts.get(q)] = s[j] / total;
        }
    }

    static float dist(float[] p, float x, float y, float z) {
        float dx = p[0] - x;
        float dy = p[1] - y;
        float dz = p[2] - z;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** The least turn (3 x 3 row-major) taking unit a onto unit b (Rodrigues; half a turn about a square axis when opposite). */
    static float[] onto(float ax, float ay, float az, float bx, float by, float bz) {
        float vx = ay * bz - az * by;
        float vy = az * bx - ax * bz;
        float vz = ax * by - ay * bx;
        float c = ax * bx + ay * by + az * bz;
        if (c < -0.9999F) {
            // opposite: half a turn about any axis square to a
            float ux = Math.abs(ax) < 0.9F ? 1 : 0;
            float uy = ux == 1 ? 0 : 1;
            float kx = ay * 0 - az * uy;
            float ky = az * ux - ax * 0;
            float kz = ax * uy - ay * ux;
            float kl = (float) Math.sqrt(kx * kx + ky * ky + kz * kz);
            kx /= kl;
            ky /= kl;
            kz /= kl;
            return new float[] {2 * kx * kx - 1, 2 * kx * ky, 2 * kx * kz, 2 * ky * kx, 2 * ky * ky - 1, 2 * ky * kz, 2 * kz * kx, 2 * kz * ky,
                2 * kz * kz - 1};
        }
        float f = 1.0F / (1.0F + c);
        return new float[] {1 - f * (vy * vy + vz * vz), -vz + f * vx * vy, vy + f * vx * vz, vz + f * vx * vy, 1 - f * (vx * vx + vz * vz),
            -vx + f * vy * vz, -vy + f * vx * vz, vx + f * vy * vz, 1 - f * (vx * vx + vy * vy)};
    }

    /**
     * The three streamers' straight lines (rest space: down along the upright body, a little back, fanned): in flight the body leans
     * forward into it, so down is back: they stream out straight behind it (the owner's drawing: the middle one straight back, the
     * outer two a little out to each side).
     */
    static final float[][] TAIL_WAY = {{0.2F, -1.0F, 0.22F}, {0.0F, -1.0F, 0.25F}, {-0.2F, -1.0F, 0.22F}};
    /**
     * After 4.8.2, the chains' waves ({@link #skin}): side to side and up and down at the tip (model units), less of each at full
     * speed; waves along a chain (radians over its length); their rate (radians a second), more at speed; the tip's flutter.
     */
    static final float TAIL_SWAY = 0.55F;
    static final float TAIL_SWAY_FAST = 0.25F;
    static final float TAIL_HEAVE = 0.4F;
    static final float TAIL_HEAVE_FAST = 0.2F;
    static final float TAIL_WAVES = 5.2F;
    static final float TAIL_WAVE_RATE = 3.6F;
    static final float TAIL_WAVE_FAST = 2.8F;
    static final float TAIL_FLUTTER = 0.12F;
    static final float TAIL_FLUTTER_RATE = 9.0F;

    static float smooth(float a, float b, float x) {
        float t = clamp((x - a) / (b - a));
        return t * t * (3.0F - 2.0F * t);
    }

    /** Standing: back and down from the root to the ground behind it, fanned wider. */
    static final float[][] TAIL_GROUND = {{0.32F, -0.5F, 1.0F}, {0.0F, -0.5F, 1.0F}, {-0.32F, -0.5F, 1.0F}};

    private static float[] restPos = new float[0];
    /** 5.7.0: the eye's rest reworked (PhoenixEye.shape), each frame. */
    private static float[] eyeRest = new float[0];
    private static float[] restNrm = new float[0];

    /**
     * A part skinned (DragonPose.skin), a tail streamer's flame first laid out on its straight line: streaming down behind it in the air
     * (Shape.straight), lying back along the ground as it stands ({@code mo}'s perch, Shape.lying); a slow wave running down it so it is
     * never stiff. 3.7.4: a foot's parts laid flat and levelled on the ground ({@link #feet}: each toe turned flat about its root and
     * fanned, curling as the foot is lifted; the whole foot turned about its ankle against its leg's turn; the foot and shank lifted in a
     * step). One thread (the render thread; the previews and tests one each).
     */
    public static void skin(Shape sh, DragonPose pose, int index, DragonModel.Part part, float[] pos, float[] nrm, Motion mo, float seconds) {
        if (sh.clips) {
            // 5.6.5: the owner's clips move every bone of it (the toes and the tail's ribbons too): skinned as they are
            int slot = sh.eye == null ? -1 : sh.eye.slot(index);
            if (slot >= 0) {
                // 5.7.0: its own eyes reworked (PhoenixEye: the scowl and the blink; their inner corners lie in the bill's part)
                if (eyeRest.length < part.vertices() * 3) {
                    eyeRest = new float[part.vertices() * 3];
                }
                PhoenixEye.shape(sh.eye, slot, part, mo.blink, eyeRest);
                pose.skin(part, eyeRest, part.nrm, pos, nrm);
                return;
            }
            pose.skin(part, pos, nrm);
            return;
        }
        if (index == sh.bill && mo.beak > 0.001F && sh.jaw.length == part.vertices()) {
            jaw(sh, pose, part, pos, nrm, mo.beak);
            return;
        }
        if (sh.footSide[index] >= 0) {
            foot(sh, pose, index, part, pos, nrm, mo);
            return;
        }
        float ground = mo.perch;
        float[] air = sh.straight[index];
        float[] lie = sh.lying[index];
        if (sh.fan[index] >= 0 && sh.fans > 1) {
            fan(sh, pose, index, part, pos, nrm, seconds);
            return;
        }
        if (air == null || lie == null) {
            pose.skin(part, pos, nrm);
            return;
        }
        int nv = part.vertices();
        if (restPos.length < nv * 3) {
            restPos = new float[nv * 3];
            restNrm = new float[nv * 3];
        }
        float g = clamp(ground);
        float u = sh.along[index];
        int k = sh.streamer[index];
        // after 4.8.2 (the owner: "give it some love with the tails as well"): each chain a long wave rolling down it, side to side and
        // up and down out of step, growing to its tip, the tip fluttering; quicker and flatter at speed, slower and lower lying on the
        // ground; each link turned with the chain's curve where it is (its slope), so the chain bends as a chain
        float sp = clamp(mo.speed);
        float ph = (k < 0 ? index * 0.05F : k * 2.1F);
        float len = k < 0 ? 1.0F : sh.tailLength[k];
        float uLat = (float) Math.pow(u, 1.3);
        float uUp = (float) Math.pow(u, 1.5);
        float fLat = TAIL_WAVE_RATE + TAIL_WAVE_FAST * sp - 1.6F * g;
        float fUp = fLat * 1.27F;
        float aLat = (TAIL_SWAY - TAIL_SWAY_FAST * sp) * (1.0F - 0.55F * g);
        float aUp = (TAIL_HEAVE - TAIL_HEAVE_FAST * sp) * (1.0F - g);
        float argLat = u * TAIL_WAVES - seconds * fLat + ph;
        float argUp = u * TAIL_WAVES * 1.3F - seconds * fUp + ph + 1.7F;
        float tip = smooth(0.6F, 1.0F, u) * (1.0F - g);
        float argTip = seconds * (TAIL_FLUTTER_RATE + 5.0F * sp) + u * 11.0F + ph;
        float lat = aLat * uLat * (float) Math.sin(argLat) + TAIL_FLUTTER * tip * (float) Math.sin(argTip);
        float up = aUp * uUp * (float) Math.sin(argUp);
        // the slopes (per model unit along the line)
        float dLat = aLat * (1.3F * (float) Math.pow(Math.max(u, 1.0E-3F), 0.3) * (float) Math.sin(argLat) + uLat * TAIL_WAVES * (float) Math.cos(argLat)) / len;
        float dUp = aUp * (1.5F * (float) Math.sqrt(u) * (float) Math.sin(argUp) + uUp * TAIL_WAVES * 1.3F * (float) Math.cos(argUp)) / len;
        // the line's way (in the air or lying), across it (the model's x made square to it) and over it
        float[] wa = TAIL_WAY[Math.max(0, k)];
        float[] wg = TAIL_GROUND[Math.max(0, k)];
        float dx = wa[0] + (wg[0] - wa[0]) * g;
        float dy = wa[1] + (wg[1] - wa[1]) * g;
        float dz = wa[2] + (wg[2] - wa[2]) * g;
        float dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= dl;
        dy /= dl;
        dz /= dl;
        float ex = 1.0F - dx * dx;
        float ey = -dx * dy;
        float ez = -dx * dz;
        float el = (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
        ex /= el;
        ey /= el;
        ez /= el;
        float ox = dy * ez - dz * ey;
        float oy = dz * ex - dx * ez;
        float oz = dx * ey - dy * ex;
        float px = k < 0 ? 0.0F : sh.tailPivot[k][0];
        float py = k < 0 ? 0.0F : sh.tailPivot[k][1];
        float pz = k < 0 ? 0.0F : sh.tailPivot[k][2];
        float at = u * len;
        for (int v = 0; v < nv; v++) {
            float x = part.pos[v * 3];
            float y = part.pos[v * 3 + 1];
            float z = part.pos[v * 3 + 2];
            float ax = air[0] * x + air[1] * y + air[2] * z + air[3];
            float ay = air[4] * x + air[5] * y + air[6] * z + air[7];
            float az = air[8] * x + air[9] * y + air[10] * z + air[11];
            float lx = lie[0] * x + lie[1] * y + lie[2] * z + lie[3];
            float ly = lie[4] * x + lie[5] * y + lie[6] * z + lie[7];
            float lz = lie[8] * x + lie[9] * y + lie[10] * z + lie[11];
            float qx = ax + (lx - ax) * g;
            float qy = ay + (ly - ay) * g;
            float qz = az + (lz - az) * g;
            // how far along the line from the link's middle: the link turned with the chain's slope there
            float off = (qx - px) * dx + (qy - py) * dy + (qz - pz) * dz - at;
            float side = lat + dLat * off;
            float over = up + dUp * off;
            restPos[v * 3] = qx + ex * side + ox * over;
            restPos[v * 3 + 1] = qy + ey * side + oy * over;
            restPos[v * 3 + 2] = qz + ez * side + oz * over;
            float nx = part.nrm[v * 3];
            float ny = part.nrm[v * 3 + 1];
            float nz = part.nrm[v * 3 + 2];
            float anx = air[0] * nx + air[1] * ny + air[2] * nz;
            float any = air[4] * nx + air[5] * ny + air[6] * nz;
            float anz = air[8] * nx + air[9] * ny + air[10] * nz;
            restNrm[v * 3] = anx + (lie[0] * nx + lie[1] * ny + lie[2] * nz - anx) * g;
            restNrm[v * 3 + 1] = any + (lie[4] * nx + lie[5] * ny + lie[6] * nz - any) * g;
            restNrm[v * 3 + 2] = anz + (lie[8] * nx + lie[9] * ny + lie[10] * nz - anz) * g;
        }
        pose.skin(part, restPos, restNrm, pos, nrm);
    }

    /** After 4.8.2: how far the fan's outer plumes open and shut as it breathes (degrees), and each plume's own flutter. */
    static final float FAN_BREATHE = 7.0F;
    static final float FAN_FLUTTER = 2.2F;

    /**
     * After 4.8.2 (the owner: "give it some love with the tails as well"): a plume of the blue tail fan turned about the tail's root,
     * square to the fan: the fan slowly opening and closing (the outer plumes most, the middle one still), each plume fluttering a
     * little on its own.
     */
    static void fan(Shape sh, DragonPose pose, int index, DragonModel.Part part, float[] pos, float[] nrm, float seconds) {
        int nv = part.vertices();
        if (restPos.length < nv * 3) {
            restPos = new float[nv * 3];
            restNrm = new float[nv * 3];
        }
        int i = sh.fan[index];
        float mid = (sh.fans - 1) * 0.5F;
        float deg = (i - mid) / mid * FAN_BREATHE * (0.5F + 0.5F * (float) Math.sin(seconds * 1.6F))
            + FAN_FLUTTER * (float) Math.sin(seconds * 5.3F + i * 0.9F);
        double a = Math.toRadians(deg);
        float c = (float) Math.cos(a);
        float s = (float) Math.sin(a);
        float kx = sh.fanAxis[0];
        float ky = sh.fanAxis[1];
        float kz = sh.fanAxis[2];
        for (int v = 0; v < nv; v++) {
            for (int w = 0; w < 2; w++) {
                float[] src = w == 0 ? part.pos : part.nrm;
                float[] dst = w == 0 ? restPos : restNrm;
                float x = src[v * 3] - (w == 0 ? sh.fanPivot[0] : 0.0F);
                float y = src[v * 3 + 1] - (w == 0 ? sh.fanPivot[1] : 0.0F);
                float z = src[v * 3 + 2] - (w == 0 ? sh.fanPivot[2] : 0.0F);
                // Rodrigues: v c + (k x v) s + k (k . v)(1 - c)
                float d = kx * x + ky * y + kz * z;
                float rx = x * c + (ky * z - kz * y) * s + kx * d * (1.0F - c);
                float ry = y * c + (kz * x - kx * z) * s + ky * d * (1.0F - c);
                float rz = z * c + (kx * y - ky * x) * s + kz * d * (1.0F - c);
                dst[v * 3] = rx + (w == 0 ? sh.fanPivot[0] : 0.0F);
                dst[v * 3 + 1] = ry + (w == 0 ? sh.fanPivot[1] : 0.0F);
                dst[v * 3 + 2] = rz + (w == 0 ? sh.fanPivot[2] : 0.0F);
            }
        }
        pose.skin(part, restPos, restNrm, pos, nrm);
    }

    /** 3.7.7: how far the lower jaw turns down with the beak wide open (degrees). */
    public static final float JAW_OPEN = 30.0F;
    /** 3.7.7, breathing fire (degrees about the model's x, nose up positive): the body reared back, the neck thrust out, the head. */
    static final float BREATH_REAR = 10.0F;
    static final float BREATH_THRUST = -22.0F;
    static final float BREATH_HEAD = 16.0F;

    /** 3.7.7: the bill skinned with its lower jaw turned down about the hinge by {@code open} of {@link #JAW_OPEN} (Shape.bill). */
    static void jaw(Shape sh, DragonPose pose, DragonModel.Part part, float[] pos, float[] nrm, float open) {
        int nv = part.vertices();
        if (restPos.length < nv * 3) {
            restPos = new float[nv * 3];
            restNrm = new float[nv * 3];
        }
        double a = Math.toRadians(JAW_OPEN * clamp(open));
        float c = (float) Math.cos(a);
        float s = (float) Math.sin(a);
        float hy = sh.hingeY;
        float hz = sh.hingeZ;
        for (int v = 0; v < nv; v++) {
            float x = part.pos[v * 3];
            float y = part.pos[v * 3 + 1];
            float z = part.pos[v * 3 + 2];
            float nx = part.nrm[v * 3];
            float ny = part.nrm[v * 3 + 1];
            float nz = part.nrm[v * 3 + 2];
            if (sh.jaw[v]) {
                // about the model's x through the hinge: the jaw's tip (toward -Z, ahead) swings down
                float dy = y - hy;
                float dz = z - hz;
                y = hy + dy * c + dz * s;
                z = hz - dy * s + dz * c;
                float qy = ny * c + nz * s;
                nz = -ny * s + nz * c;
                ny = qy;
            }
            restPos[v * 3] = x;
            restPos[v * 3 + 1] = y;
            restPos[v * 3 + 2] = z;
            restNrm[v * 3] = nx;
            restNrm[v * 3 + 1] = ny;
            restNrm[v * 3 + 2] = nz;
        }
        pose.skin(part, restPos, restNrm, pos, nrm);
    }

    /** 3.7.7: how far from the corners of the mouth toward the jaws' tips the flame leaves the beak (inside the gape). */
    static final float GAPE = 0.7F;

    /**
     * 3.7.7: where the flame leaves the open beak and the beak's way out, from the skinned bill and the two mouth lines (as {@link #skin}
     * leaves them, in any frame the three share: the model's, or placed in the world): {@code out} gets the point between the jaws a little
     * inside the gape (x, y, z) and the way from the corners of the mouth between the jaws' tips (unit). False when the model has no split
     * bill.
     */
    public static boolean gape(Shape sh, float[] bill, float[] lineA, float[] lineB, double[] out) {
        if (sh.bill < 0 || sh.billTip < 0 || sh.jawTip < 0 || sh.corners[1] < 0 || sh.corners[3] < 0) {
            return false;
        }
        int a = sh.corners[1] * 3;
        int b = sh.corners[3] * 3;
        double hx = (lineA[a] + lineB[b]) * 0.5;
        double hy = (lineA[a + 1] + lineB[b + 1]) * 0.5;
        double hz = (lineA[a + 2] + lineB[b + 2]) * 0.5;
        int u = sh.billTip * 3;
        int l = sh.jawTip * 3;
        double tx = (bill[u] + bill[l]) * 0.5;
        double ty = (bill[u + 1] + bill[l + 1]) * 0.5;
        double tz = (bill[u + 2] + bill[l + 2]) * 0.5;
        double wx = tx - hx;
        double wy = ty - hy;
        double wz = tz - hz;
        double len = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (len < 1.0E-6) {
            return false;
        }
        out[0] = hx + wx * GAPE;
        out[1] = hy + wy * GAPE;
        out[2] = hz + wz * GAPE;
        out[3] = wx / len;
        out[4] = wy / len;
        out[5] = wz / len;
        return true;
    }

    /** A foot part skinned from its rest laid flat, levelled, lifted (see {@link #skin}). */
    static void foot(Shape sh, DragonPose pose, int index, DragonModel.Part part, float[] pos, float[] nrm, Motion mo) {
        int side = sh.footSide[index];
        int nv = part.vertices();
        if (restPos.length < nv * 3) {
            restPos = new float[nv * 3];
            restNrm = new float[nv * 3];
        }
        float curl = clamp(mo.curl[side]);
        float flat = clamp(mo.flat);
        boolean toe = !sh.shank[index] && sh.toeFlat[index] != 0.0F;
        double ta = Math.toRadians(toe ? sh.toeFlat[index] * flat * (1.0F - curl) - Math.signum(sh.toeFlat[index]) * 22.0F * curl : 0.0F);
        double sa = Math.toRadians(toe ? sh.toeSpread[index] * flat : 0.0F);
        double la = Math.toRadians(sh.shank[index] ? 0.0F : mo.level[side]);
        double tc = Math.cos(ta);
        double ts = Math.sin(ta);
        double sc = Math.cos(sa);
        double ss = Math.sin(sa);
        double lc = Math.cos(la);
        double ls = Math.sin(la);
        float ay = sh.ankleY[side];
        float az = sh.ankleZ[side];
        float lift = mo.lift[side];
        for (int v = 0; v < nv; v++) {
            double x = part.pos[v * 3];
            double y = part.pos[v * 3 + 1];
            double z = part.pos[v * 3 + 2];
            double nx = part.nrm[v * 3];
            double ny = part.nrm[v * 3 + 1];
            double nz = part.nrm[v * 3 + 2];
            if (toe) {
                // laid flat about its root (about x), then fanned (about y)
                double py = y - sh.toeY[index];
                double pz = z - sh.toeZ[index];
                y = sh.toeY[index] + py * tc - pz * ts;
                z = sh.toeZ[index] + py * ts + pz * tc;
                double qy = ny * tc - nz * ts;
                nz = ny * ts + nz * tc;
                ny = qy;
                double px = x - sh.toeX[index];
                pz = z - sh.toeZ[index];
                x = sh.toeX[index] + px * sc + pz * ss;
                z = sh.toeZ[index] - px * ss + pz * sc;
                double qx = nx * sc + nz * ss;
                nz = -nx * ss + nz * sc;
                nx = qx;
            }
            if (la != 0.0) {
                // the foot kept level against its leg's turn, about the ankle
                double py = y - ay;
                double pz = z - az;
                y = ay + py * lc - pz * ls;
                z = az + py * ls + pz * lc;
                double qy = ny * lc - nz * ls;
                nz = ny * ls + nz * lc;
                ny = qy;
            }
            restPos[v * 3] = (float) x;
            restPos[v * 3 + 1] = (float) (y + lift);
            restPos[v * 3 + 2] = (float) z;
            restNrm[v * 3] = (float) nx;
            restNrm[v * 3 + 1] = (float) ny;
            restNrm[v * 3 + 2] = (float) nz;
        }
        pose.skin(part, restPos, restNrm, pos, nrm);
    }

    /**
     * The fire alive (the owner: "the body is made of flames ... moving flames"; the reference: Marco's blue fire never still, flowing
     * like liquid): every fire part flows all the time: waves run out along it from its root to its tips, licking upward and fluttering
     * side to side, the tips moving most (their reach), the warm flames (tail, mane, wings' fire) more than the cool plumage.
     * {@code part} is model part {@code index}; pos and nrm its skinned vertices (model units), changed in place.
     */
    public static void flame(Shape sh, int index, DragonModel.Part part, float[] pos, float[] nrm, float seconds) {
        if (!sh.fire[index] || sh.streamer[index] >= 0) {
            return;
        }
        float[] reach = sh.reach[index];
        if (sh.calm[index]) {
            // after 4.8.2: the wings rippled as the owner's file ripples them: each part bent whole, up and down, by a wave running out
            // to its tip and a second, quicker and smaller, across it (no point shaken on its own)
            float ph = index * 0.37F;
            int n = part.vertices();
            for (int v = 0; v < n; v++) {
                float r = reach[v];
                float amp = RIPPLE * r * (float) Math.sqrt(r);
                float bend = (float) Math.sin(r * 3.2F - seconds * 4.6F + ph) + 0.35F * (float) Math.sin(r * 6.3F - seconds * 7.9F + ph * 1.7F);
                pos[v * 3 + 1] += amp * bend;
            }
            return;
        }
        float amp0 = part.kind == PhoenixLook.WARM ? FLAME : FLAME * 0.6F;
        float t = seconds;
        float phase = index * 1.618F;
        int n = part.vertices();
        for (int v = 0; v < n; v++) {
            float r = reach[v];
            if (r < 0.05F) {
                continue;
            }
            float amp = amp0 * r * (float) Math.sqrt(r);
            float x = pos[v * 3];
            float y = pos[v * 3 + 1];
            float z = pos[v * 3 + 2];
            // a wave running out to the tips, and a quicker flicker crossing it
            float run = r * 7.0F - t * 9.0F + phase;
            float w1 = (float) Math.sin(run);
            float w2 = (float) Math.sin(run * 1.7F + x * 1.3F + z * 0.9F - t * 5.3F);
            float lick = 0.5F + 0.5F * (float) Math.sin(run * 0.8F + y * 1.1F - t * 6.7F);
            float side = (float) Math.sin(run * 1.3F + 1.0F + y * 0.7F);
            // 3.7.0: the edges and tips licking up like the tips of flames, each flickering on its own
            float tip = Math.max(0.0F, (r - 0.55F) / 0.45F);
            float flick = (float) Math.sin(t * 15.0F + phase * 3.0F + v * 0.37F) * (float) Math.sin(t * 6.1F + v * 0.11F);
            pos[v * 3] += nrm[v * 3] * amp * 0.55F * w1 + amp * 0.35F * side;
            pos[v * 3 + 1] += nrm[v * 3 + 1] * amp * 0.55F * w1 + amp * (0.45F * lick + 0.15F * w2) + amp * tip * tip * (0.7F * lick * lick + 0.25F * flick);
            pos[v * 3 + 2] += nrm[v * 3 + 2] * amp * 0.55F * w1 + amp * 0.25F * w2;
        }
    }

    /**
     * 3.7.0 (the owner: "more skin moving itself like it's made of fire"; "it should also glow"): the heat running over a fire part's
     * skin at a vertex (0 to 1: how far toward white it burns): bright bands flowing out along it from its root to its tips, broken up
     * across it, flaring at the tips. {@code r} its reach (Shape.reach), (x, z) its place (model units).
     */
    /** After 4.8.2: the wings' smooth ripple at a part's tip (model units, {@link #flame}); their heat's share ({@link Shape#calm}). */
    static final float RIPPLE = 0.16F;
    public static final float CALM_HEAT = 0.3F;

    /** After 4.8.2: a part's share of its heat (PhoenixFx.emit, the previews): the calm wings' fainter, the chains' a little less. */
    public static float heatShare(Shape sh, int index) {
        return sh.calm[index] ? CALM_HEAT : sh.streamer[index] >= 0 ? 0.7F : 1.0F;
    }

    /**
     * After 4.8.2 (the owner, with a still of Marco's phoenix: "the phoenix should have yellow flames as well"): how much gold flame a
     * point of a painted feather has now (0 to 1; PhoenixLook.goldFlame colours it): a flame rising through the feather from its root to
     * its tip, again and again, each feather on its own beat and glowing gold for a while then blue again ({@link #GOLD_RATE}, its
     * strength's slow swell), so the wings are always part gold, never all.
     */
    public static float gold(Shape sh, int index, float r, float seconds) {
        if (!sh.painted[index] || !sh.fire[index]) {
            return 0.0F;
        }
        float ph = index * 2.399F;
        float swell = 0.5F + 0.5F * (float) Math.sin(seconds * GOLD_SWELL + ph * 1.7F);
        swell = Math.max(0.0F, Math.min(1.0F, (swell - 0.3F) / 0.5F));
        if (swell <= 0.0F) {
            return 0.0F;
        }
        float rise = 0.5F + 0.5F * (float) Math.sin(r * 3.6F - seconds * GOLD_RATE + ph);
        float lick = rise * rise * (3.0F - 2.0F * rise);
        return swell * swell * (3.0F - 2.0F * swell) * (0.35F + 0.65F * lick);
    }

    /** The gold flames' rise up a feather (radians a second) and the slow swell of each feather's gold (radians a second). */
    static final float GOLD_RATE = 3.4F;
    static final float GOLD_SWELL = 0.75F;

    public static float heat(int index, float r, float x, float z, float seconds) {
        float phase = index * 1.618F;
        float band = (float) Math.sin(r * 8.5F - seconds * 7.5F + phase + 0.9F * Math.sin(x * 0.8F + z * 0.6F + seconds * 1.3F));
        float b = Math.max(0.0F, band);
        b = b * b * b;
        float flare = (float) Math.max(0.0F, Math.sin(seconds * 11.0F + phase * 2.3F + x * 0.5F)) * Math.max(0.0F, r - 0.7F) * 2.0F;
        return Math.min(1.0F, b * (0.35F + 0.65F * r) + flare * 0.5F);
    }

    /** As {@link #flame}, every part's index found by identity (previews). */
    public static void flame(Shape sh, DragonModel m, DragonModel.Part part, float[] pos, float[] nrm, float seconds) {
        for (int i = 0; i < m.parts.length; i++) {
            if (m.parts[i] == part) {
                flame(sh, i, part, pos, nrm, seconds);
                return;
            }
        }
    }

    /**
     * How many tongues of fire stream off the body at once (the effect's budget: about 40 quads each). 3.7.0 (the owner: "less
     * particles, more skin moving itself like it's made of fire"): 24, was 64; the skin flows more ({@link #flame}, {@link #heat}).
     */
    public static final int TONGUES = 24;

    /** How long a tongue of fire lasts (ticks, the shortest), how high it rises in that time (blocks). */
    public static final float TONGUE_LIFE = 8.0F;
    public static final float TONGUE_RISE = 1.1F;

    /**
     * Turns {@code bone} by {@code degrees} about an axis given in the MODEL's space (x right of the screen when it faces you: the
     * model's -X is its left wing; y up; z backward, the head toward -Z), through the bone's own pivot: the axis is taken into its
     * parent's rest frame (DragonPose.bend turns about the parent's axes).
     */
    static void turn(DragonPose pose, Shape sh, int bone, float degrees, float ax, float ay, float az) {
        if (bone < 0 || degrees == 0.0F) {
            return;
        }
        int p = sh.parent[bone];
        if (p < 0) {
            pose.bend(bone, degrees, ax, ay, az);
            return;
        }
        float[] r = sh.restRot;
        int o = p * 9;
        float lx = r[o] * ax + r[o + 3] * ay + r[o + 6] * az;
        float ly = r[o + 1] * ax + r[o + 4] * ay + r[o + 7] * az;
        float lz = r[o + 2] * ax + r[o + 5] * ay + r[o + 8] * az;
        float l = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        pose.bend(bone, degrees, lx / l, ly / l, lz / l);
    }

    /** 3.7.1: the wings folded at the sides (degrees: let down, swept back, the elbow back, the hand forward, the tip back). */
    static final float TUCK_DOWN = 58.0F;
    static final float TUCK_BACK = 60.0F;
    static final float TUCK_ELBOW = 75.0F;
    static final float TUCK_HAND = 100.0F;
    static final float TUCK_TIP = 30.0F;

    /** The motion the last pose was made with (its feet's turns: {@link #skin}), for the previews and tests. */
    public static Motion LAST_MOTION;

    /**
     * 3.7.6, the human's moves (the owner: "the arms of the player SHOULD become the wings not create a layer behind them", "for every
     * move literally"): the matrix (3 x 4, row-major) that lays wing {@code side} (0 its left, 1 its right) of {@code pose} (posed shaped
     * as the human: Motion.form 0, its wings straight out level) along that arm of a player, from model units into the arm's own frame
     * (the player model's ModelPart frame after the arm's turn, in blocks: y down the arm from the shoulder toward the hand, x across (the
     * left arm's outside +x, the right's -x), z behind): the wing's root on the shoulder, its length down the arm and on past the hand,
     * its upper face out, its feathers trailing behind the arm; {@code scale} blocks a model unit.
     */
    public static void armWing(com.hexhaki.piece.dragon.DragonPose pose, Shape sh, int side, float scale, float[] out) {
        armWing(pose, sh, side, scale, 0.0F, 0.0F, out);
    }

    /**
     * As above, its feathers drooping toward the ground: ({@code downX}, {@code downZ}) the world's down in the arm's frame across it
     * (its share along the arm left out: 0 when the arm hangs straight down): the wing turned about the arm so its feathers trail
     * between behind and down ({@link #DROOP}), its face seen from behind and before whatever the arm does.
     */
    public static void armWing(com.hexhaki.piece.dragon.DragonPose pose, Shape sh, int side, float scale, float downX, float downZ,
                               float[] out) {
        armWing(pose, sh, side, scale, downX, downZ, DROOP, out);
    }

    /** As above, the feathers drooping by {@code droop} ({@link #DROOP} standing, {@link #FLIGHT_DROOP} flying). */
    public static void armWing(com.hexhaki.piece.dragon.DragonPose pose, Shape sh, int side, float scale, float downX, float downZ,
                               float droop, float[] out) {
        int root = sh.wing[side][0];
        float rx = root < 0 ? 0.0F : pose.global[root * 12 + 3];
        float ry = root < 0 ? sh.shoulder : pose.global[root * 12 + 7];
        float rz = root < 0 ? 0.0F : pose.global[root * 12 + 11];
        float span = side == 0 ? -1.0F : 1.0F;
        float across = side == 0 ? 1.0F : -1.0F;
        // x (across) from the model's up, y (down the arm) from its span, z (behind) from its back; the root a pixel out on the shoulder
        out[0] = 0.0F;
        out[1] = across * scale;
        out[2] = 0.0F;
        out[3] = -across * scale * ry + across * ARM_OUT;
        out[4] = span * scale;
        out[5] = 0.0F;
        out[6] = 0.0F;
        out[7] = -span * scale * rx - ARM_UP;
        out[8] = 0.0F;
        out[9] = 0.0F;
        out[10] = scale;
        out[11] = -scale * rz;
        // the twist about the arm (its y): behind (+z) turned toward the trailing way
        float tx = droop * downX;
        float tz = 1.0F + droop * downZ;
        float tl = (float) Math.sqrt(tx * tx + tz * tz);
        if (tl > 1.0E-4F) {
            float s = tx / tl;
            float c = tz / tl;
            for (int k = 0; k < 4; k++) {
                float x = out[k];
                float z = out[8 + k];
                out[k] = c * x + s * z;
                out[8 + k] = -s * x + c * z;
            }
        }
    }

    /**
     * 4.9.2 (the owner: "Tori Tori No mi's wings in untransformed state still feel like paper sheets with horrible animation the flapping
     * is attrocious"): the arms' wings fold as a bird's do. On the upstroke the outer wing, past its wrist ({@link #FOLD_WRIST} of the
     * span), swings back toward the tail (up to {@link #FOLD_MOST} radians, the farther out the more); on the downstroke it opens out
     * straight again. {@code fold} (0 spread, 1 folded) comes from how fast the arm is rising ({@link #foldFor}).
     * In the wing's model frame: x along the span ({@code span} the way out), z behind.
     */
    public static final float FOLD_WRIST = 0.42F;
    public static final float FOLD_MOST = 1.05F;
    /** The arm's rise (degrees a tick) at which the wing is folded all the way. */
    public static final float FOLD_SPEED = 7.0F;

    /** How far folded the arm's wing is while the arm rises {@code rise} degrees a tick (falling or still: spread). */
    public static float foldFor(float rise) {
        float u = Math.max(0.0F, Math.min(1.0F, rise / FOLD_SPEED));
        return u * u * (3.0F - 2.0F * u);
    }

    /**
     * 4.9.2: the phoenix's own wing rises from its shoulder in a V (its soaring dihedral); laid on a human's arm that rise came on top of
     * the arm's (the stroke's top went past upright, the wings all but meeting over the head; its bottom barely under level). The arm's
     * wing is brought down onto the arm's line by {@link #LEVEL} of that rise (about its root, in the span's upright plane), so the
     * stroke the arm makes is the wing's.
     */
    public static final float LEVEL = 0.85F;

    /** The rise of the wing from its root to {@code tip} (radians, up +): the model's -y is up. */
    public static float rise(float rootX, float rootY, float tipX, float tipY) {
        return (float) Math.atan2(rootY - tipY, Math.abs(tipX - rootX));
    }

    /** The arm's wing's points and normals brought down by {@code rise} x LEVEL about its root (x along its span, -y up). */
    public static void level(float[] pos, float[] nrm, int verts, float rootX, float rootY, float span, float rise) {
        float a = rise * LEVEL;
        if (Math.abs(a) < 1.0E-4F) {
            return;
        }
        float c = (float) Math.cos(a);
        float sn = (float) Math.sin(a);
        for (int v = 0; v < verts; v++) {
            float u = (pos[v * 3] - rootX) * span;
            float h = rootY - pos[v * 3 + 1];
            pos[v * 3] = rootX + span * (u * c + h * sn);
            pos[v * 3 + 1] = rootY - (-u * sn + h * c);
            float nu = nrm[v * 3] * span;
            float nh = -nrm[v * 3 + 1];
            nrm[v * 3] = span * (nu * c + nh * sn);
            nrm[v * 3 + 1] = -(-nu * sn + nh * c);
        }
    }

    /** The arm's wing's points and normals ({@code verts} of them) folded by {@code fold} about its wrist, back (its +z). */
    public static void fold(float[] pos, float[] nrm, int verts, float rootX, float rootZ, float span, float length, float fold) {
        fold(pos, nrm, verts, rootX, 0.0F, rootZ, span, length, fold, 0.0F, 1.0F);
    }

    /**
     * As above, folded toward ({@code ty}, {@code tz}) in the wing's frame (square to its span): toward the body's tail, as the caller
     * finds it (FOLD_TAIL: down the body, toward its feet, and FOLD_BACK of its back): leaning into the flight the tips fold back along
     * the body, never up over its back (they curled into rings there when they folded to the arm's own back).
     */
    public static final float FOLD_TAIL = 1.0F;
    public static final float FOLD_BACK = 0.35F;
    /** Of the world's down, how much more the fold takes than the world's back (the tips fall a little as they sweep back). */
    public static final float FOLD_DOWN = 0.4F;

    /**
     * The way the folding wing goes in the body's own frame, as (share of its down, toward its feet; share of its back), the body leaning
     * {@code lean} degrees forward: the world's back and a little of its down (FOLD_DOWN), whatever the lean (upright, back and a
     * little down; lying into the flight, down the body toward its feet).
     */
    public static float[] tail(float lean) {
        double t = Math.toRadians(lean);
        return new float[] {(float) (Math.sin(t) + FOLD_DOWN * Math.cos(t)), (float) (Math.cos(t) - FOLD_DOWN * Math.sin(t))};
    }

    public static void fold(float[] pos, float[] nrm, int verts, float rootX, float rootY, float rootZ, float span, float length, float fold,
                            float ty, float tz) {
        float tl = (float) Math.sqrt(ty * ty + tz * tz);
        if (fold <= 1.0E-3F || tl < 1.0E-5F) {
            return;
        }
        ty /= tl;
        tz /= tl;
        // the turn's axis: the span's way (span, 0, 0) crossed with (0, ty, tz): (0, -span tz, span ty)
        float ky = -span * tz;
        float kz = span * ty;
        float wrist = rootX + span * FOLD_WRIST * length;
        for (int v = 0; v < verts; v++) {
            float out = (pos[v * 3] - rootX) * span / length;
            if (out <= FOLD_WRIST) {
                continue;
            }
            float past = Math.min(1.0F, (out - FOLD_WRIST) / 0.3F);
            float a = fold * FOLD_MOST * past * past * (3.0F - 2.0F * past);
            float c = (float) Math.cos(a);
            float sn = (float) Math.sin(a);
            turn(pos, v, wrist, rootY, rootZ, ky, kz, c, sn);
            turn(nrm, v, 0.0F, 0.0F, 0.0F, ky, kz, c, sn);
        }
    }

    /** Rodrigues: point {@code v} of {@code p} turned about the axis (0, ky, kz) (unit) through (ox, oy, oz) by (cos, sin). */
    static void turn(float[] p, int v, float ox, float oy, float oz, float ky, float kz, float c, float sn) {
        float x = p[v * 3] - ox;
        float y = p[v * 3 + 1] - oy;
        float z = p[v * 3 + 2] - oz;
        // k x v with k = (0, ky, kz): (ky z - kz y, kz x, -ky x)
        float cx = ky * z - kz * y;
        float cy = kz * x;
        float cz = -ky * x;
        float dot = ky * y + kz * z;
        p[v * 3] = ox + x * c + cx * sn;
        p[v * 3 + 1] = oy + y * c + cy * sn + ky * dot * (1.0F - c);
        p[v * 3 + 2] = oz + z * c + cz * sn + kz * dot * (1.0F - c);
    }

    /**
     * 4.8.4 (the owner, of the tails: "be, like, better circles, they look like shit"): a tail's link (the owner's "closed flame oval")
     * made round in its own plane: its centre line (the middle of the ring's tube at each way round, from its rest points) carried to a
     * circle as wide as the oval is long ({@link #LINK_ROUND} of its long half-axis), the tube's own thickness kept. Done to the rest
     * points once (a link already round stays as it is).
     */
    static void round(com.hexhaki.piece.dragon.DragonModel.Part part) {
        float[] p = part.pos;
        synchronized (ROUNDED) {
            if (!ROUNDED.add(p)) {
                return; // a second Shape of the same model: already round
            }
        }
        int n = part.vertices();
        if (n < 8) {
            return;
        }
        double cx = 0;
        double cy = 0;
        double cz = 0;
        for (int v = 0; v < n; v++) {
            cx += p[v * 3];
            cy += p[v * 3 + 1];
            cz += p[v * 3 + 2];
        }
        cx /= n;
        cy /= n;
        cz /= n;
        double[] cov = new double[9];
        for (int v = 0; v < n; v++) {
            double[] d = {p[v * 3] - cx, p[v * 3 + 1] - cy, p[v * 3 + 2] - cz};
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    cov[r * 3 + c] += d[r] * d[c];
                }
            }
        }
        double[] e1 = principal(cov, null);
        double[] e2 = principal(cov, e1);
        double[] e3 = {e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2], e1[0] * e2[1] - e1[1] * e2[0]};
        int bins = 24;
        double[] lo = new double[bins];
        double[] hi = new double[bins];
        java.util.Arrays.fill(lo, Double.MAX_VALUE);
        java.util.Arrays.fill(hi, -Double.MAX_VALUE);
        double[] us = new double[n];
        double[] ws = new double[n];
        double[] rs = new double[n];
        double[] as = new double[n];
        for (int v = 0; v < n; v++) {
            double dx = p[v * 3] - cx;
            double dy = p[v * 3 + 1] - cy;
            double dz = p[v * 3 + 2] - cz;
            double u = dx * e1[0] + dy * e1[1] + dz * e1[2];
            double w = dx * e2[0] + dy * e2[1] + dz * e2[2];
            us[v] = u;
            ws[v] = w;
            rs[v] = Math.sqrt(u * u + w * w);
            as[v] = Math.atan2(w, u);
            int b = bin(as[v], bins);
            lo[b] = Math.min(lo[b], rs[v]);
            hi[b] = Math.max(hi[b], rs[v]);
        }
        double[] mid = new double[bins];
        double longest = 0.0;
        for (int b = 0; b < bins; b++) {
            mid[b] = hi[b] >= lo[b] ? (lo[b] + hi[b]) / 2.0 : -1.0;
            longest = Math.max(longest, mid[b]);
        }
        for (int b = 0; b < bins; b++) {
            // a way round with no point of its own: its neighbours'
            for (int k = 1; mid[b] < 0.0 && k < bins; k++) {
                double a = mid[(b + k) % bins];
                double c = mid[(b - k + bins) % bins];
                mid[b] = a >= 0.0 && c >= 0.0 ? (a + c) / 2.0 : a >= 0.0 ? a : c;
            }
        }
        double target = longest * LINK_ROUND;
        for (int v = 0; v < n; v++) {
            if (rs[v] < 1.0E-6) {
                continue;
            }
            double k = Math.max(0.0, rs[v] - mid[bin(as[v], bins)] + target) / rs[v];
            double u = us[v] * k;
            double w = ws[v] * k;
            double h = (p[v * 3] - cx) * e3[0] + (p[v * 3 + 1] - cy) * e3[1] + (p[v * 3 + 2] - cz) * e3[2];
            p[v * 3] = (float) (cx + u * e1[0] + w * e2[0] + h * e3[0]);
            p[v * 3 + 1] = (float) (cy + u * e1[1] + w * e2[1] + h * e3[1]);
            p[v * 3 + 2] = (float) (cz + u * e1[2] + w * e2[2] + h * e3[2]);
        }
    }

    /** The links already made round (their rest points), so another Shape of the same model leaves them. */
    static final java.util.Set<float[]> ROUNDED = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    /** How wide a round link is: this share of its oval's long half-axis (its length down the chain kept, nearly). */
    static final double LINK_ROUND = 0.9;

    static int bin(double angle, int bins) {
        int b = (int) Math.floor((angle + Math.PI) / (2.0 * Math.PI) * bins);
        return Math.max(0, Math.min(bins - 1, b));
    }

    /** The unit axis along which a 3 x 3 spread {@code cov} is largest (square to {@code not}, if given): by power iteration. */
    static double[] principal(double[] cov, double[] not) {
        double[] v = not == null ? new double[] {1.0, 0.7, 0.3} : new double[] {-not[1], not[0] + 0.3, 0.5};
        for (int it = 0; it < 60; it++) {
            if (not != null) {
                double d = v[0] * not[0] + v[1] * not[1] + v[2] * not[2];
                v[0] -= d * not[0];
                v[1] -= d * not[1];
                v[2] -= d * not[2];
            }
            double[] w = {cov[0] * v[0] + cov[1] * v[1] + cov[2] * v[2], cov[3] * v[0] + cov[4] * v[1] + cov[5] * v[2],
                cov[6] * v[0] + cov[7] * v[1] + cov[8] * v[2]};
            double l = Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
            if (l < 1.0E-12) {
                break;
            }
            v = new double[] {w[0] / l, w[1] / l, w[2] / l};
        }
        if (not != null) {
            double d = v[0] * not[0] + v[1] * not[1] + v[2] * not[2];
            v[0] -= d * not[0];
            v[1] -= d * not[1];
            v[2] -= d * not[2];
            double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
            v[0] /= l;
            v[1] /= l;
            v[2] /= l;
        }
        return v;
    }

    /** How far the arms' wings' feathers droop from behind toward the ground (1: halfway, at the arm held out level). */
    public static final float DROOP = 1.5F;
    /**
     * 4.8.4 (the owner: "they feel like sheets of paper"): flying, the feathers trail behind the arm, a little down (about 14 degrees with
     * the arm held out level), as a bird's wing is held in flight; standing, they hang ({@link #DROOP}).
     */
    public static final float FLIGHT_DROOP = 0.25F;

    /**
     * The owner ("Do the wings and the tail of the phoenix. That's enough."): a human flying on the phoenix's wings (server/PhoenixMoves.fly)
     * grows its tail too: the 3 x 4 move (row-major) from the phoenix's model space, posed as {@code pose}, to the player model's body's
     * frame (blocks: the neck at the origin, y down the body, the front -z, the player's right -x): the tail's root ({@link Shape#tailRoot})
     * on the small of the back ({@link #TAIL_AT}), scaled by {@code scale}, turned half round about z (the phoenix's model has y up and
     * its right +x: nothing mirrored), its streamers swung back by {@code back} degrees about the root (trailing behind at speed).
     */
    public static void humanTail(com.hexhaki.piece.dragon.DragonPose pose, Shape sh, float scale, float back, float[] out) {
        int root = sh.tailRoot;
        float rx = root < 0 ? 0.0F : pose.global[root * 12 + 3];
        float ry = root < 0 ? sh.chest - 1.0F : pose.global[root * 12 + 7];
        float rz = root < 0 ? 0.6F : pose.global[root * 12 + 11];
        double a = Math.toRadians(-back);
        float c = (float) Math.cos(a);
        float s = (float) Math.sin(a);
        // Rz(180) * scale * Rx(a): x' = -x, y' = -(y c - z s), z' = y s + z c (a negative swings the hanging streamers back to +z)
        out[0] = -scale;
        out[1] = 0.0F;
        out[2] = 0.0F;
        out[4] = 0.0F;
        out[5] = -scale * c;
        out[6] = scale * s;
        out[8] = 0.0F;
        out[9] = scale * s;
        out[10] = scale * c;
        out[3] = -(out[0] * rx) + TAIL_AT[0];
        out[7] = -(out[5] * ry + out[6] * rz) + TAIL_AT[1];
        out[11] = -(out[9] * ry + out[10] * rz) + TAIL_AT[2];
    }

    /** Where the human's tail's root sits in the body's frame (blocks): the middle of the small of the back, just behind it. */
    public static final float[] TAIL_AT = {0.0F, 10.5F / 16.0F, 2.4F / 16.0F};

    /** Whether a part is the tail's (its three streamers and its blue fan): the human's flight draws these with its arms' wings. */
    public static boolean tailPart(Shape sh, int index) {
        return sh.wings[index] && sh.wingSide[index] < 0;
    }

    /**
     * 3.7.6, the arms' wings coming and going as the whole change does, never grown or shrunk (the owner: "burn and shape into the wings
     * like the full transformation, not just shrink into being"; "the disappear animation should be the same as the de-transformation,
     * arms burning slowly and turning back to normal"; "this whole shrinking the model till it disappears sucks major ass, I dont wanna
     * see it again"). Coming: the fire catches on the hands and runs up the arms ({@link #ARM_CATCH}), the arms gone into it, the wing
     * shaped out of the fire from the shoulder to its tip ({@link #ARM_SHAPE}). Going: the wing burns away from its tip back to the
     * shoulder ({@link #ARM_BURN}), the arm back in the fire, the fire dying off it from the shoulder down to the hand ({@link #ARM_COOL}).
     */
    public static final float ARM_CATCH = 5.0F;
    public static final float ARM_SHAPE = 6.0F;
    public static final float ARM_BURN = 6.0F;
    public static final float ARM_COOL = 9.0F;
    /** When the arm is back out of the wing, after the move lets it go (ticks). */
    public static final float ARM_BACK = ARM_BURN - 2.0F;
    /** How long after the move lets them go the arms are themselves again (ticks). */
    public static final float ARM_LAST = ARM_BACK + ARM_COOL;

    /** How much of the arm is on fire (0 to 1, from the hand up), {@code t} ticks into the move's wings, {@code held} how long it holds them. */
    public static float armFire(float t, float held) {
        if (t < held || t - held < ARM_BACK) {
            return clamp(t / ARM_CATCH);
        }
        return clamp(1.0F - (t - held - ARM_BACK) / ARM_COOL);
    }

    /** Whether the arm is gone into the fire and the wing (as the whole change takes a limb: once {@link #ARMS_TAKEN} of it burns). */
    public static boolean armHidden(float t, float held) {
        if (t < held || t - held < ARM_BACK) {
            return t >= ARM_CATCH * ARMS_TAKEN;
        }
        return armFire(t, held) >= ARMS_TAKEN;
    }

    /** How much of the wing there is (0 to 1, from the shoulder out to its tip). */
    public static float wingShown(float t, float held) {
        float in = clamp((Math.min(t, held) - (ARM_CATCH - 1.0F)) / ARM_SHAPE);
        return t < held ? in : Math.min(in, clamp(1.0F - (t - held) / ARM_BURN));
    }

    /** Where the wing's root sits on the arm (blocks): out from the pivot to the arm's outer side, up to the shoulder's top. */
    static final float ARM_OUT = 0.06F;
    static final float ARM_UP = 0.1F;

    /** How far the rest's raised wings are let down to hold them out level as arms (degrees). */
    static final float ARMS_LEVEL = 36.0F;

    /** How far the fire flows at its tips (model units: 0.4 blocks each). */
    static final float FLAME = 0.6F;

    /** The flight's state each frame (the client works it out from how the player moves; the previews set it). */
    public static final class Motion {
        /** 0 hovering in place to 1 full speed ahead. */
        public float speed;
        /** 0 to 1: soaring on the owner's own take instead of beating. */
        public float glide;
        /** 0 to 1: wings swept back, diving. */
        public float dive;
        /** 0 to 1: how far it has its own shape (the change: 0 shaped as the human, upright, its wings out level as arms). */
        public float form = 1.0F;
        /** 0 to 1: on the ground (3.7.1: its wings folded at its sides, standing or walking on its claws). */
        public float perch;
        /**
         * 3.7.1 (the owner: "I also want a landing animation and being on ground/walk animation, not just flying"): 0 to 1 walking on
         * the ground (its pace), its stride's phase (radians: one step of each foot a turn), braking to land (0 to 1: dropping close
         * over the ground: its wings flared up and forward, its claws reaching down and forward, its body reared back) and the
         * touchdown (0 to 1: rising fast on the landing, falling away: the body dipping, the wings swept down then folding).
         */
        public float walk;
        public float stride;
        public float flare;
        public float land;
        /**
         * 3.7.2, a move's pose (server/PhoenixMoves' acts): the wings swept forward and up (the wind-up of a ram or a rush), swept back
         * tight along the body (the ram), the claws thrust forward to seize (the rush and the grab); each 0 to 1.
         */
        public float sweep;
        public float ram;
        public float reach;
        /** 3.7.3: 0 to 1: the wings held spread wide and still (spinning in its whirlpool, gathering Bluebird). */
        public float spread;
        /**
         * 3.7.7, the flamethrower (M1 held as the phoenix): how far the beak is open (0 shut, 1 wide: Shape.bill's lower jaw turned down
         * {@link #JAW_OPEN}); how far into breathing it is (0 to 1: the neck thrust out along the aim, the head aimed down it, the body
         * reared back against the blast, the wings held wide and beating short); the aim's pitch (degrees, down positive: the look's).
         */
        public float beak;
        public float breath;
        public float aim;
        /** 5.7.0: how shut its eyes are (0 open, 1 shut: PhoenixEye.blink, its own rhythm). */
        public float blink;
        /**
         * 3.7.4, worked out by {@link #pose} for {@link #skin}: how flat the feet are laid (0 the flight's curled toes, 1 flat on the
         * ground), each foot's turn about its ankle keeping it level (degrees), how high it is lifted (model units), how far its toes
         * curl (0 to 1: lifted in a step).
         */
        public float flat;
        public final float[] level = new float[2];
        public final float[] lift = new float[2];
        public final float[] curl = new float[2];
        /**
         * 5.6.5, for the owner's clips ({@link PhoenixClips}): how high it is over the ground (blocks; 9 or more: none near), seconds since
         * it left the ground and since its claws touched down (99: long ago), how hard it turns (-1 to the right, 1 to the left), seconds
         * since it was hurt and since it took its own shape (negative while it takes it; 99: long ago).
         */
        public float height = 9.0F;
        public float aloft = 99.0F;
        public float down = 99.0F;
        public float turn;
        public float hurt = 99.0F;
        public float formed = 99.0F;
        /**
         * 5.6.5: the move it is making (server/PhoenixMoves.ACT_*, 0 none), seconds into its act, the act's length (seconds), seconds since
         * it let go (-1 still held); the same for the move before it, still letting go as this one comes in.
         */
        public int move;
        public float moveAge;
        public float moveLength;
        public float moveOver = -1.0F;
        public int lastMove;
        public float lastAge;
        public float lastLength;
        public float lastOver = -1.0F;
    }

    /**
     * The phoenix posed (the owner: "good flying animations"; "the animations have to be top tier"): {@code beat} the wingbeat's phase
     * (radians, run on by the caller at the beat's own rate: {@link #beatRate}), {@code seconds} the clock. A full powered flap: the
     * downstroke sweeps down and a little forward, the joints out along the wing following late so a wave runs out to the tips (the
     * follow-through); the upstroke folds the wing in (elbow back, hand forward) and lifts it; the body rises with each downstroke and
     * rocks with it, the head held steady against it (a bird's), the tail swinging late and its three streamers swaying lazily on their
     * own; at speed the body leans forward into the flight and the beat is shallower and quicker; gliding it soars on the owner's take;
     * diving the wings sweep back folded.
     */
    public static void pose(DragonModel m, Shape sh, DragonPose pose, Motion mo, float beat, float seconds) {
        LAST_MOTION = mo;
        pose.rest();
        // 3.7.0: shaped as the human it comes out of (the change): no beat, no lean, upright, its wings out level where the arms were
        float human = 1.0F - clamp(mo.form);
        float glide = clamp(mo.glide) * (1.0F - human);
        float dive = clamp(mo.dive) * (1.0F - human);
        float speed = clamp(mo.speed) * (1.0F - human);
        if (glide > 0.0F) {
            pose.clip(m.clips.get("soar"), seconds, true, glide);
        }
        float perch = clamp(mo.perch);
        // 3.7.1: on the ground its wings are folded at its sides (tucked), opening a little now and then as a bird settles its feathers;
        // braking to land they flare; the touchdown sweeps them down before they fold
        float walk = clamp(mo.walk) * perch;
        float flare = clamp(mo.flare) * (1.0F - perch) * (1.0F - human);
        float land = clamp(mo.land) * (1.0F - human);
        float settle = (float) Math.pow(Math.max(0.0F, Math.sin(seconds * 0.55F)), 14.0F) * (1.0F - walk);
        float tuck = perch * (1.0F - human) * (1.0F - land) * (1.0F - 0.45F * settle);
        float sweep = clamp(mo.sweep) * (1.0F - human);
        float ram = clamp(mo.ram) * (1.0F - human);
        float reach = clamp(mo.reach) * (1.0F - human);
        float spread = clamp(mo.spread) * (1.0F - human);
        // the ram's wings swept back as the dive's (without the dive's nose down)
        float back = Math.max(dive, ram);
        tuck *= (1.0F - sweep) * (1.0F - ram) * (1.0F - reach) * (1.0F - spread);
        float planted = 0.0F;
        float flap = (1.0F - glide) * (1.0F - back) * (1.0F - human) * (1.0F - tuck) * (1.0F - 0.85F * flare) * (1.0F - land) * (1.0F - sweep)
            * (1.0F - 0.6F * reach) * (1.0F - 0.85F * spread);
        float amp = (34.0F - 10.0F * speed) * flap * (1.0F - 0.35F * perch) * (1.0F - 0.45F * clamp(mo.breath) * (1.0F - human));
        // the power stroke: the downstroke quick, the recovery slower (the phase run faster through the downstroke's middle)
        beat = beat + 0.35F * (float) Math.sin(beat);
        float sb = (float) Math.sin(beat);
        float cb = (float) Math.cos(beat);
        // the upstroke (the wing rising: sin falling) folds it in
        float up = Math.max(0.0F, -cb);
        float fold = flap * 0.75F * up * up + back * 0.85F;
        for (int s = 0; s < 2; s++) {
            float m0 = s == 0 ? 1.0F : -1.0F;
            int[] w = sh.wing[s];
            // the rest's raised wings levelled out for flight, the flap, its forward sweep down and back up, the dive's sweep
            // the stroke centred a little under the rest's raised wings: about 52 degrees up at its top, 16 under level at its bottom
            turn(pose, sh, w[0], m0 * (amp * sb + 12.0F * flap + 14.0F * speed + 22.0F * back), 0, 0, 1);
            turn(pose, sh, w[0], m0 * (-9.0F * cb * flap + 55.0F * back + 8.0F * speed), 0, 1, 0);
            // 3.7.2: the wind-up: swept forward and up round the body, the hands curled in; seizing: raised high and back
            turn(pose, sh, w[0], m0 * 10.0F * sweep - m0 * 26.0F * reach, 0, 0, 1);
            turn(pose, sh, w[0], -m0 * 72.0F * sweep + m0 * 18.0F * reach, 0, 1, 0);
            turn(pose, sh, w[2], -m0 * 25.0F * sweep, 0, 1, 0);
            turn(pose, sh, w[3], -m0 * 35.0F * sweep, 0, 1, 0);
            // 3.7.3 spread: let down from the rest's V to level, opened straight out, the tips trembling
            turn(pose, sh, w[0], m0 * spread * (26.0F + 3.0F * (float) Math.sin(seconds * 9.0F + s)), 0, 0, 1);
            // the follow-through: every joint out along the wing a little later, the wave running out to the tips
            turn(pose, sh, w[1], m0 * amp * 0.32F * (float) Math.sin(beat - 0.6F), 0, 0, 1);
            turn(pose, sh, w[2], m0 * amp * 0.30F * (float) Math.sin(beat - 1.1F), 0, 0, 1);
            turn(pose, sh, w[3], m0 * amp * 0.28F * (float) Math.sin(beat - 1.6F), 0, 0, 1);
            turn(pose, sh, w[4], m0 * amp * 0.26F * (float) Math.sin(beat - 2.1F), 0, 0, 1);
            // the fold: the elbow back, the hand forward, the tip in
            turn(pose, sh, w[1], m0 * fold * 42.0F, 0, 1, 0);
            turn(pose, sh, w[3], -m0 * fold * 58.0F, 0, 1, 0);
            turn(pose, sh, w[4], -m0 * fold * 25.0F, 0, 1, 0);
            // shaped as the human: the rest's raised wings let down level and straight out to the sides (the arms held out)
            turn(pose, sh, w[0], m0 * human * ARMS_LEVEL, 0, 0, 1);
            // 3.7.1 folded at its sides on the ground: the wing let down and swept back along the body, the elbow back, the hand
            // forward along the forearm, the tip back; bouncing a little with each step
            // 3.7.4: walking, the folded wings held up off the ground (a bird keeps them clear of its feet), bouncing with each step
            turn(pose, sh, w[0], m0 * tuck * (TUCK_DOWN - 22.0F * walk + 1.5F * walk * (float) Math.sin(2.0F * mo.stride)), 0, 0, 1);
            turn(pose, sh, w[0], m0 * tuck * TUCK_BACK, 0, 1, 0);
            turn(pose, sh, w[1], m0 * tuck * TUCK_ELBOW, 0, 1, 0);
            turn(pose, sh, w[3], -m0 * tuck * TUCK_HAND, 0, 1, 0);
            turn(pose, sh, w[4], -m0 * tuck * TUCK_TIP, 0, 1, 0);
            // braking to land: raised high, swept forward, the hand cupped; the touchdown: swept down to catch the ground
            turn(pose, sh, w[0], -m0 * flare * 18.0F + m0 * land * 30.0F, 0, 0, 1);
            turn(pose, sh, w[0], -m0 * flare * 22.0F - m0 * land * 10.0F, 0, 1, 0);
            turn(pose, sh, w[3], m0 * flare * 20.0F, 0, 0, 1);
            // the legs tucked up and back in flight, hanging under the hover
            // (about the model's x a negative turn swings a hanging part back: the head is toward -Z)
            turn(pose, sh, sh.leg[s], -45.0F * speed - 30.0F * dive + 6.0F * flap * (float) Math.sin(beat - 2.0F), 1, 0, 0);
            // 3.7.4 (the owner: "I dont like the walk animations and the feet of the bird"): on the ground the legs turned back under
            // the body, the feet flat and level; walking, a bird's gait: each foot planted while the body passes over it (its leg
            // swinging back as far as the body goes: no sliding), then lifted, its toes curling, swung forward and set down ahead;
            // braking, both claws reaching forward for the ground
            float phase = mo.stride + (s == 0 ? 0.0F : (float) Math.PI);
            float u = (float) (((phase / (2.0 * Math.PI)) % 1.0 + 1.0) % 1.0);
            float gait;
            float lifted;
            if (u < 0.5F) {
                gait = WALK_SWING * (1.0F - 4.0F * u);
                lifted = 0.0F;
            } else {
                float v = (u - 0.5F) * 2.0F;
                gait = -WALK_SWING + 2.0F * WALK_SWING * smooth(v);
                lifted = (float) Math.sin(Math.PI * v);
            }
            float ground = perch * (1.0F - human);
            float standing = ground * (-sh.legSlant * STAND_BACK + walk * gait);
            turn(pose, sh, sh.leg[s], standing + 38.0F * flare - 12.0F * land + 70.0F * reach - 20.0F * ram, 1, 0, 0);
            mo.level[s] = -standing;
            mo.lift[s] = ground * walk * lifted * WALK_LIFT;
            mo.curl[s] = ground * walk * lifted;
            if (u < 0.5F) {
                // the planted leg slanting fore or aft lowers the hip over it: the body rides that arc
                planted = sh.legLength * (1.0F - (float) Math.cos(Math.toRadians(gait)));
            }
        }
        mo.flat = perch * (1.0F - human);
        // walking: the body bobbing up as each foot passes under it, rolling over the standing foot, leaning a little into the walk;
        // the neck pumping forward and back as a bird's does; braking: reared back; the touchdown: dipping forward
        // the body highest as each standing leg passes under it, rolling and swaying over the standing foot (a big bird's waddle),
        // leaning a little into the walk; the head thrust forward with each step and held (a bird's head bob)
        // 3.7.5 (the owner: "the body is hobbling too much, its meant to be imposing, but it just looks silly"): the body carried
        // steady over its stride, only a third of the planted leg's arc, a slight roll, no sway; the head held level, a slow nod
        pose.t[sh.root * 3 + 1] += -walk * planted * 0.35F - 0.35F * land;
        turn(pose, sh, sh.root, 1.2F * walk * (float) Math.cos(mo.stride), 0, 0, 1);
        // (3.7.4: walking upright, chest out, as it stands: leaning into the walk laid it on its belly; 3.7.5 prouder still)
        turn(pose, sh, sh.root, 6.0F * walk + 16.0F * flare - 14.0F * land + 14.0F * sweep, 1, 0, 0);
        turn(pose, sh, sh.neck, 2.5F * walk * (float) Math.sin(2.0F * mo.stride - 0.8F) + 10.0F * land - 8.0F * flare, 1, 0, 0);
        // the body: lifted with each downstroke, rocked by it; leaning into the flight at speed and nose down in the dive
        pose.t[sh.root * 3 + 1] += 0.32F * flap * (1.0F - perch) * (float) Math.sin(beat - 1.0F);
        turn(pose, sh, sh.root, -65.0F * speed - 30.0F * dive, 1, 0, 0);
        turn(pose, sh, sh.body, 4.5F * flap * (float) Math.sin(beat - 0.4F), 1, 0, 0);
        // the head held steady against the body's rock, lifted back up to look ahead when it leans
        turn(pose, sh, sh.neck, -4.0F * flap * (float) Math.sin(beat - 0.4F) + 38.0F * speed + 15.0F * dive, 1, 0, 0);
        turn(pose, sh, sh.head, 2.0F * (float) Math.sin(seconds * 0.9F) + 10.0F * speed, 1, 0, 0);
        // 3.7.7: breathing fire it looks only down its flame (the idle look about held still)
        float breath = clamp(mo.breath) * (1.0F - human);
        turn(pose, sh, sh.head, (6.0F + 14.0F * perch) * (float) Math.sin(seconds * 0.43F) * (1.0F - 0.9F * breath), 0, 1, 0);
        if (breath > 0.0F) {
            // the flamethrower: the body reared back against the blast, the neck thrust out and the head aimed down the look (the bill,
            // modelled a little nose down, levelled), shuddering with the roar of it
            float aim = Math.max(-50.0F, Math.min(60.0F, mo.aim));
            float shudder = 1.6F * (float) Math.sin(seconds * 31.0F) * (float) Math.sin(seconds * 7.0F);
            turn(pose, sh, sh.root, breath * BREATH_REAR, 1, 0, 0);
            turn(pose, sh, sh.neck, breath * (BREATH_THRUST - 0.4F * aim + shudder), 1, 0, 0);
            turn(pose, sh, sh.head, breath * (BREATH_HEAD - 0.35F * aim - shudder * 0.5F), 1, 0, 0);
            // the wings held wide, beating short to hold it in the air (the beat's amplitude cut: flap above)
            for (int s = 0; s < 2; s++) {
                float m0 = s == 0 ? 1.0F : -1.0F;
                turn(pose, sh, sh.wing[s][0], m0 * breath * 12.0F * (1.0F - perch), 0, 0, 1);
                turn(pose, sh, sh.wing[s][0], -m0 * breath * 10.0F, 0, 1, 0);
            }
        }
        // 5.6.4: the new phoenix's beak: its jaw bone turned down as the beak opens (the old one's jaw is cut from its bill: skin)
        if (sh.jawBone >= 0 && mo.beak > 0.001F) {
            turn(pose, sh, sh.jawBone, JAW_OPEN * clamp(mo.beak), 1, 0, 0);
        }
        // the tail: swinging late behind the beat, streaming out behind at speed; its three streamers swaying on their own
        turn(pose, sh, sh.tailRoot, 8.0F * flap * (float) Math.sin(beat - 1.7F) - 30.0F * speed - 30.0F * dive, 1, 0, 0);
        for (int k = 0; k < 3; k++) {
            turn(pose, sh, sh.tail[k], 9.0F * (float) Math.sin(seconds * 1.9F + k * 1.3F) * (1.0F - 0.5F * speed), 0, 0, 1);
            turn(pose, sh, sh.tail[k], 7.0F * (float) Math.sin(seconds * 1.4F + k * 2.1F) + 6.0F * flap * (float) Math.sin(beat - 2.4F - k * 0.4F)
                - 22.0F * speed, 1, 0, 0);
        }
        pose.solve();
    }

    /**
     * 5.6.4: where the new phoenix's flame leaves its open beak (model space: {@code out} the point, then the way out, unit), from its jaw's
     * hinge (the jaw bone's place this frame) toward its beak's tip as skinned ({@code pos}: the beak part's points); false if it has none.
     */
    public static boolean mouth(Shape sh, DragonPose pose, float[] beakPos, double[] out) {
        if (sh.jawBone < 0 || sh.beakPart < 0 || sh.beakTip < 0 || beakPos == null || beakPos.length < sh.beakTip * 3 + 3) {
            return false;
        }
        float[] g = pose.global;
        double hx = g[sh.jawBone * 12 + 3];
        double hy = g[sh.jawBone * 12 + 7];
        double hz = g[sh.jawBone * 12 + 11];
        double tx = beakPos[sh.beakTip * 3];
        double ty = beakPos[sh.beakTip * 3 + 1];
        double tz = beakPos[sh.beakTip * 3 + 2];
        double wx = tx - hx;
        double wy = ty - hy;
        double wz = tz - hz;
        double l = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (l < 1.0E-6) {
            return false;
        }
        out[0] = hx + wx * 0.75;
        out[1] = hy + wy * 0.75;
        out[2] = hz + wz * 0.75;
        out[3] = wx / l;
        out[4] = wy / l;
        out[5] = wz / l;
        return true;
    }

    /** 3.7.1: the touchdown's rise and fall, {@code ticks} after the claws touch (0 to 1: up in 3 ticks, gone by 14). */
    public static float landing(float ticks) {
        if (ticks < 0.0F) {
            return 0.0F;
        }
        return ticks < 3.0F ? ticks / 3.0F : Math.max(0.0F, 1.0F - smooth((ticks - 3.0F) / 11.0F));
    }

    /** How fast the wings beat (radians a second): slow and deep hovering, quicker and shallower at speed. */
    public static float beatRate(Motion mo) {
        return (float) (2 * Math.PI / (1.05F - 0.4F * clamp(mo.speed) + 0.55F * clamp(mo.perch)));
    }

    static float clamp(float t) {
        return Math.max(0.0F, Math.min(1.0F, t));
    }

    /**
     * A preview's pose by name (tools/preview/PhoenixPreview): "rest", "soar" (the owner's take at {@code seconds}), "hover", "fly",
     * "fast", "glide", "dive"; and the place of the model in the world into {@code place} (3 x 4: blocks, its feet over the ground
     * at the origin, facing -Z).
     */
    public static void preview(DragonModel m, Shape shape, DragonPose pose, String state, float seconds, float[] place) {
        if (state.startsWith("c-")) {
            // 5.6.5: one of the owner's clips as the file has it (its ground the model's y = 0)
            pose.rest();
            pose.clip(m.clips.get(state.substring(2)), seconds, true, 1.0F);
            pose.solve();
            float s = PhoenixLook.SCALE;
            float[] p = {s, 0, 0, 0, 0, s, 0, 0, 0, 0, s, 0};
            System.arraycopy(p, 0, place, 0, 12);
            return;
        }
        if (shape.clips) {
            // 5.6.5: the full bird on the owner's clips (PhoenixClips: its own states and moves)
            PhoenixClips.preview(m, shape, pose, state, seconds, place);
            return;
        }
        Motion mo = new Motion();
        float lift = 1.5F;
        switch (state) {
            case "hover" -> mo.speed = 0.0F;
            case "fly" -> mo.speed = 0.6F;
            case "fast" -> mo.speed = 1.0F;
            case "glide" -> {
                mo.speed = 0.5F;
                mo.glide = 1.0F;
            }
            case "dive" -> {
                mo.speed = 1.0F;
                mo.dive = 1.0F;
            }
            case "perch" -> {
                mo.perch = 1.0F;
                lift = 0.0F;
            }
            case "walk" -> {
                mo.perch = 1.0F;
                mo.walk = 1.0F;
                mo.stride = seconds * (float) (2 * Math.PI) * 4.3F / stride(shape);
                lift = 0.0F;
            }
            case "flare" -> {
                mo.flare = 1.0F;
                lift = 0.6F;
            }
            case "sweep" -> mo.sweep = 1.0F;
            case "spread" -> mo.spread = 1.0F;
            case "ram" -> {
                mo.speed = 1.0F;
                mo.ram = 1.0F;
            }
            case "reach" -> {
                mo.speed = 0.8F;
                mo.reach = 1.0F;
            }
            case "landseq" -> {
                // dropping in braking for 0.6 s, the touchdown, standing
                float drop = clamp(seconds / 0.6F);
                mo.flare = seconds < 0.6F ? smooth(seconds / 0.25F) : 0.0F;
                mo.speed = 0.25F * (1.0F - drop);
                mo.perch = seconds < 0.6F ? 0.0F : Math.min(1.0F, (seconds - 0.6F) * 5.0F);
                mo.land = landing((seconds - 0.6F) * 20.0F);
                lift = seconds < 0.6F ? 3.2F * (1.0F - drop * drop) : 0.0F;
            }
            case "land" -> {
                // seconds into the touchdown
                mo.perch = Math.min(1.0F, seconds * 4.0F);
                mo.land = landing(seconds * 20.0F);
                lift = 0.0F;
            }
            case "human" -> mo.form = 0.0F;
            default -> lift = 0.0F;
        }
        if (state.equals("rest") || state.equals("soar") || state.startsWith("t")) {
            pose.rest();
            if (state.equals("soar")) {
                pose.clip(m.clips.get("soar"), seconds, true, 1.0F);
            }
            if (state.startsWith("tx") || state.startsWith("ty") || state.startsWith("tz")) {
                int bone = shape.wing[0][state.length() > 2 ? state.charAt(2) - '0' : 0];
                turn(pose, shape, bone, 40.0F, state.charAt(1) == 'x' ? 1 : 0, state.charAt(1) == 'y' ? 1 : 0, state.charAt(1) == 'z' ? 1 : 0);
            }
            pose.solve();
        } else {
            pose(m, shape, pose, mo, seconds * beatRate(mo), seconds);
        }
        float s = PhoenixLook.SCALE;
        boolean ground = state.equals("perch") || state.equals("walk") || state.equals("land");
        float base = ground ? -shape.feetStand * s : -shape.floor * s + lift;
        if (state.equals("landseq")) {
            // the claws over the ground by the lift, on it from the touchdown
            base = -shape.feetStand * s + lift;
        }
        float[] p = {s, 0, 0, 0, 0, s, 0, base, 0, 0, s, 0};
        System.arraycopy(p, 0, place, 0, 12);
    }
}
