# KarenReserve
Restaurant table and food reservations — App Development (Spring Boot backend) × Industry Elective (React + TypeScript frontend).

## Project layout
- **backend/** — a Spring Boot project following the original classroom starter, with six JPA entities, repositories, a shared reservation service, feature-specific REST controllers, automatic catalog setup, and tests.
- **frontend/** — React/Vite/TypeScript pages, forms, reservation lists, and API integration.
- **database/karenreserve.sql** — optional manual MySQL setup script; Hibernate can create the same six entity tables and seed the demo catalog automatically.
- **postman/** — importable Postman collection for demonstrating the REST API.
- **SETUP-GUIDE.txt** — Windows / VS Code / MySQL Workbench instructions and presentation checklist.

## Architecture
`React (localhost:5173) → Vite /api proxy → Spring Boot (localhost:8080) → Spring Data JPA → MySQL (localhost:3306)`

### Simple rules used in this project
- Create, view, edit and cancel both reservation types. Cancellation is a status change rather than deleting history.
- Table reservations use one-hour slots (10 AM–8 PM, Philippine time). The same table cannot be booked for the same date and slot twice. Party size cannot exceed capacity.
- Food reservations may be standalone or linked to an active table booking for the same customer and date. At least one menu item is required.
- Available portions are a shared, current stock count, not a per-day inventory. Food bookings subtract portions; edits adjust the difference; cancellation returns portions once.
- Table cancellation or date changes are blocked while linked food bookings are active.
- Reservations are confirmed immediately. There is no payment processing, notification system, or automated completion.
- Account passwords are salted and hashed with PBKDF2. Sessions identify the logged-in user; customers access only their records.
- Admin accounts can view all reservations and add/edit table and menu catalog entries. New accounts are customers by default.
- Menu prices displayed in old reservations are current catalog prices, matching the six-table ERD (no historical unit-price column).
- This is a local academic demo, not an internet-facing production deployment.

## Main REST endpoints
| Method | Path | Purpose |
|---|---|---|
| POST | /api/register | Register and sign in |
| POST | /api/login | Sign in |
| GET | /api/me | Current account |
| POST | /api/logout | End session |
| GET | /api/tables | List restaurant tables |
| GET | /api/menu | List menu items |
| GET / POST | /api/table-reservations | List / create table bookings |
| PUT / DELETE | /api/table-reservations/{id} | Edit / cancel table booking |
| GET / POST | /api/food-reservations | List / create food bookings |
| PUT / DELETE | /api/food-reservations/{id} | Edit / cancel food booking |
| POST / PUT | /api/admin/tables[/{id}] | Admin add / edit restaurant table |
| POST / PUT | /api/admin/menu[/{id}] | Admin add / edit menu item |

## Tests
From backend, run ` .\mvnw.cmd test ` on Windows. Tests use an isolated H2 in-memory database in MySQL compatibility mode, not your actual MySQL database. They check login, access control, booking conflicts, party size, linked/standalone food reservations, stock adjustment and cancellation. Then run the presentation test checklist against real MySQL.

For the React production build: from frontend, run `npm.cmd install` and `npm.cmd run build`.

## Classroom alignment
Uses Java 17, Maven, Spring Web MVC, Spring Data JPA, MySQL Connector/J, DevTools, and the controller/entity/repository/service organization demonstrated in the teacher's slides. The six entities have private fields with getters and setters. React is the view; Postman can test backend requests independently. The original practice project SIMS is only a reference: this application is named KarenReserve. The original starter's Spring Boot 4.1.1 version is retained. Local authentication uses a simple session cookie (the reservation API follows REST-style resource paths and HTTP methods; session authentication itself is not stateless).

**Postman:** Import `postman/KarenReserve.postman_collection.json`. Start MySQL and backend, then send requests in numbered folder order. The collection captures reservation IDs for edit/cancel steps and reuses the login session cookie. The duplicate-slot test expects HTTP 409. Use a new demo email for registration or log in if already registered.

## TypeScript frontend
The React project uses Vite and strict TypeScript. The API response interfaces are in `src/types.ts`. Use `npm.cmd run typecheck` to check types and `npm.cmd run build` to check types and create the production build. No XAMPP is required; the existing MySQL Server and Spring Boot embedded Tomcat provide the database and web server.

## Automatic database setup
Start MySQL (standalone or XAMPP, not both on the same port) and run Spring Boot.
The JDBC URL uses `createDatabaseIfNotExist=true` and Hibernate uses
`spring.jpa.hibernate.ddl-auto=update`; the database and entity tables are
created if missing. `DemoData` adds the sample catalog only if it is empty.
Refresh MySQL Workbench to view the six tables. The database account needs
permission to create the database/tables. The optional SQL script is retained
for manual fresh setup. Set `DB_DDL_AUTO=validate` if you want to verify an
existing schema without automatic schema updates.

Use environment variables for the database credentials, or copy the provided
`application-local.properties.example` as `application-local.properties`
and configure private credentials there. The actual local file is ignored by Git.

## Final Windows setup
See QUICK-START.txt for the launcher and admin/owner account setup. The frontend includes the Rollup WASM override; npm install generates the lockfile. Admin accounts manage existing bookings rather than create customer bookings.
