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

import com.hexhaki.piece.ironfist.IronMove;
import com.hexhaki.piece.ui.LogbookView.Entry;
import com.hexhaki.piece.ui.LogbookView.Section;
import java.util.ArrayList;
import java.util.List;

/**
 * The Captain's Log's Abilities page, its second part (pure, tested): every power that is not the fruit's, under the fruit's own
 * sections (6.7.2). A blade's draw and cuts, its charged cut or iai and its quick draw, open to whoever holds one; WiFi Haki with a blade
 * once the Conqueror's Haki is open; Galaxy Impact once its quest chain is done (quest/QuestBook GALAXY_IMPACT). Each line names the key
 * as it is pressed: with a kit fruit holding Z to M, the second page's keys with the modifier held ("Alt+M").
 */
public final class AbilitiesPage {
    /** The section's red, the Abilities' own (the HUD board's). */
    public static final int RED = AbilityPanel.STYLE_RED;

    /** The keys as bound: the attack and use buttons, N and M, and the modifier ("" when no kit fruit holds the keys). */
    public record Keys(String attack, String use, String n, String m, String modifier) {
        String page(String key) {
            return this.modifier.isEmpty() ? key : this.modifier + "+" + key;
        }
    }

    private AbilitiesPage() {
    }

    /** The section for a player with ({@code fruit}) or without a Devil Fruit, the Conqueror's Haki open or not, Galaxy Impact earned or not. */
    public static Section section(Keys keys, boolean fruit, boolean conqueror, boolean galaxy) {
        List<Entry> entries = new ArrayList<>();
        entries.add(Entry.of("Blade: draw and cuts", keys.attack(), "a blade in the main hand",
            "Any katana, saber, Yoru or mace in the main hand: the first press draws it from its sheath, slowly, and every press after is"
                + " the next cut of its string.", true, ""));
        entries.add(Entry.of("Blade: charged cut or iai", keys.use() + " hold", "a blade in the main hand, let go to strike",
            "Held, a blade gathers a charged cut; a katana or a saber answers with an iai instead, drawn and sheathed in one stroke. With"
                + " Armament on the cut becomes a Haki slash.", true, ""));
        entries.add(Entry.of("Blade: quick draw", "Ctrl+" + keys.attack(), "a blade with a sheath",
            "The draw and a cut in one movement, straight out of the sheath.", true, ""));
        entries.add(Entry.of("WiFi Haki", keys.page(keys.n()) + " hold", "a blade in the main hand",
            "Held, the blade eases a little out of its sheath and the Conqueror's lightning bursts from the gap at whatever stands ahead;"
                + " let go, the blade slides home.", conqueror, "Needs the Conqueror's Haki (P, Quests)"));
        entries.add(Entry.of("Galaxy Impact", keys.page(keys.m()), "then its ten keys, one after another",
            IronMove.IMPACT.description() + " Ryou and the Conqueror's Haki must both be raised as it is thrown.", galaxy,
            "Its quest: level 200, after Ryou (P, Quests)"));
        int open = 0;
        for (Entry e : entries) {
            open += e.open() ? 1 : 0;
        }
        String reach;
        if (!keys.modifier().isEmpty()) {
            reach = "The fruit holds Z to M; hold " + keys.modifier() + " and these keys reach the powers below instead.";
        } else if (fruit) {
            reach = "In Devil Fruit mode (a tap of R) the fruit holds the keys; out of it these powers are on them.";
        } else {
            reach = "No Devil Fruit yet: these powers are on the move keys themselves. A fruit, once eaten, takes Z to M and these move"
                + " to the keys' second page.";
        }
        return new Section("Abilities", open + " of " + entries.size() + " open", RED, open / (float) entries.size(), List.of(
            "Every power that is not the fruit's, in one list.", reach,
            "A blade is used by whoever holds it; the fists are the game's own."), entries);
    }
}
