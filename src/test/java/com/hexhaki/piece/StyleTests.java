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

import com.hexhaki.piece.style.BlowFeel;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.Slot;
import com.hexhaki.piece.style.StyleCombo;
import com.hexhaki.piece.style.StyleMove;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 2.1.1: the fighting styles' movesets, their animations, the string's chaining, renown and mastery numbers. */
public final class StyleTests {
    static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");

    public static void main(String[] args) throws Exception {
        movesets();
        animations();
        combo();
        rules();
        galaxy();
        powers();
        opMode();
        removed();
        tumble();
        air();
        show();
        hands();
        sixPowers();
        blackLeg();
        viewCalm();
        fightSounds();
        blowFeel();
        stylesOut();
        Check.done("StyleTests");
    }

    /**
     * 6.0.6: how a blow is felt (style/BlowFeel): a heavier blow holds the striker's clip as long or longer and throws the body further
     * back; the clip's pace holds it, makes the time up and never runs back or falls more than LAG_MOST behind; a blow is stepped
     * into only when the limb would fall short, over exactly the gap; the struck body snaps back on the first tick, trembles while held
     * and is upright again at the end; only a finisher knocks it down.
     */
    static void blowFeel() {
        Hit.Weight[] weights = Hit.Weight.values();
        for (int i = 1; i < weights.length; i++) {
            Check.that(BlowFeel.pause(weights[i]) >= BlowFeel.pause(weights[i - 1]), weights[i] + ": held as long as a lighter blow");
            Check.that(BlowFeel.lean(weights[i]) > BlowFeel.lean(weights[i - 1]), weights[i] + ": thrown further back");
            Check.that(BlowFeel.hold(weights[i]) > BlowFeel.hold(weights[i - 1]), weights[i] + ": held longer by the impact");
        }
        for (Hit.Weight w : weights) {
            Check.that(BlowFeel.knocksDown(w) == (w == Hit.Weight.FINISHER), w + ": knocks down only as a finisher");
            Check.that(BlowFeel.pause(w) >= 1 && BlowFeel.pause(w) <= BlowFeel.LAG_MOST, w + ": a hold the clip can make up");
        }
        // the pace: a fresh clip on time; held, then made up at 1 + CATCH_UP, on time again
        BlowFeel.Pace pace = new BlowFeel.Pace();
        Check.that(pace.lag(0.0) == 0.0 && pace.lag(12.0) == 0.0 && pace.settled(12.0), "a fresh clip plays on time");
        pace.hold(5.3, 2);
        Check.near(pace.lag(5.3), 0.0, 1.0E-9, "held from the frame it landed on");
        Check.near(pace.lag(6.3), 1.0, 1.0E-9, "held a tick");
        Check.near(pace.lag(7.3), 2.0, 1.0E-9, "held two ticks");
        Check.near(pace.lag(9.3), 1.0, 1.0E-9, "made up half a tick a tick");
        Check.that(pace.lag(11.3) == 0.0 && pace.settled(11.4), "on time again");
        double last = -1.0;
        boolean forward = true;
        for (double t = 5.0; t < 13.0; t += 0.05) {
            double shown = pace.shown(0.0, t);
            forward &= shown >= last - 1.0E-9;
            last = shown;
        }
        Check.that(forward, "the clip never runs back");
        BlowFeel.Pace busy = new BlowFeel.Pace();
        double most = 0.0;
        for (int t = 0; t < 30; t++) {
            busy.hold(t, 4); // a blow landing every tick
            most = Math.max(most, busy.lag(t + 0.5));
        }
        Check.that(most <= BlowFeel.LAG_MOST + 1.0E-9, "never more than LAG_MOST behind (" + most + ")");
        Check.that(busy.lag(30.0 + BlowFeel.LAG_MOST * 3.0) == 0.0, "made up once the blows stop");
        // stepping in
        Check.that(BlowFeel.closing(1.0, 1.1, 3, true) == 0.0 && BlowFeel.closing(1.25, 1.1, 3, true) == 0.0, "a limb that reaches: no step");
        double v = BlowFeel.closing(3.0, 1.1, 3, true);
        Check.near(v * (1.0 + 0.546 + 0.546 * 0.546), 1.9, 1.0E-9, "the gap closed on the ground in three ticks");
        double air = BlowFeel.closing(3.0, 1.1, 2, false);
        Check.near(air * (1.0 + 0.91), 1.9, 1.0E-9, "and in the air in two");
        Check.near(BlowFeel.closing(9.0, 1.1, 1, true), BlowFeel.CLOSE_MOST, 1.0E-9, "never more than CLOSE_MOST");
        Check.that(BlowFeel.contact(FightSounds.Limb.LEG, 0.3) > BlowFeel.contact(FightSounds.Limb.FIST, 0.3), "a leg reaches further than an arm");
        // the flinch
        for (Hit.Weight w : weights) {
            Check.that(BlowFeel.flinch(-0.5, w).equals(BlowFeel.Flinch.NONE) && BlowFeel.flinch(BlowFeel.flinchLife(w), w).equals(BlowFeel.Flinch.NONE),
                w + ": nothing before the blow or after the flinch");
            Check.near(BlowFeel.flinch(1.0, w).lean(), BlowFeel.lean(w), 1.0E-9, w + ": thrown back fully within a tick");
            Check.that(Math.abs(BlowFeel.flinch(BlowFeel.flinchLife(w) - 0.05, w).lean()) < 1.5, w + ": upright again at the end");
            double was = 0.0;
            boolean smooth = true;
            for (double t = 0.0; t < BlowFeel.flinchLife(w); t += 0.05) {
                double lean = BlowFeel.flinch(t, w).lean();
                smooth &= Math.abs(lean - was) < BlowFeel.lean(w) * 0.2;
                was = lean;
            }
            Check.that(smooth, w + ": no jump in the lean");
            boolean shakes = false;
            for (double t = 1.0; t < BlowFeel.hold(w); t += 0.05) {
                shakes |= Math.abs(BlowFeel.flinch(t, w).shake()) > 0.01;
            }
            Check.that(shakes, w + ": trembles while held");
        }
    }

    /**
     * 6.0.5: the sound of a style's blow (style/FightSounds): Black Leg kicks, its burning leg roaring over all; a finger pistol cracks
     * the air whether or not it lands; Armament Haki's clang on what lands; the heavy blows heavier; Iron Fist and the Swordsman keep
     * theirs.
     */
    static void fightSounds() {
        for (StyleMove move : StyleMove.values()) {
            if (move.style() == FightingStyle.BLACK_LEG) {
                Check.that(FightSounds.limb(move) == FightSounds.Limb.LEG, move + ": a kick");
            }
        }
        Check.that(FightSounds.limb(StyleMove.SP_STORM) == FightSounds.Limb.LEG && FightSounds.limb(StyleMove.SP_BLADE) == FightSounds.Limb.LEG,
            "Storm Leg: a kick");
        Check.that(FightSounds.limb(StyleMove.SP_FINGER_R) == FightSounds.Limb.FINGER && FightSounds.limb(StyleMove.SP_BACHI) == FightSounds.Limb.FINGER
            && FightSounds.limb(StyleMove.SP_SPOTTED) == FightSounds.Limb.FINGER, "finger pistols: a finger");
        Check.that(FightSounds.limb(StyleMove.SP_KING) == FightSounds.Limb.FIST, "Six King Gun: the fists");
        Check.that(FightSounds.plays(FightingStyle.BLACK_LEG) && FightSounds.plays(FightingStyle.SIX_POWERS)
            && !FightSounds.plays(FightingStyle.BRAWLER) && !FightSounds.plays(FightingStyle.SWORDSMAN) && !FightSounds.plays(FightingStyle.NONE),
            "Black Leg's and Six Powers' blows sound with these; Iron Fist, the Swordsman and bare hands keep theirs");
        FightSounds.Limb leg = FightSounds.Limb.LEG;
        FightSounds.Limb finger = FightSounds.Limb.FINGER;
        FightSounds.Limb fist = FightSounds.Limb.FIST;
        Check.that(FightSounds.blow(true, leg, false, false, false).equals(FightSounds.KICK)
            && FightSounds.blow(true, leg, true, false, false).equals(FightSounds.KICK_HEAVY), "a kick lands, heavier when heavy");
        Check.that(FightSounds.blow(true, leg, false, true, true).equals(FightSounds.FLAME_KICK)
            && FightSounds.blow(false, leg, true, false, true).equals(FightSounds.FLAME_WHOOSH), "a burning leg roars, landed or not, Haki or not");
        Check.that(FightSounds.blow(true, leg, false, true, false).equals(FightSounds.HAKI_HIT)
            && FightSounds.blow(true, fist, true, true, false).equals(FightSounds.HAKI_HIT), "a coated blow clangs");
        Check.that(FightSounds.blow(false, finger, false, false, false).equals(FightSounds.AIR_SHOT)
            && FightSounds.blow(false, finger, false, false, true).equals(FightSounds.AIR_SHOT)
            && FightSounds.blow(true, finger, false, false, false).equals(FightSounds.PUNCH), "a finger pistol cracks the air, lands as a punch");
        Check.that(FightSounds.blow(false, leg, false, false, false).equals(FightSounds.WHOOSH)
            && FightSounds.blow(false, fist, true, false, false).equals(FightSounds.WHOOSH_HEAVY)
            && FightSounds.blow(true, fist, true, false, false).equals(FightSounds.PUNCH_HEAVY), "misses swing, heavy fists land heavy");
        java.util.Set<String> events = new java.util.HashSet<>();
        for (String[] event : FightSounds.EVENTS) {
            Check.that(event.length >= 3 && events.add(event[0]), event[0] + ": two clips or more, once");
        }
        for (String name : new String[] {FightSounds.PUNCH, FightSounds.PUNCH_HEAVY, FightSounds.KICK, FightSounds.KICK_HEAVY,
            FightSounds.HAKI_HIT, FightSounds.WHOOSH, FightSounds.WHOOSH_HEAVY, FightSounds.FLAME_IGNITE, FightSounds.FLAME_KICK,
            FightSounds.FLAME_WHOOSH, FightSounds.FLAME_OUT, FightSounds.FLAME_CRACKLE, FightSounds.AIR_SHOT, FightSounds.AIR_BLADE,
            FightSounds.AIR_STEP, FightSounds.SHAVE}) {
            Check.that(events.contains(name), name + ": has its clips");
        }
    }

    static void movesets() {
        for (FightingStyle style : FightingStyle.choices()) {
            if (style.sword()) {
                continue; // 2.1.4: the sword's moves are SwordMove's (SwordTests)
            }
            if (style == FightingStyle.BRAWLER) {
                // 3.5.7: the old moves gone; 3.5.8: Garp's are its own (server/IronFist), none of StyleMove's
                for (Slot slot : Slot.values()) {
                    Check.that(StyleMove.of(style, slot) == null, "Iron Fist's " + slot + " is server/IronFist's, not StyleMove's");
                }
                Check.that(style.armed() && style.choice(), "Iron Fist: picked and armed with Garp's moves");
                continue;
            }
            for (Slot slot : Slot.values()) {
                StyleMove move = StyleMove.of(style, slot);
                Check.that(move != null, style + " has a move for " + slot);
                Check.that(move.duration() > 0 && move.cancel() <= move.duration(), move + ": its cancel is inside it");
                Check.that(slot.string() == (move.cooldown() == 0), move + ": string blows have no cooldown, the others do");
                Check.that(slot.string() ? move.mastery() == 0 : true, move + ": the string is open from the start");
                Check.that(slot != Slot.HEAVY || move.mastery() == 0, move + ": the signature is open from the start");
                Check.that(slot != Slot.SPECIAL_A || move.mastery() > 0 && move.mastery() < 150, move + ": the first special opens early");
                Check.that(slot != Slot.SPECIAL_B || move.mastery() >= 150 && move.mastery() <= 400, move + ": the second special opens later");
                // 2.8.4: the show's own moves on C, V and B: one early, one midway, one late
                Check.that(slot != Slot.EXTRA_C || move.mastery() > 0 && move.mastery() <= 50, move + ": C opens early");
                Check.that(slot != Slot.EXTRA_V || move.mastery() > 50 && move.mastery() <= 200, move + ": V opens midway");
                Check.that(slot != Slot.EXTRA_B || move.mastery() > 200 && move.mastery() <= 400, move + ": B opens late");
                Check.that(!slot.extra() || move.cooldown() > 0, move + ": an extra recharges");
                int last = -1;
                for (Hit hit : move.hits()) {
                    Check.that(hit.tick() > 0 && hit.tick() < move.duration(), move + ": every blow lands inside the move");
                    Check.that(hit.tick() >= last, move + ": blows in order");
                    last = hit.tick();
                    Check.that(hit.damage() > 0 && hit.damage() <= 14, move + ": damage in range");
                    Check.that(hit.reach() > 0 && hit.reach() <= 25, move + ": reach in range");
                }
                boolean defensive = move.effect() == StyleMove.Effect.GUARD
                    || move.effect() == StyleMove.Effect.AIR_STEP || move.effect() == StyleMove.Effect.DODGE;
                Check.that(defensive || move.hits().length > 0, move + ": an attack has blows");
                Check.that(move.animation().startsWith("style_" + style.id() + "_"), move + ": its animation is named for its style");
            }
            StyleMove finisher = StyleMove.of(style, Slot.M1_4);
            for (Hit hit : finisher.hits()) {
                Check.that(hit.weight() == Hit.Weight.FINISHER, style + ": the fourth blow is a finisher");
            }
        }
        Check.that(StyleMove.of(FightingStyle.NONE, Slot.M1_1) == null, "bare hands have no moves");
    }

    static void animations() throws Exception {
        Pattern end = Pattern.compile("\"endTick\":\\s*(\\d+)");
        for (StyleMove move : StyleMove.values()) {
            Path file = ANIMATIONS.resolve(move.animation() + ".json");
            Check.that(Files.exists(file), move + ": its animation " + file + " exists");
            String json = Files.readString(file);
            Matcher matcher = end.matcher(json);
            Check.that(matcher.find() && Integer.parseInt(matcher.group(1)) == move.duration(), move + ": its animation lasts as long as the move");
            for (Hit hit : move.hits()) {
                Check.that(json.contains("\"tick\": " + hit.tick() + ","), move + ": its animation has a keyframe on its hit tick " + hit.tick());
            }
        }
        // 3.5.7: Fishman Karate's clips gone with it, Iron Fist's old ones with its old moves (3.5.8: Garp's own in their place)
        try (var files = Files.list(ANIMATIONS)) {
            Check.that(files.map(f -> f.getFileName().toString()).noneMatch(n -> n.startsWith("style_fishman_karate_")
                || n.equals("style_brawler_jab.json") || n.equals("style_brawler_gatling.json") || n.equals("style_brawler_honesty.json")
                || n.equals("style_brawler_punch_l.json") || n.equals("style_brawler_punch_r.json")),
                "no Fishman Karate clip left, nor the old Iron Fist's (the plain punches gone with the chain)");
        }
        for (String clip : new String[] {"m1_jab", "m1_straight", "m1_hook", "m1_hammer", "love", "meteor_hold", "meteor_throw", "crusher", "blue_hole", "divide", "infinitum"}) {
            Check.that(Files.exists(ANIMATIONS.resolve("style_brawler_" + clip + ".json")), "Iron Fist's " + clip + " clip");
        }
        // 2.1.2: combat mode's stances: one per style, a loop, the arms only (walking, the body and the head stay the game's)
        Pattern part = Pattern.compile("\"(body|torso|head|rightLeg|leftLeg|rightItem|leftItem)\":");
        Check.that(FightingStyle.BRAWLER.stance() == null, "Iron Fist holds no stance: no attacking pose while idle, walking or sprinting");
        for (FightingStyle style : FightingStyle.choices()) {
            if (style.stance() == null) {
                Check.that(!Files.exists(ANIMATIONS.resolve("style_" + style.id() + "_stance.json")), style + ": no stance file left over");
                continue;
            }
            Path file = ANIMATIONS.resolve(style.stance() + ".json");
            Check.that(Files.exists(file), style + ": its combat stance " + file + " exists");
            String json = Files.readString(file);
            Check.that(json.contains("\"isLoop\": true"), style + ": its stance loops");
            Check.that(json.contains("\"rightArm\":") && json.contains("\"leftArm\":"), style + ": its stance holds both arms");
            Check.that(!part.matcher(json).find(), style + ": its stance moves the arms only");
        }
    }

    static void combo() {
        StyleMove first = StyleMove.of(FightingStyle.SIX_POWERS, Slot.M1_1);
        Check.that(StyleCombo.startFor(null, 0, 100) == 100, "a first press starts at once");
        StyleMove hook = StyleMove.of(FightingStyle.BLACK_LEG, Slot.M1_2);
        Check.that(StyleCombo.startFor(hook, 100, 101) == -1, "a press early in a long blow's wind-up is dropped");
        long cancel = 100 + first.cancel();
        Check.that(StyleCombo.startFor(first, 100, cancel - StyleCombo.BUFFER) == cancel, "a quick blow's press is buffered to its cancel tick");
        Check.that(StyleCombo.startFor(first, 100, cancel - 2) == cancel, "a press just before the cancel tick waits for it (buffered)");
        Check.that(StyleCombo.startFor(first, 100, cancel + 1) == cancel + 1, "a press after the cancel tick starts at once");
        StyleMove sweep = StyleMove.of(FightingStyle.BLACK_LEG, Slot.M1_3);
        long landed = 100 + sweep.hits()[0].tick();
        Check.that(StyleCombo.startFor(sweep, 100, landed) == 100 + sweep.cancel(), "a press once the blow has landed is kept for the next");
        Check.that(StyleCombo.startFor(sweep, 100, landed - 1) == -1 || landed - 1 >= 100 + sweep.cancel() - StyleCombo.BUFFER,
            "a press before the blow lands is not kept");
        Check.that(StyleCombo.keepFrom(sweep, 100) == landed, "the heavy and the specials are kept from the same moment");
        Check.that(StyleCombo.next(first, 100, cancel) == Slot.M1_2, "the string goes on");
        Check.that(StyleCombo.next(first, 100, 100 + first.duration() + StyleCombo.WINDOW + 1) == Slot.M1_1, "too late: it starts over");
        StyleMove finisher = StyleMove.of(FightingStyle.SIX_POWERS, Slot.M1_4);
        Check.that(StyleCombo.next(finisher, 100, 200) == Slot.M1_1, "after the finisher it starts over");
        Check.that(StyleCombo.startFor(finisher, 100, 100 + finisher.duration()) == -1, "the finisher rests before a new string");
    }

    static void rules() {
        Check.near(PieceRules.masteryDamage(0), 1.0, 1e-6, "no mastery, plain damage");
        Check.near(PieceRules.masteryDamage(1000), 1.6, 1e-6, "full mastery, 1.6x");
        // 4.5.1: the rank tables, exactly as designed
        String[] pirates = {"Grunt", "Novice", "Rookie", "Dangerous", "Super-Nova", "Warlord", "Yonko", "King Of The Pirates"};
        String[] marines = {"Recruit", "Seaman", "Petty Officer", "Lieutenant", "Captain", "Vice Admiral", "Admiral", "Fleet Admiral"};
        long[] from = {0L, 1_000_000L, 10_000_000L, 20_000_000L, 100_000_000L, 750_000_000L, 2_500_000_000L, 5_000_000_000L};
        for (int i = 0; i < from.length; i++) {
            Check.that(PieceRules.title(Faction.PIRATE, from[i]).equals(pirates[i]) && PieceRules.title(Faction.MARINE, from[i]).equals(marines[i]),
                "from " + from[i] + ": " + pirates[i] + ", " + marines[i]);
            Check.that(PieceRules.rank(Faction.PIRATE, from[i]) == i && PieceRules.rankName(Faction.MARINE, i).equals(marines[i]), "rank " + i);
            if (i > 0) {
                Check.that(PieceRules.title(Faction.PIRATE, from[i] - 1).equals(pirates[i - 1]), "just under " + from[i] + ": " + pirates[i - 1]);
                Check.that(PieceRules.renownForRank(i) > PieceRules.renownForRank(i - 1), "the greater the rank the more it is worth");
            }
            Check.that(PieceRules.nextTitle(Faction.MARINE, from[i]) == (i + 1 < from.length ? from[i + 1] : -1), "the next rank");
        }
        Check.that(PieceRules.top(Faction.PIRATE) == 5_000_000_000L && PieceRules.top(Faction.MARINE) == 5_000_000_000L, "the top: 5 billion");
        Check.that(com.hexhaki.piece.chat.ChatName.rank(Faction.PIRATE, 4).equals(com.hexhaki.piece.chat.RankTag.pirate(4) + " ")
            && com.hexhaki.piece.chat.Markup.plain(com.hexhaki.piece.chat.ChatName.rank(Faction.MARINE, 5)).equals(" Vice Admiral ")
            && com.hexhaki.piece.chat.ChatName.rank(Faction.UNSET, 1).isEmpty(), "the rank before the name, nothing for a drifter");
        Check.that(PieceRules.rankName(Faction.PIRATE, PieceRules.LOCKED).equals("Yonko")
            && PieceRules.rankName(Faction.MARINE, PieceRules.LOCKED).equals("Admiral"), "locked from Yonko and Admiral up");
        Check.that(PieceRules.top(Faction.UNSET) == 0L, "a drifter has no top");
        Check.that(PieceRules.renownFor(Faction.PIRATE, 2) > PieceRules.renownFor(Faction.PIRATE, 0), "a captain is worth more");
        Check.that(PieceRules.berries(1_234_000L).equals("1,234,000"), "berries print like a poster");
        Check.that(Faction.PIRATE.enemy() == Faction.MARINE && Faction.MARINE.enemy() == Faction.PIRATE, "the two sides");
    }

    /**
     * 3.5.9: holding R turns every power off (the fruit's passives excepted), or back on: R held switches every power;
     * the original's switch comes here too and no longer removes the kit (its passives); every message that starts a power asks first.
     */
    /**
     * Everything obeys /hp op on|off: every cooldown, Energy cost and lock HexPiece keeps itself asks the original's op switch (OpMode, HakiData.op); the fruits' cooldowns are the original's own (FruitData).
     */
    static void opMode() throws Exception {
        String base = "src/main/java/com/hexhaki/piece/server/";
        String op = java.nio.file.Files.readString(java.nio.file.Path.of(base + "OpMode.java"));
        Check.that(op.contains("HakiData.op(player)"), "op mode is the original's own switch");
        String[][] places = {
            {"EnergyServer", "1"}, {"StyleServer", "3"}, {"IronFist", "1"}, {"SwordServer", "5"}, {"FruitPoints", "2"},
        };
        for (String[] place : places) {
            String code = java.nio.file.Files.readString(java.nio.file.Path.of(base + place[0] + ".java"));
            int count = code.split("OpMode\\.on\\(player\\)", -1).length - 1;
            Check.that(count >= Integer.parseInt(place[1]), place[0] + " obeys op mode (" + count + " checks)");
        }
        for (String fruit : new String[] {"Gura", "Hie", "Horo", "Ito", "Magu", "Noro", "Pika", "Supa", "Uo"}) {
            String code = java.nio.file.Files.readString(java.nio.file.Path.of(base + fruit + "Moves.java"));
            Check.that(code.contains("MoveRests.ready(player, move)") && code.contains("MoveRests.start(player, move, ticks)"),
                fruit + ": its rests through MoveRests, and so the original's own (op-aware)");
        }
        String mochi = java.nio.file.Files.readString(java.nio.file.Path.of(base + "MochiMoves.java"));
        Check.that(!mochi.contains("FruitData.cooldown(") && mochi.contains("ItoMoves.cool(player, MochiKit."),
            "Mochi: its cooldowns through ItoMoves' (the original's)");
    }

    static void powers() throws Exception {
        String patch = java.nio.file.Files.readString(java.nio.file.Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("\"togglePowers\", PLAYER_VOID, POWERS, \"toggle\", 1}")
            && patch.contains("\"active\", \"(Lnet/minecraft/server/level/ServerPlayer;)Z\",\n            POWERS, \"passives\", 1}")
            && patch.contains("\"hasFruit\", \"(Lnet/minecraft/world/entity/player/Player;)Z\", POWERS,\n            \"gomuThrough\", 1}")
            && patch.contains("PiecePatch::gomuPowersOff"), "the original's switch, the passives, the Gomu fruit's Haki and actions: through Powers");
        String powers = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/Powers.java"));
        Check.that(powers.contains("kit.cancel(player)") && !powers.contains("kit.removed(") && !powers.contains(".removed(player)"),
            "powers off cancels the fruit's moves and forms, never removes it (its passives stay)");
        for (String handler : new String[] {"C2SCombat", "C2SStyleAction", "C2SSword", "C2SDragon", "C2SNikaJump", "C2SItoSky"}) {
            String code = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/network/" + handler + ".java"));
            Check.that(code.contains("Powers.off("), handler + " asks whether every power is off");
        }
        String ryou = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/RyouServer.java"));
        Check.that(ryou.contains("|| Powers.off(player)"), "no Haki while every power is off");
        Check.that(com.hexhaki.piece.client.CombatMode.HOLD >= 8 && com.hexhaki.piece.client.CombatMode.HOLD <= 20,
            "R held about half a second switches the powers; a tap stays a tap");
    }

    /**
     * 3.5.9: Galaxy Fist and Haki Grip were removed, and WiFi Haki became the Swordsman's alone, on a free quick slot other than L:
     * the original's starts and ends of both go nowhere; WiFi Haki's through
     * HexPiece; every layout loses both and keeps WiFi Haki for a Swordsman alone, never on L.
     */
    static void galaxy() throws Exception {
        String patch = java.nio.file.Files.readString(java.nio.file.Path.of("patch/PiecePatch.java"));
        for (String gone : new String[] {"beginConvergence", "releaseConvergence", "beginDominion", "releaseDominion"}) {
            Check.that(patch.contains("{CONTROLLER, \"onAction\", CONTROLLER, \"" + gone + "\", PLAYER_VOID, QUICK, \"gone\", 1}"),
                gone + " goes nowhere");
        }
        Check.that(patch.contains("\"sovereignStrike\", PLAYER_VOID, QUICK, \"wifi\", 1}") && !patch.contains("520, 0, 2"),
            "WiFi Haki through HexPiece; the Galaxy Fist's mastery row gone with it");
        String hold = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/WifiHold.java"));
        String pulse = hold.substring(hold.indexOf("public static boolean pulse("), hold.indexOf("private static void release("));
        Check.that(patch.contains("WIFI_HOLD, \"pulse\", 1}") && !hold.contains("m_6469_") && pulse.contains("EnergyServer.pay(") && pulse.contains("return false;")
            && hold.contains("CrowdControl.hard(") && hold.contains("Pins.pin("),
            "WiFi Haki hurts nobody: it holds, for Energy, on the shared ladder, and the held use no power");
        Check.that(!java.nio.file.Files.exists(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/GalaxyFist.java")),
            "no Galaxy Fist class left");
        int[] old = {100, 101, 102, 103, -1, -1, -1, -1, -1};
        // 5.5.2: only the King's Awakening keeps a quick slot (G); WiFi Haki is the Swordsman's N, the Grip and the Galaxy Fist gone
        int[] sword = com.hexhaki.piece.haki.QuickSlots.clean(old);
        Check.that(java.util.Arrays.equals(sword, new int[] {100, -1, -1, -1, -1, -1, -1, -1, -1}),
            "the Grip, WiFi Haki and the Galaxy Fist off the slots " + java.util.Arrays.toString(sword));
        int[] fruit = com.hexhaki.piece.haki.QuickSlots.clean(new int[] {100, -1, 102, -1, 4, 5, 6, 7, 8});
        Check.that(java.util.Arrays.equals(fruit, new int[] {100, -1, -1, -1, 4, 5, 6, 7, 8}), "the fruit's moves stay where they are");
        int[] kept = com.hexhaki.piece.haki.QuickSlots.clean(new int[] {-1, -1, -1, -1, -1, 102, -1, -1, -1});
        Check.that(kept[5] == -1, "WiFi Haki on no slot, wherever it was");
        for (int[] layout : new int[][] {sword, fruit, kept}) {
            for (int a : layout) {
                Check.that(!com.hexhaki.piece.haki.QuickSlots.gone(a), "no layout keeps a gone power");
            }
        }
    }

    /**
     * 3.5.7: Fishman Karate was removed: no Fishman Karate left: not a style, no move of it, old saves'
     * code for it read as no style (and no other style takes its number); styles keep their save codes.
     */
    static void removed() {
        for (FightingStyle style : FightingStyle.values()) {
            Check.that(!style.id().contains("fishman") && !style.display().toLowerCase(java.util.Locale.ROOT).contains("fishman"),
                style + ": not Fishman Karate");
            Check.that(FightingStyle.byCode(style.code()) == style, style + ": its save code reads back");
        }
        Check.that(FightingStyle.byCode(3) == FightingStyle.NONE, "Fishman Karate's old save code reads as no style");
        Check.that(FightingStyle.BLACK_LEG.code() == 1 && FightingStyle.SIX_POWERS.code() == 2 && FightingStyle.BRAWLER.code() == 4
            && FightingStyle.SWORDSMAN.code() == 5, "every other style keeps its old save number");
        for (StyleMove move : StyleMove.values()) {
            Check.that(!move.name().startsWith("FK_") && !move.name().startsWith("IF_"), move + ": not a Fishman Karate nor an old Iron Fist move");
        }
    }

    /** 2.3.9: the rag doll a knocked body becomes (HexGhoul's; kept for every fall). */
    static void tumble() {
        // the rag doll (HexGhoul's)
        com.hexhaki.piece.style.Tumble.Frame start = com.hexhaki.piece.style.Tumble.at(0, Double.NaN);
        Check.that(start.tumble() == 0 && start.flat() == 0, "upright the instant it is struck");
        com.hexhaki.piece.style.Tumble.Frame air = com.hexhaki.piece.style.Tumble.at(8, Double.NaN);
        Check.that(air.tumble() > 1.0 && air.head() > 1.0, "over and over in the air, the head snapped round");
        com.hexhaki.piece.style.Tumble.Frame lying = com.hexhaki.piece.style.Tumble.at(20, 10);
        Check.near(lying.flat(), 1.0, 1e-9, "flat once down");
        Check.that(!com.hexhaki.piece.style.Tumble.over(10 + com.hexhaki.piece.style.Tumble.DOWN_TICKS, 10)
            && com.hexhaki.piece.style.Tumble.over(10 + com.hexhaki.piece.style.Tumble.DOWN_TICKS + com.hexhaki.piece.style.Tumble.GETUP_TICKS, 10),
            "it lies there, then gets up");
        com.hexhaki.piece.style.Tumble.Frame up = com.hexhaki.piece.style.Tumble.at(10 + com.hexhaki.piece.style.Tumble.DOWN_TICKS
            + com.hexhaki.piece.style.Tumble.GETUP_TICKS, 10);
        Check.that(up.flat() < 1.0e-6 && Math.abs(up.head()) < 1.0e-9, "and stands as it was");
    }

    /** 2.4.1: Six Powers' air in 3D. */
    static void air() {
        Check.near(com.hexhaki.piece.air.AirMesh.taper(0), 1.0, 1e-9, "a cut of air is whole in its middle");
        Check.that(com.hexhaki.piece.air.AirMesh.taper(1) < 1e-6 && com.hexhaki.piece.air.AirMesh.taper(-1) < 1e-6, "and drawn to a point at its tips");
        double[] f = {0, 0, 1};
        double[] a = com.hexhaki.piece.air.AirMesh.tilted(f, new double[] {1, 0, 0}, 35);
        Check.near(a[0] * f[0] + a[1] * f[1] + a[2] * f[2], 0.0, 1e-9, "tilted, its tips' line stays square to its flight");
        Check.near(Math.toDegrees(Math.acos(a[0])), 35.0, 1e-6, "tilted by the leg's sweep");
        int[] tris = {0};
        boolean[] see = {true};
        com.hexhaki.piece.air.AirMesh.crescent(new com.hexhaki.piece.air.AirMesh.Crescent(0, 0, -4, f, new double[] {1, 0, 0}, 1.6,
            Math.toRadians(70), 0.1, 0.3, 1.0), 24, 8, (xyz, argb) -> {
                tris[0]++;
                for (int c : argb) {
                    see[0] &= (c >>> 24) < 250;
                }
            });
        Check.that(tris[0] == 24 * 8 * 2, "a crescent of whole triangles");
        Check.that(see[0], "air is never solid");
        Check.that(com.hexhaki.piece.water.WaterMesh.AIR.base() < 0.1 && com.hexhaki.piece.water.WaterMesh.HAKI.base() > 0.8,
            "air all but clear straight on, Haki black");
        Check.that(com.hexhaki.piece.client.fx.AirFx.BLADE_SPEED > 2.2 * 1.9, "the Air Blade at least twice as fast as it was");
        Check.that(com.hexhaki.piece.server.AirServer.RANGE >= 15 && com.hexhaki.piece.server.AirServer.SPEED >= 3, "the finger's Haki bullet flies far, fast");
    }

    /** 2.8.3: the styles' 3D blows (style/StyleRig, StyleArt, StyleShow): the rig stands as the game's model does, every blow is found
     * a limb, and every moment of every move draws sound quads, few enough. */
    static void show() {
        float[][] rest = new float[8][8];
        double[] hand = com.hexhaki.piece.style.StyleRig.limb(rest, com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 1.0, 0.0);
        Check.that(Math.abs(hand[0] + 6.0 / 16.0 * 0.9375) < 1.0e-9, "the right hand hangs at the right side (x " + hand[0] + ")");
        Check.that(Math.abs(hand[1] - (1.501 - 12.0 / 16.0) * 0.9375) < 1.0e-9, "the hand hangs at the hip's height");
        double[] foot = com.hexhaki.piece.style.StyleRig.limb(rest, com.hexhaki.piece.style.StyleRig.LEFT_LEG, 0.0, 1.0, 0.0);
        Check.that(Math.abs(foot[1]) < 0.01 && foot[0] > 0, "the left foot stands on the ground at the left");
        com.hexhaki.piece.style.StyleShow.Poser poser = com.hexhaki.piece.client.npc.StylePoser::sample;
        int[] quads = new int[1];
        boolean[] sound = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            quads[0]++;
            for (double v : xyz) {
                sound[0] &= Double.isFinite(v) && Math.abs(v) < 64.0;
            }
        };
        com.hexhaki.piece.style.StyleShow.Place place = new com.hexhaki.piece.style.StyleShow.Place(1.0, -1.6, 3.0, 0.7);
        for (StyleMove move : StyleMove.values()) {
            if (!com.hexhaki.piece.style.StyleShow.shown(move)) {
                continue;
            }
            com.hexhaki.piece.style.StyleShow.Strike[] strikes = com.hexhaki.piece.style.StyleShow.strikes(move, poser);
            Check.that(strikes.length == move.hits().length, move + ": every blow found");
            for (com.hexhaki.piece.style.StyleShow.Strike strike : strikes) {
                Check.that(strike.limb() >= 2 && strike.limb() <= 5, move + ": struck with a limb");
                double l = Math.sqrt(strike.dir()[0] * strike.dir()[0] + strike.dir()[1] * strike.dir()[1] + strike.dir()[2] * strike.dir()[2]);
                Check.that(Math.abs(l - 1.0) < 1.0e-6, move + ": its way is a unit vector");
            }
            Check.that(move.style() != FightingStyle.BLACK_LEG || strikes[0].limb() >= 4, move + ": Black Leg kicks");
            for (boolean haki : new boolean[] {false, true}) {
                for (float t = 0.0F; t <= move.duration() + 16; t += 0.5F) {
                    quads[0] = 0;
                    com.hexhaki.piece.style.StyleShow.attached(sink, move, haki, t, poser, place, 3);
                    for (int i = 0; i < strikes.length; i++) {
                        double age = t - strikes[i].tick();
                        if (age >= 0) {
                            com.hexhaki.piece.style.StyleShow.landed(sink, move, haki, age, new double[] {0.5, 0.0, 2.5}, new double[] {0, 0, 1},
                                strikes[i].size(), i);
                        }
                    }
                    Check.that(sound[0], move + (haki ? " +Haki" : "") + " at " + t + ": every corner finite and near");
                    Check.that(quads[0] < 40000, move + " at " + t + ": " + quads[0] + " quads, few enough");
                }
            }
        }
        Check.that(com.hexhaki.piece.style.StyleArt.of(FightingStyle.BRAWLER, true) == com.hexhaki.piece.style.StyleArt.HAKI,
            "Iron Fist turns black with Haki");
    }

    /**
     * 3.1.4: simple, quick first-person moves for every move of the Gura and Magma fruits: every Gura and Magma clip, and every Light fruit move, moves the
     * first-person hand; the fist stays on screen through the whole move and never jumps.
     */
    static void hands() throws Exception {
        java.util.List<String> clips = new java.util.ArrayList<>();
        try (var files = Files.list(ANIMATIONS)) {
            files.map(f -> f.getFileName().toString().replace(".json", "")).filter(n -> n.startsWith("gura_") || n.startsWith("magu_") || n.startsWith("hie_")
                || n.startsWith("ito_") && !n.startsWith("ito_sky_") // 3.4.3: Sky Road's run leaves the first-person hand alone
                || n.startsWith("mochi_") || n.startsWith("horo_") || n.startsWith("jiki_"))
                .sorted().forEach(clips::add);
        }
        Check.that(clips.size() >= 20, "hands: the Gura and Magma clips are found (" + clips.size() + ")");
        for (String light : new String[] {"pika_laser", "pika_laser_charge", "pika_laser_fire", "pika_laser_end", "pika_yasakani",
            "pika_yasakani_end", "pika_lunge", "pika_sword_1", "pika_sword_2", "pika_light_kick_charge", "pika_light_kick", "pika_z_kick",
            "pika_z_slam", "pika_clones", "pika_murakumo", "pika_yata", "style_brawler_m1_jab", "style_brawler_m1_straight",
            "style_brawler_m1_hook", "style_brawler_m1_hammer", "style_brawler_love", "style_six_powers_finger_r", "style_six_powers_finger_l",
            "style_six_powers_storm", "style_six_powers_bachi", "style_six_powers_shave", "style_six_powers_iron", "style_six_powers_paper",
            "style_six_powers_king", "style_six_powers_spotted", "style_six_powers_rankyaku_charge", "style_six_powers_rankyaku",
            "style_six_powers_geppo", "style_six_powers_geppo_l",
            "style_black_leg_poitrine", "style_black_leg_epaule", "style_black_leg_cotelette", "style_black_leg_mouton",
            "style_black_leg_collier", "style_black_leg_gigot", "style_black_leg_concasse", "style_black_leg_party", "style_black_leg_anti",
            "style_black_leg_hachis", "style_black_leg_ignite",
            // the Tori Tori no Mi's human and half-form moves (tools/phoenix_anims.py)
            "phoenix_bullets", "phoenix_blue_flames", "phoenix_burst", "phoenix_majestic"}) {
            clips.add(light);
        }
        Check.that(!HandMoves.moves("pika_walk") && !HandMoves.moves("pika_idle") && !HandMoves.moves(null),
            "hands: walking, standing and no clip leave the hand alone");
        double[] fist = {0.42, -0.42, -0.85}; // where the fist sits in tools/preview/HandPreview, low in the view as the game draws it
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String clip : clips) {
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            HandMoves.at(clip, 0.0, m);
            boolean rest = true;
            for (double v : m) {
                rest &= Math.abs(v) < 0.2 || clip.endsWith("_end") || clip.equals("gura_slam") || clip.equals("gura_tilt")
                    || clip.equals("gura_release") || clip.equals("gura_gekishin") || clip.startsWith("magu_release") || clip.equals("magu_meigo")
                    || clip.equals("magu_rise") || clip.equals("pika_laser_fire") || clip.equals("gura_ult_release")
                    || clip.equals("gura_ult_drop") || clip.equals("hie_partisan_launch") || clip.equals("hie_grab")
                    || clip.equals("hie_ball_throw") || clip.equals("hie_road_punch") || clip.equals("ito_cage_cast")
                    || clip.equals("ito_heat_fire") || clip.equals("ito_fling")
                    || clip.equals("horo_stream") || clip.equals("horo_lower")
                    || clip.equals("jiki_grab") || clip.equals("jiki_join");
            }
            Check.that(rest, "hands: " + clip + " starts from the hand's place or from the pose before it");
            boolean seen = true;
            boolean smooth = true;
            for (int i = 0; i <= 160; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                seen &= at[2] < -0.3 && Math.abs(at[0] / -at[2]) < 1.15 && Math.abs(at[1] / -at[2]) < 0.66;
                if (i > 0) {
                    double step = Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1])
                        + (at[2] - was[2]) * (at[2] - was[2]));
                    smooth &= step < 0.2;
                }
                System.arraycopy(at, 0, was, 0, 3);
            }
            Check.that(seen, "hands: " + clip + " keeps the fist on screen");
            Check.that(smooth, "hands: " + clip + " never jumps the fist");
        }
    }

    /**
     * The Six Powers' own rules: Moon Walk a passive of a few kicks, each a fresh press, a little lower than the last, the flat speed
     * capped; Storm Leg charged on its key, wider and harder the longer and with Haki, its blade a flat crescent flying belly first with
     * its tips swept back, leaned up off its flight toward the thrower; Spotted Finger Pistol on C where Moon Walk was.
     */
    /**
     * Black Leg's Diable Jambe: its messages in Black Leg's own range, a burning blow harder, the fire catching quickly; every move a fire
     * move's name while the leg burns (its own name while cold); every burning swing's fire in the air, never down along the floor.
     */
    /** The moves' slowness and speed no longer zoom the view: held between standing and the game's sprint, a drawn bow's zoom kept. */
    static void viewCalm() {
        Check.that(com.hexhaki.piece.ViewCalm.modifier(0.625F, 1.0, false) == 1.0F, "a stun's slowness no longer zooms the view in");
        Check.that(Math.abs(com.hexhaki.piece.ViewCalm.modifier(1.4F, 1.0, false) - 1.15F) < 1.0E-6F,
            "a burst of speed opens the view no wider than a sprint");
        Check.that(Math.abs(com.hexhaki.piece.ViewCalm.modifier(1.15F, 1.0, false) - 1.15F) < 1.0E-6F, "the game's own sprint is kept");
        Check.that(com.hexhaki.piece.ViewCalm.modifier(0.85F, 1.0, true) == 0.85F, "a drawn bow's zoom is the player's own");
        Check.that(com.hexhaki.piece.ViewCalm.modifier(1.4F, 0.0, false) == 1.0F, "with FOV Effects off the view never widens");
    }

    static void blackLeg() throws Exception {
        Check.that(com.hexhaki.piece.server.BlackLeg.LEG >= 700 && com.hexhaki.piece.server.BlackLeg.LEG < 720
            && com.hexhaki.piece.server.BlackLeg.SCORCH >= 700 && com.hexhaki.piece.server.BlackLeg.SCORCH < 720
            && com.hexhaki.piece.server.BlackLeg.LEG != com.hexhaki.piece.server.BlackLeg.SCORCH, "Diable Jambe's messages in 700 to 719");
        Check.that(com.hexhaki.piece.server.BlackLeg.DAMAGE > 1.0F && com.hexhaki.piece.server.BlackLeg.DAMAGE <= 1.5F,
            "a burning blow hurts harder, within reason");
        Check.that(com.hexhaki.piece.server.BlackLeg.BURN >= 2 && com.hexhaki.piece.server.BlackLeg.BEAT <= 60,
            "a burning blow sets alight; every client hears it still burns at least every three seconds");
        Check.that(com.hexhaki.piece.blackleg.LegFire.CATCH <= 8.0, "the leg catches in well under half a second");
        Check.that(Files.exists(ANIMATIONS.resolve(com.hexhaki.piece.server.BlackLeg.IGNITE_CLIP + ".json")), "Diable Jambe's clip is written");
        // the burning shin follows the knee's bend as bendy-lib draws it, the same way the first-person legs bend
        float px = 1.0F / 16.0F;
        float[] straight = com.hexhaki.piece.haki.ArmBend.bent(0.0F, 0.0F, -2, 2, 0.0F, 0.0F, 0.72F, 0.0F);
        Check.near(straight[1], 0.72, 1.0E-6, "a straight leg keeps its foot");
        float[] chambered = com.hexhaki.piece.haki.ArmBend.bent(0.0F, (float) (Math.PI / 2), -2, 2, 0.0F, 0.0F, 0.72F, 0.0F);
        Check.near(chambered[1], 6 * px, 1.0E-4, "a knee bent square lifts the foot to the knee's height");
        Check.near(chambered[2], 0.72 - 6 * px, 1.0E-4, "and sends it behind the knee, as a bent shin");
        float[] knee = com.hexhaki.piece.haki.ArmBend.bent(0.0F, (float) (Math.PI / 2), -2, 2, 0.0F, 0.0F, 6 * px, 0.0F);
        Check.near(knee[1], 6 * px, 1.0E-5, "the knee stays where it is");
        float[] arm = com.hexhaki.piece.haki.ArmBend.bent(0.4F, -1.1F, -3, 1, -0.05F, 0.5F, 0.1F);
        float[] same = com.hexhaki.piece.haki.ArmBend.bent(0.4F, -1.1F, -3, 1, -2.0F, -0.05F, 0.5F, 0.1F);
        Check.that(arm[0] == same[0] && arm[1] == same[1] && arm[2] == same[2], "an arm bends as it always did");
        float[][] pose = new float[6][8];
        for (float[] part : pose) {
            part[7] = 1.0F;
        }
        pose[com.hexhaki.piece.style.StyleRig.RIGHT_LEG][6] = 60.0F;
        int leg = com.hexhaki.piece.style.StyleRig.RIGHT_LEG;
        double[] bentFoot = com.hexhaki.piece.style.StyleRig.limb(pose, leg, 0.0, 0.96, 0.0);
        double[] hip = com.hexhaki.piece.style.StyleRig.limb(pose, leg, 0.0, 0.0, 0.0);
        pose[leg][6] = 0.0F;
        double[] flatFoot = com.hexhaki.piece.style.StyleRig.limb(pose, leg, 0.0, 0.96, 0.0);
        float[] thirdPerson = com.hexhaki.piece.haki.ArmBend.bent(0.0F, (float) Math.toRadians(60.0), -2, 2, 0.0F, 0.0F, 0.72F, 0.0F);
        Check.near((0.72 - thirdPerson[1]) / 0.72, (bentFoot[1] - flatFoot[1]) / (hip[1] - flatFoot[1]), 1.0E-4,
            "the third-person fire lifts the foot by the knee's bend exactly as the first-person legs do");
        java.util.Set<String> names = new java.util.HashSet<>();
        for (StyleMove move : StyleMove.values()) {
            if (move.style() != FightingStyle.BLACK_LEG) {
                continue;
            }
            String hot = com.hexhaki.piece.blackleg.Diable.name(move, true);
            Check.that(com.hexhaki.piece.blackleg.Diable.name(move, false).equals(move.display()), move + ": its own name while cold");
            Check.that(!hot.isEmpty() && names.add(hot), move + ": a fire move's name of its own while the leg burns (" + hot + ")");
            for (boolean round : new boolean[] {false, true}) {
                for (int blow = 0; blow < 40; blow++) {
                    double[] a = com.hexhaki.piece.blackleg.LegFire.arc(move, round, blow, com.hexhaki.piece.client.npc.StylePoser::sample);
                    double low = Double.MAX_VALUE;
                    for (int i = 0; i <= 64; i++) {
                        double angle = Math.toRadians(a[2] + (a[3] - a[2]) * i / 64.0);
                        low = Math.min(low, a[4] + Math.sin(Math.toRadians(a[1])) * Math.sin(angle) * a[0]);
                    }
                    Check.that(low >= 0.15, move + ": its burning swing stays off the floor (" + low + ")");
                }
            }
        }
        Check.that(com.hexhaki.piece.blackleg.Diable.name(StyleMove.BL_HACHIS, true).startsWith("Diable Jambe"),
            "Premier Hachis keeps its own name: it is a fire move already");
        // 6.2.9: Black Leg kicks off the air as the Six Powers do: one air step (Moon Walk), never passively
        Check.that(!Files.exists(Path.of("src/main/java/com/hexhaki/piece/blackleg/SkyWalk.java"))
            && !Files.exists(ANIMATIONS.resolve("style_black_leg_skywalk.json")), "Black Leg's old Sky Walk is gone: one air step for both");
        String six = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/sixpowers/SixFx.java"));
        Check.that(six.contains("SecondaryPreset.styleNow()") && six.contains("Geppo.kick(") && !six.contains("SkyWalk"),
            "the air step only while the style is the active preset, the same kick for Black Leg and the Six Powers");
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/StyleServer.java"));
        Check.that(server.contains("if (code < SixPowers.GEPPO_KEY || reached(player))") && server.contains("if (reached(player)) {\n"
            + "                    SixPowers.blackLeg("), "the server refuses an air step while the style is not reached");
        double[] old = com.hexhaki.piece.sixpowers.Geppo.kick(0.4, -0.2, -0.1, 0.0, 1.0, true, 2);
        double[] general = com.hexhaki.piece.sixpowers.Geppo.kick(0.4, -0.2, -0.1, 0.0, 1.0, com.hexhaki.piece.sixpowers.Geppo.PUSH_SPRINT,
            com.hexhaki.piece.sixpowers.Geppo.KEEP, com.hexhaki.piece.sixpowers.Geppo.FLAT_MOST, com.hexhaki.piece.sixpowers.Geppo.up(2));
        Check.that(old[0] == general[0] && old[1] == general[1] && old[2] == general[2], "Moon Walk kicks as it always did");
        airSteps();
    }

    /**
     * The air step (Moon Walk, the Six Powers' and Black Leg's): a real lift (a kick raises the body well over a plain jump, its fall forgiven), a whole-body
     * kick (the arms driven as hard as the legs), the float held as long as the clip and ended on landing (client/sixpowers/SixFx).
     */
    static void airSteps() throws Exception {
        double[] tops = new double[1];
        double[] ups = {com.hexhaki.piece.sixpowers.Geppo.up(0)};
        for (int i = 0; i < 1; i++) {
            double vy = ups[i];
            double y = 0.0;
            while (vy > 0.0) {
                y += vy;
                vy = (vy - 0.08) * 0.98;
                tops[i] = Math.max(tops[i], y);
            }
        }
        Check.that(tops[0] > 4.0, "air steps: a kick lifts the body over four blocks: " + tops[0]);
        Check.that(com.hexhaki.piece.sixpowers.Geppo.CUSHION >= tops[0] && com.hexhaki.piece.sixpowers.Geppo.CUSHION < tops[0] + 1.5,
            "air steps: the fall from a kick is forgiven, a longer one is not");
        String[] clips = {com.hexhaki.piece.sixpowers.Geppo.CLIPS[0], com.hexhaki.piece.sixpowers.Geppo.CLIPS[1]};
        for (String clip : clips) {
            String text = Files.readString(ANIMATIONS.resolve(clip + ".json"));
            Check.that(text.contains("\"endTick\": " + com.hexhaki.piece.sixpowers.Geppo.FLOAT + ","), clip + ": the float lasts the clip");
        }
        for (int side = 0; side < 2; side++) {
            int stamping = side == 0 ? com.hexhaki.piece.style.StyleRig.RIGHT_LEG : com.hexhaki.piece.style.StyleRig.LEFT_LEG;
            int driving = side == 0 ? com.hexhaki.piece.style.StyleRig.LEFT_LEG : com.hexhaki.piece.style.StyleRig.RIGHT_LEG;
            float[][] moon = com.hexhaki.piece.client.npc.StylePoser.sample(com.hexhaki.piece.sixpowers.Geppo.CLIPS[side], 3.0F);
            double[] r = com.hexhaki.piece.style.StyleRig.limb(moon, com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 1.0, 0.0);
            double[] l = com.hexhaki.piece.style.StyleRig.limb(moon, com.hexhaki.piece.style.StyleRig.LEFT_ARM, 0.0, 1.0, 0.0);
            Check.that(r[1] > 1.8 && l[1] > 1.8, "Moon Walk: both arms thrown up over the head with the stamp (" + r[1] + ", " + l[1] + ")");
            double stamp = com.hexhaki.piece.style.StyleRig.limb(moon, stamping, 0.0, 1.0, 0.0)[1];
            double drive = com.hexhaki.piece.style.StyleRig.limb(moon, driving, 0.0, 1.0, 0.0)[1];
            Check.that(drive - stamp > 0.25, "Moon Walk: one foot stamped down, the other knee drawn up (" + stamp + ", " + drive + ")");
            float[][] settled = com.hexhaki.piece.client.npc.StylePoser.sample(com.hexhaki.piece.sixpowers.Geppo.CLIPS[side], 50.0F);
            double[] spread = com.hexhaki.piece.style.StyleRig.limb(settled, com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 1.0, 0.0);
            Check.that(spread[0] < -0.55 && spread[1] > 0.8, "Moon Walk: the float keeps the arms out for balance, never hanging flat");
        }
    }

    static void sixPowers() throws Exception {
        // the air steps reach the server: their codes (from GEPPO_KEY) are past Kingbreaker's key, and that past Iron Fist's
        Check.that(com.hexhaki.piece.server.Kingbreaker.UP < com.hexhaki.piece.server.SixPowers.GEPPO_KEY
            && com.hexhaki.piece.server.Kingbreaker.DOWN > com.hexhaki.piece.server.IronFist.N_KEY, "Kingbreaker's key is nobody else's");
        Check.that(com.hexhaki.piece.sixpowers.Geppo.STEPS >= 4 && com.hexhaki.piece.sixpowers.Geppo.STEPS <= 8, "Moon Walk: a few kicks");
        for (int k = 1; k < com.hexhaki.piece.sixpowers.Geppo.STEPS; k++) {
            Check.that(com.hexhaki.piece.sixpowers.Geppo.up(k) < com.hexhaki.piece.sixpowers.Geppo.up(k - 1)
                && com.hexhaki.piece.sixpowers.Geppo.up(k) > 0.42, "each kick a little lower than the last, still a real rise");
        }
        Check.that(!com.hexhaki.piece.sixpowers.Geppo.ready(true, 0, 99), "no kick off the air on the ground");
        Check.that(!com.hexhaki.piece.sixpowers.Geppo.ready(false, com.hexhaki.piece.sixpowers.Geppo.STEPS, 99), "no kick past the last");
        Check.that(!com.hexhaki.piece.sixpowers.Geppo.ready(false, 1, 1) && com.hexhaki.piece.sixpowers.Geppo.ready(false, 1, 9),
            "a gap between kicks");
        double[] fast = com.hexhaki.piece.sixpowers.Geppo.kick(3.0, -1.0, 3.0, 0.7071, 0.7071, true, 0);
        Check.that(Math.hypot(fast[0], fast[2]) <= com.hexhaki.piece.sixpowers.Geppo.FLAT_MOST + 1.0E-9 && fast[1] > 0.5,
            "a kick rises and never flings the body sideways past the cap");
        double[] w = com.hexhaki.piece.sixpowers.Geppo.way(1.0, 0.0, 0.0);
        Check.near(w[1], 1.0, 1.0E-9, "forward at yaw 0 is +z");
        w = com.hexhaki.piece.sixpowers.Geppo.way(1.0, 0.0, 90.0);
        Check.near(w[0], -1.0, 1.0E-9, "forward at yaw 90 is -x");

        Check.near(com.hexhaki.piece.sixpowers.Rankyaku.charge(com.hexhaki.piece.sixpowers.Rankyaku.FLIP), 0.0, 1.0E-9,
            "no charge through the backflip");
        Check.near(com.hexhaki.piece.sixpowers.Rankyaku.charge(com.hexhaki.piece.sixpowers.Rankyaku.FULL), 1.0, 1.0E-9, "full at FULL");
        double before = -1.0;
        // nothing through the backflip, then wider and wider from the landing on the hand
        for (int held = com.hexhaki.piece.sixpowers.Rankyaku.FLIP; held <= com.hexhaki.piece.sixpowers.Rankyaku.FULL; held += 5) {
            double width = com.hexhaki.piece.sixpowers.Rankyaku.width(com.hexhaki.piece.sixpowers.Rankyaku.charge(held), false);
            Check.that(width > before, "the blade grows wider the longer it is held");
            before = width;
        }
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.width(0.5, true) > com.hexhaki.piece.sixpowers.Rankyaku.width(0.5, false)
            && com.hexhaki.piece.sixpowers.Rankyaku.damage(1.0) > com.hexhaki.piece.sixpowers.Rankyaku.damage(0.5),
            "bigger with Armament Haki, harder the longer it is held");
        for (double[] d : new double[][] {{0, 0, 1}, {1, 0, 0}, {0.6, -0.48, 0.64}, {0, -1, 0}}) {
            double[] f = com.hexhaki.piece.sixpowers.Rankyaku.frame(d[0], d[1], d[2]);
            Check.near(f[0] * f[0] + f[1] * f[1] + f[2] * f[2], 1.0, 1.0E-9, "the span is a unit");
            Check.near(f[0] * d[0] + f[1] * d[1] + f[2] * d[2], 0.0, 1.0E-9, "the span is square to the flight");
            Check.near(f[3] * f[3] + f[4] * f[4] + f[5] * f[5], 1.0, 1.0E-9, "the belly's way is a unit");
            Check.near(f[3] * d[0] + f[4] * d[1] + f[5] * d[2], Math.cos(Math.toRadians(com.hexhaki.piece.sixpowers.Rankyaku.PITCH)), 1.0E-9,
                "the belly leads along the flight, leaned by PITCH");
            Check.near(f[0] * f[3] + f[1] * f[4] + f[2] * f[5], 0.0, 1.0E-9, "the belly's way is square to the span");
        }
        double[] level = com.hexhaki.piece.sixpowers.Rankyaku.frame(0, 0, 1);
        Check.that(level[0] < -0.99 && level[4] > 0.0, "thrown level: the span runs across (the thrower's right) and the belly rides up");
        double width = com.hexhaki.piece.sixpowers.Rankyaku.width(1.0, false);
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.lead(0, width) > 0.0 && com.hexhaki.piece.sixpowers.Rankyaku.lead(1, width) < 0.0
            && com.hexhaki.piece.sixpowers.Rankyaku.lead(-1, width) == com.hexhaki.piece.sixpowers.Rankyaku.lead(1, width),
            "the blade flies belly first, its tips swept back alike");
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.moon(0, width) > 0.5 && com.hexhaki.piece.sixpowers.Rankyaku.moon(1, width) == 0.0,
            "a crescent: deep at its middle, nothing at its tips");
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.LAUNCH > 0.8 && com.hexhaki.piece.sixpowers.Rankyaku.LAUNCH < 1.5,
            "the blade leaves at the sweeping foot's height, under the eye");
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.body(width, 0.6).size() > width / 0.6, "the blade's body is sampled across");
        java.nio.file.Path anims = java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation");
        for (String clip : new String[] {com.hexhaki.piece.sixpowers.Rankyaku.CHARGE_CLIP, com.hexhaki.piece.sixpowers.Rankyaku.RELEASE_CLIP,
            com.hexhaki.piece.sixpowers.Geppo.CLIPS[0], com.hexhaki.piece.sixpowers.Geppo.CLIPS[1]}) {
            Check.that(java.nio.file.Files.exists(anims.resolve(clip + ".json")), clip + " is written");
        }
        // 6.6.1: the charge is a backflip onto one hand and a spin on it. Halfway over, the head is behind the hips (a backflip, not a
        // front flip); from the landing (Rankyaku.FLIP) the right hand stays on its spot on the floor, the lowest of the body with the
        // head clear of the floor; the body's channels stay within half a turn (so the release's fade never unwinds a pile of turns).
        // 6.6.9: the clip holds its facing, the hand on the body's own upright axis, and the renderer turns the whole body round that
        // axis as Rankyaku.spin says (client/sixpowers/SixFx), so the hand stays on its spot at any speed
        {
            float[][] mid = com.hexhaki.piece.client.npc.StylePoser.sample(com.hexhaki.piece.sixpowers.Rankyaku.CHARGE_CLIP, 7.0F);
            Check.that(com.hexhaki.piece.style.StyleRig.head(mid, 0, -4, 0)[2] < com.hexhaki.piece.style.StyleRig.torso(mid, 0, 12, 0)[2] - 0.3,
                "Storm Leg's charge flips backward: halfway over, the head is behind the hips");
        }
        double[] spot = null;
        boolean onHand = true;
        boolean headClear = true;
        boolean within = true;
        boolean upright = true;
        boolean asSpun = true;
        double heading = Double.NaN;
        for (int t = com.hexhaki.piece.sixpowers.Rankyaku.FLIP; t <= com.hexhaki.piece.sixpowers.Rankyaku.MOST; t++) {
            float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample(com.hexhaki.piece.sixpowers.Rankyaku.CHARGE_CLIP, t);
            double[] hand = com.hexhaki.piece.style.StyleRig.limb(pose, com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 1.0, 0.0);
            if (spot == null) {
                spot = hand;
            }
            onHand &= Math.hypot(hand[0] - spot[0], hand[2] - spot[2]) < 0.03 && Math.abs(hand[1]) < 0.1
                && Math.hypot(hand[0], hand[2]) < 0.03;
            double head = Double.MAX_VALUE;
            for (int x = -4; x <= 4; x += 8) {
                for (int y = -8; y <= 0; y += 8) {
                    for (int z = -4; z <= 4; z += 8) {
                        head = Math.min(head, com.hexhaki.piece.style.StyleRig.head(pose, x, y, z)[1]);
                    }
                }
            }
            headClear &= head - hand[1] > 0.05;
            for (int c = 3; c <= 5; c++) {
                within &= Math.abs(pose[com.hexhaki.piece.style.StyleRig.BODY][c]) <= 180.5F;
            }
            double[] back = com.hexhaki.piece.style.StyleRig.torso(pose, 0, 6, 0);
            double[] front = com.hexhaki.piece.style.StyleRig.torso(pose, 0, 6, -4);
            double fx = front[0] - back[0];
            double fy = front[1] - back[1];
            double fz = front[2] - back[2];
            upright &= Math.abs(fy) < 0.03 * Math.sqrt(fx * fx + fy * fy + fz * fz);
            double now = Math.toDegrees(Math.atan2(fx, fz));
            if (Double.isNaN(heading)) {
                heading = now;
            }
            asSpun &= Math.abs(((now - heading) % 360.0 + 540.0) % 360.0 - 180.0) < 1.0;
        }
        Check.that(onHand, "Storm Leg's spin stays on one hand, on its spot on the floor, under the body's own upright axis");
        Check.that(headClear, "Storm Leg's spin keeps the head off the floor (the hand is the lowest of the body)");
        Check.that(within, "Storm Leg's spin keeps the body's turn within half a turn of upright");
        Check.that(upright, "Storm Leg's spin turns the body round the upright (its front stays level)");
        Check.that(asSpun, "Storm Leg's charge clip holds its facing: the spin is the renderer's");
        String spinFx = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/sixpowers/SixFx.java"));
        Check.that(spinFx.contains("RenderLivingEvent.Pre") && spinFx.contains("Rankyaku.spin(held)") && spinFx.contains("m_85849_()"),
            "the renderer turns a charging body round its hand by Rankyaku.spin and puts it back once drawn");
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.SPIN_LEAST >= 24.0 && com.hexhaki.piece.sixpowers.Rankyaku.SPIN_MOST >= 160.0
            && com.hexhaki.piece.sixpowers.Rankyaku.SPIN_MOST <= 180.0,
            "the spin quick from its landing and a blur at a full charge (no faster than half a turn a tick)");
        boolean steady = true;
        for (int t = com.hexhaki.piece.sixpowers.Rankyaku.FLIP + 1; t <= com.hexhaki.piece.sixpowers.Rankyaku.MOST; t++) {
            double windStep = com.hexhaki.piece.sixpowers.Rankyaku.wind(t) - com.hexhaki.piece.sixpowers.Rankyaku.wind(t - 1);
            steady &= windStep > 0.0 && windStep < 60.0;
        }
        Check.that(steady, "the wind round the spin turns one way, less than a band's spacing a tick");
        double speedWas = -1.0;
        boolean faster = true;
        for (int t = com.hexhaki.piece.sixpowers.Rankyaku.FLIP; t <= com.hexhaki.piece.sixpowers.Rankyaku.MOST; t++) {
            double speed = com.hexhaki.piece.sixpowers.Rankyaku.spinSpeed(t);
            faster &= speed >= speedWas;
            speedWas = speed;
        }
        Check.that(faster && com.hexhaki.piece.sixpowers.Rankyaku.spinSpeed(com.hexhaki.piece.sixpowers.Rankyaku.FULL)
            == com.hexhaki.piece.sixpowers.Rankyaku.SPIN_MOST, "the spin never slows, a blur at a full charge");
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.FULL >= 130 && com.hexhaki.piece.sixpowers.Rankyaku.FULL <= 150,
            "a full charge takes about seven seconds");
        Check.near(com.hexhaki.piece.sixpowers.Rankyaku.tornado(com.hexhaki.piece.sixpowers.Rankyaku.TORNADO_FROM), 0.0, 1.0E-9,
            "no tornado before it closes");
        Check.near(com.hexhaki.piece.sixpowers.Rankyaku.tornado(1.0), 1.0, 1.0E-9, "the whole tornado at a full charge");
        Check.that(com.hexhaki.piece.sixpowers.Rankyaku.speed(1.0) > com.hexhaki.piece.sixpowers.Rankyaku.speed(0.0)
            && com.hexhaki.piece.sixpowers.Rankyaku.flight(com.hexhaki.piece.sixpowers.Rankyaku.RANGE, com.hexhaki.piece.sixpowers.Rankyaku.speed(1.0))
            < com.hexhaki.piece.sixpowers.Rankyaku.flight(com.hexhaki.piece.sixpowers.Rankyaku.RANGE, com.hexhaki.piece.sixpowers.Rankyaku.speed(0.0)),
            "the blade flies faster the longer it was charged");
        int wholeTurns = 0;
        for (long held = 0; held <= com.hexhaki.piece.sixpowers.Rankyaku.MOST; held++) {
            wholeTurns += com.hexhaki.piece.sixpowers.Rankyaku.turned(held) ? 1 : 0;
        }
        Check.that(wholeTurns == (int) (com.hexhaki.piece.sixpowers.Rankyaku.wind(com.hexhaki.piece.sixpowers.Rankyaku.MOST) / 360.0),
            "a whoosh for each whole turn of the wind round the hand");
        String six = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/SixPowers.java"));
        Check.that(six.contains("player.m_20096_() ? Math.min(v.f_82480_, 0.0)") && !six.contains("!player.m_20096_()) {\n            forget"),
            "Storm Leg stays where it stands on the ground (no spring) and is not cut short off the ground");
        Check.that(six.contains("BlockTags.f_144282_") && six.contains("if (!soft(state, this.level, pos))"),
            "Storm Leg's blade cuts soft blocks only: a block a pickaxe is the tool for (stone, ores) stops it");
        Check.that(StyleMove.of(FightingStyle.SIX_POWERS, Slot.SPECIAL_A) == StyleMove.SP_BLADE
            && StyleMove.SP_BLADE.display().equals("Storm Leg"), "Z is the charged Storm Leg");
        Check.that(StyleMove.of(FightingStyle.SIX_POWERS, Slot.EXTRA_C) == StyleMove.SP_SPOTTED
            && StyleMove.SP_SPOTTED.hits().length == 9, "C is Spotted Finger Pistol: eight jabs and a last one");
        Check.that(!java.nio.file.Files.exists(anims.resolve("style_six_powers_moon.json")), "Moon Walk's key clip is gone (it is a passive)");
    }
    static String source(String file) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/" + file));
    }

    /**
     * 6.7.1, the fighting styles out for players: a saved style is read as none (its save code kept for good), the start menu sets sail
     * with none, the fists are the game's own on both sides, any blade is used by whoever holds it, WiFi Haki is the blade's and
     * Kingbreaker any chosen player's once unlocked. Sea fighters keep their movesets (NpcTests).
     */
    static void stylesOut() throws Exception {
        Check.that(FightingStyle.byCode(1) == FightingStyle.BLACK_LEG && FightingStyle.byCode(2) == FightingStyle.SIX_POWERS
            && FightingStyle.byCode(4) == FightingStyle.BRAWLER && FightingStyle.byCode(5) == FightingStyle.SWORDSMAN
            && FightingStyle.byCode(3) == FightingStyle.NONE && FightingStyle.NONE.code() == 0, "the save codes never move");
        Check.that(!FightingStyle.NONE.choice() && !FightingStyle.NONE.armed() && FightingStyle.NONE.stance() == null,
            "no style: no moves, no stance, nothing to choose");
        String profile = source("server/ProfileServer.java");
        String read = profile.substring(profile.indexOf("public static PieceProfile of("), profile.indexOf("public static void create("));
        Check.that(read.contains("faction, FightingStyle.NONE,") && !read.contains("FightingStyle.byCode"),
            "a player's saved style is read as none");
        String create = profile.substring(profile.indexOf("public static void create("), profile.indexOf("public static void reset("));
        Check.that(create.contains("if (!gender.choice()) {") && create.contains("root.m_128405_(\"Style\", FightingStyle.NONE.code());")
            && create.contains("\"Set sail\"") && !create.contains("style.display()"),
            "setting sail needs a gender, stores no style and names none");
        String server = source("server/StyleServer.java");
        String press = server.substring(server.indexOf("public static void press("));
        Check.that(press.indexOf("if (!profile.chosen() || !style.choice()) {\n            return;") > 0
            && press.indexOf("if (!profile.chosen() || !style.choice()) {") < press.indexOf("IronFist.press(player, slot.ordinal())"),
            "the fists stay the game's own on the server: no style, no string or signature");
        String combat = server.substring(server.indexOf("public static void combat("), server.indexOf("public static void ironInput("));
        Check.that(combat.contains("if (on && (!profile.chosen() || !profile.style().choice() || !profile.style().armed())) {"),
            "no combat mode without a style");
        String iron = server.substring(server.indexOf("public static void ironInput("), server.indexOf("public static void press("));
        int king = iron.indexOf("if (code == Kingbreaker.DOWN || code == Kingbreaker.UP) {");
        Check.that(king > 0 && king < iron.indexOf("FightingStyle.SIX_POWERS") && iron.contains("CombatActions.styleMay(player)"),
            "Kingbreaker before any style check: whoever has it unlocked throws it, the fruit's move let go first");
        String input = source("client/StyleInput.java");
        String ready = input.substring(input.indexOf("static boolean ready(Minecraft minecraft) {"), input.indexOf("static boolean swordsman()"));
        Check.that(ready.contains("self.style().choice() && self.style().armed()"), "the client's style inputs need a style: an empty hand is the game's");
        String blade = input.substring(input.indexOf("static boolean bladeInHand("), input.indexOf("public static void interact("));
        Check.that(blade.contains("held != null && held.category() != com.hexhaki.piece.sword.Katana.Category.GUN") && !blade.contains("style()"),
            "any blade but a gun is used by whoever holds it");
        Check.that(input.contains("if (bladeInHand(minecraft)) {") && input.contains("C2SSword.QUICK_DRAW : C2SSword.PRESS"),
            "the blade's cuts and Ctrl + M1's quick draw for anyone holding one");
        Check.that(input.contains("&& bladeInHand(minecraft)\n            && SecondaryPreset.style(SecondaryPreset.N)"),
            "WiFi Haki on the second page's N with a blade in hand");
        Check.that(input.contains("com.hexhaki.piece.client.fist.KingFx.open() && SecondaryPreset.style(SecondaryPreset.M)"),
            "Kingbreaker on the second page's M once it is open");
        String sword = source("server/SwordServer.java");
        Check.that(sword.contains("static boolean swordsman(ServerPlayer player) {\n        return ProfileServer.of(player).chosen();"),
            "the server lets anyone who has set sail fight with the blade in the hand");
        String quick = source("server/HakiQuick.java");
        Check.that(quick.contains("return profile.chosen() && com.hexhaki.piece.sword.KatanaItem.of(player.m_21205_()) != null;"),
            "WiFi Haki is the blade's: a blade in the main hand");
    }
}
