<div align="center">

# 📋 Attendance Card

**Digital Attendance Card, Monthly Salary Sheet, Google Cloud Sync & Google Drive Auto Backup**  
*A fast, multi-user Android attendance ledger & salary management app built with Kotlin & Jetpack Compose.*

<br />

<!-- Status & Metadata Badges -->
![Build Status](https://img.shields.io/badge/Build-Successful-22c55e?style=for-the-badge&logo=checkmarx&logoColor=white)
![Language](https://img.shields.io/badge/App%20Language-English-0284c7?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Version](https://img.shields.io/badge/Version-1.0-1e3a8a?style=for-the-badge)
![Date](https://img.shields.io/badge/Updated-23%20Dec%202026-f59e0b?style=for-the-badge&logo=calendar&logoColor=white)
![Built With](https://img.shields.io/badge/Built%20with-Google%20AI%20Studio-4285F4?style=for-the-badge&logo=google&logoColor=white)

<br />

<!-- Tech Stack Badges -->
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)
![Google Drive](https://img.shields.io/badge/Google%20Drive-Auto%20Backup-34A853?style=flat-square&logo=googledrive&logoColor=white)
![Biometric](https://img.shields.io/badge/App%20Lock-PIN%20%26%20Biometric-0f172a?style=flat-square&logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-AGP%209.1.1-02303A?style=flat-square&logo=gradle&logoColor=white)

<br />

[![Live Demo](https://img.shields.io/badge/Live%20Demo-Open%20App-e11d48?style=for-the-badge&logo=android&logoColor=white)](https://ais-pre-g32eay24bxp24uwdepz4gt-1042779978004.asia-southeast1.run.app)

<br />

[![GitHub Actions](https://github.com/kgshankar527/Alone-time-/actions/workflows/build-apk.yml/badge.svg)](https://github.com/kgshankar527/Alone-time-/actions/workflows/build-apk.yml)
![Owner](https://img.shields.io/badge/Owner-Gauri%20Shankar%20Katara-b03060?style=flat-square&logo=github&logoColor=white)

</div>

---

## 📌 About the Project

**Attendance Card** is a clean, professional Android application built for small businesses, factories, contractors, and team managers. It replaces traditional paper attendance cards with a compact **1–31 digital spreadsheet ledger** — track daily attendance (`P / A / ½`), overtime hours (`OT Hrs`), advances (`₹`), and signatures, with automatic salary calculation.

Every user can sign in with their own **Google / Gmail account** (keeping each person's data completely private and separated), **or** tap **Skip Login (Continue Offline)** to use the app immediately with local device storage.

---

## 📱 App Preview

> *UI preview mockups showcasing the core screens of Attendance Card.*

| 🔐 Login & Skip Login | 📋 1–31 Attendance Card | ⚙️ Profile & Settings | 📊 Monthly Salary Sheet |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/login_screen.jpg" width="210" alt="Login Screen" /> | <img src="docs/screenshots/attendance_card.jpg" width="210" alt="Attendance Card Screen" /> | <img src="docs/screenshots/settings_screen.jpg" width="210" alt="Settings Screen" /> | <img src="docs/screenshots/monthly_report.jpg" width="210" alt="Monthly Salary Report" /> |

---

## ✨ Key Features

### 🧾 Digital Attendance & Salary Card
- **Compact 1–31 Table:** Clean ledger layout showing more dates on one screen (`Date`, `P/A`, `OT Hrs`, `Advance (₹)`, `Sign`).
- **Auto Salary Calculation:** Real-time totals for `Present`, `Half`, `OT Hrs`, `Gross Pay`, `Advance (-)`, and `Net Salary`.
- **Customizable Header & Signatures:** Edit company name, address, watermark initials, Worker Signature, and Authorized Signature.
- **Raised 3D Controls:** Compact, crisp raised buttons with accessible `48.dp` touch targets.

### 👥 Multi-User Login & Offline Skip Login
- **Google Sign-In (Credential Manager):** Every user gets isolated, private cloud data under Firebase Firestore (`/users/{uid}`).
- **Skip Login (Guest Mode):** Works offline right away using local JSON storage (`AttendanceLocalStore`) with zero login required.
- **Circular Profile Avatar:** Displays the signed-in Google account photo in the card header.

### ⚙️ Clean Text-Row Settings & Focused Side Drawer
- **Profile Settings (Text Rows):** Tap the circular profile avatar to manage Account/Login Log, Workers & Month (add/edit/remove worker, change month, salary/OT rate), Cloud Sync, Google Drive Auto Backup, Optional App Lock, Local JSON Backup/Restore, Share APK, Social Links, and **Log Out / Reset Month Data** at the bottom.
- **Side Drawer (Card Controls Only):** `Hide/Show Section`, `Hide/Show Calc`, `Print / PDF`, `All Report`, and `WhatsApp Photo`.

### ☁️ Cloud Sync, Drive Auto Backup & Security
- **Google Drive Auto Backup:** Backs up JSON snapshots to the user's own Google Drive (`drive.file` scope) with conflict-aware restore.
- **Local JSON Backup / Restore:** Zero-permission Android Storage Access Framework (SAF) export and import.
- **Optional App Lock:** Salted PBKDF2 4-digit PIN + optional Fingerprint/Biometric unlock (off by default).

### 📤 Reports, Printing & Sharing
- **Monthly Salary Sheet:** All-worker monthly report with Grand Total.
- **Print / PDF:** Generate clean printable PDFs for individual cards and monthly salary sheets.
- **WhatsApp Photo:** One-tap card photo sharing to WhatsApp.
- **Share APK:** Share the installed APK file directly via `FileProvider`.

---

## 🛠️ Tech Stack

| Category | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.21` |
| **UI Framework** | Jetpack Compose + Material Design 3 | BOM `2026.06.01` |
| **Architecture** | MVVM + StateFlow + Kotlin Coroutines | `1.10.2` |
| **Build System** | Android Gradle Plugin (Kotlin DSL) | `9.1.1` |
| **SDK Targets** | `minSdk 24` • `targetSdk 37` • `compileSdk 37` | Android 7.0+ |
| **Auth & Database** | Firebase Auth, Cloud Firestore, Credential Manager | BOM `35.1.0` |
| **Cloud Backup** | Google Drive REST API (OkHttp + Moshi + KSP) | OkHttp `4.10.0` / Moshi `1.15.2` |
| **Local Storage** | AndroidX DataStore Preferences & Local JSON Store | `1.1.7` |
| **Security** | AndroidX Biometric + PBKDF2WithHmacSHA256 | `1.1.0` |
| **Image Loading** | Coil Compose | `2.7.0` |
| **CI / Release** | GitHub Actions (`build-apk.yml`) | Debug APK + Play Store AAB |

---

## 📦 Google Play Store Build (Signed APK & AAB)

The GitHub Actions workflow `.github/workflows/build-apk.yml` builds:
- **`Attendance-Card.apk`** — Debug APK (always built on every push)
- **`Attendance-Card-Release.apk`** — Signed Release APK (for direct distribution)
- **`Attendance-Card-PlayStore.aab`** — Signed Android App Bundle (for **Google Play Console**)

### How to Enable Signed Release APK & AAB on GitHub Actions
1. **Generate your upload keystore (once on your PC):**
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks \
     -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. **Convert it to Base64:**
   ```bash
   # Linux / macOS
   base64 -w 0 my-upload-key.jks > upload_key_base64.txt
   # Windows PowerShell
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Content upload_key_base64.txt
   ```
3. **Add these 3 GitHub Repository Secrets** (*Settings → Secrets and variables → Actions → New repository secret*):
   - `RELEASE_KEYSTORE_BASE64` — full contents of `upload_key_base64.txt`
   - `STORE_PASSWORD` — keystore password you chose
   - `KEY_PASSWORD` — key password you chose
4. **Push to `main` (or click *Run workflow* in Actions):**
   Download `Attendance-Card-PlayStore.aab` and `Attendance-Card-Release.apk` from **Actions Artifacts** or **GitHub Releases**.
5. **Local Gradle build commands (optional):**
   ```bash
   ./gradlew :app:assembleRelease
   ./gradlew :app:bundleRelease
   ```

> **Important:** Register the **upload key SHA-1** and **Play App Signing SHA-1** in Firebase Console so Google Sign-In works seamlessly on Play Store installs.

---

## 📊 Project Info

| Detail | Value |
| :--- | :--- |
| **App Name** | Attendance Card |
| **Application ID** | `com.aistudio.attendancecard.vpkghs` |
| **App Language** | English |
| **Owner / Developer** | **Gauri Shankar Katara** ([@kgshankar527](https://github.com/kgshankar527)) |
| **Live App Demo** | [Open Live Demo](https://ais-pre-g32eay24bxp24uwdepz4gt-1042779978004.asia-southeast1.run.app) |
| **Built With** | Google AI Studio |
| **Version** | `1.0` (`versionCode: 1`) |
| **Last Updated** | `23 December 2026` |
| **Build Status** | ✅ Successful |

---

## 👨‍💻 Owner & Connect

<div align="center">

**Developed & Maintained by [Gauri Shankar Katara (@kgshankar527)](https://github.com/kgshankar527)**  
📧 `gkatara220@gmail.com`

[![Live Demo](https://img.shields.io/badge/Open%20App-Live%20Demo-e11d48?style=for-the-badge)](https://ais-pre-g32eay24bxp24uwdepz4gt-1042779978004.asia-southeast1.run.app)
[![GitHub](https://img.shields.io/badge/GitHub-Vp--Attendance--Card-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/kgshankar527/Vp-Attendance-Card-)
[![Instagram](https://img.shields.io/badge/Instagram-Follow-E4405F?style=for-the-badge&logo=instagram&logoColor=white)](https://Kgshanker.page.link/1Crm)
[![YouTube](https://img.shields.io/badge/YouTube-Subscribe-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://yt.openinapp.co/exl2r)

<br />

*⭐ If you find this project useful, please give it a Star on GitHub!*

</div>
