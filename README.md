# Pass the Remote

![Pass the Remote](docs/banner.png)

Game night on one TV with one remote. Seven turn-based party games for 2 to 10 players, played with only the arrow keys, OK and Back. It works fully offline.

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

The two-player games use **winner stays on** with 3 or more players: two people face off, the winner stays, and the next challenger steps up. Head-to-head mode is also available.

## Install on Google TV

1. On the TV, open **Settings › System › About** and press OK on **Android TV OS build** 7 times to turn on Developer options.
2. Install **Downloader** (by AFTVnews) from the Play Store. In **Settings › Apps › Security & restrictions › Unknown sources**, allow Downloader.
3. In Downloader, enter this repository's releases URL and download `pass-the-remote.apk`. You can also copy it over on a USB stick, or use `adb install pass-the-remote.apk`.
4. Choose **Install**, then open **Pass the Remote** from your apps.

## Controls

| Remote | Keyboard | Action |
|---|---|---|
| ◀ ▲ ▼ ▶ | Arrow keys | Move |
| OK | Enter / Space | Select |
| Back | Esc / Backspace | Go back, pause or leave a game |

## Building

The web app is a single file, `web/page.html`. `build.sh` embeds the fonts to make `dist/pass-the-remote.html`, then wraps it in a small Android WebView app with a TV launcher banner and signs it with APK Signature Scheme v2.

```bash
AAPT2=/path/to/aapt2 FRAMEWORK=/path/to/android-framework.jar SMALI_CP="/path/to/smali-libs/*" \
KEY_DIR=/path/to/keys VERSION_CODE=2 VERSION_NAME=1.1 ./build.sh
```

`aapt2` and `android-framework.jar` come from `org.apktool:apktool-lib` (under `prebuilt/`), and smali from `org.smali:smali:2.5.2`, both on Maven Central. Keep using the same signing key, because Android installs an update over an existing install only when both are signed with the same key. The key is not in this repository.

## License

Game code: MIT. Fonts (Bricolage Grotesque, Atkinson Hyperlegible): SIL Open Font License.
