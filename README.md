# FindIt - Lost & Found Portal

FindIt is a complete Spring Boot lost-and-found management platform built with Java 21, Thymeleaf, Spring Security and Spring Data MongoDB.

## Technology
- Java 21
- Spring Boot 3.4, Spring MVC, Spring Security
- Spring Data MongoDB
- Thymeleaf and Bootstrap 5
- MongoDB Atlas (or local MongoDB for development)
- Maven
- BCrypt password hashing

## Prerequisites
- JDK 21+
- Maven 3.9+
- MongoDB 6+ or a MongoDB Atlas cluster

## Project structure
The application follows MVC under `src/main/java/com/findit` with controllers, DTOs, services, repositories, entities and exception handling. UI templates are in `src/main/resources/templates` and static assets in `src/main/resources/static`.

## MongoDB configuration

The app uses MongoDB in every profile. Configure these environment variables before starting it:

| Variable | Purpose |
| --- | --- |
| `MONGODB_URI` | Optional MongoDB connection string; takes precedence over the host fallback |
| `MONGODB_HOST` | Atlas cluster hostname used when `MONGODB_URI` is not set |
| `MONGODB_DATABASE` | Database name to use with the connection string (defaults to `nimishae07_db_user`) |
| `MONGODB_USERNAME` | MongoDB database username |
| `MONGODB_PASSWORD` | MongoDB database password; keep it in an environment secret |
| `ADMIN_EMAIL` | Optional email for the first administrator |
| `ADMIN_PASSWORD` | Optional strong password for the first administrator |

When using `MONGODB_URI`, keep credentials out of the URI and provide them through `MONGODB_USERNAME` and `MONGODB_PASSWORD`; set `MONGODB_DATABASE` separately, even if the URI has no database path. Otherwise, the application composes a connection string from `MONGODB_HOST` and `MONGODB_DATABASE`. For local development, set these values in your shell or IDE environment; do not commit them to a properties file.

Example PowerShell setup (replace placeholders locally; never commit real credentials):
```powershell
$env:MONGODB_URI="mongodb+srv://cluster0.example.mongodb.net/findit?authSource=admin&retryWrites=true&w=majority"
$env:MONGODB_DATABASE="findit"
$env:MONGODB_USERNAME="your-database-user"
$env:MONGODB_PASSWORD="your-rotated-database-password"
mvn spring-boot:run
```

MongoDB starts with a clean database. Existing H2/MySQL data is not automatically migrated. Item records embed photo metadata and fingerprints, while image bytes are stored in MongoDB GridFS. Other collections store references to user/item records. A MongoDB sequence collection preserves the app’s existing numeric IDs.

## Run locally
```powershell
mvn spring-boot:run
```
Open `http://localhost:8080`.


## Vercel deployment

The project is configured for Vercel's **Container Runtime (Beta)** using [Dockerfile.vercel](./Dockerfile.vercel). This runs the Java server as a container; Vercel's standard static-site deployment cannot run Spring Boot.

Before deploying, provision a network-accessible MongoDB Atlas database and set these Production environment variables in the Vercel project settings:

| Variable | Value |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `vercel` |
| `MONGODB_URI` | MongoDB Atlas connection string |
| `MONGODB_DATABASE` | Target database name |
| `MONGODB_USERNAME` | MongoDB database user |
| `MONGODB_PASSWORD` | MongoDB password (Vercel secret) |
| `ADMIN_EMAIL` | Email for the first administrator |
| `ADMIN_PASSWORD` | Unique, strong administrator password |

Then install/authenticate the Vercel CLI and deploy from the project root:

```powershell
npm install --global vercel
vercel login
vercel deploy --prod
```

The container runtime is in Beta. MongoDB Atlas persists both application records and image bytes through GridFS. Vercel credentials and database secrets are intentionally not embedded in this repository.

## Render deployment

The Render Blueprint in [render.yaml](./render.yaml) configures a public web service to build the existing Java 21 container from `Dockerfile.vercel`. It uses `/login` as its health check and prompts for the MongoDB URI, username, and password as dashboard-managed values.

The current Render logs show a Node/Yarn service configuration, which cannot run this Java application. Create or sync a Render Blueprint from this repository's `render.yaml` and provide `MONGODB_URI`, `MONGODB_USERNAME`, and `MONGODB_PASSWORD` in Render's environment settings. Confirm the new service passes its health check before changing any existing service or custom domain. The Blueprint defaults `MONGODB_DATABASE` to `nimishae07_db_user`; change it in Render if the Atlas database has a different name.

## Administrator
An administrator is seeded only when both `ADMIN_EMAIL` and `ADMIN_PASSWORD` are configured. No default administrator password is shipped.

## Testing
```powershell
mvn test
```

## Features
Registration/login/logout, BCrypt authentication, lost/found reports, multiple image uploads, browse/search/filter/sort/pagination, item details, internal messaging, profile management, ownership checks, item status updates, admin dashboards and role-based authorization.

### Recovery and community features
- Perceptual image hashes (64-bit average hashes) combine with category, description token overlap and location/city similarity to rank possible lost/found matches. Scores are suggestions, never verified identity claims. JPEG and PNG images receive visual scores; formats not decoded by the JDK still use listing/category/location matching.
- New found-item reports notify both sides when the match score passes the configured threshold. Notifications are persisted and have timestamps and read state.
- Leaflet/OpenStreetMap map selection saves coordinates with each report. Public map markers round coordinates to two decimal places (roughly a kilometre), and item details show only the city—not the entered precise location.
- Each item report has a revocable random-token QR contact URL. QR pages do not expose email or phone; only the owner can download, regenerate or revoke the code.
- Claimants submit private ownership verification details. The finder approves/rejects; both parties must separately confirm a return before status changes to `RETURNED`.
- Trust points are recorded with a unique user/event/reference constraint and awarded once per mutually confirmed return. Badges are derived from persisted score thresholds.
- Lost reports can be marked urgent and filtered/sorted prominently.

MongoDB stores application records persistently, and uploaded image bytes are persisted in GridFS.
