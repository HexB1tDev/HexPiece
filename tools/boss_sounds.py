#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The labelled roars and the bosses' themes (input/sounds/labeled/New_Labeled_Sounds.zip and input/boss_themes/Themes_bosses.zip,
kept verbatim) cut, faded and levelled into the jar the way tools/owner_sounds.py makes HexPiece's other recordings:

- the roars (sounds/piece/boss, mono 44.1 kHz Ogg Vorbis, heard where the creature is): the Kraken's and Pyrrhax's two, each from its
  first sound to its tail's end, levelled at owner_sounds.BLAST (they are as big as the explosions), into the roar events
  boss/BossSounds keeps for them;
- the themes (sounds/piece/theme, stereo 44.1 kHz Ogg Vorbis, streamed: music, heard the same everywhere): each from its first sound to
  where its own fade-out dies, that fade laid over its start (equal power), so played round and round it goes on without a seam or a gap;
  levelled to THEME's integrated loudness (music under the fight, never over it), its peaks under the ceiling. A quiet opening is brought
  up first (LIFTED), so that a theme is heard from its first seconds. Each theme has two events: streamed, and, its name with _whole after
  it, loaded whole, for a sound engine with no channel left for a stream (client/boss/BossTheme).

Usage: python3 tools/boss_sounds.py [--into DIR]   (rewrites sounds/piece/boss and sounds/piece/theme and their events in sounds.json;
--into writes the clips under DIR instead and leaves sounds.json alone: a dry run to listen to)
"""
import hashlib
import io
import json
import os
import subprocess
import sys
import tempfile
import zipfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from owner_sounds import BLAST, RATE, fades, levelled, limited, ogg, pcm, wav  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ROARS_ZIP = os.path.join(ROOT, "input", "sounds", "labeled", "New_Labeled_Sounds.zip")
ROARS_SHA256 = "4ef3c32ffd70005f69cda7866c100faab1298611c902f774f462282d6f203266"
THEMES_ZIP = os.path.join(ROOT, "input", "boss_themes", "Themes_bosses.zip")
THEMES_SHA256 = "eefe442c1f30c274416708937c47f3737d62d6a373cefc716ec1ced20e82997e"
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")
LANG = os.path.join(ASSETS, "lang", "en_us.json")

# the themes' level: integrated loudness (LUFS) and peak ceiling (dBFS): music under the fight's own sounds
THEME = (-17.0, -1.5)
# a quiet opening (theme -> its seconds) brought up to this far under the theme's own loudness, by at most so much (dB)
LIFTED = {"kraken": 20.0}
LIFT_TO, LIFT_MOST = -4.0, 11.0

# clip -> (the source file, start, end, fade in, fade out: seconds)
ROARS = {
    "kraken_roar": ("KrakenRoar.mp3", 0.0, 7.3, 0.02, 1.4),
    "pyrrhax_roar_1": ("PyrrhaxRoar#1.mp3", 0.0, 4.6, 0.01, 0.9),
    "pyrrhax_roar_2": ("PyrrhaxRoar#2.mp3", 0.08, 4.7, 0.02, 0.9),
}
# theme -> the source file
THEMES = {
    "pyrrhax": "Pyyrhax_theme.mp3",
    "kraken": "Kraken_Theme.mp3",
}
# event -> (its clips under sounds/piece, how far it carries (blocks), its subtitle); a theme (None: heard wherever it is played) is
# streamed unless its name ends in _whole, and has no subtitle, as the game's own music has none
EVENTS = {
    "piece.kraken.roar": (["boss/kraken_roar"], 160, "The Kraken roars"),
    "piece.dragon.roar": (["boss/pyrrhax_roar_1", "boss/pyrrhax_roar_2"], 160, "Pyrrhax roars"),
    "piece.boss.theme_pyrrhax": (["theme/pyrrhax"], None, None),
    "piece.boss.theme_kraken": (["theme/kraken"], None, None),
    "piece.boss.theme_pyrrhax_whole": (["theme/pyrrhax"], None, None),
    "piece.boss.theme_kraken_whole": (["theme/kraken"], None, None),
}


def unpack(path, digest, tmp):
    with open(path, "rb") as h:
        data = h.read()
    if hashlib.sha256(data).hexdigest() != digest:
        raise SystemExit(f"{path} is not the file this was made for")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        z.extractall(tmp)


def stereo(path):
    """The whole recording, stereo at RATE: an (n, 2) array."""
    raw = subprocess.run(["ffmpeg", "-v", "error", "-hide_banner", "-i", path, "-ac", "2", "-ar", str(RATE), "-f", "f32le", "-"],
                         capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.float32).astype(np.float64).reshape(-1, 2)


def envelope(a, hop):
    n = len(a) // hop
    mono = a[:n * hop].mean(axis=1) if a.ndim == 2 else a[:n * hop]
    return 20.0 * np.log10(np.sqrt((mono.reshape(n, hop) ** 2).mean(axis=1)) + 1e-9)


def lifted(a, seconds):
    """The first {seconds} of a theme whose opening is quiet, brought up toward its body's loudness; smooth, and back to nothing by then."""
    hop = RATE // 10
    env = envelope(a, hop)
    loud = np.where(env > env.max() - 45.0)[0][0]
    n = int(seconds * 10)
    body = 10.0 * np.log10(np.mean(10.0 ** (env[loud + n:-60] / 10.0)))
    # the loudness round each tenth of a second (two seconds of it), how far under where it should be
    power = np.convolve(10.0 ** (env / 10.0), np.ones(21) / 21, mode="same")
    under = np.clip(body + LIFT_TO - 10.0 * np.log10(power + 1e-12), 0.0, LIFT_MOST)[:loud + n]
    under *= np.clip((loud + n - np.arange(loud + n)) / 30.0, 0.0, 1.0)
    under = np.convolve(np.pad(under, (15, 15), mode="edge"), np.ones(31) / 31, mode="valid")
    gain = np.interp(np.arange(len(a)) / hop, np.arange(len(under)) + 0.5, under, right=0.0)
    return a * (10.0 ** (gain / 20.0))[:, None], under.max()


def theme_loop(a):
    """From its first sound to where its fade-out dies (45 dB under its loudest tenth of a second), that fade-out laid over its start
    (equal power: the fade's own fall carries the end, the start rises under it): round and round with no seam and no gap."""
    hop = RATE // 10
    env = envelope(a, hop)
    top = env.max()
    loud = np.where(env > top - 45.0)[0]
    start, end = loud[0] * hop, (loud[-1] + 1) * hop
    a = a[start:end]
    # the fade-out: from the last tenth still within 12 dB of the track's loudest stretch (its last second's run down)
    env = envelope(a, hop)
    body = np.where(env > top - 12.0)[0]
    tail = max(int(1.0 * RATE), len(a) - (body[-1] + 1) * hop)
    tail = min(tail, int(6.0 * RATE))
    t = np.linspace(0.0, np.pi / 2, tail)[:, None]
    head = a[:tail] * np.sin(t)
    end_part = a[len(a) - tail:]
    # the end's own fade carries it out; the start rises under it
    mixed = end_part + head
    return np.concatenate([mixed, a[tail:len(a) - tail]]), tail / RATE


def integrated(a, tmp):
    path = os.path.join(tmp, "measure.wav")
    stereo_wav(a / max(1e-9, np.abs(a).max()) * 0.5, path)
    out = subprocess.run(["ffmpeg", "-nostats", "-hide_banner", "-i", path, "-af", "ebur128", "-f", "null", "-"], capture_output=True,
                         text=True).stderr
    value = [line for line in out.splitlines() if line.strip().startswith("I:")][-1]
    return float(value.split()[1]) - 20.0 * np.log10(0.5 / max(1e-9, np.abs(a).max()))


def stereo_wav(a, path):
    pcm16 = (np.clip(a, -1.0, 1.0) * 32767.0).astype("<i2").reshape(-1)
    with open(path, "wb") as h:
        h.write(b"RIFF" + (36 + 2 * len(pcm16)).to_bytes(4, "little") + b"WAVEfmt " + (16).to_bytes(4, "little")
                + (1).to_bytes(2, "little") + (2).to_bytes(2, "little") + RATE.to_bytes(4, "little") + (RATE * 4).to_bytes(4, "little")
                + (4).to_bytes(2, "little") + (16).to_bytes(2, "little") + b"data" + (2 * len(pcm16)).to_bytes(4, "little"))
        h.write(pcm16.tobytes())


def stereo_ogg(a, out, tmp):
    path = os.path.join(tmp, "out.wav")
    stereo_wav(a, path)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-hide_banner", "-i", path, "-c:a", "libvorbis", "-q:a", "5", "-ac", "2", "-ar",
                    str(RATE), "-fflags", "+bitexact", "-flags:a", "+bitexact", "-serial_offset", "7", out], check=True)


def theme_levelled(a, tmp):
    target, ceiling = THEME
    gain = target - integrated(a, tmp)
    a = a * 10.0 ** (gain / 20.0)
    peak = 20.0 * np.log10(max(1e-9, np.abs(a).max()))
    if peak > ceiling:
        # the peaks eased under the ceiling, the two channels together (one gain for both: the picture never shifts)
        need = np.abs(a).max(axis=1)
        g = limited(need, ceiling) / np.maximum(need, 1e-12)
        a = a * g[:, None]
    return a, gain


def make(into=None):
    boss = os.path.join(into or os.path.join(ASSETS, "sounds", "piece"), "boss")
    theme = os.path.join(into or os.path.join(ASSETS, "sounds", "piece"), "theme")
    os.makedirs(boss, exist_ok=True)
    os.makedirs(theme, exist_ok=True)
    report = []
    with tempfile.TemporaryDirectory() as tmp:
        unpack(ROARS_ZIP, ROARS_SHA256, tmp)
        unpack(THEMES_ZIP, THEMES_SHA256, tmp)
        for name, (src, start, end, fin, fout) in ROARS.items():
            a = fades(pcm(os.path.join(tmp, src), start, end), fin, fout)
            a, gain = levelled(a, BLAST, tmp)
            ogg(a, os.path.join(boss, name + ".ogg"), tmp)
            report.append(f"boss/{name}: {len(a) / RATE:.2f} s, {gain:+.1f} dB")
        for name, src in THEMES.items():
            a = stereo(os.path.join(tmp, src))
            if name in LIFTED:
                a, most = lifted(a, LIFTED[name])
                report.append(f"theme/{name}: its opening brought up by at most {most:.1f} dB")
            a, cross = theme_loop(a)
            a, gain = theme_levelled(a, tmp)
            stereo_ogg(a, os.path.join(theme, name + ".ogg"), tmp)
            report.append(f"theme/{name}: {len(a) / RATE:.2f} s round, its fade laid {cross:.2f} s over its start, {gain:+.1f} dB")
    return report


def events():
    with open(SOUNDS, encoding="utf-8") as h:
        sounds = json.load(h)
    with open(LANG, encoding="utf-8") as h:
        lang = json.load(h)
    for event, (clips, reach, subtitle) in EVENTS.items():
        entries = []
        for clip in clips:
            entry = {"name": "hexhaki:piece/" + clip}
            if reach is None:
                if not event.endswith("_whole"):
                    entry["stream"] = True
            else:
                entry["attenuation_distance"] = reach
            entries.append(entry)
        if subtitle is None:
            sounds[event] = {"sounds": entries}
            lang.pop("subtitles.hexhaki." + event, None)
            continue
        sounds[event] = {"subtitle": "subtitles.hexhaki." + event, "sounds": entries}
        lang["subtitles.hexhaki." + event] = subtitle
    with open(SOUNDS, "w", encoding="utf-8") as h:
        json.dump(sounds, h, indent=2, ensure_ascii=False)
        h.write("\n")
    with open(LANG, "w", encoding="utf-8") as h:
        json.dump(lang, h, indent=2, ensure_ascii=False)
        h.write("\n")


def main():
    into = sys.argv[sys.argv.index("--into") + 1] if "--into" in sys.argv else None
    for line in make(into):
        print(line)
    if into is None:
        events()


if __name__ == "__main__":
    main()
