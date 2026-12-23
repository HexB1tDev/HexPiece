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

import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.Slot;
import com.hexhaki.piece.style.StyleMove;
import java.nio.file.Files;
import java.nio.file.Path;

/** 2.1.1: the pirates' and marines' looks, ranks, patrols and styles. */
public final class NpcTests {
    public static void main(String[] args) {
        seaRanks();
        shanks();
        gestures();
        gestureClearance();
        looks();
        statures();
        for (String side : new String[] {"pirate", "marine"}) {
            for (int look = 0; look < SeaRules.LOOKS.length; look++) {
                Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/" + side + "_" + look + ".png")),
                    "every look has its skin: " + side + " " + look);
            }
        }
        for (int rank = 0; rank <= 2; rank++) {
            for (int pick = 0; pick < 12; pick++) {
                Check.that(SeaRules.rankOf(SeaRules.look(rank, pick)) == rank, "a look picked for a rank has that rank");
            }
            Check.that(SeaRules.HEALTH[rank] > 0 && SeaRules.MASTERY[rank] <= PieceRules.MAX_MASTERY, "rank numbers in range");
        }
        Check.that(SeaRules.HEALTH[2] > SeaRules.HEALTH[1] && SeaRules.HEALTH[1] > SeaRules.HEALTH[0], "higher ranks are tougher");
        boolean both = false;
        for (int[] look : SeaRules.LOOKS) {
            both |= look[1] == 1;
        }
        Check.that(both, "there are women among them");
        for (double roll = 0; roll < 1; roll += 0.01) {
            for (com.hexhaki.piece.world.Seas.Sea sea : com.hexhaki.piece.world.Seas.Sea.values()) {
                int many = SeaRules.patrol(sea, roll, roll).length;
                Check.that(many >= 2 && many <= (sea == com.hexhaki.piece.world.Seas.Sea.NEW_WORLD ? 4 : 3), "a patrol is two or three, four in the New World");
            }
            int[] ranks = SeaRules.patrol(com.hexhaki.piece.world.Seas.Sea.EAST_BLUE, roll, roll);
            int captains = 0;
            for (int rank : ranks) {
                captains += rank == 2 ? 1 : 0;
            }
            Check.that(captains <= 1, "at most one captain");
        }
        for (Faction side : new Faction[] {Faction.PIRATE, Faction.MARINE}) {
            for (FightingStyle style : SeaRules.styles(side)) {
                if (style.sword()) {
                    Check.that(side == Faction.PIRATE, "2.1.4: only pirates carry katanas (marines unchanged)");
                    continue; // its moves are the sword's (SwordTests)
                }
                for (Slot slot : Slot.values()) {
                    Check.that(StyleMove.of(style, slot) != null, "an NPC's style has every move");
                }
            }
            Check.that(SeaRules.title(side, 2).contains("Captain"), "the captain is named so");
        }
        // 2.1.4: pirates fight with kicks and the sword; marines with the Six Powers. 3.5.7: no Fishman Karate (gone) nor Iron Fist
        // (no moves until it is remade); every style a fighter takes has moves
        java.util.List<FightingStyle> pirates = java.util.Arrays.asList(SeaRules.styles(Faction.PIRATE));
        Check.that(pirates.contains(FightingStyle.BLACK_LEG) && pirates.contains(FightingStyle.SWORDSMAN)
            && !pirates.contains(FightingStyle.BRAWLER), "pirates use Black Leg and Swordsman");
        Check.that(java.util.Arrays.equals(SeaRules.styles(Faction.MARINE), new FightingStyle[] {FightingStyle.SIX_POWERS}),
            "marines use the Six Powers");
        for (Faction side : new Faction[] {Faction.PIRATE, Faction.MARINE}) {
            for (FightingStyle style : SeaRules.styles(side)) {
                Check.that(style.armed(), side + " fighters' " + style + " has moves");
            }
        }
        for (int rank = 0; rank < 3; rank++) {
            for (int pick = 0; pick < 30; pick++) {
                com.hexhaki.piece.sword.Katana k = SeaRules.katana(rank, pick);
                int grade = k.grade().rarity();
                Check.that(rank == 0 ? grade <= 1 : rank == 1 ? grade >= 1 && grade <= 2 : grade >= 2, "a pirate's katana fits its rank");
            }
        }
        Check.done("NpcTests");
    }

    /**
     * 2.4.3: no gesture puts a straight arm through the head, in the vanilla model's own geometry (model pixels, y down, the face at -z;
     * each part turned Rz(roll) Ry(yaw) Rx(pitch) about its pivot: the head's (0, 0, 0), the arms' (-5, 2, 0) and (5, 2, 0), each arm's
     * middle line 1 px out from its pivot, from 2 px above it to 10 below), each part at its weight over a fighter standing still: an
     * arm's middle line, past the shoulder joint, may not be inside the head's box drawn in by {@value #HEAD_IN} px (the arm is 4 thick:
     * 2.4 px into the head). The lint of tools/gesture_preview.py; the old LOOKOUT had its hand 1.3 px deep in the face.
     */
    static final double HEAD_IN = 0.4;

    /** A head's own look under a gesture: a share of it, the short way round however often its body has gone about. */
    static void looks() {
        for (float yaw = -170.0F; yaw <= 170.0F; yaw += 10.0F) {
            float once = com.hexhaki.piece.npc.GesturePose.look(yaw);
            Check.that(Math.abs(once) <= 22.5F && once * yaw >= 0.0F, "never far round, to the side it looks to (" + yaw + ")");
            for (int turns = -3; turns <= 3; turns++) {
                Check.near(com.hexhaki.piece.npc.GesturePose.look(yaw + 360.0F * turns), once, 1e-3, turns + " whole turns change nothing at " + yaw);
            }
        }
        Check.near(com.hexhaki.piece.npc.GesturePose.look(20.0F), 6.0, 1e-4, "a small look: a share of it");
    }

    /** A man as big as a player is drawn, a woman smaller and slenderer; their boxes with them, a door's height never passed. */
    static void statures() {
        Check.near(com.hexhaki.piece.npc.Stature.height(false), 0.9375, 1e-6, "a man: a player's size");
        Check.that(com.hexhaki.piece.npc.Stature.height(true) == 0.86F && com.hexhaki.piece.npc.Stature.width(true) < 0.86F, "a woman: smaller, a little slenderer");
        Check.that(com.hexhaki.piece.npc.Stature.box(false) == 1.0F && 1.8F * com.hexhaki.piece.npc.Stature.box(true) > 1.5F, "their boxes");
        // drawn over her box by no more than a player is over theirs
        Check.that(2.0 * com.hexhaki.piece.npc.Stature.height(true) / (1.8 * com.hexhaki.piece.npc.Stature.box(true)) < 1.12, "her box as tall as she is");
    }

    static void gestureClearance() {
        for (com.hexhaki.piece.npc.Gesture g : com.hexhaki.piece.npc.Gesture.values()) {
            if (g == com.hexhaki.piece.npc.Gesture.NONE) {
                continue;
            }
            double worst = -99.0;
            for (float t = 0.0F; t <= g.ticks; t += 0.5F) {
                float[][] p = com.hexhaki.piece.npc.GesturePose.pose(g, t);
                double[][] head = turn(p[1]);
                for (int side = 0; side < 2; side++) {
                    float[] arm = p[2 + side];
                    double[][] r = turn(arm);
                    double out = side == 0 ? -1.0 : 1.0;
                    for (int k = 5; k <= 10; k++) {
                        double[] local = {out, -2.0 + 12.0 * k / 10.0, 0.0};
                        double[] at = times(r, local);
                        at[0] += side == 0 ? -5.0 : 5.0;
                        at[1] += 2.0;
                        // into the head's own frame (its turn undone), measured from its box's middle (0, -4, 0)
                        double[] h = {head[0][0] * at[0] + head[1][0] * at[1] + head[2][0] * at[2],
                            head[0][1] * at[0] + head[1][1] * at[1] + head[2][1] * at[2],
                            head[0][2] * at[0] + head[1][2] * at[1] + head[2][2] * at[2]};
                        double depth = Math.min(4.0 - Math.abs(h[0]), Math.min(4.0 - Math.abs(h[1] + 4.0), 4.0 - Math.abs(h[2])));
                        worst = Math.max(worst, depth);
                    }
                }
            }
            Check.that(worst < HEAD_IN, g + ": no arm through the head (deepest " + String.format("%.2f", worst) + " px)");
        }
    }

    /** A part's turn at its weight (degrees, Rz(roll) Ry(yaw) Rx(pitch)), as a matrix. */
    static double[][] turn(float[] part) {
        double w = part[com.hexhaki.piece.npc.GesturePose.WEIGHT];
        double x = Math.toRadians(part[3] * w);
        double y = Math.toRadians(part[4] * w);
        double z = Math.toRadians(part[5] * w);
        double[][] rx = {{1, 0, 0}, {0, Math.cos(x), -Math.sin(x)}, {0, Math.sin(x), Math.cos(x)}};
        double[][] ry = {{Math.cos(y), 0, Math.sin(y)}, {0, 1, 0}, {-Math.sin(y), 0, Math.cos(y)}};
        double[][] rz = {{Math.cos(z), -Math.sin(z), 0}, {Math.sin(z), Math.cos(z), 0}, {0, 0, 1}};
        return product(rz, product(ry, rx));
    }

    static double[][] product(double[][] a, double[][] b) {
        double[][] c = new double[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    c[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return c;
    }

    static double[] times(double[][] m, double[] v) {
        return new double[] {m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2], m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2],
            m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2]};
    }

    /** 2.3.3: the NPCs' idle gestures (HexGhoul's ambient animations, the owner's request). */
    static void gestures() {
        java.util.Set<com.hexhaki.piece.npc.Gesture> seen = new java.util.HashSet<>();
        for (com.hexhaki.piece.Faction side : new com.hexhaki.piece.Faction[] {com.hexhaki.piece.Faction.PIRATE, com.hexhaki.piece.Faction.MARINE}) {
            for (int rank = 0; rank < 3; rank++) {
                java.util.Set<com.hexhaki.piece.npc.Gesture> ranked = new java.util.HashSet<>();
                for (double roll = 0.0; roll < 1.0; roll += 0.002) {
                    com.hexhaki.piece.npc.Gesture g = com.hexhaki.piece.npc.Gesture.pick(side, rank, roll);
                    Check.that(g != com.hexhaki.piece.npc.Gesture.NONE, "an idle fighter always picks a real gesture");
                    Check.that(side == com.hexhaki.piece.Faction.MARINE || g != com.hexhaki.piece.npc.Gesture.SALUTE
                        && g != com.hexhaki.piece.npc.Gesture.EASE, "pirates neither salute nor stand at ease");
                    seen.add(g);
                    ranked.add(g);
                }
                // 2.4.3: a persona to each rank, each only its own
                Check.that(ranked.contains(com.hexhaki.piece.npc.Gesture.FIDGET) == (rank == 0)
                    && ranked.contains(com.hexhaki.piece.npc.Gesture.SCUFF) == (rank == 0), side + " rank " + rank + ": only a recruit fidgets");
                Check.that(ranked.contains(com.hexhaki.piece.npc.Gesture.ORDER) == (rank == 1), side + " rank " + rank + ": only an officer orders");
                Check.that(ranked.contains(com.hexhaki.piece.npc.Gesture.SWAGGER) == (rank == 2)
                    && ranked.contains(com.hexhaki.piece.npc.Gesture.BRUSH) == (rank == 2), side + " rank " + rank + ": only a captain swaggers");
                for (com.hexhaki.piece.npc.Gesture g : com.hexhaki.piece.npc.Gesture.values()) {
                    Check.that(com.hexhaki.piece.npc.Gesture.weight(side, rank, g) >= 0, g + ": no weight below nothing");
                }
            }
            Check.that(com.hexhaki.piece.npc.Gesture.weight(com.hexhaki.piece.Faction.MARINE, 2, com.hexhaki.piece.npc.Gesture.SALUTE)
                < com.hexhaki.piece.npc.Gesture.weight(com.hexhaki.piece.Faction.MARINE, 0, com.hexhaki.piece.npc.Gesture.SALUTE),
                "a Marine captain salutes less than its recruits");
            Check.that(com.hexhaki.piece.npc.Gesture.pause(0.0) >= 100 && com.hexhaki.piece.npc.Gesture.pause(1.0) <= 400,
                "a pause of seconds between gestures");
        }
        long idle = java.util.Arrays.stream(com.hexhaki.piece.npc.Gesture.values()).filter(com.hexhaki.piece.npc.Gesture::idle).count();
        Check.that(seen.size() == idle && seen.stream().allMatch(com.hexhaki.piece.npc.Gesture::idle),
            "every idle gesture comes up, never a kiss or a hug (4.7.3)");
        for (com.hexhaki.piece.npc.Gesture g : com.hexhaki.piece.npc.Gesture.values()) {
            if (g == com.hexhaki.piece.npc.Gesture.NONE) {
                continue;
            }
            if (com.hexhaki.piece.npc.DeckBrush.held(g)) {
                continue; // the deck brush's are one chain, each from the last one's pose (ShipLifeTests.brush)
            }
            Check.that(g.ticks >= 30, g + ": long enough to be seen");
            float[][] start = com.hexhaki.piece.npc.GesturePose.pose(g, 0.0F);
            float[][] end = com.hexhaki.piece.npc.GesturePose.pose(g, g.ticks);
            float[][] after = com.hexhaki.piece.npc.GesturePose.pose(g, g.ticks + 1.0F);
            for (int part = 0; part < com.hexhaki.piece.npc.GesturePose.PARTS; part++) {
                Check.that((g.follows() || start[part][com.hexhaki.piece.npc.GesturePose.WEIGHT] < 1.0E-4F)
                    && end[part][com.hexhaki.piece.npc.GesturePose.WEIGHT] < 1.0E-4F
                    && after[part][com.hexhaki.piece.npc.GesturePose.WEIGHT] == 0.0F, g + ": eases in from and out to the fighter's own pose");
            }
            for (float t = 0.0F; t <= g.ticks; t += 0.5F) {
                float[][] p = com.hexhaki.piece.npc.GesturePose.pose(g, t);
                for (float[] part : p) {
                    for (float v : part) {
                        Check.that(Float.isFinite(v), g + ": every value a number");
                    }
                }
                Check.that(Math.abs(p[2][3]) <= 175.0F && Math.abs(p[3][3]) <= 175.0F, g + ": no arm swung over the top");
                Check.that(Math.abs(p[1][3]) <= 30.0F && Math.abs(p[1][4]) <= 45.0F && Math.abs(p[1][5]) <= 20.0F, g + ": a head a neck can turn");
            }
            float[][] mid = com.hexhaki.piece.npc.GesturePose.pose(g, g.ticks * 0.5F);
            Check.that(mid[2][com.hexhaki.piece.npc.GesturePose.WEIGHT] > 0.99F, g + ": fully shown in its middle");
        }
    }

    /** 4.5.3: NPCs' ranks in the players' tables, inside their look's tier, the higher rarer, never the locked four. */
    static void seaRanks() {
        int[] seen = new int[PieceRules.RANKS];
        java.util.Random random = new java.util.Random(7);
        for (int i = 0; i < 30000; i++) {
            double patrol = random.nextDouble();
            for (int tier : SeaRules.patrol(com.hexhaki.piece.world.Seas.Sea.EAST_BLUE, patrol, random.nextDouble())) {
                int rank = SeaRules.seaRank(tier, random.nextDouble());
                Check.that(SeaRules.tierOf(rank) == tier && rank < PieceRules.LOCKED, "inside its tier, never a locked rank");
                seen[rank]++;
            }
        }
        for (int r = 1; r < PieceRules.LOCKED; r++) {
            Check.that(seen[r] > 0 && seen[r] < seen[r - 1], "rank " + r + " rarer than " + (r - 1) + " (" + seen[r] + " < " + seen[r - 1] + ")");
        }
        Check.that(seen[PieceRules.LOCKED] == 0 && seen[PieceRules.LOCKED + 1] == 0, "no Emperor, King, Admiral or Fleet Admiral");
        String pirate = SeaRules.seaTitle(com.hexhaki.piece.Faction.PIRATE, 4);
        String marine = SeaRules.seaTitle(com.hexhaki.piece.Faction.MARINE, 5);
        Check.that(pirate.startsWith(com.hexhaki.piece.chat.Glyph.SKULL.toString()) && pirate.endsWith("Super-Nova")
            && marine.startsWith(com.hexhaki.piece.chat.Glyph.ANCHOR.toString()) && marine.endsWith("Vice Admiral"), "named by its rank, as a player's");
        Check.that(SeaRules.health(5) > SeaRules.health(4) && SeaRules.health(4) > SeaRules.health(3), "the higher, the tougher");
        Check.that(PieceRules.renownForRank(5) > PieceRules.renownForRank(0), "and worth more");
    }

    /**
     * 4.6.5: Shanks's Conqueror's Haki (npc/ShanksRules): his clash against a player of each mastery tapping at a steady rate, run through
     * the clash's own rules (haki/ConquerorClashRules) as the server runs it: "the player needs to have a reasonable amount of
     * Conqueror's [Haki] progress done". His charge as a player's, his clips, his own will and lines.
     */
    static void shanks() {
        // 4.6.5 (the owner: "shanks is a man btw!"): his look a man's of the captains' tier, whatever SeaFighter reads from it
        Check.that(!SeaRules.female(com.hexhaki.piece.npc.Shanks.LOOK) && SeaRules.rankOf(com.hexhaki.piece.npc.Shanks.LOOK) == 2,
            "Shanks's look: a man, a captain's sword mastery");
        // the tug of taps: beating him takes real progress and real clicking, harder the weaker one's Haki
        Check.that(clash(1000, 0.2) > 0 && clash(1000, 0.1) < 0, "a maxed Conqueror beats him clicking 4 a second, not 2");
        Check.that(clash(700, 0.325) > 0 && clash(700, 0.25) < 0, "at 700: 6.5 a second wins, 5 loses");
        Check.that(clash(500, 0.425) > 0 && clash(500, 0.3) < 0, "at 500: 8.5 a second wins, 6 loses");
        Check.that(clash(300, 0.65) > 0 && clash(300, 0.5) < 0, "at 300: 13 a second wins, 10 loses");
        Check.that(clash(0, 1.0) < 0 && clash(100, 1.0) < 0, "with little progress he cannot be beaten, even clicking every tick");
        Check.that(com.hexhaki.piece.npc.ShanksRules.rate(-1.0) > com.hexhaki.piece.npc.ShanksRules.rate(0.0)
            && com.hexhaki.piece.npc.ShanksRules.rate(0.0) > com.hexhaki.piece.npc.ShanksRules.rate(1.0), "he presses harder when losing");
        double[] carry = {0.0};
        for (int t = 0; t < 200; t++) {
            int n = com.hexhaki.piece.npc.ShanksRules.taps(carry, com.hexhaki.piece.npc.ShanksRules.rate(-1.0));
            Check.that(n >= 0 && n <= 1, "at most one tap a tick");
        }
        // his charge: a player's, full in about 55 ticks at his mastery; it reaches a clash's two seconds well charged
        Check.that(com.hexhaki.piece.npc.ShanksRules.charge(0) == 0 && com.hexhaki.piece.npc.ShanksRules.charge(1000) == 100,
            "his charge 0 to 100");
        Check.that(com.hexhaki.piece.npc.ShanksRules.charge(com.hexhaki.piece.haki.ConquerorClashRules.HOLD_LEAST) >= 60,
            "two seconds in, his charge is past 60");
        Check.that(com.hexhaki.piece.npc.ShanksRules.visualGap(50) == 24 && com.hexhaki.piece.npc.ShanksRules.visualGap(99) == 36,
            "his charge's lightning on the original's rhythm");
        // his clips are the players' own, upper body; codes both ways
        for (int i = 1; i < com.hexhaki.piece.npc.ShanksRules.CLIPS.length; i++) {
            Check.that(com.hexhaki.piece.npc.ShanksRules.clip(com.hexhaki.piece.npc.ShanksRules.CLIPS[i]) == i, "clip code " + i);
        }
        Check.that(com.hexhaki.piece.npc.ShanksRules.clip(com.hexhaki.piece.haki.ClashFinale.winClip(
            com.hexhaki.piece.haki.ClashFinale.look(com.hexhaki.piece.npc.ShanksRules.ALIGNMENT))) == com.hexhaki.piece.npc.ShanksRules.WIN,
            "winning he plays the friendly will (his alignment is good): the hand held out is his right");
        Check.that(com.hexhaki.piece.npc.ShanksRules.clip(com.hexhaki.piece.haki.ClashFinale.LOSE_CLIP) == com.hexhaki.piece.npc.ShanksRules.LOSE,
            "losing, the overwhelmed clip");
        Check.that(com.hexhaki.piece.npc.ShanksRules.clip("conqueror_clash") == com.hexhaki.piece.npc.ShanksRules.CLASH, "the clash clip");
        // 4.6.6 (the owner: "Have you seen the fucking body"): his own clips, made for his body as it is drawn: the right arm and the
        // body only (never the head, never the left arm he does not have), no elbow bend (an NPC is drawn straight)
        for (int i = 1; i < com.hexhaki.piece.npc.ShanksRules.CLIPS.length; i++) {
            String name = com.hexhaki.piece.npc.ShanksRules.CLIPS[i];
            Check.that(name.startsWith("shanks_"), "his own clip: " + name);
            String json;
            try {
                json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + name + ".json"));
            } catch (java.io.IOException failure) {
                throw new IllegalStateException(failure);
            }
            Check.that(!json.contains("\"head\"") && !json.contains("\"leftArm\"") && !json.contains("Leg\""),
                name + ": the right arm and the body only, never the head, the left arm or the legs");
            java.util.regex.Matcher arm = java.util.regex.Pattern.compile("\"rightArm\": \\{[^}]*\"bend\": (-?[0-9.]+)").matcher(json);
            int arms = 0;
            while (arm.find()) {
                arms++;
                Check.that(Double.parseDouble(arm.group(1)) == 0.0, name + ": no elbow bend keyed on the arm");
            }
            Check.that(arms >= 3, name + ": its arm keyed");
        }
        // 4.6.8: his Observation: a quarter of the blows, never twice within three seconds
        Check.that(com.hexhaki.piece.npc.ShanksRules.sidesteps(60, 0.1) && !com.hexhaki.piece.npc.ShanksRules.sidesteps(59, 0.1)
            && !com.hexhaki.piece.npc.ShanksRules.sidesteps(600, 0.3), "he side-steps a quarter of the blows, at most every 3 seconds");
        // 4.6.9 (the owner: "He should have the Emperor of the Sea tag"): his tag, as a pirate's title, before his name
        Check.that(PieceRules.rankName(Faction.PIRATE, com.hexhaki.piece.npc.Shanks.RANK).equals("Emperor Of The Sea"),
            "his rank: Emperor Of The Sea");
        // 4.6.9: his speech bubble's lines: the owner's own first, codes both ways, every line in at most two balanced lines
        Check.that(com.hexhaki.piece.npc.ShanksRules.THREATENED[0].equals("Are you sure you want to do this?"), "the owner's own line first");
        for (int set = 1; set <= com.hexhaki.piece.npc.ShanksRules.LINES.length; set++) {
            String[] lines = com.hexhaki.piece.npc.ShanksRules.LINES[set - 1];
            Check.that(lines.length >= 3, "a bunch of lines: set " + set);
            for (int k = 0; k < lines.length; k++) {
                int code = com.hexhaki.piece.npc.ShanksRules.say(set, k);
                Check.that(lines[k].equals(com.hexhaki.piece.npc.ShanksRules.line(code)), "a line's code both ways: " + lines[k]);
                java.util.List<String> wrapped = com.hexhaki.piece.ui.SpeechBubble.wrap(lines[k]);
                Check.that(wrapped.size() <= 2, "at most two lines in the bubble: " + lines[k]);
                if (wrapped.size() == 2) {
                    Check.that(wrapped.get(1).contains(" ") || wrapped.get(0).split(" ").length <= 2, "no word alone below: " + lines[k]);
                }
                for (String w : wrapped) {
                    Check.that(com.hexhaki.piece.wanted.PosterSheet.width(w) <= com.hexhaki.piece.ui.SpeechBubble.MAX_WIDTH, "fits: " + w);
                }
            }
        }
        Check.that(com.hexhaki.piece.npc.ShanksRules.line(0) == null && com.hexhaki.piece.npc.ShanksRules.line(199) == null, "no line for 0");
        Check.that(com.hexhaki.piece.ui.SpeechBubble.pop(0) < 0.05F && com.hexhaki.piece.ui.SpeechBubble.pop(5) == 1.0F
            && com.hexhaki.piece.ui.SpeechBubble.alpha(65, 70) < 1.0F && com.hexhaki.piece.ui.SpeechBubble.alpha(20, 70) == 1.0F,
            "the bubble pops in and fades out");
        // his will: never a player's, the red with the pure black core, his own lines, short enough for the card
        com.hexhaki.piece.haki.ConquerorWill will = com.hexhaki.piece.haki.ConquerorWill.SHANKS;
        Check.that(!will.chosen() && will.haki == com.hexhaki.piece.haki.HakiColour.RED, "his will: not the questions', the red");
        for (String line : will.lines) {
            Check.that(line.length() <= 34, "a line fits the card: " + line);
            for (com.hexhaki.piece.haki.ConquerorWill other : com.hexhaki.piece.haki.ConquerorWill.values()) {
                if (other != will) {
                    Check.that(!java.util.Arrays.asList(other.lines).contains(line), "his line is his own: " + line);
                }
            }
        }
        Check.that(com.hexhaki.piece.haki.ClashFinale.line(will, com.hexhaki.piece.npc.ShanksRules.ALIGNMENT, 7).length() > 0, "his card's line");
    }

    /** A clash of a player (A, {@code mastery}, {@code rate} taps a tick) against Shanks (B), as the server steps it: 1 the player wins. */
    static int clash(int mastery, double rate) {
        double v = 0.0;
        double[] mine = {0.0};
        double[] his = {0.0};
        int m = com.hexhaki.piece.npc.ShanksRules.MASTERY;
        for (int t = 0; t < com.hexhaki.piece.haki.ConquerorClashRules.GAME_MOST; t++) {
            int a = com.hexhaki.piece.npc.ShanksRules.taps(mine, rate);
            int b = com.hexhaki.piece.npc.ShanksRules.taps(his, com.hexhaki.piece.npc.ShanksRules.rate(-v));
            v = com.hexhaki.piece.haki.ConquerorClashRules.step(v, a, b, mastery, m);
            boolean over = t == com.hexhaki.piece.haki.ConquerorClashRules.GAME_MOST - 1;
            int won = com.hexhaki.piece.haki.ConquerorClashRules.winner(v, over);
            if (won != 0 || over) {
                return won;
            }
        }
        return 0;
    }
}
