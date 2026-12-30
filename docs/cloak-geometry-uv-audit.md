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


## Follow-up side-return measurement — 2026-12-30

The current geometry file was parsed again cube-by-cube at the current branch head. This section records the exact local-space construction rather than treating the presence of side-return cubes as proof of a complete wrap.

### Local depth layout

All three cloak tiers use the same basic depth arrangement:

- Main cloth panels occupy local Z = 0.90 through 2.45.
- The narrow edge strips occupy local Z = 0.65 through 1.00.
- The outer side-return panels occupy local Z = -0.55 through 0.95.
- The main panels and side-return panels overlap by 0.05 model units in depth at their join (0.90–0.95).

The side-return pieces are positioned at the left and right X edges of each tier. They provide actual side-facing depth coverage; they are not merely duplicate rear-facing flat panels.

### Tier-by-tier dimensions

| Tier | Main panel X span | Main panel Y span | Side-return X ranges | Side-return Y span |
|---|---:|---:|---:|---:|
| Upper | -3.25..3.25 (four adjacent panels) | -14.0..-10.4 | -3.63..-3.05 and 3.05..3.63 | -13.5..-10.3 |
| Middle | -4.30..4.30 (five adjacent panels) | -10.0..-5.7 | -4.60..-3.05 and 3.05..3.67 | -9.8..-5.9 |
| Lower | -4.75..4.75 (five adjacent panels) | -5.2..0.0 | -5.05..-3.05 and 3.05..3.73 | -5.0..-0.4 |

Note: the side-return pieces are separate rectangular cuboids and the exact combined X extrema depend on their individual cube origins and sizes; use the raw cube list in `knight.geo.json` as the authoritative source rather than this compact summary.

### Hierarchy and validation implications

- `cloak_upper` is parented to `root`; `cloak_mid` is parented to `cloak_upper`; `cloak_lower` is parented to `cloak_mid`.
- Their pivots are respectively [0,-11,1], [0,-9.2,1], and [0,-4.9,1].
- Middle and lower transforms therefore inherit their parent transforms. Their animation keyframes must be judged in the composed hierarchy, not by comparing local angles alone.
- The current geometry proves that the cloak has side-depth pieces on both edges. It does **not** prove a seamless full wrap around the body, a continuous front silhouette, or freedom from gaps/intersections during animation.

Status: source-coordinate inspection only. No geometry, texture, animation, or renderer file was changed in this audit pass. Front/side/rear renders under idle and run remain required.


## Main cloak panel seam measurement — 2026-12-30

Re-read the current geometry blob `93618a6a6eaafced8960cefeaee795b29a168e74`
and measured the X intervals of the repeated front-facing main panels in each
cloak segment.

Measured local X intervals:

- Upper: four panels, each 1.49 units wide; adjacent panels have 0.18-unit gaps.
- Middle: five panels, each 1.56 units wide; adjacent panels have 0.20-unit gaps.
- Lower: five panels, each 1.708 units wide; adjacent panels have 0.24-unit gaps.

The narrow edge strips and side-return panels sit near the outer left/right
edges; they do not bridge the repeated central gaps. At the current renderer
X scale of 1.08, the gaps correspond to approximately 0.0122, 0.0135, and
0.0162 blocks respectively (using 16 model units per block).

Interpretation and limitation:

- These are real coordinate gaps between the central cuboids, not UV overlap.
- Their small size may make them visually negligible, or they may read as thin
  seams depending on lighting, texture alpha, and viewing angle.
- The side-return pieces provide geometry around the lateral edges and extend
  toward negative Z, but source coordinates alone do not prove a continuous
  wrap with no visible openings.
- Do not close the gaps automatically: a small separation may be intentional
  to avoid z-fighting or allow cloth-like articulation. Confirm with front,
  side, and rear renders before changing cube origins or widths.

No geometry, animation, texture, UV, renderer, or gameplay source was changed.
This is a coordinate audit only, not a rendered visual verdict.

