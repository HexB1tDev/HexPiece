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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Robbery;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.wanted.WantedRules;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 5.4.9 (the owner: "better rob mechanics on NPCs ... they don't really give you anything ... After robbing an NPC once ... you shouldn't
 * be able to rob them again ... chances of the NPC running away to call a marine if anyone is nearby, or them fighting back if the player
 * isn't, like, a big pirate"): a pirate's "Hand over your valuables." to a townsperson (npc/SeaTalk.Choice.ROB), done on the server: what
 * comes of it (npc/Robbery.outcome: the robber's bounty, its temper, a Marine near or not), its words over its head and on the talk's last
 * page, and then what it does: hands over its trade's things (into the robber's pack) and runs; runs to the nearest Marine (npc/Civilian
 * .fetch: the Marine goes after the robber); or puts up its fists (npc/Civilian.brawl). Each townsperson keeps who tried (its saved
 * data), so no pirate tries it twice; a robbery (or one reported) is a crime on the island (WantedRules.Crime.ROBBED_TOWNSFOLK), and it
 * thinks a good deal less of them (twice an insult). Never a Marine's: they are never offered it (SeaTalk), and refused here too.
 */
public final class RobberyServer {
    /** In a townsperson's saved data: the pirates who tried to rob it (their ids, by commas). */
    static final String ROBBED = "HexPieceRobbedBy";

    private RobberyServer() {
    }

    /** {@code player} robs {@code npc} (they were offered it): the talk ends with its answer. */
    static void rob(ServerPlayer player, Civilian npc, SeaTalk.Context c) {
        if (c.player() != Faction.PIRATE || Kin.alone(npc) || !(player.m_9236_() instanceof ServerLevel level)) {
            SeaTalkServer.close(player, npc);
            return;
        }
        long now = level.m_46467_();
        CompoundTag data = npc.getPersistentData();
        String id = player.m_20148_().toString();
        String robbed = data.m_128461_(ROBBED);
        boolean tried = java.util.Arrays.asList(robbed.split(",")).contains(id);
        SeaFighter marine = marine(level, npc);
        int outcome = Robbery.outcome(tried, c.standing().level(), c.temper(), marine != null, player.m_217043_().m_188500_());
        if (!tried) {
            data.m_128359_(ROBBED, robbed.isEmpty() ? id : robbed + "," + id);
        }
        String line = Robbery.line(outcome, c.temper(), c.seed() + (int) (now / 20));
        SeaTalkServer.remember(player, npc, c, SeaTalk.Choice.ROB,
            new SeaTalk.Reply(line, outcome == Robbery.ALREADY ? 0 : SeaBonds.INSULT * 2, SeaTalk.Effect.CLOSE));
        Bubbles.say(npc, line);
        switch (outcome) {
            case Robbery.HAND_OVER, Robbery.SHAKING -> {
                List<Robbery.Take> loot = Robbery.loot(npc.trade(), outcome == Robbery.SHAKING, player.m_217043_()::m_188503_);
                int n = 0;
                for (Robbery.Take take : loot) {
                    n += give(player, take);
                }
                WantedServer.crime(player, WantedRules.Crime.ROBBED_TOWNSFOLK);
                ProgressServer.robbery(player); // the owner's Progression list: XP for a robbery (once a civilian: Robbery.ALREADY)
                Quests.post(player, com.hexhaki.piece.quest.Deed.ROB, npc.m_20148_().toString(), 1);
                npc.run(player, now);
                lastWords(player, npc, c, line);
            }
            case Robbery.FETCH -> {
                WantedServer.crime(player, WantedRules.Crime.ROBBED_TOWNSFOLK);
                SeaTalkServer.close(player, npc);
                npc.fetch(marine, player, now);
            }
            case Robbery.FIGHT -> {
                SeaTalkServer.close(player, npc);
                npc.brawl(player, now);
            }
            default -> lastWords(player, npc, c, line);
        }
    }

    /** Its last words on the talk's page, and only the way out. */
    static void lastWords(ServerPlayer player, Civilian npc, SeaTalk.Context c, String line) {
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line, List.of(SeaTalk.Choice.LEAVE), List.of("")), SeaTalkServer.Mode.MAIN);
        SeaTalkServer.lastPage(player, npc);
    }

    /** The Marine nearest {@code npc} within Robbery.MARINE_NEAR, alive (null: none). */
    static SeaFighter marine(ServerLevel level, Civilian npc) {
        SeaFighter best = null;
        double bestD = Robbery.MARINE_NEAR * Robbery.MARINE_NEAR;
        for (SeaFighter f : level.m_6443_(SeaFighter.class, npc.m_20191_().m_82400_(Robbery.MARINE_NEAR),
            f -> f.m_6084_() && f.faction() == Faction.MARINE)) {
            double d = f.m_20280_(npc);
            if (d < bestD) {
                bestD = d;
                best = f;
            }
        }
        return best;
    }

    /** {@code take} into {@code player}'s pack (what does not fit at their feet): how many were given. */
    static int give(ServerPlayer player, Robbery.Take take) {
        if (com.hexhaki.piece.hexes.HexRules.ITEM.equals(take.item())) {
            HexServer.earn(player, take.count(), "Taken by force");
            return 1; // a purse, one thing
        }
        Item item = item(take.item());
        if (item == null || take.count() <= 0) {
            return 0;
        }
        int left = take.count();
        while (left > 0) {
            ItemStack stack = new ItemStack(item, 1);
            int n = Math.min(left, Math.max(1, stack.m_41741_()));
            stack = new ItemStack(item, n);
            if (!player.m_150109_().m_36054_(stack)) {
                player.m_36176_(stack, false);
            }
            left -= n;
        }
        return take.count();
    }

    /** An item by its id: the owner's seafood (hexhaki:&lt;food&gt;, PieceItems.SEAFOOD) or any registered (minecraft:...); null if none. */
    static Item item(String id) {
        if (id.startsWith("hexhaki:")) {
            net.minecraftforge.registries.RegistryObject<Item> food = com.hexhaki.piece.PieceItems.SEAFOOD.get(id.substring("hexhaki:".length()));
            if (food != null) {
                return food.get();
            }
        }
        int colon = id.indexOf(':');
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.substring(0, colon), id.substring(colon + 1)));
    }
}
