# HexPiece 4.0.8

**Not tested in game yet:** the build and every test suite pass.

- **The Itsumade's wings no longer flap uncontrollably fast.** The beat was taken from the game's running clock times a rate that changed
  with your speed, so every small change of speed jumped the wings to another point of their beat, every frame. Now each bird carries
  its own beat on from tick to tick: slow, heavy beats again (three, then a glide), speeding up smoothly as you fly faster. The tail's
  wave had the same flaw and is fixed too.
- **The Yokai Beam comes out of the beak.** The server still started the beam where the old, smaller model's mouth was (5 blocks ahead
  of you), while the new bird's beak is about 12 blocks ahead: what burnt and exploded did not match the beam you saw. Now it starts
  from the beak exactly as drawn, standing or flying, looking up or down. While charging and pouring, the head points straight where
  you look, held still.

**Next:** the neck (still stiff) and the human Gorosei Stare (X).
