# HexPiece: handoff at 5.5.4 (the hull collection), then CREWS, the questions, then THE OWNER'S PROGRESSION LIST (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.4). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.3.md and next-ai-5.5.2.md (whole: their rules and questions stand), next-ai-5.5.1.md, next-ai-5.5.0.md,
  next-ai-5.4.9.md.
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions) and **docs/handoff/owner-requests-progression.md (the owner's NEXT
  list)**.
- Before any ship work: next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **Every standing rule of next-ai-5.5.3.md
stands** (the owner's words, the Efficiency Protocol, the renders rule, the weekly usage, the wake-ups, first person cancelled, no old
worlds, one Fruit card and one Style card).

**THE ORDER, FROM HERE:**
1. Check 5.5.4's runs are green (if not, fix that first).
2. Crews (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 gives the sea's ships first; like the hull patch, it may not merge: build
   it fresh on today's code with the patch as the blueprint), the rest of the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch: see
   what 5.5.2's ShipDetail left worth having), the waiting questions (below and in the handoffs before).
3. **The owner's next list:** docs/handoff/owner-requests-progression.md.
4. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.2 | the HUD and keys, the HUD bugs, Haki on at the start, ship detail by distance | green |
| 5.5.3 | the Conqueror's Haki rework | green |
| 5.5.4 | the hull collection | this push: check |

## 1. What 5.5.4 made (release notes 5.5.4)

The 5.2.3 parked patch (docs/handoff/hull-shells-wip-5.2.3.patch) did not merge any more (build.py's model pipeline, the grid of squares
and the furniture had all changed since): it was built fresh with the patch as the blueprint.
- **tools/hull_shells.py** (the blueprint's, its socket-era "blocked" places out): catalog (the zip's hull_catalog.json, checked: a cube
  swap at bind pose on the hull bone), shell_cubes, swapped, differing, compose (the bones a shell changes as leaf bones
  `<bone>__shell_<id>`, the parent's own cubes moved to `<bone>__shell_standard`), solid_delta, key; SHELL_TRAITS (HexPiece's: deep_v
  1.10 speed 0.95 turn; round_bilge 0.95 speed 1.10 hull; icebreaker 0.92 speed 0.95 turn 1.25 hull, ice; twin_keel 1.10 turn).
- **tools/middle_deck.py**: the blueprint's GRAZE fix in unpierced (the deep-V Breakwater's cutwater).
- **build.py**: ship_model(job) (every step a ship's model takes: fleet_merge, sheet_faces, middle_deck, cabin_walls, banner_rows,
  ship_fixes; used for her standard rigs and every shell), shell_model (a shell's working-rig model, cached under build/hull-shells by a
  hash of all it is made from), hull_shell_assets (the 24 shells made side by side by a 4-process pool; every rig's model composed with
  them (a shell's bones in her other rigs are her working rig's, checked the same); her definition's "shells" (id, name, bones, remove,
  add, speed, turn, hull, ice) and "shell_bones"; each shell's grid of squares data/hexpiece/dockyard/grid/<ship>__<shell>.json read off
  that shell's own model and solids); deck_grid(name=...) so the shells' grids keep caches of their own; the standard grid from her
  uncomposed model. A clean build makes the shells (about ten minutes on four cores); a rebuild reads them from the cache.
- **fleet/ShipType**: Shell(id, name, bones, remove, add, speed, turn, hull, ice), STANDARD_SHELL, shells, shellBones, shell, worn().
  **fleet/ShipTypes**: shells() parsed, parse(id, json, shell) (her standard solids less remove, plus add; hull strength by its factor),
  shelled(type, shell) (made once, kept: SHELLED), fitted carries the shell; its furniture rooms on the shell's grid.
  **fleet/ShipMotion.shell(speed, turn)**. **fleet/Dockyard.rooms(ship, shell)**.
- **fleet/FleetShip**: shell (saved in her outfit tag; not hers: the standard), maxHealth no longer final (her shell's strength; her
  damage kept as a share in refit), refit into ShipTypes.shelled, motion.shell, breakIce (ice, packed, blue, frosted before her bow:
  Minecraft's break event 2001 and water), blocked(level, frame, type), previewShell and drawnShellBones (the menu's trial).
- **client/fleet/FleetModel**: every shell bone hidden but the drawn shape's.
- **The Shape tab** (ui/ShipyardView SHAPE 7: rows of name, traits (Shipwright.traits), cost (Shipwright.shell), Refit; a row clicked tried
  on her, the menu docked beside her) and **server/ShipyardServer.shell / shellBlocked** (Shipwright.SHELL 10: only at a shipwright's
  dock, her way under Shipwright.SHELL_STILL, helm and guns clear, room where she lies (FleetShip.blocked with the new type), every piece
  of her furniture with room on the new shell's squares (Dockyard.refused)); the trade-up carries her shape where the bigger hull has it.
- **tools/fleet_view.py --shell=ID**; tools/preview/UiPreview `<dir> shapes`.
- Tests: DeckTests (every shell of every ship, bare and fitted, through standing, walking, stairs, flights, jumping, landing, overboard,
  relog and mobs; the shells' traits and strength), FleetTests.shellsMenu.
- Renders (judged, SENT): docs/images/hull-shapes-5.5.4.png, docs/images/shipyard-shape-5.5.4.png.

## 2. Defects I named and left

- Only the owner can see a hull refitted, the icebreaker breaking ice and the new handling in game.
- The Integration brief's legacy furniture migration was not needed (no old worlds) and its live-state migration likewise.
- A clean build (GitHub's) makes the 24 shells and their grids anew: the build is about ten minutes longer there.
- next-ai-5.5.3.md section 2 and before stand.

## 3. NEXT: crews and the questions, then the owner's Progression list (THE ORDER above).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions 44 to 49 (next-ai-5.5.3.md), and:
50. (5.5.4) The hull shapes' handling is HexPiece's (the pack gives only shapes and names): a clipper +10% speed, a round-bilge +10%
    hull, an icebreaker +25% hull and breaks ice but slower, a twin-keel +10% turning. Change any? Default: as is.
51. (5.5.4) A refit costs planks and iron by her size (an icebreaker's iron blocks); back to her own hull planks only. Cheaper, dearer?
    Default: as is.
