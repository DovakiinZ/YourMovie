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

## TMDB API setup (required for online search / posters)

The online-search feature needs a free TMDB API key. The key is read from
`local.properties` so it is **never committed to GitHub**.

1. Create a free account at **https://www.themoviedb.org/** → *Settings → API* → request an **API Key (v3 auth)**.
2. Open (or create) `MovieCollectionManager/local.properties` and add a line:

   ```properties
   TMDB_API_KEY=your_key_here
   ```

3. Rebuild the project. If the key is missing, the app still runs — you just add
   movies manually instead of searching online (no crash).

Posters are fetched from `https://image.tmdb.org/t/p/w500/<poster_path>` and loaded
with **Glide**; the poster URL is stored in SQLite so saved movies keep their cover.

## Third-party libraries

| Library | Purpose |
|---|---|
| Retrofit + Gson converter | Call the TMDB REST API and parse JSON |
| Glide | Download and cache poster images into `ImageView`s |
| AndroidX AppCompat / Material / RecyclerView / CardView | UI components |

## How to build & run

1. Open **Android Studio** → *Open* → select the `MovieCollectionManager` folder.
2. Add your TMDB key to `local.properties` (see above).
3. Let Gradle sync (it will download the Gradle wrapper and dependencies automatically).
4. Choose an emulator or a connected device and press **Run ▶**.

> Minimum SDK 24 (Android 7.0), target/compile SDK 34, written in Java.
> Requires the **INTERNET** permission (declared in the manifest) for online search.

## Team

| # | Name | Student ID | Role |
|---|------|-----------|------|
| 1 | Abdulaziz Fahad Alqasem (Group Leader) | S180307797 | Team Lead + Database (SQLite); report compilation & cloud upload |
| 2 | Ibrahim Alhussain | 2244045096 | UI / Home screen (RecyclerView + CardView) |
| 3 | Abdullah Ali Alfayez | S230013086 | Add Movie feature + TMDB online search |
| 4 | Bassam Mohammed Alasad | 230026538 | Movie Details + Delete (DialogFragment) + Favorites |
| 5 | Salem Alhawar | S230024594 | Search feature + QA / Testing + documentation |

> ⚠️ **Note:** The course rules allow a **maximum of 4 members**, but this group has 5.
> Confirm with the instructor or reduce to 4 before submitting.
