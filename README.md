<div align="center">

# 📋 Attendance Card

**डिजिटल हाज़िरी कार्ड, मासिक सैलरी शीट, Google Cloud Sync और Google Drive Auto Backup ऐप**  
*A modern, fast, multi-user Android attendance ledger & salary management app built with Kotlin & Jetpack Compose.*

<br />

<!-- Status & Metadata Badges -->
![Build Status](https://img.shields.io/badge/Build-Successful-22c55e?style=for-the-badge&logo=checkmarx&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Version](https://img.shields.io/badge/Version-1.0-1e3a8a?style=for-the-badge)
![Date](https://img.shields.io/badge/Updated-21%20Dec%202026-f59e0b?style=for-the-badge&logo=calendar&logoColor=white)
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

[![Live Demo](https://img.shields.io/badge/▶%20Open%20App-Live%20Demo-e11d48?style=for-the-badge)](https://ais-pre-g32eay24bxp24uwdepz4gt-1042779978004.asia-southeast1.run.app)

<br />

[![GitHub Actions](https://github.com/kgshankar527/Vp-Attendance-Card-/actions/workflows/build-apk.yml/badge.svg)](https://github.com/kgshankar527/Vp-Attendance-Card-/actions/workflows/build-apk.yml)
![Owner](https://img.shields.io/badge/Owner-Gauri%20Shankar%20Katara-b03060?style=flat-square&logo=github&logoColor=white)

</div>

---

## 📌 प्रोजेक्ट के बारे में (About the Project)

**Attendance Card** छोटे व्यवसायों, फैक्ट्रियों, ठेकेदारों और टीम मैनेजरों के लिए बनाया गया एक प्रोफ़ेशनल Android ऐप है। यह पारंपरिक काग़ज़ के हाज़िरी कार्ड को एक स्मार्ट **1–31 डिजिटल स्प्रेडशीट कार्ड** में बदलता है — जहाँ आप हर वर्कर की रोज़ाना हाज़िरी (`P / A / ½`), ओवरटाइम (`All Time`), अग्रिम/उपादेयता (`₹`), और हस्ताक्षर मैनेज कर सकते हैं, और सैलरी अपने-आप कैलकुलेट हो जाती है।

हर उपयोगकर्ता अपने **अलग Gmail अकाउंट** से लॉगिन कर सकता है (जिससे सभी का डेटा अलग और निजी रहता है), **या** बिना लॉगिन किए **Skip Login (ऑफ़लाइन लोकल मोड)** में भी तुरंत ऐप इस्तेमाल कर सकता है।

---

## 📱 ऐप स्क्रीनशॉट्स (App Preview)

> *UI Preview mockups showcasing the core screens of Attendance Card.*

| 🔐 Login & Skip Login | 📋 1–31 Attendance Card | ⚙️ Profile & Settings | 📊 Monthly Salary Sheet |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/login_screen.jpg" width="210" alt="Login Screen" /> | <img src="docs/screenshots/attendance_card.jpg" width="210" alt="Attendance Card Screen" /> | <img src="docs/screenshots/settings_screen.jpg" width="210" alt="Settings Screen" /> | <img src="docs/screenshots/monthly_report.jpg" width="210" alt="Monthly Salary Report" /> |

---

## ✨ मुख्य फ़ीचर्स (Key Features)

### 🧾 डिजिटल हाज़िरी व सैलरी कार्ड
- **कॉम्पैक्ट 1–31 टेबल:** एक स्क्रीन पर ज़्यादा तारीख़ें दिखाने वाला साफ़ लेजर डिज़ाइन (`Date`, `P/A`, `All Time`, `उपादेयता ₹`, `Sign`)।
- **ऑटो सैलरी कैलकुलेशन:** `Present`, `Half`, `All Time (OT)`, `Gross Pay`, `उपादेयता (-)`, और `Net Salary` तुरंत अपडेट होते हैं।
- **कस्टमाइज़ेबल कार्ड:** कंपनी का नाम, पता, वॉटरमार्क इनिशियल्स, वर्कर व अधिकृत हस्ताक्षर (Worker & Authorized Signature)।
- **3D उभरे हुए बटन:** आसान और तेज़ उपयोग के लिए कॉम्पैक्ट और सुलभ (`48.dp` touch target) बटन्स।

### 👥 मल्टी-यूज़र लॉगिन व Skip Login (ऑफ़लाइन मोड)
- **Google Sign-In (Credential Manager):** हर दोस्त/यूज़र अपने अलग Gmail से लॉगिन कर सकता है — हर खाते का डेटा Firebase Firestore (`/users/{uid}`) में अलग और सुरक्षित रहता है।
- **Skip Login (Guest Mode):** बिना Gmail लॉगिन के भी ऐप खोलकर फ़ोन में लोकल JSON स्टोरेज के साथ इस्तेमाल किया जा सकता है।
- **गोल प्रोफ़ाइल फ़ोटो अवतार:** Gmail लॉगिन करने पर कार्ड के ऊपर बाएँ कोने में Google अकाउंट की फ़ोटो दिखती है।

### ⚙️ साफ़ टेक्स्ट-रो सेटिंग्स व साइड बार
- **प्रोफ़ाइल सेटिंग्स स्क्रीन (टेक्स्ट-रो):** ऊपर गोल अवतार पर टैप करने पर अकाउंट/लॉगिन लॉग, वर्कर व महीना प्रबंधन (जोड़ें/बदलें/हटाएँ/रेट), Cloud Sync, Drive Auto Backup, App Lock, लोकल बैकअप/रीस्टोर, APK शेयर, सोशल मीडिया व GitHub लिंक्स, और अंत में **Log Out** व **Reset Month Data** मिलते हैं।
- **सिम्पल साइड बार (Card Controls):** केवल कार्ड कंट्रोल बटन्स — `Hide/Show Section`, `Hide/Show Calc`, `Print / PDF`, `All Report`, और `WhatsApp Photo`।

### ☁️ Cloud Sync, Drive Auto Backup & सुरक्षा
- **Google Drive Auto Backup:** हर बदलाव पर यूज़र के अपने Google Drive (`drive.file` scope) में सुरक्षित JSON बैकअप और आसान रीस्टोर।
- **लोकल JSON Backup / Restore:** Android Storage Access Framework (SAF) से बिना अतिरिक्त स्टोरेज परमिशन के बैकअप सेव व रीस्टोर करें।
- **वैकल्पिक ऐप लॉक (Optional App Lock):** 4-अंक PIN (salted PBKDF2 hashing) + Fingerprint/Biometric अनलॉक सपोर्ट (डिफ़ॉल्ट रूप से बंद, यूज़र अपनी मर्ज़ी से चालू कर सकता है)।

### 📤 रिपोर्ट, प्रिंट और शेयरिंग
- **Monthly Salary Sheet:** सभी वर्कर्स की महीनेवार सैलरी रिपोर्ट और `Grand Total`।
- **Print / PDF:** व्यक्तिगत हाज़िरी कार्ड और मासिक सैलरी शीट को PDF में प्रिंट/सेव करें।
- **WhatsApp Photo:** एक टैप में वर्कर कार्ड की फोटो सीधे WhatsApp पर शेयर करें।
- **Share APK:** ऐप को सीधे दोस्तों के साथ APK फ़ाइल के रूप में शेयर करें (`FileProvider`)।

---

## 🛠️ टेक्नोलॉजी व लाइब्रेरीज़ (Tech Stack)

| श्रेणी | टेक्नोलॉजी / लाइब्रेरी | वर्ज़न |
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
| **Development Tool** | Google AI Studio + GitHub Actions CI | `build-apk.yml` |

---

## 📂 प्रोजेक्ट स्ट्रक्चर (Project Structure)

```text
Vp-Attendance-Card-/
├── .github/workflows/
│   └── build-apk.yml                # Automated GitHub Actions APK build
├── docs/screenshots/                # README preview screenshots
│   ├── login_screen.jpg
│   ├── attendance_card.jpg
│   ├── settings_screen.jpg
│   └── monthly_report.jpg
├── app/src/main/java/com/example/
│   ├── MainActivity.kt              # Edge-to-edge host, Auth/Guest/Lock routing
│   ├── data/
│   │   ├── AppLockManager.kt        # Optional PIN (PBKDF2) & Biometric lock manager
│   │   ├── AttendanceLocalStore.kt  # Guest/offline local JSON persistence
│   │   ├── AttendanceModels.kt      # Workers, records, profile & salary calculations
│   │   ├── AttendanceRepository.kt  # Cloud Firestore per-user CRUD & listeners
│   │   ├── AuthHelper.kt            # Credential Manager Google Sign-In helper
│   │   ├── FirestoreErrorHandler.kt # Structured Firestore error messages
│   │   └── GoogleDriveBackupService.kt # Google Drive OAuth & JSON backup/restore
│   ├── export/
│   │   └── CardExportHelper.kt      # PDF printing, WhatsApp photo & APK sharing
│   └── ui/
│       ├── AppLockScreen.kt         # PIN & Biometric unlock UI + dialogs
│       ├── AttendanceCardScreen.kt  # Compact 1–31 ledger card screen
│       ├── AttendanceDialogs.kt     # Company, Worker, Sign & Conflict dialogs
│       ├── AttendanceViewModel.kt   # State management (Cloud & Guest modes)
│       ├── AuthScreen.kt            # Google Sign-In & Skip Login screen
│       ├── MonthlyReportScreen.kt   # All-worker salary sheet & Grand Total
│       ├── RaisedControls.kt        # 3D raised buttons & accessible touch targets
│       ├── SettingsScreen.kt        # Circular avatar & text-row settings screen
│       └── SideDrawerContent.kt     # Card Controls raised buttons drawer
├── firestore.rules                  # Per-user zero-trust security rules
├── firebase.json
└── README.md
```

---

## 🚀 बिल्ड और सेटअप (Build & Setup)

1. **Repo क्लोन करें:**
   ```bash
   git clone https://github.com/kgshankar527/Vp-Attendance-Card-.git
   cd Vp-Attendance-Card-
   ```
2. **Android Studio** में प्रोजेक्ट खोलें और Gradle Sync होने दें (या सीधे GitHub Actions टैब से `build-apk.yml` चलाकर APK डाउनलोड करें)।
3. **Firebase / Google Drive सेटअप (वैकल्पिक यदि अपना प्रोजेक्ट इस्तेमाल करें):**
   - `app/google-services.json` में अपनी Firebase प्रोजेक्ट कॉन्फ़िगरेशन रखें।
   - Google Cloud Console में **Google Drive API** सक्षम करें और OAuth Consent Screen पर `drive.file` स्कोप जोड़ें।
   - App बिना Firebase/Login के भी **Skip Login (ऑफ़लाइन मोड)** में पूरी तरह काम करता है।
4. **APK Build कमांड:**
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📊 प्रोजेक्ट सारांश (Project Info)

| विवरण | जानकारी |
| :--- | :--- |
| **App Name** | Attendance Card |
| **Application ID** | `com.aistudio.attendancecard.vpkghs` |
| **Owner / Developer** | **Gauri Shankar Katara** ([@kgshankar527](https://github.com/kgshankar527)) |
| **Live App Demo** | [Open Live Demo](https://ais-pre-g32eay24bxp24uwdepz4gt-1042779978004.asia-southeast1.run.app) |
| **Built With** | Google AI Studio |
| **Version** | `1.0` (`versionCode: 1`) |
| **Last Updated** | `21 December 2026` |
| **Build Status** | ✅ Successful |

---

## 👨‍💻 ओनर और संपर्क (Owner & Connect)

<div align="center">

**Developed & Maintained by [Gauri Shankar Katara (@kgshankar527)](https://github.com/kgshankar527)**  
📧 `gkatara220@gmail.com`

[![Live Demo](https://img.shields.io/badge/Open%20App-Live%20Demo-e11d48?style=for-the-badge)](https://ais-pre-g32eay24bxp24uwdepz4gt-1042779978004.asia-southeast1.run.app)
[![GitHub](https://img.shields.io/badge/GitHub-Vp--Attendance--Card-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/kgshankar527/Vp-Attendance-Card-)
[![Instagram](https://img.shields.io/badge/Instagram-Follow-E4405F?style=for-the-badge&logo=instagram&logoColor=white)](https://Kgshanker.page.link/1Crm)
[![YouTube](https://img.shields.io/badge/YouTube-Subscribe-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://yt.openinapp.co/exl2r)

<br />

*⭐ अगर आपको यह प्रोजेक्ट पसंद आए, तो GitHub पर Star ज़रूर दें!*

</div>
