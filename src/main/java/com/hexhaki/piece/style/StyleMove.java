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
    // 6.0.1: the moves of the show, each named for the cut of meat it strikes. The string follows the kick course (Collier, Epaule,
    // Cotelette, Selle, Poitrine, Gigot, Mouton Shot): the chest, the shoulder, the ribs and the back from a one-handed handstand, then
    // the spinning Mouton Shot into the face.
    BL_POITRINE(FightingStyle.BLACK_LEG, Slot.M1_1, "Poitrine", "The knee drawn up and the sole stabbed straight into the chest.", 9, 6, 0,
        0, Motion.lunge(2, 0.25), Effect.NONE, Hit.light(4, 3.3, 4.5F).wide(40).throwing(0.4, 0.05)),
    BL_EPAULE(FightingStyle.BLACK_LEG, Slot.M1_2, "Épaule", "The leg swung high over the shoulder and chopped down onto it.", 11, 8, 0, 0,
        Motion.lunge(3, 0.2), Effect.NONE, Hit.medium(6, 3.4, 5.0F).wide(60).throwing(0.2, 0.0).stunning(8)),
    BL_COTELETTE(FightingStyle.BLACK_LEG, Slot.M1_3, "Côtelette and Selle", "Upside down on one hand, the leg whipped into the ribs, then the "
        + "spin turned back and the leg driven into the small of the back.", 16, 13, 0, 0, Motion.NONE, Effect.NONE,
        Hit.medium(7, 3.5, 4.0F).wide(110).throwing(0.25, 0.08), Hit.medium(11, 3.5, 4.5F).wide(110).throwing(0.5, 0.12)),
    BL_MOUTON(FightingStyle.BLACK_LEG, Slot.M1_4, "Mouton Shot", "A spin that turns the back to them, then the whole body's strength driven "
        + "through one leg into the face.", 16, 14, 0, 0, Motion.hop(3, 0.3, 0.22), Effect.NONE,
        Hit.finisher(9, 3.7, 8.0F).wide(50).throwing(1.35, 0.3)),
    BL_COLLIER(FightingStyle.BLACK_LEG, Slot.HEAVY, "Collier Shoot", "A jump, and a roundhouse whipped into the neck that sends them skyward.",
        18, 18, 70, 0, Motion.hop(3, 0.35, 0.32), Effect.NONE, Hit.finisher(8, 3.8, 9.0F).wide(50).throwing(0.3, 1.0)),
    BL_GIGOT(FightingStyle.BLACK_LEG, Slot.SPECIAL_A, "Gigot", "A running sweep at the kneecaps: the legs kicked out from under them and the "
        + "body slammed down.", 16, 16, 160, 60, Motion.dash(2, 6, 0.55), Effect.NONE,
        Hit.heavy(9, 3.4, 7.0F).wide(90).throwing(0.45, 0.5).stunning(26)),
    BL_CONCASSE(FightingStyle.BLACK_LEG, Slot.SPECIAL_B, "Concassé", "A leap high into the air, flipping over and over to gather speed, then the "
        + "heel brought down on their head.", 28, 28, 220, 200, Motion.leap(3, 18, 0.45, 0.85), Effect.QUAKE,
        Hit.finisher(20, 4.5, 12.0F).wide(180).throwing(0.7, 0.2).stunning(30)),
    BL_PARTY(FightingStyle.BLACK_LEG, Slot.EXTRA_C, "Party Table Kick Course", "A dive onto the hands, the legs split and spun like a "
        + "propeller: everything round kicked again and again.", 28, 28, 120, 20, Motion.hop(2, 0.22, 0.1), Effect.NONE,
        Hit.medium(9, 3.4, 3.5F).wide(180).throwing(0.4, 0.15), Hit.medium(12, 3.4, 3.5F).wide(180).throwing(0.4, 0.15),
        Hit.medium(15, 3.4, 3.5F).wide(180).throwing(0.4, 0.15), Hit.medium(18, 3.4, 3.5F).wide(180).throwing(0.4, 0.15),
        Hit.heavy(21, 3.6, 5.0F).wide(180).throwing(0.9, 0.35)),
    BL_ANTI(FightingStyle.BLACK_LEG, Slot.EXTRA_V, "Anti-Manner Kick Course", "The power gathered low, then one leg swung a full 180 degrees "
        + "straight up through them: kicked into the sky.", 20, 20, 160, 100, Motion.lunge(3, 0.25), Effect.NONE,
        Hit.finisher(9, 3.3, 9.0F).wide(50).throwing(0.15, 1.45)),
    BL_HACHIS(FightingStyle.BLACK_LEG, Slot.EXTRA_B, "Diable Jambe: Premier Hachis", "Spun on one foot until the leg burns, a running jump, "
        + "then a storm of blazing kicks with both legs into the stomach, the last sending them flying.", 28, 28, 260, 250,
        Motion.hop(10, 0.45, 0.36), Effect.FIRE, hachis()),


    // --- Six Powers: finger pistols, air blades, the vanishing step, the iron body ----------------------------------------------
    // 6.0.2: the techniques of the show. The string: Finger Pistol (Shigan) right and left, the other hand kept behind the back as the
    // government's agents fight; a close Storm Leg (Rankyaku); Flying Finger Pistol: Plectrum (Tobu Shigan: Bachi), bullets of air
    // strummed off the fingers. The heavy blow: Shave (Soru) into a Finger Pistol. The rest: Storm Leg charged on one hand, Iron Body
    // (Tekkai), Spotted Finger Pistol (Shigan: Madara), Paper Art (Kami-e) and the Six King Gun (Rokuogan); Moon Walk (Geppo) is passive.
    SP_FINGER_R(FightingStyle.SIX_POWERS, Slot.M1_1, "Finger Pistol", "A finger driven into them like a bullet and pulled out as fast.", 8,
        5, 0, 0, Motion.lunge(1, 0.15), Effect.NONE, Hit.light(3, 3.4, 4.5F).wide(30).stunning(8)),
    SP_FINGER_L(FightingStyle.SIX_POWERS, Slot.M1_2, "Finger Pistol", "The left hand's, the right taken behind the back.", 8, 5, 0, 0,
        Motion.lunge(1, 0.15), Effect.NONE, Hit.light(3, 3.4, 4.5F).wide(30).stunning(8)),
    SP_STORM(FightingStyle.SIX_POWERS, Slot.M1_3, "Storm Leg", "A kick whipped across the chest so fast that the air it passes is cut, and "
        + "the cut flies on.", 12, 9, 0, 0, Motion.NONE, Effect.NONE, Hit.medium(6, 5.0, 5.5F).wide(60)),
    SP_BACHI(FightingStyle.SIX_POWERS, Slot.M1_4, "Flying Finger Pistol: Plectrum", "The fingers strummed across the body like a plectrum: "
        + "bullets of air fly out in a fan, and whatever stands close is thrown back.", 14, 12, 0, 0, Motion.NONE, Effect.NONE,
        Hit.finisher(7, 3.4, 6.0F).wide(50).throwing(1.1, 0.2)),
    SP_SHAVE(FightingStyle.SIX_POWERS, Slot.HEAVY, "Shave", "The ground kicked ten times in a blink: gone, and there, with a Finger Pistol.",
        10, 10, 60, 0, Motion.dash(1, 4, 2.0), Effect.VANISH, Hit.heavy(6, 3.0, 7.0F).wide(60).throwing(0.6, 0.12).stunning(10)),
    SP_BLADE(FightingStyle.SIX_POWERS, Slot.SPECIAL_A, "Storm Leg", "Held: a backflip onto one hand and a spin on it, faster and "
        + "faster until the body is a small white tornado. Let go: turned upright, one sweep of the leg across the front throws a blade of "
        + "cut air, the faster the longer it was held, through soft blocks; stone and ore stop it.", 16,
        16, 120, 60, Motion.NONE, Effect.NONE, Hit.line(7, 22.0, 1.2, 10.0F, Weight.HEAVY).throwing(0.6, 0.2)),
    SP_IRON(FightingStyle.SIX_POWERS, Slot.SPECIAL_B, "Iron Body", "Every muscle tensed hard as iron: blows barely land, and those who strike "
        + "are thrown back.", 40, 40, 240, 200, Motion.NONE, Effect.GUARD),
    SP_SPOTTED(FightingStyle.SIX_POWERS, Slot.EXTRA_C, "Spotted Finger Pistol", "Finger pistols with both hands faster than the eye, each "
        + "at another spot, and a last one driven in with the whole arm.", 28, 28, 160, 30, Motion.NONE, Effect.NONE, spotted()),
    SP_PAPER(FightingStyle.SIX_POWERS, Slot.EXTRA_V, "Paper Art", "The body as light as a sheet of paper: for two seconds every blow aimed "
        + "at it is carried past on its own wind.", 40, 40, 200, 100, Motion.NONE, Effect.DODGE),
    SP_KING(FightingStyle.SIX_POWERS, Slot.EXTRA_B, "Six King Gun", "Both fists pressed together against them and the whole body's force "
        + "let go at once: a shock that goes straight through them.", 24, 24, 300, 250, Motion.lunge(8, 0.45), Effect.QUAKE,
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

    /**
     * Premier Hachis: once the leg is alight and the jump taken, a kick every tick from 12 to 18 in the air, the legs in turn (the right on
     * the even ticks), then both legs together on 19.
     */
    private static Hit[] hachis() {
        List<Hit> hits = new ArrayList<>();
        for (int tick = 12; tick <= 18; tick++) {
            hits.add(Hit.light(tick, 3.3, 1.8F).wide(45).throwing(0.08, 0.04).stunning(6));
        }
        hits.add(Hit.finisher(19, 3.6, 7.0F).wide(60).throwing(1.5, 0.35));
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
