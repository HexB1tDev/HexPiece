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
import com.hexhaki.piece.fleet.FleetShip;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;

/**
 * 1.8.7: another hull of a ship's size tried on her while the shipwright's menu shows it (ui/ShipyardView's Hull part,
 * FleetShip.previewDesign): a stand-in of that hull, never added to the world, drawn where she lies in her place, under her own flag, her
 * sails and anchor as hers are now. One stand-in at a time, let go with the menu ({@link #close}).
 */
final class DesignTrial {
    private static FleetShip standIn;
    private static String design = "";

    private DesignTrial() {
    }

    /** The hull {@code ship} is tried as drawn in her place; false where it could not be made (then she is drawn as she is). */
    static boolean draw(FleetShip ship, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        FleetShip other = of(ship);
        if (other == null || !(Minecraft.m_91087_().m_91290_().m_114382_(other) instanceof FleetRenderer renderer)) {
            return false;
        }
        other.place(ship.m_20185_(), ship.m_20186_(), ship.m_20189_(), ship.frame.yaw);
        other.before.set(ship.before);
        other.age = ship.age;
        other.sailShown = ship.sailShown;
        other.sailShownO = ship.sailShownO;
        other.anchorShown = ship.anchorShown;
        other.anchorShownO = ship.anchorShownO;
        other.sails = ship.sails;
        other.figurehead = ship.figurehead;
        other.flag = ship.drawnFlag();
        other.sailPaint = com.hexhaki.piece.fleet.SailPaint.carry(ship.type, ship.drawnSails(), other.type);
        renderer.drawn(other, partial, pose, buffers, light);
        return true;
    }

    private static FleetShip of(FleetShip ship) {
        if (standIn == null || !design.equals(ship.previewDesign) || standIn.m_9236_() != ship.m_9236_()) {
            close();
            if (!PieceEntities.FLEET.containsKey(ship.previewDesign)) {
                return null;
            }
            standIn = PieceEntities.FLEET.get(ship.previewDesign).get().m_20615_(ship.m_9236_());
            design = ship.previewDesign;
        }
        return standIn;
    }

    /** The stand-in let go, its painted texture with it. */
    static void close() {
        if (standIn != null) {
            ShipTextures.release(standIn.m_19879_());
        }
        standIn = null;
        design = "";
    }
}
