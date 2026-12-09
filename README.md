# FarmCare — Pesticide Usage Advisory and Farming Awareness Organic System

A modern, responsive agricultural technology web application built with **Java 21**, **Spring Boot 3**, **Vaadin 24**, **Spring Security**, **Spring Data JPA**, and **MySQL**.

## Features & Pages

1. **Home Page (`/`)** — Public landing page with navigation bar, hero section, feature cards, benefits, farming awareness preview, and footer.
2. **Login Page (`/login`)** — Validated authentication with password reveal toggle, remember-me option, forgot-password dialog, and role-based redirect.
3. **Farmer Registration (`/register`)** — Full farmer onboarding form connected to `UserService`.
4. **Farmer Dashboard (`/dashboard`)** — Overview KPI cards, quick actions, profile summary, farming tip of the day, organic awareness, and recent activity feed.
5. **Crop Information (`/crops`)** — Searchable crop catalog (Rice, Tomato, Cotton, Wheat, Potato, Chilli) with category filters and cultivation detail dialogs.
6. **Pest Information (`/pests`)** — Crop-filtered pest directory with symptoms, damage info, and preventive strategies.
7. **Pesticide Usage Advisory (`/advisory`)** — Cascading Crop & Pest advisory search with mandatory safety warning banner, label instructions, PPE, storage/disposal, waiting period (PHI/REI), and bookmarking. Demonstration entries are explicitly labelled as unverified placeholders.
8. **Organic Farming Solutions (`/organic`)** — Neem-based management, composting, crop rotation, intercropping, biological control, natural prevention, and soil health management.
9. **Farming Awareness (`/awareness`)** — Articles on organic transition, soil conservation, water conservation, sustainable agriculture, pesticide safety, and seasonal tips.
10. **Farmer Profile (`/profile`)** — View/edit farmer details, manage saved advisories & saved Plant Doctor scans, and end session via logout.
11. **Admin Dashboard (`/admin`)** — Role-restricted (`ADMIN`) console with live statistics and full Add/View/Edit/Delete management across Crops, Pests, Advisories, Organic Solutions, and Awareness Articles.
12. **FarmCare AI Plant Doctor (`/plant-doctor`)** — Live camera capture & photo upload (JPG/JPEG/PNG/WEBP), secure backend AI vision screening, organic solution integration, verified local chemical safety checks, PDF report export, scan history, and AgriVoice handoff.
13. **AgriVoice (`Ask AgriVoice` floating assistant on every page)** — Multilingual voice & text farming assistant (English, Kannada, Hindi, Telugu, Tamil, Malayalam, Marathi, Bengali) with automatic language detection, waveform visualization, spoken audio playback (Pause/Resume/Stop/Replay), voice navigation, and Plant Doctor scan context awareness.

## AI & Voice Environment Variables

Set these server-side environment variables before starting the application (keys are never exposed to the browser):

- `FARMCARE_AI_API_KEY` — Required for AI Plant Doctor image analysis and AgriVoice multilingual AI responses/audio transcription.
- `FARMCARE_AI_PROVIDER` — Optional: `gemini` (default) or `openai`.
- `FARMCARE_AI_MODEL` — Optional: e.g., `gemini-2.5-flash` (default) or `gpt-4o-mini`.
- `FARMCARE_GOOGLE_SPEECH_API_KEY` — Optional: Google Cloud Speech-to-Text & Text-to-Speech key for cloud audio synthesis across all 8 languages.

## Prerequisites

- **JDK 21**
- **Apache Maven 3.9+**
- **MySQL 8+** (or use the included `dev` H2 in-memory profile for instant testing)

## Running the Project

### Option 1: With MySQL (Default)
Update `src/main/resources/application.properties` with your MySQL username and password if different from `root` / `root`, then run:

```bash
mvn spring-boot:run
```

### Option 2: Quick Run Without MySQL (Embedded H2 Profile)
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

Open `http://localhost:8080` in your browser.

## Demo Accounts (Seeded Automatically)

- **Farmer:** `farmer@farmcare.org` / `Farmer@123`
- **Admin:** `admin@farmcare.org` / `Admin@123`
