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

import com.hexhaki.data.HakiRank;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.npc.Guardian;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordRules.Act;
import com.hexhaki.piece.npc.WarlordRules.Blow;
import com.hexhaki.piece.npc.WarlordRules.Hit;
import com.hexhaki.piece.npc.WarlordRules.Stroke;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.pvp.PvpRules;
import com.hexhaki.piece.sword.BladeMastery;
import com.hexhaki.piece.sword.Grade;
import com.hexhaki.piece.world.Seas;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The great fights weighed: what a player of each sea can take and deal against what each great foe has and deals. A player here wears no
 * armour, uses no move and mends nothing: the plain string of a blade alone, landing {@link #ON_IT} of the time (half as often on the
 * legends, who fly and dive). A fight's measure is the share of the foe's blows that may land before the player falls.
 */
public final class FightTests {
    /** How much of the time a blade is on its foe: a warlord or a guardian, and a legend. */
    static final double ON_IT = 0.6;
    static final double ON_LEGEND = 0.4;
    /** What Minecraft's Hard makes of a foe's blow. */
    static final double HARD = 1.5;

    /** Someone who fights: their points in Strength, Vitality and Armament, Ryou learnt or not, their blade and their bond with it. */
    record Fighter(String name, int strength, int vitality, int armament, boolean ryou, Grade grade, int bond) {
        /** The damage it takes to fell them, their coat on. */
        double life() {
            int stage = ProgressRules.stage(true, this.ryou);
            return (20.0 + ProgressRules.health(this.vitality)) * ProgressRules.toughness(this.vitality) / (1.0 - HakiRank.of(stage).armamentReduction())
                * ProgressRules.armamentGuard(this.armament);
        }

        /** What their blade's string deals a second. */
        double deals() {
            double string = (6.0 + 6.0 + 5.5 + 5.5 + 6.5 + 6.0 + 10.0) / (9 + 9 + 9 + 9 + 10 + 10 + 15) * 20.0;
            double haki = PvpRules.haki(PvpRules.Curves.DEFAULT, this.ryou ? PvpRules.Haki.RYOU : PvpRules.Haki.ARMAMENT, ProgressRules.stage(true, this.ryou), 0);
            return string * this.grade.edge() * BladeMastery.damage(this.bond) * ProgressRules.strength(this.strength)
                * PvpRules.legend(haki, ProgressRules.armamentPower(this.armament));
        }
    }

    static final Fighter EAST = new Fighter("level 40", 10, 15, 5, false, Grade.RYO_WAZAMONO, 3);
    static final Fighter GRAND = new Fighter("level 120", 35, 45, 20, false, Grade.O_WAZAMONO, 5);
    static final Fighter NEW = new Fighter("level 250", 70, 80, 50, true, Grade.SAIJO_O_WAZAMONO, 8);
    static final Fighter MOST = new Fighter("every point", 100, 100, 100, true, Grade.SAIJO_O_WAZAMONO, 10);

    /** A great foe in one place: its health as a blade meets it, what it deals a second with every blow landing, its heaviest blow. */
    record Foe(String name, double health, double deals, double heaviest, double on) {
        /** Seconds {@code n} like {@code f} need to beat it. */
        double takes(Fighter f, int n) {
            return this.health * BossRules.toughness(n) / (f.deals() * n * this.on);
        }

        /** The share of its blows that may land on them before all {@code n} have fallen. */
        double lands(Fighter f, int n) {
            return f.life() * n / this.deals / this.takes(f, n);
        }
    }

    private FightTests() {
    }

    public static void main(String[] args) throws Exception {
        warlords();
        guardian();
        legends();
        dread();
        divided();
        Check.done("FightTests");
    }

    static void warlords() {
        Fighter[] theirs = {EAST, GRAND, NEW, NEW, NEW};
        for (int i = 0; i < Who.lords().size(); i++) {
            Foe foe = lord(Who.lords().get(i), 1.0, 1.0);
            fair(foe, theirs[i]);
        }
        for (Who who : Who.commanders()) {
            Foe foe = lord(who, 1.0, 1.0);
            most(foe);
            Check.that(foe.lands(GRAND, 1) >= 0.15 && foe.lands(EAST, 5) >= 0.2, said(foe, GRAND, 1) + ": an island is won by a crew of the sea it lies in");
        }
        Foe queen = lord(Who.VALERIA, 1.0, 1.0);
        Check.that(queen.takes(MOST, 1) >= 150.0 && queen.lands(MOST, 1) <= 0.6, said(queen, MOST, 1) + ": the strongest of them is still a fight for anyone");
    }

    static void guardian() {
        double[] far = {0.0, 14_000.0, 24_000.0};
        Fighter[] theirs = {EAST, GRAND, NEW};
        for (int i = 0; i < far.length; i++) {
            double worth = Seas.worth(far[i]);
            // a sweep, a slam (under it or on its shock), a stomp, half its gaze and a stone, one after another
            double a = Guardian.BLOW * worth * (1.15 + (1.9 + 0.8) / 2.0 + 0.85 + 0.55 * 3.5 + 1.35) / 5.0 / ((46 + 52 + 38 + 80 + 58) / 5.0 + 14.0) * 20.0;
            fair(new Foe("the guardian " + (int) far[i] + " out", Guardian.HEALTH * worth / Guardian.STONE, a, Guardian.BLOW * worth * 1.9, ON_IT), theirs[i]);
        }
    }

    static void legends() {
        double[] far = {5_000.0, 14_000.0, 19_000.0};
        Fighter[] theirs = {EAST, GRAND, NEW};
        for (int i = 0; i < far.length; i++) {
            for (Foe foe : new Foe[] {kraken(far[i], 0), dragon(far[i], 0)}) {
                Check.that(foe.lands(theirs[i], 1) >= 0.04 && foe.lands(theirs[i], 3) >= 0.18, said(foe, theirs[i], 3) + ": a legend, a fair fight for three of its own sea");
                Check.that(foe.heaviest * HARD < theirs[i].life() * 0.45, foe.name + ": no single blow is half of " + theirs[i].name + ", even on Hard");
                most(foe);
            }
        }
        most(kraken(Seas.FARTHEST, 0));
        most(dragon(Seas.FARTHEST, 0));
        Check.that(dragon(Seas.FARTHEST, 0).takes(MOST, 1) >= 180.0 && kraken(Seas.FARTHEST, 0).takes(MOST, 1) >= 240.0, "legends still: minutes of it for the strongest there is");
        Check.that(3.0F * BossRules.cannonDamage(BossRules.TENTACLE_HEALTH * Seas.legend(Seas.FARTHEST), true) >= BossRules.TENTACLE_HEALTH * Seas.legend(Seas.FARTHEST),
            "three balls fell a tentacle in every sea");
    }

    /** The Dread is meant to be more than anyone can take alone, and never more than five of the strongest can. */
    static void dread() {
        double last = 1.0E9;
        for (int d = 1; d <= Dread.DEEPEST; d++) {
            Foe foe = lord(Who.VALERIA, Dread.warlordHealth(Who.VALERIA.health, d) / Who.VALERIA.health, Dread.warlordBlow(Who.VALERIA.damage, d) / Who.VALERIA.damage);
            Check.that(foe.lands(MOST, 1) < last, "deeper is harder: " + said(foe, MOST, 1));
            last = foe.lands(MOST, 1);
            Check.that(foe.lands(MOST, 5) >= 0.05 && foe.heaviest < MOST.life() / 2.0, said(foe, MOST, 5) + ": at " + d + " five who know the fight win it");
        }
        Check.that(last < 0.1, "the deepest is not for one alone");
    }

    /** Foes past what Minecraft holds: no armour on any of them, and what is added to a blow divided as the blow is. */
    static void divided() throws Exception {
        for (String who : new String[] {"Kraken", "KrakenTentacle", "RedDragon", "Warlord", "Guardian"}) {
            String s = Files.readString(Path.of("src/main/java/com/hexhaki/piece/npc/" + who + ".java"));
            Check.that(!s.contains("Attributes.f_22284_") && !s.contains("Attributes.f_22285_"), who + " wears no armour: it would stop half of every divided blow");
        }
        String s = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/PvpDamage.java"));
        Check.that(s.contains("instanceof com.hexhaki.piece.boss.Vast") && s.contains("/ vast)"), "a bare fist's own share is divided as well");
    }

    // ---------------------------------------------------------------------------------------------------------------- the measure

    /** A foe against those of its own sea ({@code theirs}), alone and three together, and against someone with every point. */
    static void fair(Foe foe, Fighter theirs) {
        Check.that(foe.lands(theirs, 1) >= 0.08, said(foe, theirs, 1) + ": alone it can be done by whoever fights well");
        Check.that(foe.lands(theirs, 3) >= 0.18, said(foe, theirs, 3) + ": three of its own sea have a fair fight");
        Check.that(foe.heaviest * HARD < theirs.life() * 0.45, foe.name + ": no single blow is half of " + theirs.name + ", even on Hard");
        most(foe);
    }

    static void most(Foe foe) {
        Check.that(foe.lands(MOST, 1) / HARD >= 0.25, said(foe, MOST, 1) + ": with every point a quarter of its blows may land, even on Hard");
        Check.that(foe.takes(MOST, 1) <= 480.0, said(foe, MOST, 1) + ": never longer than eight minutes for them");
        Check.that(foe.heaviest * HARD < MOST.life() * 0.1, foe.name + ": its heaviest blow is under a tenth of them");
    }

    static String said(Foe foe, Fighter f, int n) {
        return String.format(java.util.Locale.ROOT, "%s against %d of %s: %.0f s, %.0f%% of its blows may land", foe.name, n, f.name, foe.takes(f, n), 100.0 * foe.lands(f, n));
    }

    static Foe kraken(double far, int depth) {
        double m = Seas.legendBlow(far) * Dread.blow(depth);
        double health = (BossRules.TENTACLES * BossRules.TENTACLE_HEALTH + BossRules.KRAKEN_HEALTH) * Seas.legend(far) * Dread.health(depth);
        double deals = (BossRules.SLAM_DAMAGE * 20.0 / BossRules.SLAM_EVERY + BossRules.INK_DAMAGE * 2.0 * 0.3 + BossRules.BUBBLE_DAMAGE / 10.0) * m;
        return new Foe("the Kraken " + (int) far + " out", health, deals, BossRules.BEAK_DAMAGE * m, ON_LEGEND);
    }

    static Foe dragon(double far, int depth) {
        double m = Seas.legendBlow(far) * Dread.blow(depth);
        double deals = (0.5 * BossRules.CLAW_DAMAGE * 20.0 / BossRules.CLAW_EVERY + 0.5 * BossRules.BITE_DAMAGE / 4.0 + 0.5 * BossRules.TAIL_DAMAGE * 20.0 / BossRules.TAIL_EVERY
            + BossRules.BREATH_DAMAGE * 2.0 * 0.25 + BossRules.CHARGE_DAMAGE / 45.0) * m;
        return new Foe("Pyrrhax " + (int) far + " out", BossRules.DRAGON_HEALTH * Seas.legend(far) * Dread.health(depth), deals, BossRules.CHARGE_DAMAGE * m, ON_LEGEND);
    }

    /** {@code who}, his health and blows so many times his table's, by ten minutes of the acts he would choose with his foe near and far. */
    static Foe lord(Who who, double health, double blows) {
        Random r = new Random(5);
        List<Act> acts = who.acts();
        double[] again = new double[acts.size()];
        double sum = 0.0;
        double heaviest = 0.0;
        double t = 0.0;
        while (t < 12_000.0) {
            int phase = t < 6_000.0 ? 1 : 2;
            double away = 1.0 + r.nextDouble() * 11.0;
            List<Integer> can = new ArrayList<>();
            int weights = 0;
            for (int i = 0; i < acts.size(); i++) {
                Act a = acts.get(i);
                if (!a.answer() && a.phase() <= phase && t >= again[i] && away >= a.least() && away <= a.most()) {
                    can.add(i);
                    weights += a.weight();
                }
            }
            if (can.isEmpty()) {
                t += 5.0;
                continue;
            }
            int roll = r.nextInt(weights);
            int pick = can.get(0);
            for (int i : can) {
                roll -= acts.get(i).weight();
                if (roll < 0) {
                    pick = i;
                    break;
                }
            }
            Act a = acts.get(pick);
            again[pick] = t + a.ticks() + a.rest();
            t += a.ticks() + who.pause * (phase == 2 ? WarlordRules.HASTE : 1.0);
            for (Stroke s : a.strokes()) {
                for (Blow b : s.blows()) {
                    if (b.hit() == Hit.GUARD || b.hit() == Hit.STEP || b.hit() == Hit.LEAP) {
                        continue;
                    }
                    double times = b.hit() == Hit.PRESS ? Math.floor((b.to() - b.at()) / s.speed() / WarlordRules.PRESSES) : 1.0;
                    sum += b.power() * times;
                    heaviest = Math.max(heaviest, b.power());
                }
            }
        }
        double cut = who.damage * blows;
        return new Foe(who.label, who.health * health, cut * sum / (t / 20.0), cut * heaviest, ON_IT);
    }
}
