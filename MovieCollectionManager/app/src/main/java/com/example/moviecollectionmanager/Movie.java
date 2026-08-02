package com.example.moviecollectionmanager;

import java.io.Serializable;

/**
 * Data model for a single movie. Serializable so it can be passed between
 * activities via Intent extras. Mirrors the "movies" table columns.
 */
public class Movie implements Serializable {

    private int id;             // local SQLite row id (0 if not yet saved)
    private int tmdbId;         // TMDB id (0 if manually added)
    private String title;
    private String genre;
    private int year;
    private double rating;
    private String description;
    private String posterUrl;
    private boolean favorite;

    public Movie() {
    }

    public Movie(String title, String genre, int year, double rating, String description,
                 String posterUrl, boolean favorite) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.rating = rating;
        this.description = description;
        this.posterUrl = posterUrl;
        this.favorite = favorite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTmdbId() { return tmdbId; }
    public void setTmdbId(int tmdbId) { this.tmdbId = tmdbId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
}
