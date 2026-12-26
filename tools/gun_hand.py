# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""1.8.8: a gun's kit in hand aboard, through the eyes of who holds it, as the game draws it: the ship by tools/deck_eye.py (the game's 70
degrees, her textures, her pose), the gun's likeness over her where client/fleet/GunHand would show it (FleetRenderer.likeness's tints), the
crosshair and its words by ui/DecorView. The hand itself, the hotbar and the hearts are not drawn.

Usage: python3 tools/gun_hand.py OUT.gif SHIP SCRIPT.json [--kind=deck_cannon_kit] [--every=n] [--only=a:b]
SCRIPT: {"eye": [x, y, z], "keys": [[second, [x, y, z] looked at, eye or null], ...], "turns": [[second, steps], ...], "clicks": [second, ...],
"away": second or null}: the look goes from one key to the next (eased), the wheel turns the gun, a click sets it. tools/dev/quick.sh first.
"""
import io
import json
import os
import subprocess
import sys
import zipfile
from multiprocessing import Pool

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import deck_eye as de  # noqa: E402
import fleet_view as fv  # noqa: E402

ROOT = fv.ROOT
FPS = 12.5
W, H = 320, 180  # GUI pixels (scale 2)
FITS, NO = ((0.80, 1.0, 0.84), 0.72), ((1.0, 0.42, 0.40), 0.62)  # FleetRenderer.likeness


def moments(script):
    keys = script["keys"]
    eye = script["eye"]
    out = []
    n = int(keys[-1][0] * FPS) + 1
    for i in range(n):
        t = i / FPS
        k = max(j for j in range(len(keys)) if keys[j][0] <= t + 1e-9)
        a, b = keys[k], keys[min(k + 1, len(keys) - 1)]
        f = 0.0 if b[0] == a[0] else (t - a[0]) / (b[0] - a[0])
        f = f * f * (3 - 2 * f)
        at = [p + (q - p) * f for p, q in zip(a[1], b[1])]
        ea, eb = a[2] or eye, b[2] or eye
        e = [p + (q - p) * f for p, q in zip(ea, eb)]
        d = np.array(at) - np.array(e)
        d /= np.linalg.norm(d)
        turn = sum(s for at_, s in script["turns"] if i == int(round(at_ * FPS)))
        click = any(i == int(round(c * FPS)) for c in script["clicks"])
        away = script.get("away") is not None and t >= script["away"]
        out.append((e, d.tolist(), "-" if away else str(turn), "1" if click else "0"))
    return out


def dump(ship, kind, folder, script):
    G = os.environ.get("HEXWORK", os.path.expanduser("~/hexwork")) + "/quick"
    cp = os.pathsep.join([f"{G}/classes", f"{G}/stubs", fv.jar(), f"{G}/base.jar"])
    out = os.path.join(folder, "classes")
    os.makedirs(out, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "-proc:none", "-cp", cp, "-sourcepath", os.path.join(ROOT, "tools/preview"), "-d", out,
                    os.path.join(ROOT, "tools/preview/GunHandDump.java")], check=True, stderr=subprocess.DEVNULL)
    m = moments(script)
    text = "\n".join(" ".join(map(str, e + d + [t, c])) for e, d, t, c in m)
    p = subprocess.run(["java", "-cp", os.pathsep.join([os.path.join(ROOT, "src/main/resources"), out, cp]), "GunHandDump", ship, kind, folder, str(W), str(H)],
                       input=text, capture_output=True, text=True, cwd=ROOT)
    print("\n".join(x for x in p.stderr.splitlines() if "Picked up" not in x))
    p.check_returncode()
    frames = []
    for line in p.stdout.splitlines():
        q = line.split()
        if q[0] == "T":
            frames.append({"hidden": set(), "pose": {}, "ghost": {}, "bones": set(), "word": None})
        elif q[0] == "H":
            frames[-1]["hidden"].add(q[1])
        elif q[0] == "B":
            frames[-1]["pose"][q[1]] = [float(x) for x in q[2:]]
        elif q[0] == "G":
            frames[-1]["ghost"][q[1]] = [float(x) for x in q[2:]]
        elif q[0] == "N":
            frames[-1]["bones"].add(q[1])
        elif q[0] == "W":
            frames[-1]["word"] = q[1]
    return m, frames


GEO = TEX = None


def load(ship):
    global GEO, TEX
    GEO, _ = fv.pack(ship, "working")
    with zipfile.ZipFile(fv.jar()) as z:
        TEX = np.asarray(Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/ship/{fv.atlas(ship)}.png"))).convert("RGBA")).astype(np.float32) / 255.0


def picture(job):
    ship, folder, i, moment, f = job
    if GEO is None:
        load(ship)
    geo, hidden = fv.carved(GEO, f["hidden"], ship, "")
    eye, d = moment[0], moment[1]
    cam = de.Camera(eye, np.degrees(np.arctan2(d[0], -d[2])), np.degrees(np.arcsin(d[1])), 70, W * 2, H * 2)
    faces = de.uv_faces(geo, f["pose"], hidden)
    img, label = de.render(faces, cam, TEX)
    r = cam.rot
    ys, xs = (cam.h / 2 - np.arange(cam.h) - 0.5) / cam.focal, (np.arange(cam.w) + 0.5 - cam.w / 2) / cam.focal
    down = r[0][1] * xs[None, :] + r[1][1] * ys[:, None] - r[2][1] < 0
    img[(label == -1) & down] = (0.12, 0.32, 0.52)  # (the sea on to the horizon)
    if f["bones"]:
        pose = {k: list(v) for k, v in f["pose"].items()}
        for bone, (turn, x, y, z) in f["ghost"].items():
            pose[bone] = [0.0, turn, 0.0, -x * 16.0, y * 16.0, z * 16.0, 1.0, 1.0, 1.0]
        gun = [face for face in de.uv_faces(geo, pose, hidden - f["bones"]) if face[3].rsplit("#", 1)[0] in f["bones"]]
        both, seen = de.render(faces + gun, cam, TEX)
        on = seen >= len(faces)
        tint, alpha = FITS if f["word"] == "fits" else NO
        img[on] = img[on] * (1 - alpha) + both[on] * np.array(tint, np.float32) * alpha
    words = np.asarray(Image.open(os.path.join(folder, f"{i}.png")).convert("RGBA")).astype(np.float32) / 255.0
    c = np.zeros((cam.h, cam.w), bool)  # the crosshair: nine pixels each way, what is behind it the other way round
    cy, cx = cam.h // 2, cam.w // 2
    c[cy - 1:cy + 1, cx - 9:cx + 9] = True
    c[cy - 9:cy + 9, cx - 1:cx + 1] = True
    img[c] = 1.0 - img[c]
    img = img * (1 - words[..., 3:]) + words[..., :3] * words[..., 3:]
    out = os.path.join(folder, f"frame_{i:03d}.png")
    Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8)).save(out)
    return out


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out, ship, script = args[0], args[1], json.load(open(args[2]))
    folder = os.path.splitext(os.path.abspath(out))[0] + "_frames"
    os.makedirs(folder, exist_ok=True)
    m, frames = dump(ship, opts.get("kind", "deck_cannon_kit"), folder, script)
    every = int(opts.get("every", "1"))
    a, b = (int(x) for x in opts.get("only", f"0:{len(m)}").split(":"))
    with Pool(4) as pool:
        files = pool.map(picture, [(ship, folder, i, m[i], frames[i]) for i in range(a, min(b, len(m)), every)], chunksize=2)
    images = [Image.open(f).convert("RGB") for f in files]
    if out.endswith(".gif"):
        images[0].save(out, save_all=True, append_images=images[1:], duration=int(1000 / FPS * every), loop=0)
    else:
        cols = int(opts.get("cols", "4"))
        w, h = images[0].size
        sheet = Image.new("RGB", (w * cols, h * ((len(images) + cols - 1) // cols)))
        for k, i in enumerate(images):
            sheet.paste(i, (k % cols * w, k // cols * h))
        sheet.save(out)
    print(out, len(images))


if __name__ == "__main__":
    main()
