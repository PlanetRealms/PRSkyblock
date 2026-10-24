# Player glow colors and animations

Player glows have **two independent selections**:

- **Color:** an outline color, either constant (red/blue) or changing through a sequence of colors (rainbow).
- **Animation:** a visibility pattern (e.g. blink). With no animation selected, the glow remains steadily on.

The combination is multiplicative: `red + blink`, `blue + blink`, and `rainbow + blink` all use the same visibility animation. A changing color is still a **color**, not a visibility animation.

## Files

Colors: `plugins/PRSkyblock/player/glows/colors/*.json`. Each filename is its ID.

```json
{
  "durationTicks": 20,
  "keyframes": [
    { "tick": 0, "color": "RED" }
  ]
}
```

Dynamic colors are defined the same way, with more keyframes:

```json
{
  "durationTicks": 60,
  "keyframes": [
    { "tick": 0, "color": "RED" },
    { "tick": 10, "color": "GOLD" },
    { "tick": 20, "color": "YELLOW" },
    { "tick": 30, "color": "GREEN" },
    { "tick": 40, "color": "AQUA" },
    { "tick": 50, "color": "LIGHT_PURPLE" }
  ]
}
```

Animations: `plugins/PRSkyblock/player/glows/animations/*.json`. These control **visibility**, not color:

```json
{
  "durationTicks": 20,
  "keyframes": [
    { "tick": 0, "visible": true },
    { "tick": 10, "visible": false }
  ]
}
```

For both kinds, `durationTicks` must be positive; keyframes must start at tick 0, be strictly increasing, and fall before the duration. Between keyframes, the last value is held; the sequence repeats when the duration expires. Color keyframes must be real Bukkit `ChatColor` colors and cannot be null. To hide the glow, use an animation with `visible: false`.

## Commands

All commands require `pr.admin.command.glow` and target an online player.

| Command | Result |
| --- | --- |
| `/glow set <player> <color>` | Change **only** the color; preserve the animation |
| `/glow animation set <player> <animation>` | Change **only** the animation; preserve the color |
| `/glow animation clear <player>` | Reset visibility to **steady**; preserve the color |
| `/glow clear <player>` | Clear both selections |

Setting a color or animation executes on the main thread **one tick after the command**. Clearing is immediate. The color and animation have independent tab suggestions from their respective config directories.

## Permissions

Color ownership remains `pr.glow.<color-id>`: for example, `pr.glow.red`, `pr.glow.blue`, and `pr.glow.rainbow`.

Visibility animations use `pr.glow.animation.<animation-id>`: for example, `pr.glow.animation.blink`.

A steady glow is available by default without an animation permission. Removing an owned permission suspends that selection without deleting it; restoring the permission reactivates it. If a player owns an animation but has not selected an authorized color, no glow is shown.

Only `PRPlayer.glowId` (color) and `PRPlayer.glowAnimationId` (optional animation) are persisted. The color and animation tick counters are runtime-only. `/adminpr reload` reloads **both** registries.

## TAB and visibility

Minecraft's native glowing flag handles on/off visibility for all players. `%pr_glow_color%` continues providing the currently active color to TAB for the player's scoreboard team; it keeps the last color even while blink is in its off phase. TAB should still use that placeholder at the **end** of the `tagprefix` with a sufficiently frequent placeholder refresh.

## Upgrading from the previous combined configuration

- Existing selected `red` and `rainbow` `glowId` values remain valid and act as color IDs. Players default to steady unless they select an animation.
- The old `glowId: "blink"` selection is migrated automatically on join to `glowId: "red"` and `glowAnimationId: "blink"`.
- **Update permissions for former blink users:** the old `pr.glow.blink` permission does not grant two independent unlocks. Grant `pr.glow.red` and `pr.glow.animation.blink` instead.
- The old `plugins/PRSkyblock/player/glows/*.json` files are **no longer loaded**. Move or recreate any custom colors in `colors/` and any visibility patterns in `animations/`. Old resources shipped with the plugin are replaced with the new directories.
