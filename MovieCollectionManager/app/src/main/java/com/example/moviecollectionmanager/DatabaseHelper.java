package com.example.moviecollectionmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper for the Movie Collection Manager.
 *
 * Implements the required SQLite operations:
 *   - INSERT     (insertMovie)
 *   - DELETE     (deleteMovie)
 *   - SEARCH     (searchMovies)
 *   - SELECT ALL (getAllMovies)
 * Plus helper queries used by the app (getFavoriteMovies, getMovie, updateFavorite).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "movies.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_MOVIES = "movies";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_GENRE = "genre";
    public static final String COLUMN_YEAR = "year";
    public static final String COLUMN_RATING = "rating";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_POSTER_URL = "poster_url";
    public static final String COLUMN_FAVORITE = "favorite";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_MOVIES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT NOT NULL, " +
                COLUMN_GENRE + " TEXT, " +
                COLUMN_YEAR + " INTEGER, " +
                COLUMN_RATING + " REAL, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_POSTER_URL + " TEXT, " +
                COLUMN_FAVORITE + " INTEGER DEFAULT 0" +
                ");";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        onCreate(db);
    }

    /** INSERT: adds a new movie and returns the new row id (-1 on failure). */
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

    /** DELETE: removes a movie by id and returns the number of rows deleted. */
    public int deleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MOVIES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /** SELECT ALL: returns every movie, ordered by title. */
    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, null, null, null, null, null, COLUMN_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                movies.add(cursorToMovie(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return movies;
    }

    /** SEARCH: returns movies whose title contains the given query text. */
    public List<Movie> searchMovies(String query) {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, null,
                COLUMN_TITLE + " LIKE ?", new String[]{"%" + query + "%"},
                null, null, COLUMN_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                movies.add(cursorToMovie(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return movies;
    }

    /** Returns only movies marked as favorite. */
    public List<Movie> getFavoriteMovies() {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, null,
                COLUMN_FAVORITE + " = ?", new String[]{"1"},
                null, null, COLUMN_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                movies.add(cursorToMovie(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return movies;
    }

    /** Returns a single movie by id, or null if not found. */
    public Movie getMovie(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Movie movie = null;
        if (cursor.moveToFirst()) {
            movie = cursorToMovie(cursor);
        }
        cursor.close();
        db.close();
        return movie;
    }

    /** Updates the favorite flag of a movie. */
    public int updateFavorite(int id, boolean favorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FAVORITE, favorite ? 1 : 0);
        int rows = db.update(TABLE_MOVIES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /** Helper that maps the current cursor row into a Movie object. */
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
}
