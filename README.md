# Cookie Login

A client-side Fabric mod for Minecraft 26.2 that logs you into an account at startup from a `cookies.txt` file in your game folder. You don't need to restart or switch accounts in the launcher.

It is a cut-down version of the cookie-login feature in [Account-Switcher-with-Cookies](https://github.com/naczo5/Account-Switcher-with-Cookies). It does one job: put a `cookies.txt` in the Minecraft folder and you are logged in when the game launches.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) (0.19.0 or newer) for Minecraft 26.2.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and `cookielogin-1.0.0.jar` in your `mods/` folder.
3. Put your `cookies.txt` in the game directory. This is the folder that holds `options.txt`, `saves/` and `mods/`.
4. Launch the game.

## How it works

1. When the client finishes starting, before the first frame, the mod looks for `cookies.txt` in the game directory. If the file isn't there, the mod does nothing.
2. It detects the file's format, then gets a Minecraft services token in one of two ways: it runs the Xbox Live SISU cookie flow, or it refreshes a Localts/MSA token. Then it fetches the account's profile.
3. It swaps the running client's session in place: user, session services, telemetry, social manager, chat-report context and profile keys.
4. If anything fails, the mod shows an error screen and the game carries on with your normal launcher account.

The login runs before the game loop starts, so it also works with Quick Play launches such as `--quickPlayMultiplayer`.

## Supported `cookies.txt` formats

The mod detects the format automatically. Use one of these (`cookies.txt.example` shows each):

| Format | What it looks like |
| --- | --- |
| Netscape cookie export | A tab-separated export that includes the `login.live.com` `__Host-MSAAUTHP` or `__Host-MSAAUTH` cookie |
| Cookie header string | One line of `name=value; name=value` pairs |
| Localts / MSA refresh token | One line starting with `M.C...`, optionally written as `username:M.C...` |

## Building

You need JDK 25, the same version Minecraft 26.2 uses.

```sh
./gradlew build        # Linux, macOS, Git Bash
gradlew.bat build      # Windows cmd or PowerShell
```

The jar is written to `build/libs/cookielogin-1.0.0.jar`.

### Targeting another Minecraft version

The versions are set in `gradle.properties`:

```properties
minecraft_version=26.2
fabric_version=0.152.2+26.2
loader_version=0.19.3
```

Change those values to build for another version. The session swap in `SessionApplier.java` and `mixin/MinecraftAccessor.java` is written against the internal fields of 26.2, so it may need changes for other versions.

## Security

Treat `cookies.txt` like a password. It holds live Microsoft/Xbox session data, and anyone who has the file can sign in to the account.

- Never commit it or share it. `.gitignore` already excludes `cookies.txt`.
- The game log records the name and UUID of the account the mod logs into, so check your logs before you share them.

## Credits and license

The cookie-auth and session-swap code is adapted from **In-Game Account Switcher** by The_Fireplace and VidTu, and from its cookie fork. This mod is released under **LGPL-3.0-or-later**; see [`LICENSE`](LICENSE).
