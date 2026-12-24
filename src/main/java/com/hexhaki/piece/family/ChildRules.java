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
 * A child's growing up and its lessons (pure, tested). Its age goes by the days since it was born ({@link Age}): a baby, who sits, babbles
 * and is carried about; a toddler, who waddles after its parents and has a few words; a child, a teen, and grown. How tall it is and how
 * its body is made ({@link #height}, {@link #limbs}: a little one's head is a grown one's, its body and limbs half as big) change
 * smoothly from day to day. What a parent can teach it ({@link Lesson}): each lesson once a day, each time a step further ({@link #STEP}),
 * from the age it can take it; a grown child fights beside its parent with what it was taught ({@link #damage}).
 */
public final class ChildRules {
    /**
     * Its ages: the day each begins (days since it was born), how tall it is on that day (blocks), and how big its body and limbs are against
     * a player's while its head is a player's (1: a player's own proportions).
     */
    public enum Age {
        BABY("Baby", 0, 0.75F, 0.5F), TODDLER("Toddler", 2, 1.0F, 0.5F), CHILD("Child", 5, 1.4F, 1.0F), TEEN("Teen", 9, 1.72F, 1.0F),
        GROWN("Grown", 16, 1.96F, 1.0F);

        public final String label;
        public final int from;
        public final float height;
        public final float limbs;

        Age(String label, int from, float height, float limbs) {
            this.label = label;
            this.from = from;
            this.height = height;
            this.limbs = limbs;
        }

        /** Whether it is on its feet yet. */
        public boolean walks() {
            return this != BABY;
        }

        /** Whether it is small enough to be carried in the arms. */
        public boolean carried() {
            return this == BABY || this == TODDLER;
        }

        /** Whether it can say whole sentences. */
        public boolean talks() {
            return this.ordinal() >= CHILD.ordinal();
        }
    }

    /** What a parent can teach (sent by order on the lessons' page: six, TOPIC_1 to TOPIC_6), from which age. */
    public enum Lesson {
        FIGHTING("How to fight", Age.CHILD), HAKI("Haki", Age.TEEN), SWIMMING("How to swim", Age.CHILD), SAILING("Reading the sea", Age.CHILD),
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
        Age now = Age.BABY;
        for (Age age : Age.values()) {
            if (days >= age.from) {
                now = age;
            }
        }
        return now;
    }

    /** How tall it is {@code days} after it was born (blocks), growing smoothly between the ages. */
    public static float height(double days) {
        Age[] all = Age.values();
        for (int i = 0; i + 1 < all.length; i++) {
            if (days < all[i + 1].from) {
                double t = Math.max(0.0, (days - all[i].from) / (all[i + 1].from - all[i].from));
                return (float) (all[i].height + (all[i + 1].height - all[i].height) * t);
            }
        }
        return Age.GROWN.height;
    }

    /** How big its body and limbs are against a player's {@code days} after it was born, its head a player's: a little one's for long, then a child's. */
    public static float limbs(double days) {
        Age[] all = Age.values();
        for (int i = 0; i + 1 < all.length; i++) {
            if (days < all[i + 1].from) {
                double t = Math.max(0.0, (days - all[i].from) / (all[i + 1].from - all[i].from));
                return (float) (all[i].limbs + (all[i + 1].limbs - all[i].limbs) * t * t);
            }
        }
        return Age.GROWN.limbs;
    }

    /** What its body, made as {@link #limbs} has it, is drawn at to be as tall as {@link #height}: a player's is 32 pixels, 8 of them the head. */
    public static float size(double days) {
        return height(days) * 16.0F / (8.0F + 24.0F * limbs(days));
    }

    /** The days of a child kept from before the ages were set apart as they are now (a toddler from its first day, grown on its eighth). */
    public static double renewed(double days) {
        double[] was = {0.0, 1.0, 4.0, 8.0};
        double[] is = {Age.TODDLER.from, Age.CHILD.from, Age.TEEN.from, Age.GROWN.from};
        for (int i = 0; i + 1 < was.length; i++) {
            if (days < was[i + 1]) {
                return is[i] + (is[i + 1] - is[i]) * Math.max(0.0, days - was[i]) / (was[i + 1] - was[i]);
            }
        }
        return days + Age.GROWN.from - was[3];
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
