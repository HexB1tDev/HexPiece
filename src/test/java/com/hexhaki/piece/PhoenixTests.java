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

import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.phoenix.KickScene;
import com.hexhaki.piece.phoenix.PhoenixArt;
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.phoenix.PhoenixRules;
import com.hexhaki.piece.phoenix.SemiFlight;
import com.hexhaki.piece.server.PhoenixKit;
import com.hexhaki.piece.style.HandMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Tori Tori no Mi, Model: Phoenix: HexB1tDev's numbers, its kit, keys and forms (the Awakening the last unlock), HexB1tDev's
 * GeckoLib phoenix (the pack's model and clips as the game reads them, the points the server strikes from, the half form's wings and
 * tails), the player clips and first-person hands, its holds' guards, its effects finite and within the draw budget, and the old phoenix
 * gone.
 */
public final class PhoenixTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");

    private PhoenixTests() {
    }

    public static void main(String[] args) throws Exception {
        spec();
        budgets();
        kit();
        unlocks();
        forms();
        bullets();
        flames();
        kick();
        model();
        semi();
        armWings();
        clips();
        playerClips();
        hands();
        effects();
        wiring();
        gone();
        flight();
        wingbeat();
        Check.done("PhoenixTests");
    }

    /** HexB1tDev's numbers, word for word where there are any. */
    static void spec() {
        Check.that(PhoenixRules.REGEN_AFTER == 20 * 20, "the regeneration: after 20 seconds without taking any damage");
        Check.that(PhoenixRules.regenDue(1000, 1000 - PhoenixRules.REGEN_AFTER, 10.0F, 20.0F, false)
            && !PhoenixRules.regenDue(1000, 1001 - PhoenixRules.REGEN_AFTER, 10.0F, 20.0F, false)
            && !PhoenixRules.regenDue(1000, 0, 20.0F, 20.0F, false) && !PhoenixRules.regenDue(1000, 0, 10.0F, 20.0F, true),
            "the regeneration: due at 20 s, not a tick sooner, never at full health, once until the next wound");
        Check.that(PhoenixRules.CREW_SHARE > 0.0F && PhoenixRules.CREW_SHARE <= 0.1F, "a crewmate mends a small portion of its health");
        Check.that(PhoenixRules.FLAMES_REACH == 15.0, "Blue Flames: about 15 blocks");
        Check.that(PhoenixRules.RUSH_DASH == 14.0, "Flame Rush: a dash of about 14 blocks");
        double run = 0.0;
        double last = Double.MAX_VALUE;
        for (int t = 0; t < PhoenixRules.RUSH_TICKS; t++) {
            double step = PhoenixRules.rushStep(t);
            Check.that(step > 0.0 && step <= last + 1.0E-9, "Flame Rush: fastest as it starts, never a stop on the way (" + t + ")");
            last = step;
            run += step;
        }
        Check.that(Math.abs(run - PhoenixRules.RUSH_DASH) < 1.0E-6 && PhoenixRules.rushStep(PhoenixRules.RUSH_TICKS) == 0.0,
            "Flame Rush: its steps add up to the whole dash (" + run + ")");
        Check.that(PhoenixRules.BULLET_SPEED <= 0.6 && PhoenixRules.BULLET_CONE >= 20.0 && PhoenixRules.BULLET_FIRE > 0,
            "Phoenix Bullets: slow, scattered through a cone, burning on hit");
        Check.that(PhoenixRules.FLAMES_END < com.hexhaki.piece.soru.ConquestRules.radius(0.0) && PhoenixRules.FLAMES_REACH
            < com.hexhaki.piece.soru.ConquestRules.REACH, "Blue Flames: less thick and less wide than Napoleon's Conquest of the Sea");
        Check.that(PhoenixRules.TWISTER_CHARGE >= 20, "the tornado takes a while to charge");
        Check.that(PhoenixRules.twisterWind(PhoenixRules.TWISTER_WIND) == 0.0 && PhoenixRules.twisterWind(0.5) == 0.0
            && PhoenixRules.twisterWind(2.0) > PhoenixRules.twisterWind(8.0) && PhoenixRules.twisterWind(8.0) > 0.2, "its wind draws harder the nearer, none past its reach");
        Check.that(PhoenixRules.TWISTER_BURST < PhoenixRules.TWISTER_CAP && PhoenixRules.TWISTER_BLAST > PhoenixRules.TWISTER_RADIUS,
            "its burst within the move's own most, wider than its mouth");
        Check.that(PhoenixRules.sunBall(1.0) > PhoenixRules.sunBall(0.3) && PhoenixRules.sunBlast(1.0) > PhoenixRules.sunBlast(0.0)
            && PhoenixRules.sunCharge(PhoenixRules.SUN_FULL) == 1.0 && PhoenixRules.sunCharge(0) == 0.0,
            "Morning Sun: the longer it is charged, the bigger the ball and the blast");
        Check.that(PhoenixRules.POOL_LIFE > 40 && PhoenixRules.poolRadius(PhoenixRules.sunBlast(1.0)) > 1.0,
            "Morning Sun leaves lingering flames on the floor");
        Check.that(PhoenixRules.KICK_DAMAGE_FULL > PhoenixRules.KICK_DAMAGE, "the full form's Majestic Kick deals more damage");
        Check.that(PhoenixRules.Z_HOLD > 4 && PhoenixRules.Z_HOLD <= 20, "Z held, not tapped, for the full transformation");
    }

    /** The ability budgets against an ordinary 20-health body, a Mythical fruit at the top of each band; many blows budget the total. */
    static void budgets() {
        Check.that(PhoenixRules.RUSH_DAMAGE >= 2.0F && PhoenixRules.RUSH_DAMAGE <= 3.0F, "Flame Rush: an M1, 2 to 3");
        Check.that(PhoenixRules.BULLETS_CAP >= 5.0F && PhoenixRules.BULLETS_CAP <= 8.0F
            && PhoenixRules.BULLET_DAMAGE * PhoenixRules.BULLETS >= PhoenixRules.BULLETS_CAP, "Phoenix Bullets: a quick ability, 5 to 8 at most");
        Check.that(PhoenixRules.FLAMES_CAP >= 9.0F && PhoenixRules.FLAMES_CAP <= 13.0F, "Blue Flames: a signature, 9 to 13 at most");
        Check.that(PhoenixRules.KICK_DAMAGE >= 15.0F && PhoenixRules.KICK_DAMAGE_FULL <= 22.0F, "Majestic Kick: heavy, 15 to 22");
        Check.that(PhoenixRules.TWISTER_CAP >= 15.0F && PhoenixRules.TWISTER_CAP <= 22.0F, "the tornado: heavy and held, 15 to 22 at most");
        Check.that(PhoenixRules.SUN_DAMAGE >= 32.0F && PhoenixRules.SUN_DAMAGE <= 42.0F && PhoenixRules.sunDamage(0.0) < PhoenixRules.SUN_DAMAGE,
            "Morning Sun: an ultimate fully charged, 32 to 42, less held briefly");
        Check.that(PhoenixRules.POOL_CAP <= 6.0F, "the lingering flames only add a little");
    }

    static void kit() throws Exception {
        String[] human = {"[Z]", "[X]", "[C]", "[Z] hold"};
        for (int i = 0; i < human.length; i++) {
            Check.that(PhoenixKit.HUMAN.get(i).key().equals(human[i]), "the human's keys in order: " + human[i]);
        }
        Check.that(PhoenixKit.SEMI.get(0) == PhoenixKit.FORM && PhoenixKit.SEMI.get(1) == PhoenixKit.KICK && PhoenixKit.KICK.key().equals("[X]"),
            "the half form: Z, X Majestic Kick");
        Check.that(PhoenixKit.RUSH.key().equals("[LMB]") && PhoenixKit.TWISTER.key().equals("[X] hold") && PhoenixKit.SUN.key().equals("[C] hold")
            && PhoenixKit.KICK_FULL.key().equals("[V]"), "the full phoenix: M1 Flame Rush, X held the tornado, C held Morning Sun, V Majestic Kick");
        Check.that(PhoenixKit.SUN.name().contains("Morning Sun") && PhoenixKit.KICK.name().equals("Majestic Kick")
            && PhoenixKit.BULLETS.name().equals("Phoenix Bullets") && PhoenixKit.FLAMES.name().equals("Blue Flames")
            && PhoenixKit.RUSH.name().contains("Flame Rush"), "HexB1tDev's names");
        Check.that(PhoenixKit.key(PhoenixKit.BULLETS.slot()) == 0 && PhoenixKit.key(PhoenixKit.FLAMES.slot()) == 1
            && PhoenixKit.key(PhoenixKit.KICK_FULL.slot()) == 2 && PhoenixKit.key(PhoenixKit.FORM.slot()) == -1
            && PhoenixKit.TWISTER.slot() == PhoenixKit.BULLETS.slot() && PhoenixKit.KICK.slot() == PhoenixKit.BULLETS.slot()
            && PhoenixKit.SUN.slot() == PhoenixKit.FLAMES.slot(), "each form's moves on the same keys");
        for (List<FruitMove> list : List.of(PhoenixKit.HUMAN, PhoenixKit.SEMI, PhoenixKit.FULL)) {
            Check.that(list.contains(PhoenixKit.REGEN) && list.contains(PhoenixKit.MENDING), "the two passives in every form");
        }
        Check.that(PhoenixKit.REGEN.key().equals("passive") && PhoenixKit.MENDING.key().equals("passive") && PhoenixKit.REGEN.cooldown() == null,
            "the passives are passives");
        Check.that(PhoenixKit.of(PhoenixRules.HUMAN) == PhoenixKit.HUMAN && PhoenixKit.of(PhoenixRules.SEMI_IN) == PhoenixKit.SEMI
            && PhoenixKit.of(PhoenixRules.SEMI_OUT) == PhoenixKit.SEMI && PhoenixKit.of(PhoenixRules.FULL_IN) == PhoenixKit.FULL
            && PhoenixKit.of(PhoenixRules.FULL) == PhoenixKit.FULL, "the panel lists the form's own moves");
        Set<String> keys = new HashSet<>();
        for (FruitMove move : PhoenixKit.MOVES) {
            if (move.cooldown() != null) {
                Check.that(com.hexhaki.piece.progress.MoveBook.knows(move.cooldown()), "the book of moves has " + move.name());
                Check.that(keys.add(move.cooldown()), "each move its own cooldown: " + move.name());
            }
            Check.that(!move.description().matches("(?i).*\\byou(r)?\\b.*"), "in-game text never addresses the player: " + move.name());
        }
        Check.that(com.hexhaki.piece.progress.MoveBook.weight(PhoenixKit.RUSH) == com.hexhaki.piece.progress.MoveBook.Weight.BASIC,
            "Flame Rush, an M1, comes with its form");
        Check.that(FruitRanks.of(com.hexhaki.fruit.Fruit.TORI) == FruitRanks.Rank.MYTHICAL, "the Tori Tori no Mi is Mythical");
        FruitLore.Lore lore = FruitLore.of("TORI");
        Check.that(lore != null && lore.english().contains("Phoenix"), "its lore: Model: Phoenix");
        Check.that(com.hexhaki.fruit.Fruit.TORI.id.equals("tori"), "the enum's own id");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/item/tori_tori_no_mi.png")), "its icon stays");
    }

    /** The Awakening (the full phoenix) costs the most of all the fruit's moves, the half form next; every move is bought. */
    static void unlocks() {
        com.hexhaki.piece.progress.MoveBook.Weight awaken = com.hexhaki.piece.progress.MoveBook.weight(PhoenixKit.AWAKEN);
        Check.that(awaken == com.hexhaki.piece.progress.MoveBook.Weight.AWAKENING, "the full form is the fruit's Awakening");
        for (FruitMove move : PhoenixKit.MOVES) {
            Check.that(move == PhoenixKit.AWAKEN || com.hexhaki.piece.progress.MoveBook.weight(move).price < awaken.price,
                move.name() + " costs less than the Awakening");
        }
        Check.that(com.hexhaki.piece.progress.MoveBook.weight(PhoenixKit.FORM) == com.hexhaki.piece.progress.MoveBook.Weight.FORM,
            "the half form a transformation, at a transformation's price");
    }

    /** Z: a tap the half form and back, held the full phoenix (the Awakening, locked until unlocked); a tap of the full form back. */
    static void forms() {
        Check.that(PhoenixRules.form(PhoenixRules.HUMAN, false, true) == PhoenixRules.TO_SEMI, "human, tap: the half form");
        Check.that(PhoenixRules.form(PhoenixRules.HUMAN, true, true) == PhoenixRules.TO_FULL, "human, held: the full phoenix");
        Check.that(PhoenixRules.form(PhoenixRules.HUMAN, true, false) == PhoenixRules.TO_LOCKED, "held before the Awakening is unlocked: refused");
        Check.that(PhoenixRules.form(PhoenixRules.SEMI, false, true) == PhoenixRules.TO_HUMAN, "half form, tap: untransform");
        Check.that(PhoenixRules.form(PhoenixRules.SEMI, true, true) == PhoenixRules.TO_FULL, "half form, held: the full form");
        Check.that(PhoenixRules.form(PhoenixRules.FULL, false, true) == PhoenixRules.TO_HUMAN, "full form, tap: untransform fully");
        for (int phase : new int[] {PhoenixRules.SEMI_IN, PhoenixRules.SEMI_OUT, PhoenixRules.FULL_IN, PhoenixRules.FULL_OUT}) {
            Check.that(PhoenixRules.form(phase, false, true) == PhoenixRules.TO_NONE && PhoenixRules.length(phase) > 0,
                "never in the middle of a change, and each change timed: " + phase);
        }
        Check.that(PhoenixRules.next(PhoenixRules.SEMI_IN) == PhoenixRules.SEMI && PhoenixRules.next(PhoenixRules.FULL_IN) == PhoenixRules.FULL
            && PhoenixRules.next(PhoenixRules.SEMI_OUT) == PhoenixRules.HUMAN && PhoenixRules.next(PhoenixRules.FULL_OUT) == PhoenixRules.HUMAN,
            "each change runs on into its form, or back to the human");
        Check.that(PhoenixRules.fullGrow(PhoenixRules.FULL_IN, 0) == 0.0 && PhoenixRules.fullGrow(PhoenixRules.FULL_IN, PhoenixRules.FULL_IN_TICKS)
            == 1.0 && PhoenixRules.fullGrow(PhoenixRules.FULL_OUT, PhoenixRules.FULL_OUT_TICKS) == 0.0
            && !PhoenixRules.humanHidden(PhoenixRules.FULL_IN, 0) && PhoenixRules.humanHidden(PhoenixRules.FULL, 0)
            && !PhoenixRules.humanHidden(PhoenixRules.FULL_OUT, PhoenixRules.FULL_OUT_TICKS), "the bird comes out of the human's fire and goes back");
        // never a body swelling or shrinking: each form is there whole or not at all, swapped inside its fire
        for (int phase : new int[] {PhoenixRules.FULL_IN, PhoenixRules.FULL_OUT, PhoenixRules.SEMI_IN, PhoenixRules.SEMI_OUT}) {
            for (double t = 0; t <= 24.0; t += 0.25) {
                double g = PhoenixRules.semi(phase) ? PhoenixRules.semiGrow(phase, t) : PhoenixRules.fullGrow(phase, t);
                Check.that(g == 0.0 || g == 1.0, "a form is swapped whole, never scaled: " + phase + " at " + t);
            }
        }
        // the fire burns in the shape of the form to come before it is there, strongest at the swap
        Check.that(PhoenixRules.fireShape(PhoenixRules.FULL_IN, 1) == PhoenixRules.FIRE_HUMAN
            && PhoenixRules.fireShape(PhoenixRules.FULL_IN, PhoenixRules.BIRD_IN - 1) == PhoenixRules.FIRE_BIRD
            && PhoenixRules.fullGrow(PhoenixRules.FULL_IN, PhoenixRules.BIRD_IN - 1) == 0.0
            && PhoenixRules.humanHidden(PhoenixRules.FULL_IN, PhoenixRules.BIRD_IN - 1), "between the two: only the fire in the bird's shape");
        Check.that(PhoenixRules.firePower(PhoenixRules.FULL_IN, PhoenixRules.BIRD_IN) > 0.95
            && PhoenixRules.firePower(PhoenixRules.SEMI_IN, PhoenixRules.WINGS_SWAP) > 0.9
            && PhoenixRules.firePower(PhoenixRules.FULL_IN, PhoenixRules.BIRD_IN + 12) < 0.02, "the fire peaks at the swap and dies after it");
        Check.that(PhoenixRules.semiGrow(PhoenixRules.SEMI_IN, 0) == 0.0 && PhoenixRules.semiGrow(PhoenixRules.SEMI, 0) == 1.0
            && PhoenixRules.semiGrow(PhoenixRules.SEMI_OUT, PhoenixRules.SEMI_OUT_TICKS) == 0.0, "the wings come and go whole");
        Check.that(PhoenixRules.semi(PhoenixRules.SEMI_IN) && !PhoenixRules.semi(PhoenixRules.FULL) && PhoenixRules.full(PhoenixRules.FULL_OUT)
            && !PhoenixRules.full(PhoenixRules.SEMI), "half and full told apart");
        Check.that(PhoenixRules.FULL_FLY > PhoenixRules.SEMI_FLY && PhoenixRules.SEMI_FLY >= 0.05F, "both forms fly; the full phoenix faster");
    }

    /** The volley: every bullet inside the cone, spread across all of it, a little faster or slower each, the same on every side. */
    static void bullets() {
        double[] off = new double[3];
        double[] again = new double[3];
        double widest = 0.0;
        int left = 0;
        int right = 0;
        for (int k = 0; k < PhoenixRules.BULLETS; k++) {
            PhoenixRules.bullet(77, k, off);
            PhoenixRules.bullet(77, k, again);
            double r = Math.hypot(off[0], off[1]);
            Check.that(r <= PhoenixRules.BULLET_CONE + 1.0E-9 && off[2] >= 0.8 && off[2] <= 1.2, "bullet " + k + " inside the cone");
            Check.that(off[0] == again[0] && off[1] == again[1], "bullet " + k + " the same each time");
            widest = Math.max(widest, r);
            left += off[0] < -3.0 ? 1 : 0;
            right += off[0] > 3.0 ? 1 : 0;
        }
        Check.that(widest > PhoenixRules.BULLET_CONE * 0.6 && left >= 3 && right >= 3, "scattered across the cone, both sides");
        Check.that(PhoenixRules.BULLETS_AT + PhoenixRules.BULLETS <= PhoenixRules.BULLETS_LENGTH, "the volley within its clip");
        // bent to a mark: never faster or slower, never sharper than its turn, and it arrives from anywhere in the cone
        for (int side = -1; side <= 1; side += 2) {
            double yaw = Math.toRadians(PhoenixRules.BULLET_CONE) * side;
            double[] v = {Math.sin(yaw) * PhoenixRules.BULLET_SPEED, 0, Math.cos(yaw) * PhoenixRules.BULLET_SPEED};
            double[] at = {0, 0, 0};
            double near = 99.0;
            for (int i = 0; i < PhoenixRules.BULLET_LIFE; i++) {
                if (i >= PhoenixRules.BULLET_FREE) {
                    double[] was = v.clone();
                    PhoenixRules.bend(v, -at[0], -at[1], 12.0 - at[2], PhoenixRules.BULLET_TURN);
                    double speed = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                    Check.near(speed, PhoenixRules.BULLET_SPEED, 1.0E-9, "bent, never faster");
                    double cos = (v[0] * was[0] + v[1] * was[1] + v[2] * was[2]) / speed / speed;
                    Check.that(Math.acos(Math.min(1.0, cos)) <= PhoenixRules.BULLET_TURN + 1.0E-6, "never sharper than its turn");
                }
                for (int c = 0; c < 3; c++) {
                    at[c] += v[c];
                }
                near = Math.min(near, Math.sqrt(at[0] * at[0] + at[1] * at[1] + (at[2] - 12.0) * (at[2] - 12.0)));
            }
            Check.that(near < 0.6, "from the edge of the cone it still comes to its mark (" + near + ")");
        }
        double[] still = {0, 0, 0.5};
        PhoenixRules.bend(still, 0, 0, 0, PhoenixRules.BULLET_TURN);
        Check.that(still[2] == 0.5, "on its mark: it flies on");
    }

    /** Blue Flames runs out from the hand, reaches its 15 blocks, lasts and goes; a lane catches only what is in it. */
    static void flames() {
        Check.that(PhoenixRules.flamesLength(0, PhoenixRules.FLAMES_REACH) == 0.0
            && Math.abs(PhoenixRules.flamesLength(PhoenixRules.FLAMES_GROW, PhoenixRules.FLAMES_REACH) - 15.0) < 1.0E-9
            && PhoenixRules.flamesLength(PhoenixRules.FLAMES_GROW, 6.0) == 6.0
            && PhoenixRules.flamesLive(PhoenixRules.FLAMES_LIFE - 1) && !PhoenixRules.flamesLive(PhoenixRules.FLAMES_LIFE),
            "the vortex grows to 15 blocks, no further than a wall, and is gone at its life");
        // set off: a chain of blasts down its whole length, each reaching the next, none past its end; the lot within the move's own most
        for (double length : new double[] {1.0, 4.0, 9.0, 15.0}) {
            int n = PhoenixRules.flamesBlasts(length);
            double last = -PhoenixRules.FLAMES_BLAST;
            for (int k = 0; k < n; k++) {
                double at = PhoenixRules.flamesBlast(length, k);
                Check.that(at > last && at <= length && at - last <= PhoenixRules.FLAMES_BLAST * 2.0, "blast " + k + " of " + n + " meets the one before");
                last = at;
            }
            Check.that(last + PhoenixRules.FLAMES_BLAST >= length, "the last blast reaches the vortex's end (" + length + " blocks)");
        }
        Check.that(PhoenixRules.FLAMES_BURST < PhoenixRules.FLAMES_CAP, "the blast within the move's own most");
        Check.that(PhoenixRules.FLAMES_DRAG * (PhoenixRules.FLAMES_LIFE - PhoenixRules.FLAMES_FADE) >= PhoenixRules.FLAMES_REACH,
            "whatever it catches at its mouth is carried all the way to its end");
        double[] o = {0, 1, 0};
        double[] d = {0, 0, 1};
        Check.that(PhoenixRules.along(o, d, 15, 1.5, new double[] {0.5, 1, 7}, 0.3) > 6.0
            && PhoenixRules.along(o, d, 15, 1.5, new double[] {3.0, 1, 7}, 0.3) < 0.0
            && PhoenixRules.along(o, d, 15, 1.5, new double[] {0, 1, -3}, 0.3) < 0.0, "the lane: in it, beside it, behind the hand");
        double[] level = PhoenixRules.level(0.0, -80.0, PhoenixRules.FLAMES_PITCH);
        Check.near(Math.toDegrees(Math.asin(level[1])), PhoenixRules.FLAMES_PITCH, 1.0E-6, "a vortex lying on its side: its pitch kept near level");
    }

    /** Majestic Kick's scene: its beats in order, the body and the camera never jumping but at a cut, everything back as it was at its end. */
    static void kick() {
        int[] beats = {0, KickScene.LIGHT, KickScene.RISE, KickScene.APEX, KickScene.DIVE, KickScene.CONTACT, KickScene.HIT, KickScene.CLEAR, KickScene.HOME,
            KickScene.OVER};
        for (int i = 1; i < beats.length; i++) {
            Check.that(beats[i] > beats[i - 1], "the kick's beats in order");
        }
        Check.that(KickScene.OVER >= 100, "a scene of five seconds and more, in both forms");
        Check.that(KickScene.rise(KickScene.RISE) == 0.0 && KickScene.rise(KickScene.APEX) == 1.0 && KickScene.fall(KickScene.DIVE) == 0.0
            && KickScene.fall(KickScene.CONTACT) == 1.0 && KickScene.spring(KickScene.HIT) == 0.0 && KickScene.spring(KickScene.CLEAR) == 1.0,
            "up, down and off again, each on its beats");
        Check.that(KickScene.lean(KickScene.CONTACT) == KickScene.lean(KickScene.HIT) && KickScene.tilt(KickScene.CONTACT) == KickScene.tilt(KickScene.HIT),
            "the kicker still while the foot is on the body");
        Check.that(Math.floorMod((int) Math.round(KickScene.lean(KickScene.OVER)), 360) == 0 && KickScene.tilt(KickScene.OVER) == 0.0
            && KickScene.talonShare(KickScene.OVER) == 0.0 && KickScene.beatShare(KickScene.OVER) == 0.0 && KickScene.fire(KickScene.OVER) == 0.0
            && KickScene.home(KickScene.OVER) == 1.0 && KickScene.bars(KickScene.OVER) == 0.0 && KickScene.fov(KickScene.OVER) == 0.0
            && KickScene.white(KickScene.OVER) == 0.0 && KickScene.bars(0.0) == 0.0, "the scene hands everything back as it was");
        Check.that(KickScene.fire(KickScene.RISE) > 0.75 && KickScene.fire(KickScene.CONTACT) > 0.99, "the leg ablaze before it climbs, hardest as it lands");
        for (boolean full : new boolean[] {false, true}) {
            double[] toe = full ? rig().talonAt(PhoenixRules.FULL_SCALE, KickScene.REARED) : KickScene.FOOT;
            double[] stop = KickScene.stop(0.3, 1.8, toe);
            double[] at = new double[2];
            double[] cam = new double[3];
            double[] aim = new double[3];
            double[] cam0 = new double[3];
            double[] aim0 = new double[3];
            java.util.Set<Integer> cuts = new java.util.HashSet<>();
            for (int c : KickScene.CUTS) {
                cuts.add(c);
            }
            for (int k = 0; k <= KickScene.OVER * 10; k++) {
                double t = k / 10.0;
                KickScene.path(full, t, new double[] {-9.0, 0.4}, stop, KickScene.line(full), at);
                at[1] -= full ? KickScene.sunk(t, 1.8, toe) : 0.0;
                KickScene.camera(full, t, 0.3, 1.8, at, cam, aim);
                double far = Math.sqrt(Math.pow(cam[0] - aim[0], 2) + Math.pow(cam[1] - aim[1], 2) + Math.pow(cam[2] - aim[2], 2));
                Check.that(far > 1.0 && far < 40.0, "the camera stands off what it films at " + t + " (" + far + ")");
                if (k > 0 && !(k % 10 == 0 && cuts.contains(k / 10))) {
                    double step = Math.max(Math.abs(cam[0] - cam0[0]), Math.max(Math.abs(cam[1] - cam0[1]), Math.abs(cam[2] - cam0[2])));
                    double look = Math.max(Math.abs(aim[0] - aim0[0]), Math.max(Math.abs(aim[1] - aim0[1]), Math.abs(aim[2] - aim0[2])));
                    Check.that(step < 0.6 && look < 0.6, "the camera moves on and never jumps within a shot, " + (full ? "full" : "half") + " at " + t + " ("
                        + step + ", " + look + ")");
                }
                System.arraycopy(cam, 0, cam0, 0, 3);
                System.arraycopy(aim, 0, aim0, 0, 3);
            }
        }
        Check.that(PhoenixRules.KICK_THROW_FULL > PhoenixRules.KICK_THROW && PhoenixRules.KICK_THROW >= 1.0, "thrown as Thunder Bagua throws");
        Check.that(PhoenixRules.KICK_RANGE >= 16.0, "it locks on from afar");
    }

    static PhoenixRig rig() {
        PhoenixRig rig = PhoenixRig.get();
        Check.that(rig != null, "the phoenix's model and clips are in the jar (tools/phoenix_pack.py)");
        return rig;
    }

    /** Majestic Kick's path: dead still where it was cast, then up, down onto the foe with the foot (or the talon) on it, and off it. */
    static void kick(PhoenixRig rig) {
        double[] talon = rig.talonAt(PhoenixRules.FULL_SCALE, KickScene.REARED);
        double[] level = rig.talonAt(PhoenixRules.FULL_SCALE, 0.0);
        double[] plain = rig.talonAt(PhoenixRules.FULL_SCALE);
        Check.that(Math.abs(level[0] - plain[0]) < 1.0E-9 && Math.abs(level[1] - plain[1]) < 1.0E-9, "the talon untilted where the clip has it");
        Check.that(talon[0] > 0.5 && talon[1] > plain[1], "reared back, its talon ahead of it and raised (" + talon[0] + ", " + talon[1] + ")");
        // the half form's sole at the blow, by its own clip and the scene's lean
        float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample("phoenix_majestic", KickScene.CONTACT + 0.5F);
        double[] sole = com.hexhaki.piece.style.StyleRig.limb(pose, com.hexhaki.piece.style.StyleRig.RIGHT_LEG, 1.0, 0.0);
        double a = Math.toRadians(KickScene.lean(KickScene.CONTACT));
        double ahead = (sole[1] - 0.9) * Math.sin(a) + sole[2] * Math.cos(a);
        double up = (sole[1] - 0.9) * Math.cos(a) - sole[2] * Math.sin(a) + 0.9;
        Check.that(Math.abs(ahead - KickScene.FOOT[0]) < 0.2 && Math.abs(up - KickScene.FOOT[1]) < 0.2, "the sole where the scene puts it on the foe ("
            + ahead + ", " + up + ")");
        for (boolean full : new boolean[] {false, true}) {
            double[] toe = full ? talon : KickScene.FOOT;
            for (double[] foe : new double[][] {{0.3, 1.8}, {0.7, 1.4}, {0.2, 0.7}, {2.0, 6.0}}) {
                double[] stop = KickScene.stop(foe[0], foe[1], toe);
                Check.that(stop[1] >= -foe[1] * 0.5 - 1.0E-9, "never carried under the ground the foe stands on");
                double[] from = {-12.0, 1.0};
                double[] at = new double[2];
                double[] last = null;
                double top = 0.0;
                for (double t = 0.0; t <= KickScene.OVER; t += 0.25) {
                    KickScene.path(full, t, from, stop, KickScene.line(full), at);
                    if (t <= KickScene.RISE) {
                        Check.that(at[0] == from[0] && at[1] == from[1], "stopped dead where it was cast until it climbs (" + t + ")");
                    }
                    if (t >= KickScene.CONTACT && t <= KickScene.HIT) {
                        double foot = at[0] + toe[0];
                        double high = at[1] + toe[1] - KickScene.sunk(t, foe[1], toe);
                        Check.that(Math.abs(foot + foe[0]) < 1.0E-9 && Math.abs(high) < 1.0E-9, "the foot on the foe's middle, and there until the blow");
                    }
                    if (last != null) {
                        Check.that(Math.hypot(at[0] - last[0], at[1] - last[1]) < 1.6, "it never leaps from one place to another (" + t + ")");
                    }
                    last = at.clone();
                    top = Math.max(top, at[1]);
                }
                Check.that(top > stop[1] + 5.0, "high over the foe before it falls (" + top + ")");
                Check.that(at[0] < stop[0] - 2.0 && at[1] > stop[1] + 1.0, "sprung back off it at the end");
            }
        }
    }

    static String fxSource() throws java.io.IOException {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/phoenix/PhoenixFx.java"));
    }

    /** HexB1tDev's model as the game reads it: every cube and bone, every clip, the points the moves strike from in their own bones. */
    static void model() throws Exception {
        PhoenixRig rig = rig();
        String geo;
        try (var in = PhoenixTests.class.getResourceAsStream(PhoenixRig.GEO)) {
            geo = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        int cubes = geo.split("\"origin\"", -1).length - 1;
        Check.that(cubes == 996 && rig.boneNames().size() == 58, "the model whole: 996 cubes, 58 bones (" + cubes + ", " + rig.boneNames().size() + ")");
        for (String clip : PhoenixRig.CLIPS) {
            Check.that(rig.length(clip) > 0.5, "the clip " + clip + " is there");
        }
        // standing on the ground: its toes on the floor; flying: its body where the player's is
        PhoenixRig.State ground = new PhoenixRig.State();
        double toe = rig.point(rig.matrices(rig.pose(ground)), "R_toe_1", PhoenixRig.TALON_R)[1] * PhoenixRules.FULL_SCALE;
        Check.that(Math.abs(toe) < 0.12, "standing, its talons on the floor (" + toe + ")");
        PhoenixRig.State air = new PhoenixRig.State();
        air.air = 1.0;
        for (double t = 0; t < 1.8; t += 0.3) {
            air.seconds = t;
            double chest = rig.point(rig.matrices(rig.pose(air)), "torso", PhoenixRig.CHEST)[1] * PhoenixRules.FULL_SCALE;
            Check.that(chest > 0.8 && chest < 2.6, "hovering, its body at the player's own height, the clip's lift taken out (" + chest + ")");
        }
        // Morning Sun is wholly ahead of the beak, whatever its size: its flames never reach back to the head
        for (double c = 0.0; c <= 1.0; c += 0.1) {
            double ball = PhoenixRules.sunBall(c);
            Check.that(PhoenixRules.sunAhead(ball) > ball * PhoenixRules.SUN_REACH, "Morning Sun hangs ahead of the beak at " + c);
        }
        kick(rig);
        // the points lie on their bones: the talon ahead of and under the foot, the beak far ahead of the chest, the mouth before it
        double[][] rest = rig.matrices(new java.util.HashMap<>());
        double[] talon = rig.point(rest, "R_toe_1", PhoenixRig.TALON_R);
        double[] foot = rig.point(rest, "R_foot", PhoenixRig.FOOT_R);
        double[] beak = rig.point(rest, "head", PhoenixRig.BEAK_TIP);
        double[] mouth = rig.point(rest, "head", PhoenixRig.MOUTH);
        double[] chest = rig.point(rest, "torso", PhoenixRig.CHEST);
        Check.that(talon[2] < foot[2] - 0.4 && talon[1] < foot[1] && talon[0] > 0.3, "the right talon: its toe ahead of its foot, on the right");
        Check.that(beak[2] < chest[2] - 2.0 && mouth[2] < beak[2], "the beak far ahead of the chest, the mouth's ball before it");
        Check.that(within(geo, "R_toe_1", PhoenixRig.TALON_R, 1.5) && within(geo, "head", PhoenixRig.BEAK_TIP, 1.5)
            && within(geo, "R_foot", PhoenixRig.FOOT_R, 2.5) && within(geo, "R_shank", PhoenixRig.SHIN_R, 2.5), "each point inside (or on) its bone's cubes");
        // its size: a wingspan of about ten blocks beside the player
        double span = rig.point(rest, "R_hand_fire", PhoenixRig.WING_TIP_R)[0] - rig.point(rest, "L_hand_fire", PhoenixRig.WING_TIP_L)[0];
        Check.that(span * PhoenixRules.FULL_SCALE > 8.5 && span * PhoenixRules.FULL_SCALE < 12.0, "the full phoenix's span (" + span
            * PhoenixRules.FULL_SCALE + " blocks)");
        // the server's moments: the talon kick reaches forward at its blow, the beak lifts as it opens
        double[] k0 = rig.point(PhoenixRig.TALON, 0.0, "R_toe_1", PhoenixRig.TALON_R);
        double[] k1 = rig.point(PhoenixRig.TALON, 0.84, "R_toe_1", PhoenixRig.TALON_R);
        Check.that(k1[2] < k0[2] - 0.5, "talon_kick drives the talon forward to its blow (" + k0[2] + " to " + k1[2] + ")");
        double[] b0 = rig.point(PhoenixRig.BEAK, 0.0, "head", PhoenixRig.BEAK_TIP);
        double[] b1 = rig.point(PhoenixRig.BEAK, 0.7, "head", PhoenixRig.BEAK_TIP);
        Check.that(b1[1] > b0[1], "beak_open raises the head as Morning Sun gathers (" + b0[1] + " to " + b1[1] + ")");
    }

    /** Whether a point (Blockbench pixels) lies within {@code slack} pixels of one of {@code bone}'s cubes, as GeckoLib reads them. */
    @SuppressWarnings("unchecked")
    static boolean within(String geo, String bone, double[] px, double slack) {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(geo);
        List<Object> bones = (List<Object>) ((Map<String, Object>) ((List<Object>) root.get("minecraft:geometry")).get(0)).get("bones");
        for (Object o : bones) {
            Map<String, Object> b = (Map<String, Object>) o;
            if (!bone.equals(b.get("name")) || !(b.get("cubes") instanceof List<?> cubes)) {
                continue;
            }
            for (Object c : cubes) {
                Map<String, Object> cube = (Map<String, Object>) c;
                List<Object> origin = (List<Object>) cube.get("origin");
                List<Object> size = (List<Object>) cube.get("size");
                double ox = ((Number) origin.get(0)).doubleValue();
                double sx = ((Number) size.get(0)).doubleValue();
                double x0 = -(ox + sx);
                double x1 = -ox;
                double y0 = ((Number) origin.get(1)).doubleValue();
                double z0 = ((Number) origin.get(2)).doubleValue();
                double y1 = y0 + ((Number) size.get(1)).doubleValue();
                double z1 = z0 + ((Number) size.get(2)).doubleValue();
                // a turned cube: its turn about its pivot ignored, the slack covering it for the small turns of these
                if (px[0] >= x0 - slack && px[0] <= x1 + slack && px[1] >= y0 - slack && px[1] <= y1 + slack && px[2] >= z0 - slack
                    && px[2] <= z1 + slack) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The half form: only the model's wings and tails, big, at the shoulder blades and the lower back, beating, the body held still. */
    /**
     * The half form's arms ARE the wings (Marco's hybrid): the player's arms and sleeves are not drawn, each wing of the model is laid down
     * its own arm from the shoulder and moved by it, the wings' own beat stilled, and the half form's flight clips spread and beat the
     * arms as wings.
     */
    @SuppressWarnings("unchecked")
    static void armWings() throws Exception {
        PhoenixRig rig = rig();
        double turn = PhoenixRig.armWingTurn();
        Check.that(turn > 100.0 && turn < 130.0, "the turn that lays the wing down the arm: " + turn);
        // the wing's line from root to hand, turned by it (about Z, the GeckoLib frame), runs straight down the arm
        double dx = PhoenixRig.ARM_WING_HAND[0] - PhoenixRig.ARM_WING_ROOT[0];
        double dy = PhoenixRig.ARM_WING_HAND[1] - PhoenixRig.ARM_WING_ROOT[1];
        double a = Math.toRadians(-turn);
        double rx = dx * Math.cos(a) - dy * Math.sin(a);
        double ry = dx * Math.sin(a) + dy * Math.cos(a);
        Check.that(Math.abs(rx) < 1.0E-6 && ry < 0.0, "the right wing runs down the right arm: " + rx + ", " + ry);
        double[][] rest = rig.matrices(new java.util.HashMap<>());
        double[] root = rig.point(rest, "R_arm", PhoenixRig.ARM_WING_ROOT);
        Check.that(Math.abs(root[0] * 16.0 - PhoenixRig.ARM_WING_ROOT[0]) < 0.5 && Math.abs(root[1] * 16.0 - PhoenixRig.ARM_WING_ROOT[1]) < 0.5,
            "the wing's root is the R_arm bone's own pivot");
        PhoenixRig.State s = new PhoenixRig.State();
        s.air = 1.0;
        s.seconds = 0.6;
        Map<String, double[]> pose = rig.semi(s);
        rig.still(pose, PhoenixRig.RIGHT_WING);
        rig.still(pose, PhoenixRig.LEFT_WING);
        for (String bone : rig.drawn(List.of("R_arm", "L_arm"))) {
            Check.that(isZero(pose.get(bone)), "the arm beats the wing, never the wing's own loop: " + bone);
        }
        Check.that(rig.drawn(PhoenixRig.RIGHT_WING).size() + rig.drawn(PhoenixRig.LEFT_WING).size() + rig.drawn(PhoenixRig.TAILS).size()
            == rig.drawn(PhoenixRig.SEMI_ROOTS).size(), "the wings and the tails are the whole half form");
        String fx = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/phoenix/PhoenixFx.java"));
        Check.that(fx.contains("model.f_102811_, model.f_103375_, model.f_102812_, model.f_103374_") && fx.contains("hideArms(RenderPlayerEvent.Pre"),
            "the player's arms and sleeves are not drawn in the half form");
        Check.that(fx.contains("(right ? model.f_102811_ : model.f_102812_).m_104299_(pose)"), "each wing drawn on its own arm");
        // the flight clips spread the arms out as wings: never hanging at the sides
        for (String clip : new String[] {"phoenix_semi_hover", "phoenix_semi_fly", "phoenix_semi_quick", "phoenix_semi_fast"}) {
            String json = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip
                + ".json"));
            Map<String, Object> emote = (Map<String, Object>) ((Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(json)).get("emote");
            int rolls = 0;
            for (Object o : (List<Object>) emote.get("moves")) {
                Map<String, Object> move = (Map<String, Object>) o;
                Object arm = move.get("rightArm");
                if (arm instanceof Map<?, ?> part && part.get("roll") instanceof Number roll) {
                    Check.that(roll.doubleValue() >= 45.0, clip + ": the right arm spread out as a wing (roll " + roll + ")");
                    rolls++;
                }
            }
            Check.that(rolls >= 3, clip + ": its wings keyed");
        }
    }

    static void semi() {
        PhoenixRig rig = rig();
        Set<String> drawn = rig.drawn(PhoenixRig.SEMI_ROOTS);
        Check.that(drawn.contains("R_arm") && drawn.contains("L_hand_fire") && drawn.contains("tail_middle_7") && drawn.contains("tail_left_6")
            && drawn.contains("tail_right_1"), "the half form wears both wings and the three tails");
        Check.that(!drawn.contains("torso") && !drawn.contains("head") && !drawn.contains("neck_1") && !drawn.contains("R_thigh")
            && !drawn.contains("L_toe_2") && !drawn.contains("root"), "never the bird's body, head or legs");
        Check.that(drawn.size() == 12 + 19, "every bone of the wings and tails: " + drawn.size());
        PhoenixRig.State s = new PhoenixRig.State();
        s.air = 1.0;
        double lowest = Double.MAX_VALUE;
        double highest = -Double.MAX_VALUE;
        for (double t = 0; t < 1.8; t += 0.15) {
            s.seconds = t;
            Map<String, double[]> pose = rig.semi(s);
            Check.that(isZero(pose.get("root")) && isZero(pose.get("torso")), "the body under the wings held still (the wings stay on the back)");
            double y = rig.point(rig.matrices(pose), "R_hand_fire", PhoenixRig.WING_TIP_R)[1];
            lowest = Math.min(lowest, y);
            highest = Math.max(highest, y);
        }
        Check.that((highest - lowest) * PhoenixRules.SEMI_SCALE > 0.5, "the wings beat (" + (highest - lowest) * PhoenixRules.SEMI_SCALE + " blocks)");
        Map<String, double[]> pose = rig.semi(s);
        PhoenixRules.semiTails(pose);
        double[][] m = rig.matrices(pose);
        double[] tail = rig.point(m, "tail_middle_1", new double[] {0.0, 27.9, 11.0});
        double[] wing = rig.point(m, "R_arm", new double[] {5.4, 32.0, -5.7});
        double dropPx = (wing[1] - tail[1]) * 16.0 * PhoenixRules.SEMI_SCALE;
        double behindPx = (tail[2] - wing[2]) * 16.0 * PhoenixRules.SEMI_SCALE;
        Check.that(dropPx > 5.0 && dropPx < 11.0 && behindPx > -1.0 && behindPx < 3.0, "the tails from the lower back, under the wings ("
            + dropPx + " px down, " + behindPx + " px behind)");
        double[][] rest = rig.matrices(new java.util.HashMap<>());
        double span = rig.point(rest, "R_hand_fire", PhoenixRig.WING_TIP_R)[0] - rig.point(rest, "L_hand_fire", PhoenixRig.WING_TIP_L)[0];
        Check.that(span * PhoenixRules.SEMI_SCALE * 0.9375 > 3.5, "the half form's wings big: " + span * PhoenixRules.SEMI_SCALE * 0.9375 + " blocks");
    }

    static boolean isZero(double[] p) {
        for (double v : p) {
            if (Math.abs(v) > 1.0E-12) {
                return false;
            }
        }
        return true;
    }

    /** The loops share the pose by speed and height and sum to one; on the ground it walks, in the air it flies, coming down it glides. */
    static void clips() {
        PhoenixRig.State s = new PhoenixRig.State();
        for (double air : new double[] {0.0, 0.5, 1.0}) {
            for (double speed : new double[] {0.0, 0.1, 0.3, 0.6, 1.2}) {
                for (double climb : new double[] {-0.5, 0.0, 0.3}) {
                    s.air = air;
                    s.speed = speed;
                    s.climb = climb;
                    double sum = 0.0;
                    for (double w : PhoenixRig.shares(s)) {
                        Check.that(w >= -1.0E-9, "no share below nothing");
                        sum += w;
                    }
                    Check.near(sum, 1.0, 1.0E-9, "the shares sum to one (air " + air + ", speed " + speed + ", climb " + climb + ")");
                }
            }
        }
        s.air = 0.0;
        s.speed = PhoenixRig.WALK_SPEED;
        s.climb = 0.0;
        Check.that(PhoenixRig.shares(s)[1] > 0.95, "on the ground at a walk: the walk");
        s.air = 1.0;
        s.speed = 1.2;
        Check.that(PhoenixRig.shares(s)[4] > 0.95, "in the air at a sprint: the fast flight");
        s.speed = 0.5;
        s.climb = -0.4;
        Check.that(PhoenixRig.shares(s)[5] > 0.9, "coming down on: the glide");
        s.speed = 0.0;
        s.climb = 0.0;
        Check.that(PhoenixRig.shares(s)[2] > 0.95, "hanging in the air: the hover");
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> emote(String name) throws Exception {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(Files.readString(ANIMATIONS.resolve(name + ".json")));
        return (Map<String, Object>) root.get("emote");
    }

    @SuppressWarnings("unchecked")
    static boolean keyed(Map<String, Object> emote, int tick, String part) {
        for (Object o : (List<Object>) emote.get("moves")) {
            Map<String, Object> m = (Map<String, Object>) o;
            if (((Number) m.get("tick")).intValue() == tick && (part == null || m.containsKey(part))) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    static boolean anyKey(Map<String, Object> emote, String part) {
        for (Object o : (List<Object>) emote.get("moves")) {
            if (((Map<String, Object>) o).containsKey(part)) {
                return true;
            }
        }
        return false;
    }

    /** The player clips: each beat on the tick the server acts on, no head keyed, the legs only in the kick and the half form's flight. */
    static void playerClips() throws Exception {
        Map<String, Object> bullets = emote("phoenix_bullets");
        Map<String, Object> flames = emote("phoenix_blue_flames");
        Map<String, Object> kick = emote("phoenix_majestic");
        Check.that(keyed(bullets, PhoenixRules.BULLETS_AT, "rightArm"), "Phoenix Bullets: the arm pointed out as the first bullet leaves");
        Check.that(keyed(flames, PhoenixRules.FLAMES_AT, "rightArm"), "Blue Flames: the arm thrust out as the vortex leaves");
        for (int beat : new int[] {KickScene.LIGHT, KickScene.RISE, KickScene.APEX, KickScene.DIVE, KickScene.CONTACT, KickScene.HIT, KickScene.CLEAR}) {
            Check.that(keyed(kick, beat, "rightLeg") && keyed(kick, beat, "head"), "Majestic Kick's body on the scene's own beats (" + beat + ")");
        }
        Check.that(((Number) kick.get("endTick")).intValue() == KickScene.OVER, "Majestic Kick's clip as long as the scene");
        for (String name : new String[] {"phoenix_bullets", "phoenix_blue_flames", "phoenix_burst", "phoenix_majestic", "phoenix_semi_hover", "phoenix_semi_fly",
            "phoenix_semi_quick", "phoenix_semi_fast"}) {
            Map<String, Object> e = emote(name);
            Check.that(!anyKey(e, "head") || name.equals("phoenix_majestic"), name + ": no clip of the fruit but its cutscene keys the head");
        }
        Check.that(!anyKey(bullets, "rightLeg") && !anyKey(flames, "leftLeg") && anyKey(kick, "rightLeg"), "only the kick of the moves keys the legs");
        int lastLength = Integer.MAX_VALUE;
        for (String name : new String[] {"phoenix_semi_hover", "phoenix_semi_fly", "phoenix_semi_quick", "phoenix_semi_fast"}) {
            Map<String, Object> e = emote(name);
            Check.that(Boolean.TRUE.equals(e.get("isLoop")) && anyKey(e, "rightLeg"), name + ": a loop, its legs never the walk's");
            int length = ((Number) e.get("endTick")).intValue();
            Check.that(length < lastLength, name + ": the wings beat faster the faster it flies (" + length + " ticks a beat)");
            lastLength = length;
        }
        Check.that(!Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/phoenix_semi_glide.json")),
            "no still glide: the wings always beat");
        // the clip by speed, and the body laid along its flight as an elytra's flier: upright hanging, flat at speed, head first diving
        Check.that(com.hexhaki.piece.phoenix.SemiFlight.clip(0.02).equals("phoenix_semi_hover")
            && com.hexhaki.piece.phoenix.SemiFlight.clip(0.3).equals("phoenix_semi_fly")
            && com.hexhaki.piece.phoenix.SemiFlight.clip(0.7).equals("phoenix_semi_quick")
            && com.hexhaki.piece.phoenix.SemiFlight.clip(1.2).equals("phoenix_semi_fast"), "its wings quicken with its speed");
        Check.near(com.hexhaki.piece.phoenix.SemiFlight.lean(0, 0, 0), 0.0, 1e-9, "hanging in the air: upright");
        Check.near(com.hexhaki.piece.phoenix.SemiFlight.lean(0, 0, 1.0), 90.0, 1e-6, "flying level at speed: flat");
        Check.that(com.hexhaki.piece.phoenix.SemiFlight.lean(0, -0.8, 0.8) > 120.0
            && com.hexhaki.piece.phoenix.SemiFlight.lean(0, 0.8, 0.8) < 60.0, "a dive head first, a climb more upright");
        Check.that(com.hexhaki.piece.phoenix.SemiFlight.lean(0, 0, 0.3) > 20.0
            && com.hexhaki.piece.phoenix.SemiFlight.lean(0, 0, 0.3) < 70.0, "slower, part of the way");
        String flight = Files.readString(SRC.resolve("client/phoenix/PhoenixFlight.java"));
        Check.that(flight.contains("PRIORITY = 870"), "the half form's flight under the moves' clips (900), so Majestic Kick shows over it");
    }

    /** The first-person hand moves with each move of the human and the half form, on screen and never jumping. */
    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String clip : new String[] {"phoenix_bullets", "phoenix_blue_flames", "phoenix_burst", "phoenix_majestic"}) {
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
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

    /** Every effect finite, within the draw budget at its busiest, gone at its end, and never black. */
    static void effects() {
        int[] count = {0};
        boolean[] finite = {true};
        int[] darkest = {255};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
            for (int c : argb) {
                if ((c >>> 24) > 24) {
                    darkest[0] = Math.min(darkest[0], Math.max((c >> 16) & 255, Math.max((c >> 8) & 255, c & 255)));
                }
            }
        };
        String[] names = {"bullet", "burst", "vortex", "talon leg", "kick", "rush", "tornado", "gathering", "sun", "sun in flight", "boom", "pool",
            "regeneration", "change", "mend", "blast", "chain", "tornado's burst"};
        int[] most = {900, 3000, 9000, 6000, 6000, 4000, 9000, 3000, 6000, 7000, 9000, 6000, 4000, 7000, 2500, 5000, 9000, 8000};
        double[] lives = {PhoenixRules.BULLET_LIFE, PhoenixArt.BURST_LIFE, PhoenixRules.FLAMES_LIFE, 40, PhoenixArt.KICK_LIFE, PhoenixArt.RUSH_LIFE,
            PhoenixRules.TWISTER_MOST, PhoenixRules.TWISTER_CHARGE, 60, 25, PhoenixArt.BOOM_LIFE, PhoenixRules.POOL_LIFE, PhoenixRules.REGEN_BURN,
            PhoenixRules.FULL_IN_TICKS + 6, PhoenixArt.MEND_LIFE, PhoenixArt.blastLife(3.0),
            PhoenixArt.chainLife(PhoenixRules.FLAMES_REACH), PhoenixArt.SCATTER_LIFE};
        for (int which = 0; which < names.length; which++) {
            int busiest = 0;
            for (double age = 0.0; age <= lives[which]; age += 1.0) {
                count[0] = 0;
                draw(sink, which, age);
                busiest = Math.max(busiest, count[0]);
            }
            Check.that(finite[0], names[which] + ": every corner finite");
            Check.that(busiest <= most[which], names[which] + " within its budget (" + busiest + " of " + most[which] + " quads at its busiest)");
            Check.that(busiest > 0, names[which] + " is drawn");
        }
        count[0] = 0;
        PhoenixArt.burst(sink, 0, 1, 5, 0, 0, 1, 1.0, PhoenixArt.BURST_LIFE + 1, 3);
        PhoenixArt.kickBurst(sink, 0, 1, 5, 0, 0, 1, true, PhoenixArt.KICK_LIFE + 1, 3);
        PhoenixArt.vortex(sink, 0, 1, 2, 0, 0, 1, 1, 0, 0, 0, 1, 0, 15, PhoenixRules.FLAMES_LIFE + 1, 3);
        PhoenixArt.chain(sink, 0, 1, 2, 0, 0, 1, 15, PhoenixArt.chainLife(15) + 1, 3);
        PhoenixArt.scatter(sink, 0, -2, 6, 1.0, PhoenixArt.SCATTER_LIFE + 1, 3);
        PhoenixArt.boom(sink, 0, 1, 8, 6, PhoenixArt.BOOM_LIFE + 1, 3);
        PhoenixArt.pool(sink, 0, 0, 8, 3, PhoenixRules.POOL_LIFE + 1, 3, null);
        PhoenixArt.twister(sink, 0, -2, 6, 50, PhoenixRules.TWISTER_FALL_TICKS + 1, 3);
        Check.that(count[0] == 0, "every effect gone at its end (" + count[0] + " quads left)");
        Check.that(darkest[0] >= 0x30, "no black lines or ink round any blow: the darkest colour drawn is " + Integer.toHexString(darkest[0]));
        Check.that(PhoenixArt.BANDS[5] != PhoenixArt.BANDS[6] && (PhoenixArt.BANDS[6] >> 16 & 255) > 200 && (PhoenixArt.BANDS[3] & 255) > 200,
            "blue and yellow flames: blue bands, gold hearts");
    }

    static void draw(FireMesh.Sink sink, int which, double age) {
        switch (which) {
            case 0 -> PhoenixArt.bullet(sink, 0, 1.3, 3, 0, 0, 0.55, age, 5);
            case 1 -> PhoenixArt.burst(sink, 0, 1.2, 3, 0, 0, 1, 1.0, age, 5);
            case 2 -> PhoenixArt.vortex(sink, 0, 1.2, 2, 0, 0, 1, 1, 0, 0, 0, 1, 0,
                PhoenixRules.flamesLength(age, PhoenixRules.FLAMES_REACH), age, 5);
            case 3 -> PhoenixArt.talonLeg(sink, 0.1, 0.9, 2.5, 0.1, 0.5, 2.9, 0, -0.2, 1, 0, 0, 0.3, 1.0, age, 5);
            case 4 -> PhoenixArt.kickBurst(sink, 0, 1.2, 5, 0, 0, 1, true, age, 5);
            case 5 -> PhoenixArt.rush(sink, 0, 1.0, 4, 0, 0, 1, 1.0, age, 5);
            case 6 -> PhoenixArt.twister(sink, 0, -1.5, 9, age, -1.0, 5);
            case 7 -> PhoenixArt.gathering(sink, 0, -1.0, 5, age, 5);
            case 8 -> PhoenixArt.sunBall(sink, 0, 1.5, 4, PhoenixRules.sunBall(PhoenixRules.sunCharge(age)), age, 5);
            case 9 -> PhoenixArt.sunFlight(sink, 0, 1.5, 4 + age * PhoenixRules.SUN_SPEED, 0, 0, PhoenixRules.SUN_SPEED, PhoenixRules.sunBall(1.0), age, 5);
            case 10 -> PhoenixArt.boom(sink, 0, 1.0, 14, PhoenixRules.sunBlast(1.0), age, 5);
            case 11 -> PhoenixArt.pool(sink, 0, -1.5, 8, PhoenixRules.poolRadius(PhoenixRules.sunBlast(1.0)), age, 5, null);
            case 12 -> PhoenixArt.regen(sink, 0, -1.6, 3, 1.8, age, PhoenixRules.REGEN_BURN, 5);
            case 13 -> com.hexhaki.piece.blackleg.LegFire.flames(sink, PhoenixArt.humanShape(0, -1.6, 4, 0.0F, 1.8), 14, 0.22,
                PhoenixRules.firePower(PhoenixRules.FULL_IN, age), age, PhoenixArt.BANDS, 0.8, PhoenixArt.GOLD, 5);
            case 14 -> PhoenixArt.mend(sink, 0, -0.6, 3, 1.8, age, 5);
            case 15 -> PhoenixArt.blast(sink, 0, 1.0, 9, 3.0, age, 5);
            case 16 -> PhoenixArt.chain(sink, 0, 1.2, 2, 0, 0, 1, PhoenixRules.FLAMES_REACH, age, 5);
            default -> PhoenixArt.scatter(sink, 0, -1.5, 9, 1.0, age, 5);
        }
    }

    /** Where the fruit meets the rest of the game: the style locked in both forms, its messages routed, its holds guarded. */
    static void wiring() throws Exception {
        String transformed = Files.readString(SRC.resolve("server/Transformed.java"));
        Check.that(transformed.contains("PhoenixServer.out(player)"), "server: the style locked in the half form and the full form");
        String mode = Files.readString(SRC.resolve("client/CombatMode.java"));
        String preset = Files.readString(SRC.resolve("client/SecondaryPreset.java"));
        String view = Files.readString(SRC.resolve("client/FormView.java"));
        Check.that(mode.contains("PhoenixFx.selfOut()") && preset.contains("!CombatMode.zoan()") && view.contains("PhoenixFx.selfOut()"),
            "client: the style tab locked and the view third person in both forms");
        String fx = Files.readString(SRC.resolve("client/phoenix/PhoenixFx.java"));
        Check.that(fx.contains("return selfPhase() != PhoenixRules.HUMAN;"), "the half form counts as transformed");
        // every Zoan form's camera over its right shoulder, turned onto its aim; the Hito Hito no Mi's Gear 5 keeps the first person
        Check.that(view.contains("LucciFx.selfPhase() != com.hexhaki.piece.lucci.LucciForm.HUMAN") && view.contains("UshiFx.selfHybrid()")
            && view.contains("AlloFx.selfPhase() != com.hexhaki.piece.allo.AlloForm.HUMAN") && !view.contains("gearFive"),
            "the leopard's, the allosaurus's and the giraffe's forms third person too; Gear 5 never forced out of the first person");
        String cam = Files.readString(SRC.resolve("client/dragon/DragonCamera.java"));
        Check.that(cam.contains("public static Vec3 shoulder(Entity entity, Vec3 eye, Vec3 look, double back, boolean front)")
            && cam.contains("double side = type == CameraType.THIRD_PERSON_FRONT ? 0.0 : AIM_SIDE * out;") && !cam.contains("static double aiming("),
            "the dragon always over its shoulder, as it was aiming");
        Check.that(cam.contains("boolean form = com.hexhaki.piece.client.FormView.transformed();") && cam.contains("if (!form && !giant) {")
            && cam.contains("PhoenixFx.filming(self, partial)")
            && cam.contains("AwakenedFx.filming(self)") && cam.contains("AlloFx.filming(self)"),
            "every form's camera turned onto its aim, never over a cutscene's own shot");
        for (String form : new String[] {"client/phoenix/PhoenixFx.java", "client/lucci/LucciFx.java", "client/ushi/UshiFx.java",
            "client/allo/AlloFx.java"}) {
            Check.that(Files.readString(SRC.resolve(form)).contains("DragonCamera.shoulder("), form + ": over the right shoulder");
        }
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.contains("m.kind() >= 400 && m.kind() < 420") && uo.contains("PhoenixFx.accept(m)"), "its messages reach it (400 to 419)");
        int[] kinds = {com.hexhaki.piece.server.PhoenixServer.FORM, com.hexhaki.piece.server.PhoenixServer.REGEN,
            com.hexhaki.piece.server.PhoenixMoves.CLIP, com.hexhaki.piece.server.PhoenixMoves.BULLET, com.hexhaki.piece.server.PhoenixMoves.BULLET_END,
            com.hexhaki.piece.server.PhoenixMoves.FLAMES, com.hexhaki.piece.server.PhoenixMoves.KICK, com.hexhaki.piece.server.PhoenixMoves.KICK_HIT,
            com.hexhaki.piece.server.PhoenixMoves.RUSH, com.hexhaki.piece.server.PhoenixMoves.TWISTER, com.hexhaki.piece.server.PhoenixMoves.SUN,
            com.hexhaki.piece.server.PhoenixMoves.SUN_SHOT, com.hexhaki.piece.server.PhoenixMoves.SUN_BOOM, com.hexhaki.piece.server.PhoenixMoves.MEND,
            com.hexhaki.piece.server.PhoenixMoves.BURN};
        Set<Integer> seen = new HashSet<>();
        for (int k : kinds) {
            Check.that(k >= 400 && k < 420 && seen.add(k), "message kind " + k + " its own, within 400 to 419");
        }
        String moves = Files.readString(SRC.resolve("server/PhoenixMoves.java"));
        // every flame is a torn puff: never a ribbon or a line of fire wound along a path
        String art = Files.readString(SRC.resolve("phoenix/PhoenixArt.java"));
        Check.that(!art.contains("ribbon(") && !art.contains("lick(")
            && art.split("tube\\(", -1).length == 2 /* (the burning leg's own skin, as Black Leg's) */, "the phoenix's fire is never drawn as ribbons or tubes");
        // C again: a sun in flight or the vortex is set off before anything else is asked; the tornado and its wind never take crew or a boss
        Check.that(moves.contains("\"phoenix_burst\"") && moves.contains("PhoenixRules.flamesBlast("), "the vortex set off with C again");
        int gust = moves.indexOf("static void gust(");
        Check.that(gust >= 0 && moves.substring(gust, gust + 1100).contains("JikiMoves.drag(") && moves.substring(gust, gust + 1100).contains("!CrewServer.mates"),
            "its wind never drags crew or a boss");
        Check.that(moves.contains("SandFloor.at("), "Morning Sun's fire lies on the ground's own height");
        String drive = Files.readString(SRC.resolve("client/phoenix/PhoenixFlight.java"));
        Check.that(drive.contains("PhoenixRules.TWISTER_DRIFT"), "the phoenix drifts with its tornado, never out of it");
        for (String door : new String[] {"static boolean carry(", "static boolean spin(", "static boolean lock(", "static void place(LivingEntity body"}) {
            int at = moves.indexOf(door);
            Check.that(at >= 0 && moves.substring(at, Math.min(moves.length(), at + 400)).contains("BossGuard.immovable"),
                "a boss is never held: " + door);
        }
        // the kick is the grab: it never takes a crewmate, and its blow never mends
        int target = moves.indexOf("static LivingEntity target(");
        Check.that(target >= 0 && moves.substring(target, target + 900).contains("!CrewServer.mates(player, other)"), "Majestic Kick never locks a crewmate");
        String flown = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/phoenix/PhoenixFlight.java"));
        Check.that(flown.contains("k.feet(t + 1.0)") && moves.contains("s.busyUntil = now + KickScene.OVER;") && moves.contains("int hitAt = KickScene.HIT;")
            && fxSource().contains("KickScene.camera(k.full, t, k.half, k.tall, at, CAM, AIM);"), "the server, the flight and the camera on the one scene");
        Check.that(moves.contains("static boolean filmed(LivingEntity body)") && Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/PhoenixServer.java"))
            .contains("PhoenixMoves.filmed(body)"), "nobody else's blow reaches the two of the scene");
        int land = moves.indexOf("static void land(");
        int landEnd = moves.indexOf("// ------", land);
        String grab = moves.substring(land, landEnd);
        Check.that(land >= 0 && !grab.contains("mend(") && !java.util.regex.Pattern.compile("[^.]\\b(hit|capped)\\(player").matcher(grab).find(),
            "the grab's blow never heals (its own hurt, never the mending blow)");
        int hit = moves.indexOf("static boolean hit(");
        Check.that(moves.substring(hit, hit + 300).contains("if (mend(player, body))"), "every other blow mends a crewmate instead");
        Check.that(moves.contains("ConquerorAura.exploded(player, level, at, radius);"), "Morning Sun throws the Conqueror's lightning out of its explosion");
        Check.that(moves.contains("ShipStrikes."), "its blows land on ships too");
        String server = Files.readString(SRC.resolve("server/PhoenixServer.java"));
        Check.that(server.contains("PhoenixRules.semi(phase) && phase != PhoenixRules.SEMI_OUT") && fx.contains("static void keepAloft("),
            "the half form cannot walk: its flight is kept on on both sides");
        Check.that(server.contains("FruitData.unlocked(player, PhoenixKit.AWAKEN)"), "the full phoenix only once the Awakening is unlocked");
        String build = Files.readString(Path.of("build.py"));
        Check.that(build.contains("EXPECTED_MARCO_SHA256") && build.contains("phoenix_assets()") && build.contains("check_old_phoenix()"),
            "build.py packs HexB1tDev's pack pinned to its hash, and keeps the old phoenix out");
    }

    /** The old phoenix is gone: its Blender bakes, its classes, tools and clips. */
    static void gone() {
        for (String old : new String[] {"input/phoenix", "input/marco_phoenix.zip", "input/marco_phoenix_v2", "tools/phoenix_bake.py",
            "tools/phoenix_full_bake.py", "tools/preview/PhoenixPreview.java", "src/main/resources/assets/hexhaki/phoenix",
            "src/main/java/com/hexhaki/piece/phoenix/PhoenixForm.java", "src/main/java/com/hexhaki/piece/client/phoenix/PhoenixWingsClient.java",
            "src/main/resources/assets/hexhaki/player_animation/phoenix_fuji.json"}) {
            Check.that(!Files.exists(Path.of(old)), "the old phoenix is gone: " + old);
        }
        Check.that(Files.exists(Path.of("input/marco_v3/Marco-HexPiece.zip")), "HexB1tDev's new pack is kept as it came");
    }

    /** {@code ticks} of the half form's flight from {@code v} on a fixed look and controls: the velocity after, and the height gained. */
    static double[] fly(double[] v, double lx, double ly, double lz, com.hexhaki.piece.phoenix.SemiFlight.Controls c, int ticks) {
        double height = 0.0;
        double l = Math.sqrt(lx * lx + ly * ly + lz * lz);
        for (int t = 0; t < ticks; t++) {
            v = com.hexhaki.piece.phoenix.SemiFlight.step(v, lx / l, ly / l, lz / l, c);
            height += v[1];
        }
        return new double[] {v[0], v[1], v[2], height};
    }

    /** The half form flies as an elytra does: where the player looks, at its pace, diving faster, climbing, hovering when let go. */
    static void flight() throws Exception {
        com.hexhaki.piece.phoenix.SemiFlight.Controls none = new com.hexhaki.piece.phoenix.SemiFlight.Controls(0, 0, false, false, false);
        com.hexhaki.piece.phoenix.SemiFlight.Controls on = new com.hexhaki.piece.phoenix.SemiFlight.Controls(1, 0, false, false, false);
        com.hexhaki.piece.phoenix.SemiFlight.Controls fast = new com.hexhaki.piece.phoenix.SemiFlight.Controls(1, 0, false, false, true);
        // flapping on, level: it takes its pace within a second, smoothly, and holds its height
        double[] early = fly(new double[3], 0, 0, 1, on, 3);
        double[] settled = fly(new double[3], 0, 0, 1, on, 30);
        Check.that(early[2] > 0.2 && early[2] < settled[2] * 0.75, "the pace is taken smoothly: " + early[2] + " then " + settled[2]);
        Check.near(settled[2], com.hexhaki.piece.phoenix.SemiFlight.CRUISE, 0.02, "flapping on, at its pace");
        Check.that(Math.abs(settled[3]) < 0.1, "level flight holds its height: " + settled[3]);
        Check.that(fly(new double[3], 0, 0, 1, fast, 30)[2] > settled[2] * 1.6, "sprinting flies far faster");
        // it goes where the player looks, as an elytra does: a turn taken in a few ticks, a look down dives faster, a look up climbs
        double[] turned = fly(new double[] {0, 0, settled[2]}, 1, 0, 0, on, 10);
        Check.that(turned[0] > 0.6 && Math.abs(turned[2]) < 0.15, "a look to the side: the flight is there within half a second: " + turned[0]
            + ", " + turned[2]);
        double down = -Math.sqrt(0.5);
        double[] dive = fly(new double[] {0, 0, settled[2]}, 0, down, -down, on, 30);
        double diveSpeed = Math.sqrt(dive[0] * dive[0] + dive[1] * dive[1] + dive[2] * dive[2]);
        Check.that(diveSpeed > settled[2] * 1.25 && dive[1] < -0.5, "a look down dives, faster: " + diveSpeed);
        double[] climb = fly(new double[] {0, 0, settled[2]}, 0, -down, -down, on, 30);
        Check.that(climb[1] > 0.4 && climb[3] > 5.0, "a look up climbs: " + climb[1]);
        // let go: it slows into a hover, sinking only a little, never dropping
        double[] hover = fly(new double[] {0, 0, settled[2]}, 0, 0, 1, none, 40);
        Check.that(hover[2] < 0.02 && hover[1] < 0.0 && hover[1] > -0.05, "let go, it hovers, sinking slowly: " + hover[2] + ", " + hover[1]);
        // jump climbs and sneak comes down while held; back brakes harder than letting go
        double[] up = fly(new double[3], 0, 0, 1, new com.hexhaki.piece.phoenix.SemiFlight.Controls(0, 0, true, false, false), 10);
        Check.that(up[1] > 0.25, "jump climbs: " + up[1]);
        double[] sunk = fly(new double[3], 0, 0, 1, new com.hexhaki.piece.phoenix.SemiFlight.Controls(0, 0, false, true, false), 10);
        Check.that(sunk[1] < -0.3, "sneak comes down: " + sunk[1]);
        double[] brake = fly(new double[] {0, 0, settled[2]}, 0, 0, 1, new com.hexhaki.piece.phoenix.SemiFlight.Controls(-1, 0, false, false, false), 10);
        double[] coast = fly(new double[] {0, 0, settled[2]}, 0, 0, 1, none, 10);
        Check.that(brake[2] < coast[2] * 0.4, "back brakes: " + brake[2] + " against " + coast[2]);
    }

    /** {@code v} turned as the game turns a part (z, then y, then x: Rz Ry Rx) by {@code a} (radians: x, y, z). */
    static double[] turned(double[] a, double[] v) {
        double cx = Math.cos(a[0]);
        double sx = Math.sin(a[0]);
        double cy = Math.cos(a[1]);
        double sy = Math.sin(a[1]);
        double cz = Math.cos(a[2]);
        double sz = Math.sin(a[2]);
        double x = v[0];
        double y = v[1] * cx - v[2] * sx;
        double z = v[1] * sx + v[2] * cx;
        double x2 = x * cy + z * sy;
        double z2 = -x * sy + z * cy;
        return new double[] {x2 * cz - y * sz, x2 * sz + y * cz, z2};
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /**
     * The half form's wings as a bird's: the arms (the wings' leading edges) posed every frame for the body's lean, level with the world
     * at mid-stroke whatever way the body leans (upright hanging, flat at speed, head first diving), reaching forward, the feathers flat
     * behind against the flight; a deep stroke up and down across the flight, quicker the faster it flies; the full phoenix flying on
     * the same flight; the tails streaming behind the flight.
     */
    static void wingbeat() throws Exception {
        double[] a = new double[3];
        for (double lean : new double[] {0.0, 30.0, 60.0, 90.0, 120.0, 150.0}) {
            double l = Math.toRadians(lean);
            double[] up = {0.0, -Math.cos(l), Math.sin(l)};
            double[] ahead = {0.0, -Math.sin(l), -Math.cos(l)};
            double[] right = {-1.0, 0.0, 0.0};
            for (double pace : new double[] {0.0, 0.5, 1.0}) {
                double top = -90.0;
                double bottom = 90.0;
                double crossing = -1.0;
                double last = SemiFlight.elevation(0.0, pace);
                for (int i = 0; i <= 400; i++) {
                    double u = i / 400.0;
                    SemiFlight.wing(lean, u, pace, a);
                    double[] arm = turned(a, new double[] {0.0, 1.0, 0.0});
                    double[] back = turned(a, new double[] {0.0, 0.0, 1.0});
                    double rise = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, dot(arm, up)))));
                    Check.near(rise, SemiFlight.elevation(u, pace), 1.0E-6, "the arm rises with the stroke at lean " + lean + ", beat " + u);
                    Check.that(dot(arm, right) > 0.5, "the right arm reaches out to the right: lean " + lean + ", beat " + u);
                    Check.that(dot(arm, ahead) > Math.sin(Math.toRadians(5.0)), "the wing reaches forward of straight out: lean " + lean
                        + ", beat " + u + ": " + dot(arm, ahead));
                    Check.that(dot(back, ahead) < -0.85, "the feathers trail back against the flight: lean " + lean + ", beat " + u + ": "
                        + dot(back, ahead));
                    Check.near(dot(back, arm), 0.0, 1.0E-9, "the arm's own frame stays square");
                    double e = SemiFlight.elevation(u, pace);
                    top = Math.max(top, e);
                    bottom = Math.min(bottom, e);
                    if (crossing < 0.0 && last > 0.0 && e <= 0.0) {
                        crossing = u;
                        // level with the world at mid-stroke: the arm and its feathers flat
                        Check.that(Math.abs(dot(arm, up)) < 0.03 && Math.abs(dot(back, up)) < Math.sin(Math.toRadians(SemiFlight.TWIST + 1.0)),
                            "level at mid-stroke, at lean " + lean + ": " + dot(arm, up) + ", " + dot(back, up));
                    }
                    last = e;
                }
                Check.that(top >= 30.0 && bottom <= -25.0, "a full stroke up and down at pace " + pace + ": " + top + " to " + bottom);
                Check.that(crossing > 0.0 && crossing < SemiFlight.DOWNSTROKE, "the downstroke passes level");
            }
        }
        // the left arm is the right's mirror
        SemiFlight.wing(90.0, 0.3, 1.0, a);
        double[] r = turned(a, new double[] {0.0, 1.0, 0.0});
        double[] left = turned(new double[] {a[0], -a[1], -a[2]}, new double[] {0.0, 1.0, 0.0});
        Check.near(left[0], -r[0], 1.0E-9, "the left wing mirrors the right");
        Check.near(left[1], r[1], 1.0E-9, "the left wing beats with the right");
        // the beat quickens with the speed: deep and slower hanging, shallower and quicker at full speed, each the full phoenix's own
        // (its hover one beat a loop, its slow flight one, its fast flight two)
        PhoenixRig bird = PhoenixRig.get();
        Check.that(bird != null, "the full phoenix's clips");
        if (bird != null) {
            Check.near(SemiFlight.beatTicks(0.0), bird.length(PhoenixRig.HOVER) * 20.0, 1.0E-6, "hanging, the full phoenix's hover beat");
            Check.near(SemiFlight.beatTicks(SemiFlight.CRUISE), bird.length(PhoenixRig.SLOW) * 20.0, 1.0E-6, "cruising, its slow flight's beat");
            Check.near(SemiFlight.beatTicks(SemiFlight.SPRINT), bird.length(PhoenixRig.FAST) * 10.0, 1.0E-6, "at a sprint, its fast flight's beat");
        }
        Check.that(SemiFlight.beatTicks(SemiFlight.FASTEST) == SemiFlight.beatTicks(SemiFlight.SPRINT), "never quicker than at a sprint");
        for (double v = 0.0; v < SemiFlight.FASTEST; v += 0.05) {
            Check.that(SemiFlight.beatTicks(v + 0.05) <= SemiFlight.beatTicks(v) + 1.0E-9, "never slower as it goes faster: " + v);
        }
        Check.that(SemiFlight.DOWNSTROKE < 0.5, "the downstroke quicker than the upstroke");
        String flight = Files.readString(SRC.resolve("client/phoenix/PhoenixFlight.java"));
        Check.that(flight.contains("SemiFlight.wing(lean, beat, pace, this.arm)") && flight.contains("\"rightArm\".equals(modelName)")
            && flight.contains("\"leftArm\".equals(modelName)"), "the arms posed every frame by the wingbeat, for the lean at that moment");
        Check.that(flight.contains("l[5] += 1.0 / SemiFlight.beatTicks(speed);"), "the beat carried on tick by tick: a change of speed never jumps it");
        Check.that(flight.contains("phase == PhoenixRules.FULL || phase == PhoenixRules.FULL_IN") && flight.contains("!steered(e.phase)"),
            "the full phoenix flies on the half form's flight");
        String fx = Files.readString(SRC.resolve("client/phoenix/PhoenixFx.java"));
        Check.that(fx.contains("m_252977_((float) -PhoenixFlight.leanOf(player.m_19879_(), partial))"),
            "the tails turned back against the lean, streaming behind the flight");
        // turned about their own root, held on the lower back: however far the body leans they never leave it
        Check.that(fx.contains("pose.m_85837_(0.0, PhoenixRules.TAIL_DOWN / 16.0, PhoenixRules.TAIL_BACK / 16.0);")
            && fx.contains("pose.m_85837_(-root[0] / 16.0, -root[1] / 16.0, -root[2] / 16.0);") && !fx.contains("-PhoenixRig.WING_ROOT[1] / 16.0"),
            "the tails turned about their own root on the lower back");
        double[] tailRoot = PhoenixRules.semiTailRoot();
        Check.that(tailRoot[1] == PhoenixRig.TAIL_ROOT[1] + PhoenixRules.SEMI_TAIL_SHIFT[1]
            && tailRoot[2] == PhoenixRig.TAIL_ROOT[2] + PhoenixRules.SEMI_TAIL_SHIFT[2], "the tails' root as the half form moves them");
        Check.that(PhoenixRules.TAIL_DOWN >= 9.0 && PhoenixRules.TAIL_DOWN <= 12.0 && PhoenixRules.TAIL_BACK >= 2.0 && PhoenixRules.TAIL_BACK <= 3.5,
            "the tails on the lower back, at the back's surface");
    }
}
