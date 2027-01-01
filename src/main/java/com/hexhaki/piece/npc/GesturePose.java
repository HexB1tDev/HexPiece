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
package com.hexhaki.piece.npc;

/**
 * 2.3.3: how a fighter's body shows a {@link Gesture} (pure, previewed by tools/preview/GestureDump.java): for a moment of it, every
 * part's pose in the layout the NPC renderer takes from its moves ({@code [part][x, y, z, pitch, yaw, roll, bend, weight]}; parts body,
 * head, right arm, left arm, right leg, left leg; degrees, the body's x y z in blocks, + up). The shapes are HexGhoul's EtoPose's, in
 * degrees on the vanilla model's own axes (an arm's pitch - raises it forward, a right arm's roll + swings it out, a left arm's - ; a
 * head's pitch + looks down, its yaw + turns it to its right). An NPC's arms do not bend: each is drawn straight, so a hand that must
 * reach the brow or the chin is laid there by the whole arm. Every gesture eases in from the fighter's own pose over its first
 * {@link #IN} ticks and back out over its last {@link #OUT} (the parts' weights); a leg it leaves alone keeps walking as the game moves it.
 */
public final class GesturePose {
    public static final int PARTS = 8;
    public static final int WEIGHT = 7;
    static final int BODY = 0;
    static final int HEAD = 1;
    static final int RIGHT_ARM = 2;
    static final int LEFT_ARM = 3;
    static final int RIGHT_LEG = 4;
    static final int LEFT_LEG = 5;
    static final int X = 0;
    static final int Y = 1;
    static final int PITCH = 3;
    static final int YAW = 4;
    static final int ROLL = 5;
    static final float IN = 7.0F;
    static final float OUT = 9.0F;
    /** A step of the dance (ticks). */
    static final float BEAT = 7.0F;

    private GesturePose() {
    }

    /** How much of its own look a head keeps under a gesture, and how far that goes at most (degrees). */
    static final float LOOKS = 0.3F;
    static final float LOOKS_MOST = 75.0F;
    /** How far a head turns on its neck at the most (degrees). */
    static final float NECK = 85.0F;

    /**
     * How far a gesture's head is turned by where the body looks: a share of {@code yaw}, the head's turn from the body (degrees), taken the
     * short way round. The game hands it over with whole turns still in it (a body that has gone round with its ship), which a share of it
     * would turn into a head twisted backwards.
     */
    public static float look(float yaw) {
        return Math.max(-LOOKS_MOST, Math.min(LOOKS_MOST, turned(yaw))) * LOOKS;
    }

    /**
     * A head's turn from its body the short way round, no further than a neck goes. A model must have this and not the game's own: with a
     * whole turn still in it the head looks the same, until a pose eases it to its own angle and it spins that whole turn back.
     */
    public static float turned(float yaw) {
        float turn = yaw % 360.0F;
        turn = turn > 180.0F ? turn - 360.0F : turn < -180.0F ? turn + 360.0F : turn;
        return Math.max(-NECK, Math.min(NECK, turn));
    }

    /** As {@link #pose(Gesture, float, boolean)}, of one of a man's size. */
    public static float[][] pose(Gesture gesture, float age) {
        return pose(gesture, age, false);
    }

    /**
     * The pose {@code age} ticks into {@code gesture} (all weights 0 for NONE and once it is over), of a woman or a man: a scene for two is
     * posed for the size of each (npc/Stature).
     */
    public static float[][] pose(Gesture gesture, float age, boolean woman) {
        float[][] p = new float[PARTS][WEIGHT + 1];
        if (gesture == null || gesture == Gesture.NONE || age < 0.0F || age > gesture.ticks + (gesture.stays() ? LATE : 0)) {
            return p;
        }
        float t = age;
        if (gesture == Gesture.CARRIED) {
            // (client/cosy/CarryFx draws them; this is for a moment without it: both arms up about the player's neck)
            float held = smooth(t / 8.0F) * smooth((gesture.ticks - t) / 8.0F);
            arm(p, RIGHT_ARM, -96.0F, -14.0F, 0.0F);
            arm(p, LEFT_ARM, -96.0F, 14.0F, 0.0F);
            p[RIGHT_ARM][WEIGHT] = held;
            p[LEFT_ARM][WEIGHT] = held;
            return p;
        }
        if (gesture.together()) {
            together(p, gesture, t, woman);
            return p;
        }
        if (DeckBrush.held(gesture)) {
            scrub(p, gesture, t);
            return p;
        }
        if (gesture.sun()) {
            sun(p, gesture, t);
            return p;
        }
        if (gesture.abed()) {
            abed(p, gesture, t);
            return p;
        }
        if (gesture.fright() || gesture == Gesture.THROW || gesture == Gesture.FINGERS) {
            fright(p, gesture, t);
            return p;
        }
        if (gesture.awe()) {
            awe(p, gesture, t);
            return p;
        }
        if (gesture.bond()) {
            bond(p, gesture, t);
            return p;
        }
        if (gesture.jewel()) {
            jewel(p, gesture, t);
            return p;
        }
        boolean legs = false;
        switch (gesture) {
            case LOOKOUT -> {
                // the right hand flat over the eyes, the head turning slowly out to one side and across to the other. 2.4.3: the hand held
                // in front of the right brow and turned with the head, the body taking most of the turn (the lint in tools/gesture_preview.py
                // found the hand sunk 3 px into the face: a straight arm cannot reach across to the middle of the brow, and the head
                // turned into it)
                float scan = (float) Math.sin((t - IN) * 0.075);
                arm(p, RIGHT_ARM, -140.0F, -30.0F + 11.0F * scan, -20.0F);
                arm(p, LEFT_ARM, 4.0F, 0.0F, -10.0F);
                p[HEAD][YAW] = 16.0F * scan;
                p[HEAD][PITCH] = -6.0F;
                p[BODY][YAW] = -20.0F * scan;
            }
            case CROSS, TAP -> {
                folded(p);
                float glance = (float) Math.max(0.0, Math.sin(t * 0.07 - 1.2));
                p[HEAD][YAW] = gesture == Gesture.CROSS ? 24.0F - 26.0F * glance : 0.0F;
                p[HEAD][PITCH] = gesture == Gesture.CROSS ? -4.0F : 6.0F;
                p[HEAD][ROLL] = gesture == Gesture.TAP ? -7.0F : 0.0F;
                p[BODY][ROLL] = 2.5F;
                legs = true;
                p[RIGHT_LEG][ROLL] = 3.5F;
                p[LEFT_LEG][ROLL] = 1.0F;
                if (gesture == Gesture.TAP) {
                    float tap = (float) Math.abs(Math.sin(t * Math.PI / 7.0));
                    p[RIGHT_LEG][PITCH] = -12.0F * tap;
                }
            }
            case STRETCH -> {
                float reach = (float) Math.sin(Math.min(1.0, t / 26.0) * Math.PI * 0.5);
                float back = t > Gesture.STRETCH.ticks - 18 ? smooth((t - (Gesture.STRETCH.ticks - 18)) / 18.0F) : 0.0F;
                reach *= 1.0F - back * 0.6F;
                arm(p, RIGHT_ARM, -168.0F * reach, 0.0F, 13.0F * reach);
                arm(p, LEFT_ARM, -168.0F * reach, 0.0F, -13.0F * reach);
                p[HEAD][PITCH] = -22.0F * reach;
                p[BODY][Y] = 0.05F * reach;
                p[BODY][ROLL] = 3.0F * (float) Math.sin(t * 0.18) * reach;
            }
            case YAWN -> {
                float yawn = (float) Math.sin(Math.min(1.0, t / 26.0) * Math.PI);
                arm(p, RIGHT_ARM, -118.0F, -30.0F, 2.0F);
                float up = t > 22.0F ? smooth((t - 22.0F) / 10.0F) : 0.0F;
                arm(p, LEFT_ARM, -150.0F * up, 0.0F, -14.0F * up);
                p[HEAD][PITCH] = -20.0F * yawn;
                p[BODY][Y] = 0.025F * yawn;
            }
            case CRACK -> {
                // both fists brought together in front of the chest, pushed out until the knuckles go, the neck rolled after
                float rise = smooth(Math.min(1.0F, t / 12.0F));
                float push = t < 16.0F ? 0.0F : t < 20.0F ? smooth((t - 16.0F) / 4.0F) : t < 30.0F ? 1.0F : 1.0F - smooth((t - 30.0F) / 8.0F);
                arm(p, RIGHT_ARM, (-62.0F - 18.0F * push) * rise, -26.0F * rise, -22.0F * rise);
                arm(p, LEFT_ARM, (-62.0F - 18.0F * push) * rise, 26.0F * rise, 22.0F * rise);
                float neck = t < 34.0F ? 0.0F : (float) Math.sin(Math.min(1.0, (t - 34.0F) / 16.0) * Math.PI);
                p[HEAD][ROLL] = 16.0F * neck;
                p[HEAD][PITCH] = 6.0F * rise - 4.0F * neck;
            }
            case SHRUG -> {
                float up = (float) Math.sin(Math.min(1.0, t / Gesture.SHRUG.ticks) * Math.PI);
                arm(p, RIGHT_ARM, -24.0F * up, 22.0F * up, 30.0F * up);
                arm(p, LEFT_ARM, -24.0F * up, -22.0F * up, -30.0F * up);
                p[BODY][Y] = 0.04F * up;
                p[HEAD][ROLL] = 17.0F * up;
                p[HEAD][PITCH] = -4.0F * up;
            }
            case CHIN -> {
                arm(p, RIGHT_ARM, -112.0F, -36.0F, 6.0F);
                arm(p, LEFT_ARM, -46.0F, 40.0F, -3.0F);
                p[HEAD][ROLL] = 7.0F;
                p[HEAD][PITCH] = 6.0F + 3.0F * (float) Math.sin(t * 0.06);
                p[HEAD][YAW] = -8.0F;
            }
            case LAUGH -> {
                float shake = (float) Math.sin(t * 2.2);
                float hard = (float) Math.sin(Math.min(1.0, t / Gesture.LAUGH.ticks) * Math.PI);
                p[HEAD][PITCH] = (-26.0F + 3.0F * shake) * hard;
                arm(p, RIGHT_ARM, (-43.0F + 3.5F * shake) * hard, -26.0F * hard, -4.0F * hard);
                arm(p, LEFT_ARM, (-43.0F + 3.5F * shake) * hard, 26.0F * hard, 4.0F * hard);
                p[BODY][Y] = -0.012F * shake * hard;
                p[BODY][PITCH] = -4.0F * hard;
            }
            case SALUTE -> {
                // snapped up to the right brow in four ticks, held, brought down
                float up = t < 4.0F ? smooth(t / 4.0F) : t < 38.0F ? 1.0F : 1.0F - smooth((t - 38.0F) / 8.0F);
                arm(p, RIGHT_ARM, -136.0F * up, -42.0F * up, -18.0F * up);
                arm(p, LEFT_ARM, 0.0F, 0.0F, -3.0F);
                p[HEAD][PITCH] = -2.0F;
                legs = true;
            }
            case EASE -> {
                // feet apart, hands behind the back, a slow sway of the weight from foot to foot
                float sway = (float) Math.sin(t * 0.045);
                arm(p, RIGHT_ARM, 26.0F, 0.0F, -11.0F);
                arm(p, LEFT_ARM, 26.0F, 0.0F, 11.0F);
                legs = true;
                p[RIGHT_LEG][ROLL] = 6.0F;
                p[LEFT_LEG][ROLL] = -6.0F;
                p[BODY][ROLL] = 1.5F * sway;
                p[HEAD][PITCH] = -3.0F;
                p[HEAD][YAW] = 10.0F * sway;
            }
            case BRUSH -> {
                // 2.4.3, a captain's: the back of the right hand brought across to the left of the coat's front (a straight arm can reach
                // no higher without going through the chin), three strokes of the dust off it, each swept out and down, a last flick out
                // to the side, the arm dropped and the chin up after it; the left shoulder held back to be brushed, the left arm easy
                float up = smooth(t / 10.0F);
                float flick = smooth((t - 34.0F) / 5.0F);
                float down = smooth((t - 40.0F) / 9.0F);
                float stroke = t < 10.0F || t > 34.0F ? 0.0F : ((t - 10.0F) % 8.0F) / 8.0F;
                // each stroke: a quick sweep out and down over its first half, the hand brought back over its second
                float brush = stroke < 0.45F ? smooth(stroke / 0.45F) : 1.0F - smooth((stroke - 0.45F) / 0.55F);
                float across = up * (1.0F - flick);
                float pitch = (-84.0F + 16.0F * brush) * across - 50.0F * flick * (1.0F - down);
                float yaw = (-58.0F + 28.0F * brush) * across + 16.0F * flick * (1.0F - down);
                float roll = -4.0F * across + 22.0F * flick * (1.0F - down) + 4.0F * down;
                arm(p, RIGHT_ARM, pitch, yaw, roll);
                arm(p, LEFT_ARM, 10.0F * across + 6.0F, 0.0F, -9.0F);
                float look = up * (1.0F - flick);
                float proud = smooth((t - 36.0F) / 8.0F);
                p[HEAD][YAW] = -20.0F * look + 8.0F * proud * (float) Math.sin((t - 40.0F) * 0.12);
                p[HEAD][PITCH] = 21.0F * look - 11.0F * proud;
                p[HEAD][ROLL] = -5.0F * look;
                p[BODY][YAW] = 7.0F * look;
                p[BODY][PITCH] = 3.0F * proud;
            }
            case SWAGGER -> {
                // 2.4.3, a captain's: a roll of the shoulders, then chest out and chin up, arms held out from the sides and back, feet
                // planted wide, rocking on its heels; a slow look over the crew from one side to the other and back, a nod at each end
                float set = smooth(t / 14.0F);
                float roll = t < 16.0F ? (float) Math.sin(t * Math.PI / 8.0) * (1.0F - t / 16.0F) : 0.0F;
                float scan = (float) Math.sin(Math.max(0.0F, t - 14.0F) / (Gesture.SWAGGER.ticks - 24.0F) * Math.PI * 2.0);
                float ends = (float) Math.pow(Math.abs(scan), 6.0);
                arm(p, RIGHT_ARM, 14.0F * set, 0.0F, 19.0F * set + 6.0F * roll);
                arm(p, LEFT_ARM, 14.0F * set, 0.0F, -19.0F * set + 6.0F * roll);
                legs = true;
                p[RIGHT_LEG][ROLL] = 7.0F * set;
                p[LEFT_LEG][ROLL] = -7.0F * set;
                p[BODY][PITCH] = (4.0F + 1.5F * (float) Math.sin(t * 0.14)) * set; // rocked back on the heels and forward, slowly
                p[BODY][Y] = 0.02F * set;
                p[BODY][ROLL] = 3.0F * roll;
                p[BODY][YAW] = -8.0F * scan * set;
                p[HEAD][YAW] = 34.0F * scan * set;
                p[HEAD][PITCH] = -11.0F * set + 7.0F * ends;
            }
            case ORDER -> {
                // 2.4.3, an officer's: the right arm thrown out to point ahead and to the right, a jab, swept across to point ahead and to
                // the left, a jab, dropped; a firm nod; the left hand behind the back the whole time, the feet set
                float out = smooth(t / 5.0F) * (1.0F - smooth((t - 44.0F) / 8.0F));
                float sweep = smooth((t - 22.0F) / 8.0F);
                float jab = (float) (Math.max(0.0, Math.sin((t - 7.0F) * Math.PI / 4.0)) * (t > 7.0F && t < 11.0F ? 1.0 : 0.0)
                    + Math.max(0.0, Math.sin((t - 33.0F) * Math.PI / 4.0)) * (t > 33.0F && t < 37.0F ? 1.0 : 0.0));
                float way = 24.0F - 44.0F * sweep;
                arm(p, RIGHT_ARM, (-90.0F - 6.0F * jab) * out, way * out, 2.0F * out);
                arm(p, LEFT_ARM, 26.0F, 0.0F, 11.0F);
                legs = true;
                p[RIGHT_LEG][ROLL] = 4.0F;
                p[LEFT_LEG][ROLL] = -4.0F;
                float nod = t > 52.0F && t < 62.0F ? (float) Math.sin((t - 52.0F) * Math.PI / 10.0) : 0.0F;
                p[HEAD][YAW] = 0.75F * way * out;
                p[HEAD][PITCH] = -3.0F + 5.0F * jab + 13.0F * nod;
                p[BODY][YAW] = -0.25F * way * out;
            }
            case FIDGET -> {
                // 2.4.3, a recruit's: the weight from foot to foot (the free foot's heel up), hands wrung together in front of the belly,
                // quick glances over one shoulder and the other, a little hunched
                float shift = (float) Math.sin(t * 0.21);
                float wring = (float) Math.sin(t * 0.9);
                arm(p, RIGHT_ARM, -42.0F + 3.0F * wring, -21.0F + 4.0F * wring, -12.0F);
                arm(p, LEFT_ARM, -42.0F - 3.0F * wring, 21.0F + 4.0F * wring, 12.0F);
                legs = true;
                p[RIGHT_LEG][PITCH] = -7.0F * Math.max(0.0F, shift);
                p[LEFT_LEG][PITCH] = -7.0F * Math.max(0.0F, -shift);
                p[RIGHT_LEG][ROLL] = 1.5F;
                p[LEFT_LEG][ROLL] = -1.5F;
                p[BODY][ROLL] = 2.5F * shift;
                p[BODY][X] = 0.03F * shift;
                p[BODY][PITCH] = -3.0F;
                p[HEAD][YAW] = keyed(t, new float[] {0, 9, 17, 23, 38, 44, 54, 60}, new float[] {0, -30, -30, 12, 12, 32, 32, -6}, 5.0F);
                p[HEAD][PITCH] = 9.0F - 4.0F * Math.abs(p[HEAD][YAW]) / 32.0F;
                p[HEAD][ROLL] = -0.12F * p[HEAD][YAW];
            }
            case SCUFF -> {
                // 2.4.3, a recruit's: head hung, the weight on the left foot, the right toe scuffed at the deck three times; something
                // kicked away; the head up a little and a sigh, the shoulders dropping
                float scuffing = t > 8.0F && t < 56.0F ? (float) Math.sin((t - 8.0F) * Math.PI * 2.0 / 16.0) : 0.0F;
                float kick = t > 58.0F && t < 66.0F ? (float) Math.sin((t - 58.0F) * Math.PI / 8.0) : 0.0F;
                float sigh = t > 64.0F ? (float) Math.sin(Math.min(1.0F, (t - 64.0F) / 14.0F) * Math.PI) : 0.0F;
                float lean = smooth(t / 8.0F);
                float swing = (float) Math.sin(t * 0.11);
                arm(p, RIGHT_ARM, 5.0F + 4.0F * swing - 10.0F * kick, 0.0F, 4.0F);
                arm(p, LEFT_ARM, 5.0F - 4.0F * swing + 8.0F * kick, 0.0F, -4.0F);
                legs = true;
                p[RIGHT_LEG][PITCH] = -12.0F * scuffing - 30.0F * kick;
                p[RIGHT_LEG][ROLL] = -3.0F * Math.abs(scuffing) + 2.0F;
                p[LEFT_LEG][ROLL] = -1.0F;
                p[BODY][ROLL] = 2.0F * lean;
                p[BODY][X] = -0.025F * lean;
                p[BODY][Y] = -0.015F * sigh;
                p[HEAD][PITCH] = 21.0F - 10.0F * smooth((t - 60.0F) / 6.0F) + 5.0F * sigh;
                p[HEAD][YAW] = -9.0F + 6.0F * kick;
                p[HEAD][ROLL] = 5.0F;
            }
            case KISS -> {
                kiss(p, KISS_LEAN, t);
                legs = true;
            }
            case BLUSH -> {
                // from the kiss's lean into the blush's, no fade between them (the gestures follow each other)
                kiss(p, KISS_LEAN + (BLUSH_LEAN - KISS_LEAN) * smooth(t / 6.0F), t);
                p[HEAD][ROLL] = 6.9F * (float) Math.sin(t * 0.08);
                legs = true;
            }
            case KISSED -> {
                // the hands come from behind the back to clasp at the chest, the lean straightens, a happy bounce (HexGhoul's: no fade
                // from the kiss before it)
                float k = smooth(t / 6.0F);
                float[][] from = new float[PARTS][WEIGHT + 1];
                kiss(from, KISS_LEAN, t);
                // (HexGhoul's rig turns a right arm in with +Y; this model with -: the clasp is CRACK's fists-together, judged in its render)
                // (the arms swing forward at the body's sides first and only then turn in: turned in on the way, they went through the chest)
                // (and the hands open out from behind the back before that: still turned in, they swept through the hips)
                float in = smooth((t - 4.0F) / 4.0F);
                float open = 1.0F - smooth(t / 2.5F);
                arm(p, RIGHT_ARM, mix(from[RIGHT_ARM][PITCH], -60.0F, k), -26.0F * in, from[RIGHT_ARM][ROLL] * open - 22.0F * in);
                arm(p, LEFT_ARM, mix(from[LEFT_ARM][PITCH], -60.0F, k), 26.0F * in, from[LEFT_ARM][ROLL] * open + 22.0F * in);
                p[BODY][PITCH] = from[BODY][PITCH] * (1.0F - k);
                p[RIGHT_LEG][PITCH] = from[RIGHT_LEG][PITCH] * (1.0F - k);
                p[LEFT_LEG][PITCH] = from[LEFT_LEG][PITCH] * (1.0F - k);
                p[HEAD][PITCH] = from[HEAD][PITCH] * (1.0F - k);
                p[HEAD][ROLL] = 11.5F * k;
                p[BODY][Y] = t < 16.0F ? 0.15F * (float) Math.sin(Math.PI * t / 16.0) : 0.0F;
                legs = true;
            }
            case HUG -> {
                // both arms out and around the one in front (they stop 1.3 blocks off: straight arms just reach their sides), a little in
                arm(p, RIGHT_ARM, -80.0F, -10.0F, -6.0F);
                arm(p, LEFT_ARM, -80.0F, 10.0F, 6.0F);
                p[BODY][PITCH] = -6.9F;
                p[RIGHT_LEG][PITCH] = -6.9F;
                p[LEFT_LEG][PITCH] = -6.9F;
                p[HEAD][PITCH] = -5.7F;
                p[HEAD][ROLL] = 11.5F;
                p[BODY][Y] = t < 6.0F ? 0.0625F * (float) Math.sin(Math.PI * t / 6.0) : 0.0F;
                legs = true;
            }
            case BOW -> {
                // down from the hips over straight legs, one foot drawn back, the head after it; held a moment, up again and the eyes last
                float hand = smooth(t / 8.0F);
                float down = smooth((t - 3.0F) / 12.0F) * (1.0F - smooth((t - 34.0F) / 13.0F));
                float eyes = smooth((t - 5.0F) / 10.0F) * (1.0F - smooth((t - 38.0F) / 13.0F));
                arm(p, RIGHT_ARM, -58.0F * hand, -50.0F * hand, 0.0F);
                arm(p, LEFT_ARM, 26.0F * down, 0.0F, -30.0F * down - 4.0F);
                legs = true;
                p[BODY][PITCH] = -40.0F * down;
                p[RIGHT_LEG][PITCH] = -32.0F * down;
                p[LEFT_LEG][PITCH] = -46.0F * down;
                p[HEAD][PITCH] = 22.0F * eyes;
            }
            case GASP -> {
                // thrown back with the arms flung wide in four ticks; then both hands meet before the mouth, and it dares to look
                float start = smooth(t / 4.0F);
                float hide = smooth((t - 9.0F) / 7.0F);
                float peek = smooth((t - 30.0F) / 8.0F);
                float shiver = (float) Math.sin(t * 1.9) * hide * (1.0F - peek);
                float pitch = mix(-38.0F, -108.0F + 9.0F * peek, hide) * start + shiver;
                float yaw = mix(0.0F, 33.0F - 9.0F * peek, hide);
                float roll = mix(62.0F, 0.0F, hide) * start;
                arm(p, RIGHT_ARM, pitch, -yaw, roll);
                arm(p, LEFT_ARM, pitch - 2.0F * shiver, yaw, -roll);
                legs = true;
                p[RIGHT_LEG][PITCH] = 17.0F * start;
                p[LEFT_LEG][PITCH] = -7.0F * start;
                p[BODY][PITCH] = (11.0F - 7.0F * peek) * start;
                p[BODY][Y] = t < 6.0F ? 0.09F * (float) Math.sin(Math.PI * t / 6.0) : 0.0F;
                p[HEAD][PITCH] = -9.0F * start * (1.0F - hide) + 7.0F * hide - 6.0F * peek;
                p[HEAD][ROLL] = 8.0F * peek;
            }
            case POINT -> {
                float out = eased(4, Math.min(1.0F, t / 7.0F));
                float jab = t > 14.0F && t < 30.0F ? (float) Math.abs(Math.sin((t - 14.0F) * Math.PI / 8.0)) : 0.0F;
                float turned = smooth((t - 30.0F) / 5.0F) * (1.0F - smooth((t - 44.0F) / 6.0F));
                arm(p, RIGHT_ARM, -121.0F * out + 9.0F * jab, 8.0F * out, 0.0F);
                arm(p, LEFT_ARM, 8.0F, 0.0F, -20.0F * out);
                legs = true;
                p[RIGHT_LEG][PITCH] = -9.0F * out;
                p[LEFT_LEG][PITCH] = 9.0F * out;
                p[BODY][PITCH] = -4.0F * out - 2.0F * jab;
                p[BODY][Y] = 0.03F * jab;
                // a look round at whoever stands beside it: did you see?
                p[HEAD][YAW] = 34.0F * turned;
                p[HEAD][PITCH] = -12.0F * out + 10.0F * turned;
            }
            case HAIL -> {
                // two shouts at the land, the captain waved over (the body turned to them: fleet/DeckHome), the land again
                float shout = t < Gesture.CALLS ? (float) Math.pow(Math.max(0.0, Math.sin((t - 5.0F) * Math.PI / 20.0)), 2.0) : 0.0F;
                float round = smooth((t - Gesture.CALLS) / 10.0F) * (1.0F - smooth((t - Gesture.CALLED) / 11.0F));
                float again = smooth((t - Gesture.CALLED) / 11.0F);
                float jab = again * (float) Math.pow(Math.max(0.0, Math.sin((t - Gesture.CALLED - 10.0F) * Math.PI / 10.0)), 2.0);
                float wave = (float) Math.sin((t - Gesture.CALLS) * Math.PI * 2.0 / 13.0);
                float hop = round * Math.abs(wave);
                // the right arm out level at the horizon; up over the head and waving; out at it again
                arm(p, RIGHT_ARM, mix(-98.0F - 4.0F * shout + 9.0F * jab, -164.0F, round), 5.0F * (1.0F - round), (-27.0F - 15.0F * wave) * round);
                // the left hand at the mouth for as long as there is shouting to do
                arm(p, LEFT_ARM, mix(-107.0F, -12.0F, again), 34.0F * (1.0F - again), -13.0F * again);
                legs = true;
                p[RIGHT_LEG][PITCH] = -8.0F * (1.0F - round);
                p[LEFT_LEG][PITCH] = 8.0F * (1.0F - round);
                p[BODY][Y] = 0.04F * shout + 0.035F * hop + 0.05F * jab;
                p[HEAD][PITCH] = -6.0F * shout - 5.0F * round;
            }
            case CHEER -> {
                float hop = (float) Math.abs(Math.sin(t * Math.PI / 9.0));
                float pump = (float) Math.sin(t * Math.PI / 4.5);
                arm(p, RIGHT_ARM, -158.0F + 13.0F * pump, 0.0F, -19.0F); // raised, an arm opens the other way
                arm(p, LEFT_ARM, -158.0F - 13.0F * pump, 0.0F, 19.0F);
                legs = true;
                p[RIGHT_LEG][PITCH] = 20.0F * hop;
                p[LEFT_LEG][PITCH] = 12.0F * hop;
                p[RIGHT_LEG][ROLL] = 4.0F;
                p[LEFT_LEG][ROLL] = -4.0F;
                p[BODY][Y] = 0.17F * hop;
                p[HEAD][PITCH] = -14.0F + 5.0F * pump;
            }
            case OPEN -> {
                // arms wide and a little up, the fingers calling, bouncing on the toes, the head on one side and then the other
                float call = (float) Math.sin(t * 0.42);
                float hop = (float) Math.max(0.0, Math.sin(t * Math.PI / 11.0)) * smooth((float) Math.sin(t * 0.045) * 2.0F);
                arm(p, RIGHT_ARM, -62.0F - 7.0F * call, 34.0F, 10.0F);
                arm(p, LEFT_ARM, -62.0F - 7.0F * call, -34.0F, -10.0F);
                legs = true;
                p[BODY][PITCH] = -4.0F;
                p[RIGHT_LEG][PITCH] = -4.0F;
                p[LEFT_LEG][PITCH] = -4.0F;
                p[BODY][Y] = 0.07F * hop;
                p[HEAD][PITCH] = -9.0F;
                p[HEAD][ROLL] = 9.0F * (float) Math.sin(t * 0.07);
            }
            case PLEAD -> {
                // the hands clasped low in front, swaying from foot to foot and turning with it, one knee in, the head on one side, looking up
                float sway = (float) Math.sin(t * 0.13);
                float plea = (float) Math.sin(t * 0.39);
                arm(p, RIGHT_ARM, -47.0F + 4.0F * plea, -29.0F, 0.0F);
                arm(p, LEFT_ARM, -47.0F + 4.0F * plea, 29.0F, 0.0F);
                legs = true;
                p[BODY][PITCH] = -5.0F;
                p[BODY][YAW] = 14.0F * sway;
                p[BODY][ROLL] = 4.0F * sway;
                p[BODY][X] = 0.04F * sway;
                p[BODY][Y] = 0.02F + 0.02F * plea;
                p[RIGHT_LEG][PITCH] = -5.0F + 16.0F * Math.max(0.0F, sway);
                p[LEFT_LEG][PITCH] = -5.0F + 16.0F * Math.max(0.0F, -sway);
                p[HEAD][PITCH] = -11.0F;
                p[HEAD][ROLL] = 10.0F + 5.0F * (float) Math.sin(t * 0.065);
            }
            case DANCE -> {
                // one foot to the other on every beat, the knee thrown up, the arm of that side with it, the whole body leaning into it
                float side = (float) Math.sin(t * Math.PI / BEAT);
                float bounce = Math.abs(side);
                float right = Math.max(0.0F, side);
                float left = Math.max(0.0F, -side);
                arm(p, RIGHT_ARM, -44.0F - 112.0F * right, 0.0F, 30.0F - 52.0F * right);
                arm(p, LEFT_ARM, -44.0F - 112.0F * left, 0.0F, -30.0F + 52.0F * left);
                legs = true;
                p[RIGHT_LEG][PITCH] = -46.0F * left + 6.0F * right;
                p[LEFT_LEG][PITCH] = -46.0F * right + 6.0F * left;
                p[RIGHT_LEG][ROLL] = 5.0F;
                p[LEFT_LEG][ROLL] = -5.0F;
                p[BODY][Y] = 0.12F * bounce;
                p[BODY][X] = 0.05F * side;
                p[BODY][ROLL] = 8.0F * side;
                p[BODY][YAW] = 16.0F * (float) Math.sin(t * Math.PI / (BEAT * 4.0));
                p[HEAD][ROLL] = -9.0F * side;
                p[HEAD][PITCH] = -8.0F + 7.0F * (1.0F - bounce);
            }
            default -> {
                return p;
            }
        }
        float w = envelope(gesture, t);
        p[BODY][WEIGHT] = w;
        p[HEAD][WEIGHT] = w;
        p[RIGHT_ARM][WEIGHT] = w;
        p[LEFT_ARM][WEIGHT] = w;
        if (legs) {
            p[RIGHT_LEG][WEIGHT] = w;
            p[LEFT_LEG][WEIGHT] = w;
        }
        return p;
    }

    /**
     * 4.7.3: HexGhoul's EtoPose kiss, in degrees (its radians: lean 0.34, the arms 0.55 back and 0.22 in, the chin 0.32 up, 0.6 px up on
     * the toes, a 0.035 sway): waiting for a kiss, the hands behind the back, the top half leaning in by {@code lean} degrees (the whole
     * body tipped forward about the hips, the legs swung back under it by as much, so only what is above them leans), chin up, on the toes.
     */
    static void kiss(float[][] p, float lean, float t) {
        arm(p, RIGHT_ARM, 31.5F, 0.0F, -12.6F);
        arm(p, LEFT_ARM, 31.5F, 0.0F, 12.6F);
        p[BODY][PITCH] = -lean;
        p[RIGHT_LEG][PITCH] = -lean;
        p[LEFT_LEG][PITCH] = -lean;
        p[HEAD][PITCH] = -18.3F;
        p[BODY][Y] = 0.6F / 16.0F;
        p[BODY][ROLL] = 2.0F * (float) Math.sin(t * 0.12);
    }

    /** The partner's half of a scene for two, from its table of beats ({@link KissTable}, written against the player's clip). */
    static void together(float[][] p, Gesture gesture, float t, boolean woman) {
        float[][] beats = switch (gesture) {
            case LIPS -> woman ? KissTable.LIPS_HER : KissTable.LIPS;
            case PARTED -> woman ? KissTable.PARTED_HER : KissTable.PARTED;
            case CHEEK -> woman ? KissTable.CHEEK_HER : KissTable.CHEEK;
            case BROW -> woman ? KissTable.BROW_HER : KissTable.BROW;
            case HAND -> woman ? KissTable.HAND_HER : KissTable.HAND;
            case DIP -> woman ? KissTable.DIP_HER : KissTable.DIP;
            case LIFT -> woman ? KissTable.LIFT_HER : KissTable.LIFT;
            case HANDS -> woman ? KissTable.HANDS_HER : KissTable.HANDS;
            case HOLD -> woman ? KissTable.HOLD_HER : KissTable.HOLD;
            case STROKE -> woman ? KissTable.STROKE_HER : KissTable.STROKE;
            case BOOP -> woman ? KissTable.BOOP_HER : KissTable.BOOP;
            case SQUISH -> woman ? KissTable.SQUISH_HER : KissTable.SQUISH;
            case WHISPER -> woman ? KissTable.WHISPER_HER : KissTable.WHISPER;
            case NOSES -> woman ? KissTable.NOSES_HER : KissTable.NOSES;
            case BEHIND -> woman ? KissTable.BEHIND_HER : KissTable.BEHIND;
            case TWIRL -> woman ? KissTable.TWIRL_HER : KissTable.TWIRL;
            case LETGO -> woman ? KissTable.LETGO_HER : KissTable.LETGO;
            case SHOVE -> woman ? KissTable.Down.SHOVE_HER : KissTable.Down.SHOVE;
            case SLAP -> woman ? KissTable.Down.SLAP_HER : KissTable.Down.SLAP;
            default -> woman ? KissTable.EMBRACE_HER : KissTable.EMBRACE;
        };
        float at = t;
        float last = beats[beats.length - 1][0];
        int again = gesture == Gesture.LIPS ? Kiss.AGAIN : gesture == Gesture.HANDS ? Kiss.TAKEN : 0;
        if ((gesture == Gesture.LIPS || gesture == Gesture.HANDS || gesture == Gesture.HOLD) && at > last) {
            at = again + (at - again) % (last - again);
        }
        int i = 1;
        while (i < beats.length - 1 && at > beats[i][0]) {
            i++;
        }
        float[] from = beats[i - 1];
        float[] to = beats[i];
        float k = eased((int) to[1], Math.max(0.0F, Math.min(1.0F, (at - from[0]) / (to[0] - from[0]))));
        float w = envelope(gesture, t);
        for (int c = 0; c < 6; c++) {
            p[BODY][c] = mix(from[2 + c], to[2 + c], k);
        }
        // the lift's two whole turns done: the same facing, with nothing left to unwind as it eases out
        p[BODY][YAW] = p[BODY][YAW] >= 719.99F ? p[BODY][YAW] - 720.0F : p[BODY][YAW];
        for (int part = HEAD; part <= LEFT_LEG; part++) {
            for (int c = 0; c < 3; c++) {
                int column = 8 + (part - 1) * 3 + c;
                p[part][PITCH + c] = mix(from[column], to[column], k);
            }
        }
        for (int part = BODY; part <= LEFT_LEG; part++) {
            p[part][WEIGHT] = w;
        }
    }

    /** {@link KissTable}'s easings (PlayerAnimator's own, so both halves move alike). */
    static float eased(int how, float t) {
        return switch (how) {
            case 1 -> (float) ((1.0 - Math.cos(Math.PI * t)) * 0.5);
            case 2 -> (float) (1.0 - Math.cos(Math.PI * t * 0.5));
            case 3 -> (float) Math.sin(Math.PI * t * 0.5);
            case 4 -> {
                double u = 1.0 - t;
                yield (float) (1.0 - u * u * (2.70158 * u - 1.70158));
            }
            default -> t;
        };
    }

    /** 4.7.3: how far the top half leans in for a kiss, and blushing (degrees: HexGhoul's 0.34 and 0.4 radians). */
    /** How far down the hips go to lie flat on the ground, and to sit on it (blocks). */
    static final float LIE = -0.555F;
    static final float SIT = -0.58F;
    static final float KISS_LEAN = 19.5F;
    static final float BLUSH_LEAN = 22.9F;

    static float mix(float a, float b, float k) {
        return a + (b - a) * k;
    }

    /** How long a pose that another follows is held if the next is late (ticks). */
    static final int LATE = 40;
    /** One gesture gives way to another over so long (ticks). */
    public static final float CROSS = 5.0F;

    /** {@code next} with what is left of {@code last}, the pose it follows, {@code t} ticks after it: every turn the short way round. */
    public static float[][] cross(float[][] last, float[][] next, float t) {
        float k = smooth(Math.min(1.0F, Math.max(0.0F, t / CROSS)));
        if (last == null || k >= 1.0F) {
            return next;
        }
        float[][] out = new float[PARTS][WEIGHT + 1];
        for (int part = 0; part < PARTS; part++) {
            float a = last[part][WEIGHT] * (1.0F - k);
            float b = next[part][WEIGHT] * k;
            float sum = a + b;
            out[part][WEIGHT] = sum;
            for (int c = 0; c < WEIGHT && sum > 1.0E-4F; c++) {
                float way = next[part][c] - last[part][c];
                if (part != BODY || c >= PITCH) {
                    way = (float) Math.IEEEremainder(way, 360.0);
                }
                out[part][c] = last[part][c] + way * b / sum;
            }
        }
        return out;
    }

    /** In over {@link #IN} ticks, out over the last {@link #OUT} (4.7.3: the blush and the kissed follow the kiss with no fade in). */
    public static float envelope(Gesture gesture, float t) {
        if (gesture.stays()) {
            return gesture.follows() ? 1.0F : smooth(Math.min(1.0F, t / IN));
        }
        if (gesture.follows()) {
            return smooth(Math.min(1.0F, Math.max(0.0F, (gesture.ticks - t) / OUT)));
        }
        float in = smooth(Math.min(1.0F, t / IN));
        float out = smooth(Math.min(1.0F, Math.max(0.0F, (gesture.ticks - t) / OUT)));
        return Math.min(in, out);
    }

    static void arm(float[][] p, int part, float pitch, float yaw, float roll) {
        p[part][PITCH] = pitch;
        p[part][YAW] = yaw;
        p[part][ROLL] = roll;
    }

    /**
     * At the deck with a long brush: the right hand up on the shaft throughout, the left one lower on it while it scrubs, the body bent over
     * it and swaying with the strokes from side to side, the eyes on the bristles; on the way to the next spot only the right arm is held.
     */
    static void scrub(float[][] p, Gesture gesture, float t) {
        float both = (float) DeckBrush.both(gesture, t);
        double[] right = DeckBrush.reach(-1, t);
        double[] left = DeckBrush.reach(1, t);
        arm(p, RIGHT_ARM, mix(-47.0F, (float) right[0], both), mix(-12.0F, (float) right[1], both), 0.0F);
        arm(p, LEFT_ARM, (float) left[0], (float) left[1], 0.0F);
        p[RIGHT_ARM][WEIGHT] = (float) DeckBrush.grip(gesture, t);
        p[LEFT_ARM][WEIGHT] = both;
        if (both <= 0.0F) {
            return;
        }
        float lean = (float) DeckBrush.lean(gesture, t);
        float out = (float) DeckBrush.stroke(t);
        p[BODY][PITCH] = -lean;
        p[BODY][YAW] = both * 9.0F * (float) Math.sin(t * Math.PI / DeckBrush.STROKE * 0.5);
        p[BODY][WEIGHT] = 1.0F;
        // one foot ahead of the other, the back one's heel rising as the weight goes out over the brush
        p[RIGHT_LEG][PITCH] = -lean + both * 15.0F;
        p[LEFT_LEG][PITCH] = -lean - both * 13.0F;
        p[RIGHT_LEG][WEIGHT] = both;
        p[LEFT_LEG][WEIGHT] = both;
        p[HEAD][PITCH] = 18.0F - 5.0F * out;
        p[HEAD][YAW] = -6.0F;
        p[HEAD][WEIGHT] = both;
    }

    /**
     * On a towel in the sun: sat down onto it and risen from it by the weight of the pose, lain back and sat up again by a turn from the one
     * pose to the other; each begins and ends as the next does, so nothing jumps between them.
     */
    static void sun(float[][] p, Gesture gesture, float t) {
        lounge(p, gesture == Gesture.LOUNGE ? t : 0.0F);
        float w = gesture == Gesture.SETTLE ? smooth(t / gesture.ticks) : gesture == Gesture.RISE ? 1.0F - smooth(t / gesture.ticks) : 1.0F;
        if (gesture == Gesture.SUN) {
            float[][] flat = new float[PARTS][WEIGHT + 1];
            lying(flat, t);
            float back = smooth(Math.min(t, gesture.ticks - t) / 30.0F);
            for (int part = 0; part < PARTS; part++) {
                for (int channel = 0; channel < WEIGHT; channel++) {
                    p[part][channel] = mix(p[part][channel], flat[part][channel], back);
                }
            }
        }
        for (float[] part : p) {
            part[WEIGHT] = w;
        }
    }

    /**
     * Sitting up in bed: onto the mattress and up from it by the weight of the pose; the long wait and the pat on the empty half (the one on
     * their left) begin and end as each other do, so nothing jumps between them.
     */
    static void abed(float[][] p, Gesture gesture, float t) {
        boolean waits = gesture == Gesture.WAIT_UP;
        float w = gesture == Gesture.BED_IN ? smooth(t / gesture.ticks) : gesture == Gesture.BED_OUT ? 1.0F - smooth(t / gesture.ticks) : 1.0F;
        float u = waits ? t : 0.0F;
        float breath = (float) Math.sin(u * Math.PI * 2.0 / 80.0);
        float toes = (float) Math.sin(u * Math.PI * 2.0 / 32.0) * hump(u, 40.0F, 200.0F, 20.0F);
        float glance = hump(u, 214.0F, 300.0F, 16.0F);
        float yawn = hump(u, 386.0F, 446.0F, 15.0F);
        float lean = hump(u, 486.0F, 612.0F, 26.0F);
        float pat = gesture == Gesture.PAT ? hump(t, 4.0F, 70.0F, 13.0F) : hump(u, 228.0F, 292.0F, 14.0F);
        float beat = pat * Math.max(0.0F, (float) Math.sin((gesture == Gesture.PAT ? t - 16.0F : u - 240.0F) * Math.PI * 2.0 / 13.0));
        p[BODY][PITCH] = 13.0F + 0.8F * breath + 5.0F * yawn;
        p[BODY][Y] = SIT;
        p[BODY][ROLL] = -3.0F * lean; // (nodding off, almost)
        // the hands one over the other in the lap
        arm(p, RIGHT_ARM, -33.0F - 1.0F * breath, -31.0F, 0.0F);
        arm(p, LEFT_ARM, -38.0F - 1.0F * breath, 29.0F, 0.0F);
        // the right one up before the mouth
        p[RIGHT_ARM][PITCH] = mix(p[RIGHT_ARM][PITCH], -103.0F, yawn);
        p[RIGHT_ARM][YAW] = mix(p[RIGHT_ARM][YAW], -36.0F, yawn);
        // the left one out over the empty half, patting it
        p[LEFT_ARM][PITCH] = mix(p[LEFT_ARM][PITCH], -20.0F, pat);
        p[LEFT_ARM][YAW] = mix(p[LEFT_ARM][YAW], 0.0F, pat);
        p[LEFT_ARM][ROLL] = mix(p[LEFT_ARM][ROLL], -46.0F, pat) - 15.0F * beat;
        p[HEAD][PITCH] = mix(-4.0F + 1.0F * breath, -16.0F, yawn) + 9.0F * pat + 7.0F * lean;
        p[HEAD][YAW] = gesture == Gesture.PAT ? 0.0F : 38.0F * glance;
        p[HEAD][ROLL] = 6.0F * hump(u, 40.0F, 200.0F, 20.0F) - 11.0F * lean + (gesture == Gesture.PAT ? 8.0F * pat : 0.0F);
        // the legs flat along the mattress
        p[RIGHT_LEG][PITCH] = -77.0F + 0.8F * breath + 5.0F * yawn;
        p[LEFT_LEG][PITCH] = -77.0F + 0.8F * breath + 5.0F * yawn;
        p[RIGHT_LEG][ROLL] = 3.0F + 2.5F * toes;
        p[LEFT_LEG][ROLL] = -3.0F - 2.5F * toes;
        for (float[] part : p) {
            part[WEIGHT] = w;
        }
    }

    /** On the knees, the seat back on the heels (blocks below standing). */
    static final float KNEEL = -0.40F;

    /**
     * The frightened. All but the call for the others are held for as long as it lasts, and begin from the body's own pose; running, the legs
     * are left to run. The breath and the shaking are their own beats, so that no two of them look like one thing going round.
     */
    static void fright(float[][] p, Gesture gesture, float t) {
        float in = smooth(Math.max(0.0F, Math.min(1.0F, Math.min(t / 5.0F, (gesture.ticks - t) / 8.0F))));
        float shake = (float) Math.sin(t * 2.1) * 0.6F + (float) Math.sin(t * 3.3 + 1.0) * 0.4F;
        float pant = (float) Math.sin(t * Math.PI * 2.0 / 13.0);
        boolean legs = false;
        switch (gesture) {
            case PANIC -> {
                // both arms up over the head and flung about, one after the other
                float beat = (float) Math.sin(t * Math.PI * 2.0 / 9.0);
                float other = (float) Math.sin(t * Math.PI * 2.0 / 9.0 + 2.2);
                arm(p, RIGHT_ARM, -159.0F + 13.0F * other, 0.0F, -27.0F - 13.0F * beat); // (raised, an arm opens the other way)
                arm(p, LEFT_ARM, -159.0F - 13.0F * beat, 0.0F, 27.0F + 13.0F * other);
                p[BODY][PITCH] = -7.0F;
                p[HEAD][PITCH] = -7.0F;
                p[HEAD][ROLL] = 4.0F * beat;
            }
            case GLANCE -> {
                // bent a little over its breath, a hand pressed to the chest, the other loose
                arm(p, RIGHT_ARM, -61.0F - 3.0F * pant, -38.0F, 0.0F);
                arm(p, LEFT_ARM, -13.0F - 3.0F * pant, 0.0F, -7.0F);
                p[BODY][PITCH] = -9.0F - 2.5F * pant;
                p[HEAD][PITCH] = 2.0F + 2.0F * pant;
                p[RIGHT_LEG][PITCH] = 8.0F;
                p[LEFT_LEG][PITCH] = -19.0F;
                legs = true;
            }
            case HUDDLE -> {
                // on the floor, the arms wrapped about themselves, rocking a little; now and then the head comes up to listen
                float rock = (float) Math.sin(t * Math.PI * 2.0 / 46.0);
                float turn = t % 130.0F;
                float hark = hump(turn, 74.0F, 122.0F, 9.0F);
                p[BODY][Y] = SIT;
                p[BODY][PITCH] = -13.0F - 3.0F * rock;
                arm(p, RIGHT_ARM, -59.0F + 0.8F * shake, -39.0F, 0.0F);
                arm(p, LEFT_ARM, -67.0F - 0.8F * shake, 37.0F, 0.0F);
                p[HEAD][PITCH] = mix(24.0F, -4.0F, hark);
                p[HEAD][YAW] = 26.0F * hark * (t % 260.0F < 130.0F ? 1.0F : -1.0F);
                p[RIGHT_LEG][PITCH] = -103.0F - 3.0F * rock;
                p[LEFT_LEG][PITCH] = -103.0F - 3.0F * rock;
                p[RIGHT_LEG][ROLL] = -1.0F;
                p[LEFT_LEG][ROLL] = 1.0F;
                legs = true;
            }
            case PEEK -> {
                // leaning out to the right past the frame, that hand on it, the other drawn up at the chest; a look one way, then the other
                float out = smooth((t - 3.0F) / 10.0F);
                float scan = keyed(t % 60.0F, new float[] {0.0F, 14.0F, 32.0F, 50.0F}, new float[] {0.0F, 24.0F, -27.0F, 0.0F}, 7.0F);
                p[BODY][ROLL] = -13.0F * out;
                p[BODY][PITCH] = -8.0F * out;
                p[BODY][X] = -0.10F * out;
                arm(p, RIGHT_ARM, -84.0F, 9.0F, 0.0F);
                arm(p, LEFT_ARM, -62.0F + 0.7F * shake, 35.0F, 0.0F);
                p[HEAD][ROLL] = 5.0F * out;
                p[HEAD][YAW] = scan;
                p[HEAD][PITCH] = 2.0F;
                p[RIGHT_LEG][ROLL] = 13.0F * out;
                p[LEFT_LEG][ROLL] = 13.0F * out;
                p[RIGHT_LEG][PITCH] = -21.0F * out;
                p[LEFT_LEG][PITCH] = 9.0F * out;
                legs = true;
            }
            case COWER -> {
                // a child: sat down where it stands, both arms over the head, shaking all over (a grown-up is on the knees: cosy/KneelScene)
                p[BODY][Y] = SIT;
                p[BODY][PITCH] = -7.0F + 0.8F * shake;
                p[BODY][ROLL] = 0.8F * shake;
                arm(p, RIGHT_ARM, -159.0F + 2.0F * shake, -27.0F, 0.0F);
                arm(p, LEFT_ARM, -159.0F - 2.0F * shake, 27.0F, 0.0F);
                p[HEAD][PITCH] = 22.0F + 1.2F * shake;
                p[RIGHT_LEG][PITCH] = -82.0F;
                p[LEFT_LEG][PITCH] = -82.0F;
                p[RIGHT_LEG][YAW] = 9.0F;
                p[LEFT_LEG][YAW] = -9.0F;
                legs = true;
            }
            case MOURN -> {
                // the hands one over the other before them, the head bowed; a long breath
                float breath = (float) Math.sin(t * Math.PI * 2.0 / 90.0);
                arm(p, RIGHT_ARM, -36.0F - breath, -30.0F, 0.0F);
                arm(p, LEFT_ARM, -41.0F - breath, 28.0F, 0.0F);
                p[HEAD][PITCH] = 27.0F + 2.0F * breath;
                p[BODY][PITCH] = -4.0F - breath;
                legs = true;
            }
            case THROW -> {
                // drawn back in six ticks, the shoulder with it; over and forward in four, across the body, and the weight comes after it
                float back = smooth(t / 6.0F);
                float go = smooth((t - 7.0F) / 4.0F);
                float rest = 1.0F - smooth((t - 17.0F) / 10.0F);
                arm(p, RIGHT_ARM, mix(-152.0F * back, -46.0F, go) * rest, mix(16.0F * back, -30.0F, go) * rest, 0.0F);
                arm(p, LEFT_ARM, mix(-62.0F * back, 22.0F, go) * rest, mix(12.0F * back, 0.0F, go) * rest, -8.0F * rest);
                p[BODY][YAW] = mix(24.0F * back, -26.0F, go) * rest;
                p[BODY][PITCH] = mix(8.0F * back, -15.0F, go) * rest;
                p[HEAD][YAW] = -0.8F * p[BODY][YAW];
                p[HEAD][PITCH] = mix(-4.0F * back, 6.0F, go) * rest;
                p[LEFT_LEG][PITCH] = mix(-26.0F * back, -30.0F, go) * rest;
                p[RIGHT_LEG][PITCH] = mix(12.0F * back, 26.0F, go) * rest;
                legs = true;
            }
            case FINGERS -> {
                // the arm out at whoever it is, the other hand on the hip; two kicks of it, then up to the lips and blown on
                float out = eased(4, Math.min(1.0F, t / 8.0F));
                float blow = smooth((t - 33.0F) / 7.0F);
                float rest = 1.0F - smooth((t - 54.0F) / 9.0F);
                float kick = kick(t - 14.0F) + kick(t - 23.0F);
                arm(p, RIGHT_ARM, mix(-91.0F * out - 21.0F * kick, -112.0F, blow) * rest, mix(-3.0F, -33.0F, blow) * rest, 0.0F);
                arm(p, LEFT_ARM, 16.0F * out * rest, 0.0F, -34.0F * out * rest);
                p[BODY][YAW] = mix(-13.0F * out, 0.0F, blow) * rest;
                p[BODY][PITCH] = 2.0F * kick * rest;
                p[HEAD][ROLL] = mix(-7.0F * out, 9.0F, blow) * rest;
                p[HEAD][PITCH] = mix(-3.0F * kick, 5.0F, blow) * rest;
                p[HEAD][YAW] = mix(9.0F * out, 0.0F, blow) * rest;
                p[RIGHT_LEG][ROLL] = 4.0F * out * rest;
                p[LEFT_LEG][ROLL] = -4.0F * out * rest;
                legs = true;
            }
            case HANDS_UP -> {
                // both hands up beside the head where they can be seen, trembling, the head drawn in and a little aside
                arm(p, RIGHT_ARM, -160.0F + 2.6F * shake, 0.0F, -24.0F + 1.6F * shake);
                arm(p, LEFT_ARM, -160.0F - 2.6F * shake, 0.0F, 24.0F + 1.6F * shake);
                p[BODY][PITCH] = 4.0F + 0.5F * shake;
                p[HEAD][PITCH] = 5.0F + shake;
                p[HEAD][ROLL] = 5.0F;
                p[RIGHT_LEG][ROLL] = 1.5F + 0.7F * shake;
                p[LEFT_LEG][ROLL] = -1.5F + 0.7F * shake;
                legs = true;
            }
            default -> {
                // CALL: a hand at the mouth, the other arm up and waving them over
                float wave = (float) Math.sin(t * Math.PI * 2.0 / 11.0);
                in = envelope(gesture, t);
                arm(p, LEFT_ARM, -107.0F, 34.0F, 0.0F);
                arm(p, RIGHT_ARM, -162.0F, 0.0F, -29.0F - 14.0F * wave);
                p[BODY][PITCH] = 5.0F;
                p[HEAD][PITCH] = -7.0F;
            }
        }
        for (int part = 0; part < PARTS - 2; part++) {
            p[part][WEIGHT] = part < RIGHT_LEG || legs ? in : 0.0F;
        }
    }

    /**
     * What a Conqueror's Haki leaves people in. Each begins from the pose before it (client/npc/GestureFade); those that are held go on for as
     * long as it lasts, with a breath and a trembling of their own.
     */
    static void awe(float[][] p, Gesture gesture, float t) {
        float in = smooth(Math.max(0.0F, Math.min(1.0F, Math.min(t / (gesture == Gesture.STAGGER ? 2.5F : 6.0F), (gesture.ticks - t) / 8.0F))));
        float shake = (float) Math.sin(t * 1.9) * 0.6F + (float) Math.sin(t * 3.1 + 1.0) * 0.4F;
        float breath = (float) Math.sin(t * Math.PI * 2.0 / 34.0);
        boolean legs = true;
        switch (gesture) {
            case STAGGER -> {
                // struck by it: back on one heel, then on the other, the arms out for a hold there is not; then bent forward, and still
                float flail = (float) Math.sin(t * 0.62);
                float wide = 1.0F - smooth((t - 22.0F) / 11.0F);
                p[BODY][PITCH] = keyed(t, new float[] {0, 4, 12, 20, 30}, new float[] {0, 19, 9, -15, -5}, 5.0F);
                p[BODY][ROLL] = 6.0F * (float) Math.sin(t * 0.44) * wide;
                p[BODY][Y] = -0.03F * wide;
                arm(p, RIGHT_ARM, -34.0F * wide + 24.0F * flail * wide - 8.0F, 0.0F, 63.0F * wide + 4.0F);
                arm(p, LEFT_ARM, -34.0F * wide - 24.0F * flail * wide - 8.0F, 0.0F, -63.0F * wide - 4.0F);
                p[HEAD][PITCH] = keyed(t, new float[] {0, 4, 13, 21}, new float[] {0, -15, -4, 13}, 5.0F);
                p[HEAD][ROLL] = -6.0F * (float) Math.sin(t * 0.44) * wide;
                p[RIGHT_LEG][PITCH] = keyed(t, new float[] {0, 5, 13, 21, 31}, new float[] {0, 47, 8, -18, -5}, 5.0F);
                p[LEFT_LEG][PITCH] = keyed(t, new float[] {0, 5, 13, 21, 31}, new float[] {0, 8, 37, 6, -5}, 5.0F);
            }
            case BRACE -> {
                // the feet set one before the other, the whole body against it, an arm before the face; it lets up, and the arm comes down
                float gust = 1.0F - smooth((t - 42.0F) / 14.0F);
                p[BODY][PITCH] = (-17.0F + 1.3F * shake) * gust;
                p[BODY][Y] = -0.05F * gust;
                arm(p, RIGHT_ARM, (-112.0F + 2.0F * shake) * gust, -31.0F * gust, 0.0F);
                arm(p, LEFT_ARM, (24.0F + 2.0F * shake) * gust, 0.0F, -17.0F * gust);
                p[HEAD][PITCH] = 15.0F * gust;
                p[HEAD][YAW] = 9.0F * gust;
                p[LEFT_LEG][PITCH] = -41.0F * gust;
                p[RIGHT_LEG][PITCH] = 15.0F * gust;
            }
            case DAZED -> {
                // unsteady, a hand at the side of the head, which is shaken clear; then it comes up to look at whoever that was
                float clear = smooth((t - 24.0F) / 10.0F);
                float wobble = (float) Math.sin(t * 0.26) * (1.0F - clear);
                float no = (float) Math.sin((t - 12.0F) * 0.85F) * hump(t, 12.0F, 28.0F, 5.0F);
                p[BODY][ROLL] = 5.0F * wobble;
                p[BODY][PITCH] = -13.0F * (1.0F - clear) - 2.0F;
                arm(p, RIGHT_ARM, mix(-141.0F, -58.0F, clear), mix(-27.0F, -34.0F, clear), mix(-15.0F, 0.0F, clear));
                arm(p, LEFT_ARM, -9.0F + 6.0F * wobble, 0.0F, -19.0F + 8.0F * clear);
                p[HEAD][PITCH] = mix(19.0F, -5.0F, clear);
                p[HEAD][YAW] = 11.0F * no;
                p[HEAD][ROLL] = 5.0F * wobble;
                p[RIGHT_LEG][PITCH] = 8.0F * (1.0F - clear);
                p[LEFT_LEG][PITCH] = -18.0F * (1.0F - clear) - 2.0F;
                p[RIGHT_LEG][ROLL] = 4.0F;
                p[LEFT_LEG][ROLL] = -4.0F;
            }
            case AWED -> {
                // rooted: leaning back a little from it, one hand risen to the chest and forgotten there, the head shaken ever so slightly
                float hand = smooth((t - 10.0F) / 16.0F);
                float no = (float) Math.sin(t * 0.17) * smooth((t - 22.0F) / 14.0F);
                p[BODY][PITCH] = 5.0F + 0.8F * breath;
                arm(p, RIGHT_ARM, -60.0F * hand + 1.2F * shake, -38.0F * hand, 8.0F * (1.0F - hand));
                arm(p, LEFT_ARM, -7.0F + 1.2F * shake, 0.0F, -13.0F);
                p[HEAD][PITCH] = -8.0F + breath;
                p[HEAD][YAW] = 5.0F * no;
                p[RIGHT_LEG][PITCH] = 14.0F;
                p[LEFT_LEG][PITCH] = 0.0F;
            }
            case HOMAGE -> {
                // on both knees, the seat back over the heels, the fist to the heart, the other hand on the thigh; the head bowed
                float down = smooth(t / 11.0F);
                p[BODY][Y] = KNEEL * down;
                p[BODY][PITCH] = (-19.0F - 1.2F * breath) * down;
                arm(p, RIGHT_ARM, (-54.0F + 0.8F * shake) * down, -41.0F * down, 0.0F);
                arm(p, LEFT_ARM, (-34.0F - 0.8F * shake) * down, 6.0F * down, -5.0F * down);
                p[HEAD][PITCH] = (25.0F + 1.4F * breath) * down;
                p[RIGHT_LEG][PITCH] = 66.0F * down;
                p[LEFT_LEG][PITCH] = 66.0F * down;
                p[RIGHT_LEG][ROLL] = 3.0F * down;
                p[LEFT_LEG][ROLL] = -3.0F * down;
            }
            case WARD -> {
                // both palms out between them and it, leaning away; the legs take them backward
                arm(p, RIGHT_ARM, -78.0F + 2.4F * shake, 5.0F, 0.0F);
                arm(p, LEFT_ARM, -78.0F - 2.4F * shake, -5.0F, 0.0F);
                p[BODY][PITCH] = 7.0F;
                p[HEAD][PITCH] = -3.0F + shake;
                p[HEAD][ROLL] = 4.0F;
                legs = false;
            }
            case SWOON -> {
                // both hands pressed together before the heart, up on the toes and from side to side, the head tilted and going with it
                float sway = (float) Math.sin(t * Math.PI * 2.0 / 28.0);
                float hop = Math.max(0.0F, (float) Math.sin((t - 8.0F) * Math.PI / 7.0)) * hump(t, 6.0F, 36.0F, 4.0F);
                arm(p, RIGHT_ARM, -67.0F - 5.0F * hop, -30.0F, 0.0F);
                arm(p, LEFT_ARM, -67.0F - 5.0F * hop, 30.0F, 0.0F);
                p[BODY][ROLL] = 5.0F * sway;
                p[BODY][YAW] = 12.0F * sway;
                p[BODY][Y] = 0.02F + 0.07F * hop;
                p[HEAD][ROLL] = 9.0F * sway;
                p[HEAD][PITCH] = -3.0F;
                p[RIGHT_LEG][PITCH] = 17.0F * Math.max(0.0F, sway);
                p[LEFT_LEG][PITCH] = 17.0F * Math.max(0.0F, -sway);
            }
            default -> {
                // MIMIC: gathered small, the fists at the chest; then the feet stamped wide, the arms thrown out and down, the head back
                float out = eased(4, Math.max(0.0F, Math.min(1.0F, (t - 16.0F) / 9.0F)));
                float roar = shake * out * (1.0F - smooth((t - 50.0F) / 8.0F));
                arm(p, RIGHT_ARM, mix(-72.0F, 11.0F, out) + 3.0F * roar, mix(-31.0F, 0.0F, out), 43.0F * out + 2.0F * roar);
                arm(p, LEFT_ARM, mix(-72.0F, 11.0F, out) - 3.0F * roar, mix(31.0F, 0.0F, out), -43.0F * out + 2.0F * roar);
                p[BODY][PITCH] = mix(-15.0F, 10.0F, out);
                p[BODY][Y] = -0.04F * out;
                p[HEAD][PITCH] = mix(17.0F, -19.0F, smooth((t - 15.0F) / 10.0F)) + 2.0F * roar; // (back after the arms, never thrown)
                p[RIGHT_LEG][PITCH] = mix(-15.0F, 8.0F, out);
                p[LEFT_LEG][PITCH] = mix(-15.0F, 8.0F, out);
                p[RIGHT_LEG][ROLL] = 13.0F * out;
                p[LEFT_LEG][ROLL] = -13.0F * out;
            }
        }
        for (int part = 0; part < PARTS - 2; part++) {
            p[part][WEIGHT] = part < RIGHT_LEG || legs ? in : 0.0F;
        }
    }

    /** Whether the eyes are shut so far into the wait: in the yawn, and nearly nodding off after it. */
    public static boolean dozes(double t) {
        return t > 393.0 && t < 440.0 || t > 508.0 && t < 592.0;
    }

    /** A gun's kick {@code t} ticks after it: up at once, down again in six. */
    private static float kick(float t) {
        return t <= 0.0F || t >= 7.0F ? 0.0F : t < 1.0F ? t : 1.0F - smooth((t - 1.0F) / 6.0F);
    }

    /** 0, eased to 1 over {@code ease} ticks from {@code from}, and back to 0 by {@code to}. */
    /** Danger, with the player beside them (mind/Bond). */
    /** A jewel put on and shown: the hands are where it goes by server/JewelGifts.SEEN, when it is there. */
    private static void jewel(float[][] p, Gesture gesture, float t) {
        switch (gesture) {
            case WEAR_CROWN -> {
                // both hands up beside the head, settling it; down and out to the sides as the head turns under it; a curtsy at the end
                float up = 1.0F - smooth((t - 27.0F) / 9.0F);
                float settle = hump(t, 13.0F, 27.0F, 3.0F) * (float) Math.sin(t * 0.9);
                float show = hump(t, 32.0F, 74.0F, 7.0F);
                float curtsy = hump(t, 74.0F, 98.0F, 8.0F);
                float turn = show * (float) Math.sin((t - 32.0F) * Math.PI * 2.0 / 42.0);
                arm(p, RIGHT_ARM, mix(-24.0F - 12.0F * show, -166.0F + 5.0F * settle, up), 0.0F, mix(20.0F + 22.0F * curtsy, 1.5F, up));
                arm(p, LEFT_ARM, mix(-24.0F - 12.0F * show, -166.0F - 5.0F * settle, up), 0.0F, -mix(20.0F + 22.0F * curtsy, 1.5F, up));
                p[BODY][YAW] = 20.0F * turn;
                p[BODY][PITCH] = -13.0F * curtsy;
                p[BODY][Y] = -0.07F * curtsy + 0.02F * up;
                p[HEAD][YAW] = 24.0F * turn;
                p[HEAD][PITCH] = -7.0F * show + 16.0F * curtsy + 5.0F * up;
                p[RIGHT_LEG][PITCH] = 11.0F * curtsy;
                p[LEFT_LEG][PITCH] = -25.0F * curtsy;
            }
            case WEAR_EARRINGS -> {
                // a hand up at each ear, the head tipped to it; then let go, one ear shown and the other, so that they swing
                float up = 1.0F - smooth((t - 26.0F) / 8.0F);
                float side = hump(t, 34.0F, 78.0F, 6.0F) * (float) Math.sin((t - 34.0F) * Math.PI * 2.0 / 44.0);
                float shake = hump(t, 76.0F, 90.0F, 4.0F) * (float) Math.sin(t * 1.15);
                float first = hump(t, 0.0F, 15.0F, 5.0F);
                arm(p, RIGHT_ARM, mix(14.0F, -136.0F - 6.0F * first, up), 0.0F, mix(24.0F, -4.0F, up));
                arm(p, LEFT_ARM, mix(14.0F, -136.0F + 6.0F * first, up), 0.0F, -mix(24.0F, -4.0F, up));
                p[HEAD][YAW] = 38.0F * side + 7.0F * shake;
                p[HEAD][ROLL] = 9.0F * side + 5.0F * up * (float) Math.sin(t * 0.3);
                p[HEAD][PITCH] = -5.0F * (1.0F - up);
                p[BODY][YAW] = 8.0F * side; // (the shoulders go with it: the ear is shown, the neck not strained)
                p[BODY][ROLL] = 3.0F * side;
                p[BODY][Y] = 0.03F * Math.abs(shake);
                p[RIGHT_LEG][PITCH] = 11.0F * Math.max(0.0F, side);
                p[LEFT_LEG][PITCH] = 11.0F * Math.max(0.0F, -side);
            }
            case WEAR_NECKLACE -> {
                // both hands at the chest, the head bowed over what hangs there; a breath; then the arms open, the chest out, swaying with it
                float look = 1.0F - smooth((t - 42.0F) / 9.0F);
                float proud = smooth((t - 44.0F) / 9.0F);
                float sway = proud * (float) Math.sin((t - 44.0F) * 0.2);
                float breath = look * (float) Math.sin(t * 0.16);
                arm(p, RIGHT_ARM, mix(-26.0F, -66.0F + 3.0F * breath, look), -27.0F * look, 30.0F * proud);
                arm(p, LEFT_ARM, mix(-26.0F, -66.0F + 3.0F * breath, look), 27.0F * look, -30.0F * proud);
                p[HEAD][PITCH] = 25.0F * look - 9.0F * proud;
                p[HEAD][ROLL] = 6.0F * breath + 8.0F * sway;
                p[BODY][PITCH] = 5.0F * proud - 3.0F * look;
                p[BODY][YAW] = 17.0F * sway;
                p[BODY][Y] = 0.03F * proud * Math.abs((float) Math.sin((t - 44.0F) * 0.2));
                p[RIGHT_LEG][PITCH] = 14.0F * Math.max(0.0F, sway);
                p[LEFT_LEG][PITCH] = 14.0F * Math.max(0.0F, -sway);
            }
            default -> {
                // the hand held out before them, turned one way and the other; up into the light after it; and home to the heart under the other hand
                boolean right = gesture == Gesture.WEAR_RIGHT;
                int near = right ? RIGHT_ARM : LEFT_ARM;
                int far = right ? LEFT_ARM : RIGHT_ARM;
                float s = right ? 1.0F : -1.0F;
                float high = hump(t, 36.0F, 60.0F, 8.0F);
                float home = smooth((t - 62.0F) / 8.0F);
                float twist = (1.0F - home) * (float) Math.sin(t * 0.26);
                float sway = home * (float) Math.sin((t - 62.0F) * 0.22);
                arm(p, near, mix(-80.0F - 52.0F * high, -67.0F, home), s * mix(-5.0F, -29.0F, home), s * 14.0F * twist);
                arm(p, far, mix(12.0F, -67.0F, home), s * 29.0F * home, s * mix(-9.0F, 0.0F, home));
                p[HEAD][YAW] = s * 15.0F * (1.0F - home);
                p[HEAD][PITCH] = mix(17.0F - 41.0F * high, -4.0F, home);
                p[HEAD][ROLL] = s * 5.0F * twist + 9.0F * sway;
                p[BODY][YAW] = s * 8.0F * (1.0F - home) + 13.0F * sway;
                p[BODY][PITCH] = 4.0F * high;
                p[BODY][ROLL] = 4.0F * sway;
                p[BODY][Y] = 0.02F * high + 0.02F * home;
                p[RIGHT_LEG][PITCH] = 13.0F * Math.max(0.0F, sway);
                p[LEFT_LEG][PITCH] = 13.0F * Math.max(0.0F, -sway);
            }
        }
        for (int part = 0; part < 6; part++) {
            p[part][WEIGHT] = envelope(gesture, t);
        }
    }

    private static void bond(float[][] p, Gesture gesture, float t) {
        float in = smooth(Math.max(0.0F, Math.min(1.0F, Math.min(t / 6.0F, (gesture.ticks - t) / 8.0F))));
        float breath = (float) Math.sin(t * 0.21);
        float shake = (float) Math.sin(t * 1.55);
        switch (gesture) {
            case SHELTER -> {
                // close behind the other's back, the near hand on it, the far one at the chest; an eye past them, now on this side, now on that
                float side = (float) Math.sin(t * Math.PI * 2.0 / 118.0);
                float past = Math.signum(side) * smooth(Math.abs(side) * 1.9F);
                arm(p, RIGHT_ARM, -73.0F + 1.2F * breath, 6.0F + 4.0F * past, 0.0F);
                arm(p, LEFT_ARM, -55.0F + 0.8F * shake, 33.0F, 0.0F);
                p[BODY][ROLL] = 7.0F * past;
                p[BODY][YAW] = 5.0F * past;
                p[HEAD][ROLL] = 9.0F * past;
                p[HEAD][PITCH] = 3.0F;
                p[HEAD][YAW] = -9.0F * past;
                p[RIGHT_LEG][PITCH] = 5.0F;
                p[LEFT_LEG][PITCH] = -4.0F;
            }
            case FISTS -> {
                // upright and side on, the feet planted, both fists up before the chest, the leading one feeling forward; from one foot to the
                // other. (A body here has no waist: any lean tips all of it over from the hips, so somebody who stands never leans.)
                float step = (float) Math.sin(t * Math.PI * 2.0 / 24.0);
                float feint = hump(t % 97.0F, 60.0F, 74.0F, 4.0F);
                arm(p, LEFT_ARM, -74.0F - 3.0F * step - 16.0F * feint, 21.0F - 15.0F * feint, 0.0F);
                arm(p, RIGHT_ARM, -60.0F + 3.0F * step, -33.0F, 0.0F);
                p[BODY][YAW] = 16.0F - 10.0F * feint;
                p[BODY][Y] = -0.02F + 0.02F * Math.abs(step);
                p[HEAD][YAW] = -15.0F + 10.0F * feint;
                p[HEAD][PITCH] = 4.0F;
                p[RIGHT_LEG][PITCH] = 11.0F + 1.5F * step;
                p[LEFT_LEG][PITCH] = -9.0F + 1.5F * step;
                p[RIGHT_LEG][ROLL] = 5.0F;
                p[LEFT_LEG][ROLL] = -5.0F;
            }
            case SHIELD -> {
                // squared up to it, the feet wide and firm; the left arm out and a little back, across whoever is behind; the right hand up
                // against it, no nearer; now and then the arm behind feels whether they are still there
                float feels = hump(t % 83.0F, 48.0F, 70.0F, 7.0F);
                arm(p, RIGHT_ARM, -80.0F + 1.6F * breath, -4.0F, 0.0F);
                arm(p, LEFT_ARM, 10.0F + 16.0F * feels, 0.0F, -70.0F + 12.0F * feels - 1.5F * breath);
                p[BODY][YAW] = -9.0F;
                p[HEAD][YAW] = 8.0F - 28.0F * hump(t % 249.0F, 208.0F, 236.0F, 9.0F);
                p[HEAD][PITCH] = 5.0F;
                p[RIGHT_LEG][PITCH] = -10.0F;
                p[LEFT_LEG][PITCH] = 9.0F;
                p[RIGHT_LEG][ROLL] = 8.0F;
                p[LEFT_LEG][ROLL] = -8.0F;
                p[BODY][Y] = -0.025F;
            }
            default -> {
                // TEND: bent to it, one hand steadying, the other going round and round it; a last look up: better?
                float done = smooth((t - 52.0F) / 8.0F);
                float round = t * 0.42F;
                arm(p, LEFT_ARM, mix(-64.0F, -30.0F, done), mix(24.0F, 8.0F, done), 0.0F);
                arm(p, RIGHT_ARM, mix(-61.0F + 8.0F * (float) Math.sin(round), -52.0F, done), mix(-21.0F + 9.0F * (float) Math.cos(round), -14.0F, done), 0.0F);
                p[BODY][PITCH] = mix(-15.0F, -4.0F, done);
                p[HEAD][PITCH] = mix(17.0F, -9.0F, done);
                p[HEAD][ROLL] = 8.0F * done;
                p[RIGHT_LEG][PITCH] = 14.0F * (1.0F - done);
                p[LEFT_LEG][PITCH] = -4.0F * (1.0F - done);
            }
        }
        for (int part = 0; part < PARTS - 2; part++) {
            p[part][WEIGHT] = in;
        }
    }

    static float hump(float t, float from, float to, float ease) {
        return smooth(Math.max(0.0F, Math.min(1.0F, Math.min(t - from, to - t) / ease)));
    }

    /** One slow breath in and out (ticks): both poses are whole numbers of them long. */
    static final float BREATH = 100.0F;

    /** Sitting up, leaning back on both hands. */
    private static void lounge(float[][] p, float t) {
        float breath = (float) Math.sin(t * Math.PI * 2.0 / BREATH);
        float foot = (float) Math.sin(t * Math.PI * 2.0 / 35.0);
        p[BODY][PITCH] = 24.0F + 1.2F * breath;
        p[BODY][Y] = SIT;
        arm(p, RIGHT_ARM, 51.0F - 1.2F * breath, 0.0F, 15.0F);
        arm(p, LEFT_ARM, 51.0F - 1.2F * breath, 0.0F, -15.0F);
        p[HEAD][PITCH] = keyed(t, new float[] {0.0F, 230.0F, 560.0F}, new float[] {-20.0F, 6.0F, -20.0F}, 24.0F);
        p[HEAD][YAW] = keyed(t, new float[] {0.0F, 230.0F, 400.0F, 560.0F}, new float[] {0.0F, 28.0F, -26.0F, 0.0F}, 22.0F);
        p[RIGHT_LEG][PITCH] = -66.0F - 1.2F * breath;
        p[LEFT_LEG][PITCH] = -66.0F - 1.2F * breath;
        p[RIGHT_LEG][ROLL] = 4.0F + 2.0F * foot;
        p[LEFT_LEG][ROLL] = -4.0F - 2.0F * foot;
    }

    /** On the back, the right arm up under the head; now and then a knee drawn up a little, the head rolled from one cheek to the other. */
    private static void lying(float[][] p, float t) {
        float breath = (float) Math.sin(t * Math.PI * 2.0 / BREATH);
        float knee = keyed(t, new float[] {0.0F, 260.0F, 620.0F}, new float[] {0.0F, 1.0F, 0.0F}, 26.0F);
        p[BODY][PITCH] = 90.0F;
        p[BODY][Y] = LIE + 0.006F * breath;
        arm(p, RIGHT_ARM, -168.0F, 0.0F, -34.0F + 1.5F * breath);
        arm(p, LEFT_ARM, -4.0F + 1.5F * breath, 0.0F, -13.0F);
        p[HEAD][PITCH] = 23.0F; // (on the arm under it)
        p[HEAD][YAW] = keyed(t, new float[] {0.0F, 330.0F, 600.0F}, new float[] {12.0F, -22.0F, 14.0F}, 36.0F);
        p[RIGHT_LEG][PITCH] = -1.0F - 24.0F * knee;
        p[LEFT_LEG][PITCH] = -1.0F;
        p[RIGHT_LEG][ROLL] = 4.0F;
        p[LEFT_LEG][ROLL] = -5.0F;
    }

    /** HexGhoul's folded arms: both forearms across the chest. */
    static void folded(float[][] p) {
        arm(p, RIGHT_ARM, -60.0F, 17.0F, -49.0F);
        arm(p, LEFT_ARM, -60.0F, -17.0F, 49.0F);
    }

    /**
     * 2.4.3: a value held at each of {@code values} from its tick in {@code times} (in order) and eased to the next over {@code ease}
     * ticks before that one's tick: quick turns between still holds.
     */
    static float keyed(float t, float[] times, float[] values, float ease) {
        float v = values[0];
        for (int i = 1; i < times.length; i++) {
            float from = times[i] - ease;
            if (t <= from) {
                break;
            }
            v = values[i - 1] + (values[i] - values[i - 1]) * smooth((t - from) / ease);
        }
        return v;
    }

    static float smooth(float t) {
        float u = Math.max(0.0F, Math.min(1.0F, t));
        return u * u * (3.0F - 2.0F * u);
    }
}
