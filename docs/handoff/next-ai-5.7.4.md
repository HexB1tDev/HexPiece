# HexPiece: handoff at 5.7.4 (the full review, step 2: the P menu's leftovers) (read next-ai-5.7.3.md, then next-ai-5.7.2.md whole: it is the full handoff; this adds 5.7.4)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS WORK THIS BRANCH AT ONCE (2026-12-11).** 5.7.1 and 5.7.3
are one session's; 5.7.2 and 5.7.4 the other's. This one built its own 5.7.3 at the same time as the other's, found it on the remote at
push time, and rebuilt only the parts the other's 5.7.3 had not done on top of it as 5.7.4. So: `git fetch` before every push, read the
newest handoff before starting an item, and say in your handoff which item you take next. Their work comes first: never redo or
overwrite it.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE) and next-ai-5.7.2.md stands. THE ORDER: next-ai-5.7.2.md's, minus what 5.7.3 and 5.7.4 did.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.7.1 | The full review, step 1 (session A) | Release green (Build superseded by 5.7.2's push) |
| 5.7.2 | The full review, step 1 finished (session B) | Build green, Release green |
| 5.7.3 | The full review, step 2: what 5.7.0 left dead (session A) | check |
| 5.7.4 | The full review, step 2: the P menu's Style & Haki leftovers (session B) | pushed with this handoff: check |

## 1. What 5.7.4 made (nothing visible)

- **ui/LogbookView:** style() (the fighting style's move list for the old Style & Haki page) and Data's haki, hakiRanks, fruitMastery
  and styleHaki removed, with the sample's Haki sections. 5.7.0 took the page out of the menu, but its contents were still built at
  every open. (5.7.3 had removed overview() and HAKI; 5.7.4 removes the rest.) Unused imports (Alignment, Slot, StyleMove) went too.
- **client/LogbookData:** haki() (each Haki's techniques from the original's HakiMasteryScreen), pretty, swordsman, permanent, TYPES,
  COLOURS, NAMES and the HakiClientState, HakiMasteryScreen, HakiRank and HakiType imports removed. quick() stays: it names the
  quick slots.
- **MenuTests:** the style page's checks went with the page. The scrolling check now uses a 40-line page of its own (`LONG`), and
  the Galaxy Fist check reads the fruit pages. tools/preview/UiPreview builds Data the new way. Its log renders (logbook-*.png) are
  unchanged: logbook-fruit-kit and logbook-marine were looked at.

## 2. Still to do (THE FULL REVIEW, the rest)

- The Style and Haki pages' server senders and packets (from next-ai-5.7.3.md): the client no longer reads the original's Haki
  mastery screen data for the log. Check whether anything of HexPiece's own still sends data only that page used.
- The client frame cost of the fruits' effects (ItsuFx.emit, PhoenixFx.emit, PikaFx.draw allocate per call).
- More dead code: a class-level scan finds no unreferenced class. **Session B TAKES THIS NEXT (5.7.5): the method-level sweep.**
  A scan for methods named nowhere but at their own declaration (src, tests, tools, patch, stubs, verify) found these:
  - The Mochi Awakening's Trident Lacerations. Nothing calls MochiMoves.tridentSwing since the owner said "I don't want this
    trident" (the awakened left click is the game's own punch). So its whole chain is dead: the hit, the fx kind, Mogura in the
    hand (MochiClient, MochiFx's MOGURA/SWINGS/STRUCK), MochiV2's trident part, MochiDraw.trident, MochiArt's Mogura colours,
    MochiKit.TRIDENT, the five mochi_trident clips, MochiPoses a18 to a22, HandMoves' cases, tools/mochi_anims.py's trident(),
    MochiShots' mtrident, and HudTests' trident checks.
  - Single methods: PieceProfile.styleMastery, FruitLore.styledName, MochiFx.ownHand, PikaFx.kickCharging, KatanaMesh.quadIndices,
    ShipLook.clothShade, AstralBody.ownerId, ItsuForm.childOf, takeoffWings and gustLift, MochiDraw.clawMass and clawSpike,
    SeaFighter.currentMove, StyleServer.moveOf, NapoleonRules.offHead, and RyouServer.chooseRyou with its AURA key and the
    OLD_CHOICE removal (3.6.0's Ryou colour menu, gone since the will decides the colour).
  - Keep SeaBeast.getParts: Forge calls it.
- Looked at and left (session B): the original's mastery training is off at its source (server/OnePower turns every award into
  nothing), so it never fights OnePower's sync. The Phoenix keeps its per-frame buffers per bird (a few vectors a frame).
- The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.
