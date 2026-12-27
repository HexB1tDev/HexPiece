# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""What the first towns' pieces are set with (worldgen/template_pool/village3), one line a piece, for town/OldTown to know such a town by:
its template, a (its air is set too) and t (each column follows the land) or -, and what its processors make of a block, a>b. Written to
src/main/resources/data/hexhaki/old_towns.txt; python3 tools/old_towns.py --check says whether that is still so."""
import glob
import json
import sys

DATA = 'src/main/resources/data/hexhaki/'
OUT = DATA + 'old_towns.txt'


def renames(name):
    """What the processor list {name} makes of a block: pairs; '' for a block that is left out."""
    if not isinstance(name, str) or not name.startswith('hexhaki:'):
        return set()
    out = set()
    for one in json.load(open(DATA + 'worldgen/processor_list/' + name[8:] + '.json'))['processors']:
        for block in one.get('blocks', []):
            out.add((block['Name'], ''))
        for rule in one.get('rules', []):
            out.add((rule['input_predicate']['block'], rule['output_state']['Name']))
    return out


def lines():
    pieces = {}
    for f in glob.glob(DATA + 'worldgen/template_pool/village3/**/*.json', recursive=True):
        for one in json.load(open(f))['elements']:
            one = one['element']
            if 'location' not in one:
                continue
            flags, of = pieces.setdefault(one['location'].split(':')[1], (set(), set()))
            flags |= ({'a'} if one['element_type'] == 'minecraft:single_pool_element' else set()) | ({'t'} if one['projection'] == 'terrain_matching' else set())
            of |= renames(one['processors'])
    short = lambda n: n.replace('minecraft:', '')
    return ''.join('%s %s %s\n' % (k, ''.join(sorted(f)) or '-', ','.join(sorted(short(a) + '>' + short(b) for a, b in r)) or '-') for k, (f, r) in sorted(pieces.items()))


if __name__ == '__main__':
    text = lines()
    if '--check' in sys.argv:
        sys.exit(0 if open(OUT).read() == text else 'tools/old_towns.py: ' + OUT + ' is not what the pools say')
    open(OUT, 'w').write(text)
    print(len(text.splitlines()), 'pieces')
