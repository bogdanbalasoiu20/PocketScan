# 🧾 Pocket Scan

### **Smart AI-Powered Receipt Scanner for Personal Expense Tracking**

Pocket Scan is an **Android mobile application** designed to help anyone maintain a **clear and accurate overview of their monthly expenses**.  
By simply **scanning shopping receipts** with a smartphone, the app automatically **extracts and interprets** the information using integrated **Artificial Intelligence (AI)** and **Optical Character Recognition (OCR)** technologies.

The **AI engine** recognizes each product on the receipt, categorizes it into predefined spending areas such as *groceries*, *cleaning supplies*, or *personal care*, and then generates **easy-to-understand spending summaries**.  
Pocket Scan aims to make **personal finance management effortless and accessible** to everyone — transforming piles of paper receipts into **meaningful insights about daily spending habits**.

---

## 🎯 1. Product Vision Statement

For individuals who want a **simple yet intelligent way to track their daily expenses**, our product **Pocket Scan** is an **Android mobile application** that automatically scans and interprets shopping receipts using Artificial Intelligence.  

Unlike traditional budgeting apps that require **manual data entry** or **bank connections**, Pocket Scan uses **on-device AI and OCR** to instantly categorize purchases and deliver a **clear, visual summary** of personal spending habits.

---

## 💡 2. Problem Statement

Many people struggle to **keep track of their everyday expenses**.  
Small daily purchases — like groceries, household items, or personal care products — quickly add up, but most users **forget about them once the receipt is discarded**.

Traditional budgeting applications often require users to **enter every expense manually** or **connect their bank accounts**, which feels complicated, time-consuming, and sometimes intrusive from a privacy perspective.  

As a result, many individuals have only a vague idea of **where their money goes each month**.  
There is a clear need for an **effortless, accessible, and privacy-friendly way** to transform physical receipts into accurate, structured insights about personal spending.

---

## 👥 3. Target Audience (User Segments)

Pocket Scan is designed for a broad audience that values **simplicity, control, and clarity** in managing personal finances.  

The application targets:  
- Everyday consumers who want to keep a better record of their spending habits without manually entering each expense.  
- Students and young professionals who aim to organize their monthly budgets and avoid overspending.  
- Families seeking to monitor household expenses and identify where most of their money goes.  
- Budget-conscious individuals who want to analyze their spending patterns and make smarter financial decisions.  

Because the app requires only a smartphone camera and works fully offline, it is **accessible to virtually anyone — regardless of age or technical experience**.  
Its **AI-powered receipt scanning** ensures ease of use, making financial awareness both effortless and engaging.

---

## ⚙️ 4. Key Features (MVP Scope)

The **Minimum Viable Product (MVP)** of Pocket Scan focuses on delivering a **fast, simple, and reliable** experience while demonstrating the app’s core capabilities.

**Main features include:**
- 📸 **Receipt Scanning** – users can scan any paper receipt using their smartphone camera.  
- 🧠 **AI-Powered OCR** – on-device text recognition automatically extracts product names, prices, and totals.  
- 🏷️ **Automatic Categorization** – recognized products are classified into spending categories such as groceries, cleaning supplies, or personal care.  
- 📊 **Expense Dashboard** – a visual summary shows total spending per category, weekly or monthly statistics, and trends.  
- 🔒 **Offline Functionality** – all processing occurs locally to ensure speed and data privacy.  
- 💾 **Data Storage and History** – receipts and expense summaries are saved locally for later review and analysis.  
- 🎨 **User-Friendly Interface** – built with Jetpack Compose, offering a modern, clean, and intuitive design.

These features form the foundation of the application and can be gradually extended with **synchronization, data analysis, and personalized recommendations** in future releases.

---

## 💎 5. Value Proposition

Pocket Scan **simplifies personal finance management** by removing the need for manual data entry.  
It empowers users to **understand their financial habits instantly — just by scanning receipts**.

The app:
- Saves time ⏱️  
- Increases awareness about daily spending 💰  
- Enhances decision-making 🧩  
- Protects user privacy 🔐  

Unlike apps that require complex setup or bank access, Pocket Scan works **entirely offline**, processing all data on the user’s device.  
Its **AI-driven engine** transforms everyday receipts into meaningful insights, making financial control effortless and engaging.

---

## 🥇 6. Differentiators (Competitive Advantage)

Pocket Scan stands out from existing expense-tracking and budgeting applications through:

- ⚙️ **Full automation:** No manual input required — all data is extracted through AI-based OCR.  
- 🔐 **Privacy-first design:** All operations happen locally; no bank connections or data sharing are required.  
- 🧠 **AI categorization:** Products are recognized and organized into spending categories automatically.  
- 📱 **Accessibility:** Works for anyone with a smartphone, regardless of technical skills.  
- ⚡ **Instant feedback:** Users see categorized results and expense summaries within seconds of scanning.  

By combining **artificial intelligence**, **intuitive design**, and **offline functionality**, Pocket Scan provides a unique blend of **simplicity, security, and intelligence** that other budgeting apps often lack.

---

## 🧰 7. Technology Choices & Rationale

This project targets a **native Android application** written in **Kotlin**.  
Kotlin is Google’s recommended language for Android, offering **Java interoperability, concise syntax, strong type safety**, and **coroutines** for straightforward asynchronous code.  

### **UI and Interaction**
- **Jetpack Compose:** modern declarative UI toolkit for Android.  
- Removes XML boilerplate, simplifies state management, and improves developer productivity.  

### **Camera & Image Capture**
- **CameraX:** simplifies camera integration, ensuring compatibility across devices.  
- Free, stable, and backward-compatible.

### **OCR and AI**
- **Google ML Kit (on-device):** free, offline OCR engine.  
- **TensorFlow Lite:** lightweight AI framework for on-device categorization.  
- Hybrid approach: rule-based + ML classifier for product categories.  

### **Data Layer**
- **Room (over SQLite):** local persistence for receipts, items, categories, and metadata.  
- Receipt images stored in app’s private storage; database keeps metadata and file paths.  

### **Networking (optional)**
- **Retrofit + OkHttp + Kotlinx Serialization:** JSON serialization, REST client stack.  
- Enables optional sync or remote features later.  

### **Dependency Injection & Background Work**
- **Hilt:** official DI library for Android — modular and easy to test.  
- **WorkManager:** handles deferred background tasks (OCR on large images, cleanup, etc.).  

### **Analytics and Crash Reporting**
- **Firebase Analytics & Crashlytics (optional):** free and privacy-conscious.  
- Used only with opt-in telemetry.  

### **Optional Data Lake**
- **Supabase:** free-tier Postgres + object storage for aggregated analytics.  
- **Alternative:** MinIO + DuckDB/PostgreSQL (local setup).  

### **Testing and CI/CD**
- **Unit Tests:** JUnit, MockK.  
- **UI Tests:** Jetpack Compose Testing, Espresso.  
- **CI/CD:** GitHub Actions for automated build, lint, and tests.  

This tech stack is **popular in industry**, **entirely free**, and ensures an **offline-first, privacy-preserving mobile app** with a clear path for future scaling.

---

## 🧠 8. System Summary

**Pocket Scan combines:**
- On-device AI for OCR and product recognition.  
- Local database for persistent expense tracking.  
- A modern Android UI for smooth user experience.  

### **Workflow**
1. User scans a receipt.  
2. ML Kit extracts text (OCR).  
3. TensorFlow Lite classifies items into categories.  
4. Room stores structured data.  
5. Expense Dashboard displays insights and trends.  
6. WorkManager runs background tasks (OCR, cleanup, etc.).  

---

## 🚀 9. Future Enhancements

Potential future extensions include:
- ☁️ Cloud synchronization for cross-device access.  
- 📈 Smart recommendations based on spending patterns.  
- 🧾 Export features (PDF, Excel, CSV).  
- 🤖 Continuous AI retraining using user corrections.  
- 🗂️ Aggregated analytics dashboards via Supabase or MinIO.  

---

## 🧩 10. Conclusion

Pocket Scan is **more than a receipt scanner** — it is a **personal finance assistant** that helps users build awareness of their daily spending with zero effort.  

By blending **Artificial Intelligence**, **modern Android technologies**, and a **privacy-centered approach**, the application transforms the tedious task of managing receipts into a quick, automated, and insightful experience.  

Its ultimate goal is to make **financial organization accessible to everyone**, empowering users to take smarter control of their money through **simplicity, automation, and trust**.

---

## 🧑‍💻 Built With

**Languages:** Kotlin  
**Frameworks:** Jetpack Compose, Hilt, WorkManager  
**AI & OCR:** Google ML Kit, TensorFlow Lite  
**Data Storage:** Room + SQLite  
**CI/CD:** GitHub Actions  
**Testing:** JUnit, MockK, Espresso, Compose Testing  
**Optional Tools:** Firebase, Supabase, MinIO  

---

## 🧩 C4 Diagrams

### 🟦 C1 – System Context Diagram
![C1 Diagram](images/C1.png)

### 🟩 C2 – Container Diagram
![C2 Diagram](images/C2.png)

### 🟧 C3 – Component Diagram
![C3 Diagram](images/C3.png)

### 🟥 C4 – Code Diagram
![C4 Diagram](images/C4.png)

### 🔹 Variant – C4.2 Detailed View
![C4.2 Diagram](images/C4.2.png)

