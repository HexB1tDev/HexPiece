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
import com.hexhaki.client.HakiKeyLabels;
import com.hexhaki.client.HakiKeys;
import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.data.HakiTechnique;
import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.devilfruit.data.GearMastery;
import com.hexhaki.devilfruit.data.GearUpgrade;
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.LogbookView.Entry;
import com.hexhaki.piece.ui.LogbookView.Section;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * 2.2.4: what the one menu ({@link LogbookScreen}, {@link LogbookView}) shows, read from the original's client state the way its
 * Ability Book and Gear mastery screens read it: the quick slots ({@code BindsClient}), a kit fruit's moves ({@code ClientKits}), the Nika
 * fruit's techniques and upgrades ({@code GearClientState}). 5.7.2: the Style & Haki page's Haki sections went with that page (5.7.0).
 */
final class LogbookData {
    static final String NIKA = "Hito Hito no Mi, Model Nika";

    private LogbookData() {
    }

    static LogbookView.Data build() {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        PieceProfile profile = PieceClient.self();
        String fruit = "";
        int fruitMastery = 0;
        Fruit kit = FruitClient.fruit();
        boolean kitFruit = FruitClient.owned() && kit != null && kit != Fruit.NONE;
        if (kitFruit) {
            fruit = kit.display;
            fruitMastery = FruitClient.mastery();
        } else if (GearClientState.hasFruit) {
            fruit = NIKA;
            fruitMastery = GearClientState.mastery;
        }
        List<Section> fruitPage = new ArrayList<>();
        int points = -1;
        if (kitFruit) {
            fruitPage.add(kit(kit, fruitMastery));
        } else if (GearClientState.hasFruit) {
            fruitPage.add(nika());
            fruitPage.add(upgrades());
            points = GearClientState.freePoints;
        }
        // 6.7.2: the Abilities page, the fruit's moves first, then every other power (ui/AbilitiesPage)
        com.hexhaki.piece.sword.Katana held = minecraft.f_91074_ == null ? null : com.hexhaki.piece.sword.KatanaItem.of(minecraft.f_91074_.m_21205_());
        fruitPage.add(com.hexhaki.piece.ui.AbilitiesPage.section(new com.hexhaki.piece.ui.AbilitiesPage.Keys(
            AbilityHud.name(minecraft.f_91066_.f_92096_), AbilityHud.name(minecraft.f_91066_.f_92095_), AbilityHud.name(PieceKeys.FRUIT_N),
            AbilityHud.name(PieceKeys.FRUIT_M), kitFruit ? AbilityHud.name(PieceKeys.SECONDARY) : ""), kitFruit || GearClientState.hasFruit,
            com.hexhaki.client.HakiClientState.conqueror > 0, com.hexhaki.piece.client.ironfist.GalaxyFx.open(), held,
            held == null ? -1 : held == com.hexhaki.piece.sword.Katana.NAPOLEON ? com.hexhaki.piece.sword.BladeMastery.MAX
                : com.hexhaki.piece.sword.BladeMastery.level(held, com.hexhaki.piece.sword.BladeMastery.xp(held))));
        // 6.7.4: each blade's own mastery and character
        List<com.hexhaki.piece.ui.AbilitiesPage.Blade> learnt = new java.util.ArrayList<>();
        for (com.hexhaki.piece.sword.Katana k : com.hexhaki.piece.sword.Katana.values()) {
            learnt.add(new com.hexhaki.piece.ui.AbilitiesPage.Blade(k, com.hexhaki.piece.sword.BladeMastery.xp(k)));
        }
        fruitPage.add(com.hexhaki.piece.ui.AbilitiesPage.blades(learnt, held));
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
        // 5.5.5: the crew as the server last sent it (network/S2CCrew); the side always the profile's own
        com.hexhaki.piece.ui.CrewView.Data crew = com.hexhaki.piece.ui.CrewView.latest.withSide(profile.faction().ordinal());
        double crewAge = (System.currentTimeMillis() - com.hexhaki.piece.ui.CrewView.receivedAt) / 1000.0;
        return new LogbookView.Data(name, profile, fruit, fruitPage, slotKeys, slotNames, slotAbilities, points, crew, crewAge, progress(),
            com.hexhaki.piece.ui.QuestsView.latest);
    }

    /** 5.5.7: the player's level, XP and points as the server last sent them (progress/Mine). */
    static com.hexhaki.piece.ui.MasteriesView.Progress progress() {
        int level = com.hexhaki.piece.progress.Mine.level;
        boolean top = level >= com.hexhaki.piece.progress.ProgressConfig.get().maxLevel;
        // 5.7.0: a Haki's points in chains until its quests are done (as the server last said: QuestsView.unlocked)
        com.hexhaki.piece.progress.Attribute[] all = com.hexhaki.piece.progress.Attribute.values();
        boolean[] locked = new boolean[all.length];
        for (com.hexhaki.piece.progress.Attribute a : all) {
            String power = com.hexhaki.piece.progress.ProgressRules.lock(a);
            locked[a.ordinal()] = power != null && !com.hexhaki.piece.ui.QuestsView.unlocked(power);
        }
        return new com.hexhaki.piece.ui.MasteriesView.Progress(level, com.hexhaki.piece.progress.Mine.xp,
            top ? 0L : com.hexhaki.piece.progress.ProgressRules.toNext(level), com.hexhaki.piece.progress.Mine.spent.clone(),
            com.hexhaki.piece.progress.Mine.free(), locked);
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

    /**
     * The key a kit fruit's move is on now: its quick slot's key (the move's ability is its default slot, {@code FruitMove.slot}, as the
     * original's FruitHud.onKey reads it), "-" if that ability is on no slot, or its own key ("LMB hold") if it has no slot.
     */
    /** 3.4.2: the fruit move keys this mod adds (client/PieceKeys FRUIT_N, FRUIT_M), named as bound in Controls. */
    static final String[][] OWN_KEYS = {{"[N]"}, {"[M]"}};

    static String moveKey(com.hexhaki.fruit.FruitMove move) {
        int slot = move.slot();
        if (slot >= 0) {
            return keyOf(slot);
        }
        // 3.4.2: an Awakening was shown on H, a key that never threw it. "[N]" and "[M]" are this mod's
        // own keys (client/FruitKeyN); the original's labels read its old letters M and N as its Convergence key (H) and slot 8 (V)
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
            return ""; // 3.5.9: the Haki Grip and the Galaxy Fist are gone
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

    static Section kit(Fruit fruit, int mastery) {
        List<Entry> entries = new ArrayList<>();
        // 2.7.2: the Uo Uo no Mi's log lists
        // every move, its human form's and its dragon's (the panel only the form's own)
        List<FruitMove> moves = fruit == Fruit.UO ? com.hexhaki.piece.server.UoKit.MOVES : ClientKits.get(fruit).moves();
        int points = com.hexhaki.piece.progress.Mine.points(com.hexhaki.piece.progress.Attribute.FRUIT);
        for (FruitMove move : moves) {
            // the progression design: a fruit's moves open by Fruit points (progress/FruitUnlocks), not by its mastery
            int needs = com.hexhaki.piece.progress.FruitUnlocks.needs(fruit, move);
            boolean open = points >= needs;
            int slot = move.slot();
            boolean passive = "passive".equals(move.key());
            String key = moveKey(move);
            String info = slot >= 0 ? (move.hold() ? "hold" : "tap") + " its quick slot" + (move.cooldown() != null ? ", then it recharges" : "")
                : passive ? "passive: always on" : "its own key";
            Entry entry = Entry.of(move.name(), key, info, live(move.description()), open, "Needs " + needs + " Fruit points (you have " + points + ")");
            entries.add(slot >= 0 ? entry.bindable(slot) : entry);
        }
        return new Section(fruit.display, "Mastery " + mastery, 0xFF000000 | fruit.colour, Math.min(1F, mastery / 1000F), List.of(
            "Mastery " + mastery + ". Using the fruit's moves trains it.",
            "Z to M are always the fruit's. Hold " + AbilityHud.name(PieceKeys.SECONDARY) + " for the second page of the Abilities: the"
                + " powers that are not the fruit's, such as a held blade's and Galaxy Impact.",
            "Its quick powers keep their slots whatever your hands hold; the fists and any sword or gun are used as in the game."), entries);
    }

    static Section nika() {
        // 3.2.3: every move on its key (client/gear/NikaKeys), the Haki versions named, the stretch moves untransformed too
        Minecraft minecraft = Minecraft.m_91087_();
        Object[][] rows = {
            {GearAbility.GEAR_FIVE, AbilityHud.name(HakiKeys.SLOT_6)},
            {GearAbility.PISTOL, AbilityHud.name(minecraft.f_91066_.f_92096_) + " (Dawn Pistol with Haki in Gear 5)"},
            {GearAbility.ROCKET, AbilityHud.name(HakiKeys.MODE) + " hold"},
            {GearAbility.STAR_GUN, AbilityHud.name(HakiKeys.MODE) + " with Haki in Gear 5"},
            {GearAbility.WHIP, AbilityHud.name(HakiKeys.SLOT_7) + " hold, Gear 5 only: Goof Ball (Dawn Whip with Haki)"},
            {GearAbility.GATLING, AbilityHud.name(HakiKeys.SLOT_8) + " hold"},
            {GearAbility.GIANT, AbilityHud.name(HakiKeys.STAR_GUN) + " hold, Gear 5 only (Bajrang Gun with Haki)"},
            {GearAbility.COIL, AbilityHud.name(com.hexhaki.piece.client.PieceKeys.FRUIT_N) + " hold (the lightning lance with Haki in Gear 5)"},
            {GearAbility.RUBBER_WORLD, AbilityHud.name(com.hexhaki.piece.client.PieceKeys.FRUIT_M) + " hold"}};
        List<Entry> entries = new ArrayList<>();
        for (Object[] row : rows) {
            GearAbility ability = (GearAbility) row[0];
            boolean open = GearClientState.unlocked(ability);
            boolean five = gearFiveOnly(ability);
            String lock = five ? "Needs Gear 5 and fruit mastery " + ability.mastery : "Needs fruit mastery " + ability.mastery;
            String info = five ? "in Gear 5" : "in Devil Fruit mode, transformed or not";
            // the original's text names Giant's old key ([G]); B is its key now (the label rewriter shows it as bound)
            String text = ability == GearAbility.GIANT ? ability.description.replace("[G]", "[B]") : ability.description;
            entries.add(Entry.of(ability.display, (String) row[1], info, HakiKeyLabels.live(text), open, lock));
        }
        long into = GearMastery.intoLevel(GearClientState.xp);
        long cost = Math.max(1, GearMastery.nextLevelCost(GearClientState.xp));
        return new Section(NIKA, "Mastery " + GearClientState.mastery, AbilityHud.NIKA_WHITE, Math.min(1F, into / (float) cost), List.of(
            "Mastery " + GearClientState.mastery + "/" + GearMastery.MAX_LEVEL + ", " + into + "/" + cost + " XP to the next level.",
            "A tap of R turns Devil Fruit mode on and off; in Devil Fruit mode the fruit has the keys: Z for Gear 5, X C V B N M its moves.",
            AbilityHud.name(PieceKeys.ARMAMENT) + " is Armament (held: Ryou): with either on in Gear 5 the moves become their Haki versions. Levels earn"
                + " points for the upgrades below.",
            "In Gear 5 every jump bounces about five blocks high off ground that turns to rubber under you, and lands without fall damage."),
            entries);
    }

    /** 3.2.3: every stretch move is thrown untransformed too; these are the Nika moves only Gear 5 has (server/NikaRules). */
    static boolean gearFiveOnly(GearAbility ability) {
        return ability == GearAbility.STAR_GUN || ability == GearAbility.RUBBER_WORLD;
    }

    static Section upgrades() {
        List<Entry> entries = new ArrayList<>();
        for (GearUpgrade upgrade : GearUpgrade.values()) {
            int rank = GearClientState.rank(upgrade);
            entries.add(Entry.upgrade(upgrade.display, upgrade.description, upgrade.ordinal(), rank, upgrade.maxRank,
                rank >= upgrade.maxRank ? 0 : upgrade.costFor(rank)));
        }
        int total = Math.max(1, GearClientState.totalPoints);
        int free = GearClientState.freePoints;
        return new Section("Upgrades", free + (free == 1 ? " point free" : " points free"), 0xFFE8C26A, free / (float) total, List.of(
            free + " of " + GearClientState.totalPoints + " points free.", "Pick an upgrade and buy its next rank; Respec gives every point back."),
            entries);
    }
}
