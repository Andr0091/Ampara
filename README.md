# Ampara

**A voice-first, offline-capable personal assistant built for elderly users and people with disabilities.**

![Platform](https://img.shields.io/badge/platform-Android-brightgreen)
![Language](https://img.shields.io/badge/language-Kotlin-blueviolet)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)
![License](https://img.shields.io/badge/license-PolyForm%20Noncommercial-blue)
![Status](https://img.shields.io/badge/status-in%20development-yellow)

> 📌 **This is a showcase repository.** It exists so people can read and evaluate the Ampara codebase. The complete, production project lives in a private repository. See [License & Commercial Use](#license--commercial-use) below if you're interested in implementing Ampara for your organization.

---

## About Ampara

Ampara is a mobile assistant designed to promote digital inclusion and everyday autonomy for elderly people and people with disabilities (physical, visual, or cognitive). It helps with the two things that are hardest to keep track of alone: **medication and appointment routines**, and **understanding how to use the app itself** — through a built-in AI voice assistant, Ara.

### Why this matters

Brazil's elderly population is growing steadily, and according to the 2022 IBGE Census, the country has approximately 14.4 million people with disabilities — about 7.3% of the population aged two and older, with a significant share related to visual and hearing limitations. Ampara was designed directly from real difficulties observed in the founder's own family and social circle: forgetting medication times, losing track of appointments, and struggling with interfaces that were never built with accessibility in mind.

Ampara treats accessibility as the foundation of the product, not an add-on: every screen is designed around WCAG guidelines and Brazil's Lei Brasileira de Inclusão (Lei nº 13.146/2015), and Kotlin/Jetpack Compose was chosen specifically because it supports native TalkBack screen-reader behavior — something a cross-platform framework couldn't guarantee.

---

## Key Features

- **Ara — AI Voice Assistant**: Understands natural language to create reminders (extracting name, time, and dosage automatically) and answers questions about the user's routine and the app itself.
- **Routine & Medication Reminders**: Scheduled sound/visual reminders for medication and appointments, with a simple "I took it" confirmation flow that prevents accidental double-dosing.
- **Voice-Driven Navigation**: Core actions — scheduling, confirming, and asking questions — can be done entirely by voice.
- **Adaptive Accessibility Profiles**: Font size, contrast, and layout complexity automatically adapt to the user's chosen profile (Elderly / Low Vision, Hearing Impaired), and can be adjusted by the user or remotely by a linked caregiver.
- **Smart Daily Briefing**: A context-aware summary greets the user based on time of day and what's actually still pending — and automatically defers to TalkBack when it's active, instead of talking over it.
- **Routine History**: A clear log of completed, late, and missed tasks.
- **Support Network**: Trusted contacts can be linked to receive alerts or view the user's agenda, without ever taking control away from the primary user. A high-privilege "Primary Caregiver" role requires secure in-person pairing (QR/numeric code) specifically to prevent remote social-engineering scams.
- **Straightforward Authentication**: Account creation and login built with future local biometric support in mind.

---

## Accessibility Commitment

Accessibility isn't a checklist item in Ampara — it drives architectural decisions:

- WCAG-verified color palette for both light and dark modes
- Atkinson Hyperlegible Next typeface, chosen for legibility
- A `FontScale` multiplier tied to the user's accessibility profile, applied consistently across every screen
- Native Android TalkBack support (a core reason Kotlin was chosen over cross-platform frameworks)
- Large touch targets and low-cognitive-load layouts, aligned with Brazil's Lei nº 10.098/2000 and Lei nº 13.146/2015

---

## Tech Stack

| Layer | Technology |
|---|---|
| Mobile app | Kotlin + Jetpack Compose |
| Local storage | Room (offline-first) |
| Backend / database |  (PostgreSQL, Auth, Row-Level Security) |
| AI / NLP layer | Python API |
| Planned | iOS version in Swift |

## Architecture

Ampara is **offline-first for its core routine features** and **online for AI**:

```
UI (Jetpack Compose)
      ↓
ViewModel
      ↓
Repository  ──────────────►  Room (local SQLite) — reminders, check-ins, always available
      │
      └────────────────────► Supabase (Auth, sync, support network, RLS-protected data)
                                     ↑
                            Python API (Ara — NLP, entity extraction, conversation)
```

- Reminder scheduling and check-ins run entirely offline using Android's `AlarmManager`/`WorkManager`, so medication alerts never depend on connectivity.
- Ara's natural-language understanding requires an internet connection, since it's served by the Python API layer — the app clearly signals this state to the user (e.g. "Ara is thinking...") rather than appearing frozen.
- The UI never talks to Room or Supabase directly — everything passes through a Repository layer, which keeps the door open for future sync strategies without touching the UI code.

## Data Privacy & Security

- Explicit, on-screen LGPD consent is required before any audio is ever captured.
- All rows in Supabase are protected with Row-Level Security — users can only ever read their own data, and caregivers only get read access to what they've been explicitly granted.
- Traffic between the app, the Python API, and Supabase runs exclusively over HTTPS/WSS.
- Users have a built-in path to logical/physical account deletion ("right to be forgotten").

---

## Project Status

Ampara is under active development. Of 19 planned screens across authentication, onboarding, core features, support network, and profile/settings, the following are implemented:

- ✅ Login, Sign Up, Password Recovery
- ✅ Onboarding (3-step flow)
- ✅ Home
- ✅ Chat with Ara
- ✅ Terms of Use
- ✅ Pairing Code (support network)

Remaining screens (reminders management, support network management, profile/settings, and more) are in progress.

## Roadmap

- [ ] Complete remaining visual screens
- [ ] ViewModel / backend integration layer
- [ ] iOS version (Swift)

---

## License & Commercial Use

This repository is released under the **[PolyForm Noncommercial License 1.0.0](https://polyformproject.org/licenses/noncommercial/1.0.0)**. In short: you're welcome to read, run, and study this code for **noncommercial purposes**. Commercial use, resale, or deployment of this code (or a product substantially based on it) is not permitted under this license.

**Interested in implementing Ampara for your company or organization?** This showcase reflects only part of the full project. Reach out and let's talk about a commercial license:

- 📧 [your.email@example.com]
- 💼 [LinkedIn / portfolio link]

---

*Ampara is developed by [Your Name], with a foundation in academic and social research on digital accessibility for elderly people and people with disabilities in Brazil.*
