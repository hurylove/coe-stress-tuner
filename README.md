# COE Stress Tuner

NeoForge 1.21.1 addon for [Create Ore Excavation](https://github.com/tom5454/Create-Ore-Excavation).

## Features

- Reduces Create Ore Excavation drilling stress to 75%, 50%, or 25% of the original value.
- Adjusts ore-vein placement density to 75%, 50%, or 25% of the original `spacing` and `separation` values.
- Provides a `NO_EMPTY_CHUNKS` mode that assigns a vein to chunks where the original generator found none.

## Configuration

After the first launch, edit:

```text
config/coestresstuner-common.toml
```

Stress setting:

```toml
stressReduction = "PERCENT_75"
```

Valid values are `PERCENT_75`, `PERCENT_50`, and `PERCENT_25`.

Vein density setting:

```toml
veinDensity = "PERCENT_75"
```

Valid values are `PERCENT_75`, `PERCENT_50`, `PERCENT_25`, and `NO_EMPTY_CHUNKS`.

`NO_EMPTY_CHUNKS` is a forced fallback assignment mode. It does not alter the original vein placement recipes; it assigns a compatible vein to chunks that would otherwise have no vein.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Create Ore Excavation 1.6.8 or newer
- Java 21

## License

MIT License. See [LICENSE](LICENSE).
