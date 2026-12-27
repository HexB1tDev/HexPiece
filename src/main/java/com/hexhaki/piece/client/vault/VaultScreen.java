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
package com.hexhaki.piece.client.vault;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.island.Marks;
import com.hexhaki.piece.network.C2SMark;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CVault;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ui.ChartView;
import com.hexhaki.piece.ui.VaultView;
import com.hexhaki.piece.vault.Relic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** What is written on a vault's door, or in one of its chambers, held before the reader (ui/VaultView draws it). It does not pause the game. */
public final class VaultScreen extends Screen {
    private final long openedAt = System.currentTimeMillis();
    private final S2CVault told;
    private final VaultView.Door door = new VaultView.Door();

    private VaultScreen(S2CVault told) {
        super(Component.m_237113_("Vault"));
        this.told = told;
        this.door.look = told.look();
        this.door.bits = told.bits();
        Relic[] all = Relic.values();
        this.door.asked = new Relic[] {all[told.asks() % 6], all[told.asks() / 6 % 6], all[told.asks() / 36 % 6]};
        List<VaultView.Home> homes = new ArrayList<>();
        Minecraft minecraft = Minecraft.m_91087_();
        Find[] finds = Find.values();
        for (S2CVault.Home h : told.homes()) {
            for (int i = 0; i < 3; i++) {
                if (this.door.asked[i].ordinal() == h.relic() && minecraft.f_91074_ != null) {
                    double dx = h.x() - minecraft.f_91074_.m_20185_();
                    double dz = h.z() - minecraft.f_91074_.m_20189_();
                    String far = ChartView.count(Math.round(Math.hypot(dx, dz) / 10) * 10) + " " + ChartView.bearing(dx, dz);
                    homes.add(new VaultView.Home(i, finds[Math.floorMod(h.find(), finds.length)], h.x(), h.z(), h.island(), far, h.there()));
                }
            }
        }
        this.door.homes = homes;
    }

    public static void open(S2CVault told) {
        Minecraft.m_91087_().m_91152_(new VaultScreen(told));
    }

    private boolean words() {
        return this.told.kind() == S2CVault.WORDS;
    }

    private static Find vault(int look) {
        for (Find f : Find.values()) {
            if (f.vault() && f.look() == look) {
                return f;
            }
        }
        return Find.VAULT_SUN;
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        GuiCanvas canvas = new GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null);
        if (this.words()) {
            VaultView.words(canvas, this.f_96543_, this.f_96544_, this.told.look(), this.told.lines(), VaultView.closes(this.f_96543_, this.f_96544_, this.told.lines().size(), mouseX, mouseY));
        } else {
            VaultView.door(canvas, this.f_96543_, this.f_96544_, this.door, vault(this.door.look), VaultView.at(this.f_96543_, this.f_96544_, this.door, mouseX, mouseY),
                (System.currentTimeMillis() - this.openedAt) / 1000.0);
        }
    }

    @Override
    public boolean m_7043_() {
        return false;
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        if (this.words()) {
            if (VaultView.closes(this.f_96543_, this.f_96544_, this.told.lines().size(), mouseX, mouseY)) {
                this.m_7379_();
            }
            return true;
        }
        String at = VaultView.at(this.f_96543_, this.f_96544_, this.door, mouseX, mouseY);
        if ("close".equals(at)) {
            this.m_7379_();
        } else if (at != null) {
            VaultView.Home h = this.door.homes.get(Integer.parseInt(at.substring(3)));
            PieceNetwork.toServer(new C2SMark(Marks.FOLLOW, new Marks.Mark(0, h.x(), h.z(), 0, Marks.find(h.island(), h.find().key()))));
            this.m_7379_();
        }
        return true;
    }
}
