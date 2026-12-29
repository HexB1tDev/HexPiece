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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.Check;
import java.util.List;

/**
 * Where one is set on a ship's deck by her helm (FleetServer.deckSpot: /hp board, a hull traded up, a crewmate back aboard): on every hull,
 * in every shell, bare and with every slot fitted, the helm's own floor beside the wheel, standing free, never the deck below it.
 */
public final class HelmSpotTests {
    private HelmSpotTests() {
    }

    public static void main(String[] args) {
        DeckSolver solver = new DeckSolver();
        int seen = 0;
        for (String id : ShipTypes.IDS) {
            ShipType bare = ShipTypes.get(id);
            List<String> shells = new java.util.ArrayList<>(bare.shells.stream().map(ShipType.Shell::id).toList());
            if (shells.isEmpty()) {
                shells.add(ShipType.STANDARD_SHELL);
            }
            for (String shell : shells) {
                ShipType hull = ShipTypes.shelled(bare, shell);
                for (boolean full : new boolean[] {false, true}) {
                    ShipType t = full ? ShipTypes.fitted(hull, hull.slots.stream().map(ShipType.Slot::socket).toList()) : hull;
                    spot(solver, t, id + " in " + shell + (full ? ", every slot fitted" : ""));
                    seen++;
                }
            }
        }
        Check.that(seen >= 22, "every hull seen (" + seen + ")");
        Check.done("HelmSpotTests");
    }

    static void spot(DeckSolver solver, ShipType t, String name) {
        ShipType.Point helm = t.points.get("helm_control");
        Check.that(helm != null, name + ": a helm");
        double[] unbuilt = DeckNav.atHelm(t);
        double[] at = DeckNav.build(t).byHelm(t);
        Check.that(Math.abs(at[1] - helm.y()) < 0.3, name + ": set at " + at[1] + ", her helm's floor is " + helm.y());
        Check.that(Math.hypot(at[0] - helm.x(), at[2] - helm.z()) < 1.0, name + ": set " + at[0] + ", " + at[2] + " by her helm at " + helm.x() + ", "
            + helm.z());
        Check.that(solver.penetration(t, at[0], at[1], at[2], 0.3, 1.8) < 0.02, name + ": free to stand there");
        Check.that(Math.abs(unbuilt[1] - helm.y()) < 0.3, name + ": and at her helm's height while her paths are still being drawn");
    }
}
