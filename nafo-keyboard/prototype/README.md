# NAFO Keyboard v0.1 (archived prototype)

[Current keyboard and download](../)

A small English QWERTY keyboard for Android 8 and up. Type **russia** at the start of a sentence and it stays lowercase. Want a capital R? Tap Shift first.

[Download the v0.1 test APK](https://github.com/radafuk/scrap/raw/refs/heads/main/nafo-keyboard/prototype/downloads/NAFO-0.1.apk) · [SHA-256 checksum](SHA256SUMS) · [Capitalization logic](src/Casing.java)

**Test build.** The 19 Java checks passed and the APK signature was verified. The keyboard has not been tested on an Android device or emulator. Keep your regular keyboard enabled and try sample text first.

## What happens as you type

In a field that requests sentence capitals, start a new sentence and type the following.

| Keys | Result |
| --- | --- |
| hello | Hello |
| russia! | russia! |
| russia's | russia's |
| russian | Russian |
| run | Run |
| Shift, then russia | Russia |

The keyboard asks the editor whether a sentence capital is due. It holds an initial lowercase `r` in the editor's composing text while the letters still match `russia`. If you type `u` and then `n`, the result becomes `Run`. If you finish `russia` and press space, it stays lowercase. A following letter, digit or underscore continues the word.

Shift applies to one key. Tap **123** for symbols, **ABC** for letters and **NAFO** to switch keyboards. There is no dictionary, predictive text or swipe typing.

## Install

1. Download the APK above or build it below. To check the download from the project directory on Linux, run `sha256sum -c SHA256SUMS`.
2. Open the APK on Android. If Android asks for permission to install from this source, you can revoke it again after installation.
3. Open **NAFO Keyboard**. Tap **Open keyboard settings** and enable it.
4. Return to the app, tap **Choose keyboard** and select **NAFO Keyboard**.
5. Open a notes app and try the examples above on separate lines.

## Access and privacy

An enabled keyboard handles what you type, including sensitive input when selected. Review [Keys.java](src/Keys.java) before trusting it. The [manifest](AndroidManifest.xml) requests no permissions. The system needs `BIND_INPUT_METHOD` to bind to the keyboard service. No root or accessibility service is needed.

The keyboard has no network code, analytics, clipboard access, typing log or saved dictionary. The exception tracks a prefix length from zero to six. It uses the editor's capitalization signal and composing span without fetching surrounding text. The receiving app still gets the text you enter.

## Build from source

On Linux, use JDK 21, Bash, zip, sha256sum, Android SDK Platform 35 and Build Tools 35.0.0. Set `ANDROID_HOME` to your SDK directory. No Gradle or third-party libraries are required.

```bash
git clone https://github.com/radafuk/scrap.git
cd scrap/nafo-keyboard
(
  read -rs -p 'Local keystore password (at least six characters) ' NAFO_PASS
  echo
  export NAFO_PASS
  ./build.sh
)
```

[build.sh](build.sh) runs the tests, builds and signs `NAFO.apk`, verifies its signature and prints its permissions and checksum. It creates or reuses `~/.nafo-test.p12`. Keep your key and password private and reuse them for your own updates. The downloadable APK uses a separate temporary test key. A local build will have a different signature and checksum.

To run just the capitalization checks with a JDK, from this directory run

```bash
(
  out=$(mktemp -d) || exit 1
  trap 'rm -rf "$out"' EXIT
  javac -d "$out" src/Casing.java tests/Test.java && java -cp "$out" org.fellas.nafokeys.Test
)
```

## Troubleshooting

- **No automatic capitals** — The keyboard only applies sentence capitalization in ordinary text and message fields that request it and allow suggestions. Password, email, URL and numeric fields use literal input.
- **Unexpected casing or repeated letters** — Some editors change text themselves or handle composition differently. Moving the cursor or hiding the keyboard during a partial match can leave the prefix lowercase. Try another editor and switch back to your usual keyboard if needed.
- **App won't update** — Switch keyboards and uninstall the previous build before installing one signed with a different key.

For a device test, also try backspace midway through `russ`, cursor movement, landscape mode and switching apps. Use dummy text for password fields. If reporting an issue, include the Android version, editor and a non-sensitive example.

## Uninstall

Tap **NAFO** and choose your previous keyboard. In Android settings, open **Apps → NAFO Keyboard → Uninstall**. The package name is `org.fellas.nafokeys`.

## License

WTFPL v2. See the repository-level [LICENSE](../LICENSE).
