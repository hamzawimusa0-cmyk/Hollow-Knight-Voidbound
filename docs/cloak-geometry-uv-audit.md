# Knight Cloak Geometry and Texture Audit

Branch: `work/knight-model-redesign`

## Source snapshot

- Geometry: `src/main/resources/assets/voidbound/geo/knight.geo.json`
- Geometry blob: `93618a6a6eaafced8960cefeaee795b29a168e74`
- Animation: `src/main/resources/assets/voidbound/animations/knight.animation.json`
- Animation blob: `66d93afdb30407e74cd880dcaa3164337de96fee`
- Production texture: `src/main/resources/assets/voidbound/textures/entity/knight.png`
- Texture blob: `f4f482c1826eb92d97f0bab7a604577c613f06c4`

## Texture and UV checks

The production texture is a valid PNG with a 128x128 pixel canvas, 8-bit channels, and RGBA color type (PNG color type 6).

All 52 geometry cubes were checked using the standard box-UV rectangle footprint for their declared `uv` origin and cube dimensions:
- No calculated UV rectangle extends outside the 128x128 atlas.
- No pair of rectangles with different UV origins intersects.
- There are 70 overlapping rectangle pairs when identical UV origins are included. These are intentional/shared atlas regions by coordinate, not evidence of accidental overlap by themselves.

This is a coordinate-footprint audit only. It does not decode or visually judge the texture pixels, nor prove that each face samples the intended artwork in the live GeckoLib renderer.

## Cloak geometry bounds

Raw cube-coordinate bounds before bone transforms:

| Bone | Pivot | Cubes | X bounds | Y bounds | Z bounds | Main panels | Side-return pieces |
|---|---:|---:|---:|---:|---:|---:|---:|
| cloak_upper | [0,-11,1] | 8 | [-3.63,3.63] | [-14,-10.3] | [-0.55,2.45] | 4 | 4 |
| cloak_mid | [0,-9.2,1] | 9 | [-4.6,4.6] | [-10,-5.7] | [-0.55,2.45] | 5 | 4 |
| cloak_lower | [0,-4.9,1] | 9 | [-5.05,5.05] | [-5.2,0] | [-0.55,2.45] | 5 | 4 |

The side-return pieces are attached to the same respective bones as their rear-panel sections. The raw Y bounds meet or overlap slightly at the segment boundaries; this does not establish the transformed silhouette because parent-bone rotations and pivots affect final positions.

## Animation stress sample

The run clip is the strongest regular locomotion stress sample among the audited cloak clips:
- Upper cloak local X rotation: -9.0 to +6.6 degrees.
- Middle cloak local X rotation: -4.05 to +2.97 degrees; local Z: -3.2 to +3.2 degrees.
- Lower cloak local X rotation: -1.95 to +1.43 degrees; local Z: -4.2 to +4.2 degrees.

These are local keyframe values, not final world-space angles. The middle inherits the upper transform, and the lower inherits both upper and middle transforms. Do not add local values as if they were final world rotations.

## Findings and limits

1. The texture dimensions and calculated UV footprints are internally within the declared atlas.
2. The cloak has explicit side-return cuboids on all three segments, rather than only a flat rear panel.
3. Raw segment bounds are continuous at their vertical joins, but visual gaps, intersections, wrap-around quality, and silhouette cannot be confirmed from bounds alone.
4. No geometry or animation source was changed during this audit.
5. No compatible GeckoLib preview or in-game render was produced. Front, side, and rear visual checks, including animation transforms, remain mandatory before calling the cloak complete.
