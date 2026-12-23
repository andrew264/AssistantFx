# AssistantFx

Lavalink v4 audio filter plugin (`assistantfx`) providing a `wobble` filter.

## Usage

Send under `filters.pluginFilters.wobble` in a Lavalink player update payload:

```json
{
  "filters": {
    "pluginFilters": {
      "wobble": {
        "wobbleRate": 2.5,
        "wobbleDepth": 10.0
      }
    }
  }
}
```

## Parameters

| Key | Type | Unit | Constraint |
| --- | --- | --- | --- |
| `wobbleRate` | float | Hz | `> 0` |
| `wobbleDepth` | float | ms | `> 0` |

Both parameters must be `> 0` to enable the filter. Omit `"wobble"` (or pass `{}`) to disable.