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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.fleet.DecorCues.Cue;
import com.hexhaki.piece.npc.Kiss;
import java.util.ArrayList;
import java.util.List;

/**
 * What love sounds like, soft, each on the tick it happens at: lips that meet and part, arms that close, a hand through somebody's hair, a
 * nose booped; the little tunes a moment ends in; a lullaby hummed in bed; a baby's voice. Every sound is one of the mod's own events
 * ({@code hexhaki:piece.love.*}: the lips, the laughs and the babies tools/love_sounds.py, the rest tools/vanilla_sounds.py LOVE), so that what it plays can change without a scene being touched. Pure.
 */
public final class LoveSounds {
    /** Lips that meet, and part. */
    public static final String LIPS = "piece.love.lips";
    public static final String SMACK = "piece.love.smack";
    public static final String HUG = "piece.love.hug";
    public static final String PAT = "piece.love.pat";
    public static final String STROKE = "piece.love.stroke";
    public static final String HANDS = "piece.love.hands";
    public static final String BOOP = "piece.love.boop";
    public static final String SQUISH = "piece.love.squish";
    public static final String WHISPER = "piece.love.whisper";
    /** A woman's laugh, and a man's: whoever's it is, the cues ask for GIGGLE ({@link #voiced}). */
    public static final String GIGGLE = "piece.love.giggle";
    public static final String CHUCKLE = "piece.love.chuckle";
    public static final String SPIN = "piece.love.spin";
    public static final String HEARTBEAT = "piece.love.heartbeat";
    public static final String COVERS = "piece.love.covers";
    /** One note of a tune, and of what is hummed. */
    public static final String NOTE = "piece.love.note";
    public static final String HUM = "piece.love.hum";
    /** A kiss turned down: both palms to the chest, and a slap. */
    public static final String SHOVE = "piece.love.shove";
    public static final String SLAP = "piece.love.slap";
    /** A baby's, a toddler's. */
    public static final String COO = "piece.baby.coo";
    public static final String LAUGH = "piece.baby.giggle";
    public static final String[] ALL = {LIPS, SMACK, HUG, PAT, STROKE, HANDS, BOOP, SQUISH, WHISPER, GIGGLE, CHUCKLE, SPIN, HEARTBEAT, COVERS, NOTE, HUM, SHOVE, SLAP, COO, LAUGH};

    /** What a man's own voice is lower by. */
    private static final float HIS = 0.78F;
    /** From one heartbeat to the next in a long kiss, and from one touch of the lips to the next (ticks). */
    private static final int BEAT = 23;
    private static final int AGAIN = 38;
    /** One note of the lullaby (ticks). */
    private static final int BAR = 10;

    /** A lullaby in three, in half tones from the lowest (-1: the one before is held): its own, no tune of anybody's. */
    private static final int[] LULLABY = {0, 4, 7, 9, 7, -1, 4, 7, 4, 2, -1, -1, 0, 4, 7, 12, 9, 7, 4, 2, 4, 0, -1, -1, 9, 7, 4, 2, 4, 0};

    /** The little tunes: somebody is warmed; given what they wished for; wishes; is let down; a heart is full; every heart is; a gift. */
    public enum Tune {
        WARM(new int[] {4, 9}, 4, 0.30F),
        GRANTED(new int[] {0, 4, 7}, 3, 0.36F),
        WISH(new int[] {2, 7}, 4, 0.26F),
        POUT(new int[] {3, -2}, 5, 0.24F),
        HEART(new int[] {4, 7, 12}, 3, 0.38F),
        FULL(new int[] {-5, 0, 4, 7, 12, 7, 12}, 3, 0.42F),
        GIFT(new int[] {7, 4, 7, 12}, 3, 0.40F),
        STERN(new int[] {-5, -6}, 4, 0.26F);

        final int[] notes;
        final int step;
        final float loud;

        Tune(int[] notes, int step, float loud) {
            this.notes = notes;
            this.step = step;
            this.loud = loud;
        }

        /** Its notes, each on its tick. */
        public List<Cue> cues() {
            List<Cue> out = new ArrayList<>();
            for (int i = 0; i < this.notes.length; i++) {
                out.add(new Cue(i * this.step, NOTE, this.loud, pitch(this.notes[i])));
            }
            return out;
        }
    }

    private LoveSounds() {
    }

    /** How a sound is pitched {@code halves} half tones up. */
    static float pitch(int halves) {
        return (float) Math.pow(2.0, halves / 12.0);
    }

    /** What a word said in {@code mood} rings of; null: nothing. */
    public static Tune mood(com.hexhaki.piece.npc.Dialogue.Mood mood) {
        return switch (mood) {
            case GLAD, AMUSED, PROUD -> Tune.GRANTED;
            case TENDER, SHY -> Tune.WARM;
            case THINKING, WORRIED -> Tune.WISH;
            case SAD, HURT, AFRAID -> Tune.POUT;
            case ANGRY -> Tune.STERN;
            default -> null;
        };
    }

    /** {@code cue} in a woman's voice, or a man's. */
    public static Cue voiced(Cue cue, boolean woman) {
        if (!woman && cue.sound().equals(GIGGLE)) {
            return new Cue(cue.tick(), CHUCKLE, cue.loud(), cue.pitch());
        }
        return woman || !(cue.sound().equals(WHISPER) || cue.sound().equals(HUM)) ? cue
            : new Cue(cue.tick(), cue.sound(), cue.loud(), cue.pitch() * HIS);
    }

    // ------------------------------------------------------------------------------------------------------ standing

    /** Every sound of {@code kiss}, by its age; one that is held goes on ({@link #again(Kiss, int)}). */
    public static List<Cue> of(Kiss kiss) {
        List<Cue> out = new ArrayList<>();
        switch (kiss) {
            case LIPS -> out.add(new Cue(kiss.touch, LIPS, 0.45F, 1.0F));
            case CHEEK, BROW, HAND -> {
                out.add(new Cue(kiss.touch, LIPS, 0.3F, 1.15F));
                out.add(new Cue(kiss.apart, SMACK, 0.45F, kiss == Kiss.HAND ? 1.0F : 1.1F));
            }
            case DIP -> {
                out.add(new Cue(8, SPIN, 0.4F, 0.9F));
                out.add(new Cue(kiss.touch, LIPS, 0.45F, 0.95F));
                out.add(new Cue(kiss.apart, SMACK, 0.5F, 0.95F));
            }
            case LIFT -> {
                out.add(new Cue(6, HUG, 0.4F, 1.0F));
                out.add(new Cue(14, SPIN, 0.45F, 1.0F));
                out.add(new Cue(26, GIGGLE, 0.35F, 1.1F));
                out.add(new Cue(kiss.touch, LIPS, 0.45F, 1.0F));
                out.add(new Cue(kiss.apart, SMACK, 0.5F, 1.0F));
            }
            case HUG -> {
                out.add(new Cue(kiss.touch, HUG, 0.5F, 0.95F));
                for (int t = kiss.touch + 14; t < kiss.apart - 8; t += 9) {
                    out.add(new Cue(t, PAT, 0.3F, 1.0F));
                }
            }
            case HANDS -> out.add(new Cue(kiss.touch, HANDS, 0.4F, 1.0F));
            case STROKE -> {
                for (int t = kiss.touch; t < kiss.apart - 6; t += 22) {
                    out.add(new Cue(t, STROKE, 0.35F, 1.0F + t % 3 * 0.05F));
                }
            }
            case BOOP -> {
                out.add(new Cue(kiss.touch, BOOP, 0.55F, 1.2F));
                out.add(new Cue(kiss.touch + 12, GIGGLE, 0.35F, 1.15F));
            }
            case SQUISH -> {
                out.add(new Cue(kiss.touch, SQUISH, 0.35F, 1.3F));
                out.add(new Cue(kiss.touch + 12, SQUISH, 0.3F, 1.5F));
                out.add(new Cue(kiss.touch + 24, GIGGLE, 0.35F, 1.1F));
            }
            case WHISPER -> {
                whispers(out, kiss.touch, kiss.apart - 14);
                out.add(new Cue(kiss.apart - 8, GIGGLE, 0.35F, 1.1F));
            }
            case NOSES -> {
                out.add(new Cue(kiss.touch, BOOP, 0.35F, 1.0F));
                out.add(new Cue(kiss.touch + 24, GIGGLE, 0.3F, 1.1F));
            }
            case BEHIND -> {
                out.add(new Cue(kiss.touch, HUG, 0.5F, 0.95F));
                out.add(new Cue(kiss.touch + 26, HEARTBEAT, 0.3F, 1.0F));
                out.add(new Cue(kiss.touch + 26 + BEAT, HEARTBEAT, 0.3F, 1.0F));
            }
            case TWIRL -> {
                out.add(new Cue(8, SPIN, 0.45F, 1.05F));
                out.add(new Cue(30, SPIN, 0.45F, 1.15F));
                out.add(new Cue(kiss.touch, HUG, 0.45F, 1.0F));
                out.add(new Cue(kiss.touch + 8, GIGGLE, 0.35F, 1.1F));
            }
            case SHOVED -> {
                out.add(new Cue(8, PAT, 0.3F, 1.1F));
                out.add(new Cue(kiss.touch - 1, SHOVE, 0.6F, 1.0F));
                out.add(new Cue(kiss.touch + 2, HUG, 0.4F, 0.8F));
            }
            case SLAPPED -> {
                out.add(new Cue(8, PAT, 0.3F, 1.1F));
                out.add(new Cue(kiss.touch - 3, SPIN, 0.45F, 1.35F));
                out.add(new Cue(kiss.touch, SLAP, 0.9F, 1.0F));
            }
            default -> {
            }
        }
        return out;
    }

    /** What goes on in a kiss that is held, {@code age} ticks in: lips, and before long a heart; null: nothing now. */
    public static Cue again(Kiss kiss, int age) {
        return kiss == Kiss.LIPS ? held(age - kiss.touch, true) : null;
    }

    /** ... of any other kiss that goes on as long as it is held (in bed, at a ship's decoration), {@code t} ticks after the lips met. */
    public static Cue held(int t) {
        return held(t, false);
    }

    /** What is heard {@code t} ticks after the lips met; {@code stand}: the two are on their feet, and off them ({@link Kiss#AGAIN}). */
    private static Cue held(int t, boolean stand) {
        return t < 0 || t >= GOES ? null : (stand ? STANDING : LYING)[t];
    }

    /** How long a held kiss is told for (ticks). */
    private static final int GOES = 1200;
    private static final Cue[] STANDING = grows(true);
    private static final Cue[] LYING = grows(false);

    /**
     * A kiss held on and on: tender, a touch of the lips now and then and before long a heart; then, as it grows ({@link Kiss#heat}), the
     * heart quicker, and the lips parting and meeting again as the heads change sides ({@link Kiss#tip}).
     */
    private static Cue[] grows(boolean stand) {
        Cue[] out = new Cue[GOES];
        for (int t = AGAIN; t < 84; t += AGAIN) {
            out[t] = new Cue(t, LIPS, 0.28F, 0.95F);
        }
        int round = 0;
        for (int t = 84; t < GOES - 60; round++) {
            // (the lips part, and meet again on the other side)
            int first = t;
            for (int side = 0; side < 2; side++) {
                int from = t + (side == 0 ? 0 : round == 0 ? 26 : 28);
                out[from] = new Cue(from, SMACK, 0.24F, 1.0F + 0.05F * side);
                out[from + 11] = new Cue(from + 11, LIPS, 0.42F, 0.94F + 0.08F * side);
            }
            if (stand && round > 0) {
                out[first - 24] = new Cue(first - 24, HUG, 0.36F, 0.95F); // bent back
                out[first + 50] = new Cue(first + 50, SPIN, 0.34F, 1.05F); // off the feet
                out[first + 56] = new Cue(first + 56, GIGGLE, 0.28F, 1.1F);
            }
            t = round == 0 ? 150 : t + Kiss.ROUND;
        }
        for (double t = 2.0 * BEAT + BEAT; t < GOES; t += BEAT - 11.0 * Kiss.heat(t)) {
            int at = (int) Math.round(t);
            boolean free = true;
            for (int i = Math.max(0, at - 3); i <= Math.min(GOES - 1, at + 3); i++) {
                free &= out[i] == null;
            }
            if (free && at < GOES) {
                out[at] = new Cue(at, HEARTBEAT, 0.32F, (float) (1.0 + 0.18 * Kiss.heat(at)));
            }
        }
        return out;
    }

    /** The lips part again after a kiss that was held. */
    public static Cue parted() {
        return new Cue(3, SMACK, 0.5F, 1.0F);
    }

    private static void whispers(List<Cue> out, int from, int to) {
        for (int t = from; t < to; t += 9) {
            out.add(new Cue(t, WHISPER, 0.22F, 1.3F + t % 4 * 0.07F));
        }
    }

    // ------------------------------------------------------------------------------------------------------ in the arms

    /**
     * What is heard of somebody carried, {@code age} ticks in the arms, {@code gone} on their way down (negative: held), {@code kiss} into a
     * kiss or, a {@code little} one, a rock (negative: none); null: nothing now.
     */
    public static Cue carried(boolean little, int age, int gone, int kiss) {
        if (gone >= 0) {
            return gone == 4 ? new Cue(gone, PAT, 0.35F, 1.0F) : null;
        }
        if (age == 3) {
            return new Cue(age, HUG, 0.45F, little ? 1.3F : 1.0F);
        }
        if (little) {
            return kiss == 9 ? new Cue(kiss, SMACK, 0.4F, 1.2F) : kiss == 20 ? new Cue(kiss, LAUGH, 0.5F, 1.0F) : null;
        }
        return age == 14 ? new Cue(age, GIGGLE, 0.35F, 1.1F) : kiss == 13 ? new Cue(kiss, LIPS, 0.45F, 1.0F) : kiss == CarryScene.KISS - 11 ? new Cue(kiss, SMACK, 0.5F, 1.0F) : null;
    }

    // ------------------------------------------------------------------------------------------------------ in bed

    /** What is heard {@code age} ticks into {@code act} in bed, held so long; null: nothing now. */
    public static Cue abed(CosyScene.Act act, int age) {
        switch (act) {
            case HAIR -> {
                int t = age % (int) CosyScene.STROKE;
                return t == 7 ? new Cue(age, STROKE, 0.3F, 1.0F) : t == 17 ? new Cue(age, STROKE, 0.22F, 0.9F) : null;
            }
            case SQUEEZE -> {
                return age == 5 ? new Cue(age, HUG, 0.45F, 0.95F) : age > 40 && age % BEAT == 0 ? new Cue(age, HEARTBEAT, 0.3F, 1.0F) : null;
            }
            case HANDS -> {
                return age == 12 ? new Cue(age, HANDS, 0.35F, 1.0F) : null;
            }
            case KISS -> {
                return age == 16 ? new Cue(age, LIPS, 0.4F, 1.0F) : age > 16 ? held(age - 16) : null;
            }
            case TICKLE -> {
                return age % 26 == 9 ? new Cue(age, GIGGLE, 0.4F, 1.1F + age % 4 * 0.05F) : age % 5 == 3 ? new Cue(age, STROKE, 0.16F, 1.4F) : null;
            }
            case NOSE -> {
                return age == 20 ? new Cue(age, BOOP, 0.35F, 1.0F) : age == 46 ? new Cue(age, GIGGLE, 0.28F, 1.1F) : null;
            }
            case WHISPER -> {
                return age >= 14 && age < 62 && age % 9 == 5 ? new Cue(age, WHISPER, 0.22F, 1.3F + age % 4 * 0.07F) : null;
            }
            case HUM -> {
                int note = age / BAR - 1;
                return age % BAR == 0 && note >= 0 && note < LULLABY.length && LULLABY[note] >= 0 ? new Cue(age, HUM, 0.24F, pitch(LULLABY[note] - 5)) : null;
            }
            case NUZZLE -> {
                return age == 8 ? new Cue(age, HUG, 0.32F, 1.1F) : null;
            }
            default -> {
                return null;
            }
        }
    }

    /** What is heard as {@code act}, {@code age} ticks old, is let go; null: nothing. */
    public static Cue let(CosyScene.Act act, int age) {
        return act == CosyScene.Act.KISS && age >= 16 ? new Cue(age, SMACK, 0.45F, 1.0F) : null;
    }
}
