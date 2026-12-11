# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Bakotsu's moves as a human (server/BakoMoves, server/BakoServer), played as their server times them:

  bako_awaken    Bakotsu Awakening: both arms flung down and out, palms to the ground, as the black summoning circle opens under the
                 body; held trembling while the bubble's film rises, then drawn in across the chest as it closes over the head
  bako_impact    Frozen Impact: the right arm drawn far back with the body turned away (the dash at 4), then swung out level across the
                 front as the frost bursts off it (at 6), held a moment, let down
  bako_rush      Phantom Rush: the body pitched forward, both arms swept back behind it (the rush at 4), held through the rush
  bako_rush_end  its end: the right arm swung out ahead as the body straightens, let down
  bako_rupture   Glacial Rupture: the right arm raised high over the head, the body leaning back under it, then brought down hard to the
                 ground ahead (at 8) as the ice erupts, held low, let back up
  bako_pulse     Underworld Pulse: both arms spread out from the sides, palms down, shaking harder as the cold gathers (20 ticks), then
                 thrown wide and up as it is let go, eased back

Only the body, the torso and the arms are keyed (no clip keys a leg or the head). Writes src/main/resources/assets/hexhaki/
player_animation/bako_*.json.

Usage: python3 tools/bako_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, mirror, p  # noqa: E402

TORSO0 = {"pitch": 0, "yaw": 0, "roll": 0}
REST0 = p(REST, torso=TORSO0)


def awaken():
    down = p(REST0, rightArm=arm(-28, -10, 34, -8), leftArm=mirror(arm(-28, -10, 34, -8)), body={"bend": 10})
    shut = p(REST0, rightArm=arm(-62, 58, 8, -96), leftArm=mirror(arm(-62, 58, 8, -96)), body={"bend": 14})
    beats = [(0, "linear", REST0), (3, "outexpo", down)]
    beats += tremble(down, 5, 11, 2, lambda b, s: p(b, rightArm={"roll": 34 + 2.0 * s}, leftArm={"roll": -34 - 2.0 * s}))
    beats += [(14, "outsine", shut), (30, "linear", shut), (38, "inoutsine", REST0)]
    write_parts("bako_awaken", 38, beats, "Bakotsu: Awakening: the arms flung down and out as the summoning circle opens, trembling as the"
                " bubble rises, drawn in across the chest as it closes.", ARMS)


def impact():
    back = p(REST0, rightArm=arm(42, 18, 20, -70), leftArm=arm(-48, 12, -12, -24), body={"yaw": -32, "bend": 8})
    swung = p(REST0, rightArm=arm(-84, -58, 10, -6), leftArm=arm(12, 0, -16, -12), body={"yaw": 28, "bend": 10})
    beats = [(0, "linear", REST0), (3, "outexpo", back), (4, "linear", back), (6, "outexpo", swung),
             (10, "outsine", p(swung, rightArm={"pitch": -78, "yaw": -64})), (18, "inoutsine", REST0)]
    write_parts("bako_impact", 18, beats, "Bakotsu: Frozen Impact: the right arm drawn far back, then swung out across the front as the"
                " frost bursts off it.", ARMS)


def rush():
    swept = p(REST0, rightArm=arm(58, 8, 26, -10), leftArm=mirror(arm(58, 8, 26, -10)), body={"bend": 24})
    beats = [(0, "linear", REST0), (4, "outexpo", swept), (14, "linear", swept)]
    write_parts("bako_rush", 14, beats, "Bakotsu: Phantom Rush: the body pitched forward, both arms swept back behind it through the rush.",
                ARMS, stop_extra=1)
    swung = p(REST0, rightArm=arm(-86, -40, 10, -8), leftArm=arm(30, 6, -18, -10), body={"yaw": 18, "bend": 6})
    beats = [(0, "constant", swept), (2, "outexpo", swung), (6, "outsine", p(swung, rightArm={"pitch": -80})),
             (14, "inoutsine", REST0)]
    write_parts("bako_rush_end", 14, beats, "Bakotsu: Phantom Rush's end: the right arm swung out ahead as the body straightens.", ARMS)


def rupture():
    high = p(REST0, rightArm=arm(-168, 8, -6, -10), leftArm=arm(-10, 0, -20, -16), body={"yaw": -8, "bend": -10},
             torso={"pitch": -8, "yaw": 0, "roll": 0})
    down = p(REST0, rightArm=arm(-40, -6, 12, -4), leftArm=arm(16, 0, -22, -14), body={"yaw": 10, "bend": 26})
    beats = [(0, "linear", REST0), (5, "outback", high), (7, "insine", p(high, rightArm={"pitch": -176})), (8, "outexpo", down),
             (14, "linear", down), (24, "inoutsine", REST0)]
    write_parts("bako_rupture", 24, beats, "Bakotsu: Glacial Rupture: the right arm raised high, then brought down hard to the ground"
                " ahead as the ice erupts.", ARMS)


def pulse():
    spread = p(REST0, rightArm=arm(-22, 0, 66, -6), leftArm=mirror(arm(-22, 0, 66, -6)), body={"bend": 6})
    flung = p(REST0, rightArm=arm(-70, 0, 96, -4), leftArm=mirror(arm(-70, 0, 96, -4)), body={"bend": -8},
              torso={"pitch": -14, "yaw": 0, "roll": 0})
    beats = [(0, "linear", REST0), (4, "outexpo", spread)]
    beats += tremble(spread, 6, 19, 1, lambda b, s: p(b, rightArm={"roll": 66 + 2.0 * s},
                                                       leftArm={"roll": -66 - 2.0 * s}, body={"bend": 6 + 1.2 * s}))
    beats += [(20, "linear", spread), (22, "outexpo", flung), (28, "linear", flung), (38, "inoutsine", REST0)]
    write_parts("bako_pulse", 38, beats, "Bakotsu: Underworld Pulse: the arms spread out, shaking as the cold gathers, then thrown wide"
                " as it is let go.", ARMS)


def main():
    awaken()
    impact()
    rush()
    rupture()
    pulse()
    names = sorted(n for n in WRITTEN if n.startswith("bako_"))
    print(f"wrote {len(names)} Bakotsu animations")


if __name__ == "__main__":
    main()
