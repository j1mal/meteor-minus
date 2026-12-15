# Meteor- Changelog

Tracks upstream issues and features processed in this fork. Upstream issues are referenced as `issue NNNN`.

## Upstream issues

| Issue | Title | Status | Notes |
|-------|-------|--------|-------|
| issue 6839 | Tracers offscreen mode is misleading | FIXED | Offscreen check now tests feet, center and head of the interpolated position. |
| issue 6777 | Server Spoof opens server-provided `file:` resource-pack URL | FIXED | `[Open URL]` link is only shown for `http`/`https` pack URLs; malformed URLs no longer throw during packet handling. |
| issue 6722 | Opening the Hitboxes entity list crashes | FIXED | `WTexture` skips rendering when its texture failed to load instead of passing null to `GuiRenderer`. |
| issue 6360 | NPE: cannot assign `rotation` because `this.triangle` is null | FIXED | Window header render no longer dereferences the collapse triangle when header init did not complete. |
| issue 6599 | Player null check lost (AirPlace crash) | FIXED | `InvUtils.testInMainHand/OffHand/Hotbar` return false when `mc.player` is null (e.g. during server reconfiguration). |
| issue 6766 | WTextBox requires clearing before replacing numbers with `.` or `-` | FIXED | Typed characters are filtered against the text with the selection removed and the cursor at the selection start, so a selected value can be replaced by `.`/`-`. |
| issue 6710 | Angry Enderman treated as passive mob | SKIPPED | Not reproducible from code: vanilla 26.3 `EnderMan.setTarget` sets `DATA_CREEPY` whenever a target exists, which is exactly what KillAura checks via `isCreepy()`. Likely server/plugin specific. |
| issue 6490 | NoInteract does not block armor stand interaction | FIXED | Resolved on 26.3 without code changes: vanilla merged the separate `interactAt` path (used by armor stands) into `MultiPlayerGameMode.interact`, which Meteor already cancels. |
| issue 6865 | Freecam treats mouse side buttons as movement | FIXED | 26.3 uses SDL codes where `KEY_A`/`KEY_D` (4/7) equal `MOUSE_BUTTON_4`/`MOUSE_BUTTON_7`. `Input.isPressed`, Freecam and GUIMove now compare against the binding's input type (keyboard vs mouse) instead of the raw code. Verified in-game: side button 4 moved the Freecam camera 15 blocks before the fix and not at all after, while A still moves it. |
| issue 6838 | Account for cobwebs in AutoTool | IMPLEMENTED | Swords are now scored for cobwebs and bamboo (previously `isTool` rejected every sword, so the existing bamboo sword bonus never applied); shears already qualified. |
| issue 6730 | AutoReplenish crashes when replenishing named items | FIXED | When no compatible stack is found (e.g. differently named items that cannot combine) the module no longer issues a move from slot `-1` into the selected slot. |
| issue 6335 | Waypoints deleted on restart after closing with X on a server | SKIPPED | Requires external server reproduction. On 26.3 `exitWorldAndClose` only calls `ClientLevel.disconnect` (no `GameLeftEvent` clear), the shutdown-hook save writes the intact list, and system saves are atomic (temp file + move); no wiping path found. |
| issue 6610 | Nuker fully sorts all found blocks every tick | FIXED | Comparators are cached fields (no per-tick lambda allocation) and, since only the first `max-blocks-per-tick` entries are used, a partial selection replaces the full sort when that value is small. |
| issue 6762 | ESP Shader rendering gated by vanilla outlines (Glow) | FIXED | Already fixed upstream (commit 81448b4b2): `executeOutline` treats the outline flag as set while a Meteor framebuffer is pushed. |
| issue 6005 | KillAura calculates distance to the entity incorrectly | FIXED | Already present: `entityCheck` measures range to the closest point of the target hitbox. |
| issue 6072 | AntiAfk Spin closes inventory while crafting | SKIPPED | Not reproducible in 26.3 singleplayer: with Spin (Server) active the 2x2 crafting grid stays open and usable. Likely a server-side anticheat closing containers on rotation packets. |
| issue 3963 | Waypoint "Set Here" ignores the player's dimension | FIXED | When a waypoint location is set to the player's current block (what "Set Here" does), its dimension is updated to the player's dimension. Saved dimensions still win on load. |
| issue 6700 | Better Beacons disconnects when selecting an unavailable effect | FIXED | New `block-invalid` setting (default on) cancels set-beacon packets that fail vanilla `BeaconBlockEntity.validateEffects` for the beacon's level and reports an error instead of getting disconnected. |
| issue 6808 | TAB switches focus instead of binding; Caps/Num Lock treated as held modifiers | FIXED | Key presses are swallowed while a keybind widget or module bind is listening (binding happens on release), so TAB no longer moves focus and ESC no longer closes the screen mid-bind. The Caps/Num Lock part was already resolved: `Keybind.Modifier` only tracks Ctrl/Super/Alt/Shift. |

## Features
