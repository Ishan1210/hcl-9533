# AWS deployment
Docker Compose builds the four backend services using Java 25 and Maven wrappers, and the existing React frontend. No local Maven build is required. Original POM versions remain unchanged; Java 25 override is untested.

On EC2 after extracting: `cp .env.example .env`, edit both passwords with `nano .env`, then `sudo docker compose up -d --build`. Check `sudo docker compose ps` and `sudo docker compose logs --tail=80`.

Only port 80 is published. Public demo API is read-only by default (Nginx rejects non-GET/HEAD methods). For private testing restrict AWS HTTP to My IP first, then remove both limit_except clauses in hrms_frontend/nginx.conf and rebuild frontend. GET endpoints may still expose data; use dummy data only. Database starts empty and persists in a named volume. Never run down -v unless deleting data intentionally.

Local datasource password now uses DB_PASSWORD environment variable. Set it when running outside Docker. Rotate old credentials. Docker build and live integration are not tested.
