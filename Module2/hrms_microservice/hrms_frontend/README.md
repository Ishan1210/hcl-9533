# Peoplework HRMS — React frontend

Requires Node.js 20+ (22 recommended) and the existing HRMS backend.

1. Start Eureka (8761), Attendance (8081), Payroll (8082), Gateway (8080).
2. In this folder run `npm install` then `npm run dev`.
3. Open http://localhost:5173.

Vite proxies the actual controller routes to the Gateway. No Python server needed. The proxy is for local development; production hosting requires equivalent reverse-proxy rules. `npm run build` creates dist/.

Features: employee registration/ID lookup, attendance marking/monthly report, salary structures, automatic/manual payroll and history. No fake data or login: the backend has no employee listing endpoint and login is incomplete. Existing backend validation errors are displayed, not bypassed. Password fields are excluded from displayed responses; backend still needs proper password hashing and authentication before production use.
