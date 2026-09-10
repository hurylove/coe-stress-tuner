# COE Stress Tuner

NeoForge 1.21.1 addon for [Create Ore Excavation](https://github.com/tom5454/Create-Ore-Excavation).

## Features

- Reduces Create Ore Excavation drilling stress to 75%, 50%, or 25% of the original value.
- Densifies ore-vein placement through PERCENT_75 / PERCENT_50 / PERCENT_25 modes.
- Provides a GUARANTEED_3X3 mode that guarantees at least one vein position per 3x3 chunk area.
- Provides a NO_EMPTY_CHUNKS mode that assigns a vein to chunks where the original generator found none.
- Restores vein locating in fallback density modes: /coe locate and the vein finder's long-range
  scan search the actual chunk assignments instead of the collapsed placement grid
  (fixes "cannot locate" results for every vein except coal/glowstone in those modes).

### New Fluid: Stygian Spring (冥泉)

A mysterious fluid drawn from the depths of the Nether. Unlike water, it does not evaporate
in the Nether and can be fed into Create's boiler as a water substitute.

**Crafting Recipe (Shaped):**
`
荧石粉  烈焰粉  荧石粉
烈焰粉  水桶    烈焰粉
荧石粉  烈焰粉  荧石粉
`

**Create Mixing Recipe (Basin + Mechanical Mixer):**
- Input: 4 Glowstone Dust + 4 Blaze Powder + 1000mb Water
- Output: 1000mb Stygian Spring

**Nether Ore Vein:**
- Stygian Spring can also be found as an infinite ore vein in the Nether
- Spacing: 64 chunks, Separation: 8 chunks (similar to Lava veins)
- Infinite supply (finite: never)

- **Obtain**: Craft with 1 water bucket + 4 blaze powder + 4 glowstone dust in a cross pattern.
- **Create mixing**: 4 glowstone dust + 4 blaze powder + 1000mb water → 1000mb Stygian Spring (requires Mechanical Mixer).
- **Creative tab**: Tools & Utilities.
- **Boiler compatible**: Injects into Create's boiler via mixin.

## Configuration

After the first launch, edit:

`	ext
config/coestresstuner-common.toml
`

Stress setting:

`	oml
stressReduction = "PERCENT_75"
`

Valid values are PERCENT_75, PERCENT_50, and PERCENT_25.

Vein density setting:

`	oml
veinDensity = "PERCENT_75"
`

Valid values are PERCENT_75, PERCENT_50, PERCENT_25, GUARANTEED_3X3, and NO_EMPTY_CHUNKS.

- PERCENT_75 / PERCENT_50 / PERCENT_25: densifies vein placement. Each vein's
  spacing is rewritten as separation / (1 - miss^(1/density)) where
  miss = (spacing - separation) / spacing and density is 0.75, 0.5, or 0.25. With the
  default COE recipes a chunk's chance of containing *any* vein rises from ~0.095% (vanilla
  COE) to ~0.16% / ~0.34% / ~1.10% of chunks respectively (per-dimension, vanilla biomes).
- GUARANTEED_3X3: clamps spacing to 3 so every 3x3 chunk cell contains a vein position.
  Like NO_EMPTY_CHUNKS, it also assigns a compatible vein to chunks the original generator
  left without one.
- NO_EMPTY_CHUNKS: clamps spacing to 2 so one quarter of chunks are natural vein
  positions, and assigns a compatible vein to the remaining chunks as a fallback. The
  original vein placement recipes are not altered.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Create Ore Excavation 1.6.8 or newer
- Java 21

## License

MIT License. See [LICENSE](LICENSE).
