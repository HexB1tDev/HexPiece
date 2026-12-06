"""Prototype: the flagships' post lantern as a furniture piece (its cubes at the origin, its own small texture)."""
import io, json, sys, zipfile
from PIL import Image

def lantern(geo_bytes, tex_bytes, bone="lantern_0_0"):
    geo = json.loads(geo_bytes)["minecraft:geometry"][0]
    b = next(b for b in geo["bones"] if b["name"] == bone)
    cubes = b["cubes"]
    # its regions of her texture: each face's uv box
    boxes = []
    for c in cubes:
        for f in c["uv"].values():
            (u, v), (w, h) = f["uv"], f["uv_size"]
            boxes.append((min(u, u + w), min(v, v + h), max(u, u + w), max(v, v + h)))
    regions = sorted(set(boxes))
    # merge overlapping regions into blocks
    blocks = []
    for r in regions:
        for i, b2 in enumerate(blocks):
            if r[0] < b2[2] and b2[0] < r[2] and r[1] < b2[3] and b2[1] < r[3] or (r[0] >= b2[0] and r[2] <= b2[2] and r[1] >= b2[1] and r[3] <= b2[3]):
                blocks[i] = (min(r[0], b2[0]), min(r[1], b2[1]), max(r[2], b2[2]), max(r[3], b2[3]))
                break
        else:
            blocks.append(r)
    tex = Image.open(io.BytesIO(tex_bytes)).convert("RGBA")
    out = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    at = {}
    x = 0
    for blk in blocks:
        w, h = int(blk[2] - blk[0]), int(blk[3] - blk[1])
        out.paste(tex.crop((int(blk[0]), int(blk[1]), int(blk[2]), int(blk[3]))), (x, 0))
        at[blk] = (x - blk[0], -blk[1])
        x += w + 1
    assert x <= 33, x
    # the cubes: centred on x/z, foot at 0
    xs = [c["origin"][0] + c["size"][0] / 2 for c in cubes if c["size"][1] > 20]
    zs = [c["origin"][2] + c["size"][2] / 2 for c in cubes if c["size"][1] > 20]
    cx, cz = xs[0], zs[0]
    y0 = min(c["origin"][1] for c in cubes)
    new = []
    for c in cubes:
        n = json.loads(json.dumps(c))
        n["origin"] = [round(c["origin"][0] - cx, 4), round(c["origin"][1] - y0, 4), round(c["origin"][2] - cz, 4)]
        for f in n["uv"].values():
            (u, v), (w, h) = f["uv"], f["uv_size"]
            box = (min(u, u + w), min(v, v + h), max(u, u + w), max(v, v + h))
            blk = next(b2 for b2 in blocks if box[0] >= b2[0] and box[2] <= b2[2] and box[1] >= b2[1] and box[3] <= b2[3])
            dx, dy = at[blk]
            f["uv"] = [u + dx, v + dy]
        new.append(n)
    model = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.hexpiece.deck_lantern",
             "texture_width": 32, "texture_height": 32}, "bones": [{"name": "deck_lantern", "pivot": [0, 0, 0], "cubes": new}]}]}
    buf = io.BytesIO(); out.save(buf, "PNG")
    return model, buf.getvalue()

if __name__ == "__main__":
    jar = zipfile.ZipFile(sys.argv[1])
    m, png = lantern(jar.read("assets/hexpiece/geo/vermilion_wyrm.geo.json"), jar.read("assets/hexpiece/textures/entity/ship/vermilion_wyrm.png"))
    open("/tmp/claude-0/s/012397155132/scratchpad/lantern/deck_lantern.geo.json", "w").write(json.dumps(m, indent=1))
    open("/tmp/claude-0/s/012397155132/scratchpad/lantern/deck_lantern.png", "wb").write(png)
    for c in m["minecraft:geometry"][0]["bones"][0]["cubes"]:
        print(c["origin"], c["size"], c["uv"]["north"])
