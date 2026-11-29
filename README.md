# TalentBridge Job Portal

TalentBridge is a Java web application for employers, job seekers, and administrators. It is built with Jakarta Servlets and JSP, JDBC, and SQLite. The project is being prepared for GUVI Galgotias Review 2, which focuses on project structure, database design and connectivity, responsive UI/UX, code quality, testing, teamwork, and extra effort.

**Public repository:** [github.com/ashishchaudhary1531-svg/talentbridge-job-portal](https://github.com/ashishchaudhary1531-svg/talentbridge-job-portal)

**Review 2 presentation:** [Download the PowerPoint](output/TalentBridge-Project-Presentation-Review-2.pptx) — 8 slides, including an ER diagram for all seven SQLite tables and a dedicated, equal team work allocation slide.

## Run it on Windows

1. Install a JDK 17 or newer and make sure `java` is on `PATH`.
2. Double-click `run.bat` from this folder, or open PowerShell here and run:

   ```powershell
   .\run.bat
   ```

   On first run, the included Maven bootstrap downloads Apache Maven from an Apache mirror and verifies the archive against its SHA-512 checksum. Maven then resolves the project dependencies, builds the WAR, and starts the embedded Tomcat server.
3. Open [http://127.0.0.1:8080](http://127.0.0.1:8080). Keep the console window open while using the portal. Run `stop.bat` to shut it down gracefully, or press Ctrl+C in the server console.

If port 8080 is occupied, run the launch command from PowerShell with another port:

```powershell
.\mvnw.cmd -DskipTests clean package exec:java -Dexec.mainClass=com.talentbridge.StandaloneServer -Dexec.classpathScope=provided -Dserver.port=8081
```

The default web app listens on the local computer only. Set `-Dserver.address=0.0.0.0` only if you intentionally need access from another device on your network.

## Demo accounts

The first run creates three demo accounts and sample jobs/application data. All three accounts use the password `demo1234`.

| Role | Email |
| --- | --- |
| Administrator | `admin@talentbridge.demo` |
| Employer | `employer@talentbridge.demo` |
| Job seeker | `seeker@talentbridge.demo` |

New job seekers and employers can register from the sign-in page. Administrator accounts can only be created by an administrator.

## What is implemented

- **Job seekers:** create an account, edit profile details, search and filter approved jobs, apply with a cover note and optional PDF/DOC/DOCX resume (up to 5 MB), track application status, download their resume, and message the employer.
- **Employers:** manage job postings, resubmit edits for review, close or delete postings, review candidates, update application status, download submitted resumes, and message applicants.
- **Administrators:** review pending job postings, manage user profiles/roles/access, remove accounts, update portal welcome/support settings, and view summary metrics and recent activity.
- **Shared features:** password hashing with PBKDF2, session renewal after sign-in, role checks, CSRF tokens, prepared JDBC statements, SQLite foreign keys, an activity worker, and a scheduled expired-job cleanup task.

## Project layout

```text
src/main/java/com/talentbridge/
  db/          JDBC connection and DAO classes
  model/       role-specific users, jobs, applications, messages, repository interface
  security/    password hashing
  service/     demo seed data and managed background workers
  web/         filters, context startup, servlets, and embedded Tomcat entry point
src/main/resources/schema.sql
src/main/webapp/
  WEB-INF/views/   JSP pages
  assets/          responsive CSS
prototype/         earlier static browser mockup (reference only)
```

The runtime database is created at `data/talentbridge.db`; resumes are stored in `data/uploads/`, outside the public web directory. Override them with JVM properties `-Dtalentbridge.db=...` and `-Dtalentbridge.uploads=...` when needed.

## Database outline

`users` stores the three account roles. `jobs` belongs to an employer. `applications` joins a seeker to a job and permits one application per job/seeker pair. `messages` references both its application and sender. `saved_jobs` is the seeker/job bridge with composite primary key `(seeker_id, job_id)`. `activity_log.actor_id` is nullable and becomes `NULL` when its user is removed; `system_settings` is standalone. SQLite enforces case-insensitive email uniqueness and the foreign-key rules in `schema.sql`.

## Review 2 rubric and evidence

| Review 2 criterion | Marks | Project evidence |
| --- | ---: | --- |
| Code Quality & Testing | 10 | Layered Java packages, servlet/JSP MVC, prepared JDBC statements, input checks, and automated JUnit tests for password hashing and SQLite constraints. Latest local run: 3 tests passed. |
| Teamwork & Collaboration | 5 | Equal assigned workstreams are listed below. They are a work allocation plan; each member should review and complete their area and record their own commits. |
| Innovation / Extra Effort | 2 | PBKDF2 password hashing, CSRF protection, private resume storage, activity logging, and scheduled expired-job cleanup. |

### Equal team work allocation

| Team member | Assigned workstream |
| --- | --- |
| Ashish Chaudhary | Database design and JDBC: schema and key review, DAO/data integrity checks, and database tests. |
| Shreya Kumari | User interface and responsive design: JSP/CSS screens, form clarity, accessibility, and browser-size review. |
| Aryan Tyagi | Application workflows and quality: servlet/service flows, validation/security review, automated checks, and setup documentation. |

These assignments describe planned responsibilities and should not be presented as proof of completed individual work. Update the allocation after the team has completed and reviewed its tasks.

## Run the tests

Install JDK 17 or newer, then run from the project folder:

```powershell
.\mvnw.cmd test
```

The tests use a temporary SQLite database and do not modify the portal's demo database.

## Build a submission WAR

```powershell
.\mvnw.cmd clean package
```

The WAR is generated at `target/talentbridge.war`. To deploy it to a separate Tomcat 10.1 server, use that server's `webapps` folder. The `prototype/` folder is not the portal runtime.

