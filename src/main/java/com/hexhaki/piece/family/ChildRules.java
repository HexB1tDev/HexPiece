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

/**
 * 4.2.0 (the owner: "being able to teach your kid this and that"): a child's growing up and its lessons (pure, tested; HexGhoul's
 * family/ChildRules made HexPiece's): its age by the days since it was born ({@link Age}: a toddler, a child, a teen, grown), how big it
 * is drawn, and what a parent can teach it ({@link Lesson}): each lesson once a day, each time a step further ({@link #STEP}), from the
 * age it can take it. What it learned shows: a grown child fights beside its parent with what it was taught ({@link #damage}).
 */
public final class ChildRules {
    /** Its ages, the day each begins (days since it was born), and how big it is drawn (of a grown player's size). */
    public enum Age {
        TODDLER("Toddler", 0, 0.45F), CHILD("Child", 1, 0.6F), TEEN("Teen", 4, 0.8F), GROWN("Grown", 8, 0.95F);

        public final String label;
        public final int from;
        public final float size;

        Age(String label, int from, float size) {
            this.label = label;
            this.from = from;
            this.size = size;
        }
    }

    /** What a parent can teach (sent by order on the lessons' page: six, TOPIC_1 to TOPIC_6), from which age. */
    public enum Lesson {
        FIGHTING("How to fight", Age.CHILD), HAKI("Haki", Age.TEEN), SWIMMING("How to swim", Age.TODDLER), SAILING("Reading the sea", Age.CHILD),
        MANNERS("Manners", Age.TODDLER), COOKING("Cooking", Age.CHILD);

        public final String label;
        public final Age from;

        Lesson(String label, Age from) {
            this.label = label;
            this.from = from;
        }
    }

    /** How far a lesson goes each time (of 100), and how much a parent's lessons each day are worth. */
    public static final int STEP = 20;
    public static final int MOST = 100;
    /** How near a child keeps to its parent, and how far behind it comes straight to them. */
    public static final double NEAR = 3.0;
    public static final double CATCH_UP = 32.0;

    private ChildRules() {
    }

    /** Its age {@code days} after it was born. */
    public static Age age(long days) {
        Age now = Age.TODDLER;
        for (Age age : Age.values()) {
            if (days >= age.from) {
                now = age;
            }
        }
        return now;
    }

    /** How big it is drawn {@code days} after it was born, growing smoothly between the ages. */
    public static float size(double days) {
        Age[] all = Age.values();
        for (int i = 0; i + 1 < all.length; i++) {
            if (days < all[i + 1].from) {
                double t = Math.max(0.0, (days - all[i].from) / (all[i + 1].from - all[i].from));
                return (float) (all[i].size + (all[i + 1].size - all[i].size) * t);
            }
        }
        return Age.GROWN.size;
    }

    /** True if a child of {@code age} can take {@code lesson} now. */
    public static boolean ready(Lesson lesson, Age age) {
        return age.ordinal() >= lesson.from.ordinal();
    }

    /** Its blow (hearts of damage) as a grown child with its fighting and its Haki learned (0 to 100 each); 0 if it cannot fight yet. */
    public static float damage(Age age, int fighting, int haki) {
        if (age != Age.GROWN) {
            return 0.0F;
        }
        return 2.0F + 6.0F * fighting / MOST + (haki >= 60 ? 3.0F : 0.0F);
    }

    /** A word for how far along a lesson is (on its card). */
    public static String grade(int progress) {
        if (progress <= 0) {
            return "new";
        }
        if (progress < 40) {
            return "learning";
        }
        if (progress < 80) {
            return "getting good";
        }
        return progress >= MOST ? "mastered" : "nearly there";
    }
}
