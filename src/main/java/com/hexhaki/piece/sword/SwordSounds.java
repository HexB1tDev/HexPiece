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
package com.hexhaki.piece.sword;

import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 2.2.9: when the Swordsman's sounds play (pure). 6.0.5: every blade's clip is HexPiece's own sound effect, created for the mod by
 * HexB1tDev ({@code assets/hexhaki/sounds/piece/blade}, tools/fight_sounds.py writes the events), deep and heavy since 6.8.3, never
 * bright or metallic: the draw and the hum after it, the guard against the scabbard, the sheathing, the light and heavy swings, the cut
 * landing, the clash and the clean cut's boom; the flying Haki slash rushes away as a blade of wind. The sound events are
 * {@code hexhaki:piece.sword.*} ({@code PieceSounds}).
 *
 * <p>Each animation has its beats, timed to what the blade does in it (BladePaths' noto beats, Yoru's hand-off on the back): the thumb
 * breaking the saya's seal, the blade sliding out, its hum as it clears the mouth; the chiburi flick, the slide home, the guard
 * knocking against the koiguchi; Yoru's slow, deep pull out of its ropes and the great sweep over the shoulder. The cuts swing on their
 * own windows (the light and the heavy swish, the clean cut's boom on the heavy ones), the Haki slash rushes the air.
 *
 * <p>Players and NPC swordsmen hear the same beats: each keeps a {@link Cursor} that plays every beat of what its sword is doing once,
 * on its tick ({@link #of(int, Katana)}: the animation's own beats and its cuts' swings, pitched for the blade).
 */
public final class SwordSounds {
    public static final String DRAW = "piece.sword.draw";
    public static final String DRAW_RING = "piece.sword.draw_ring";
    public static final String GUARD_CLICK = "piece.sword.guard_click";
    public static final String SHEATHE = "piece.sword.sheathe";
    public static final String SWING = "piece.sword.swing";
    public static final String SWING_HEAVY = "piece.sword.swing_heavy";
    public static final String SHING = "piece.sword.shing";
    public static final String CLASH = "piece.sword.clash";
    public static final String SLASH = "piece.sword.slash";
    /** 6.0.5: a blade's cut landing on a body. */
    public static final String CUT = "piece.sword.cut";
    /** Every sound event, in the order they are registered. */
    /** A heavy iron club's own sounds (Minecraft's, tools/vanilla_sounds.py MACE). */
    public static final String MACE_SWING = "piece.mace.swing";
    public static final String MACE_SWING_HEAVY = "piece.mace.swing_heavy";
    public static final String MACE_IRON = "piece.mace.iron";
    public static final String MACE_DRAW = "piece.mace.draw";
    public static final String MACE_SLAM = "piece.mace.slam";
    /** 6.8.5: Yakuza Kasen's cane: its seam clicking open and shut, the blade gliding out of the wood and back in (no steel ring). */
    public static final String CANE_CLICK = "piece.sword.cane_click";
    public static final String CANE_DRAW = "piece.sword.cane_draw";
    public static final String CANE_SHEATHE = "piece.sword.cane_sheathe";
    /** How much louder the cane's click plays than a guard's (a short wooden tock reads quieter than the click of a tsuba). */
    static final float CANE_CLICK_GAIN = 1.45F;
    public static final String[] ALL = {DRAW, DRAW_RING, GUARD_CLICK, SHEATHE, SWING, SWING_HEAVY, SHING, CLASH, SLASH, CUT, MACE_SWING,
        MACE_SWING_HEAVY, MACE_IRON, MACE_DRAW, MACE_SLAM, CANE_CLICK, CANE_DRAW, CANE_SHEATHE};

    /** 3.9.6: what {@code sound} is for {@code katana}: a mace's own for a blade's (no blade's boom, no saya). */
    public static String of(String sound, Katana katana) {
        if (katana == Katana.YAKUZA_KASEN) {
            // 6.8.5: the shikomizue is drawn from and sheathed in wood: its draw and sheathing sound of the cane, not of a saya
            return switch (sound) {
                case DRAW -> CANE_DRAW;
                case GUARD_CLICK -> CANE_CLICK;
                case SHEATHE -> CANE_SHEATHE;
                default -> sound;
            };
        }
        if (katana == null || katana.category() != Katana.Category.MACE) {
            return sound;
        }
        return switch (sound) {
            case SWING -> MACE_SWING;
            case SWING_HEAVY -> MACE_SWING_HEAVY;
            case SHING -> MACE_IRON;
            case DRAW, DRAW_RING, GUARD_CLICK, SHEATHE -> MACE_DRAW;
            case SLASH -> MACE_SLAM;
            default -> sound;
        };
    }

    /** One beat: {@code tick} ticks into the animation, {@code sound} at {@code volume} and {@code pitch}. */
    public record Beat(int tick, String sound, float volume, float pitch) {
    }

    private static final Beat[] NONE = new Beat[0];
    /** Yoru's own draw, sheathing and draw into the charge: their beats are pitched for the great sword already. */
    private static final java.util.Set<String> PITCHED = java.util.Set.of("sword_draw_yoru", "sword_sheathe_yoru", "sword_charge_draw_yoru");
    /** A beat missed by at most this many ticks (a tick skipped, the animation begun after this tick's sounds) is still played. */
    public static final int CATCH_UP = 2;

    /** A swish a slash, quick and light, no two alike. */
    private static final Beat[] FLURRY = new Beat[SwordRules.FLURRY_MOST / SwordRules.FLURRY_STEP];

    static {
        for (int k = 0; k < FLURRY.length; k++) {
            FLURRY[k] = new Beat(SwordRules.FLURRY_IN + 1 + SwordRules.FLURRY_STEP * k, SWING, 0.5F + 0.02F * k, 1.24F + 0.06F * (k * 3 % 4));
        }
    }

    private SwordSounds() {
    }

    /** The beats of animation {@code name} (SwordAnims.name(anim, katana)). */
    public static Beat[] of(String name) {
        if (name == null) {
            return NONE;
        }
        return switch (name) {
            // 2.3.2: the slow draw, 28 ticks: the hand on the hilt (5), the thumb pushes the guard (8), the blade slides out (11-20),
            // clears the mouth at 20
            case "sword_draw" -> new Beat[] {new Beat(8, GUARD_CLICK, 0.55F, 1.3F), new Beat(12, DRAW, 0.9F, 0.95F),
                new Beat(19, DRAW_RING, 0.95F, 1.0F)};
            // the sheathe, 24: the chiburi flick (4), laid to the mouth (10), slid home (12-21), the guard clicking home at 21
            case "sword_sheathe" -> new Beat[] {new Beat(3, SWING, 0.6F, 1.1F), new Beat(12, SHEATHE, 0.9F, 1.0F),
                new Beat(21, GUARD_CLICK, 0.9F, 1.0F)};
            // drawing straight up into the charge, and the iai from the saya
            case "sword_charge_draw" -> new Beat[] {new Beat(0, DRAW, 0.8F, 1.2F), new Beat(2, DRAW_RING, 0.95F, 1.05F)};
            // the quick draw: out of the saya and straight down the line, the dash rushing the air (3-6)
            case "sword_quick_draw", "sword_quick_draw_saber" -> new Beat[] {new Beat(0, DRAW, 0.7F, 1.35F), new Beat(2, SHING, 1.0F, 1.05F),
                new Beat(3, SWING_HEAVY, 0.9F, 1.1F)};
            // 4.8.8: the iai held: the thumb pushing the guard out of the saya (5), the blade still home; with the blade out, its edge
            // turned as it settles low (3, 5)
            case "sword_iai" -> new Beat[] {new Beat(5, GUARD_CLICK, 0.75F, 1.15F)};
            case "sword_iai_drawn" -> new Beat[] {new Beat(3, SWING, 0.45F, 0.8F), new Beat(5, SHING, 0.4F, 1.25F)};
            case "sword_quick_cut", "sword_quick_cut_saber" -> new Beat[] {new Beat(2, SWING, 0.9F, 1.0F),
                new Beat(3, SWING_HEAVY, 0.9F, 1.1F)};
            case "sword_flurry", "sword_flurry_saber" -> FLURRY;
            case "sword_flurry_end", "sword_flurry_end_saber" -> new Beat[] {new Beat(3, SWING_HEAVY, 0.95F, 1.1F), new Beat(3, SHING, 0.5F, 1.2F)};
            // the charged cut let go (1-3): the deep swish and the clean cut's boom through it (a Haki slash adds its rush as it flies)
            case "sword_release" -> new Beat[] {new Beat(1, SWING_HEAVY, 1.0F, 0.95F),
                new Beat(1, SHING, 0.8F, 0.95F)};
            // the draws from the saya into a cut (the blade clears the mouth at 1-2; the cut's own swing follows)
            case "sword_draw_cut", "sword_advancing_draw" -> new Beat[] {new Beat(0, DRAW, 0.75F, 1.3F)};
            case "sword_aerial_draw" -> new Beat[] {new Beat(0, DRAW, 0.7F, 1.4F)};
            // 2.3.2: Yoru off the back, 44 ticks: the hand closes on the hilt behind the head (11), the great sword pulled up out of its
            // ropes (15-21), swung out behind (24), over the head (31) and down in front (34)
            case "sword_draw_yoru" -> new Beat[] {new Beat(11, GUARD_CLICK, 0.5F, 0.7F), new Beat(15, DRAW, 1.0F, 0.62F),
                new Beat(24, SWING_HEAVY, 0.9F, 0.7F), new Beat(31, SHING, 0.85F, 0.68F), new Beat(34, SWING_HEAVY, 0.8F, 0.8F)};
            // and back, 36: swung up in front (4), over the head and behind (12), lowered into its ropes (22-28)
            case "sword_sheathe_yoru" -> new Beat[] {new Beat(4, SWING_HEAVY, 0.8F, 0.75F), new Beat(12, SWING_HEAVY, 0.7F, 0.7F),
                new Beat(22, SHEATHE, 0.95F, 0.6F), new Beat(28, GUARD_CLICK, 0.85F, 0.6F)};
            case "sword_charge_draw_yoru" -> new Beat[] {new Beat(2, GUARD_CLICK, 0.5F, 0.7F), new Beat(3, DRAW, 1.0F, 0.65F),
                new Beat(4, SWING_HEAVY, 0.85F, 0.75F)};
            default -> NONE;
        };
    }

    /**
     * The beats of what a sword is doing: {@link SwordAnims} {@code anim} with {@code katana}. The animation's own beats ({@link
     * #of(String)}); a move's cuts each swing at the start of their window (heavy: the deep swish and a quieter boom of the clean cut; a long
     * one, as the Wheel's circle and the Pivot's full turn, swings again halfway). Pitched for the blade ({@link #pitch}), except
     * Yoru's own animations on the back, pitched already. In order of their ticks.
     */
    public static Beat[] of(int anim, Katana katana) {
        String name = SwordAnims.name(anim, katana);
        List<Beat> beats = new ArrayList<>(Arrays.asList(of(name)));
        if (anim >= SwordAnims.MOVES) {
            SwordMove move = SwordMove.byOrdinal(anim - SwordAnims.MOVES);
            if (move != null) {
                for (SwordMove.Cut cut : move.cuts()) {
                    boolean heavy = cut.weight().ordinal() >= Hit.Weight.HEAVY.ordinal();
                    beats.add(new Beat(cut.from(), swing(heavy), heavy ? 0.95F : 0.85F, 1.0F));
                    if (heavy) {
                        beats.add(new Beat(cut.from(), SHING, 0.55F, 1.1F));
                    }
                    if (cut.to() - cut.from() >= 4) {
                        beats.add(new Beat(cut.from() + (cut.to() - cut.from() + 1) / 2, swing(heavy), 0.7F, 0.92F));
                    }
                }
            }
        }
        float pitch = name != null && PITCHED.contains(name) ? 1.0F : pitch(katana);
        Beat[] out = new Beat[beats.size()];
        for (int i = 0; i < out.length; i++) {
            Beat b = beats.get(i);
            String sound = of(b.sound(), katana);
            float volume = CANE_CLICK.equals(sound) ? Math.min(1.0F, b.volume() * CANE_CLICK_GAIN) : b.volume();
            out[i] = new Beat(b.tick(), sound, volume, b.pitch() * pitch);
        }
        Arrays.sort(out, Comparator.comparingInt(Beat::tick));
        return out;
    }

    /**
     * What one sword has played of what it is doing. {@link #advance} each tick with what it is doing now: every beat comes once, on
     * its tick (or up to {@link #CATCH_UP} late), a new animation (or the same one begun again) starts from its first beat, and a beat
     * long past (an animation first seen halfway through) is never played.
     */
    public static final class Cursor {
        private int anim = -1;
        private long start;
        private int heard = -1;

        /** The beats due now: {@code anim} began at {@code start} (game ticks), it is {@code now}. */
        public Beat[] advance(int anim, long start, long now, Katana katana) {
            if (anim != this.anim || start != this.start) {
                this.anim = anim;
                this.start = start;
                this.heard = -1;
            }
            long elapsed = now - start;
            if (elapsed < 0 || elapsed > Integer.MAX_VALUE || elapsed <= this.heard) {
                return NONE;
            }
            int t = (int) elapsed;
            List<Beat> due = new ArrayList<>();
            for (Beat beat : of(anim, katana)) {
                if (beat.tick() > this.heard && beat.tick() <= t && beat.tick() >= t - CATCH_UP) {
                    due.add(beat);
                }
            }
            this.heard = t;
            return due.toArray(NONE);
        }
    }

    /** The swing a cut of this weight makes (heavy: the deep swish). */
    public static String swing(boolean heavy) {
        return heavy ? SWING_HEAVY : SWING;
    }

    /**
     * How a blade pitches its swings: Yoru's great sword lower, Murakumogiri's long naginata a little lower, Gryphon's saber a little
     * higher, a katana as it is.
     */
    public static float pitch(Katana katana) {
        if (katana == null) {
            return 1.0F;
        }
        return switch (katana) {
            case YORU -> 0.78F;
            case MURAKUMOGIRI -> 0.86F;
            case GRYPHON -> 1.06F;
            default -> 1.0F;
        };
    }
}
