# IT487 — Mobile Application Development Project

**Course:** IT487 – Mobile Application Development
**Learning Outcome:** CLO3 – Design application interfaces for mobile devices using appropriate software.
**Topic selected:** Topic 3 — **Movie Collection Manager**

A native Android (Java) application that lets a user build and manage a personal
movie collection. All data is stored locally with **SQLite** and the UI is built
with the required Android components: **RecyclerView**, **DialogFragment**, and **CardView**.

---

## Repository structure

```
IT487/
├── README.md                     <- this file
├── docs/
│   └── Phase1_Planning_Report.md <- Phase 1 planning & design report
└── MovieCollectionManager/       <- Android Studio project (the app)
    ├── app/
    │   └── src/main/
    │       ├── AndroidManifest.xml
    │       ├── java/com/example/moviecollectionmanager/
    │       │   ├── Movie.java                    (data model)
    │       │   ├── DatabaseHelper.java           (SQLite: Insert/Delete/Search/Select All)
    │       │   ├── MovieAdapter.java             (RecyclerView adapter)
    │       │   ├── DeleteConfirmationDialog.java (DialogFragment)
    │       │   ├── HomeActivity.java
    │       │   ├── AddMovieActivity.java
    │       │   ├── MovieDetailsActivity.java
    │       │   └── FavoritesActivity.java
    │       └── res/layout/ ...                   (CardView + all screen layouts)
    ├── build.gradle / settings.gradle
    └── ...
```

## How the rubric is met

| Requirement | Where |
|---|---|
| **Features (≥3):** Add, Search, Delete, Display all, Movie details, Favorites | Add/Home/Details/Favorites activities |
| **Activities (≥3):** Home, Add Movie, Movie Details, Favorites | `*Activity.java` |
| **SQLite (≥2):** Insert, Delete, Search, Select All | `DatabaseHelper.java` |
| **RecyclerView** | `activity_home.xml` + `MovieAdapter.java` |
| **DialogFragment** | `DeleteConfirmationDialog.java` (delete confirmation) |
| **CardView** | `item_movie.xml` (each movie is a card) |

## How to build & run

1. Open **Android Studio** → *Open* → select the `MovieCollectionManager` folder.
2. Let Gradle sync (it will download the Gradle wrapper and dependencies automatically).
3. Choose an emulator or a connected device and press **Run ▶**.

> Minimum SDK 24 (Android 7.0), target/compile SDK 34, written in Java.

## Team

| # | Name | Student ID | Role |
|---|------|-----------|------|
| 1 | *[Group Leader]* | *[ID]* | Team Lead + Database (SQLite) |
| 2 | *[Name]* | *[ID]* | UI / Home screen (RecyclerView + CardView) |
| 3 | Abdullah Alfayez | S23013086 | Add Movie feature |
| 4 | Bassam Alassad | S230026538 | Details + Delete (DialogFragment) |
| 5 | *[Name]* | *[ID]* | Search + QA / Documentation |

> Note: course rules allow a **maximum of 4 members** — confirm your final group size.
