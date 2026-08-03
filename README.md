# IT487 — Mobile Application Development Project

**Course:** IT487 – Mobile Application Development
**Learning Outcome:** CLO3 – Design application interfaces for mobile devices using appropriate software.
**Topic selected:** Topic 3 — **Movie Collection Manager**

A native Android (Java) application that lets a user build and manage a personal
movie collection. All data is stored locally with **SQLite** and the UI is built
with the required Android components: **RecyclerView**, **DialogFragment**, and **CardView**.

It also integrates the **TMDB (The Movie Database) API** so users can search for a
movie online and auto-fill its details **and poster cover**, which are then saved
into the local SQLite database.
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

## Team

| # | Name | Student ID | Role |
|---|------|-----------|------|
| 1 | Abdulaziz Fahad Alqasem  | S180307797 | Team Lead + Database (SQLite); report compilation & cloud upload |
| 2 | Ibrahim Alhussain | 2244045096 | UI / Home screen (RecyclerView + CardView) |
| 3 | Abdullah Ali Alfayez | S230013086 | Add Movie feature + TMDB online search |
| 4 | Bassam Mohammed Alasad (Group Leader) | 230026538 | Movie Details + Delete (DialogFragment) + Favorites |
| 5 | Salem Alhawar | S230024594 | Search feature + QA / Testing + documentation |

