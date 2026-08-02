package com.example.moviecollectionmanager;

/**
 * Plain data model (POJO) that represents a single movie in the collection.
 * Mirrors the columns of the "movies" table in the SQLite database.
 */
public class Movie {

    private int id;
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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}
