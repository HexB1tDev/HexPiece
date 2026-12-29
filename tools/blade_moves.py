# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The katanas' and the sabers' moves: every cut, draw, stance and right click of the two, choreographed on tools/sword_anims.py's rig
and solver (the blade goes where the beats say, the right arm and the wrist are solved for it).

Two schools, one timing (the hits land on the very ticks sword/SwordMove opens its windows):
- the katana (iaido): the hips turn into each cut, the arm is thrown out straight through it, and the blade runs on past the foe into the
  next cut's coil, so a string is one line from the first cut to the last. The free hand counters, aims, or works the saya.
- the saber (a fencer's): side on, the right shoulder to the foe, the free arm raised behind for balance; every cut opens with a turn of
  the wrist (a moulinet) and whips. Its right click is a flurry: broad cuts crossing one another, one every four ticks, for as long as it
  is held.

No clip here keys a leg or the head, nor the body's place, height or pitch: the legs walk, the head looks, and only the hips' turn (under
30 degrees), a small lean and the arms are the clip's.

Called by tools/sword_anims.py build(); not run by itself.
"""
import broad as br
import sword_anims as sa
from broad import K
from sword_anims import Beat, D, H, Move, b, held, noto, reach_beat, unit

import numpy as np

# what a clip keys: the hips' turn, lean and tilt, both arms, the wrist, the saya
KEYED = {k: v for k, v in sa.WRITE_PARTS.items() if k not in ("head", "rightLeg", "leftLeg", "torso")}
KEYED["body"] = ("yaw", "roll", "bend")
LEGS = {}   # the game's own

# --- the free arm ---------------------------------------------------------------------------------------------------------------
REST = {"pitch": 6.0, "yaw": 0.0, "roll": -8.0, "bend": -10.0}
AIM = {"pitch": -62.0, "yaw": 6.0, "roll": -10.0, "bend": -24.0}      # out in front, sighting along the hand
BACK = {"pitch": 46.0, "yaw": 0.0, "roll": -28.0, "bend": -10.0}      # thrown back as the cut goes out
WIDE = {"pitch": -14.0, "yaw": 0.0, "roll": -62.0, "bend": -16.0}     # out to the side
TUCK = dict(sa.L_TUCK)
FENCE = {"pitch": 26.0, "yaw": 0.0, "roll": -74.0, "bend": -58.0}     # the fencer's: raised out behind
FLUNG = {"pitch": 40.0, "yaw": 0.0, "roll": -58.0, "bend": -8.0}      # straightened back out of it as a lunge goes in


def beat(tick, easing, blade, left, yaw=0.0, bend=0.0, roll=0.0, **kw):
    return b(tick, easing, blade, left, {"yaw": yaw, "bend": bend, "roll": roll}, LEGS, {}, **kw)


def home(tick, easing="inoutsine", yaw=None, bend=2.0):
    """The guard: where a string starts and the blade comes to rest."""
    yaw = (10.0 if saber() else -6.0) if yaw is None else yaw
    return beat(tick, easing, held(*sa.PROFILE.home), dict(REST), yaw, bend)


def saber():
    return sa.PROFILE is sa.SABER


def record(name, duration, beats, description, **kw):
    return sa.write(Move(name, duration, beats, description, parts=KEYED, **kw))


# --- the broad cuts (tools/broad.py): the arm thrown out nearly straight through one tilted plane, from behind the body on one side to
# behind it on the other. K(tick, the arm's place round, the blade's, the plane's lean, the hips' turn, the lean, ...) ----------------------
def arc(name, keys, edge, end, text, cuts, **kw):
    move = record(name, end, [home(0, "linear"), home(end)], text, cuts=cuts, ground=kw.get("floor", True))
    guard = (np.array(sa.PROFILE.home[0], float), unit(sa.PROFILE.home[1]), unit(sa.PROFILE.home[2]), br.HILT,
             {"yaw": 10.0 if saber() else -6.0, "bend": 2.0}, br.EASY)
    move.arc = br.Arc(move.name, keys, edge, end, guard, cuts, text, **kw)
    return move.arc


def leftward():
    """The free arm while a cut is wound up behind the left shoulder: thrown out and back, clear of the blade that lies along it."""
    return 28.0, 0.0, -68.0, -8.0


def winding(free):
    """The free arm while a cut is wound up: a fencer's is raised behind, a swordsman's aims."""
    return br.FENCE if saber() else free


def strings():
    """The standing string: seven cuts, each taken up from where the last one ran out."""
    f = saber()
    # a fencer turns less and lets the wrist carry the blade further round behind
    r, t, w = (-34.0, 34.0, 14.0) if f else (-44.0, 42.0, 0.0)
    aim, back, wide = winding(br.AIM), br.BACK, br.WIDE
    kesa = arc("sword_kesa", [
        K(0, 60, 80, 30, -6, free=aim), K(3, 126, 200 + w, 44, r, -4, free=aim), K(4, 116, 160, 44, r + 8, -3, free=aim),
        K(5, 40, 30, 42, 0, 2, free=wide), K(6, -36, -78, 40, t - 12, 5, free=back), K(7, -60, -118, 36, t, 5, free=back),
        K(9.5, -63, -124, 34, t + 1, 5, free=back)], br.LEFT, 14,
        "The kesa cut: from high behind the right shoulder down across to behind the left hip, the arm thrown out all the way.", ((5, 6),))
    gyaku = arc("sword_gyaku_kesa", [
        K(0, -63, -124, 34, t + 1, 5, free=back), K(3, -60, -150, -42, t + 4, -3, free=leftward(), rise=8.0), K(4, -54, -128, -42, t - 4, -2, free=leftward(), rise=4.0),
        K(5, 6, -6, -42, 6, 2, free=wide, rise=-34.0), K(6, 76, 96, -40, r + 12, 4, free=back), K(7, 104, 146, -38, r + 2, 5, free=back),
        K(9.5, 108, 154, -38, r, 5, free=back)], [(0, br.LEFT), (3, br.RIGHT)], 14,
        "The reverse kesa: from high behind the left shoulder down across to behind the right hip.", ((5, 6),), begin=kesa.held(9), first=(0.0, 0.5))
    yoko = arc("sword_yoko", [
        K(0, 108, 154, -38, r, 5, free=back), K(3, 130, 202 + w, 10, r, 0, free=aim), K(4, 120, 158, 10, r + 8, 1, free=aim),
        K(5, 44, 32, 7, -4, 3, free=wide), K(6, -34, -76, 3, t - 12, 4, free=back), K(7, -61, -120, 0, t, 4, free=back),
        K(9, -64, -128, 0, t + 1, 4, free=back, rise=5.0)], [(0, br.RIGHT), (3, br.LEFT)], 13,
        "The horizontal cut: from behind the right side flat round to behind the left, the hips unwound through it.", ((5, 6),),
        begin=gyaku.held(9), first=(0.0, 0.5))
    gyaku_yoko = arc("sword_gyaku_yoko", [
        K(0, -65, -128, 0, t + 1, 4, free=back), K(3, -64, -156, -8, t + 4, 0, free=leftward(), rise=8.0), K(4, -57, -128, -8, t - 4, 1, free=leftward(), rise=6.0),
        K(5, 6, -4, -5, 6, 2, free=wide), K(6, 80, 100, 0, r + 12, 3, free=wide), K(7, 112, 158, 4, r + 2, 3, free=back),
        K(9, 116, 168, 4, r, 3, free=back)], [(0, br.LEFT), (3, br.RIGHT)], 13,
        "The return cut: from behind the left side flat round to behind the right, the arm thrown out.", ((5, 6),),
        begin=yoko.held(9), first=(0.0, 0.5))
    tsuki = arc("sword_tsuki", [
        K(0, -128, 4, 84, r, 2, 7.6, free=aim), K(3, -132, 3, 84, r, 2, 7.6, free=aim), K(4, -128, 2, 84, r + 4, 2, 7.6, free=aim),
        K(5, -42, 0, 86, 14, 4, 8.0, free=wide), K(6, -3, 0, 88, t + 2, 6, 8.4, free=back), K(7, 0, 0, 88, t + 6, 6, 8.4, free=back),
        K(9.5, 0, 0, 88, t + 6, 6, 8.4, free=back)], br.LEFT, 14,
        "The thrust: drawn back past the hip and driven in, the shoulder thrown behind it, the arm and the blade one line.", ((5, 7),),
        begin=gyaku_yoko.held(9), first=(0.0, 3.0))
    rising = arc("sword_kiriage", [
        K(0, -66, -140, 46, t + 2, 5, free=aim), K(3, -68, -156, 46, t + 4, 6, free=leftward()), K(4, -59, -126, 46, t - 4, 5, free=leftward()),
        K(5, 6, -6, 46, 4, 1, free=wide), K(6, 74, 92, 46, r + 14, -3, free=back), K(7, 100, 146, 48, r + 4, -5, free=back),
        K(9.5, 104, 154, 48, r + 2, -5, free=back)], br.RIGHT, 14,
        "The rising cut: from low behind the left knee up across to high behind the right shoulder.", ((5, 6),),
        begin=tsuki.held(9), first=(0.0, 3.0))
    arc("sword_makko", [
        K(0, 92, 150, 82, -14, -4, free=aim), K(4, 104, 196, 82, -18, -7, free=aim), K(6, 110, 220 + w * 0.5, 82, -20, -9, free=aim),
        K(7, 62, 84, 86, -4, -2, free=wide), K(8, 6, -18, 90, 14, 5, free=back), K(9, -12, -42, 90, 20, 6, free=back),
        K(12.5, -13, -44, 90, 21, 6, free=back)], br.LEFT, 17,
        "The heaven splitter, the finisher: from behind the back up over the head and straight down through the centre.", ((7, 8),),
        begin=rising.held(9), first=(0.0, 4.0))


def running():
    """The two cuts on the move: the hips drive them, the legs run on."""
    f = saber()
    r, t, w = (-34.0, 34.0, 14.0) if f else (-46.0, 42.0, 0.0)
    aim = winding(br.AIM)
    step = arc("sword_advancing_cut", [
        K(0, 70, 90, 16, -10, free=aim), K(3, 130, 204 + w, 20, r, 2, free=aim), K(4, 120, 160, 20, r + 8, 3, free=aim),
        K(5, 42, 30, 18, -2, 5, free=br.WIDE), K(6, -36, -80, 14, t - 12, 6, free=br.BACK), K(7, -62, -122, 10, t, 6, free=br.BACK),
        K(9, -66, -130, 10, t + 1, 6, free=br.BACK)], br.LEFT, 13,
        "The advancing cut: from behind the right side all the way across at the end of a long step.", ((5, 6),))
    arc("sword_pivot_cut", [
        K(0, -66, -130, 10, t + 1, 6, free=br.BACK), K(3, -65, -160, -6, t + 8, 2, free=leftward(), rise=8.0), K(4, -61, -152, -6, t + 6, 2, free=leftward(), rise=6.0),
        K(5.5, -10, -40, -5, 16, 3, free=br.WIDE), K(7, 62, 62, -3, -16, 3, free=br.WIDE), K(8.5, 112, 150, 0, r, 2, free=br.WIDE),
        K(10, 122, 188 - w, 4, r - 4, 1, free=br.BACK), K(12, 124, 192 - w, 4, r - 5, 1, free=br.BACK)], [(0, br.LEFT), (3, br.RIGHT)], 15,
        "The pivot cut, a finisher: the hips whipped round, the blade swept flat from behind the left shoulder round to behind the right.",
        ((5, 10),), begin=step.held(9), first=(0.0, 0.5), last=(11.0, 15.0))


def aerial():
    """The three cuts in the air."""
    f = saber()
    r, t, w = (-32.0, 32.0, 10.0) if f else (-40.0, 38.0, 0.0)
    aim = winding(br.AIM)
    cross = arc("sword_aerial_cross", [
        K(0, 80, 110, 40, -14, 0, free=aim), K(2, 122, 186 + w, 46, r, -4, free=aim), K(3, 50, 52, 44, -6, 1, free=br.WIDE),
        K(4, -37, -86, 42, t - 6, 5, free=br.BACK), K(5, -36, -112, 20, t, 3, free=br.BACK), K(7, -38, -142, -44, t + 2, -4, free=leftward(), rise=6.0),
        K(8, 0, -16, -44, 4, 2, free=br.WIDE), K(9, 88, 112, -42, r + 6, 5, free=br.BACK), K(10, 106, 150, -40, r, 5, free=br.BACK),
        K(11, 108, 154, -40, r, 5, free=br.BACK)], [(0, br.LEFT), (5, br.LEFT), (7, br.RIGHT)], 14,
        "The aerial cross: two diagonals crossing in the air, each its own cut.", ((3, 4), (8, 9)), floor=False)
    wheel = arc("sword_aerial_wheel", [
        K(0, 100, 150, 78, -12, -4, free=br.WIDE), K(3, 104, 178, 80, -16, -6, free=br.WIDE), K(4, 58, 74, 84, -2, -2, free=br.WIDE),
        K(5, -22, -46, 86, 10, 4, free=br.WIDE), K(6, -92, -128, 84, -14, 2, free=br.WIDE), K(7, -164, -208, 82, -44, -2, free=br.WIDE),
        K(8, -256, -290, 80, -20, -6, free=br.WIDE), K(9, -352, -386, 86, 10, 4, free=br.BACK), K(10, -386, -420, 88, 18, 7, free=br.BACK),
        K(11.5, -388, -423, 88, 19, 7, free=br.BACK)], br.LEFT, 15,
        "The wheel: the blade carried round a whole upright circle at the side and down through the front again.", ((4, 9),),
        begin=cross.held(10), first=(0.0, 3.0), floor=False)
    arc("sword_plunge", [
        K(0, 82, 110, 84, -10, -4, free=aim), K(3, 96, 120, 84, -16, -8, free=aim), K(5, 92, 60, 84, -18, -9, 8.0, free=aim),
        K(6, 50, -30, 86, -2, -2, 8.0, free=br.WIDE), K(7, -14, -80, 88, 14, 5, free=br.WIDE), K(9, -44, -88, 88, 20, 7, free=br.BACK),
        K(12.5, -46, -89, 88, 20, 7, free=br.BACK)], br.LEFT, 17,
        "The plunge, the aerial finisher: raised high, then driven point down as the body drops onto it.", ((6, 9),),
        begin=wheel.held(10), first=(0.0, 3.0), floor=False)


# --- from the saya ------------------------------------------------------------------------------------------------------------------
OUT_DIR = D(-0.8, -0.56, 0.1)      # how the blade lies as its point leaves the saya's mouth


def drawn(name, start, beats, keys, edge, end, text, cuts, draw, floor=True):
    """A cut that opens from the saya: the beats up to tick {start} (the hand on the hilt, the blade sliding out), then a broad cut taken
    up from where they leave it, its keys counted from that tick."""
    move = record(name, end, beats + [home(end)], text, draw=draw, cuts=cuts, ground=floor)
    guard = (np.array(sa.PROFILE.home[0], float), unit(sa.PROFILE.home[1]), unit(sa.PROFILE.home[2]), br.HILT,
             {"yaw": 10.0 if saber() else -6.0, "bend": 2.0}, br.EASY)
    move.arc = br.Arc(move.name, keys, edge, end - start, guard, cuts, text, first=(0.0, 0.9), floor=floor)
    move.arc.start = start
    return move


def draws():
    """The cuts that open from the saya (a captain's first; the quick draw's is below)."""
    out, back, wide = sa.PROFILE.noto_out, br.BACK, br.WIDE

    def on_saya(tick, easing, px, yaw, bend=5.0):
        return noto(tick, easing, px, body={"yaw": yaw, "bend": bend}, legs=LEGS, head={})

    drawn("sword_draw_cut", 3, [
        on_saya(0, "linear", 0.0, 8.0), on_saya(1, "outsine", 0.0, 16.0), on_saya(2, "insine", 7.0, 16.0), on_saya(3, "linear", out, 14.0)], [
        K(0, -46, -100, 32, 16, 5, free=wide), K(1, 8, -10, 12, 4, 4, free=wide), K(2, 84, 96, 4, -22, 3, free=back),
        K(3, 110, 152, 2, -36, 3, free=back), K(5.5, 115, 162, 2, -38, 3, free=back)], br.RIGHT, 13,
        "The draw cut: out of the saya straight into a cut across to behind the right.", ((4, 5),), 2)
    rising = [K(0, -46, -104, 40, 16, 6, free=wide), K(1, -10, -44, 44, 8, 4, free=wide), K(2, 46, 44, 46, -8, 0, free=wide),
              K(3, 92, 122, 46, -26, -3, free=back), K(4, 104, 150, 46, -34, -4, free=back), K(6, 107, 158, 46, -36, -4, free=back)]
    drawn("sword_advancing_draw", 3, [
        on_saya(0, "linear", 0.0, 10.0, 6.0), on_saya(1, "outsine", 0.0, 16.0, 6.0), on_saya(2, "insine", 7.0, 16.0, 6.0),
        on_saya(3, "linear", out, 14.0, 6.0)], rising, br.RIGHT, 14,
        "The dashing draw: drawn on the run into a cut rising to behind the right shoulder.", ((4, 6),), 2)
    drawn("sword_aerial_draw", 2, [
        on_saya(0, "linear", 0.0, 10.0), on_saya(1, "insine", 7.0, 16.0), on_saya(2, "linear", out, 16.0)], rising, br.RIGHT, 12,
        "The falling draw, in the air: drawn up and across as the body turns.", ((3, 5),), 1, floor=False)


# --- the right click: the katana's iai, the quick draw both share --------------------------------------------------------------------
IAI_COIL = (H(1.6, 7.4, 5.4), D(-0.85, -0.35, 0.4), D(0.4, 0, 0.9))


def quick():
    """The quick draw's dash (Ctrl + left click, and the iai let go): the body gone down the line, the blade flung flat all the way round
    on the way and held out behind to the right, still, at the end of it."""
    back, wide = br.BACK, br.WIDE
    drawn("sword_quick_draw", 3, [
        noto(0, "linear", 0.0, body={"yaw": 16, "bend": 6}, legs=LEGS, head={}),
        noto(1, "outsine", 0.0, body={"yaw": 20, "bend": 6}, legs=LEGS, head={}),
        noto(2, "insine", 7.0, body={"yaw": 20, "bend": 7}, legs=LEGS, head={}),
        noto(3, "linear", sa.PROFILE.noto_out, body={"yaw": 18, "bend": 7}, legs=LEGS, head={})], [
        K(0, -46, -104, 26, 18, 7, free=wide), K(1, -4, -28, 8, 8, 6, free=wide), K(2, 66, 70, 2, -18, 5, free=back),
        K(3, 110, 150, 0, -38, 5, free=back), K(4, 120, 184, 0, -44, 5, free=back), K(9, 122, 188, 0, -45, 5, free=back)], br.RIGHT, 16,
        "The quick draw: down the line in a blink, the blade drawn and flung all the way across, held out behind.", ((3, 6),), 2)
    arc("sword_quick_cut", [
        K(0, -20, -50, 20, 10, 3, free=leftward()), K(2, -58, -150, 8, 42, 6, free=leftward()),
        K(3, -54, -130, 8, 38, 6, free=leftward()), K(4, -6, -30, 5, 10, 6, free=wide), K(5, 66, 70, 2, -18, 5, free=back),
        K(6, 110, 150, 0, -38, 5, free=back), K(7, 120, 184, 0, -44, 5, free=back), K(12, 122, 188, 0, -45, 5, free=back)], br.RIGHT, 16,
        "The quick draw with the blade already out.", ((3, 6),))


def iai():
    """The katana's stance, held: turned side on to the foe, the left thumb on the guard, the right hand on the hilt, still but for a
    breath; the blade a finger's breadth out of the saya. With the blade already out: coiled at the left hip, the edge turned out."""
    record("sword_iai", 26, [
        reach_beat(0, "linear", (3.0, 8.4, 4.4), body={"yaw": 6, "bend": 3}, legs=LEGS, head={}),
        noto(3, "outsine", 0.0, body={"yaw": 20, "bend": 7}, legs=LEGS, head={}),
        noto(6, "inoutsine", 1.2, body={"yaw": 26, "bend": 9}, legs=LEGS, head={}),
        noto(16, "inoutsine", 1.6, body={"yaw": 27, "bend": 10}, legs=LEGS, head={}),
        noto(26, "inoutsine", 1.2, body={"yaw": 26, "bend": 9}, legs=LEGS, head={}),
    ], "The iai held (the right click): side on, the hand on the hilt, the guard pushed out of the saya.", sheath=0, loop=6)
    low = held(H(1.7, 7.7, 5.2), D(-0.86, -0.36, 0.37), D(0.4, 0, 0.9))
    record("sword_iai_drawn", 26, [
        home(0, "linear"),
        beat(4, "inoutsine", held(*IAI_COIL), dict(TUCK), 22.0, 6.0),
        beat(6, "outsine", held(*IAI_COIL), dict(TUCK), 26.0, 8.0),
        beat(16, "inoutsine", low, dict(TUCK), 27.0, 9.0),
        beat(26, "inoutsine", held(*IAI_COIL), dict(TUCK), 26.0, 8.0),
    ], "The iai held with the blade already out: coiled at the hip, the edge turned out.", loop=6)


# --- the saber's right click: the flurry ---------------------------------------------------------------------------------------------
FLURRY_IN = 4          # ticks before the first cut, where the loop returns to (sword/SwordRules.FLURRY_IN)
FLURRY_STEP = 4        # ticks a cut (sword/SwordRules.FLURRY_STEP)
HIP = (30.0, 0.0, -40.0, -88.0)     # the free hand set on the hip, the elbow out behind it


def flurry():
    """The moulinets: broad cuts that cross before the body, the hips thrown into every one: from high right down to the left, from high left
    down to the right, flat back to the left, and up again to the right, four ticks each, round and round for as long as the button is held;
    then the last one, wound up behind the shoulder and thrown out wide all the way across. Between two cuts the wrist carries the blade
    round at the side it has run out on."""
    r, t = -30.0, 30.0

    def eight(at):
        """The four cuts from tick {at} on: (the wound-up moment, the middle, the end), the next wound up a tick after."""
        return [
            K(at, 112, 168, 40, r, -3, free=HIP), K(at + 1.5, 34, 26, 38, 2, 3, free=HIP), K(at + 3, -54, -104, 34, t, 6, free=HIP),
            K(at + 4, -54, -136, -34, t + 2, -1, free=HIP, rise=2.0), K(at + 5.5, 14, 6, -38, 0, 3, free=HIP, rise=-26.0),
            K(at + 7, 98, 128, -34, r, 6, free=HIP),
            K(at + 8, 114, 168, 6, r - 2, 1, free=HIP), K(at + 9.5, 34, 24, 4, 2, 3, free=HIP), K(at + 11, -56, -110, 6, t, 5, free=HIP),
            K(at + 12, -58, -136, 44, t + 2, 6, free=HIP), K(at + 13.5, 14, 6, 44, 2, 1, free=HIP), K(at + 15, 98, 130, 42, r, -4, free=HIP)]

    end = FLURRY_IN + 4 * FLURRY_STEP
    into, over = eight(FLURRY_IN), eight(end)
    edges = [(0, br.LEFT), (FLURRY_IN + 3, br.LEFT), (FLURRY_IN + 4, br.RIGHT), (FLURRY_IN + 7, br.RIGHT), (FLURRY_IN + 8, br.LEFT),
             (FLURRY_IN + 11, br.LEFT), (FLURRY_IN + 12, br.RIGHT), (FLURRY_IN + 15, br.RIGHT), (end, br.LEFT)]
    loop = arc("sword_flurry", [K(0, 66, 90, 34, -8, 0, free=HIP), K(3, 116, 172, 42, r - 2, -3, free=HIP)] + into + over[:1], edges, end,
               "The saber's flurry (its right click held): broad cuts crossing one another, one every four ticks.", ((FLURRY_IN + 1, end),),
               first=(0.0, 3.0), last=(end + 1.0, end + 2.0))
    sa.MOVES[loop.name].loop = FLURRY_IN
    arc("sword_flurry_end", [
        K(0, 112, 168, 40, r, -3, free=HIP), K(2, 126, 206, 18, -36, 0, free=HIP), K(3, 46, 40, 12, -4, 3, free=br.WIDE),
        K(4, -34, -80, 6, 24, 5, free=br.BACK), K(5, -60, -120, 2, 34, 5, free=br.BACK), K(8, -64, -126, 2, 35, 5, free=br.BACK)],
        br.LEFT, 13, "The flurry's last cut, thrown out wide all the way across.", ((3, 4),), begin=loop.held(FLURRY_IN), first=(0.0, 0.5))


# --- the rest: the clash, the draw, the sheathing, the guard and the idle --------------------------------------------------------------
def clash():
    record("sword_clash", 12, [
        beat(0, "linear", held(H(3.2, 3.6, 6.6), D(0.18, 0.78, 0.6), D(0.0, -0.6, 0.78)), dict(WIDE), 4.0, -2.0),
        beat(2, "outexpo", held(H(5.6, 0.2, 4.6), D(0.22, 0.95, -0.2), D(0.0, 0.2, 0.98)), dict(WIDE), -16.0, -9.0, 3.0),
        beat(5, "inoutsine", held(H(4.6, 4.0, 5.6), D(0.1, 0.72, 0.69), D(0.0, -0.69, 0.72)), dict(REST), -8.0, -2.0, 1.0),
        home(12),
    ], "The cut met by another blow and stopped dead: the blade knocked up over the shoulder, the guard found again.")


def drawing():
    """The slow draw and the sheathing, one for both (the timing is sword/SwordRules', the first person sword/DrawView's): the hand on
    the hilt, the thumb's push, the long slide out, the blade whipped free and turned once over before it settles; and home again: the
    blade flicked clean, turned over the back of the hand, laid to the saya's mouth and slid in, the guard clicking home. The legs walk."""
    calm = {"yaw": 14, "bend": 5}
    whip = held(H(5.6, 4.6, 7.4), D(0.42, -0.12, 0.9), D(0.05, -0.99, 0.0))
    free = held(H(8.8, 2.4, 2.4), D(0.94, 0.42, 0.02), D(0.1, 0.1, -1))

    def on(tick, easing, px, yaw=14.0, bend=7.5):
        return noto(tick, easing, px, body={"yaw": yaw, "bend": bend}, legs=LEGS, head={})

    record("sword_draw", 28, [
        Beat(0, "linear", rarm=dict(sa.RELAXED_R), wrist={}, left="saya", body={"yaw": 4, "bend": 2}, legs=LEGS),
        reach_beat(2, "insine", (3.0, 8.4, 4.4), body={"yaw": 8, "bend": 3}, legs=LEGS, head={}),
        on(5, "outsine", 0.0), on(9, "outsine", 1.2, 16.0), on(11, "linear", 1.2, 16.0), on(17, "inoutsine", 8.0, 12.0),
        on(20, "outsine", sa.PROFILE.noto_out, 9.0),
        beat(21, "outsine", whip, dict(REST), 2.0, 4.0),
        beat(23, "inoutsine", free, dict(WIDE), -12.0, 0.0),
        beat(28, "inoutsine", held(*sa.PROFILE.home), dict(REST), -6.0, 2.0),
    ], "The draw: the thumb pushes the guard out, the blade slides out of the saya, swings free and settles into the guard.", draw=20)
    flick = held(H(6.4, 8.6, 4.8), D(0.42, -0.62, 0.66), D(0.35, -0.6, -0.72))
    record("sword_sheathe", 24, [
        beat(0, "linear", held(*sa.PROFILE.home), dict(REST), -6.0, 2.0),
        beat(2, "insine", held(H(7.6, 5.4, 4.2), D(0.62, 0.5, 0.6), D(0.6, -0.2, -0.7)), dict(REST), -10.0, 0.0),
        beat(4, "outexpo", flick, dict(REST), -2.0, 4.0),
        beat(6, "linear", flick, dict(REST), -2.0, 4.0),
        beat(8, "inoutsine", whip, dict(REST), 4.0, 5.0),
        on(10, "outsine", sa.PROFILE.noto_out, 8.0), on(12, "linear", sa.PROFILE.noto_out, 9.0), on(18, "inoutsine", 3.0, 13.0),
        on(21, "outsine", 0.0, 14.0),
        reach_beat(23, "inoutsine", (3.0, 8.4, 4.4), body={"yaw": 6, "bend": 3}, legs=LEGS, head={}),
        Beat(24, "inoutsine", rarm=dict(sa.RELAXED_R), wrist={}, left="saya", body={"yaw": 4, "bend": 2}, legs=LEGS),
    ], "The blade flicked clean, laid to the mouth of the saya and slid home.", sheath=21, stop_extra=6)


# a katana hangs low at the right, its point ahead of the foot; a saber is held up at the foe, the hand at the waist
SABER_HOME = (H(6.6, 7.8, 4.4), D(-0.08, 0.30, 0.95), D(0.10, -0.94, 0.30))


def carrying():
    """Between cuts: on the move the right arm alone (the rest is the game's walk); standing still the whole body breathes."""
    at = sa.PROFILE.home
    walk = [beat(0, "linear", held(*at), dict(REST)), beat(20, "inoutsine", held(*sa.shifted(at, (0.1, -0.4, 0.3))), dict(REST)),
            beat(40, "inoutsine", held(*at), dict(REST))]
    sa.write(Move("sword_guard", 40, walk, "The blade between cuts on the move: the right arm alone.", parts=sa.RIGHT, loop=0))
    if saber():
        # the point drawing a slow circle before the foe, once in a while a turn of the wrist that lets the blade fall and catches it
        ring = [(H(6.6, 7.6, 4.4), D(-0.20, 0.36, 0.91), D(0.10, -0.93, 0.36)), (H(6.4, 7.5, 4.6), D(-0.12, 0.46, 0.88), D(0.10, -0.88, 0.46))]
        fall = (H(7.6, 7.0, 3.6), D(0.46, -0.58, 0.67), D(0.7, -0.3, -0.65))
        up = (H(7.4, 5.4, 4.0), D(0.52, 0.72, 0.46), D(0.5, -0.65, 0.4))
        beats = [beat(0, "linear", held(*at), dict(FENCE), 16.0, 1.0), beat(18, "inoutsine", held(*ring[0]), dict(FENCE), 17.0, 2.0),
                 beat(36, "inoutsine", held(*ring[1]), dict(FENCE), 16.0, 1.0), beat(54, "inoutsine", held(*at), dict(FENCE), 15.0, 2.0),
                 beat(66, "inoutsine", held(*up), dict(REST), 8.0, 0.0), beat(72, "inoutsine", held(*fall), dict(REST), 6.0, 2.0),
                 beat(78, "outsine", held(*sa.shifted(at, (0.2, 0.2, 0.2))), dict(REST), 10.0, 2.0),
                 beat(100, "inoutsine", held(*at), dict(FENCE), 16.0, 1.0)]
        length = 100
    else:
        # the left hand laid on the saya's mouth, the blade low; once in a while turned to the light and flicked clean
        turned = (H(7.0, 9.0, 3.2), D(0.4, -0.40, 0.82), D(0.9, 0.1, -0.4))
        flick = (H(7.4, 8.8, 3.6), D(0.55, -0.20, 0.8), D(0.75, 0.2, -0.6))
        rest = "saya"
        beats = [beat(0, "linear", held(*at), rest, -6.0, 2.0), beat(24, "inoutsine", held(*sa.shifted(at, (0.0, -0.4, 0.1))), rest, -8.0, 3.4),
                 beat(48, "inoutsine", held(*at), rest, -6.0, 2.0), beat(62, "inoutsine", held(*turned), rest, -12.0, 2.0),
                 beat(74, "linear", held(*sa.shifted(turned, (0.0, -0.2, 0.0))), rest, -12.0, 2.6),
                 beat(80, "outexpo", held(*flick), rest, -7.0, 2.4), beat(84, "outback", held(*sa.shifted(at, (0.3, 0.0, 0.0))), rest, -7.0, 2.4),
                 beat(108, "inoutsine", held(*at), rest, -6.0, 2.0)]
        length = 108
    record("sword_idle", length, beats, "Standing with the blade out: breathing, the blade alive in the hand.", loop=0)


def katana():
    """The katanas' set (the great blade on the back plays its cuts too)."""
    strings()
    running()
    aerial()
    draws()
    quick()
    iai()
    clash()
    drawing()
    carrying()


def sabers():
    """The sabers' own cuts, quick draw, flurry, clash, guard and idle; the draw and the sheathing are the katanas'."""
    strings()
    running()
    aerial()
    quick()
    flurry()
    clash()
    carrying()
