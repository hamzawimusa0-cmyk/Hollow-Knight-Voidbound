# Knight model UV and animation audit

Audit target: `work/knight-model-redesign` at commit `317128e4b7f3f578cadf0f48acf7e0833414b38e`.

## Geometry facts

- Geometry identifier: `geometry.voidbound.knight`
- Atlas declaration: 128 x 128
- Bones: 13
- Cuboids: 46
- Current model renderer references `textures/entity/knight.png`, not the new reference sheet.

## Shared UV regions

The following cuboids intentionally reuse UV origins in the current geometry:

| UV origin | Cuboids | Interpretation |
|---|---:|---|
| (64, 0) | 4 | First two segments of both horns |
| (64, 12) | 4 | Middle segments of both horns |
| (64, 24) | 2 | Horn tips |
| (36, 60) | 4 | Four upper-cloak panels |
| (36, 76) | 5 | Five mid-cloak panels |
| (36, 96) | 5 | Five lower-cloak panels |

This reuse can be intentional texture tiling/mirroring. Do not automatically assign unique UV islands to these pieces: first decide whether the intended visual is repeated cloth/horn texture or individually varying detail.

## Render scale and collision alignment

The current geometry's full cube bounds are X=-5.05..5.05 and Y=-23.55..0 (10.1 x 23.55 model pixels). With the renderer's previous X/Y scales (0.92 / 0.88), the approximate rendered bounds were 0.58 blocks wide and 1.30 blocks tall. The renderer scale is now adjusted to X=1.08 and Y=0.85, giving approximately 0.68 blocks wide and 1.25 blocks tall (using 16 model pixels per block). Z remains 0.92. This aligns the overall rendered silhouette with the approved collision dimensions; it still requires an in-game visual check for placement and animation.

## Texture remapping implications

- Both horn sides currently share the same UV patches. This is suitable for symmetric artwork but cannot show left/right-specific markings.
- Cloak panels reuse the same patch within each tier. A cleaned atlas can preserve that behavior by keeping one repeatable patch per tier.
- The face/head UVs occupy the top-left region, while Nail UVs occupy the far-right region of the existing 128 x 128 atlas.
- The approved production atlas target is 1024 x 1024. The 1024 x 1024 reference sheet must be repacked into a clean atlas; it is not a drop-in replacement.
- Keep `KnightGeoModel.java` pointing at `knight.png` until the replacement atlas and geometry have both been validated.

## Existing animation coverage observed

The current animation resource defines seven clips:

- `animation.voidbound.knight.idle`
- `animation.voidbound.knight.walk`
- `animation.voidbound.knight.run`
- `animation.voidbound.knight.jump`
- `animation.voidbound.knight.fall`
- `animation.voidbound.knight.land`
- `animation.voidbound.knight.airborne`

Correction to the earlier audit: a dedicated `land` clip is already present, so it should be inspected and reused for the requested heavy-landing/stun behavior rather than duplicated blindly. No dedicated attack or transformation clip appears in this animation resource. The existence of a clip alone does not prove that gameplay state transitions trigger it correctly; that still needs runtime verification.


## Validation checklist before activating a new texture

- [ ] Clean atlas has transparent background where appropriate.
- [ ] Mask face and both eye openings are readable at in-game scale.
- [ ] Horn silhouette is continuous across all five segments on each side.
- [ ] Body, arms, legs, and three cloak tiers sample only their intended artwork.
- [ ] Nail samples only Nail pixels.
- [ ] No labels, preview thumbnails, or background pixels leak into the model.
- [ ] Geometry UV bounds fit inside the declared atlas dimensions.
- [ ] Client build succeeds and an in-game render is visually checked.


## Landing-stun runtime audit

The current `KnightAnimatable.updateFrom` detects a landing by comparing the previous and current `onGround()` state, and plays `LAND` when the recorded fall distance reaches 7 blocks. It keeps the LAND animation selected for 6 player ticks (matching the 0.3-second clip at 20 TPS).

However, this is animation-only at present:

- No server-side landing-stun state or remaining-tick counter was found in the movement mixin or networking state.
- No player movement/travel hook currently suppresses horizontal movement during the recovery window.
- Therefore, the existing clip does not yet guarantee that the Knight remains briefly unable to move after a heavy landing.
- The client animation tracker uses its own `wasOnGround` and `airborneFallDistance` fields. It is not authoritative and must not be used as the gameplay lock.

Implementation direction for the next gameplay pass: detect the heavy landing on the server before vanilla resets the fall-distance value (a suitable landing/fall-damage callback is the place to verify), create a short per-player stun timer, synchronize only the visual state if needed, and enforce the movement lock server-side. Preserve vertical/normal physics and ensure the timer cannot retrigger every tick while grounded. Do not treat this audit note as an implemented mechanic.

