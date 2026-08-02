# Backend Documentation — SQLite Database
### Movie Collection Manager · IT487 Mobile Application Development

This document describes the complete data/back-end layer of the app. The app is a
**standalone Android application** — there is no remote server. Its "back-end" is a
local **SQLite** database on the device, wrapped by a single Java class,
`DatabaseHelper`. (The TMDB API is only used to *fetch* movie details/posters; the
permanent store of the user's collection is SQLite.)

---

## 1. Where the database lives

| Item | Location |
|------|----------|
| Database code | `app/src/main/java/com/example/moviecollectionmanager/DatabaseHelper.java` |
| Data model | `app/src/main/java/com/example/moviecollectionmanager/Movie.java` |
| Physical DB file (created at runtime, on the device) | `/data/data/com.example.moviecollectionmanager/databases/movies.db` |
| Schema reference (SQL) | `backend/schema.sql` |

> **Important:** There is no `.db` file committed in the project. SQLite creates
> `movies.db` automatically the first time the app calls `getReadableDatabase()` /
> `getWritableDatabase()`. This is normal for Android SQLite apps.

---

## 2. Technology

- **Engine:** SQLite (built into Android — no external dependency).
- **Access layer:** `android.database.sqlite.SQLiteOpenHelper`, subclassed as
  `DatabaseHelper`. This base class handles opening, creating, and versioning the DB.
- **Query APIs used:** `insert()`, `delete()`, `update()`, and `query()` on
  `SQLiteDatabase`, plus `Cursor` for reading rows.

**Database constants**

| Constant | Value |
|----------|-------|
| Database name | `movies.db` |
| Database version | `2` |
| Table name | `movies` |

---

## 3. Table schema — `movies`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Unique identifier for each movie |
| `title` | TEXT | NOT NULL | Movie title (required field) |
| `genre` | TEXT | — | Genre, e.g. "Science Fiction" |
| `year` | INTEGER | — | Release year, e.g. 2010 |
| `rating` | REAL | — | Rating from 0.0 to 10.0 |
| `description` | TEXT | — | Short summary / overview |
| `poster_url` | TEXT | — | URL of the poster image (from TMDB); may be null |
| `favorite` | INTEGER | DEFAULT 0 | Favorite flag: `0` = no, `1` = yes |

**CREATE TABLE statement (run in `onCreate`):**

```sql
CREATE TABLE movies (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    title       TEXT    NOT NULL,
    genre       TEXT,
    year        INTEGER,
    rating      REAL,
    description TEXT,
    poster_url  TEXT,
    favorite    INTEGER DEFAULT 0
);
```

Because the app stores a single, self-contained entity (a movie), the design uses
**one table**. There are no foreign keys or joins — this keeps the app simple and
matches the project requirements.

---

## 4. Database lifecycle

`SQLiteOpenHelper` manages the lifecycle automatically:

- **`onCreate(SQLiteDatabase db)`** — called only once, when the DB file does not yet
  exist. It runs the `CREATE TABLE` statement above.
- **`onUpgrade(db, oldVersion, newVersion)`** — called when `DATABASE_VERSION` is
  increased (it went from `1` → `2` when the `poster_url` column was added). The
  current strategy drops the table and recreates it:

  ```java
  db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
  onCreate(db);
  ```

  > Note: this discards existing rows on upgrade. That is acceptable for a course
  > project; a production app would use `ALTER TABLE` migrations to preserve data.

---

## 5. CRUD operations (the required SQLite operations)

The project requires at least two SQLite operations. This app implements **four**:
**Insert, Delete, Search, and Select All** — plus supporting queries (select-one,
select-favorites, update-favorite). Each is a public method on `DatabaseHelper`.

### 5.1 INSERT — `insertMovie(Movie movie)`
Adds a new movie. Returns the new row id, or `-1` on failure.

```java
public long insertMovie(Movie movie) {
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COLUMN_TITLE, movie.getTitle());
    values.put(COLUMN_GENRE, movie.getGenre());
    values.put(COLUMN_YEAR, movie.getYear());
    values.put(COLUMN_RATING, movie.getRating());
    values.put(COLUMN_DESCRIPTION, movie.getDescription());
    values.put(COLUMN_POSTER_URL, movie.getPosterUrl());
    values.put(COLUMN_FAVORITE, movie.isFavorite() ? 1 : 0);
    long id = db.insert(TABLE_MOVIES, null, values);
    db.close();
    return id;
}
```
**Equivalent SQL:** `INSERT INTO movies (...) VALUES (...);`
**Used by:** `AddMovieActivity` when the user taps **Save**.

### 5.2 DELETE — `deleteMovie(int id)`
Removes a movie by id. Returns the number of rows deleted.

```java
public int deleteMovie(int id) {
    SQLiteDatabase db = this.getWritableDatabase();
    int rows = db.delete(TABLE_MOVIES, COLUMN_ID + " = ?",
                         new String[]{String.valueOf(id)});
    db.close();
    return rows;
}
```
**Equivalent SQL:** `DELETE FROM movies WHERE id = ?;`
**Used by:** `MovieDetailsActivity` after the delete-confirmation `DialogFragment`.

### 5.3 SEARCH — `searchMovies(String query)`
Returns movies whose title contains the search text (case-insensitive `LIKE`).

```java
public List<Movie> searchMovies(String query) {
    List<Movie> movies = new ArrayList<>();
    SQLiteDatabase db = this.getReadableDatabase();
    Cursor cursor = db.query(TABLE_MOVIES, null,
            COLUMN_TITLE + " LIKE ?", new String[]{"%" + query + "%"},
            null, null, COLUMN_TITLE + " ASC");
    if (cursor.moveToFirst()) {
        do { movies.add(cursorToMovie(cursor)); } while (cursor.moveToNext());
    }
    cursor.close();
    db.close();
    return movies;
}
```
**Equivalent SQL:** `SELECT * FROM movies WHERE title LIKE '%query%' ORDER BY title ASC;`
**Used by:** `HomeActivity` search box (filters live as the user types).

### 5.4 SELECT ALL — `getAllMovies()`
Returns every movie, ordered by title.

```java
public List<Movie> getAllMovies() {
    List<Movie> movies = new ArrayList<>();
    SQLiteDatabase db = this.getReadableDatabase();
    Cursor cursor = db.query(TABLE_MOVIES, null, null, null, null, null,
                             COLUMN_TITLE + " ASC");
    if (cursor.moveToFirst()) {
        do { movies.add(cursorToMovie(cursor)); } while (cursor.moveToNext());
    }
    cursor.close();
    db.close();
    return movies;
}
```
**Equivalent SQL:** `SELECT * FROM movies ORDER BY title ASC;`
**Used by:** `HomeActivity` to populate the RecyclerView.

### 5.5 Supporting queries

| Method | SQL | Used by |
|--------|-----|---------|
| `getFavoriteMovies()` | `SELECT * FROM movies WHERE favorite = 1 ORDER BY title ASC;` | FavoritesActivity |
| `getMovie(int id)` | `SELECT * FROM movies WHERE id = ?;` | MovieDetailsActivity |
| `updateFavorite(int id, boolean fav)` | `UPDATE movies SET favorite = ? WHERE id = ?;` | MovieDetailsActivity (favorite toggle) |

---

## 6. How rows are read — `Cursor` → `Movie`

All read methods use one private helper to convert the current cursor row into a
`Movie` object:

```java
private Movie cursorToMovie(Cursor cursor) {
    Movie movie = new Movie();
    movie.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
    movie.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
    movie.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
    movie.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)));
    movie.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
    movie.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
    movie.setPosterUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER_URL)));
    movie.setFavorite(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAVORITE)) == 1);
    return movie;
}
```

---

## 7. Data flow (how the UI talks to the database)

```
 ┌────────────────────┐    insertMovie()     ┌──────────────────┐
 │  AddMovieActivity   │ ───────────────────► │                  │
 └────────────────────┘                       │                  │
 ┌────────────────────┐  getAllMovies()       │                  │
 │    HomeActivity     │ ◄──── searchMovies()  │  DatabaseHelper  │ ──► movies.db
 └────────────────────┘                       │  (SQLiteOpenHelper)│    (SQLite)
 ┌────────────────────┐  getMovie()/delete()  │                  │
 │ MovieDetailsActivity│ ◄──── updateFavorite()│                  │
 └────────────────────┘                       │                  │
 ┌────────────────────┐  getFavoriteMovies()  │                  │
 │  FavoritesActivity  │ ◄───────────────────  └──────────────────┘
 └────────────────────┘
```

1. The user adds a movie → `insertMovie()` writes a row.
2. Home reads rows with `getAllMovies()` / `searchMovies()` and shows them in a
   RecyclerView (each row is a CardView).
3. Tapping a movie loads it with `getMovie(id)`; deleting calls `deleteMovie(id)`
   after the DialogFragment confirms; the favorite button calls `updateFavorite()`.
4. Favorites screen reads with `getFavoriteMovies()`.

---

## 8. Design notes & best practices applied

- **Parameterized queries** (`?` placeholders + argument arrays) are used for search
  and delete, which prevents SQL-injection and quoting bugs.
- **`ContentValues`** is used for inserts/updates instead of building SQL strings.
- **Cursors are always closed** after reading, and the database is closed after each
  operation, to avoid leaks.
- **`getColumnIndexOrThrow`** is used so a schema mismatch fails loudly rather than
  returning wrong data silently.
- **Single responsibility:** all database logic is centralized in `DatabaseHelper`,
  so activities never write raw SQL.

---

## 9. How to inspect the database (for testing / screenshots)

1. Run the app on an emulator/device and add a few movies.
2. In Android Studio open **View → Tool Windows → App Inspection → Database Inspector**.
3. Select the running app → open `movies.db` → the `movies` table.
4. You can browse rows live and even run custom SQL there for the report.

---

*See `schema.sql` in this folder for the raw SQL statements.*
