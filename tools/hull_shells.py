# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.5.4 (built fresh on 5.2.3's parked work: docs/handoff/hull-shells-wip-5.2.3.patch; the owner's list: "the hull collection", input/fleet/addon/HexPiece_Hull_Collection.zip, SHA pinned in
build.py: four hull shells a ship, its hull_catalog.json: "Replace only the named hull bone's direct cubes with the referenced geometry
root's direct cubes at identity bind pose. Keep its parent, pivot, child bones, deck and rails ... Build the collision set from the base
definition, subtract remove_solid_ids and add add_solids"): each shell built into her model at build time, beside her standard hull.

How (build.py fleet_assets): every rig's model is made once more for each shell with the hull bone's own cubes swapped for the shell's
(`swapped`), through the same steps as her standard one (her middle floor, banners, ship_fixes' mending: a shell's planks meet her
decks, bulwarks and picture rails differently, so a few of those bones mend differently too). `compose` then lays each bone that came
out different (the hull always; on some hulls her bulwarks, hold outfit, a picture rail, her lower decks) as leaf bones under it:
`<bone>__shell_standard` (its own cubes, moved: a parent bone keeps its children) and `<bone>__shell_<option>` for each shell it differs
for, the same pivot, no rotation (they move as the bone moves). Her definition's "shells" say which of those bones each shell shows
(client/fleet/FleetModel hides the rest), and how her solids change (fleet/ShipTypes.shelled): the catalog's own, and where a shell's
mending gives her different solids (a picture rail's stanchions), those too. Each shell has its own grid of squares (tools/deck_grid.py on
the shell's model and solids: data/hexpiece/dockyard/grid/<ship>__<shell>.json), so her furniture stands where that hull has room.

Not the catalog's: what each shell is like at sea (HexPiece's, named in the release notes): SHELL_TRAITS.
"""
import hashlib
import json
import os

CATALOG = "data/hexpiece/dockyard/hull_catalog.json"
STANDARD = "standard"
# 5.2.3: how each shell sails (speed and turning as factors of her rig's, her hull's strength as a factor of her own) and whether her
# bow breaks the ice before her: the catalog gives only shapes and names, these are HexPiece's (the labels: a clipper is quick, a
# merchant round-bilge stout, an armoured icebreaker strong and slow, a twin-keel coaster handy)
SHELL_TRAITS = {
    STANDARD: {"name": "Standard hull", "speed": 1.0, "turn": 1.0, "hull": 1.0, "ice": False},
    "deep_v": {"speed": 1.10, "turn": 0.95, "hull": 1.0, "ice": False},
    "round_bilge": {"speed": 0.95, "turn": 1.0, "hull": 1.10, "ice": False},
    "icebreaker": {"speed": 0.92, "turn": 0.95, "hull": 1.25, "ice": True},
    "twin_keel": {"speed": 1.0, "turn": 1.10, "hull": 1.0, "ice": False},
}
ORDER = (STANDARD, "deep_v", "round_bilge", "icebreaker", "twin_keel")
SHELL_BONE = "__shell_"


def catalog(hull_zip):
    """{ship: [row]} of the hull collection's catalog, in ORDER (each row checked: the operation the build does, its geo in the zip)."""
    names = set(hull_zip.namelist())
    rows = {}
    for row in json.loads(hull_zip.read(CATALOG)):
        if row.get("operation") != "replace_cubes" or row.get("source_geometry_bone") != "root" \
                or row.get("transform") != "identity_bind_pose" or row.get("exclusive_slot") != "hull_shell":
            raise RuntimeError(f"hull collection: {row.get('ship')} {row.get('option')}: not a hull-cube swap at bind pose")
        if row["option"] not in SHELL_TRAITS or row["option"] == STANDARD:
            raise RuntimeError(f"hull collection: {row['ship']} {row['option']}: a shell HexPiece has no traits for (SHELL_TRAITS)")
        if geo_entry(row) not in names:
            raise RuntimeError(f"hull collection: {row['ship']} {row['option']}: its geo {row['asset']} is not in the zip")
        rows.setdefault(row["ship"], []).append(row)
    for ship in rows:
        rows[ship].sort(key=lambda r: ORDER.index(r["option"]))
    return rows


def geo_entry(row):
    ns, path = row["asset"].split(":", 1)
    return f"assets/{ns}/{path}"


def shell_cubes(hull_zip, row):
    """The shell's cubes: its geo's root bone's own (the catalog's count checked)."""
    geo = json.loads(hull_zip.read(geo_entry(row)))["minecraft:geometry"][0]
    roots = [b for b in geo["bones"] if b["name"] == row["source_geometry_bone"]]
    if len(roots) != 1:
        raise RuntimeError(f"hull collection: {row['asset']}: no single bone {row['source_geometry_bone']}")
    cubes = roots[0].get("cubes", [])
    if "cube_count" in row and len(cubes) != row["cube_count"]:
        raise RuntimeError(f"hull collection: {row['asset']}: {len(cubes)} cubes, the catalog says {row['cube_count']}")
    return cubes


def swapped(geo_bytes, bone, cubes):
    """Her model (bytes) with {@code bone}'s own cubes swapped for {@code cubes} (its parent, pivot and children kept)."""
    data = json.loads(geo_bytes)
    found = [b for b in data["minecraft:geometry"][0]["bones"] if b["name"] == bone]
    if len(found) != 1:
        raise RuntimeError(f"hull shell: her model has no single bone {bone}")
    found[0]["cubes"] = json.loads(json.dumps(cubes))
    return json.dumps(data, separators=(",", ":")).encode()


def differing(standard, variants):
    """{bone: [options]}: each bone whose cubes differ from her standard model's in a shell's model (every other key the same)."""
    base = {b["name"]: b for b in json.loads(standard)["minecraft:geometry"][0]["bones"]}
    out = {}
    for option, model in variants.items():
        bones = json.loads(model)["minecraft:geometry"][0]["bones"]
        if [b["name"] for b in bones] != list(base):
            raise RuntimeError(f"hull shell {option}: her bones differ from her standard model's (only cubes may)")
        for b in bones:
            mine = base[b["name"]]
            if {k: v for k, v in b.items() if k != "cubes"} != {k: v for k, v in mine.items() if k != "cubes"}:
                raise RuntimeError(f"hull shell {option}: bone {b['name']} changed more than its cubes")
            if b.get("cubes", []) != mine.get("cubes", []):
                out.setdefault(b["name"], []).append(option)
    return out


def compose(standard, variants, pairs):
    """Her standard model (bytes) with each shell's bones laid in ({@code variants}: option to that shell's model; {@code pairs}:
    bone to the options it is laid for, every rig's together so all her rigs carry the same bones): (bytes, {option: [bones shown]},
    [every shell bone])."""
    data = json.loads(standard)
    geometry = data["minecraft:geometry"][0]
    shells = {o: {b["name"]: b for b in json.loads(m)["minecraft:geometry"][0]["bones"]} for o, m in variants.items()}
    out = []
    shown = {o: [] for o in [STANDARD] + list(variants)}
    every = []
    for bone in geometry["bones"]:
        out.append(bone)
        options = pairs.get(bone["name"])
        if not options:
            continue
        name = bone["name"]
        kept = {k: bone[k] for k in ("pivot", "mirror", "inflate") if k in bone}
        leaf = dict(name=name + SHELL_BONE + STANDARD, parent=name, **kept, cubes=bone.get("cubes", []))
        bone["cubes"] = []
        out.append(leaf)
        every.append(leaf["name"])
        for o in shown:
            if o not in options:
                shown[o].append(leaf["name"])
        for o in variants:
            if o in options:
                mine = dict(name=name + SHELL_BONE + o, parent=name, **kept, cubes=shells[o][name].get("cubes", []))
                out.append(mine)
                every.append(mine["name"])
                shown[o].append(mine["name"])
    if any(SHELL_BONE in b["name"] for b in geometry["bones"]):
        raise RuntimeError("hull shell: her model already has shell bones")
    geometry["bones"] = out
    return json.dumps(data, separators=(",", ":")).encode(), shown, every


def solid_delta(standard, mine):
    """(ids to remove, solids to add) that turn her standard model's own solids ({@code standard}: her mended parts' and walls') into a
    shell's ({@code mine})."""
    key = lambda s: json.dumps(s, sort_keys=True)
    have = {key(s) for s in standard}
    want = {key(s) for s in mine}
    removed = sorted({s["id"] for s in standard if key(s) not in want})
    added = [s for s in mine if key(s) not in have or s["id"] in removed]
    return removed, added


def key(*parts):
    """A cache key of everything a shell's mended model comes from."""
    h = hashlib.sha256()
    for p in parts:
        h.update(p if isinstance(p, bytes) else str(p).encode())
        h.update(b"\0")
    return h.hexdigest()
