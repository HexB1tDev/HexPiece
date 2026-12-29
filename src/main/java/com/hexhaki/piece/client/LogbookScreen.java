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

import com.hexhaki.binds.client.BindsClient;
import com.hexhaki.client.HakiKeys;
import com.hexhaki.network.HakiNetwork;
import com.hexhaki.network.msg.C2SGearUpgrade;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.crew.CrewRules;
import com.hexhaki.piece.network.C2SCrew;
import com.hexhaki.piece.network.C2SProgress;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.ui.CrewView;
import com.hexhaki.piece.ui.LogbookView;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/**
 * The Captain's Log ({@link LogbookView}), the one menu, everywhere the original opened its Ability Book, its Haki Techniques or its Gear
 * mastery screen ({@link MenuSwap}). Points go into the masteries and the Haki by their buttons (held, they keep going in) and into the
 * fruit's moves by the Unlock button (network/C2SProgress; the server decides). A quick power picked goes onto a quick slot by a click on
 * the slot or a press of its key ({@code BindsClient.bind}); Reset Slots puts the original's layout back ({@code BindsClient.reset}); the
 * Nika fruit's upgrades are bought and given back with the original's {@code C2SGearUpgrade}. Tab and the arrow keys turn the pages, up
 * and down move the pick, the wheel scrolls, the menu key closes it.
 */
public final class LogbookScreen extends Screen {
    private final long openedAt = System.currentTimeMillis();
    private final LogbookView.State state;
    private LogbookView.Data data;
    private long dataAt;
    /** When the Crew page last asked the server for a fresh copy (its candidates' distances, who is on). */
    private long crewAskedAt;
    /** When the Family page last did (where everybody is by now). */
    private long familyAskedAt;

    public LogbookScreen() {
        this(LogbookView.OVERVIEW);
    }

    public LogbookScreen(int tab) {
        super(Component.m_237113_("Captain's Log"));
        this.state = new LogbookView.State(tab);
    }

    private LogbookView.Layout layout() {
        return LogbookView.Layout.of(this.f_96543_, this.f_96544_, this.state.tab);
    }

    private double time() {
        return (System.currentTimeMillis() - this.openedAt) / 1000.0;
    }

    /** The log's contents, read again four times a second (the server's syncs land while it is open) or right after an action. */
    private LogbookView.Data data() {
        long now = System.currentTimeMillis();
        if (this.data == null || now - this.dataAt > 250) {
            this.data = LogbookData.build();
            this.dataAt = now;
        }
        return this.data;
    }

    private void stale() {
        this.data = null;
    }

    private GuiCanvas canvas(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        return new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.state.tab == LogbookView.CREW && System.currentTimeMillis() - this.crewAskedAt > CREW_EVERY_MS) {
            this.askCrew();
        }
        if (this.state.tab == LogbookView.FAMILY && System.currentTimeMillis() - this.familyAskedAt > CREW_EVERY_MS
            || this.state.tab == LogbookView.MAP && this.familyAskedAt == 0L) {
            this.askFamily(com.hexhaki.piece.ui.FamilyView.REFRESH, "");
        }
        this.hold();
        LocalPlayer me = Minecraft.m_91087_().f_91074_;
        com.hexhaki.piece.island.Chart.here = me != null && me.m_9236_().m_46472_() == net.minecraft.world.level.Level.f_46428_;
        if (me != null) {
            com.hexhaki.piece.island.Chart.x = me.m_20185_();
            com.hexhaki.piece.island.Chart.z = me.m_20189_();
            com.hexhaki.piece.island.Chart.yaw = me.m_146908_();
        }
        GuiCanvas canvas = this.canvas(graphics);
        LogbookView.Layout layout = this.layout();
        LogbookView.Data data = this.data();
        LogbookView.draw(canvas, layout, data, this.state, LogbookView.at(canvas, layout, data, this.state, mouseX, mouseY), this.time());
        MenuWord.draw(graphics, canvas, layout.x0(), layout.x1(), layout.y1());
    }

    static void click() {
        Minecraft.m_91087_().m_91106_().m_120367_(SimpleSoundInstance.m_263171_(SoundEvents.f_12490_, 1.0F));
    }

    private void tab(int tab) {
        this.told(com.hexhaki.piece.ui.ChartPress.left(this.state));
        this.state.tab = (tab + LogbookView.TABS.length) % LogbookView.TABS.length;
        this.state.scroll = 0;
        this.state.picked = this.state.tab == LogbookView.OVERVIEW ? -1 : 0;
        this.state.renaming = false;
        this.state.armed = "";
        if (this.state.tab == LogbookView.CREW) {
            this.askCrew();
        }
        if (this.state.tab == LogbookView.FAMILY || this.state.tab == LogbookView.MAP) {
            this.askFamily(com.hexhaki.piece.ui.FamilyView.REFRESH, "");
        }
    }

    /** The attribute whose + is held down (-1 none), since when, and when it last put points in (ms). */
    private int held = -1;
    private long heldAt;
    private long heldLast;
    static final long HOLD_AFTER_MS = 350L;
    static final long HOLD_EVERY_MS = 90L;

    private void spend(int attribute, int count) {
        PieceNetwork.toServer(new C2SProgress(C2SProgress.SPEND, attribute, count));
        this.state.pulse = attribute;
        this.state.pulseAt = this.time();
        this.stale();
    }

    /** A single point put in by a press that is still held: more follow ({@link #hold}). */
    private void holding(int attribute) {
        this.held = attribute;
        this.heldAt = System.currentTimeMillis();
        this.heldLast = this.heldAt + HOLD_AFTER_MS - HOLD_EVERY_MS;
    }

    /** A brighter note than a click's: a move opened. */
    static void chime() {
        Minecraft.m_91087_().m_91106_().m_120367_(SimpleSoundInstance.m_263171_(SoundEvents.f_12490_, 1.6F));
    }

    /** The Quests page opened at the quest that opens {@code power}, in whichever list it stands. */
    private void quest(String power) {
        for (com.hexhaki.piece.ui.QuestsView.Line line : this.data().quests()) {
            com.hexhaki.piece.quest.QuestDef quest = line.quest();
            if (quest != null && power.equals(quest.unlocks())) {
                com.hexhaki.piece.ui.QuestsView.Line shown = com.hexhaki.piece.ui.QuestsView.current(this.data().quests(), line);
                this.tab(LogbookView.QUESTS);
                com.hexhaki.piece.ui.QuestsView.show(this.layout(), this.data().quests(), this.state, shown);
                return;
            }
        }
    }

    /** A + held down: points going in, more and more of them (MasteriesView.heldStep), while there are any to spend. */
    private void hold() {
        long now = System.currentTimeMillis();
        if (this.held < 0 || now - this.heldLast < HOLD_EVERY_MS) {
            return;
        }
        com.hexhaki.piece.progress.Attribute a = com.hexhaki.piece.progress.Attribute.byOrdinal(this.held);
        if (this.state.tab != LogbookView.OVERVIEW && this.state.tab != LogbookView.HAKI || a == null || this.data().progress().room(a) <= 0) {
            this.held = -1;
            return;
        }
        this.heldLast = now;
        this.spend(this.held, com.hexhaki.piece.ui.MasteriesView.heldStep(now - this.heldAt));
        click();
    }

    /** Whether the Map page's sea is held and drawn along. */
    private boolean dragging;

    @Override
    public boolean m_7979_(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging && this.state.tab == LogbookView.MAP) {
            com.hexhaki.piece.ui.ChartView.drag(this.state, dragX, dragY);
            return true;
        }
        return super.m_7979_(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean m_6348_(double mouseX, double mouseY, int button) {
        this.held = -1;
        this.dragging = false;
        return super.m_6348_(mouseX, mouseY, button);
    }

    /** What presses on the chart ask of the server (server/MarkServer). */
    private void told(List<com.hexhaki.piece.ui.ChartPress> presses) {
        if (Minecraft.m_91087_().f_91074_ == null) {
            return; // the world is gone: there is nobody to tell
        }
        for (com.hexhaki.piece.ui.ChartPress p : presses) {
            PieceNetwork.toServer(new com.hexhaki.piece.network.C2SMark(p.op(), p.mark()));
        }
    }

    /** The log closed, however: a mark's name half typed is kept. */
    @Override
    public void m_7861_() {
        this.told(com.hexhaki.piece.ui.ChartPress.left(this.state));
    }

    /** How often the open Crew page asks for a fresh copy (ms). */
    static final long CREW_EVERY_MS = 2000L;

    private void askCrew() {
        this.crewAskedAt = System.currentTimeMillis();
        PieceNetwork.toServer(C2SCrew.of(CrewRules.Op.REFRESH, ""));
    }

    /** The Family page asked for again, or a press on it sent (server/FamilyPage). */
    private void askFamily(int act, String id) {
        this.familyAskedAt = System.currentTimeMillis();
        PieceNetwork.toServer(new com.hexhaki.piece.network.C2SFamily(act, id));
    }

    /** A press of the Crew page sent to the server (server/CrewServer.act). */
    private void send(CrewView.Send send) {
        if (send != null) {
            PieceNetwork.toServer(C2SCrew.of(send.op(), send.text()));
            this.crewAskedAt = System.currentTimeMillis() - CREW_EVERY_MS + 400L; // its answer comes back; look again soon
        }
        this.stale();
    }

    private void bind(int slot) {
        int ability = LogbookView.bindable(this.data(), this.state);
        if (ability >= 0) {
            BindsClient.bind(slot, ability);
            this.state.flashed = slot;
            this.state.flashedAt = this.time();
            this.stale();
            click();
        }
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0 && (button != 1 || this.state.tab != LogbookView.MAP || this.state.finds)) {
            return false;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        GuiCanvas canvas = new GuiCanvas(null, minecraft.f_91062_, null);
        LogbookView.Data data = this.data();
        String at = LogbookView.at(canvas, this.layout(), data, this.state, mouseX, mouseY);
        if (button == 1) {
            // a mark of the player's own where the other button is pressed: on the sea, an island, anything drawn there but a mark
            if (at == null || !com.hexhaki.piece.ui.ChartPress.open(at)) {
                return false;
            }
            this.told(com.hexhaki.piece.ui.ChartPress.mark(this.layout(), this.state, mouseX, mouseY));
            click();
            return true;
        }
        if (at == null) {
            return false;
        }
        if (at.startsWith("crew:")) {
            this.send(CrewView.click(data.crew(), this.state, at));
        } else if (at.startsWith("family:")) {
            com.hexhaki.piece.ui.FamilyView.Send press = com.hexhaki.piece.ui.FamilyView.click(this.state, at);
            if (press != null) {
                this.askFamily(press.act(), press.id());
            }
        } else if (at.startsWith("qfilter:")) {
            this.state.questFilter = Integer.parseInt(at.substring(8)); // the Quests page's kind filter
            this.state.scroll = 0;
        } else if (at.startsWith("qlist:")) {
            this.state.questList = Integer.parseInt(at.substring(6)); // in hand, training or milestones
            this.state.scroll = 0;
            this.state.questPick = "";
        } else if (at.startsWith("quest:")) {
            this.state.questPick = at.substring(6);
        } else if (at.startsWith("qtrack:") || at.startsWith("quntrack:")) {
            boolean on = at.startsWith("qtrack:");
            PieceNetwork.toServer(new com.hexhaki.piece.network.C2SQuest(at.substring(on ? 7 : 9), on));
        } else if (at.startsWith("qdrop:")) {
            this.state.time = this.time();
            if (com.hexhaki.piece.ui.QuestsView.dropped(this.state, at)) {
                PieceNetwork.toServer(new com.hexhaki.piece.network.C2SQuest("drop:" + at.substring(6), true));
            }
        } else if (at.equals("qboard")) {
            com.hexhaki.piece.ui.ChartPress press = com.hexhaki.piece.ui.QuestsView.lead();
            this.told(press == null ? List.of() : List.of(press));
        } else if (at.equals("title")) {
            this.tab(LogbookView.LEGEND); // every title, on its own page
            com.hexhaki.piece.ui.LegendView.open(this.state, com.hexhaki.piece.ui.LegendView.TITLES);
        } else if (at.startsWith("legend:")) {
            this.state.time = this.time();
            String ask = com.hexhaki.piece.ui.LegendView.click(this.state, at, data.progress().free());
            if (ask != null) {
                PieceNetwork.toServer(new com.hexhaki.piece.network.C2SQuest(ask, true));
                this.stale();
                chime();
                return true;
            }
        } else if (at.startsWith("attr:")) {
            this.state.picked = Integer.parseInt(at.substring(5)); // a mastery picked on the Masteries page (-1 the medal: none)
        } else if (at.startsWith("plus:") || at.startsWith("spend:")) {
            // points spent, and more for as long as a + (or the +1) is held; the server spends only what is free
            int attribute = at.startsWith("plus:") ? Integer.parseInt(at.substring(5)) : this.state.picked;
            int count = at.startsWith("plus:") ? Screen.m_96637_() ? com.hexhaki.piece.ui.MasteriesView.MAX : Screen.m_96638_() ? 10 : 1 : Integer.parseInt(at.substring(6));
            this.state.picked = attribute;
            this.spend(attribute, count);
            if (count == 1) {
                this.holding(attribute);
            }
        } else if (at.startsWith("put:")) {
            // points into a Haki, on its card
            int[] put = com.hexhaki.piece.ui.HakiView.put(at);
            this.spend(put[0], put[1]);
            if (put[1] == 1) {
                this.holding(put[0]);
            }
        } else if (at.startsWith("haki:")) {
            this.state.pulse = Integer.parseInt(at.substring(5)); // its emblem answers
            this.state.pulseAt = this.time();
        } else if (at.startsWith("goto:")) {
            this.quest(at.substring(5));
        } else if (at.startsWith("move:")) {
            this.state.movePick = at.substring(5);
            this.state.armed = "";
        } else if (at.equals("unlock")) {
            String id = com.hexhaki.piece.ui.FruitView.press(data.shop(), this.state, this.time());
            if (id != null) {
                PieceNetwork.toServer(new C2SProgress(C2SProgress.MOVE, -1, 0, id));
                this.stale();
                chime();
                return true;
            }
        } else if (at.startsWith("auto:")) {
            PieceNetwork.toServer(new C2SProgress(C2SProgress.FOCUS, Integer.parseInt(at.substring(5)), 0));
            this.stale();
        } else if (at.startsWith("chart:")) {
            this.told(com.hexhaki.piece.ui.ChartPress.on(this.layout(), this.state, at));
            if (at.equals("chart:sea")) {
                this.dragging = true; // the sea itself: held, it is drawn along (and what was picked is let go)
                return true;
            }
            if (at.equals("chart:card")) {
                return true;
            }
        } else if (at.startsWith("finds:")) {
            if (at.equals("finds:page")) {
                return true;
            }
            com.hexhaki.piece.ui.FindsView.click(this.state, at);
        } else if (at.startsWith("amount:")) {
            this.state.amount = Integer.parseInt(at.substring(7)); // the Bank page's: how much a press moves
        } else if (at.equals("deposit") || at.equals("withdraw") || at.equals("hand")) {
            int op = at.equals("deposit") ? com.hexhaki.piece.network.C2SHexes.DEPOSIT : at.equals("withdraw")
                ? com.hexhaki.piece.network.C2SHexes.WITHDRAW : com.hexhaki.piece.network.C2SHexes.HAND;
            PieceNetwork.toServer(new com.hexhaki.piece.network.C2SHexes(op, com.hexhaki.piece.ui.BankView.amount(this.state)));
        } else if (at.equals("spread") || at.equals("spread:1")) {
            PieceNetwork.toServer(new C2SProgress(C2SProgress.SPREAD, at.equals("spread") ? 0 : 1, 0)); // the masteries, or the Haki
            this.stale();
        } else if (at.startsWith("tab:")) {
            this.tab(Integer.parseInt(at.substring(4)));
        } else if (at.startsWith("row:")) {
            this.state.picked = Integer.parseInt(at.substring(4));
        } else if (at.startsWith("slot:")) {
            this.bind(Integer.parseInt(at.substring(5)));
            return true;
        } else if (at.equals("buy")) {
            LogbookView.Entry entry = com.hexhaki.piece.ui.FruitView.upgrade(data.shop(), this.state);
            if (entry == null || entry.rank() >= entry.maxRank() || data.shop().upgradePoints() < entry.cost()) {
                return true;
            }
            HakiNetwork.CHANNEL.sendToServer(new C2SGearUpgrade(entry.upgrade(), false));
            this.stale();
        } else if (at.equals("respec")) {
            HakiNetwork.CHANNEL.sendToServer(new C2SGearUpgrade(0, true));
            this.stale();
        } else if (at.equals("reset")) {
            BindsClient.reset();
            this.stale();
        } else if (at.equals("close")) {
            minecraft.m_91152_(null);
        }
        click();
        return true;
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        if (this.state.tab == LogbookView.OVERVIEW || this.state.tab == LogbookView.HAKI || this.state.tab == LogbookView.BANK || delta == 0) {
            return false; // the Masteries, the Haki and the Bank stand whole on their pages
        }
        if (this.state.tab == LogbookView.MAP && this.state.finds) {
            this.state.scroll = Math.max(0, Math.min(com.hexhaki.piece.ui.FindsView.maxScroll(this.layout()), this.state.scroll - (int) Math.signum(delta)));
            return true;
        }
        if (this.state.tab == LogbookView.MAP) {
            com.hexhaki.piece.ui.ChartView.zoom(this.layout(), this.state, mouseX, mouseY, Math.signum(delta));
            return true;
        }
        if (this.state.tab == LogbookView.QUESTS) {
            int max = com.hexhaki.piece.ui.QuestsView.maxScroll(this.layout(),
                com.hexhaki.piece.ui.QuestsView.rows(this.data().quests(), this.state), this.state.questList);
            this.state.scroll = Math.max(0, Math.min(max, this.state.scroll - (int) Math.signum(delta) * 2));
            return true;
        }
        if (this.state.tab == LogbookView.LEGEND) {
            int max = com.hexhaki.piece.ui.LegendView.maxScroll(this.layout(), this.state);
            this.state.scroll = Math.max(0, Math.min(max, this.state.scroll - (int) Math.signum(delta) * 2));
            return true;
        }
        if (this.state.tab == LogbookView.CREW) {
            int max = CrewView.maxScroll(this.layout(), CrewView.rows(this.data().crew()));
            this.state.scroll = Math.max(0, Math.min(max, this.state.scroll - (int) Math.signum(delta) * 2));
            return true;
        }
        if (this.state.tab == LogbookView.FAMILY) {
            int max = com.hexhaki.piece.ui.FamilyView.maxScroll(this.layout(), com.hexhaki.piece.ui.FamilyView.latest);
            this.state.scroll = Math.max(0, Math.min(max, this.state.scroll - (int) Math.signum(delta)));
            return true;
        }
        if (this.state.tab == LogbookView.FRUIT) {
            int max = com.hexhaki.piece.ui.FruitView.maxScroll(this.layout(), this.data().shop());
            this.state.scroll = Math.max(0, Math.min(max, this.state.scroll - (int) Math.signum(delta)));
            return true;
        }
        List<LogbookView.Row> rows = LogbookView.rows(this.data().page(this.state.tab));
        int max = LogbookView.maxScroll(this.layout(), rows);
        this.state.scroll = Math.max(0, Math.min(max, this.state.scroll - (int) Math.signum(delta) * 2));
        return true;
    }

    @Override
    public boolean m_5534_(char codePoint, int modifiers) {
        // a crew's name typed on the Crew page
        if (this.state.tab == LogbookView.CREW && CrewView.typed(this.data().crew(), this.state, codePoint)) {
            return true;
        }
        return this.state.tab == LogbookView.MAP && com.hexhaki.piece.ui.ChartPress.typed(this.state, codePoint);
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        if (this.state.tab == LogbookView.MAP && this.state.naming && keyCode != 258) {
            this.told(com.hexhaki.piece.ui.ChartPress.key(this.state, keyCode)); // every key is the name's while one is typed
            return true;
        }
        if (this.state.tab == LogbookView.MAP && this.state.finds && (keyCode == 256 || keyCode >= 262 && keyCode <= 265)) {
            if (keyCode == 256) {
                this.state.finds = false; // back to the map first
            } else {
                int down = com.hexhaki.piece.ui.FindsView.down(this.layout());
                com.hexhaki.piece.ui.FindsView.step(this.layout(), this.state, keyCode == 262 ? 1 : keyCode == 263 ? -1 : keyCode == 264 ? down : -down);
            }
            return true;
        }
        if (this.state.tab == LogbookView.CREW) {
            CrewView.Data crew = this.data().crew();
            CrewView.Send send = CrewView.key(crew, this.state, keyCode);
            if (this.state.keyTaken) {
                this.send(send);
                return true;
            }
            if (CrewView.typing(crew, this.state) && keyCode != 256 && keyCode != 258) {
                return true; // a letter's key (it comes as a typed letter): never the log's own keys while a name is typed
            }
            if (keyCode == 264 || keyCode == 265) {
                CrewView.step(this.layout(), crew, this.state, keyCode == 264 ? 1 : -1);
                return true;
            }
        }
        // a quick power picked: a quick slot's own key puts it there (as the Ability Book did)
        if (LogbookView.bindable(this.data(), this.state) >= 0) {
            KeyMapping[] keys = BindsClient.keys();
            for (int slot = 0; slot < keys.length && slot < 9; slot++) {
                if (keys[slot].m_90832_(keyCode, scanCode)) {
                    this.bind(slot);
                    return true;
                }
            }
        }
        if (HakiKeys.MASTERY.m_90832_(keyCode, scanCode)) {
            this.m_7379_();
            return true;
        }
        switch (keyCode) {
            case 258, 262 -> this.tab(this.state.tab + 1); // tab, right
            case 263 -> this.tab(this.state.tab - 1); // left
            case 264, 265 -> { // down, up
                if (this.state.tab == LogbookView.QUESTS) {
                    com.hexhaki.piece.ui.QuestsView.step(this.layout(), this.data().quests(), this.state, keyCode == 264 ? 1 : -1);
                    return true;
                }
                if (this.state.tab == LogbookView.LEGEND) {
                    com.hexhaki.piece.ui.LegendView.step(this.layout(), this.state, keyCode == 264 ? 1 : -1);
                    return true;
                }
                if (this.state.tab == LogbookView.FAMILY) {
                    com.hexhaki.piece.ui.FamilyView.step(this.layout(), com.hexhaki.piece.ui.FamilyView.latest, this.state, keyCode == 264 ? 1 : -1);
                    return true;
                }
                if (this.state.tab == LogbookView.OVERVIEW) {
                    int n = com.hexhaki.piece.progress.Attribute.MASTERIES.size();
                    this.state.picked = this.state.picked < 0 ? (keyCode == 264 ? 0 : n - 1) : (this.state.picked + (keyCode == 264 ? 1 : -1) + n) % n;
                    return true;
                }
                if (this.state.tab == LogbookView.FRUIT) {
                    com.hexhaki.piece.ui.FruitView.step(this.layout(), this.data().shop(), this.state, keyCode == 264 ? 1 : -1);
                    return true;
                }
                List<LogbookView.Row> rows = LogbookView.rows(this.data().page(this.state.tab));
                if (rows.isEmpty()) {
                    return true;
                }
                this.state.picked = Math.max(0, Math.min(rows.size() - 1, this.state.picked + (keyCode == 264 ? 1 : -1)));
                LogbookView.reveal(this.layout(), rows, this.state);
            }
            default -> {
                return super.m_7933_(keyCode, scanCode, modifiers);
            }
        }
        return true;
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
