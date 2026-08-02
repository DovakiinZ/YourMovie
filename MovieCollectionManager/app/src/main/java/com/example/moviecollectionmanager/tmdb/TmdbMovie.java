package com.example.moviecollectionmanager.tmdb;

import com.example.moviecollectionmanager.Movie;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * One movie entry from a TMDB search response.
 * Includes helpers to convert TMDB's fields into the values our app stores.
 */
public class TmdbMovie {

    /** Base URL for poster images; append a size and the poster_path. */
    public static final String IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500";

    @SerializedName("id")
    public int id;

    @SerializedName("title")
    public String title;

    @SerializedName("release_date")
    public String releaseDate;

    @SerializedName("vote_average")
    public double voteAverage;

    @SerializedName("poster_path")
    public String posterPath;

    @SerializedName("overview")
    public String overview;

    @SerializedName("genre_ids")
    public List<Integer> genreIds;

    /** Full URL of the poster image, or null if TMDB has no poster. */
    public String getPosterUrl() {
        if (posterPath == null || posterPath.isEmpty()) {
            return null;
        }
        return IMAGE_BASE_URL + posterPath;
    }

    /** Extracts the 4-digit release year, or 0 if unknown. */
    public int getYear() {
        if (releaseDate != null && releaseDate.length() >= 4) {
            try {
                return Integer.parseInt(releaseDate.substring(0, 4));
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
    }

    /** Maps the first TMDB genre id to a readable name (or empty string). */
    public String getPrimaryGenre() {
        if (genreIds != null && !genreIds.isEmpty()) {
            return GenreMap.nameFor(genreIds.get(0));
        }
        return "";
    }

    /** Converts this TMDB result into the app's Movie model (id = 0, not yet saved). */
    public Movie toMovie() {
        Movie m = new Movie(title, getPrimaryGenre(), getYear(), voteAverage, overview,
                getPosterUrl(), false);
        m.setTmdbId(id);
        return m;
    }
}
