# Library Management System

This repository contains two things:

### 1. `library-management-system/` — the assignment deliverable ⭐
The **Low-Level Design** project the brief asks for: pure Java, in-memory, demonstrating
OOP, SOLID, and design patterns. **This is what gets graded.** It builds and runs with
Maven and ships with a full README, a Mermaid class diagram, and JUnit tests.

```bash
cd library-management-system
mvn clean package
java -jar target/library-management-system.jar    # runs the scripted demo
mvn test                                           # runs the test suite
```

Highlights:
- **Patterns:** Strategy (search + recommendations), Observer (reservation notifications),
  Factory (strategy creation), Repository (storage abstraction)
- **SOLID** throughout: interface-segregated services, dependency inversion via a composition root
- Core features (book/patron/lending/inventory) **plus all three optional extensions**
  (multi-branch + transfers, reservations + notifications, recommendations)

See `library-management-system/README.md` for the full write-up and class diagram.

### 2. `extension-fullstack/` — optional working application
A real three-tier app built on top of the same domain: **Spring Boot REST API +
PostgreSQL + Docker + React frontend**. The brief explicitly says persistence/DB/APIs
are out of scope for the LLD, so this is clearly separated as a bonus that shows the
design running as a deployable product.

```bash
cd extension-fullstack
docker compose up --build      # frontend :3000, API :8080, postgres :5432
```

See `extension-fullstack/README.md` for API docs and local-dev (no-Docker) instructions.

---

## Submitting to Airtribe (GitHub PR)

The assignment wants a **public GitHub repo** submitted as a **pull request**. Steps:

```bash
# 1. Create a new PUBLIC repo on github.com (e.g. library-management-system), no README.

# 2. From this folder:
git init
git add .
git commit -m "Library Management System: LLD + full-stack extension"
git branch -M main
git remote add origin https://github.com/<your-username>/<repo>.git
git push -u origin main

# 3. Make a branch and open a PR (Airtribe expects the submission as a PR):
git checkout -b submission
git commit --allow-empty -m "Submission"
git push -u origin submission
# Then on GitHub: "Compare & pull request" -> open PR from submission -> main.

# 4. Paste the PR link into the Airtribe submission box.
```

Make sure the repo visibility is **Public** (Settings → General → Danger Zone if you need to change it).
