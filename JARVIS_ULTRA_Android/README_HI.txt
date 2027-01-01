JARVIS ULTRA - Android starter project

Is ZIP mein Android Studio project ka source code hai. Yeh compiled APK nahi hai.

Features in this starter:
- Native Android screen with animated blue orb / hologram-inspired rings
- Speech input through Android speech recognition (Hindi locale preference)
- Text-to-speech replies (Hindi/English locale selection; voice depends on installed device voices)
- Basic commands: time, date, open YouTube, open Google, greetings

Not included yet:
- Connected generative AI brain / API
- Always-on "Hey JARVIS" wake word
- Background listening while screen is off
- Full control of phone settings/apps (Android security restrictions apply)

Build:
1. Open this project folder in Android Studio.
2. Let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the generated APK on your Android phone.

Phone-only note:
This source project can be stored on your S25 Ultra, but compiling a native APK is not automatic. It needs an Android build environment or a cloud build workflow. Do not install APKs from unknown sites.

Cloud build workflow:
- A GitHub Actions workflow is included at .github/workflows/android.yml.
- Upload the extracted project contents (including the hidden .github folder) to a GitHub repository on the main branch.
- Open the repository's Actions tab, choose "Build JARVIS APK", and run it if it did not start automatically.
- When the run finishes, open the run and download the "JARVIS-ULTRA-debug-apk" artifact. Extract it to get app-debug.apk.
