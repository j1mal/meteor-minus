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

## Features
