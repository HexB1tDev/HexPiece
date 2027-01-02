# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Yami Yami no Mi's animations (tools/style_anims.py's rig, as tools/mera_anims.py).

Writes src/main/resources/assets/hexhaki/player_animation/yami_<move>.json and their keyframes for client/npc/YamiPoses (StylePoser samples
them: the darkness comes out of the posed hands, client/yami/YamiFx). The dark is called with an open palm and obeys a closing fist: the
palm thrust out and the one aimed at snatched in (Black Vortex), held at the arm's length, and then the other fist through them, the slam,
or the squeeze; the palms pressed down at the ground (Black Hole); both arms thrown forward, or one raised to call it down (Liberation); the
arms folded in as the body sinks and thrown open as it rises (Sink); the arms spread in welcome (Devour); the ball crushed between both
hands (Singularity); the chest thrown open (The Dark Awakens); the open hand over the whole world, and the fist (Black World). Every beat
lands on the tick server/YamiMoves and its kin land it (yami/YamiClock). No clip keys a leg, the head, nor the body's place or pitch, and
nobody stoops: the back bends a few degrees at the most. None of them goes round: a held one is as long as it may be held.

Usage: python3 tools/yami_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble  # noqa: E402
from gura_anims import write_parts as write_arms  # noqa: E402
from pika_anims import write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, leg, mirror, p  # noqa: E402

# the palm thrust out at them, the other arm low behind for balance
PALM = p(rightArm=arm(-90, 2, 3, 0), leftArm=arm(20, 0, -18, -30), body={"yaw": 24, "bend": 1})
# somebody held up off the ground by the neck, at the arm's length
HELD = p(rightArm=arm(-121, 4, 0, 0), leftArm=arm(10, 0, -9, -14), body={"yaw": 16, "bend": -2})
LIMBS = ARMS + ("rightLeg", "leftLeg")
# the tick the kick lands on (yami/YamiClock.KICKS)
KICKS = 6
# the arm straight up, the hand open
SKY = p(rightArm=arm(-170, 0, -10, -2), leftArm=arm(-10, 0, -24, -18), body={"bend": -5, "yaw": 5})
# both palms pressed down at the ground, out from the hips
PRESSED = p(rightArm=arm(-30, 0, 34, -4), leftArm=mirror(arm(-30, 0, 34, -4)), body={"bend": 2})
# the arms thrown wide, the chest open
WELCOME = p(rightArm=arm(-38, 0, 66, -16), leftArm=mirror(arm(-38, 0, 66, -16)), body={"bend": -6})
# both hands round something before the chest
CUPPED = p(rightArm=arm(-72, -26, 4, -38), leftArm=mirror(arm(-72, -26, 4, -38)), body={"bend": 1})


def write_kick():
    """Let go of: the knee up, the sole planted on their chest on tick {KICKS} and driven on through it, then down again."""
    cocked = p(HELD, rightArm={"pitch": -112, "bend": -16}, leftArm=arm(-34, 0, -30, -52), rightLeg=leg(-92, 0, 112), leftLeg=leg(6, -2, 8), body={"yaw": 10, "bend": -5})
    drive = p(rightArm=arm(28, 0, 46, -34), leftArm=arm(-58, 0, -36, -52), rightLeg=leg(-124, 0, 0), leftLeg=leg(14, -3, 6), body={"yaw": -8, "bend": -15})
    write_parts("yami_kick", 24, [
        (0, "constant", p(HELD, rightLeg=leg(-20, 0, 30), leftLeg=leg(2, -1, 2))),
        (KICKS - 2, "outexpo", cocked),
        (KICKS - 1, "insine", p(cocked, rightLeg=leg(-98, 0, 118), body={"yaw": 14, "bend": -7})),
        (KICKS, "linear", drive),
        (KICKS + 1, "outexpo", p(drive, rightLeg={"pitch": -130}, body={"bend": -17})),
        (KICKS + 6, "outsine", p(drive, rightLeg={"pitch": -112, "bend": 10}, body={"bend": -12})),
        (24, "inoutsine", REST),
    ], "Yami Yami: Black Vortex: let go of, and kicked in the chest.", LIMBS)


def choked():
    """Whoever is held by the neck: hanging from it, all the strength gone out of them, the legs swinging a little."""
    def hang(s):
        return p(rightArm=arm(-4 + 3 * s, 0, 4, -6), leftArm=arm(-4 - 3 * s, 0, -4, -5), rightLeg=leg(1 + 4 * s, 1, 13), leftLeg=leg(1 - 4 * s, -1, 20), body={"bend": 0})
    beats = [(0, "constant", p(rightArm=arm(-64, 0, 14, -30), leftArm=arm(-58, 0, -14, -34), rightLeg=leg(-34, 3, 40), leftLeg=leg(-22, -3, 34), body={"bend": 5})),
             (5, "outsine", p(hang(1), rightLeg=leg(15, 2, 26), leftLeg=leg(10, -2, 30)))]
    for i, t in enumerate(range(12, 79, 11)):  # (swinging less and less)
        beats.append((t, "inoutsine", hang((-1 if i % 2 else 1) * (0.8 if t < 30 else 0.45))))
    write_parts("yami_choked", 78, beats, "Yami Yami: Black Vortex: held by the neck, the strength gone out of them.", LIMBS)


def freed():
    """Let go of in any other way than by the kick: the strength comes back into them."""
    hung = p(rightArm=arm(-4, 0, 4, -6), leftArm=arm(-4, 0, -4, -5), rightLeg=leg(1, 1, 13), leftLeg=leg(1, -1, 20), body={"bend": 0})
    write_parts("yami_freed", 8, [(0, "constant", hung), (8, "inoutsine", p(REST, rightLeg=leg(0, 0, 0), leftLeg=leg(0, 0, 0)))],
                "Yami Yami: Black Vortex: out of the hand that held them.", LIMBS)


def quiver(base, first, last, step, much):
    """{@code base} held against something that pulls: the arm shaking, the harder the longer."""
    right = base["rightArm"]
    return tremble(base, first, last, step, lambda b, s: p(b, rightArm={"pitch": right["pitch"] + 1.1 * much * s, "roll": right["roll"] + 1.6 * much * s},
                                                          body={"roll": 0.6 * much * s}))


def write(name, length, beats, text):
    write_arms("yami_" + name, length, beats, "Yami Yami: " + text, ARMS)


def vortex():
    write("reach", 12, [(0, "linear", REST), (1, "outsine", p(rightArm=arm(-40, -6, 14, -84), leftArm=arm(-8, 0, -14, -20), body={"yaw": -12})),
                        (3, "outback", PALM), (12, "inoutsine", PALM)], "Black Vortex: the open palm thrust out.")
    # the snatch: the hand shot out, closed, and hauled back to the shoulder with the whole back in it
    hauled = p(rightArm=arm(-58, -12, 20, -96), leftArm=arm(-46, 0, -12, -28), body={"yaw": -26, "bend": -4})
    write("rip", 24, [
        (0, "constant", p(PALM, rightArm={"pitch": -84, "bend": -16}, body={"yaw": 12})),
        (1, "outexpo", p(PALM, rightArm={"pitch": -92, "bend": 0}, body={"yaw": 30, "bend": 3})),
        (4, "outsine", p(PALM, rightArm={"pitch": -94, "bend": -3}, body={"yaw": 28, "bend": 1})),
        (8, "outexpo", hauled),
        (12, "outsine", p(hauled, rightArm={"pitch": -62, "bend": -88}, body={"yaw": -22, "bend": -2})),
        (24, "inoutsine", REST),
    ], "Black Vortex: somebody ripped out of where they stood and into the hand.")
    beats = [(0, "constant", PALM), (2, "outback", p(PALM, body={"yaw": 20, "bend": -3}))]
    held = p(PALM, leftArm=arm(-64, 30, -6, -44), body={"yaw": 18, "bend": -3})  # the left hand comes up to brace it
    beats += [(7, "outsine", held)] + quiver(held, 9, 58, 2, 1.3)
    write("vortex", 64, beats, "Black Vortex: the vortex held open before the palm, its pull in the arm.")
    write("close", 12, [(0, "constant", PALM), (2, "outexpo", p(PALM, rightArm=arm(-66, -6, 10, -58), body={"yaw": 8, "bend": 0})), (12, "inoutsine", REST)],
          "Black Vortex: the hand closed on nothing.")


def grip():
    # the hand shut on a throat as it arrives, and the arm driving them up off the ground
    shut = p(rightArm=arm(-88, 0, 2, -34), leftArm=arm(14, 0, -16, -34), body={"yaw": 14, "bend": -1})
    beats = [(0, "constant", shut), (2, "outexpo", p(shut, rightArm={"pitch": -94, "bend": -10}, body={"yaw": 18})), (8, "outback", HELD)]
    beats += quiver(HELD, 11, 74, 3, 0.45)
    write("grip", 78, beats, "Black Vortex: the caught taken by the neck and lifted off their feet.")
    # the knee drawn up to the chest while the hand still has them, then the heel driven through them, the back thrown away from it
    write_kick()
    write("punch", 16, [
        (0, "constant", p(rightArm=arm(-88, -8, 6, -30), leftArm=arm(-58, 0, -18, -104), body={"yaw": 30, "bend": -3})),
        (1, "outexpo", p(rightArm=arm(-20, 0, 18, -70), leftArm=arm(-92, -4, -2, 0), body={"yaw": -34, "bend": 5})),
        (6, "outsine", p(rightArm=arm(-14, 0, 20, -60), leftArm=arm(-88, -2, -2, -6), body={"yaw": -30, "bend": 3})),
        (16, "inoutsine", REST),
    ], "the other fist, black, through whoever is held.")
    write("slam", 18, [
        (0, "constant", p(HELD, rightArm=arm(-150, 0, -4, -18), body={"yaw": 4, "bend": -6})),
        (2, "outexpo", p(rightArm=arm(-46, 0, 6, -2), leftArm=arm(16, 0, -22, -40), body={"yaw": 22, "bend": 6})),
        (8, "outsine", p(rightArm=arm(-42, 0, 8, -6), leftArm=arm(10, 0, -20, -34), body={"yaw": 20, "bend": 4})),
        (18, "inoutsine", REST),
    ], "whoever is held driven into the ground.")


def hole():
    write("hole", 18, [
        (0, "linear", REST),
        (2, "outsine", p(rightArm=arm(-128, 0, 6, -40), leftArm=arm(-12, 0, -20, -24), body={"yaw": -8, "bend": -4})),
        (4, "outexpo", p(rightArm=arm(-40, 0, 6, 0), leftArm=arm(12, 0, -24, -30), body={"yaw": 16, "bend": 5})),
        (9, "outsine", p(rightArm=arm(-36, 0, 8, -3), leftArm=arm(8, 0, -22, -28), body={"yaw": 15, "bend": 4})),
        (18, "inoutsine", REST),
    ], "Black Hole: the palm brought down, and the ground opens.")
    beats = [(0, "linear", REST), (3, "outsine", p(rightArm=arm(-84, 0, 40, -50), leftArm=mirror(arm(-84, 0, 40, -50)), body={"bend": -4})), (6, "outexpo", PRESSED)]
    beats += tremble(PRESSED, 9, 82, 3, lambda b, s: p(b, rightArm={"roll": 34 + 1.6 * s}, leftArm={"roll": -34 - 1.6 * s}, body={"roll": 0.5 * s}))
    write("spread", 88, beats, "Black Hole: both palms pressed down at the ground, the dark running out from the feet.")
    shut = p(rightArm=arm(-78, -34, 0, -12), leftArm=mirror(arm(-78, -34, 0, -12)), body={"bend": 5})
    write("snap", 18, [(0, "constant", PRESSED), (4, "insine", p(rightArm=arm(-58, 20, 44, -16), leftArm=mirror(arm(-58, 20, 44, -16)), body={"bend": -3})),
                       (11, "inexpo", p(rightArm=arm(-66, 4, 26, -18), leftArm=mirror(arm(-66, 4, 26, -18)), body={"bend": -1})), (12, "outexpo", shut), (18, "inoutsine", REST)],
          "Black Hole: the hands brought together, and it snaps shut.")


def liberation():
    out = p(rightArm=arm(-90, -10, 4, 0), leftArm=mirror(arm(-90, -10, 4, 0)), body={"bend": 5})
    write("liberate", 22, [
        (0, "constant", p(rightArm=arm(24, 0, 26, -84), leftArm=mirror(arm(24, 0, 26, -84)), body={"bend": -6})),
        (1, "outexpo", out),
        # thrown back a little by all that goes out of them
        (4, "outsine", p(out, rightArm={"pitch": -96, "bend": -12}, leftArm={"pitch": -96, "bend": -12}, body={"bend": -4})),
        (10, "outsine", p(out, rightArm={"pitch": -86, "bend": -6}, leftArm={"pitch": -86, "bend": -6}, body={"bend": 1})),
        (22, "inoutsine", REST),
    ], "Liberation: both arms thrown forward, and everything swallowed comes out.")
    beats = [(0, "linear", REST), (2, "outsine", p(rightArm=arm(10, 0, 18, -70), body={"yaw": -8, "bend": 1})), (5, "outback", SKY)] + quiver(SKY, 8, 48, 3, 1.0)
    write("call", 52, beats, "Liberation: the arm raised, the Hoard gathering over the hand.")
    write("rain", 20, [
        (0, "constant", p(SKY, rightArm=arm(-182, 0, -12, -20), body={"bend": -7})),
        (2, "outexpo", p(rightArm=arm(-72, 4, 6, -2), leftArm=arm(20, 0, -20, -36), body={"yaw": 22, "bend": 5})),
        (9, "outsine", p(rightArm=arm(-58, 4, 8, -8), leftArm=arm(14, 0, -18, -30), body={"yaw": 20, "bend": 3})),
        (20, "inoutsine", REST),
    ], "Liberation: the arm brought down, and it falls out of the sky.")


def sink():
    folded = p(rightArm=arm(-52, -44, 6, -92), leftArm=mirror(arm(-50, -44, 6, -92)), body={"bend": 4})
    write("sink", 14, [(0, "linear", REST), (3, "outsine", folded), (14, "linear", folded)], "Sink: the arms folded in as it takes the body down.")
    write("rise", 18, [(0, "constant", folded), (2, "outexpo", p(rightArm=arm(-96, 0, 74, -8), leftArm=mirror(arm(-96, 0, 74, -8)), body={"bend": -7})),
                       (6, "outsine", p(rightArm=arm(-64, 0, 60, -14), leftArm=mirror(arm(-64, 0, 60, -14)), body={"bend": -4})), (18, "inoutsine", REST)],
          "Sink: up out of the ground, the arms thrown open.")


def devour():
    beats = [(0, "linear", REST), (2, "outback", WELCOME)] + tremble(WELCOME, 5, 19, 2, lambda b, s: p(b, body={"bend": -6 + 0.7 * s, "roll": 0.5 * s}))
    write("devour", 30, beats + [(30, "inoutsine", REST)], "Devour: the arms spread wide, the darkness standing open between them.")


def ball():
    pressed = p(rightArm=arm(-76, -38, 2, -24), leftArm=mirror(arm(-76, -38, 2, -24)), body={"bend": 3})
    thrown = p(rightArm=arm(-94, 6, 2, 0), leftArm=arm(18, 0, -20, -42), body={"yaw": 30, "bend": 5})
    beats = [(0, "linear", REST), (2, "outsine", p(CUPPED, rightArm={"yaw": 2}, leftArm={"yaw": -2}, body={"bend": -3})), (5, "outsine", CUPPED)]
    beats += tremble(pressed, 7, 11, 1, lambda b, s: p(b, rightArm={"roll": 2 + 2.2 * s}, leftArm={"roll": -2 - 2.2 * s}, body={"roll": 0.7 * s}))
    beats += [(13, "outsine", p(rightArm=arm(-52, -4, 20, -98), leftArm=arm(-58, 8, -8, -26), body={"yaw": -24, "bend": -3})), (14, "outexpo", thrown),
              (20, "outsine", p(thrown, rightArm={"pitch": -84, "bend": -8}, body={"yaw": 24, "bend": 2})), (32, "inoutsine", REST)]
    write("ball", 32, beats, "Singularity: the dark crushed between both hands into a ball, and thrown.")


def awaken():
    wrapped = p(rightArm=arm(-64, -46, 0, -80), leftArm=mirror(arm(-60, -46, 0, -80)), body={"bend": 5})
    burst = p(rightArm=arm(-52, 0, 84, -6), leftArm=mirror(arm(-52, 0, 84, -6)), body={"bend": -9})
    beats = [(0, "linear", REST), (4, "outsine", wrapped)]
    beats += tremble(wrapped, 6, 13, 1, lambda b, s: p(b, rightArm={"roll": 1.8 * s}, leftArm={"roll": -1.8 * s}, body={"roll": 0.8 * s, "bend": 5}))
    beats += [(15, "outexpo", burst), (22, "outsine", p(burst, rightArm={"roll": 72, "bend": -14}, leftArm={"roll": -72, "bend": -14}, body={"bend": -7})),
              (30, "inoutsine", p(burst, rightArm={"roll": 58, "bend": -20}, leftArm={"roll": -58, "bend": -20}, body={"bend": -5})), (42, "inoutsine", REST)]
    write("awaken", 42, beats, "The Dark Awakens: held in, and thrown open.")
    beats = [(0, "linear", REST), (3, "outsine", p(rightArm=arm(-46, 0, 24, -70), body={"yaw": -10, "bend": 1})), (8, "outback", SKY)] + quiver(SKY, 12, 118, 6, 0.6)
    write("world", 124, beats, "Black World: the open hand raised over all of it.")
    clenched = p(SKY, rightArm=arm(-162, 0, -4, -30), body={"bend": -7})
    beats = [(0, "constant", SKY), (3, "outsine", clenched)] + quiver(clenched, 5, 10, 1, 1.6)
    beats += [(12, "outexpo", p(rightArm=arm(-64, 0, 4, -30), leftArm=arm(18, 0, -22, -40), body={"yaw": 18, "bend": 6})),
              (22, "outsine", p(rightArm=arm(-56, 0, 6, -34), leftArm=arm(12, 0, -20, -32), body={"yaw": 16, "bend": 3})), (36, "inoutsine", REST)]
    write("fist", 36, beats, "Black World: the fist closed, and everything in it crushed.")


def main():
    vortex()
    grip()
    choked()
    freed()
    hole()
    liberation()
    sink()
    devour()
    ball()
    awaken()
    names = sorted(n for n in WRITTEN if n.startswith("yami_"))
    java_poses(names, "YamiPoses", "tools/yami_anims.py", "the Yami fruit's animations' keyframes, for the darkness in the hands")
    print(f"wrote {len(names)} Yami animations and their poses")


if __name__ == "__main__":
    main()
