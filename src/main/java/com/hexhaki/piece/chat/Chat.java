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
package com.hexhaki.piece.chat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/** The mod's written text ({@link Markup}) as a component, its symbols and its plates in their own fonts. */
public final class Chat {
    private static final ResourceLocation FONT = new ResourceLocation("hexhaki", Glyph.FONT);
    private static final ResourceLocation TAGS = new ResourceLocation("hexhaki", RankTag.FONT);

    private Chat() {
    }

    public static MutableComponent of(String text) {
        MutableComponent whole = Component.m_237113_("");
        for (Markup.Run run : Markup.parse(text)) {
            Style style = Style.f_131099_;
            if (run.symbol()) {
                style = style.m_131150_(RankTag.is(run.text().charAt(0)) ? TAGS : FONT);
            }
            if (run.colour() != Markup.NONE) {
                style = style.m_178520_(run.colour());
            }
            if (run.bold()) {
                style = style.m_131136_(true);
            }
            if (run.italic()) {
                style = style.m_131155_(true);
            }
            whole.m_7220_(Component.m_237113_(run.text()).m_6270_(style));
        }
        return whole;
    }
}
