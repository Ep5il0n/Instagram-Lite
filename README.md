# InstaLite Web Application

A small Instagram-style app to demo full-stack skills. Spring Boot backend, React/TypeScript frontend. Images are stored on disk, metadata in H2, and new posts show up live on the feed via WebSocket.

## What it does

- `GET /api/images` — returns the feed from H2, newest first (currently app preloads some random images)
- `POST /api/images` — uploads an image with a title and tag, saves it, and broadcasts it
- Uploaded images are stored on disk and served back as normal URLs
- New posts are pushed to all connected clients over WebSocket

## How it works

Frontend loads the feed with `GET /api/images` on page load. On upload, it sends a multipart request to `POST /api/images`. The backend saves the file to disk, writes the metadata to H2, and returns the public URL. Spring serves `/uploads/` as a static folder.

After saving a post, the backend broadcasts it over WebSocket to `/topic/image-posts`. The frontend is subscribed and adds the new post to the feed directly, no refresh needed. A small toast also shows when a new post comes in.

## Design decisions

- Image files go on disk, not in H2 — only the public URL is saved in the DB
- H2 for local dev — no setup needed
- STOMP over WebSocket for topic-based broadcasting
- Frontend has a simple in-memory cache (10s TTL) to cut down on refetching
- Frontend is a separate Docker image so this backend repo stays portable

## Running it locally

Needs Java 17 and Maven 3.9+ (or use the wrapper).

```bash
./mvnw spring-boot:run
```

Runs on `http://localhost:8080`.

- API: `http://localhost:8080/api/images`
- Uploaded files: `http://localhost:8080/uploads/<file-name>`
- WebSocket: `http://localhost:8080/ws`
- H2 console: `http://localhost:8080/h2-console`

## Running with Docker

```bash
docker compose up --build
```

Builds the backend, pulls the frontend image (`ashoumik/instagram-lite-frontend:latest`), mounts `./uploads` on the host, exposes frontend on `:3000` and backend on `:8080`.

## API

### `GET /api/images`

```json
[
  {
    "id": "1",
    "imageUrl": "http://localhost:8080/uploads/abc123.png",
    "title": "Morning light",
    "tag": "nature",
    "createdAt": "2026-08-23T10:15:00Z"
  }
]
```

### `POST /api/images`

Multipart upload — `file`, `title`, `tag` required.

```bash
curl -X POST http://localhost:8080/api/images \
-F "file=@/path/to/photo.jpg" \
-F "title=Weekend walk" \
-F "tag=travel"
```

### WebSocket `/ws`

Connect with SockJS, subscribe to `/topic/image-posts`.

## What's next

- Uploads are synchronous right now — add an in-memory queue first (Blocking queue), RabbitMQ later for scale
- No pagination on `GET /api/images` yet — needed for infinite scroll
- Image resizing is ad-hoc — plan to use a proper library
- No backend tests yet — frontend has some, backend needs integration tests
