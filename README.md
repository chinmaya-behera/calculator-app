# Omnical App - The Everything Calculator

An all-in-one Android calculator engineered with clean, subtle tones, modern typography, and a comprehensive mathematical and utility calculation engine built with **Kotlin** and **Jetpack Compose**.

---

## ✨ Features

- **Advanced Scientific Calculator**
  - High-precision mathematical parser supporting operator precedence, unary negatives, smart parentheses matching, and percentage evaluation.
  - Complete trigonometric suite: `sin`, `cos`, `tan`, `sin⁻¹`, `cos⁻¹`, `tan⁻¹`, `sinh`, `cosh`, `tanh`.
  - Logarithmic & exponential functions: `ln`, `log₁₀`, `log₂`, `10ˣ`, `eˣ`, `2ˣ`.
  - Powers, roots, factorials, permutations & combinations, constants ($\pi$, $e$, $\phi$).
  - One-tap switch between **Degrees (DEG)** and **Radians (RAD)**.
  - Full memory registers: `MC`, `MR`, `M+`, and active memory indicator.
  - Calculation history drawer with copy-to-clipboard and expression reuse.

- **Real-Time Currency Converter**
  - 38 major world currencies (USD, EUR, GBP, JPY, CAD, AUD, INR, CHF, CNY, etc.).
  - Instant offline conversion backed by embedded reference rates + background live exchange rate synchronization.
  - Interactive currency picker with instant search by country or ISO code.
  - Quick multi-currency overview displaying live conversions across 5 top world currencies simultaneously.

- **Unit Converter (11 Categories)**
  - Length, Mass/Weight, Temperature, Area, Volume, Speed, Time, Digital Storage, Pressure, Energy, and Power.
  - Dual-unit conversion card layout with quick swap and formula breakdown.

- **Financial Calculators**
  - **Loan & EMI / Mortgage**: Monthly payment, total interest, total cost, and a visual principal vs. interest breakdown.
  - **Tip & Bill Split**: Custom/preset tip chips, party split (1–50 guests), round-up toggle, and per-person summary.
  - **Discount & Sales Tax**: Calculate savings, taxes, and final discounted prices.
  - **Compound Interest & Investment**: Projects future value, interest gains, and periodic deposits.

- **Date & Age Calculators**
  - **Age Calculator**: Exact age in years, months, days, total days lived, and countdown to next birthday.
  - **Date Difference**: Interval between any two dates in days, weeks, and months.
  - **Date Arithmetic**: Target date estimation by adding or subtracting custom days.

- **Health Calculators**
  - **BMI (Body Mass Index)**: Metric and Imperial systems, WHO category indicators, visual spectrum gauge, and ideal weight range for height.
  - **BMR & Daily Calories**: Mifflin-St Jeor metabolic rate and daily caloric expenditure tailored to activity level.

- **Programmer Calculator**
  - Simultaneous real-time conversion across **HEX**, **DEC**, **OCT**, and **BIN**.
  - Word size configuration: `QWORD` (64-bit), `DWORD` (32-bit), `WORD` (16-bit), and `BYTE` (8-bit).
  - Bitwise operations: `AND`, `OR`, `XOR`, `NOT`, `LSH` (<<), `RSH` (>>).

---

## 📱 Getting the App

### Download APK
The root `OmniCalc.apk` is a **legacy October build** and does not contain the latest source changes. Do not use it to verify current features.

For a fresh build, open the repository's **Actions → Android baseline**, select a successful run for the desired commit, and download its `OmniCalc-debug-<commit>` artifact. Extract `app-debug.apk`. The workflow compiles Kotlin, runs unit/Robolectric tests, and builds the APK before uploading it. These are debug builds, not Play Store releases.

### Installation
1. Transfer the freshly built `app-debug.apk` to your Android device (phone or tablet).
2. Tap the file to install (allow *"Install unknown apps"* if prompted).
3. Open **Omnical App** from your app drawer.

---

## 💻 Running on Emulators and Other Systems

### Android Debug Bridge (ADB)
```bash
adb install OmniCalc.apk
```

### Windows (PC)
- **Windows Subsystem for Android (WSA):** Run `adb install OmniCalc.apk` to install natively.
- **Android Emulator / BlueStacks / LDPlayer:** Drag and drop `OmniCalc.apk` into the emulator window.

### macOS (Mac)
- Drag and drop `OmniCalc.apk` into any virtual device in the **Android Studio Device Manager**.

### Linux
- **Waydroid:**
  ```bash
  waydroid app install OmniCalc.apk
  ```
- Or run using an Android Studio emulator instance.

---

## 🏗️ Tech Stack & Architecture

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Architecture:** MVVM (Model-View-ViewModel) with Kotlin Coroutines & StateFlow
- **Networking:** OkHttp (Live Currency Exchange Rate Sync)
- **Theming:** Custom subtle slate, titanium, and champagne gold dark/light color system
- **Haptics:** Tactile touch feedback via Compose `LocalHapticFeedback`
- **Testing:** Local JVM unit tests & Robolectric test suite

---

## 🛠️ Building from Source

To build the APK from source using Gradle:

```bash
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

The compiled APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

On Windows use `gradlew.bat` instead of `./gradlew`. Install JDK 17 and Android SDK platform 36.1/build tools 36.0.0, then set `ANDROID_HOME` or a local `sdk.dir` in `local.properties`. The complete Gradle 9.3.1 wrapper is tracked and its distribution checksum is pinned.

The AI Studio signing configuration expects an ignored `debug.keystore` at the repository root. For local debug builds generate it once:

```text
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

CI generates its own debug key. Existing installations signed with a different debug key must be uninstalled before installing its APK. Release signing still requires the existing private upload-key environment variables.
