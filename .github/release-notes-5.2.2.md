# HexPiece 5.2.2: the crash on start, fixed

**Not tested in game yet.** The build and every test suite pass, and a new check proves the cause is gone. Only you can launch it.

## Your crash

Every version from **5.1.8 to 5.2.1** crashed while Minecraft was starting (your log: `GameData.init` → `BuiltInRegistries` →
`Bootstrap`). Please use **5.2.2** and delete the older HexPiece jars from your mods folder.

**What it was:** in 5.1.8 I stopped the watery footstep sounds on a ship's lowest floor. Part of that fix hooked a vanilla Minecraft
footstep method by name. **Forge removes that method and replaces it with its own version** (the same sound plus the block's position).
I had checked every name against plain Minecraft, but the game runs Minecraft *as Forge changes it*. So the hook found nothing, and
Mixin stops the game when a required hook finds nothing. That happens the moment Minecraft loads its entity class, which is at startup.

**The fix:**

- The hook now targets Forge's own version of that footstep method, so the step sounds aboard stay as you asked in 5.1.8.
- That hook is now optional: if Forge ever renamed it again, the game would still start and only that one step sound would play
  aboard.

**So it never happens again:** a new check reads Forge's own changes to every Minecraft class HexPiece touches (161 classes). The build
now fails if any of HexPiece's code or hooks names something Forge removed or changed. I ran it against the broken 5.2.1 code and it
caught this exact bug. Nothing else in HexPiece uses anything Forge removes.

## Everything else

Unchanged from 5.2.1: her chart's journey map on the chart tables (5.2.1), her lights at night (5.2.0), the middle floors and seats
(5.1.9), and everything before.

## If it still crashes

Send me the **whole** crash report: the file in your `crash-reports` folder, or `logs/latest.log`. The lines that name the cause are
the first lines and the **last "Caused by:" lines at the very bottom**; your paste stopped just before them. Also tell me which other
mods are in the folder.

## Questions for you (I kept working on the defaults meanwhile)

1. The survey instruments and the folded signals (optional fittings) floated where the old cabin table was, so they're hidden for now.
   Should they go on a shelf instead?
2. Should the evil path's voice lines wait their turn too, one sound at a time? Right now they don't.
3. The washstand: keep Minecraft's fill sounds, or make it silent?
4. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
