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
## 🏗️ 7. Architectural Description

This section describes the **architectural design of Pocket Scan**, focusing on the **system structure**, the **key architectural decisions**, and the way **non-functional requirements** are addressed.

---

### **7.1 Architectural Overview**

Pocket Scan is implemented as an **offline-first Android mobile application**, where all core functionalities are executed **locally on the user’s device**.  
The system follows a **layered modular architecture**, clearly separating the **user interface**, **business logic**, **AI processing**, and **data persistence layers**.

No mandatory backend service is required for the MVP.  
**Receipt scanning, text extraction, categorization, and data storage are performed entirely on-device**, ensuring **privacy**, **low latency**, and **independence from network connectivity**.

The architecture is designed to be **extensible**, allowing optional cloud-based features (such as synchronization or advanced analytics) to be added in future iterations **without altering the core system**.

---

### **7.2 System Context (C4 – Level 1)**

The **System Context Diagram** presents Pocket Scan as a **standalone system** interacting with a **single primary actor: the end user**.

The user interacts with the application via a smartphone to:
- **scan paper receipts**
- **review extracted expense data**
- **analyze spending summaries**

No external systems are required for core functionality in the MVP.  
Potential external services (such as cloud storage or analytics platforms) are considered **future extensions** and are **outside the current system boundary**.

---

### **7.3 Container Diagram (C4 – Level 2)**

The **Container Diagram** describes the main runtime containers of the system:

- **Android Mobile Application** – handles **user interaction**, **receipt capture**, and **data visualization**.  
- **On-device OCR Module** – extracts **textual information** from receipt images.  
- **Categorization Logic** – assigns **spending categories** using rule-based logic and/or lightweight AI models.  
- **Local Persistence Layer (Room / SQLite)** – stores **receipts**, **expense items**, and **historical data**.  
- **Private Device Storage** – securely stores receipt images within the **application sandbox**.

All containers execute **within the mobile device environment**, reinforcing the **offline-first** and **privacy-oriented** design.

---

### **7.4 Component Diagram (C4 – Level 3)**

The **Component Diagram** decomposes the Android application into the following logical components:

- **Presentation Layer** – Jetpack Compose UI components and **ViewModels** responsible for state management.  
- **Domain Layer** – use cases for **receipt scanning**, **data validation**, **categorization**, and **budget calculations**.  
- **OCR Processing Component** – image preprocessing and **text extraction pipeline**.  
- **Data Layer** – **repository abstractions**, Room DAOs, and entity models.  
- **Background Processing Component** – deferred or long-running tasks handled via **WorkManager**.

This separation improves **maintainability**, **testability**, and **clarity of responsibilities**.

---

### **7.5 Architectural Decisions**

Pocket Scan is built around several **key architectural decisions**:

- **Offline-first design** – ensures usability without internet access and preserves user privacy.  
- **On-device OCR processing** – avoids network dependency and reduces response time.  
- **Local database using Room** – provides structured persistence and simplifies offline data management.  
- **Declarative UI with Jetpack Compose** – reduces UI boilerplate and enables reactive state handling.  
- **Layered architecture with clear boundaries** – facilitates future extensions and simplifies testing.

---

### **7.6 Non-Functional Requirements and Architectural Solutions**

| Requirement | Description | Architectural Solution |
|------------|-------------|------------------------|
| **Privacy** | Personal expense data must remain private | All data processed and stored locally |
| **Offline Availability** | Application must work without internet | On-device OCR and local database |
| **Performance** | Receipt processing should be fast | Lightweight on-device processing |
| **Reliability** | OCR errors must be correctable | Manual edit functionality |
| **Maintainability** | System must be easy to evolve | Modular layered architecture |
| **Extensibility** | Future features should be addable | Optional components outside core system |

---

### **7.7 Evolution from Intermediate Deliverable**

The intermediate deliverable focused on **defining the product vision and functional scope**.  
The final deliverable provides a **fully functional offline-first mobile application**, implementing **receipt scanning**, **local data persistence**, and **expense visualization**.

Certain features initially envisioned as cloud-based were intentionally postponed to maintain **simplicity**, **robustness**, and **privacy** in the MVP.

---

## 🧰 8. Technology Choices & Rationale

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
## 🔐 9. Security Analysis

### Key Security Risks

- **Exposure of personal expense data:** Receipts may reveal sensitive information such as spending habits, purchased products, and dates. If the device is compromised or shared, this data could be accessed by unauthorized users.
- **Local storage access risk:** All data is stored locally on the device. While this improves privacy, improper storage configuration could expose receipt images or database files.
- **OCR input errors:** OCR-generated text may contain incorrect or malformed values, which could lead to inconsistent data or application instability if not handled safely.
- **Device-level security dependency:** The application relies on the operating system’s security. If the device is rooted or unlocked, stored data may be at risk.
- **Third-party library risk:** The application depends on external libraries (OCR, UI, persistence). Vulnerabilities in outdated dependencies could affect application security.

### Risk Mitigation Tactics

- **Offline-first architecture:** No backend or network communication is used in the MVP, eliminating risks related to data transmission, server breaches, or man-in-the-middle attacks.
- **Private application storage:** Receipt images are stored in the application’s private storage area, and structured data is saved locally using Room (SQLite), inaccessible to other apps under normal conditions.
- **Minimal permissions model:** The application only requires essential permissions (e.g., camera access) and does not request unnecessary access to device resources.
- **Input validation and safe defaults:** OCR outputs are validated and processed defensively to prevent crashes or invalid records.
- **No sensitive logging:** Receipt contents and extracted values are not logged, especially in release builds.
- **Controlled dependency usage:** Libraries are chosen from stable, well-supported ecosystems and can be updated to address known vulnerabilities.

### Limitations and Future Improvements

- **Data encryption:** The current MVP does not encrypt local data. Future versions may introduce encrypted databases and secure key storage using Android Keystore.
- **Access control:** The application currently relies on device-level security. A PIN or biometric lock could be added to protect access to expense history.
- **Backup and recovery:** As data is stored locally, loss of the device may result in data loss. Future versions could offer optional, user-consented backup or synchronization.

---
## 🧠 10. System Summary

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

## 🚀 11. Future Enhancements

Potential future extensions include:
- ☁️ Cloud synchronization for cross-device access.  
- 📈 Smart recommendations based on spending patterns.  
- 🧾 Export features (PDF, Excel, CSV).  
- 🤖 Continuous AI retraining using user corrections.  
- 🗂️ Aggregated analytics dashboards via Supabase or MinIO.  

---

## 🧩 12. Conclusion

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

This diagram shows Pocket Scan as a standalone system and its interaction with the end user.  
The user scans receipts and views spending reports, while all core functionality is handled internally by the application.

![C1 Diagram](images/C1.png)

### 🟩 C2 – Container Diagram

This diagram illustrates the main runtime containers of Pocket Scan and how responsibilities are distributed inside the Android application.  
It highlights the offline-first design, where OCR, categorization, and data storage are executed locally on the device.

![C2 Diagram](images/C2.png)

### 🟧 C3 – Component Diagram

This diagram presents the internal components of the Pocket Scan application and their interactions.  
It emphasizes how the receipt processing flow is split into well-defined components for scanning, analysis, persistence, and background processing.

![C3 Diagram](images/C3.png)

### 🟥 C4 – Code Diagram

This diagram provides a code-level view of the receipt scanning workflow orchestrated by `ReceiptScannerService`.  
After OCR, parsing, and categorization are completed, the service persists the final receipt data to the local database and stores the receipt image in private file storage.

![C4 Diagram](images/C4.png)




# Product Features, Scenarios, and User Stories – Pocket Scan

## 1. Product Features

Pocket Scan is a mobile application designed to simplify personal expense tracking by using AI and OCR technology to scan and analyze receipts.  
The following list summarizes the key features of the product:

- 📸 **Receipt Scanning:** Capture physical receipts using the phone camera.
- 🔍 **Text Extraction (OCR):** Automatically extract total amount, merchant name, and date from the scanned image.
- 🤖 **AI-based Classification:** Classify each expense into categories (e.g., Food, Transport, Utilities, Entertainment).
- 💰 **Budget Management:** Track total spending and compare against a user-defined monthly budget.
- ⚠️ **Anomaly Detection:** Detect and flag unusual or suspicious spending patterns.
- 📊 **Expense Dashboard:** Visualize spending by category and time period through interactive charts.
- 🕒 **Expense History:** Store and display all previous transactions locally on the device.
- ✏️ **Manual Edit:** Allow the user to correct recognized text or change the expense category.
- 🔒 **Offline Functionality:** All data processing and storage occur locally on the device, ensuring privacy.

---

## 2. Scenarios

### Scenario 1 – Scanning a Receipt
1. The user opens Pocket Scan and selects “Scan Receipt.”
2. The phone camera opens and captures an image of the receipt.
3. The OCR engine extracts relevant text (merchant, total, date).
4. The AI classifier assigns a spending category automatically.
5. The user reviews and confirms the details.
6. The expense is saved to the local database and appears in the dashboard.

### Scenario 2 – Reviewing Past Expenses
1. The user opens the “History” tab.
2. The app displays a list of all past expenses sorted by date.
3. The user can filter expenses by category (e.g., Food, Transport).
4. Selecting one entry shows detailed information (merchant, date, total, category).

### Scenario 3 – Budget Tracking and Alerts
1. The user sets a monthly budget limit in the “Settings” screen.
2. As new expenses are added, the app updates total monthly spending.
3. When the user exceeds 90% of the budget, the app sends a visual alert.
4. The user can view a pie chart showing which categories dominate their spending.

### Scenario 4 – Correcting a Detected Error
1. The user notices that the app classified a receipt incorrectly (e.g., “Clothing” instead of “Groceries”).
2. The user taps the expense entry and selects “Edit.”
3. The user manually corrects the category or total value.
4. The app updates the record and recalculates category statistics.

---

## 3. User Stories

The following User Stories describe the application from the user’s perspective using the Agile format:  
**As a [user type], I want to [goal], so that [reason].**

| ID | User Story | Acceptance Criteria | Priority |
|----|-------------|--------------------|-----------|
| **US01** | As a user, I want to take a picture of a receipt so that I can record my expenses easily. | - The camera opens when “Scan Receipt” is pressed.<br>- The image is captured and stored temporarily.<br>- The user can retake the picture before saving. | High |
| **US02** | As a user, I want the app to automatically extract the total and date from the receipt so that I save time. | - OCR correctly identifies the total amount and date with ≥90% accuracy. | High |
| **US03** | As a user, I want each receipt to be automatically categorized (e.g., Food, Utilities) so that I can see how I spend my money. | - AI classifier assigns one of the predefined categories.<br>- The user can manually change the category. | High |
| **US04** | As a user, I want to view all past receipts in a history list so that I can check my spending patterns. | - Expenses are displayed in reverse chronological order.<br>- Each item shows date, merchant, category, and total. | Medium |
| **US05** | As a user, I want to visualize my expenses by category and month so that I can understand my financial behavior. | - Graphs show correct aggregated values.<br>- Filters by date and category work. | Medium |
| **US06** | As a user, I want to receive a notification when I exceed my monthly budget so that I stay in control of my finances. | - App tracks total monthly spending.<br>- Sends alert when 90% of budget is reached. | Medium |
| **US07** | As a user, I want the app to store my data offline so that my information remains private. | - No internet connection is required.<br>- All data saved locally using Room (Android) or CoreData (iOS). | Low |

---




## Quality Assurance (QA)

### 1. Testing Objectives

The testing process for **PocketScan** addresses both **verification** and **validation**.

**Verification** focuses on ensuring the technical correctness of the application.

Tested artifacts:
- OCR processing functions → **Unit Testing**
- Business logic (totals, budgets, calculations) → **Unit Testing**
- Backend APIs (scan, categories, expenses) → **Integration Testing**
- Data persistence (Room database / backend storage) → **Integration Testing**

These tests ensure that PocketScan behaves correctly for valid input data.

**Validation** focuses on confirming that the application solves the real user problem.

Tested artifacts:
- Complete receipt scanning flow → **End-to-End Testing**
- Expense categorization → **System / End-to-End Testing**
- Expense dashboard → **User Testing**
- Budget management features → **User Testing**

Through these tests, PocketScan is validated as a useful tool for managing expenses extracted from receipts.

---

### 2. Testing Process in the SDLC

Testing in PocketScan is performed throughout the **Software Development Life Cycle (SDLC)**, following a **V-model testing approach**.

- **Unit Testing** is applied during the implementation phase to validate individual components such as OCR processing and calculation logic.
- **Integration Testing** is performed when integrating system components, ensuring correct communication between frontend, backend, and database.
- **End-to-End Testing and User Testing** are applied in the final stages to validate complete user flows and real-world usage scenarios.

This approach enables early detection of defects and continuous validation of implemented features.

---

### 3. Testing Methods Used

The following testing methods were applied based on the tested artifacts and testing levels:

- **Partition Testing** – used for unit testing OCR processing and business logic, ensuring correctness across representative input classes.
- **Guideline-based Testing** – applied to backend API testing, validating input constraints and HTTP response behavior.
- **Manual Scenario Testing** – used for end-to-end testing of real user flows such as receipt scanning and dashboard navigation.
- **Record and Replay Testing** – used to repeat critical end-to-end scenarios and verify result consistency.

---

### 4. Testing Results and Observations

The testing process led to the identification and resolution of several relevant issues:

- Receipts were initially saved automatically without explicit user confirmation, leading to the introduction of a preview and confirmation step.
- Scanned images were sometimes stored with incorrect orientation, negatively affecting OCR accuracy.
- OCR text processing required iterative refinement to filter out irrelevant or duplicated data.
- End-to-end testing revealed navigation issues after saving receipts, caused by improper state management.

These findings contributed directly to improving the stability, usability, and overall quality of the PocketScan application.


