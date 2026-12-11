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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.C2SSeaTalk;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CSeaTalk;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.SeaTalkView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * 4.1.9: a talk with a pirate, a marine or a civilian (4.2.0: or the player's own child) in game (ui/SeaTalkView draws it; server/SeaTalkServer runs it): its face from the
 * skin it wears, its words typed out (a click, Space or Enter shows them at once), then the answers: a click or the number key picks one
 * and the server answers with the next page. Esc (or Farewell) ends it. It does not pause the game.
 */
public final class SeaTalkScreen extends Screen {
    final int npc;
    private final ResourceLocation face;
    private final long openedAt = System.currentTimeMillis();
    private SeaTalkView.Model model;
    private int[] choices;
    private long pageAt = System.currentTimeMillis();
    private boolean skipped;
    private float regardShown;
    private int delta;
    private long deltaAt;
    private boolean left;

    SeaTalkScreen(int npc, ResourceLocation face, SeaTalkView.Model model, int[] choices) {
        super(Component.m_237113_("Talk"));
        this.npc = npc;
        this.face = face;
        this.model = model;
        this.choices = choices;
        this.regardShown = model.regard();
    }

    /** S2CSeaTalk: the talk opened, its page turned, or (no answers) ended. */
    public static void told(S2CSeaTalk m) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (m.choices().length == 0) {
            if (minecraft.f_91080_ instanceof SeaTalkScreen screen) {
                screen.left = true;
                minecraft.m_91152_(null);
            }
            return;
        }
        List<String> labels = new ArrayList<>();
        List<SeaTalkView.Kind> kinds = new ArrayList<>();
        for (int i = 0; i < m.choices().length; i++) {
            SeaTalk.Choice choice = SeaTalk.Choice.byOrdinal(m.choices()[i]);
            String label = m.label(i);
            labels.add(label.isEmpty() ? choice.text() : label);
            kinds.add(SeaTalkView.kind(choice, m.page()));
        }
        SeaTalkView.Model model = new SeaTalkView.Model(m.name(), m.title(), m.temper(), m.speaker(), m.regard(), m.ally(), m.tag(), m.line(),
            labels, kinds);
        if (minecraft.f_91080_ instanceof SeaTalkScreen screen && screen.npc == m.npc()) {
            screen.page(model, m.choices());
            return;
        }
        String side = m.speaker() == 0 ? "pirate" : m.speaker() == 1 ? "marine" : m.speaker() == 3 ? "child" : "civilian";
        ResourceLocation face = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/" + side + "_" + m.look() + ".png");
        minecraft.m_91152_(new SeaTalkScreen(m.npc(), face, model, m.choices()));
    }

    /** The next page: its words typed out afresh; what the last answer did to the trust floats up off the knot. */
    void page(SeaTalkView.Model next, int[] nextChoices) {
        int change = next.regard() - this.model.regard();
        if (change != 0) {
            this.delta = change;
            this.deltaAt = System.currentTimeMillis();
        }
        this.model = next;
        this.choices = nextChoices;
        this.pageAt = System.currentTimeMillis();
        this.skipped = false;
    }

    private double seconds(long since) {
        return (System.currentTimeMillis() - since) / 1000.0;
    }

    private SeaTalkView.Motion motion() {
        this.regardShown += (this.model.regard() - this.regardShown) * 0.12F;
        double typed = this.skipped ? Double.POSITIVE_INFINITY : this.seconds(this.pageAt);
        return new SeaTalkView.Motion(this.seconds(this.openedAt), typed, this.regardShown, this.delta, this.seconds(this.deltaAt));
    }

    private boolean typing() {
        String line = this.model.line() == null ? "" : this.model.line();
        return !this.skipped && SeaTalkView.revealed(line, this.seconds(this.pageAt)) < line.length();
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, this.face, 128);
        SeaTalkView.draw(canvas, this.f_96543_, this.f_96544_, this.model, mouseX, mouseY, this.seconds(this.openedAt), this.motion());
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
        if (this.typing()) {
            this.skipped = true;
            return true;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        GuiCanvas canvas = new GuiCanvas(null, minecraft.f_91062_, null);
        Map<String, int[]> hits = SeaTalkView.draw(new Measure(canvas), this.f_96543_, this.f_96544_, this.model, mouseX, mouseY,
            this.seconds(this.openedAt), this.motion());
        for (Map.Entry<String, int[]> hit : hits.entrySet()) {
            int[] r = hit.getValue();
            if (mouseX >= r[0] && mouseX < r[2] && mouseY >= r[1] && mouseY < r[3]) {
                this.pick(Integer.parseInt(hit.getKey().substring(7)));
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.m_7379_();
            return true;
        }
        if (keyCode == 32 || keyCode == 257 || keyCode == 335) {
            this.skipped = true;
            return true;
        }
        int number = keyCode >= 49 && keyCode <= 57 ? keyCode - 49 : keyCode >= 321 && keyCode <= 329 ? keyCode - 321 : -1;
        if (number >= 0) {
            if (this.typing()) {
                this.skipped = true;
            } else {
                this.pick(number);
            }
            return true;
        }
        return super.m_7933_(keyCode, scanCode, modifiers);
    }

    /** Answer {@code index} of this page. */
    void pick(int index) {
        if (index < 0 || index >= this.choices.length) {
            return;
        }
        int choice = this.choices[index];
        if (choice == SeaTalk.Choice.LEAVE.ordinal()) {
            this.m_7379_();
            return;
        }
        PieceNetwork.toServer(new C2SSeaTalk(this.npc, choice));
    }

    /** Closed (Esc, Farewell): the server told the talk is over, once. */
    @Override
    public void m_7379_() {
        if (!this.left) {
            this.left = true;
            PieceNetwork.toServer(new C2SSeaTalk(this.npc, SeaTalk.Choice.LEAVE.ordinal()));
        }
        super.m_7379_();
    }

    /** A canvas that only measures text (the click's hit test: nothing drawn, no graphics). */
    static final class Measure implements com.hexhaki.piece.ui.UiCanvas {
        private final GuiCanvas inner;

        Measure(GuiCanvas inner) {
            this.inner = inner;
        }

        @Override
        public void fill(int x0, int y0, int x1, int y1, int argb) {
        }

        @Override
        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        }

        @Override
        public void text(String text, int x, int y, int argb, boolean shadow) {
        }

        @Override
        public int width(String text) {
            return this.inner.width(text);
        }

        @Override
        public void face(int x, int y, int size) {
        }

        @Override
        public void push() {
        }

        @Override
        public void translate(float x, float y) {
        }

        @Override
        public void scale(float factor) {
        }

        @Override
        public void pop() {
        }
    }
}
