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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.sword.BladeMastery;
import com.hexhaki.piece.sword.BladeTrait;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.ui.LogbookView.Entry;
import com.hexhaki.piece.ui.LogbookView.Section;
import java.util.ArrayList;
import java.util.List;

/**
 * The Captain's Log's Abilities page, its second part (pure, tested): every power that is not the fruit's, under the fruit's own
 * sections (6.7.2). A blade's draw and cuts, its charged cut or iai and its quick draw, open to whoever holds one; WiFi Haki with a blade
 * once the Conqueror's Haki is open; Kingbreaker once its quest chain is done (quest/QuestBook KINGBREAKER). Each line names the key
 * as it is pressed: with a fruit holding Z to M, the second page's keys with the modifier held ("Alt+M"). 6.7.4: the Blades section
 * after it ({@link #blades}): each blade's own mastery and character (sword/BladeMastery, sword/BladeTrait).
 */
public final class AbilitiesPage {
    /** The section's red, the Abilities' own (the HUD board's). */
    public static final int RED = AbilityPanel.STYLE_RED;

    /** The keys as bound: the attack and use buttons, N and M, and the modifier ("" when no fruit holds the keys). */
    public record Keys(String attack, String use, String n, String m, String modifier) {
        String page(String key) {
            return this.modifier.isEmpty() ? key : this.modifier + "+" + key;
        }
    }

    private AbilitiesPage() {
    }

    /** A blade the player has learnt: its experience with it. */
    public record Blade(Katana katana, int xp) {
    }

    /** The blades' section's colour, the steel's. */
    public static final int STEEL = 0xFF7FB4DC;

    /** The section for a player with a Devil Fruit (a modifier among the {@code keys}) or without, the Conqueror's Haki open or not, Kingbreaker earned or not. */
    public static Section section(Keys keys, boolean conqueror, boolean king) {
        return section(keys, conqueror, king, null, -1);
    }

    /**
     * The same, with the blade in the main hand ({@code held}, null for none) at its own mastery {@code level} (6.7.4: the flying slash and
     * WiFi Haki open with it; -1 unknown, read as open).
     */
    public static Section section(Keys keys, boolean conqueror, boolean king, Katana held, int level) {
        boolean katana = held == null || BladeMastery.wifi(held);
        boolean wifiBlade = katana && (held == null || level < 0 || BladeMastery.open(held, level, BladeMastery.WIFI));
        List<Entry> entries = new ArrayList<>();
        entries.add(Entry.of("Blade: draw and cuts", keys.attack(), "a blade in the main hand",
            "Any katana, saber, Yoru or mace in the main hand: the first press draws it from its sheath, slowly, and every press after is"
                + " the next cut of its string. A katana or a saber at rest for ten seconds is sheathed again.", true, ""));
        entries.add(Entry.of("Blade: iai, flurry or charged cut", keys.use() + " hold", "a blade in the main hand, let go to strike",
            "A katana answers with an iai, a dash and one stroke that lands as it is sheathed; a saber with a flurry of small fast slashes for"
                + " as long as it is held; Yoru and the heavy weapons gather a charged cut. With Armament on, once the blade's own mastery reaches " + BladeMastery.SLASH + ", the cut becomes a flying slash.", true, ""));
        entries.add(Entry.of("Blade: quick draw", "Ctrl+" + keys.attack(), "a blade with a sheath",
            "The draw and a cut in one movement, straight out of the sheath.", true, ""));
        entries.add(Entry.of("WiFi Haki", keys.page(keys.n()) + " hold", "a katana in the main hand",
            "Held, the katana eases a little out of its sheath and the Conqueror's lightning bursts from the gap and holds whoever stands ahead"
                + " where they are: they cannot move, strike or use a power, and are not hurt. It drains Energy all the while; let go, the blade slides home. A katana's power alone, each opening it at its own mastery " + BladeMastery.WIFI + ".", conqueror && wifiBlade,
            !conqueror || held == null ? "Needs the Conqueror's Haki (its training: a town's quest board)"
                : !katana ? "Needs a katana in the main hand" : "Needs " + held.display() + " at mastery " + BladeMastery.WIFI));
        entries.add(Entry.of("Kingbreaker", keys.page(keys.m()) + ", or hold", "an empty hand, let go to strike",
            "One punch whose force goes on through the air ahead of the fist and breaks the floor under it. Tapped it is quick; held it hits far"
                + " harder, reaches further and opens wider. Armament on the fist makes either stronger and larger, Ryou more still. Thrown at"
                + " somebody who throws theirs back, the two fists meet and one of them gives.", king,
            "Its training: a town's quest board, level 200, after Ryou"));
        int open = 0;
        for (Entry e : entries) {
            open += e.open() ? 1 : 0;
        }
        String reach;
        if (!keys.modifier().isEmpty()) {
            reach = "Hold " + keys.modifier() + " for these keys: the fruit has them without it.";
        } else {
            reach = "On the move keys, until a Devil Fruit takes them.";
        }
        return new Section("Abilities", open + " of " + entries.size() + " open", RED, open / (float) entries.size(), List.of(
            reach), entries);
    }

    /**
     * 6.7.4: the Blades section: every blade the player has learnt (the one in the main hand first, then the most learnt), each its own
     * mastery, its rank, its character and what its next levels open.
     */
    public static Section blades(List<Blade> learnt, Katana held) {
        List<Blade> list = new ArrayList<>();
        for (Blade b : learnt) {
            if (b.katana() != null && (b.xp() > 0 || b.katana() == held)) {
                list.add(b);
            }
        }
        if (held != null && list.stream().noneMatch(b -> b.katana() == held)) {
            list.add(new Blade(held, 0));
        }
        list.sort((a, b) -> a.katana() == held ? -1 : b.katana() == held ? 1 : Integer.compare(b.xp(), a.xp()));
        List<Entry> entries = new ArrayList<>();
        for (Blade b : list) {
            entries.add(entry(b));
        }
        String status;
        float progress;
        if (list.isEmpty()) {
            status = "None yet";
            progress = 0.0F;
            entries.add(Entry.of("No blade yet", "-", "", "A blade is learnt by fighting with it: pick one up and cut with it.", false,
                "Fight with a blade to learn it"));
        } else {
            Blade first = list.get(0);
            int level = BladeMastery.level(first.katana(), first.xp());
            status = first.katana().display() + " " + level + "/" + BladeMastery.MAX;
            progress = level >= BladeMastery.MAX ? 1.0F : (level + BladeMastery.progress(first.katana(), first.xp())) / BladeMastery.MAX;
        }
        return new Section("Blades", status, STEEL, progress, List.of(
            "Every blade is learnt on its own: each cut landed with it, and each foe it fells, adds to its mastery, kept for good.",
            "Mastery " + BladeMastery.SLASH + " opens its flying slash (a Kanabo's Thunder Bagua), " + BladeMastery.TRAIT
                + " wakes its own character, " + BladeMastery.WIFI + " opens a katana's WiFi Haki and " + BladeMastery.MAX
                + " brings its character to full strength. Every level cuts " + Math.round(BladeMastery.PER_LEVEL * 100) + "% harder.",
            "A finer blade asks more of its wielder before it answers."), entries);
    }

    /** One blade's line: its mastery as the key, its rank and character, and the whole of it when picked. */
    static Entry entry(Blade b) {
        Katana k = b.katana();
        BladeTrait trait = BladeTrait.of(k);
        int level = BladeMastery.level(k, b.xp());
        boolean awake = BladeMastery.open(k, level, BladeMastery.TRAIT);
        StringBuilder d = new StringBuilder();
        if (level >= BladeMastery.MAX) {
            d.append(BladeMastery.rank(level)).append(": mastered.");
        } else {
            d.append(BladeMastery.rank(level)).append(": ").append(b.xp() - BladeMastery.need(k, level)).append(" of ")
                .append(BladeMastery.need(k, level + 1) - BladeMastery.need(k, level)).append(" to mastery ").append(level + 1).append('.');
        }
        boolean plain = trait == BladeTrait.PLAIN; // (a crew's blade: nothing in it ever wakes)
        d.append(plain ? " " : " Its character, " + trait.label + ": ").append(trait.text);
        com.hexhaki.piece.sword.NamedEdge named = com.hexhaki.piece.sword.NamedEdge.of(k);
        if (named != null) {
            d.append(" Its right click sets free ").append(named.label).append(": ").append(named.text);
        }
        if (k == Katana.NAPOLEON) {
            d.append(" The Soru fruit's own blade: every power open from the start.");
        } else {
            int next = BladeMastery.nextGate(k, level);
            if (next <= BladeMastery.MAX) {
                d.append(" Next, at mastery ").append(next).append(": ").append(BladeMastery.opens(k, next)).append('.');
            }
        }
        d.append(" Its cuts ").append(Math.round((BladeMastery.damage(level) - 1.0F) * 100)).append("% harder.");
        String key = level >= BladeMastery.MAX ? "MAX" : level + "/" + BladeMastery.MAX;
        String info = BladeMastery.rank(level) + "  ·  " + trait.label + (awake || plain ? "" : " (wakes at " + BladeMastery.TRAIT + ")");
        return Entry.of(k.display(), key, info, d.toString(), true, "");
    }
}
