<div align="center">
  
# 🌌 MeshUPI 
**The Future of Offline Payments**

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-F2F4F9?style=for-the-badge&logo=spring-boot)](https://spring.io/projects/spring-boot)
[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?&style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](https://opensource.org/licenses/MIT)

</div>

---

## 🚀 What is MeshUPI?

Imagine being in a basement, a subway, or a remote hiking trail with **zero internet connectivity**, but you still need to pay your friend ₹500. 

**MeshUPI** is a revolutionary peer-to-peer payment architecture that routes offline payments through a Bluetooth-style mesh network. Your phone encrypts the payment, broadcasts it to nearby phones (even if they belong to strangers), and the packet hops from device to device until *someone* walks outside, gets 4G, and silently uploads the encrypted payload to the banking backend.

**The backend decrypts, deduplicates, and settles the transaction securely.**

---

## ✨ Features

- 🔐 **Military-Grade Encryption:** Uses **Hybrid RSA-OAEP + AES-GCM**. Strangers carrying your payment packets cannot read or tamper with them.
- 🔗 **Idempotency Engine:** Prevents "double spending." Even if 5 different strangers upload your packet to the server at the exact same millisecond, the backend ensures the transaction settles exactly once.
- 📱 **Native Android Architecture (In Progress):** Includes a foundational Android app scaffolding using **Google Nearby Connections API** for true offline Bluetooth mesh networking.
- 💻 **Stunning Web Simulator:** A gorgeous, Glassmorphism-styled web dashboard that acts as a simulator to prove the cryptography and routing logic works perfectly before deploying physical phones.

---

## 📸 The Glassmorphism Dashboard

*(A fully interactive web simulator to prove the offline mesh logic!)*

![MeshUPI Dashboard](assets/dashboard_mockup.png)

---

## 🛠️ How to Run the Backend & Simulator

You don't need databases or complex setups. It uses a file-based H2 database out of the box!

### Prerequisites
- JDK 17+ installed.

### Start the Server (Windows)
```cmd
.\mvnw.cmd spring-boot:run
```
*(On Mac/Linux, use `./mvnw spring-boot:run`)*

### View the Dashboard
Open your browser and navigate to:  
👉 **[http://localhost:8081](http://localhost:8081)**

---

## 📱 The Mobile App (True Offline Mesh)

Inside the `mobile/` directory, you will find the skeleton for the Native Android Application. 

While the Web Simulator is a great demo, **web browsers cannot connect via offline Bluetooth.** To make this 100% real, we are building a companion Android app.

### What is currently implemented in `mobile/`:
1. **Cryptography (`CryptoService.kt`):** The exact Hybrid RSA/AES encryption logic used by the backend is ported to Kotlin to run locally on the phone.
2. **Offline Networking (`NearbyMeshService.kt`):** Implements Google's Nearby Connections API to broadcast and discover other offline phones securely.
3. **Local Storage (`AppDatabase.kt`):** A Room SQLite database to store packets on the device when offline.
4. **Background Uploads (`BridgeWorker.kt`):** A WorkManager service that automatically uploads packets the moment 4G/Wi-Fi is detected.

> **Note on Mobile App Readiness:**  
> The Android project contains the correct architecture and foundational logic, but it is a **work in progress**. The UI (Jetpack Compose) needs to be fully wired to the Room Database and Bluetooth services for end-to-end physical testing. It compiles, but requires a mobile developer to finish the UI state management.

---

## 🏗️ Architecture

```mermaid
graph TD
    A[Sender Phone Offline] -->|Encrypts AES+RSA| B(MeshPacket)
    B -->|Bluetooth Broadcast| C[Stranger 1 Phone]
    B -->|Bluetooth Broadcast| D[Stranger 2 Phone]
    C -->|Hops| E[Bridge Phone]
    E -->|Walks Outside gets 4G| F((Spring Boot Backend))
    F -->|Deduplicates & Decrypts| G{Settlement Engine}
    G -->|Update Balance| H[(Database)]
```

---

## 👨‍💻 Author
**SAYAN ROY CHOWDHURY**
