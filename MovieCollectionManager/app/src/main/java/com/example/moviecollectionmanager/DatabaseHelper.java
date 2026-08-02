package com.example.moviecollectionmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper for MovieBox.
 *
 * Tables:
 *   movies       — every movie the user has saved (favorites and/or list items)
 *   lists        — user-created custom lists
 *   list_items   — which movies belong to which list (many-to-many)
 *
 * Required SQLite operations covered: Insert, Delete, Search, Select All
 * (plus favorites, custom-list membership queries, and updates).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "moviebox.db";
    private static final int DATABASE_VERSION = 1;

    // --- movies table ---
    public static final String TABLE_MOVIES = "movies";
    public static final String COL_ID = "id";
    public static final String COL_TMDB_ID = "tmdb_id";
    public static final String COL_TITLE = "title";
    public static final String COL_GENRE = "genre";
    public static final String COL_YEAR = "year";
    public static final String COL_RATING = "rating";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_POSTER_URL = "poster_url";
    public static final String COL_FAVORITE = "favorite";

    // --- lists table ---
    public static final String TABLE_LISTS = "lists";
    public static final String COL_LIST_ID = "id";
    public static final String COL_LIST_NAME = "name";

    // --- list_items table ---
    public static final String TABLE_LIST_ITEMS = "list_items";
    public static final String COL_LI_ID = "id";
    public static final String COL_LI_LIST_ID = "list_id";
    public static final String COL_LI_MOVIE_ID = "movie_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_MOVIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TMDB_ID + " INTEGER DEFAULT 0, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_GENRE + " TEXT, " +
                COL_YEAR + " INTEGER, " +
                COL_RATING + " REAL, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_POSTER_URL + " TEXT, " +
                COL_FAVORITE + " INTEGER DEFAULT 0);");

        db.execSQL("CREATE TABLE " + TABLE_LISTS + " (" +
                COL_LIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LIST_NAME + " TEXT NOT NULL);");

        db.execSQL("CREATE TABLE " + TABLE_LIST_ITEMS + " (" +
                COL_LI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LI_LIST_ID + " INTEGER, " +
                COL_LI_MOVIE_ID + " INTEGER);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LIST_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LISTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        onCreate(db);
    }

    // =====================================================================
    // Movies
    // =====================================================================

    /** INSERT a new movie, returns new row id. */
    public long insertMovie(Movie movie) {
        SQLiteDatabase db = this.getWritableDatabase();
        long id = db.insert(TABLE_MOVIES, null, toValues(movie));
        db.close();
        return id;
    }

    private ContentValues toValues(Movie movie) {
        ContentValues v = new ContentValues();
        v.put(COL_TMDB_ID, movie.getTmdbId());
        v.put(COL_TITLE, movie.getTitle());
        v.put(COL_GENRE, movie.getGenre());
        v.put(COL_YEAR, movie.getYear());
        v.put(COL_RATING, movie.getRating());
        v.put(COL_DESCRIPTION, movie.getDescription());
        v.put(COL_POSTER_URL, movie.getPosterUrl());
        v.put(COL_FAVORITE, movie.isFavorite() ? 1 : 0);
        return v;
    }

    /**
     * Ensures a movie exists in the DB and returns its local id.
     * De-duplicates TMDB movies by tmdb_id so favoriting + list-adding the
     * same film reuses one row.
     */
    public int ensureMovie(Movie movie) {
        if (movie.getId() > 0) {
            return movie.getId();
        }
        if (movie.getTmdbId() > 0) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(TABLE_MOVIES, new String[]{COL_ID},
                    COL_TMDB_ID + " = ?", new String[]{String.valueOf(movie.getTmdbId())},
                    null, null, null);
            Integer existing = null;
            if (c.moveToFirst()) {
                existing = c.getInt(0);
            }
            c.close();
            db.close();
            if (existing != null) {
                movie.setId(existing);
                return existing;
            }
        }
        int newId = (int) insertMovie(movie);
        movie.setId(newId);
        return newId;
    }

    /** DELETE a movie completely (and remove it from any list). */
    public void deleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LIST_ITEMS, COL_LI_MOVIE_ID + " = ?", new String[]{String.valueOf(id)});
        db.delete(TABLE_MOVIES, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /** SELECT ALL movies. */
    public List<Movie> getAllMovies() {
        return queryMovies(null, null);
    }

    /** SEARCH local movies by title. */
    public List<Movie> searchMovies(String query) {
        return queryMovies(COL_TITLE + " LIKE ?", new String[]{"%" + query + "%"});
    }

    /** Favorite movies only. */
    public List<Movie> getFavoriteMovies() {
        return queryMovies(COL_FAVORITE + " = 1", null);
    }

    public int getSavedMovieCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MOVIES, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    private List<Movie> queryMovies(String selection, String[] args) {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_MOVIES, null, selection, args, null, null, COL_TITLE + " ASC");
        if (c.moveToFirst()) {
            do { movies.add(cursorToMovie(c)); } while (c.moveToNext());
        }
        c.close();
        db.close();
        return movies;
    }

    /** Toggles favorite status for a film (creating its row if needed). */
    public boolean toggleFavorite(Movie movie) {
        int id = ensureMovie(movie);
        boolean newState = !isFavoriteId(id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_FAVORITE, newState ? 1 : 0);
        db.update(TABLE_MOVIES, v, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        // If a film is no longer a favorite and not in any list, drop the row.
        if (!newState && !isInAnyList(id)) {
            deleteMovie(id);
        }
        movie.setFavorite(newState);
        return newState;
    }

    public boolean isFavorite(Movie movie) {
        if (movie.getId() > 0) return isFavoriteId(movie.getId());
        if (movie.getTmdbId() > 0) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(TABLE_MOVIES, new String[]{COL_FAVORITE},
                    COL_TMDB_ID + " = ?", new String[]{String.valueOf(movie.getTmdbId())},
                    null, null, null);
            boolean fav = c.moveToFirst() && c.getInt(0) == 1;
            c.close();
            db.close();
            return fav;
        }
        return false;
    }

    private boolean isFavoriteId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_MOVIES, new String[]{COL_FAVORITE},
                COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        boolean fav = c.moveToFirst() && c.getInt(0) == 1;
        c.close();
        db.close();
        return fav;
    }

    // =====================================================================
    // Lists
    // =====================================================================

    public long createList(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_LIST_NAME, name);
        long id = db.insert(TABLE_LISTS, null, v);
        db.close();
        return id;
    }

    public void deleteList(int listId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LIST_ITEMS, COL_LI_LIST_ID + " = ?", new String[]{String.valueOf(listId)});
        db.delete(TABLE_LISTS, COL_LIST_ID + " = ?", new String[]{String.valueOf(listId)});
        db.close();
    }

    public List<MovieList> getLists() {
        List<MovieList> lists = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_LISTS, null, null, null, null, null, COL_LIST_NAME + " ASC");
        if (c.moveToFirst()) {
            do {
                int id = c.getInt(c.getColumnIndexOrThrow(COL_LIST_ID));
                String name = c.getString(c.getColumnIndexOrThrow(COL_LIST_NAME));
                lists.add(new MovieList(id, name, countInList(db, id), coverForList(db, id)));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return lists;
    }

    private int countInList(SQLiteDatabase db, int listId) {
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_LIST_ITEMS +
                " WHERE " + COL_LI_LIST_ID + " = ?", new String[]{String.valueOf(listId)});
        int n = 0;
        if (c.moveToFirst()) n = c.getInt(0);
        c.close();
        return n;
    }

    private String coverForList(SQLiteDatabase db, int listId) {
        Cursor c = db.rawQuery("SELECT m." + COL_POSTER_URL + " FROM " + TABLE_MOVIES + " m " +
                "JOIN " + TABLE_LIST_ITEMS + " li ON li." + COL_LI_MOVIE_ID + " = m." + COL_ID + " " +
                "WHERE li." + COL_LI_LIST_ID + " = ? LIMIT 1", new String[]{String.valueOf(listId)});
        String url = null;
        if (c.moveToFirst()) url = c.getString(0);
        c.close();
        return url;
    }

    /** Adds a movie to a list (no duplicates). Returns false if already present. */
    public boolean addMovieToList(int listId, Movie movie) {
        int movieId = ensureMovie(movie);
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.query(TABLE_LIST_ITEMS, new String[]{COL_LI_ID},
                COL_LI_LIST_ID + " = ? AND " + COL_LI_MOVIE_ID + " = ?",
                new String[]{String.valueOf(listId), String.valueOf(movieId)}, null, null, null);
        boolean already = c.moveToFirst();
        c.close();
        if (already) {
            db.close();
            return false;
        }
        ContentValues v = new ContentValues();
        v.put(COL_LI_LIST_ID, listId);
        v.put(COL_LI_MOVIE_ID, movieId);
        db.insert(TABLE_LIST_ITEMS, null, v);
        db.close();
        return true;
    }

    public void removeMovieFromList(int listId, int movieId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LIST_ITEMS,
                COL_LI_LIST_ID + " = ? AND " + COL_LI_MOVIE_ID + " = ?",
                new String[]{String.valueOf(listId), String.valueOf(movieId)});
        db.close();
        if (!isInAnyList(movieId) && !isFavoriteId(movieId)) {
            deleteMovie(movieId);
        }
    }

    private boolean isInAnyList(int movieId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_LIST_ITEMS, new String[]{COL_LI_ID},
                COL_LI_MOVIE_ID + " = ?", new String[]{String.valueOf(movieId)}, null, null, null);
        boolean any = c.moveToFirst();
        c.close();
        db.close();
        return any;
    }

    public List<Movie> getMoviesInList(int listId) {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT m.* FROM " + TABLE_MOVIES + " m " +
                "JOIN " + TABLE_LIST_ITEMS + " li ON li." + COL_LI_MOVIE_ID + " = m." + COL_ID + " " +
                "WHERE li." + COL_LI_LIST_ID + " = ? ORDER BY m." + COL_TITLE + " ASC",
                new String[]{String.valueOf(listId)});
        if (c.moveToFirst()) {
            do { movies.add(cursorToMovie(c)); } while (c.moveToNext());
        }
        c.close();
        db.close();
        return movies;
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private Movie cursorToMovie(Cursor c) {
        Movie m = new Movie();
        m.setId(c.getInt(c.getColumnIndexOrThrow(COL_ID)));
        m.setTmdbId(c.getInt(c.getColumnIndexOrThrow(COL_TMDB_ID)));
        m.setTitle(c.getString(c.getColumnIndexOrThrow(COL_TITLE)));
        m.setGenre(c.getString(c.getColumnIndexOrThrow(COL_GENRE)));
        m.setYear(c.getInt(c.getColumnIndexOrThrow(COL_YEAR)));
        m.setRating(c.getDouble(c.getColumnIndexOrThrow(COL_RATING)));
        m.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)));
        m.setPosterUrl(c.getString(c.getColumnIndexOrThrow(COL_POSTER_URL)));
        m.setFavorite(c.getInt(c.getColumnIndexOrThrow(COL_FAVORITE)) == 1);
        return m;
    }
}
