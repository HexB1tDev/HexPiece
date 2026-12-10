package com.hexhaki.piece.quest;

import com.hexhaki.piece.quest.QuestDef.Category;
import com.hexhaki.piece.quest.QuestDef.Kind;
import com.hexhaki.piece.quest.QuestDef.Objective;
import com.hexhaki.piece.quest.QuestDef.Reward;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The owner's Progression list, phase 2: every quest (pure). The long-term ones are the owner's list's (section 6: "Combat &amp;
 * Reputation", "Naval Progression", "Exploration &amp; Professions", "Relationships &amp; Family"), each paid once, ever (the owner:
 * "Major relationship and family milestones should only reward the player once, preventing exploitation through repeatedly dating,
 * divorcing or remarrying civilians"); later phases add the daily, progression, faction and event quests. Rewards grow with the effort
 * (the owner: "Difficulty and time investment should determine reward quality"); never a skill point.
 */
public final class QuestBook {
    private static final Map<String, QuestDef> ALL = new LinkedHashMap<>();

    static {
        // ------------------------------------------------------------------------------------------------- Combat & Reputation
        lt("lt_beasts_all", "Scourge of the Deep", "Beat every kind of sea beast there is.", Category.COMBAT,
            List.of(Objective.distinct(Deed.KILL, "beast:", 4, "Sea beast kinds beaten")), Reward.of(6000, 30).titled("Scourge of the Deep"));
        lt("lt_foes_100", "A Hundred Foes", "Beat a hundred pirates or Marines of the other side.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "npc:", 100, "Enemy fighters beaten")), Reward.of(2500, 10));
        lt("lt_foes_1000", "A Thousand Foes", "Beat a thousand of them.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "npc:", 1000, "Enemy fighters beaten")), Reward.of(25000, 64).titled("Thousand Foes"));
        lt("lt_renown_10m", "A Name on the Sea", "Earn 10,000,000 in bounty or honor.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 10_000, "Thousands earned")), Reward.of(4000, 12));
        lt("lt_renown_100m", "Feared and Famous", "Earn 100,000,000 in bounty or honor.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 100_000, "Thousands earned")), Reward.of(15000, 32));
        lt("lt_renown_1b", "One Billion", "Earn 1,000,000,000 in bounty or honor.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 1_000_000, "Thousands earned")), Reward.of(60000, 64).titled("Billion"));
        lt("lt_style_master", "Master of the Style", "Bring your fighting style to its full mastery.", Category.COMBAT,
            List.of(Objective.of(Deed.MASTERED, "style:", 1, "Style mastered")), Reward.of(12000, 24).titled("Master"));
        lt("lt_haki_master", "Haki Without Equal", "Bring one kind of Haki to its full mastery.", Category.HAKI,
            List.of(Objective.of(Deed.MASTERED, "haki:", 1, "Haki mastered")), Reward.of(15000, 32));
        lt("lt_dodges_500", "Untouchable", "Dodge five hundred blows with Observation.", Category.HAKI,
            List.of(Objective.of(Deed.DODGE, 500, "Blows dodged")), Reward.of(5000, 12));
        // ------------------------------------------------------------------------------------------------- Naval Progression
        lt("lt_first_ship", "Your First Ship", "Buy a ship from a shipwright.", Category.NAVAL,
            List.of(Objective.of(Deed.SHIP_BUY, 1, "Ships bought")), Reward.of(800, 4));
        lt("lt_first_sink", "First Blood at Sea", "Sink an enemy ship.", Category.NAVAL,
            List.of(Objective.of(Deed.SINK, 1, "Ships sunk")), Reward.of(1000, 4));
        lt("lt_sink_100", "Terror of the Seas", "Sink a hundred enemy ships.", Category.NAVAL,
            List.of(Objective.of(Deed.SINK, 100, "Ships sunk")), Reward.of(30000, 64).titled("Terror of the Seas"));
        lt("lt_crates_250", "Salvager", "Reel in two hundred and fifty crates from wrecks.", Category.NAVAL,
            List.of(Objective.of(Deed.CRATE, 250, "Crates reeled in")), Reward.of(8000, 24));
        lt("lt_repair_10k", "Shipwright's Hands", "Mend 10,000 of hull.", Category.NAVAL,
            List.of(Objective.of(Deed.REPAIR, 10_000, "Hull mended")), Reward.of(6000, 16));
        lt("lt_fit_out", "Fitted Out", "Install six different fittings on your ships.", Category.NAVAL,
            List.of(Objective.distinct(Deed.SHIP_FIT, "", 6, "Fittings installed")), Reward.of(3000, 10));
        lt("lt_living_space", "Home at Sea", "Set eight different pieces of furniture aboard.", Category.NAVAL,
            List.of(Objective.distinct(Deed.FURNISH, "", 8, "Pieces set aboard")), Reward.of(2500, 8));
        // ------------------------------------------------------------------------------------------------- Exploration & Professions
        lt("lt_first_fruit", "A Fruit by the Map", "Find a Devil Fruit with a treasure map.", Category.EXPLORATION,
            List.of(Objective.of(Deed.TREASURE, "fruit", 1, "Fruits found")), Reward.of(2000, 8));
        lt("lt_fruits_3", "Fruit Hunter", "Find three Devil Fruits with treasure maps.", Category.EXPLORATION,
            List.of(Objective.of(Deed.TREASURE, "fruit", 3, "Fruits found")), Reward.of(9000, 24).titled("Fruit Hunter"));
        int[] foods = {10, 50, 100, 250, 500};
        String[] chefs = {"Galley Hand", "Line Cook", "Ship's Cook", "Head Chef", "Master of the Seas' Kitchens"};
        long[] xp = {600, 2500, 6000, 15000, 40000};
        int[] gems = {2, 6, 12, 24, 64};
        for (int i = 0; i < foods.length; i++) {
            lt("lt_foods_" + foods[i], chefs[i], "Cook " + foods[i] + " different foods.", Category.PROFESSIONS,
                List.of(Objective.of(Deed.COOK, "new:", foods[i], "Different foods cooked")),
                i == foods.length - 1 ? Reward.of(xp[i], gems[i]).titled("Master Chef") : Reward.of(xp[i], gems[i]));
        }
        lt("lt_trades_100", "Merchant", "Trade with civilians and cooks a hundred times.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.TRADE, 100, "Trades")), Reward.of(4000, 12));
        lt("lt_fish_200", "Old Salt", "Reel in two hundred catches.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.FISH, 200, "Catches")), Reward.of(3000, 8));
        // ------------------------------------------------------------------------------------------------- Relationships & Family
        lt("rf_first_friend", "First Impressions", "Befriend a civilian.", Category.RELATIONSHIPS,
            List.of(Objective.of(Deed.BEFRIEND, 1, "Friends made")), Reward.of(500, 2));
        lt("rf_ten_friends", "Making Connections", "Befriend ten different civilians.", Category.RELATIONSHIPS,
            List.of(Objective.distinct(Deed.BEFRIEND, "", 10, "Different friends")), Reward.of(3000, 8));
        lt("rf_dating", "A Special Someone", "Start courting a civilian.", Category.RELATIONSHIPS,
            List.of(Objective.of(Deed.DATE, 1, "Courted")), Reward.of(1000, 4));
        lt("rf_marry", "A Promise for Life", "Marry the one you love.", Category.FAMILY,
            List.of(Objective.of(Deed.MARRY, 1, "Married")), Reward.of(4000, 12).titled("Wed"));
        lt("rf_first_child", "A New Beginning", "Welcome your first son or daughter.", Category.FAMILY,
            List.of(Objective.of(Deed.CHILD, 1, "Children born")), Reward.of(4000, 12));
        lt("rf_three_children", "Growing Family", "Raise three children.", Category.FAMILY,
            List.of(Objective.of(Deed.CHILD, 3, "Children born")), Reward.of(9000, 24).titled("Head of the Family"));
    }

    static {
        Dailies.all().forEach(QuestBook::add); // phase 3: the daily quests (open to a player only in the rotations drawn for them)
    }

    private QuestBook() {
    }

    static void lt(String id, String title, String about, Category category, List<Objective> objectives, Reward reward) {
        add(new QuestDef(id, title, about, Kind.LONG_TERM, category, objectives, 1, "", reward));
    }

    public static void add(QuestDef q) {
        if (ALL.putIfAbsent(q.id(), q) != null) {
            throw new IllegalStateException("two quests with the id " + q.id());
        }
    }

    public static QuestDef get(String id) {
        return ALL.get(id);
    }

    public static List<QuestDef> all() {
        return Collections.unmodifiableList(new ArrayList<>(ALL.values()));
    }
}
