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
package com.hexhaki.piece.ancient;

import com.hexhaki.piece.chat.Chat;
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.treasure.FoundItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** An ancient cannon (ancient/AncientGun) in the hand: used on a gun of a ship it is set into it (server/AncientServer). It is found, never made. */
public final class AncientCannonItem extends FoundItem {
    public final AncientGun gun;

    public AncientCannonItem(AncientGun gun) {
        super(null); // (it has no rank: the plate of its age is all that stands by its name)
        this.gun = gun;
    }

    @Override
    protected String kind() {
        return "Ancient Cannon";
    }

    @Override
    protected String label() {
        return this.gun.titled();
    }

    /** The plate of its age before its name, the three names in one colour. */
    @Override
    public Component m_7626_(ItemStack stack) {
        return Chat.of(RankTag.ANCIENT + " ").m_7220_(Component.m_237115_(this.m_5671_(stack)).m_130938_(style -> style.m_178520_(AncientGun.NAME)));
    }

    @Override
    protected List<String> says() {
        return lines(this.gun);
    }

    /** What is read under its name. */
    static List<String> lines(AncientGun gun) {
        String what = switch (gun) {
            case PLUTON -> "\u00a77A beam that follows the gun and burns through all in its way";
            case GAON -> "\u00a77A short, wide wave of crushing gravity that throws whole ships back";
            case FROST -> "\u00a77A beam of cold that holds a ship where she lies for \u00a7f" + gun.freeze / 20 + "\u00a77 seconds";
        };
        return List.of(what, "\u00a77Reaches \u00a7f" + (int) gun.reach + "\u00a77 blocks, ready again after \u00a7f" + Math.round(gun.recharge / 20.0) + "\u00a77 seconds",
            "\u00a78Use it on a gun of your ship to set it in; it needs no cannonballs.", "\u00a78Sneak and use the gun with empty hands to take it off.",
            "\u00a78Nobody alive can make one.");
    }

    /** One taken off a ship again: nobody is told of it twice. */
    public static ItemStack back(Item item) {
        return told(new ItemStack(item, 1));
    }
}
