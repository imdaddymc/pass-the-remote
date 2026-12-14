# Pass the Remote

![Pass the Remote](docs/banner.png)

Game night on one TV with one remote. Twelve turn-based party games for 2 to 10 players, played with only the arrow keys, OK and Back. It works fully offline.

![Home screen](docs/home.png)

**[Download the latest release](../../releases/latest)** (direct links: [APK](downloads/pass-the-remote.apk?raw=1), [HTML](downloads/pass-the-remote.html?raw=1))
- `pass-the-remote.apk` for Google TV / Android TV
- `pass-the-remote.html` for any browser: a TV-connected laptop, a smart TV browser, or a cast tab

## The games

| Game | Players | What it is |
|---|---|---|
| Quiz Clash | 2–10 | Turn-based trivia with a speed bonus |
| Word Sprint | 2–10 teams | Describe or act out words against the clock |
| Pair Up | 2–10 | Memory card matching |
| Word Rescue | 2–10 | Guess letters before the balloons pop |
| Stack Four | 2–10 | Four in a row, winner stays on |
| Three Up | 2–10 | Three in a row, winner stays on |
| Box Grab | 2–10 | Dots and boxes |
| Tide Traders | 2–10 | Gather, trade and build on a hex island; first to 8 points wins |
| Sprinkle Dash | 2–10 | Candy-trail race: draw color cards, hop to Cupcake Summit; no reading needed |
| Snakes & Ladders | 2–10 | Roll, climb ladders, slide down snakes, first to 100 |
| Ludo | 2–10 | Race four pieces home; color teams for 5+ players |
| Tambola | 2–10 | Number calling with 3×9 tickets: Early Five, three lines, Full House |

The two-player games use **winner stays on** with 3 or more players: two people face off, the winner stays, and the next challenger steps up. Head-to-head mode is also available.

## Install on Google TV

1. On the TV, open **Settings › System › About** and press OK on **Android TV OS build** 7 times to turn on Developer options.
2. Install **Downloader** (by AFTVnews) from the Play Store. In **Settings › Apps › Security & restrictions › Unknown sources**, allow Downloader.
3. In Downloader, enter this repository's releases URL and download `pass-the-remote.apk`. You can also copy it over on a USB stick, or use `adb install pass-the-remote.apk`.
4. Choose **Install**, then open **Pass the Remote** from your apps.

## Updates

The app checks GitHub for a new release once a day when the TV is online, and asks at start whether to install it. The **Updates** screen on the home page shows the installed and newest versions, has a **Check now** button, and lets you turn the daily check off. Without internet, everything else works as usual.

On Google TV the update downloads and installs inside the app. The first time, Android asks you to allow Pass the Remote to install apps; turn that on and continue. Versions before 1.2 don't have the updater, so install 1.2 by hand once.

## Controls

| Remote | Keyboard | Action |
|---|---|---|
| ◀ ▲ ▼ ▶ | Arrow keys | Move |
| OK | Enter / Space | Select |
| Back | Esc / Backspace | Go back, pause or leave a game |

## Building

The web app is a single file, `web/page.html`. `build.sh` embeds the fonts to make `dist/pass-the-remote.html`, then wraps it in a small Android WebView app with a TV launcher banner and signs it with APK Signature Scheme v2.

```bash
AAPT2=/path/to/aapt2 FRAMEWORK=/path/to/android-framework.jar DX_JAR=/path/to/dalvik-dx.jar \
KEY_DIR=/path/to/keys ./build.sh   # version comes from VERSION
```

`aapt2` and `android-framework.jar` come from `org.apktool:apktool-lib` (under `prebuilt/`) and dx from `com.jakewharton.android.repackaged:dalvik-dx`, both on Maven Central. The Java wrapper (`android/java`) compiles against small API stand-ins in `android/stubs`.

To publish a release, copy `dist/*` into `downloads/`, bump `VERSION` and push to `main`. The Release workflow publishes it, and installed apps pick it up within a day. Keep using the same signing key, because Android installs an update over an existing install only when both are signed with the same key. The key is not in this repository.

## License

Game code: MIT. Fonts (Bricolage Grotesque, Atkinson Hyperlegible): SIL Open Font License.
