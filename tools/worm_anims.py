# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The SandWorm's moves as a human (server/WormMoves), played as their server times them:

  worm_attract   Abyssal Attraction: the right arm thrust out straight ahead, palm open, the body bowed a little over it (the head
                 lowered with it) and the left arm braced back; held as the vortex charges (30 ticks), straining and trembling harder
                 as it drags the cone in (to 60), then shoved forward with the repulsive blast (at 60), the body rocked back, let down
  worm_rupture   Subterranean Rupture: the right arm raised high over the head, the body leaning back under it, held trembling as the
                 dark red energy gathers (40 ticks), then struck down to the ground ahead (at 40) with the body bowed over it, held low,
                 let back up

Only the body, the torso and the arms are keyed (no clip keys a leg or the head). Writes src/main/resources/assets/hexhaki/
player_animation/worm_*.json.

Usage: python3 tools/worm_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

TORSO0 = {"pitch": 0, "yaw": 0, "roll": 0}
REST0 = p(REST, torso=TORSO0)


def attract():
    out = p(REST0, rightArm=arm(-90, -6, 4, -4), leftArm=arm(34, 10, -18, -26), body={"yaw": 10, "bend": 12},
            torso={"pitch": 6, "yaw": 0, "roll": 0})
    strain = p(out, rightArm=arm(-88, -4, 6, -10), body={"yaw": 12, "bend": 16})
    shove = p(REST0, rightArm=arm(-96, -10, 2, 0), leftArm=arm(40, 12, -20, -30), body={"yaw": 16, "bend": -4},
              torso={"pitch": -6, "yaw": 0, "roll": 0})
    beats = [(0, "linear", REST0), (5, "outexpo", out), (29, "linear", out), (32, "outsine", strain)]
    beats += tremble(strain, 34, 57, 1, lambda b, s: p(b, rightArm={"pitch": -88 + 1.6 * s, "yaw": -4 + 1.2 * s},
                                                         body={"bend": 16 + 0.8 * s}))
    beats += [(58, "linear", strain), (60, "outexpo", shove), (66, "linear", shove), (78, "inoutsine", REST0)]
    write_parts("worm_attract", 78, beats, "SandWorm: Abyssal Attraction: the right arm thrust out ahead and held as the vortex charges"
                " and drags the cone in, then shoved forward with the repulsive blast.", ARMS)


def rupture():
    high = p(REST0, rightArm=arm(-170, 6, -6, -8), leftArm=arm(-14, 0, -22, -18), body={"yaw": -10, "bend": -12},
             torso={"pitch": -8, "yaw": 0, "roll": 0})
    down = p(REST0, rightArm=arm(-36, -6, 12, -4), leftArm=arm(18, 0, -24, -16), body={"yaw": 12, "bend": 30},
             torso={"pitch": 8, "yaw": 0, "roll": 0})
    beats = [(0, "linear", REST0), (6, "outback", high)]
    beats += tremble(high, 10, 35, 2, lambda b, s: p(b, rightArm={"pitch": -170 + 1.5 * s, "roll": -6 + 1.5 * s}))
    beats += [(36, "linear", high), (39, "insine", p(high, rightArm={"pitch": -178}, body={"bend": -16})), (40, "outexpo", down),
              (47, "linear", down), (58, "inoutsine", REST0)]
    write_parts("worm_rupture", 58, beats, "SandWorm: Subterranean Rupture: the right arm raised high as the energy gathers, then struck"
                " down to the ground ahead as the rupture runs out.", ARMS)


def main():
    attract()
    rupture()
    names = sorted(n for n in WRITTEN if n.startswith("worm_"))
    print(f"wrote {len(names)} SandWorm animations")


if __name__ == "__main__":
    main()
