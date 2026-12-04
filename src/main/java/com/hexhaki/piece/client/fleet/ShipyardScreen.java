package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Shipwright;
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
            p.m_5661_(Component.m_237113_("Stand on or near your ship to work on her"), true);
            return;
        }
        mc.m_91152_(new ShipyardScreen(ship.m_19879_()));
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
        List<Integer> rows = ShipyardView.fill(this.state, ship.type.bare, ship.rig, ship.installed, ship.options,
            ship.maxHealth <= 0 ? 0.0F : ship.health / ship.maxHealth, p != null && p.m_150110_().f_35937_, ship.sinkTicks > 0, manned,
            material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material));
        this.order.clear();
        this.order.addAll(rows);
        this.state.scroll = Math.max(0, Math.min(ShipyardView.maxScroll(this.layout(), this.state), this.state.scroll));
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        FleetShip ship = this.ship();
        if (ship == null) {
            Minecraft.m_91087_().m_91152_(null);
            return;
        }
        this.fill(ship);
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
            return false;
        }
        if (ShipyardView.click(layout, this.state, at)) {
            return true;
        }
        if (at.equals("close")) {
            Minecraft.m_91087_().m_91152_(null);
        } else if (at.startsWith("fit:") || at.startsWith("remove:")) {
            int row = Integer.parseInt(at.substring(at.indexOf(':') + 1));
            if (row < this.order.size()) {
                send(ship, at.startsWith("fit:") ? Shipwright.INSTALL : Shipwright.REMOVE, this.order.get(row), 0);
            }
        } else if (at.startsWith("rig:")) {
            send(ship, Shipwright.RIG, Integer.parseInt(at.substring(4)), 0);
        } else if (at.equals("upgrade")) {
            send(ship, Shipwright.UPGRADE, 0, 0);
            Minecraft.m_91087_().m_91152_(null);
        } else if (at.startsWith("option:")) {
            String[] parts = at.split(":");
            send(ship, Shipwright.OPTION, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]) - 1);
        }
        return true;
    }

    private static void send(FleetShip ship, int action, int a, int b) {
        PieceNetwork.toServer(new C2SShipyard(ship.m_19879_(), action, a, b));
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        ShipyardView.click(this.layout(), this.state, delta > 0 ? "up" : "down");
        return true;
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
