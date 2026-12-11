# Ice Knight animation corrections — 2026-09-06

The player's in-game breakdown supersedes the earlier facing-only assessment.
A matching entity yaw does not establish that an individual joint or mesh faces
correctly.

## Current correction scope

- Preserve the Ice Knight rider's current rotations.
- Horse: lower the excessive front-leg running angles, limit knee folding, and
  adjust the run's vertical offset so the front hooves reach the ground during
  the cycle. Rotate the tail subtree outward.
- Shieldbearer: quarter-turn the shield; reverse only the non-shield elbow's
  animation frame and both hip/knee animation frames. Preserve the limb artwork,
  head, torso, and shield-holding arm.
- Spearman: turn both complete arm and leg subtrees; counter-turn the weapon to
  retain its tip direction. Correct shoulder roll so the reversed arms spread
  outward instead of entering the chest. Remove the stacked idle/walk pitch,
  including the walking root's approximately 30-degree lean.
- Swordsman: turn both complete legs and reverse only the elbow animation frames.

Joint-only corrections conjugate the animation with a 180-degree rotation;
whole-limb corrections rotate the parent before its animation.

Movement selection uses actual horizontal displacement, including client
interpolation. Attack body/head yaw tracks entity yaw on the client, and the
server keeps facing the live target throughout the attack. Navigation stops
while an attack is active. The Ice Knight's stabs deal damage at tick 14, matching
forward extension rather than the pullback at tick 10.

## Validation evidence

`gradlew.bat runClient` is used with Minecraft 1.19.2, Forge 43.5.0, and Java 17.
Testing takes place in the separate `Tierborne Animation Audit` world.

Local screenshots and logs are retained in `run/screenshots/limbs-*.png` and
`run/limbs-audit.txt`. Earlier `audit-*`, `final-*`, and `weapon-*` captures document
intermediate versions and are not evidence for the final limb corrections.

The playtest matrix includes idle, walk, both summon attacks, the knight's
selected attacks, and its mounted states. Visual assessment of the exact joints
remains distinct from the numerical animation-state and body-yaw checks.

## Follow-up from player testing

The player confirmed the spearman's direction and the shieldbearer/Ice Knight
animations. The swordsman's hip and knee yaw/roll are now neutral during idle,
walking, and attacks to prevent the legs crossing after the subtree turn. The
spearman's walking hip/knee pitch is reduced by 20%, preserving timing and facing.
These follow-up changes are build-checked only; further in-game testing is left
to the player at their explicit request.
