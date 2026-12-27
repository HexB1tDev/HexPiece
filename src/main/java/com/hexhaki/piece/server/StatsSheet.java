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
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.Crest;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.FruitShop;
import com.hexhaki.piece.progress.HakiPool;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.sword.BladeMastery;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.KatanaItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** {@code /hp stats}: all a player has, a line to each page of the Captain's Log, in the chat's own look ({@link Say}). */
final class StatsSheet {
    private StatsSheet() {
    }

    static List<String> lines(ServerPlayer player) {
        List<String> out = new ArrayList<>();
        int level = ProgressServer.level(player);
        int free = ProgressServer.free(player);
        out.add(Say.line(Say.LEVEL, "Level " + level, OpMode.on(player) ? "op on \u00a77(nothing is earned meanwhile)"
            : (level >= ProgressConfig.get().maxLevel ? "the highest"
                : PieceRules.berries(ProgressServer.xp(player)) + " of " + PieceRules.berries(ProgressRules.toNext(level)) + " XP")
            + " \u00a77(" + free + (free == 1 ? " point" : " points") + " to spend)"));
        out.add(Say.line(Say.Look.NOTE, "Masteries", points(player, Attribute.MASTERIES)));
        ConquerorWill will = WillServer.will(player);
        out.add(Say.line(Say.Look.HAKI, "Haki", points(player, Attribute.HAKI) + (will == ConquerorWill.NONE ? "" : " \u00a77(" + will.title + ")")));
        out.add(Say.line(Say.Look.HAKI, "Energy", Math.round(HakiData.energy(player)) + " of " + Math.round(HakiPool.max(player)) + ", health "
            + Math.round(player.m_21223_()) + " of " + Math.round(player.m_21233_())));
        out.add(Say.line(Say.Look.FRUIT, "Fruit", fruit(player)));
        out.add(Say.line(Say.BLADE, "Blade", blade(player)));
        PieceProfile profile = ProfileServer.of(player);
        boolean marine = profile.faction() == Faction.MARINE;
        out.add(Say.line(marine ? Say.Look.HONOR : Say.Look.BOUNTY, marine ? "Honor" : "Bounty", profile.faction().choice()
            ? PieceRules.berries(profile.renown()) + ", " + profile.title() : "no flag chosen yet"));
        java.util.List<CareerRules.Step> steps = CareerRules.steps(profile.faction(), profile.rank(), profile.renown(), profile.deeds());
        if (!steps.isEmpty()) {
            StringBuilder ahead = new StringBuilder();
            for (CareerRules.Step step : steps) {
                ahead.append(ahead.length() == 0 ? "" : ", ").append(step.text()).append(' ').append(step.count());
            }
            out.add(Say.line(Say.Look.NOTE, "Next rank", PieceRules.rankName(profile.faction(), profile.rank() + 1) + " \u00a77(" + ahead + ")"));
        }
        Aura aura = Aura.of(LegendServer.worn(player));
        String title = Quests.title(player);
        Crest head = Crest.of(LegendServer.head(player));
        int depth = LegendServer.depth(player);
        out.add(Say.line(Say.Look.REALM, "Legend", (title.isEmpty() ? "no title worn" : title) + ", " + (aura == null ? "no aura" : aura.label) + (head == null ? "" : ", " + head.label)
            + (depth > 0 ? ", " + Dread.label(depth) : "") + " \u00a77(" + Quests.titles(player).size() + " titles, "
            + Integer.bitCount(LegendServer.auras(player)) + " auras, " + Integer.bitCount(LegendServer.crests(player)) + " head effects, " + Quests.done(player).size() + " quests done)"));
        long purse = HexServer.purse(player);
        out.add(Say.line(Say.Look.TREASURE, "Hexes", HexRules.say(purse) + " \u00a77(" + PieceRules.berries(HexServer.total(player) - purse)
            + " in the bank)"));
        String partner = FamilyServer.family(player).m_128461_("PartnerName");
        int ships = ShipBerths.owned(CrewServer.server(player), player.m_20148_()).size();
        out.add(Say.line(Say.Look.LOVE, "Home", (partner.isEmpty() ? "no partner" : "with " + partner) + ", "
            + (ships == 0 ? "no ship" : ships == 1 ? "a ship" : ships + " ships")));
        return out;
    }

    /** "Strength 10, Stamina 4": the points in each of {@code among}, a Haki whose quests are not done shut. */
    private static String points(ServerPlayer player, List<Attribute> among) {
        StringBuilder out = new StringBuilder();
        for (Attribute a : among) {
            String advanced = ProgressRules.advanced(a);
            out.append(out.isEmpty() ? "" : ", ").append(a.display).append(' ').append(!OnePower.open(player, a) ? "\u00a77shut\u00a7f"
                : legend(a, ProgressServer.points(player, a)) + ProgressRules.shown(a, ProgressServer.points(player, a)) + "\u00a77/" + ProgressRules.cap(a) + "\u00a7f"
                    + (advanced != null && HakiGates.open(player, advanced) ? "+" : ""));
        }
        return out.toString();
    }

    private static String legend(Attribute a, int points) {
        int rank = ProgressRules.legend(a, points);
        return rank > 0 ? "\u00a76Legend " + ProgressRules.numeral(rank) + "\u00a7f " : "";
    }

    private static String fruit(ServerPlayer player) {
        String key = FruitPoints.fruit(player);
        if (key.isEmpty()) {
            return "none eaten";
        }
        int open = 0;
        List<FruitShop.Offer> offers = FruitShop.offers(key);
        java.util.Set<String> bought = FruitPoints.bought(player);
        for (FruitShop.Offer offer : offers) {
            open += FruitShop.open(key, offer, bought) ? 1 : 0;
        }
        String name = com.hexhaki.piece.treasure.FruitLedger.NIKA.equals(key) ? "Nika" : com.hexhaki.fruit.Fruit.valueOf(key).display;
        return name + ", " + open + " of " + offers.size() + " moves open";
    }

    /** The blade in hand, or the one mastered most. */
    private static String blade(ServerPlayer player) {
        Katana best = KatanaItem.of(player.m_21205_());
        boolean held = best != null;
        for (Katana k : held ? new Katana[0] : Katana.values()) {
            best = BladeServer.level(player, k) > (best == null ? 0 : BladeServer.level(player, best)) ? k : best;
        }
        if (best == null) {
            return "none mastered";
        }
        int level = BladeServer.level(player, best);
        return best.display() + " " + level + "\u00a77/" + BladeMastery.MAX + " (" + BladeMastery.rank(level) + (held ? ", in hand)" : ")");
    }
}
