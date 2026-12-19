# Popcorn Client

A Fabric client-side Minecraft mod for **Minecraft 1.21.11** (Java 21).

- Mod ID: `popcornclient12`
- Java package: `popcornclient12`
- ClickGUI: **Right Shift**
- Module keybinds: right-click a module in the ClickGUI, then press a key. Delete/Backspace clears it.
- Settings: right-click a module; left-click boolean values to toggle and click number values to increase (Shift+click to decrease).
- Configuration: `config/popcornclient12.json`

## Included modules (21)

| Category | Module | Current behavior |
|---|---|---|
| Combat | AimAssist | Smoothly adjusts view toward a nearby eligible living target while attack is held. |
| Combat | AutoClicker | Repeats crosshair attacks at a configurable CPS, respecting vanilla attack cooldown. |
| Combat | Triggerbot | Attacks eligible entities under the crosshair with configurable tick delay. |
| Combat | BlockHit | Uses an offhand shield in a short rhythm while attacking. |
| Combat | HitFlick | Briefly flicks view toward the crosshair target and restores the prior view on the next client tick. |
| Combat | HitSelect | Selects and attacks the nearest eligible target within a configurable view cone while attack is held. |
| Combat | RightClicker | Repeats vanilla item use while use is held; can include offhand use. |
| Combat | SilentAura | Attacks the nearest eligible entity without changing visible camera rotation; it is not packet-silent. |
| Combat | JumpReset | Attempts a grounded jump when a new damage event is detected. |
| Combat | WTap | Detects the local attack cooldown reset against a crosshair target and briefly releases sprint. |
| Movement | Sprint | Automatically sprints while the configured movement conditions are met. |
| Movement | AutoJump | Jumps at a configurable interval while moving on the ground. |
| Movement | AutoWalk | Holds the forward movement key while enabled. |
| Player | AutoTool | Selects the best hotbar mining tool for the targeted block; optional previous-slot restore. |
| Player | AutoRespawn | Requests respawn when the death screen is shown. |
| Player | FastUse | Repeats main-hand vanilla item use at a configurable tick interval. |
| Render | Fullbright | Raises client gamma while enabled and restores the previous gamma when disabled. |
| Misc | AntiAFK | Periodically turns the camera, optionally only while movement/action keys are idle. |
| RageCheat | CrystalAura | Basic nearby end-crystal breaking and obsidian/bedrock placement. |
| RageCheat | Surround | Attempts to place obsidian around the player's feet. |
| RageCheat | HoleFill | Attempts to fill enclosed one-block floor holes with hotbar obsidian. |

## Build

Requires JDK 21 and Gradle. From this directory run:

```bash
gradle build
```

The output JAR is written to `build/libs/`.

## Important behavior and limitations

- These are client-side helpers. Server rules, latency, reach validation, inventory state, and anti-cheat can prevent or reject actions.
- Combat automation is intentionally constrained to vanilla client interaction calls; SilentAura does not spoof packets or guarantee server-side hit registration.
- CrystalAura, Surround, and HoleFill are basic placement routines, not a full competitive Crystal PvP suite. They do not include damage simulation, target prioritization, inventory refill, or advanced rotation/packet scheduling.
- HitFlick is a one-tick camera flick and may be too brief to affect a server-registered attack depending on tick ordering.
- No full Gradle build or in-game test has been run in this workspace. Verify with `gradle build` and test in a disposable world/server before relying on automated actions.

## Build on Windows

1. Install a **64-bit JDK 21** (not just a JRE).
2. Install Gradle 8.14 or newer and make sure `java` and `gradle` work in a new PowerShell window.
3. Extract this project folder somewhere writable.
4. Double-click `build.bat`, or open PowerShell in this folder and run ` .\build.ps1 `.
5. If the build succeeds, open `build\libs\` and use the main `popcornclient12-0.1.0.jar` (not the `-sources.jar`).

## Install into Minecraft

1. Install the Fabric Loader profile for **Minecraft 1.21.11**.
2. Launch that Fabric profile once, then close Minecraft.
3. Press `Win+R`, enter `%appdata%\.minecraft\mods`, and press Enter. Create the `mods` folder if it does not exist.
4. Copy the main Popcorn Client JAR into `mods`.
5. Install a Fabric API release explicitly marked for Minecraft 1.21.11 into the same `mods` folder.
6. Start the Minecraft **Fabric 1.21.11** profile. Press **Right Shift** in-game to open the ClickGUI.

If Minecraft crashes, inspect `.minecraft\logs\latest.log` and `.minecraft\crash-reports\`. Remove the Popcorn JAR to confirm whether the crash is caused by this mod, then share the full crash report for diagnosis.

## Server and anti-cheat compatibility

There is no universal anti-cheat compatibility guarantee. Server plugins and server-side validation control what actions are accepted; client-side code cannot make an action legitimate or guarantee that it will evade detection. This project does not include packet spoofing, anti-cheat bypass, or stealth/evasion logic. Automated combat and block-placement modules may be disallowed by server rules and can be rejected or result in server moderation. Use them only in single-player, private test environments, or servers where the owner explicitly permits them.

## Release verification status

The project has not been compiled or launched in this build environment. A successful `gradle clean build` on a machine with JDK 21 and network access is still required before treating the JAR as release-ready. Then test each module in a disposable single-player world and inspect the log for errors. Build success alone does not prove every module behaves correctly in-game.
