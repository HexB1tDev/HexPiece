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
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.1.9: a talk with a pirate, a marine or a civilian (4.2.0: or the player's own child) in game (ui/SeaTalkView draws it; server/SeaTalkServer runs it): its face from the
 * skin it wears, blinking, its words typed out with a soft voice (a click, Space or Enter shows them at once), then the answers: a click or
 * the number key picks one and the server answers with the next page; 0 or Backspace goes back. Esc (or Farewell) ends it. It does not pause
 * the game, and behind it the view turns to the one talking ({@link TalkFx}). One that somebody else begins (server/DialogueServer) waits
 * until no other screen is open.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SeaTalkScreen extends Screen {
    /** How long a talk that was opened on another screen waits for it to be closed (milliseconds). */
    private static final long WAITS = 14_000L;
    private static S2CSeaTalk waiting;
    private static long waitingSince;

    /** Every how many letters the voice is heard. */
    private static final int VOICE = 5;

    final int npc;
    /** Their skin; the portrait is a still picture (the sheets of shut eyes hold nothing but the lids). */
    private final ResourceLocation face;
    /** How many letters had come at the last frame: the voice is heard as they do. */
    private int spoken;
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
        mood(model);
    }

    /** Their mood is heard as it changes: a few soft notes. */
    private static void mood(SeaTalkView.Model model) {
        if (model.mood() >= 0) {
            com.hexhaki.piece.client.cosy.LoveFx.tune(com.hexhaki.piece.cosy.LoveSounds.mood(com.hexhaki.piece.npc.Dialogue.Mood.byOrdinal(model.mood())));
        }
    }

    /** S2CSeaTalk: the talk opened, its page turned, or (no answers) ended. */
    public static void told(S2CSeaTalk m) {
        Minecraft minecraft = Minecraft.m_91087_();
        waiting = null;
        if (m.choices().length > 0 && minecraft.f_91080_ != null && !(minecraft.f_91080_ instanceof SeaTalkScreen)) {
            waiting = m; // they are at something else: it opens once they are done with it
            waitingSince = System.currentTimeMillis();
            return;
        }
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
        SeaTalkView.Model model = new SeaTalkView.Model(m.name(), m.title(), m.temper(), m.speaker(), m.regard(), m.ally(), m.partner(), m.tag(), m.line(),
            m.subject(), m.mood(), m.creed(), labels, kinds, m.stands());
        if (minecraft.f_91080_ instanceof SeaTalkScreen screen && screen.npc == m.npc()) {
            screen.page(model, m.choices());
            return;
        }
        // the face of whoever stands there, in what they wear; by its number for one who is not (yet) with this client
        ResourceLocation worn = minecraft.f_91073_ != null && minecraft.f_91073_.m_6815_(m.npc()) instanceof net.minecraft.world.entity.LivingEntity body ? CosyLook.worn(body) : null;
        String side = m.speaker() == 0 ? "pirate" : m.speaker() == 1 ? "marine" : m.speaker() == 3 ? "child" : "civilian";
        String skin = "textures/piece/npc/" + side + "_" + m.look();
        minecraft.m_91152_(new SeaTalkScreen(m.npc(), worn != null ? worn : ResourceLocation.m_214293_("hexhaki", skin + ".png"), model, m.choices()));
    }

    /** A talk that waited for another screen to close opens. */
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || waiting == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null || System.currentTimeMillis() - waitingSince > WAITS) {
            if (minecraft.f_91073_ != null) {
                PieceNetwork.toServer(new C2SSeaTalk(waiting.npc(), SeaTalk.Choice.LEAVE.ordinal()));
            }
            waiting = null;
        } else if (minecraft.f_91080_ == null) {
            told(waiting);
        }
    }

    /** The next page: its words typed out afresh; what the last answer did to the trust floats up off the knot. */
    void page(SeaTalkView.Model next, int[] nextChoices) {
        int change = next.regard() - this.model.regard();
        if (change != 0) {
            this.delta = change;
            this.deltaAt = System.currentTimeMillis();
        }
        if (next.mood() != this.model.mood()) {
            mood(next);
        }
        this.model = next;
        this.choices = nextChoices;
        this.pageAt = System.currentTimeMillis();
        this.skipped = false;
        this.spoken = 0;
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
        String line = SeaTalkView.plain(this.model.line());
        return !this.skipped && SeaTalkView.revealed(line, this.seconds(this.pageAt)) < line.length();
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        this.voice(minecraft);
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, this.face, 128);
        SeaTalkView.draw(canvas, this.f_96543_, this.f_96544_, this.model, mouseX, mouseY, this.seconds(this.openedAt), this.motion());
    }

    /** Their voice as the words come: a small soft sound every few letters, each person's at a pitch of their own. */
    private void voice(Minecraft minecraft) {
        String line = SeaTalkView.plain(this.model.line());
        int out = this.skipped ? line.length() : SeaTalkView.revealed(line, this.seconds(this.pageAt));
        if (!this.skipped && out > this.spoken && out / VOICE != this.spoken / VOICE && Character.isLetter(line.charAt(out - 1))) {
            float own = this.model.speaker() == 3 ? 1.65F : 0.95F + Math.floorMod(this.model.name().hashCode(), 9) * 0.06F;
            float up = Math.floorMod(line.charAt(out - 1) * 7, 5) * 0.035F;
            minecraft.m_91106_().m_120367_(SimpleSoundInstance.m_119755_(SoundEvents.f_12019_, own + up, 0.05F));
        }
        this.spoken = out;
    }

    private static void click(float pitch) {
        Minecraft.m_91087_().m_91106_().m_120367_(SimpleSoundInstance.m_263171_(SoundEvents.f_12490_, pitch));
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
        if (keyCode == 48 || keyCode == 320 || keyCode == 259) {
            if (this.typing()) {
                this.skipped = true;
            } else {
                this.pick(this.model.back());
            }
            return true;
        }
        int number = keyCode >= 49 && keyCode <= 57 ? keyCode - 49 : keyCode >= 321 && keyCode <= 329 ? keyCode - 321 : -1;
        if (number >= 0) {
            if (this.typing()) {
                this.skipped = true;
            } else {
                this.pick(this.model.numbered(number));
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
        click(choice == SeaTalk.Choice.BACK.ordinal() ? 0.9F : 1.25F);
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
