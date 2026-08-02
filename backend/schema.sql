-- =====================================================================
-- Movie Collection Manager — SQLite Schema
-- Course: IT487 Mobile Application Development
-- =====================================================================
-- This file documents the exact SQL that the app runs at runtime.
-- In the app itself, this statement is executed from DatabaseHelper.onCreate().
-- The physical database file (movies.db) is created automatically on the
-- device the first time the app opens it — you do NOT ship a .db file.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Table: movies
-- Stores one row per movie in the user's collection.
-- ---------------------------------------------------------------------
CREATE TABLE movies (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,  -- unique row id
    title       TEXT    NOT NULL,                    -- movie title (required)
    genre       TEXT,                                -- e.g. "Sci-Fi"
    year        INTEGER,                             -- release year, e.g. 2010
    rating      REAL,                                -- 0.0 - 10.0
    description TEXT,                                -- short summary / overview
    poster_url  TEXT,                                -- TMDB poster image URL (nullable)
    favorite    INTEGER DEFAULT 0                    -- 0 = no, 1 = yes
);

-- =====================================================================
-- Reference: the SQL behind each app operation
-- (the app uses SQLiteDatabase helper methods, shown here as raw SQL)
-- =====================================================================

-- INSERT: add a new movie (AddMovieActivity → Save)
INSERT INTO movies (title, genre, year, rating, description, poster_url, favorite)
VALUES ('Inception', 'Science Fiction', 2010, 8.4,
        'A thief who steals corporate secrets through dream-sharing...',
        'https://image.tmdb.org/t/p/w500/xxxx.jpg', 0);

-- SELECT ALL: load every movie (HomeActivity)
SELECT * FROM movies ORDER BY title ASC;

-- SEARCH: filter by title (HomeActivity search box)
SELECT * FROM movies WHERE title LIKE '%incep%' ORDER BY title ASC;

-- DELETE: remove a movie (MovieDetailsActivity → Delete confirmation)
DELETE FROM movies WHERE id = 5;

-- SELECT FAVORITES: only favorite movies (FavoritesActivity)
SELECT * FROM movies WHERE favorite = 1 ORDER BY title ASC;

-- SELECT ONE: load a single movie for the details screen
SELECT * FROM movies WHERE id = 5;

-- UPDATE FAVORITE: toggle the favorite flag (MovieDetailsActivity)
UPDATE movies SET favorite = 1 WHERE id = 5;

-- On version upgrade the app currently drops and recreates the table:
DROP TABLE IF EXISTS movies;
