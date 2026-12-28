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
package com.hexhaki.piece.client;

import com.hexhaki.binds.Binds;
import com.hexhaki.binds.client.BindsClient;
import com.hexhaki.client.HakiKeys;
import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.data.HakiTechnique;
import com.hexhaki.devilfruit.data.GearUpgrade;
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.FruitShop;
import com.hexhaki.piece.progress.Mine;
import com.hexhaki.piece.ui.FruitView;
import com.hexhaki.piece.ui.HakiView;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.LogbookView.Entry;
import com.hexhaki.piece.ui.LogbookView.Section;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * What the Captain's Log ({@link LogbookScreen}, {@link LogbookView}) shows, read from the client's own copies: the quick slots
 * ({@code BindsClient}), the fruit's moves and which of them were bought (progress/FruitShop, progress/Mine), the Nika fruit's upgrades
 * ({@code GearClientState}), the Haki's quests, colours and Energy, the Abilities page's powers and blades.
 */
final class LogbookData {
    static final String NIKA = "Hito Hito no Mi, Model Nika";

    private LogbookData() {
    }

    static LogbookView.Data build() {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        PieceProfile profile = PieceClient.self();
        Fruit kit = FruitClient.fruit();
        boolean kitFruit = FruitClient.owned() && kit != null && kit != Fruit.NONE;
        com.hexhaki.piece.ui.FruitView.Data shop = shop(kitFruit ? kit : null);
        List<Section> powers = new ArrayList<>();
        // the Abilities page: every power that is not the fruit's (ui/AbilitiesPage), then each blade's own mastery and character
        com.hexhaki.piece.sword.Katana held = minecraft.f_91074_ == null ? null : com.hexhaki.piece.sword.KatanaItem.of(minecraft.f_91074_.m_21205_());
        powers.add(com.hexhaki.piece.ui.AbilitiesPage.section(new com.hexhaki.piece.ui.AbilitiesPage.Keys(
            AbilityHud.name(minecraft.f_91066_.f_92096_), AbilityHud.name(minecraft.f_91066_.f_92095_), AbilityHud.name(PieceKeys.FRUIT_N),
            AbilityHud.name(PieceKeys.FRUIT_M), SecondaryPreset.fruit() ? AbilityHud.name(PieceKeys.SECONDARY) : ""),
            com.hexhaki.client.HakiClientState.conqueror > 0, com.hexhaki.piece.client.fist.KingFx.open(), held,
            held == null ? -1 : held == com.hexhaki.piece.sword.Katana.NAPOLEON ? com.hexhaki.piece.sword.BladeMastery.MAX
                : com.hexhaki.piece.sword.BladeMastery.level(held, com.hexhaki.piece.sword.BladeMastery.xp(held))));
        List<com.hexhaki.piece.ui.AbilitiesPage.Blade> learnt = new java.util.ArrayList<>();
        for (com.hexhaki.piece.sword.Katana k : com.hexhaki.piece.sword.Katana.values()) {
            learnt.add(new com.hexhaki.piece.ui.AbilitiesPage.Blade(k, com.hexhaki.piece.sword.BladeMastery.xp(k)));
        }
        powers.add(com.hexhaki.piece.ui.AbilitiesPage.blades(learnt, held));
        String[] slotKeys = new String[9];
        String[] slotNames = new String[9];
        int[] slotAbilities = new int[9];
        for (int slot = 0; slot < 9; slot++) {
            slotKeys[slot] = slotKey(slot);
            int ability = BindsClient.ability(slot);
            slotAbilities[slot] = ability;
            slotNames[slot] = ability < 0 ? "" : abilityName(ability, kitFruit ? kit : null);
        }
        String name = player == null ? "Captain" : player.m_36316_().getName();
        // the crew as the server last sent it (network/S2CCrew); the side always the profile's own
        com.hexhaki.piece.ui.CrewView.Data crew = com.hexhaki.piece.ui.CrewView.latest.withSide(profile.faction().ordinal());
        double crewAge = (System.currentTimeMillis() - com.hexhaki.piece.ui.CrewView.receivedAt) / 1000.0;
        com.hexhaki.piece.legend.MyLegend.pack = player == null ? List.of() : com.hexhaki.piece.jewel.Wear.among(player.m_150109_().f_35974_.stream()
            .map(s -> s.m_41720_() instanceof com.hexhaki.piece.jewel.JewelItem one ? one.jewel : null).toList());
        com.hexhaki.piece.legend.MyLegend.hoard = player == null ? List.of() : player.m_150109_().f_35974_.stream().map(com.hexhaki.piece.jewel.TroveItem::of)
            .filter(java.util.Objects::nonNull).distinct().sorted().toList();
        return new LogbookView.Data(name, profile, shop.name(), powers, slotKeys, slotNames, slotAbilities, crew, crewAge, progress(),
            com.hexhaki.piece.ui.QuestsView.latest, haki(), shop);
    }

    /** The player's level, XP and points as the server last sent them (progress/Mine), a Haki's in chains until its quests are done. */
    static com.hexhaki.piece.ui.MasteriesView.Progress progress() {
        int level = Mine.level;
        boolean top = level >= com.hexhaki.piece.progress.ProgressConfig.get().maxLevel;
        Attribute[] all = Attribute.values();
        boolean[] locked = new boolean[all.length];
        for (Attribute a : all) {
            String power = com.hexhaki.piece.progress.ProgressRules.lock(a);
            locked[a.ordinal()] = power != null && !com.hexhaki.piece.ui.QuestsView.unlocked(power);
        }
        return new com.hexhaki.piece.ui.MasteriesView.Progress(level, Mine.xp, top ? 0L : com.hexhaki.piece.progress.ProgressRules.toNext(level),
            Mine.spent.clone(), Mine.free(), locked, Mine.focus);
    }

    /** The Haki page's own: which second stages are open, the lightning's colours (the player's will's), the Energy now. */
    static HakiView.Data haki() {
        boolean[] advanced = new boolean[Attribute.HAKI.size()];
        for (int i = 0; i < advanced.length; i++) {
            advanced[i] = com.hexhaki.piece.ui.QuestsView.unlocked(com.hexhaki.piece.progress.ProgressRules.advanced(Attribute.HAKI.get(i)));
        }
        int colour = com.hexhaki.piece.client.haki.HakiBolts.colorOf(Minecraft.m_91087_().f_91074_);
        return new HakiView.Data(advanced, 0xFF000000 | HakiColour.bodyFor(colour), 0xFF000000 | HakiColour.glowFor(colour), EnergyBar.energy(),
            EnergyBar.most());
    }

    /** The Fruit page's own: every move of the player's fruit with its key now, which were bought; the Nika fruit's upgrades. */
    static FruitView.Data shop(Fruit kit) {
        boolean nika = kit == null && GearClientState.hasFruit;
        if (kit == null && !nika) {
            return FruitView.Data.NONE;
        }
        String fruit = nika ? FruitShop.NIKA : FruitShop.key(kit);
        List<FruitView.Card> cards = new ArrayList<>();
        for (FruitShop.Offer offer : FruitShop.offers(fruit)) {
            FruitMove move = offer.move();
            if (move == null) {
                String key = nikaKey(offer.id());
                cards.add(new FruitView.Card(offer, key.replace(" hold", ""), key.endsWith("hold") ? "hold" : key.equals("On death") ? "" : "tap",
                    live(offer.about()), -1));
                continue;
            }
            boolean passive = "passive".equals(move.key());
            String key = moveKey(move);
            String use = passive ? "always on" : move.hold() || key.endsWith("hold") ? "hold" : "tap";
            cards.add(new FruitView.Card(offer, key.replace(" hold", ""), use, live(offer.about()), move.slot() >= 0 ? move.slot() : -1));
        }
        List<Entry> upgrades = new ArrayList<>();
        if (nika) {
            for (GearUpgrade upgrade : GearUpgrade.values()) {
                int rank = GearClientState.rank(upgrade);
                upgrades.add(Entry.upgrade(upgrade.display, upgrade.description, upgrade.ordinal(), rank, upgrade.maxRank,
                    rank >= upgrade.maxRank ? 0 : upgrade.costFor(rank)));
            }
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        boolean op = self != null && com.hexhaki.data.HakiData.op(self);
        return new FruitView.Data(fruit, nika ? NIKA : kit.display, nika ? AbilityHud.NIKA_WHITE : 0xFF000000 | kit.colour, FruitView.item(fruit),
            cards, op ? all(cards) : fruit.equals(Mine.fruit) ? Mine.moves : java.util.Set.of(), Mine.free(), upgrades,
            nika ? GearClientState.freePoints : -1);
    }

    /** Everything open (op mode). */
    private static java.util.Set<String> all(List<FruitView.Card> cards) {
        java.util.Set<String> out = new java.util.HashSet<>();
        for (FruitView.Card card : cards) {
            out.add(card.offer().id());
        }
        return out;
    }

    /** The key each of the Nika fruit's moves is on (client/gear/NikaKeys), as bound in Controls. */
    static String nikaKey(String id) {
        return switch (id) {
            case "nika_pistol" -> AbilityHud.name(HakiKeys.SLOT_6) + " hold";
            case "nika_rocket" -> AbilityHud.name(HakiKeys.MODE);
            case "nika_gatling" -> AbilityHud.name(HakiKeys.SLOT_7) + " hold";
            case "nika_swing", "nika_world" -> AbilityHud.name(HakiKeys.STAR_GUN) + " hold";
            case "nika_ball" -> AbilityHud.name(HakiKeys.MODE) + " hold";
            case "nika_dawn" -> AbilityHud.name(HakiKeys.SLOT_7);
            case "nika_giant" -> AbilityHud.name(HakiKeys.SLOT_8);
            case "nika_bolt" -> AbilityHud.name(HakiKeys.STAR_GUN);
            case "nika_star" -> AbilityHud.name(PieceKeys.FRUIT_N);
            case "nika_bajrang" -> AbilityHud.name(PieceKeys.FRUIT_M);
            default -> "On death";
        };
    }

    /** A quick slot's key as a short cap ("G", "Ctrl+B"). */
    static String slotKey(int slot) {
        KeyMapping[] keys = BindsClient.keys();
        return slot < keys.length ? AbilityHud.name(keys[slot]) : BindsClient.shortKey(BindsClient.keyName(slot));
    }

    /** The key a quick ability sits on, or "-". */
    static String keyOf(int ability) {
        int slot = BindsClient.slotOf(ability);
        return slot < 0 ? "-" : slotKey(slot);
    }

    /** The fruit move keys this mod adds (client/PieceKeys FRUIT_N, FRUIT_M), named as bound in Controls. */
    static final String[][] OWN_KEYS = {{"[N]"}, {"[M]"}};

    /**
     * The key a kit fruit's move is on now: its quick slot's key (the move's ability is its default slot, {@code FruitMove.slot}, as the
     * original's FruitHud.onKey reads it), "-" if that ability is on no slot, or its own key ("LMB hold") if it has no slot.
     */
    static String moveKey(com.hexhaki.fruit.FruitMove move) {
        int slot = move.slot();
        if (slot >= 0) {
            return keyOf(slot);
        }
        // "[N]" and "[M]" are this mod's own keys (client/FruitKeyN); the original's labels read its old letters M and N as its
        // Convergence key (H) and slot 8 (V)
        String key = move.key() == null ? "" : move.key();
        for (String[] own : OWN_KEYS) {
            if (key.startsWith(own[0])) {
                String name = AbilityHud.name("[N]".equals(own[0]) ? PieceKeys.FRUIT_N : PieceKeys.FRUIT_M);
                String rest = key.substring(own[0].length()).trim();
                return rest.isEmpty() ? name : name + " " + rest;
            }
        }
        return "passive".equals(move.key()) ? "-" : live(move.key()).replace("[", "").replace("]", "");
    }

    /** The Conqueror's (and Armament's) four quick powers, as the original Ability Book numbers them (100 + n). */
    static int quick(HakiTechnique t) {
        if (t == HakiTechnique.CONQ_AWAKENING) {
            return Binds.HAKI_BASE;
        } else if (t == HakiTechnique.CONQ_DOMINION) {
            return Binds.HAKI_BASE + 1;
        } else if (t == HakiTechnique.CONQ_SOVEREIGN) {
            return Binds.HAKI_BASE + 2;
        } else if (t == HakiTechnique.ARM_GALAXY_WAVE) {
            return Binds.HAKI_BASE + 3;
        }
        return -1;
    }

    static String abilityName(int ability, Fruit kit) {
        if (com.hexhaki.piece.haki.QuickSlots.gone(ability)) {
            return ""; // (powers no longer in the mod)
        }
        if (Binds.isHaki(ability)) {
            for (HakiTechnique t : HakiTechnique.values()) {
                if (quick(t) == ability) {
                    return t.display;
                }
            }
            return AbilityHud.hakiName(ability);
        }
        if (kit != null) {
            for (FruitMove move : ClientKits.get(kit).moves()) {
                if (move.slot() == ability) {
                    return move.name();
                }
            }
        }
        return "";
    }

    /** Text with the original's key tags ("[R]", "[G]") read as the keys they are now. */
    static String live(String text) {
        if (text == null) {
            return "";
        }
        String armament = AbilityHud.name(PieceKeys.ARMAMENT);
        return BindsClient.live(text.replace("[R]", "[" + armament + "]"), false);
    }
}
