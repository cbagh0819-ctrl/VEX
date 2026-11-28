# 🛡️ VEX CyberGuard — Autonomous Endpoint Security & Deepfake Defense System

[![Live Showcase](https://img.shields.io/badge/🌐%20Live%20Website-cbagh0819--ctrl.github.io%2FVEX-10B981?style=for-the-badge&logo=googlechrome&logoColor=white)](https://cbagh0819-ctrl.github.io/VEX/)
[![BPUT Hackathon 2026 Winner](https://img.shields.io/badge/🏆%20BPUT%20Hackathon%202026-3rd%20Prize%20Winner-F59E0B?style=for-the-badge)](https://cbagh0819-ctrl.github.io/VEX/)
[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20FastAPI%20%7C%20Web-blue.svg)](https://github.com/cbagh0819-ctrl/VEX)
[![AI Architecture](https://img.shields.io/badge/AI%20Engines-MesoNet%20%7C%20Gemma%202%202B-emerald.svg)](https://github.com/cbagh0819-ctrl/VEX)
[![Security Standard](https://img.shields.io/badge/Framework-MITRE%20ATT%26CK%20v14-red.svg)](https://attack.mitre.org/)
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](LICENSE)

> 🚀 **Live Showcase Website**: Visit the official 3D reactive website at **[https://cbagh0819-ctrl.github.io/VEX/](https://cbagh0819-ctrl.github.io/VEX/)** featuring the interactive 3D Android reactive phone, BPUT Hackathon 2026 journey chronicle, Problem Statement 09 breakdown, and team credits.

**VEX CyberGuard** is an enterprise-grade mobile security and synthetic media defense ecosystem. It provides real-time video call deepfake interception, on-device behavioral telemetry, explainable AI forensic diagnostics, blast-radius containment, and an interactive Security Operations Center (SOC) dashboard.

---

## 🏆 BPUT Hackathon 2026 Winner — 3rd Prize (2nd Runner-Up)

**Team VEX LOG** (Team ID: `BH26PS09T067`) representing **Parala Maharaja Engineering College (PMEC), Berhampur** won **3rd Prize (2nd Runner-Up)** out of **500+ competing engineering teams across Odisha** at the **BPUT Hackathon 2026 Grand Finale** (Biju Patnaik University of Technology, Odisha) for **Problem Statement 09: CYBERGUARD** in partnership with **OKCL**.

| Grand Finale Stage Victory (3rd Prize & ₹10,000 Award) | Team VEX LOG with Official Winner Certificates |
| :---: | :---: |
| <img src="docs/images/uploaded/stage_led_victory.jpg" width="440" alt="Team VEX LOG receiving 3rd Prize at BPUT Hackathon 2026 Grand Finale stage" /> | <img src="docs/images/uploaded/team_certificates_all5.jpg" width="440" alt="Team VEX LOG holding official BPUT Hackathon 2026 winner certificates" /> |

### 👥 Team VEX LOG & Faculty Mentors
- **Ankit Mandi** — Team Lead & AI Architect
- **Chandan Bagh** ([@cbagh0819-ctrl](https://github.com/cbagh0819-ctrl)) — Backend Systems & Linux Attack Testing Lead
- **Deepak Dash** ([@deepak-codex08](https://github.com/deepak-codex08)) — Security Researcher & Zero-Trust Specialist
- **Omm Prakash Mallik** — Explainable AI & NLP Threat Researcher
- **Padmalochan Behera** — Fullstack Systems & 3D Interactive UI Lead
- **Faculty Mentors**: **Mr. Kodanda Dhar Naik** (Assistant Professor, Dept. of CSE, PMEC) & **Mr. Kamalakanta Rout** (Faculty Member, Dept. of CSE, PMEC)

---

## 🏛️ The 4 Core Architectural Pillars

```
                     ┌──────────────────────────────────────────────┐
                     │           VEX ANDROID MOBILE AGENT           │
                     │  • MediaProjection Frame Capture             │
                     │  • Intent Sharing (.mp4 / .jpg)              │
                     │  • Foreground Interceptor & Overlay          │
                     │  • Drebin Random Forest APK Scanner          │
                     └──────────────────────┬───────────────────────┘
                                            │ Chunked Streaming (OkHttp)
                                            ▼
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                          FASTAPI REAL-TIME AI REASONING MESH                           │
│                                                                                        │
│   ┌───────────────────────────────────┐    ┌───────────────────────────────────────┐   │
│   │        MesoNet Neural Core        │    │          Gemma 2 2B Engine            │   │
│   │  • Meso4 Compact ConvNet          │    │  • Camera HAL Predatory Reasoning     │   │
│   │  • Mesoscopic Blending Analysis   │    │  • Behavioral Origin Interception     │   │
│   │  • High-Pass Laplacian Variance   │    │  • MITRE ATT&CK Mobile Technique Map  │   │
│   └─────────────────┬─────────────────┘    └───────────────────┬───────────────────┘   │
└─────────────────────┼──────────────────────────────────────────┼───────────────────────┘
                      │                                          │
                      ▼                                          ▼
┌───────────────────────────────────────────┐    ┌───────────────────────────────────────┐
│        AUTOMATED RESPONSE ENGINE          │    │          ADMIN SOC DASHBOARD          │
│  • SYSTEM_ALERT_WINDOW Live Overlay       │    │  • Real-Time Threat Telemetry Radar   │
│  • Perceptual Media Hash Sync (pHash)     │    │  • Blast Radius Containment Logs      │
│  • Sub-millisecond Global Blocklist       │    │  • Explainable AI (XAI) Diagnostics   │
└───────────────────────────────────────────┘    └───────────────────────────────────────┘
```

### 1. Android Endpoint & Live Video Interception
- **Real-Time Video Call Interception**: Background service leveraging Android `MediaProjection` and `VirtualDisplay` to inspect live video call feeds (WhatsApp, Zoom, Google Meet).
- **Zero-OOM Streaming**: Custom `StreamingMediaUploader` utilizes OkHttp `BufferedSink` to upload 50MB+ media files via Android `ContentResolver` without loading full byte arrays into heap memory.
- **System-Wide Intent Sharing**: Native Android `ACTION_SEND` and `ACTION_SEND_MULTIPLE` intent filters to scan photos, videos, and downloads directly from the gallery or chat apps.
- **Malware & Telecom Protection**: Integrated Drebin static APK analysis, SMS Bomber mitigation, predatory loan caller ID tagging, and biometric deception traps.

### 2. MesoNet Neural AI Engine
- **Meso4 Convolutional Architecture**: Dedicated neural network detecting mesoscopic facial forgery, compression artifacts, and blending seams across microscopic pixels and macroscopic face boundaries.
- **Non-Blocking Video Processing**: Decoupled video processing using Python temporary disk buffers and asynchronous thread-pools (`run_in_threadpool`), preventing asyncio event loop stalling.
- **Multi-Factor Fusion**: Fuses MesoNet probability with 2D Laplacian high-frequency blur variance to detect synthetic face-swaps in under 80ms.

### 3. Automated Response & Containment
- **Instant System Overlay**: Deploys `SYSTEM_ALERT_WINDOW` (`TYPE_APPLICATION_OVERLAY`) directly over active video calls upon deepfake detection, giving the user a 1-tap call quarantine control.
- **Perceptual Hash Synchronization (pHash)**: Automatically computes a cryptographic fingerprint of detected fraudulent faces and syncs it across the network via WebSocket (`/api/blocklist`).
- **Active Honeypot & Deception**: Deploys dynamic forensic canary tokens and decoy camera HAL feeds to neutralize unauthorized webcam/camera access.

### 4. Admin SOC Telemetry Dashboard
- **Live Threat Telemetry**: Interactive radar monitoring connected endpoints, active incidents, and threat classifications.
- **Explainable AI (XAI)**: Translates raw risk scores into human-readable forensic justifications and actionable remediation playbooks mapped to MITRE ATT&CK.

---

## 📱 VEX Android Application & Live Device Showcase

Below are **live screenshots captured directly from the running VEX Android build (`com.vex.security`) on physical hardware**:

| Home & Risk Radar | 12-Module Grid & Locker | Incognito AdGuard Browser | VCS Call & SMS Blocker |
| :---: | :---: | :---: | :---: |
| <img src="images/app_screens/vex_live_home.png" width="180" alt="VEX Home Sentinel Dashboard" /> | <img src="images/app_screens/vex_live_modules.png" width="180" alt="12-Vector Security Matrix and Locker" /> | <img src="images/app_screens/vex_live_browser.png" width="180" alt="VEX Incognito Browser with AdGuard DNS" /> | <img src="images/app_screens/vex_live_vcs.png" width="180" alt="VCS Truecaller-Equivalent Call Screening" /> |

| Screen Preview | Module & Screen | Defensive Capabilities & Architectural Role | Technical Matrix |
| :---: | :--- | :--- | :--- |
| <img src="images/app_screens/vex_live_home.png" width="185" alt="VEX Sentinel Home" /> | **Sentinel Core & Risk Radar**<br/>`Device Risk: SAFE` | • Real-time device security posture mascot & **Quick Clean Scan** launcher.<br/>• Direct access to APK Check, QR Photos Check, Photo Scan, Video Scan, Wi-Fi Check & USB/OTG Check.<br/>• Bottom navigation dock uniting Home, VB, VCS, Dashboard & Settings. | **Engine**: Kotlin Compose + ThreatEngine<br/>**Latency**: < 15 ms UI<br/>**MITRE**: T1636 / T1437 |
| <img src="images/app_screens/vex_live_modules.png" width="185" alt="12-Module Grid & Locker" /> | **12-Vector Security Matrix & VEX Locker**<br/>`All-In-One Defense Grid` | • Complete scanner suite: Wi-Fi Check, USB/OTG Check, No Metadata, File Deep Scan, URL Check & Bomb Shield.<br/>• Includes **VEX Locker** encrypted media vault and real-time Recent Activity feed. | **Engine**: Room DB + WorkManager<br/>**Latency**: < 20 ms Trigger<br/>**MITRE**: T1204 / T1091 |
| <img src="images/app_screens/vex_live_browser.png" width="185" alt="VEX Incognito Browser" /> | **VEX Incognito Browser (VB)**<br/>`dns.adguard.com Active` | • Hardened incognito browser enforcing **AdGuard Custom DNS** (`dns.adguard.com`), ad blocking, permission locks, and anti-redirect filtering.<br/>• Built-in isolated **Downloads Vault** & instant wipe controls. | **Engine**: VexBrowserEngine + DoH<br/>**Latency**: AdGuard Filtered<br/>**MITRE**: T1512 / T1437 |
| <img src="images/app_screens/vex_live_browser_launcher.png" width="185" alt="Quick Secure Launcher" /> | **Quick Secure Sandbox Launcher**<br/>`Zero-Tracking Launchpad` | • Sanitized quick launcher for DuckDuckGo, Google, Wikipedia & GitHub inside an ephemeral WebKit perimeter.<br/>• Strips device tracking telemetry and locks down sensor permissions. | **Engine**: Hardened WebClient<br/>**Latency**: < 10 ms Check<br/>**MITRE**: T1071 / T1437 |
| <img src="images/app_screens/vex_live_vcs.png" width="185" alt="VCS Call & SMS Blocker" /> | **VCS Spam Call & SMS Blocker**<br/>`Truecaller Equivalent` | • Integrates directly with Android Telecom via `VexCallScreeningService` to silently drop spam calls before ringing.<br/>• 100% offline & private tracking of SMS Blocked, Calls, and Neutralized counts. | **Engine**: `VexCallScreeningService`<br/>**Latency**: Pre-Ring Drop<br/>**MITRE**: T1582 / Telecom Fraud |
| <img src="images/app_screens/vex_live_vcs_tiers.png" width="185" alt="VCS 3 Protection Tiers" /> | **VCS 3-Tier Protection Matrix**<br/>`Basic • Medium • Ultra` | • Selectable filtering levels: **Basic** (blacklists & 60s burst rate limiting), **Medium** (OTP flood interception, spoofed Caller ID & VoIP blocking), and **Ultra** automated lockdown. | **Engine**: SmsBomb & CallBomb Receivers<br/>**Latency**: < 5 ms Match<br/>**MITRE**: T1476 / Flood Mitigation |
| <img src="images/app_screens/vex_live_url_phishing.png" width="185" alt="URL Check & Phishing" /> | **URL Check & Phishing Analyzer**<br/>`85 / 100 CRITICAL Verdict` | • Analyzes IP hosts, suspicious TLDs (`.xyz`), typosquatting & shorteners.<br/>• Live sample flag of `https://paypal-security-update.xyz/login` with an `85 / 100 CRITICAL` risk rating. | **Engine**: UrlAnalyzer + ThreatEngine<br/>**Latency**: < 8 ms Heuristic<br/>**MITRE**: T1204.001 |
| <img src="images/app_screens/vex_live_apk_check.png" width="185" alt="APK & App Check" /> | **APK & App Trojan Inspector**<br/>`Pre-Install & Package Audit` | • Scans APKs from device storage and audits installed apps for trojans, dangerous manifests, and `SYSTEM_ALERT_WINDOW` overlay risks. | **Engine**: ApkAnalyzer + Drebin<br/>**Latency**: < 150 ms Parse<br/>**MITRE**: T1406 / T1636 |
| <img src="images/app_screens/vex_live_soc_dashboard.png" width="185" alt="SOC Dashboard" /> | **SOC Operations Dashboard**<br/>`289 Events • Live Telemetry` | • Real-time KPI command center monitoring Total Threats (`289`), Quarantine (`9`), Block, Warn, Safe (`221`), Blocked Actions (`9`), and Protected Devices (`1`). | **Engine**: SocRepository + Room<br/>**Latency**: 3s Live Poll<br/>**MITRE**: MITRE ATT&CK v14 |
| <img src="images/app_screens/vex_live_settings.png" width="185" alt="VEX Settings" /> | **Protection & USB / OTG Settings**<br/>`Autonomous Guard Policies` | • Controls hourly **Automatic Scanning**, on-install **APK Deep Scanning**, and always-on **USB / OTG Security** monitoring MTP/USB file transfers. | **Engine**: FileMonitor + UsbSecurityManager<br/>**Latency**: Always-On Daemon<br/>**MITRE**: T1091 |

---

## 🚀 Quick Start Guide

### Prerequisites
- **Python**: 3.10 or 3.11
- **Android Studio / JDK**: JDK 17 or JetBrains Runtime (JBR) 21
- **Android Device / Emulator**: Android 8.0+ (API 26+)

---

### Backend Setup (FastAPI & MesoNet)

1. Clone the repository:
   ```bash
   git clone https://github.com/cbagh0819-ctrl/VEX.git
   cd VEX/backend
   ```

2. Create and activate a Python virtual environment:
   ```bash
   python -m venv venv
   # On Windows:
   .\venv\Scripts\activate
   # On Linux/macOS:
   source venv/bin/activate
   ```

3. Install production dependencies:
   ```bash
   pip install -r requirements.txt
   ```

4. Start the backend server:
   ```bash
   uvicorn main:app --host 0.0.0.0 --port 8000
   ```

5. Access local endpoints:
   - **SOC Dashboard**: `http://127.0.0.1:8000/dashboard`
   - **Connect Portal**: `http://127.0.0.1:8000/connect`
   - **API Documentation**: `http://127.0.0.1:8000/docs`

---

### Android Client Build (Release APK)

1. Navigate to the repository root and configure local release signing (never commit keystores or credentials):
   ```bash
   cd VEX
   cp keystore.properties.example keystore.properties
   # Edit keystore.properties (gitignored) with your rotated keystore path, alias, and passwords
   # Or export VEX_KEYSTORE_PATH, VEX_STORE_PASSWORD, VEX_KEY_ALIAS, and VEX_KEY_PASSWORD
   ```

2. Build the signed production APK:
   ```bash
   # Windows PowerShell
   $env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.3\jbr"
   .\gradlew.bat assembleRelease --no-daemon
   ```

3. The generated release APK is located at:
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

4. Verify signature compliance (V2 & V3 required for Android 14 / MIUI package installers):
   ```bash
   apksigner verify --verbose --min-sdk-version 26 app/build/outputs/apk/release/app-release.apk
   ```

---

## 📡 API Reference Overview

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/ai/mesonet/live-frame` | Real-time MesoNet frame evaluation for active video call interception. |
| `POST` | `/ai/scan-video` | Non-blocking chunked streaming video deepfake detection. |
| `POST` | `/ai/gemma/evaluate` | Cloud-assisted Gemma 2 2B behavioral defense engine. |
| `POST` | `/events/` | High-throughput endpoint telemetry and incident ingestion. |
| `GET` | `/api/blocklist/check` | Sub-millisecond O(1) query for quarantined hashes, IPs, and domains. |
| `GET` | `/api/caller-id/lookup` | Fraudulent shortcode and predatory loan telephone registry lookup. |

---

## 🛡️ Cloud Deployment

The repository includes ready-to-use cloud infrastructure definitions:

- **Docker Container**: [`backend/Dockerfile`](backend/Dockerfile) builds a lightweight Debian image with all system graphics dependencies (`libgl1`, `libglib2.0-0`).
- **Render.com**: [`render.yaml`](render.yaml) enables zero-config deployment with managed healthchecks.
- **Hugging Face Spaces**: [`backend/README.md`](backend/README.md) allows 1-click Docker deployment on free GPU/CPU instances.

---

## 🔒 Security & MITRE ATT&CK Mapping

VEX systematically classifies all indicators according to the MITRE ATT&CK matrix:
- **T1512 (Camera Capture)**: Neutralized via Camera HAL decoy canary feeds.
- **T1204 (User Execution)**: Mitigated by deep link intent inspection and SMS phishing shields.
- **T1437 (Application Layer Protocol)**: Monitored through AdGuard encrypted DNS filtering.
- **T1636 (Protected User Data)**: Defended using the Drebin static permission classifier.

---

## 🤝 Contributors

| <a href="https://github.com/cbagh0819-ctrl"><img src="https://avatars.githubusercontent.com/u/235629004?s=100" width="72" alt="Chandan Bagh" /><br /><sub><b>Chandan Bagh</b></sub></a> | <a href="https://github.com/Ankit173"><img src="https://avatars.githubusercontent.com/u/71132438?s=100" width="72" alt="Ankit Mandi" /><br /><sub><b>Ankit Mandi</b></sub></a> | <a href="https://github.com/deepak-codex08"><img src="https://avatars.githubusercontent.com/u/348388221?s=100" width="72" alt="Deepak Dash" /><br /><sub><b>Deepak Dash</b></sub></a> |
| :---: | :---: | :---: |
| [@cbagh0819-ctrl](https://github.com/cbagh0819-ctrl)<br /><sub>Backend & Linux Attack Testing</sub> | [@Ankit173](https://github.com/Ankit173)<br /><sub>Team Lead & AI Architect</sub> | [@deepak-codex08](https://github.com/deepak-codex08)<br /><sub>Zero-Trust & Security Contributor</sub> |

See [CONTRIBUTORS.md](CONTRIBUTORS.md) for the complete contributor roster and faculty mentors.

---

## 📄 License
This project is open-source under the MIT License.
