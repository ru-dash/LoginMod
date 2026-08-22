# Cookie Login (Fabric, Minecraft 26.2)

Automatically logs Minecraft into an account on startup using a `cookies.txt`
placed in your game folder — no restart, no launcher account switching.

This is essentially the cookie-login feature of
[Account-Switcher-with-Cookies](https://github.com/naczo5/Account-Switcher-with-Cookies),
reduced to a single job: **drop a `cookies.txt` in the Minecraft folder → get logged in on launch.**

## How it works
1. On the first title screen after launch, the mod looks for `cookies.txt` in the
   game directory (the folder with `options.txt`, `saves/`, `mods/`).
2. It parses the file (auto-detecting the format), runs the Xbox Live **SISU** cookie
   flow (or refreshes a Localts/MSA token) to obtain a Minecraft services token, and
   fetches the profile.
3. It swaps the running client's session in place (user, session services, telemetry,
   social manager, chat-report context, profile keys) — the same technique the reference
   mod uses to switch accounts without restarting.
4. If anything fails, an error screen is shown and Minecraft continues with your normal
   launcher account.

## Supported `cookies.txt` formats
Auto-detected — use any one (see `cookies.txt.example`):
- **Netscape cookie export** containing the `login.live.com` `__Host-MSAAUTHP` / `__Host-MSAAUTH` cookie.
- **Cookie header string** — semicolon-separated `name=value; name=value` on one line.
- **Localts / MSA refresh token** — a single line starting with `M.C...` (optionally `username:M.C...`).

## Building
Requires JDK 25 (already what MC 26.2 uses).

```
./gradlew build        # Linux/macOS/Git Bash
gradlew.bat build      # Windows cmd/PowerShell
```

The built mod jar lands in `build/libs/cookielogin-1.0.0.jar`. Put it (and Fabric API)
in your `mods/` folder.

## Version targeting
Pinned in `gradle.properties`:
- `minecraft_version=26.2`
- `fabric_version=0.152.2+26.2`
- `loader_version=0.19.3`

To target a different Minecraft version, adjust those values. Note the in-place session
swap in `SessionApplier.java` and `mixin/MinecraftAccessor.java` is written against the
26.2 internal field set and may need adjustment for other versions.

## Security note
`cookies.txt` contains live Microsoft/Xbox session material. Anyone with the file can log
into the account. Keep it private; don't commit it or share it.

## Credits & license
Cookie-auth and session-swap logic adapted from **In-Game Account Switcher** by
The_Fireplace and VidTu, and its cookie fork. Distributed under **LGPL-3.0-or-later**
(see `LICENSE`).
