# Blockbench mob animation regression guide

Use this checklist whenever a `.bbmodel` mob is imported or its animation data changes.

## Model and animation rules

- Treat facing as a hierarchy-wide property. If an imported subtree is reversed, rotate the smallest common parent and counter-rotate only children that were already correct. Do not independently flip every cube.
- Apply static facing correction before animated bone rotation so walk and attack keyframes remain coherent.
- Inspect nested torso bones such as `lowbody` and `body` together. Their pitch values accumulate. Idle and walk should not accidentally stack into a large forward or backward lean.
- Keep deliberate attack lunges intact. Locomotion posture correction must only affect idle and walk states.
- In idle, verify left and right leg roll does not make the feet cross. Walking may alternate the legs, but the feet must return to a stable separated stance.
- During an attack, rotate the entity body and head toward the live target for the full animation. Do not rely on a short head-look window while the body keeps an old yaw.
- Opt a model family into any special renderer correction explicitly. Avoid global posture changes that would flatten creatures whose authored silhouette is intentionally hunched.

## Required in-game matrix

For the base mob and every summon or weapon variant, capture and inspect:

1. Idle after at least 10 settled client ticks: upright intended posture, separated feet, aligned head/body/feet.
2. Walk after at least 8 continuous walk ticks: visible alternating gait, no backward-facing subtree, no random torso snap or excessive lean.
3. Each attack after wind-up begins: body, head, weapon, and hit direction all point toward the same target.
4. A server-side facing check during walk and attack using the dot product between body yaw and target direction.
5. A clean `gradlew.bat build` after temporary playtest hooks are removed.

Visual captures are required because animation-state and yaw assertions cannot detect mesh reversal, crossed legs, clipping, or stacked bone pitch.
