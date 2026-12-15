# HexPiece: the Six Powers' Storm Leg reworked (HexB1tDev's request, after the animals)

HexB1tDev's words: "in the 6 powers fighting style, the break dance should not be the weird kicks on the floor, the break dance should be
spinning the legs in the air faster and faster as the key is held like the gif shows, and the air slash has to be the same as Yoru's but
Horizontal and air-like (like its made of air)". The reference: docs/handoff/six-powers-spin-ref.png (frames of the GIF: Kaku upside
down in the air, legs scissored out and spun like a propeller round the body's axis, faster and faster, white speed blur, blades of air
thrown off).

## Where it is now

- server/SixPowers.hold: Storm Leg's key (SP_BLADE, style/StyleMove: "Held: spun upside down on one hand, the legs split and swept
  round") starts the charge only on the ground (in the air the leg is swept at once); tick() cuts it short when the feet leave the
  ground; Rankyaku.CHARGE_CLIP "style_six_powers_rankyaku_charge" (the floor breakdance), RELEASE_CLIP "style_six_powers_rankyaku",
  KICK 4 ticks to the blade, MOST 200 ticks held at most; the charge's art in sixpowers/SixArt (its rings while held), the client in
  client/sixpowers/SixFx (kinds 680 to 684).
- The blade: sixpowers/SixArt.blade, a flat crescent of pale air, belly first (Rankyaku.lead/moon/thickness its outline).
- Yoru's slash: sword/SlashMesh.wave (the Swordsman's energy wave: skin, core, flow bands, streaks, the cutting edge, tongues, halo),
  built standing up in a Frame (base, flat = the flight, side, height) in world space round the camera (its see-through shading uses
  the eye at the origin); client/sword/SlashRenderer draws it. The Swordsman's own moves are not to be touched: borrow, never change.

## The plan

1. **The spin in the air**: held, the fighter springs up off the ground (or starts where it is in the air) and hangs there upside down,
   legs split and spun round the body's own axis, faster the longer it is held: three clips (slow, faster, fastest) switched at charge
   thirds, or one clip with the body's yaw keyed and its speed set by the server's re-sends; the body held up by the server each tick
   (its motion zeroed, falling slowly at most: GuraMoves.shakeTick's way, f_19864_ to send it); never on the floor, the head never near
   the ground (lift it 1.5 blocks first). tick() no longer cuts it short off the ground (only mounted, in water, dead). Blades of air
   thrown off the spinning legs (SixFx while charging: FireMesh streaks and small crescents flung out round the body, pale), a white
   speed blur ring round the legs, both growing with the charge.
2. **The release**: the fighter rights itself with one sweep of the leg across the front (RELEASE_CLIP from the inverted pose), the
   blade let go along the look.
3. **The blade in Yoru's shape, horizontal and made of air**: SlashMesh's wave outline (front/back/across/tongues) laid flat: build it in
   a local frame and turn it a quarter round its flight (its height becoming its span), then into the world; colours pale air (white
   edge, a faint blue-grey body, mostly clear), wind streaks racing back along it, no flames (the tongues become curls of wind). Either
   a new art in sixpowers/SixArt that takes SlashMesh's outline functions (Frame.front, back, across) and draws its own air layers, or
   a rotated copy of the wave's quads with its shading done in the rotated space (the wave's facing shading assumes the eye at the
   origin: rotate the eye into the wave's frame first).
4. Hand moves (HandMoves) for the new clips; StyleTests.hands (no jump of the fist); renders from several sides (StylePreview,
   FxPreview), judged; a test (the charge goes on in the air, the blade's shape horizontal); release notes.
