# IT487 — Project Phase 1: Planning & Design Report
### Topic 3 — Movie Collection Manager

*(No implementation code is required in this phase — this is a planning and design report.)*

---

## I. Team Members & Task Distribution

| # | Student Name | Student ID | Email | Role / Assigned Tasks |
|---|--------------|-----------|-------|-----------------------|
| 1 | Abdulaziz Fahad Alqasem (Group Leader) | S180307797 | *[Email]* | Team lead; database design & SQLite implementation (Insert/Delete/Search/Select All); report compilation & submission; cloud upload |
| 2 | Ibrahim Alhussain | 2244045096 | *[Email]* | UI / Home screen design; RecyclerView + CardView (movie list) |
| 3 | Abdullah Ali Alfayez | S230013086 | *[Email]* | Add Movie feature (AddMovieActivity + form + Insert) + TMDB online search |
| 4 | Bassam Mohammed Alasad | 230026538 | *[Email]* | Movie Details + Delete (DialogFragment confirmation) + Favorites |
| 5 | Salem Alhawar | S230024594 | *[Email]* | Search feature; testing / QA; screenshots & documentation |

> **⚠️ IMPORTANT:** The project rules allow a **minimum of 3 and a maximum of 4** students per group.
> This group currently has **5 members**, which exceeds the limit. Please confirm with the instructor
> or reduce the group to 4 members before submission.

---

## II. Selected Topic & Project Description

**Selected Topic:** Topic 3 — **Movie Collection Manager**

Our group selected the **Movie Collection Manager**, a mobile application that allows a user to
build and organize their own personal collection of movies directly on their Android device.
Instead of trying to remember which films they own, have watched, or want to watch, users can
store each movie's details in one place and retrieve them instantly. The app lets the user
**add a movie** (title, genre, release year, rating, and a short description),
**display all movies** as a scrollable list of cards, **view the full details** of any movie,
**search** for a specific movie by title, mark movies as **favorites**, and **delete** movies
they no longer want to keep. All data is saved locally using an **SQLite database**, so the
collection remains available offline even after the app is closed.

**Purpose:** Provide movie enthusiasts with a simple, organized, and offline tool to catalog
and manage their personal movie collection.

**Target Users:** Everyday movie lovers and collectors, frequent streamers who want to track
what they have watched, and casual users who want a tidy personal record of their favorite films.
No technical knowledge is required.

**Real-World Need:** People often lose track of the movies they own or have already seen, leading
to duplicate purchases and wasted time searching across platforms; streaming watchlists are also
fragmented across services. This app gives users one central, offline, private place to record,
search, and manage their entire collection.

---

## III. Planned Features (minimum 3)

| # | Feature | Description of How It Will Work |
|---|---------|--------------------------------|
| 1 | Add movie | From Home, the user taps the "+" button, fills in title, genre, year, rating, and description, then taps *Save*. The movie is inserted into SQLite and appears in the list. |
| 2 | Display all movies | Home loads every saved movie from SQLite and shows them in a RecyclerView, each as a CardView. |
| 3 | Search movie | As the user types in the search box on Home, the list filters in real time to titles matching the query. |
| 4 | Movie details | Tapping a card opens a details screen showing all information about the selected movie. |
| 5 | Delete movie | On the details screen, tapping *Delete* shows a confirmation DialogFragment; confirming removes the movie from SQLite. |

---

## IV. Planned Activities & Screen Designs (minimum 3)

| # | Activity Name | Purpose | Navigates To / From |
|---|---------------|---------|---------------------|
| 1 | HomeActivity | Shows all movies (RecyclerView + CardView), search box, Favorites button, and Add "+" button | Launch screen → Add, Details, Favorites |
| 2 | AddMovieActivity | Form to enter and save a new movie | From Home → back to Home |
| 3 | MovieDetailsActivity | Shows full movie details; favorite toggle; delete (DialogFragment) | From Home/Favorites → back |
| 4 | FavoritesActivity | Lists only movies marked as favorite | From Home → Details |

*(Insert your wireframes / sketches for each screen here. Hand-drawn or design-tool mockups are both acceptable.)*

**Suggested wireframe layout:**
- **Home:** top search bar + Favorites button, scrollable list of movie cards, floating "+" button (bottom-right).
- **Add Movie:** vertical form (Title, Genre, Year, Rating, Description) + Save button.
- **Details:** card with title/genre/year/rating/description + "Add to Favorites" + "Delete" buttons.
- **Favorites:** scrollable list of favorite movie cards.

---

## V. Database Design (SQLite)

**Table schema:**

| Table Name | Columns (name : type) | Primary Key / Notes |
|------------|----------------------|---------------------|
| movies | id : INTEGER, title : TEXT, genre : TEXT, year : INTEGER, rating : REAL, description : TEXT, favorite : INTEGER | `id` — PRIMARY KEY AUTOINCREMENT; `title` NOT NULL; `favorite` default 0 (0 = no, 1 = yes) |

**Planned SQLite operations (minimum 2):**

| SQLite Operation | Where / How It Will Be Used |
|------------------|-----------------------------|
| Insert | AddMovieActivity — when the user saves a new movie |
| Select All | HomeActivity — to load and display all movies |
| Search | HomeActivity — filter movies by title using `LIKE` |
| Delete | MovieDetailsActivity — after the delete confirmation dialog |

---

## VI. Android Components Plan

| Android Component | Planned Usage |
|-------------------|---------------|
| RecyclerView | Displays the scrollable list of movies on Home and Favorites screens |
| DialogFragment | Confirmation dialog shown before a movie is deleted ("Are you sure?") |
| CardView | Each movie is presented as a card (title, genre, year, rating) |

---

## VII. Work Plan & Timeline

| Week | Planned Work | Responsible Member(s) |
|------|--------------|-----------------------|
| Week 1 | Finalize topic, features, database design, and wireframes → submit Phase 1 report | All (Leader compiles) |
| Week 2 | Create Android project; implement DatabaseHelper; Home screen with RecyclerView + CardView | M1, M2 |
| Week 3 | Implement Add Movie, Movie Details, Favorites, and Delete DialogFragment | M3, M4 |
| Week 4 | Implement Search; full testing (no crashes); screenshots; upload to cloud → submit Phase 2 | M5, M1 |

---

## VIII. Challenges & Support Needed (optional)

- Ensuring the SQLite database updates are reflected immediately on the Home screen after add/delete.
- Confirming the allowed group size (rules state maximum 4 members).
