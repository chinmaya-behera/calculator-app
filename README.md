# OmniCalc - The Everything Calculator

OmniCalc is an all-in-one Android calculator designed with subtle, modern tones and a comprehensive calculation engine:
- **Standard & Advanced Scientific**: Full trigonometric, inverse, hyperbolic, logarithmic, powers/roots, factorials, permutations/combinations, golden ratio $\phi$, $\pi$, $e$, memory registers (`MC`, `MR`, `M+`), and angle units (`DEG`/`RAD`).
- **Live Currency Converter**: 38 world currencies with offline base rates + automatic live background rate sync, multi-currency quick comparison, and currency search.
- **Unit Converter**: 11 categories (Length, Mass/Weight, Temperature, Area, Volume, Speed, Time, Digital Storage, Pressure, Energy, Power).
- **Financial Calculators**: Loan & EMI / Mortgage with visual principal vs. interest breakdown, Tip & Bill Splitter with per-person calculations and round-up, Discount & Sales Tax, and Compound Interest / Investment Growth.
- **Date & Age Calculators**: Exact age in years/months/days, countdown to next birthday, date intervals, and date addition/subtraction.
- **Health Calculators**: Body Mass Index (BMI) with WHO visual category gauge and ideal weight range, plus Basal Metabolic Rate (BMR) with daily calorie requirements.
- **Programmer Calculator**: Simultaneous real-time display of `HEX`, `DEC`, `OCT`, and `BIN`, word sizes (`QWORD`, `DWORD`, `WORD`, `BYTE`), and bitwise operators (`AND`, `OR`, `XOR`, `NOT`, `LSH`, `RSH`).

---

## 📲 Download the APK

The pre-built, ready-to-install Android APK is available directly in this repository:

- **File name:** `OmniCalc.apk` (located at the root of the repository)
- **Direct path:** `./OmniCalc.apk` (and `app/build/outputs/apk/debug/app-debug.apk`)

### How to download from AI Studio:
1. In the file explorer sidebar on the left, locate **`OmniCalc.apk`**.
2. Right-click on **`OmniCalc.apk`** and choose **Download**.
3. Alternatively, you can use the AI Studio top navigation menu **Settings / Export** → **Generate APK / AAB** or **Download ZIP**.

---

## 🚀 How to Run on Any System

### 1. Android Phones & Tablets
1. Download **`OmniCalc.apk`** onto your Android device (via USB, email, Google Drive, or browser download).
2. Tap on the `.apk` file to install.
3. If prompted, grant permission to *"Install apps from unknown sources"* for your file manager or browser.
4. Launch **OmniCalc** from your app drawer!

### 2. Via ADB (Android Debug Bridge)
If your device or emulator is connected to your computer via USB:
```bash
adb install OmniCalc.apk
```

### 3. Windows (PC)
You can run `OmniCalc.apk` on Windows using any of the following:
- **Windows Subsystem for Android (WSA):** Run `adb install OmniCalc.apk` to install it natively into your Windows Start menu.
- **Android Studio Emulator:** Open Android Studio Device Manager, start any virtual device, and drag-and-drop `OmniCalc.apk` directly onto the emulator screen.
- **Third-Party Android Emulators:** BlueStacks, LDPlayer, or NoxPlayer — drag and drop `OmniCalc.apk` into the emulator window.

### 4. macOS (Mac)
- **Android Studio Emulator:** Launch an emulator (ARM64 or x86_64) from Android Studio, then drag-and-drop `OmniCalc.apk` onto the running emulator screen.
- **Apple Silicon (M1/M2/M3/M4):** Test and run on Android Virtual Devices with high performance hardware acceleration.

### 5. Linux
- **Waydroid / Anbox:** Install natively on Linux distributions using Waydroid:
  ```bash
  waydroid app install OmniCalc.apk
  ```
- **Android Studio for Linux:** Drag and drop `OmniCalc.apk` onto an active Android emulator.

---

## 🛠️ Building from Source

To compile a fresh APK from source:
```bash
gradle assembleDebug
```
The output APK will be placed at:
```
app/build/outputs/apk/debug/app-debug.apk
```
