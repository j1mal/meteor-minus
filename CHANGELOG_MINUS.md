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
| issue 6834 | NoFall disconnects in singleplayer when switching to survival mid-air | SKIPPED | Not reproduced in 26.3 singleplayer with Packet and Place (water bucket) modes: fell ~150 blocks, no damage, no disconnect. AirPlace and NoGround modes not tested. |
| issue 6105 | Parkour adds a speed boost when jumping manually at the same time | FIXED | After its edge jump Parkour now sets the vanilla 10-tick jump cooldown (as `LivingEntity.aiStep` does), so a manual jump on the next tick no longer triggers a second `jumpFromGround` with its sprint boost. |
| issue 6273 | Auto Walk not turning on | FIXED | Baritone is not bundled, so the default Smart mode disabled itself on the first tick with only an info line. Without Baritone, Smart mode now warns once and walks forwards like Simple mode. |
| issue 6506 | Elytra causes damage with No Fall | SKIPPED | Not reproduced in 26.3 singleplayer: NoFall Packet, glided from y 300, swapped to a diamond chestplate mid-air (confirmed with `/data get`), landed at full health on unmodified master. |
| issue 6811 | Invalid move player packet received | FIXED | 26.3 servers disconnect a client that sends two position move packets before a `ServerboundClientTickEndPacket`; Criticals (Packet), Burrow, ClickTP, `.damage` and NoFall reset packets can do this. New `MovePacketGuard` sends a tick end between them (timer-style anticheats may count the extra ticks). `.damage` also rewritten as one climb and drop, since 26.3 resets fall distance on upward moves. Verified in-game: `.damage 3` kicked on master; with the fix `.damage 3` and `.damage 5` took health 20 to 17 to 12 with no kick. |
| issue 5638 | AutoBreed Allay Issue | FIXED | Allays are not `Animal`s, so AutoBreed skipped them even when selected. It now feeds an amethyst shard to selected allays that are dancing and off duplication cooldown (synced `DATA_CAN_DUPLICATE`), so it never hands a shard to an allay that would just take it. Verified in-game: 1 allay became 2 using exactly one shard, then no further interactions during cooldown. |
| issue 6733 | Kicked for invalid player movement with Criticals Packet on smash attacks | FIXED | Same 26.3 cause as issue 6811 (several position packets in one tick); covered by `MovePacketGuard`. Not separately tested with a mace. |
| issue 6616 | Excavator is broken | SKIPPED | Reporter retracted it as user error. |
| issue 6382 | Stash finder picks random points in the air | SKIPPED | Intended behaviour: StashFinder reports the chunk (centre X/Z) and draws its tracer at eye height; the chunk screen lists the containers it counted. |
| issue 6819 | Flight (Velocity) camera shake | FIXED | While hovering with fall distance >= 3, the anti-kick nudges yaw by 1 degree each tick and restores it after the tick, but `yRotO` kept the nudged value, so the camera interpolated across it every frame. The restore now resets `yRotO` too. Measured in-game (max per-frame view yaw offset): 1.0 degree before, 0.000 after with the nudge running 20 times a second. |
| issue 4609 | Auto Breed not working in Multiplayer since 1.20.5/6 | SKIPPED | Report says item tags are missing client-side on a server. Singleplayer receives tags through the same `ClientboundUpdateTagsPacket` and AutoBreed works there (verified with allays in this fork); needs reproduction on the reporter's server software. |
| issue 6402 | Unable to change the input method in any Meteor input field | FIXED | Already fixed upstream in the 26.3 update: `WidgetScreen.init` starts SDL text input for Meteor screens. Verified in-game: `SDL_TextInputActive` is true while typing in the ClickGUI search box and false after the screen closes. |
| issue 4064 | CPS Counter detects attacks instead of mouse clicks | SKIPPED | `CPSUtils` is fed from `Minecraft.startAttack`, which vanilla calls once per attack-key press, including misses, so in-game left clicks are already counted. Counting right clicks or clicks inside screens would be a new feature. |
| issue 6206 | game crashed | SKIPPED | `NoClassDefFoundError` for a Starscript class after installing a third-party addon built against a different Meteor version; addon compatibility, not a client bug. |
| issue 6208 | Randomly crashing without any error in log | SKIPPED | Freeze on disconnect with no log or crash report (1.21.11); nothing to act on. |
| issue 6545 | Elytra fly / boost crash with exit code -1 | SKIPPED | Exit code -1 with no crash report or log; insufficient information. |
| issue 6556 | Diagonal auto walk, option for auto jump to climb ladders and vines | IMPLEMENTED | AutoWalk Simple mode gained ForwardsLeft/ForwardsRight/BackwardsLeft/BackwardsRight. Ladder/vine auto-climb not included. Verified in-game: ForwardsLeft at yaw 0 moved +16 X and +15 Z. |
| issue 6220 | Auto walk can disable sprinting | IMPLEMENTED | New AutoWalk `sprint` setting; when off it releases the sprint key and overrides the Sprint module. Verified in-game with Sprint on: 4.32 b/s with the setting off, 5.61 b/s with it on. |
| issue 6529 | add a .surface or .below feature | IMPLEMENTED | `.vclip up` / `.vclip down` clip to the nearest spot above/below with a solid floor and two clear, fluid-free blocks, using the existing vclip packet logic. Verified in-game: up 81 to 90 onto a platform, down back to 81, and "No safe floor" with open sky above. |
| issue 6121 | Fixing AutoEat cycle during hunger-regen | IMPLEMENTED | New `health-stop-margin`: once eating for low health, continue until health exceeds threshold + margin (only while the food bar can take food). Verified in-game: health pushed to 11 over a threshold of 10, margin 4 kept eating (hunger 11 to 20), margin 0 stopped (hunger stayed 6). |
| issue 6373 | Blink: cancel on action | IMPLEMENTED | New `disable-on-attack` and `disable-on-interact` settings: the held movement packets are sent before the action packet, then Blink turns off. Verified in-game: walked to Z 128 while the server still had 125.5; right-click flushed (server 128.09) and disabled Blink with no rubberband. Attack path shares the code but was not separately tested. |
| issue 5668 | give command bug | SKIPPED | Not reproduced. The report is a component encode failure with a truncated log; only the oversized-count path was tested on 26.3 (`.give diamond_sword 5` now errors with "can only stack up to 1", no disconnect). Component-bearing items not tested. |
| issue 6141 | Auto Eat not fighting against you | IMPLEMENTED | New `switch-cooldown` (seconds, default 0 = off): switching hotbar slots mid-meal stops eating, keeps your slot, and retries after the cooldown. Verified in-game: pressing 2 mid-meal kept Stone selected and eating resumed after 3 s; running out of one stack moves to the next stack without triggering the cooldown. |
| issue 3829 | Profile is reloading while connecting | FIXED | Load-on-join profiles were loaded on game join, after the configuration phase where servers push resource packs, so a profile enabling ServerSpoof came too late and the client sat on the required-pack prompt. Multiplayer profiles now load when the connection begins (`systems/extra/ProfileConnectLoader`), with a one-line hook in `Profiles` to skip the second load; the profile's waypoints, which need the world, still load on join after the world's own list. Verified against a local vanilla 26.3 server with a required pack: master stayed connected but never joined; with the fix the client joined in 3 s and ServerSpoof accepted the pack. |

## Features

| Feature | Status | Notes |
|---------|--------|-------|
| AutoWalk diagonal directions and sprint toggle | IMPLEMENTED | Four diagonal Simple-mode directions and a `sprint` setting that keeps auto walking at walking speed to save hunger (issues 6556, 6220). |
| `.vclip up` / `.vclip down` | IMPLEMENTED | Floor-seeking vertical clip, like WorldEdit ascend/descend (issue 6529). |
| AutoEat switch cooldown and health stop margin | IMPLEMENTED | Stops fighting manual slot switches and adds hysteresis to health-based eating (issues 6141, 6121). |
| Blink disable on attack / interact | IMPLEMENTED | Flushes held packets ahead of attacks or interactions so the server sees the real position (issue 6373). |

## Triage backlog

Mechanical first pass over the remaining open upstream issues (title, labels and report template only). Rows move to the table above once investigated.

| Issue | Title | Status | Notes |
|-------|-------|--------|-------|
| issue 6886 | Smaller Join/Leave/Death Messages | SKIPPED | Feature request; not implemented in this pass. |
| issue 6885 | Excavator | SKIPPED | Feature request; not implemented in this pass. |
| issue 6881 | Rendering issues while using Gnetum mod | SKIPPED | Third-party mod/client interaction (Gnetum); needs reproduction with that mod installed. |
| issue 6864 | suggestion add pearl catch | SKIPPED | Feature request; not implemented in this pass. |
| issue 6859 | Auto pearl module | SKIPPED | Feature request; not implemented in this pass. |
| issue 6858 | Mace aura | SKIPPED | Feature request; not implemented in this pass. |
| issue 6815 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6805 | Features and GUI | SKIPPED | Feature request; not implemented in this pass. |
| issue 6795 | Suggestion Projectile blocker | SKIPPED | Feature request; not implemented in this pass. |
| issue 6787 | .26.3 / Fabric Crash due to ImmutableMap conflict between Meteor Cl... | SKIPPED | Third-party mod/client interaction (SuperMartijn642 Core Lib); needs reproduction with that mod installed. |
| issue 6786 | block esp 26.2 - 15 | SKIPPED | Feature request; not implemented in this pass. |
| issue 6782 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6781 | Rendering Screen Crash | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 6768 | å§“åæ ‡ç­¾çš„é”™è¯¯æ¸²æŸ“/Incorrect Rendering of Nametags | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 6765 | (untitled) | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 6763 | Conflict with "Rinku" | SKIPPED | Third-party mod/client interaction (Rinku); needs reproduction with that mod installed. |
| issue 6754 | (untitled) | SKIPPED | Third-party mod/client interaction (SuperMartijn642 Core Lib); needs reproduction with that mod installed. |
| issue 6745 | Use ghost blocks to double jump in servers with anti cheat | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 6709 | crashes while using excavator | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 6702 | just some quick notes i jotted down on things i think would improve... | SKIPPED | Feature request; not implemented in this pass. |
| issue 6697 | Anchor aura bug | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6674 | Client crashes on shutdown with Watchdog timeout (Baritone CachedWo... | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 6664 | Note Bot sound update | SKIPPED | Feature request; not implemented in this pass. |
| issue 6619 | break 3x3x3 suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 6618 | Module "Blur" crash with Vulkan Graphics API | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6605 | Auto tool supporting swords / axes for combat | SKIPPED | Feature request; not implemented in this pass. |
| issue 6589 | Buggy flight. | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6581 | auto schematic for 26.2 | SKIPPED | Feature request; not implemented in this pass. |
| issue 6573 | Large stutter upon entering freecam while using voxy | SKIPPED | Third-party mod/client interaction (Iris); needs reproduction with that mod installed. |
| issue 6563 | Gui and hud Flicker | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6558 | Suggestion Killaura | SKIPPED | Feature request; not implemented in this pass. |
| issue 6555 | Receiving random freezes with cracked switched account on some rand... | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6553 | Cheat | SKIPPED | Feature request; not implemented in this pass. |
| issue 6552 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6548 | Optimizing InfiniteElytraFly (Pitch40) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6544 | Comprehensive break down + improvements Unowned shared state in Tim... | SKIPPED | Feature request; not implemented in this pass. |
| issue 6538 | Randomly hangs graphics driver | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 6537 | BetterToolTips: Add option to visually differentiate hidden item at... | SKIPPED | Feature request; not implemented in this pass. |
| issue 6535 | Auto stunslam | SKIPPED | Feature request; not implemented in this pass. |
| issue 6534 | Pearl macro and auto pearl catch with accurate angles | SKIPPED | Feature request; not implemented in this pass. |
| issue 6527 | Cart pvp | SKIPPED | Feature request; not implemented in this pass. |
| issue 6526 | (untitled) | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6519 | everything starting to float | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6513 | Allow sprinting to start when "No Slow" module is in effect | SKIPPED | Feature request; not implemented in this pass. |
| issue 6507 | Unequip Elytra to cancel kinetic energy damage | SKIPPED | Feature request; not implemented in this pass. |
| issue 6499 | Entity fly stopped working on 6b6t | SKIPPED | Server/anticheat specific (6b6t); needs reproduction on that server. |
| issue 6494 | random delay | SKIPPED | Feature request; not implemented in this pass. |
| issue 6482 | Suggestion on mace pvp | SKIPPED | Feature request; not implemented in this pass. |
| issue 6481 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6475 | Bed aura places the beds but doesn't explode them with carpet mod bot | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6473 | Suggestion shift click on crafting table | SKIPPED | Feature request; not implemented in this pass. |
| issue 6470 | Suggestion For Everyone / .foreveryone - runs the command for every... | SKIPPED | Feature request; not implemented in this pass. |
| issue 6466 | Suggestion add fakelag | SKIPPED | Insufficient information: suggestion has no description. |
| issue 6459 | automine now working | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 6445 | Suggestion Add a setting for Third Person Control for all direction... | SKIPPED | Feature request; not implemented in this pass. |
| issue 6444 | Suggestion Reach Through Walls | SKIPPED | Feature request; not implemented in this pass. |
| issue 6421 | Flashing and not work xray with mod Exordium | SKIPPED | Third-party mod/client interaction (Exordium); needs reproduction with that mod installed. |
| issue 6413 | ExploitPreventer integration | SKIPPED | Feature request; not implemented in this pass. |
| issue 6381 | Suggestion NoFall Additional Option | SKIPPED | Feature request; not implemented in this pass. |
| issue 6374 | fix gui scale | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6354 | Suggestion Knockback Displacement Module | SKIPPED | Feature request; not implemented in this pass. |
| issue 6351 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6349 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6331 | Auto Smelter enhancement | SKIPPED | Feature request; not implemented in this pass. |
| issue 6325 | game crashes when i right click in "Hud" and clicking in to "Config... | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 6322 | (untitled) | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6319 | New Notification Feature | SKIPPED | Feature request; not implemented in this pass. |
| issue 6313 | Suggestion Nuker settings | SKIPPED | Feature request; not implemented in this pass. |
| issue 6311 | AntiAfk | SKIPPED | Feature request; not implemented in this pass. |
| issue 6309 | Suggestion Automatic text scaling for Keyboard HUD module | SKIPPED | Feature request; not implemented in this pass. |
| issue 6308 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6306 | Locator bar trigonometry (ninjabrain bot typa thing) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6283 | Suggestion swarm | SKIPPED | Feature request; not implemented in this pass. |
| issue 6280 | XRAY 1.21.11 ORES SHOWS ONLY EXPOSURE | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6279 | Autototem fail | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6270 | Add indication on README.md to what this project currently builds to | SKIPPED | Feature request; not implemented in this pass. |
| issue 6264 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6263 | Cannot link minecraft account | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6262 | Feature Request: Configurable Rail + Tunnel Builder Module | SKIPPED | Feature request; not implemented in this pass. |
| issue 6255 | Aspect View like thunderhack recode | SKIPPED | Feature request; not implemented in this pass. |
| issue 6254 | (untitled) | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6236 | (untitled) | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6221 | Future Client Compatability | SKIPPED | Third-party mod/client interaction (Future Client); needs reproduction with that mod installed. |
| issue 6216 | Feature Request Support for refresh tokens | SKIPPED | Feature request; not implemented in this pass. |
| issue 6211 | (untitled) | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6207 | Shader Chams | SKIPPED | Feature request; not implemented in this pass. |
| issue 6199 | Meteor randomly broke | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 6192 | Swarm Optimization | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6188 | Tracers Dissapearing | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 6180 | Suggestion Trusted players menu | SKIPPED | Feature request; not implemented in this pass. |
| issue 6174 | Suggestion nametag module additions | SKIPPED | Feature request; not implemented in this pass. |
| issue 6166 | Storage ESP outline bobbles with IRIS Unbound Shaders | SKIPPED | Third-party mod/client interaction (Iris); needs reproduction with that mod installed. |
| issue 6161 | Bug ESP creates a player's clone | SKIPPED | Reported on Minecraft 1.21.8; needs re-verification on 26.3. |
| issue 6159 | Various visual issues with the Player Model hud element | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6154 | Suggestion Timer -- Physics | SKIPPED | Feature request; not implemented in this pass. |
| issue 6151 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6147 | Suggestion Command to make shapes from Marker Module | SKIPPED | Feature request; not implemented in this pass. |
| issue 6142 | Little freecam tweaks | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 6140 | Auto Eat on Relog | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6135 | Suggestion Add AimBot for opposite team players (for exmaple, bedwars) | SKIPPED | Out of scope: targets BedWars server. |
| issue 6124 | If Velocity Have viaversion and viabackward backend have plugin gri... | SKIPPED | Server/anticheat specific (ViaVersion); needs reproduction on that server. |
| issue 6119 | Capslock | SKIPPED | Feature request; not implemented in this pass. |
| issue 6104 | Suggestion Nuker breaking seeds and fully grown wheat crops. | SKIPPED | Feature request; not implemented in this pass. |
| issue 6103 | Suggestion Allow ordering account switcher accounts | SKIPPED | Feature request; not implemented in this pass. |
| issue 6099 | Suggestion Separate proxy to diff servers | SKIPPED | Out of scope: targets Hypixel. |
| issue 6097 | knockback displacement + killaura or an auto knockback displacement... | SKIPPED | Feature request; not implemented in this pass. |
| issue 6094 | Sign / Label text disappears when player enabled on chams - through... | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6092 | Baritone doesn't use Freecam position for Selection Commands(only p... | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 6086 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6085 | locate stronghold with only 1 eye | SKIPPED | Feature request; not implemented in this pass. |
| issue 6081 | (untitled) | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 6064 | Add Chest counter | SKIPPED | Out of scope: targets 6b6t. |
| issue 6061 | GRIM Post Block placement v1.21.11 | SKIPPED | Server/anticheat specific (GrimAC); needs reproduction on that server. |
| issue 6059 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 6057 | Stunt Slam 1.21.11 Suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 6035 | Add a remove recharge meter button in Killaura | SKIPPED | Feature request; not implemented in this pass. |
| issue 6022 | Random 10-second-long freezes every 10 seconds | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 6019 | AutoLogin function | SKIPPED | Feature request; not implemented in this pass. |
| issue 5996 | ESP Shader is super squarey on linux | SKIPPED | Reported on Minecraft 1.21.11; needs re-verification on 26.3. |
| issue 5995 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 5994 | Bug Module bug | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 5988 | xray crash with lithium and sodium | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 5985 | Module entity owner does not work | SKIPPED | Reported on Minecraft 1.21.11 and 1.21.4; needs re-verification on 26.3. |
| issue 5983 | Auto Tool: glow lichen is broken with axe instead of shears, even w... | SKIPPED | Reported on Minecraft 1.21.11 and 1.21.4; needs re-verification on 26.3. |
| issue 5982 | Add a feature so Auto Eat selects enchanted golden apple instead of... | SKIPPED | Feature request; not implemented in this pass. |
| issue 5977 | Team detection for Kill Aura | SKIPPED | Feature request; not implemented in this pass. |
| issue 5936 | Spear movement | SKIPPED | Feature request; not implemented in this pass. |
| issue 5935 | spear exploit | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 5932 | Bug Giant red player texture glitch in sky when Player Model is ena... | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 5931 | Sprint unsprinting rapidly (Reopen) | SKIPPED | Reported on Minecraft 1.21.10 (And 1.21.8 & .6); needs re-verification on 26.3. |
| issue 5922 | bridgerush/godbridge/bridge | SKIPPED | Out of scope: targets BedWars server. |
| issue 5916 | click GUI category height adjusting | SKIPPED | Feature request; not implemented in this pass. |
| issue 5909 | Suggestion Add option to toggle back to offhand item after Auto Totem | SKIPPED | Feature request; not implemented in this pass. |
| issue 5908 | nametags module lag | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5895 | PvP | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5894 | (untitled) | SKIPPED | Insufficient information: suggestion has no description. |
| issue 5893 | Nametags Health render bug | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5889 | unable to change player tracers from default colour | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5881 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 5874 | Suggestion Add .enemy list like .friend like in "Rusher hack" | SKIPPED | Feature request; not implemented in this pass. |
| issue 5871 | gui problem | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5864 | Translation keys can still be read | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5855 | Suggestion Starscript fixes | SKIPPED | Feature request; not implemented in this pass. |
| issue 5854 | Bug xray crashes | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5851 | Add Granular Controls for Hotbar Restocking | SKIPPED | Feature request; not implemented in this pass. |
| issue 5844 | BowAimbot Silent and Normal aim setting | SKIPPED | Feature request; not implemented in this pass. |
| issue 5828 | BUG AutoLog: fake logout | SKIPPED | Server/anticheat specific (2b2t); needs reproduction on that server. |
| issue 5827 | Suggestion AutoLog: support logout when certain coordinate reached | SKIPPED | Out of scope: targets 2b2t. |
| issue 5823 | Highway Builder crash | SKIPPED | Reported on Minecraft 1.21.10; needs re-verification on 26.3. |
| issue 5816 | recommendations | SKIPPED | Feature request; not implemented in this pass. |
| issue 5796 | Suggestion Auto Trade Cycle | SKIPPED | Feature request; not implemented in this pass. |
| issue 5794 | Block esp bugging | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 5793 | Add arrow keys to select and enter to activate mods from search men... | SKIPPED | Feature request; not implemented in this pass. |
| issue 5785 | Add more options for spoofing | SKIPPED | Feature request; not implemented in this pass. |
| issue 5729 | Suggestion Add AutoTool options for blocks without preferred tool | SKIPPED | Feature request; not implemented in this pass. |
| issue 5725 | colour gui | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5722 | Suggestion Add a Notebot optional feature to automatically transcri... | SKIPPED | Feature request; not implemented in this pass. |
| issue 5707 | Anti Break from Auto Tool not working for Nuker | SKIPPED | Reported on Minecraft 1.21.8; needs re-verification on 26.3. |
| issue 5691 | Rounded Corner's in HUD Elements | SKIPPED | Feature request; not implemented in this pass. |
| issue 5688 | Suggestion Chams for held items | SKIPPED | Feature request; not implemented in this pass. |
| issue 5682 | Bug cannot change colors on anything esp,tracers etc | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 5676 | Bug Conflict Item icons disappear when Meteor Client GUI is open wi... | SKIPPED | Third-party mod/client interaction (ReplayMod); needs reproduction with that mod installed. |
| issue 5652 | Player Finder based on 1.21.8 player compass. | SKIPPED | Feature request; not implemented in this pass. |
| issue 5641 | (untitled) | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 5620 | Nofall + Vclip doesn't work | SKIPPED | Reported on Minecraft 1.21.8; needs re-verification on 26.3. |
| issue 5619 | Break 2 Blocks at the Same time with Packet Mine | SKIPPED | Feature request; not implemented in this pass. |
| issue 5609 | add regex to Notifier | SKIPPED | Feature request; not implemented in this pass. |
| issue 5601 | Add different Color option to tracers and ESP | SKIPPED | Feature request; not implemented in this pass. |
| issue 5600 | meteor gui not showing | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5583 | Suggestion Auto Ominous Bottle | SKIPPED | Feature request; not implemented in this pass. |
| issue 5579 | Simple change to auto log | SKIPPED | Feature request; not implemented in this pass. |
| issue 5561 | block esp crashes sometimes randomly | SKIPPED | Reported on Minecraft 1.21.7; needs re-verification on 26.3. |
| issue 5547 | (untitled) | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 5544 | Mob ESP draws fake mob model with depth test ignored | SKIPPED | Reported on Minecraft 1.21.7; needs re-verification on 26.3. |
| issue 5541 | Dropdown widget does not scale correctly | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5540 | gui bug | SKIPPED | Reported on Minecraft 1.21.6; needs re-verification on 26.3. |
| issue 5536 | Bug Gui Bug | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 5535 | discord presence not woking | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5522 | HUD element for Highwaybuilder | SKIPPED | Feature request; not implemented in this pass. |
| issue 5519 | client freezes when i join a server | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 5518 | Stuck on attack cooldown | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5513 | Suggestion add "NBT" to starscript | SKIPPED | Feature request; not implemented in this pass. |
| issue 5508 | Suggestion swarm module auto-connect | SKIPPED | Feature request; not implemented in this pass. |
| issue 5497 | Echestfarmer and highwaybuilder improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 5495 | Maintain AutoClicker interactions when moving camera in Freecam | SKIPPED | Feature request; not implemented in this pass. |
| issue 5493 | auto eat keeps sheild up | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5492 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 5475 | (untitled) | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5445 | Ignoring player on chat | SKIPPED | Feature request; not implemented in this pass. |
| issue 5441 | Alpha does not apply on Shader (ESP). | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5437 | Rotations index out of bounds crash | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 5432 | (untitled) | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 5426 | Better stasch finder | SKIPPED | Feature request; not implemented in this pass. |
| issue 5421 | HUD&NAMETAGS | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5420 | No fall not works 1.21.5 | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5414 | Suggestion Add pause when open chest, container to kill aura | SKIPPED | Feature request; not implemented in this pass. |
| issue 5393 | When using the Scaffold on the dirt path, it will automatically be... | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5389 | Anti void Solid Blocks | SKIPPED | Feature request; not implemented in this pass. |
| issue 5381 | Tab Menu interferes with Inventory Hud Module | SKIPPED | Reported on Minecraft 1.21.5 Fabric; needs re-verification on 26.3. |
| issue 5366 | Suggestion Creaking look | SKIPPED | Feature request; not implemented in this pass. |
| issue 5364 | FakeLag and Backtrack | SKIPPED | Feature request; not implemented in this pass. |
| issue 5362 | You take fall damage when using Trident Boost outside of water even... | SKIPPED | Reported on Minecraft 1.21.5; needs re-verification on 26.3. |
| issue 5339 | Add a Selection Rectangle to Click GUI | SKIPPED | Feature request; not implemented in this pass. |
| issue 5334 | Suggestion Add mob spawners to stash finder | SKIPPED | Feature request; not implemented in this pass. |
| issue 5318 | Mace No fall protection | SKIPPED | Feature request; not implemented in this pass. |
| issue 5295 | Suggestion Auto Smelter | SKIPPED | Feature request; not implemented in this pass. |
| issue 5282 | LANG PLS | SKIPPED | Feature request; not implemented in this pass. |
| issue 5279 | Option to be able to toggle modules and use keybinds in guis | SKIPPED | Feature request; not implemented in this pass. |
| issue 5277 | Auto replanish | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5276 | Suggestion Custom Image Chams | SKIPPED | Feature request; not implemented in this pass. |
| issue 5275 | auto wasp for non-elytra | SKIPPED | Feature request; not implemented in this pass. |
| issue 5273 | Expanded dropdown that was .expandX() -ed does not render for full... | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5272 | Dropdowns with a lot of elements are not scrollable and end up rend... | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5268 | Send massages after auto respawn | SKIPPED | Feature request; not implemented in this pass. |
| issue 5266 | Auto microsoft session reauth | SKIPPED | Feature request; not implemented in this pass. |
| issue 5256 | Flight: Double Jump to Go Down (Like Gamemode Creative or Wurst Cre... | SKIPPED | Feature request; not implemented in this pass. |
| issue 5248 | hud and nametags | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 5243 | Nether Wart with Auto Tool | SKIPPED | Feature request; not implemented in this pass. |
| issue 5242 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 5234 | Block esp bug | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5229 | Suggestion hitbox z expand | SKIPPED | Feature request; not implemented in this pass. |
| issue 5223 | No Slow won't work when I have mioclient active at the same time, | SKIPPED | Third-party mod/client interaction (Mio Client); needs reproduction with that mod installed. |
| issue 5213 | Suggestion for a Chat Module in Meteor Client | SKIPPED | Feature request; not implemented in this pass. |
| issue 5198 | efly bounce doesn't work | SKIPPED | Server/anticheat specific (2b2t); needs reproduction on that server. |
| issue 5179 | ignore bots tag on name tags stopped working | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5177 | Suggestion Ability to change color of the Meteor chat alerts and th... | SKIPPED | Feature request; not implemented in this pass. |
| issue 5170 | Suggestion Auto Smelter | SKIPPED | Feature request; not implemented in this pass. |
| issue 5168 | Keep the character position as target for AutoClicker in Freecam | SKIPPED | Feature request; not implemented in this pass. |
| issue 5166 | Bring back swarm!!! | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 5163 | Freecam rendering issues with minihud 1.21.4 - 9 | SKIPPED | Third-party mod/client interaction (MiniHUD); needs reproduction with that mod installed. |
| issue 5110 | Wireframe mode ESP not rendering for some items | SKIPPED | Reported on Minecraft 1.21.4; needs re-verification on 26.3. |
| issue 5109 | CommandTrails | SKIPPED | Feature request; not implemented in this pass. |
| issue 5105 | Villager auto trade | SKIPPED | Feature request; not implemented in this pass. |
| issue 5097 | Bug ImmediatelyFast + meteor nametags problem | SKIPPED | Third-party mod/client interaction (ImmediatelyFast); needs reproduction with that mod installed. |
| issue 5085 | Suggestion AutoArmor feature addition | SKIPPED | Feature request; not implemented in this pass. |
| issue 5084 | Suggestion Crawl mode client and server side | SKIPPED | Feature request; not implemented in this pass. |
| issue 5061 | Suggestion Elytra movement thing | SKIPPED | Feature request; not implemented in this pass. |
| issue 5047 | On Death Execute | SKIPPED | Feature request; not implemented in this pass. |
| issue 5046 | Suggestion Villager Follow | SKIPPED | Feature request; not implemented in this pass. |
| issue 5045 | Support tempo changes in NoteBot | SKIPPED | Feature request; not implemented in this pass. |
| issue 5043 | Block ESP visual distance slider? | SKIPPED | Feature request; not implemented in this pass. |
| issue 5039 | decrease performance | SKIPPED | Reported on Minecraft 1.21.1; needs re-verification on 26.3. |
| issue 5021 | Gui move enhancement - GUI minimize | SKIPPED | Feature request; not implemented in this pass. |
| issue 4997 | Nametags | SKIPPED | Feature request; not implemented in this pass. |
| issue 4994 | Refreshing a Microsoft account's login (sometimes) freezes the appl... | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 4978 | ArmorHUD percentage & total durability bug | SKIPPED | Reported on Minecraft 1.21.1; needs re-verification on 26.3. |
| issue 4973 | suggestion add skulk sensor trigger esp | SKIPPED | Feature request; not implemented in this pass. |
| issue 4965 | Highway builder module hangs on the last upper right corner block e... | SKIPPED | Server/anticheat specific (2b2t); needs reproduction on that server. |
| issue 4957 | Phase (pearl mode) | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 4933 | Recalculate auto armor module | SKIPPED | Feature request; not implemented in this pass. |
| issue 4927 | Tracers | SKIPPED | Reported on Minecraft 1.21; needs re-verification on 26.3. |
| issue 4926 | Tracers | SKIPPED | Feature request; not implemented in this pass. |
| issue 4921 | Inventory Tweaks: Allow Auto Steal and Auto Dump under certain cond... | SKIPPED | Feature request; not implemented in this pass. |
| issue 4915 | Rendering compatibility issue with minihud | SKIPPED | Third-party mod/client interaction (MiniHUD); needs reproduction with that mod installed. |
| issue 4909 | Suggestion Make Tunnel ESP work with vertical tunnels | SKIPPED | Feature request; not implemented in this pass. |
| issue 4902 | Suggestion Swarm build | SKIPPED | Feature request; not implemented in this pass. |
| issue 4899 | Suggestion scroll bar | SKIPPED | Feature request; not implemented in this pass. |
| issue 4889 | show damage from explosions | SKIPPED | Feature request; not implemented in this pass. |
| issue 4888 | starscript enhancements | SKIPPED | Feature request; not implemented in this pass. |
| issue 4883 | Enhanced ESP and Color mode Customizations | SKIPPED | Feature request; not implemented in this pass. |
| issue 4877 | Chams not rendering item player is holding | SKIPPED | Reported on Minecraft 1.21.1; needs re-verification on 26.3. |
| issue 4862 | Suggestion Dual KeyBind Message in one | SKIPPED | Feature request; not implemented in this pass. |
| issue 4860 | Meteor Client crashes with WilderWild mod | SKIPPED | Third-party mod/client interaction (WilderWild); needs reproduction with that mod installed. |
| issue 4858 | Strafe fix rotation killaura !!! | SKIPPED | Insufficient information: suggestion has no description. |
| issue 4844 | Suggestion Theme Sync | SKIPPED | Feature request; not implemented in this pass. |
| issue 4822 | Suggestion Disable critical hit when normal hit will kill | SKIPPED | Feature request; not implemented in this pass. |
| issue 4821 | (Suggestion) Chunk loader | SKIPPED | Feature request; not implemented in this pass. |
| issue 4817 | AutoCity/Silent mode not breaking | SKIPPED | Reported on Minecraft 1.21; needs re-verification on 26.3. |
| issue 4803 | Skin swapper | SKIPPED | Feature request; not implemented in this pass. |
| issue 4791 | Killaura onLook mode doesn't work with range | SKIPPED | Reported on Minecraft 1.20.6; needs re-verification on 26.3. |
| issue 4785 | Enhancement Auto Tool: switch to hand and custom tool | SKIPPED | Feature request; not implemented in this pass. |
| issue 4783 | Improve Tracers | SKIPPED | Feature request; not implemented in this pass. |
| issue 4773 | Fix rendering for Explosive firework in Crossbow in Trajectory Module | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 4769 | Better block esp | SKIPPED | Feature request; not implemented in this pass. |
| issue 4762 | The Scaffold module is unstable | SKIPPED | Reported on Minecraft 1.21; needs re-verification on 26.3. |
| issue 4721 | pressing jump while the parkour module jumps sometimes flags | SKIPPED | Reported on Minecraft 1.20.6; needs re-verification on 26.3. |
| issue 4720 | discord presence doesnt work | SKIPPED | Reported on Minecraft 1.21; needs re-verification on 26.3. |
| issue 4704 | The marker addon text does not update after edit | SKIPPED | Reported on Minecraft 1.21 and lower; needs re-verification on 26.3. |
| issue 4676 | (untitled) | SKIPPED | Reported on Minecraft 1.21; needs re-verification on 26.3. |
| issue 4663 | Add Option to Disable GUI Vertical Movement in Freecam | SKIPPED | Feature request; not implemented in this pass. |
| issue 4635 | Baritone BlockList Settings Not Saving | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 4632 | Packet auto breed | SKIPPED | Feature request; not implemented in this pass. |
| issue 4630 | AutoWalk Module addition | SKIPPED | Feature request; not implemented in this pass. |
| issue 4608 | Sound ESP | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 4591 | Bug Esp bug 1.20.4 normal minecraft | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4571 | Crash on Launch (Mixin) | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4538 | Waypoint Notes/Description | SKIPPED | Feature request; not implemented in this pass. |
| issue 4532 | Bug Beta crashes on servers with custom death messages (2b2tpvp.net... | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4525 | Chest swap | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4524 | Suggestion GUI minimum and maximum scale | SKIPPED | Feature request; not implemented in this pass. |
| issue 4522 | suggestion scaffold tower move | SKIPPED | Feature request; not implemented in this pass. |
| issue 4521 | Elytra fly inventory left open Bug | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4517 | Bug Parkour Hack | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4515 | Suggestion Auto Build | SKIPPED | Feature request; not implemented in this pass. |
| issue 4497 | Suggestion Blacklist/whitelist for packet mine | SKIPPED | Feature request; not implemented in this pass. |
| issue 4491 | BlockESP Tracers error | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 4488 | Suggestion Re-work function "Swarm" | SKIPPED | Feature request; not implemented in this pass. |
| issue 4484 | Eclipse's Tweakeroo Additions crash with Meteor | SKIPPED | Third-party mod/client interaction (Tweakeroo); needs reproduction with that mod installed. |
| issue 4477 | Crash when typing somthing in with the hud | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4469 | NameTag Utils to2D distanceScaling not working | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4463 | KeyBind bind the function to LMB, RMB | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4462 | AutoTrade | SKIPPED | Feature request; not implemented in this pass. |
| issue 4434 | KillAura taking into account the entity's health and damage dealt b... | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4431 | Suggestion Marked Block/Entity | SKIPPED | Feature request; not implemented in this pass. |
| issue 4430 | Suggestion not sure if this was suggested already | SKIPPED | Feature request; not implemented in this pass. |
| issue 4424 | Crash when attempting to select file | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4421 | Suggestion SuperBow | SKIPPED | Feature request; not implemented in this pass. |
| issue 4414 | Suggestion add pause sprint while aura | SKIPPED | Insufficient information: suggestion has no description. |
| issue 4404 | Execute Command on Death | SKIPPED | Feature request; not implemented in this pass. |
| issue 4368 | Items in NameTag not displaying at correct position. | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 4346 | Compatibility issues with "Chat Heads" | SKIPPED | Third-party mod/client interaction (Chat Heads); needs reproduction with that mod installed. |
| issue 4337 | Notebot Song Browser | SKIPPED | Feature request; not implemented in this pass. |
| issue 4311 | Swarm Inventory | SKIPPED | Feature request; not implemented in this pass. |
| issue 4307 | Crash when press bind key with Chat Utils Mod's anti-spam feature | SKIPPED | Third-party mod/client interaction (Chat Utils); needs reproduction with that mod installed. |
| issue 4305 | Bug BlockESP Error | SKIPPED | Reported on Minecraft 1.20.4; needs re-verification on 26.3. |
| issue 4300 | Tracers not working | SKIPPED | Reported on Minecraft 1.20.2; needs re-verification on 26.3. |
| issue 4292 | Notebot Song GUI typographical errors | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 4273 | Inventory Tweaks Incompatibilites with Mouse Wheelie | SKIPPED | Third-party mod/client interaction (Mouse Wheelie); needs reproduction with that mod installed. |
| issue 4270 | Suggestion Being able to save baritone settings within a profile cr... | SKIPPED | Feature request; not implemented in this pass. |
| issue 4266 | Add an "Ignore Depth Strider drag" toggle to Trident Boost options | SKIPPED | Feature request; not implemented in this pass. |
| issue 4247 | Delay all packets | SKIPPED | Feature request; not implemented in this pass. |
| issue 4242 | ca bug | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 4233 | Creative Fly | SKIPPED | Feature request; not implemented in this pass. |
| issue 4232 | Fast consume / auto lava / water bucket utilities | SKIPPED | Feature request; not implemented in this pass. |
| issue 4220 | Ininity Miner does not turn off mineScanDroppedItems if Repair Bloc... | SKIPPED | Reported on Minecraft 1.19.3; needs re-verification on 26.3. |
| issue 4218 | Not compatible with CIT Resewn (with broken_paths option enabled) | SKIPPED | Third-party mod/client interaction (CIT Resewn); needs reproduction with that mod installed. |
| issue 4203 | Offhand fucks with AutoEat | SKIPPED | Reported on Minecraft 1.20.1^; needs re-verification on 26.3. |
| issue 4192 | Suggestion baritone gui & automator | SKIPPED | Feature request; not implemented in this pass. |
| issue 4166 | Auto eat does not pause "Infinite mine" , | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 4140 | Crashes when applying rusherhack and meteor client together | SKIPPED | Third-party mod/client interaction (RusherHack); needs reproduction with that mod installed. |
| issue 4128 | Vein Miner Issues | SKIPPED | Reported on Minecraft 1.20.2; needs re-verification on 26.3. |
| issue 4117 | Implement MPRIS D-Bus interface to notebot | SKIPPED | Feature request; not implemented in this pass. |
| issue 4116 | Anti direct connect bypass + Ping servers through proxy | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 4110 | (untitled) | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 4103 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 4089 | Better EXPThrower | SKIPPED | Feature request; not implemented in this pass. |
| issue 4082 | Module notification customization | SKIPPED | Feature request; not implemented in this pass. |
| issue 4077 | Range slider/input to limit the range of BlockESP | SKIPPED | Out of scope: targets 2b2t. |
| issue 4069 | Auto jump auto walk combo | SKIPPED | Server/anticheat specific (2b2t); needs reproduction on that server. |
| issue 4066 | (untitled) | SKIPPED | Reported on Minecraft 1.16.1; needs re-verification on 26.3. |
| issue 4050 | A Documentation Page for Meteor Commands, along with a syntax descr... | SKIPPED | Feature request; not implemented in this pass. |
| issue 4048 | Documentation Edits | SKIPPED | Feature request; not implemented in this pass. |
| issue 4041 | Infinite loop with "Auto eat" and "Auto fish" modules | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 4026 | Move antibounce to velocity | SKIPPED | Insufficient information: suggestion has no description. |
| issue 4022 | Middle Click Extra new feature | SKIPPED | Feature request; not implemented in this pass. |
| issue 4017 | (untitled) | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 4012 | Run Command upon Chat Regex match with StarScript integ. | SKIPPED | Feature request; not implemented in this pass. |
| issue 4008 | AutoTotem doesn't work on pre-1.16 servers | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 4007 | Baritone when towering can't place the block under it, requiring ri... | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 4003 | Block Filtering and Customization | SKIPPED | Feature request; not implemented in this pass. |
| issue 3967 | There is a problem with entities flying in the form of a shader whe... | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 3964 | The problem with the default font | SKIPPED | Reported on Minecraft 1.19.x - 1.20.1; needs re-verification on 26.3. |
| issue 3944 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3930 | Suggestion SoundBlocker Volume | SKIPPED | Feature request; not implemented in this pass. |
| issue 3927 | Issue Readd the blaze fireball dodge feature to arrow dodge | SKIPPED | Feature request; not implemented in this pass. |
| issue 3911 | Bug Autoeat while InfiniteMine isnt working correctly | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 3910 | Tabs overflow | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 3886 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3881 | Highway Builder Improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 3856 | Tracer/ESP color for certain entity | SKIPPED | Feature request; not implemented in this pass. |
| issue 3855 | Binds to increase a setting of a module? | SKIPPED | Feature request; not implemented in this pass. |
| issue 3847 | Notebot Autobuild | SKIPPED | Feature request; not implemented in this pass. |
| issue 3838 | Separate break and place colors in CA | SKIPPED | Feature request; not implemented in this pass. |
| issue 3832 | Book | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 3828 | Suggestion Auto Clicker: Allow float game ticks and in menus | SKIPPED | Feature request; not implemented in this pass. |
| issue 3821 | (untitled) | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 3816 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3805 | Nofall distance | SKIPPED | Feature request; not implemented in this pass. |
| issue 3802 | Chest swap improvement | SKIPPED | Feature request; not implemented in this pass. |
| issue 3792 | AUTO BLOCK FOR SHIELDS | SKIPPED | Insufficient information: suggestion has no description. |
| issue 3779 | Auto Eat doesn't pause baritone. | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 3776 | Anti Fishing Rod Pull | SKIPPED | Feature request; not implemented in this pass. |
| issue 3775 | Suggestion Module infos QOL update | SKIPPED | Feature request; not implemented in this pass. |
| issue 3772 | Teams do not show up in tab when using better tab | SKIPPED | Reported on Minecraft 1.20.1; needs re-verification on 26.3. |
| issue 3767 | Suggestion Enemy Tab | SKIPPED | Feature request; not implemented in this pass. |
| issue 3760 | Custom crosshairs | SKIPPED | Feature request; not implemented in this pass. |
| issue 3755 | Backwards ordering of armor slots | SKIPPED | Reported on Minecraft 1.19.3; needs re-verification on 26.3. |
| issue 3748 | (untitled) | SKIPPED | Reported on Minecraft 1.19.3; needs re-verification on 26.3. |
| issue 3738 | Crashes upon loading world | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 3732 | Trail | SKIPPED | Feature request; not implemented in this pass. |
| issue 3710 | support for automated macros | SKIPPED | Feature request; not implemented in this pass. |
| issue 3701 | Suggestion can you make the gui length and bredth customizable | SKIPPED | Feature request; not implemented in this pass. |
| issue 3700 | keybinds in gui | SKIPPED | Feature request; not implemented in this pass. |
| issue 3689 | Add packet queue / delay function to packet cancel module | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 3688 | More customizable stash finder | SKIPPED | Feature request; not implemented in this pass. |
| issue 3666 | Suggestion auto kick | SKIPPED | Feature request; not implemented in this pass. |
| issue 3658 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3657 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3654 | Suggestion Add getWidget function for all the settings to enable ad... | SKIPPED | Feature request; not implemented in this pass. |
| issue 3650 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3644 | (untitled) | SKIPPED | Reported on Minecraft 1.19.4; needs re-verification on 26.3. |
| issue 3642 | Bug Scaling is messed up when in menus | SKIPPED | Reported on Minecraft 1.19.4; needs re-verification on 26.3. |
| issue 3633 | (untitled) | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 3629 | Suggestion Tab idea: Target people | SKIPPED | Feature request; not implemented in this pass. |
| issue 3617 | (untitled) | SKIPPED | Third-party mod/client interaction (Exordium); needs reproduction with that mod installed. |
| issue 3599 | Bug Meteor-Executor-thread/ERROR | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 3583 | Suggestion Advanced Auto Shearer | SKIPPED | Feature request; not implemented in this pass. |
| issue 3565 | ncp rotation | SKIPPED | Out of scope: targets NoCheatPlus. |
| issue 3562 | CrystalAura raytrace improvement | SKIPPED | Feature request; not implemented in this pass. |
| issue 3558 | Bug NoRotate | SKIPPED | Reported on Minecraft 1.19.4; needs re-verification on 26.3. |
| issue 3541 | Add exposedOnly to BlockESP | SKIPPED | Feature request; not implemented in this pass. |
| issue 3532 | Suggestion Toggle Prone module | SKIPPED | Feature request; not implemented in this pass. |
| issue 3525 | Offhand update | SKIPPED | Feature request; not implemented in this pass. |
| issue 3485 | Add events for meteor macros | SKIPPED | Feature request; not implemented in this pass. |
| issue 3483 | Bug BetterChat's AntiSpam doesn't consider ClickEvent on messages | SKIPPED | Reported on Minecraft 1.19.3; needs re-verification on 26.3. |
| issue 3461 | Disable kill aura when player in gui menu. | SKIPPED | Feature request; not implemented in this pass. |
| issue 3446 | crystal aura inprovement | SKIPPED | Feature request; not implemented in this pass. |
| issue 3391 | Add keybinds to HUD elements | SKIPPED | Feature request; not implemented in this pass. |
| issue 3384 | Defensive override for Killaura | SKIPPED | Feature request; not implemented in this pass. |
| issue 3383 | Bucket Aura | SKIPPED | Feature request; not implemented in this pass. |
| issue 3377 | Strange Chest Swap behaviour | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 3376 | Game crash when shift + right clic on helmet with inventory tweaks | SKIPPED | Reported on Minecraft 1.19.3 (in a 1.19.2 server via multiconnect); needs re-verification on 26.3. |
| issue 3369 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3364 | Suggestion Tnt/Creeper Dodge | SKIPPED | Feature request; not implemented in this pass. |
| issue 3363 | Suggestion Swarm Share Item | SKIPPED | Feature request; not implemented in this pass. |
| issue 3361 | Suggestion Swarm Craft | SKIPPED | Feature request; not implemented in this pass. |
| issue 3360 | Suggestion Swarm Hunt | SKIPPED | Feature request; not implemented in this pass. |
| issue 3359 | Suggestion Swarm Wolf Mode | SKIPPED | Feature request; not implemented in this pass. |
| issue 3355 | Make auto drop and inventory tweaks independent | SKIPPED | Feature request; not implemented in this pass. |
| issue 3350 | (untitled) | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 3348 | kill aura config not shown | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 3345 | Stash Finder Add autowalk | SKIPPED | Feature request; not implemented in this pass. |
| issue 3334 | Tracer rendering glitch | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 3329 | starscript addition Suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 3321 | Notebot places noteblocks if not found | SKIPPED | Feature request; not implemented in this pass. |
| issue 3312 | Bug Weird bug with killauras custom delay | SKIPPED | Reported on Minecraft 1.19.3; needs re-verification on 26.3. |
| issue 3250 | Elytra Bot | SKIPPED | Feature request; not implemented in this pass. |
| issue 3249 | Suggestion Targetstrafe | SKIPPED | Insufficient information: suggestion has no description. |
| issue 3245 | Suggestion add an option to crystal aura support placement to only... | SKIPPED | Feature request; not implemented in this pass. |
| issue 3236 | Suggestion for Elytra Flight module | SKIPPED | Feature request; not implemented in this pass. |
| issue 3215 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3207 | Suggestion Compatability between EntityCulling mod and Esp Shader | SKIPPED | Feature request; not implemented in this pass. |
| issue 3196 | Storage ESP + Farsight Mod | SKIPPED | Third-party mod/client interaction (Farsight); needs reproduction with that mod installed. |
| issue 3193 | Can't assign requested address | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 3191 | Suggestion Module setting presets | SKIPPED | Feature request; not implemented in this pass. |
| issue 3178 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3177 | Hud.nbt critical error. {random()} | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 3168 | Entity owner seems to fail to parse json | SKIPPED | Reported on Minecraft 1.19.3; needs re-verification on 26.3. |
| issue 3153 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3138 | Swarm stack to nearby chests command | SKIPPED | Feature request; not implemented in this pass. |
| issue 3137 | Swarm sync config | SKIPPED | Feature request; not implemented in this pass. |
| issue 3129 | Suggestion Auto Craft & Auto Trade | SKIPPED | Feature request; not implemented in this pass. |
| issue 3112 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 3105 | AutoReconnect does not work on realms 1.19.2 | SKIPPED | Server/anticheat specific (Realms); needs reproduction on that server. |
| issue 3080 | Ignore bots/Friends | SKIPPED | Feature request; not implemented in this pass. |
| issue 3076 | Suggestion Auto Craft | SKIPPED | Feature request; not implemented in this pass. |
| issue 3075 | Damage No-Fall | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 3073 | Toggle on death/leave+ killaura | SKIPPED | Feature request; not implemented in this pass. |
| issue 3066 | Custom font option nametags | SKIPPED | Feature request; not implemented in this pass. |
| issue 3065 | Arraylist saturation color | SKIPPED | Feature request; not implemented in this pass. |
| issue 3064 | Hud suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 3051 | Auto session renewer | SKIPPED | Feature request; not implemented in this pass. |
| issue 3035 | Suggestion Anti Slip? | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 3019 | Category colors arraylist | SKIPPED | Feature request; not implemented in this pass. |
| issue 3006 | Suggestion Adding a Better Whitelist for Active Modules | SKIPPED | Feature request; not implemented in this pass. |
| issue 2973 | Suggestion Automatic Villager Reroll | SKIPPED | Feature request; not implemented in this pass. |
| issue 2965 | Bug High jump with Step | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 2954 | Player radar | SKIPPED | Feature request; not implemented in this pass. |
| issue 2940 | Add a way to change mod menu categories, or merge them. | SKIPPED | Feature request; not implemented in this pass. |
| issue 2935 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 2930 | ca, aa, ka, surround improvement(more useful this time) | SKIPPED | Feature request; not implemented in this pass. |
| issue 2925 | Suggestion Make the player.speed in the HUD a Vector3 | SKIPPED | Feature request; not implemented in this pass. |
| issue 2908 | Bug Auto eat resuming baritone | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 2894 | Enhanced Combat HUD element health bar | SKIPPED | Feature request; not implemented in this pass. |
| issue 2885 | Bug Wireframe | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 2869 | Bug Crash when configuring chat size whilst having chat filter | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 2867 | Wireframe ESP Shifting Offset Inaccurate | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 2828 | Nametags fade feature | SKIPPED | Feature request; not implemented in this pass. |
| issue 2827 | Customize-able theme/GUI | SKIPPED | Feature request; not implemented in this pass. |
| issue 2805 | phase | SKIPPED | Feature request; not implemented in this pass. |
| issue 2724 | (untitled) | SKIPPED | Insufficient information: report is empty or marked incomplete upstream. |
| issue 2711 | Wallhack Whitelist Doesn't Whitelist Blocks. | SKIPPED | Reported on Minecraft 1.19.2; needs re-verification on 26.3. |
| issue 2702 | Flight Vertical Speed modifier | SKIPPED | Feature request; not implemented in this pass. |
| issue 2675 | More options in no mining trace | SKIPPED | Feature request; not implemented in this pass. |
| issue 2663 | Suggestion HUD Editor Improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 2662 | steal specific items from containers | SKIPPED | Feature request; not implemented in this pass. |
| issue 2652 | Keybind list on the hud | SKIPPED | Feature request; not implemented in this pass. |
| issue 2631 | Weak killaura hit with smart delay | SKIPPED | Feature request; not implemented in this pass. |
| issue 2590 | Suggestion VanillaFly (Creative fly without boat/elytra) | SKIPPED | Feature request; not implemented in this pass. |
| issue 2573 | Suggestion Auto Drop Select Enchantents | SKIPPED | Feature request; not implemented in this pass. |
| issue 2564 | Make nofall module activate midair instead of constantly | SKIPPED | Out of scope: requests a bypass/exploit. |
| issue 2560 | Bug Crash on startup, seems to be an issue with the gui rendering | SKIPPED | Reported on Minecraft 1.19; needs re-verification on 26.3. |
| issue 2559 | Suggestion Improve Better Chat | SKIPPED | Feature request; not implemented in this pass. |
| issue 2542 | Suggestion Filter for Dump in the Inventory tweaks Module | SKIPPED | Feature request; not implemented in this pass. |
| issue 2466 | Suggestion Items stealer | SKIPPED | Feature request; not implemented in this pass. |
| issue 2425 | add autodisable Suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 2410 | Suggestion Add a module like the picture in picture mod. | SKIPPED | Feature request; not implemented in this pass. |
| issue 2407 | Suggestion Add no crash to auto walk simple mode | SKIPPED | Feature request; not implemented in this pass. |
| issue 2388 | Some Elytra Fly/Boost improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 2375 | Auto store | SKIPPED | Feature request; not implemented in this pass. |
| issue 2362 | Suggestion .give requirements any.schem file | SKIPPED | Feature request; not implemented in this pass. |
| issue 2351 | Suggestion Add an optional whitelist or blacklist to the AutoLog mo... | SKIPPED | Feature request; not implemented in this pass. |
| issue 2307 | Suggestion More NoFall modes | SKIPPED | Feature request; not implemented in this pass. |
| issue 2301 | Suggestion Pearl block throw | SKIPPED | Feature request; not implemented in this pass. |
| issue 2292 | Suggestion Trident Aimbot, Potion Dodge | SKIPPED | Feature request; not implemented in this pass. |
| issue 2291 | Suggestion Auto-Enable Rules | SKIPPED | Feature request; not implemented in this pass. |
| issue 2272 | Suggestion Search module radius | SKIPPED | Feature request; not implemented in this pass. |
| issue 2263 | Suggestion module specific config profiler | SKIPPED | Feature request; not implemented in this pass. |
| issue 2260 | Suggestion Rubberband fly and or packet fly | SKIPPED | Feature request; not implemented in this pass. |
| issue 2257 | Suggestion ".vclip above" and ".vclip below" commands. | SKIPPED | Feature request; not implemented in this pass. |
| issue 2229 | Bug Infinity miner incompatible with auto eat | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 2213 | Suggestion Module Beacon Boundaries | SKIPPED | Feature request; not implemented in this pass. |
| issue 2206 | Suggestion SecretContainer | SKIPPED | Feature request; not implemented in this pass. |
| issue 2204 | Suggestion Search Only when visible option | SKIPPED | Feature request; not implemented in this pass. |
| issue 2203 | more scaffold options, more autoclicker options, auto headhitter an... | SKIPPED | Feature request; not implemented in this pass. |
| issue 2192 | Suggestion Improve Pop Chams | SKIPPED | Feature request; not implemented in this pass. |
| issue 2191 | Suggestion find biome | SKIPPED | Feature request; not implemented in this pass. |
| issue 2183 | Suggestion Highway Builder: Choose blocks to replace | SKIPPED | Feature request; not implemented in this pass. |
| issue 2178 | Suggestion A way to auto switch between Highway Builder and repairi... | SKIPPED | Feature request; not implemented in this pass. |
| issue 2175 | Suggestion A whole load of improvements for a few different modules | SKIPPED | Feature request; not implemented in this pass. |
| issue 2161 | Killaura and aimbot add option of filter flying Suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 2159 | Suggestion Autopot | SKIPPED | Feature request; not implemented in this pass. |
| issue 2153 | Powder snow scaffold | SKIPPED | Feature request; not implemented in this pass. |
| issue 2149 | Suggestion f3 spoof | SKIPPED | Feature request; not implemented in this pass. |
| issue 2141 | Suggestion language profile | SKIPPED | Feature request; not implemented in this pass. |
| issue 2134 | Suggestion extra ESP(why) | SKIPPED | Feature request; not implemented in this pass. |
| issue 2130 | Suggestion Better Elytrafly | SKIPPED | Feature request; not implemented in this pass. |
| issue 2125 | Bowaimbot doesn't aim properly Bug | SKIPPED | Reported on Minecraft 1.18.2; needs re-verification on 26.3. |
| issue 2115 | No unloaded chunks Suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 2109 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 2092 | Suggestion Add an entity priority option to ka | SKIPPED | Feature request; not implemented in this pass. |
| issue 2084 | Suggestion Elytrafly drops you out of the sky when server interrupt... | SKIPPED | Feature request; not implemented in this pass. |
| issue 2073 | Suggestion Arraylist gradient color | SKIPPED | Feature request; not implemented in this pass. |
| issue 2071 | Suggestion Using the Accounts feature with Cracked doesn't let you... | SKIPPED | Feature request; not implemented in this pass. |
| issue 2068 | Suggestion AutoCooldown or NoWeakHit | SKIPPED | Feature request; not implemented in this pass. |
| issue 2053 | Suggestion Crystalaura target Priority | SKIPPED | Feature request; not implemented in this pass. |
| issue 2049 | Suggestion Add sound effect to notifier and add blocks | SKIPPED | Feature request; not implemented in this pass. |
| issue 2034 | Suggestion no render improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 2012 | Suggestion Auto block | SKIPPED | Feature request; not implemented in this pass. |
| issue 2011 | Suggestion Autotool set tool per block | SKIPPED | Feature request; not implemented in this pass. |
| issue 2010 | Suggestion modules compatibility with enderite mod | SKIPPED | Feature request; not implemented in this pass. |
| issue 2008 | Server pack stealer | SKIPPED | Feature request; not implemented in this pass. |
| issue 2006 | Suggestion Let the player see themselves via .spectate | SKIPPED | Feature request; not implemented in this pass. |
| issue 2000 | Suggestion Customizable TargetStrafe | SKIPPED | Feature request; not implemented in this pass. |
| issue 1980 | Suggestion Make the HUD totem counter check xcarry slots for totems | SKIPPED | Feature request; not implemented in this pass. |
| issue 1979 | Suggestion Item/Hand chams. | SKIPPED | Feature request; not implemented in this pass. |
| issue 1978 | Bug Chams often renders unselected things through walls. | SKIPPED | Reported on Minecraft 1.18.1; needs re-verification on 26.3. |
| issue 1972 | Suggestion Alt/proxy Manager Improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 1951 | Bug Chams causes issues with transparent layers | SKIPPED | Reported on Minecraft 1.18; needs re-verification on 26.3. |
| issue 1933 | Suggestion Villager Auto Trading | SKIPPED | Feature request; not implemented in this pass. |
| issue 1930 | Bug Gui move registers the chat gui as a normal GUI with advancedch... | SKIPPED | Reported on Minecraft 1.18.1; needs re-verification on 26.3. |
| issue 1924 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 1914 | Suggestion Better durability display for the armor hud | SKIPPED | Feature request; not implemented in this pass. |
| issue 1896 | Horsestats HUD Module | SKIPPED | Feature request; not implemented in this pass. |
| issue 1861 | client side chat | SKIPPED | Feature request; not implemented in this pass. |
| issue 1854 | Bug Font Rendering breaks with certain texture pack fonts | SKIPPED | Reported on Minecraft 1.18.1; needs re-verification on 26.3. |
| issue 1835 | Suggestion command .atrribute | SKIPPED | Feature request; not implemented in this pass. |
| issue 1819 | Suggestion Auto Lava/Flamethrower upgrade | SKIPPED | Feature request; not implemented in this pass. |
| issue 1808 | Suggestion Auto Block module | SKIPPED | Feature request; not implemented in this pass. |
| issue 1805 | Suggestion Auto Tool uses inventory | SKIPPED | Feature request; not implemented in this pass. |
| issue 1803 | Suggestion Shader improvement | SKIPPED | Feature request; not implemented in this pass. |
| issue 1780 | Suggestion Search culling | SKIPPED | Feature request; not implemented in this pass. |
| issue 1763 | Bug Can't Send a command to swarm specifying more than one block to... | SKIPPED | Third-party mod/client interaction (Baritone); needs reproduction with that mod installed. |
| issue 1744 | Suggestion stash finder, waypoints | SKIPPED | Feature request; not implemented in this pass. |
| issue 1740 | Suggestion a different color tracer for friends, that still works i... | SKIPPED | Feature request; not implemented in this pass. |
| issue 1720 | Suggestion Dripstone Aura?! | SKIPPED | Feature request; not implemented in this pass. |
| issue 1710 | Specific Block States For Search | SKIPPED | Feature request; not implemented in this pass. |
| issue 1699 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 1684 | Suggestion get words from a file with the spam module | SKIPPED | Feature request; not implemented in this pass. |
| issue 1675 | Suggestion Esp rainbow | SKIPPED | Feature request; not implemented in this pass. |
| issue 1664 | Suggestion FOV setting for kill aura and aim assist | SKIPPED | Feature request; not implemented in this pass. |
| issue 1655 | Suggestion Renaming Items | SKIPPED | Feature request; not implemented in this pass. |
| issue 1652 | Add a line thickness to every esp (random suggestion 1) | SKIPPED | Feature request; not implemented in this pass. |
| issue 1648 | Suggestion New option for xp thrower | SKIPPED | Insufficient information: suggestion has no description. |
| issue 1645 | Suggestion New options for autolog | SKIPPED | Insufficient information: suggestion has no description. |
| issue 1644 | Suggestion New options for elytra fly | SKIPPED | Insufficient information: suggestion has no description. |
| issue 1639 | Suggestion Auto regear | SKIPPED | Feature request; not implemented in this pass. |
| issue 1604 | Suggestion Add Hotbar Reloader | SKIPPED | Feature request; not implemented in this pass. |
| issue 1569 | Suggestion Speed not affect the speed of flight | SKIPPED | Feature request; not implemented in this pass. |
| issue 1558 | Suggestion Scaffold let concrete powder can place. | SKIPPED | Feature request; not implemented in this pass. |
| issue 1555 | Suggestion KeepY and DontTowerWhenMoving options for scaffold | SKIPPED | Feature request; not implemented in this pass. |
| issue 1533 | New sorting methods | SKIPPED | Feature request; not implemented in this pass. |
| issue 1528 | Suggestion Unlimited reach for middle click friends option | SKIPPED | Feature request; not implemented in this pass. |
| issue 1525 | Suggestion NBT Editor | SKIPPED | Feature request; not implemented in this pass. |
| issue 1521 | Suggestion Chat Search | SKIPPED | Feature request; not implemented in this pass. |
| issue 1501 | Suggestion add server finder | SKIPPED | Feature request; not implemented in this pass. |
| issue 1481 | Suggestion NoWeather as a new module with some improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 1471 | Suggestion Notifiers Illegals | SKIPPED | Feature request; not implemented in this pass. |
| issue 1460 | Suggestion Armor notifier | SKIPPED | Feature request; not implemented in this pass. |
| issue 1422 | Make sorting work with illegal stacked items | SKIPPED | Feature request; not implemented in this pass. |
| issue 1421 | Suggestion BlockSpoofer | SKIPPED | Feature request; not implemented in this pass. |
| issue 1384 | Suggestion bombardier | SKIPPED | Feature request; not implemented in this pass. |
| issue 1376 | New Binding feature | SKIPPED | Feature request; not implemented in this pass. |
| issue 1371 | Suggestion Readd pops to nametags | SKIPPED | Insufficient information: suggestion has no description. |
| issue 1365 | TPS-Sync added to autoclicker | SKIPPED | Feature request; not implemented in this pass. |
| issue 1350 | Suggestion Baritone scripting | SKIPPED | Feature request; not implemented in this pass. |
| issue 1332 | Make AutoWeapon not switch to sword when using crystals | SKIPPED | Feature request; not implemented in this pass. |
| issue 1319 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 1317 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 1291 | Suggestion Kill Delay | SKIPPED | Feature request; not implemented in this pass. |
| issue 1273 | Suggestion HUD improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 1270 | Suggestion Stop momentum feature on flight disable | SKIPPED | Feature request; not implemented in this pass. |
| issue 1267 | Suggestion Add module "Better Hotbar" | SKIPPED | Feature request; not implemented in this pass. |
| issue 1266 | Suggestion Add Module "No Jump Cooldown" | SKIPPED | Feature request; not implemented in this pass. |
| issue 1264 | Suggestion Improved Boat Fly Options | SKIPPED | Feature request; not implemented in this pass. |
| issue 1254 | Suggestion Improve Combat Info example | SKIPPED | Feature request; not implemented in this pass. |
| issue 1208 | Suggestion Hitmarkers | SKIPPED | Feature request; not implemented in this pass. |
| issue 1201 | Bug Rendering issue with VoxelMap installed (1.17) | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 1198 | Suggestion Advanced Macros | SKIPPED | Feature request; not implemented in this pass. |
| issue 1197 | Suggestion Spam variables | SKIPPED | Feature request; not implemented in this pass. |
| issue 1189 | 1162 Re-write Auto Steal features Suggestion | SKIPPED | Feature request; not implemented in this pass. |
| issue 1167 | Suggestion Play sound in Notifier Visual Range | SKIPPED | Feature request; not implemented in this pass. |
| issue 1129 | Suggestion Setting for chat prefix color | SKIPPED | Feature request; not implemented in this pass. |
| issue 1122 | Suggestion TeleportReach | SKIPPED | Feature request; not implemented in this pass. |
| issue 1121 | (untitled) | SKIPPED | Feature request; not implemented in this pass. |
| issue 1119 | Suggestion Firework setting for Offhand module | SKIPPED | Feature request; not implemented in this pass. |
| issue 1091 | Suggestion Fast auto crafting for enhanced farming | SKIPPED | Feature request; not implemented in this pass. |
| issue 1086 | Bug Esc key is disabled in all circumstances while using xmodmap un... | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 1083 | Suggestion Make autoclicker function when MC is unfocused | SKIPPED | Feature request; not implemented in this pass. |
| issue 1038 | Suggestion Auto Crafter | SKIPPED | Feature request; not implemented in this pass. |
| issue 1022 | Suggestion Chat translator | SKIPPED | Feature request; not implemented in this pass. |
| issue 1006 | Suggestion mutiple swarm suggestions | SKIPPED | Feature request; not implemented in this pass. |
| issue 1005 | Suggestion CombatDodge | SKIPPED | Feature request; not implemented in this pass. |
| issue 995 | Bug Advanced Chat Mod and Better Chat break the chat | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 989 | Suggestion Add a feature like Bounding Box Outliner | SKIPPED | Feature request; not implemented in this pass. |
| issue 980 | Suggestion for .locate (second mechanic) | SKIPPED | Feature request; not implemented in this pass. |
| issue 978 | Suggestion Slime chunk ESP | SKIPPED | Insufficient information: suggestion has no description. |
| issue 955 | Suggestion AutoTrade ( with villagers and shopkeepers plugin ) | SKIPPED | Feature request; not implemented in this pass. |
| issue 938 | Suggestion Keybind for Item Highlight | SKIPPED | Feature request; not implemented in this pass. |
| issue 923 | Suggestion light overlay addition | SKIPPED | Feature request; not implemented in this pass. |
| issue 895 | Suggestion A place to share meteor addons | SKIPPED | Feature request; not implemented in this pass. |
| issue 874 | Suggestion city anchors and echests | SKIPPED | Feature request; not implemented in this pass. |
| issue 860 | Suggestion Fast tower scaffold for ncp | SKIPPED | Out of scope: targets NoCheatPlus. |
| issue 853 | Suggestion logout spots nametags | SKIPPED | Feature request; not implemented in this pass. |
| issue 847 | Bug Nametags scaling constantly changes depending of distance to na... | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 846 | Bug CrystalAura damage text shadow bug | SKIPPED | Third-party mod/client interaction (Sodium); needs reproduction with that mod installed. |
| issue 835 | Suggestion NoteBot presets | SKIPPED | Feature request; not implemented in this pass. |
| issue 805 | Suggestion Bring back the ability to change shulker tooltip colors | SKIPPED | Feature request; not implemented in this pass. |
| issue 797 | Suggestion Potion effects in nametags | SKIPPED | Feature request; not implemented in this pass. |
| issue 754 | Suggestion Add Durability shown as a number value | SKIPPED | Feature request; not implemented in this pass. |
| issue 748 | Suggestion Bindable ClickTP button | SKIPPED | Feature request; not implemented in this pass. |
| issue 747 | Suggestion Flight enhancements | SKIPPED | Feature request; not implemented in this pass. |
| issue 746 | Suggestion Logger module (blocks, entities, structures) | SKIPPED | Feature request; not implemented in this pass. |
| issue 711 | Suggestion Auto reply in BetterChat | SKIPPED | Feature request; not implemented in this pass. |
| issue 699 | Bug Search rendering when the chunk isn't within render distance | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
| issue 691 | Suggestion Show more advanced nametags for logout spots | SKIPPED | Feature request; not implemented in this pass. |
| issue 688 | Suggestion Custom toast notifications | SKIPPED | Feature request; not implemented in this pass. |
| issue 685 | Suggestion Entity text radar HUD element | SKIPPED | Feature request; not implemented in this pass. |
| issue 658 | Suggestion GUI grid snapping | SKIPPED | Feature request; not implemented in this pass. |
| issue 646 | Suggestion Teleporthit | SKIPPED | Feature request; not implemented in this pass. |
| issue 605 | Suggestion Crystal aura surround break and auto city compatability | SKIPPED | Feature request; not implemented in this pass. |
| issue 600 | Suggestion Potion aura | SKIPPED | Feature request; not implemented in this pass. |
| issue 586 | Suggestion Add Hud options like Inventory HUD+ | SKIPPED | Feature request; not implemented in this pass. |
| issue 544 | Suggestion Rounded edges in the HUD / ClickGUI | SKIPPED | Feature request; not implemented in this pass. |
| issue 521 | SUGGESTION Tracer width | SKIPPED | Feature request; not implemented in this pass. |
| issue 472 | Suggestion Rear View HUD | SKIPPED | Feature request; not implemented in this pass. |
| issue 467 | Suggestion Scripting | SKIPPED | Feature request; not implemented in this pass. |
| issue 464 | Suggestion Inventory Manager | SKIPPED | Feature request; not implemented in this pass. |
| issue 418 | Suggestion List setting command improvements | SKIPPED | Feature request; not implemented in this pass. |
| issue 408 | Suggestion Module sub-categories | SKIPPED | Feature request; not implemented in this pass. |
| issue 340 | Suggestion Add option to edit the normal minecraft HUD | SKIPPED | Feature request; not implemented in this pass. |
| issue 333 | Bug Custom font doesn't render non-english characters | SKIPPED | Not yet investigated: needs in-game reproduction on 26.3. |
