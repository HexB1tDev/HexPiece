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
            com.hexhaki.piece.progress.Mine.free(), locked, com.hexhaki.piece.progress.Mine.focus);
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
        // every move on its key (client/gear/NikaKeys): the base form's (server/GomuMoves), then Gear 5's
        String z = AbilityHud.name(HakiKeys.SLOT_6);
        String x = AbilityHud.name(HakiKeys.MODE);
        String c = AbilityHud.name(HakiKeys.SLOT_7);
        String v = AbilityHud.name(HakiKeys.SLOT_8);
        String b = AbilityHud.name(HakiKeys.STAR_GUN);
        Object[][] rows = {
            {GearAbility.PISTOL, "Jet Pistol", z + " hold", false, "The arm is pressed into the shoulder while the key is held and thrown wherever"
                + " the user looks as it is let go: 10 blocks at a tap, 50 fully held. The user stands still until the arm is back. With Haki the"
                + " hand is coated black and knocks whoever it strikes off their feet."},
            {GearAbility.ROCKET, "Rocket", x, false, "Both hands shoot out and hold on to the target in sight (25 blocks at most), stunning it,"
                + " and the arms pull the user in at full speed to send it flying. With Haki both hands are coated and the target is thrown"
                + " further, knocked off its feet."},
            {GearAbility.GATLING, "Gatling", c + " hold", false, "A storm of rubber punches wherever the user looks, up to 10 blocks away, for as long as"
                + " the key is held. With Haki both hands are coated and strike harder."},
            {GearAbility.PISTOL, "Swing", b + " hold", false, "The hand takes hold of the block in sight, up to 48 blocks away, and the arm carries"
                + " the user like a rope: the movement keys swing, jump draws the arm in, letting go flings on. A tap pulls straight to the grip."},
            {GearAbility.GEAR_FIVE, "Gear 5", "On death", false, "Instead of dying the body falls, stirs like rubber and stands up again in pure white rubber, with"
                + " moves of its own on the same keys. " + z + " ends it, and the fruit rests for five minutes. Once rested, the next death brings Gear 5"
                + " again. A death in Gear 5, during the rest or in water is final, and the one after it awakens the fruit."},
            {GearAbility.WHIP, "Goof Ball", x + " hold", true, "Curled into a rubber ball and bounced about for as long as the key is held."
                + " With Haki the hands are coated black."},
            {GearAbility.WHIP, "Dawn Whip", c, true, "A leg stretched and whipped round in a full circle, spinning out of control into the ground"
                + " before the rubber throws the user back out. With Haki the leg is coated black."},
            {GearAbility.GIANT, GearAbility.GIANT.display, v, true, "The whole body inflates and stays that way until the key is pressed again:"
                + " longer reach, far heavier hits, much slower steps, and no other move. The right click snatches up what stands near and hurls it."},
            {GearAbility.RUBBER_WORLD, GearAbility.RUBBER_WORLD.display, b + " hold", true, "The ground near turns to rubber, wider the longer the"
                + " key is held: from a small pad to a whole arena. Nothing is placed or broken, and it ends on its own."},
            {GearAbility.RUBBER_WORLD, "Lightning Sling", b + " at the sky", true, "In a thunderstorm, with the view turned straight up, the same key"
                + " calls lightning down close by and freezes it like rubber, for twenty seconds. A right click on it leaps up, grabs it and swings"
                + " round it faster and faster; a left click then lets go toward the view, and the blast there is as strong as the swing was fast."
                + " Anyone else who touches it is struck."},
            {GearAbility.STAR_GUN, GearAbility.STAR_GUN.display, AbilityHud.name(PieceKeys.FRUIT_N), true, "The arm is drawn all the way back and"
                + " thrown at one target up to fifty blocks away: it folds round the hand, deeper and deeper, until the hand goes through and sends it"
                + " flying, knocked off its feet. With Haki the hand is coated black and shines."},
            {GearAbility.GIANT, "Bajrang Gun", AbilityHud.name(PieceKeys.FRUIT_M), true, "The fist raised over the world, swollen with every drum"
                + " hit in time, then brought down on it all."}};
        List<Entry> entries = new ArrayList<>();
        for (Object[] row : rows) {
            GearAbility ability = (GearAbility) row[0];
            boolean five = (Boolean) row[3];
            entries.add(Entry.of((String) row[1], (String) row[2], five ? "in Gear 5" : "in the base form", (String) row[4],
                ability == GearAbility.GEAR_FIVE || GearClientState.unlocked(ability), "Needs " + (five ? "Gear 5 and " : "") + "fruit mastery " + ability.mastery));
        }
        long into = GearMastery.intoLevel(GearClientState.xp);
        long cost = Math.max(1, GearMastery.nextLevelCost(GearClientState.xp));
        return new Section(NIKA, "Mastery " + GearClientState.mastery, AbilityHud.NIKA_WHITE, Math.min(1F, into / (float) cost), List.of(
            "Mastery " + GearClientState.mastery + "/" + GearMastery.MAX_LEVEL + ", " + into + "/" + cost + " XP to the next level.",
            "Rubber in every form: bullets bounce back at whoever fired them.",
            "A tap of R turns Devil Fruit mode on and off; in it the fruit has the keys. The left and the right click stay the game's own.",
            AbilityHud.name(PieceKeys.ARMAMENT) + " is Armament (held: Ryou): with either on the hands are coated black and strike harder. Levels earn"
                + " points for the upgrades below.",
            "In Gear 5 every jump goes about five blocks high and no fall ever hurts: a fall of more than five blocks ripples the ground"
                + " like rubber. Swords, their styles and Galaxy Impact rest until it ends."),
            entries);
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
