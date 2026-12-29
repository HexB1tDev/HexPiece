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
package com.hexhaki.piece.sword;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

/**
 * One of the katanas as an item: its name in its rank's colour, a tooltip with its kind, the hamon, the blade's own story and the chests it
 * is found in (treasure/TreasureBlades). How rare it is stands on the one tag beside its name (client/RankTooltip) and nowhere else. One to a
 * slot.
 * <p>
 * Deliberately a plain {@link Item}, not a vanilla sword: the original's Haki Blade Cut fires for any vanilla sword swung with Armament
 * on, and a katana does nothing on its own until combat mode is on. A Swordsman in combat mode fights with it ({@code SwordServer});
 * anyone else only carries it at the hip. It is drawn by its own renderer everywhere (client/sword/KatanaItemRenderer): the whole mesh
 * on the ground and in item frames, the inventory icon in the inventory, and nothing in the hand (the player's own sword layer draws it,
 * sheathed at the hip or drawn in the hand, so it is never seen twice).
 */
public class KatanaItem extends Item {
    /** The words a line of the tooltip's description holds. */
    static final int WRAP = 38;
    private final Katana katana;

    public KatanaItem(Katana katana) {
        this(katana, new Item.Properties().m_41487_(1).m_41497_(rarity(katana.rank())));
    }

    protected KatanaItem(Katana katana, Item.Properties properties) {
        super(properties);
        this.katana = katana;
    }

    public Katana katana() {
        return this.katana;
    }

    /** The katana a stack holds, or null if it is not one. */
    public static Katana of(ItemStack stack) {
        return stack != null && !stack.m_41619_() && stack.m_41720_() instanceof KatanaItem item ? item.blade(stack) : null;
    }

    /** 5.3.2: the blade {@code stack} is now (every katana always its own; Napoleon only while his blade is out: sword/NapoleonItem). */
    protected Katana blade(ItemStack stack) {
        return this.katana;
    }

    static Rarity rarity(int rank) {
        return switch (rank) {
            case 0 -> Rarity.COMMON;
            case 1 -> Rarity.UNCOMMON;
            case 2 -> Rarity.RARE;
            default -> Rarity.EPIC;
        };
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(BladeGlint.of(this.katana) ? Component.m_237113_(this.katana.kindLine()).m_130938_(style -> style.m_178520_(0xE0B860))
            : Component.m_237113_(this.katana.kindLine()).m_130940_(ChatFormatting.GRAY));
        for (String line : wrap(this.katana.description(), WRAP)) {
            lines.add(Component.m_237113_(line).m_130944_(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
        // 2.4.5: every blade's own reach (range by sword), past a plain katana's cut
        lines.add(Component.m_237113_(String.format(java.util.Locale.ROOT, "Edge x%.2f  ·  Reach %+.1f", this.katana.edge(), this.katana.reach()))
            .m_130940_(ChatFormatting.GRAY));
        NamedEdge named = NamedEdge.of(this.katana);
        if (named != null) {
            lines.add(Component.m_237113_("Right click sets free: " + named.label).m_130938_(style -> style.m_178520_(0xE0B860)));
        }
        if (this.katana.patrol()) {
            lines.add(Component.m_237113_(this.katana.patrolMace() ? "Worn on the back" : "Worn at the hip").m_130940_(ChatFormatting.GRAY));
        } else if (this.katana.legend()) {
            lines.add(Component.m_237113_(this.katana.carry() == Katana.Carry.BACK ? "Worn on the back; drawn in every fight"
                : "Drawn in every fight").m_130938_(style -> style.m_178520_(0xE0B860)));
        }
        String found = com.hexhaki.piece.treasure.TreasureBlades.where(this.katana);
        if (found != null) {
            lines.add(Component.m_237113_(found).m_130940_(ChatFormatting.DARK_GRAY));
        }
        lines.add(Component.m_237113_("Swordsman: drawn in combat mode (R)").m_130938_(style -> style.m_178520_(0x8FB3D9)));
    }

    /** {@code text} broken into lines of at most {@code width} characters, at spaces. */
    public static List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > width) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) {
                line.append(' ');
            }
            line.append(word);
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    /** Its renderer, on a client only (Forge calls this from the constructor there). */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.sword.KatanaItemRenderer.register(consumer));
    }
}
