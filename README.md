# WorldEdgeFog

Fades a player's view distance and layers Darkness/Blindness as they approach
a configured world edge. Designed to sit *alongside* ChunkyBorder, not replace
it - ChunkyBorder still owns the actual border enforcement and the wrap
teleport (`/chunky border wrap both`). This plugin only handles hiding the
terrain that leaks past your pregenerated area.

## How it works

Every `check-interval-ticks` (default: every 0.5s), for each online player in
a configured world, the plugin:

1. Finds the shortest distance from the player to any edge of the configured
   rectangle.
2. Converts that into a "fog factor" from 0 (clear) to 1 (at the edge),
   ramping between `fade-start-distance` and `fade-full-distance`.
3. Shrinks the player's client view distance down towards `min-view-distance`
   as the factor rises, so distant leaked terrain drops out of render range.
4. Applies an ambient Darkness effect once the factor passes
   `darkness-threshold`, and adds Blindness on top once it passes
   `blindness-threshold` (right at the edge).
5. Restores everything automatically once the player moves back into clear
   air, changes world, or the plugin is disabled/reloaded.

## Setup

1. Make sure ChunkyBorder already has a border for the world, with wrapping
   enabled:
   ```
   /chunky border wrap both
   /chunky border list
   ```
2. Copy the min/max X/Z from that border into `config.yml` under `worlds:` -
   see the comments in the shipped config for how the fade distances relate
   to ChunkyBorder's own margin.
3. Build and drop the jar in `plugins/`.

## Building

```
mvn package
```

Before building, check `pom.xml` and set `paper.api.version` to match your
server's actual Minecraft/Paper version (the placeholder is
`1.21.4-R0.1-SNAPSHOT` - bump it to whatever your 26.1.2 build corresponds
to).

## Tuning

- Run `/worldedgefog debug` (or `/wef debug`) as a player to get a live
  action-bar readout of your distance to the edge and current fog factor -
  useful for dialing in `fade-start-distance` / `fade-full-distance` while
  standing near the border.
- `/worldedgefog reload` reloads `config.yml` without a restart.
- If you want the fog to feel gentler, raise `darkness-threshold` /
  `blindness-threshold` towards 1.0 so the darker effects only kick in right
  at the edge, and rely mostly on the shrinking view distance further out.

## Limitations

- Only supports rectangular zones (matching what ChunkyBorder/Chunky
  generates). Circular or "earth" wrap borders aren't accounted for.
- Vanilla Minecraft has no per-player fog colour API, so this leans on
  Darkness/Blindness + reduced view distance rather than a literal fog
  shader - it reads as "the world dims and closes in" rather than a
  traditional fog wall.
- If a player teleports/logs in directly inside the fade zone, effects apply
  on the next tick rather than instantly.
