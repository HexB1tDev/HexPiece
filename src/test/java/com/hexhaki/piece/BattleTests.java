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

import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.pvp.CrowdRules;
import com.hexhaki.piece.pvp.PvpRules;
import com.hexhaki.piece.style.ActionGate;
import com.hexhaki.piece.style.PresetKeys;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The Will of Battle's core: the secondary preset's input ownership and the shared combat-action state (hybrid combat), the PvP damage
 * layer (Haki as one multiplier, diminishing progression, PvE untouched) and the shared hard-control resistance.
 */
public final class BattleTests {
    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        presetKey();
        presets();
        ownership();
        wiring();
        gate();
        returns();
        haki();
        undo();
        progression();
        matchups();
        layer();
        ladder();
        recovery();
        guard();
        doors();
        observation();
        burst();
        Check.done("BattleTests");
    }

    // ------------------------------------------------------------------------------------------------------ hybrid combat

    /** Effective preset = primary preset, turned over while the modifier is held; both directions; R's preset never changed by it. */
    static void presets() {
        PresetKeys k = new PresetKeys();
        k.primary(true); // Iron Fist selected
        Check.that(k.styleNow(), "the Style preset reaches the style");
        k.modifier(true);
        Check.that(!k.styleNow() && k.stylePrimary(), "Alt held: the fruit's moves, the primary still the style");
        k.modifier(false);
        Check.that(k.styleNow(), "Alt let go: the style again at once");
        k.primary(false); // Gura Gura selected
        Check.that(!k.styleNow(), "the Fruit preset reaches the fruit");
        k.modifier(true);
        Check.that(k.styleNow() && !k.stylePrimary(), "Alt held: the style's moves, the primary still the fruit");
        k.modifier(false);
        Check.that(!k.styleNow(), "Alt let go: the fruit again");
    }

    /** Every key owned from its press to its release, whatever the modifier and R do meanwhile (section 5's example, step by step). */
    static void ownership() {
        PresetKeys k = new PresetKeys();
        k.primary(true); // 1. Iron Fist primary
        k.modifier(true); // 2. Alt held
        Check.that(k.key(PresetKeys.X, true) == PresetKeys.FRUIT, "3. X pressed with Alt: the fruit's charge");
        k.modifier(false); // 4. Alt let go, X still held
        Check.that(k.owner(PresetKeys.X) == PresetKeys.FRUIT, "5. the Gura charge keeps charging (X still the fruit's)");
        Check.that(k.key(PresetKeys.X, true) == PresetKeys.FRUIT, "... tick after tick");
        Check.that(k.key(PresetKeys.Z, true) == PresetKeys.STYLE, "a new key now is the style's");
        k.key(PresetKeys.X, false); // 6. X let go: its release is the fruit's (the owner was read before it was freed)
        Check.that(!k.held(PresetKeys.X) && k.owner(PresetKeys.X) == PresetKeys.STYLE, "7. new presses of X use Iron Fist");
        k.key(PresetKeys.Z, false);

        // Alt pressed after the ability key: the key stays the preset it was pressed in
        k.key(PresetKeys.C, true);
        k.modifier(true);
        Check.that(k.owner(PresetKeys.C) == PresetKeys.STYLE, "Alt after the key: the key stays the style's");
        Check.that(k.key(PresetKeys.V, true) == PresetKeys.FRUIT, "a key pressed now is the fruit's");
        Check.that(k.holds(PresetKeys.STYLE) && k.holds(PresetKeys.FRUIT), "several keys at once, each its own owner");
        k.release();

        // R pressed while charging: the charge is not handed to the other preset; the server keeps reaching the style until it is let go
        k.primary(false);
        k.modifier(true);
        k.key(PresetKeys.Z, true); // the style's charge through Alt from the Fruit preset
        k.modifier(false);
        Check.that(k.reachedThroughModifier(), "Alt let go mid-charge: the server still reaches the style (its release must land)");
        k.primary(true); // R to the Style preset
        k.primary(false); // and back
        Check.that(k.owner(PresetKeys.Z) == PresetKeys.STYLE && !k.styleLetGo(), "R mid-charge never moves the charge");
        k.key(PresetKeys.Z, false);
        Check.that(!k.reachedThroughModifier() && k.styleLetGo(), "let go: the style is no longer reached");

        // a screen, the window's focus lost, a death, a disconnect: every key let go at once (no stuck charge, no phantom input)
        k.modifier(true);
        k.key(PresetKeys.ATTACK, true);
        k.key(PresetKeys.N, true);
        k.release();
        Check.that(!k.modifier() && !k.holds(PresetKeys.STYLE) && !k.holds(PresetKeys.FRUIT), "everything let go together");
        Check.that(k.owner(PresetKeys.ATTACK) == PresetKeys.FRUIT, "the next M1 is the primary preset's");
    }

    /** The client and server wiring the pure state cannot show: keys, rebinding, players without a fruit, the panel, the server checks. */
    static void wiring() throws Exception {
        String keys = Files.readString(Path.of(SRC + "client/PieceKeys.java"));
        Check.that(keys.contains("new KeyMapping(\"key.hexpiece.secondary\", InputConstants.Type.KEYSYM, 342,")
            && keys.contains("event.register(SECONDARY)"), "Left Alt by default, in the Controls menu (any key or mouse button there)");
        String layout = Files.readString(Path.of(SRC + "client/KeyLayout.java"));
        Check.that(!layout.contains("SECONDARY"), "the new key is never reset with the layout: custom bindings are kept");
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        Check.that(lang.contains("\"key.hexpiece.secondary\""), "the key is named in Controls");
        String preset = Files.readString(Path.of(SRC + "client/SecondaryPreset.java"));
        Check.that(preset.contains("PieceKeys.SECONDARY.m_90857_()"), "read as bound now, every tick (a rebound key, keyboard or mouse)");
        Check.that(preset.contains("FruitClient.owned() || GearClientState.hasFruit;") && preset.contains("&& fruit() && !CombatMode.zoan()") && preset.contains("!CombatMode.zoan()")
            && preset.contains("!CombatMode.powersOff()"), "no secondary preset without a fruit, in a Zoan form or with the powers off");
        Check.that(preset.contains("minecraft.f_91080_ == null && minecraft.m_91302_()") && preset.contains("STATE.release()"),
            "a screen or a lost focus lets every key go");
        Check.that(preset.contains("twin.m_7249_(false)"), "a key the style owns never reaches the original's fruit slot on its letter");
        String hooks = Files.readString(Path.of(SRC + "client/PieceHooks.java"));
        Check.that(hooks.contains("SecondaryPreset.fruitLive()"), "the original's fruit keys ask who owns the key (M1 and M2 per button)");
        String hud = Files.readString(Path.of(SRC + "client/AbilityHud.java"));
        Check.that(hud.contains("boolean combat = SecondaryPreset.styleNow();"), "the board shows which page the keys reach now");
        String mode = Files.readString(Path.of(SRC + "client/CombatMode.java"));
        Check.that(mode.contains("SecondaryPreset.styleHolds()") && mode.contains("leaving = true"),
            "R's change away from the style waits on the server until the style's held keys are let go");
        String style = Files.readString(Path.of(SRC + "server/StyleServer.java"));
        Check.that(style.contains("public static void secondary(ServerPlayer player, boolean held)") && style.contains("!Transformed.zoan(player)")
            && style.contains("!Powers.off(player)"), "the server checks the style is the player's to reach (no new unchecked path)");
        Check.that(style.contains("if (!CombatActions.styleMay(player))"), "every style press asks the shared combat-action state");
        Check.that(!style.substring(style.indexOf("public static void secondary(")).substring(0, 600).contains("ready."),
            "the modifier never touches a cooldown");
        String sword = Files.readString(Path.of(SRC + "server/SwordServer.java"));
        Check.that(sword.contains("action == C2SSword.RELEASE && state.chargeStart >= 0"), "a charge that can no longer be thrown is given up");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("\"com/hexhaki/piece/server/CombatActions\", \"fruitAction\", 1"),
            "every fruit action passes the shared combat-action state");
    }

    /** Recovery: quick blows hand over at once, committed ones hold on; holds and startups; releases always pass. */
    static void gate() {
        Check.that(ActionGate.transition(12, 0, 3, 0) == 5, "a jab hands over 2 ticks after it lands");
        Check.that(ActionGate.transition(40, 0, 20, 3) == 32, "a finisher holds on 12 ticks after it lands");
        Check.that(ActionGate.transition(20, 0, 15, 3) == 20, "never past the move's end");
        Check.that(ActionGate.transition(20, 12, 3, 0) == 12, "never before its own cancel point");
        Check.that(!ActionGate.fruitMay(104, 100, 5, false) && ActionGate.fruitMay(105, 100, 5, false), "the fruit waits for the hand-over");
        Check.that(!ActionGate.fruitMay(500, -1, 0, true), "a held style key (a charge) never hands over");
        Check.that(ActionGate.fruitMay(500, -1, 0, false), "nothing under way: the fruit acts at once");
        Check.that(!ActionGate.styleMay(103, 100, -1) && ActionGate.styleMay(106, 100, -1), "the style waits out a fruit move's startup");
        Check.that(!ActionGate.styleMay(150, 100, 100), "a held fruit key (a charge) holds the style back");
        Check.that(ActionGate.styleMay(100 + ActionGate.HOLD_MOST, 100, 100), "a release lost on the way never locks the style for good");
        Check.that(ActionGate.press(0) && ActionGate.press(2) && ActionGate.press(3) && ActionGate.letGo(1) && ActionGate.letGo(4)
            && !ActionGate.press(1) && !ActionGate.press(4), "presses are gated, releases always pass");
    }

    // ------------------------------------------------------------------------------------------------------ PvP damage

    static final PvpRules.Curves C = PvpRules.Curves.DEFAULT;

    static void returns() {
        Check.near(PvpRules.returns(0, 3), 0, 1e-9, "no points, no gain");
        Check.near(PvpRules.returns(1, 3), 1, 1e-9, "every point, all of it");
        Check.that(PvpRules.returns(0.5, 3) > 0.75 && PvpRules.returns(0.5, 3) < 0.85, "half the points give about 80%");
        Check.near(PvpRules.returns(0.5, 0), 0.5, 1e-9, "bend 0: a straight line");
        double last = -1;
        for (int i = 0; i <= 20; i++) {
            double r = PvpRules.returns(i / 20.0, 3);
            Check.that(r > last, "the curve always rises");
            last = r;
        }
    }

    /** 20 damage: 20, 24, 27, 30 at comparable mastery; never 20 x 1.2 x 1.35 x 1.5; mastery counts; the coat must be on. */
    static void haki() {
        Check.near(20 * PvpRules.haki(C, PvpRules.Haki.NONE, 5000, 5000), 20, 1e-9, "no Haki: 20");
        Check.near(20 * PvpRules.haki(C, PvpRules.Haki.ARMAMENT, 1000, 0), 24, 1e-9, "Armament: 24");
        Check.near(20 * PvpRules.haki(C, PvpRules.Haki.RYOU, 1000, 0), 27, 1e-9, "Ryou: 27");
        Check.near(20 * PvpRules.haki(C, PvpRules.Haki.CONQUEROR, 1000, 1000), 30, 1e-9, "Ryou with the Conqueror's infusion: 30");
        Check.that(PvpRules.haki(C, PvpRules.Haki.CONQUEROR, 5000, 5000) <= 1.5 + 1e-9, "never stacked (never 20 x 1.2 x 1.35 x 1.5)");
        Check.near(PvpRules.haki(C, PvpRules.Haki.ARMAMENT, 0, 0), 1.1, 1e-9, "a fresh coat: half its bonus");
        Check.that(PvpRules.haki(C, PvpRules.Haki.ARMAMENT, 500, 0) < PvpRules.haki(C, PvpRules.Haki.ARMAMENT, 1000, 0),
            "Armament mastery counts");
        Check.near(PvpRules.haki(C, PvpRules.Haki.CONQUEROR, 1000, 0), PvpRules.haki(C, PvpRules.Haki.RYOU, 1000, 0), 1e-9,
            "the Conqueror's infusion grows from Ryou with the Conqueror's points");
        Check.that(PvpRules.tier(false, true, true) == PvpRules.Haki.NONE, "no coat, no Haki (the lightning alone gives nothing)");
        Check.that(PvpRules.tier(true, false, true) == PvpRules.Haki.ARMAMENT && PvpRules.tier(true, true, false) == PvpRules.Haki.RYOU
            && PvpRules.tier(true, true, true) == PvpRules.Haki.CONQUEROR, "the highest Haki on");
    }

    /** The original's generic Armament add and guard, taken back out of a PvP hit exactly (they never double the Haki tier). */
    static void undo() {
        float base = 20.0F;
        float flat = 0.75F + 0.65F * 4 + 1000 / 240.0F;
        float red = 0.42F;
        float after = (base + flat) * (1.0F - red);
        Check.near(PvpRules.undoOriginal(after, flat, red), base, 1e-4, "the attack's own 20 back");
        Check.near(PvpRules.undoOriginal(base, 0, 0), base, 1e-9, "nothing to undo without a coat");
        Check.that(PvpRules.undoOriginal(1.0F, 50.0F, 0) == 0.0F, "never below 0");
    }

    /** Offense and defense on one shared curve: equal investment, equal gain; finite at the extremes. */
    static void progression() {
        Check.near(PvpRules.offense(C, 0, 100), 1.0, 1e-9, "no points: as dealt");
        Check.near(PvpRules.offense(C, 100, 100), 2.5, 1e-9, "every point of Strength: 2.5 times at most (3 on a mob)");
        double top = raw(100, true);
        Check.that(top > 10, "Vitality and Armament's guard divide a mob's hit by " + top);
        Check.near(PvpRules.defense(C, raw(0, false), top), 1.0, 1e-9, "no defenses: none");
        Check.near(PvpRules.defense(C, top, top), 2.5, 1e-9, "every defense: 2.5 at most in PvP");
        Check.that(PvpRules.defense(C, raw(75, false), top) < PvpRules.defense(C, raw(75, true), top), "each defense counts");
        Check.near(PvpRules.health(C, 20), 1.0, 1e-9, "a fresh body's health as it is");
        Check.near(PvpRules.health(C, 1020), Math.sqrt(51), 1e-9, "1020 health lasts sqrt(51) times as long as 20 (not 51)");
        Check.that(PvpRules.health(C, 500) < PvpRules.health(C, 1020), "more Vitality always lasts longer");
        for (PvpRules.Haki h : PvpRules.Haki.values()) {
            Check.that(PvpRules.plainAdd(h) <= 6.0 && PvpRules.plainAdd(h) >= 0.0, "a coated bare fist hits a little harder: " + h);
        }
        Check.that(PvpRules.Kind.PLAIN.strong(true) && !PvpRules.Kind.PLAIN.strong(false), "Strength is in a punch thrown with Haki, not in one without");
        Check.that(PvpRules.Kind.FRUIT.strong(false) && PvpRules.Kind.STYLE.strong(false), "and in every fruit's move and ability");
    }

    /** Armament's guard at its best: what the original takes off a coated target's hit. */
    static final double GUARD = 0.42;

    static double raw(int vitality, boolean coated) {
        return ProgressRules.toughness(vitality) / (coated ? 1.0 - GUARD : 1.0);
    }

    /** Hits to fell an opponent, a mob's rules against the PvP layer (balance measurements by effective health, section 10). */
    static double hits(boolean pvp, int strength, int vitality, boolean guarded, PvpRules.Haki tier) {
        double base = 6.0; // an ordinary blow
        double health = 20.0 + ProgressRules.health(vitality);
        double dealt = pvp ? PvpRules.resolve(C, base, strength, 100, tier, 1000, 0, raw(vitality, guarded), raw(100, true), health)
            : base * ProgressRules.strength(strength) * PvpRules.haki(C, tier, 1000, 0) / raw(vitality, guarded);
        return health / dealt;
    }

    static void matchups() {
        double beginner = hits(true, 0, 0, false, PvpRules.Haki.NONE);
        Check.near(beginner, 20.0 / 6.0 / PvpRules.EVEN, 1e-9, "beginner against beginner: twice as long as a mob of their health");
        double mid = hits(true, 50, 25, false, PvpRules.Haki.NONE);
        double end = hits(true, 100, 100, true, PvpRules.Haki.RYOU);
        Check.that(mid >= 10 && end >= 25 && end < 200, "midgame and endgame duels last, and end (" + mid + ", " + end + " ordinary blows)");
        // a veteran against a beginner: the veteran clearly ahead, the gap bounded
        double gap = hits(true, 0, 100, true, PvpRules.Haki.NONE) / hits(true, 100, 0, false, PvpRules.Haki.NONE);
        double pveGap = hits(false, 0, 100, true, PvpRules.Haki.NONE) / hits(false, 100, 0, false, PvpRules.Haki.NONE);
        Check.that(gap > 5, "the veteran keeps a clear advantage (" + gap + " times)");
        Check.that(gap < 100 && gap < pveGap / 20, "but the gap stays within reach (" + gap + " in PvP against " + pveGap + " by PvE's numbers)");
        // offensive against defensive builds: neither is immune, neither one-shots
        double offensiveOnDefensive = hits(true, 100, 100, false, PvpRules.Haki.NONE);
        Check.that(offensiveOnDefensive > 3 && offensiveOnDefensive < 400, "a tank lasts but falls to sustained pressure");
        // Haki users against players without Haki: an edge, never a multiplier of multipliers
        Check.near(hits(true, 100, 0, false, PvpRules.Haki.NONE) / hits(true, 100, 0, false, PvpRules.Haki.RYOU), 1.35, 1e-9,
            "Ryou: 35% more damage, nothing more");
        Check.near(hits(false, 100, 0, false, PvpRules.Haki.NONE) / hits(false, 100, 0, false, PvpRules.Haki.RYOU), 1.35, 1e-9,
            "the same on a mob: Ryou and Strength never add to each other's flat damage");
        // the heaviest ultimate at the top of everything
        double most = 60.0 * ProgressRules.strength(100) * PvpRules.haki(C, PvpRules.Haki.CONQUEROR, 1000, 1000);
        Check.that(most < 300, "a sixty-point ultimate with everything on it: " + most);
    }

    /** One resolution per damage instance, linear in the hit (a multi-hit's total scales as its sum); PvE never enters the layer. */
    static void layer() throws Exception {
        double whole = PvpRules.resolve(C, 30, 40, 100, PvpRules.Haki.ARMAMENT, 800, 0, 4, 40, 200);
        double parts = 0;
        for (int i = 0; i < 6; i++) {
            parts += PvpRules.resolve(C, 5, 40, 100, PvpRules.Haki.ARMAMENT, 800, 0, 4, 40, 200);
        }
        Check.near(parts, whole, 1e-9, "six hits of 5 resolve as one of 30 (multi-hits budget their total)");
        Check.near(PvpRules.armorFloor(C, 10, 1), 4, 1e-6, "armour lets through at least 40% of a PvP hit");
        Check.near(PvpRules.armorFloor(C, 10, 7), 7, 1e-6, "lighter armour as it is");
        String pvp = Files.readString(Path.of(SRC + "server/PvpDamage.java"));
        Check.that(pvp.contains("RESOLVING.containsKey(event)"), "a damage instance resolved once");
        Check.that(pvp.contains("attacker == null || attacker == target"), "a player's own damage is not PvP");
        Check.that(pvp.contains("StringKnight") && pvp.contains("AstralBody") && pvp.contains("BlockHomie") && pvp.contains("FleetShot"),
            "summons, constructs and ship guns are their player's");
        Check.that(pvp.contains("PvpRules.Kind.DOT") && pvp.contains("lingering(source)"), "a burn or chill left by a player is theirs");
        Check.that(!PvpRules.Kind.SUMMON.haki() && !PvpRules.Kind.DOT.haki() && pvp.contains("k.haki() ? haki(attacker) : 1.0"), "summons and burns carry no Haki");
        String progress = Files.readString(Path.of(SRC + "server/ProgressServer.java"));
        int branch = progress.indexOf("if (PvpDamage.resolved(event)");
        Check.that(branch > 0 || progress.contains("PvpDamage.resolved(event) ? PvpDamage.defend(event, target, amount)"),
            "a PvP hit takes the PvP layer's defenses, never both");
        Check.that(pvp.contains("PvpRules.undoOriginal(event.getAmount(), flat, guard)") && pvp.contains("ProgressRules.strength(strength) * haki"),
            "on a mob: the original's flat Haki add taken out, Strength and Haki counted once each");
        Check.that(progress.contains("ProgressRules.toughness("), "Vitality's toughness against everything else");
        String combat = Files.readString(Path.of(SRC + "server/StyleCombat.java"));
        Check.that(combat.contains("PvpDamage.style(source, PieceRules.masteryDamage(mastery))"),
            "a style's mastery factor (the Combat attribute again) is taken back out in PvP");
    }

    // ------------------------------------------------------------------------------------------------------ crowd control

    static final CrowdRules.Config CC = CrowdRules.Config.DEFAULT;

    /** 100, 65, 35, 10%, then immunity; mixed implementations share one ladder; repeated freezes, grabs, stun chains. */
    static void ladder() {
        CrowdRules.Track t = new CrowdRules.Track();
        long now = 1000;
        int[] got = new int[5];
        for (int i = 0; i < 5; i++) {
            got[i] = CrowdRules.apply(CC, t, now, 60);
            now += 20; // each 20 ticks after the last: inside the recovery window
        }
        Check.that(got[0] == 60 && got[1] == 39 && got[2] == 21 && got[3] == 6 && got[4] == 0, "60-tick stuns: 60, 39, 21, 6, immune");
        Check.that(CrowdRules.immune(t, now) && CrowdRules.apply(CC, t, now, 60) == 0, "immune for a while");
        Check.that(CrowdRules.apply(CC, t, 1080 + CC.immunity() + 1, 60) == 60, "after the immunity, full again");

        CrowdRules.Track same = new CrowdRules.Track();
        Check.that(CrowdRules.apply(CC, same, 10, 40) == 40 && CrowdRules.apply(CC, same, 10, 40) == 40
            && CrowdRules.apply(CC, same, 12, 30) == 30 && same.count() == 1, "one move reaching a body twice in a tick is one step");

        CrowdRules.Track grabs = new CrowdRules.Track();
        Check.that(CrowdRules.allow(CC, grabs, 0, 40), "a first grab lands");
        Check.that(CrowdRules.allow(CC, grabs, 50, 40), "a second (65%) lands whole");
        Check.that(!CrowdRules.allow(CC, grabs, 100, 40), "a third (35%) does not: a fixed hold is never cut to a sliver");
        Check.that(CrowdRules.apply(CC, grabs, 150, 60) == 6, "a stun after them takes the fourth step: freezes, grabs and stuns share it");
        Check.that(CrowdRules.apply(CC, new CrowdRules.Track(), 0, 600) == CC.longest(), "a 30-second stun lasts at most 5 in PvP");
    }

    static void recovery() {
        CrowdRules.Track t = new CrowdRules.Track();
        CrowdRules.apply(CC, t, 0, 40); // ends at 40
        CrowdRules.apply(CC, t, 60, 40); // 26 ticks, ends at 86
        Check.near(CrowdRules.next(CC, t, 86 + CC.recover() - 1), 0.35, 1e-9, "not yet recovered");
        Check.near(CrowdRules.next(CC, t, 86 + CC.recover()), 1.0, 1e-9, "6 seconds free of hard control: full again");
        Check.that(CC.recover() >= 100 && CC.recover() <= 160, "the recovery window is 5 to 8 seconds");
        Check.that(CrowdRules.apply(CC, new CrowdRules.Track(), 0, 0) == 0, "nothing asked, nothing given");
    }

    /** Guarding against a player: the front best, the back little; a perfect guard in its first ticks, close and in front only. */
    static void guard() throws Exception {
        Check.near(com.hexhaki.piece.pvp.GuardRules.kept(1.0, 20, 2, false), 0.2, 1e-6, "a held guard: a fifth of a frontal blow lands");
        Check.near(com.hexhaki.piece.pvp.GuardRules.kept(-1.0, 20, 2, false), 0.7, 1e-6, "from behind most of it lands");
        float flank = com.hexhaki.piece.pvp.GuardRules.kept(-0.2, 20, 2, false);
        Check.that(flank > 0.2F && flank < 0.7F, "the flanks between");
        Check.that(com.hexhaki.piece.pvp.GuardRules.kept(1.0, 2, 2, false) == 0.0F, "the perfect guard turns a close frontal blow aside");
        Check.that(com.hexhaki.piece.pvp.GuardRules.kept(1.0, com.hexhaki.piece.pvp.GuardRules.PERFECT, 2, false) > 0.0F,
            "only in its first ticks (held on, it never parries again)");
        Check.that(com.hexhaki.piece.pvp.GuardRules.kept(1.0, 1, 2, true) > 0.0F, "never a blast");
        Check.that(com.hexhaki.piece.pvp.GuardRules.kept(1.0, 1, 12, false) > 0.0F, "never a beam or a shot from afar");
        Check.that(com.hexhaki.piece.pvp.GuardRules.kept(-1.0, 1, 2, false) > 0.0F, "never from behind");
        String style = Files.readString(Path.of(SRC + "server/StyleServer.java"));
        Check.that(style.contains("PvpDamage.attacker(source, player) == null) {\n            return com.hexhaki.piece.pvp.GuardRules.FRONT;"),
            "a mob's blows are kept out as they always were");
    }

    /** Every hard control's door asks the ladder, after the bosses' guard; only a player held by a player climbs it. */
    static void doors() throws Exception {
        String[][] doors = {
            {"server/HakiFalls.java", "ticks = CrowdControl.hard(body, by, ticks);", "knocked down (Haki, slams, maces, Horo, Mochi, Uo...)"},
            {"server/ConquerorRelease.java", "ticks = CrowdControl.hard(body, null, ticks);", "stunned by a Conqueror's release"},
            {"server/HieFreeze.java", "ticks = CrowdControl.hard(body, owner, ticks);", "frozen in ice"},
            {"server/HieFreeze.java", "!CrowdControl.allow(body, owner, ticks)", "held in an Ice Ball"},
            {"server/MochiMoves.java", "ticks = CrowdControl.hard(body, player, ticks);", "stuck in mochi"},
            {"server/MochiMoves.java", "!CrowdControl.allow(aimed, player,", "lassoed in"},
            {"server/Knockdowns.java", "!CrowdControl.allow(body, null,", "rag-dolled"},
            {"server/GiantHold.java", "!CrowdControl.allow(held, player, GRAB_COUNTED)", "held in the Giant's fist"},
            {"server/PhoenixMoves.java", "!CrowdControl.allow(body, player, ticks)", "dragged by Blue Flames, spiralled up by the tornado"},
            {"server/PhoenixMoves.java", "return CrowdControl.allow(target, player, ticks);", "locked into Majestic Kick"},
            {"server/ItoMoves.java", "!CrowdControl.allow(target, player, PARASITE_TICKS)", "puppeted by Parasite"},
            {"server/ItoMoves.java", "CrowdControl.hard(body, player, WEB_BIND)", "wrapped in the thrown web"},
            {"server/NikaPistol.java", "!CrowdControl.allow(target, player,", "pinned by Dawn Pistol"},
        };
        for (String[] d : doors) {
            String src = Files.readString(Path.of(SRC + d[0]));
            int at = src.indexOf(d[1]);
            Check.that(at >= 0, d[0] + ": " + d[2] + " asks the shared hard-control ladder");
            Check.that(src.substring(Math.max(0, at - 1500), at).contains("BossGuard.immovable") || src.substring(at, at + 200)
                .contains("BossGuard"), d[0] + ": the bosses' guard is still at the door (" + d[2] + ")");
        }
        String cc = Files.readString(Path.of(SRC + "server/CrowdControl.java"));
        Check.that(cc.contains("if (!(body instanceof ServerPlayer target)") && cc.contains("return maker instanceof Player && maker != body;"),
            "only a player held by a player (or by a move whose maker is unknown) climbs the ladder: PvE untouched");
        Check.that(cc.contains("if (ticks <= 0 || !pvp(body, by)) {\n            return ticks;"), "anything else keeps its full length");
        Check.that(ProgressConfig.get().cap(Attribute.VITALITY) == 100, "a hundred points of Vitality");
    }

    /**
     * 6.7.1: no fighting style for a player. The fruit has Z to M; the Abilities' second page (a held blade's powers, Kingbreaker)
     * is reached by holding the secondary-preset key and let go back to the fruit, or is the only page with no fruit. A tap of R does
     * nothing for anyone, the Nika fruit's eater included; holding R turns the powers off and on.
     */
    static void presetKey() throws Exception {
        String mode = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/CombatMode.java"));
        Check.that(!mode.contains("static void tap(") && !mode.contains("switchMode"), "a tap of R does nothing");
        try (java.util.stream.Stream<java.nio.file.Path> all = java.nio.file.Files.walk(java.nio.file.Path.of("src/main/java"))) {
            for (java.nio.file.Path file : all.filter(p -> p.toString().endsWith(".java")).toList()) {
                String text = java.nio.file.Files.readString(file);
                Check.that(!text.contains("GearKeys.switchMode") && !text.contains("GearServerController.switchMode("),
                    "nothing switches the Nika fruit's keys away: " + file);
            }
        }
        String form = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/Transformed.java"));
        Check.that(form.contains("GearData.mode(player, com.hexhaki.devilfruit.data.AbilityMode.DEVIL_FRUIT);")
            && form.indexOf("fruitKeys(player);", form.indexOf("PlayerTickEvent event")) > 0, "the fruit's keys are its eater's from the bite on");
        Check.that(!mode.contains("if (on && FruitClient.owned() && !GearClientState.hasFruit) {"),
            "a kit fruit never takes the keys from the second page by R");
        String hand = mode.substring(mode.indexOf("static void handOver("), mode.indexOf("static void armament("));
        Check.that(!hand.contains("set(false)") && !hand.contains("switchMode"), "a fruit that arrives changes no page");
        String preset = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/SecondaryPreset.java"));
        Check.that(preset.contains("return stylePrimary() != STATE.modifier();") && preset.contains("return !styleNow() || fruitHolds();")
            && preset.contains("return CombatMode.on() || !fruit();"),
            "the secondary-preset key held reaches the second page; let go, the fruit again; with no fruit the second page is the keys'");
        Check.that(preset.contains("(CombatMode.styled() || secondPage(minecraft))")
            && preset.contains("return StyleInput.bladeInHand(minecraft) || com.hexhaki.piece.client.fist.KingFx.open();"),
            "the second page is there to reach with a blade in hand or Kingbreaker open");
        Check.that(mode.contains("new C2SPowers(off)"), "holding R still turns the powers off and on");
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        Check.that(!lang.contains("Change preset: Fruit / Style") && lang.contains("\"key.hexpiece.secondary\""),
            "the controls name R for the powers, the secondary-preset key for the other preset");
    }
    /**
     * Section 21: Visual Haki against another player is a strong defence, never immunity: its chance capped (higher with Future Sight),
     * each dodge paid for out of the Energy it burns; against everything else as its points say.
     */
    static void observation() throws Exception {
        Check.that(PvpRules.dodge(1.0, false, true) == PvpRules.DODGE_CAP && PvpRules.dodge(1.1, true, true) == PvpRules.DODGE_CAP_FUTURE,
            "a full Visual build dodges at most its cap of a player's blows");
        Check.that(PvpRules.dodge(0.2, false, true) == 0.2 && PvpRules.dodge(1.0, false, false) == 1.0, "under the cap and in PvE: as its points say");
        Check.that(PvpRules.DODGE_CAP < PvpRules.DODGE_CAP_FUTURE && PvpRules.DODGE_CAP_FUTURE < 0.75, "Future Sight a real advantage, never certainty");
        // a first pool of Energy holds a limited number of dodges: picking the moment matters
        double dodges = ProgressRules.energy(0) / com.hexhaki.piece.haki.HakiEnergy.dodge(0);
        Check.that(dodges >= 10 && dodges <= 50, "a first pool pays for a few dozen dodges at most: " + dodges);
        String obs = Files.readString(Path.of(SRC + "server/ObservationServer.java"));
        Check.that(obs.contains("PvpRules.dodge(") && obs.contains("EnergyServer.pay(") && obs.contains("Dodges.out("),
            "the dodge reads the cap and the cost; a blow's other hits while the body is out of its way cost nothing more");
    }

    // ------------------------------------------------------------------------------------------------------ the burst limit

    /** A timeline of {tick, damage} hits from one attacker on one target of {@code health}: what counts in all. */
    static double dealt(PvpRules.Burst b, double health, double[][] hits) {
        double pool = 0.0;
        double last = 0.0;
        double total = 0.0;
        for (double[] h : hits) {
            pool = PvpRules.drain(b, pool, h[0] - last);
            last = h[0];
            double[] r = PvpRules.burst(b, pool, h[1], health);
            total += r[0];
            pool = r[1];
        }
        return total;
    }

    /** Section 11: no persistent beam, explosion chain or stack of ultimates fells a player in a moment; an ordinary exchange is untouched. */
    static void burst() throws Exception {
        PvpRules.Burst b = PvpRules.Burst.DEFAULT;
        double health = 45.0;
        // an ordinary exchange: a five-blow combo and two skills over six seconds, every point of it counted
        double[][] duel = {{0, 1}, {6, 1}, {12, 1}, {18, 1}, {24, 1.5}, {60, 4}, {120, 4.5}};
        Check.near(dealt(b, health, duel), 14.0, 1e-9, "an ordinary exchange is not limited at all");
        // an ultimate worth 30% of the target and a combo after it: kept almost whole
        double[][] ult = {{0, 13.5}, {10, 1}, {16, 1}, {22, 1}, {28, 1}, {34, 1.5}};
        Check.that(dealt(b, health, ult) > 0.97 * 19.0, "an ultimate and a combo after it count in full: " + dealt(b, health, ult));
        // Maser Cannon's raw timeline (soru/MaserRules): the needle, the beam, the blasts where it strikes, on one target by what it strikes
        java.util.List<double[]> maser = new java.util.ArrayList<>();
        double raw = 0.0;
        for (int f = 0; f < com.hexhaki.piece.soru.MaserRules.FIRE; f++) {
            boolean swollen = com.hexhaki.piece.soru.MaserRules.swollen(f);
            int every = com.hexhaki.piece.soru.MaserRules.HURT_EVERY;
            if (f % every == (swollen ? com.hexhaki.piece.soru.MaserRules.NEEDLE % every : 0)) {
                maser.add(new double[] {f, swollen ? com.hexhaki.piece.soru.MaserRules.HURT : com.hexhaki.piece.soru.MaserRules.PRICK_HURT});
            }
            if (f == com.hexhaki.piece.soru.MaserRules.NEEDLE + 1) {
                maser.add(new double[] {f, com.hexhaki.piece.soru.MaserRules.IMPACT_HURT});
            } else if (f == com.hexhaki.piece.soru.MaserRules.FIRE - 1) {
                maser.add(new double[] {f, com.hexhaki.piece.soru.MaserRules.LAST_HURT});
            } else if (swollen && f % com.hexhaki.piece.soru.MaserRules.SPLASH_EVERY == 0) {
                maser.add(new double[] {f, com.hexhaki.piece.soru.MaserRules.SPLASH_HURT});
            }
        }
        for (double[] h : maser) {
            raw += h[1];
        }
        double m = dealt(b, health, maser.toArray(new double[0][]));
        Check.that(m < health && m > 0.6 * health, "a full Maser Cannon (" + raw + " raw) is devastating but never a one-shot from full health: " + m);
        Check.that(raw > 230.0, "Maser Cannon, for three souls, is the heaviest beam there is: " + raw);
        // the dragon's charged beam held on a target: 12 every 4 ticks for 70 ticks and the explosions at its end
        java.util.List<double[]> beam = new java.util.ArrayList<>();
        for (int t = 0; t < 70; t += 4) {
            beam.add(new double[] {t, 12});
        }
        for (int t = 0; t < 70; t += 6) {
            beam.add(new double[] {t + 0.5, 14.4});
        }
        beam.add(new double[] {70, 48});
        beam.sort((x, y) -> Double.compare(x[0], y[0]));
        double[][] whole = beam.toArray(new double[0][]);
        double[][] first = java.util.Arrays.stream(whole).filter(h -> h[0] < 30).toArray(double[][]::new);
        double d = dealt(b, health, first);
        Check.that(d < 0.9 * health, "the dragon's full beam (about 470 raw) leaves a player at full health standing after its first 1.5 seconds,"
            + " time to get out of it: " + d);
        Check.that(dealt(b, health, whole) < 1.2 * health, "and needs nearly all of it held on the target to fell one from full: "
            + dealt(b, health, whole));
        // a long fair duel: 2.5 a second for 40 seconds, all but a sliver of it counted
        double[][] fair = new double[40][];
        for (int i = 0; i < 40; i++) {
            fair[i] = new double[] {i * 20, 2.5};
        }
        Check.that(dealt(b, health, fair) > 0.98 * 100.0, "a long fair duel is untouched: " + dealt(b, health, fair));
        // staying in it still kills: the same beam kept up for ten seconds
        java.util.List<double[]> held = new java.util.ArrayList<>();
        for (int t = 0; t < 200; t += 4) {
            held.add(new double[] {t, 12});
        }
        Check.that(dealt(b, health, held.toArray(new double[0][])) > health, "a target that stays in a beam still falls");
        // the pool drains: the same ultimate four drain times later counts in full again
        double[] r = PvpRules.burst(b, 0.0, 40.0, health);
        double later = PvpRules.drain(b, r[1], b.tau() * 4.0);
        Check.near(PvpRules.burst(b, later, 5.0, health)[0], 5.0, 1e-9, "the pool drains back to nothing between fights");
        Check.that(PvpRules.burstShare(b, b.hard() + 1.0) == b.floor() && PvpRules.burstShare(b, 0.0) == 1.0, "the share runs from all to its floor");
        String pvp = Files.readString(Path.of(SRC + "server/PvpDamage.java"));
        Check.that(pvp.contains("event.setAmount(burst(p.attacker(), target, event.getAmount()));"),
            "the limit is laid on a PvP hit's final damage only (after armour), never on PvE");
        // Haki counts once, in server/PvpDamage: no move adds a bonus of its own for it
        try (java.util.stream.Stream<Path> files = Files.walk(Path.of(SRC + "server"))) {
            for (Path f : (Iterable<Path>) files.filter(x -> x.toString().endsWith(".java"))::iterator) {
                String src = Files.readString(f);
                Check.that(!java.util.regex.Pattern.compile("coated\\([^)]*\\) \\? [^:;]*\\* 1\\.\\d+F|coat \\? 1\\.\\d+F|Rules\\.HAKI\\b").matcher(src).find()
                    && !src.contains("ownHaki("), f.getFileName() + ": no Haki bonus of a move's own");
            }
        }
    }
}
