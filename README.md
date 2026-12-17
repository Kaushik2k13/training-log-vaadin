# Training Log — Vaadin (Java) version

A Java port of the Training Log page, built with **Vaadin Flow 24 + Spring Boot 3.5 + Spring Data JPA**.
It runs on its own with its own database. The original page and its data are not touched.

## Run it








Requirements: JDK 21 and Maven 3.9. Node is downloaded automatically by Vaadin on the first run.

```bash
mvn spring-boot:run        # opens http://localhost:8080
mvn test                   # unit tests plus a Spring Boot flow test
mvn -Pproduction package   # optimized jar: java -jar target/training-log-0.1.0-SNAPSHOT.jar
```

The data is stored in `./data/traininglog.mv.db` (H2 file). Delete the `data` folder to start over.
To use Postgres instead, run with `-Dspring-boot.run.profiles=postgres` and set `DB_URL`, `DB_USER` and `DB_PASSWORD`.

## What's included

| Page feature | Here |
|---|---|
| Week strip, gym/bouldering goals, ISO week, streak | `MainLayout` header |
| Day 1 / Day 2 / Bouldering tabs | `WorkoutView` |
| Tick-as-you-go cards with kg / sets / reps steppers | `ExerciseCard`, `StepperField`, `logic/Steppers` |
| "Last time", weight trail, times logged, reasoning | `TrainingService.lastFor` |
| Swap an exercise for today | `SwapDialog` (uses `seed/alternatives.json`) |
| Add your own exercise to a day | Add box in `WorkoutView`, `CustomExercise` entity |
| Save / update today's session | Sticky save button → `ChecklistService.saveSession` |
| History with search, delete, log by hand, paste a list | `HistoryView`, `SessionCard`, `ManualLogDialog` |
| Month calendar with week numbers and counts | `MonthView` |
| Body weight: log a weigh-in, see latest, change since last and over ~4 weeks, trend line | `WeightView`, `WeightService`, `logic/WeightTrend` (new, not on the page) |

Not ported yet: the animated stick-figure "how to" sketches. Each card links to a YouTube form search instead.

## Data

`src/main/resources/seed/` holds three files exported from the page on 9 Dec 2026:

- `seed-sessions.json`: the 39 logged sessions (10 Aug to 9 Dec 2026). Imported on start-up and read-only in the app, as on the page.
  New ids are added on each start, so you can drop in a newer export.
- `plan.json`: the current Day 1 and Day 2 targets with the reasoning text.
- `alternatives.json`: swap options per exercise.
- `seed-weights.json`: your first weigh-in (74.5 kg, 9 Dec 2026). Used only while the weight table is empty.

To change targets, edit `plan.json` and restart.

## Layout

```
se.kaa.traininglog
├── domain    JPA entities and repositories (TrainingSession, ExerciseLine, ChecklistEntry, CustomExercise)
├── plan      PlanDay / PlanGroup / PlanItem / Alternative records and PlanCatalog (reads the JSON)
├── logic     framework-free helpers: steppers, list parser, ISO weeks and streak, weight parsing
├── service   TrainingService, ChecklistService, SeedImporter, Today (time zone aware clock)
└── ui        MainLayout and the three views
```
