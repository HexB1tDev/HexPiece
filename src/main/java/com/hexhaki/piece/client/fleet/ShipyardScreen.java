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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.network.C2SShipLook;
import com.hexhaki.piece.network.C2SShipyard;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.server.ShipyardServer;
import com.hexhaki.piece.ui.CreationView;
import com.hexhaki.piece.ui.ShipyardView;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * 5.0.4: the shipwright's menu for one ship (ui/ShipyardView drawn on a GuiCanvas), opened by the shipwright's hammer
 * (fleet/ShipwrightHammerItem) on or near her. What it shows is read from her every frame (her outfit as the server last sent it) and
 * from one's own inventory; what it does is asked of the server (network/C2SShipyard), which checks it all again. It closes if she goes.
 */
public final class ShipyardScreen extends Screen {
    private final int shipId;
    private final ShipyardView.State state = new ShipyardView.State();
    private final long openedAt = System.currentTimeMillis();
    /** The list's rows' slots: their index in her outfit slots (the list is sorted: guns, then berths, then chests). */
    private final List<Integer> order = new ArrayList<>();

    ShipyardScreen(int shipId) {
        super(Component.m_237113_("Shipwright"));
        this.shipId = shipId;
    }

    /** The hammer used: her menu for the ship one stands on, or the nearest within reach; or a word that there is none. */
    public static void open() {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null || mc.f_91073_ == null) {
            return;
        }
        FleetShip ship = Decks.aboard(p);
        if (ship == null) {
            double best = Shipwright.REACH;
            for (FleetShip s : Decks.ships(mc.f_91073_)) {
                double d = ShipyardServer.distance(p, s);
                if (d <= best) {
                    best = d;
                    ship = s;
                }
            }
        }
        if (ship == null) {
            return;
        }
        mc.m_91152_(new ShipyardScreen(ship.m_19879_()));
    }

    /** 5.1.2: her menu opened by the shipwright's counter for her at the dock (the server checks the dock again on every action). */
    public static void open(int shipId) {
        Minecraft.m_91087_().m_91152_(new ShipyardScreen(shipId));
    }

    /** The server's word on a press: at the foot of the menu that is open, or under the crosshair when none is and it was refused. */
    public static void said(com.hexhaki.piece.network.S2CYardWord message) {
        Minecraft mc = Minecraft.m_91087_();
        double clock = System.currentTimeMillis() / 1000.0;
        if (mc.f_91080_ instanceof ShipyardScreen open) {
            open.state.word.say(message.text(), message.refused(), clock);
        } else if (mc.f_91080_ instanceof CounterScreen open) {
            open.said(message, clock);
        } else if (!com.hexhaki.piece.client.MenuWord.say(message.text(), message.refused(), clock) && message.refused()) {
            DecorFx.say(message.text());
        }
    }

    private CreationView.Layout layout() {
        return CreationView.Layout.of(this.f_96543_, this.f_96544_);
    }

    private FleetShip ship() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91073_ == null ? null : mc.f_91073_.m_6815_(this.shipId) instanceof FleetShip s && s.m_6084_() ? s : null;
    }

    /** The menu filled from her as she is now (and from one's own inventory). */
    private void fill(FleetShip ship) {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        boolean manned = false;
        for (int r : ship.stationRider) {
            manned |= r >= 0;
        }
        // 5.1.3: her livery's atlas (the paint's colours as built and the flag's cloth from it), her sail cloth
        this.state.livery = ship.livery;
        this.state.sails = ship.sails;
        this.state.sailsNow = ship.sailPaint;
        // 7.1.8: a crew's ship flies the crew's banner, its captain's to choose (server/CrewServer checks it again)
        com.hexhaki.piece.ui.CrewView.Data crew = com.hexhaki.piece.ui.CrewView.latest;
        boolean mates = crew.in() && ship.owner != null && crew.member(ship.owner.toString()) != null;
        this.state.crew = ship.crewName;
        // 1.8.9: whether her owner's family lives aboard her or another ship of theirs (their owner alone moves them)
        this.state.kin = p != null && p.m_20148_().equals(ship.owner) ? ship.kin : 0;
        this.state.bannerLocked = com.hexhaki.piece.crew.CrewRules.bannerRefused(ship.crewName, mates ? crew.role() : null);
        String atlasName = ShipTextures.atlasName(ship.type.id, ship.livery >= 0 && ship.livery < ship.type.bare.liveries.size()
            ? ship.type.bare.liveries.get(ship.livery) : "standard");
        int[] atlas = ShipTextures.base(atlasName);
        int[] size = atlas == null ? new int[] {0, 0} : ShipTextures.size(atlasName);
        List<Integer> rows = ShipyardView.fill(this.state, ship.type.bare, ship.rig, ship.installed, ship.options,
            ship.maxHealth <= 0 ? 0.0F : ship.health / ship.maxHealth, p != null && p.m_150110_().f_35937_, ship.sinkTicks > 0, manned,
            material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material), ship.paint, ship.flownFlag(), ship.name, atlas, size[0], size[1]);
        this.order.clear();
        this.order.addAll(rows);
        // 1.8.8: a gun away from its mount is named by the way it faces
        for (int k = 0; k < rows.size() && !ship.gunPlaces.isEmpty(); k++) {
            String socket = ship.type.bare.slots.get(rows.get(k)).socket();
            if (ship.gunPlaces.containsKey(socket)) {
                ShipyardView.Slot slot = this.state.slots.get(k);
                this.state.slots.set(k, new ShipyardView.Slot(slot.kind(), com.hexhaki.piece.fleet.GunPlaces.words(ship.type, socket), slot.fitted(), slot.cost()));
            }
        }
        // 5.1.8, 5.2.4: her furniture (the Furniture tab): what each piece is made of, where it goes, how many one carries
        List<String[]> pieces = new ArrayList<>();
        for (Dockyard.Piece piece : Dockyard.pieces()) {
            pieces.add(new String[] {piece.id(), Dockyard.name(piece.id()), piece.category().isEmpty() ? "other" : piece.category()});
        }
        ShipyardView.fillFurniture(this.state, pieces,
            id -> ShipyardView.costs(Dockyard.materials(id), material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material)),
            Dockyard::where,
            id -> {
                net.minecraft.world.item.Item item = com.hexhaki.piece.PieceItems.furniture(id);
                int n = 0;
                for (int i = 0; p != null && item != null && i < p.m_150109_().m_6643_(); i++) {
                    if (p.m_150109_().m_8020_(i).m_41720_() == item) {
                        n += p.m_150109_().m_8020_(i).m_41613_();
                    }
                }
                return n;
            });
        // 5.2.6: her figurehead (the Figurehead tab): what each carving's button does for her now, how many one carries
        ShipyardView.fillFigureheads(this.state, ship.figurehead, id -> {
            net.minecraft.world.item.Item item = com.hexhaki.piece.PieceItems.figurehead(id);
            int n = 0;
            for (int i = 0; p != null && item != null && i < p.m_150109_().m_6643_(); i++) {
                if (p.m_150109_().m_8020_(i).m_41720_() == item) {
                    n += p.m_150109_().m_8020_(i).m_41613_();
                }
            }
            return n;
        }, material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material));
        // (the carving tried on her shown while the Style tab's Figurehead part is open)
        ship.previewFigurehead = ShipyardView.figureheadOpen(this.state) ? this.state.trial : null;
        // 5.5.4: the shapes of her hull (the Hull part), 1.8.9: the other ships of her size (the Ships tab), the one tried on her shown meanwhile
        ShipyardView.fillShips(this.state, ship.type.bare, material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material));
        ShipyardView.fillShapes(this.state, ship.type.bare, ship.shell, material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material));
        ShipyardView.Shape tried = ShipyardView.tried(this.state);
        ship.previewShell = tried == null || tried.design() ? null : tried.id();
        ship.previewDesign = tried == null || !tried.design() ? null : tried.id();
        // 5.0.5: her look as tried here shown on her while the menu is open (hers again when it closes or is applied)
        ship.previewPaint = this.state.changed ? this.state.paint : null;
        ship.previewFlag = this.state.changed ? this.state.flag : null;
        ship.previewSails = this.state.changed ? this.state.sailPaint : null;
        // 6.6.3: one's workshop queue, counted down since the server's word
        this.state.jobs.clear();
        this.state.jobs.addAll(WorkshopClient.now());
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        FleetShip ship = this.ship();
        if (ship == null) {
            Minecraft.m_91087_().m_91152_(null);
            return;
        }
        this.fill(ship);
        this.state.clock = System.currentTimeMillis() / 1000.0;
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        CreationView.Layout layout = this.layout();
        ShipyardView.draw(canvas, layout, this.state, ShipyardView.at(layout, this.state, mouseX, mouseY),
            (System.currentTimeMillis() - this.openedAt) / 1000.0);
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        FleetShip ship = this.ship();
        CreationView.Layout layout = this.layout();
        String at = ShipyardView.at(layout, this.state, mouseX, mouseY);
        if (at == null || ship == null) {
            ShipyardView.click(layout, this.state, null, mouseX, mouseY);
            return false;
        }
        // every press of a button heard
        if (!at.equals("sv") && !at.equals("hue") && !at.startsWith("cell:") && !at.equals("hex")) {
            Minecraft.m_91087_().m_91106_().m_120367_(net.minecraft.client.resources.sounds.SimpleSoundInstance.m_263171_(
                net.minecraft.sounds.SoundEvents.f_12490_, 1.0F));
        }
        if (ShipyardView.click(layout, this.state, at, mouseX, mouseY)) {
            return true;
        }
        if (at.equals("apply")) {
            PieceNetwork.toServer(new C2SShipLook(ship.m_19879_(), this.state.paint.clone(), this.state.flag.clone(), this.state.shipName,
                this.state.sailPaint.clone()));
        } else if (at.equals("name-save")) {
            this.saveName(ship);
        } else if (at.equals("close")) {
            Minecraft.m_91087_().m_91152_(null);
        } else if (at.startsWith("fit:") || at.startsWith("remove:")) {
            int row = Integer.parseInt(at.substring(at.indexOf(':') + 1));
            if (row < this.order.size()) {
                send(ship, at.startsWith("fit:") ? Shipwright.INSTALL : Shipwright.REMOVE, this.order.get(row), 0);
            }
        } else if (at.startsWith("craft:")) {
            // 5.1.8, 5.2.4: crafted into one's pack, set by hand on her squares
            int i = Integer.parseInt(at.substring(at.indexOf(':') + 1));
            if (i < this.state.furniture.size()) {
                int index = Dockyard.pieces().indexOf(Dockyard.piece(this.state.furniture.get(i).id()));
                if (index >= 0) {
                    ShipyardView.pressed(this.state, at);
                    send(ship, Shipwright.FURNISH, index, Shipwright.CRAFT);
                }
            }
        } else if (at.startsWith("make:") || at.startsWith("press:")) {
            // 5.2.6, 6.6.3: carved in the workshop (make), or the Figurehead part's press: fitted, taken off or carved up (the server
            // checks it against her as she is)
            int i = Integer.parseInt(at.substring(at.indexOf(':') + 1));
            if (i < this.state.carvings.size()) {
                ShipyardView.Carve c = this.state.carvings.get(i);
                int index = com.hexhaki.piece.fleet.Figureheads.index(c.id());
                if (index >= 0) {
                    ShipyardView.pressed(this.state, at);
                    int press = at.startsWith("make:") ? com.hexhaki.piece.fleet.Figureheads.CARVE : c.press();
                    if (press != com.hexhaki.piece.fleet.Figureheads.CARVE) {
                        this.state.trial = null; // (fitted, taken off or carved up: she shows it as she now is)
                    }
                    send(ship, Shipwright.FIGUREHEAD, index, press);
                }
            }
        } else if (at.startsWith("cancel:")) {
            // 6.6.3: a piece taken out of one's workshop queue, its materials given back
            send(ship, Shipwright.CANCEL, Integer.parseInt(at.substring(7)), 0);
        } else if (at.startsWith("reshape:")) {
            // 5.5.4: her hull refitted to this shape (the server checks her way, her helm and guns, the room where she lies, the cost)
            this.state.shapeTrial = -1;
            send(ship, Shipwright.SHELL, Integer.parseInt(at.substring(8)), 0);
        } else if (at.startsWith("convert:")) {
            // 1.8.7: she made into that ship (the server checks the same)
            this.state.shipTrial = -1;
            send(ship, Shipwright.DESIGN, Integer.parseInt(at.substring(8)), 0);
        } else if (at.startsWith("rig:")) {
            send(ship, Shipwright.RIG, Integer.parseInt(at.substring(4)), 0);
        } else if (at.equals("family")) {
            send(ship, Shipwright.FAMILY, 0, 0); // 1.8.9: they move aboard her
        } else if (at.equals("mend")) {
            send(ship, Shipwright.MEND, 0, 0); // 5.4.1: her whole hull at once (the server checks it: never under fire)
        } else if (at.equals("upgrade")) {
            send(ship, Shipwright.UPGRADE, 0, 0);
            Minecraft.m_91087_().m_91152_(null);
        } else if (at.startsWith("option:")) {
            String[] parts = at.split(":");
            int row = Integer.parseInt(parts[1]);
            int choice = Integer.parseInt(parts[2]);
            if (row == this.state.liveryRow) {
                send(ship, Shipwright.LIVERY, choice, ship.sails); // 5.1.3: her livery, her sails as they are
            } else if (row == this.state.sailRow) {
                send(ship, Shipwright.LIVERY, ship.livery, choice);
            } else {
                send(ship, Shipwright.OPTION, ShipyardView.optionIndex(this.state, row), choice - 1);
            }
        }
        return true;
    }

    private static void send(FleetShip ship, int action, int a, int b) {
        PieceNetwork.toServer(new C2SShipyard(ship.m_19879_(), action, a, b));
    }

    /** Her name as typed sent (with her look as applied: a colour still being tried is not applied by it). */
    private void saveName(FleetShip ship) {
        if (this.state.nameText != null) {
            PieceNetwork.toServer(new C2SShipLook(ship.m_19879_(), this.state.appliedPaint.clone(), this.state.appliedFlag.clone(),
                ShipLook.cleanName(this.state.nameText), this.state.appliedSails.clone()));
            this.state.nameText = null;
        }
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        ShipyardView.wheel(this.layout(), this.state, delta, mouseX, mouseY);
        return true;
    }

    @Override
    public boolean m_7979_(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            ShipyardView.drag(this.layout(), this.state, mouseX, mouseY);
        }
        return true;
    }

    @Override
    public boolean m_6348_(double mouseX, double mouseY, int button) {
        ShipyardView.release(this.state);
        return true;
    }

    @Override
    public boolean m_5534_(char codePoint, int modifiers) {
        return ShipyardView.typed(this.state, codePoint);
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        String taken = ShipyardView.key(this.state, keyCode, (modifiers & 2) != 0);
        if ("name-save".equals(taken)) {
            FleetShip ship = this.ship();
            if (ship != null) {
                this.saveName(ship);
            }
        }
        return taken != null || super.m_7933_(keyCode, scanCode, modifiers);
    }

    @Override
    public void m_7861_() {
        // 5.0.5: closed: her own look again (a trial not applied is dropped)
        FleetShip ship = this.ship();
        if (ship != null) {
            ship.previewPaint = null;
            ship.previewFlag = null;
            ship.previewSails = null;
            ship.previewFigurehead = null; // 5.2.6
            ship.previewShell = null; // 5.5.4
            ship.previewDesign = null; // 1.8.7
        }
        DesignTrial.close();
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
