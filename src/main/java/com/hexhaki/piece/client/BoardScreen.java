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

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.C2SQuest;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBoard;
import com.hexhaki.piece.ui.BoardView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** A town's quest board held before its reader (ui/BoardView draws it, server/QuestBoards tells it). It does not pause the game. */
public final class BoardScreen extends Screen {
    private final BoardView.State state = new BoardView.State();
    private final long openedAt = System.currentTimeMillis();
    private BoardView.Told told;
    /** When the papers were last asked for anew (ms). */
    private long asked;

    private BoardScreen(BoardView.Told told) {
        super(Component.m_237113_("Quest board"));
        this.told(told);
        for (int sign : new int[] {BoardView.TRAINING, BoardView.CONTRACTS, BoardView.JOBS}) {
            if (!BoardView.papers(told, sign).isEmpty()) {
                this.state.sign = sign;
            }
        }
    }

    /** The board as the server tells it: opened, or read anew where it is still open. What comes after it was put away opens nothing. */
    public static void show(S2CBoard m) {
        BoardView.Told told = new BoardView.Told(m.town(), m.papers(), m.carried(), m.dayLeft(), m.weekLeft(), m.level(), System.currentTimeMillis());
        if (Minecraft.m_91087_().f_91080_ instanceof BoardScreen open) {
            open.told(told);
        } else if (m.opens()) {
            Minecraft.m_91087_().m_91152_(new BoardScreen(told));
        }
    }

    private void told(BoardView.Told told) {
        this.told = told;
    }

    private String at(double x, double y) {
        return BoardView.at(this.f_96543_, this.f_96544_, this.told, this.state, x, y);
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        this.state.time = (now - this.openedAt) / 1000.0;
        if (now - this.told.at() > Math.min(this.told.dayLeft(), this.told.weekLeft()) * 50L + 500L && now - this.asked > 3_000L) {
            this.asked = now; // the day has turned: what hangs here now?
            PieceNetwork.toServer(new C2SQuest("board", true));
        }
        BoardView.draw(new GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null), this.f_96543_, this.f_96544_, this.told, this.state, this.at(mouseX, mouseY), now);
    }

    @Override
    public boolean m_7043_() {
        return false;
    }

    private static void click() {
        Minecraft.m_91087_().m_91106_().m_120367_(SimpleSoundInstance.m_263171_(SoundEvents.f_12490_, 1.0F));
    }

    private void press(String at) {
        if (at == null) {
            return;
        }
        if (at.equals("close")) {
            this.m_7379_();
        } else if (at.startsWith("sign:")) {
            this.sign(Integer.parseInt(at.substring(5)));
        } else if (at.startsWith("paper:")) {
            this.state.pick = at.substring(6);
            this.state.armed = "";
        } else if (at.startsWith("take:")) {
            this.state.pick = at.substring(5);
            PieceNetwork.toServer(new C2SQuest(at, true));
        } else if (at.startsWith("drop:")) {
            String id = at.substring(5);
            if (this.state.armed.equals(id) && this.state.time - this.state.armedAt < 4.0) {
                this.state.armed = "";
                PieceNetwork.toServer(new C2SQuest(at, true));
                PieceNetwork.toServer(new C2SQuest("board", true));
            } else {
                this.state.armed = id;
                this.state.armedAt = this.state.time;
            }
        }
        click();
    }

    private void sign(int sign) {
        this.state.sign = Math.floorMod(sign, 3);
        this.state.pick = "";
        this.state.armed = "";
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.press(this.at(mouseX, mouseY));
        }
        return button == 0;
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        if (delta != 0.0) {
            this.sign(this.state.sign - (int) Math.signum(delta));
        }
        return true;
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91066_.f_92092_.m_90832_(keyCode, scanCode)) {
            this.m_7379_(); // the inventory's key puts it away, as it does the game's own
            return true;
        }
        switch (keyCode) {
            case 258 -> this.sign(this.state.sign + 1); // tab
            case 262, 264 -> BoardView.step(this.told, this.state, 1); // right, down
            case 263, 265 -> BoardView.step(this.told, this.state, -1); // left, up
            default -> {
                return super.m_7933_(keyCode, scanCode, modifiers);
            }
        }
        return true;
    }
}
