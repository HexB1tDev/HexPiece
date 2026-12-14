# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The SandWorm's moves as a human (server/WormMoves), played as their server times them:

  worm_attract   Abyssal Attraction: the right arm thrust out straight ahead, palm open, the body bowed a little over it and the left
                 arm braced back; out at once as the vortex opens (8 ticks), straining and trembling as it drags the cone in (to 28),
                 then shoved forward with the repulsive blast (at 28), the body rocked back, let down
  worm_fangs     Sandworm Fangs: the right arm whipped up high over the head, the body leaning back under it (4 ticks), then struck down
                 at the ground ahead (at 6) with the body bowed over it as the fangs burst out where it points, held low, let back up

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
    beats = [(0, "linear", REST0), (3, "outexpo", out), (7, "linear", out), (9, "outsine", strain)]
    beats += tremble(strain, 10, 25, 1, lambda b, s: p(b, rightArm={"pitch": -88 + 1.6 * s, "yaw": -4 + 1.2 * s},
                                                         body={"bend": 16 + 0.8 * s}))
    beats += [(26, "linear", strain), (28, "outexpo", shove), (33, "linear", shove), (42, "inoutsine", REST0)]
    write_parts("worm_attract", 42, beats, "SandWorm: Abyssal Attraction: the right arm thrust out ahead as the vortex opens and drags"
                " the cone in, then shoved forward with the repulsive blast.", ARMS)


def fangs():
    high = p(REST0, rightArm=arm(-170, 6, -6, -8), leftArm=arm(-14, 0, -22, -18), body={"yaw": -10, "bend": -12},
             torso={"pitch": -8, "yaw": 0, "roll": 0})
    down = p(REST0, rightArm=arm(-36, -6, 12, -4), leftArm=arm(18, 0, -24, -16), body={"yaw": 12, "bend": 30},
             torso={"pitch": 8, "yaw": 0, "roll": 0})
    beats = [(0, "linear", REST0), (4, "outback", high), (5, "insine", p(high, rightArm={"pitch": -178}, body={"bend": -16})),
             (6, "outexpo", down), (11, "linear", down), (13, "linear", p(down, body={"bend": 27})), (22, "inoutsine", REST0)]
    write_parts("worm_fangs", 22, beats, "SandWorm: Sandworm Fangs: the right arm whipped up high, then struck down at the ground"
                " ahead as the fangs burst out where it points.", ARMS)


def main():
    attract()
    fangs()
    names = sorted(n for n in WRITTEN if n.startswith("worm_"))
    print(f"wrote {len(names)} SandWorm animations")


if __name__ == "__main__":
    main()
