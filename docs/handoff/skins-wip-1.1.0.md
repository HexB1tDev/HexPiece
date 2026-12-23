# The people's skins, stances and walks (for 1.1.0, not in the mod yet)

`skins-wip-1.1.0.patch` holds the code, over `bed-wip-1.0.9.patch`:

    git apply docs/handoff/bed-wip-1.0.9.patch
    git apply docs/handoff/skins-wip-1.1.0.patch

- **Townswomen**: 51 looks more (`CivilianRules.GIRLS`, looks 34 to 84), each in her own clothes: the 50 skins of a pack supplied by
  HexB1tDev and the one of `art/swim/bikini.png`. `tools/girls.py` makes each ready (open eyes, shut eyes for the blink, no mouth, slim
  arms, a living skin tone, prints taken off). Every other woman (trades, pirates, Marines) has the head and hair of one of them, dyed.
- **Swimwear**: every woman's top is the one of `art/swim/bikini.png`, in 8 cuts and in every colour (`tools/swim_skins.py`).
- **Stances** (`npc/Stance`): a hand at the hip, a hand in the hair, hands behind the back, arms folded; **walks**: STRUT and SASHAY
  (`npc/Walk`), women's. The bodies stay the game's own boxes: no rounded figures.
- **The pack's pictures are not in this repository**: it came without a licence. Its `girlN.png` go to `art/girls/girl_N.png`; then
  `python3 tools/npc_skins.py` and `python3 tools/swim_skins.py` paint every texture again. Before they are published: the author's name
  and terms in `art/girls/SOURCES.txt` and CREDITS.md, `art/npc/SOURCES.txt` corrected, the README's picture of the people taken again.
- Checked: compiled, every reference proven, the static checks, 70 of 72 suites; DragonTests and WildTests read the finished jar and run in the full
  build.
