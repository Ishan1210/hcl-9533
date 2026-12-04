# BorrowBuddy

**Location-based community item lending and rental platform**

BorrowBuddy helps people find, borrow and rent useful items from their community instead of purchasing them for occasional use. A single account can act as both an item owner and a borrower. Owners set daily rental prices, including free lending, and manage reservations from request to return.

## Features

- Registration, login, BCrypt password hashing and JWT authentication.
- Public marketplace with keyword search, category filters and nearby discovery (1, 5, 10, 20 or 50 km).
- Create and edit listings, upload an optional photo, hide or reactivate items, and archive listings.
- Date-based borrowing requests, inclusive rental calculation and reservation conflict checks.
- Owner approval, rejection, handover and return confirmation; borrower return requests.
- Dashboard, borrowing/lending history, overdue indicators and editable display name.
- Responsive React interface with loading, empty and error states.

Rental payments are arranged offline; the application does not process payments.

## Technology stack

| Layer | Technologies |
| --- | --- |
| Frontend | React 19, JavaScript, Bootstrap 5.3, React Router 7, Vite 6 |
| Backend | Java 27, Spring Boot, Spring MVC, Spring Security, Spring Data JPA |
| Database | MySQL 8, Hibernate |
| Authentication | JWT (JJWT), BCrypt |
| Location | Browser Geolocation API, Java Haversine calculation |
| Image storage | Multipart upload, Java ImageIO, local filesystem |
| Development | Maven Wrapper, npm, Git, Postman, IntelliJ IDEA, VS Code |

## Architecture

```mermaid
flowchart LR
    U[Browser] --> R[React / Bootstrap]
    R -->|REST / JSON / JWT| C[Spring Boot controllers]
    C --> S[Services and business rules]
    S --> J[JPA repositories]
    J --> M[(MySQL)]
    C -->|Image upload and retrieval| F[(Local image directory)]
```

The backend is a layered monolith. Controllers expose REST APIs, services enforce business rules, and repositories manage persistence. The frontend consumes the API and maintains authentication state in React Context.

## Getting started

### Prerequisites

Install the Java version configured in `backend/pom.xml` (Java 27 in the project setup), MySQL 8, Node.js 22 or a compatible version, npm and Git. The Maven Wrapper is included in the backend project.

Open a terminal at the root of your cloned or downloaded repository.

### 1. Configure MySQL

Run as a MySQL administrator. Replace the example password with a strong local password.

```sql
CREATE DATABASE IF NOT EXISTS borrowbuddy_db;
CREATE USER IF NOT EXISTS 'borrowbuddy_user'@'localhost' IDENTIFIED BY 'REPLACE_WITH_STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON borrowbuddy_db.* TO 'borrowbuddy_user'@'localhost';
```

If the account already exists, use its existing password. Hibernate creates/updates the development schema on startup; the category initializer seeds categories.

### 2. Configure and run the backend

In PowerShell, from the repository root:

```powershell
cd backend
$env:DB_USERNAME = 'borrowbuddy_user'
$env:DB_PASSWORD = 'YOUR_LOCAL_DATABASE_PASSWORD'
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
.\mvnw.cmd spring-boot:run
```

Alternatively, configure these environment variables in the IntelliJ run configuration and run `BorrowbuddyApplication`. Keep the same JWT secret across restarts if existing unexpired sessions need to remain valid. Never commit credentials.

The backend listens on `http://localhost:8080`. Ensure `application.properties` uses the intended database URL and upload settings:

```properties
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=6MB
app.upload.directory=${UPLOAD_DIRECTORY:uploads}
```

For an existing installation, preserve the existing upload directory or set `UPLOAD_DIRECTORY` to its absolute path before changing the property. The relative default is resolved against the backend process working directory. Back up images together with the database.

### 3. Configure and run the frontend

In a separate PowerShell terminal, from the repository root:

```powershell
cd frontend
Copy-Item .env.example .env
npm ci
npm run dev
```

Use `npm install` if the lockfile is absent. The example environment file sets `VITE_API_URL=http://localhost:8080/api/v1`. Open **http://localhost:5173**. The backend CORS configuration is intended for this development origin. Location access requires localhost or HTTPS and browser permission.

### 4. Build

```powershell
# From backend/
.\mvnw.cmd clean package -DskipTests

# From frontend/ in a separate terminal
npm run build
```

The backend command packages the application without automated tests; the frontend build generates `dist/`. For deployment, configure SPA route fallback, HTTPS, CORS, secrets and persistent image storage.

## Usage

1. Register and sign in as an owner, then publish an item with category, description, daily price, pickup locality and location. Optionally upload a JPG or PNG photo.
2. Use another account to browse, filter and request the item for a valid date range.
3. As owner, approve the request and confirm handover during the reservation dates.
4. As borrower, request return; as owner, confirm return. Both users can view the completed record.

### Business rules

Rental days = end date − start date + 1. Total price = rental days × daily price. A three-day rental at ₹150/day costs ₹450. The backend stores the original rate and total at request creation. Rentals are 1–30 days; start dates must be within 90 days and not in the past. Owners cannot borrow their own items. Overlapping approved reservations and conflicting physical loans are prevented. Archiving preserves historical requests. Overdue status is derived from the end date and loan state.

## Project structure

```text
BorrowBuddy/
├── backend/
│   ├── pom.xml
│   ├── mvnw.cmd
│   ├── uploads/               # Local images (generated, ignored by Git)
│   └── src/main/
│       ├── java/com/borrowbuddy/
│       │   ├── config/         # Security and initialization
│       │   ├── controller/     # REST endpoints
│       │   ├── dto/            # Request and response models
│       │   ├── entity/         # JPA entities
│       │   ├── enums/          # Listing and request states
│       │   ├── exception/      # Error handling
│       │   ├── repository/     # Persistence
│       │   ├── security/       # JWT handling
│       │   ├── service/        # Business logic
│       │   └── util/           # Distance calculation
│       └── resources/application.properties
├── frontend/
│   ├── src/
│   │   ├── main.jsx
│   │   ├── api.js
│   │   ├── auth.jsx
│   │   ├── account.jsx
│   │   ├── components.jsx
│   │   ├── items.jsx
│   │   └── styles.css
│   ├── index.html
│   ├── .env.example
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
├── .gitignore
└── README.md
```

## Database design

| Table | Purpose |
| --- | --- |
| `users` | Accounts and hashed passwords |
| `categories` | Item classification |
| `items` | Owner, category, listing details, price, location and image URL |
| `borrow_requests` | Borrower, item, reservation dates, rental cost and lifecycle status |

```mermaid
erDiagram
    USERS ||--o{ ITEMS : owns
    CATEGORIES ||--o{ ITEMS : classifies
    USERS ||--o{ BORROW_REQUESTS : submits
    ITEMS ||--o{ BORROW_REQUESTS : receives
```

## API overview

All endpoints use the `/api/v1` prefix.

| Resource | Operations |
| --- | --- |
| `/auth` | Register and login |
| `/categories` | List categories |
| `/items` | Browse, search, filter, create and manage listings |
| `/borrow-requests` | Create requests, view activity and manage request transitions |
| `/dashboard` | View account activity and listings |
| `/users/me` | View and update profile; retrieve owned item details |
| `/images` | Upload and retrieve item photos |

Public browsing and image retrieval do not require authentication. Account and listing-management operations require a bearer JWT.

## Testing

Manual integration testing covers registration, login, listing management, image uploads, nearby search, the complete borrowing and return lifecycle, profile updates and responsive layouts. The backend and frontend builds were verified during project development. Use two separate browser sessions to demonstrate the owner and borrower workflows.

## Security and limitations

Passwords are hashed, not reversibly encrypted. JWTs are held in memory; a page refresh requires signing in again. Public item responses omit exact pickup coordinates. Uploaded images are public, validated and stored with generated names; uploads are limited to 5 MB and 16 megapixels, JPG/PNG only. One optional image is supported per listing. Unreferenced image files are not automatically cleaned up. Nearby distances are straight-line estimates, not road distances. This is a training project, not a hardened production deployment.

Future improvements could include persistent session management, pagination and database-side geospatial filtering, automated tests, image cleanup and managed storage, notifications and a payment integration.
