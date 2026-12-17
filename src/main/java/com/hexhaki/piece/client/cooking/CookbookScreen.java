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
package com.hexhaki.piece.client.cooking;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.SeaLivingView;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Sea Living, open (cooking/CookbookItem right-clicked, or a cook's counter at a dish; ui/SeaLivingView draws it). The mouse opens pages
 * (a right click goes back), the wheel scrolls the list, letters go to the search (never to a move or the game's keys), the arrows,
 * Enter, Tab, Backspace and Escape move through the book. What the player holds is counted every half second, so a recipe's checklist
 * follows every pickup, craft and container. The book reopens where it was left; its bookmarks and recent pages are the server's to keep
 * for the player in this world (server/SeaBookServer), handed back at login.
 */
public final class CookbookScreen extends Screen {
    /** Where the book was left, kept while the game runs. */
    private static final SeaLivingView.State LEFT = new SeaLivingView.State();
    private final long openedAt = System.currentTimeMillis();
    /** The item it is to open at (applied at its first frame), or null. */
    private String at;
    private long counted;

    CookbookScreen() {
        super(Component.m_237113_("Sea Living"));
    }

    /** Opens the book (at {@code id}'s page, if one is given). */
    public static void open(String id) {
        CookbookScreen screen = new CookbookScreen();
        screen.at = id;
        Minecraft.m_91087_().m_91152_(screen);
    }

    /** The bookmarks and recent pages the server keeps for this player in this world, at login (network/S2CSeaBook). */
    public static void accept(java.util.List<String> marks, java.util.List<String> recent) {
        LEFT.marks.clear();
        LEFT.marks.addAll(marks);
        LEFT.recent.clear();
        LEFT.recent.addAll(recent);
    }

    /** The bookmarks and recent pages handed to the server to keep (network/C2SSeaBook): on a bookmark's change and as the book closes. */
    static void keep() {
        com.hexhaki.piece.network.PieceNetwork.toServer(new com.hexhaki.piece.network.C2SSeaBook(new java.util.ArrayList<>(LEFT.marks),
            new java.util.ArrayList<>(LEFT.recent)));
    }

    static void close() {
        keep();
        Minecraft.m_91087_().m_91152_(null);
    }

    private SeaLivingView.Layout layout() {
        return SeaLivingView.Layout.of(this.f_96543_, this.f_96544_);
    }

    /** What the player holds, by item (ours bare, Minecraft's whole). */
    static Map<String, Integer> held(LocalPlayer player) {
        Map<String, Integer> out = new HashMap<>();
        net.minecraft.world.entity.player.Inventory inv = player.m_150109_();
        for (int i = 0; i < inv.m_6643_(); i++) {
            ItemStack stack = inv.m_8020_(i);
            if (stack.m_41619_()) {
                continue;
            }
            String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_()));
            out.merge(id.startsWith("hexhaki:") ? id.substring(8) : id, stack.m_41613_(), Integer::sum);
        }
        return out;
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        if (this.at != null) {
            LEFT.at(this.at);
            this.at = null;
        }
        long now = System.currentTimeMillis();
        if (player != null && now - this.counted > 500) {
            this.counted = now;
            LEFT.inventory = held(player);
        }
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        SeaLivingView.draw(canvas, this.layout(), LEFT, mouseX, mouseY, (now - this.openedAt) / 1000.0);
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        String at = SeaLivingView.at(LEFT, mouseX, mouseY);
        String did = SeaLivingView.click(this.layout(), LEFT, at, button);
        if ("close".equals(did)) {
            close();
        } else if ("mark".equals(at) && did != null) {
            keep();
        }
        return did != null || button == 1;
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        SeaLivingView.scroll(this.layout(), LEFT, delta < 0 ? 3 : -3);
        return true;
    }

    @Override
    public boolean m_5534_(char codePoint, int modifiers) {
        return SeaLivingView.typed(LEFT, codePoint) || true;
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        String did = SeaLivingView.key(this.layout(), LEFT, keyCode);
        if ("close".equals(did)) {
            close();
        }
        return true; // every key stays in the book while it is open: nothing typed fires a move or a key of the game
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
