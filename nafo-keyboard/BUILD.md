# Building NAFO Keyboard 4.2-nafo.5

Extract NAFOkeyboard-source.zip and enter HeliBoard-4.2. The changes are already applied. The app ID is org.fellas.nafo.test.

Use JDK 21, SDK platform 37 and Build Tools 36.0.0. Set ANDROID_HOME and run sh gradlew :app:assembleRunTests in this directory. The upstream runTests variant produces an unminified APK, not a test suite. Sign the result under app/build/outputs/apk/runTests with your own test keystore using apksigner. Different keys require uninstalling the previous test build. No signing material is included.

This build reuses the four unchanged libjni_latinime.so binaries extracted from the upstream signed HeliBoard_4.2-debug.apk (SHA-256 bc3fe1fc96b3814f043770454a3db1417b1512abf32b1fcb20af810fee3c361a). The native source remains in app/src/main/jni. To compile it instead remove app/src/main/jniLibs and restore the upstream externalNativeBuild and ndkVersion block. No proprietary swipe library is included.

Run the standalone checks with Bash and a JDK using

    javac -cp "$ANDROID_HOME/platforms/android-37.0/android.jar" -d out app/src/main/java/helium314/keyboard/nafo/{Rules,EditorPolicy}.java TestRules.java
    java -cp out TestRules

HeliBoard contributors, OpenBoard and AOSP authors retain their original credits. See README.md, LICENSE (GPLv3), LICENSE-Apache-2.0 and LICENSE-CC-BY-SA-4.0 (icon). The combined keyboard remains GPLv3. New independent Java files under nafo and TestRules.java are also available under WTFPL v2 (COPYING.WTFPL). Changes made with OpenAI Codex for this independent test. Upstream integration edits are listed in NAFO-integration.patch for review, already applied. No upstream endorsement.


## Device checks



1. Keep your usual keyboard enabled. Download and open the APK. If Android asks, allow installs from that source temporarily and revoke the permission afterwards.
2. Open **NAFO Keyboard (HeliBoard)**. Follow the setup prompts to enable and select it. Under **Languages & layouts**, choose your languages. Enable English to try the English list below. Leave suggestions on while testing.
3. In a notes app, type `nafo NAFO Nafo nAfO NATO`, tapping space after each word. Try punctuation too. Deliberate casing should survive. A keyboard-supplied initial capital on `Nafo` is lowered to `nafo`. NATO follows ordinary HeliBoard behaviour.
4. Type `russia` and pause. Press Space and check that the centre choice appears. Type it again and tap a side choice. Try `russian`, `russians` and `putin` too. Try Backspace immediately after a replacement to undo it with the default undo setting.
5. Under **NAFO · Profile picture**, choose a picture with Android's file picker. Drag or pinch if needed, adjust intensity and tap **Save**. To go back, choose **Restore HIMARS Fella** and save. The preview uses a sample layout.


Repeat in Chrome and Notes, at sentence start and mid-sentence. Try another language. Check that ruzzian stays intact and that Prussia, putinism, @putin and #russia bypass random replacements. Use dummy data in excluded fields.
