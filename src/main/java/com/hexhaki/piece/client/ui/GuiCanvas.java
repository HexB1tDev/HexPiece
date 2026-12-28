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
package com.hexhaki.piece.client.ui;

import com.hexhaki.piece.ui.UiCanvas;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** The game's GUI as a {@link UiCanvas} (ported from HexGhoul). {@code skin}: the viewing player's skin, for {@link #face}. */
public final class GuiCanvas implements UiCanvas {
    private final GuiGraphics graphics;
    private final Font font;
    private final ResourceLocation skin;

    /** 4.1.9: the skin's size (64 a player's; 128 the pirates', marines' and civilians': tools/npc_skins.py). */
    private final int skinSize;

    public GuiCanvas(GuiGraphics graphics, Font font, ResourceLocation skin) {
        this(graphics, font, skin, 64);
    }

    public GuiCanvas(GuiGraphics graphics, Font font, ResourceLocation skin, int skinSize) {
        this.graphics = graphics;
        this.font = font;
        this.skin = skin;
        this.skinSize = skinSize;
    }

    @Override
    public void fill(int x0, int y0, int x1, int y1, int argb) {
        this.graphics.m_280509_(x0, y0, x1, y1, argb);
    }

    @Override
    public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        this.graphics.m_280024_(x0, y0, x1, y1, top, bottom);
    }

    @Override
    public void text(String text, int x, int y, int argb, boolean shadow) {
        if (com.hexhaki.piece.chat.Markup.pictures(text)) {
            this.graphics.m_280614_(this.font, com.hexhaki.piece.chat.Chat.of(text), x, y, argb, shadow); // the mod's own symbols: their own font
            return;
        }
        this.graphics.m_280056_(this.font, text, x, y, argb, shadow);
    }

    @Override
    public int width(String text) {
        return com.hexhaki.piece.chat.Markup.pictures(text) ? this.font.m_92852_(com.hexhaki.piece.chat.Chat.of(text)) : this.font.m_92895_(text);
    }

    @Override
    public void face(int x, int y, int size) {
        if (this.skin != null && size > 0) {
            int k = this.skinSize / 64;
            this.graphics.m_280411_(this.skin, x, y, size, size, 8.0F * k, 8.0F * k, 8 * k, 8 * k, this.skinSize, this.skinSize);
            this.graphics.m_280411_(this.skin, x, y, size, size, 40.0F * k, 8.0F * k, 8 * k, 8 * k, this.skinSize, this.skinSize);
        }
    }

    @Override
    public void title(String title, double cx, double y, double size, double t) {
        this.graphics.m_280168_().m_85836_();
        this.graphics.m_280168_().m_252880_((float) cx, (float) y, 0.0F);
        this.graphics.m_280168_().m_85841_((float) size, (float) size, 1.0F);
        com.hexhaki.piece.client.legend.TitleTag.draw(this.font, title, this.graphics.m_280168_().m_85850_().m_252922_(), this.graphics.m_280091_(), 0.0F, 0.0F, 0.0, 1.0F, t, 1.0);
        this.graphics.m_280168_().m_85849_();
    }

    @Override
    public void shade(float[] xs, float[] ys, int[] argb) {
        // the menus' type shows one side only: the corners go round as its own fills' do
        double area = 0.0;
        for (int k = 0; k < 4; k++) {
            int next = k + 1 & 3;
            area += (double) xs[k] * ys[next] - (double) xs[next] * ys[k];
        }
        com.mojang.blaze3d.vertex.VertexConsumer out = this.graphics.m_280091_().m_6299_(net.minecraft.client.renderer.RenderType.m_285907_());
        org.joml.Matrix4f matrix = this.graphics.m_280168_().m_85850_().m_252922_();
        for (int k = 0; k < 4; k++) {
            int i = area > 0.0 ? 3 - k : k;
            int c = argb[i];
            out.m_252986_(matrix, xs[i], ys[i], 0.0F).m_85950_((c >>> 16 & 255) / 255.0F, (c >>> 8 & 255) / 255.0F, (c & 255) / 255.0F, (c >>> 24) / 255.0F).m_5752_();
        }
    }

    @Override
    public void batch(Runnable draws) {
        this.graphics.m_286007_(draws);
    }

    @Override
    public void push() {
        this.graphics.m_280168_().m_85836_();
    }

    @Override
    public void translate(float x, float y) {
        this.graphics.m_280168_().m_85837_(x, y, 0.0);
    }

    @Override
    public void scale(float factor) {
        this.graphics.m_280168_().m_85841_(factor, factor, 1.0F);
    }

    @Override
    public void pop() {
        PoseStack pose = this.graphics.m_280168_();
        pose.m_85849_();
    }

    @Override
    public void rotate(float degrees) {
        this.graphics.m_280168_().m_252781_(com.mojang.math.Axis.f_252403_.m_252977_(degrees));
    }

    /** 5.7.8: each "namespace:path" the views draw made into its location once (they ask by name every frame: the clash's letters). */
    private static final java.util.Map<String, ResourceLocation> LOCATIONS = new java.util.HashMap<>();

    static ResourceLocation location(String id, int colon) {
        ResourceLocation known = LOCATIONS.get(id);
        if (known == null) {
            known = ResourceLocation.m_214293_(id.substring(0, colon), id.substring(colon + 1));
            LOCATIONS.put(id, known);
        }
        return known;
    }

    @Override
    public void tinted(String id, int u, int v, int uw, int vh, int texW, int texH, int argb) {
        int colon = id.indexOf(':');
        if (colon <= 0) {
            return;
        }
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor((argb >> 16 & 255) / 255.0F, (argb >> 8 & 255) / 255.0F, (argb & 255) / 255.0F,
            (argb >>> 24 & 255) / 255.0F);
        try {
            this.graphics.m_280411_(location(id, colon), 0, 0, uw, vh, u, v, uw, vh, texW, texH);
        } finally {
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void texture(String id, int x, int y, int w, int h, int u, int v, int uw, int vh, int texW, int texH) {
        int colon = id.indexOf(':');
        if (colon > 0) {
            this.graphics.m_280411_(location(id, colon), x, y, w, h, u, v, uw, vh, texW, texH);
        }
    }

    /** 5.4.7: the item's own icon, as the inventory draws it, scaled to {@code size}. */
    @Override
    public void item(String id, int x, int y, int size) {
        int colon = id.indexOf(':');
        if (colon <= 0 || size <= 0) {
            return;
        }
        net.minecraft.world.item.Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(location(id, colon));
        if (item == null) {
            return;
        }
        PoseStack pose = this.graphics.m_280168_();
        pose.m_85836_();
        pose.m_85837_(x, y, 0.0);
        pose.m_85841_(size / 16.0F, size / 16.0F, 1.0F);
        this.graphics.m_280480_(new net.minecraft.world.item.ItemStack(item, 1), 0, 0);
        pose.m_85849_();
    }
}
