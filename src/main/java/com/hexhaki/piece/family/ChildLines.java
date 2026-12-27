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
package com.hexhaki.piece.family;

import java.util.HashSet;
import java.util.Set;

/**
 * What the smallest of a player's children say (pure, tested): a baby babbles, a toddler has a word or three. Whoever is older talks as
 * npc/SeaTalk has it. Nothing else ever comes out of their mouths: a line of somebody older given to one of them is one of these instead
 * ({@link #own}). {parent} is what it calls its parent ("Mom", "Dad"), which a baby cannot say yet.
 */
public final class ChildLines {
    /** What it is said at. */
    public enum When {
        /** Its parent comes to it; plays with it; tickles it; asks how it is. */
        GREET, PLAY, TICKLE,
        /** Picked up, rocked in the arms, and set down again. */
        HELD, ROCKED, DOWN,
        /** Out of nowhere; put to bed; awake again. */
        IDLE, SLEEPY, AWAKE,
        /** Asked to come along, and to stay. */
        FOLLOW, STAY,
        /** Brought to live aboard the ship, and ashore again. */
        ABOARD, ASHORE,
        /** Something loud or big near it. */
        SCARED,
        /** Offered a lesson; taught one (manners, the only one a toddler takes); taught it today already; too small for it. */
        LESSONS, TAUGHT, ENOUGH, TOO_SMALL,
        /** In its parent's arms while their Conqueror's Haki goes out. */
        MIGHTY
    }

    /** One asleep, whatever is said to it. */
    public static final String ASLEEP = "*sound asleep*";

    private static final String[][] BABY = {
        {"*babbles* Ba... ba-ba!", "*reaches for you with both hands*", "*sees you and kicks happily*", "Ah! ...Ah-ba!", "*the biggest, gummiest smile*"},
        {"*giggles*", "*hides behind two tiny hands* ...Ba!", "*squeals*", "*laughs so hard it topples over*", "Bah! *claps*"},
        {"*squeals and wriggles*", "*giggles, hiccups, giggles*", "*kicks both feet*", "Ee! Eee!"},
        {"*snuggles into you*", "*grabs your collar and won't let go*", "*rests a warm little head on you*", "Mmba. *sighs, happy*"},
        {"*giggles*", "*squeals* Ba!", "*holds on tight and beams*", "*tries to eat your sleeve*", "*pats your face*"},
        {"*holds out tiny arms*", "*looks up at you, puzzled*", "*wobbles, sits, and claps about it*", "Ba?"},
        {"*babbles to a very interesting pebble*", "Ba-ba-ba-bah.", "*chews on a fist*", "*waves at a seagull*", "*blows a bubble*", "*sneezes, surprised*",
            "*finds its own feet again*", "Pfffbt."},
        {"*yawns, tiny*", "*rubs its eyes*", "*mumbles and curls up*"},
        {"*blinks, all sleepy hair*", "*stretches* Ba...", "*awake, and very pleased about it*"},
        {"*reaches up: it can't walk yet*", "*holds out both arms to be carried*"},
        {"*stays exactly where it was put*", "*waves bye-bye with the wrong hand*"},
        {"*stares at the waves, mouth open*", "*points at the whole sea* Ba!"},
        {"*pats the grass, suspicious*", "*giggles at the sand*"},
        {"*cries*", "*lip wobbles*", "*hides its face in its hands*"},
        {"Ba?"}, {"*claps*"}, {"*yawns, tiny*"}, {"*tries to eat your sleeve*"},
        {"*hair blown flat, eyes enormous* ...BA!", "*squeals and claps for more*", "*hides in your collar, then peeks out*", "*hiccups, amazed*"}
    };

    private static final String[][] TODDLER = {
        {"{parent}! You came back!", "*runs at your legs and holds on*", "{parent}! Up! Up!", "{parent}! Look! Bug!", "Hi {parent}! Hi! Hi!"},
        {"Again! Do it again!", "Catch me! *is caught* Again!", "I hide! ...You see me?", "*spins, falls over* Ta-da!"},
        {"No! No tickle! *giggles* More tickle!", "*shrieks with laughter*", "I tickle YOU!"},
        {"*wraps both arms round your neck*", "I'm tall now!", "I see everything!", "*rests head on your shoulder*"},
        {"Wheee! Again!", "*giggles* Higher!", "*squeezes your neck*"},
        {"Again? Up again?", "I walk! Look, I walk!", "*toddles a circle round you*"},
        {"Boat!", "Birdie! Birdie, come here!", "I found a rock. It's my rock.", "*sings something with no words*", "Why is the sea wet?", "*hums and stacks shells*",
            "Uh-oh."},
        {"Not sleepy. *yawns*", "Five more minutes? ...Okay.", "Night-night, {parent}."},
        {"Morning! Morning! It's morning!", "*hair everywhere* I'm up!", "I had a dream! There was a cow!"},
        {"Coming! Wait for me!", "*toddles after you*", "I hold your hand?"},
        {"Okay... Come back soon?", "I stay. I'm good at stay.", "*sits right down* Like this?"},
        {"Boat! We live on BOAT!", "Big boat! My boat!"},
        {"Bye-bye, boat.", "Grass! I like grass!"},
        {"{parent}! {parent}! Too loud!", "*hides behind your leg*", "Scary... Hold me?"},
        {"Me learn? Okay!", "I'm big! I can do it!", "*sits up very straight*"},
        {"Peas... and tank you!", "*bows, nearly falls over*", "I said please! Did you hear? I said please!", "Tank you, {parent}!"},
        {"Did that already! Play now?", "No more. *yawns* Tomorrow."},
        {"Too little. *holds up two fingers* I'm this many.", "When I'm big!"},
        {"WHOA! {parent} go BOOM!", "Again! Do boom again!", "*hides face, peeks* ...You did that?", "I do it too! Hnnngh! ...Did it work?"}
    };

    private static final Set<String> SMALL = new HashSet<>();

    static {
        SMALL.add(ASLEEP);
        for (String[] lines : BABY) {
            SMALL.addAll(Set.of(lines));
        }
        for (String[] lines : TODDLER) {
            for (String line : lines) {
                SMALL.add(line.replace("{parent}", "Mom"));
                SMALL.add(line.replace("{parent}", "Dad"));
            }
        }
    }

    private ChildLines() {
    }

    /** What one of {@code age} says at {@code when}; "" for one who talks for itself. */
    public static String of(ChildRules.Age age, When when, int roll, String parent) {
        if (age.talks()) {
            return "";
        }
        String[] lines = (age == ChildRules.Age.BABY ? BABY : TODDLER)[when.ordinal()];
        return lines[Math.floorMod(roll, lines.length)].replace("{parent}", parent == null || parent.isEmpty() ? "Mom" : parent);
    }

    /** {@code line} as one of {@code age} can say it: its own words as they are, anybody else's a babble or a word of its own. */
    public static String own(ChildRules.Age age, String line, int roll, String parent) {
        return age.talks() || SMALL.contains(line) ? line : of(age, When.IDLE, roll, parent);
    }
}
