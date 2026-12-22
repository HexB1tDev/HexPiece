# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
Gear 5 with a storm's lightning in its hands (gear/BoltClock): the body's clips, written here.

Writes src/main/resources/assets/hexhaki/player_animation/nika_bolt_<part>.json in tools/style_anims.py's conventions. Unlike an attack
clip these key every part: the body flies, and client/gear/BoltFx turns the whole of it along its way (the head leading).
<ul>
  nika_bolt_leap (BoltClock.GRAB ticks and held): the crouch, the leap, both hands reaching out for the bolt.
  nika_bolt_hold (looping): straight out from both hands closed on the bolt, the legs loose.
  nika_bolt_dash (BoltClock.COIL ticks and held): coiled, then straight as an arrow, both fists ahead.
  nika_bolt_land: thrown open by the blast, floating down loose.
</ul>

Usage: python3 tools/nika_bolt_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import style_anims  # noqa: E402
from style_anims import OUT, arm, leg, p, write  # noqa: E402

# gear/BoltClock's beats
CROUCH = 5
GRAB = 21
COIL = 3

STAND = p(rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4), rightLeg=leg(0, 1, 2), leftLeg=leg(0, -1, 2))
# both hands closed on it over the head, the elbows a little loose, the head back to look along the arms
HELD = p(body={"bend": -5}, head={"pitch": -10}, rightArm=arm(-172, 0, 5, -8), leftArm=arm(-172, 0, -5, -8), rightLeg=leg(7, 3, 10),
         leftLeg=leg(-4, -3, 16))


def leap():
    coil = p(body={"bend": 26, "y": -3.2}, head={"pitch": -34}, rightArm=arm(46, 0, 14, -14), leftArm=arm(46, 0, -14, -14),
             rightLeg=leg(-34, 4, 58), leftLeg=leg(-20, -4, 50))
    thrown = p(body={"bend": -10}, head={"pitch": -30}, rightArm=arm(-150, 0, 20, -10), leftArm=arm(-138, 0, -24, -18), rightLeg=leg(16, 3, 8),
               leftLeg=leg(-26, -3, 46))
    reaching = p(body={"bend": -8}, head={"pitch": -36}, rightArm=arm(-164, 0, 17, -4), leftArm=arm(-164, 0, -17, -4), rightLeg=leg(12, 4, 20),
                 leftLeg=leg(2, -4, 34))
    beats = [(0, "linear", STAND), (CROUCH - 1, "outquad", coil), (CROUCH, "linear", coil), (CROUCH + 4, "outcubic", thrown),
             (GRAB - 3, "inoutsine", reaching), (GRAB, "outback", HELD)]
    write("nika_bolt_leap", GRAB, beats, "Gear 5 and the lightning: the leap to its middle, both hands reaching for it.", stop_extra=8)


def hold():
    def kick(s):
        return p(body={"bend": -5 + 1.5 * s}, head={"pitch": -10}, rightArm=arm(-172, 0, 5 + s, -8), leftArm=arm(-172, 0, -5 + s, -8),
                 rightLeg=leg(1.5 + 5.5 * s, 3, 13 - 5 * s), leftLeg=leg(1.5 - 5.5 * s, -3, 13 + 5 * s))
    beats = [(0, "inoutsine", kick(1)), (6, "inoutsine", kick(-1)), (12, "inoutsine", kick(1))]
    write("nika_bolt_hold", 12, beats, "Gear 5 and the lightning: straight out from it, held by both hands.", stop_extra=0)
    path = os.path.join(OUT, "nika_bolt_hold.json")
    with open(path, encoding="utf-8") as handle:
        data = json.load(handle)
    data["emote"]["isLoop"] = True
    data["emote"]["stopTick"] = data["emote"]["endTick"]
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def dash():
    coil = p(body={"bend": 14}, head={"pitch": -30}, rightArm=arm(-128, 0, 14, -58), leftArm=arm(-128, 0, -14, -58), rightLeg=leg(-26, 3, 52),
             leftLeg=leg(-18, -3, 44))
    arrow = p(body={"bend": -4}, head={"pitch": -46}, rightArm=arm(-178, 0, 3, 0), leftArm=arm(-178, 0, -3, 0), rightLeg=leg(4, 2, 3),
              leftLeg=leg(2, -2, 5))
    beats = [(0, "linear", HELD), (COIL - 1, "outquad", coil), (COIL + 1, "outcubic", arrow), (COIL + 4, "linear", arrow)]
    write("nika_bolt_dash", COIL + 4, beats, "Gear 5 and the lightning: let go, straight as an arrow behind both fists.", stop_extra=60)


def land():
    arrow = p(body={"bend": -4}, head={"pitch": -46}, rightArm=arm(-178, 0, 3, 0), leftArm=arm(-178, 0, -3, 0), rightLeg=leg(4, 2, 3),
              leftLeg=leg(2, -2, 5))
    opened = p(body={"bend": -12}, head={"pitch": -14}, rightArm=arm(-60, 0, 74, -14), leftArm=arm(-52, 0, -80, -18), rightLeg=leg(-24, 14, 34),
               leftLeg=leg(14, -14, 26))
    loose = p(body={"bend": 4}, head={"pitch": 6}, rightArm=arm(-18, 0, 34, -16), leftArm=arm(-14, 0, -36, -18), rightLeg=leg(-12, 6, 22),
              leftLeg=leg(6, -6, 16))
    beats = [(0, "linear", arrow), (5, "outcubic", opened), (14, "inoutsine", loose), (30, "inoutsine", STAND)]
    write("nika_bolt_land", 30, beats, "Gear 5 and the lightning: thrown open by the blast, then loose.", stop_extra=6)


def main():
    leap()
    hold()
    dash()
    land()
    for name in style_anims.WRITTEN:
        print("wrote", name)


if __name__ == "__main__":
    main()
