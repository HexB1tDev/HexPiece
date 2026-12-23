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
package com.hexhaki.piece.server;

import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiType;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.quest.QuestBook;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * The original mod's own masteries (its three Haki's, its fruits', the Nika fruit's) are never trained: each reads what the player's
 * skill points and quests make it, so there is one system of progress:
 * <ul>
 *   <li>Armament's and Observation's: half of it once their quests are done, all of it with Ryou and Advanced Visual;</li>
 *   <li>the Conqueror's: its points, which are how far it reaches, once its quests are done (progress/ProgressRules.haki);</li>
 *   <li>the fruit's and the Nika fruit's: how much of the fruit its eater has bought ({@link FruitPoints}).</li>
 * </ul>
 * The original's own gates read the quests: its "Conqueror's Haki awakens at 240 Armament + 240 Observation" ({@link #awakened}), its
 * "Advanced Haki requires 850 Armament + 850 Conqueror" (Ryou, {@link #ryou}) and WiFi Haki's 450/450/500 (the Conqueror's quests), all
 * through patch/PiecePatch's trampolines on com.hexhaki.gameplay.HakiProgression, com.hexhaki.fruit.FruitData and GearData.
 */
public final class OnePower {
    private OnePower() {
    }

    // ------------------------------------------------------------------------------------------- the original's methods, trampolined

    /** HakiProgression.award: nothing (no Haki is trained; its mastery is its attribute's). */
    public static boolean award(ServerPlayer player, HakiType type, int amount, String reason, int cooldown) {
        return false;
    }

    /** HakiProgression.tickPassive: nothing (it only trained the Haki by days survived and distance walked). */
    public static void passive(ServerPlayer player) {
    }

    /** HakiProgression.conquerorAwakened and wifiHakiUnlocked: the Conqueror's Haki's quests done. */
    public static boolean awakened(ServerPlayer player) {
        return HakiGates.open(player, QuestBook.CONQUEROR);
    }

    /** HakiProgression.advancedHakiUnlocked (Ryou, the original's "Advanced Haki"): Ryou's quests done. */
    public static boolean ryou(ServerPlayer player) {
        return HakiGates.open(player, QuestBook.RYOU);
    }

    /** FruitData.award: nothing (a fruit's mastery is how much of it was bought). */
    public static void fruitAward(Entity entity, int amount) {
    }

    /** GearData.addXp: nothing (the Nika fruit's mastery is how much of it was bought). */
    public static void gearAward(Player player, long xp) {
    }

    // ------------------------------------------------------------------------------------------------------------------ the masteries

    /** The original's kind of each Haki, and its attribute. */
    static final Object[][] HAKI = {{HakiType.ARMAMENT, Attribute.ARMAMENT}, {HakiType.OBSERVATION, Attribute.VISUAL},
        {HakiType.CONQUEROR, Attribute.CONQUEROR}};

    /** Whether {@code player} may put points into {@code a} (a Haki's only once its quests are done). */
    public static boolean open(ServerPlayer player, Attribute a) {
        String power = ProgressRules.lock(a);
        return power == null || HakiGates.open(player, power);
    }

    /** The original's masteries set to what the player's points and quests make them (after any change to either, or to op mode). */
    public static void sync(ServerPlayer player) {
        for (Object[] h : HAKI) {
            HakiType type = (HakiType) h[0];
            Attribute a = (Attribute) h[1];
            int want = ProgressRules.haki(a, open(player, a), HakiGates.open(player, ProgressRules.advanced(a)), ProgressServer.points(player, a));
            if (HakiData.mastery(player, type) != want) {
                HakiData.setMastery(player, type, want);
            }
        }
        int fruit = FruitPoints.mastery(player);
        if (com.hexhaki.fruit.FruitData.mastery(player) != fruit) {
            com.hexhaki.fruit.FruitData.setMastery(player, fruit);
        }
        if (com.hexhaki.devilfruit.data.GearData.mastery(player) != fruit) {
            com.hexhaki.devilfruit.data.GearData.setMastery(player, fruit);
        }
    }
}
