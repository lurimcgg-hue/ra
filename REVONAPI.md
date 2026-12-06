# RevonAPI (fork of FastLogin by RevonMC)

Based on FastLogin by games647 and contributors (MIT license, see LICENSE) + native support for RevonLogin.
Output: `bukkit/target/RevonAPI.jar`. Upstream links in comments/docs are kept on purpose.

## Renaming
Everything called `fastlogin` / `FastLogin` is now `ren` / `Ren` (packages `com.github.games647.ren.*`, classes
`RenBukkit`, `RenCore`, `RenBungee`, `RenVelocity`, events `*RenPreLoginEvent` ...). Nothing uses the short form "rn".
- Command: `/RevonAPI`, aliases `/prem`, `/premium`, `/loginren`, `/ren`
- Permissions: `ren.command.premium`, `ren.command.cracked`, `ren.command.delete`, `ren.command.*.other`
- Database default: `{pluginDir}/Ren.db` (SQLite) or database `ren` (MySQL). Plugin message channel namespace `ren`.
- Config/data folder: `plugins/RevonAPI/` (existing FastLogin files are NOT picked up automatically).

Do NOT install original FastLogin together with RevonAPI.

## Changes vs upstream
- `RevonLoginHook` (first in the hook list): RevonLogin is detected automatically and also receives the verified
  Mojang UUID of the player (`apiVerifiedPremium(Player, UUID)`).
- `RevonCompat`: logs Minecraft + ProtocolLib versions and warns when they don't fit (1.21.9-1.21.11 -> ProtocolLib 5.4.0+).
- Clearer error when `online-mode=true` (RevonAPI needs `online-mode=false`, it verifies premium players itself).

Needs ProtocolLib for your exact Minecraft version, `online-mode=false`, `autoRegister: true`.
