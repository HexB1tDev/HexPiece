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
package com.hexhaki.piece;

import com.hexhaki.piece.clash.ClashBlows;
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.clash.ClashRules.Blow;
import com.hexhaki.piece.clash.ClashRules.Kind;
import com.hexhaki.piece.clash.ImpactFrame;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.StyleMove;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwordRules;

/** 2.3.3, 2.3.6: blows meeting (the owner's clash rules: every move clashable, Armament needed against a blade, Ryou meeting Ryou bursts). */
public final class ClashTests {
    public static void main(String[] args) throws Exception {
        rules();
        plough();
        armament();
        throwing();
        windows();
        meeting();
        frame();
        burst();
        recoils();
        power();
        might();
        stones();
        outcomes();
        strength();
        sweeps();
        strikes();
        ledger();
        mesh();
        flights();
        Check.done("ClashTests");
    }

    /** 3.8.4: HexGhoul's clash power (clash/ClashPower): who swings counts more than how heavy the blow is. */
    static void power() {
        double fresh = com.hexhaki.piece.clash.ClashPower.progress(0, 0, 0);
        double master = com.hexhaki.piece.clash.ClashPower.progress(1000, 1000, 1000);
        Check.near(fresh, 0.0, 1e-9, "a fresh fighter has come nowhere");
        Check.near(master, 1.0, 1e-9, "a master all the way");
        Check.that(com.hexhaki.piece.clash.ClashPower.progress(1000, 0, 0) < com.hexhaki.piece.clash.ClashPower.progress(1000, 1000, 0),
            "Armament adds to it");
        double beginnerHeavy = com.hexhaki.piece.clash.ClashPower.blow(fresh, 12.0, false);
        double masterJab = com.hexhaki.piece.clash.ClashPower.blow(master, 4.0, false);
        Check.that(masterJab > beginnerHeavy * 1.5, "a master's jab out-weighs a beginner's heavy move (" + masterJab + " vs " + beginnerHeavy + ")");
        double ratioBeginner = com.hexhaki.piece.clash.ClashRules.ratio(beginnerHeavy, masterJab);
        double ratioMaster = com.hexhaki.piece.clash.ClashRules.ratio(masterJab, beginnerHeavy);
        double masterThrown = com.hexhaki.piece.clash.ClashRules.thrown(1.4F, ratioMaster);
        double beginnerThrown = com.hexhaki.piece.clash.ClashRules.thrown(1.4F, ratioBeginner);
        Check.that(beginnerThrown > 0.5 && masterThrown < beginnerThrown / 4.0, "the master barely moves, the beginner is thrown (" + masterThrown
            + " vs " + beginnerThrown + ")");
        Check.that(com.hexhaki.piece.clash.ClashRules.thrown(1.4F, com.hexhaki.piece.clash.ClashRules.ratio(masterJab * 1.2, beginnerHeavy * 0.5))
            == 0.0, "twice as strong: it stands its ground");
        double maxed = com.hexhaki.piece.clash.ClashPower.blow(master, 5.0, true);
        double novice = com.hexhaki.piece.clash.ClashPower.blow(fresh, 5.0, false);
        Check.that(com.hexhaki.piece.clash.ClashRules.overwhelmed(com.hexhaki.piece.clash.ClashRules.ratio(novice, maxed)),
            "a maxed, armed fighter overwhelms a novice (flung through blocks, knocked down)");
        double even = com.hexhaki.piece.clash.ClashPower.blow(0.5, 5.0, false);
        Check.near(com.hexhaki.piece.clash.ClashRules.ratio(even, even), 1.0, 1e-9, "even fighters, even blows: an even clash");
        Check.that(com.hexhaki.piece.clash.ClashPower.blow(0.5, 5.0, true) > even, "Armament makes the blow count for more");
        Check.that(com.hexhaki.piece.clash.ClashPower.heft(50.0) <= Math.sqrt(3.0) + 1e-9 && com.hexhaki.piece.clash.ClashPower.heft(0.0)
            >= Math.sqrt(0.3) - 1e-9, "a blow's weight counts within its bounds");
    }

    // ------------------------------------------------------------------------------------------------ 6.2.6: THE WILL OF BATTLE, stage 5

    /** An attack for the tests: a melee one of {@code weight} at {@code mastery} and {@code points}, with {@code haki}, charged {@code charge}. */
    static com.hexhaki.piece.clash.Attack attack(com.hexhaki.piece.clash.Attack.Weight weight, double hit, double mastery, int points,
                                                 com.hexhaki.piece.clash.Attack.Haki haki, double charge) {
        return com.hexhaki.piece.clash.Attack.melee(new Blow(Kind.FIST, 0, 5, 3.3, hit, haki.armed(), 0), weight, charge, mastery, points, haki,
            null, 0, 0, 1);
    }

    static com.hexhaki.piece.clash.Attack blow(com.hexhaki.piece.clash.Attack.Weight weight, double mastery, int strength, com.hexhaki.piece.clash.Attack.Haki haki) {
        return com.hexhaki.piece.clash.Attack.melee(new ClashRules.Blow(ClashRules.Kind.FIST, 0, 4, 3.0, 5.0, haki.armed(), 0), weight, 0.0, mastery, strength,
            haki, com.hexhaki.piece.clash.Attack.Look.PLAIN, 0, 0, 1);
    }

    /** How mighty a clash is: both must be great, the heavier their blows the more of it shows; all it does to the clash grows and is bounded. */
    static void might() {
        var light = com.hexhaki.piece.clash.Attack.Weight.LIGHT;
        var ultimate = com.hexhaki.piece.clash.Attack.Weight.ULTIMATE;
        var none = com.hexhaki.piece.clash.Attack.Haki.NONE;
        var conqueror = com.hexhaki.piece.clash.Attack.Haki.CONQUEROR;
        var beginner = blow(light, 0.0, 0, none);
        var master = blow(light, 1.0, 100, conqueror);
        var strongest = blow(ultimate, 1.0, 100, conqueror);
        Check.that(Math.abs(ClashMight.greatness(beginner, 0.0)) < 1.0E-9 && Math.abs(ClashMight.greatness(master, 0.0) - 1.0) < 1.0E-9,
            "a beginner is 0, a master 1");
        Check.that(ClashMight.greatness(master, 2.0) > ClashMight.greatness(master, 1.0) && ClashMight.greatness(master, 1.0) > 1.0
            && ClashMight.greatness(master, 1.0E9) <= ClashMight.MOST, "Legend ranks raise it, bounded");
        Check.that(ClashMight.greatness(beginner, 5.0) == 0.0, "a Legend's ranks show only with the Haki on");
        Check.that(ClashMight.of(beginner, 0, beginner, 0) == 0.0F && ClashMight.of(master, 3, beginner, 0) == 0.0F, "a Legend that swats a beginner makes no spectacle");
        double jabs = ClashMight.of(master, 0, master, 0);
        double full = ClashMight.of(strongest, 0, strongest, 0);
        Check.that(jabs > ClashMight.HEAVES && jabs < full && Math.abs(full - 1.0) < 1.0E-6, "two masters' M1s heave the ground, their ultimates more (" + jabs + ", " + full + ")");
        double half = ClashMight.of(blow(light, 0.3, 20, com.hexhaki.piece.clash.Attack.Haki.ARMAMENT), 0, blow(light, 0.3, 20,
            com.hexhaki.piece.clash.Attack.Haki.ARMAMENT), 0);
        Check.that(half > ClashMight.SHAKES && half < ClashMight.HEAVES + 0.2 && half < jabs, "two on their way up lie between (" + half + ")");
        for (double m = 0.0; m < 3.0; m += 0.1) {
            double n = m + 0.1;
            Check.that(ClashMight.size(n) >= ClashMight.size(m) && ClashMight.further(n) >= ClashMight.further(m) && ClashMight.debris(n) >= ClashMight.debris(m)
                && ClashMight.shakeReach(1.2F, n) >= ClashMight.shakeReach(1.2F, m) && ClashMight.shakeStrength(1.2F, n) >= ClashMight.shakeStrength(1.2F, m)
                && ClashMight.shakeTicks(n) >= ClashMight.shakeTicks(m) && ClashMight.heaved(n) >= ClashMight.heaved(m)
                && ClashMight.bubble(n) >= ClashMight.bubble(m) && ClashMight.burst(n) >= ClashMight.burst(m), "a mightier clash is never smaller (" + m + ")");
        }
        Check.that(ClashMight.further(9.0) < 1.6 && ClashMight.heaved(9.0) < 5.0 && ClashMight.shakeStrength(3.0F, 9.0) <= 1.5F && ClashMight.size(9.0) <= 3.01
            && ClashMight.hurled(9.0) < 1.35 && ClashMight.bubble(9.0) < 2.0, "and never out of hand");
        Check.that(ClashMight.further(0.0) == 1.0 && ClashMight.size(0.0) == 1.0 && ClashMight.bubble(0.0) == 1.0 && ClashMight.heaved(0.0) == 0.0,
            "two beginners' clash is as it was");
        Check.that(ClashMight.wills(1000, 1000) == 1.0 && ClashMight.wills(0, 4000) == 0.0 && ClashMight.wills(4000, 4000) == ClashMight.MOST, "wills by their weight");
        double reach = com.hexhaki.piece.haki.ConquerorClashRules.bubble(30.0) * ClashMight.bubble(9.0);
        Check.that(reach < 46.0, "the widest bubble stays a bubble (" + reach + ")");
        double near = com.hexhaki.piece.haki.ConquerorClashRules.bubble(5.0) * ClashMight.bubble(1.0);
        Check.that(near > 20.0, "two masters toe to toe stand in a great one (" + near + ")");
        for (double t = 0.0; t < 200.0; t += 0.5) {
            double held = com.hexhaki.piece.clash.ClashShake.size(t, -1.0, 1.0);
            Check.that(held > 0.9 && held <= com.hexhaki.piece.clash.ClashShake.MOST, "the view trembles as long as the two push (" + t + ": " + held + ")");
            Check.that(com.hexhaki.piece.clash.ClashShake.size(-1.0 - t, -1.0, 1.0) == 0.0 && com.hexhaki.piece.clash.ClashShake.size(60.0 + t, 28.0 + t, 1.0) == 0.0, "never before, never after");
        }
        Check.that(com.hexhaki.piece.clash.ClashShake.size(60.0, 0.0, 1.0) > 2.0 * com.hexhaki.piece.clash.ClashShake.size(60.0, -1.0, 1.0), "hardest as it breaks");
        Check.that(com.hexhaki.piece.clash.ClashShake.felt(0.0) == 1.0 && com.hexhaki.piece.clash.ClashShake.felt(40.0) > 0.5 && com.hexhaki.piece.clash.ClashShake.felt(200.0) == 0.0,
            "by everyone near, fading out");
    }

    /** The stones two mighty wills lift: none for the weak, none before the first is loose, off the ground, all gone at the end. */
    static void stones() {
        Check.that(com.hexhaki.piece.clash.WillStones.count(0.1) == 0 && com.hexhaki.piece.clash.WillStones.count(1.0) > com.hexhaki.piece.clash.WillStones.count(0.4)
            && com.hexhaki.piece.clash.WillStones.count(9.0) == com.hexhaki.piece.clash.WillStones.MOST, "as many as the wills are mighty");
        double[][] when = {{0, -1, 0}, {5, -1, 0}, {60, -1, 1}, {300, -1, 1}, {200, 5, 1}, {200, 35, 0}};
        for (double[] w : when) {
            int[] n = {0};
            boolean[] ok = {true};
            com.hexhaki.piece.clash.WillStones.draw((xyz, argb) -> {
                n[0]++;
                for (int i = 0; i < 12; i += 3) {
                    ok[0] &= Double.isFinite(xyz[i]) && xyz[i + 1] > -1.2 && xyz[i + 1] < 16.0 && Math.hypot(xyz[i], xyz[i + 2]) < 50.0;
                }
            }, 0, 0, 0, 14.0, 1.6, w[0], w[1], 7, null, null);
            Check.that(ok[0] && n[0] > 0 == (w[2] > 0) && n[0] <= 6 * com.hexhaki.piece.clash.WillStones.MOST, "stones at " + w[0] + ", " + w[1] + " (" + n[0] + ")");
        }
        double[] a = new double[5];
        double[] b = new double[5];
        for (int k = 0; k < 40; k++) {
            for (double age = 20.0; age < 200.0; age += 1.0) {
                if (com.hexhaki.piece.clash.WillStones.stone(k, 7, 14.0, 1.0, age, -1.0, a) && com.hexhaki.piece.clash.WillStones.stone(k, 7, 14.0, 1.0, age + 0.5, -1.0, b)) {
                    Check.that(Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]) < 0.35, "a stone never leaps (" + k + " at " + age + ")");
                }
            }
            if (com.hexhaki.piece.clash.WillStones.stone(k, 7, 14.0, 1.0, 180.0, -1.0, a) && com.hexhaki.piece.clash.WillStones.stone(k, 7, 14.0, 1.0, 180.0, 0.0, b)) {
                Check.that(Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]) < 1.0E-6, "it is flung from where it hung");
            }
        }
    }

    /** The three outcomes, by the ratio of the two strengths; recoil, recovery and residual damage as the outcome says. */
    static void outcomes() {
        com.hexhaki.piece.clash.ClashOutcome.Kind equal = com.hexhaki.piece.clash.ClashOutcome.Kind.EQUAL;
        com.hexhaki.piece.clash.ClashOutcome.Kind dominant = com.hexhaki.piece.clash.ClashOutcome.Kind.DOMINANT;
        com.hexhaki.piece.clash.ClashOutcome.Kind overwhelming = com.hexhaki.piece.clash.ClashOutcome.Kind.OVERWHELMING;
        Check.that(com.hexhaki.piece.clash.ClashOutcome.classify(1.0) == equal && com.hexhaki.piece.clash.ClashOutcome.classify(1.14) == equal,
            "up to about 1.15: equal");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.classify(1.15) == dominant && com.hexhaki.piece.clash.ClashOutcome.classify(1.74) == dominant,
            "1.15 to 1.75: dominant");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.classify(1.75) == overwhelming && com.hexhaki.piece.clash.ClashOutcome.classify(9.0)
            == overwhelming, "beyond 1.75: overwhelming");
        Check.near(com.hexhaki.piece.clash.ClashOutcome.ratio(2.0, 4.0), 2.0, 1e-9, "the ratio is the stronger's over the weaker's");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.ratio(3.0, 0.0) < Double.POSITIVE_INFINITY, "always finite");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.winner(5.0, 5.2) == 0 && com.hexhaki.piece.clash.ClashOutcome.winner(6.0, 5.0) == 1
            && com.hexhaki.piece.clash.ClashOutcome.winner(5.0, 9.0) == -1, "an equal clash has no winner");
        // equal: both cancelled, no damage, both recoil a little and recover in 4 to 8 ticks
        int equalRecovery = com.hexhaki.piece.clash.ClashOutcome.recovery(equal, true);
        Check.that(equalRecovery >= 4 && equalRecovery <= 8 && equalRecovery == com.hexhaki.piece.clash.ClashOutcome.recovery(equal, false),
            "an equal clash: both recover in 4 to 8 ticks");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.residual(1.1) == 0.0, "an equal clash: no one takes the other's damage");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.push(equal, true) == com.hexhaki.piece.clash.ClashOutcome.push(equal, false)
            && com.hexhaki.piece.clash.ClashOutcome.push(equal, true) > 0.0 && com.hexhaki.piece.clash.ClashOutcome.push(equal, true) < 0.5,
            "both recoil slightly, alike");
        // dominant: the stronger recoils less and recovers sooner, the weaker takes 10 to 25%
        Check.that(com.hexhaki.piece.clash.ClashOutcome.push(dominant, true) < com.hexhaki.piece.clash.ClashOutcome.push(dominant, false)
            && com.hexhaki.piece.clash.ClashOutcome.recovery(dominant, true) < com.hexhaki.piece.clash.ClashOutcome.recovery(dominant, false),
            "dominant: the stronger recoils less and is free sooner");
        Check.near(com.hexhaki.piece.clash.ClashOutcome.residual(1.15), 0.10, 1e-9, "dominant at its least: 10%");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.residual(1.749) <= 0.25 && com.hexhaki.piece.clash.ClashOutcome.residual(1.749) > 0.24,
            "dominant at its most: 25%");
        // overwhelming: launched, bounded residual, never an endless sequence: up after DOWN, protected briefly
        Check.that(com.hexhaki.piece.clash.ClashOutcome.launched(overwhelming, false) && !com.hexhaki.piece.clash.ClashOutcome.launched(overwhelming,
            true) && !com.hexhaki.piece.clash.ClashOutcome.launched(dominant, false), "only the overwhelmed is launched");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.residual(1.75) >= 0.3 && com.hexhaki.piece.clash.ClashOutcome.residual(50.0) <= 0.45,
            "overwhelming: more, but bounded (30 to 45%)");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.DOWN <= 30 && com.hexhaki.piece.clash.ClashOutcome.PROTECT > 0,
            "the overwhelmed gets up within a second and a half, briefly protected");
        com.hexhaki.piece.clash.Attack heavy = attack(com.hexhaki.piece.clash.Attack.Weight.HEAVY, 20.0, 0.5, 0,
            com.hexhaki.piece.clash.Attack.Haki.NONE, 1.0);
        Check.that(com.hexhaki.piece.clash.ClashOutcome.residualDamage(heavy, 3.0) < heavy.hit() * 0.5
            && com.hexhaki.piece.clash.ClashOutcome.residualDamage(heavy, 1.3) < heavy.hit() * 0.25,
            "residual damage well under the attack's own (never the original's full damage)");
        // projectiles: comparable dissipate together; much stronger goes on only if it may, weaker, never more than it was
        Check.that(com.hexhaki.piece.clash.ClashOutcome.remaining(1.1, true) == 0.0, "comparable projectiles both dissipate");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.remaining(3.0, false) == 0.0, "a projectile that may not go on, does not");
        double left = com.hexhaki.piece.clash.ClashOutcome.remaining(3.0, true);
        Check.that(left > 0.3 && left < 1.0, "a much stronger penetrating one goes on, weaker (" + left + ")");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.remaining(1.2, true) == 0.0, "a little stronger: not enough left to go on");
        // beams: a struggle only for two that may, close in strength; the stronger presses in
        Check.that(com.hexhaki.piece.clash.ClashOutcome.struggle(1.0, true) == com.hexhaki.piece.clash.ClashOutcome.STRUGGLE_MOST
            && com.hexhaki.piece.clash.ClashOutcome.struggle(1.6, true) < com.hexhaki.piece.clash.ClashOutcome.STRUGGLE_MOST
            && com.hexhaki.piece.clash.ClashOutcome.struggle(1.8, true) == 0 && com.hexhaki.piece.clash.ClashOutcome.struggle(1.0, false) == 0,
            "beams struggle a moment when close; not when one overwhelms, never for others");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.press(1.0, 1.0) == 0.0 && com.hexhaki.piece.clash.ClashOutcome.press(1.5, 1.0) > 0.1,
            "an even struggle holds still; the stronger presses in");
        Check.that(com.hexhaki.piece.clash.ClashOutcome.power(5, 5, overwhelming) > com.hexhaki.piece.clash.ClashOutcome.power(5, 5, equal)
            && com.hexhaki.piece.clash.ClashOutcome.power(500, 500, overwhelming) <= ClashRules.MOST, "an overwhelming clash looks bigger, bounded");
    }

    /** Clash strength: bounded, diminishing, never raw damage alone; Haki counted once; no chance. */
    static void strength() {
        com.hexhaki.piece.clash.Attack.Haki none = com.hexhaki.piece.clash.Attack.Haki.NONE;
        com.hexhaki.piece.clash.Attack.Haki armament = com.hexhaki.piece.clash.Attack.Haki.ARMAMENT;
        com.hexhaki.piece.clash.Attack.Weight m1 = com.hexhaki.piece.clash.Attack.Weight.LIGHT;
        com.hexhaki.piece.clash.Attack.Weight heavyWeight = com.hexhaki.piece.clash.Attack.Weight.HEAVY;
        // a veteran's ordinary punch contests a beginner's heavy charged move
        double veteran = com.hexhaki.piece.clash.ClashStrength.of(attack(m1, 8.0, 1.0, 5000, none, 0.0), 1.0);
        double beginner = com.hexhaki.piece.clash.ClashStrength.of(attack(heavyWeight, 20.0, 0.0, 0, none, 1.0), 1.0);
        Check.that(com.hexhaki.piece.clash.ClashOutcome.of(veteran, beginner) == com.hexhaki.piece.clash.ClashOutcome.Kind.EQUAL,
            "a veteran's plain punch meets a beginner's heavy charged move evenly (" + veteran + " vs " + beginner + ")");
        double veteranArmed = com.hexhaki.piece.clash.ClashStrength.of(attack(m1, 8.0, 1.0, 5000, armament, 0.0), 1.0);
        Check.that(veteranArmed > beginner && com.hexhaki.piece.clash.ClashOutcome.of(veteranArmed, beginner)
            != com.hexhaki.piece.clash.ClashOutcome.Kind.OVERWHELMING, "with Armament the veteran edges it, without overwhelming it");
        // an equally progressed fighter's well-timed full charge has a meaningful advantage over a plain M1
        double charged = com.hexhaki.piece.clash.ClashStrength.of(attack(heavyWeight, 18.0, 0.5, 2000, none, 1.0), 1.0);
        double plain = com.hexhaki.piece.clash.ClashStrength.of(attack(m1, 5.0, 0.5, 2000, none, 0.0), 0.0);
        Check.that(com.hexhaki.piece.clash.ClashOutcome.of(charged, plain) == com.hexhaki.piece.clash.ClashOutcome.Kind.OVERWHELMING,
            "a well-timed full charge overwhelms a plain M1 (" + charged + " vs " + plain + ")");
        double quick = com.hexhaki.piece.clash.ClashStrength.of(attack(com.hexhaki.piece.clash.Attack.Weight.QUICK, 8.0, 0.5, 2000, none, 0.0), 1.0);
        Check.that(com.hexhaki.piece.clash.ClashOutcome.of(quick, plain) == com.hexhaki.piece.clash.ClashOutcome.Kind.DOMINANT,
            "a quick ability dominates a plain M1");
        // bounded, diminishing contributions
        Check.that(com.hexhaki.piece.clash.ClashStrength.mastery(1.0) == com.hexhaki.piece.clash.ClashStrength.MASTERY_MOST
            && com.hexhaki.piece.clash.ClashStrength.mastery(0.5) > 0.6 * com.hexhaki.piece.clash.ClashStrength.MASTERY_MOST
            && com.hexhaki.piece.clash.ClashStrength.mastery(2.0) == com.hexhaki.piece.clash.ClashStrength.MASTERY_MOST,
            "mastery: most of it by half, never past its bound");
        Check.that(com.hexhaki.piece.clash.ClashStrength.attribute(5000) <= com.hexhaki.piece.clash.ClashStrength.ATTRIBUTE_MOST + 1e-12
            && com.hexhaki.piece.clash.ClashStrength.attribute(99999) == com.hexhaki.piece.clash.ClashStrength.attribute(5000)
            && com.hexhaki.piece.clash.ClashStrength.attribute(2500) - com.hexhaki.piece.clash.ClashStrength.attribute(0)
            > com.hexhaki.piece.clash.ClashStrength.attribute(5000) - com.hexhaki.piece.clash.ClashStrength.attribute(2500),
            "attributes: diminishing, capped");
        Check.that(com.hexhaki.piece.clash.ClashStrength.damage(1000.0) == Math.pow(com.hexhaki.piece.clash.ClashStrength.DAMAGE_MOST,
            com.hexhaki.piece.clash.ClashStrength.DAMAGE_CURVE) && com.hexhaki.piece.clash.ClashStrength.damage(10.0)
            < 10.0 / com.hexhaki.piece.clash.ClashStrength.ORDINARY, "damage counts, far less than in a hit, and only so far");
        Check.that(com.hexhaki.piece.clash.ClashStrength.most() / com.hexhaki.piece.clash.ClashStrength.least() < 20.0,
            "the strongest attack of all is a bounded number of times the weakest");
        // Haki counted once: the attack's own damage is taken before Haki, the clash adds its bonus a single time
        double bare = com.hexhaki.piece.clash.ClashStrength.of(attack(m1, 5.0, 0.5, 0, none, 0.0), 1.0);
        double coated = com.hexhaki.piece.clash.ClashStrength.of(attack(m1, 5.0, 0.5, 0, armament, 0.0), 1.0);
        double ryou = com.hexhaki.piece.clash.ClashStrength.of(attack(m1, 5.0, 0.5, 0, com.hexhaki.piece.clash.Attack.Haki.RYOU, 0.0), 1.0);
        Check.near(coated / bare, 1.15, 1e-9, "Armament adds its share once");
        Check.near(ryou / bare, 1.25, 1e-9, "Ryou improves on Armament, once (never Armament's and Ryou's both)");
        Check.that(!com.hexhaki.piece.clash.ClashHooks.conquerorInfused(null), "the visual Conqueror's lightning alone is no infusion");
        // timing: met on its strike counts a little more; deterministic
        com.hexhaki.piece.clash.Attack jab = attack(m1, 5.0, 0.5, 0, none, 0.0);
        Check.that(com.hexhaki.piece.clash.ClashStrength.timing(jab, 5) == 1.0 && com.hexhaki.piece.clash.ClashStrength.timing(jab, 2) < 1.0,
            "met right on its strike: the best interception");
        Check.that(com.hexhaki.piece.clash.ClashStrength.of(jab, 5L) == com.hexhaki.piece.clash.ClashStrength.of(jab, 5L),
            "the same two attacks always weigh the same");
        Check.that(com.hexhaki.piece.clash.Attack.Weight.of(2.5) == m1 && com.hexhaki.piece.clash.Attack.Weight.of(11.0)
            == com.hexhaki.piece.clash.Attack.Weight.SIGNATURE && com.hexhaki.piece.clash.Attack.Weight.of(30.0)
            == com.hexhaki.piece.clash.Attack.Weight.ULTIMATE, "a move's role read off its damage by the budgets");
        Check.that(!com.hexhaki.piece.clash.Attack.Category.UTILITY.clashes() && !com.hexhaki.piece.clash.Attack.Category.AREA.clashes()
            && com.hexhaki.piece.clash.Attack.Category.BEAM.clashes(), "healing, movement and blasts never clash; beams do");
    }

    /** Swept collision: fast projectiles never pass through each other between ticks; the clash at the true meeting point. */
    static void sweeps() {
        // two bullets 4 blocks a tick, head on, crossing between two ticks (never within reach of each other at a tick's end)
        double[] a0 = {0, 1.5, 0};
        double[] a1 = {0, 1.5, 4};
        double[] b0 = {0, 1.5, 3};
        double[] b1 = {0, 1.5, -1};
        Check.that(Math.abs(a1[2] - b1[2]) > 1.0 && Math.abs(a0[2] - b0[2]) > 1.0, "(they are apart at both ends of the tick)");
        com.hexhaki.piece.clash.ClashSweep.Contact c = com.hexhaki.piece.clash.ClashSweep.spheres(a0, a1, 0.3, b0, b1, 0.3);
        Check.that(c != null, "fast projectiles crossing between ticks are caught");
        Check.near(c.z(), 1.5, 1e-6, "they meet where they actually touch (the middle of their paths here)");
        Check.near(c.t(), (3.0 - 0.6) / 8.0, 1e-6, "at the moment their surfaces touch");
        // unequal speeds: the meeting point is where they are, not halfway between their owners
        com.hexhaki.piece.clash.ClashSweep.Contact uneven = com.hexhaki.piece.clash.ClashSweep.spheres(new double[] {0, 1, 0}, new double[] {0, 1, 6},
            0.25, new double[] {0, 1, 7}, new double[] {0, 1, 6}, 0.25);
        Check.that(uneven != null && uneven.z() > 5.5, "a fast shot meets a slow one near the slow one (" + (uneven == null ? -1 : uneven.z()) + ")");
        // passing side by side: no clash; diverging: none
        Check.that(com.hexhaki.piece.clash.ClashSweep.spheres(a0, a1, 0.3, new double[] {2, 1.5, 3}, new double[] {2, 1.5, -1}, 0.3) == null,
            "passing two blocks apart: no clash");
        Check.that(com.hexhaki.piece.clash.ClashSweep.spheres(new double[] {0, 0, 0}, new double[] {0, 0, -3}, 0.3, new double[] {0, 0, 2},
            new double[] {0, 0, 5}, 0.3) == null, "flying apart: no clash");
        // in 3D: one shot from above, one from below, meeting in the air
        com.hexhaki.piece.clash.ClashSweep.Contact air = com.hexhaki.piece.clash.ClashSweep.spheres(new double[] {0, 20, 0},
            new double[] {0, 14, 0}, 0.3, new double[] {0, 10, 0}, new double[] {0, 16, 0}, 0.3);
        Check.that(air != null && air.y() > 14.0 && air.y() < 16.0, "aerial: shots meeting straight up and down");
        // a beam held still and a shot flying into it
        com.hexhaki.piece.clash.ClashSweep.Contact beam = com.hexhaki.piece.clash.ClashSweep.sphereCapsule(new double[] {3, 1, 5},
            new double[] {-3, 1, 5}, 0.3, new double[] {0, 1, 0}, new double[] {0, 1, 20}, 0.5);
        Check.that(beam != null && Math.abs(beam.z() - 5.0) < 1e-6 && beam.x() > 0.0 && beam.x() < 0.9, "a shot meets a beam at its edge");
        Check.that(com.hexhaki.piece.clash.ClashSweep.sphereCapsule(new double[] {3, 1, 25}, new double[] {-3, 1, 25}, 0.3,
            new double[] {0, 1, 0}, new double[] {0, 1, 20}, 0.5) == null, "past the beam's tip: nothing");
        // two beams head on: they meet between their tips' overlap
        com.hexhaki.piece.clash.ClashSweep.Contact beams = com.hexhaki.piece.clash.ClashSweep.capsules(new double[] {0, 1, 0},
            new double[] {0, 1, 12}, 0.5, new double[] {0, 1, 20}, new double[] {0, 1, 8}, 0.5);
        Check.that(beams != null && beams.z() > 8.0 && beams.z() < 12.0, "two beams head on meet where they overlap (" + (beams == null ? -1
            : beams.z()) + ")");
        // standing slashes (columns): heights that overlap meet, one over the other's head does not
        Check.that(com.hexhaki.piece.clash.ClashSweep.columns(new double[] {0, 3, 0}, new double[] {0, 3, 4}, 0.5, 3.0, new double[] {0, 3, 6},
            new double[] {0, 3, 2}, 0.5, 3.0) != null, "two standing slashes meet");
        Check.that(com.hexhaki.piece.clash.ClashSweep.columns(new double[] {0, 3, 0}, new double[] {0, 3, 4}, 0.5, 1.0, new double[] {0, 12, 6},
            new double[] {0, 12, 2}, 0.5, 1.0) == null, "one passing high over the other does not");
    }

    /** Physical clashes in 3D: facing with the full look, actual collision of the strikes, aerial and level alike. */
    static void strikes() {
        double[] a = {0, 1.2, 0};
        double[] b = {0, 1.2, 4};
        double[] toB = {0, 0, 1};
        double[] toA = {0, 0, -1};
        Check.that(com.hexhaki.piece.clash.ClashSweep.strikes(a, toB, 3.3, 0.45, b, toA, 3.3, 0.45) != null, "fist meets fist 4 blocks apart");
        com.hexhaki.piece.clash.ClashSweep.Contact mid = com.hexhaki.piece.clash.ClashSweep.strikes(a, toB, 3.3, 0.45, b, toA, 3.3, 0.45);
        Check.near(mid.z(), 2.0, 0.3, "between them");
        Check.that(com.hexhaki.piece.clash.ClashSweep.strikes(a, toB, 3.3, 0.45, b, new double[] {1, 0, 0}, 3.3, 0.45) == null,
            "one looking away: no clash (two near each other pressing attack is not enough)");
        Check.that(com.hexhaki.piece.clash.ClashSweep.strikes(a, toB, 2.0, 0.45, new double[] {0, 1.2, 7}, toA, 2.0, 0.45) == null,
            "out of reach: no clash");
        // aerial: one diving from above, looking down at the other looking up
        double[] high = {0, 6, 2};
        double[] down = {0, -4.8, 2};
        double[] up = {0, 4.8, 2};
        Check.that(com.hexhaki.piece.clash.ClashSweep.strikes(high, down, 4.5, 0.45, new double[] {0, 1.2, 0}, up, 4.5, 0.45) != null,
            "aerial: a diving strike meets one thrown up at it");
        // flat facing alone would say yes here: one far above, both looking level
        Check.that(com.hexhaki.piece.clash.ClashSweep.strikes(new double[] {0, 9, 0}, toB, 3.3, 0.45, new double[] {0, 1.2, 3}, toA, 3.3, 0.45)
            == null, "one high over the other, both looking level: their strikes never meet");
        Check.that(com.hexhaki.piece.clash.ClashSweep.faces(new double[] {0, -1, 1}, new double[] {0, 5, 0}, new double[] {0, 1, 4}),
            "facing is judged with the look's pitch");
        // the meeting of a fist and a longer blade, by their reaches
        com.hexhaki.piece.clash.ClashSweep.Contact uneven = com.hexhaki.piece.clash.ClashSweep.strikes(a, toB, 2.2, 0.45,
            new double[] {0, 1.2, 5}, toA, 4.6, 0.4);
        Check.that(uneven != null && uneven.z() < 2.5, "the fist meets the longer blade near the fist (" + (uneven == null ? -1 : uneven.z()) + ")");
    }

    /** Each interaction resolved once; landed attacks never clash afterwards; three fighters; bounded. */
    static void ledger() {
        com.hexhaki.piece.clash.ClashLedger l = new com.hexhaki.piece.clash.ClashLedger();
        long jab = com.hexhaki.piece.clash.ClashLedger.key(7, 105);
        Check.that(!l.spent(jab, 100), "a blow on its way is not spent");
        l.spend(jab, 105, 140);
        Check.that(l.spent(jab, 106) && !l.spent(jab, 141), "a blow that landed is spent: it never clashes afterwards (no damage undone)");
        Check.that(l.resolve(7, 9, 100, 101) && !l.resolve(9, 7, 100, 101), "a pair meets once, either way round");
        Check.that(l.resolved(7, 9, 101) && !l.resolved(7, 9, 102), "and is forgotten after");
        // three fighters: A and B clash; C's blow finds both spent
        long a = com.hexhaki.piece.clash.ClashLedger.key(1, 50);
        long b = com.hexhaki.piece.clash.ClashLedger.key(2, 50);
        l.spend(a, 50, 90);
        l.spend(b, 50, 90);
        Check.that(l.spent(a, 50) && l.spent(b, 50) && !l.spent(com.hexhaki.piece.clash.ClashLedger.key(3, 50), 50),
            "three at once: the third finds the first two's blows already resolved");
        Check.that(com.hexhaki.piece.clash.ClashLedger.key(1, 50) != com.hexhaki.piece.clash.ClashLedger.key(1, 51)
            && com.hexhaki.piece.clash.ClashLedger.key(1, 50) != com.hexhaki.piece.clash.ClashLedger.key(2, 50), "every blow its own key");
        for (int i = 0; i < 5000; i++) {
            l.spend(i, 0, i);
            l.resolve(i, i + 1, 0, i);
        }
        Check.that(l.size() <= 2 * com.hexhaki.piece.clash.ClashLedger.MOST, "bounded (" + l.size() + ")");
        // friendly fire: the clash sites take the foe test (FruitUtil.foe) before anything; a blade's rule unchanged
        Check.that(ClashRules.bladeWins(fist(false, 0), blade(false, 0)) && !ClashRules.bladeWins(fist(true, 0), blade(false, 0)),
            "a bare fist still needs Armament to meet a blade");
    }

    /** The clash's 3D look: finite, in budget, over in its life, both Ryou colours kept, each power's own. */
    static void mesh() {
        for (double might : new double[] {0.0, 0.3, 1.0, ClashMight.MOST}) {
            mesh(might);
        }
        Check.that(com.hexhaki.piece.clash.ClashMesh.ringReach(3.0F, com.hexhaki.piece.clash.ClashOutcome.Kind.OVERWHELMING)
            > com.hexhaki.piece.clash.ClashMesh.ringReach(1.2F, com.hexhaki.piece.clash.ClashOutcome.Kind.EQUAL), "the shockwave grows with the clash");
        Check.that(com.hexhaki.piece.client.fx.ClashCamera.parse("0.5") == 0.5 && com.hexhaki.piece.client.fx.ClashCamera.parse("9") == 1.5
            && com.hexhaki.piece.client.fx.ClashCamera.parse("-1") == 0.0 && com.hexhaki.piece.client.fx.ClashCamera.parse("x") == 1.0,
            "the camera intensity setting, bounded, its default when unreadable");
    }

    static void mesh(double might) {
        int[][] looks = {{0, 0}, {1, 1}, {3, 4}, {5, 6}, {7, 2}};
        for (com.hexhaki.piece.clash.ClashOutcome.Kind kind : com.hexhaki.piece.clash.ClashOutcome.Kind.values()) {
            for (int[] look : looks) {
                for (boolean ryou : new boolean[] {false, true}) {
                    com.hexhaki.piece.clash.ClashMesh.Clash c = new com.hexhaki.piece.clash.ClashMesh.Clash(0, 1.2, 6, 0.6, 0.2, 0.77, 2.2F, kind, 1,
                        true, true, look[0] == 1, ryou ? 0xFFE0242C : 0, ryou ? 0xFF2A7BFF : 0, com.hexhaki.piece.clash.Attack.Look.byCode(look[0]),
                        com.hexhaki.piece.clash.Attack.Look.byCode(look[1]), 1.2, 17, might, null);
                    int most = 0;
                    boolean red = false;
                    boolean blue = false;
                    for (double age = 0; age <= com.hexhaki.piece.clash.ClashMesh.life(c); age += 0.5) {
                        int[] n = {0};
                        boolean[] seen = {false, false};
                        boolean[] finite = {true};
                        com.hexhaki.piece.clash.ClashMesh.draw((xyz, argb) -> {
                            n[0]++;
                            for (double v : xyz) {
                                finite[0] &= Double.isFinite(v);
                            }
                            for (int col : argb) {
                                int rgb = col & 0xFFFFFF;
                                seen[0] |= rgb == 0xE0242C;
                                seen[1] |= rgb == 0x2A7BFF;
                            }
                        }, c, age);
                        Check.that(finite[0], "finite geometry");
                        most = Math.max(most, n[0]);
                        red |= seen[0];
                        blue |= seen[1];
                    }
                    Check.that(most > 50 && most < 9000, kind + " " + look[0] + "/" + look[1] + ": a clash in budget (" + most + " quads)");
                    if (ryou && look[0] == 0) {
                        Check.that(red && blue, kind + ": two Ryou users' colours both kept");
                    }
                    int[] after = {0};
                    com.hexhaki.piece.clash.ClashMesh.draw((xyz, argb) -> after[0]++, c, com.hexhaki.piece.clash.ClashMesh.life(c) + 0.5);
                    Check.that(after[0] == 0, "over once its life is past");
                }
            }
        }
    }

    static Blow fist(boolean armed, int ryou) {
        return new Blow(Kind.FIST, 10, 16, 3.3, 5.0, armed, ryou);
    }

    static Blow blade(boolean armed, int ryou) {
        return new Blow(Kind.BLADE, 12, 18, 4.5, 7.0, armed, ryou);
    }

    /**
     * 4.8.1 (the owner, item 28: "the blocks should be destroyed ... only stop when their momentum stops"): the clash's loser ploughs about
     * fifteen blocks of stone (the owner's own number), further through dirt, less through the hardest blocks, far in open air.
     */
    static void plough() {
        double speed = com.hexhaki.piece.haki.ConquerorClashRules.THROW_SPEED;
        double air = com.hexhaki.piece.haki.ConquerorClashRules.ploughed(speed, 0.0, 0.0);
        double stone = com.hexhaki.piece.haki.ConquerorClashRules.ploughed(speed, 1.5, 2.0);
        double dirt = com.hexhaki.piece.haki.ConquerorClashRules.ploughed(speed, 0.5, 2.0);
        double obsidian = com.hexhaki.piece.haki.ConquerorClashRules.ploughed(speed, 50.0, 2.0);
        Check.that(stone >= 12.0 && stone <= 18.0, "about fifteen blocks of stone ploughed (" + stone + ")");
        Check.that(dirt > stone && obsidian < stone && obsidian >= 4.0, "softer ground further, the hardest less (" + dirt + ", " + obsidian + ")");
        Check.that(air > dirt && air < 60.0, "far in open air, never forever (" + air + ")");
    }

    static void rules() {
        Blow a = fist(false, 0);
        Blow b = new Blow(Kind.KICK, 11, 15, 3.4, 6.0, false, 0);
        Check.that(ClashRules.meets(a, b, 13, 3.0, true, true), "two bare blows on their way, facing, in reach, meet");
        Check.that(!ClashRules.meets(a, b, 9, 3.0, true, true), "not before either sets out");
        Check.that(!ClashRules.meets(a, b, 17, 3.0, true, true), "not after one has landed (and its late tick)");
        Check.that(ClashRules.meets(a, b, 16, 3.0, true, true), "a tick late still meets");
        Check.that(!ClashRules.meets(a, b, 13, 3.0, true, false), "not when one looks away");
        Check.that(!ClashRules.meets(a, b, 13, 5.0, true, true), "not out of reach");
        Check.that(ClashRules.faces(1, 0, 3, 1), "looking at someone a little off the line faces them");
        Check.that(!ClashRules.faces(1, 0, -3, 0), "looking away does not");
        Check.that(!ClashRules.faces(0, 0, 3, 0), "looking straight up or down faces no one");
        Check.that(ClashRules.burst(fist(true, 0xFF33AAFF), blade(true, 0xFFFF3333)), "Ryou meeting Ryou bursts");
        Check.that(!ClashRules.burst(fist(true, 0xFF33AAFF), blade(true, 0)), "Ryou meeting plain Armament does not");
        Check.that(ClashRules.frameTicks(ClashRules.LEAST) == 2 && ClashRules.frameTicks(ClashRules.MOST) == 4,
            "the impact frame holds 2 ticks for a small clash, 4 for the hardest");
    }

    static void armament() {
        Check.that(!ClashRules.clashable(fist(false, 0), blade(false, 0)), "a bare fist cannot clash a blade");
        Check.that(ClashRules.bladeWins(fist(false, 0), blade(false, 0)), "the blade comes through a bare fist");
        Check.that(ClashRules.bladeWins(blade(true, 0), fist(false, 0)), "either way round");
        Check.that(ClashRules.clashable(fist(true, 0), blade(false, 0)), "with Armament on, the fist clashes the blade");
        Check.that(!ClashRules.bladeWins(fist(true, 0), blade(false, 0)), "and the blade does not simply win");
        Check.that(ClashRules.clashable(blade(false, 0), blade(false, 0)), "steel meets steel without Haki");
        Check.that(ClashRules.clashable(fist(false, 0), fist(false, 0)), "two bare fists always clash");
        // flights: a fruit's power meets anything flying at it head on (Storm Leg's air blade against a Fire Fist), the sword rule
        // holds between bare shots and blades
        com.hexhaki.piece.clash.Attack fireFist = com.hexhaki.piece.clash.Attack.flight(false, com.hexhaki.piece.clash.Attack.Weight.HEAVY,
            ClashRules.Kind.FIST, com.hexhaki.piece.clash.Attack.Look.FIRE, 0L, 30.0, 1.2, 1.0, 0.0, 0.0, 1.0, 0.5, 10,
            com.hexhaki.piece.clash.Attack.Haki.NONE, 0, 10.0, true);
        com.hexhaki.piece.clash.Attack stormLeg = com.hexhaki.piece.clash.Attack.flight(false, null, ClashRules.Kind.BLADE,
            com.hexhaki.piece.clash.Attack.Look.AIR, 0L, 30.0, 1.0, -1.0, 0.0, 0.0, 1.0, 0.5, 10, com.hexhaki.piece.clash.Attack.Haki.NONE, 0,
            10.0, false);
        com.hexhaki.piece.clash.Attack bareShot = com.hexhaki.piece.clash.Attack.flight(false, null, ClashRules.Kind.FIST,
            com.hexhaki.piece.clash.Attack.Look.AIR, 0L, 30.0, 1.0, -1.0, 0.0, 0.0, 1.0, 0.5, 10, com.hexhaki.piece.clash.Attack.Haki.NONE, 0,
            6.0, false);
        Check.that(ClashRules.flightsClash(stormLeg, fireFist) && ClashRules.flightsClash(fireFist, stormLeg),
            "Storm Leg's blade and a Fire Fist meet head on: a clash, never one passing through the other");
        Check.that(!ClashRules.flightsClash(stormLeg, bareShot), "a bare air shot against a blade's flight: the blade comes through");
        Check.that(com.hexhaki.piece.clash.Attack.Look.FIRE.elemental() && com.hexhaki.piece.clash.Attack.Look.MAGMA.elemental()
            && !com.hexhaki.piece.clash.Attack.Look.AIR.elemental() && !com.hexhaki.piece.clash.Attack.Look.STEEL.elemental(), "the fruits' powers");
        Check.that(!ClashRules.meets(fist(false, 0), blade(true, 0), 14, 3.0, true, true), "the blade's own Armament does not help the fist");
    }

    static void throwing() {
        float even = ClashRules.power(5.0, 5.0);
        Check.near(even, ClashRules.ORDINARY, 1e-6, "two ordinary blows make an ordinary clash");
        Check.that(ClashRules.power(0, 0) >= ClashRules.LEAST && ClashRules.power(500, 500) <= ClashRules.MOST, "power stays in range");
        Check.that(!ClashRules.quakes(even) && ClashRules.quakes(ClashRules.power(20, 20)), "only hard clashes shake the ground");
        double a = ClashRules.thrown(even, 1.0);
        Check.near(a, ClashRules.EVEN_PUSH, 1e-9, "an even clash throws both the even push");
        Check.that(ClashRules.thrown(even, 0.5) == 0.0, "twice as strong stands its ground");
        Check.that(ClashRules.thrown(even, 1.5) > a && ClashRules.thrown(even, 0.8) < a, "the weaker is thrown further, the stronger less");
        Check.that(ClashRules.overwhelmed(2.0) && !ClashRules.overwhelmed(1.9), "out-hit twice over, the weaker is flung");
        Check.that(ClashRules.stagger(3.0) > ClashRules.stagger(1.0), "and stunned longer");
        Check.that(ClashRules.lifted(1.0) > 0 && ClashRules.lifted(0.4) == 0.0, "lifted with the throw, not the one standing");
        Check.near(ClashRules.ratio(4.0, 8.0), 2.0, 1e-9, "the ratio is the other's over one's own");
    }

    /** 2.3.6: every move's blows, tick by tick. */
    static void windows() {
        Blow jab = new Blow(Kind.FIST, 0, 20, 3.0, 5.0, false, 0);
        Check.that(!ClashRules.onItsWay(jab, 19 - ClashRules.WINDUP) && ClashRules.onItsWay(jab, 20 - ClashRules.WINDUP),
            "a long wind-up is not coming until its last ticks");
        Check.that(ClashRules.WINDUP <= 4, "two blows meet only when both strike at about the same moment");
        for (StyleMove move : StyleMove.values()) {
            Hit[] hits = move.hits();
            for (int tick = 0; tick < move.duration(); tick++) {
                ClashBlows.Window w = ClashBlows.style(move, tick);
                Hit next = null;
                for (Hit hit : hits) {
                    if (tick <= hit.tick() + ClashRules.LATE) {
                        next = hit;
                        break;
                    }
                }
                if (next == null) {
                    Check.that(w == null, move + " has nothing on its way after its last blow (t" + tick + ")");
                    continue;
                }
                Check.that(w != null && w.lands() == next.tick(), move + " t" + tick + ": the next blow is the one on its way");
                Check.that(w.began() <= w.lands() && w.began() >= 0, move + " t" + tick + ": it sets out before it lands");
                Check.that(w.shot() == next.line() && (!w.shot() || w.began() == w.lands()), move + " t" + tick + ": a shot is on its way only as it flies");
                Check.that(w.kind() != Kind.BLADE, move + ": a style blow is bare");
                Check.near(w.reach(), next.reach(), 1e-9, move + ": as far as the blow reaches");
            }
        }
        Check.that(ClashBlows.style(StyleMove.SP_IRON, 5) == null, "Iron Body throws no blow to clash");
        Check.that(ClashBlows.kind(StyleMove.BL_POITRINE) == Kind.KICK && ClashBlows.kind(StyleMove.SP_FINGER_R) == Kind.FIST, "kicks and fists");
        ClashBlows.Window hachis = ClashBlows.style(StyleMove.BL_HACHIS, 15 + ClashRules.LATE);
        Check.that(hachis.began() == 15 && hachis.lands() == 15, "each kick of Premier Hachis sets out after the one before");
        for (SwordMove move : SwordMove.values()) {
            SwordMove.Cut[] cuts = move.cuts();
            for (int tick = 0; tick < move.duration(); tick++) {
                ClashBlows.Window w = ClashBlows.sword(move, tick, 4.0);
                boolean any = tick <= cuts[cuts.length - 1].to() + ClashRules.LATE;
                Check.that((w != null) == any, move + " t" + tick + ": a cut is on its way until the last one has passed");
                if (w != null) {
                    Check.that(w.kind() == Kind.BLADE && w.lands() >= w.began(), move + ": a blade's blow");
                }
            }
            double reach = ClashBlows.bladeReach(move.animation(), cuts[0].from() - 1, cuts[cuts.length - 1].to(), SwordRules.EXTEND_LONG, -1);
            Check.that(reach > 1.8 && reach < 4.9, move + ": the blade reaches across the ground as a blade does (" + reach + ")");
        }
        Check.that(ClashBlows.bladeReach("no such animation", 0, 5, 0.8, 2.5) == 2.5, "no path: the fallback reach");
        Check.that(ClashBlows.release(3, 3.0, 9.0) != null && ClashBlows.release(5, 3.0, 9.0) == null, "the charged cut is one blow");
        Check.that(ClashBlows.quick(8, 0.0, 9.0).reach() == ClashBlows.QUICK_REACH, "the quick draw is one blow along its run");
        Blow at = ClashBlows.style(StyleMove.SP_FINGER_R, 0).at(100, 4.0, true, 0xFF3366FF);
        Check.that(at.began() == 100 && at.lands() == 103 && at.armed() && at.ryou() == 0xFF3366FF && at.hit() == 4.0,
            "a window placed in the world at its move's start");
    }

    /** 2.3.6: where two blows meet. */
    static void meeting() {
        Blow fist = new Blow(Kind.FIST, 0, 5, 3.3, 5.0, true, 0);
        Blow sword = new Blow(Kind.BLADE, 0, 5, 4.6, 6.0, false, 0);
        Check.near(ClashRules.meeting(fist, fist, 3.0), 1.5, 1e-9, "two fists in reach meet in the middle");
        Check.near(ClashRules.meeting(sword, fist, 5.0), 2.5, 1e-9, "a fist and a blade both reaching the middle meet there");
        Check.near(ClashRules.meeting(sword, fist, 7.0), 3.7, 1e-9, "a fist meets the longer blade where the fist reaches");
        Check.near(ClashRules.meeting(fist, sword, 7.0), 3.3, 1e-9, "the same from the fist's side");
        Blow shot = new Blow(Kind.FIST, 5, 5, 18.0, 3.5, false, 0);
        Check.near(ClashRules.meeting(shot, fist, 12.0), 8.7, 1e-9, "a shot meets a fist at the fist");
        Check.near(ClashRules.meeting(shot, shot, 12.0), 6.0, 1e-9, "two shots meet in the middle");
        Blow little = new Blow(Kind.FIST, 0, 5, 1.0, 5.0, false, 0);
        double m = ClashRules.meeting(little, little, 3.0);
        Check.that(m >= 0.0 && m <= 3.0, "out of each other's reach, still somewhere between them");
    }

    /** 2.3.6: the impact frame's beats, on screen. */
    static void frame() {
        for (float power : new float[] {ClashRules.LEAST, ClashRules.ORDINARY, 2.0F, ClashRules.MOST}) {
            int ticks = ClashRules.frameTicks(power);
            Check.that(ImpactFrame.at(-0.1, 1280, 720, 640, 360, power, 0, 0, 7L).isEmpty(), "nothing before the clash");
            Check.that(ImpactFrame.at(ImpactFrame.length(power), 1280, 720, 640, 360, power, 0, 0, 7L).isEmpty(), "nothing once it is over");
            java.util.List<ImpactFrame.Batch> negative = ImpactFrame.at(0.0, 1280, 720, 640, 360, power, 0, 0, 7L);
            Check.that(negative.get(0).mode() == ImpactFrame.INVERT && negative.get(1).mode() == ImpactFrame.CONTRAST,
                "it opens on the view turned over, its contrast pushed");
            java.util.List<ImpactFrame.Batch> black = ImpactFrame.at(ticks * 0.6, 1280, 720, 640, 360, power, 0, 0, 7L);
            Check.that(black.stream().noneMatch(b -> b.mode() != ImpactFrame.BLEND) && (black.get(0).argb()[0] >>> 24) > 0xE0
                && (black.get(0).argb()[0] & 0xFFFFFF) < 0x101010, "then the black frame");
            java.util.List<ImpactFrame.Batch> release = ImpactFrame.at(ticks + 0.5, 1280, 720, 640, 360, power, 0, 0, 7L);
            Check.that(release.stream().allMatch(b -> b.mode() == ImpactFrame.BLEND) && (release.get(0).argb()[0] >>> 24) < 0x80,
                "then the view back, a fading flash");
            for (double age = 0; age < ImpactFrame.length(power); age += 0.25) {
                for (ImpactFrame.Batch b : ImpactFrame.at(age, 1280, 720, 300, 200, power, 0xFF2244, 0x22AAFF, 9L)) {
                    Check.that(b.count() % 3 == 0 && b.xy().length == b.count() * 2, "whole triangles");
                }
            }
        }
        boolean coloured = false;
        for (ImpactFrame.Batch b : ImpactFrame.at(2.0, 1280, 720, 640, 360, ClashRules.MOST, 0xFF2244, 0x22AAFF, 7L)) {
            for (int c : b.argb()) {
                coloured |= (c & 0xFFFFFF) == 0xFF2244 || (c & 0xFFFFFF) == 0x22AAFF;
            }
        }
        Check.that(coloured, "two Ryou users: the black frame's rays in both their colours");
        Check.that(!java.util.Arrays.equals(ImpactFrame.at(0.2, 1280, 720, 640, 360, 1.2F, 0, 0, 7L).get(2).xy(),
            ImpactFrame.at(0.6, 1280, 720, 640, 360, 1.2F, 0, 0, 7L).get(2).xy()), "the lines drawn afresh every half tick");
        Check.that(java.util.Arrays.equals(ImpactFrame.at(0.1, 1280, 720, 640, 360, 1.2F, 0, 0, 7L).get(2).xy(),
            ImpactFrame.at(0.3, 1280, 720, 640, 360, 1.2F, 0, 0, 7L).get(2).xy()), "and held through it");
        double[] eye = {0, 0, 0};
        double[] look = {0, 0, 1};
        double[] up = {0, 1, 0};
        double[] left = {1, 0, 0};
        double[] ahead = ImpactFrame.onScreen(new double[] {0, 0, 5}, eye, look, up, left, 70, 1280, 720);
        Check.near(ahead[0], 640, 1e-6, "straight ahead is the middle of the view (x)");
        Check.near(ahead[1], 360, 1e-6, "and (y)");
        double[] leftward = ImpactFrame.onScreen(new double[] {1, 1, 5}, eye, look, up, left, 70, 1280, 720);
        Check.that(leftward[0] < 640 && leftward[1] < 360 && leftward[2] == 1.0, "up and to the left is up and to the left on screen");
        double[] behind = ImpactFrame.onScreen(new double[] {0, 0, -5}, eye, look, up, left, 70, 1280, 720);
        Check.that(behind[2] == 0.0 && behind[0] == 640 && behind[1] == 360, "behind the eye: the middle of the view");
    }

    /** 2.3.6: two Ryou users' colours tearing out in a sphere. */
    static void burst() {
        java.util.List<com.hexhaki.piece.haki.Bolt> bolts = com.hexhaki.piece.haki.ClashBurst.bolts(1.6F, 0xFF2244, 0x22AAFF, 1.2, 42L);
        int count = com.hexhaki.piece.haki.ClashBurst.count(1.6F);
        Check.that(bolts.size() == count * 2, "each strand its black body and its rim");
        double reach = com.hexhaki.piece.haki.ClashBurst.reach(1.6F);
        Check.that(reach < com.hexhaki.piece.haki.ConquerorStorm.reach(0) / 4, "much smaller than the Conqueror's storm");
        boolean up = false;
        boolean down = false;
        for (int i = 0; i < bolts.size(); i++) {
            com.hexhaki.piece.haki.Bolt bolt = bolts.get(i);
            int strand = i / 2;
            int rim = (strand % 2 == 0 ? 0xFF2244 : 0x22AAFF);
            if (bolt.kind == com.hexhaki.piece.haki.Bolt.EDGE) {
                Check.that((bolt.color & 0xFFFFFF) == rim, "the strands in the two colours by turns");
            } else {
                Check.that(bolt.kind == com.hexhaki.piece.haki.Bolt.BODY && (bolt.color & 0xFFFFFF) == com.hexhaki.piece.haki.Bolt.body(rim),
                    "a black body with its colour's hint");
            }
            for (int k = 0; k < bolt.points.length; k += 3) {
                double r = Math.sqrt(bolt.points[k] * bolt.points[k] + bolt.points[k + 1] * bolt.points[k + 1] + bolt.points[k + 2] * bolt.points[k + 2]);
                Check.that(r <= reach + 3.0, "within its reach");
                Check.that(bolt.points[k + 1] >= -1.2, "never under the ground");
                up |= bolt.points[k + 1] > 2.0;
                down |= bolt.points[k + 1] < -1.0;
            }
        }
        Check.that(up && down, "out in every direction: up into the air and down onto the ground");
        Check.that(com.hexhaki.piece.haki.ClashBurst.bolts(1.6F, 0xFF2244, 0x22AAFF, 1.2, 42L).get(3).points[4]
            == bolts.get(3).points[4], "the same clash, the same bolts");
    }

    /** 2.3.6: the recoils, the sound. */
    static void recoils() throws Exception {
        java.nio.file.Path anims = java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation");
        Check.that(ClashRules.RECOIL == com.hexhaki.piece.sword.SwordAnims.CLASH_TICKS
            && com.hexhaki.piece.sword.SwordAnims.duration(com.hexhaki.piece.sword.SwordAnims.CLASH) == ClashRules.RECOIL,
            "a blade's recoil lasts as long as a fist's");
        Check.that(ClashRules.RECOIL <= ClashRules.STAGGER, "the recoil is over by the end of the stagger");
        for (com.hexhaki.piece.style.FightingStyle style : com.hexhaki.piece.style.FightingStyle.values()) {
            if (!style.choice() || style.sword() || style == com.hexhaki.piece.style.FightingStyle.BRAWLER) {
                continue; // 3.5.8: Iron Fist's blows are its own (server/IronFist), thrown outside the style clashes
            }
            java.nio.file.Path file = anims.resolve(ClashRules.recoil(style) + ".json");
            Check.that(java.nio.file.Files.exists(file), style + ": its recoil");
            String json = java.nio.file.Files.readString(file);
            Check.that(json.contains("\"endTick\": " + ClashRules.RECOIL), style + ": its recoil lasts the stagger");
        }
        Check.that("sword_clash".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.CLASH)),
            "a blade's recoil");
        java.nio.file.Path dir = java.nio.file.Path.of("src/main/resources/assets/hexhaki/sounds/piece/clash");
        String json = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        String sources = java.nio.file.Files.readString(dir.resolve("SOURCES.txt"));
        Check.that(json.contains("\"" + ClashRules.SOUND + "\": {") && lang.contains("\"subtitles.hexhaki." + ClashRules.SOUND + "\""),
            "the clash's sound event and its subtitle");
        for (int i = 1; i <= 4; i++) {
            java.nio.file.Path file = dir.resolve("impact" + i + ".ogg");
            byte[] data = java.nio.file.Files.readAllBytes(file);
            Check.that(json.contains("\"hexhaki:piece/clash/impact" + i + "\""), file.getFileName() + ": played");
            Check.that(data.length > 4 && data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S', file.getFileName() + ": Ogg");
            Check.that(sources.contains("impact" + i + ".ogg: "), file.getFileName() + ": credited");
        }
    }
    /**
     * THE WILL OF BATTLE, stage 7: every clashable projectile in the game joins the clashes (server/ClashFlights): it opens its flight as
     * it sets out, sweeps every step before it hurts anything, stops where it lost a clash harming no one (its burst only, the
     * Conqueror's lightning out of it) and closes its flight when it ends; what is left of it after going on through a weaker one is what
     * it deals.
     */
    static void flights() throws Exception {
        String[] files = {"LucciMoves", "AwakenedMoves", "UshiMoves", "SixPowers", "ItoMoves", "SupaMoves", "MochiMoves", "IronFist",
            "HieMoves", "MaguMoves", "AirServer", "HakiSlashes"};
        for (String name : files) {
            String src = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/" + name + ".java"));
            Check.that(src.contains("ClashFlights.shot(") || src.contains("ClashFlights.open("), name + ": its projectile opens a flight");
            Check.that(src.contains("ClashFlights.sweep("), name + ": every step swept before it hurts anything");
            Check.that(src.contains("ClashFlights.close("), name + ": its flight closed when it ends");
            Check.that(src.contains("met.stopped()") && src.contains("met.at()"), name + ": stopped where it met");
        }
        String flights = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ClashFlights.java"));
        Check.that(flights.contains("public static Flight shot(") && flights.contains("PvpDamage.tier(player)"),
            "one helper for every fruit's and style's shot: mastery, points and the Haki truly on it, counted once");
    }
}
