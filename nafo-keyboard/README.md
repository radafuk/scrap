# NAFO Keyboard 🇺🇦

[**Download NAFOkeyboard.apk**](https://github.com/radafuk/scrap/raw/refs/heads/main/nafo-keyboard/downloads/NAFOkeyboard.apk) · [Full source ZIP](downloads/NAFOkeyboard-source.zip) · [SHA-256](SHA256SUMS) · [Build and test](BUILD.md)

An independent Android keyboard for NAFO Fellas, based on [HeliBoard 4.2](https://github.com/HeliBorg/HeliBoard/tree/v4.2). Type `russia` and press space. You might get `ruzzia`, `moskalia` or simply `russia`, even at the start of a sentence. Put your own Fella across the letter keys.

**Community test build 4.2-nafo.5** · Android 5.0+ (API 21). Earlier builds have been tried on a Samsung phone. This build adds NAFO choices to the suggestion strip. The strip changes still need phone testing.

## Install and try it

1. Keep your usual keyboard enabled. Download and open the APK. If Android asks, allow installs from that source temporarily and revoke the permission afterwards.
2. Open **NAFO Keyboard (HeliBoard)**. Follow the setup prompts to enable and select it. Under **Languages & layouts**, choose your languages. Enable English to try the English list below. Leave suggestions on while testing.
3. In a notes app, type `nafo NAFO Nafo nAfO NATO`, tapping space after each word. Try punctuation too. Deliberate casing should survive. A keyboard-supplied initial capital on `Nafo` is lowered to `nafo`. NATO follows ordinary HeliBoard behaviour.
4. Type `russia` and pause. Press Space and check that the centre choice appears. Type it again and tap a side choice. Try `russian`, `russians` and `putin` too. Try Backspace immediately after a replacement to undo it with the default undo setting.
5. Under **NAFO · Profile picture**, choose a picture with Android's file picker. Drag or pinch if needed, adjust intensity and tap **Save**. To go back, choose **Restore HIMARS Fella** and save. The preview uses a sample layout.

To remove it, switch back using Android's keyboard picker and uninstall **NAFO Keyboard (HeliBoard)**. The original [v0.1 prototype](prototype/) is a separate app.

## How replacements work

While typing a matching word, look above the keys. **Space accepts the centre suggestion.** Tap another suggestion to choose it instead. For `nafo` the choices include `NAFO`, `nafo` and `Nafo`. The middle choice preserves your deliberate casing. Other words use HeliBoard’s regular suggestions.

One match gives one result. Multiple alternatives are picked at random, avoiding the previous choice for that word. Type a deliberate initial capital with Shift to bypass the random replacements. Explicit spellings such as `ruzzian` and `ruSSia` are protected from ordinary autocorrection. You can still select a suggestion yourself.

| English input | Pool |
| --- | --- |
| russia | russia, ruzzia, ruZZia, ruSSia, ᵣussia, Orcistan, moskalia |
| putin | putin, putler, kremlin dwarf, 💩tin, ₚutin |
| trump | trump |
| russian | ruzzian, ruZZian, ruSSian, ᵣussian |
| russians | ruzzians, ruZZians, ruSSians, ᵣussians |
| kremlin | kremlin, ₖremlin |
| muscovy | muscovy, ₘuscovy |

Additional lowercase-only examples for their corresponding locales are russland, oroszország, rosja, росія, russie and rusia. Rules follow the active locale and secondary dictionaries. Other layouts keep upstream behaviour. Upstream dictionary availability varies.

Rules run on newly composed words in ordinary text, web text and short or long message fields when a space, newline or one of . , ! ? … reaches the separator handler. They depend on HeliBoard composing the word. Random replacements skip manual capitals, resumed edits, no-learning and no-suggestions fields. Selecting a suggestion manually, pasting and using an editor action can bypass this path. The code checks the prior character to avoid common handle prefixes. It cannot predict that a plain word will later become a domain in an ordinary chat. No separate custom list editor.


## Privacy and permissions

A selected keyboard can see what you type. Try sample text first. This APK has no Internet permission. A custom picture is stored in private app storage. HeliBoard can learn words locally. The manifest includes user dictionary access, vibration, startup handling and optional contacts access for suggestions. You can decline contacts. The NAFO features require no contacts, root or accessibility access.

## Help improve the word list

[Open an issue here](https://github.com/radafuk/scrap/issues/new) with the language, exact input, desired replacements and a short example. For a bug, include Android version, app, active languages and what actually happened. Please omit private text. Send feedback on this fork here so it reaches the right people.

## Thanks and credits

- To Ukraine and the people defending it, and to the **NAFO** community for supporting Ukraine and contributing ideas, spellings and phone tests.
- **TwaffoCeo ([@MattPPea](https://x.com/MattPPea))** for [the original keyboard request](https://x.com/MattPPea/status/2133199304126771486) and the request for a ruzzia option. Thanks to everyone who replied with suggestions.
- **Ukraine's Ministry of Defence ([@DefenceU](https://x.com/DefenceU/status/1563851548643426304))** for sharing the default HIMARS Fella on 28 August 2022. The individual artist and redistribution terms are unconfirmed. The software licences do not cover this picture. Please contact [radafuk](https://github.com/radafuk/scrap/issues/new) for attribution corrections or removal.
- [HeliBoard contributors](https://github.com/HeliBorg/HeliBoard/graphs/contributors) for the keyboard, layouts, dictionaries, settings and input engine. Thanks also to OpenBoard, AOSP LatinIME, LineageOS, Simple Keyboard, Indic Keyboard, FlorisBoard and the translators and dictionary maintainers. [Upstream credits](https://github.com/HeliBorg/HeliBoard/tree/v4.2#credits) include icon designer Fabian OvrWrt and contributor The Eclectic Dyslexic.
- **radafuk** for the adaptation and phone testing, with development assistance from OpenAI Codex. This is an independent community project. No official endorsement is implied.

## Licensing

The combined keyboard is distributed under [GPLv3](LICENSE). The source ZIP includes upstream notices, Apache 2.0 terms for AOSP code and CC BY-SA 4.0 terms for the icon. The independent Java additions in [nafo](nafo/) and [TestRules.java](TestRules.java) are also available under [WTFPL v2](COPYING.WTFPL). See the [integration patch](NAFO-integration.patch) for the changes to upstream files.
