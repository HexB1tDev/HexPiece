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
 * 5.7.0, the one power system (the owner: "There's 2 different power systems at play ... there's a mastery system ... still here instead
 * of using the new one in the P menu ... Haki is meant to be unlocked through quests, both normal Haki and Ryou afterwards. Same for
 * Visual Haki and for Conqueror. Like, you should not be able to level it up until you unlocked it"). The P menu's attributes are the only
 * power: the original mod's own masteries (its Haki's three, its fruits', the Nika fruit's, HexPiece's styles') are never trained any
 * more, and each reads its attribute's points ({@link ProgressRules#mastery}), 0 for a Haki its quests have not opened yet:
 * <ul>
 *   <li>Armament mastery: Armament's points, once Normal Armament's quests are done;</li>
 *   <li>Observation mastery: Visual's points (ten a point, its cap 100), once Visual Haki's quests are done;</li>
 *   <li>Conqueror's mastery: Conqueror's points, once the Conqueror's Haki's quests are done;</li>
 *   <li>the fruit's mastery and the Nika fruit's: Fruit's points; every style's: Combat's points (server/ProfileServer).</li>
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

    /** FruitData.award: nothing (a fruit's mastery is its eater's Fruit points). */
    public static void fruitAward(Entity entity, int amount) {
    }

    /** GearData.addXp: nothing (the Nika fruit's mastery is its eater's Fruit points). */
    public static void gearAward(Player player, long xp) {
    }

    // ------------------------------------------------------------------------------------------------------------------ the masteries

    /** The power each Haki's attribute belongs to and the quest that opens it. */
    static final Object[][] HAKI = {
        {HakiType.ARMAMENT, Attribute.ARMAMENT, QuestBook.ARMAMENT},
        {HakiType.OBSERVATION, Attribute.VISUAL, QuestBook.OBSERVATION},
        {HakiType.CONQUEROR, Attribute.CONQUEROR, QuestBook.CONQUEROR}};

    /** The quest that opens {@code a} to its points (null: always open): progress/ProgressRules.lock, the log's chains too. */
    public static String lock(Attribute a) {
        return ProgressRules.lock(a);
    }

    /** Whether {@code player} may put points into {@code a} (a Haki's only once its quests are done). */
    public static boolean open(ServerPlayer player, Attribute a) {
        String power = lock(a);
        return power == null || HakiGates.open(player, power);
    }

    /** The original's masteries set to what the player's attributes make them (after any change to points, quests or op mode). */
    public static void sync(ServerPlayer player) {
        int[] s = ProgressServer.spent(player);
        for (Object[] h : HAKI) {
            HakiType type = (HakiType) h[0];
            Attribute a = (Attribute) h[1];
            int want = HakiGates.open(player, (String) h[2]) ? ProgressRules.mastery(a, s[a.ordinal()]) : 0;
            if (HakiData.mastery(player, type) != want) {
                HakiData.setMastery(player, type, want);
            }
        }
        int fruit = ProgressRules.mastery(Attribute.FRUIT, s[Attribute.FRUIT.ordinal()]);
        if (com.hexhaki.fruit.FruitData.mastery(player) != fruit) {
            com.hexhaki.fruit.FruitData.setMastery(player, fruit);
        }
        if (com.hexhaki.devilfruit.data.GearData.mastery(player) != fruit) {
            com.hexhaki.devilfruit.data.GearData.setMastery(player, fruit);
        }
    }
}
