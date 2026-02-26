# PhishShield AI 🛡️

PhishShield AI is a premium, modern Android application designed to protect users from phishing attacks using advanced AI. It leverages Google's **Gemini 1.5 Flash AI** to analyze SMS messages, emails, and URLs for malicious intent in real-time.

---

## ✨ Features

- **AI-Powered Analysis:** Uses Gemini AI to calculate a risk score (0-100) and provide detailed reasons for its assessment.
- **Modern Premium UI:** Built with a clean, cybersecurity-themed XML layout using Material 3 components and custom animations.
- **Custom Risk Meter:** A high-performance circular gauge that visually represents the danger level.
- **Secure Authentication:** Integrated with Firebase Auth for safe user login, registration, and password recovery.
- **Scan History:** Save your analysis results to Cloud Firestore and access them anytime in a organized history list.
- **MVVM Architecture:** Robust code structure using Model-View-ViewModel pattern for scalability and performance.

---

## 🚀 How it Works

1. **Input:** The user pastes suspicious text or a link into the Home screen.
2. **AI Processing:** The app sends this data to the **Gemini AI REST API** with a specialized security prompt.
3. **Detection:** The AI returns a JSON response containing:
   - `riskScore`: Numerical value of danger.
   - `label`: Safe, Suspicious, or Phishing.
   - `reasons`: Bullet points explaining the detection.
4. **Visual Feedback:** The app displays the result on a dynamic Result screen with a color-coded Risk Meter (Green -> Yellow -> Red).
5. **Storage:** Users can save important scans to their private history synced with Firebase.

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI Framework:** XML (Material Components & ConstraintLayout)
- **Networking:** Retrofit & OkHttp
- **Database & Auth:** Firebase (Authentication & Cloud Firestore)
- **AI Integration:** Google Gemini 1.5 Flash API
- **Concurrency:** Kotlin Coroutines & Flow

---

## 📦 Installation & Setup

### 1. Prerequisites
- Android Studio Ladybug or newer.
- A Firebase Project (with `google-services.json` placed in the `app/` folder).
- A Gemini API Key from [Google AI Studio](https://aistudio.google.com/app/apikey).

### 2. Configure API Keys
Open your `local.properties` file in the project root and add your Gemini API Key:
```properties
GEMINI_API_KEY=YOUR_ACTUAL_API_KEY_HERE
```

### 3. Build & Run
1. Sync project with Gradle files.
2. Ensure you have enabled **Firestore Database** in your Firebase Console (start in Test Mode).
3. Run the app on an emulator or physical device.

---

## 📂 Project Structure

- `ui/`: Contains all Activity files and custom views (e.g., `RiskMeterView.kt`).
- `viewmodel/`: Logic for handling UI state and interacting with repositories.
- `data/remote/`: Retrofit interfaces and Gemini API service logic.
- `data/repository/`: Data handling layers for Auth, Scans, and History.
- `data/model/`: Data classes for Firestore and API responses.
- `utils/`: Constants and generic Resource wrappers.

---

## 🛡️ License
This project is for educational purposes as part of a cybersecurity and AI integration study.

---
**PhishShield AI** — *Think before you click, protected by AI.*
