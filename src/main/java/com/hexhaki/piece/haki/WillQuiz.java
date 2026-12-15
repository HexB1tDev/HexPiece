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
 * The questions that decide a player's Conqueror's will (haki/ConquerorWill), asked when the Conqueror's Haki awakens. Pure, tested in
 * WillTests. A pool of {@link #POOL} questions, each with {@link #ANSWERS} answers; each answer leans toward one will with its weight
 * (3) and sometimes a little toward a second (1), so no answer names a colour and no single answer decides the will. A sitting draws
 * {@link #ASKED} questions from its seed (the server's: it checks the answers sent back against the same draw), each one's answers
 * shuffled so their order never tells; the will is the one with the most points, a tie settled by the last answer that leaned toward
 * one of the tied, and if none did, by the seed.
 * <p>
 * The pool is balanced so random answers give each of the seven wills about as often (13 to 16 percent each), and answering as one
 * kind of person gives that will in almost every sitting (WillTests.quiz).
 */
public final class WillQuiz {
    private WillQuiz() {
    }

    /** How many questions a sitting asks. */
    public static final int ASKED = 12;
    /** How many answers each question has. */
    public static final int ANSWERS = 4;

    /** An answer: its words and its points, one per will of {@link ConquerorWill#CHOSEN} in that order. */
    public record Answer(String text, int[] weights) {
        public int points(ConquerorWill will) {
            int index = will.index();
            return index < 0 ? 0 : this.weights[index];
        }
    }

    /** A question and its answers. */
    public record Question(String text, Answer[] answers) {
    }

    /** The letter of each will of {@link ConquerorWill#CHOSEN} in an answer's leaning: Protector, Strength, King, Control, Freedom, fuRy, Ambition. */
    static final String LETTERS = "PSKCFRA";

    /** An answer leaning as {@code lean} says: letters and weights, e.g. "C3 A1". */
    static Answer a(String text, String lean) {
        int[] weights = new int[LETTERS.length()];
        for (String part : lean.split(" ")) {
            weights[LETTERS.indexOf(part.charAt(0))] += Integer.parseInt(part.substring(1));
        }
        return new Answer(text, weights);
    }

    static Question q(String text, Answer... answers) {
        return new Question(text, answers);
    }

    /** The pool. */
    public static final Question[] QUESTIONS = {
        q("A stranger is drowning off the pier.",
            a("Dive in. Now.", "P3"), a("Dive in, laughing. What a day for a swim!", "F3"),
            a("Throw the rope, then work out how they fell.", "C3"), a("Pull them out, then ask who pushed them.", "R3 P1")),
        q("What makes a crew follow a captain?",
            a("Trust. They'd die for each other.", "P3"), a("Fear of how strong the captain is.", "S3"),
            a("A dream big enough for all of them.", "K3 A1"), a("Clear orders and a plan that works.", "C3")),
        q("A rival beats you in a duel.",
            a("Train until I can't stand, then challenge them again.", "S3"), a("Recruit them. Strong people belong at my side.", "K3"),
            a("Study every move they made. It won't happen twice.", "C3"), a("Laugh it off. Next time will be even more fun.", "F3")),
        q("You find a chest of treasure on a deserted island.",
            a("Share it with the crew and the island's people.", "P3"), a("Keep it. Then go looking for the next one.", "A3"),
            a("Leave it. The adventure was the treasure.", "F3"), a("Count it, log it and hide half for later.", "C3")),
        q("A town is ruled by a cruel lord.",
            a("Free the people, whatever it costs me.", "P3 R1"), a("Tear him off his throne with my bare hands.", "R3"),
            a("Overthrow him and rule it better myself.", "K3"), a("Take his gold and his title. He won't need them.", "A3")),
        q("What do you fear most?",
            a("Losing the people I love.", "P3"), a("Standing by while the cruel go unpunished.", "R3"),
            a("Dying without leaving a mark on the world.", "K3"), a("Being caged.", "F3")),
        q("An enemy begs for mercy.",
            a("Spare them. Everyone deserves a second chance.", "P3"), a("Only after they've paid for what they did.", "R3"),
            a("Spare them, and make them swear loyalty.", "K3"), a("Spare them, and remember what they owe.", "C3 A1")),
        q("Your crew is outnumbered ten to one.",
            a("Stand in front of them. Nobody touches my friends.", "P3"), a("Good. Ten times the fight.", "S3"),
            a("Pick the ground, split them and win by nightfall.", "C3"), a("They should never have come for us.", "R3")),
        q("What would you build on your own island?",
            a("A home where anyone is welcome.", "P3"), a("A vault for everything I've ever taken.", "A3"),
            a("A palace, and a city that bears my name.", "K3"), a("Nothing. Islands are for leaving.", "F3")),
        q("The Marines offer you a pardon to stop sailing.",
            a("Never. I'm not done getting stronger.", "S3"), a("Never. Nobody tells me where I can sail.", "F3"),
            a("Only for a price. A big one.", "A3"), a("Tear it up in front of them.", "R3")),
        q("A child asks you what a hero is.",
            a("Someone who protects others.", "P3"), a("Someone who never loses.", "S3"),
            a("Someone who changes the world.", "K3"), a("Someone who gets angry when nobody else will.", "R3")),
        q("You are the strongest on the island.",
            a("Then I'll protect it.", "P3"), a("Then I'll find a stronger island.", "S3"),
            a("Then it's mine.", "K3 A1"), a("Then nothing here can stop me from leaving.", "F3")),
        q("A quiet day at sea. What are you doing?",
            a("Training.", "S3"), a("Studying charts of seas nobody has sailed.", "A3 K1"),
            a("Drilling the crew until every task runs like clockwork.", "C3"), a("Fishing, napping and singing too loud.", "F3")),
        q("Someone laughs at your dream.",
            a("Laugh with them. Dreams are supposed to be big.", "F3"), a("Make them eat their words.", "R3"),
            a("Let them watch me achieve it.", "K3"), a("Smile. People like that are easy to read.", "C3")),
        q("Which would you rather have?",
            a("Friends who'd die for me.", "P3"), a("Power nobody can match.", "S3"),
            a("A name the whole world knows.", "K3"), a("Everything the world has to offer.", "A3")),
        q("A sea king surfaces beside your ship.",
            a("Get everyone below deck, then make it pay.", "R3 P1"), a("Finally, a real fight.", "S3"),
            a("Tame it. My ship deserves a beast like that.", "A3 K1"), a("Hold course. Panic sinks more ships than sea kings.", "C3")),
        q("Your best friend wants to leave the crew for their own dream.",
            a("Go. I'll always be here.", "P3"), a("Fight me first. Show me you're ready.", "S3"),
            a("Go! Dreams are what the sea is for.", "F3"), a("Go, and come back when you've conquered it.", "K3")),
        q("What is justice?",
            a("Protecting the weak.", "P3"), a("The strong decide.", "S3"),
            a("Punishing the ones who hurt people.", "R3"), a("Order. Without it, everyone suffers.", "C3")),
        q("A storm takes everything you own.",
            a("My crew lived. I lost nothing.", "P3"), a("Then I'll take it all back, and more.", "A3"),
            a("Then I'll build something even greater.", "K3"), a("Then I travel light. Even better.", "F3")),
        q("How do you want to be remembered?",
            a("As someone who never abandoned a friend.", "P3"), a("As the one who had it all.", "A3"),
            a("As the one who ruled the seas.", "K3"), a("As someone who never bowed.", "R3")),
        q("A warlord challenges you.",
            a("I accept. Right now.", "S3"), a("I accept, in front of everyone. Let them see who's king.", "K3"),
            a("I accept, on my ground, at my hour.", "C3"), a("I accept, if he puts his fortune on the line.", "A3")),
        q("Your Haki has awakened. What did you feel?",
            a("A wish to shield everyone around me.", "P3"), a("A hunger for a worthy opponent.", "S3"),
            a("Lighter than air, as if I could go anywhere.", "F3"), a("A fire I'd been holding back for years.", "R3")),
        q("What do you do with a beaten enemy's flag?",
            a("Give it back. The fight's over.", "P3"), a("Keep it as a trophy.", "A3 S1"),
            a("Raise mine in its place.", "K3"), a("Burn it.", "R3")),
        q("A village can't pay you for saving it.",
            a("I didn't do it for money.", "P3"), a("Then they'll fly my flag. That's payment enough.", "K3"),
            a("Then they owe me a favour. I'll collect someday.", "A3 C1"), a("Payment? Throw a party instead!", "F3")),
        q("Pick a weapon.",
            a("My own two fists.", "S3"), a("Whatever the situation calls for. I plan ahead.", "C3"),
            a("Anything I can swing while I'm angry.", "R3"), a("The rarest blade in the world. I'll find it.", "A3")),
        q("You're offered a Devil Fruit you know nothing about.",
            a("Give it to whoever needs it most.", "P3"), a("Eat it. Power is power.", "S3"),
            a("Learn everything about it first.", "C3"), a("Eat it, then go looking for the next one.", "A3")),
        q("A friend made a terrible mistake.",
            a("Forgive them and help fix it.", "P3"), a("Take the blame. A leader carries it.", "K3"),
            a("Find whoever pushed them into it.", "R3"), a("Work out calmly what went wrong, so it never happens again.", "C3")),
        q("What waits at the end of the Grand Line?",
            a("The strongest opponent of all.", "S3"), a("The throne of the world.", "K3"),
            a("Every treasure ever lost.", "A3"), a("Whatever it is, the trip there is the point.", "F3")),
        q("You meet someone stronger than you.",
            a("Then I'll surpass them.", "S3"), a("Then I'll make them my ally.", "K3"),
            a("Then I'll learn their weaknesses.", "C3"), a("Then I'd better not get caught.", "F3")),
        q("What is the sea to you?",
            a("A road that connects people.", "P3"), a("A battlefield where every wrong gets answered.", "R3"),
            a("Freedom, as far as the eye can see.", "F3"), a("A vault full of treasure waiting to be opened.", "A3")),
        q("Someone insults your crew in a tavern.",
            a("Laugh. They don't know my crew.", "F3"), a("Flip the table.", "R3"),
            a("Remember the name. They'll regret it later.", "C3"), a("Buy them a drink and recruit them.", "K3")),
        q("A noble demands that you kneel.",
            a("Refuse, and punch him.", "R3"), a("Refuse, and walk away whistling.", "F3"),
            a("Kneel. Then take everything he has.", "A3 C1"), a("Refuse. Kings don't kneel.", "K3")),
        q("Your plan falls apart in the middle of a battle.",
            a("Good. I didn't like the plan anyway.", "F3"), a("Every plan has a second plan underneath it.", "C3"),
            a("Then I just hit harder.", "S3"), a("Then I get furious, and they get scared.", "R3")),
        q("What is a promise worth?",
            a("Everything. I keep mine to the end.", "P3"), a("Exactly what the other side can enforce.", "C3"),
            a("Less than what I stand to gain.", "A3"), a("Promises are chains. I make very few.", "F3")),
        q("A powerful ally offers you half the world.",
            a("Half? I'll take all of it.", "A3"), a("I'll take my half with my own hands.", "S3 K1"),
            a("Only if it frees the people living in it.", "P3 F1"), a("What does he gain? Nobody gives away half the world.", "C3")),
        q("Someone you trusted betrays you.",
            a("They'll answer for it, and loudly.", "R3"), a("I saw it coming. I prepared for it.", "C3"),
            a("I'll still save them if they need it.", "P3"), a("Fine. They'll be the first of many left behind me.", "A3")),
        q("Your crew asks you to choose the next destination.",
            a("Wherever looks most fun on the map.", "F3"), a("Wherever the richest prize is.", "A3"),
            a("Wherever my name hasn't reached yet.", "K3"), a("Wherever the strongest fighters gather.", "S3")),
        q("What makes you truly angry?",
            a("Cruelty toward the weak.", "R3 P1"), a("Losing control of a situation.", "C3"),
            a("Being told what I can't do.", "F3"), a("Wasting my time on the weak.", "S3")),
        q("A tyrant offers to let your crew go if you leave him be.",
            a("Deal. My crew comes first.", "P3"), a("No deal. He's going down.", "R3"),
            a("Deal, for now. I'll come back stronger.", "S3 C1"), a("No deal. His kingdom will be mine.", "K3")),
        q("What do you do the night before a great battle?",
            a("Feast and dance with the crew.", "F3"), a("Go over the plan once more, alone.", "C3"),
            a("Count what I'll win tomorrow.", "A3"), a("Train until dawn.", "S3")),
        q("A legendary treasure is guarded by a whole fleet.",
            a("Then I need a bigger fleet.", "A3 K1"), a("Then I'll break through it alone.", "S3"),
            a("Slip past them while they look the other way.", "C3 F1"), a("If that fleet is hurting anyone, it goes down first.", "R3")),
        q("Someone tries to give you orders.",
            a("Laugh, and do whatever I want.", "F3"), a("Listen, then decide for myself.", "C3"),
            a("Tell them who gives the orders here.", "K3"), a("They'd better have a good reason.", "R3")),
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
        int[] o = new int[ANSWERS];
        for (int i = 0; i < ANSWERS; i++) {
            o[i] = i;
        }
        for (int i = ANSWERS - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = o[i];
            o[i] = o[j];
            o[j] = t;
        }
        return o;
    }

    /** The answer picked at the {@code k}th question of a sitting ({@code shown}: the place of the card clicked, 0 to ANSWERS - 1). */
    public static Answer picked(long seed, int k, int shown) {
        int index = draw(seed)[k];
        return QUESTIONS[index].answers()[order(seed, index)[Math.max(0, Math.min(ANSWERS - 1, shown))]];
    }

    /**
     * The will a sitting of {@code seed} answered so ({@code shown}: the card clicked at each question, ASKED of them): the most points;
     * a tie settled by the latest answer that leaned toward one of the tied (the most toward), and if none did, by the seed.
     */
    public static ConquerorWill result(long seed, int[] shown) {
        int[] points = points(seed, shown);
        int best = 0;
        for (int p : points) {
            best = Math.max(best, p);
        }
        java.util.List<ConquerorWill> tied = new java.util.ArrayList<>();
        for (int i = 0; i < points.length; i++) {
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
        return tied.get(Math.floorMod(new SplittableRandom(seed).nextInt(), tied.size()));
    }

    /** The points of a sitting's answers, one per will of {@link ConquerorWill#CHOSEN}. */
    public static int[] points(long seed, int[] shown) {
        int[] points = new int[ConquerorWill.CHOSEN.length];
        for (int k = 0; k < Math.min(shown.length, ASKED); k++) {
            Answer answer = picked(seed, k, shown[k]);
            for (int i = 0; i < points.length; i++) {
                points[i] += answer.weights()[i];
            }
        }
        return points;
    }
}
