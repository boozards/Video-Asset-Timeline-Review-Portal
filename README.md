# Cloud Video Ingest & Timeline Review Portal

A high-fidelity, full-stack collaborative video review and media asset management portal. This project is inspired by **Adobe Premiere Pro** and the **Adobe Video Cloud Services** infrastructure. It was built as a 1-day preparation project for the **Adobe Digital Video Audio (DVA) Software Engineer** role to demonstrate expertise in React, TypeScript, Spring Boot, Hibernate JPA, concurrent thread scheduling, and test automation.

---

## 🎨 Premium User Interface
The application features a modern, slate-dark HSL design system incorporating custom timelines, seek heads, real-time progress consoles, and glassmorphic panels.

---

## 🏗️ Technical Architecture & Workflow
The system coordinates an HTML5 media player client with a highly concurrent, asynchronous Spring Boot processing backend:

```mermaid
graph TD
    Client[React + TypeScript Client] -->|HTTP REST Requests| Controller[AssetController]
    Controller -->|Spring Data JPA| DB[(H2 Database)]
    Controller -->|ThreadPoolTaskExecutor| WorkflowService[WorkflowService]
    WorkflowService -->|Asynchronous @Async Task| Thread[Ingest Work Thread]
    Thread -->|Simulates Work & Progress %| DB
    Client -->|1-Sec Poll Updates| Controller
```

### Key Technical Patterns Highlighted:
1. **Asynchronous Processing (`@Async` & Concurrency)**: Demonstrates handling high-throughput cloud video operations (Thumbnail Extraction, Proxy Generation, and Speech-to-Text Transcription) running concurrently in a custom-configured thread pool.
2. **JPA Relationship Optimization**: Utilizes standard `@JsonIgnore` annotations in lazy-loaded (`ManyToOne`) Hibernate mappings to completely bypass JSON serialization conflicts and proxy exceptions.
3. **Resilience & Self-Healing Pipelines**: Implements automated error detection and recovery, allowing a user to recover a crashed cloud transcode task with a single-click `/retry` trigger that sanitizes database properties and boots fresh threads.
4. **Integration Testing**: Backed by full-context MockMvc integration tests verifying time-coded business bounding rules.

---

## 🛠️ Technology Stack
* **Frontend**: React 18, TypeScript, Vite, Vanilla CSS HSL design, Lucide React Icons.
* **Backend**: Java 17, Spring Boot 3.2.5, Spring Data JPA (Hibernate), H2 Database (in-memory).
* **Testing**: JUnit 5, Mockito, Spring Boot Test, MockMvc, AssertJ.

---

## 🚀 Setup & Execution Guide

### Prerequisites
Make sure you have the following installed on your Mac:
* **Node.js**: `v26.0.0+`
* **NPM**: `11.12.1+`
* **Java JDK**: `17` (configured in your shell)
* **Maven**: `3.9.16+`

---

### 1. Running the Spring Boot Backend
Navigate to the `backend` directory and start the Spring Boot application using Maven:

```bash
cd backend
mvn spring-boot:run -Dnet.bytebuddy.experimental=true
```
*Note: The `-Dnet.bytebuddy.experimental=true` flag enables experimental byte-code instrumentation support on bleeding-edge Java versions (e.g. Java 26) for Mockito tests and JPA operations.*

The backend will boot up an embedded Tomcat server listening at **`http://localhost:8080`**.

---

### 2. Running the React Frontend
Navigate to the `frontend` directory, install packages, and launch the Vite development server:

```bash
cd frontend
npm install
npm run dev
```

The Vite dev server will start running at **`http://localhost:5173`**.

---

## 🧪 Step-by-Step Testing Walkthrough

Open your browser and navigate to **`http://localhost:5173`**.

### Phase 1: Interactive Playback & Seek Marks
1. Select the **Sintel Cinematic Trailer** card from the left **Media Library** panel (it is pre-loaded and ready).
2. Press the **Play** button on the custom video controller overlay to begin playing.
3. Look at the seekbar timeline below the player. You will see **three glowing orange dots**. Hover your mouse over any of them to preview time-anchored reviews (e.g. *“footsteps slightly out of sync”*).
4. Click any dot on the timeline. The playhead handle will snap, and the video player will instantly jump to that exact frame.
5. In the right **Review Comments** log, click any time anchor tag (e.g., `00:12`). The video playhead will seek instantly to `12.2` seconds.

### Phase 2: Add Real-Time Annotations
1. Pause the video at any timestamp you choose (e.g., `00:30`).
2. In the **Review Comments** panel at the bottom right, enter your name (*“Lead Producer”*) and type a note (*“Color balance is too warm here”*).
3. Click the **Add** button.
4. A **fourth orange dot** will instantly appear on the timeline track at `30s`, and your comment will join the chronologically-sorted review log.

### Phase 3: Project Ingestion & Concurrency
1. Click **New Asset Project** at the top right of the application header.
2. Input a project name (e.g., *“Marketing Promo”*), add a description, and select the **“Creative Cloud Joyride Intro (15s MP4)”** from the dropdown.
3. Click **Create & Ingest**.
4. The project joins the sidebar list with an orange `PROCESSING` badge, and the **DVA Cloud Orchestrator** panel at the bottom right wakes up.
5. Watch live, multi-stage progress bars advance:
   * *Thumbnail Extraction* (completes in ~2s)
   * *Edit Proxy Generation* (completes in ~4s)
   * *Speech-to-Text Subtitles* (completes in ~5s)
6. Once complete, the project status changes to `READY`, the thumbnail renders, and the video unlocks for review!

### Phase 4: simulated Pipeline Failure & Recovery
1. Click **New Asset Project** again.
2. In the description input field, make sure to type the word **`fail`** (e.g., *“Force pipeline network fail here”*).
3. Click **Create & Ingest**.
4. Watch the progress logs. The first two stages will succeed, but when *Speech-to-Text Subtitles* begins, the backend will trigger a mock node crash.
5. The player pane will turn red, showing a *"Ingest Pipeline Failed"* error. The log prints a crashed status.
6. Click **Recover & Retry Pipeline**. The server automatically strips `"fail"` from the description, cleans up database logs, resets the status, and boots fresh concurrent threads which now compile and complete successfully!

---

## 🛢️ Inspecting the Database Console
Since H2 is running as an in-memory database, you can log in to check tables dynamically:
1. Go to **`http://localhost:8080/h2-console`** in a browser tab.
2. Set the JDBC URL to: **`jdbc:h2:mem:reviewportaldb`**.
3. Leave the password blank and click **Connect**.
4. You can run standard SQL queries to view schema structures and logs:
   ```sql
   SELECT * FROM VIDEO_ASSETS;
   SELECT * FROM COMMENTS;
   SELECT * FROM WORKFLOW_TASKS;
   ```

