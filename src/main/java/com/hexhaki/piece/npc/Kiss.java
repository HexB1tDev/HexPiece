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
 * The kisses and the embrace of the talk's romance page, as scenes for two (pure): the partner's gesture ({@link KissTable}), the player's
 * clip, when the lips touch, and the camera that films them. The bodies stand {@link #FACE} blocks apart, facing one another
 * (server/RomanceActs brings the partner there, client/npc/KissFx keeps every screen's two together). A kiss on the lips is held for as
 * long as the player holds the sneak key; every other scene runs its own length.
 */
public enum Kiss {
    LIPS(Gesture.LIPS, "kiss_lips", 12, 600, 1.42, 2.5, 74.0, 12.0),
    CHEEK(Gesture.CHEEK, "kiss_cheek", 14, 26, 1.44, 2.45, 48.0, 14.0),
    BROW(Gesture.BROW, "kiss_brow", 16, 36, 1.44, 2.45, 72.0, 14.0),
    HAND(Gesture.HAND, "kiss_hand", 26, 43, 1.12, 2.95, 104.0, -18.0),
    DIP(Gesture.DIP, "kiss_dip", 30, 55, 1.1, 2.95, 82.0, 16.0),
    LIFT(Gesture.LIFT, "kiss_lift", 50, 67, 1.4, 3.35, 88.0, 10.0),
    HUG(Gesture.EMBRACE, "kiss_hug", 11, 56, 1.32, 2.6, 60.0, 44.0),
    /** Hand in hand ({@link NearGame}): the hands taken, held again after anything else, and what comes of it. */
    HANDS(Gesture.HANDS, "kiss_hands", 9, 1190, 1.34, 2.6, 74.0, 0.0),
    HOLD(Gesture.HOLD, "kiss_hold", 6, 1190, 1.34, 2.6, 74.0, 0.0),
    STROKE(Gesture.STROKE, "kiss_stroke", 14, 84, 1.42, 2.4, 124.0, -18.0),
    BOOP(Gesture.BOOP, "kiss_boop", 12, 46, 1.44, 2.35, 86.0, 8.0),
    SQUISH(Gesture.SQUISH, "kiss_squish", 13, 50, 1.44, 2.3, 68.0, 12.0),
    WHISPER(Gesture.WHISPER, "kiss_whisper", 17, 62, 1.44, 2.35, 108.0, 10.0),
    NOSES(Gesture.NOSES, "kiss_noses", 14, 64, 1.44, 2.3, 82.0, 14.0),
    BEHIND(Gesture.BEHIND, "kiss_behind", 26, 94, 1.3, 2.6, 132.0, -16.0),
    TWIRL(Gesture.TWIRL, "kiss_twirl", 56, 80, 1.2, 3.1, 84.0, 18.0),
    LETGO(Gesture.LETGO, "kiss_let", 8, 20, 1.34, 2.6, 74.0, 8.0),
    /** One nobody asked for (server/StolenKiss), turned down just before the lips meet: shoved off a step; slapped. Until then it is {@link #LIPS}. */
    SHOVED(Gesture.SHOVE, "kiss_shoved", 20, 30, 1.42, 2.5, 74.0, 12.0),
    SLAPPED(Gesture.SLAP, "kiss_slapped", 19, 30, 1.42, 2.5, 74.0, 12.0);

    /** How far apart they stand, and how long the partner takes over the last step to there (ticks). */
    public static final double FACE = KissTable.FACE;
    public static final int STEP = 5;
    /**
     * A kiss on the lips lasts this long at least (from its first tick). It is a tender one for its first {@link #TENDER} ticks; held on, it
     * grows ({@link #heat}): drawn closer, a hand in the hair; from {@link #AGAIN} on it is a wild one, round and round of {@link #ROUND}
     * ticks (tools/kiss_anims.py longer()): bent back, up again, the player bent back, lifted off the feet.
     */
    public static final int LEAST = 26;
    public static final int TENDER = 74;
    public static final int AGAIN = 134;
    public static final int ROUND = 100;
    /** When the heads change sides in a long kiss (ticks since the lips met): twice as it grows, then twice a round. */
    private static final double[] SIDES = {89.0, 115.0, 155.0, 183.0};
    /** The hands are taken by then; both ways of holding them come round again ({@link Gesture#HANDS} from here). */
    public static final int TAKEN = 14;
    /** How far round the camera goes after a slap (degrees), and how much more room the other side must have for one turned down to be filmed from there (blocks). */
    private static final double SWUNG = 7.0;
    public static final double SIDED = 0.9;
    private static final String PARTED = "kiss_lips_end";
    /** What a clip's name ends in that is posed against a woman's size (npc/Stature, tools/kiss_anims.py). */
    private static final String HER = "_her";
    /** How much lower the lips meet with a woman, the player bending down to her (blocks). */
    static final double LOWER = 0.07;
    /** The scenes' kinds on the wire (network/S2CUoFx: id the partner, user the player, ax the way the player faces, bx which kiss): on, parted, cut short. */
    public static final int FX = 1020;
    public static final int ON = FX;
    public static final int PART = FX + 1;
    public static final int OFF = FX + 2;
    /** Hand in hand, how it stands now (as ON has it, too: ay what has come of it, az how warm they are, by 1, bz their wish: {@link NearGame}). */
    public static final int NEWS = FX + 3;
    /** The camera's way out from the player's own and back to it (ticks). */
    public static final double SWEEP = 11.0;
    public static final double BACK = 9.0;

    public final Gesture gesture;
    private final String clip;
    /** The lips meet, and part (ticks). */
    public final int touch;
    public final int apart;
    /** What the camera looks at (blocks over the ground), how far off, where round them it begins (degrees from ahead) and how far it drifts. */
    final double height;
    final double off;
    final double round;
    final double drift;

    Kiss(Gesture gesture, String clip, int touch, int apart, double height, double off, double round, double drift) {
        this.gesture = gesture;
        this.clip = clip;
        this.touch = touch;
        this.apart = apart;
        this.height = height;
        this.off = off;
        this.round = round;
        this.drift = drift;
    }

    /** How wild a kiss is that has been held {@code held} ticks since the lips met: 0 a tender one, 1 as wild as it gets. */
    public static double heat(double held) {
        return smooth((held - 50.0) / 72.0);
    }

    /** Where in its rounds a kiss held so long is (ticks since the lips met, never past the first round's end). */
    private static double round(double held) {
        double from = AGAIN - LIPS.touch;
        return held <= from ? held : from + (held - from) % ROUND;
    }

    /** Which way their heads are tipped in it (1, -1, between the two as they change sides). */
    public static double tip(double held) {
        double t = round(held);
        int from = t < AGAIN - LIPS.touch ? 0 : 2;
        return 1.0 - 2.0 * smooth((t - SIDES[from] + 6.0) / 12.0) + 2.0 * smooth((t - SIDES[from + 1] + 6.0) / 12.0);
    }

    /** The player's clip for it, with a partner who is a woman or a man. */
    public String clip(boolean woman) {
        return woman ? this.clip + HER : this.clip;
    }

    /** The player's clip of the kiss on the lips let go. */
    public static String parted(boolean woman) {
        return woman ? PARTED + HER : PARTED;
    }

    /** As {@link #lips(double, double[])}, with a partner who is a woman or a man. */
    public void lips(double t, boolean woman, double[] out) {
        this.lips(t, out);
        if (this == LIPS && t > TENDER) {
            double[] far = new double[3];
            strays(t, woman, far);
            for (int i = 0; i < 3; i++) {
                out[i] += far[i];
            }
        }
        if (woman && (this == LIPS || this == CHEEK || this == BROW)) {
            out[1] -= LOWER;
        }
    }

    /** How long it lasts (ticks); the kiss on the lips until the player lets go. */
    public int ticks() {
        return this.gesture.ticks;
    }

    public static Kiss byOrdinal(int ordinal) {
        Kiss[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : LIPS;
    }

    /** Whether it is one of those hand in hand. */
    public boolean near() {
        return this.gesture.near();
    }

    /** Whether it goes on until something else comes of it. */
    public boolean holding() {
        return this == HANDS || this == HOLD;
    }

    /**
     * How they are hand in hand again after it: still so, after what ended that way; after one that let go of the hands (a kiss on the cheek, a
     * hug), they are taken again, and never there at once.
     */
    public Kiss back() {
        return this.near() ? HOLD : HANDS;
    }

    /** Whether it has hearts of its own. */
    public boolean hearts() {
        return !this.holding() && this != LETGO && !this.refused();
    }

    /** The side it is best seen from (1 the player's right, -1 the left): a slap comes from the partner's right hand. */
    public int sided() {
        return this == SLAPPED ? -1 : 1;
    }

    /** Whether it is one turned down. */
    public boolean refused() {
        return this == SHOVED || this == SLAPPED;
    }

    /** Whether they kiss {@code t} ticks in (their eyes shut, hearts between them). */
    public boolean touching(double t) {
        return t >= this.touch && t < this.apart;
    }

    /** Whether the eyes of the partner in {@code gesture} are shut {@code age} ticks into it. */
    public static boolean shut(Gesture gesture, double age) {
        return switch (gesture) {
            case LIPS -> age > LIPS.touch - 3;
            case PARTED -> age < 24.0;
            case EMBRACE -> age > HUG.touch && age < HUG.apart;
            case BOOP -> age > 11.0 && age < 19.0;
            case SQUISH -> age > 12.0 && age < 20.0 || age > 40.0 && age < 50.0;
            case WHISPER -> age > 33.0 && age < 60.0;
            case TWIRL -> age > 57.0 && age < 80.0;
            case LETGO -> age > 5.0 && age < 18.0;
            case SUN -> age > 44.0 && age < gesture.ticks - 40; // dozing in the sun
            case WAIT_UP -> GesturePose.dozes(age);
            case CHEEK, BROW, DIP, LIFT, STROKE, NOSES, BEHIND -> {
                for (Kiss kiss : values()) {
                    if (kiss.gesture == gesture) {
                        yield age > kiss.touch - 3 && age < kiss.apart;
                    }
                }
                yield false;
            }
            default -> false;
        };
    }

    /** Where the lips meet, in the player's frame (blocks: right, up, ahead): the hearts' place (tools/kiss_anims.py's poses have it). */
    public void lips(double t, double[] out) {
        switch (this) {
            case CHEEK -> set(out, 0.32, 1.51, 0.05);
            case HAND -> set(out, 0.0, 1.1, 0.47);
            case DIP -> set(out, 0.0, 1.2, 0.6);
            case LIFT -> set(out, 0.0, 1.65, 0.05);
            default -> set(out, 0.0, 1.53, 0.3);
        }
    }

    /** How far a long kiss has taken the lips from where they met (blocks: right, up, ahead). */
    private static void strays(double t, boolean woman, double[] out) {
        float[][] rows = woman ? KissTable.MOUTHS_HER : KissTable.MOUTHS;
        double at = t <= AGAIN + ROUND ? t : AGAIN + (t - AGAIN) % ROUND;
        int first = 0;
        while (rows[first][0] < TENDER) {
            first++;
        }
        int i = first + 1;
        while (i < rows.length - 1 && at > rows[i][0]) {
            i++;
        }
        float k = GesturePose.eased((int) rows[i][1], (float) Math.max(0.0, Math.min(1.0, (at - rows[i - 1][0]) / (rows[i][0] - rows[i - 1][0]))));
        for (int c = 0; c < 3; c++) {
            out[c] = rows[i - 1][2 + c] + (rows[i][2 + c] - rows[i - 1][2 + c]) * k - rows[first][2 + c];
        }
    }

    private static void set(double[] out, double x, double y, double z) {
        out[0] = x;
        out[1] = y;
        out[2] = z;
    }

    /** How far the camera is out (0 the player's own, 1 the scene's) {@code t} ticks in, with {@code left} to go. */
    public static double out(double t, double left) {
        return Math.min(smooth(t / SWEEP), smooth(left / BACK));
    }

    /**
     * The camera {@code t} ticks in, in the player's frame (blocks: right, up, ahead): its place into {@code cam}, what it looks at into
     * {@code aim}; {@code side} 1 from the player's right, -1 from the left (whichever has the room).
     */
    public void camera(double t, int side, double[] cam, double[] aim) {
        this.camera(t, 1.0E9, side, cam, aim);
    }

    /** ... of a kiss on the lips let go at {@code let}: what its heat brought is gone again soon after. */
    public void camera(double t, double let, int side, double[] cam, double[] aim) {
        double long_ = this == LIPS ? 200.0 : this.gesture.ticks;
        double turn = Math.toRadians(this.holding() ? this.round + 9.0 * Math.sin(t * 0.017) : this.round + this.drift * Math.min(1.0, t / long_));
        double near = this.off - 0.3 * smooth((t - this.touch) / 40.0);
        aim[0] = 0.0;
        aim[1] = this.height;
        aim[2] = FACE * 0.5 + (this == TWIRL ? 0.12 * smooth(t / 14.0) * smooth((58.0 - t) / 14.0) : this == DIP ? 0.25 * smooth((t - 14.0) / 10.0) * smooth((68.0 - t) / 10.0) : this == HAND ? 0.2 : 0.0);
        if (this == LIPS && t > this.touch) {
            // held on, it draws nearer and goes with them, slowly about them
            double held = Math.min(t, let);
            double left = 1.0 - smooth((t - let) / 16.0);
            double heat = heat(held - this.touch) * left;
            near -= 0.32 * heat;
            turn += Math.toRadians(16.0) * heat * Math.sin((held - TENDER) * 0.021);
            if (held > TENDER) {
                double[] far = new double[3];
                strays(held, false, far);
                aim[1] += 0.6 * left * far[1];
                aim[2] += 0.6 * left * far[2];
            }
        }
        double jolt = 0.0;
        if (this.refused()) {
            // the blow: out of the closeness at once, with a start that dies away in half a second
            double since = t - this.touch;
            if (this == SLAPPED) {
                turn += Math.toRadians(SWUNG) * smooth((since - 7.0) / 16.0); // (round to the sore cheek)
            }
            near += 0.62 * smooth(since / 9.0) - 0.12 * smooth((since - 20.0) / 30.0);
            jolt = since <= 0.0 ? 0.0 : (this == SLAPPED ? 0.085 : 0.05) * Math.exp(-since / 3.2) * Math.sin(since * 1.9);
        }
        cam[0] = side * Math.sin(turn) * near;
        cam[1] = aim[1] + 0.16 + (this == LIFT ? 0.1 : 0.0);
        cam[2] = aim[2] - Math.cos(turn) * near;
        cam[1] += jolt;
        aim[1] += jolt * 0.6;
    }

    static double smooth(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return u * u * (3.0 - 2.0 * u);
    }
}
