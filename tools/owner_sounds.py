#!/usr/bin/env python3
"""5.0.2 (the owner: "move on to the new sounds that I currently just made. I labeled all of them as best as I could ... when it starts
to travel, the sound gently appears, not just pops out of nowhere. I added two of them so you can mix them together ... It has to be
really smooth ... Some of them are not correctly labeled for every move, so you have to adapt them ... You also have to crop some of
them. Make sure that none of them are too aggressive. They should all be roughly the same sound. Explosions should be a little louder.
Conqueror's too, but all of them shouldn't be like ear rape"): the owner's own recordings (input/sounds/NewSounds.zip, kept verbatim)
cut, faded and levelled into the jar (sounds/piece/owner, mono 44.1 kHz Ogg Vorbis) and played by the moves they fit.

Levelled by each clip's loudest moment (its maximum momentary loudness, EBU R128's 400 ms window) so a short hit and a long roar sound
as loud as each other, never past a peak ceiling (a clip that would go past it is played quieter, never squashed): moves at MOVE,
the frequent small ones (swings, steps, string shots) at SMALL, the explosions and the Conqueror's at BLAST (a little louder), loops at
their own. A loop's end is crossfaded into its start (equal power) so it goes round without a seam; the ship's is the owner's two
sailing recordings one after the other, each crossfaded into the next.

Usage: python3 tools/owner_sounds.py   (rewrites sounds/piece/owner, the events in sounds.json, their subtitles, and deletes the clips
the owner's replaced that nothing plays any more; tools/vanilla_sounds.py leaves the events here alone)
"""
import hashlib
import io
import json
import os
import subprocess
import tempfile
import zipfile

import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "sounds", "NewSounds.zip")
ZIP_SHA256 = "9ef1f9f86e8b24a4b52b215e5ac061c1610b620f1debebbe8d45611f7b74c182"
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")
LANG = os.path.join(ASSETS, "lang", "en_us.json")
PIECE = os.path.join(ASSETS, "sounds", "piece")
OUT = os.path.join(PIECE, "owner")
RATE = 44100

# the levels: maximum momentary loudness (LUFS), peak ceiling (dBFS), and how much more a clip whose sharp peaks hold it under its
# loudness may be brought up (dB), its peaks then eased under the ceiling by a gentle look-ahead limiter (a punch's click is far louder
# at its peak than it sounds: held by its peak alone it would be played much quieter than everything else)
BLAST = (-12.0, -1.0, 3.0)
MOVE = (-15.0, -2.0, 6.0)
SMALL = (-17.0, -3.0, 5.0)
LOOP = (-18.0, -3.0, 0.0)
BED = (-16.0, -3.0, 0.0)
SEA = (-23.0, -4.0, 0.0)

# clip -> how it is made. kind: "cut" (start, end, fade in, fade out: seconds), "loop" (start, end, crossfade), "join" (the
# sources one after the other, crossfaded, the end into the start), "swells" (the recording's swells cut apart: the first n)
CLIPS = {
    # the ship under way (the owner's two, mixed one after the other)
    "ship_sailing": dict(kind="join", parts=[("Ship_Sailing.mp3", 0.0, 25.0), ("Ship_Sailing2.mp3", 0.0, 25.0)], cross=3.0, level=SEA),
    # the Conqueror's release (its four booms)
    "conqueror_1": dict(src="Conquerors_1.mp3", kind="cut", start=0.15, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    "conqueror_2": dict(src="Conquerors_2.mp3", kind="cut", start=0.1, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    "conqueror_3": dict(src="Conquerors_3.mp3", kind="cut", start=0.05, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    "conqueror_4": dict(src="Conquerors_4.mp3", kind="cut", start=0.0, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    # the wills clashing: a bed going round while they struggle (the owner's two, the steady part of each)
    "haki_clash": dict(kind="join", parts=[("haki_clash_1.mp3", 1.0, 11.8), ("haki_clash_2.mp3", 7.4, 14.6)], cross=1.5, level=BED),
    # explosions
    "explosion": dict(src="New_Explosion_1.mp3", kind="cut", start=0.0, end=7.0, fin=0.005, fout=3.0, level=BLAST),
    "thunder_bagua": dict(src="New_Thunder_Bagua_Sound.mp3", kind="cut", start=0.08, end=8.0, fin=0.005, fout=3.0, level=BLAST),
    "glint_explosion": dict(src="Glint_Explosions.mp3", kind="cut", start=0.0, end=2.9, fin=0.005, fout=0.9, level=BLAST),
    "quake_unleash": dict(src="Quake_Unleash.mp3", kind="cut", start=0.0, end=3.7, fin=0.005, fout=0.9, level=BLAST),
    # Haki
    "armament_on": dict(src="Armament_On_Sound.mp3", kind="cut", start=0.0, end=1.48, fin=0.01, fout=0.25, level=MOVE),
    "sword_armament": dict(src="Sword_Armament_Sound.mp3", kind="cut", start=0.0, end=1.85, fin=0.01, fout=0.45, level=MOVE),
    "haki_punch": dict(src="Haki_Punching.mp3", kind="cut", start=0.0, end=1.5, fin=0.005, fout=0.45, level=MOVE),
    # fists, blades, the mace
    "punch_hit": dict(src="Punch_or_Kick_hit_Hakiless.mp3", kind="cut", start=0.0, end=0.49, fin=0.003, fout=0.15, level=MOVE),
    "miss": dict(src="Hit_Miss.mp3", kind="cut", start=0.0, end=0.49, fin=0.01, fout=0.12, level=SMALL),
    "blade_hit": dict(src="Katana_Saber_Yoru_HIT.mp3", kind="cut", start=0.0, end=0.8, fin=0.003, fout=0.3, level=MOVE),
    "blade_swing": dict(src="Katana_Saber_Yoru_Miss_swing.mp3", kind="cut", start=0.0, end=0.49, fin=0.005, fout=0.15, level=SMALL),
    "mace_hit": dict(src="Mace_Swing_Hit.mp3", kind="cut", start=0.05, end=2.2, fin=0.005, fout=0.8, level=MOVE),
    "mace_swing": dict(src="Mace_swing_miss.mp3", kind="cut", start=0.3, end=1.9, fin=0.02, fout=0.6, level=SMALL),
    # the Light fruit ("Glint"): going as light, its bounce off a block
    "glint_flight": dict(src="Glint_Flight.mp3", kind="loop", start=2.2, end=8.4, cross=1.0, level=LOOP),
    "glint_reflect": dict(src="Glint_Reflect_OFF_BLOCKS.mp3", kind="cut", start=0.0, end=0.49, fin=0.003, fout=0.2, level=SMALL),
    # the Ito Ito no Mi
    "ito_shot": dict(src="Ito_Right_Clicks.mp3", kind="swells", count=4, level=SMALL),
    "ito_ability": dict(src="Ito_String_Sounds_Abilities.mp3", kind="cut", start=0.0, end=1.6, fin=0.01, fout=0.55, level=MOVE),
    "ito_skywalk": dict(src="Ito_string_skywalk.mp3", kind="cut", start=0.0, end=0.9, fin=0.01, fout=0.35, level=SMALL),
    "ito_charge": dict(src="Ito_String_Charging.mp3", kind="cut", start=0.05, end=2.6, fin=0.05, fout=0.8, level=MOVE),
    "ito_cage_charge": dict(src="Ito_BirdCage_Charge.mp3", kind="loop", start=0.0, end=3.0, cross=0.4, level=LOOP),
    # the Magu Magu no Mi
    "magma": dict(src="MagmaFruit_Sounds.mp3", kind="cut", start=0.0, end=1.7, fin=0.01, fout=0.55, level=MOVE),
    "magma_flowing": dict(src="MagmaFruit_Sounds_Flowing.mp3", kind="cut", start=0.0, end=2.0, fin=0.01, fout=0.7, level=MOVE),
    # the Gura Gura no Mi
    "quake_charge": dict(src="Quake_Charging_move.mp3", kind="loop", start=0.0, end=3.0, cross=0.3, level=LOOP),
    # the Tori Tori no Mi, Model: Phoenix
    "tori_transform": dict(src="Tori_Transform.mp3", kind="cut", start=0.0, end=1.9, fin=0.01, fout=0.35, level=MOVE),
    "tori_detransform": dict(src="Tori_Detransform.mp3", kind="cut", start=0.0, end=1.85, fin=0.01, fout=0.35, level=MOVE),
}


def owner(clip, volume=1.0, pitch=1.0):
    return (f"owner/{clip}", volume, pitch)


# event -> (its clips [(clip under sounds/piece, volume, pitch)], how far it carries (blocks), its subtitle, a loop (non-streamed:
# it goes round without a gap)); the events the owner's recordings replace keep their names and subtitles (None: kept as it is)
EVENTS = {
    # 5.0.2: new events
    "piece.fleet.sailing": ([owner("ship_sailing")], 48, "Ship sails along", True),
    "piece.fist.hit": ([owner("punch_hit"), owner("punch_hit", 1.0, 0.9)], 16, "Punch lands", False),
    "piece.fist.haki_hit": ([owner("haki_punch"), owner("haki_punch", 1.0, 0.92)], 24, "Armament punch lands", False),
    "piece.fist.miss": ([owner("miss"), owner("miss", 1.0, 0.9)], 12, "Swing misses", False),
    "piece.sword.hit": ([owner("blade_hit"), owner("blade_hit", 1.0, 0.92)], 16, "Blade cuts", False),
    "piece.sword.armament": ([owner("sword_armament")], 16, "Blade coated with Haki", False),
    "piece.mace.hit": ([owner("mace_hit")], 24, "Mace crashes", False),
    "piece.mace.thunder_bagua": ([owner("thunder_bagua", 0.25)], 96, "Thunder Bagua strikes", False),
    "piece.ito.charge": ([owner("ito_charge")], 24, "Strings wind tight", False),
    "piece.ito.cage_charge": ([owner("ito_cage_charge")], 32, "Strings pour skyward", True),
    "piece.tori.transform": ([owner("tori_transform")], 32, "Phoenix bursts into flame", False),
    "piece.tori.detransform": ([owner("tori_detransform")], 32, "Phoenix flames die down", False),
    # the owner's recordings on events that were there
    "armament_on": ([owner("armament_on")], 16, None, False),
    "haki_punch": ([owner("haki_punch")], 24, None, False),
    "piece.conqueror.explosion": ([owner(f"conqueror_{i}", 0.25) for i in range(1, 5)], 64, None, False),
    "piece.conqueror.explosion_good": ([owner(f"conqueror_{i}", 0.25) for i in range(1, 5)], 64, None, False),
    "piece.conqueror.explosion_evil": ([owner(f"conqueror_{i}", 0.25) for i in range(1, 5)], 64, None, False),
    "piece.conqueror.clash_wind": ([owner("haki_clash")], 48, None, True),
    "piece.sword.swing": ([owner("blade_swing"), owner("blade_swing", 1.0, 1.08), owner("blade_swing", 1.0, 0.94)], 16, None, False),
    "piece.sword.swing_heavy": ([owner("blade_swing", 1.0, 0.85), owner("blade_swing", 1.0, 0.8)], 20, None, False),
    "piece.mace.swing": ([owner("mace_swing"), owner("mace_swing", 1.0, 1.06)], 16, None, False),
    "piece.mace.swing_heavy": ([owner("mace_swing", 1.0, 0.88)], 20, None, False),
    "piece.pika.explode": ([owner("glint_explosion")], 80, None, False),
    "piece.pika.light_travel": ([owner("glint_flight")], 48, None, True),
    "piece.pika.reflect": ([owner("glint_reflect"), owner("glint_reflect", 1.0, 1.1)], 24, None, False),
    "piece.ito.shot": ([owner(f"ito_shot_{i}") for i in range(1, 5)], 24, None, False),
    "piece.ito.wave": ([owner("ito_ability")], 32, None, False),
    "piece.ito.web": ([owner("ito_ability", 1.0, 1.15)], 24, None, False),
    "piece.ito.step": ([owner("ito_skywalk"), owner("ito_skywalk", 1.0, 1.08)], 16, None, False),
    "piece.magu.whoosh": ([owner("magma")], 32, None, False),
    "piece.magu.roar": ([owner("magma_flowing")], 40, None, False),
    "piece.magu.boom": ([owner("explosion")], 80, None, False),
    "piece.uo.explode": ([owner("explosion"), owner("explosion", 1.0, 0.9)], 80, None, False),
    "piece.gura.charge": ([owner("quake_charge")], 32, None, True),
    "piece.gura.boom": ([owner("quake_unleash"), owner("quake_unleash", 1.0, 0.92)], 80, None, False),
}

# the original's events the owner's recordings replace (build.py RENAMED: their entries may change)
ORIGINAL = ("armament_on", "haki_punch")


def unpack(tmp):
    with open(ZIP, "rb") as h:
        data = h.read()
    if hashlib.sha256(data).hexdigest() != ZIP_SHA256:
        raise SystemExit(f"{ZIP} is not the owner's NewSounds.zip this was made for")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        z.extractall(tmp)


def pcm(path, start=0.0, end=None):
    cut = ["-ss", f"{start:.4f}"] + (["-to", f"{end:.4f}"] if end is not None else [])
    raw = subprocess.run(["ffmpeg", "-v", "error", "-hide_banner", "-i", path] + cut + ["-ac", "1", "-ar", str(RATE), "-f", "f32le", "-"],
                         capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.float32).astype(np.float64)


def fades(a, fin, fout):
    a = a.copy()
    n = len(a)
    i = min(n, max(1, int(fin * RATE)))
    o = min(n, max(1, int(fout * RATE)))
    a[:i] *= np.sin(np.linspace(0.0, np.pi / 2, i)) ** 2
    a[n - o:] *= np.cos(np.linspace(0.0, np.pi / 2, o)) ** 2
    return a


def crossfaded(a, b, cross):
    c = min(int(cross * RATE), len(a), len(b))
    t = np.linspace(0.0, np.pi / 2, c)
    return np.concatenate([a[:len(a) - c], a[len(a) - c:] * np.cos(t) + b[:c] * np.sin(t), b[c:]])


def looped(a, cross):
    """Its end crossfaded into its start (equal power): played round and round, no seam."""
    c = int(cross * RATE)
    t = np.linspace(0.0, np.pi / 2, c)
    return np.concatenate([a[len(a) - c:] * np.cos(t) + a[:c] * np.sin(t), a[c:len(a) - c]])


def swells(a, count):
    """The recording's separate swells (cut at the quiet between them), the first {@code count}, each faded at its ends."""
    hop = RATE // 100
    n = len(a) // hop
    env = np.sqrt((a[:n * hop].reshape(n, hop) ** 2).mean(axis=1)) + 1e-9
    smooth = np.convolve(env, np.ones(5) / 5, mode="same")
    lows = [i for i in range(1, n - 1) if smooth[i] <= smooth[i - 1] and smooth[i] < smooth[i + 1]]
    cuts = [0]
    for i in lows:
        if i - cuts[-1] >= 30 and smooth[i] < 0.5 * smooth[cuts[-1]:i].max():
            cuts.append(i)
    cuts.append(n)
    out = []
    for s, e in zip(cuts, cuts[1:]):
        if e - s >= 25:
            out.append(fades(a[s * hop:e * hop], 0.01, 0.12))
    return out[:count]


def wav(a, path):
    pcm16 = (np.clip(a, -1.0, 1.0) * 32767.0).astype("<i2")
    with open(path, "wb") as h:
        h.write(b"RIFF" + (36 + 2 * len(pcm16)).to_bytes(4, "little") + b"WAVEfmt " + (16).to_bytes(4, "little")
                + (1).to_bytes(2, "little") + (1).to_bytes(2, "little") + RATE.to_bytes(4, "little") + (RATE * 2).to_bytes(4, "little")
                + (2).to_bytes(2, "little") + (16).to_bytes(2, "little") + b"data" + (2 * len(pcm16)).to_bytes(4, "little"))
        h.write(pcm16.tobytes())


def loudest(a, tmp):
    """Its maximum momentary loudness (LUFS, EBU R128's 400 ms window)."""
    path = os.path.join(tmp, "measure.wav")
    wav(a / max(1e-9, np.abs(a).max()) * 0.5, path)  # measured at a safe scale, the scale given back
    out = subprocess.run(["ffmpeg", "-nostats", "-hide_banner", "-i", path, "-af", "ebur128=metadata=1,ametadata=print:key=lavfi.r128.M",
                          "-f", "null", "-"], capture_output=True, text=True).stderr
    values = [float(line.split("=")[1]) for line in out.splitlines() if "lavfi.r128.M=" in line]
    m = max(v for v in values if v > -70.0)
    return m - 20.0 * np.log10(0.5 / max(1e-9, np.abs(a).max()))


def limited(a, ceiling_db, attack=0.004):
    """Its peaks eased under the ceiling: the gain each sample needs, the least of it over a look-ahead window, smoothed (a moving
    average over half that window never lets a sample past the ceiling); no click, no pumping on a short clip."""
    ceiling = 10.0 ** (ceiling_db / 20.0)
    need = np.minimum(1.0, ceiling / np.maximum(np.abs(a), 1e-12))
    w = max(1, int(attack * RATE))
    padded = np.concatenate([np.ones(w), need, np.ones(w)])
    least = np.lib.stride_tricks.sliding_window_view(padded, 2 * w + 1).min(axis=1)
    kernel = np.ones(w + 1) / (w + 1)
    smooth = np.convolve(least, kernel, mode="same")
    return a * np.minimum(smooth, least)


def levelled(a, level, tmp):
    target, ceiling, lift = level
    gain = target - loudest(a, tmp)
    peak = 20.0 * np.log10(max(1e-9, np.abs(a).max()))
    room = ceiling - peak
    if gain <= room:
        return a * 10.0 ** (gain / 20.0), gain
    # held by its peaks: brought up at most {@code lift} more, its peaks limited under the ceiling (never louder than its target)
    gain = min(gain, room + lift)
    return limited(a * 10.0 ** (gain / 20.0), ceiling), gain


def ogg(a, out, tmp):
    path = os.path.join(tmp, "out.wav")
    wav(a, path)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-hide_banner", "-i", path, "-c:a", "libvorbis", "-q:a", "5", "-ac", "1", "-ar",
                    str(RATE), "-fflags", "+bitexact", "-flags:a", "+bitexact", "-serial_offset", "7", out], check=True)


def make(tmp, src_dir):
    """Every clip into sounds/piece/owner; a report line each."""
    os.makedirs(OUT, exist_ok=True)
    for f in os.listdir(OUT):
        if f.endswith(".ogg"):
            os.remove(os.path.join(OUT, f))
    report = []
    for name, spec in CLIPS.items():
        kind = spec["kind"]
        if kind == "cut":
            outs = {name: fades(pcm(os.path.join(src_dir, spec["src"]), spec["start"], spec["end"]), spec["fin"], spec["fout"])}
        elif kind == "loop":
            outs = {name: looped(pcm(os.path.join(src_dir, spec["src"]), spec["start"], spec["end"]), spec["cross"])}
        elif kind == "join":
            parts = [pcm(os.path.join(src_dir, f), s, e) for f, s, e in spec["parts"]]
            # each part to the same loudness first (one is quieter than the other), then one after the other, round
            parts = [p * 10.0 ** ((spec["level"][0] - loudest(p, tmp)) / 20.0) for p in parts]
            joined = parts[0]
            for p in parts[1:]:
                joined = crossfaded(joined, p, spec["cross"])
            outs = {name: looped(joined, spec["cross"])}
        elif kind == "swells":
            cut = swells(pcm(os.path.join(src_dir, spec["src"])), spec["count"])
            if len(cut) < spec["count"]:
                raise SystemExit(f"{spec['src']}: only {len(cut)} swells")
            outs = {f"{name}_{i + 1}": c for i, c in enumerate(cut)}
        else:
            raise SystemExit(f"{name}: unknown kind {kind}")
        for clip, a in outs.items():
            a, gain = levelled(a, spec["level"], tmp)
            ogg(a, os.path.join(OUT, clip + ".ogg"), tmp)
            report.append((clip, len(a) / RATE, gain, loudest(a, tmp), 20.0 * np.log10(np.abs(a).max())))
    return report


def original_entry(event):
    with zipfile.ZipFile(os.path.join(ROOT, "input", "hexhaki-2.1.0.jar")) as jar:
        return json.loads(jar.read("assets/hexhaki/sounds.json"))[event]


def update(report_sources):
    with open(SOUNDS, encoding="utf-8") as h:
        sounds = json.load(h)
    with open(LANG, encoding="utf-8") as h:
        lang = json.load(h)
    replaced = set()
    for event, (clips, distance, subtitle, loop) in EVENTS.items():
        old = sounds.get(event)
        if old is not None:
            for s in old.get("sounds", []):
                n = s if isinstance(s, str) else s.get("name", "")
                if n.startswith("hexhaki:piece/") and not n.startswith("hexhaki:piece/owner/"):
                    replaced.add(n[len("hexhaki:piece/"):])
        if old is None and event in ORIGINAL:
            old = original_entry(event)  # the original's own: its subtitle kept
        entry = {"subtitle": old["subtitle"] if old is not None and "subtitle" in old else f"subtitles.hexhaki.{event}", "sounds": []}
        for clip, volume, pitch in clips:
            s = {"name": f"hexhaki:piece/{clip}"}
            if volume != 1.0:
                s["volume"] = volume
            if pitch != 1.0:
                s["pitch"] = pitch
            s["attenuation_distance"] = distance
            entry["sounds"].append(s)
        sounds[event] = entry
        if subtitle is not None:
            lang[f"subtitles.hexhaki.{event}"] = subtitle
    with open(SOUNDS, "w", encoding="utf-8") as h:
        json.dump(sounds, h, indent=2, ensure_ascii=False)
        h.write("\n")
    with open(LANG, "w", encoding="utf-8") as h:
        json.dump(lang, h, indent=2, ensure_ascii=False)
        h.write("\n")
    # the clips the owner's replaced that nothing plays any more: gone (their credits stay in their folders' SOURCES.txt)
    text = json.dumps(sounds)
    gone = []
    for clip in sorted(replaced):
        if f'"hexhaki:piece/{clip}"' not in text:
            path = os.path.join(PIECE, clip + ".ogg")
            if os.path.exists(path):
                os.remove(path)
                gone.append(clip)
    with open(os.path.join(OUT, "SOURCES.txt"), "w", encoding="utf-8") as h:
        h.write("The owner's own recordings (input/sounds/NewSounds.zip, made by the owner for HexPiece), cut, faded and levelled by "
                "tools/owner_sounds.py.\n")
        for clip, src in sorted(report_sources.items()):
            h.write(f"{clip}.ogg: the owner's own recording ({src})\n")
    return gone


def sources():
    out = {}
    for name, spec in CLIPS.items():
        src = ", ".join(p[0] for p in spec["parts"]) if spec["kind"] == "join" else spec["src"]
        if spec["kind"] == "swells":
            for i in range(spec["count"]):
                out[f"{name}_{i + 1}"] = src
        else:
            out[name] = src
    return out


def main():
    with tempfile.TemporaryDirectory() as tmp:
        src_dir = os.path.join(tmp, "src")
        unpack(src_dir)
        report = make(tmp, src_dir)
    gone = update(sources())
    print(f"{'clip':24} {'seconds':>7} {'gain dB':>8} {'loudest':>8} {'peak':>6}")
    for clip, seconds, gain, m, peak in report:
        print(f"{clip:24} {seconds:7.2f} {gain:8.1f} {m:8.1f} {peak:6.1f}")
    print("deleted (replaced, played by nothing):", ", ".join(gone) or "none")


if __name__ == "__main__":
    main()
