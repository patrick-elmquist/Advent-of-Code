---
name: new-year-module
description: Create a new Advent of Code year module (year-YYYY) in this repo. Use when asked to add, scaffold, or create a module for a given year.
---

# Create a new year module

Replace `YYYY` with the year. Use the newest existing module (e.g.
`year-2026`) as the template. Run commands from the working directory;
don't prefix them with `cd`.

1. Create `year-YYYY/` containing:
   - `build.gradle.kts` – copy from the template module unchanged.
   - `README.md` – title, one-line description and a link to
     `year-YYYY/src/main/kotlin`. Add a `Solved: Day N` line only once
     days are solved.
   - `src/main/kotlin/DayYYYY.kt` – copy the template's file, replacing
     the year in `eventYYYY` and `Year(...)`.
   - `src/test/kotlin/YearYYYYTest.kt` – copy the template test,
     replacing the year in the class name and `eventYYYY(n)`.
2. In `settings.gradle.kts` add `include("year-YYYY")`, keeping the
   list sorted by year.
3. In the root `README.md` add an entry to the Events list, sorted by
   year, with status `In progress ⏳`.
4. Verify with `./gradlew :year-YYYY:test -q`; it should succeed with no
   solutions present.

Inputs live in `inputs/YYYY` (a git submodule) and are not touched here.
