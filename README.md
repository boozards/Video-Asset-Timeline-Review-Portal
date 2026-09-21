# Video Review Portal

A collaborative video review and media asset ingestion service built with Spring Boot 3 and React 19. Designed for media workflows requiring frame-accurate review markers, asynchronous transcode pipelines, and background job orchestration.

---

## Overview

When a user uploads a video, the service accepts the file stream, registers the asset record, and immediately hands off processing to a background execution pool. The ingest workflow executes three tasks concurrently:

1. **Keyframe Extraction**: Spawns an `ffmpeg` process to extract a thumbnail at the 1-second timestamp.
2. **Proxy Transcoding**: Generates a web-optimized 720p H.264 proxy stream for smooth browser playback.
3. **Audio Transcription**: Prepares the audio track for downstream speech-to-text processing.

Reviewers can scrub the timeline, leave frame-anchored notes, and track active ingest tasks in real time.

---

## System Architecture

```mermaid
sequenceDiagram
    autonumber
    actor Client as React Client (Vite)
    participant API as AssetController
    participant Service as AssetService
    participant Store as StorageService
    participant Workflow as WorkflowService (@Async)
    participant FFmpeg as FFmpeg Process
    participant DB as H2 Database

    Client->>API: POST /api/assets (multipart video)
    API->>Service: createAsset(file, name, desc)
    Service->>Store: uploadFile(file, key)
    Store-->>Service: Return file path
    Service->>DB: Save VideoAsset (Status: PENDING)
    Service->>Workflow: executeIngestWorkflow(id, key)
    API-->>Client: 201 Created (AssetResponse)

    note over Workflow,FFmpeg: Background Worker Pool (DvaCloudWorker)
    Workflow->>DB: Create tasks (THUMBNAIL, PROXY, TRANSCRIPTION)
    Workflow->>FFmpeg: ffmpeg -ss 00:00:01 -vframes 1 (thumbnail)
    FFmpeg-->>Workflow: thumb.jpg
    Workflow->>FFmpeg: ffmpeg -vf scale=-2:720 -c:v libx264 (proxy)
    FFmpeg-->>Workflow: proxy.mp4
    Workflow->>DB: Update VideoAsset (Status: READY)

    loop Polling Status
        Client->>API: GET /api/assets/{id}/tasks
        API-->>Client: 200 OK (List<WorkflowTaskResponse>)
    end
```

---

## Tech Stack

### Backend
- **Java 17 & Spring Boot 3.2.5**
- **Spring Data JPA & Hibernate 6**: Schema mapping, lazy-loaded child collections, and transactional persistence.
- **Java 17 Records**: Immutable request/response DTOs (`AssetResponse`, `CommentResponse`, `WorkflowTaskResponse`, `CreateCommentRequest`).
- **Asynchronous Execution**: Custom `ThreadPoolTaskExecutor` (`DvaCloudWorker-`) with bounded thread queues for heavy media tasks.
- **Subprocess Integration**: Java `ProcessBuilder` invoking native `ffmpeg` for transcoding and keyframe capture.
- **In-Memory H2 Database**: Local SQL storage with web console support.
- **Testing**: JUnit 5, Mockito, Spring MockMvc integration tests.

### Frontend
- **React 19 & TypeScript**: Component-based UI with strict type contracts.
- **Vite 8**: Development server with API proxy and fast production bundling directly into Spring Boot static resources.
- **HTML5 Video API**: Custom time scrubbing, playhead tracking, and timecode synchronization.
- **Lucide React**: Clean SVG iconography.
- **CSS Tokens**: Dark-slate design system with glassmorphic review panels.

---

## Repository Layout

```
.
├── pom.xml                               # Root Maven build file
├── Dockerfile                            # Multi-stage full-stack container build
├── docker-compose.yml                    # Single-container deployment configuration
├── scripts/
│   └── start-dev.sh                      # Development launcher (Spring Boot + Vite)
└── src/
    ├── main/
    │   ├── java/com/adobe/dva/reviewportal/
    │   │   ├── config/                   # Async, Web MVC, and storage property configurations
    │   │   ├── controller/               # REST API controllers and @RestControllerAdvice
    │   │   ├── dto/                      # Java 17 records for API contracts
    │   │   ├── exception/                # Domain-specific exceptions
    │   │   ├── model/                    # JPA entities (VideoAsset, Comment, WorkflowTask)
    │   │   ├── repository/               # Spring Data JPA repositories
    │   │   ├── service/                  # Business service interfaces and implementations
    │   │   └── bootstrap/                # Sample test data seeder
    │   ├── resources/
    │   │   ├── application.properties    # Server and upload configuration
    │   │   └── static/                   # Production-compiled React frontend
    │   └── frontend/                     # React application source
    │       ├── src/
    │       │   ├── api/                  # Typed fetch client and asset API service
    │       │   ├── components/           # UI components (player, timeline, comments, workflow)
    │       │   ├── hooks/                # Custom React hooks (useAssets, useComments, useVideoPlayer)
    │       │   ├── types/                # Domain TypeScript interfaces
    │       │   ├── utils/                # Timecode formatting utilities
    │       │   └── App.tsx               # Root application view
    │       ├── package.json
    │       └── vite.config.ts            # Build configuration (outputs to ../resources/static)
    └── test/
        └── java/com/adobe/dva/reviewportal/
            └── controller/               # Spring MockMvc integration test suite
```

---

## Getting Started

### Prerequisites
- **Java JDK 17+**
- **Node.js 18+** & **npm**
- **Maven 3.9+**
- **FFmpeg** installed and accessible on your `PATH`:
  ```bash
  # macOS
  brew install ffmpeg

  # Ubuntu/Debian
  sudo apt install ffmpeg
  ```

---

### Running the Application

#### Option 1: Full-Stack Single Process (Recommended)
Spring Boot automatically serves the compiled React application from `src/main/resources/static/`:

```bash
mvn spring-boot:run -Dnet.bytebuddy.experimental=true
```

Access the application at: **`http://localhost:8080`**

#### Option 2: Development Mode (Vite HMR on 5173 + API on 8080)
Use the included helper script to start both services with hot-reload enabled:

```bash
./scripts/start-dev.sh
```

- Frontend (Vite): `http://localhost:5173`
- Backend API: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:reviewportaldb`)

#### Option 3: Docker
Build and run the containerized application:

```bash
docker compose up --build
```

---

## API Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/assets` | Returns all video asset projects |
| `GET` | `/api/assets/{id}` | Retrieves a specific asset by ID |
| `POST` | `/api/assets` | Uploads a video file and triggers the background ingest pipeline |
| `GET` | `/api/assets/{id}/comments` | Returns time-anchored review notes for an asset |
| `POST` | `/api/assets/{id}/comments` | Adds a review comment at a specific timestamp |
| `GET` | `/api/assets/{id}/tasks` | Returns the background transcode tasks and progress percentages |
| `POST` | `/api/assets/{id}/retry` | Resets a failed pipeline and retries background tasks |

---

## Testing

Run the backend integration test suite with Maven:

```bash
mvn test
```

The test suite uses Spring `MockMvc` to verify:
- Bounding logic on comment timestamps (clamping out-of-range values to video duration or `0.0`).
- Error handling and structured JSON responses for missing resources.
- Multipart video upload handling and initial asset state persistence.
