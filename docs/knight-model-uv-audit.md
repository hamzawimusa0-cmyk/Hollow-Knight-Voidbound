# Knight model UV and animation audit

Audit target: `work/knight-model-redesign` at commit `5c1c31b997840620a72a1e72b603aeeda4aa34bd`.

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

There is no dedicated attack or transformation clip yet. The LAND clip is one second long; the client animation controller selects it for a 20-tick recovery window after a tracked fall of at least seven blocks.

## Validation checklist before activating a new texture

- [ ] Clean atlas has transparent background where appropriate.
- [ ] Mask face and both eye openings are readable at in-game scale.
- [ ] Horn silhouette is continuous across all five segments on each side.
- [ ] Body, arms, legs, and three cloak tiers sample only their intended artwork.
- [ ] Nail samples only Nail pixels.
- [ ] No labels, preview thumbnails, or background pixels leak into the model.
- [ ] Geometry UV bounds fit inside the declared atlas dimensions.
- [ ] Client build succeeds and an in-game render is visually checked.

## Landing-stun implementation audit

The earlier note claiming that landing recovery was animation-only was stale. Inspection of the current branch confirms that both the server-side movement lock and timer are implemented:

- `KnightLandingMixin` intercepts `LivingEntity.causeFallDamage`. For an active Knight player, it cancels fall damage at every fall distance. At seven blocks or more, it starts the recovery timer on the server.
- `KnightLandingState` stores a per-player 20-tick timer. Its `tick` method decrements and removes expired entries.
- `KnightNetworking.register()` registers `KnightLandingState::tick` on `ServerTickEvents.START_SERVER_TICK`, so the timer is actually advanced each server tick.
- During the recovery window, `KnightLandingMixin` intercepts `LivingEntity.travel`, zeroes horizontal velocity, preserves the vertical velocity value, and cancels normal travel processing.
- `KnightAnimatable.updateFrom` independently detects the landing client-side and selects the one-second LAND clip for 20 ticks.

This is a code-path audit, not an in-game verification. Remaining runtime checks: confirm that the player is visibly held in place for the intended interval, that gravity/ground contact remains stable, and that movement resumes immediately when the timer expires. Also verify that the client and server agree on the landing threshold under multiplayer latency.


## Follow-up geometry inspection — 2026-12-30

This pass re-opened the current branch files rather than relying on the earlier notes.

### Confirmed current model limitations

- `KnightGeoModel.java` still resolves `textures/entity/knight.png`; the reference sheet is not being used as the live model texture.
- The live atlas is still 128 × 128. The 1024 × 1024 reference is a presentation sheet containing labels, previews, and background, so it cannot replace the atlas directly.
- The head's main volume is still a single 8.2 × 6.1 × 5.4 cuboid. Two thin overlay cuboids are attached to the same head bone; this is still a box-led mask silhouette.
- Each horn is still built from five stepped cuboids per side. This confirms the stair-step silhouette called out in the earlier review.
- The cloak remains split across upper, middle, and lower bones, but its panels are rectangular cuboids with repeated UV patches.
- The current texture file hash remains `f4f482c1826eb92d97f0bab7a604577c613f06c4`; no production atlas replacement occurred in this pass.

### Next geometry/atlas gate

1. Extract and clean the mask face artwork and the two horn shapes as separate transparent assets from the reference sheet.
2. Build a new atlas with only the actual Knight artwork—no labels, background, poster texture, or preview render.
3. Reshape the head and horn geometry together with the UV remap; do not alter only one side of that pair.
4. Keep the established bone names unless the corresponding animation references are updated in the same change.
5. Render front, side, and rear previews and inspect UV seams before changing the live `knight.png` reference.

Status: source inspection only. No production texture, geometry, or renderer file was changed by this review.


## Cloak extraction quality gate — 2026-12-30

The currently committed `docs/previews/voidbound-cloak-grabcut-preview.png` was re-opened against the 1024 × 1024 reference sheet. It is not production-ready:

- The lower edge still includes visible grey poster/background pixels.
- The triangular negative space is not cleanly transparent throughout; background texture remains in parts of the opening.
- Several isolated light fragments remain along the lower silhouette.
- The preview is a flattened inspection image, not a transparent production texture, and must not be copied into the live atlas.

### Required acceptance checks before calling the cloak finished

1. The extracted asset must retain alpha transparency, not a checkerboard baked into the pixels.
2. The triangular opening must be fully transparent, including narrow gaps near its tip.
3. No grey poster texture, labels, or border pixels may remain attached to the navy silhouette.
4. Inspect the left and right outer edges at native pixel scale; do not erase genuine blue cloak pixels to remove noise.
5. Export a transparent source asset separately from any checkerboard preview.
6. Only after those checks, map the cloak panels to the existing upper/mid/lower cloak bones and inspect front, side, and rear renders.

Status: the existing preview fails checks 2–4. The cloak remains an experimental extraction, not a completed asset.


## Cloak wrap-around geometry audit — 2026-12-30

The current `knight.geo.json` was inspected again with the wrap-around requirement in mind.

### What the current geometry actually provides

- The upper, middle, and lower cloak panels are built as repeated rectangular cuboids.
- Their main panel depth occupies the rear side of the body (positive Z in the current model coordinates).
- The narrow outer strips are also positioned behind/along the rear panel edges; they do not yet establish a clearly modeled front-side return around the torso.
- Therefore the current geometry supports a layered rear cloak silhouette, but it does **not** prove the full enveloping, side-wrapping silhouette shown by the small Knight reference render.

### Required shape target

The finished cloak must read as one continuous garment wrapping around the Knight:

1. A broad rear mantle behind the body.
2. Visible left and right side returns that curve/angle forward around the torso rather than ending as flat rear flaps.
3. A flared lower silhouette with separated layered tips, preserving the reference's deep navy pixel-art pattern.
4. Enough clearance for arm swing and leg movement; no clipping through the body during idle, walk, jump, and landing.
5. Front, side, and rear inspection renders must all show the same coherent garment.

### Implementation decision

Do not mark the cloak geometry complete based on the current three rear-panel bones. During the next geometry pass, add or reshape side-return geometry and update its UVs from the cleaned transparent cloak asset. Keep the existing cloak bone names where possible so animation bindings remain stable; if additional bones are needed, update and audit all animation references together.

Status: source geometry audit only. No live geometry, texture, or animation was modified in this review. The current cloak still fails the full wrap-around acceptance check.


## Side-return prototype review — 2026-12-30

The six side-return cuboids added in commit `6ba3f0fcd72a38ada25abe1ba4276e0809c3e962` were re-inspected against the live geometry and atlas.

### Findings

- The new cuboids extend from Z=-0.55 to Z=0.95, while the main rear panels begin at Z=0.9. This gives only 0.05 model-pixel depth overlap at the rear-panel edge. The connection is therefore extremely narrow and may show a seam or separate visually after rotation.
- Their X positions remain near the outer cloak edges (approximately X=±3.05 to ±3.73), while the torso spans only X=-1.65..1.65. They create outer side strips, not a continuous side wall that wraps close around the torso.
- Each new cuboid reuses the same UV origin as its tier's broad rear panels: (36,60), (36,76), or (36,96). This may be intentional tiling, but it means the side faces are not yet independently mapped to a dedicated side-return region. UV stretching/texture repetition must be checked in a renderer.
- Existing bone names and animation references remain unchanged; this preserves current animation bindings, but does not prove the new strips avoid arm clipping.

### Decision

Treat the six cuboids as a topology experiment only. Do not call the cloak wrapped or complete. Before another live geometry change, render front/side/rear views with the actual 128×128 production atlas and inspect seams, arm clearance, and the lower silhouette. A true wrap should show a continuous garment turning forward around both sides of the torso, not merely two thin strips at the far outer edges.

Status: source-level audit. No in-game render or runtime clipping test was available during this pass.


## Production atlas and renderer recheck — 2026-12-30

Files re-opened at branch head `4b742a6433d38304da0670afed7b5694f118c3c0`:

- Geometry: `src/main/resources/assets/voidbound/geo/knight.geo.json` (blob `93618a6a6eaafced8960cefeaee795b29a168e74`).
- Texture: `src/main/resources/assets/voidbound/textures/entity/knight.png` (blob `f4f482c1826eb92d97f0bab7a604577c613f06c4`), base64-decoded successfully and visually inspected as a 128×128 atlas.
- Renderer: `src/client/java/com/voidbound/client/model/KnightGeoModel.java` (blob `000a9ef4494865cec38c0bb61e45de7a7879562d`).

### Atlas observation

The production atlas contains dark navy cloak strips with narrow linear/segmented details in the cloak UV area. Reusing a tier's UV origin for the side-return cuboids therefore repeats the existing cloak artwork; it does not provide a separately authored side-facing pattern. This may be acceptable for intentional cloth tiling, but the side faces can display an unexpected orientation or stretched section depending on the cuboid face UV projection. Source inspection alone cannot settle that.

### Renderer observation

The live GeoModel still points to `textures/entity/knight.png`, `geo/knight.geo.json`, and `animations/knight.animation.json`. There is no alternate preview texture or renderer override active in this class. The atlas inspected is therefore the actual configured production texture, not the 1024×1024 reference sheet.

### Gate before editing UVs or adding more cloak pieces

- Generate an actual front/side/rear render from this exact geometry and atlas (or open the files in a compatible model editor).
- Check whether the side-return UVs rotate/stretch the navy linework and whether the seam at Z=0.9/0.95 is visible.
- Check whether the side pieces overlap the torso or arms during idle and walking.
- Only then decide whether to retain tiled UVs, rotate/mirror their mapping, or create dedicated side-return UV islands.

Status: production atlas visually inspected; renderer references verified; no 3D render or in-game runtime validation performed in this pass. No live geometry, texture, or renderer code changed.

## Exact cloak side-return geometry audit (2026-12-30)

Source rechecked directly on `work/knight-model-redesign`; geometry blob SHA:
`93618a6a6eaafced8960cefeaee795b29a168e74`.

The live geometry has 8 upper, 9 middle, and 9 lower cloak cuboids. The two added side-return cuboids in each tier have these bounds:

| Tier | Left X | Right X | Y range | Z range | UV origin |
|---|---:|---:|---:|---:|---|
| Upper | -3.63..-3.05 | 3.05..3.63 | -13.5..-10.3 | -0.55..0.95 | (36,60) |
| Middle | -3.67..-3.05 | 3.05..3.67 | -9.8..-5.9 | -0.55..0.95 | (36,76) |
| Lower | -3.73..-3.05 | 3.05..3.73 | -5..-0.4 | -0.55..0.95 | (36,96) |

### What the coordinates establish

- The added strips do extend toward the front side of the body (negative Z), so they are not merely extra rear-facing panels.
- Their rearward ends reach Z=0.95, while the main cloak panels begin at Z=0.9. The direct depth overlap is only 0.05 model pixels.
- Existing narrow edge rails occupy Z=0.65..1.0 and overlap the side returns in depth. This may visually bridge the corner, but it does not prove a continuous, gap-free wrap after bone transforms.
- The side-return X bands are narrow (0.58, 0.62, and 0.68 model pixels). The middle/lower main panels extend farther outward than the side-return bands, so the join is not a simple flush continuation of one flat panel.
- The side returns reuse the same UV origin as the broad rear panels in each tier. Because their width/depth proportions differ, their projected UV face proportions differ too; this is a concrete stretching/repetition risk, not proof that the result is wrong.

### Animation and preview limitation

The three cloak bones are nested (`cloak_mid` under `cloak_upper`, `cloak_lower` under `cloak_mid`). Therefore the side-return strips inherit the parent tier motion as well as their own tier's motion. A static coordinate check cannot establish whether they stay joined during walk, jump, fall, and landing.

A repository search for Blockbench project files / renderer preview assets did not find a `.bbmodel` or dedicated model-preview setup in the indexed repository. No 3D render or in-game screenshot was produced in this pass. Do not call the cloak finished until front, side, and rear views are checked in a renderer that supports the actual geometry hierarchy, cube UVs, production atlas, and animation transforms.

## Nested cloak animation transform audit — 2026-12-30

Re-opened the live geometry and animation resources on `work/knight-model-redesign`.

- Geometry blob: `93618a6a6eaafced8960cefeaee795b29a168e74`
- Animation blob: `66d93afdb30407e74cd880dcaa3164337de96fee`
- The geometry defines `cloak_upper` under `root`, `cloak_mid` under `cloak_upper`, and `cloak_lower` under `cloak_mid`.
- All three bones have direct rotation channels in idle, walk, run, jump, fall, land, and airborne. No missing bone names were found in those animation references.

### Why a static wrap check is insufficient

Because the hierarchy is nested, the middle tier inherits the upper tier's transform, and the lower tier inherits both upper and middle transforms, in addition to its own keyed rotation. For example, in the walk clip the keyed Z rotations at the first key are upper = 0°, middle = +2°, lower = -2.8°; at the middle key they are upper = 0°, middle = -2°, lower = +2.8°. The run clip uses larger keyed Z values: middle = +3.2° and lower = -4.2° at its first key. These are local channel values, not the final world-space orientation of the lower tier.

The side-return cuboids belong to the same tier bones as the rear panels. They therefore inherit these same nested transforms. This is a concrete reason to test the side-return/rear-panel join and arm clearance across animation frames, rather than approving the wrap from undeformed coordinates alone.

### Current decision

- No animation keys or geometry were changed in this audit.
- Do not flatten the hierarchy or reduce rotations based only on these values; that could damage the intended cloth follow-through.
- Next validation should sample the actual hierarchy at keyframes and between keyframes, using the production atlas, and inspect front, side, and rear views. If a seam or collision appears, adjust the affected tier geometry/pivots or its local motion as one coordinated change.

Status: source-level hierarchy and animation audit only. No textured 3D preview or in-game animation test has been performed.

## Cloak motion keyframe range audit — 2026-12-30

The animation JSON was re-opened and the local rotation keys for the three nested cloak bones were compared. This is still a source-level audit; it does not reveal a rendered gap or clipping event.

### Walk and run ranges

| Clip | Bone | X rotation range | Z rotation range |
|---|---|---:|---:|
| walk | upper | -4.2°..+3.0° | 0° |
| walk | mid | -1.89°..+1.35° | -2°..+2° |
| walk | lower | -0.91°..+0.65° | -2.8°..+2.8° |
| run | upper | -9.0°..+6.6° | 0° |
| run | mid | -4.05°..+2.97° | -3.2°..+3.2° |
| run | lower | -1.95°..+1.43° | -4.2°..+4.2° |

### Practical implication

The run clip has larger local swing than walk, especially in the lower tier's Z channel. Since the lower tier inherits both parent transforms, its final orientation is not represented by its local key values alone. The side-return pieces are attached to these same bones, so run is the higher-priority clip for checking whether the side/rear join opens or the garment swings into the arms.

### Current evidence boundary

- No actual gap or intersection has been observed in a rendered frame; no renderer output was available.
- The source data identifies run as the strongest current stress case among the inspected walk/run channels, but it does not prove that run is visually broken.
- Do not change pivots or animation values based only on these ranges.
- First inspect run at start, midpoint, end, and at least one interpolated time on front, side, and rear views; then inspect walk and jump/fall for confirmation.

Status: numeric key-range comparison only. No geometry or animation values changed.
