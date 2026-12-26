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

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Shipyard;
import com.hexhaki.piece.network.C2SShipwright;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CShipwright;
import com.hexhaki.piece.server.ShipyardServer;
import com.hexhaki.piece.ui.CounterView;
import com.hexhaki.piece.ui.CreationView;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;

/**
 * The shipwright's counter (ui/CounterView draws it; server/ShipwrightServer fills it, network/S2CShipwright, and answers it,
 * network/C2SShipwright). In its stage the hull itself turns: the ship picked, one's own ship as she is (her paint, her fittings, her
 * rig), or her line's next hull, drawn by her own GeckoLib renderer (client/fleet/FleetRenderer.menu) slowly turning, a drag on the stage
 * turns her by hand. If she cannot be drawn, the view's sketch stands in; while a part's recipe is on the stage she is not drawn. Refit
 * opens the hammer's menu (client/fleet/ShipyardScreen) for her at the dock.
 */
public final class CounterScreen extends Screen {
    /** How fast she turns on her own (degrees a second), her tilt toward the eye, how long a turn by hand holds. */
    static final float TURN = 18.0F;
    static final float TILT = -22.0F;
    static final long HELD_MS = 3000L;

    private final CounterView.State state = new CounterView.State();
    private S2CShipwright data;
    private final long openedAt = System.currentTimeMillis();
    /** The hulls drawn for the stage (never added to the world), by type. */
    private final Map<String, FleetShip> stand = new HashMap<>();
    private float yaw = 210.0F;
    private long turnedAt;
    private double lastDragX = Double.NaN;
    private long lastFrame = System.currentTimeMillis();
    /** Whether the hammer's menu took the counter's place (the shipwright stays by for it). */
    private boolean refitting;

    CounterScreen(S2CShipwright data) {
        super(Component.m_237113_("Shipwright"));
        this.data = data;
    }

    /** The server's word: the counter opened, or told again after an action. */
    public static void accept(S2CShipwright message) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ instanceof CounterScreen open && open.data.npc() == message.npc()) {
            open.data = message;
            return;
        }
        mc.m_91152_(new CounterScreen(message));
    }

    void said(com.hexhaki.piece.network.S2CYardWord message, double clock) {
        this.state.word.say(message.text(), message.refused(), clock);
    }

    private CreationView.Layout layout() {
        return CounterView.layout(this.f_96543_, this.f_96544_);
    }

    private FleetShip own() {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level != null && this.data.ship() >= 0 && level.m_6815_(this.data.ship()) instanceof FleetShip s && s.m_6084_() ? s : null;
    }

    private void fill() {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        FleetShip ship = this.own();
        S2CShipwright d = this.data;
        CounterView.fill(this.state, d.keeper(), d.hulls(), d.berthWhy(), ship == null ? -1 : ship.m_19879_(), ship == null ? null : ship.type,
            ship == null ? "" : ship.name, d.condition(),
            ship == null && d.shipWhy().isEmpty() ? "She is out of sight" : d.shipWhy(), d.nextWhy(), p != null && p.m_150110_().f_35937_, material -> p == null ? 0 : ShipyardServer.count(p.m_150109_(), material));
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.fill();
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        CreationView.Layout layout = this.layout();
        long now = System.currentTimeMillis();
        this.state.clock = now / 1000.0;
        if (now - this.turnedAt > HELD_MS) {
            this.yaw += TURN * Math.min(0.1F, (now - this.lastFrame) / 1000.0F);
        }
        this.lastFrame = now;
        CounterView.draw(canvas, layout, this.state, CounterView.at(layout, this.state, mouseX, mouseY), (now - this.openedAt) / 1000.0);
        this.state.drawn = this.drawShip(graphics, CounterView.stage(layout));
    }

    /** The staged hull drawn turning in the stage (false if there is none, or she could not be drawn). */
    private boolean drawShip(GuiGraphics graphics, int[] st) {
        String id = this.state.staged;
        if (id == null || id.isEmpty()) {
            return false;
        }
        FleetShip ship = this.state.tab == CounterView.REFIT || this.state.tab == CounterView.NEXT && id.equals(this.state.shipType)
            ? this.own() : null;
        if (ship == null || !ship.type.bare.id.equals(id)) {
            ship = this.standIn(id);
            if (ship != null) {
                // shown as she sails: her sails set and filling, her anchor home, her flags flying (her clips' time runs on)
                ship.sailShown = 1.0F;
                ship.sailShownO = 1.0F;
                ship.anchorShown = 0.0F;
                ship.anchorShownO = 0.0F;
                ship.age = (int) ((System.currentTimeMillis() - this.openedAt) / 50L);
            }
        }
        if (ship == null || !(Minecraft.m_91087_().m_91290_().m_114382_(ship) instanceof FleetRenderer renderer)) {
            return false;
        }
        double[] box = ship.type.bare.box(); // her model's own extent: her mast tops and bowsprit in the frame
        double length = Math.max(1.0, box[5] - box[2]);
        double height = Math.max(1.0, box[4] - box[1]);
        double tilt = Math.toRadians(-TILT);
        float scale = (float) Math.min((st[2] - st[0]) * 0.9 / length,
            (st[3] - st[1] - 16) * 0.88 / (height * Math.cos(tilt) + length * Math.sin(tilt)));
        PoseStack pose = graphics.m_280168_();
        graphics.m_280588_(st[0], st[1], st[2], st[3] - 13);
        boolean drawn = false;
        pose.m_85836_();
        try {
            pose.m_85837_((st[0] + st[2]) / 2.0, (st[1] + st[3] - 13) / 2.0, 220.0);
            pose.m_85841_(scale, scale, -scale);
            pose.m_252781_(Axis.f_252403_.m_252977_(180.0F));
            pose.m_252781_(Axis.f_252529_.m_252977_(TILT));
            pose.m_252781_(Axis.f_252436_.m_252977_(this.yaw));
            pose.m_85837_(-(box[0] + box[3]) / 2.0, -(box[1] + box[4]) / 2.0, -(box[2] + box[5]) / 2.0);
            Lighting.m_166384_();
            MultiBufferSource.BufferSource buffers = graphics.m_280091_();
            renderer.menu(ship, pose, buffers, 0xF000F0);
            graphics.m_280262_();
            drawn = true;
        } catch (RuntimeException | LinkageError failure) {
            com.hexhaki.piece.Guard.failed(failure, "CounterScreen.drawShip");
        } finally {
            pose.m_85849_();
            Lighting.m_84931_();
            graphics.m_280618_();
        }
        return drawn;
    }

    /** A hull of {@code id} for the stage only (made once; never added to the world). */
    private FleetShip standIn(String id) {
        FleetShip ship = this.stand.get(id);
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (ship == null && level != null && PieceEntities.FLEET.containsKey(id)) {
            ship = PieceEntities.FLEET.get(id).get().m_20615_(level);
            if (ship != null) {
                ship.place(0.0, 0.0, 0.0, 0.0);
                this.stand.put(id, ship);
            }
        }
        return ship;
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        CreationView.Layout layout = this.layout();
        String at = CounterView.at(layout, this.state, mouseX, mouseY);
        if (at == null) {
            return false;
        }
        if (CounterView.click(this.state, at)) {
            return true;
        }
        int npc = this.data.npc();
        switch (at) {
            case "close" -> Minecraft.m_91087_().m_91152_(null);
            case "stage" -> {
                this.lastDragX = mouseX;
                this.turnedAt = System.currentTimeMillis();
            }
            case "build" -> {
                if (CounterView.enabled(this.state, at)) {
                    PieceNetwork.toServer(new C2SShipwright(npc, Shipyard.BUILD, this.state.pick)); // the server's own list, in its order
                }
            }
            case "hammer" -> {
                if (CounterView.enabled(this.state, at)) {
                    PieceNetwork.toServer(new C2SShipwright(npc, Shipyard.HAMMER, 0));
                }
            }
            case "next" -> {
                if (CounterView.enabled(this.state, at)) {
                    PieceNetwork.toServer(new C2SShipwright(npc, Shipyard.TRADE_UP, this.state.ship));
                }
            }
            case "refit" -> {
                if (this.state.ship >= 0) {
                    this.refitting = true;
                    PieceNetwork.toServer(new C2SShipwright(npc, Shipyard.REFIT, this.state.ship)); // the shipwright held by
                    ShipyardScreen.open(this.state.ship);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean m_7979_(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!Double.isNaN(this.lastDragX)) {
            this.yaw += (float) (mouseX - this.lastDragX) * 1.2F;
            this.lastDragX = mouseX;
            this.turnedAt = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    @Override
    public boolean m_6348_(double mouseX, double mouseY, int button) {
        this.lastDragX = Double.NaN;
        return false;
    }

    @Override
    public void m_7861_() {
        this.stand.clear();
        if (!this.refitting) {
            PieceNetwork.toServer(new C2SShipwright(this.data.npc(), Shipyard.LEAVE, 0)); // closed: the shipwright free to go
        }
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
