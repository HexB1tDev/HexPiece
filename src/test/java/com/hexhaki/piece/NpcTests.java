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
    /** A head turns the short way round, however many turns the game has counted, and never past its neck. */
    static void necks() throws java.io.IOException {
        for (int turns = -3; turns <= 3; turns++) {
            for (int yaw = -80; yaw <= 80; yaw += 5) {
                Check.that(Math.abs(com.hexhaki.piece.npc.GesturePose.turned(yaw + 360.0F * turns) - yaw) < 0.01F, "a head " + turns + " whole turns on is no turn at all");
            }
        }
        for (int yaw = -1000; yaw <= 1000; yaw += 7) {
            Check.that(Math.abs(com.hexhaki.piece.npc.GesturePose.turned(yaw)) <= 85.0F, "no head turns past its neck");
        }
        for (String model : new String[] {"GestureModel", "SeaFighterRenderer", "WarlordRenderer"}) {
            Check.that(CosyTests.source("client/npc/" + model + ".java").contains("GesturePose.turned(gameYaw)"), model + ": its head is turned so");
        }
    }

    /** Marines go for nobody without a bounty; pirates look at the flag alone; and a menu's picture of a woman stands still. */
    static void noBounty() {
        Check.that(!SeaRules.after(Faction.MARINE, Faction.PIRATE, 0L) && SeaRules.after(Faction.MARINE, Faction.PIRATE, 1L), "Marines go for a pirate with a bounty, and for none without");
        Check.that(SeaRules.after(Faction.PIRATE, Faction.MARINE, 0L) && !SeaRules.after(Faction.PIRATE, Faction.PIRATE, 5L) && !SeaRules.after(Faction.MARINE, Faction.MARINE, 5L),
            "pirates go for the Navy's whatever their fame, nobody for their own");
        try {
            for (String asks : new String[] {"npc/SeaFighter.java", "server/SeaShipsServer.java", "server/WorldEvents.java"}) {
                Check.that(Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/" + asks)).contains("SeaRules.after("), asks + " asks it");
            }
            String figure = Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/render/FemaleFigure.java"));
            Check.that(figure.indexOf("orthographic(RenderSystem.getProjectionMatrix())") > 0 && figure.indexOf("orthographic(RenderSystem.getProjectionMatrix())")
                < figure.indexOf("SWAYS.get("), "in a menu nothing of her figure moves, and the menu's picture never stirs it in the world");
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    public static void main(String[] args) {
        seaRanks();
        noBounty();
        gestures();
        gestureClearance();
        swimwear();
        looks();
        statures();
        builds();
        walks();
        stances();
        try {
            necks();
            faces();
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        for (String side : new String[] {"pirate", "marine"}) {
            for (int look = 0; look < SeaRules.LOOKS.length; look++) {
                Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/" + side + "_" + look + ".png")),
                    "every look has its skin: " + side + " " + look);
            }
        }
        for (int rank = 0; rank <= 2; rank++) {
            java.util.Set<Integer> met = new java.util.HashSet<>();
            for (int pick = 0; pick < 32; pick++) {
                Check.that(SeaRules.rankOf(SeaRules.look(rank, pick)) == rank, "a look picked for a rank has that rank");
                // a crew of any size: everybody a look of their own while there are any of their rank left
                int fresh = SeaRules.fresh(SeaRules.look(rank, pick * 7), met::contains);
                Check.that(SeaRules.rankOf(fresh) == rank, "the same rank");
                int of = rank;
                int all = (int) java.util.Arrays.stream(SeaRules.LOOKS).filter(l -> l[0] == of).count();
                Check.that(met.add(fresh) == (pick < all), "nobody twice in a crew: " + rank + " " + pick);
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
                Check.that(k.patrol() && (rank == 0 ? grade == 0 : rank == 1 ? grade <= 1 : grade == 1), "a pirate's blade fits its rank");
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

    /** Every grown-up a size of their own: the same for the same person, none too small (well above a child) or too big, no two crowds alike. */
    static void builds() {
        java.util.Random random = new java.util.Random(5);
        for (boolean woman : new boolean[] {false, true}) {
            double least = 9.0;
            double most = 0.0;
            java.util.Set<Integer> sizes = new java.util.HashSet<>();
            for (int i = 0; i < 4000; i++) {
                java.util.UUID id = new java.util.UUID(random.nextLong(), random.nextLong());
                com.hexhaki.piece.npc.Build b = com.hexhaki.piece.npc.Build.of(id, woman);
                Check.that(b.equals(com.hexhaki.piece.npc.Build.of(id, woman)), "the same person, the same size");
                least = Math.min(least, b.height());
                most = Math.max(most, b.height());
                sizes.add(Math.round(b.height() * 200.0F));
                Check.that(b.box() <= 1.0F && 1.8F * b.box() < 1.875F, "through every door");
                Check.that(2.0 * b.height() / (1.8 * b.box()) < 1.12, "the box as tall as the body");
                Check.that(b.width() / b.height() > 0.86F && b.width() / b.height() < 1.08F, "nobody a rail or a barrel");
                Check.that(woman ? b.brawn() == 0.0F : b.brawn() >= com.hexhaki.piece.npc.Build.BRAWN_LEAST && b.brawn() <= com.hexhaki.piece.npc.Build.BRAWN_MOST,
                    "a man's own muscle, and only a man's");
                Check.that(woman ? b.chest() >= com.hexhaki.piece.npc.Build.CHEST_LEAST && b.chest() <= com.hexhaki.piece.npc.Build.CHEST_MOST : b.chest() == 0.0F, "a woman's own chest, from the least to the most");
            }
            Check.that(least >= (woman ? 0.823 : 0.9) && most <= (woman ? 0.897 : 0.975), "heights " + least + " to " + most);
            Check.that(sizes.size() >= 10, "many heights (" + sizes.size() + ")");
        }
    }

    /** The walks: each its own, whole again standing still and gone at a run, nothing thrown about; a temper has walks that suit it. */
    static void walks() {
        float[] out = new float[com.hexhaki.piece.npc.Walk.CHANNELS];
        for (com.hexhaki.piece.npc.Walk walk : com.hexhaki.piece.npc.Walk.values()) {
            float still = 0.0F;
            for (float swing = 0.0F; swing < 30.0F; swing += 0.25F) {
                walk.pose(swing, 0.0F, out);
                still = Math.max(still, Math.abs(out[com.hexhaki.piece.npc.Walk.ROLL]) + Math.abs(out[com.hexhaki.piece.npc.Walk.LEAN])
                    + Math.abs(out[com.hexhaki.piece.npc.Walk.BOB]) + Math.abs(out[com.hexhaki.piece.npc.Walk.TWIST]));
                walk.pose(swing, 0.4F, out);
                Check.that(Math.abs(out[com.hexhaki.piece.npc.Walk.ROLL]) < 7.0F && Math.abs(out[com.hexhaki.piece.npc.Walk.LEAN]) < 9.0F
                    && Math.abs(out[com.hexhaki.piece.npc.Walk.BOB]) < 1.6F && Math.abs(out[com.hexhaki.piece.npc.Walk.TWIST]) < 14.0F, walk + ": never thrown about");
                Check.that(out[com.hexhaki.piece.npc.Walk.LEGS] > 0.6F && out[com.hexhaki.piece.npc.Walk.LEGS] < 1.3F, walk + ": steps as long as its way");
            }
            Check.near(still, 0.0, 1e-4, walk + ": standing still, nothing of it");
            Check.near(com.hexhaki.piece.npc.Walk.weight(1.0F), 0.0, 1e-4, "at a run nothing of it");
        }
        // a woman's arms are close by her, whatever her temper; a man never creeps
        java.util.Set<com.hexhaki.piece.npc.Walk> hers = new java.util.HashSet<>();
        java.util.Set<com.hexhaki.piece.npc.Walk> his = new java.util.HashSet<>();
        for (com.hexhaki.piece.npc.SeaTalk.Temper temper : com.hexhaki.piece.npc.SeaTalk.Temper.values()) {
            for (int seed = 0; seed < 400 && temper.speaker != com.hexhaki.piece.npc.SeaTalk.Speaker.CHILD; seed++) {
                hers.add(com.hexhaki.piece.npc.Walk.of(temper, seed, true));
                his.add(com.hexhaki.piece.npc.Walk.of(temper, seed, false));
            }
        }
        for (com.hexhaki.piece.npc.Walk walk : hers) {
            for (float swing = 0.0F; swing < 80.0F; swing += 0.25F) {
                walk.pose(swing, 0.42F, out);
                Check.that(out[com.hexhaki.piece.npc.Walk.ARM_OUT] <= 2.5F, walk + ": her arms are close by her");
                Check.that(out[com.hexhaki.piece.npc.Walk.LEAN] <= 2.5F, walk + ": she does not stoop");
                Check.that(out[com.hexhaki.piece.npc.Walk.HAND] >= 0.0F && out[com.hexhaki.piece.npc.Walk.HAND] <= 1.0F, walk + ": how far the hand is there");
            }
        }
        for (com.hexhaki.piece.npc.Walk walk : his) {
            walk.pose(3.0F, 0.42F, out);
            Check.that(out[com.hexhaki.piece.npc.Walk.HEAD_DOWN] <= 0.0F && out[com.hexhaki.piece.npc.Walk.LEAN] <= 2.0F, walk + ": his back is straight and his chin up");
        }
        Check.that(hers.size() >= 10 && his.size() >= 7, "many walks (" + hers.size() + " hers, " + his.size() + " his)");
        java.util.Set<com.hexhaki.piece.npc.Walk> both = new java.util.HashSet<>(hers);
        both.retainAll(his);
        Check.that(both.size() <= 2, "hers are not his (" + both + ")");
        for (com.hexhaki.piece.npc.SeaTalk.Temper temper : com.hexhaki.piece.npc.SeaTalk.Temper.values()) {
            java.util.Set<com.hexhaki.piece.npc.Walk> seen = new java.util.HashSet<>();
            for (int seed = 0; seed < 40; seed++) {
                seen.add(com.hexhaki.piece.npc.Walk.of(temper, seed, seed % 2 == 0));
            }
            Check.that(temper.speaker == com.hexhaki.piece.npc.SeaTalk.Speaker.CHILD || !seen.contains(com.hexhaki.piece.npc.Walk.PLAIN) && seen.size() >= 2,
                temper + ": walks of its own");
        }
    }

    /** Swimwear (npc/Swim) and the while in the sun: each cut and colour somebody's, a day's choice kept through it, children never. */
    static void swimwear() {
        java.util.Set<Integer> women = new java.util.HashSet<>();
        java.util.Set<Integer> men = new java.util.HashSet<>();
        java.util.Set<Integer> colours = new java.util.HashSet<>();
        int wanted = 0;
        int worn = 0;
        for (int i = 0; i < 4000; i++) {
            int seed = i * 0x9E3779B1;
            int hers = com.hexhaki.piece.npc.Swim.outfit(true, seed, i % 9);
            int his = com.hexhaki.piece.npc.Swim.outfit(false, seed, i % 9);
            Check.that(hers > 0 && his > 0, "0 is no swimwear at all");
            Check.that(com.hexhaki.piece.npc.Swim.sheet(hers) < com.hexhaki.piece.npc.Swim.WOMEN, "a woman's cut on a woman");
            Check.that(com.hexhaki.piece.npc.Swim.sheet(his) >= com.hexhaki.piece.npc.Swim.WOMEN, "a man's on a man");
            Check.that(com.hexhaki.piece.npc.Swim.colour(hers) != com.hexhaki.piece.npc.Swim.towel(hers), "the suit told from the towel");
            Check.that(hers == com.hexhaki.piece.npc.Swim.outfit(true, seed, i % 9), "one suit a day");
            women.add(com.hexhaki.piece.npc.Swim.sheet(hers));
            men.add(com.hexhaki.piece.npc.Swim.sheet(his));
            colours.add(com.hexhaki.piece.npc.Swim.colour(hers));
            boolean some = false;
            for (long time = 0; time < 24000L; time += 100L) {
                boolean wants = com.hexhaki.piece.npc.Swim.wants(seed, 3L, time);
                some |= wants;
                Check.that(!wants || com.hexhaki.piece.npc.Swim.sunny(time, false), "only while the sun is up: " + time);
            }
            wanted += some ? 1 : 0;
            // aboard: from their own time in the morning till their own in the evening, in one go, never in the rain or at night
            int changes = 0;
            boolean on = false;
            for (long time = 0; time <= 24000L; time += 100L) {
                boolean wears = com.hexhaki.piece.npc.Swim.wears(seed, i % 9, i % 9 * 24000L + Math.min(time, 23999L), false);
                changes += wears != on ? 1 : 0;
                on = wears;
                Check.that(!wears || time >= 1000L && time < 11800L, "aboard, only while the sun is up: " + time);
                Check.that(!com.hexhaki.piece.npc.Swim.wears(seed, i % 9, time, true), "nobody in swimwear in the rain");
            }
            boolean noon = com.hexhaki.piece.npc.Swim.wears(seed, i % 9, 6000L, false);
            Check.that(changes == (noon ? 2 : 0), "changed once in the morning and once in the evening: " + changes);
            worn += noon ? 1 : 0;
        }
        Check.that(women.size() == com.hexhaki.piece.npc.Swim.WOMEN && men.size() == com.hexhaki.piece.npc.Swim.MEN, "every cut is worn: " + women + men);
        Check.that(colours.size() == com.hexhaki.piece.npc.Swim.COLOURS.length, "in every colour");
        Check.that(wanted > 2300 && wanted < 3300, "most days: " + wanted + " of 4000");
        Check.that(worn > 3300 && worn < 3800, "aboard, nearly every clear day: " + worn + " of 4000");
        Check.that(!com.hexhaki.piece.npc.Swim.sunny(6000L, true) && !com.hexhaki.piece.npc.Swim.sunny(18000L, false), "neither rain nor night");
        for (int n = 0; n < com.hexhaki.piece.npc.Swim.WOMEN + com.hexhaki.piece.npc.Swim.MEN; n++) {
            Check.that(java.nio.file.Files.exists(java.nio.file.Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/swim_" + n + ".png")), "sheet " + n);
        }
        for (String side : new String[] {"pirate_" + SeaRules.LOOKS.length, "marine_" + SeaRules.LOOKS.length, "civilian_" + com.hexhaki.piece.npc.CivilianRules.LOOKS.length}) {
            int count = Integer.parseInt(side.substring(side.indexOf('_') + 1));
            for (int n = 0; n < count; n++) {
                String skin = side.substring(0, side.indexOf('_') + 1) + n + "_swim.png";
                Check.that(java.nio.file.Files.exists(java.nio.file.Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/" + skin)), skin);
            }
        }
        Check.that(!com.hexhaki.piece.npc.Bathes.class.isAssignableFrom(com.hexhaki.piece.npc.Child.class), "never a child");
        // one pose in the sun ends where the next begins
        com.hexhaki.piece.npc.Gesture[][] after = {{com.hexhaki.piece.npc.Gesture.SETTLE, com.hexhaki.piece.npc.Gesture.LOUNGE},
            {com.hexhaki.piece.npc.Gesture.LOUNGE, com.hexhaki.piece.npc.Gesture.SUN}, {com.hexhaki.piece.npc.Gesture.SUN, com.hexhaki.piece.npc.Gesture.LOUNGE},
            {com.hexhaki.piece.npc.Gesture.LOUNGE, com.hexhaki.piece.npc.Gesture.RISE}};
        for (com.hexhaki.piece.npc.Gesture[] pair : after) {
            float[][] end = com.hexhaki.piece.npc.GesturePose.pose(pair[0], pair[0].ticks);
            float[][] begin = com.hexhaki.piece.npc.GesturePose.pose(pair[1], 0.0F);
            for (int part = 0; part < end.length; part++) {
                for (int channel = 0; channel < end[part].length; channel++) {
                    Check.near(end[part][channel], begin[part][channel], 0.05, pair[0] + " into " + pair[1] + ": part " + part + ", channel " + channel);
                }
            }
        }
        Check.near(com.hexhaki.piece.npc.GesturePose.pose(com.hexhaki.piece.npc.Gesture.RISE, com.hexhaki.piece.npc.Gesture.RISE.ticks)[0][7], 0.0, 1e-6, "up again");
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
            if (g.solo()) {
                continue; // drawn whole at a ship's decoration, not by the model (DuoTests.solos)
            }
            // so are those in the sun and in bed, each from the last one's pose (swimwear()), and those hand in hand, which wait for the next (NearTests)
            boolean chain = g.down() || g.stays();
            Check.that(chain || g.ticks >= 30, g + ": long enough to be seen");
            float[][] start = com.hexhaki.piece.npc.GesturePose.pose(g, 0.0F);
            float[][] end = com.hexhaki.piece.npc.GesturePose.pose(g, g.ticks);
            float[][] after = com.hexhaki.piece.npc.GesturePose.pose(g, g.ticks + 1.0F);
            for (int part = 0; part < com.hexhaki.piece.npc.GesturePose.PARTS; part++) {
                Check.that(chain || (g.follows() || start[part][com.hexhaki.piece.npc.GesturePose.WEIGHT] < 1.0E-4F)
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
            Check.that(chain || mid[2][com.hexhaki.piece.npc.GesturePose.WEIGHT] > 0.99F, g + ": fully shown in its middle");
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
        Check.that(seen[PieceRules.LOCKED] == 0 && seen[PieceRules.LOCKED + 1] == 0, "no Yonko, King, Admiral or Fleet Admiral");
        String pirate = SeaRules.seaTitle(com.hexhaki.piece.Faction.PIRATE, 4);
        String marine = SeaRules.seaTitle(com.hexhaki.piece.Faction.MARINE, 5);
        Check.that(pirate.startsWith(com.hexhaki.piece.chat.Glyph.SKULL.toString()) && pirate.endsWith("Super-Nova")
            && marine.startsWith(com.hexhaki.piece.chat.Glyph.ANCHOR.toString()) && marine.endsWith("Vice Admiral"), "named by its rank, as a player's");
        Check.that(SeaRules.health(5) > SeaRules.health(4) && SeaRules.health(4) > SeaRules.health(3), "the higher, the tougher");
        Check.that(PieceRules.renownForRank(5) > PieceRules.renownForRank(0), "and worth more");
    }

    /** How townspeople stand about: eased into and out of, held a while; a woman more often and in more ways than a man. */
    static void stances() {
        int[] standing = new int[2];
        java.util.Set<com.hexhaki.piece.npc.Stance> hers = java.util.EnumSet.noneOf(com.hexhaki.piece.npc.Stance.class);
        java.util.Set<com.hexhaki.piece.npc.Stance> his = java.util.EnumSet.noneOf(com.hexhaki.piece.npc.Stance.class);
        for (int seed = 0; seed < 60; seed++) {
            for (int who = 0; who < 2; who++) {
                com.hexhaki.piece.npc.Stance.Now last = null;
                for (int t = 0; t < 4000; t++) {
                    com.hexhaki.piece.npc.Stance.Now now = com.hexhaki.piece.npc.Stance.at(seed * 7919 + 13, who == 0, t);
                    float w = now == null ? 0.0F : now.weight();
                    float before = last == null ? 0.0F : last.weight();
                    Check.that(w >= 0.0F && w <= 1.0F && (t == 0 || Math.abs(w - before) < 0.16F), "eased into and out of: " + before + " to " + w);
                    Check.that(last == null || now == null || last.stance() == now.stance() && last.mirrored() == now.mirrored()
                        || w < 0.1F && before < 0.1F, "from one to the next through plain standing");
                    if (now != null) {
                        (who == 0 ? hers : his).add(now.stance());
                        standing[who] += w > 0.5F ? 1 : 0;
                    }
                    last = now;
                }
            }
        }
        Check.that(hers.size() >= 5 && his.size() >= 4, "hers and his: " + hers + his);
        for (com.hexhaki.piece.npc.Stance stance : com.hexhaki.piece.npc.Stance.values()) {
            Check.that(hers.contains(stance) || his.contains(stance), "somebody stands so: " + stance);
            Check.that(!his.contains(stance) || Math.abs(stance.hips) <= 0.75F && stance.down < 0.0F, "a man stands square, his chin up: " + stance);
        }
        Check.that(standing[0] > standing[1] && standing[1] > 0 && standing[0] < 60 * 4000 * 0.85, "not all the time: " + standing[0] + ", " + standing[1]);
        for (com.hexhaki.piece.npc.Stance stance : com.hexhaki.piece.npc.Stance.values()) {
            float[] arm = stance.arm(true, false);
            float[] turned = stance.arm(false, true);
            Check.that(arm == null ? turned == null : arm[0] == turned[0] && arm[1] == -turned[1] && arm[2] == -turned[2], "the same on the other side");
            Check.that(Math.abs(stance.hips) <= 1.2F, "the hips stay over the legs: " + stance);
        }
    }

    /**
     * Every grown-up has a face and hair of their own: no adult's head (textures/piece/npc: pirates, Marines, townspeople, in and out of
     * their trade's clothes) is a child's or, in a side, another's; each one's shut eyes are on the same spot as the open ones.
     */
    static void faces() throws java.io.IOException {
        java.io.File at = new java.io.File("src/main/resources/assets/hexhaki/textures/piece/npc");
        java.util.Map<String, int[]> grown = new java.util.TreeMap<>();
        java.util.Map<String, int[]> small = new java.util.TreeMap<>();
        for (java.io.File file : at.listFiles()) {
            String name = file.getName().replace(".png", "");
            if (name.endsWith("_closed") || name.endsWith("_gear") || name.startsWith("warlord")) {
                continue;
            }
            if (name.startsWith("swim_")) {
                continue; // a sheet of swimwear
            }
            java.awt.image.BufferedImage skin = javax.imageio.ImageIO.read(file);
            int k = skin.getWidth() / 64;
            if (name.endsWith("_swim")) {
                java.awt.image.BufferedImage own = javax.imageio.ImageIO.read(java.util.stream.Stream.of("_own.png", ".png")
                    .map(end -> new java.io.File(at, name.replace("_swim", "") + end)).filter(java.io.File::exists).findFirst().orElseThrow());
                for (int i = 0; i < 64 * k * 16 * k; i++) {
                    int x = i % (64 * k);
                    int y = i / (64 * k);
                    boolean face = x >= 8 * k && x < 16 * k && y >= 11 * k; // (the rest of it as well, but for a hat, which comes off)
                    boolean hat = own.getRGB(x, y) != skin.getRGB(x, y);
                    Check.that(!hat || !face, name + ": the same face in swimwear");
                }
                continue;
            }
            int[] face = new int[256];
            for (int i = 0; i < 256; i++) {
                face[i] = skin.getRGB((8 * 2 + i % 16) * k / 2, (8 * 2 + i / 16) * k / 2);
            }
            (name.startsWith("child") ? small : grown).put(name, face);
        }
        Check.that(grown.size() == SeaRules.LOOKS.length * 2 + com.hexhaki.piece.npc.CivilianRules.LOOKS.length + 22 + 36 && small.size() == 12, "every skin looked at (" + grown.size() + ", " + small.size() + ")");
        double closest = 0.0;
        for (int[] a : grown.values()) {
            for (int[] b : small.values()) {
                closest = Math.max(closest, same(a, b));
            }
        }
        Check.that(closest < 0.5, "no grown-up has a child's face (" + closest + ")");
        String[] names = grown.keySet().toArray(new String[0]);
        for (int i = 0; i < names.length; i++) {
            for (int j = i + 1; j < names.length; j++) {
                if (names[j].equals(names[i] + "_own")) {
                    continue; // the same person, off work
                }
                Check.that(same(grown.get(names[i]), grown.get(names[j])) < 0.9, names[i] + " and " + names[j] + " are two people");
            }
        }
    }

    /** How much of two faces is the same colour, near enough. */
    static double same(int[] a, int[] b) {
        int same = 0;
        for (int i = 0; i < a.length; i++) {
            int far = Math.abs((a[i] >> 16 & 255) - (b[i] >> 16 & 255)) + Math.abs((a[i] >> 8 & 255) - (b[i] >> 8 & 255))
                + Math.abs((a[i] & 255) - (b[i] & 255));
            same += far < 24 ? 1 : 0;
        }
        return same / (double) a.length;
    }
}
