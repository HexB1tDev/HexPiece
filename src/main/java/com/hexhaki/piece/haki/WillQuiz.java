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
package com.hexhaki.piece.haki;

import java.util.SplittableRandom;

/**
 * 4.4.9: the questions that decide a player's Conqueror's will (the owner: "a series of questions that determine the type of person and
 * the color of Conqueror the player will be ... Each haki color will be determined how they answer each question, make up tons of them
 * and different choices equal different conqueror's will (colors)"). Pure, tested in WillTests. A pool of {@link #POOL} questions, each
 * with three answers; each answer leans toward one or two wills (GOOD, STRENGTH, KING: points). A sitting draws {@link #ASKED} of them
 * from its seed (the server's: it checks the answers sent back against the same draw), each one's answers shuffled so their order
 * never tells; the will is the one with the most points, a tie settled by the last answers that leaned one way.
 */
public final class WillQuiz {
    private WillQuiz() {
    }

    /** How many questions a sitting asks. */
    public static final int ASKED = 10;

    /** An answer: its words and its points for GOOD, STRENGTH and KING. */
    public record Answer(String text, int good, int strength, int king) {
        int points(ConquerorWill will) {
            return will == ConquerorWill.GOOD ? this.good : will == ConquerorWill.STRENGTH ? this.strength : will == ConquerorWill.KING
                ? this.king : 0;
        }
    }

    /** A question and its three answers (in the pool's order: GOOD's, STRENGTH's, KING's leaning). */
    public record Question(String text, Answer[] answers) {
    }

    static Answer g(String text) {
        return new Answer(text, 3, 0, 0);
    }

    static Answer s(String text) {
        return new Answer(text, 0, 3, 0);
    }

    static Answer k(String text) {
        return new Answer(text, 0, 0, 3);
    }

    static Answer a(String text, int good, int strength, int king) {
        return new Answer(text, good, strength, king);
    }

    static Question q(String text, Answer... answers) {
        return new Question(text, answers);
    }

    /** The pool. */
    public static final Question[] QUESTIONS = {
        q("A stranger is drowning off the pier.", g("Dive in. Now."), s("Let them prove they can swim."),
            a("Pull them out, then ask who they are.", 1, 0, 2)),
        q("What makes a crew follow a captain?", g("Trust. They'd die for each other."), s("Fear of how strong you are."),
            k("A dream big enough for all of them.")),
        q("A rival beats you in a duel.", a("Shake their hand. They earned it.", 2, 0, 1), s("Train until I can't stand, then challenge them again."),
            k("Recruit them. Strong people belong at my side.")),
        q("You find a chest of treasure on a deserted island.", g("Share it with the crew and the island's people."),
            s("Spend it on better weapons."), k("Keep the map. The journey matters more than the gold.")),
        q("A town is ruled by a cruel lord.", g("Free the people, whatever it costs me."), s("Challenge the lord. If he's weak, he falls."),
            k("Overthrow him and rule it better myself.")),
        q("What do you fear most?", g("Losing the people I love."), s("Being weak when it matters."),
            k("Dying without leaving a mark on the world.")),
        q("An enemy begs for mercy.", g("Spare them. Everyone deserves a second chance."), a("Only if they're worth fighting again.", 0, 2, 0),
            k("Spare them, and make them swear loyalty.")),
        q("Your crew is outnumbered ten to one.", g("Stand in front of them. Nobody touches my friends."), s("Good. Ten times the fight."),
            a("Find their captain and end it with one blow.", 0, 1, 2)),
        q("What would you build on your own island?", g("A home where anyone is welcome."), s("An arena to test the strongest."),
            k("A palace, and a city that bears my name.")),
        q("The Marines offer you a pardon to stop sailing.", a("Only if my friends are safe.", 2, 0, 0), s("Never. I'm not done getting stronger."),
            k("Never. I answer to no government.")),
        q("A child asks you what a hero is.", g("Someone who protects others."), s("Someone who never loses."),
            k("Someone who changes the world.")),
        q("You are the strongest on the island.", g("Then I'll protect it."), s("Then I'll find a stronger island."), k("Then it's mine.")),
        q("A quiet day at sea. What are you doing?", g("Cooking for the crew and listening to their stories."), s("Training."),
            k("Studying charts of seas nobody has sailed.")),
        q("Someone laughs at your dream.", a("Laugh with them. I know what it's worth.", 2, 0, 1), s("Make them eat their words."),
            k("Let them watch me achieve it.")),
        q("Which would you rather have?", g("Friends who'd die for me."), s("Power nobody can match."), k("A name the whole world knows.")),
        q("A sea king surfaces beside your ship.", g("Get everyone below deck. I'll handle it."), s("Finally, a real fight."),
            k("Tame it. My ship deserves a beast like that.")),
        q("Your best friend wants to leave the crew for their own dream.", g("Go. I'll always be here."),
            s("Fight me first. Show me you're ready."), a("Go, and come back when you've conquered it.", 1, 0, 2)),
        q("What is justice?", g("Protecting the weak."), s("The strong decide."), k("Whatever the king says. So I'll be king.")),
        q("A storm takes everything you own.", g("My crew lived. I lost nothing."), s("Then I'll take it all back by force."),
            k("Then I'll build something even greater.")),
        q("How do you want to be remembered?", g("As someone who never abandoned a friend."), s("As the strongest who ever lived."),
            k("As the one who ruled the seas.")),
        q("A warlord challenges you.", g("I accept, if it keeps him away from the town."), s("I accept. Right now."),
            k("I accept, in front of everyone. Let them see who's king.")),
        q("Your Haki has awakened. What did you feel?", g("A wish to shield everyone around me."), s("A hunger for a worthy opponent."),
            k("That the world itself should bow.")),
        q("What do you do with a beaten enemy's flag?", g("Give it back. The fight's over."), s("Keep it as a trophy."),
            k("Raise mine in its place.")),
        q("A village can't pay you for saving it.", g("I didn't do it for money."), a("Then they should get strong enough to save themselves.", 0, 2, 0),
            k("Then they'll fly my flag. That's payment enough.")),
        q("Pick a weapon.", a("Whatever keeps my friends safe.", 2, 0, 0), s("My own two fists."), k("The will of the people behind me.")),
        q("You're offered a Devil Fruit you know nothing about.", g("Give it to whoever needs it most."), s("Eat it. Power is power."),
            k("Learn what it is first. Knowledge is a crown too.")),
        q("A friend made a terrible mistake.", g("Forgive them and help fix it."), s("Tell them to get stronger so it never happens again."),
            k("Take the blame. A leader carries it.")),
        q("What waits at the end of the Grand Line?", g("A place where my friends and I can laugh together."), s("The strongest opponent of all."),
            k("The throne of the world.")),
        q("You meet someone stronger than you.", a("Good. Maybe they protect people too.", 2, 0, 0), s("Then I'll surpass them."),
            k("Then I'll make them my ally.")),
        q("What is the sea to you?", g("A road that connects people."), s("A battlefield."), k("A kingdom waiting for its king.")),
    };

    public static final int POOL = QUESTIONS.length;

    /** The questions a sitting of {@code seed} asks (indices into {@link #QUESTIONS}, ASKED of them, none twice). */
    public static int[] draw(long seed) {
        SplittableRandom random = new SplittableRandom(seed ^ 0x5749_4C4CL);
        int[] all = new int[POOL];
        for (int i = 0; i < POOL; i++) {
            all[i] = i;
        }
        for (int i = POOL - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = all[i];
            all[i] = all[j];
            all[j] = t;
        }
        return java.util.Arrays.copyOf(all, ASKED);
    }

    /** The order the answers of question {@code index} show in at a sitting of {@code seed} (indices into its answers). */
    public static int[] order(long seed, int index) {
        SplittableRandom random = new SplittableRandom(seed * 31L + index * 0x9E3779B97F4A7C15L);
        int[] o = {0, 1, 2};
        for (int i = 2; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = o[i];
            o[i] = o[j];
            o[j] = t;
        }
        return o;
    }

    /** The answer picked at the {@code k}th question of a sitting ({@code shown}: the place of the card clicked, 0 to 2). */
    public static Answer picked(long seed, int k, int shown) {
        int index = draw(seed)[k];
        return QUESTIONS[index].answers()[order(seed, index)[Math.max(0, Math.min(2, shown))]];
    }

    /**
     * The will a sitting of {@code seed} answered so ({@code shown}: the card clicked at each question, ASKED of them): the most points;
     * a tie settled by the latest answer that leaned toward one of the tied (and if none did, GOOD before KING before STRENGTH).
     */
    public static ConquerorWill result(long seed, int[] shown) {
        int[] points = points(seed, shown);
        int best = Math.max(points[0], Math.max(points[1], points[2]));
        java.util.List<ConquerorWill> tied = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            if (points[i] == best) {
                tied.add(ConquerorWill.CHOSEN[i]);
            }
        }
        if (tied.size() == 1) {
            return tied.get(0);
        }
        for (int k = Math.min(shown.length, ASKED) - 1; k >= 0; k--) {
            Answer answer = picked(seed, k, shown[k]);
            ConquerorWill lean = null;
            int most = 0;
            for (ConquerorWill will : tied) {
                if (answer.points(will) > most) {
                    most = answer.points(will);
                    lean = will;
                }
            }
            if (lean != null) {
                return lean;
            }
        }
        return tied.contains(ConquerorWill.GOOD) ? ConquerorWill.GOOD : tied.contains(ConquerorWill.KING) ? ConquerorWill.KING
            : ConquerorWill.STRENGTH;
    }

    /** The points (GOOD, STRENGTH, KING) of a sitting's answers. */
    public static int[] points(long seed, int[] shown) {
        int[] points = new int[3];
        for (int k = 0; k < Math.min(shown.length, ASKED); k++) {
            Answer answer = picked(seed, k, shown[k]);
            points[0] += answer.good();
            points[1] += answer.strength();
            points[2] += answer.king();
        }
        return points;
    }
}
