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
package com.hexhaki.piece.style;

import com.hexhaki.piece.style.Hit.Weight;
import java.util.ArrayList;
import java.util.List;

/**
 * 2.1.1: every fighting-style move (pure, tested in {@code StyleTests}): its style and slot, the animation the user plays
 * ({@code assets/hexhaki/player_animation/<animation>.json}, made by tools/style_anims.py and linted like every other), how long it
 * lasts, from which tick the next blow of the string may cut in, its cooldown, the style mastery it needs, its blows ({@link Hit}), how
 * it carries the user ({@link Motion}) and what else it does ({@link Effect}). Ticks are game ticks (20 a second). Sent by ordinal.
 *
 * <p>Choreography: every string blow is anticipated (a wind-up the animation shows before its hit tick), lands on its hit tick, and
 * recovers; the next blow may cut into the recovery ({@link #cancel}) so a string flows; the fourth is a finisher with a longer wind-up
 * and a heavier landing.
 */
public enum StyleMove {
    // --- Black Leg: kicks only, hands kept behind the back ---------------------------------------------------------------------
    BL_SNAP(FightingStyle.BLACK_LEG, Slot.M1_1, "Snap Kick", "A front kick snapped out from the knee.", 9, 6, 0, 0,
        Motion.lunge(2, 0.22), Effect.NONE, Hit.light(4, 3.3, 4.5F).throwing(0.35, 0.05)),
    BL_HOOK(FightingStyle.BLACK_LEG, Slot.M1_2, "Spinning Hook", "A full turn on the standing foot into a hooking heel.", 11, 8, 0, 0,
        Motion.lunge(1, 0.18), Effect.NONE, Hit.medium(6, 3.4, 5.0F).wide(70)),
    BL_SWEEP(FightingStyle.BLACK_LEG, Slot.M1_3, "Low Sweep", "Dropped low, the leg scythes their feet away.", 11, 8, 0, 0,
        Motion.NONE, Effect.NONE, Hit.medium(5, 3.2, 4.5F).wide(80).throwing(0.1, 0.35).stunning(16)),
    BL_MUTTON(FightingStyle.BLACK_LEG, Slot.M1_4, "Mutton Crush", "A hop and an axe kick brought down from overhead.", 16, 14, 0, 0,
        Motion.hop(2, 0.35, 0.42), Effect.QUAKE, Hit.finisher(10, 3.6, 8.0F).wide(60).throwing(0.9, 0.15)),
    BL_NECK(FightingStyle.BLACK_LEG, Slot.HEAVY, "Neck Shot", "A lunging roundhouse to the neck that launches them skyward.", 16, 16, 70, 0,
        Motion.lunge(3, 0.7), Effect.NONE, Hit.finisher(7, 3.8, 9.0F).wide(45).throwing(0.3, 1.0)),
    BL_FLAME(FightingStyle.BLACK_LEG, Slot.SPECIAL_A, "Flame Leg Whirlwind", "Spin on one leg until it burns, then three blazing sweeps "
        + "all round.", 22, 22, 180, 60, Motion.NONE, Effect.FIRE,
        Hit.medium(8, 3.6, 4.0F).wide(180).throwing(0.5, 0.15), Hit.medium(12, 3.6, 4.0F).wide(180).throwing(0.5, 0.15),
        Hit.heavy(16, 3.8, 5.0F).wide(180).throwing(0.8, 0.3)),
    BL_SKY(FightingStyle.BLACK_LEG, Slot.SPECIAL_B, "Sky Walk Drop", "Kick off the air itself, high, then drop a heel into the ground.", 26,
        26, 220, 200, Motion.leap(2, 15, 0.5, 1.05), Effect.QUAKE, Hit.finisher(19, 4.5, 12.0F).wide(180).throwing(1.0, 0.6)),
    // 2.8.4: the show's own (C, V, B in combat mode)
    BL_PARTY(FightingStyle.BLACK_LEG, Slot.EXTRA_C, "Party Table Kick Course", "Down onto your hands, the legs split and spun like a "
        + "propeller: everything round you kicked again and again.", 24, 24, 120, 20, Motion.NONE, Effect.NONE,
        Hit.medium(7, 3.4, 3.5F).wide(180).throwing(0.4, 0.15), Hit.medium(10, 3.4, 3.5F).wide(180).throwing(0.4, 0.15),
        Hit.medium(13, 3.4, 3.5F).wide(180).throwing(0.4, 0.15), Hit.medium(16, 3.4, 3.5F).wide(180).throwing(0.4, 0.15),
        Hit.heavy(18, 3.6, 5.0F).wide(180).throwing(0.9, 0.35)),
    BL_ANTI(FightingStyle.BLACK_LEG, Slot.EXTRA_V, "Anti-Manner Kick Course", "Dropped onto your hands under their guard, both legs driven "
        + "up into them: kicked into the sky.", 18, 18, 160, 100, Motion.lunge(2, 0.25), Effect.NONE,
        Hit.finisher(9, 3.2, 9.0F).wide(50).throwing(0.15, 1.35)),
    BL_HACHIS(FightingStyle.BLACK_LEG, Slot.EXTRA_B, "Diable Jambe: Premier Hachis", "The leg spun until it burns, then a storm of blazing "
        + "kicks into them, the last sending them flying.", 32, 32, 260, 250, Motion.NONE, Effect.FIRE, hachis()),


    // --- Six Powers: finger pistols, air blades, the vanishing step, the iron body ----------------------------------------------
    SP_FINGER_R(FightingStyle.SIX_POWERS, Slot.M1_1, "Finger Pistol", "A finger driven in like a bullet.", 8, 5, 0, 0,
        Motion.lunge(1, 0.15), Effect.NONE, Hit.light(3, 3.4, 4.5F).wide(30).stunning(8)),
    SP_FINGER_L(FightingStyle.SIX_POWERS, Slot.M1_2, "Finger Pistol", "The other hand, the other side.", 8, 5, 0, 0,
        Motion.lunge(1, 0.15), Effect.NONE, Hit.light(3, 3.4, 4.5F).wide(30).stunning(8)),
    SP_STORM(FightingStyle.SIX_POWERS, Slot.M1_3, "Storm Leg Slice", "A kick fast enough to cut the air in front of it.", 12, 9, 0, 0,
        Motion.NONE, Effect.NONE, Hit.medium(6, 5.0, 5.5F).wide(60)),
    SP_PALM(FightingStyle.SIX_POWERS, Slot.M1_4, "Iron Palm", "Both palms driven into the chest with the whole body behind them.", 14, 12,
        0, 0, Motion.lunge(5, 0.4), Effect.NONE, Hit.finisher(7, 3.5, 8.0F).throwing(1.3, 0.25)),
    SP_SHAVE(FightingStyle.SIX_POWERS, Slot.HEAVY, "Shave", "Kick the ground ten times in a blink: gone, and there, with a palm.", 10, 10,
        60, 0, Motion.dash(1, 4, 2.0), Effect.VANISH, Hit.medium(6, 3.0, 6.0F).wide(70).throwing(0.6, 0.15)),
    SP_BLADE(FightingStyle.SIX_POWERS, Slot.SPECIAL_A, "Storm Leg", "Held: a breakdance that grows the blade to come. Let go: one sweep of "
        + "the leg throws a crescent of cut air that cuts through what it meets.", 16, 16, 120, 60,
        Motion.NONE, Effect.NONE, Hit.line(7, 22.0, 1.2, 10.0F, Weight.HEAVY).throwing(0.6, 0.2)),
    SP_IRON(FightingStyle.SIX_POWERS, Slot.SPECIAL_B, "Iron Body", "Every muscle locked: blows barely land, and those who strike are thrown "
        + "back.", 40, 40, 240, 200, Motion.NONE, Effect.GUARD),
    SP_SPOTTED(FightingStyle.SIX_POWERS, Slot.EXTRA_C, "Spotted Finger Pistol", "A storm of finger pistols too quick to count, and a last "
        + "one driven in with the whole arm.", 28, 28, 160, 30, Motion.NONE, Effect.NONE, spotted()),
    SP_PAPER(FightingStyle.SIX_POWERS, Slot.EXTRA_V, "Paper Art", "The body goes as limp as paper: for two seconds every blow aimed at you "
        + "flutters past.", 40, 40, 200, 100, Motion.NONE, Effect.DODGE),
    SP_KING(FightingStyle.SIX_POWERS, Slot.EXTRA_B, "Six King Gun", "Both fists pressed against them and the whole body's force let go "
        + "at once: a shockwave through them.", 24, 24, 300, 250, Motion.lunge(8, 0.45), Effect.QUAKE,
        Hit.finisher(14, 3.2, 14.0F).wide(35).throwing(2.2, 0.35).stunning(40));

    // 3.5.7: Fishman Karate is gone from the game (the owner: "Remove FIshman karate from the game entirely"); Iron Fist has no moves
    // (the owner: "Remove all abilities from Iron Fist, we're making this shit anew")

    /** What else a move does besides its blows. */
    public enum Effect {
        NONE,
        /** The ground shakes where the blow lands (the original's quake). */
        QUAKE,
        /** Its blows set what they hit on fire. */
        FIRE,
        /** Unseen for the dash. */
        VANISH,
        /** Blows taken barely land; attackers are thrown back. */
        GUARD,
        /** Each body is hit once by the whole move, however many of its blows pass through it. */
        ONCE,
        /** 2.8.4: no blow: Moon Walk, a step off the air (its hop works in the air too; the fall forgotten). */
        AIR_STEP,
        /** 2.8.4: no blow: Paper Art, every blow aimed at the user while it holds flutters past (server/StyleServer.dodge). */
        DODGE
    }

    private final FightingStyle style;
    private final Slot slot;
    private final String display;
    private final String description;
    private final int duration;
    private final int cancel;
    private final int cooldown;
    private final int mastery;
    private final Motion motion;
    private final Effect effect;
    private final Hit[] hits;

    StyleMove(FightingStyle style, Slot slot, String display, String description, int duration, int cancel, int cooldown, int mastery,
              Motion motion, Effect effect, Hit... hits) {
        this.style = style;
        this.slot = slot;
        this.display = display;
        this.description = description;
        this.duration = duration;
        this.cancel = cancel;
        this.cooldown = cooldown;
        this.mastery = mastery;
        this.motion = motion;
        this.effect = effect;
        this.hits = hits;
    }

    /** Spotted Finger Pistol: eight finger pistols two ticks apart, hands alternating, and a last one driven in with the whole arm. */
    private static Hit[] spotted() {
        List<Hit> hits = new ArrayList<>();
        for (int tick = 4; tick <= 18; tick += 2) {
            hits.add(Hit.light(tick, 3.4, 1.7F).wide(35).throwing(0.05, 0.02).stunning(6));
        }
        hits.add(Hit.finisher(22, 3.6, 7.0F).wide(40).throwing(1.2, 0.25));
        return hits.toArray(new Hit[0]);
    }

    /** 2.8.4: Premier Hachis: eight blazing kicks two ticks apart once the leg is heated, a roundhouse to end it. */
    private static Hit[] hachis() {
        List<Hit> hits = new ArrayList<>();
        for (int tick = 9; tick <= 23; tick += 2) {
            hits.add(Hit.light(tick, 3.3, 1.8F).wide(45).throwing(0.08, 0.03).stunning(6));
        }
        hits.add(Hit.finisher(28, 3.6, 7.0F).wide(70).throwing(1.4, 0.3));
        return hits.toArray(new Hit[0]);
    }

    public FightingStyle style() {
        return this.style;
    }

    public Slot slot() {
        return this.slot;
    }

    public String display() {
        return this.display;
    }

    public String description() {
        return this.description;
    }

    public int duration() {
        return this.duration;
    }

    public int cancel() {
        return this.cancel;
    }

    public int cooldown() {
        return this.cooldown;
    }

    public int mastery() {
        return this.mastery;
    }

    public Motion motion() {
        return this.motion;
    }

    public Effect effect() {
        return this.effect;
    }

    public Hit[] hits() {
        return this.hits.clone();
    }

    /** The animation played for it: style_<style id>_<move name>. */
    public String animation() {
        return "style_" + this.style.id() + "_" + this.name().toLowerCase(java.util.Locale.ROOT).substring(3);
    }

    /** The move a style throws from a slot (null if none). */
    public static StyleMove of(FightingStyle style, Slot slot) {
        for (StyleMove move : values()) {
            if (move.style == style && move.slot == slot) {
                return move;
            }
        }
        return null;
    }

    public static StyleMove byOrdinal(int ordinal) {
        StyleMove[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
    }

    /** The string's next slot after {@code current} (M1_4 wraps to M1_1). */
    public static Slot nextInString(Slot current) {
        return switch (current) {
            case M1_1 -> Slot.M1_2;
            case M1_2 -> Slot.M1_3;
            case M1_3 -> Slot.M1_4;
            default -> Slot.M1_1;
        };
    }
}
