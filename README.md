# Cloud Video Ingest & Real-Time Collaborative Timeline

## Executive Tech Summary
An engineered collaborative video asset platform replicating **Adobe Premiere Pro workflows** via **high-performance, real-time, frame-accurate UI rendering** coupled with **asynchronous background orchestration**. Built for high-throughput media ingest, this architecture separates interactive media playback from CPU-bound transcoding, frame extraction, and automated audio-to-text pipelines.

- **Frontend**: Frame-accurate interactive playback, custom HTML5 seek canvas, HSL token design system in React 18 / TypeScript / Vite.
- **Backend**: Concurrent multi-stage processing pipeline on Java 17 / Spring Boot 3.2, managed by customized execution boundaries and JPA persistent state machines.

---

## Speech-to-Text & Asynchronous Ingest Pipeline

When a media asset is uploaded via `multipart/form-data`, the API controller registers the payload in local cloud storage and immediately returns an HTTP non-blocking response without stalling the calling thread. The ingestion pipeline runs as a multi-stage background finite state machine via Spring's `@Async` architecture.

```
+-------------------+      +-------------------------------------------------------------+
|   Main API Thread | ---> |                  ThreadPoolTaskExecutor                     |
|  (Non-Blocking)   |      |  [Core Pool: 5 | Max Pool: 10 | Queue: 25 | Prefix: Dva-]  |
+-------------------+      +-------------------------------------------------------------+
                                      |                      |                     |
                                      v                      v                     v
                             [Thumbnail Extraction]   [Proxy Generation]   [Speech-to-Text]
                                 (FFmpeg Native)        (H.264 Ultrafast)     (Transcript)
```

### Architectural Highlights
- **Custom Execution Thread Pool**: Rather than relying on default system thread pools, `AsyncConfig` provisions a dedicated `ThreadPoolTaskExecutor` (`DvaCloudWorker-`) with configured core pool boundaries (5 cores, expandable to 10 threads, queue capacity 25) to isolate computationally heavy I/O and multimedia processing from the REST handling layer.
- **Concurrent Ingestion & Transcoding**: `WorkflowService.executeIngestWorkflow()` decomposes video ingest into three parallel domain operations running inside transactional boundaries:
  1. **Thumbnail Extraction**: Executes native `ProcessBuilder` OS processes invoking `ffmpeg -vframes 1` at keyframe boundaries (`00:00:01.000`) for instant visual indexing.
  2. **Proxy Generation**: Transcodes high-bitrate source video to lightweight web-streaming editing proxies (`libx264`, `ultrafast` preset, scale 720p) via zero-copy native I/O stream piping.
  3. **Speech-to-Text Audio Transcription**: Processes audio tracks asynchronously for natural language transcription generation, decoupling automated audio speech-to-text workflows from streaming playback.
- **Self-Healing Transcode State Machine**: Tracks step-by-step lifecycle phases (`PENDING`, `RUNNING`, `COMPLETED`, `FAILED`) per task. A dedicated REST `/retry` endpoint clears transactional error log states and cleanly reschedules worker threads without data duplication if upstream nodes crash during rendering.

---

## Code Path & Architecture Highlights

### Key Core Files
The following repository structural routing table provides direct file paths for immediate technical review of the asynchronous media processing architecture and UI interaction layer:

| Component / Layer | File Path | Engineering Role & Architecture Highlights |
| :--- | :--- | :--- |
| **Worker Thread Pool Config** | `src/main/java/com/adobe/dva/reviewportal/config/AsyncConfig.java` | Defines the customized `ThreadPoolTaskExecutor` provisioning bounded concurrency (`DvaCloudWorker-` prefix) for CPU-bound tasks. |
| **Asynchronous Orchestrator** | `src/main/java/com/adobe/dva/reviewportal/service/impl/WorkflowServiceImpl.java` | Handles `@Async @Transactional` multi-task ingestion, invoking native FFmpeg `ProcessBuilder` rendering and audio transcription processing. |
| **REST Media Controller** | `src/main/java/com/adobe/dva/reviewportal/controller/AssetController.java` | Receives multipart binary streams, delegates to service contracts, and returns decoupled API DTOs. |
| **Global Error Handling** | `src/main/java/com/adobe/dva/reviewportal/controller/GlobalExceptionHandler.java` | Centralized `@RestControllerAdvice` mapping domain exceptions and upload limits into structured `ApiErrorResponse` JSON. |
| **Storage Service Layer** | `src/main/java/com/adobe/dva/reviewportal/service/impl/LocalMockStorageServiceImpl.java` | Decoupled local storage abstraction interfacing via dynamic HTTP resource paths (mirrors AWS S3 presigned asset distribution). |
| **Domain Services** | `src/main/java/com/adobe/dva/reviewportal/service/impl/AssetServiceImpl.java` & `CommentServiceImpl.java` | Encapsulates business logic, DTO transformations, timestamp boundary validations, and transactional state updates. |
| **JPA Domain Entities** | `src/main/java/com/adobe/dva/reviewportal/model/WorkflowTask.java` & `VideoAsset.java` | Persistent domain state models implementing serialization-safe lazy relationships via explicit `@JsonIgnore` proxy shielding. |
| **Frontend Composition** | `src/main/frontend/src/App.tsx` & `src/main/frontend/src/components/` | High-fidelity modular React TypeScript architecture with dedicated hooks (`useVideoPlayer`, `useWorkflowPolling`), timeline canvas, and comment panels. |
| **Integration Boundaries** | `src/test/java/com/adobe/dva/reviewportal/controller/AssetControllerTest.java` | MockMvc test harness executing test suites over time-coded boundary clamps, DTO contracts, and mocked workflow thread isolation. |

### End-to-End Throughput Architecture

```mermaid
sequenceDiagram
    autonumber
    actor User as Client (React / TypeScript)
    participant API as REST Controller (AssetController)
    participant Store as Storage Service (Local / S3)
    participant Pool as Thread Pool (DvaCloudWorker)
    participant FFmpeg as ProcessBuilder (FFmpeg / Audio)
    participant DB as JPA Data Store (H2 / Hibernate)

    User->>API: POST /api/assets (multipart/form-data video.mp4)
    API->>Store: Write physical binary stream to disk / bucket
    Store-->>API: Return local reference URL / File Key
    API->>DB: Persist VideoAsset (Status: PROCESSING)
    API->>Pool: Spawn executeIngestWorkflow(id, fileKey) via @Async
    API-->>User: HTTP 200 OK (Immediate non-blocking return)
    
    note over Pool,FFmpeg: Concurrent Workers Run Asynchronously
    Pool->>DB: Register Tasks: THUMBNAIL, PROXY, AUDIO_TRANSCRIPTION (Status: RUNNING)
    Pool->>FFmpeg: Fork Process (ffmpeg -i video.mp4 -ss 00:00:01 -vframes 1)
    FFmpeg-->>Pool: Return generated thumbnail frame (.jpg)
    Pool->>FFmpeg: Fork Process (ffmpeg -i video.mp4 -vf scale=-2:720 -c:v libx264)
    FFmpeg-->>Pool: Return streamable edit proxy (.mp4)
    Pool->>FFmpeg: Process Audio Track -> Speech-to-Text Transcription
    FFmpeg-->>Pool: Complete automated vocal transcription
    
    Pool->>DB: Update Tasks (Status: COMPLETED) & Asset (Status: READY)
    loop Asynchronous UI Polling / Status Refresh
        User->>API: GET /api/assets/{id}
        API->>DB: Fetch asset metadata & task states
        DB-->>User: Return updated JSON payload (Status: READY + urls)
    end
    
    User->>User: Render Interactive Seekable Timeline & Review Annotations
```

---

## Performance & ORM Optimizations

Real-time interactive media collaboration requires sub-millisecond REST queries and non-blocking database transactions during high-frequency client polling and video time-scrubbing.

### JPA Serialization Defenses & Lazy Loading
- **Proxy Shielding (`@JsonIgnore` + Lazy Fetch)**: In bidirectional domain hierarchies (e.g., `VideoAsset` 1:N `WorkflowTask` and 1:N `Comment`), direct serialization via Jackson typically causes recursive infinite loops or triggers expensive lazy initialization exceptions on uninitialized Hibernate proxies.
- **Overhead Elimination**: By marking child entity backreferences (`WorkflowTask.videoAsset`, `Comment.videoAsset`) with `@JsonIgnore` alongside explicit `FetchType.LAZY`, the server eliminates downstream serialization bloat and prevents redundant N+1 query proliferation during frequent polling cycles.
- **Time-Coded Boundary Enforcement**: Review notes persist timestamps (`timestampInSeconds`) as high-precision floating point parameters mapped directly to HTML5 media controller playback offset states, enabling zero-latency seekhead snapping across frame increments.

### Automated Test Boundaries & Concurrency Isolation
- **MockMvc Spring Boot Test Integration**: Verified through complete transaction lifecycle suites (`AssetControllerTest`) running within `@Transactional` rollback boundaries to ensure state cleanliness across sequential executions.
- **Workflow Isolation**: The asynchronous execution pipeline is cleanly abstracted and injected as `@MockBean WorkflowService` within web layer test invocations. This decouples physical multimedia rendering I/O from REST controller logic, guaranteeing predictable, fast CI test execution while validating tight boundary bounding rules (e.g., automatically clamping out-of-bounds timestamps to exact video duration ceilings or zero floors).

---

## Setup & Execution Guide

### System Prerequisites
- **Node.js**: `v26.0+` & **NPM**: `v11.12+`
- **Java JDK**: `17+`
- **Maven**: `3.9+`
- **FFmpeg**: Configured in native `PATH` for subprocess media rendering (`brew install ffmpeg`).

### Booting Services

**1. Launch via All-In-One Dev Script:**
```bash
./scripts/start-dev.sh
```

**2. Launch via Docker Compose (Containerized Production Simulation):**
```bash
docker compose up --build
```

**3. Launch Manually:**
```bash
# Option A: Run Full-Stack Spring Boot App (API + Bundled UI on Port 8080)
mvn spring-boot:run -Dnet.bytebuddy.experimental=true

# Option B: Run Frontend with Vite HMR (Port 5173 with proxy to 8080)
cd src/main/frontend && npm run dev
```

### Database Inspection (In-Memory H2 SQL Console)
- Access UI: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:reviewportaldb`
- Core Tables: `VIDEO_ASSETS`, `WORKFLOW_TASKS`, `COMMENTS`
```sql
SELECT * FROM VIDEO_ASSETS;
SELECT * FROM COMMENTS;
SELECT * FROM WORKFLOW_TASKS;
```
