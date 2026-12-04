# HexPiece 5.0.2

**Your new sounds are in: all 33 of them.** Not tested in game yet: the build and every test suite pass. I can't listen to audio
here, so I matched them by measuring instead. Every clip is cropped, faded in and out, and levelled by its loudest moment, so a short
punch and a long roar come out about equally loud. The explosions and Conqueror's sit a little above the rest (about 3 dB), and
nothing goes past a safe peak, so none of them should be harsh. If any one is too loud or quiet in game, tell me which and I'll adjust
just that one.

**The ship (`Ship_Sailing` + `Ship_Sailing2`):**
- Your two recordings are joined into one long loop: the first fades into the second, and the second fades back into the first,
  3 seconds each way, so it goes round without a seam.
- It only plays while she's moving. As she gathers way it swells in gently: one sail reaches its level in about 2 seconds, full sail
  builds up over about 7. When she slows it dies away the same way (1.5 to 2.5 seconds after you drop anchor). It never pops in or
  cuts out.
- It's a little louder and slightly higher-pitched the faster she goes. You hear it from her nearest side, not from her middle.

**Where each sound plays:**

| Your file | Plays when |
|---|---|
| Conquerors_1 to 4 | Conqueror's Haki is released (one of the four each time, for all three alignments) |
| haki_clash_1 + 2 | Two Conqueror's Hakis clash (the steady part of each joined into one loop, under the struggle) |
| Armament_On_Sound | Armament Haki is turned on |
| Sword_Armament_Sound | Armament Haki spreads over a drawn blade (turned on with a blade out, or a blade drawn with it on) |
| Haki_Punching | A fighting-style punch or kick lands with Armament Haki on (and the original's Haki punch) |
| Punch_or_Kick_hit_Hakiless | A fighting-style punch or kick lands without Haki |
| Hit_Miss | A fighting-style punch or kick misses |
| Katana_Saber_Yoru_Miss_swing | Every katana, saber and Yoru swing (a little deeper on heavy cuts) |
| Katana_Saber_Yoru_HIT | A katana, saber or Yoru cut lands |
| Mace_swing_miss | Every mace swing (the silence at its start cut off) |
| Mace_Swing_Hit | A mace blow lands |
| New_Thunder_Bagua_Sound | Thunder Bagua's blow lands (the mace's M2 with Armament Haki) |
| New_Explosion_1 | Magma fruit and dragon explosions |
| Glint_Explosions | Light fruit explosions |
| Glint_Flight | Travelling as light (Z held), as a loop |
| Glint_Reflect_OFF_BLOCKS | The light bouncing off a block |
| Ito_Right_Clicks | String bullets (right click): cut into its 4 separate swells, one picked each shot |
| Ito_String_Charging | Overheat's charge. It fades out the moment you let go, never playing on after |
| Ito_BirdCage_Charge | The Birdcage's charge, as a loop while you hold N. It fades out when you let go |
| Ito_String_Sounds_Abilities | Break White and God Thread's waves, and Spider's Web |
| Ito_string_skywalk | Each step on the strings (Sora no Michi), cut to under a second |
| MagmaFruit_Sounds | A magma fist or stream thrown |
| MagmaFruit_Sounds_Flowing | The magma hound and geysers |
| Quake_Charging_move | The Gura fruit's quake gathering on the fist (a loop while held) |
| Quake_Unleash | The Gura fruit's quake let out |
| Tori_Transform / Tori_Detransform | The phoenix forming, and going back |

**Choices I made where the labels didn't fit a move exactly:**
- `MagmaFruit_Sounds_Flowing` dies away after about 2 seconds, so it plays on the hound and geysers (single events) instead of as a
  held loop. The magma bubbling while gathering keeps its Minecraft sound.
- The fighting-style punches and kicks are the mod's own moves. Plain left-click punches keep Minecraft's sounds.
- The old recordings these replace (the Conqueror's booms, the clash wind, the sword swings, the Light fruit's and dragon's
  explosions) were deleted from the jar.
